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
        shortBadgeBn = "২ নম্বর",
        subtitleBn = "সংক্ষিপ্ত উত্তর • টাইপ বা খাতার ছবি",
        defaultMarks = 2,
        batchSize = 15
    ),
    LAQ(
        id = "laq",
        labelBn = "বড় প্রশ্ন (LAQ)",
        shortBadgeBn = "৫ নম্বর",
        subtitleBn = "রচনাধর্মী • টাইপ বা খাতার ছবি",
        defaultMarks = 5,
        batchSize = 10
    )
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
            OnlineExamQuestionType.SAQ, OnlineExamQuestionType.LAQ -> {
                questions.count { q ->
                    !typedAnswers[q.id].isNullOrBlank() || !attachedPhotoPaths[q.id].isNullOrBlank()
                }
            }
        }

    companion object {
        val ALLOWED_COUNTS: List<Int> = listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 100, 120)
    }
}
