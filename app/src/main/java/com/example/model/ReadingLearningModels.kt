package com.example.model

import androidx.compose.runtime.Immutable

enum class VoiceSpeakerRole(val badgeBn: String) {
    NARRATOR("পাঠক"),
    MALE("পুরুষ কণ্ঠ"),
    FEMALE("নারী কণ্ঠ")
}

/**
 * Lightweight zero-bloat 2D Jetpack Compose Canvas vector illustration types
 * covering every WBBSE Class 10 chapter across all 7 subjects.
 */
enum class ReadingDiagramType {
    // Mathematics (8)
    MATH_QUADRATIC_PARABOLA,
    MATH_INTEREST_GROWTH,
    MATH_CIRCLE_THEOREM,
    MATH_TANGENT_SIMILARITY,
    MATH_CUBOID_CYLINDER,
    MATH_CONE_SPHERE,
    MATH_TRIG_HEIGHT_DISTANCE,
    MATH_STATISTICS_OGIVE,

    // Physical Science (6)
    PS_ATMOSPHERE_LAYERS,
    PS_GAS_HEAT_GRAPHS,
    PS_OPTICS_LENS_PRISM,
    PS_ELECTRIC_CIRCUIT,
    PS_ATOM_BONDING,
    PS_ORGANIC_CARBON,

    // Life Science (5)
    LS_NEURON_REFLEX,
    LS_CELL_DIVISION_CHROMOSOME,
    LS_DNA_HEREDITY,
    LS_EVOLUTION_ADAPTATION,
    LS_ECOSYSTEM_NITROGEN,

    // Geography (4)
    GEO_RIVER_LANDFORMS,
    GEO_MONSOON_OCEAN,
    GEO_INDIA_MAP,
    GEO_SATELLITE_TOPO,

    // History (2)
    HIST_TIMELINE_REFORM,
    HIST_TIMELINE_FREEDOM,

    // Bengali & English Literary Scenes (5)
    LIT_VILLAGE_WRITER,
    LIT_RIVER_SEA_NATURE,
    LIT_SWIMMING_POOL_KONI,
    LIT_HEROIC_FREEDOM,
    LIT_FRIENDSHIP_FESTIVAL
}

@Immutable
data class ReadingSegment(
    val id: String,
    val speakerName: String = "",
    val speakerRole: VoiceSpeakerRole = VoiceSpeakerRole.NARRATOR,
    val text: String,
    val bengaliTranslation: String = "",
    val keyLineMeaning: String = ""
)

@Immutable
data class MathSolvedProblem(
    val id: String,
    val title: String,
    val problemStatement: String,
    val methodAndFormulaBn: String,
    val steps: List<String>,
    val finalAnswer: String
)

@Immutable
data class ReadingDeepDiveItem(
    val id: String,
    val titleBn: String,
    val bodyBn: String,
    val sourceBadge: String
)

@Immutable
data class ReadingQuizItem(
    val id: String,
    val isMcq: Boolean,
    val question: String,
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val modelAnswer: String,
    val explanationBn: String
)

@Immutable
data class ReadingChapterContent(
    val id: String,
    val subject: WbbseSubject,
    val chapterNumber: Int,
    val title: String,
    val categoryTag: String,
    val authorOrPoet: String = "",
    val sourceInfo: String = "",
    val summaryBn: String = "",
    val diagramType: ReadingDiagramType = ReadingDiagramType.LIT_VILLAGE_WRITER,
    val diagramCaptionBn: String = "",
    val segments: List<ReadingSegment> = emptyList(),
    val mathProblems: List<MathSolvedProblem> = emptyList(),
    val mathPracticePrompts: List<String> = emptyList(),
    val chapterQuizBank: List<ReadingQuizItem> = emptyList()
)

@Immutable
data class ReadingAudioState(
    val isEngineReady: Boolean = false,
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val activeSegmentIndex: Int = -1,
    val totalSegments: Int = 0,
    val speed: Float = 1.0f,
    val isBengaliTranslationAudio: Boolean = false,
    val activeVoiceLabel: String = ""
)

@Immutable
data class ReadingMathPhotoEvaluation(
    val problemIndex: Int,
    val problemText: String,
    val photoPath: String,
    val marksObtained: Int,
    val maxMarks: Int,
    val stepAnalysis: List<String>,
    val mistakesBn: String,
    val modelSolutionBn: String,
    val overallFeedbackBn: String,
    val evaluatorSource: String
)

@Immutable
data class ReadingQuickTestResult(
    val chapterTitle: String,
    val subject: WbbseSubject,
    val totalQuestions: Int,
    val correctCount: Int,
    val percentage: Int,
    val xpAwarded: Int,
    val sourceLabel: String,
    val itemFeedbacks: List<ReadingQuizItemFeedback>
)

@Immutable
data class ReadingQuizItemFeedback(
    val item: ReadingQuizItem,
    val userSelectedMcqIndex: Int?,
    val userTypedSaq: String,
    val isCorrect: Boolean
)

enum class ReadingStage {
    SUBJECT_GRID,
    CHAPTER_LIST,
    READER,
    QUICK_TEST,
    TEST_RESULT
}

enum class ReadingChapterTab(val labelBn: String) {
    READING_AUDIO("রিডিং ও অডিও"),
    SMART_LEARNING_FEYNMAN("স্মার্ট লার্নিং ও ফেইনম্যান")
}

@Immutable
data class ReadingLearningUiState(
    val isOpen: Boolean = false,
    val stage: ReadingStage = ReadingStage.SUBJECT_GRID,
    val selectedSubject: WbbseSubject? = null,
    val chaptersForSubject: List<ReadingChapterContent> = emptyList(),
    val selectedChapter: ReadingChapterContent? = null,
    val activeChapterTab: ReadingChapterTab = ReadingChapterTab.READING_AUDIO,
    val showEnglishBengaliTranslation: Boolean = false,
    val audioState: ReadingAudioState = ReadingAudioState(),
    // Online AI Deep Dive State ("AI দিয়ে আরও বিস্তারিত পড়ো")
    val isLoadingDeepDive: Boolean = false,
    val deepDiveItems: List<ReadingDeepDiveItem> = emptyList(),
    // Inline Feynman Check State ("AI-কে পড়া বোঝাও") inside Tab 2
    val feynmanInputText: String = "",
    val isEvaluatingFeynman: Boolean = false,
    val feynmanScoreOutOf10: Int? = null,
    val feynmanFeedbackBn: String? = null,
    // Non-Math Quick Test State
    val isPreparingQuiz: Boolean = false,
    val quizSourceLabel: String = "অফলাইন অধ্যায়ভিত্তিক কুইজ",
    val quizItems: List<ReadingQuizItem> = emptyList(),
    val mcqAnswers: Map<String, Int> = emptyMap(),
    val saqAnswers: Map<String, String> = emptyMap(),
    val testResult: ReadingQuickTestResult? = null,
    // Math Practice Photo Checker State
    val activeMathProblemIndex: Int = 0,
    val mathPhotoPaths: Map<Int, String> = emptyMap(),
    val isEvaluatingMathPhoto: Boolean = false,
    val mathEvaluations: Map<Int, ReadingMathPhotoEvaluation> = emptyMap(),
    val errorMessage: String? = null
) {
    val isMathSelected: Boolean
        get() = selectedSubject == WbbseSubject.MATHEMATICS
}
