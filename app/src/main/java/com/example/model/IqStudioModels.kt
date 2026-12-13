package com.example.model

import androidx.compose.runtime.Immutable

enum class IqStudioTab(
    val titleBn: String,
    val emoji: String
) {
    BOARD_EXAM("বোর্ড পরীক্ষা", "📝"),
    SMART_READING("স্মার্ট রিডিং", "📖"),
    MEMORIZER("মুখস্থ মাস্টার", "🧠"),
    ASK_MENTOR("Ask IQ Mentor", "🤖")
}

enum class IqBoardQuestionFormat(
    val labelBn: String,
    val badgeBn: String
) {
    COLUMN_MATCH("ক-স্তম্ভ ও খ-স্তম্ভ মেলানো", "স্তম্ভ মেলানো"),
    TRUE_FALSE("সত্য / মিথ্যা (শুদ্ধ / অশুদ্ধ)", "সত্য/মিথ্যা"),
    ENGLISH_UNSEEN_TF_SS("English Unseen T/F + Supporting Statement", "T/F + Quote"),
    FILL_IN_BLANK("শূন্যস্থান পূরণ", "শূন্যস্থান"),
    ASSERTION_REASON("বিবৃতি ও সঠিক ব্যাখ্যা", "বিবৃতি-ব্যাখ্যা"),
    MCQ("বহুবিকল্পভিত্তিক (MCQ)", "MCQ (১)"),
    SAQ("সংক্ষিপ্ত প্রশ্ন (SAQ)", "SAQ"),
    LAQ("বড় / বিশ্লেষণধর্মী প্রশ্ন (LAQ)", "বড় প্রশ্ন (LAQ)")
}

enum class IqTestSize(
    val labelBn: String,
    val shortBadgeBn: String,
    val questionCount: Int,
    val isFullMock90: Boolean
) {
    TEN("১০টি প্রশ্ন", "১০ প্রশ্ন", 10, false),
    TWENTY("২০টি প্রশ্ন", "২০ প্রশ্ন", 20, false),
    THIRTY("৩০টি প্রশ্ন", "৩০ প্রশ্ন", 30, false),
    FULL_90("পূর্ণাঙ্গ ৯০ নম্বরের বোর্ড মক টেস্ট", "৯০ নম্বর", 36, true)
}

@Immutable
data class IqMatchPair(
    val leftIndex: Int,
    val leftText: String,
    val rightText: String
)

@Immutable
data class IqBoardQuestion(
    val id: String,
    val number: Int,
    val format: IqBoardQuestionFormat,
    val subject: WbbseSubject,
    val chapter: String,
    val marks: Int,
    val prompt: String,
    val passageExcerpt: String = "",
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = -1,
    val matchPairs: List<IqMatchPair> = emptyList(),
    val shuffledRightOptions: List<String> = emptyList(),
    val correctMatchMap: Map<Int, String> = emptyMap(),
    val correctBooleanAnswer: Boolean? = null,
    val supportingStatementExpected: String = "",
    val expectedBlankAnswers: List<String> = emptyList(),
    val assertionText: String = "",
    val reasonOptions: List<String> = emptyList(),
    val modelAnswer: String,
    val diagramTip: String = "",
    val keyTerms: List<String> = emptyList()
)

@Immutable
data class IqBoardQuestionEvaluation(
    val questionId: String,
    val questionNumber: Int,
    val format: IqBoardQuestionFormat,
    val obtainedMarks: Float,
    val maxMarks: Float,
    val isCorrect: Boolean,
    val userResponseSummary: String,
    val redPenNoteBn: String,
    val modelAnswerBn: String
)

@Immutable
data class IqBoardExamResult(
    val subject: WbbseSubject,
    val testSize: IqTestSize,
    val chapterFilter: String,
    val obtainedMarks: Float,
    val maxMarks: Float,
    val accuracyPercent: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val verdictBn: String,
    val evaluations: List<IqBoardQuestionEvaluation>,
    val savedToVault: Boolean = true
)

@Immutable
data class IqReadingSection(
    val id: String,
    val chapter: String,
    val title: String,
    val badge: String,
    val summaryBn: String,
    val keyFactsOrFormulas: List<String>,
    val sampleQaPrompt: String,
    val sampleQaAnswer: String,
    val examTipBn: String
)

@Immutable
data class IqFlashcardItem(
    val id: String,
    val chapter: String,
    val frontPrompt: String,
    val backAnswer: String,
    val fillBlankPrompt: String,
    val blankAnswer: String,
    val hint: String
)

enum class IqMemorizerMode(val labelBn: String) {
    FLIP_CARDS("১. ফ্ল্যাশকার্ড"),
    BLANK_TESTER("২. শূন্যস্থান মুখস্থ"),
    RAPID_SELF_TEST("৩. দ্রুত স্ব-মূল্যায়ন")
}

@Immutable
data class IqMentorMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val sourceBadge: String = "",
    val photoPath: String? = null,
    val timestampMs: Long = System.currentTimeMillis()
)
