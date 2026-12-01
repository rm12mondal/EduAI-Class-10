package com.example.model

import androidx.compose.runtime.Immutable

/**
 * Selectable WBBSE Ten Years Board Exam slots (2017-2026) plus 3 Test Paper practice sets.
 */
enum class TenYearsPaperSlot(
    val id: String,
    val labelBn: String,
    val shortChipBn: String,
    val isTestPaper: Boolean,
    val yearNumber: Int?
) {
    Y2026("2026", "মাধ্যমিক ২০২৬", "২০২৬", false, 2026),
    Y2025("2025", "মাধ্যমিক ২০২৫", "২০২৫", false, 2025),
    Y2024("2024", "মাধ্যমিক ২০২৪", "২০২৪", false, 2024),
    Y2023("2023", "মাধ্যমিক ২০২৩", "২০২৩", false, 2023),
    Y2022("2022", "মাধ্যমিক ২০২২", "২০২২", false, 2022),
    Y2021("2021", "মাধ্যমিক ২০২১ (মডেল)", "২০২১", false, 2021),
    Y2020("2020", "মাধ্যমিক ২০২০", "২০২০", false, 2020),
    Y2019("2019", "মাধ্যমিক ২০১৯", "২০১৯", false, 2019),
    Y2018("2018", "মাধ্যমিক ২০১৮", "২০১৮", false, 2018),
    Y2017("2017", "মাধ্যমিক ২০১৭", "২০১৭", false, 2017),
    TP_SET_1("tp_set_1", "টেস্ট পেপার সেট ১ (পর্ষদ প্যাটার্ন)", "টেস্ট পেপার ১", true, null),
    TP_SET_2("tp_set_2", "টেস্ট পেপার সেট ২ (অ্যাডভান্সড)", "টেস্ট পেপার ২", true, null),
    TP_SET_3("tp_set_3", "টেস্ট পেপার সেট ৩ (ফাইনাল সাজেশন)", "টেস্ট পেপার ৩", true, null);

    companion object {
        fun fromId(id: String?): TenYearsPaperSlot =
            entries.firstOrNull { it.id == id } ?: Y2026
    }
}

enum class TenYearsStage {
    READ_REVISE,
    TIMED_TEST,
    TEST_RESULT
}

enum class TenYearsQuestionKind(val labelBn: String, val badgeBn: String) {
    MCQ("বহুনির্বাচনী (MCQ)", "MCQ"),
    SAQ("অতি-সংক্ষিপ্ত ও সংক্ষিপ্ত (SAQ)", "SAQ"),
    LONG_MATH("বড় প্রশ্ন / অঙ্ক", "বড় প্রশ্ন")
}

@Immutable
data class TenYearsQuestionItem(
    val id: String,
    val kind: TenYearsQuestionKind,
    val marks: Int,
    val questionText: String,
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = 0,
    val modelAnswerBn: String,
    val keyTerms: List<String> = emptyList(),
    val chapterTagBn: String = "",
    val boardTagBn: String = ""
)

@Immutable
data class TenYearsPaperContent(
    val subject: WbbseSubject,
    val slot: TenYearsPaperSlot,
    val sourceLabel: String,
    val durationMinutes: Int,
    val questions: List<TenYearsQuestionItem>,
    val isOnlineFreshSet: Boolean = false
) {
    val totalMarks: Int
        get() = questions.sumOf { it.marks }
}

@Immutable
data class TenYearsItemEvaluation(
    val question: TenYearsQuestionItem,
    val selectedMcqIndex: Int?,
    val typedAnswer: String,
    val photoPath: String?,
    val marksObtained: Int,
    val maxMarks: Int,
    val isCorrectOrPass: Boolean,
    val feedbackBn: String
)

@Immutable
data class TenYearsTestResult(
    val subject: WbbseSubject,
    val slot: TenYearsPaperSlot,
    val totalMarksObtained: Int,
    val totalMaxMarks: Int,
    val percentage: Int,
    val timeSpentSeconds: Int,
    val xpAwarded: Int,
    val sourceLabel: String,
    val evaluations: List<TenYearsItemEvaluation>
)

@Immutable
data class TenYearsExamUiState(
    val isOpen: Boolean = false,
    val stage: TenYearsStage = TenYearsStage.READ_REVISE,
    val selectedSubject: WbbseSubject = WbbseSubject.PHYSICAL_SCIENCE,
    val selectedSlot: TenYearsPaperSlot = TenYearsPaperSlot.Y2026,
    val currentPaper: TenYearsPaperContent? = null,
    val isGeneratingOnlinePaper: Boolean = false,
    val showAnswersInReadMode: Boolean = true,
    val remainingSeconds: Int = 20 * 60,
    val totalDurationSeconds: Int = 20 * 60,
    val isTimerPaused: Boolean = false,
    val selectedMcqAnswers: Map<String, Int> = emptyMap(),
    val typedAnswers: Map<String, String> = emptyMap(),
    val attachedPhotoPaths: Map<String, String> = emptyMap(),
    val isSubmittingTest: Boolean = false,
    val testResult: TenYearsTestResult? = null,
    val errorMessage: String? = null
)
