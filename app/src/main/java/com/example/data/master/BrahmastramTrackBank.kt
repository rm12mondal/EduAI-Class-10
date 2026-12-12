package com.example.data.master

import com.example.data.local.MasterDataEntity
import com.example.data.local.TopicImportance
import com.example.data.topper.TopperQuestionBank
import com.example.data.topper.TopperTopicQuestionBank
import com.example.model.BrahmastramExamQuestion
import com.example.model.BrahmastramGenerateType
import com.example.model.BrahmastramStudyNote
import com.example.model.BrahmastramTrack
import com.example.model.OnlineExamQuestionType
import com.example.model.TopperQuestion
import com.example.model.TopperSectionType
import com.example.model.WbbseMarkDistribution
import com.example.model.WbbseSubject

/**
 * Provides track-authentic Sure-Shot Notes and Exam Papers across ALL 12 Brahmastram tracks
 * (including কোনি ও বাংলা ব্যাকরণ, বঙ্গানুবাদ ও রচনা, English Grammar, Seen ও Unseen,
 * Paragraph ও Writing, plus all 7 core WBBSE subjects) with strict WBBSE Madhyamik marks.
 */
object BrahmastramTrackBank {

    fun getCuratedTrackNotes(
        track: BrahmastramTrack,
        completedIds: Set<String>,
        masterNotes: List<MasterDataEntity> = emptyList(),
        targetCount: Int = 20
    ): List<BrahmastramStudyNote> {
        val subj = track.linkedSubject
        val baseNotes = BrahmastramOfflineBank.getCuratedNotes(subj, completedIds)
        val topperPool = (TopperTopicQuestionBank.getTopicPool(track.linkedTopperTrack) +
            TopperQuestionBank.getTwistedQuestions(track.linkedTopperTrack))
            .distinctBy { it.questionText.trim().lowercase() }

        val mcqFallbackPool = TopperTopicQuestionBank.getExpandedMcqPool(track.linkedTopperTrack, 40)
            .filter { it.options.size >= 4 && it.correctOptionIndex in it.options.indices }

        val result = LinkedHashMap<String, BrahmastramStudyNote>()

        fun addNote(note: BrahmastramStudyNote) {
            val key = note.title.trim().lowercase()
            if (key.isNotBlank() && !result.containsKey(key)) {
                val id = "br_${track.id}_${result.size + 1}"
                result[key] = note.copy(id = id, isCompleted = id in completedIds)
            }
        }

        // Route specialized / distinct 16-category tracks cleanly via WbbseCategoryQuestionEngine + curated notes
        val specializedTracks = setOf(
            BrahmastramTrack.BENGALI_PRABANDHA,
            BrahmastramTrack.BENGALI_SIRAJ,
            BrahmastramTrack.BENGALI_BONGANUBAD,
            BrahmastramTrack.ENGLISH_SEEN,
            BrahmastramTrack.ENGLISH_UNSEEN,
            BrahmastramTrack.ENGLISH_VOCABULARY,
            BrahmastramTrack.HISTORY_AND_GEOGRAPHY
        )
        if (track in specializedTracks) {
            WbbseCategoryQuestionEngine.buildBrahmastramNotesForCategory(
                category = track.examCategory,
                completedIds = completedIds,
                masterNotes = masterNotes,
                targetCount = targetCount
            ).forEach(::addNote)
        }

        // For specialized sub-tracks, prioritize track-specific notes & topic pool first!
        when (track) {
            BrahmastramTrack.BENGALI_KONI -> {
                baseNotes.filter {
                    it.chapter.contains("কোনি") || it.title.contains("কোনি") || it.title.contains("ক্ষিতীশ")
                }.forEach(::addNote)
                topperPoolToNotes(track, topperPool, mcqFallbackPool).forEach(::addNote)
                baseNotes.forEach(::addNote)
            }

            BrahmastramTrack.BENGALI_GRAMMAR -> {
                baseNotes.filter {
                    it.chapter.contains("ব্যাকরণ") || it.title.contains("কারক") ||
                        it.title.contains("সমাস") || it.title.contains("বাক্য") || it.title.contains("বাচ্য")
                }.forEach(::addNote)
                topperPoolToNotes(track, topperPool, mcqFallbackPool).forEach(::addNote)
                baseNotes.forEach(::addNote)
            }

            BrahmastramTrack.BENGALI_WRITING -> {
                baseNotes.filter {
                    it.chapter.contains("নির্মিতি") || it.chapter.contains("রচনা") ||
                        it.chapter.contains("প্রতিবেদন") || it.title.contains("রচনা") || it.title.contains("সংলাপ")
                }.forEach(::addNote)
                topperPoolToNotes(track, topperPool, mcqFallbackPool).forEach(::addNote)
                baseNotes.forEach(::addNote)
            }

            BrahmastramTrack.ENGLISH_GRAMMAR -> {
                baseNotes.filter {
                    it.chapter.contains("Grammar", ignoreCase = true) ||
                        it.title.contains("Voice", ignoreCase = true) ||
                        it.title.contains("Narration", ignoreCase = true) ||
                        it.title.contains("Phrasal", ignoreCase = true) ||
                        it.title.contains("Joining", ignoreCase = true)
                }.forEach(::addNote)
                topperPoolToNotes(track, topperPool, mcqFallbackPool).forEach(::addNote)
                baseNotes.forEach(::addNote)
            }

            BrahmastramTrack.ENGLISH_UNSEEN -> {
                baseNotes.filter {
                    it.chapter.contains("Unseen", ignoreCase = true) ||
                        it.title.contains("Unseen", ignoreCase = true)
                }.forEach(::addNote)
                topperPoolToNotes(track, topperPool, mcqFallbackPool).forEach(::addNote)
                baseNotes.forEach(::addNote)
            }

            BrahmastramTrack.ENGLISH_WRITING -> {
                baseNotes.filter {
                    it.chapter.contains("Writing", ignoreCase = true) ||
                        it.title.contains("Notice", ignoreCase = true) ||
                        it.title.contains("Letter", ignoreCase = true) ||
                        it.title.contains("Report", ignoreCase = true) ||
                        it.title.contains("Biography", ignoreCase = true) ||
                        it.title.contains("Story", ignoreCase = true) ||
                        it.title.contains("Paragraph", ignoreCase = true)
                }.forEach(::addNote)
                topperPoolToNotes(track, topperPool, mcqFallbackPool).forEach(::addNote)
                baseNotes.forEach(::addNote)
            }

            else -> {
                baseNotes.forEach(::addNote)
                topperPoolToNotes(track, topperPool, mcqFallbackPool).forEach(::addNote)
            }
        }

        // Supplement with Room master notes if targetCount > 20 (e.g. 30..60 notes requested)
        if (result.size < targetCount) {
            masterNotes.filter {
                WbbseSubject.fromId(it.subjectId)?.let { s -> track.examCategory.matchesSubject(s) } ?: false
            }.forEachIndexed { idx, mn ->
                if (result.size >= targetCount) return@forEachIndexed
                val linkedMcq = mcqFallbackPool.getOrNull(idx % mcqFallbackPool.size.coerceAtLeast(1))
                val rawMarks = WbbseMarkDistribution.enforceMarks(
                    rawMarks = track.examCategory.defaultLaqMarks,
                    category = track.examCategory,
                    type = OnlineExamQuestionType.LAQ,
                    questionText = mn.topicTitle
                )
                val pyq = StrictWbbsePrecisionEngine.getPyqTrend(subj.id, mn.chapterName, mn.topicTitle, TopicImportance.VVI)
                addNote(
                    BrahmastramStudyNote(
                        id = "mn_${track.id}_${mn.id}",
                        chapter = mn.chapterName,
                        title = mn.topicTitle,
                        marksWeight = rawMarks,
                        pyqBadge = "${pyq.yearsBadge} • ${pyq.probabilityBadge}",
                        sureShotNoteBn = MathUnicodeFormatter.format("${mn.content}\n\n💡 বোর্ড টিপ: ${mn.examTip.ifBlank { "মূল সূত্র ও কীওয়ার্ড আন্ডারলাইন করে লেখো।" }}"),
                        topperWritingStructureBn = StrictWbbsePrecisionEngine.formatTopperAnswerSheet(mn.content, subj, rawMarks),
                        keyFormulaOrFact = MathUnicodeFormatter.format(mn.keyFormulaOrFact.ifBlank { mn.keywords }),
                        examQuestionPrompt = linkedMcq?.questionText ?: "‘${mn.topicTitle}’ — মূল বোর্ড তথ্যটি চিহ্নিত করো:",
                        mcqOptions = linkedMcq?.options ?: emptyList(),
                        correctOptionIndex = linkedMcq?.correctOptionIndex ?: 0
                    )
                )
            }
        }

        // Expand further from Topper SAQ/LAQ pools if user asked for 30..60 notes
        if (result.size < targetCount) {
            val extraExpanded = TopperTopicQuestionBank.getExpandedLaqPool(track.linkedTopperTrack, targetCount) +
                TopperTopicQuestionBank.getExpandedSaqPool(track.linkedTopperTrack, targetCount)
            topperPoolToNotes(track, extraExpanded, mcqFallbackPool).forEach { note ->
                if (result.size < targetCount) addNote(note)
            }
        }

        return result.values.take(targetCount)
    }

    private fun topperPoolToNotes(
        track: BrahmastramTrack,
        pool: List<TopperQuestion>,
        mcqFallbackPool: List<TopperQuestion>
    ): List<BrahmastramStudyNote> {
        val subj = track.linkedSubject
        return pool.mapIndexed { idx, tq ->
            val qType = when (tq.section) {
                TopperSectionType.SECTION_A_MCQ -> OnlineExamQuestionType.MCQ
                TopperSectionType.SECTION_B_VSAQ, TopperSectionType.SECTION_C_SAQ_2M -> OnlineExamQuestionType.SAQ
                TopperSectionType.SECTION_D_BROAD, TopperSectionType.SECTION_E_SPECIAL -> OnlineExamQuestionType.LAQ
            }
            val enforcedMarks = WbbseMarkDistribution.enforceMarks(
                rawMarks = tq.marks,
                category = track.examCategory,
                type = qType,
                questionText = tq.questionText
            )
            val pyq = StrictWbbsePrecisionEngine.getPyqTrend(subj.id, tq.chapter, tq.questionText.take(40), TopicImportance.VVI)
            val fallbackMcq = if (tq.options.size >= 4) tq else mcqFallbackPool.getOrNull(idx % mcqFallbackPool.size.coerceAtLeast(1))
            val noteBody = buildString {
                if (tq.simpleMeaningBn.isNotBlank()) {
                    appendLine("🔍 সহজ প্রশ্ন বিশ্লেষণ: ${tq.simpleMeaningBn}")
                    appendLine()
                }
                appendLine(tq.modelAnswer.ifBlank { tq.questionText })
                if (tq.presentationTip.isNotBlank()) {
                    appendLine()
                    append("💡 বোর্ড টিপ: ${tq.presentationTip}")
                }
            }
            BrahmastramStudyNote(
                id = "tp_${track.id}_${tq.id}",
                chapter = tq.chapter,
                title = tq.questionText.take(78).let { if (tq.questionText.length > 78) "$it…" else it },
                marksWeight = enforcedMarks,
                pyqBadge = "${pyq.yearsBadge} • ${pyq.probabilityBadge}",
                sureShotNoteBn = MathUnicodeFormatter.format(noteBody),
                topperWritingStructureBn = StrictWbbsePrecisionEngine.formatTopperAnswerSheet(
                    tq.modelAnswer.ifBlank { tq.questionText },
                    subj,
                    enforcedMarks
                ),
                keyFormulaOrFact = MathUnicodeFormatter.format(
                    tq.keyTerms.takeIf { it.isNotEmpty() }?.joinToString(" • ") ?: tq.chapter
                ),
                examQuestionPrompt = MathUnicodeFormatter.format(fallbackMcq?.questionText ?: tq.questionText),
                mcqOptions = fallbackMcq?.options?.take(4)?.map { MathUnicodeFormatter.format(it) } ?: emptyList(),
                correctOptionIndex = (fallbackMcq?.correctOptionIndex ?: 0).coerceIn(0, 3)
            )
        }
    }

    /**
     * Generates an exact-count (10/20/30/40/50/60) offline exam question paper for any [BrahmastramTrack]
     * and [BrahmastramGenerateType] with strict subject-authentic WBBSE marks.
     */
    fun buildOfflineGeneratedPaper(
        track: BrahmastramTrack,
        type: BrahmastramGenerateType,
        count: Int,
        currentNotes: List<BrahmastramStudyNote>
    ): List<BrahmastramExamQuestion> {
        val requestedCategoryTypes = when (type) {
            BrahmastramGenerateType.MCQ -> setOf(OnlineExamQuestionType.MCQ)
            BrahmastramGenerateType.SAQ -> setOf(OnlineExamQuestionType.SAQ)
            BrahmastramGenerateType.LAQ -> setOf(OnlineExamQuestionType.ANALYTICAL, OnlineExamQuestionType.LAQ)
            else -> setOf(OnlineExamQuestionType.MCQ, OnlineExamQuestionType.SAQ, OnlineExamQuestionType.ANALYTICAL, OnlineExamQuestionType.LAQ)
        }
        val categoryPrimary = WbbseCategoryQuestionEngine.buildBrahmastramQuestionsForCategory(
            category = track.examCategory,
            requestedTypes = requestedCategoryTypes,
            count = count
        )
        if (categoryPrimary.size >= count && track in setOf(
                BrahmastramTrack.BENGALI_PRABANDHA,
                BrahmastramTrack.BENGALI_SIRAJ,
                BrahmastramTrack.BENGALI_BONGANUBAD,
                BrahmastramTrack.ENGLISH_VOCABULARY,
                BrahmastramTrack.HISTORY_AND_GEOGRAPHY
            )
        ) {
            return categoryPrimary.take(count)
        }

        val subj = track.linkedSubject
        val topperTrack = track.linkedTopperTrack

        val mcqs = mutableListOf<BrahmastramExamQuestion>()
        val saqs = mutableListOf<BrahmastramExamQuestion>()
        val laqs = mutableListOf<BrahmastramExamQuestion>()

        // Seed MCQs from current notes + expanded pool
        currentNotes.forEachIndexed { idx, n ->
            if (n.mcqOptions.size >= 4 && n.correctOptionIndex in n.mcqOptions.indices) {
                val trap = StrictWbbsePrecisionEngine.detectQuestionTraps(n.examQuestionPrompt)
                mcqs.add(
                    BrahmastramExamQuestion(
                        id = "br_gen_note_mcq_$idx",
                        sourceNoteId = n.id,
                        chapter = n.chapter,
                        questionText = n.examQuestionPrompt,
                        marks = 1,
                        options = n.mcqOptions,
                        correctOptionIndex = n.correctOptionIndex,
                        modelAnswer = "${n.mcqOptions[n.correctOptionIndex]} — ${n.keyFormulaOrFact}",
                        trapKeywords = trap.detectedTraps,
                        questionType = OnlineExamQuestionType.MCQ
                    )
                )
            }
        }
        TopperTopicQuestionBank.getExpandedMcqPool(topperTrack, (count + 15).coerceAtLeast(30))
            .shuffled()
            .forEachIndexed { idx, tq ->
                if (tq.options.size >= 4 && tq.correctOptionIndex in tq.options.indices) {
                    val trap = StrictWbbsePrecisionEngine.detectQuestionTraps(tq.questionText)
                    mcqs.add(
                        BrahmastramExamQuestion(
                            id = "br_gen_mcq_${track.id}_$idx",
                            sourceNoteId = tq.id,
                            chapter = tq.chapter,
                            questionText = MathUnicodeFormatter.format(tq.questionText),
                            marks = 1,
                            options = tq.options.take(4).map { MathUnicodeFormatter.format(it) },
                            correctOptionIndex = tq.correctOptionIndex,
                            modelAnswer = MathUnicodeFormatter.format(tq.modelAnswer),
                            trapKeywords = trap.detectedTraps,
                            questionType = OnlineExamQuestionType.MCQ
                        )
                    )
                }
            }

        // Seed SAQs with authentic subject marks
        TopperTopicQuestionBank.getExpandedSaqPool(topperTrack, (count + 15).coerceAtLeast(30))
            .shuffled()
            .forEachIndexed { idx, tq ->
                val authenticMarks = WbbseMarkDistribution.enforceMarks(
                    rawMarks = tq.marks,
                    subject = subj,
                    type = OnlineExamQuestionType.SAQ,
                    questionText = tq.questionText
                )
                val trap = StrictWbbsePrecisionEngine.detectQuestionTraps(tq.questionText)
                saqs.add(
                    BrahmastramExamQuestion(
                        id = "br_gen_saq_${track.id}_$idx",
                        sourceNoteId = tq.id,
                        chapter = tq.chapter,
                        questionText = MathUnicodeFormatter.format(tq.questionText),
                        marks = authenticMarks,
                        options = emptyList(),
                        correctOptionIndex = -1,
                        modelAnswer = MathUnicodeFormatter.format(tq.modelAnswer),
                        trapKeywords = trap.detectedTraps,
                        questionType = OnlineExamQuestionType.SAQ
                    )
                )
            }

        // Seed LAQs with strict subject-authentic marks (History=8, PhySci=3, EngWriting=10, Geo/Life/Math/Ben=5)
        TopperTopicQuestionBank.getExpandedLaqPool(topperTrack, (count + 15).coerceAtLeast(30))
            .shuffled()
            .forEachIndexed { idx, tq ->
                val rawTargetType = if (subj == WbbseSubject.HISTORY && tq.marks == 4) {
                    OnlineExamQuestionType.ANALYTICAL
                } else if (subj == WbbseSubject.GEOGRAPHY && tq.marks == 3) {
                    OnlineExamQuestionType.ANALYTICAL
                } else {
                    OnlineExamQuestionType.LAQ
                }
                val authenticMarks = WbbseMarkDistribution.enforceMarks(
                    rawMarks = tq.marks,
                    category = track.examCategory,
                    type = rawTargetType,
                    questionText = tq.questionText
                )
                val trap = StrictWbbsePrecisionEngine.detectQuestionTraps(tq.questionText)
                laqs.add(
                    BrahmastramExamQuestion(
                        id = "br_gen_laq_${track.id}_$idx",
                        sourceNoteId = tq.id,
                        chapter = tq.chapter,
                        questionText = MathUnicodeFormatter.format(tq.questionText),
                        marks = authenticMarks,
                        options = emptyList(),
                        correctOptionIndex = -1,
                        modelAnswer = MathUnicodeFormatter.format(tq.modelAnswer),
                        trapKeywords = trap.detectedTraps,
                        questionType = rawTargetType
                    )
                )
            }

        val uniqueMcqs = mcqs.distinctBy { it.questionText.trim().lowercase() }
        val uniqueSaqs = saqs.distinctBy { it.questionText.trim().lowercase() }
        val uniqueLaqs = laqs.distinctBy { it.questionText.trim().lowercase() }

        val combined = when (type) {
            BrahmastramGenerateType.MCQ -> uniqueMcqs.take(count)
            BrahmastramGenerateType.SAQ -> uniqueSaqs.take(count)
            BrahmastramGenerateType.LAQ -> uniqueLaqs.take(count)
            BrahmastramGenerateType.MIXED_PAPER,
            BrahmastramGenerateType.SURE_SHOT_NOTES -> {
                val mcqTarget = (count * 0.50f).toInt().coerceAtLeast(1)
                val saqTarget = (count * 0.30f).toInt().coerceAtLeast(1)
                val laqTarget = (count - mcqTarget - saqTarget).coerceAtLeast(1)
                val picked = mutableListOf<BrahmastramExamQuestion>()
                picked.addAll(uniqueMcqs.take(mcqTarget))
                picked.addAll(uniqueSaqs.take(saqTarget))
                picked.addAll(uniqueLaqs.take(laqTarget))
                if (picked.size < count) {
                    val used = picked.map { it.questionText.trim().lowercase() }.toMutableSet()
                    (uniqueMcqs + uniqueSaqs + uniqueLaqs).forEach { q ->
                        if (picked.size < count && used.add(q.questionText.trim().lowercase())) {
                            picked.add(q)
                        }
                    }
                }
                picked.take(count)
            }
        }

        // Top-up safety if any narrow filter has slightly fewer items than requested
        if (combined.size < count) {
            val allFallback = (uniqueMcqs + uniqueSaqs + uniqueLaqs)
            val used = combined.map { it.questionText.trim().lowercase() }.toMutableSet()
            val extra = allFallback.filter { used.add(it.questionText.trim().lowercase()) }
                .take(count - combined.size)
            return (combined + extra).take(count)
        }
        return combined
    }
}
