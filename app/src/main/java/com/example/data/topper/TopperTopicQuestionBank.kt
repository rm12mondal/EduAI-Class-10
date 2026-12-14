package com.example.data.topper

import com.example.data.exam.ShortMasterLocalBank
import com.example.data.exam.ShortMasterSyllabusFallback
import com.example.data.exam.WbbseExamBank
import com.example.data.master.WbbseCategoryQuestionEngine
import com.example.model.OnlineExamQuestionType
import com.example.model.ShortMasterQuestionKind
import com.example.model.TopperInlineQuestionFilter
import com.example.model.TopperQuestion
import com.example.model.TopperSectionType
import com.example.model.TopperSubjectTrack
import com.example.model.WbbseMarkDistribution
import com.example.model.WbbseSubject

/**
 * Curated topic-specific WBBSE Class 10 question pools for the 5 new Madhyamik subject pills
 * (বাংলা ব্যাকরণ, বঙ্গানুবাদ ও রচনা, English Grammar, Seen ও Unseen, Paragraph ও Writing)
 * plus high-volume chapter-wise LAQ / SAQ / MCQ expanders so every Topper mode has 25+
 * preloaded questions and every inline generator (20–60 questions) delivers zero-repeat sets offline.
 */
object TopperTopicQuestionBank {

    fun getTrendSummaryForNewTracks(track: TopperSubjectTrack): String = when (track) {
        TopperSubjectTrack.BENGALI_GRAMMAR ->
            "WBBSE বাংলা ব্যাকরণ ট্রেন্ড: কারক-অকারক (৪), সমাস ও ব্যাসবাক্য (৪), বাক্য পরিবর্তন (৪) ও বাচ্য পরিবর্তন (৪) — মোট ১৬ নম্বর শতভাগ স্কোরিং!"
        TopperSubjectTrack.BENGALI_WRITING ->
            "WBBSE নির্মিতি ট্রেন্ড: কাল্পনিক সংলাপ বা সংবাদ প্রতিবেদন (৫ নম্বর, ১৫০ শব্দ) এবং প্রবন্ধ রচনা (১০ নম্বর, ৪০০ শব্দ)।"
        TopperSubjectTrack.ENGLISH_GRAMMAR ->
            "WBBSE English Grammar Trend: Correct Verb/Tense (3), Articles & Prepositions (3), Voice/Narration/Joining (3) & Phrasal Verbs (3)."
        TopperSubjectTrack.ENGLISH_UNSEEN ->
            "WBBSE Unseen Trend (20 Marks): Unseen Current-Affairs/Report Passage with MCQ (6), True/False + Supporting Statement (2×3=6) & Wh-SAQ (2×4=8)."
        TopperSubjectTrack.ENGLISH_WRITING ->
            "WBBSE Writing Trend (30 Marks = 10×3): Paragraph, School Notice, Editorial/Personal Letter, Newspaper Report, Story, Biography & Process — 2 marks strictly for Format!"
        else -> track.examCategory.blueprintSummaryBn
    }

    fun getTopicTwistedQuestions(track: TopperSubjectTrack): List<TopperQuestion> = when (track) {
        TopperSubjectTrack.BENGALI_GRAMMAR -> bengaliGrammarPool().filter { it.isTwisted }.ifEmpty { bengaliGrammarPool().take(5) }
        TopperSubjectTrack.BENGALI_WRITING -> bengaliWritingPool().filter { it.isTwisted }.ifEmpty { bengaliWritingPool().take(5) }
        TopperSubjectTrack.ENGLISH_GRAMMAR -> englishGrammarPool().filter { it.isTwisted }.ifEmpty { englishGrammarPool().take(5) }
        TopperSubjectTrack.ENGLISH_UNSEEN -> englishSeenUnseenPool().filter { it.isTwisted }.ifEmpty { englishSeenUnseenPool().take(5) }
        TopperSubjectTrack.ENGLISH_WRITING -> englishWritingPool().filter { it.isTwisted }.ifEmpty { englishWritingPool().take(5) }
        else -> WbbseCategoryQuestionEngine.buildTopperQuestions(
            category = track.examCategory,
            filter = TopperInlineQuestionFilter.MIXED,
            count = 12,
            twistedPreferred = true
        )
    }

    fun getTopicPool(track: TopperSubjectTrack): List<TopperQuestion> = when (track) {
        TopperSubjectTrack.BENGALI_GRAMMAR -> bengaliGrammarPool()
        TopperSubjectTrack.BENGALI_WRITING -> bengaliWritingPool()
        TopperSubjectTrack.ENGLISH_GRAMMAR -> englishGrammarPool()
        TopperSubjectTrack.ENGLISH_UNSEEN -> englishSeenUnseenPool()
        TopperSubjectTrack.ENGLISH_WRITING -> englishWritingPool()
        TopperSubjectTrack.BENGALI_KONI -> koniSpecialPool()
        TopperSubjectTrack.BENGALI_PRABANDHA,
        TopperSubjectTrack.BENGALI_SIRAJ,
        TopperSubjectTrack.BENGALI_BONGANUBAD,
        TopperSubjectTrack.ENGLISH_VOCABULARY ->
            WbbseCategoryQuestionEngine.buildTopperQuestions(
                category = track.examCategory,
                filter = TopperInlineQuestionFilter.MIXED,
                count = 30
            )
        else -> extraTrackBroadAndTwistedPool(track)
    }

    /**
     * Builds up to [targetCount] distinct, WBBSE-mark-authentic LAQs for any [track] by combining
     * curated Broad questions, WbbseExamBank LAQs, and chapter-level board problems.
     */
    fun getExpandedLaqPool(track: TopperSubjectTrack, targetCount: Int): List<TopperQuestion> {
        val subj = track.linkedSubject
        val result = LinkedHashMap<String, TopperQuestion>()

        fun addIfNew(q: TopperQuestion) {
            val key = q.questionText.trim().lowercase()
            if (key.isNotBlank() && !result.containsKey(key)) {
                result[key] = q
            }
        }

        // 1. Track-specific Broad / Special questions
        getTopicPool(track)
            .filter { it.section == TopperSectionType.SECTION_D_BROAD || it.section == TopperSectionType.SECTION_E_SPECIAL }
            .forEach(::addIfNew)

        // 2. TopperQuestionBank twisted broads + extra curated broads
        extraTrackBroadAndTwistedPool(track)
            .filter { it.section == TopperSectionType.SECTION_D_BROAD || it.section == TopperSectionType.SECTION_E_SPECIAL }
            .forEach(::addIfNew)

        // 3. WbbseExamBank verified Long Questions
        WbbseExamBank.getLongQuestions(subj).forEach { lq ->
            val enforcedMarks = WbbseMarkDistribution.enforceMarks(
                rawMarks = lq.maxMarks,
                subject = subj,
                type = OnlineExamQuestionType.LAQ,
                questionText = lq.question
            )
            addIfNew(
                TopperQuestion(
                    id = "exp_laq_${track.id}_${lq.id}",
                    section = TopperSectionType.SECTION_D_BROAD,
                    marks = enforcedMarks,
                    chapter = subj.bengaliName,
                    questionText = lq.question,
                    isTwisted = false,
                    modelAnswer = lq.modelOutline,
                    presentationTip = "$enforcedMarks নম্বরের বোর্ড প্রশ্নে ভূমিকা, উপশিরোনাম ও মূল কীওয়ার্ড আন্ডারলাইন করবে।",
                    keyTerms = lq.keyTerms
                )
            )
        }

        // 4. Synthesize chapter-wise board LAQ prompts from official WBBSE syllabus & core concepts
        if (result.size < targetCount) {
            val laqMarks = WbbseMarkDistribution.getSpec(subj, OnlineExamQuestionType.LAQ).defaultMarks
            val analyticalMarks = WbbseMarkDistribution.getSpec(subj, OnlineExamQuestionType.ANALYTICAL).defaultMarks
            val chapters = ShortMasterSyllabusFallback.officialChapters(subj)
            val concepts = ShortMasterSyllabusFallback.coreConceptsForSubject(subj)

            chapters.forEachIndexed { idx, chapterName ->
                if (result.size >= targetCount + 12) return@forEachIndexed
                val qText = buildChapterBoardLaqPrompt(track, subj, chapterName, idx, laqMarks)
                val marks = when {
                    subj == WbbseSubject.HISTORY && idx % 3 == 2 -> analyticalMarks // 4m analytical mix with 8m LAQ
                    subj == WbbseSubject.GEOGRAPHY && idx % 3 == 2 -> analyticalMarks // 3m explanatory mix with 5m LAQ
                    subj == WbbseSubject.BENGALI && chapterName.contains("প্রবন্ধ") -> 10
                    else -> laqMarks
                }
                val section = if ((subj == WbbseSubject.HISTORY && marks == 4) || (subj == WbbseSubject.GEOGRAPHY && marks == 3)) {
                    TopperSectionType.SECTION_C_SAQ_2M
                } else {
                    TopperSectionType.SECTION_D_BROAD
                }
                addIfNew(
                    TopperQuestion(
                        id = "syn_laq_${track.id}_c$idx",
                        section = section,
                        marks = marks,
                        chapter = chapterName,
                        questionText = qText,
                        isTwisted = idx % 3 == 0,
                        simpleMeaningBn = if (idx % 3 == 0) "$chapterName অধ্যায়ের মূল বিষয়বস্তু ও বোর্ড-মুখী বিশ্লেষণ পয়েন্ট আকারে লেখো।" else "",
                        modelAnswer = buildChapterModelOutline(subj, chapterName, marks),
                        presentationTip = "$marks নম্বরের WBBSE উত্তরে পরিষ্কার পয়েন্ট, মূল কীওয়ার্ড আন্ডারলাইন ও প্রয়োজনীয় চিত্র/উদাহরণ দেবে।",
                        keyTerms = listOf(chapterName.substringAfter(":").trim().take(20))
                    )
                )
            }

            concepts.forEachIndexed { idx, c ->
                if (result.size >= targetCount + 10) return@forEachIndexed
                val marks = laqMarks
                val qText = if (subj == WbbseSubject.ENGLISH) {
                    "Discuss the significance of '${c.topic}' from '${c.chapter}' with clear textual examples and WBBSE exam points."
                } else {
                    "‘${c.chapter}’ অধ্যায়ের আলোকে ‘${c.topic}’ প্রসঙ্গটি উদাহরণ ও তাৎপর্যসহ বিশদভাবে ব্যাখ্যা করো। ($marks নম্বর)"
                }
                addIfNew(
                    TopperQuestion(
                        id = "syn_conc_${track.id}_$idx",
                        section = TopperSectionType.SECTION_D_BROAD,
                        marks = marks,
                        chapter = c.chapter,
                        questionText = qText,
                        isTwisted = idx % 2 == 1,
                        simpleMeaningBn = if (idx % 2 == 1) "${c.topic}-এর মূল ধারণা ও বোর্ড পরীক্ষার পয়েন্টগুলো গুছিয়ে লেখো।" else "",
                        modelAnswer = "• ভূমিকা: ${c.chapter} অধ্যায়ে ${c.topic} একটি অত্যন্ত গুরুত্বপূর্ণ বিষয়।\n• মূল ব্যাখ্যা: ${c.fact}।\n• প্রধান উত্তর সূত্র: ${c.shortAnswer}।\n• উপসংহার: মাধ্যমিক পরীক্ষায় মূল শব্দ (${c.keywords.joinToString(", ")}) উল্লেখ করে উত্তর সমাপ্ত করবে।",
                        presentationTip = "${c.keywords.joinToString(", ")} শব্দগুলি অবশ্যই আন্ডারলাইন করবে।",
                        keyTerms = c.keywords
                    )
                )
            }
        }

        // 5. If still below targetCount for specialized Writing/Grammar tracks, add high-variety prompts
        if (result.size < targetCount) {
            generateOverflowTopicLaqs(track, targetCount - result.size + 6).forEach(::addIfNew)
        }

        return result.values.toList()
    }

    /**
     * Builds up to [targetCount] distinct MCQs for any [track].
     */
    fun getExpandedMcqPool(track: TopperSubjectTrack, targetCount: Int): List<TopperQuestion> {
        val subj = track.linkedSubject
        val result = LinkedHashMap<String, TopperQuestion>()

        fun addIfNew(q: TopperQuestion) {
            if (q.section != TopperSectionType.SECTION_A_MCQ || q.options.size < 2) return
            val key = q.questionText.trim().lowercase()
            if (key.isNotBlank() && !result.containsKey(key)) result[key] = q
        }

        getTopicPool(track).filter { it.section == TopperSectionType.SECTION_A_MCQ }.forEach(::addIfNew)
        extraTrackBroadAndTwistedPool(track).filter { it.section == TopperSectionType.SECTION_A_MCQ }.forEach(::addIfNew)

        WbbseExamBank.getMcqs(subj).forEach { mcq ->
            addIfNew(
                TopperQuestion(
                    id = "${track.id}_${mcq.id}",
                    section = TopperSectionType.SECTION_A_MCQ,
                    marks = 1,
                    chapter = subj.bengaliName,
                    questionText = mcq.question,
                    options = mcq.options,
                    correctOptionIndex = mcq.correctIndex,
                    isTwisted = false,
                    modelAnswer = "${mcq.options.getOrElse(mcq.correctIndex) { "" }} — ${mcq.explanation}",
                    presentationTip = "সঠিক অপশন নম্বর ও পূর্ণ উত্তর পরিষ্কারভাবে লিখবে।",
                    keyTerms = listOf(mcq.options.getOrElse(mcq.correctIndex) { "" })
                )
            )
        }

        val expandedShortMaster = ShortMasterLocalBank.getExpandedSubjectBank(subj, (targetCount * 2).coerceAtLeast(120))
        expandedShortMaster
            .filter { it.kind == ShortMasterQuestionKind.MCQ }
            .filter { q ->
                when (track) {
                    TopperSubjectTrack.BENGALI_GRAMMAR ->
                        q.chapter.contains("ব্যাকরণ") || q.questionText.contains("কারক") ||
                            q.questionText.contains("সমাস") || q.questionText.contains("বাক্য") ||
                            q.questionText.contains("বাচ্য")
                    TopperSubjectTrack.BENGALI_KONI ->
                        q.chapter.contains("কোনি") || q.questionText.contains("কোনি") ||
                            q.questionText.contains("ক্ষিতীশ") || q.questionText.contains("লীলাবতী")
                    TopperSubjectTrack.ENGLISH_GRAMMAR ->
                        q.chapter.contains("Grammar", ignoreCase = true) ||
                            q.questionText.contains("voice", ignoreCase = true) ||
                            q.questionText.contains("phrasal", ignoreCase = true) ||
                            q.questionText.contains("indirect", ignoreCase = true) ||
                            q.questionText.contains("article", ignoreCase = true)
                    else -> true
                }
            }
            .forEach { sm ->
                addIfNew(
                    TopperQuestion(
                        id = "sm_${track.id}_${sm.id}",
                        section = TopperSectionType.SECTION_A_MCQ,
                        marks = 1,
                        chapter = sm.chapter,
                        questionText = sm.questionText,
                        options = sm.options,
                        correctOptionIndex = sm.correctOptionIndex,
                        isTwisted = false,
                        modelAnswer = "${sm.idealAnswer} — ${sm.explanation}",
                        presentationTip = "MCQ-তে প্রশ্ন ভালোভাবে পড়ে তবেই সঠিক বিকল্পটি বেছে নেবে।",
                        keyTerms = listOf(sm.idealAnswer)
                    )
                )
            }

        // Fallback supplement if a narrow track still needs more MCQs to hit 60
        if (result.size < targetCount) {
            expandedShortMaster.filter { it.kind == ShortMasterQuestionKind.MCQ }.forEach { sm ->
                if (result.size >= targetCount) return@forEach
                addIfNew(
                    TopperQuestion(
                        id = "smf_${track.id}_${sm.id}",
                        section = TopperSectionType.SECTION_A_MCQ,
                        marks = 1,
                        chapter = sm.chapter,
                        questionText = sm.questionText,
                        options = sm.options,
                        correctOptionIndex = sm.correctOptionIndex,
                        isTwisted = false,
                        modelAnswer = "${sm.idealAnswer} — ${sm.explanation}",
                        presentationTip = "সঠিক অপশন চিহ্নিত করো।",
                        keyTerms = listOf(sm.idealAnswer)
                    )
                )
            }
        }

        return result.values.toList()
    }

    /**
     * Builds up to [targetCount] distinct SAQs (1/2/3m authentic per [WbbseMarkDistribution]) for any [track].
     */
    fun getExpandedSaqPool(track: TopperSubjectTrack, targetCount: Int): List<TopperQuestion> {
        val subj = track.linkedSubject
        val result = LinkedHashMap<String, TopperQuestion>()

        fun addIfNew(q: TopperQuestion) {
            if (q.section != TopperSectionType.SECTION_B_VSAQ && q.section != TopperSectionType.SECTION_C_SAQ_2M) return
            val key = q.questionText.trim().lowercase()
            if (key.isNotBlank() && !result.containsKey(key)) result[key] = q
        }

        getTopicPool(track)
            .filter { it.section == TopperSectionType.SECTION_B_VSAQ || it.section == TopperSectionType.SECTION_C_SAQ_2M }
            .forEach(::addIfNew)

        extraTrackBroadAndTwistedPool(track)
            .filter { it.section == TopperSectionType.SECTION_B_VSAQ || it.section == TopperSectionType.SECTION_C_SAQ_2M }
            .forEach(::addIfNew)

        WbbseExamBank.getSaqs(subj).forEach { saq ->
            val marks = WbbseMarkDistribution.enforceMarks(saq.maxMarks, subj, OnlineExamQuestionType.SAQ, saq.question)
            addIfNew(
                TopperQuestion(
                    id = "${track.id}_${saq.id}",
                    section = if (marks == 1) TopperSectionType.SECTION_B_VSAQ else TopperSectionType.SECTION_C_SAQ_2M,
                    marks = marks,
                    chapter = subj.bengaliName,
                    questionText = saq.question,
                    isTwisted = false,
                    modelAnswer = saq.modelAnswer,
                    presentationTip = "${marks} নম্বরের প্রশ্নে সংক্ষিপ্ত ও নির্ভুল কীওয়ার্ডসহ উত্তর লেখো।",
                    keyTerms = saq.keyTerms
                )
            )
        }

        val expandedShortMaster = ShortMasterLocalBank.getExpandedSubjectBank(subj, (targetCount * 2).coerceAtLeast(120))
        expandedShortMaster
            .filter { it.kind == ShortMasterQuestionKind.SAQ }
            .forEach { sm ->
                if (result.size >= targetCount + 10) return@forEach
                val marks = WbbseMarkDistribution.enforceMarks(1, subj, OnlineExamQuestionType.SAQ, sm.questionText)
                addIfNew(
                    TopperQuestion(
                        id = "sms_${track.id}_${sm.id}",
                        section = if (marks == 1) TopperSectionType.SECTION_B_VSAQ else TopperSectionType.SECTION_C_SAQ_2M,
                        marks = marks,
                        chapter = sm.chapter,
                        questionText = sm.questionText,
                        isTwisted = false,
                        modelAnswer = "${sm.idealAnswer}${if (sm.explanation.isNotBlank()) " (${sm.explanation})" else ""}",
                        presentationTip = "অতি-সংক্ষিপ্ত উত্তরে সম্পূর্ণ বাক্যে বা মূল শব্দ বোল্ড করে উত্তর লিখবে।",
                        keyTerms = sm.matchKeywords.ifEmpty { listOf(sm.idealAnswer) }
                    )
                )
            }

        return result.values.toList()
    }

    private fun buildChapterBoardLaqPrompt(
        track: TopperSubjectTrack,
        subj: WbbseSubject,
        chapterName: String,
        idx: Int,
        laqMarks: Int
    ): String = when (subj) {
        WbbseSubject.BENGALI -> when (track) {
            TopperSubjectTrack.BENGALI_WRITING -> "‘$chapterName’ প্রসঙ্গ অবলম্বনে একটি প্রবন্ধ রচনা বা কাল্পনিক সংলাপ ও প্রতিবেদন লেখো।"
            else -> "‘$chapterName’ থেকে লেখকের মূল বক্তব্য, প্রধান চরিত্র ও নামকরণের সার্থকতা বিশ্লেষণ করো। ($laqMarks নম্বর)"
        }
        WbbseSubject.ENGLISH -> when (track) {
            TopperSubjectTrack.ENGLISH_WRITING -> "Draft a standard Madhyamik Writing Task (Paragraph / Notice / Letter / Report) linked to the theme of '$chapterName'. (10 Marks)"
            else -> "Analyze the central theme, character development, and textual turning points of '$chapterName' with WBBSE exam points."
        }
        WbbseSubject.MATHEMATICS -> "‘$chapterName’ অধ্যায়ের গুরুত্বপূর্ণ সূত্র/উপপাদ্য বিবৃত ও প্রমাণ করে একটি মাধ্যমিক মানের প্রয়োগমূলক সমস্যা সমাধান করো।"
        WbbseSubject.PHYSICAL_SCIENCE -> "‘$chapterName’ অধ্যায়ের প্রধান সূত্র বা রাসায়নিক বিক্রিয়া সমীকরণসহ ব্যাখ্যা করো ও একটি গাণিতিক প্রয়োগ দেখাও। (৩ নম্বর)"
        WbbseSubject.LIFE_SCIENCE -> "‘$chapterName’ অধ্যায়ের সচিত্র বিবরণ (৩+২ বিভাজনে) পয়েন্টসহ লেখো এবং গুরুত্বপূর্ণ জৈবিক তাৎপর্য উল্লেখ করো। (৫ নম্বর)"
        WbbseSubject.HISTORY -> if (idx % 3 == 2) {
            "‘$chapterName’ অধ্যায়ের অন্যতম ঐতিহাসিক ঘটনার কারণ ও গুরুত্ব বিশ্লেষণ করো। (৪ নম্বর)"
        } else {
            "‘$chapterName’ অধ্যায়ের ঐতিহাসিক পটভূমি, বৈশিষ্ট্য, বিস্তার ও দীর্ঘমেয়াদি ফলাফল আলোচনা করো। (৮ নম্বর)"
        }
        WbbseSubject.GEOGRAPHY -> if (idx % 3 == 2) {
            "‘$chapterName’ অধ্যায়ের একটি গুরুত্বপূর্ণ ভৌগোলিক পার্থক্য বা কারণ যুক্তিসহ ব্যাখ্যা করো। (৩ নম্বর)"
        } else {
            "‘$chapterName’ অধ্যায়ের সচিত্র বিবরণ ও ভারতীয় উদাহরণসহ ৫ নম্বরের রচনাধর্মী উত্তর লেখো। (৫ নম্বর)"
        }
    }

    private fun buildChapterModelOutline(subj: WbbseSubject, chapterName: String, marks: Int): String = when (subj) {
        WbbseSubject.ENGLISH -> "• Introduction & Context ($chapterName)\n• 3–4 structured analytical points / format sections\n• Textual keywords & grammatical precision\n• Crisp concluding takeaway ($marks Marks rubric)."
        WbbseSubject.HISTORY -> "• ভূমিকা ও ঐতিহাসিক পটভূমি ($chapterName)\n• মূল ঘটনাপ্রবাহ ও তারিখ/নেতৃত্ব (৪–৬টি বোল্ড উপশিরোনাম)\n• ঐতিহাসিক গুরুত্ব ও ফলাফল\n• উপসংহার ($marks নম্বর WBBSE রুব্রিক)।"
        WbbseSubject.GEOGRAPHY -> "• সংজ্ঞা ও উৎপত্তি ($chapterName)\n• প্রধান বৈশিষ্ট্য / সৃষ্ট ভূমিরূপ / কারণ\n• চিহ্নিত পেন্সিল রেখাচিত্র (Diagram)\n• ভারতের প্রকৃত উদাহরণ ($marks নম্বর)।"
        WbbseSubject.PHYSICAL_SCIENCE -> "• মূল সূত্র / নীতি / বিক্রিয়ার শর্ত ($chapterName)\n• সমতাবিধানযুক্ত রাসায়নিক সমীকরণ বা রশ্মিচিত্র\n• SI/CGS এককসহ গাণিতিক সমাধান ($marks নম্বর)।"
        WbbseSubject.LIFE_SCIENCE -> "• মূল ধারণা ও সংজ্ঞা ($chapterName)\n• পরিষ্কার পেন্সিল চিত্র ও অন্তত ৪টি ডানদিকে চিহ্নিত অংশ\n• ৩+২ নম্বর বিভাজনে পয়েন্টভিত্তিক জৈবিক কাজ ($marks নম্বর)।"
        else -> "• ভূমিকা ও প্রসঙ্গ ($chapterName)\n• মূল বিশ্লেষণ (ধাপে ধাপে পয়েন্ট ও উদাহরণ)\n• উপসংহার / সঠিক এককসহ চূড়ান্ত উত্তর ($marks নম্বর)।"
    }

    private fun generateOverflowTopicLaqs(track: TopperSubjectTrack, count: Int): List<TopperQuestion> {
        val topics = listOf(
            "বিজ্ঞান ও আধুনিক মানবসভ্যতা",
            "পরিবেশ দূষণ ও তার প্রতিকার",
            "ছাত্রজীবনে শৃঙ্খলা ও সমাজসেবা",
            "খেলাধুলা ও সুস্থ শরীর",
            "দৈনন্দিন জীবনে ইন্টারনেট ও শিক্ষা",
            "বই পড়া ও গ্রন্থাগারের প্রয়োজনীয়তা",
            "বাংলার উৎসব ও লোকসংস্কৃতি",
            "রক্তদান জীবনদান",
            "বন্যা ও প্রাকৃতিক বিপর্যয় মোকাবিলা",
            "নারীশিক্ষা ও সমাজের অগ্রগতি",
            "প্লাস্টিক বর্জন ও সবুজ পৃথিবী",
            "জল সংরক্ষণ ও ভবিষ্যৎ প্রজন্ম"
        )
        return (0 until count).map { i ->
            val topic = topics[i % topics.size]
            val variant = (i / topics.size) + 1
            if (track.linkedSubject == WbbseSubject.ENGLISH) {
                val format = listOf("Paragraph", "Editorial Letter", "School Notice", "Newspaper Report", "Story Writing", "Biography")[i % 6]
                TopperQuestion(
                    id = "ovf_laq_${track.id}_$i",
                    section = TopperSectionType.SECTION_E_SPECIAL,
                    marks = 10,
                    chapter = "English Writing — $format",
                    questionText = "Write a $format (120–150 words) on the topic: '$topic' (Set $variant) following official WBBSE Madhyamik format.",
                    isTwisted = i % 3 == 0,
                    simpleMeaningBn = if (i % 3 == 0) "$format-এর সঠিক WBBSE ফরম্যাট বজায় রেখে '$topic' বিষয়ে ১০ নম্বরের উত্তর লেখো।" else "",
                    modelAnswer = "• Proper Title / Heading / Date & Authority ($format Format — 2 Marks)\n• Clear Introductory Paragraph & Context\n• Supporting Facts, Examples & Solutions ($topic)\n• Concluding Appeal & Subscription / Signature (10 Marks).",
                    presentationTip = "WBBSE Writing-এ 2 marks ফরম্যাটে এবং 8 marks ভাষা ও বিষয়বস্তুতে থাকে। শব্দসীমা ১২০–১৫০ শব্দ।",
                    keyTerms = listOf(format.lowercase(), "format", "conclusion")
                )
            } else {
                val marks = WbbseMarkDistribution.getSpec(track.linkedSubject, OnlineExamQuestionType.LAQ).defaultMarks
                TopperQuestion(
                    id = "ovf_laq_${track.id}_$i",
                    section = TopperSectionType.SECTION_E_SPECIAL,
                    marks = marks,
                    chapter = track.shortPillLabel,
                    questionText = "‘$topic’ বিষয়ে মাধ্যমিক পরীক্ষামুখী বিশ্লেষণধর্মী রচনা / প্রতিবেদন / সংলাপ প্রস্তুত করো (সেট $variant)। ($marks নম্বর)",
                    isTwisted = i % 3 == 0,
                    simpleMeaningBn = if (i % 3 == 0) "‘$topic’ প্রসঙ্গে ভূমিকা, মূল কারণ ও সমাধান পয়েন্ট করে লেখো।" else "",
                    modelAnswer = "• ভূমিকা: $topic বর্তমান যুগের অত্যন্ত প্রাসঙ্গিক বিষয়।\n• মূল আলোচনা: পটভূমি, কারণ, প্রভাব ও বাস্তব উদাহরণ।\n• প্রতিকার ও করণীয়: সমাজ ও ছাত্রসমাজের ভূমিকা।\n• উপসংহার: একটি ইতিবাচক বার্তাসহ সমাপ্তি।",
                    presentationTip = "পরিষ্কার অনুচ্ছেদ, উদ্ধৃতি ও উপশিরোনাম ব্যবহার করলে পূর্ণ নম্বর পাওয়া সহজ।",
                    keyTerms = listOf("ভূমিকা", "প্রভাব", "সমাধান", "উপসংহার")
                )
            }
        }
    }

    // ==================== 1. বাংলা ব্যাকরণ (BENGALI_GRAMMAR) ====================
    private fun bengaliGrammarPool(): List<TopperQuestion> = listOf(
        TopperQuestion("bg_mcq_1", TopperSectionType.SECTION_A_MCQ, 1, "কারক ও অকারক", "‘শিক্ষক ছাত্রদের ব্যাকরণ পড়ান’—এখানে ‘ছাত্রদের’ পদটি কোন কারক?", listOf("কর্তৃকারক", "গৌণ কর্মকারক", "করণ কারক", "অধিকরণ কারক"), 1, true, "দ্বিকর্মক ক্রিয়ায় প্রাণিবাচক কর্ম (ছাত্রদের) হলো গৌণ কর্ম এবং বস্তুবাচক কর্ম (ব্যাকরণ) মুখ্য কর্ম।", "গৌণ কর্মকারকে ‘দের’ বিভক্তি।", "‘কাকে’ ও ‘কী’ দিয়ে প্রশ্ন করলে কর্ম পাওয়া যায়।", listOf("গৌণ কর্ম")),
        TopperQuestion("bg_mcq_2", TopperSectionType.SECTION_A_MCQ, 1, "কারক ও অকারক", "‘কলমটি ভালো লেখে’—এখানে ‘কলমটি’ কোন ধরনের কর্তা?", listOf("প্রযোজক কর্তা", "কর্মকর্তৃবাচ্যের কর্তা", "সাধন কর্তা / করণ-কর্তা", "ব্যতিহার কর্তা"), 2, true, "বস্তু বা যন্ত্রকে কর্তা হিসেবে ব্যবহার করলে তাকে সাধন বা করণ-কর্তা বলে।", "সাধন কর্তা (বা উপকরণ কর্তা)।", "কলম নিজে লিখতে পারে না, লিখনের যন্ত্র—তাই সাধন কর্তা।", listOf("সাধন কর্তা")),
        TopperQuestion("bg_mcq_3", TopperSectionType.SECTION_A_MCQ, 1, "কারক ও অকারক", "‘রাজায় রাজায় যুদ্ধ হয়’—‘রাজায় রাজায়’ কোন কর্তা?", listOf("সহযোগী কর্তা", "ব্যতিহার কর্তা", "নিরপেক্ষ কর্তা", "উহ্য কর্তা"), 1, false, "", "ব্যতিহার কর্তা (পারস্পরিক ক্রিয়া বিনিময়)।", "দুই পক্ষের মধ্যে একই ক্রিয়ার লড়াই বা বিনিময় বোঝালে ব্যতিহার কর্তা হয়।", listOf("ব্যতিহার")),
        TopperQuestion("bg_mcq_4", TopperSectionType.SECTION_A_MCQ, 1, "কারক ও অকারক", "‘তিলে তৈল আছে’ এবং ‘তিলে তৈল হয়’—দ্বিতীয় বাক্যে ‘তিলে’ কোন কারক?", listOf("অধিকরণ, অপাদান", "অপাদান কারক", "করণ কারক", "সম্বন্ধ পদ"), 1, true, "‘আছে’ বোঝালে আধার অর্থাৎ অধিকরণ, কিন্তু ‘হয়/উৎপন্ন হয়’ বোঝালে অপাদান কারক!", "অপাদান কারকে ‘এ’ বিভক্তি।", "অপাদান বনাম অধিকরণের এই জোড়া প্রশ্নটি বোর্ডের অন্যতম প্রিয় ফাঁদ।", listOf("অপাদান")),
        TopperQuestion("bg_mcq_5", TopperSectionType.SECTION_A_MCQ, 1, "কারক ও অকারক", "‘মা শিশুকে চাঁদ দেখাচ্ছেন’—এখানে ‘মা’ কোন কর্তা?", listOf("প্রযোজ্য কর্তা", "প্রযোজক কর্তা", "সমধাতুজ কর্তা", "একশেষ দ্বন্দ্ব"), 1, false, "", "প্রযোজক কর্তা (অন্যকে দিয়ে কাজ করান)।", "যে করায় সে প্রযোজক (মা), যে করে সে প্রযোজ্য (শিশু)।", listOf("প্রযোজক")),
        TopperQuestion("bg_mcq_6", TopperSectionType.SECTION_A_MCQ, 1, "সমাস", "‘নদীমাতৃক’ পদটির সঠিক ব্যাসবাক্য ও সমাস কোনটি?", listOf("নদী ও মাতা = দ্বন্দ্ব", "নদী মাতা যার = বহুব্রীহি", "নদীর মাতা = তৎপুরুষ", "নদী রূপ মাতা = রূপক কর্মধারয়"), 1, true, "যে দেশের নদীই মাতার মতো—তৃতীয় অর্থ (দেশ) প্রধান বলে বহুব্রীহি সমাস।", "নদী মাতা যার = নদীমাতৃক (বহুব্রীহি সমাস)।", "অন্য অর্থ (যেমন বাংলাদেশ/দেশ) বোঝালে বহুব্রীহি হয়।", listOf("বহুব্রীহি")),
        TopperQuestion("bg_mcq_7", TopperSectionType.SECTION_A_MCQ, 1, "সমাস", "‘মনমাঝি’ কোন সমাসের উদাহরণ?", listOf("উপমান কর্মধারয়", "উপমিত কর্মধারয়", "রূপক কর্মধারয়", "মধ্যপদলোপী কর্মধারয়"), 2, false, "", "মন রূপ মাঝি = মনমাঝি (রূপক কর্মধারয়)।", "অবস্তু বা বিমূর্ত ‘মন’-এর ওপর বাস্তব ‘মাঝি’-র অভেদ কল্পনা = রূপক।", listOf("রূপক কর্মধারয়")),
        TopperQuestion("bg_mcq_8", TopperSectionType.SECTION_A_MCQ, 1, "সমাস", "‘তুষারশুভ্র’ পদটির সঠিক সমাস কী?", listOf("উপমান কর্মধারয়", "উপমিত কর্মধারয়", "রূপক কর্মধারয়", "পঞ্চমী তৎপুরুষ"), 0, false, "", "তুষারের ন্যায় শুভ্র = তুষারশুভ্র (উপমান কর্মধারয়)।", "বিশেষ্য + সাধারণ ধর্ম (বিশেষণ) = উপমান কর্মধারয়।", listOf("উপমান")),
        TopperQuestion("bg_mcq_9", TopperSectionType.SECTION_A_MCQ, 1, "সমাস", "‘তেপান্তর’ কোন সমাসের উদাহরণ?", listOf("দ্বিগু সমাস", "তৎপুরুষ সমাস", "অব্যয়ীভাব সমাস", "নিত্য সমাস"), 0, false, "", "তিন প্রান্তরের সমাহার = তেপান্তর (দ্বিগু সমাস)।", "সমাহার অর্থ থাকলে দ্বিগু, আর অন্য অর্থ (যেমন দশানন) থাকলে সংখ্যাবাচক বহুব্রীহি।", listOf("দ্বিগু")),
        TopperQuestion("bg_mcq_10", TopperSectionType.SECTION_A_MCQ, 1, "সমাস", "‘যুগান্তর’ কোন সমাসের দৃষ্টান্ত?", listOf("অব্যয়ীভাব", "নিত্য সমাস", "কর্মধারয়", "তৎপুরুষ"), 1, true, "যে সমাসের প্রচলিত ব্যাসবাক্য হয় না, অন্য পদের সাহায্যে অর্থ বোঝাতে হয় তা নিত্য সমাস।", "অন্য যুগ = যুগান্তর (নিত্য সমাস)।", "গ্রামান্তর, দেশান্তর, যুগান্তর, কেবল দর্শন = দর্শনমাত্র — সব নিত্য সমাস।", listOf("নিত্য সমাস")),
        TopperQuestion("bg_mcq_11", TopperSectionType.SECTION_A_MCQ, 1, "বাক্য পরিবর্তন", "‘সত্য কথা বললে বিপদ কেটে যাবে’—বাক্যটিকে জটিল বাক্যে রূপান্তর করলে কোনটি ঠিক?", listOf("সত্য কথা বলো এবং বিপদ কাটবে।", "যদি সত্য কথা বলো, তবে বিপদ কেটে যাবে।", "সত্য কথা বলায় বিপদ কাটবে।", "মিথ্যা বললে বিপদ বাড়ে।"), 1, false, "", "যদি সত্য কথা বলো, তবে বিপদ কেটে যাবে।", "‘যদি... তবে’, ‘যে... সে’, ‘যখন... তখন’ সাপেক্ষ অব্যয় জটিল বাক্যের চাবিকাঠি।", listOf("যদি", "তবে")),
        TopperQuestion("bg_mcq_12", TopperSectionType.SECTION_A_MCQ, 1, "বাক্য পরিবর্তন", "অর্থের দিক থেকে ‘তুমি দীর্ঘজীবী হও’—কোন শ্রেণির বাক্য?", listOf("নির্দেশক বাক্য", "অনুজ্ঞাসূচক বাক্য", "প্রার্থনাসূচক বাক্য", "আবেগসূচক বাক্য"), 2, false, "", "প্রার্থনাসূচক বা ইচ্ছাসূচক বাক্য।", "আশীর্বাদ বা প্রার্থনা বোঝালে প্রার্থনাসূচক বাক্য হয়।", listOf("প্রার্থনাসূচক")),
        TopperQuestion("bg_mcq_13", TopperSectionType.SECTION_A_MCQ, 1, "বাচ্য পরিবর্তন", "‘দস্যুরা গ্রামে আগুন দিয়েছে’—এর কর্মবাচ্যের রূপ কোনটি?", listOf("দস্যুদের দ্বারা গ্রামে আগুন দেওয়া হয়েছে।", "দস্যুরা আগুন দেয়।", "গ্রামে আগুন লেগেছে।", "দস্যুদের গ্রামে যাওয়া হয়েছে।"), 0, false, "", "দস্যুদের দ্বারা গ্রামে আগুন দেওয়া হয়েছে।", "কর্মবাচ্যে কর্তায় ‘দ্বারা/কর্তৃক’ এবং ক্রিয়ায় ‘আ-কার + হওয়া’ রূপ ব্যবহৃত হয়।", listOf("দস্যুদের দ্বারা")),
        TopperQuestion("bg_mcq_14", TopperSectionType.SECTION_A_MCQ, 1, "বাচ্য পরিবর্তন", "কোন বাচ্যে ক্রিয়া সর্বদা নামপুরুষের একবচনে হয়?", listOf("কর্তৃবাচ্য", "কর্মবাচ্য", "ভাববাচ্য", "কোনোটিই নয়"), 2, true, "ভাববাচ্যে কর্তার প্রধান্য লুপ্ত হয়ে ক্রিয়ার ভাব প্রধান হয় ও ক্রিয়া সর্বদা প্রথম/নামপুরুষের হয়।", "ভাববাচ্য (যেমন: ‘আমার যাওয়া হবে না’)।", "অকর্মক ক্রিয়ার বাচ্য পরিবর্তন করলে সাধারণত ভাববাচ্য হয়।", listOf("ভাববাচ্য")),
        TopperQuestion("bg_mcq_15", TopperSectionType.SECTION_A_MCQ, 1, "কারক ও অকারক", "‘আকাশে চাঁদ উঠেছে’—এখানে ‘আকাশে’ কোন অধিকরণ?", listOf("কালাধিকরণ", "ঐকদেশিক আধার", "অভিব্যাপক আধার", "বৈষয়িক আধার"), 1, true, "বিশাল স্থানের একটি অংশে অবস্থান বোঝালে ঐকদেশিক আধার অধিকরণ হয়।", "ঐকদেশিক আধারাধিকরণ (কারণ চাঁদ আকাশের এক অংশে আছে)।", "সমগ্র অংশ জুড়ে থাকলে (‘তিলে তৈল আছে’) হয় অভিব্যাপক।", listOf("ঐকদেশিক")),
        TopperQuestion("bg_saq_1", TopperSectionType.SECTION_B_VSAQ, 1, "কারক ও অকারক", "শূন্য বিভক্তি কাকে বলে? একটি উদাহরণ দাও।", isTwisted = false, modelAnswer = "যে বিভক্তি শব্দের সঙ্গে যুক্ত হয়েও নিজে অপ্রকাশিত থাকে, তাকে শূন্য বিভক্তি বলে। যেমন: ‘ছেলেটি বই পড়ে’—এখানে ‘বই’ পদে শূন্য বিভক্তি।", presentationTip = "১ নম্বরে সংজ্ঞা ও ছোট উদাহরণ অবশ্যই দেবে।", keyTerms = listOf("অপ্রকাশিত", "শূন্য")),
        TopperQuestion("bg_saq_2", TopperSectionType.SECTION_B_VSAQ, 1, "কারক ও অকারক", "অকারক পদ কয়টি ও কী কী?", isTwisted = false, modelAnswer = "অকারক পদ দুটি: ১. সম্বন্ধ পদ (‘রামের ভাই’) এবং ২. সম্বোধন পদ (‘হে বন্ধু’) ।", presentationTip = "দুটি নামই স্পষ্টভাবে লিখবে।", keyTerms = listOf("সম্বন্ধ", "সম্বোধন")),
        TopperQuestion("bg_saq_3", TopperSectionType.SECTION_C_SAQ_2M, 3, "সমাস", "ব্যাসবাক্যসহ সমাস নির্ণয় করো: (ক) সিংহাসন (খ) অনুতাপ (গ) হাতাহাতি।", isTwisted = true, simpleMeaningBn = "তিনটি সমাসের ব্যাসবাক্য ভেঙে সঠিক শ্রেণি নাম লেখো।", modelAnswer = "(ক) সিংহ চিহ্নিত আসন = সিংহাসন (মধ্যপদলোপী কর্মধারয় সমাস)।\n(খ) তাপের পশ্চাৎ = অনুতাপ (অব্যয়ীভাব সমাস)।\n(গ) হাতে হাতে যে যুদ্ধ = হাতাহাতি (ব্যতিহার বহুব্রীহি সমাস)।", presentationTip = "প্রতিটি প্রশ্নে ‘ব্যাসবাক্য = সমস্তপদ (সমাসের নাম)’ ফরম্যাটে লিখলে পূর্ণ নম্বর পাবে।", keyTerms = listOf("মধ্যপদলোপী", "অব্যয়ীভাব", "ব্যতিহার বহুব্রীহি")),
        TopperQuestion("bg_saq_4", TopperSectionType.SECTION_C_SAQ_2M, 3, "বাক্য ও বাচ্য", "নির্দেশ অনুযায়ী রূপান্তর করো: (ক) সূর্য উঠলে অন্ধকার দূর হয় (যৌগিক বাক্যে) (খ) আমি আজ বাড়ি যাব (ভাববাচ্যে) (গ) সে পরীক্ষায় প্রথম হয়েছে, তাই সবাই খুশি (সরল বাক্যে)।", isTwisted = false, modelAnswer = "(ক) সূর্য ওঠে এবং অন্ধকার দূর হয়।\n(খ) আমার আজ বাড়ি যাওয়া হবে।\n(গ) সে পরীক্ষায় প্রথম হওয়ায় সবাই খুশি।", presentationTip = "বাক্যের কাল (Tense) পরিবর্তন না করে রূপান্তর করবে।", keyTerms = listOf("এবং", "আমার আজ", "প্রথম হওয়ায়")),
        TopperQuestion("bg_saq_5", TopperSectionType.SECTION_B_VSAQ, 1, "সমাস", "‘অলোপ সমাস’ কাকে বলে? উদাহরণ দাও।", isTwisted = false, modelAnswer = "যে সমাসে পূর্বপদের বিভক্তি লুপ্ত হয় না, তাকে অলোপ সমাস বলে। যেমন: ঘোড়ার গাড়ি (অলোপ তৎপুরুষ), হাতে ও পায়ে = হাতেপায়ে (অলোপ দ্বন্দ্ব)।", presentationTip = "‘বিভক্তি লোপ পায় না’ লিখলেই মূল নম্বর নিশ্চিত।", keyTerms = listOf("বিভক্তি", "লোপ", "ঘোড়ার গাড়ি")),
        TopperQuestion("bg_saq_6", TopperSectionType.SECTION_B_VSAQ, 1, "বাক্য পরিবর্তন", "বাক্যের ‘আসত্তি’ গুণটি কী?", isTwisted = false, modelAnswer = "বাক্যের অর্থ পরিষ্কারভাবে প্রকাশের জন্য পদগুলির সুশৃঙ্খল ও যথাযথ পদবিন্যাসকে আসত্তি বলে।", presentationTip = "সুশৃঙ্খল পদবিন্যাস বা নৈকট্য শব্দটি লিখবে।", keyTerms = listOf("পদবিন্যাস", "সুশৃঙ্খল")),
        TopperQuestion("bg_saq_7", TopperSectionType.SECTION_C_SAQ_2M, 3, "কারক ও অকারক", "নিম্নরেখ পদগুলির কারক ও বিভক্তি নির্ণয় করো: (ক) ‘পাগলে কিনা বলে’ (খ) ‘বিনা মেঘে বজ্রপাত’ (গ) ‘কান্নায় শোক কমে’।", isTwisted = true, simpleMeaningBn = "তিনটি জটিল উদাহরণের কারক ও বিভক্তি শনাক্ত করো।", modelAnswer = "(ক) ‘পাগলে’ — কর্তৃকারকে ‘এ’ বিভক্তি।\n(খ) ‘মেঘে’ — অপাদান কারকে ‘এ’ বিভক্তি (ব্যতিরেক/অভাব অর্থে)।\n(গ) ‘কান্নায়’ — করণ কারকে ‘য়’ বিভক্তি (কান্নার দ্বারা শোক কমে)।", presentationTip = "কারকের নাম ও বিভক্তি দুটিই আলাদাভাবে উল্লেখ করবে।", keyTerms = listOf("কর্তৃকারক", "অপাদান", "করণ")),
        TopperQuestion("bg_broad_1", TopperSectionType.SECTION_D_BROAD, 5, "বাংলা ব্যাকরণ পূর্ণাঙ্গ অনুশীলন", "একটি বিস্তারিত বিশ্লেষণ লেখো: (১) কর্মধারয় ও বহুব্রীহি সমাসের ৩টি পার্থক্য উদাহরণসহ (২) কর্তৃবাচ্য, কর্মবাচ্য ও ভাববাচ্যের গঠন-পার্থক্য। (৫ নম্বর)", isTwisted = false, modelAnswer = "• ১. কর্মধারয় বনাম বহুব্রীহি: কর্মধারয়ে পরপদ প্রধান (নীলপদ্ম), বহুব্রীহিতে তৃতীয় পদ প্রধান (দশানন)। কর্মধারয়ে ‘যে’/‘রূপ’/‘ন্যায়’ বসে, বহুব্রীহিতে ‘যার’/‘যাহাতে’ বসে।\n• ২. বাচ্যের পার্থক্য: কর্তৃবাচ্যে কর্তা ও ক্রিয়ার মিল (আমি লিখি), কর্মবাচ্যে ‘দ্বারা’ + কর্ম অনুযায়ী ক্রিয়া (আমার দ্বারা লিখিত হয়), ভাববাচ্যে ক্রিয়ার ভাব প্রধান (আমার লেখা হয়)।", presentationTip = "পার্থক্য ছক (Table) করে লিখলে ব্যাকরণে ৫/৫ পাওয়া যায়।", keyTerms = listOf("পরপদ", "তৃতীয় পদ", "কর্তৃবাচ্য", "কর্মবাচ্য", "ভাববাচ্য"))
    )

    // ==================== 2. বঙ্গানুবাদ ও রচনা (BENGALI_WRITING) ====================
    private fun bengaliWritingPool(): List<TopperQuestion> = listOf(
        TopperQuestion("bw_mcq_1", TopperSectionType.SECTION_A_MCQ, 1, "প্রতিবেদন ও সংলাপ", "সংবাদপত্রে প্রকাশিত প্রতিবেদনের অপরিহার্য প্রথম অংশ কোনটি?", listOf("উপসংহার", "শিরোনাম ও নিজস্ব সংবাদদাতা/তারিখ-স্থান", "প্রাপকের ঠিকানা", "সম্ভাষণ"), 1, false, "", "শিরোনাম (Headline) ও নিজস্ব সংবাদদাতা/স্থান-তারিখ।", "প্রতিবেদনে তারিখ ও স্থান না লিখলে ফরম্যাটের নম্বর কাটা যায়।", listOf("শিরোনাম", "সংবাদদাতা")),
        TopperQuestion("bw_mcq_2", TopperSectionType.SECTION_A_MCQ, 1, "বঙ্গানুবাদ", "‘Honesty is the best policy.’—এর যথাযথ বঙ্গানুবাদ কোনটি?", listOf("সততা একটি ভালো জিনিস।", "সততাই সর্বশ্রেষ্ঠ পন্থা।", "সৎ মানুষ সবাইকে ভালোবাসে।", "নীতিই সততার মূল।"), 1, false, "", "সততাই সর্বশ্রেষ্ঠ পন্থা।", "বঙ্গানুবাদে ভাবানুবাদ সহজ ও প্রাঞ্জল বাংলায় করতে হয়।", listOf("সর্বশ্রেষ্ঠ পন্থা")),
        TopperQuestion("bw_mcq_3", TopperSectionType.SECTION_A_MCQ, 1, "প্রবন্ধ রচনা", "WBBSE মাধ্যমিক প্রবন্ধ রচনার (১০ নম্বর) আদর্শ শব্দসীমা কত?", listOf("১০০ শব্দ", "১৫০ শব্দ", "প্রায় ৪০০ শব্দ", "৮০০ শব্দ"), 2, false, "", "প্রায় ৪০০ শব্দ (ভূমিকা, ৫–৬টি উপশিরোনাম ও উপসংহারসহ)।", "প্রবন্ধ রচনা ৪০০ শব্দের মধ্যে উপশিরোনাম দিয়ে সাজিয়ে লিখবে।", listOf("৪০০")),
        TopperQuestion("bw_mcq_4", TopperSectionType.SECTION_A_MCQ, 1, "বঙ্গানুবাদ", "‘Knowledge is power.’—সঠিক বঙ্গানুবাদ কী?", listOf("জ্ঞানই বল / শক্তি।", "শিক্ষা ক্ষমতা আনে।", "বই হলো শক্তি।", "জ্ঞানীরা শক্তিশালী।"), 0, false, "", "জ্ঞানই বল (বা জ্ঞানই শক্তি)।", "ইংরেজি প্রবাদের আক্ষরিকের বদলে প্রচলিত বাংলা রূপ দেবে।", listOf("জ্ঞানই")),
        TopperQuestion("bw_mcq_5", TopperSectionType.SECTION_A_MCQ, 1, "কাল্পনিক সংলাপ", "কাল্পনিক সংলাপ রচনার ক্ষেত্রে কোনটি আবশ্যক?", listOf("উভয় চরিত্রের যুক্তিপূর্ণ কথোপকথন ও স্বাভাবিক চলিত ভাষা", "কেবল একজন বক্তার দীর্ঘ ভাষণ", "সংবাদপত্রের শিরোনাম", "কবিতার স্তবক"), 0, true, "সংলাপ মানেই দুই বন্ধুর মতবিনিময় ও সমাধানমুখী উপসংহার।", "উভয় চরিত্রের যুক্তিপূর্ণ কথোপকথন ও স্বাভাবিক চলিত ভাষা।", "সংলাপে অন্তত ৬–৮ জোড়া সংক্ষিপ্ত ও প্রাণবন্ত উক্তি থাকবে।", listOf("কথোপকথন")),
        TopperQuestion("bw_saq_1", TopperSectionType.SECTION_C_SAQ_2M, 3, "বঙ্গানুবাদ", "বঙ্গানুবাদ করো: 'Work is another name of life. Idle persons who do not work cannot prosper in life. Time and tide wait for none.'", isTwisted = false, modelAnswer = "কর্মই জীবনের অপর নাম। যে অলস ব্যক্তিরা কাজ করে না, তারা জীবনে উন্নতি করতে পারে না। সময় এবং স্রোত কারো জন্য অপেক্ষা করে না।", presentationTip = "প্রতিটি ইংরেজি বাক্য আলাদা করে সরল ও শুদ্ধ বাংলায় অনুবাদ করবে।", keyTerms = listOf("কর্ম", "জীবন", "অলস", "সময়", "স্রোত")),
        TopperQuestion("bw_saq_2", TopperSectionType.SECTION_C_SAQ_2M, 3, "বঙ্গানুবাদ", "বঙ্গানুবাদ করো: 'Patriotism is love for one’s country. It is a noble virtue. A true patriot always thinks for the welfare of his motherland.'", isTwisted = false, modelAnswer = "স্বদেশপ্রেম হলো নিজের দেশের প্রতি ভালোবাসা। এটি একটি মহৎ গুণ। একজন প্রকৃত দেশপ্রেমিক সর্বদা তাঁর মাতৃভূমির কল্যাণের কথা চিন্তা করেন।", presentationTip = "সাধু-চলিত মিশ্রণ এড়িয়ে পুরো অনুচ্ছেদ চলিত ভাষায় লিখবে।", keyTerms = listOf("স্বদেশপ্রেম", "ভালোবাসা", "মহৎ গুণ", "মাতৃভূমি")),
        TopperQuestion("bw_saq_3", TopperSectionType.SECTION_C_SAQ_2M, 3, "বঙ্গানুবাদ", "বঙ্গানুবাদ করো: 'Home is the first school where the child learns his first lesson. He sees, hears and begins to learn at home. In a good home honest and healthy men are made.'", isTwisted = true, simpleMeaningBn = "‘গৃহই শিশুর প্রথম বিদ্যালয়’—এই অনুচ্ছেদটির ৪ নম্বরের মানসম্মত বঙ্গানুবাদ লেখো।", modelAnswer = "গৃহই হলো প্রথম বিদ্যালয় যেখানে শিশু তার প্রথম পাঠ শেখে। সে বাড়িতেই দেখে, শোনে এবং শিখতে শুরু করে। একটি সুস্থ সুন্দর পরিবারেই সৎ ও সুস্থ মানুষের জন্ম হয়।", presentationTip = "'Home' বলতে এখানে ‘গৃহ বা পরিবার’ এবং 'honest and healthy men' বলতে ‘সৎ ও সুস্থ মানুষ’ ব্যবহার করবে।", keyTerms = listOf("গৃহ", "প্রথম বিদ্যালয়", "শিশু", "সৎ", "সুস্থ")),
        TopperQuestion("bw_broad_1", TopperSectionType.SECTION_D_BROAD, 5, "কাল্পনিক সংলাপ", "‘রক্তদান ও ছাত্রসমাজের ভূমিকা’ বিষয়ে দুই বন্ধুর মধ্যে একটি কাল্পনিক সংলাপ রচনা করো। (৫ নম্বর)", isTwisted = false, modelAnswer = "• অর্ণব: শুভেন্দু, আগামীকাল আমাদের স্কুলে রক্তদান শিবির আছে, নাম দিয়েছিস তো?\n• শুভেন্দু: একটু ভয় করছে রে, রক্ত দিলে শরীর দুর্বল হয়ে যাবে না তো?\n• অর্ণব: একদমই নয়! সুস্থ মানুষের দেহে ৩ মাসের মধ্যে নতুন রক্ত তৈরি হয়, আর আমাদের এক ব্যাগ রক্ত মুমূর্ষু রোগীর প্রাণ বাঁচায়।\n• শুভেন্দু: তাই নাকি! তবে রক্তদানের আগে কী কী পরীক্ষা হয়?\n• অর্ণব: ডাক্তাররা হিমোগ্লোবিন, ওজন ও রক্তচাপ পরীক্ষা করেই রক্ত নেন।\n• শুভেন্দু: দারুণ! আমিও কাল তোর সাথে গিয়ে রক্তদান করব ও অন্য বন্ধুদের বলব।", presentationTip = "১২–১৪টি প্রাণবন্ত সংলাপ ও শেষে একটি সুন্দর ইতিবাচক সিদ্ধান্ত রাখবে।", keyTerms = listOf("রক্তদান", "শিবির", "হিমোগ্লোবিন", "প্রাণ")),
        TopperQuestion("bw_broad_2", TopperSectionType.SECTION_D_BROAD, 5, "প্রতিবেদন রচনা", "তোমার বিদ্যালয়ে ‘অরণ্য সপ্তাহ ও বৃক্ষরোপণ উৎসব’ উদযাপন বিষয়ে একটি সংবাদপত্রের প্রতিবেদন রচনা করো। (৫ নম্বর)", isTwisted = false, modelAnswer = "• শিরোনাম: বিদ্যালয়ে সাড়ম্বরে পালিত হলো অরণ্য সপ্তাহ ও বৃক্ষরোপণ উৎসব\n• নিজস্ব সংবাদদাতা, কলকাতা, ১৬ জুলাই: বিশ্ব উষ্ণায়ন ও সবুজ ধ্বংসের বিরুদ্ধে সচেতনতা গড়তে গতকাল এবিসি উচ্চ বিদ্যালয়ে পালিত হলো অরণ্য সপ্তাহ। প্রধান শিক্ষক মহাশয় একটি আমলকী চারা রোপণ করে অনুষ্ঠানের সূচনা করেন। ছাত্রছাত্রীরা বিদ্যালয় প্রাঙ্গণে ২০০টি চারাগাছ লাগায় এবং ‘একটি গাছ একটি প্রাণ’ শীর্ষক পদযাত্রায় অংশ নেয়।", presentationTip = "শিরোনাম, নিজস্ব সংবাদদাতা, স্থান ও তারিখ ছাড়া প্রতিবেদন অসম্পূর্ণ।", keyTerms = listOf("শিরোনাম", "সংবাদদাতা", "বৃক্ষরোপণ", "চারাগাছ")),
        TopperQuestion("bw_broad_3", TopperSectionType.SECTION_E_SPECIAL, 10, "প্রবন্ধ রচনা (৪০০ শব্দ)", "আধুনিক জীবনে বিজ্ঞান ও পরিবেশের ভারসাম্য (অথবা ‘বিজ্ঞান আশীর্বাদ না অভিশাপ’) বিষয়ে একটি প্রবন্ধ রচনা করো। (১০ নম্বর)", isTwisted = false, modelAnswer = "• ১. ভূমিকা: বর্তমান যুগ বিজ্ঞানের যুগ; দৈনন্দিন জীবনের প্রতিটি ক্ষেত্রে বিজ্ঞানের জয়যাত্রা।\n• ২. আশীর্বাদ রূপে বিজ্ঞান: চিকিৎসা, বিদ্যুৎ, যোগাযোগ, কৃষি ও শিক্ষায় অকল্পনীয় উন্নতি।\n• ৩. অপব্যবহার ও পরিবেশ সংকট: কলকারখানার ধোঁয়া, প্লাস্টিক দূষণ, পারমাণবিক অস্ত্র ও বিশ্ব উষ্ণায়ন।\n• ৪. ভারসাম্য রক্ষার উপায়: পুনর্নবীকরণযোগ্য শক্তি (সৌরশক্তি), বৃক্ষরোপণ ও সবুজ প্রযুক্তি।\n• ৫. উপসংহার: বিজ্ঞান মানুষের কল্যাণের জন্য—মানবিক বিবেক দিয়ে বিজ্ঞানকে চালিত করলেই পৃথিবী সুন্দর হবে।", presentationTip = "১০ নম্বরের প্রবন্ধে ৪০০ শব্দে কমপক্ষে ৫–৬টি স্পষ্ট উপশিরোনাম ও প্রাসঙ্গিক একটি বাংলা উদ্ধৃতি দেবে।", keyTerms = listOf("ভূমিকা", "আশীর্বাদ", "পরিবেশ", "দূষণ", "সৌরশক্তি", "উপসংহার")),
        TopperQuestion("bw_broad_4", TopperSectionType.SECTION_E_SPECIAL, 10, "প্রবন্ধ রচনা (৪০০ শব্দ)", "‘ছাত্রজীবনের দায়িত্ব ও কর্তব্য’ বিষয়ে একটি প্রবন্ধ রচনা করো। (১০ নম্বর)", isTwisted = false, modelAnswer = "• ১. ভূমিকা: ছাত্রজীবন ভবিষ্যৎ জীবনের ভিত্তিপ্রস্তর।\n• ২. অধ্যয়ন ও জ্ঞানার্জন: ‘ছাত্রানাম্ অধ্যয়নং তপঃ’ — নিষ্ঠার সাথে পড়াশোনা।\n• ৩. চরিত্রগঠন ও শৃঙ্খলা: সততা, সময়ানুবর্তিতা ও গুরুজনদের প্রতি শ্রদ্ধা।\n• ৪. স্বাস্থ্য ও খেলাধুলা: সুস্থ দেহে সুস্থ মনের বাস।\n• ৫. সমাজসেবা ও দেশপ্রেম: নিরক্ষরতা দূরীকরণ, বৃক্ষরোপণ ও মানবিকতা।\n• ৬. উপসংহার: আদর্শ ছাত্রই ভবিষ্যতের সুনাগরিক।", presentationTip = "‘ছাত্রানাম্ অধ্যয়নং তপঃ’ বা স্বামী বিবেকানন্দের উক্তি ব্যবহার করলে ১০-এ ৯+ পাওয়া সহজ।", keyTerms = listOf("অধ্যয়ন", "শৃঙ্খলা", "চরিত্রগঠন", "সমাজসেবা", "উপসংহার"))
    )

    // ==================== 3. English Grammar (ENGLISH_GRAMMAR) ====================
    private fun englishGrammarPool(): List<TopperQuestion> = listOf(
        TopperQuestion("eg_mcq_1", TopperSectionType.SECTION_A_MCQ, 1, "Tense & Verb", "It ___ since morning, so the ground is wet.", listOf("rains", "is raining", "has been raining", "rained"), 2, false, "", "has been raining (Present Perfect Continuous with 'since morning').", "When 'since/for + time' indicates an ongoing action from past to present, use has/have been + V-ing.", listOf("has been raining")),
        TopperQuestion("eg_mcq_2", TopperSectionType.SECTION_A_MCQ, 1, "Prepositions", "The thief broke ___ the house at midnight.", listOf("out", "into", "up", "down"), 1, false, "", "into ('break into' = enter forcibly to steal).", "Distinguish 'break into' (enter illegally) from 'break out' (spread suddenly like fire/disease).", listOf("into")),
        TopperQuestion("eg_mcq_3", TopperSectionType.SECTION_A_MCQ, 1, "Phrasal Verbs", "The board decided to ___ the examination due to heavy rain.", listOf("call off", "put out", "turn up", "look after"), 0, true, "'postpone/cancel' অর্থে সঠিক Phrasal Verb-টি বাছো।", "call off (cancel) or put off (postpone) — among options, 'call off' is correct.", "Always match the verb tense of the Phrasal Verb to the sentence!", listOf("call off")),
        TopperQuestion("eg_mcq_4", TopperSectionType.SECTION_A_MCQ, 1, "Narration", "He said to me, 'Let us go for a walk.' — Indirect speech:", listOf("He told me that we go for a walk.", "He proposed to me that we should go for a walk.", "He ordered me to go for a walk.", "He asked me if we went for a walk."), 1, true, "'Let us' যুক্ত প্রস্তাবসূচক বাক্যে proposed/suggested that ... should হয়।", "He proposed to me that we should go for a walk.", "Use 'proposed to / suggested to' + 'that we/they should' for 'Let us' sentences.", listOf("proposed")),
        TopperQuestion("eg_mcq_5", TopperSectionType.SECTION_A_MCQ, 1, "Voice Change", "Passive voice of 'Who taught you English?' is:", listOf("By whom was English taught you?", "By whom were you taught English?", "Who was taught English by you?", "Whom did you teach English?"), 1, true, "'Who' দিয়ে প্রশ্নবোধক Active বাক্যের Passive শুরু হয় 'By whom' দিয়ে।", "By whom were you taught English?", "Keep the interrogative verb before the subject: 'By whom + were + you + taught...?'", listOf("by whom")),
        TopperQuestion("eg_mcq_6", TopperSectionType.SECTION_A_MCQ, 1, "Articles & Prepositions", "He is ___ M.A. in English and excels ___ grammar.", listOf("a, at", "an, in", "the, on", "an, at"), 1, true, "'M' উচ্চারণ 'এম' (vowel sound), তাই 'an M.A.' এবং 'excel in' বসে।", "an, in ('excel in' = be exceptionally good at).", "Pronounce abbreviations (M.A., S.D.O., B.A.) before choosing a/an.", listOf("an", "in")),
        TopperQuestion("eg_mcq_7", TopperSectionType.SECTION_A_MCQ, 1, "Prepositions", "The old man died ___ overeating, while his friend died ___ cancer.", listOf("of, from", "from, of", "by, of", "with, from"), 1, true, "রোগে মারা গেলে 'die of', অতিরিক্ত খাওয়া/আঘাত/অভাবে মারা গেলে 'die from'!", "from, of (died from overeating; died of cancer).", "Classic WBBSE preposition pair: die OF a disease, die FROM overeating/wound, die FOR country.", listOf("from", "of")),
        TopperQuestion("eg_mcq_8", TopperSectionType.SECTION_A_MCQ, 1, "Joining", "Join into a complex sentence: 'He is poor. He is honest.'", listOf("He is poor but honest.", "Though he is poor, he is honest.", "Despite poverty, he is honest.", "He is poor and honest."), 1, false, "", "Though he is poor, he is honest.", "'Though/Although' forms a Complex sentence; 'but' makes Compound; 'Despite/In spite of' makes Simple.", listOf("though")),
        TopperQuestion("eg_mcq_9", TopperSectionType.SECTION_A_MCQ, 1, "Phrasal Verbs", "A true friend never ___ in times of danger.", listOf("gives up", "backs out", "falls back", "breaks out"), 1, false, "", "backs out (withdraws from a promise/commitment).", "Learn top WBBSE phrasal verbs: put up with, look down upon, give in, bear away, call off.", listOf("backs out")),
        TopperQuestion("eg_mcq_10", TopperSectionType.SECTION_A_MCQ, 1, "Degree Change", "Positive degree of 'Kolkata is one of the largest cities in India':", listOf("No other city in India is as large as Kolkata.", "Very few cities in India are as large as Kolkata.", "Kolkata is larger than any other city.", "Few city is larger than Kolkata."), 1, true, "'one of the + superlative' থাকলে Positive degree 'Very few + plural noun + plural verb' দিয়ে শুরু হয়!", "Very few cities in India are as large as Kolkata.", "'the + superlative' -> 'No other'; 'one of the + superlative' -> 'Very few'.", listOf("very few")),
        TopperQuestion("eg_saq_1", TopperSectionType.SECTION_C_SAQ_2M, 2, "Voice Change", "Change the voice: (a) 'Please help the poor.' (b) 'One should keep one's promise.'", isTwisted = false, modelAnswer = "(a) You are requested to help the poor.\n(b) One's promise should be kept (or A promise should be kept).", presentationTip = "Remove 'Please' and start with 'You are requested to...'. Drop indefinite 'one' in passive.", keyTerms = listOf("requested to", "should be kept")),
        TopperQuestion("eg_saq_2", TopperSectionType.SECTION_C_SAQ_2M, 2, "Narration Change", "Change into Indirect Speech: (a) Mother said to her son, 'May God bless you.' (b) He said, 'Alas! I am undone.'", isTwisted = false, modelAnswer = "(a) Mother prayed that God might bless her son.\n(b) He exclaimed in sorrow that he was undone.", presentationTip = "In optative sentences use 'prayed/wished that ... might'; in exclamatory drop 'Alas!' and use 'exclaimed in sorrow'.", keyTerms = listOf("prayed", "might", "exclaimed in sorrow")),
        TopperQuestion("eg_saq_3", TopperSectionType.SECTION_C_SAQ_2M, 2, "Transformation", "Do as directed: (a) 'He is too weak to walk.' (Remove 'too') (b) 'As soon as the bell rang, the students ran out.' (Use 'No sooner... than')", isTwisted = true, simpleMeaningBn = "too...to সরিয়ে so...that বসাও এবং As soon as বদলে No sooner did... than লেখো।", modelAnswer = "(a) He is so weak that he cannot walk.\n(b) No sooner did the bell ring than the students ran out.", presentationTip = "Remember 'did + V1 (ring)' and 'than' (NOT 'then'/'when') after 'No sooner'!", keyTerms = listOf("so weak that", "cannot", "no sooner did", "ring than")),
        TopperQuestion("eg_saq_4", TopperSectionType.SECTION_C_SAQ_2M, 2, "Phrasal Verbs", "Replace the underlined words with proper Phrasal Verbs (change tense if needed): (a) The strike was *withdrawn*. (b) The brave soldier *surrendered* at last. [List: give in, call off, carry out]", isTwisted = false, modelAnswer = "(a) called off (past tense of call off)\n(b) gave in (past tense of give in).", presentationTip = "Always match the tense! 'was withdrawn' -> 'called off'; 'surrendered' -> 'gave in'.", keyTerms = listOf("called off", "gave in")),
        TopperQuestion("eg_saq_5", TopperSectionType.SECTION_C_SAQ_2M, 2, "Joining & Splitting", "(a) Join into a single sentence using a relative clause: 'I met a boy. He won the gold medal.' (b) Split into two simple sentences: 'In spite of his illness, he attended school.'", isTwisted = false, modelAnswer = "(a) I met a boy who won the gold medal.\n(b) 1. He was ill. 2. Still he attended school (or He attended school).", presentationTip = "Use 'who' for persons and 'which/that' for things in relative clauses.", keyTerms = listOf("who won", "was ill", "attended school")),
        TopperQuestion("eg_broad_1", TopperSectionType.SECTION_D_BROAD, 10, "Complete Grammar Practice Set", "Solve this 10-Mark Madhyamik Grammar Drill: Fill in blanks with articles/prepositions (3), Voice (2), Narration (2), and Phrasal Verbs (3): (1) Look ___ the word in a dictionary. (2) He gave ___ smoking. (3) The boy resembles his father. (4) 'The teacher said, \"The earth moves round the sun.\"' (5) 'Do the sum immediately.'", isTwisted = false, modelAnswer = "(1) look up (search in dictionary)\n(2) gave up (abandoned)\n(3) takes after (resembles)\n(4) The teacher said that the earth moves round the sun. (universal truth — no tense change)\n(5) Let the sum be done immediately.", presentationTip = "Number every answer (1)–(5) neatly; check universal truths in Narration and 'Let + obj + be + V3' in imperatives.", keyTerms = listOf("look up", "gave up", "takes after", "moves round", "let the sum be done"))
    )

    // ==================== 4. Seen ও Unseen (ENGLISH_SEEN_UNSEEN) ====================
    private fun englishSeenUnseenPool(): List<TopperQuestion> = listOf(
        TopperQuestion("esu_mcq_1", TopperSectionType.SECTION_A_MCQ, 1, "Seen — Passing Away of Bapu", "When Bapu's ashes were immersed in the Ganga at Allahabad, the narrator felt:", listOf("Happy and relieved", "At sea, yet aware of the magic circle of Bapu around her", "Angry at the crowd", "Ready to leave India"), 1, true, "বাপুর চিতাভস্ম বিসর্জনের পর নয়নতারা সেহগল কী অনুভব করেছিলেন?", "At sea, yet aware of the magic circle of Bapu's values still protecting India.", "Read the final paragraph of 'The Passing Away of Bapu' carefully for MCQs.", listOf("magic circle")),
        TopperQuestion("esu_mcq_2", TopperSectionType.SECTION_A_MCQ, 1, "Seen — Our Runaway Kite", "How did Father and Aunt Esther reunite after many years?", listOf("Through a telegram", "Through a family letter pasted as a patch on Claude and Philippa's kite", "Through a newspaper advertisement", "At a railway station"), 1, false, "", "Through Father's old letter pasted on the torn kite.", "Remember 'Big Half Moon' island, Claude, Philippa, Aunt Esther, Mimi & Dick.", listOf("letter", "kite", "esther")),
        TopperQuestion("esu_mcq_3", TopperSectionType.SECTION_A_MCQ, 1, "Seen — Sea Fever", "What does the phrase 'wheel's kick' in 'Sea Fever' refer to?", listOf("A sailor kicking a wheel", "The vibration/jerking of the ship's steering wheel against rough waves", "A bicycle race", "A storm warning"), 1, true, "কবিতায় 'wheel's kick' কথাটির আসল অর্থ কী?", "The strong movement/kick of the ship's steering wheel controlled by the helmsman.", "Poetry MCQs often test imagery like 'wheel's kick' and 'white sail's shaking'.", listOf("steering wheel")),
        TopperQuestion("esu_mcq_4", TopperSectionType.SECTION_A_MCQ, 1, "Seen — How I Taught My Grandmother to Read", "Why did Krishtakka decide to learn the Kannada alphabet by Saraswati Puja during Dassara?", listOf("To teach in a school", "To read Triveni's serial novel 'Kashi Yatre' independently without depending on anyone", "To write stories for Karmaveera", "To move to the city"), 1, false, "", "To read 'Kashi Yatre' independently without waiting for her granddaughter.", "Remember 'Karmaveera' weekly, Triveni's 'Kashi Yatre', and Avva's touching her teacher's feet.", listOf("kashi yatre", "karmaveera")),
        TopperQuestion("esu_mcq_5", TopperSectionType.SECTION_A_MCQ, 1, "Seen — Where the Mind is Without Fear", "In 'Where the Mind is Without Fear', what does Rabindranath Tagore mean by 'narrow domestic walls'?", listOf("Brick walls of old houses", "Divisions of caste, creed, language, and prejudice that divide humanity", "Prison gates", "Mountain ranges"), 1, true, "‘narrow domestic walls’ বলতে রবীন্দ্রনাথ কী বুঝিয়েছেন?", "Petty barriers of caste, religion, regionalism, and social prejudice that divide people.", "Tagore's Gitanjali #35 prays for fearless dignity, free knowledge, and the 'clear stream of reason'.", listOf("divisions", "fragments")),
        TopperQuestion("esu_mcq_6", TopperSectionType.SECTION_A_MCQ, 1, "Unseen Strategy", "When an Unseen passage question asks 'Write T for True and F for False and provide a supporting statement', what MUST you write for the supporting statement?", listOf("Your own summary in one line", "An exact, verbatim sentence quoted from the passage", "Only one word", "A Bengali translation"), 1, true, "Unseen-এ Supporting Statement লেখার সময় প্যাসেজ থেকে হুবহু লাইন তুলতে হয় কি?", "An exact sentence/phrase quoted verbatim from the given Unseen passage.", "NEVER paraphrase a Supporting Statement — copy the exact proving line inside quotation marks!", listOf("verbatim", "exact")),
        TopperQuestion("esu_saq_1", TopperSectionType.SECTION_C_SAQ_2M, 2, "Seen — Father's Help", "Why did Swaminathan feel disappointed when he handed over his father's letter to the peon?", isTwisted = false, modelAnswer = "Swaminathan hoped Samuel would be severely punished or dismissed, or that his father's strictness was justified, only to learn that the Headmaster was on a week's leave and Samuel himself was the acting Headmaster, leaving Swami completely embarrassed.", presentationTip = "Answer in 2–3 crisp past-tense sentences keeping strictly to the text.", keyTerms = listOf("headmaster", "leave", "samuel", "peon")),
        TopperQuestion("esu_saq_2", TopperSectionType.SECTION_C_SAQ_2M, 2, "Seen — The Passing Away of Bapu", "Why was walking with Bapu 'not an ordinary walk' for the Indian masses?", isTwisted = false, modelAnswer = "Walking with Bapu meant walking hand-in-hand with India's recent freedom struggle, making slow, steady progress for ordinary people who otherwise lacked vehicles and had no choice but to walk.", presentationTip = "Quote key phrases like 'slow progress' and 'India's recent history'.", keyTerms = listOf("freedom", "slow progress", "ordinary")),
        TopperQuestion("esu_saq_3", TopperSectionType.SECTION_C_SAQ_2M, 2, "Unseen Solving", "Read this short Unseen excerpt & solve: 'Mangrove forests in the Sundarbans act as a natural shield against cyclones like Amphan and Yaas, absorbing wind speed and preventing coastal erosion. Conserving mangroves is vital for Bengal's climate resilience.' Question: How do mangroves protect coastal Bengal? (2 Marks)", isTwisted = false, modelAnswer = "Mangrove forests act as a natural shield against severe cyclones, reduce wind speed, and prevent coastal erosion, thereby protecting coastal Bengal.", presentationTip = "Pick the exact facts from the passage and frame a grammatically clean sentence in your own words.", keyTerms = listOf("natural shield", "cyclones", "wind speed", "erosion")),
        TopperQuestion("esu_saq_4", TopperSectionType.SECTION_C_SAQ_2M, 2, "Unseen Vocabulary", "Find words from the excerpt above meaning: (a) 'wearing away of soil/land' (b) 'extremely important/essential'. (2 Marks)", isTwisted = false, modelAnswer = "(a) erosion\n(b) vital.", presentationTip = "Unseen Vocabulary (8 marks in WBBSE!) always matches the exact part of speech (noun->noun, adjective->adjective).", keyTerms = listOf("erosion", "vital")),
        TopperQuestion("esu_broad_1", TopperSectionType.SECTION_D_BROAD, 10, "Unseen Full Practice", "Unseen Passage Solving Exercise (10 Marks): 'Plastic micro-particles have entered rivers and oceans worldwide, threatening aquatic life. Several schools in West Bengal have started Zero-Plastic Clubs where students make cloth bags and organize weekly river-clean drives.' -> (1) Write a suitable Title (2) State T/F with supporting statement: 'Students only talk about plastic pollution without taking action.' (3) Explain two activities of Zero-Plastic Clubs (4) Find synonym for 'dangerously affecting'.", isTwisted = false, modelAnswer = "(1) Title: Fight Against Plastic Pollution / Youth-Led Zero-Plastic Drives.\n(2) F — Supporting statement: 'students make cloth bags and organize weekly river-clean drives.'\n(3) Students stitch reusable cloth bags and conduct weekly river-cleaning campaigns.\n(4) Synonym: 'threatening'.", presentationTip = "Write T/F + Supporting Statement + 2-mark answers cleanly with clear question numbers.", keyTerms = listOf("false", "cloth bags", "river-clean", "threatening"))
    )

    // ==================== 5. Paragraph ও Writing (ENGLISH_WRITING) ====================
    private fun englishWritingPool(): List<TopperQuestion> = listOf(
        TopperQuestion("ew_mcq_1", TopperSectionType.SECTION_A_MCQ, 1, "Writing Format — Notice", "Which details MUST appear inside a School Notice box at the top?", listOf("Name of the School, the word 'NOTICE', Date & Heading", "Salutation 'Dear Sir'", "Sender's home address only", "Only a poem"), 0, false, "", "Name of the School/Club, 'NOTICE' in capitals, Date, Reference No. & clear Heading.", "In WBBSE Notice Writing (10 marks), always draw a neat rectangular box and include countersigned Principal/Headmaster space.", listOf("notice", "date", "heading")),
        TopperQuestion("ew_mcq_2", TopperSectionType.SECTION_A_MCQ, 1, "Writing Format — Editorial Letter", "What is the standard subscription at the end of a Letter to the Editor?", listOf("Yours lovingly", "Yours faithfully / Yours sincerely", "Your best friend", "Thanking you, Bye"), 1, false, "", "Yours faithfully (or Yours sincerely).", "Never write 'Your's' with an apostrophe! Write 'Yours faithfully' cleanly.", listOf("yours faithfully")),
        TopperQuestion("ew_mcq_3", TopperSectionType.SECTION_A_MCQ, 1, "Writing Format — Newspaper Report", "A Newspaper Report must be written in which tense and voice predominantly?", listOf("Future tense", "Simple Past tense and Passive voice for objective facts", "First-person singular 'I saw'", "Imperative mood"), 1, true, "সংবাদপত্রের রিপোর্টে কোন কাল ও বাচ্য বেশি ব্যবহৃত হয়?", "Simple Past tense and objective/Passive voice with 'By a Staff Reporter, Place, Date:'.", "Avoid 'I' or 'We' in Newspaper Reports; start with 'By a Staff Reporter, Kolkata, [Date]:'.", listOf("past tense", "passive")),
        TopperQuestion("ew_mcq_4", TopperSectionType.SECTION_A_MCQ, 1, "Writing Format — Story Writing", "What earns extra bonus credit at the end of a Story Writing task?", listOf("A newspaper headline", "A clear Title at the top and a crisp Moral at the end", "A mathematical formula", "Sender's address"), 1, false, "", "A catchy Title at the top and a meaningful Moral at the end.", "Develop every given outline point in Past Tense with 1–2 short dialogues.", listOf("title", "moral")),
        TopperQuestion("ew_mcq_5", TopperSectionType.SECTION_A_MCQ, 1, "Writing Format — Biography", "When writing a Biography of a great personality from given hints, how should you organize it?", listOf("Random order", "Chronological order: Birth/Parentage -> Education -> Career/Achievements -> Awards -> Legacy", "Start with death first", "As a letter"), 1, false, "", "Chronological order from Birth & early life to Achievements and Legacy.", "Connect all given hints smoothly using linkers like 'In...', 'Later...', 'At the age of...'.", listOf("chronological")),
        TopperQuestion("ew_saq_1", TopperSectionType.SECTION_C_SAQ_2M, 2, "Writing Format Check", "Draft the opening 4 lines (Heading + Date + Opening Sentence) of a School Notice announcing an Inter-School Science Exhibition.", isTwisted = false, modelAnswer = "ABC HIGH SCHOOL\nNOTICE\nDate: 15th July, 2026\nSub: Inter-School Science Exhibition\nAll students of Classes IX & X are hereby informed that our school is organizing an Inter-School Science Exhibition on 28th July, 2026 in the School Auditorium.", presentationTip = "Remember Date, Venue, Time, and Target Audience ('All students are hereby informed...').", keyTerms = listOf("notice", "date", "hereby informed")),
        TopperQuestion("ew_saq_2", TopperSectionType.SECTION_C_SAQ_2M, 2, "Writing Format Check", "Write the opening sentence and closing subscription of a formal Letter to the Headmaster asking for a 3-day leave due to viral fever.", isTwisted = false, modelAnswer = "Opening: With due respect, I beg to state that I am a student of Class X, Section A of your school and could not attend classes from 10th to 12th August due to high viral fever.\nClosing: Yours obediently, [Name], Class X, Roll No. 12.", presentationTip = "For Headmaster/Principal, use 'Yours obediently'; for Editor, use 'Yours faithfully'.", keyTerms = listOf("due respect", "yours obediently")),
        TopperQuestion("ew_broad_1", TopperSectionType.SECTION_E_SPECIAL, 10, "Paragraph Writing (10 Marks)", "Write a paragraph (around 120–150 words) on 'Usefulness of Reading Newspapers Daily' or 'Conservation of Water'. (10 Marks)", isTwisted = false, modelAnswer = "• Title: Usefulness of Reading Newspapers Daily\n• Topic Sentence: Newspapers are the mirror of the modern world and an indispensable daily habit for students.\n• Body: They update us with national and international news, science discoveries, sports, and current affairs. Reading the editorial column sharpens English vocabulary, grammar, and critical thinking for Madhyamik exams.\n• Conclusion: Cultivating a 15-minute daily newspaper reading habit turns a student into an aware, knowledgeable citizen.", presentationTip = "10-mark Paragraph checklist: Strong Title + 1 cohesive paragraph (or 2 clear parts) + 120–150 words + zero spelling mistakes.", keyTerms = listOf("mirror", "current affairs", "vocabulary", "citizen")),
        TopperQuestion("ew_broad_2", TopperSectionType.SECTION_E_SPECIAL, 10, "School Notice Writing (10 Marks)", "As the Secretary of the Cultural Club of your school, write a Notice inviting students to participate in a 'Tree Plantation & Campus Cleanliness Drive' on World Environment Day. (10 Marks)", isTwisted = false, modelAnswer = "[Draw Box]\nXYZ HIGH SCHOOL, KOLKATA\nNOTICE\nNo. 14/CC/26 | Date: 25th May, 2026\nSub: Tree Plantation & Campus Cleanliness Drive\nAll students are hereby informed that the Cultural Club will celebrate World Environment Day on 5th June, 2026 at 10:00 AM in the school ground. Interested students must submit their names to the undersigned by 2nd June. Saplings will be provided free of cost. Co-operation from all is solicited.\nSd/- [Your Name], Secretary, Cultural Club | Countersigned by Headmaster.", presentationTip = "Box + School Name + NOTICE + Date + Event Time/Venue + Secretary signature + Countersigned by HM guarantees full 2/2 format marks!", keyTerms = listOf("notice", "hereby informed", "date", "secretary", "countersigned")),
        TopperQuestion("ew_broad_3", TopperSectionType.SECTION_E_SPECIAL, 10, "Newspaper Report (10 Marks)", "Write a Newspaper Report (120–150 words) on a 'Devastating Fire in a Local Market' or 'A Blood Donation Camp Organized by Your School' using standard WBBSE format. (10 Marks)", isTwisted = false, modelAnswer = "• Headline: OVER 120 DONATE BLOOD AT ABC SCHOOL CAMP\n• Byline: By a Staff Reporter, Howrah, August 18:\n• Lead: A grand voluntary blood donation camp was organized yesterday at ABC High School premises in collaboration with Red Cross Society.\n• Body: The camp was inaugurated at 9:30 AM by the District Magistrate. Over 120 teachers, guardians, and senior youth donated blood after medical check-ups. Refreshments and donor certificates were distributed.\n• Closing: Local residents praised the school's noble social initiative.", presentationTip = "Headline in Capitals/Bold + 'By a Staff Reporter, Place, Date:' + Past Passive verbs = 10/10 format.", keyTerms = listOf("staff reporter", "organized", "inaugurated", "donated")),
        TopperQuestion("ew_broad_4", TopperSectionType.SECTION_E_SPECIAL, 10, "Story & Biography (10 Marks)", "Write a Biography (120–150 words) of Acharya Prafulla Chandra Ray OR Netaji Subhas Chandra Bose covering birth, education, milestones, and legacy. (10 Marks)", isTwisted = false, modelAnswer = "• Title: Acharya Prafulla Chandra Ray — The Father of Indian Chemistry\n• Early Life: Born on 2nd August 1861 in Raruli-Katipara (now in Bangladesh), he showed brilliance from childhood.\n• Education & Career: After studying at Presidency College and earning a D.Sc. from Edinburgh University, he taught Chemistry at Presidency College and Calcutta University.\n• Achievements: He discovered Mercurous Nitrite (1896) and founded Bengal Chemicals & Pharmaceuticals (1901) to inspire Swadeshi self-reliance.\n• Legacy: Known as a great philanthropist and mentor to Meghnad Saha & Satyendra Nath Bose, he passed away in 1944.", presentationTip = "Connect every date/fact chronologically in Past Tense without bullet points inside the final essay paragraph.", keyTerms = listOf("born", "university", "discovered", "founded", "legacy"))
    )

    // ==================== 6. কোনি বিশেষ ও Extra Track Pools ====================
    private fun koniSpecialPool(): List<TopperQuestion> = listOf(
        TopperQuestion("kn_mcq_1", TopperSectionType.SECTION_A_MCQ, 1, "কোনি (সহায়ক পাঠ)", "কোনি উপন্যাসে বারুণীর দিনে গঙ্গার ঘাটে কোনির দাদা কমল কিসের ব্যবসা করত?", listOf("মাছ বিক্রি", "কাঁচা আম ও গঙ্গাজলের পসরা", "ফুল বিক্রি", "নৌকা চালানো"), 1, false, "", "কাঁচা আম কুড়িয়ে ও ঘটির ব্যবসা/শ্রমিকের কাজ করত কমল; কোনি আম কুড়াত।", "কোনি উপন্যাসের প্রথম অধ্যায়ে বারুণীর মেলার ঘটনা মনে রাখবে।", listOf("আম")),
        TopperQuestion("kn_mcq_2", TopperSectionType.SECTION_A_MCQ, 1, "কোনি (সহায়ক পাঠ)", "ক্ষিতীশ সিংহ নিজের কোন দোকান থেকে কোনিদের সংসারে সাহায্য পাঠাতেন?", listOf("স্বপ্নদাস", "প্রজাপতি (লীলাবতীর টেলারিং দোকান)", "রবি স্টোরস", "জয়হিন্দ ক্লাব"), 1, false, "", "লীলাবতীর ‘প্রজাপতি’ টেলারিং দোকান।", "ক্ষিতীশের স্ত্রী লীলাবতীর দোকানের নাম ছিল ‘প্রজাপতি’।", listOf("প্রজাপতি")),
        TopperQuestion("kn_mcq_3", TopperSectionType.SECTION_A_MCQ, 1, "কোনি (সহায়ক পাঠ)", "কোনি উপন্যাসে বিষ্টুচরণ ধর প্রতিদিন কয় কেজি খাওয়ার পর ক্ষিতীশকে শরীরচর্চার কথা বলতেন?", listOf("ভোজনবিলাসী ও অলস ধনী ব্যক্তি ছিলেন", "দৌড়বিদ ছিলেন", "সাঁতারু ছিলেন", "ব্যায়ামবীর ছিলেন"), 0, true, "বিষ্টুচরণ ধর কেমন চরিত্রের মানুষ ছিলেন?", "ভোজনবিলাসী ও মেদবহুল ধনী ব্যক্তি বিষ্টু ধরকে ক্ষিতীশ নানা বুদ্ধি দিতেন।", "বিষ্টুধরের ‘ভাত-ঘুম’ ও নির্বাচনী প্রচারের ঘটনা মনে রেখো।", listOf("ভোজনবিলাসী")),
        TopperQuestion("kn_saq_1", TopperSectionType.SECTION_C_SAQ_2M, 3, "কোনি (সহায়ক পাঠ)", "‘খাওয়া, খাওয়া, শুধু খাওয়া...’—কোনি উপন্যাসে ক্ষিতীশ কোনিকে কী শর্তে সাঁতার শেখাতে চেয়েছিলেন এবং প্রজাপতিতে কী কাজ দিয়েছিলেন?", isTwisted = false, modelAnswer = "ক্ষিতীশ কোনিকে প্রতিদিন ১ টাকা ও ডিম-কলা-টোস্ট দেওয়ার ব্যবস্থা করে কঠোর অনুশীলনের শর্ত দেন এবং পরে লীলাবতীর ‘প্রজাপতি’ দোকানে বোতাম লাগানোর কাজ দিয়ে সংসারের হাল ধরতে সাহায্য করেন।", presentationTip = "৩–৫ নম্বরের কোনি প্রশ্নে ‘ক্ষিতীশ’, ‘প্রজাপতি’, ‘কমল’ ও ‘জুপিটার’ উল্লেখ করবে।", keyTerms = listOf("ডিম", "প্রজাপতি", "অনুশীলন")),
        TopperQuestion("kn_broad_1", TopperSectionType.SECTION_E_SPECIAL, 5, "কোনি (সহায়ক পাঠ)", "‘অবশেষে কোনি বাংলা সাঁতার দলের হয়ে চ্যাম্পিয়ন হলো’—মাদ্রাজ ন্যাশনাল চ্যাম্পিয়নশিপে কোনির বিরুদ্ধে কী কী ষড়যন্ত্র হয়েছিল ও সে কীভাবে জয়ী হলো? (৫ নম্বর)", isTwisted = false, modelAnswer = "• জুপিটারের রাজনীতি: হরিচরণ ও ধীরেন ঘোষ কোনিকে বাংলা দলে নিতে বাধা দেন।\n• মাদ্রাজে অপমান: অমিয়া ও বেলা তাকে মানসিকভাবে ভেঙে দেওয়ার চেষ্টা করে এবং প্রথমে ৪×১০০ রিলেতে নামায়নি।\n• চূড়ান্ত লড়াই: শেষ ইভেন্টে কোনি যখন পিছিয়ে পড়ছিল, তখন ক্ষিতীশের চিৎকার ‘ফাইট কোনি, ফাইট!’ শুনে সে প্রবল গতিতে রমাকে হারিয়ে বাংলার জন্য সোনা জেতে।", presentationTip = "মতি নন্দীর উপন্যাসের শেষ দৃশ্যটি আবেগ ও তথ্যসহ লিখলে ৫-এ ৫ পাওয়া যায়।", keyTerms = listOf("মাদ্রাজ", "হরিচরণ", "অমিয়া", "রমা", "ফাইট কোনি"))
    )

    private fun extraTrackBroadAndTwistedPool(track: TopperSubjectTrack): List<TopperQuestion> = when (track) {
        TopperSubjectTrack.HISTORY_AND_GEOGRAPHY -> listOf(
            TopperQuestion("ex_his_4m_1", TopperSectionType.SECTION_C_SAQ_2M, 4, "সংস্কার — বৈশিষ্ট্য ও পর্যালোচনা", "‘হুতোম প্যাঁচার নকশা’ গ্রন্থে উনিশ শতকের কলকাতার বাবু সমাজের কী চিত্র ফুটে উঠেছে? (৪ নম্বর)", isTwisted = false, modelAnswer = "• ভূমিকা: ১৮৬২ সালে কালীপ্রসন্ন সিংহ রচিত সমাজদর্পণ গ্রন্থ।\n• বাবু সংস্কৃতির ব্যঙ্গ: নব্য ধনী বাবুদের বিলাসিতা, অমিতব্যয়িতা ও ভণ্ডামি তীক্ষ্ণ ব্যঙ্গে ফুটে উঠেছে।\n• উৎসব ও ভাষা: চড়ক-দুর্গাপূজা ও কথ্য কলকাতাই বাংলা গদ্যের জীবন্ত রূপ।\n• গুরুত্ব: আধুনিক সমাজ-ইতিহাস রচনায় অমূল্য উপাদান।", presentationTip = "ইতিহাসের ৪ নম্বরের প্রশ্নে ৪টি স্পষ্ট পয়েন্ট + ১ লাইন উপসংহার লিখবে।", keyTerms = listOf("কালীপ্রসন্ন", "১৮৬২", "বাবু", "কলকাতা")),
            TopperQuestion("ex_his_4m_2", TopperSectionType.SECTION_C_SAQ_2M, 4, "বিকল্প চিন্তা ও উদ্যোগ", "বাংলার বিজ্ঞানচর্চার ইতিহাসে ‘ইন্ডিয়ান অ্যাসোসিয়েশন ফর দ্য কালটিভেশন অব সায়েন্স’ (IACS)-এর অবদান বিশ্লেষণ করো। (৪ নম্বর)", isTwisted = false, modelAnswer = "• প্রতিষ্ঠা: ১৮৭৬ সালে ডা. মহেন্দ্রলাল সরকার কলকাতায় প্রতিষ্ঠা করেন।\n• উদ্দেশ্য: ব্রিটিশ মুখাপেক্ষিতা ছাড়িয়ে ভারতীয়দের দ্বারা মৌলিক বিজ্ঞান গবেষণা।\n• গবেষণা ও কৃতিত্ব: এখানে কাজ করেই সি.ভি. রমন ‘রমন এফেক্ট’ আবিষ্কার করে নোবেল পান; কে.এস. কৃষ্ণন ও মেঘনাদ সাহাও যুক্ত ছিলেন।", presentationTip = "প্রতিষ্ঠাতা, সাল (১৮৭৬) এবং সি.ভি. রমনের নাম আন্ডারলাইন করবে।", keyTerms = listOf("মহেন্দ্রলাল", "১৮৭৬", "রমন এফেক্ট")),
            TopperQuestion("ex_his_8m_1", TopperSectionType.SECTION_D_BROAD, 8, "বিংশ শতকে নারী ও ছাত্র আন্দোলন", "সশস্ত্র বিপ্লবী আন্দোলনে বাংলার নারী সমাজের (প্রীতিলতা, কল্পনা দত্ত, বীণা দাস ও লীলা নাগ) ভূমিকা মূল্যায়ন করো। (৮ নম্বর)", isTwisted = false, modelAnswer = "• ভূমিকা: বিশ শতকের বিপ্লবী ধারায় বাংলার নারীরা ঘর ছেড়ে সরাসরি সশস্ত্র সংগ্রামে ঝাঁপিয়ে পড়েন।\n• দীপালি সংঘ (১৯২৩): ঢাকায় লীলা নাগ নারীদের শরীরচর্চা ও বিপ্লবী মন্ত্রে দীক্ষিত করেন।\n• চট্টগ্রাম অভ্যুত্থান: সূর্য সেনের নেতৃত্বে প্রীতিলতা ওয়াদ্দেদার ইউরোপিয়ান ক্লাব আক্রমণে (১৯৩২) শহিদ হন এবং কল্পনা দত্ত ধরা পড়েন।\n• ব্যক্তিগত আক্রমণ: শান্তি ঘোষ ও সুনীতি চৌধুরী কুমিল্লায় ম্যাজিস্ট্রেট হত্যা করেন; বীণা দাস গভর্নর জ্যাকসনের ওপর গুলি চালান (১৯৩২)।\n• উপসংহার: আত্মত্যাগ ও সাহসিকতায় বাংলার নারীরা ভারতের স্বাধীনতা সংগ্রামে স্বর্ণাক্ষরে নাম লেখান।", presentationTip = "৮ নম্বরের প্রশ্নে প্রীতিলতা, কল্পনা, লীলা নাগ, শান্তি-সুনীতি ও বীণা দাস — প্রতিটি নাম ও সাল (১৯৩২) বোল্ড করে লিখবে।", keyTerms = listOf("প্রীতিলতা", "কল্পনা", "লীলা নাগ", "বীণা দাস", "১৯৩২")),
            TopperQuestion("ex_geo_3m_1", TopperSectionType.SECTION_C_SAQ_2M, 3, "বহির্জাত প্রক্রিয়া", "গিরিখাত ও ক্যানিয়নের মধ্যে ৩টি প্রধান পার্থক্য লেখো। (৩ নম্বর)", isTwisted = false, modelAnswer = "• ১. জলবায়ু: আর্দ্র অঞ্চলে গিরিখাত ও শুষ্ক/মরু অঞ্চলে ক্যানিয়ন সৃষ্টি হয়।\n• ২. আকৃতি: গিরিখাত গভীর ‘V’-আকৃতির; ক্যানিয়ন অত্যন্ত সংকীর্ণ ‘I’-আকৃতির।\n• ৩. উদাহরণ: সিন্ধু ও তিস্তার গিরিখাত; কলোরাডো নদীর গ্র্যান্ড ক্যানিয়ন।", presentationTip = "৩ নম্বরের পার্থক্যে ৩টি বিষয়ের সারি (জলবায়ু, আকৃতি, উদাহরণ) দিয়ে ছক আঁকবে।", keyTerms = listOf("আর্দ্র", "শুষ্ক", "v-আকৃতি", "i-আকৃতি", "গ্র্যান্ড ক্যানিয়ন")),
            TopperQuestion("ex_geo_3m_2", TopperSectionType.SECTION_C_SAQ_2M, 3, "বারিমণ্ডল", "মুখ্য জোয়ার ও গৌণ জোয়ারের উৎপত্তির কারণ তুলনা করো। (৩ নম্বর)", isTwisted = false, modelAnswer = "• মুখ্য জোয়ার: চাঁদের সরাসরি আকর্ষণ বল (Gravitational Pull) কেন্দ্রাতিগ বলের চেয়ে বেশি হওয়ায় চাঁদের সামনের অংশে জল ফুলে ওঠে।\n• গৌণ জোয়ার: পৃথিবীর ঠিক বিপরীত পাশে পৃথিবীর আবর্তনের ফলে সৃষ্ট কেন্দ্রাতিগ বল (Centrifugal Force) প্রবল হওয়ায় জল ফুলে ওঠে।", presentationTip = "ছোট বৃত্ত এঁকে চাঁদ, মুখ্য ও গৌণ জোয়ারের অবস্থান দেখালে ৩-এ ৩ নিশ্চিত।", keyTerms = listOf("আকর্ষণ", "কেন্দ্রাতিগ", "মুখ্য", "গৌণ")),
            TopperQuestion("ex_geo_5m_1", TopperSectionType.SECTION_D_BROAD, 5, "বায়ুমণ্ডল", "বিশ্ব উষ্ণায়নের (Global Warming) ৫টি প্রধান প্রভাব আলোচনা করো। (৫ নম্বর)", isTwisted = false, modelAnswer = "• ১. মেরু অঞ্চলের বরফ গলন ও সমুদ্র জলতল বৃদ্ধি (সুন্দরবনের দ্বীপ নিমজ্জন)।\n• ২. ভূপৃষ্ঠের গড় উষ্ণতা বৃদ্ধি ও তাপপ্রবাহ।\n• ৩. ঋতুচক্রের পরিবর্তন ও অনিয়মিত বৃষ্টিপাত।\n• ৪. সাইক্লোন ও বন্যার তীব্রতা বৃদ্ধি।\n• ৫. জীববৈচিত্র্য হ্রাস ও প্রবাল প্রাচীর ধ্বংস।", presentationTip = "৫টি বোল্ড পয়েন্টের সাথে সুন্দরবন ও আবহাওয়া পরিবর্তনের বাস্তব উদাহরণ দেবে।", keyTerms = listOf("বরফ", "জলতল", "সুন্দরবন", "ঋতুচক্র", "জীববৈচিত্র্য"))
        )

        TopperSubjectTrack.PHYSICAL_SCIENCE -> listOf(
            TopperQuestion("ex_psc_3m_1", TopperSectionType.SECTION_D_BROAD, 3, "গ্যাসের আচরণ", "27°C উষ্ণতায় ও 760 mmHg চাপে কোনো নির্দিষ্ট ভরের গ্যাসের আয়তন 300 mL; উষ্ণতা বাড়িয়ে 127°C ও চাপ অর্ধেক করলে গ্যাসটির আয়তন কত হবে? (৩ নম্বর)", isTwisted = true, simpleMeaningBn = "সম্মিলিত গ্যাস সূত্র P₁V₁/T₁ = P₂V₂/T₂ দিয়ে V₂ নির্ণয় করো (উষ্ণতা কেলভিনে নিতে ভুলবে না!)।", modelAnswer = "• প্রদত্ত: P₁ = 760 mmHg, V₁ = 300 mL, T₁ = 27 + 273 = 300 K; P₂ = 380 mmHg, T₂ = 127 + 273 = 400 K।\n• সূত্র: P₁V₁/T₁ = P₂V₂/T₂ ⇒ V₂ = (760 × 300 × 400) / (300 × 380) = 2 × 400 = 800 mL।", presentationTip = "উষ্ণতা °C থেকে K (কেলভিন) না করলে পুরো অঙ্ক কাটা যায় — প্রথমেই +273 লিখবে।", keyTerms = listOf("300 k", "400 k", "800 ml")),
            TopperQuestion("ex_psc_3m_2", TopperSectionType.SECTION_D_BROAD, 3, "জৈব রসায়ন", "ইথিলিন (C₂H₄)-এর সাথে ব্রোমিন জলের বিক্রিয়া লেখো ও পলিথিন প্রস্তুতির সমীকরণ দাও। এই বিক্রিয়ার সাহায্যে কীভাবে ইথেন ও ইথিলিন শনাক্ত করা যায়? (৩ নম্বর)", isTwisted = false, modelAnswer = "• ব্রোমিন পরীক্ষা: লাল বর্ণের ব্রোমিন-জল (বা CCl₄ দ্রবণ)-এ ইথিলিন চালনা করলে বর্ণহীন ডাইব্রোমোইথেন (CH₂Br-CH₂Br) উৎপন্ন হয় (ইথেন বর্ণ দূর করে না)।\n• পলিমেরাইজেশন: n CH₂=CH₂ → (-CH₂-CH₂-)ₙ (উচ্চচাপ, 200°C, O₂ অনুঘটক)।", presentationTip = "৩ নম্বরের জৈব রসায়নে কাঠামোগত সমীকরণ ও বর্ণ পরিবর্তন অবশ্যই লিখবে।", keyTerms = listOf("বর্ণহীন", "ডাইব্রোমোইথেন", "পলিথিন", "ইথেন"))
        )

        TopperSubjectTrack.LIFE_SCIENCE -> listOf(
            TopperQuestion("ex_lsc_5m_1", TopperSectionType.SECTION_D_BROAD, 5, "অভিব্যক্তি ও অভিযোজন", "সুন্দরী গাছ, ক্যাকটাস ও উটের অভিযোজনগত বৈশিষ্ট্য লেখো: (১) সুন্দরী গাছের শ্বাসমূল ও জরায়ুজ অঙ্কুরোদ্গম (২) ক্যাকটাসের পর্ণকাণ্ড (৩) উটের RBC-র বৈশিষ্ট্য। (৫ নম্বর)", isTwisted = false, modelAnswer = "• সুন্দরী: লবণাক্ত কাদামাটিতে O₂ গ্রহণের জন্য শ্বাসমূল ও লবণাক্ত জল থেকে বীজ রক্ষায় জরায়ুজ অঙ্কুরোদ্গম।\n• ক্যাকটাস: বাষ্পমোচন রোধে পাতা কাঁটায় রূপান্তরিত এবং সালোকসংশ্লেষ ও জল সঞ্চয়ের জন্য কাণ্ড চ্যাপ্টা সবুজ পর্ণকাণ্ডে (Phylloclade) পরিণত।\n• উট: ডিম্বাকৃতি নিউক্লিয়াসবিহীন RBC ২৪০% পর্যন্ত জল শোষণ করে ফুলে উঠলেও ফেটে যায় না।", presentationTip = "প্রতিটি জীবের অঙ্গগত নাম + শারীরবৃত্তীয় কারণ আলাদাভাবে উল্লেখ করবে।", keyTerms = listOf("শ্বাসমূল", "জরায়ুজ", "পর্ণকাণ্ড", "ডিম্বাকৃতি", "rbc"))
        )

        TopperSubjectTrack.MATHEMATICS -> listOf(
            TopperQuestion("ex_mth_5m_1", TopperSectionType.SECTION_D_BROAD, 5, "উপপাদ্য ৪৯ / পিথাগোরাস", "প্রমাণ করো: যেকোনো সমকোণী ত্রিভুজের সমকৌণিক বিন্দু থেকে অতিভুজের ওপর লম্ব অঙ্কন করলে এই লম্বের উভয় পার্শ্বস্থ ত্রিভুজদ্বয় পরস্পর সদৃশ এবং তারা প্রত্যেকে মূল ত্রিভুজের সঙ্গে সদৃশ। (৫ নম্বর)", isTwisted = false, modelAnswer = "• প্রদত্ত: ΔABC সমকোণী ত্রিভুজ, ∠A = 90° এবং AD ⊥ BC।\n• প্রামাণ্য: ΔDBA ~ ΔABC, ΔDAC ~ ΔABC ও ΔDBA ~ ΔDAC।\n• প্রমাণ: ∠ADB = ∠BAC = 90° এবং সাধারণ কোণ ∠B ⇒ ΔDBA ~ ΔABC। অনুরূপে ΔDAC ~ ΔABC। অতএব তারা পরস্পর সদৃশ।", presentationTip = "উপপাদ্যে প্রদত্ত-প্রামাণ্য-প্রমাণ ও পরিষ্কার সমকোণী ত্রিভুজের চিত্র ছাড়া নম্বর সম্পূর্ণ হয় না।", keyTerms = listOf("প্রদত্ত", "প্রামাণ্য", "সদৃশ", "90°"))
        )

        TopperSubjectTrack.BENGALI_LITERATURE -> listOf(
            TopperQuestion("ex_bng_lit_5m_1", TopperSectionType.SECTION_D_BROAD, 5, "পথের দাবী", "‘পথের দাবী’ রচনায় গিরীশ মহাপাত্রের ছদ্মবেশ, বাচনভঙ্গি ও পুলিশি তল্লাশির মধ্যে শরৎচন্দ্র যে শ্লেষ ও চরিত্রবৈশিষ্ট্য ফুটিয়ে তুলেছেন তা বিশ্লেষণ করো। (৫ নম্বর)", isTwisted = false, modelAnswer = "• ভূমিকা: শরৎচন্দ্র চট্টোপাধ্যায়ের ‘পথের দাবী’ উপন্যাসের গিরীশ মহাপাত্র প্রকৃতপক্ষে বিপ্লবী সব্যসাচীর ছদ্মবেশ।\n• অদ্ভুত সাজসজ্জা: ফিনফিনে কালো মখমলের পাঞ্জাবি, বাহারে চুল, বাঘ-আঁকা রুমাল ও গাঁজার কলকে দিয়ে সে পুলিশের চোখে ধুলো দেয়।\n• বুদ্ধিদীপ্ত রসবোধ: নিমাইবাবুর জেরায় কাশতে কাশতে নিরীহ গাঁজাখোর সেজে পুরো তল্লাশিকে হাস্যকর করে তোলে।", presentationTip = "গদ্যের ৫ নম্বরের উত্তরে লেখক ও রচনার নামসহ টেক্সটের খুঁটিনাটি উল্লেখ করবে।", keyTerms = listOf("সব্যসাচী", "গিরীশ", "নিমাইবাবু", "ছদ্মবেশ"))
        )

        TopperSubjectTrack.ENGLISH_SEEN -> listOf(
            TopperQuestion("ex_eng_seen_2m_1", TopperSectionType.SECTION_C_SAQ_2M, 2, "Our Runaway Kite", "How did the kite-mending incident unexpectedly reunite Uncle Philip's separated family? (2 Marks)", isTwisted = false, modelAnswer = "The runaway kite patched with an old letter written by Aunt Esther carried the names of Philip, Claude, and Philippa. When Aunt Esther found the kite perched on a tree on the mainland, she recognized her own letter and wrote back to Big Half Moon.", presentationTip = "Write 2–3 crisp past-tense sentences quoting key names ('Aunt Esther', 'patched letter').", keyTerms = listOf("aunt esther", "letter", "big half moon"))
        )

        else -> WbbseCategoryQuestionEngine.buildTopperQuestions(
            category = track.examCategory,
            filter = TopperInlineQuestionFilter.LAQ,
            count = 15
        )
    }
}
