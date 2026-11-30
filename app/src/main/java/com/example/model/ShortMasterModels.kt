package com.example.model

enum class ShortMasterQuestionKind(val badgeBn: String) {
    MCQ("MCQ • ১ নম্বর"),
    SAQ("SAQ • ১ নম্বর")
}

enum class ShortMasterScopeMode(
    val id: String,
    val titleBn: String,
    val shortTabBn: String,
    val subtitleBn: String
) {
    CHAPTER_WISE(
        id = "chapter",
        titleBn = "অধ্যায়ভিত্তিক পরীক্ষা",
        shortTabBn = "অধ্যায়ভিত্তিক",
        subtitleBn = "নির্দিষ্ট অধ্যায় • ১০ / ২০ / ৩০টি প্রশ্ন"
    ),
    FULL_SYLLABUS(
        id = "full",
        titleBn = "সম্পূর্ণ সিলেবাস টেস্ট",
        shortTabBn = "সম্পূর্ণ সিলেবাস",
        subtitleBn = "সম্পূর্ণ বই • ৩০ / ৪০ / ৫০ / ৬০ / ১০০টি প্রশ্ন"
    )
}

enum class ShortMasterTestMode(
    val id: String,
    val titleBn: String,
    val shortLabelBn: String,
    val subtitleBn: String
) {
    MCQ(
        id = "mcq",
        titleBn = "MCQ পরীক্ষা",
        shortLabelBn = "MCQ",
        subtitleBn = "৪টি অপশন • তাৎক্ষণিক উত্তর যাচাই"
    ),
    SAQ(
        id = "saq",
        titleBn = "SAQ পরীক্ষা",
        shortLabelBn = "SAQ",
        subtitleBn = "১ নম্বরের অতি-সংক্ষিপ্ত প্রশ্ন ও কীওয়ার্ড চেক"
    ),
    MIXED(
        id = "mixed",
        titleBn = "মিক্সড (MCQ + SAQ)",
        shortLabelBn = "মিক্সড",
        subtitleBn = "বোর্ড প্যাটার্ন অনুযায়ী MCQ ও SAQ একসাথে"
    )
}

enum class ShortMasterStage {
    HUB,
    CONFIG,
    ACTIVE_TEST,
    RESULT
}

enum class ShortMasterChallengeKind(val labelBn: String) {
    STANDARD("স্ট্যান্ডার্ড টেস্ট"),
    QUICK_WIN("২ মি. কুইক উইন"),
    BOSS_FIGHT("বস ফাইট চ্যালেঞ্জ")
}

data class ShortMasterChapterMeta(
    val chapterName: String,
    val orderIndex: Int,
    val taggedBankCount: Int = 0
)

data class ShortMasterQuestion(
    val id: String,
    val subject: WbbseSubject,
    val chapter: String,
    val kind: ShortMasterQuestionKind,
    val questionText: String,
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = -1,
    val idealAnswer: String = "",
    val matchKeywords: List<String> = emptyList(),
    val explanation: String = ""
)

data class ShortMasterAnswerState(
    val selectedOptionIndex: Int? = null,
    val saqTypedAnswer: String = "",
    val saqChecked: Boolean = false,
    val saqKeywordMatched: Boolean = false,
    val saqMarkedCorrect: Boolean? = null
) {
    fun isAnswered(kind: ShortMasterQuestionKind): Boolean = when (kind) {
        ShortMasterQuestionKind.MCQ -> selectedOptionIndex != null
        ShortMasterQuestionKind.SAQ -> saqMarkedCorrect != null || saqTypedAnswer.isNotBlank()
    }
}

data class ShortMasterResultItem(
    val indexNumber: Int,
    val question: ShortMasterQuestion,
    val userAnswerDisplay: String,
    val correctAnswerDisplay: String,
    val isCorrect: Boolean,
    val wasSkipped: Boolean
)

data class ShortMasterResultSummary(
    val subject: WbbseSubject,
    val scopeMode: ShortMasterScopeMode = ShortMasterScopeMode.FULL_SYLLABUS,
    val chapterName: String? = null,
    val testMode: ShortMasterTestMode,
    val challengeKind: ShortMasterChallengeKind = ShortMasterChallengeKind.STANDARD,
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val skippedCount: Int,
    val accuracyPercent: Int,
    val elapsedSeconds: Int,
    val autoRevisionQueuedCount: Int,
    val earnedXp: Int = 0,
    val maxComboStreak: Int = 0,
    val hitTwoXCombo: Boolean = false,
    val bossCrownUnlocked: Boolean = false,
    val bossCrownAlreadyOwned: Boolean = false,
    val allItems: List<ShortMasterResultItem>,
    val wrongItems: List<ShortMasterResultItem>
)

data class ShortMasterSubjectStats(
    val subject: WbbseSubject,
    val bankCapacity: Int = 1000,
    val loadedMcqCount: Int = 0,
    val loadedSaqCount: Int = 0
)

data class ShortMasterUiState(
    val isOpen: Boolean = false,
    val stage: ShortMasterStage = ShortMasterStage.HUB,
    val hubSessionNonce: Long = 0L,
    val isLoadingBank: Boolean = false,
    val selectedSubject: WbbseSubject? = null,
    val scopeMode: ShortMasterScopeMode = ShortMasterScopeMode.CHAPTER_WISE,
    val availableChapters: List<ShortMasterChapterMeta> = emptyList(),
    val selectedChapter: String? = null,
    val selectedMode: ShortMasterTestMode = ShortMasterTestMode.MCQ,
    val selectedQuestionCount: Int = 30, // Full Syllabus: 30, 40, 50, 60, 100
    val chapterQuestionCount: Int = 10,  // Chapter-wise: 10, 20, 30
    val availableCounts: List<Int> = listOf(30, 40, 50, 60, 100),
    val chapterAvailableCounts: List<Int> = listOf(10, 20, 30),
    val subjectStats: Map<WbbseSubject, ShortMasterSubjectStats> = emptyMap(),
    val activeQuestions: List<ShortMasterQuestion> = emptyList(),
    val challengeKind: ShortMasterChallengeKind = ShortMasterChallengeKind.STANDARD,
    val liveConsecutiveCorrect: Int = 0,
    val maxConsecutiveCorrect: Int = 0,
    val liveEarnedXp: Int = 0,
    val currentIndex: Int = 0,
    val answers: Map<String, ShortMasterAnswerState> = emptyMap(),
    val elapsedSeconds: Int = 0,
    val result: ShortMasterResultSummary? = null,
    val errorMessage: String? = null
) {
    val currentQuestion: ShortMasterQuestion? get() = activeQuestions.getOrNull(currentIndex)
    val answeredCount: Int
        get() = activeQuestions.count { q -> answers[q.id]?.isAnswered(q.kind) == true }
    val activeRequestedCount: Int
        get() = if (scopeMode == ShortMasterScopeMode.CHAPTER_WISE) chapterQuestionCount else selectedQuestionCount
}
