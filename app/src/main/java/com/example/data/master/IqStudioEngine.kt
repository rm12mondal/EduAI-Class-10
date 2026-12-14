package com.example.data.master

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import com.example.data.ai.MultiProviderOnlineAiClient
import com.example.data.ai.OnlineApiKeyStore
import com.example.data.exam.ExamVaultManager
import com.example.data.local.MasterDataEntity
import com.example.model.ExamVaultQuestionItem
import com.example.model.IqBoardExamResult
import com.example.model.IqBoardQuestion
import com.example.model.IqBoardQuestionEvaluation
import com.example.model.IqBoardQuestionFormat
import com.example.model.IqFlashcardItem
import com.example.model.IqReadingSection
import com.example.model.IqTestSize
import com.example.model.OnlineExamQuestionType
import com.example.model.WbbseExamCategory
import com.example.model.WbbseMarkDistribution
import com.example.model.WbbseSubject
import com.example.ui.master.HundredSetRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

object IqStudioEngine {

    fun buildBoardExamPaper(
        subject: WbbseSubject,
        chapterFilter: String?,
        testSize: IqTestSize,
        masterNotes: List<MasterDataEntity>
    ): List<IqBoardQuestion> {
        val blueprint = IqStudioBlueprint.getBlueprintStatus(subject, chapterFilter)
        val curated = IqStudioBoardBank.getCuratedQuestions(subject)
            .mapNotNull { IqStudioBlueprint.enforceQuestion(it, chapterFilter) }
        val categories = selectMatchingCategories(subject, chapterFilter)

        val bankMcqs = mutableListOf<IqBoardQuestion>()
        val bankSaqs = mutableListOf<IqBoardQuestion>()
        val bankLaqs = mutableListOf<IqBoardQuestion>()

        categories.forEach { cat ->
            val mcqPool = WbbseCategoryQuestionEngine.buildOnlineQuestions(
                category = cat,
                questionType = OnlineExamQuestionType.MCQ,
                count = 18,
                chaptersFilter = chapterFilter?.let { listOf(it) } ?: emptyList(),
                masterNotes = masterNotes
            )
            mcqPool.forEachIndexed { idx, q ->
                val candidate = IqBoardQuestion(
                    id = "iq_mcq_${cat.id}_$idx",
                    number = 0,
                    format = IqBoardQuestionFormat.MCQ,
                    subject = subject,
                    chapter = q.chapterName,
                    marks = 1,
                    prompt = q.questionText,
                    options = q.options,
                    correctOptionIndex = q.correctOptionIndex,
                    modelAnswer = q.modelAnswerBn,
                    keyTerms = q.keyTerms
                )
                IqStudioBlueprint.enforceQuestion(candidate, chapterFilter)?.let { bankMcqs += it }
            }

            val saqPool = WbbseCategoryQuestionEngine.buildOnlineQuestions(
                category = cat,
                questionType = OnlineExamQuestionType.SAQ,
                count = 12,
                chaptersFilter = chapterFilter?.let { listOf(it) } ?: emptyList(),
                masterNotes = masterNotes
            )
            saqPool.forEachIndexed { idx, q ->
                val enforcedSaqMarks = when (subject) {
                    WbbseSubject.MATHEMATICS -> 2
                    WbbseSubject.BENGALI -> if (q.marks >= 3) 3 else 1
                    WbbseSubject.ENGLISH -> if (cat == WbbseExamCategory.ENGLISH_GRAMMAR) 1 else q.marks.coerceIn(1, 2)
                    else -> q.marks.coerceIn(1, 2)
                }
                val candidate = IqBoardQuestion(
                    id = "iq_saq_${cat.id}_$idx",
                    number = 0,
                    format = IqBoardQuestionFormat.SAQ,
                    subject = subject,
                    chapter = q.chapterName,
                    marks = enforcedSaqMarks,
                    prompt = q.questionText,
                    modelAnswer = q.modelAnswerBn,
                    keyTerms = q.keyTerms
                )
                IqStudioBlueprint.enforceQuestion(candidate, chapterFilter)?.let { bankSaqs += it }
            }

            // Include ANALYTICAL (4m History / 3m Geography) as LAQ candidates when allowed
            if (subject == WbbseSubject.HISTORY || subject == WbbseSubject.GEOGRAPHY) {
                val analyticalPool = WbbseCategoryQuestionEngine.buildOnlineQuestions(
                    category = cat,
                    questionType = OnlineExamQuestionType.ANALYTICAL,
                    count = 6,
                    chaptersFilter = chapterFilter?.let { listOf(it) } ?: emptyList(),
                    masterNotes = masterNotes
                )
                analyticalPool.forEachIndexed { idx, q ->
                    val targetM = if (subject == WbbseSubject.HISTORY) 4 else 3
                    val candidate = IqBoardQuestion(
                        id = "iq_ana_${cat.id}_$idx",
                        number = 0,
                        format = IqBoardQuestionFormat.LAQ,
                        subject = subject,
                        chapter = q.chapterName,
                        marks = targetM,
                        prompt = q.questionText,
                        modelAnswer = q.modelAnswerBn,
                        keyTerms = q.keyTerms
                    )
                    IqStudioBlueprint.enforceQuestion(candidate, chapterFilter)?.let { bankLaqs += it }
                }
            }

            val laqPool = WbbseCategoryQuestionEngine.buildOnlineQuestions(
                category = cat,
                questionType = OnlineExamQuestionType.LAQ,
                count = 8,
                chaptersFilter = chapterFilter?.let { listOf(it) } ?: emptyList(),
                masterNotes = masterNotes
            )
            laqPool.forEachIndexed { idx, q ->
                val rawMarks = WbbseMarkDistribution.enforceMarks(q.marks, cat, OnlineExamQuestionType.LAQ, q.questionText)
                val candidate = IqBoardQuestion(
                    id = "iq_laq_${cat.id}_$idx",
                    number = 0,
                    format = IqBoardQuestionFormat.LAQ,
                    subject = subject,
                    chapter = q.chapterName,
                    marks = rawMarks,
                    prompt = q.questionText,
                    modelAnswer = q.modelAnswerBn,
                    keyTerms = q.keyTerms
                )
                IqStudioBlueprint.enforceQuestion(candidate, chapterFilter)?.let { bankLaqs += it }
            }
        }

        // Synthesize chapter-specific questions when a chapter from the 83 list is chosen
        val chapterSynth = if (!chapterFilter.isNullOrBlank()) {
            synthesizeChapterQuestions(subject, chapterFilter, masterNotes)
                .mapNotNull { IqStudioBlueprint.enforceQuestion(it, chapterFilter) }
        } else emptyList()

        fun matchesChapter(q: IqBoardQuestion): Boolean {
            if (chapterFilter.isNullOrBlank()) return true
            val filterNum = IqStudioBlueprint.getChapterNumber(subject, chapterFilter)
            val qNum = IqStudioBlueprint.getChapterNumber(subject, q.chapter)
            if (filterNum != null && qNum != null) return filterNum == qNum
            val key = chapterFilter.substringAfter(". ").trim()
            return q.chapter.contains(key, ignoreCase = true) ||
                chapterFilter.contains(q.chapter, ignoreCase = true) ||
                q.prompt.contains(key, ignoreCase = true)
        }

        fun prioritizeChapter(list: List<IqBoardQuestion>, strictWhenSelected: Boolean = false): List<IqBoardQuestion> {
            if (chapterFilter.isNullOrBlank()) return list.shuffled()
            val matched = list.filter(::matchesChapter).shuffled()
            return if (strictWhenSelected) matched else matched + list.filterNot(::matchesChapter).shuffled()
        }

        val orderedSpecial = prioritizeChapter(
            curated.filter {
                it.format in blueprint.allowedFormats &&
                    it.format != IqBoardQuestionFormat.MCQ &&
                    it.format != IqBoardQuestionFormat.SAQ &&
                    it.format != IqBoardQuestionFormat.LAQ
            }
        )
        val synthSpecial = chapterSynth.filter {
            it.format != IqBoardQuestionFormat.MCQ &&
                it.format != IqBoardQuestionFormat.SAQ &&
                it.format != IqBoardQuestionFormat.LAQ
        }

        val orderedCuratedLaq = prioritizeChapter(
            curated.filter { it.format == IqBoardQuestionFormat.LAQ },
            strictWhenSelected = !chapterFilter.isNullOrBlank()
        )
        val orderedCuratedSaq = prioritizeChapter(
            curated.filter { it.format == IqBoardQuestionFormat.SAQ }
        )

        val orderedMcqs = (chapterSynth.filter { it.format == IqBoardQuestionFormat.MCQ } +
            prioritizeChapter(bankMcqs)).distinctBy { normalizeKey(it.prompt) }

        val orderedSaqs = (chapterSynth.filter { it.format == IqBoardQuestionFormat.SAQ } +
            orderedCuratedSaq +
            prioritizeChapter(bankSaqs)).distinctBy { normalizeKey(it.prompt) }

        val strictChapterLaq = !chapterFilter.isNullOrBlank() && (
            (subject == WbbseSubject.GEOGRAPHY && !IqStudioBlueprint.isGeographyFiveMarkAllowed(chapterFilter)) ||
                (subject == WbbseSubject.HISTORY && !IqStudioBlueprint.isHistoryEightMarkAllowed(chapterFilter)) ||
                subject == WbbseSubject.MATHEMATICS ||
                subject == WbbseSubject.BENGALI ||
                subject == WbbseSubject.ENGLISH
            )

        val orderedLaqs = (chapterSynth.filter { it.format == IqBoardQuestionFormat.LAQ } +
            orderedCuratedLaq +
            prioritizeChapter(bankLaqs, strictWhenSelected = strictChapterLaq))
            .distinctBy { normalizeKey(it.prompt) }

        val finalSpecial = (synthSpecial + orderedSpecial).distinctBy { normalizeKey(it.prompt) }

        val picked = mutableListOf<IqBoardQuestion>()
        val usedPrompts = HashSet<String>()

        fun tryAdd(q: IqBoardQuestion): Boolean {
            if (q.format !in blueprint.allowedFormats) return false
            val k = normalizeKey(q.prompt)
            if (k.length < 4 || !usedPrompts.add(k)) return false
            picked += q
            return true
        }

        if (testSize.isFullMock90) {
            var totalMarks = 0
            fun addWithinBudget(q: IqBoardQuestion): Boolean {
                if (totalMarks + q.marks > 90) return false
                if (tryAdd(q)) {
                    totalMarks += q.marks
                    return true
                }
                return false
            }

            finalSpecial.forEach { addWithinBudget(it) }

            var laqBudget = 0
            val laqLimit = if (subject == WbbseSubject.ENGLISH) 48 else 42
            for (q in orderedLaqs) {
                if (laqBudget >= laqLimit || totalMarks >= 75) break
                if (laqBudget + q.marks <= laqLimit && addWithinBudget(q)) {
                    laqBudget += q.marks
                }
            }

            var saqBudget = 0
            for (q in orderedSaqs) {
                if (saqBudget >= 24 || totalMarks >= 82) break
                if (totalMarks + q.marks <= 88 && addWithinBudget(q)) {
                    saqBudget += q.marks
                }
            }

            for (q in orderedMcqs) {
                if (totalMarks >= 90) break
                addWithinBudget(q)
            }
            var extraIdx = 1
            while (totalMarks < 90 && extraIdx <= 35) {
                val filler = buildBlueprintSafeOneMarkFiller(subject, chapterFilter, extraIdx)
                if (tryAdd(filler)) totalMarks += 1
                extraIdx++
            }
        } else {
            val target = testSize.questionCount
            if (finalSpecial.isNotEmpty()) {
                val specialTake = finalSpecial.take((target * 0.40f).roundToInt().coerceAtLeast(2))
                specialTake.forEach { if (picked.size < target) tryAdd(it) }
            }

            val laqCount = when (testSize) {
                IqTestSize.TEN -> 2
                IqTestSize.TWENTY -> 3
                else -> 4
            }
            orderedLaqs.take(laqCount).forEach { if (picked.size < target) tryAdd(it) }

            val saqCount = when (testSize) {
                IqTestSize.TEN -> 3
                IqTestSize.TWENTY -> 5
                else -> 7
            }
            orderedSaqs.take(saqCount).forEach { if (picked.size < target) tryAdd(it) }

            for (q in orderedMcqs) {
                if (picked.size >= target) break
                tryAdd(q)
            }
            for (q in finalSpecial + orderedSaqs + orderedLaqs) {
                if (picked.size >= target) break
                tryAdd(q)
            }
        }

        return picked.mapIndexed { idx, q ->
            q.copy(
                number = idx + 1,
                prompt = MathUnicodeFormatter.format(q.prompt),
                passageExcerpt = MathUnicodeFormatter.format(q.passageExcerpt),
                options = q.options.map { MathUnicodeFormatter.format(it) },
                reasonOptions = q.reasonOptions.map { MathUnicodeFormatter.format(it) },
                modelAnswer = MathUnicodeFormatter.format(q.modelAnswer),
                diagramTip = MathUnicodeFormatter.format(q.diagramTip)
            )
        }
    }

    private fun selectMatchingCategories(
        subject: WbbseSubject,
        chapterFilter: String?
    ): List<WbbseExamCategory> {
        val allForSubj = WbbseExamCategory.entries.filter { it.matchesSubject(subject) }
        if (chapterFilter.isNullOrBlank()) return allForSubj
        val chNum = IqStudioBlueprint.getChapterNumber(subject, chapterFilter)
        return when (subject) {
            WbbseSubject.BENGALI -> when (chNum) {
                in 1..12, 19 -> listOf(WbbseExamCategory.BENGALI_LITERATURE)
                13 -> listOf(WbbseExamCategory.BENGALI_KONI)
                in 14..16 -> listOf(WbbseExamCategory.BENGALI_GRAMMAR)
                17 -> listOf(WbbseExamCategory.BENGALI_BONGANUBAD, WbbseExamCategory.BENGALI_WRITING)
                18 -> listOf(WbbseExamCategory.BENGALI_WRITING)
                20 -> listOf(WbbseExamCategory.BENGALI_SIRAJ)
                else -> allForSubj
            }
            WbbseSubject.ENGLISH -> when (chNum) {
                in 1..9 -> listOf(WbbseExamCategory.ENGLISH_SEEN)
                10 -> listOf(WbbseExamCategory.ENGLISH_UNSEEN, WbbseExamCategory.ENGLISH_VOCABULARY)
                11 -> listOf(WbbseExamCategory.ENGLISH_GRAMMAR)
                12 -> listOf(WbbseExamCategory.ENGLISH_WRITING)
                else -> allForSubj
            }
            else -> allForSubj
        }
    }

    private fun synthesizeChapterQuestions(
        subject: WbbseSubject,
        chapterTitle: String,
        masterNotes: List<MasterDataEntity>
    ): List<IqBoardQuestion> {
        val cleanName = chapterTitle.substringAfter(". ").trim()
        val chNum = IqStudioBlueprint.getChapterNumber(subject, chapterTitle)
        val matchingNotes = masterNotes.filter {
            it.subjectId == subject.id && (
                it.chapterName.contains(cleanName.take(8), ignoreCase = true) ||
                    chapterTitle.contains(it.chapterName, ignoreCase = true)
                )
        }
        val chapterData = HundredSetRepository.getChaptersForSubject(subject)
            .firstOrNull { it.chapterTitle == chapterTitle }
        val ruleTip = chapterData?.rulesAndSuggestions?.firstOrNull()
        val noteSummary = matchingNotes.firstOrNull()?.content ?: ruleTip?.modelAnswer
            ?: "$cleanName অধ্যায়ের মূল WBBSE বোর্ড ধারণা।"
        val noteFact = matchingNotes.firstOrNull()?.keyFormulaOrFact?.takeIf { it.isNotBlank() }
            ?: ruleTip?.wordLimitAndPoints
            ?: cleanName

        val out = mutableListOf<IqBoardQuestion>()

        // MCQ from Room note if available
        matchingNotes.take(2).forEachIndexed { idx, mn ->
            val fact = mn.keyFormulaOrFact.ifBlank { mn.topicTitle }.take(75)
            out += IqBoardQuestion(
                id = "synth_mcq_${subject.id}_${chNum ?: 0}_$idx",
                number = 0,
                format = IqBoardQuestionFormat.MCQ,
                subject = subject,
                chapter = chapterTitle,
                marks = 1,
                prompt = "‘$cleanName’ (${mn.topicTitle}) সংক্রান্ত সঠিক বোর্ড তথ্য কোনটি?",
                options = listOf(
                    fact,
                    "$cleanName বহির্ভূত অসম্পর্কিত সূত্র",
                    "শুধুমাত্র অপ্রাসঙ্গিক বিবৃতি",
                    "উপরের কোনোটিই নয়"
                ),
                correctOptionIndex = 0,
                modelAnswer = "${mn.topicTitle}: ${mn.content.take(200)}",
                keyTerms = listOf(mn.topicTitle)
            )
        }

        // SAQ (1m/2m/3m depending on subject)
        when (subject) {
            WbbseSubject.BENGALI -> {
                out += IqBoardQuestion(
                    id = "synth_bn_vsaq_${chNum ?: 0}",
                    number = 0,
                    format = IqBoardQuestionFormat.SAQ,
                    subject = subject,
                    chapter = chapterTitle,
                    marks = 1,
                    prompt = "অতি-সংক্ষিপ্ত প্রশ্ন (VSAQ — ১ নম্বর): ‘$cleanName’ অংশের মূল বক্তব্য বা প্রধান নিয়ম এক বাক্যে লেখো।",
                    modelAnswer = noteSummary.take(220),
                    keyTerms = listOf(cleanName)
                )
                if (chNum in 1..12 || chNum == 19) {
                    out += IqBoardQuestion(
                        id = "synth_bn_3m_${chNum ?: 0}",
                        number = 0,
                        format = IqBoardQuestionFormat.SAQ,
                        subject = subject,
                        chapter = chapterTitle,
                        marks = 3,
                        prompt = "ব্যাখ্যামূলক প্রশ্ন (৩ নম্বর — ৬০ শব্দ): ‘$cleanName’ রচনার নামকরণ বা কেন্দ্রীয় ভাবনাটির তাৎপর্য ব্যাখ্যা করো।",
                        modelAnswer = "উৎস ও প্রসঙ্গসহ ‘$cleanName’: $noteSummary",
                        keyTerms = listOf(cleanName, "উৎস", "তাৎপর্য")
                    )
                    out += IqBoardQuestion(
                        id = "synth_bn_5m_${chNum ?: 0}",
                        number = 0,
                        format = IqBoardQuestionFormat.LAQ,
                        subject = subject,
                        chapter = chapterTitle,
                        marks = 5,
                        prompt = "বড় প্রশ্ন (৫ নম্বর — ১৫০ শব্দ): ‘$cleanName’ অবলম্বনে প্রধান চরিত্র বা মূল বক্তব্য বিস্তারিত আলোচনা করো।",
                        modelAnswer = noteSummary,
                        diagramTip = ruleTip?.diagramOrUnderlineTip ?: "উৎস, মূল বিশ্লেষণ ও উপসংহার পয়েন্ট আকারে লেখো।",
                        keyTerms = listOf(cleanName)
                    )
                } else if (chNum == 20) {
                    out += IqBoardQuestion(
                        id = "synth_bn_4m_mewar",
                        number = 0,
                        format = IqBoardQuestionFormat.LAQ,
                        subject = subject,
                        chapter = chapterTitle,
                        marks = 4,
                        prompt = "নাটক প্রশ্ন (strictly ৪ নম্বর — ১২৫ শব্দ): ‘মেবার পতন’ [2028 সিলেবাস] নাট্যাংশে রাণা অমরসিংহ বা সত্যবতীর চরিত্র ও স্বদেশপ্রেম বিশ্লেষণ করো।",
                        modelAnswer = noteSummary,
                        diagramTip = ruleTip?.diagramOrUnderlineTip ?: "দ্বিজেন্দ্রলাল রায়ের ‘মেবার পতন’ উৎস উল্লেখ করে ১২৫ শব্দে মূল চরিত্র ও স্বদেশপ্রেম লেখো।",
                        keyTerms = listOf("মেবার পতন", "অমরসিংহ", "সত্যবতী")
                    )
                }
            }

            WbbseSubject.ENGLISH -> {
                when (chNum) {
                    in 1..9 -> {
                        out += IqBoardQuestion(
                            id = "synth_en_seen_2m_${chNum ?: 0}",
                            number = 0,
                            format = IqBoardQuestionFormat.SAQ,
                            subject = subject,
                            chapter = chapterTitle,
                            marks = 2,
                            prompt = "Seen SAQ (2 Marks — '$cleanName'): Briefly describe the central idea or turning point of '$cleanName'.",
                            modelAnswer = noteSummary.take(240),
                            keyTerms = listOf(cleanName.substringBefore(" "))
                        )
                    }
                    11 -> {
                        out += IqBoardQuestion(
                            id = "synth_en_gram_1m",
                            number = 0,
                            format = IqBoardQuestionFormat.SAQ,
                            subject = subject,
                            chapter = chapterTitle,
                            marks = 1,
                            prompt = "Grammar (1 Mark): Join into a simple sentence: 'He was tired. He fell asleep immediately.'",
                            modelAnswer = "Being tired, he fell asleep immediately.",
                            keyTerms = listOf("Being tired")
                        )
                    }
                }
            }

            WbbseSubject.MATHEMATICS -> {
                val laqM = IqStudioBlueprint.getMathLaqMark(chapterTitle)
                out += IqBoardQuestion(
                    id = "synth_math_saq_${chNum ?: 0}",
                    number = 0,
                    format = IqBoardQuestionFormat.SAQ,
                    subject = subject,
                    chapter = chapterTitle,
                    marks = 2,
                    prompt = "SAQ (strictly ২ নম্বর — $cleanName): ‘$cleanName’ অধ্যায়ের মূল সূত্রটি লেখো ও একটি সংক্ষিপ্ত প্রয়োগ দেখাও।",
                    modelAnswer = "$noteFact\n$noteSummary",
                    keyTerms = listOf(cleanName)
                )
                out += IqBoardQuestion(
                    id = "synth_math_laq_${chNum ?: 0}",
                    number = 0,
                    format = IqBoardQuestionFormat.LAQ,
                    subject = subject,
                    chapter = chapterTitle,
                    marks = laqM,
                    prompt = "বড় প্রশ্ন (strictly $laqM নম্বর — $cleanName): ‘$cleanName’ অধ্যায় থেকে বোর্ড স্ট্যান্ডার্ড $laqM নম্বরের সমস্যাটি ধাপে ধাপে সমাধান করো।",
                    modelAnswer = "প্রদত্ত তথ্য -> সূত্র ($noteFact) -> ধাপে ধাপে সমাধান -> শেষে এককসহ উত্তর।\n$noteSummary",
                    diagramTip = ruleTip?.diagramOrUnderlineTip ?: "সকল ধাপ ও একক স্পষ্ট করে লিখবে।",
                    keyTerms = listOf(cleanName)
                )
            }

            WbbseSubject.PHYSICAL_SCIENCE -> {
                out += IqBoardQuestion(
                    id = "synth_ps_laq_${chNum ?: 0}",
                    number = 0,
                    format = IqBoardQuestionFormat.LAQ,
                    subject = subject,
                    chapter = chapterTitle,
                    marks = 3,
                    prompt = "বড় প্রশ্ন (strictly ৩ নম্বর — $cleanName): ‘$cleanName’ অধ্যায়ের প্রধান সূত্র/বিক্রিয়া শর্তসহ ব্যাখ্যা করো ও SI একক লেখো।",
                    modelAnswer = "$noteFact\n$noteSummary",
                    diagramTip = ruleTip?.diagramOrUnderlineTip ?: "শর্ত, সমতাযুক্ত সমীকরণ ও SI একক লেখো।",
                    keyTerms = listOf(cleanName)
                )
            }

            WbbseSubject.LIFE_SCIENCE -> {
                out += IqBoardQuestion(
                    id = "synth_ls_laq_${chNum ?: 0}",
                    number = 0,
                    format = IqBoardQuestionFormat.LAQ,
                    subject = subject,
                    chapter = chapterTitle,
                    marks = 5,
                    prompt = "বড় প্রশ্ন (strictly ৫ নম্বর — ৩+২ — $cleanName): ‘$cleanName’ অধ্যায় থেকে মূল প্রক্রিয়াটি পয়েন্ট ও চিহ্নিত চিত্রসহ আলোচনা করো।",
                    modelAnswer = noteSummary,
                    diagramTip = ruleTip?.diagramOrUnderlineTip ?: "ডানদিকে সমান্তরাল ৪টি লেবেলযুক্ত ২ডি চিত্র দেবে।",
                    keyTerms = listOf(cleanName)
                )
            }

            WbbseSubject.HISTORY -> {
                out += IqBoardQuestion(
                    id = "synth_hist_4m_${chNum ?: 0}",
                    number = 0,
                    format = IqBoardQuestionFormat.LAQ,
                    subject = subject,
                    chapter = chapterTitle,
                    marks = 4,
                    prompt = "বিশ্লেষণধর্মী প্রশ্ন (strictly ৪ নম্বর — $cleanName): ‘$cleanName’ অধ্যায়ের মূল বৈশিষ্ট্য ও ঐতিহাসিক তাৎপর্য ৭–৮ বাক্যে লেখো।",
                    modelAnswer = noteSummary,
                    diagramTip = "সঠিক সাল, ব্যক্তির নাম ও ৪টি উপশিরোনাম আন্ডারলাইন করবে।",
                    keyTerms = listOf(cleanName)
                )
                if (IqStudioBlueprint.isHistoryEightMarkAllowed(chapterTitle)) {
                    out += IqBoardQuestion(
                        id = "synth_hist_8m_${chNum ?: 0}",
                        number = 0,
                        format = IqBoardQuestionFormat.LAQ,
                        subject = subject,
                        chapter = chapterTitle,
                        marks = 8,
                        prompt = "রচনাধর্মী বড় প্রশ্ন (strictly ৮ নম্বর — $cleanName): ‘$cleanName’ অধ্যায়ের ঐতিহাসিক পটভূমি, মূল ঘটনাপ্রবাহ ও ফলাফল আলোচনা করো।",
                        modelAnswer = "ভূমিকা -> $noteSummary -> ৬–৮টি উপশিরোনাম ও সাল -> মূল্যায়ন ও উপসংহার।",
                        keyTerms = listOf(cleanName, "ভূমিকা", "উপসংহার")
                    )
                }
            }

            WbbseSubject.GEOGRAPHY -> {
                out += IqBoardQuestion(
                    id = "synth_geo_3m_${chNum ?: 0}",
                    number = 0,
                    format = IqBoardQuestionFormat.LAQ,
                    subject = subject,
                    chapter = chapterTitle,
                    marks = 3,
                    prompt = "ব্যাখ্যামূলক প্রশ্ন (strictly ৩ নম্বর — $cleanName): ‘$cleanName’ অধ্যায়ের তিনটি প্রধান বৈশিষ্ট্য বা কারণ উদাহরণসহ লেখো।",
                    modelAnswer = noteSummary,
                    diagramTip = "ছোট পেন্সিল স্কেচ ও ভারতীয় উদাহরণ দেবে।",
                    keyTerms = listOf(cleanName)
                )
                if (IqStudioBlueprint.isGeographyFiveMarkAllowed(chapterTitle)) {
                    out += IqBoardQuestion(
                        id = "synth_geo_5m_${chNum ?: 0}",
                        number = 0,
                        format = IqBoardQuestionFormat.LAQ,
                        subject = subject,
                        chapter = chapterTitle,
                        marks = 5,
                        prompt = "রচনাধর্মী বড় প্রশ্ন (strictly ৫ নম্বর — $cleanName): ‘$cleanName’ থেকে ভৌগোলিক প্রক্রিয়া বা আঞ্চলিক বণ্টন সচিত্র বিবরণসহ আলোচনা করো।",
                        modelAnswer = noteSummary,
                        diagramTip = "পেন্সিলে স্পষ্ট চিত্র/মানচিত্রের অংশ এঁকে চিহ্নিত করবে।",
                        keyTerms = listOf(cleanName)
                    )
                }
            }
        }
        return out
    }

    private fun buildBlueprintSafeOneMarkFiller(
        subject: WbbseSubject,
        chapterFilter: String?,
        idx: Int
    ): IqBoardQuestion {
        val ch = chapterFilter ?: subject.bengaliName
        return when (subject) {
            WbbseSubject.MATHEMATICS -> IqBoardQuestion(
                id = "iq_90_fill_math_$idx",
                number = 0,
                format = IqBoardQuestionFormat.TRUE_FALSE,
                subject = subject,
                chapter = ch,
                marks = 1,
                prompt = "‘$ch’ অধ্যায়ের প্রতিটি মৌলিক সূত্রের ক্ষেত্রে শর্ত (যেমন: আসল > 0, ব্যাসার্ধ r > 0) উল্লেখ করা আবশ্যক — সত্য না মিথ্যা?",
                correctBooleanAnswer = true,
                modelAnswer = "সত্য। গণিতে সূত্র প্রয়োগের আগে চলরাশির সঠিক শর্ত ও একক উল্লেখ করলে পূর্ণ নম্বর নিশ্চিত হয়।"
            )
            else -> IqBoardQuestion(
                id = "iq_90_fill_${subject.id}_$idx",
                number = 0,
                format = IqBoardQuestionFormat.SAQ,
                subject = subject,
                chapter = ch,
                marks = 1,
                prompt = "${subject.bengaliName} ১ নম্বরের অতিরিক্ত VSAQ #$idx ($ch): পাঠ্যবইয়ের মূল সংজ্ঞা বা তথ্যটি এক বাক্যে লেখো।",
                modelAnswer = "পাঠ্যবইয়ের প্রাসঙ্গিক ও নির্ভুল এক-বাক্য উত্তর লিখবে।",
                keyTerms = listOf(subject.bengaliName)
            )
        }
    }

    fun evaluateAndSaveBoardExam(
        context: Context,
        subject: WbbseSubject,
        testSize: IqTestSize,
        chapterFilter: String?,
        questions: List<IqBoardQuestion>,
        selectedOptions: Map<String, Int>,
        selectedBooleans: Map<String, Boolean>,
        typedAnswers: Map<String, String>,
        supportingStatements: Map<String, String>,
        columnMatchSelections: Map<String, Map<Int, String>>,
        attachedPhotoPaths: Map<String, String>
    ): IqBoardExamResult {
        val evals = questions.map { q ->
            when (q.format) {
                IqBoardQuestionFormat.COLUMN_MATCH -> {
                    val userMap = columnMatchSelections[q.id].orEmpty()
                    val matchedPairs = q.matchPairs.count { pair ->
                        userMap[pair.leftIndex] == pair.rightText
                    }
                    val maxM = q.marks.toFloat().coerceAtLeast(1f)
                    val score = matchedPairs.toFloat().coerceIn(0f, maxM)
                    val summary = q.matchPairs.joinToString("; ") { p ->
                        "${p.leftText} -> ${userMap[p.leftIndex] ?: "অনির্বাচিত"}"
                    }
                    IqBoardQuestionEvaluation(
                        questionId = q.id,
                        questionNumber = q.number,
                        format = q.format,
                        obtainedMarks = score,
                        maxMarks = maxM,
                        isCorrect = matchedPairs == q.matchPairs.size,
                        userResponseSummary = summary,
                        redPenNoteBn = if (matchedPairs == q.matchPairs.size) {
                            "✔ চমৎকার! সব ক-স্তম্ভ ও খ-স্তম্ভ সঠিকভাবে মিলেছে।"
                        } else {
                            "✘ ${q.matchPairs.size}-টির মধ্যে $matchedPairs-টি সঠিক হয়েছে। নিচের সঠিক মিল দেখে নাও।"
                        },
                        modelAnswerBn = q.modelAnswer
                    )
                }

                IqBoardQuestionFormat.TRUE_FALSE -> {
                    val picked = selectedBooleans[q.id]
                    val right = picked != null && picked == q.correctBooleanAnswer
                    val userStr = when (picked) {
                        true -> "সত্য / শুদ্ধ"
                        false -> "মিথ্যা / অশুদ্ধ"
                        null -> "উত্তর দেওয়া হয়নি"
                    }
                    IqBoardQuestionEvaluation(
                        questionId = q.id,
                        questionNumber = q.number,
                        format = q.format,
                        obtainedMarks = if (right) 1f else 0f,
                        maxMarks = 1f,
                        isCorrect = right,
                        userResponseSummary = userStr,
                        redPenNoteBn = if (right) "✔ একদম সঠিক নির্ণয়।" else "✘ ভুল! সঠিক উত্তর: ${if (q.correctBooleanAnswer == true) "সত্য / শুদ্ধ" else "মিথ্যা / অশুদ্ধ"}",
                        modelAnswerBn = q.modelAnswer
                    )
                }

                IqBoardQuestionFormat.ENGLISH_UNSEEN_TF_SS -> {
                    val picked = selectedBooleans[q.id]
                    val ss = supportingStatements[q.id].orEmpty().trim()
                    val tfCorrect = picked != null && picked == q.correctBooleanAnswer
                    val expectedLower = q.supportingStatementExpected.lowercase()
                    val ssLower = ss.lowercase()
                    val ssMatches = ss.length >= 10 && (
                        expectedLower.contains(ssLower) ||
                            ssLower.contains(expectedLower.take(20)) ||
                            q.keyTerms.any { ssLower.contains(it.lowercase()) }
                        )
                    val score = (if (tfCorrect) 1f else 0f) + (if (ssMatches) 1f else 0f)
                    IqBoardQuestionEvaluation(
                        questionId = q.id,
                        questionNumber = q.number,
                        format = q.format,
                        obtainedMarks = score,
                        maxMarks = 2f,
                        isCorrect = score >= 2f,
                        userResponseSummary = "T/F: ${if (picked == true) "T" else if (picked == false) "F" else "-"} | SS: ${ss.ifBlank { "নেই" }}",
                        redPenNoteBn = when (score) {
                            2f -> "✔ Full 2/2! Both T/F and exact Supporting Statement match."
                            1f -> "⚠️ 1/2 marks: ${if (!tfCorrect) "T/F ভুল হয়েছে।" else "Supporting Statement প্যাসেজ থেকে হুবহু উদ্ধৃত করো।"}"
                            else -> "✘ 0/2: T/F ও প্যাসেজেরexact Supporting Statement উভয়ই মিলিয়ে নাও।"
                        },
                        modelAnswerBn = q.modelAnswer
                    )
                }

                IqBoardQuestionFormat.FILL_IN_BLANK -> {
                    val ans = typedAnswers[q.id].orEmpty().trim()
                    val normalized = ans.lowercase().replace(" ", "")
                    val isRight = ans.isNotBlank() && (
                        q.expectedBlankAnswers.any { exp ->
                            val e = exp.lowercase().replace(" ", "")
                            normalized == e || normalized.contains(e) || e.contains(normalized)
                        }
                        )
                    IqBoardQuestionEvaluation(
                        questionId = q.id,
                        questionNumber = q.number,
                        format = q.format,
                        obtainedMarks = if (isRight) 1f else 0f,
                        maxMarks = 1f,
                        isCorrect = isRight,
                        userResponseSummary = ans.ifBlank { "শূন্যস্থান পূরণ করা হয়নি" },
                        redPenNoteBn = if (isRight) "✔ সঠিক শূন্যস্থান পূরণ।" else "✘ সঠিক উত্তর হবে: ${q.modelAnswer}",
                        modelAnswerBn = q.modelAnswer
                    )
                }

                IqBoardQuestionFormat.ASSERTION_REASON,
                IqBoardQuestionFormat.MCQ -> {
                    val opts = if (q.format == IqBoardQuestionFormat.ASSERTION_REASON) q.reasonOptions else q.options
                    val picked = selectedOptions[q.id]
                    val right = picked != null && picked == q.correctOptionIndex
                    val pickedStr = picked?.let { opts.getOrNull(it) } ?: "নির্বাচন করা হয়নি"
                    val rightStr = opts.getOrElse(q.correctOptionIndex) { q.modelAnswer }
                    IqBoardQuestionEvaluation(
                        questionId = q.id,
                        questionNumber = q.number,
                        format = q.format,
                        obtainedMarks = if (right) 1f else 0f,
                        maxMarks = 1f,
                        isCorrect = right,
                        userResponseSummary = pickedStr,
                        redPenNoteBn = if (right) "✔ সঠিক উত্তর নির্বাচন করেছ।" else "✘ সঠিক উত্তর: $rightStr",
                        modelAnswerBn = q.modelAnswer
                    )
                }

                IqBoardQuestionFormat.SAQ,
                IqBoardQuestionFormat.LAQ -> {
                    val ans = typedAnswers[q.id].orEmpty().trim()
                    val photo = attachedPhotoPaths[q.id]
                    val maxM = q.marks.toFloat().coerceAtLeast(1f)
                    val terms = q.keyTerms.ifEmpty {
                        q.modelAnswer.split(Regex("""[\s,।:;()\-]+""")).filter { it.length >= 3 }.distinct().take(6)
                    }
                    val matched = terms.count { ans.contains(it, ignoreCase = true) }
                    val ratio = when {
                        ans.isBlank() && !photo.isNullOrBlank() -> 0.72f
                        ans.isBlank() -> 0f
                        terms.isEmpty() -> if (ans.length >= 25) 0.75f else 0.4f
                        else -> ((matched.toFloat() / terms.size.coerceAtLeast(1)) * 1.25f).coerceIn(0.25f, 1f)
                    }
                    val obtained = ((maxM * ratio * 2f).roundToInt() / 2f).coerceIn(0f, maxM)
                    val missing = terms.filterNot { ans.contains(it, ignoreCase = true) }
                    val redPen = when {
                        ans.isBlank() && !photo.isNullOrBlank() -> "📷 খাতার ছবি যুক্ত আছে (৭২% আনুমানিক স্কোর)। নিচের বোর্ড আদর্শ উত্তর ও পয়েন্টের সাথে মিলিয়ে নাও।"
                        ans.isBlank() -> "✘ কোনো উত্তর লেখা হয়নি বা খাতার ছবি দেওয়া হয়নি।"
                        missing.isEmpty() -> "✔ ১০০/১০০ মানের উত্তর! মূল কীওয়ার্ড ও বোর্ড কাঠামো সঠিকভাবে এসেছে।"
                        else -> "✒️ লাল-কালি টিপ: পূর্ণ নম্বর পেতে '${missing.take(4).joinToString(", ")}' পয়েন্টগুলো আন্ডারলাইন করে যোগ করো।"
                    }
                    IqBoardQuestionEvaluation(
                        questionId = q.id,
                        questionNumber = q.number,
                        format = q.format,
                        obtainedMarks = obtained,
                        maxMarks = maxM,
                        isCorrect = obtained >= maxM * 0.6f,
                        userResponseSummary = ans.ifBlank { if (!photo.isNullOrBlank()) "📷 হাতে লেখা ছবি সংযুক্ত" else "উত্তর নেই" },
                        redPenNoteBn = redPen,
                        modelAnswerBn = q.modelAnswer
                    )
                }
            }
        }

        val obtained = (evals.sumOf { it.obtainedMarks.toDouble() }.toFloat() * 2f).roundToInt() / 2f
        val maxM = evals.sumOf { it.maxMarks.toDouble() }.toFloat().coerceAtLeast(1f)
        val accuracy = ((obtained / maxM) * 100f).roundToInt().coerceIn(0, 100)
        val correctCnt = evals.count { it.isCorrect }

        val vaultItems = questions.mapIndexed { idx, q ->
            val ev = evals[idx]
            ExamVaultQuestionItem(
                questionText = q.prompt,
                options = if (q.options.isNotEmpty()) q.options else q.reasonOptions,
                userSelectedAnswer = ev.userResponseSummary,
                correctAnswer = ev.modelAnswerBn,
                isCorrect = ev.isCorrect,
                explanation = ev.redPenNoteBn
            )
        }

        ExamVaultManager.saveExamRecord(
            context = context,
            examTitle = "${subject.bengaliName} — IQ বোর্ড পরীক্ষা (${testSize.shortBadgeBn})",
            sourceChannel = "IQ বোর্ড পরীক্ষা",
            subjectNameBn = subject.bengaliName,
            chapterName = chapterFilter ?: "সম্পূর্ণ ${subject.bengaliName} সিলেবাস",
            score = obtained,
            maxMarks = maxM,
            correctCount = correctCnt,
            wrongCount = evals.size - correctCnt,
            questions = vaultItems
        )

        return IqBoardExamResult(
            subject = subject,
            testSize = testSize,
            chapterFilter = chapterFilter ?: "সম্পূর্ণ সিলেবাস",
            obtainedMarks = obtained,
            maxMarks = maxM,
            accuracyPercent = accuracy,
            correctCount = correctCnt,
            wrongCount = evals.size - correctCnt,
            verdictBn = when {
                accuracy >= 85 -> "🏆 মাধ্যমিক স্ট্যান্ডার্ড টপার পারফরম্যান্স! বোর্ড পরীক্ষাতেও ৯০%+ নিশ্চিত।"
                accuracy >= 65 -> "🌟 ভালো হয়েছে! লাল-কালি সংশোধনগুলো দেখে আরও একবার মক টেস্ট দাও।"
                else -> "📘 ভয় নেই—Tab 2 (স্মার্ট রিডিং) ও Tab 3 (মুখস্থ মাস্টার) রিভিশন দিয়ে আবার পরীক্ষা দাও।"
            },
            evaluations = evals,
            savedToVault = true
        )
    }

    fun buildSmartReadingSections(
        subject: WbbseSubject,
        chapterFilter: String?,
        masterNotes: List<MasterDataEntity>
    ): List<IqReadingSection> {
        val subjNotes = masterNotes.filter { it.subjectId == subject.id }
        val filteredNotes = if (chapterFilter.isNullOrBlank()) subjNotes else {
            val clean = chapterFilter.substringAfter(". ").trim()
            subjNotes.filter {
                it.chapterName.contains(clean, ignoreCase = true) ||
                    chapterFilter.contains(it.chapterName, ignoreCase = true)
            }
        }

        val fromRoom = filteredNotes.mapIndexed { idx, mn ->
            val facts = mn.keyFormulaOrFact
                .split('\n', '•', '|')
                .map { it.trim() }
                .filter { it.length >= 3 }
                .ifEmpty { listOf(mn.keywords.takeIf { it.isNotBlank() } ?: mn.chapterName) }
            IqReadingSection(
                id = "read_room_${mn.id}_$idx",
                chapter = mn.chapterName,
                title = MathUnicodeFormatter.format(mn.topicTitle),
                badge = if (mn.importanceLevel == "VVI") "⭐ VVI বোর্ড টপিক" else "📘 পাঠ্যবই নোটস",
                summaryBn = MathUnicodeFormatter.format(mn.content),
                keyFactsOrFormulas = facts.map { MathUnicodeFormatter.format(it) },
                sampleQaPrompt = "‘${mn.topicTitle}’ — মাধ্যমিকে পরীক্ষামুখী প্রশ্ন কীভাবে লিখবে?",
                sampleQaAnswer = MathUnicodeFormatter.format(
                    "${mn.content.take(220)}${if (mn.content.length > 220) "…" else ""}\n\nমূল সূত্র/তথ্য: ${mn.keyFormulaOrFact}"
                ),
                examTipBn = MathUnicodeFormatter.format(
                    mn.examTip.ifBlank { "মূল সংজ্ঞা, সাল/সূত্র ও প্রাসঙ্গিক উদাহরণ আন্ডারলাইন করে লিখবে।" }
                )
            )
        }

        if (fromRoom.isNotEmpty()) return fromRoom

        val chapters = HundredSetRepository.getChaptersForSubject(subject)
        val selectedChapters = if (chapterFilter.isNullOrBlank()) chapters else {
            chapters.filter { it.chapterTitle == chapterFilter }.ifEmpty { chapters }
        }
        return selectedChapters.mapIndexed { idx, ch ->
            val rule = ch.rulesAndSuggestions.firstOrNull()
            val maxAllowedMark = when (subject) {
                WbbseSubject.GEOGRAPHY -> if (IqStudioBlueprint.isGeographyFiveMarkAllowed(ch.chapterTitle)) 5 else 3
                WbbseSubject.HISTORY -> if (IqStudioBlueprint.isHistoryEightMarkAllowed(ch.chapterTitle)) 8 else 4
                WbbseSubject.MATHEMATICS -> IqStudioBlueprint.getMathLaqMark(ch.chapterTitle)
                else -> 10
            }
            val qa = ch.questionBank.firstOrNull { it.mark <= maxAllowedMark } ?: ch.questionBank.firstOrNull()
            val badgeText = when {
                subject == WbbseSubject.GEOGRAPHY && !IqStudioBlueprint.isGeographyFiveMarkAllowed(ch.chapterTitle) ->
                    "১, ২ ও ৩ নম্বর (৫ নম্বর নেই)"
                subject == WbbseSubject.HISTORY && !IqStudioBlueprint.isHistoryEightMarkAllowed(ch.chapterTitle) ->
                    "১, ২ ও ৪ নম্বর (৮ নম্বর নেই)"
                subject == WbbseSubject.MATHEMATICS ->
                    "বড় প্রশ্ন: ${IqStudioBlueprint.getMathLaqMark(ch.chapterTitle)} নম্বর"
                else -> ch.boardMarksTag
            }
            IqReadingSection(
                id = "read_hs_${subject.id}_$idx",
                chapter = ch.chapterTitle,
                title = ch.chapterTitle,
                badge = badgeText,
                summaryBn = rule?.modelAnswer ?: "${ch.chapterTitle} অধ্যায়ের সম্পূর্ণ বোর্ড প্রস্তুতি।",
                keyFactsOrFormulas = listOfNotNull(rule?.wordLimitAndPoints, rule?.diagramOrUnderlineTip),
                sampleQaPrompt = qa?.question ?: "${ch.chapterTitle} — প্রধান প্রশ্ন",
                sampleQaAnswer = qa?.answer ?: (rule?.modelAnswer ?: ""),
                examTipBn = rule?.diagramOrUnderlineTip ?: "সঠিক বানান ও পরিষ্কার পয়েন্টসহ লেখো।"
            )
        }
    }

    fun buildActiveRecallFlashcards(
        subject: WbbseSubject,
        chapterFilter: String?,
        masterNotes: List<MasterDataEntity>
    ): List<IqFlashcardItem> {
        val sections = buildSmartReadingSections(subject, chapterFilter, masterNotes)
        val cards = mutableListOf<IqFlashcardItem>()

        // 1. Add Fill-in-Blank & True/False items from IqStudioBoardBank as instant recall cards
        IqStudioBoardBank.getCuratedQuestions(subject)
            .filter {
                chapterFilter.isNullOrBlank() ||
                    it.chapter.contains(chapterFilter.substringAfter(". ").trim(), ignoreCase = true)
            }
            .forEachIndexed { idx, q ->
                if (q.format == IqBoardQuestionFormat.FILL_IN_BLANK && q.expectedBlankAnswers.isNotEmpty()) {
                    cards += IqFlashcardItem(
                        id = "fc_cur_${q.id}_$idx",
                        chapter = q.chapter,
                        frontPrompt = q.prompt.removePrefix("শূন্যস্থান পূরণ করো: "),
                        backAnswer = q.modelAnswer,
                        fillBlankPrompt = q.prompt,
                        blankAnswer = q.expectedBlankAnswers.first(),
                        hint = q.chapter
                    )
                }
            }

        // 2. Build active recall & blank-out cards from Reading Sections
        sections.take(30).forEachIndexed { idx, sec ->
            val factLine = sec.keyFactsOrFormulas.firstOrNull().orEmpty().ifBlank { sec.title }
            val candidateTokens = factLine.split(Regex("""[\s,।:;()=+\-×]+"""))
                .filter { it.length >= 3 && !it.all { ch -> ch.isDigit() } }
            val targetBlank = candidateTokens.maxByOrNull { it.length } ?: sec.title.split(" ").lastOrNull().orEmpty().ifBlank { sec.title }
            val blankSentence = if (targetBlank.length >= 2 && factLine.contains(targetBlank)) {
                factLine.replaceFirst(targetBlank, "______")
            } else {
                "${sec.title}: ______"
            }

            cards += IqFlashcardItem(
                id = "fc_sec_${sec.id}_$idx",
                chapter = sec.chapter,
                frontPrompt = "${sec.title} (${sec.chapter})\nমূল সংজ্ঞা, সূত্র বা ঐতিহাসিক তথ্যটি মনে করে বলো:",
                backAnswer = "${sec.summaryBn.take(260)}\n\n🔑 মূল সূত্র/তথ্য: $factLine",
                fillBlankPrompt = "শূন্যস্থান পূরণ করো: $blankSentence",
                blankAnswer = targetBlank,
                hint = sec.examTipBn
            )
        }

        return cards.distinctBy { it.frontPrompt }.take(40)
    }

    suspend fun askIqMentor(
        subject: WbbseSubject,
        chapterFilter: String?,
        userQuery: String,
        attachedBitmap: Bitmap?,
        masterNotes: List<MasterDataEntity>,
        universalApiEnabled: Boolean,
        universalApiKey: String,
        universalApiBaseUrl: String,
        universalApiModelName: String
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        val chapterContext = chapterFilter ?: "সম্পূর্ণ ${subject.bengaliName} সিলেবাস"
        val rolePrompt = """
            You are "IQ Mentor", an expert WBBSE Class 10 Madhyamik teacher.
            Subject: ${subject.bengaliName} (${subject.englishName})
            Chapter Focus: $chapterContext
            Explain clearly step-by-step in simple Bengali (or English for English subject), highlight board-exam full-mark keywords, and if an image of a handwritten answer or textbook page is attached, check it thoroughly with corrections.
        """.trimIndent()

        // 1. Try Universal All-Rounder API if enabled & configured
        if (universalApiEnabled && universalApiKey.isNotBlank()) {
            val universalReply = runCatching {
                withTimeout(40_000L) {
                    callUniversalOpenAiCompatible(
                        baseUrl = universalApiBaseUrl,
                        apiKey = universalApiKey,
                        modelName = universalApiModelName,
                        systemPrompt = rolePrompt,
                        userPrompt = userQuery,
                        bitmap = attachedBitmap
                    )
                }
            }.getOrNull()
            if (!universalReply.isNullOrBlank()) {
                return@withContext MathUnicodeFormatter.format(universalReply) to "🌐 Universal All-Rounder API"
            }
        }

        // 2. Try MultiProviderOnlineAiClient (Gemini / OpenAI / Claude / OpenRouter keys)
        if (OnlineApiKeyStore.hasActiveApiKey()) {
            val multiReply = runCatching {
                withTimeout(45_000L) {
                    MultiProviderOnlineAiClient.generateText(
                        userPrompt = "Subject: ${subject.bengaliName} | Chapter: $chapterContext\nStudent Question: $userQuery",
                        roleInstruction = rolePrompt,
                        images = if (attachedBitmap != null) listOf(attachedBitmap) else emptyList(),
                        temperature = 0.3,
                        maxTokens = 2048,
                        rawUserQueryForPreFilter = userQuery
                    )
                }
            }.getOrNull()
            if (!multiReply.isNullOrBlank()) {
                return@withContext MathUnicodeFormatter.format(multiReply) to "🌐 ${MultiProviderOnlineAiClient.activeProviderLabel()}"
            }
        }

        // 3. Offline WBBSE Syllabus Fallback
        val tokens = userQuery.lowercase().split(Regex("""[\s,?।!]+""")).filter { it.length >= 2 }
        val matchingNote = masterNotes
            .filter { it.subjectId == subject.id }
            .maxByOrNull { mn ->
                val haystack = "${mn.chapterName} ${mn.topicTitle} ${mn.keywords} ${mn.content}".lowercase()
                tokens.count { haystack.contains(it) }
            }

        val offlineReply = buildString {
            appendLine("⚡ অফলাইন WBBSE IQ Mentor (${subject.bengaliName}):")
            if (attachedBitmap != null) {
                appendLine("📷 তোমার খাতার ছবি যুক্ত হয়েছে। সরাসরি ছবি পড়তে 'মডেল' ট্যাবে অনলাইন API Key চালু করো; আপাতত এই অধ্যায়ের বোর্ড রুব্রিক নিচে দেওয়া হলো:")
                appendLine()
            }
            if (matchingNote != null && tokens.any {
                    "${matchingNote.topicTitle} ${matchingNote.keywords} ${matchingNote.content}".contains(it, ignoreCase = true)
                }
            ) {
                appendLine("📘 প্রাসঙ্গিক অধ্যায়: ${matchingNote.chapterName} — ${matchingNote.topicTitle}")
                appendLine(matchingNote.content)
                if (matchingNote.keyFormulaOrFact.isNotBlank()) {
                    appendLine()
                    appendLine("🔑 মূল সূত্র/তথ্য: ${matchingNote.keyFormulaOrFact}")
                }
                appendLine()
                append("💡 বোর্ড টিপস: ${matchingNote.examTip.ifBlank { "মূল শব্দগুলো আন্ডারলাইন করে পয়েন্ট আকারে লিখবে।" }}")
            } else {
                val chapterSummary = buildSmartReadingSections(subject, chapterFilter, masterNotes).firstOrNull()
                if (chapterSummary != null) {
                    appendLine("📖 ${chapterSummary.chapter}:")
                    appendLine(chapterSummary.summaryBn)
                    appendLine()
                    append("💡 পরীক্ষায় টিপস: ${chapterSummary.examTipBn}")
                } else {
                    append("‘$chapterContext’ বিষয়ে তোমার প্রশ্নটি আরও স্পষ্ট করে লেখো বা 'মডেল' ট্যাবে Universal/Gemini API Key যুক্ত করে লাইভ AI সমাধান পাও।")
                }
            }
        }
        MathUnicodeFormatter.format(offlineReply) to "⚡ অফলাইন WBBSE গাইড"
    }

    private fun callUniversalOpenAiCompatible(
        baseUrl: String,
        apiKey: String,
        modelName: String,
        systemPrompt: String,
        userPrompt: String,
        bitmap: Bitmap?
    ): String? {
        val cleanBase = baseUrl.trim().trimEnd('/').ifBlank { "https://api.openai.com/v1" }
        val endpoint = if (cleanBase.endsWith("/chat/completions")) cleanBase else "$cleanBase/chat/completions"
        val resolvedModel = modelName.trim().ifBlank { "gpt-4o-mini" }

        val userContent: Any = if (bitmap != null) {
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
            val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            JSONArray().apply {
                put(JSONObject().apply {
                    put("type", "text")
                    put("text", userPrompt)
                })
                put(JSONObject().apply {
                    put("type", "image_url")
                    put("image_url", JSONObject().apply {
                        put("url", "data:image/jpeg;base64,$b64")
                    })
                })
            }
        } else {
            userPrompt
        }

        val payload = JSONObject().apply {
            put("model", resolvedModel)
            put("temperature", 0.3)
            put("max_tokens", 1600)
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", systemPrompt)
                })
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", userContent)
                })
            })
        }

        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 30_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer ${apiKey.trim()}")
        }
        return try {
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
            }
            if (conn.responseCode in 200..299) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val choices = JSONObject(body).optJSONArray("choices")
                choices?.optJSONObject(0)?.optJSONObject("message")?.optString("content")?.trim()
            } else {
                null
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun normalizeKey(text: String): String =
        text.lowercase().replace(Regex("""[^a-z0-9\u0980-\u09ff]+"""), "")
}
