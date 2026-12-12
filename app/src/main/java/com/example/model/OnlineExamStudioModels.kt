package com.example.model

import androidx.compose.runtime.Immutable

enum class OnlineExamQuestionType(
    val id: String,
    val labelBn: String,
    val shortBadgeBn: String,
    val subtitleBn: String,
    val defaultMarks: Int,
    val batchSize: Int
) {
    MCQ(
        id = "mcq",
        labelBn = "MCQ",
        shortBadgeBn = "১ নম্বর",
        subtitleBn = "৪ অপশন • অটো-গ্রেড ও ব্যাখ্যা",
        defaultMarks = 1,
        batchSize = 15
    ),
    SAQ(
        id = "saq",
        labelBn = "SAQ",
        shortBadgeBn = "১ ও ২ নম্বর",
        subtitleBn = "সংক্ষিপ্ত উত্তর • টাইপ বা খাতার ছবি",
        defaultMarks = 2,
        batchSize = 15
    ),
    ANALYTICAL(
        id = "analytical",
        labelBn = "বিশ্লেষণধর্মী",
        shortBadgeBn = "৩ / ৪ নম্বর",
        subtitleBn = "বিশ্লেষণ ও ব্যাখ্যামূলক উত্তর • টাইপ বা খাতার ছবি",
        defaultMarks = 4,
        batchSize = 12
    ),
    LAQ(
        id = "laq",
        labelBn = "বড় প্রশ্ন (LAQ)",
        shortBadgeBn = "বোর্ড পূর্ণমান",
        subtitleBn = "রচনাধর্মী • টাইপ বা খাতার ছবি",
        defaultMarks = 5,
        batchSize = 10
    )
}

@Immutable
data class SubjectQuestionTypeSpec(
    val type: OnlineExamQuestionType,
    val labelBn: String,
    val marksBadgeBn: String,
    val subtitleBn: String,
    val allowedMarks: List<Int>,
    val defaultMarks: Int,
    val aiGenerationRule: String,
    val aiGradingRule: String
)

/**
 * Single source of truth for authentic WBBSE Madhyamik Class 10 subject-wise mark distributions.
 */
object WbbseMarkDistribution {

    fun getTypesForSubject(subject: WbbseSubject): List<SubjectQuestionTypeSpec> = when (subject) {
        WbbseSubject.HISTORY -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "৪ অপশন • অটো-গ্রেড ও ব্যাখ্যা (১ নম্বর)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark WBBSE History MCQ (4 distinct options).",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "SAQ / সংক্ষিপ্ত",
                marksBadgeBn = "১ ও ২ নম্বর",
                subtitleBn = "১ নম্বরের অতি-সংক্ষিপ্ত ও ২ নম্বরের সংক্ষিপ্ত উত্তর • টাইপ বা ছবি",
                allowedMarks = listOf(1, 2),
                defaultMarks = 2,
                aiGenerationRule = "Mix of 1-mark VSAQ and 2-mark WBBSE History SAQ (marks MUST be 1 or 2 only, NEVER 3/4/5).",
                aiGradingRule = "Grade strictly out of 1 or 2 marks checking exact historical dates, names, and facts."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.ANALYTICAL,
                labelBn = "বিশ্লেষণধর্মী",
                marksBadgeBn = "৪ নম্বর",
                subtitleBn = "টীকা ও বিশ্লেষণধর্মী উত্তর (৪ নম্বর) • ৭-৮ বাক্যে পয়েন্টসহ",
                allowedMarks = listOf(4),
                defaultMarks = 4,
                aiGenerationRule = "Strictly 4-mark WBBSE History Analytical Question (marks MUST be 4). Frame 7-8 sentence board-standard answers with 4 underlined points.",
                aiGradingRule = "Grade strictly out of 4 marks: 1m intro + 2.5m historical points/dates + 0.5m conclusion."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "বড় প্রশ্ন / LAQ",
                marksBadgeBn = "৮ নম্বর",
                subtitleBn = "রচনাধর্মী বড় প্রশ্ন (strictly ৮ নম্বর) • ভূমিকা + ৬-৮ পয়েন্ট + উপসংহার",
                allowedMarks = listOf(8),
                defaultMarks = 8,
                aiGenerationRule = "Strictly 8-mark WBBSE History Long Analytical Question (marks MUST be 8, NEVER 5). Include structured model answer with ভূমিকা, ৬-৮ উপশিরোনাম ও উপসংহার.",
                aiGradingRule = "Grade strictly out of 8 marks (NOT 5): 1m intro + 6m historical points/dates/personalities + 1m conclusion."
            )
        )

        WbbseSubject.GEOGRAPHY -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "৪ অপশন • অটো-গ্রেড ও ব্যাখ্যা (১ নম্বর)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark WBBSE Geography MCQ (4 options).",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "SAQ",
                marksBadgeBn = "১ ও ২ নম্বর",
                subtitleBn = "সংজ্ঞা, উদাহরণ ও সংক্ষিপ্ত প্রশ্ন (১ ও ২ নম্বর) • টাইপ বা ছবি",
                allowedMarks = listOf(1, 2),
                defaultMarks = 2,
                aiGenerationRule = "Mix of 1-mark VSAQ and 2-mark WBBSE Geography SAQ (definition + Indian example).",
                aiGradingRule = "Grade strictly out of 1 or 2 marks checking geographic terms and examples."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.ANALYTICAL,
                labelBn = "ব্যাখ্যামূলক",
                marksBadgeBn = "৩ নম্বর",
                subtitleBn = "পার্থক্য ও কারণ ব্যাখ্যা (৩ নম্বর) • ছক বা ছোট চিত্রসহ",
                allowedMarks = listOf(3),
                defaultMarks = 3,
                aiGenerationRule = "Strictly 3-mark WBBSE Geography Explanatory / Difference Question (marks MUST be 3).",
                aiGradingRule = "Grade strictly out of 3 marks: check 3 distinct points, comparison table or diagram."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "বড় প্রশ্ন / LAQ",
                marksBadgeBn = "৫ নম্বর",
                subtitleBn = "রচনাধর্মী সচিত্র বিবরণ (৫ নম্বর) • পেন্সিল চিত্র ও ভারতীয় উদাহরণ",
                allowedMarks = listOf(5),
                defaultMarks = 5,
                aiGenerationRule = "Strictly 5-mark WBBSE Geography Descriptive Question (marks MUST be 5; include labeled sketch diagram & Indian examples).",
                aiGradingRule = "Grade strictly out of 5 marks: 3.5m explanation/features + 1m pencil sketch diagram + 0.5m Indian examples."
            )
        )

        WbbseSubject.PHYSICAL_SCIENCE -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "৪ অপশন • অটো-গ্রেড ও ব্যাখ্যা (১ নম্বর)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark WBBSE Physical Science MCQ (4 options).",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "VSAQ / SAQ",
                marksBadgeBn = "১ ও ২ নম্বর",
                subtitleBn = "অতি-সংক্ষিপ্ত ও সংক্ষিপ্ত সূত্র/সংজ্ঞা (১ ও ২ নম্বর) • টাইপ বা ছবি",
                allowedMarks = listOf(1, 2),
                defaultMarks = 2,
                aiGenerationRule = "Mix of 1-mark VSAQ and 2-mark WBBSE Physical Science SAQ (marks MUST be 1 or 2 only).",
                aiGradingRule = "Grade strictly out of 1 or 2 marks checking scientific condition, equation, and SI/CGS unit."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "বড় প্রশ্ন / LAQ",
                marksBadgeBn = "৩ নম্বর",
                subtitleBn = "দীর্ঘ গাণিতিক, রশ্মিচিত্র ও প্রমাণ প্রশ্ন (strictly ৩ নম্বর)",
                allowedMarks = listOf(3),
                defaultMarks = 3,
                aiGenerationRule = "Strictly 3-mark WBBSE Physical Science Long Question (marks MUST be 3, NEVER 5 — e.g., 2+1 split, numericals, balanced chemical equations, or ray diagrams).",
                aiGradingRule = "Grade strictly out of 3 marks (NEVER 5): check formula/equation balance, conditions, ray diagram, and final SI/CGS unit."
            )
        )

        WbbseSubject.LIFE_SCIENCE -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "৪ অপশন • অটো-গ্রেড ও ব্যাখ্যা (১ নম্বর)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark WBBSE Life Science MCQ (4 options).",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "VSAQ / SAQ",
                marksBadgeBn = "১ ও ২ নম্বর",
                subtitleBn = "অতি-সংক্ষিপ্ত ও ২ নম্বরের জীববিজ্ঞান প্রশ্ন • টাইপ বা ছবি",
                allowedMarks = listOf(1, 2),
                defaultMarks = 2,
                aiGenerationRule = "Mix of 1-mark VSAQ and 2-mark WBBSE Life Science SAQ (marks MUST be 1 or 2).",
                aiGradingRule = "Grade strictly out of 1 or 2 marks checking scientific terminology and examples."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "বড় প্রশ্ন / LAQ",
                marksBadgeBn = "৫ নম্বর",
                subtitleBn = "৩+২ বিভাজন ও চিহ্নিত চিত্র অঙ্কন টিপসসহ (৫ নম্বর)",
                allowedMarks = listOf(5),
                defaultMarks = 5,
                aiGenerationRule = "Strictly 5-mark WBBSE Life Science Long Question (marks MUST be 5, structured as 3+2 split or labeled 2D diagram + 4 callouts + function tips).",
                aiGradingRule = "Grade strictly out of 5 marks (3+2 pattern): check diagram accuracy/4 labels or 5 key biological points."
            )
        )

        WbbseSubject.MATHEMATICS -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "৪ অপশন • দ্রুত গণনা ও অটো-গ্রেড (১ নম্বর)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark WBBSE Class 10 Mathematics MCQ (4 options).",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "SAQ",
                marksBadgeBn = "২ নম্বর",
                subtitleBn = "সংক্ষিপ্ত অঙ্ক ও শর্ট প্রশ্ন (strictly ২ নম্বর) • টাইপ বা ছবি",
                allowedMarks = listOf(2),
                defaultMarks = 2,
                aiGenerationRule = "Strictly 2-mark WBBSE Mathematics Short Answer Problem (marks MUST be 2).",
                aiGradingRule = "Grade strictly out of 2 marks checking formula, steps, and correct unit."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "বড় অঙ্ক ও উপপাদ্য / LAQ",
                marksBadgeBn = "৩, ৪ ও ৫ নম্বর",
                subtitleBn = "প্রয়োগ (৩), রাশিবিজ্ঞান/ত্রিকোণমিতি (৪) ও উপপাদ্য/সম্পাদ্য (৫ নম্বর)",
                allowedMarks = listOf(3, 4, 5),
                defaultMarks = 5,
                aiGenerationRule = "WBBSE Mathematics Long Problem (marks MUST be 3, 4, or 5 — 3m for algebra/application, 4m for statistics/trigonometry/heights, 5m for theorem/construction/arithmetic).",
                aiGradingRule = "Grade strictly out of the question's 3, 4, or 5 marks using WBBSE step-marking (প্রদত্ত, সূত্র, ধাপ, চিত্র, উত্তর)."
            )
        )

        WbbseSubject.BENGALI -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "গদ্য, পদ্য, কোনি ও ব্যাকরণ MCQ (১ নম্বর)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark WBBSE Bengali MCQ (4 options).",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "SAQ",
                marksBadgeBn = "১ ও ৩ নম্বর",
                subtitleBn = "১ নম্বরের অতি-সংক্ষিপ্ত/ব্যাকরণ ও ৩ নম্বরের ব্যাখ্যামূলক প্রশ্ন",
                allowedMarks = listOf(1, 3),
                defaultMarks = 3,
                aiGenerationRule = "WBBSE Bengali Short Questions strictly 1 mark (অতি-সংক্ষিপ্ত/ব্যাকরণ) or 3 marks (৬০ শব্দে প্রসঙ্গ ও তাৎপর্য).",
                aiGradingRule = "Grade strictly out of 1 or 3 marks checking source reference, spelling, and 60-word clarity."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "বড় প্রশ্ন ও প্রবন্ধ রচনা / LAQ",
                marksBadgeBn = "৫ ও ১০ নম্বর",
                subtitleBn = "রচনাধর্মী/কোনি/প্রতিবেদন (৫ নম্বর) ও প্রবন্ধ রচনা (১০ নম্বর)",
                allowedMarks = listOf(5, 10),
                defaultMarks = 5,
                aiGenerationRule = "WBBSE Bengali Broad Questions strictly 5 marks (গদ্য/পদ্য/কোনি/প্রতিবেদন/সংলাপ — ১৫০ শব্দ) OR 10 marks (প্রবন্ধ রচনা — ৪০০ শব্দ).",
                aiGradingRule = "Grade strictly out of 5 marks (150 words) or 10 marks for প্রবন্ধ রচনা (400 words, ভূমিকা-উপশিরোনাম-উপসংহার)."
            )
        )

        WbbseSubject.ENGLISH -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "Reading Comprehension & Grammar MCQ (1 Mark)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark WBBSE Class 10 English MCQ (4 options).",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "SAQ & Grammar",
                marksBadgeBn = "১ ও ২ নম্বর",
                subtitleBn = "Comprehension SAQ (2m) ও Grammar (Voice/Narration/Phrasal Verb — 1/2m)",
                allowedMarks = listOf(1, 2),
                defaultMarks = 2,
                aiGenerationRule = "WBBSE English SAQ & Grammar strictly 1 mark (Article/Preposition/Phrasal Verb/Transformation) or 2 marks (25-word Comprehension SAQ).",
                aiGradingRule = "Grade strictly out of 1 or 2 marks checking tense, grammar accuracy, and concise factual phrasing."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "Writing Skills / LAQ",
                marksBadgeBn = "১০ নম্বর",
                subtitleBn = "Paragraph, Notice, Editorial Letter, Report, Story ও Biography (strictly ১০ নম্বর)",
                allowedMarks = listOf(10),
                defaultMarks = 10,
                aiGenerationRule = "Strictly 10-mark WBBSE Madhyamik English Writing Skill (Paragraph, Notice, Editorial Letter, Report, Story, or Biography; marks MUST be 10, NEVER 5).",
                aiGradingRule = "Grade strictly out of 10 marks (NOT 5): format/heading/box/salutation (2m) + content & cohesion (5m) + grammar & vocabulary (3m)."
            )
        )
    }

    fun getSpec(subject: WbbseSubject, type: OnlineExamQuestionType): SubjectQuestionTypeSpec {
        val list = getTypesForSubject(subject)
        return list.firstOrNull { it.type == type } ?: list.last()
    }

    fun normalizeType(subject: WbbseSubject, type: OnlineExamQuestionType): OnlineExamQuestionType {
        val list = getTypesForSubject(subject)
        return if (list.any { it.type == type }) type else OnlineExamQuestionType.MCQ
    }

    fun enforceMarks(
        rawMarks: Int,
        subject: WbbseSubject,
        type: OnlineExamQuestionType,
        questionText: String = ""
    ): Int {
        val spec = getSpec(subject, type)
        if (spec.allowedMarks.size == 1) {
            return spec.allowedMarks.first()
        }
        if (subject == WbbseSubject.BENGALI && type == OnlineExamQuestionType.LAQ) {
            val lower = questionText.lowercase()
            val looksLikeEssay = lower.contains("প্রবন্ধ") || lower.contains("রচনা লেখো") || rawMarks >= 8
            return if (looksLikeEssay) 10 else 5
        }
        if (rawMarks in spec.allowedMarks) return rawMarks
        return spec.allowedMarks.minByOrNull { kotlin.math.abs(it - rawMarks) } ?: spec.defaultMarks
    }

    fun getEvaluatorMarkChoices(subject: WbbseSubject): List<Int> = when (subject) {
        WbbseSubject.HISTORY -> listOf(1, 2, 4, 8)
        WbbseSubject.GEOGRAPHY -> listOf(1, 2, 3, 5)
        WbbseSubject.PHYSICAL_SCIENCE -> listOf(1, 2, 3)
        WbbseSubject.LIFE_SCIENCE -> listOf(1, 2, 3, 5)
        WbbseSubject.MATHEMATICS -> listOf(1, 2, 3, 4, 5)
        WbbseSubject.BENGALI -> listOf(1, 3, 5, 10)
        WbbseSubject.ENGLISH -> listOf(1, 2, 10)
    }

    fun defaultEvaluatorMark(subject: WbbseSubject): Int = when (subject) {
        WbbseSubject.HISTORY -> 8
        WbbseSubject.GEOGRAPHY -> 5
        WbbseSubject.PHYSICAL_SCIENCE -> 3
        WbbseSubject.LIFE_SCIENCE -> 5
        WbbseSubject.MATHEMATICS -> 5
        WbbseSubject.BENGALI -> 5
        WbbseSubject.ENGLISH -> 10
    }

    fun buildSubjectDistributionRule(subject: WbbseSubject): String = when (subject) {
        WbbseSubject.HISTORY -> "History (ইতিহাস): MCQ=1m, VSAQ/SAQ=1 or 2m, Analytical=4m, Broad/LAQ=strictly 8m (NEVER 5m)."
        WbbseSubject.GEOGRAPHY -> "Geography (ভূগোল): MCQ=1m, VSAQ/SAQ=1 or 2m, Explanatory=3m, Broad/LAQ=5m."
        WbbseSubject.PHYSICAL_SCIENCE -> "Physical Science (ভৌত বিজ্ঞান): MCQ=1m, VSAQ/SAQ=1 or 2m, Long/LAQ=strictly 3m (NEVER 5m)."
        WbbseSubject.LIFE_SCIENCE -> "Life Science (জীবন বিজ্ঞান): MCQ=1m, VSAQ/SAQ=1 or 2m, Long/LAQ=5m (3+2 split with diagram)."
        WbbseSubject.MATHEMATICS -> "Mathematics (গণিত): MCQ=1m, SAQ=2m, Long/Theorem/Application/LAQ=3, 4 or 5m."
        WbbseSubject.BENGALI -> "Bengali (বাংলা): MCQ=1m, SAQ=1 or 3m, Broad=5m and Essay (প্রবন্ধ রচনা)=10m."
        WbbseSubject.ENGLISH -> "English (ইংরেজি): MCQ=1m, SAQ & Grammar=1 or 2m, Writing Skills (Paragraph/Notice/Letter/Report/Story/Biography)=strictly 10m."
    }
}

enum class OnlineExamStudioStage {
    SUBJECT_SELECT,
    CONFIG,
    GENERATING,
    ACTIVE_EXAM,
    EVALUATING,
    RESULT
}

@Immutable
data class OnlineExamQuestion(
    val id: String,
    val number: Int,
    val type: OnlineExamQuestionType,
    val chapterName: String,
    val questionText: String,
    val marks: Int,
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = -1,
    val explanationBn: String = "",
    val modelAnswerBn: String = "",
    val keyTerms: List<String> = emptyList()
)

@Immutable
data class OnlineExamQuestionEvaluation(
    val questionId: String,
    val questionNumber: Int,
    val obtainedMarks: Float,
    val maxMarks: Float,
    val isCorrect: Boolean,
    val mistakeSummaryBn: String,
    val modelAnswerBn: String,
    val feedbackBn: String
)

@Immutable
data class OnlineExamResultReport(
    val sessionId: String,
    val subject: WbbseSubject,
    val questionType: OnlineExamQuestionType,
    val chaptersLabelBn: String,
    val totalObtained: Float,
    val totalMaxMarks: Float,
    val accuracyPercent: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val xpAwarded: Int,
    val providerBadge: String,
    val overallVerdictBn: String,
    val questionResults: List<OnlineExamQuestionEvaluation>,
    val savedToResultsAndMistakeBook: Boolean = true
)

@Immutable
data class OnlineExamStudioUiState(
    val isOpen: Boolean = false,
    val stage: OnlineExamStudioStage = OnlineExamStudioStage.SUBJECT_SELECT,
    val selectedSubject: WbbseSubject? = null,
    val availableChapters: List<String> = emptyList(),
    val isFullSyllabus: Boolean = true,
    val selectedChapters: Set<String> = emptySet(),
    val selectedType: OnlineExamQuestionType = OnlineExamQuestionType.MCQ,
    val selectedCount: Int = 10,
    val generationProgressCurrent: Int = 0,
    val generationProgressTotal: Int = 0,
    val generationStatusBn: String = "",
    val questions: List<OnlineExamQuestion> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val mcqAnswers: Map<String, Int> = emptyMap(),
    val typedAnswers: Map<String, String> = emptyMap(),
    val attachedPhotoPaths: Map<String, String> = emptyMap(),
    val evaluationProgressBn: String = "",
    val resultReport: OnlineExamResultReport? = null,
    val errorMessage: String? = null
) {
    val answeredCount: Int
        get() = when (selectedType) {
            OnlineExamQuestionType.MCQ -> mcqAnswers.size
            OnlineExamQuestionType.SAQ,
            OnlineExamQuestionType.ANALYTICAL,
            OnlineExamQuestionType.LAQ -> {
                questions.count { q ->
                    !typedAnswers[q.id].isNullOrBlank() || !attachedPhotoPaths[q.id].isNullOrBlank()
                }
            }
        }

    companion object {
        val ALLOWED_COUNTS: List<Int> = listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 100, 120)
    }
}
