package com.example.model

/**
 * A selectable chapter or explicit syllabus sub-section inside "📚 ডিপ লার্নিং".
 */
data class DeepLearningChapterItem(
    val id: String,
    val subject: WbbseSubject,
    val sectionLabelBn: String,
    val titleBn: String,
    val subtitleBn: String,
    val authenticMarksHintBn: String,
    val chapterNumber: Int,
    val chapterMatchKey: String
)

/**
 * One page / deep-dive section inside Tab 1 (সম্পূর্ণ অধ্যায়ের সহজ ও গভীর ব্যাখ্যা).
 */
data class DeepExplanationPage(
    val pageNumber: Int,
    val headingBn: String,
    val bodyParagraphs: List<String>,
    val realLifeExampleBn: String,
    val underlineKeywordsBn: List<String>
)

/**
 * One rule, formula, date, or grammar pattern inside Tab 2.
 */
data class DeepRuleOrFormula(
    val badgeBn: String,
    val titleBn: String,
    val formulaOrRuleText: String,
    val exampleOrUseBn: String
)

/**
 * Subject-authentic WBBSE board model question-answer inside Tab 3.
 */
data class DeepBoardAnswer(
    val marks: Int,
    val marksLabelBn: String,
    val questionBn: String,
    val modelAnswerBn: String,
    val boardScoringTipBn: String
)

/**
 * Visual diagram / flowchart / scientific cross-section specification rendered natively
 * on Jetpack Compose Canvas + labeled nodes inside chat bubbles and reader.
 */
enum class DeepDiagramKind(val labelBn: String) {
    FLOWCHART("ফ্লোচার্ট / ধাপ-চিত্র"),
    MIND_MAP("মাইন্ড-ম্যাপ"),
    CYCLE("চক্রাকার প্রক্রিয়া"),
    TIMELINE("ঐতিহাসিক সময়রেখা"),
    LABELED_SCIENCE("চিহ্নিত বিজ্ঞান / ভূগোল চিত্র"),
    GEOMETRY("জ্যামিতিক উপপাদ্য / পরিমিতি চিত্র")
}

data class DeepDiagramNode(
    val label: String,
    val detail: String = ""
)

data class DeepDiagramSpec(
    val kind: DeepDiagramKind,
    val titleBn: String,
    val subtitleBn: String,
    val centerLabelBn: String,
    val nodes: List<DeepDiagramNode>,
    val captionBn: String = ""
)

/**
 * Complete offline-cached Deep Learning chapter bundle saved inside Saved Study Vault.
 */
data class DeepChapterContent(
    val chapterId: String,
    val subjectId: String,
    val subjectNameBn: String,
    val sectionLabelBn: String,
    val chapterTitleBn: String,
    val overviewSummaryBn: String,
    val explanationPages: List<DeepExplanationPage>,
    val keyRulesAndFormulas: List<DeepRuleOrFormula>,
    val boardModelAnswers: List<DeepBoardAnswer>,
    val defaultDiagram: DeepDiagramSpec,
    val sourceBadge: String,
    val savedAtEpochMs: Long,
    val isFromVaultCache: Boolean = false
)

/**
 * Quick action chips inside the Context-Aware Chapter Chat Box.
 */
enum class DeepChatQuickAction(val labelBn: String) {
    SIMPLIFY_WRITING("✍️ আরও সহজ করে লিখে বোঝাও"),
    AUDIO_EXPLAIN("🔊 অডিওতে পড়ে ও বুঝিয়ে শোনাও"),
    DIAGRAM_VISUAL("🖼️ ছবি / ডায়াগ্রাম তৈরি করে বোঝাও")
}

data class DeepChatMessage(
    val id: Long,
    val isUser: Boolean,
    val text: String,
    val sourceBadge: String = "",
    val diagramSpec: DeepDiagramSpec? = null,
    val timestampMs: Long = System.currentTimeMillis()
)

data class DeepLearningAudioState(
    val isReady: Boolean = false,
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val activeSourceId: String = "",
    val activeTitleBn: String = "",
    val currentChunkIndex: Int = 0,
    val totalChunks: Int = 0,
    val speed: Float = 1.0f,
    val voiceStatusBn: String = ""
)
