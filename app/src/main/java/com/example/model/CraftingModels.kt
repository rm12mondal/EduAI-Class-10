package com.example.model

import android.graphics.Bitmap

enum class CraftingAiEngine(
    val id: String,
    val titleBn: String,
    val subtitleBn: String
) {
    ONLINE(
        id = "online",
        titleBn = "অনলাইন AI (দ্রুত ও বিস্তারিত)",
        subtitleBn = "Gemini 3.8 Flash • ছবি যাচাই ও গভীর বোর্ড বিশ্লেষণ"
    ),
    OFFLINE(
        id = "offline",
        titleBn = "অফলাইন AI (ইন্টারনেট ছাড়াই)",
        subtitleBn = "লোকাল C++ Llama GGUF ইঞ্জিন"
    )
}

enum class CraftingTab(
    val id: String,
    val titleBn: String,
    val shortTitleBn: String
) {
    ANSWER_CRAFTING(
        id = "answer_crafting",
        titleBn = "বানিয়ে লেখার কৌশল ও যাচাই",
        shortTitleBn = "বানিয়ে লেখা ও যাচাই"
    ),
    ALL_IN_ONE_MERGER(
        id = "all_in_one_merger",
        titleBn = "অল-ইন-ওয়ান মাস্টার উত্তর",
        shortTitleBn = "অল-ইন-ওয়ান উত্তর"
    )
}

data class CraftingFormulaResult(
    val subject: WbbseSubject,
    val question: String,
    val introHookBn: String,
    val keyPointsBn: List<String>,
    val conclusionBn: String,
    val secretTipsBn: String,
    val engineSourceLabel: String
)

data class CraftingPhotoCheckResult(
    val subject: WbbseSubject,
    val question: String,
    val accuracyPercent: Int,
    val estimatedMarks: Double,
    val maxMarks: Int = 5,
    val scoreHeadlineBn: String,
    val strengthsBn: List<String>,
    val correctionsAndMissingBn: List<String>,
    val engineSourceLabel: String
)

data class CraftingMasterSection(
    val headingBn: String,
    val bodyBn: String
)

data class CraftingMasterAnswerResult(
    val subject: WbbseSubject,
    val chapterName: String,
    val mergedQuestions: List<String>,
    val titleBn: String,
    val sections: List<CraftingMasterSection>,
    val examHallGuideBn: List<String>,
    val engineSourceLabel: String
)

val CraftingSupportedSubjects: List<WbbseSubject> = listOf(
    WbbseSubject.BENGALI,
    WbbseSubject.ENGLISH,
    WbbseSubject.HISTORY,
    WbbseSubject.GEOGRAPHY,
    WbbseSubject.LIFE_SCIENCE,
    WbbseSubject.PHYSICAL_SCIENCE
)

data class CraftingUiState(
    val isOpen: Boolean = false,
    val selectedEngine: CraftingAiEngine = CraftingAiEngine.ONLINE,
    val selectedTab: CraftingTab = CraftingTab.ANSWER_CRAFTING,
    // Tab 1: Answer Crafting & Handwritten Photo Check
    val craftSubject: WbbseSubject = WbbseSubject.BENGALI,
    val craftQuestion: String = "",
    val isGeneratingFormula: Boolean = false,
    val formulaResult: CraftingFormulaResult? = null,
    val photoPreviewBitmap: Bitmap? = null,
    val isCheckingPhoto: Boolean = false,
    val photoCheckResult: CraftingPhotoCheckResult? = null,
    // Tab 2: All-in-One Multi-Question Merger
    val mergeSubject: WbbseSubject = WbbseSubject.HISTORY,
    val mergeChapter: String = "",
    val mergeQuestion1: String = "",
    val mergeQuestion2: String = "",
    val mergeQuestion3: String = "",
    val mergeQuestion4: String = "",
    val isGeneratingMasterAnswer: Boolean = false,
    val masterAnswerResult: CraftingMasterAnswerResult? = null,
    val errorMessage: String? = null
) {
    val enteredMergeQuestions: List<String>
        get() = listOf(mergeQuestion1, mergeQuestion2, mergeQuestion3, mergeQuestion4)
            .map { it.trim() }
            .filter { it.isNotBlank() }
}
