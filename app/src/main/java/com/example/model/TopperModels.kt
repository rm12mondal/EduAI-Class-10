package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * All 16 unified WBBSE Class 10 Madhyamik exam tracks synced 1:1 with [ALL_WBBSE_EXAM_CATEGORIES]
 * across Topper Set 1, Twisted Challenge, and 15-Minute Topper Capsule.
 */
enum class TopperSubjectTrack(
    val id: String,
    val examCategory: WbbseExamCategory,
    val shortPillLabel: String = examCategory.shortPillBn,
    val bengaliName: String = examCategory.titleBn,
    val englishName: String = examCategory.englishName,
    val linkedSubject: WbbseSubject = examCategory.linkedSubject,
    val totalRotationalSets: Int = 8,
    val blueprintSummaryBn: String = examCategory.blueprintSummaryBn,
    val accentColor: Color = examCategory.accentColor,
    val icon: ImageVector = examCategory.icon
) {
    BENGALI_LITERATURE(id = "topper_bengali", examCategory = WbbseExamCategory.BENGALI_LITERATURE),
    BENGALI_PRABANDHA(id = "topper_bengali_prabandha", examCategory = WbbseExamCategory.BENGALI_PRABANDHA, totalRotationalSets = 6),
    BENGALI_SIRAJ(id = "topper_bengali_siraj", examCategory = WbbseExamCategory.BENGALI_SIRAJ, totalRotationalSets = 6),
    BENGALI_KONI(id = "topper_koni_grammar", examCategory = WbbseExamCategory.BENGALI_KONI, totalRotationalSets = 6),
    BENGALI_GRAMMAR(id = "topper_bengali_grammar", examCategory = WbbseExamCategory.BENGALI_GRAMMAR, totalRotationalSets = 6),
    BENGALI_BONGANUBAD(id = "topper_bengali_bonganubad", examCategory = WbbseExamCategory.BENGALI_BONGANUBAD, totalRotationalSets = 6),
    BENGALI_WRITING(id = "topper_bengali_writing", examCategory = WbbseExamCategory.BENGALI_WRITING, totalRotationalSets = 6),
    ENGLISH_SEEN(id = "topper_english", examCategory = WbbseExamCategory.ENGLISH_SEEN),
    ENGLISH_UNSEEN(id = "topper_english_seen_unseen", examCategory = WbbseExamCategory.ENGLISH_UNSEEN, totalRotationalSets = 6),
    ENGLISH_GRAMMAR(id = "topper_english_grammar", examCategory = WbbseExamCategory.ENGLISH_GRAMMAR, totalRotationalSets = 6),
    ENGLISH_VOCABULARY(id = "topper_english_vocabulary", examCategory = WbbseExamCategory.ENGLISH_VOCABULARY, totalRotationalSets = 6),
    ENGLISH_WRITING(id = "topper_english_writing", examCategory = WbbseExamCategory.ENGLISH_WRITING, totalRotationalSets = 6),
    MATHEMATICS(id = "topper_math", examCategory = WbbseExamCategory.MATHEMATICS),
    PHYSICAL_SCIENCE(id = "topper_physical_science", examCategory = WbbseExamCategory.PHYSICAL_SCIENCE),
    LIFE_SCIENCE(id = "topper_life_science", examCategory = WbbseExamCategory.LIFE_SCIENCE),
    HISTORY_AND_GEOGRAPHY(id = "topper_history_geography", examCategory = WbbseExamCategory.HISTORY_AND_GEOGRAPHY);

    companion object {
        fun fromId(id: String?): TopperSubjectTrack = when (id) {
            "topper_history", "topper_geography", "topper_history_geography" -> HISTORY_AND_GEOGRAPHY
            else -> entries.firstOrNull { it.id == id } ?: PHYSICAL_SCIENCE
        }

        fun fromCategory(category: WbbseExamCategory): TopperSubjectTrack =
            entries.firstOrNull { it.examCategory == category } ?: PHYSICAL_SCIENCE

        fun fromSubject(subject: WbbseSubject): TopperSubjectTrack =
            fromCategory(WbbseExamCategory.defaultForSubject(subject))
    }
}

enum class TopperInlineQuestionFilter(
    val labelBn: String,
    val subtitleBn: String
) {
    MCQ("MCQ", "১ নম্বরের বহুবিকল্প প্রশ্ন"),
    SAQ("SAQ", "সংক্ষিপ্ত ১ ও ২/৩ নম্বরের প্রশ্ন"),
    LAQ("বড় প্রশ্ন / LAQ", "বিষয়ভিত্তিক বোর্ড পূর্ণমানের বড় প্রশ্ন"),
    MIXED("মিক্সড পূর্ণাঙ্গ সেট", "MCQ + SAQ + বড় প্রশ্ন সমন্বিত পূর্ণাঙ্গ সেট")
}

enum class TopperSectionType(
    val code: String,
    val bengaliTitle: String,
    val timingBucket: TimingBucket
) {
    SECTION_A_MCQ("A", "বিভাগ ‘ক’ — MCQ (বহুবিকল্প)", TimingBucket.MCQ),
    SECTION_B_VSAQ("B", "বিভাগ ‘খ’ — VSAQ / অতিসংক্ষিপ্ত (১ নম্বর)", TimingBucket.SAQ),
    SECTION_C_SAQ_2M("C", "বিভাগ ‘গ’ — বিশ্লেষণধর্মী SAQ (২ নম্বর)", TimingBucket.SAQ),
    SECTION_D_BROAD("D", "বিভাগ ‘ঘ’ — বড় প্রশ্ন (৩/৪/৫/৮ নম্বর)", TimingBucket.BROAD),
    SECTION_E_SPECIAL("E", "বিভাগ ‘ঙ’ — কোনি / Writing / ম্যাপ পয়েন্টিং", TimingBucket.BROAD)
}

enum class TimingBucket(val bengaliLabel: String, val targetBoardMinutes: Int) {
    MCQ("বিভাগ ক (MCQ)", 25),
    SAQ("বিভাগ খ ও গ (VSAQ / SAQ)", 55),
    BROAD("বিভাগ ঘ ও ঙ (বড় প্রশ্ন / ম্যাপ)", 100)
}

data class TopperQuestion(
    val id: String,
    val section: TopperSectionType,
    val marks: Int,
    val chapter: String,
    val questionText: String,
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = -1,
    val isTwisted: Boolean = false,
    val simpleMeaningBn: String = "",
    val modelAnswer: String,
    val presentationTip: String,
    val keyTerms: List<String> = emptyList()
)

data class TopperPaper(
    val setNumber: Int,
    val track: TopperSubjectTrack,
    val title: String,
    val blueprintSubtitle: String,
    val isTwistedChallenge: Boolean,
    val isCapsule15Min: Boolean,
    val isMistakeRecovery: Boolean,
    val fullMarks: Int,
    val durationSeconds: Long,
    val sourceBadge: String,
    val previousYearTrendSummary: String,
    val questions: List<TopperQuestion>
)

data class SectionTimeBreakdown(
    val mcqSeconds: Long = 0L,
    val saqSeconds: Long = 0L,
    val broadSeconds: Long = 0L
) {
    val totalSeconds: Long get() = mcqSeconds + saqSeconds + broadSeconds
}

data class TopperQuestionFeedback(
    val question: TopperQuestion,
    val marksAwarded: Float,
    val maxMarks: Float,
    val isCorrectOrStrong: Boolean,
    val studentSummary: String,
    val feedbackNote: String,
    val decoderNoteBn: String?,
    val presentationTip: String,
    val modelAnswer: String
)

data class TopperSubmissionReport(
    val paperTitle: String,
    val track: TopperSubjectTrack,
    val setNumber: Int,
    val obtainedMarks: Float,
    val totalMarks: Float,
    val readinessPercent: Int,
    val verdictTitle: String, // "তুমি কতটা ভালো করেছ"
    val strengths: String,
    val mistakesAndMissingKeywords: String,
    val improvementAdvice: String,
    val pacingAdviceBn: String,
    val timeBreakdown: SectionTimeBreakdown,
    val questionFeedbacks: List<TopperQuestionFeedback>,
    val evaluatorSource: String,
    val offlinePhotoWarning: String? = null
)

data class SubjectMasteryStatus(
    val track: TopperSubjectTrack,
    val completedSetsCount: Int,
    val totalSetsCount: Int,
    val coveredPercent: Int,
    val remainingSetsCount: Int,
    val pendingMistakesCount: Int
)
