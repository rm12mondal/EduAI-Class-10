package com.example.viewmodel

import android.content.Context
import android.net.Uri
import com.example.data.ai.MultiProviderOnlineAiClient
import com.example.data.ai.OnlineApiKeyStore
import com.example.data.exam.ExamVaultManager
import com.example.data.exam.OnlineExamStudioService
import com.example.data.exam.ShortMasterLocalBank
import com.example.data.local.ExamAttemptEntity
import com.example.data.local.MasterDataEntity
import com.example.data.local.StudyRepository
import com.example.data.local.TopperMistakeEntity
import com.example.data.master.WbbseCategoryQuestionEngine
import com.example.data.media.NotebookImageHelper
import com.example.model.ExamVaultQuestionItem
import com.example.model.OnlineExamQuestionType
import com.example.model.OnlineExamResultReport
import com.example.model.OnlineExamStudioStage
import com.example.model.OnlineExamStudioUiState
import com.example.model.TopperSubjectTrack
import com.example.model.WbbseExamCategory
import com.example.model.WbbseMarkDistribution
import com.example.model.WbbseSubject
import com.example.ui.master.HundredSetRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Dedicated controller for the zero-chatting "অনলাইন MCQ, SAQ ও বড় প্রশ্ন" (Online Exam Studio).
 * Manages step-by-step configuration, batched unique exam generation, photo/text answering,
 * AI evaluation, and automatic syncing to Results ("ফলাফল"), Mistake Book ("ভুলের খাতা"), and XP.
 */
class OnlineExamStudioController(
    private val appContext: Context,
    private val scope: CoroutineScope,
    private val studyRepository: StudyRepository,
    private val gamificationController: GamificationController,
    private val getMasterNotes: () -> List<MasterDataEntity>
) {
    private val service = OnlineExamStudioService(appContext)
    private val _state = MutableStateFlow(OnlineExamStudioUiState())
    val state: StateFlow<OnlineExamStudioUiState> = _state.asStateFlow()

    private var activeJob: Job? = null

    fun open() {
        _state.update {
            it.copy(
                isOpen = true,
                stage = OnlineExamStudioStage.SUBJECT_SELECT,
                errorMessage = null
            )
        }
    }

    fun close() {
        activeJob?.cancel()
        activeJob = null
        _state.update {
            it.copy(
                isOpen = false,
                errorMessage = null
            )
        }
    }

    fun goBack(): Boolean {
        val current = _state.value
        return when (current.stage) {
            OnlineExamStudioStage.SUBJECT_SELECT -> {
                close()
                true
            }
            OnlineExamStudioStage.CONFIG -> {
                _state.update { it.copy(stage = OnlineExamStudioStage.SUBJECT_SELECT, errorMessage = null) }
                true
            }
            OnlineExamStudioStage.GENERATING -> {
                activeJob?.cancel()
                activeJob = null
                _state.update { it.copy(stage = OnlineExamStudioStage.CONFIG, errorMessage = null) }
                true
            }
            OnlineExamStudioStage.ACTIVE_EXAM -> {
                _state.update { it.copy(stage = OnlineExamStudioStage.CONFIG, errorMessage = null) }
                true
            }
            OnlineExamStudioStage.EVALUATING -> {
                activeJob?.cancel()
                activeJob = null
                _state.update { it.copy(stage = OnlineExamStudioStage.ACTIVE_EXAM, errorMessage = null) }
                true
            }
            OnlineExamStudioStage.RESULT -> {
                _state.update { it.copy(stage = OnlineExamStudioStage.CONFIG, errorMessage = null) }
                true
            }
        }
    }

    fun selectSubject(subject: WbbseSubject) {
        selectCategory(WbbseExamCategory.defaultForSubject(subject))
    }

    fun selectCategory(category: WbbseExamCategory) {
        scope.launch {
            val chapters = withContext(Dispatchers.Default) {
                getChaptersForCategory(category)
            }
            _state.update {
                val normalizedType = WbbseMarkDistribution.normalizeType(category, it.selectedType)
                it.copy(
                    isOpen = true,
                    selectedSubject = category.linkedSubject,
                    selectedCategory = category,
                    availableChapters = chapters,
                    isFullSyllabus = true,
                    selectedChapters = emptySet(),
                    selectedType = normalizedType,
                    stage = OnlineExamStudioStage.CONFIG,
                    errorMessage = null
                )
            }
        }
    }

    private fun getChaptersForCategory(category: WbbseExamCategory): List<String> = when (category) {
        WbbseExamCategory.BENGALI_LITERATURE ->
            HundredSetRepository.getChapterTitlesForSubject(WbbseSubject.BENGALI)
                .filterIndexed { idx, _ -> idx < 12 || idx == 18 }
        WbbseExamCategory.BENGALI_PRABANDHA -> listOf(
            "১. হারিয়ে যাওয়া কালি কলম (শ্রীপান্থ)",
            "২. বাংলা ভাষায় বিজ্ঞান (রাজশেখর বসু)"
        )
        WbbseExamCategory.BENGALI_SIRAJ -> listOf(
            "নাটক: মেবার পতন (দ্বিজেন্দ্রলাল রায় — ৪ নম্বর) [2028 সিলেবাস]",
            "সিরাজদ্দৌলা (শচীন্দ্রনাথ সেনগুপ্ত — ৪ নম্বর)"
        )
        WbbseExamCategory.BENGALI_KONI -> listOf(
            "কোনি (মতি নন্দী — সম্পূর্ণ সহায়ক পাঠ • ৫ নম্বর)"
        )
        WbbseExamCategory.BENGALI_GRAMMAR -> listOf(
            "১. কারক ও অকারক সম্পর্ক",
            "২. সমাস ও ব্যাসবাক্য",
            "৩. বাক্য পরিবর্তন (সরল, জটিল, যৌগিক)",
            "৪. বাচ্য পরিবর্তন (কর্তৃ, কর্ম, ভাব, কর্মকর্তৃ)"
        )
        WbbseExamCategory.BENGALI_BONGANUBAD -> listOf(
            "ইংরেজি অনুচ্ছেদ থেকে বাংলা ভাবানুবাদ (৪ নম্বর)"
        )
        WbbseExamCategory.BENGALI_WRITING -> listOf(
            "১. কাল্পনিক সংলাপ (৫ নম্বর)",
            "২. সংবাদ প্রতিবেদন রচনা (৫ নম্বর)",
            "৩. প্রবন্ধ রচনা (৪০০ শব্দ — ১০ নম্বর)"
        )
        WbbseExamCategory.ENGLISH_SEEN ->
            HundredSetRepository.getChapterTitlesForSubject(WbbseSubject.ENGLISH).take(8)
        WbbseExamCategory.ENGLISH_UNSEEN -> listOf(
            "Newspaper Report & Current Affairs Unseen",
            "Science, Environment & Biography Unseen",
            "True/False + Supporting Statement Practice"
        )
        WbbseExamCategory.ENGLISH_GRAMMAR -> listOf(
            "Proper Form of Verbs / Tense",
            "Articles & Prepositions",
            "Voice & Narration Change",
            "Phrasal Verbs (Group Verbs)",
            "Joining, Splitting & Transformation"
        )
        WbbseExamCategory.ENGLISH_VOCABULARY -> listOf(
            "Unseen Synonym Finding (4 × 2 = 8 Marks)"
        )
        WbbseExamCategory.ENGLISH_WRITING -> listOf(
            "Paragraph Writing (10m)",
            "School Notice Writing (10m)",
            "Editorial / Formal Letter (10m)",
            "Personal Letter (10m)",
            "Newspaper Report (10m)",
            "Story Writing with Moral (10m)",
            "Biography Writing (10m)",
            "Process Writing (10m)"
        )
        WbbseExamCategory.MATHEMATICS,
        WbbseExamCategory.PHYSICAL_SCIENCE,
        WbbseExamCategory.LIFE_SCIENCE ->
            HundredSetRepository.getChapterTitlesForSubject(category.linkedSubject)
                .ifEmpty {
                    ShortMasterLocalBank.getChaptersForSubject(category.linkedSubject, getMasterNotes()).map { it.chapterName }
                }
        WbbseExamCategory.HISTORY_AND_GEOGRAPHY ->
            HundredSetRepository.getChapterTitlesForSubject(WbbseSubject.HISTORY).map { "ইতিহাস: $it" } +
                HundredSetRepository.getChapterTitlesForSubject(WbbseSubject.GEOGRAPHY).map { "ভূগোল: $it" }
    }

    fun selectFullSyllabus() {
        _state.update {
            it.copy(isFullSyllabus = true, selectedChapters = emptySet(), errorMessage = null)
        }
    }

    fun toggleChapter(chapterName: String) {
        _state.update { curr ->
            val updated = curr.selectedChapters.toMutableSet()
            if (!updated.add(chapterName)) {
                updated.remove(chapterName)
            }
            curr.copy(
                isFullSyllabus = updated.isEmpty(),
                selectedChapters = updated,
                errorMessage = null
            )
        }
    }

    fun selectQuestionType(type: OnlineExamQuestionType) {
        _state.update { it.copy(selectedType = type, errorMessage = null) }
    }

    fun selectQuestionCount(count: Int) {
        _state.update { it.copy(selectedCount = count.coerceIn(10, 120), errorMessage = null) }
    }

    fun startFreshExamGeneration() {
        val current = _state.value
        val subject = current.selectedSubject ?: return
        val activeCategory = current.selectedCategory ?: WbbseExamCategory.defaultForSubject(subject)

        val targetChapters = if (current.isFullSyllabus || current.selectedChapters.isEmpty()) {
            current.availableChapters
        } else {
            current.availableChapters.filter { it in current.selectedChapters }
                .ifEmpty { current.selectedChapters.toList() }
        }

        activeJob?.cancel()
        _state.update {
            it.copy(
                selectedCategory = activeCategory,
                stage = OnlineExamStudioStage.GENERATING,
                generationProgressCurrent = 0,
                generationProgressTotal = current.selectedCount,
                generationStatusBn = if (OnlineApiKeyStore.hasActiveApiKey()) {
                    "অনলাইন AI (${activeCategory.shortPillBn}) থেকে ইউনিক প্রশ্নপত্র তৈরি হচ্ছে..."
                } else {
                    "WBBSE যাচাইকৃত অফলাইন ব্যাংক (${activeCategory.shortPillBn}) থেকে সেট লোড হচ্ছে..."
                },
                questions = emptyList(),
                currentQuestionIndex = 0,
                mcqAnswers = emptyMap(),
                typedAnswers = emptyMap(),
                attachedPhotoPaths = emptyMap(),
                resultReport = null,
                errorMessage = null
            )
        }

        activeJob = scope.launch {
            val onlineQuestions = if (OnlineApiKeyStore.hasActiveApiKey()) {
                service.generateUniqueExamPaper(
                    subject = subject,
                    category = activeCategory,
                    chapters = targetChapters,
                    isFullSyllabus = current.isFullSyllabus || current.selectedChapters.isEmpty(),
                    questionType = current.selectedType,
                    requestedCount = current.selectedCount,
                    onProgress = { done, total, statusBn ->
                        _state.update { s ->
                            s.copy(
                                generationProgressCurrent = done,
                                generationProgressTotal = total,
                                generationStatusBn = statusBn
                            )
                        }
                    }
                ).getOrNull()
            } else {
                null
            }

            val finalQuestions = if (!onlineQuestions.isNullOrEmpty()) {
                onlineQuestions
            } else {
                withContext(Dispatchers.Default) {
                    WbbseCategoryQuestionEngine.buildOnlineQuestions(
                        category = activeCategory,
                        questionType = current.selectedType,
                        count = current.selectedCount,
                        chaptersFilter = if (current.isFullSyllabus) emptyList() else targetChapters,
                        masterNotes = getMasterNotes()
                    )
                }
            }

            if (finalQuestions.isNotEmpty()) {
                _state.update {
                    it.copy(
                        stage = OnlineExamStudioStage.ACTIVE_EXAM,
                        questions = finalQuestions,
                        currentQuestionIndex = 0,
                        errorMessage = null
                    )
                }
            } else {
                _state.update {
                    it.copy(
                        stage = OnlineExamStudioStage.CONFIG,
                        errorMessage = "প্রশ্নপত্র লোড করা যায়নি। আবার চেষ্টা করো।"
                    )
                }
            }
        }
    }

    fun selectMcqOption(questionId: String, optionIndex: Int) {
        _state.update { curr ->
            curr.copy(mcqAnswers = curr.mcqAnswers + (questionId to optionIndex))
        }
    }

    fun updateTypedAnswer(questionId: String, text: String) {
        _state.update { curr ->
            curr.copy(typedAnswers = curr.typedAnswers + (questionId to text))
        }
    }

    fun attachQuestionPhotoUri(questionId: String, uri: Uri) {
        scope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                val bmp = NotebookImageHelper.loadScaledBitmap(appContext, uri) ?: return@withContext null
                try {
                    NotebookImageHelper.persistThumbnail(appContext, bmp)
                } finally {
                    if (!bmp.isRecycled) bmp.recycle()
                }
            }
            if (!savedPath.isNullOrBlank()) {
                _state.update { curr ->
                    curr.copy(
                        attachedPhotoPaths = curr.attachedPhotoPaths + (questionId to savedPath),
                        errorMessage = null
                    )
                }
            } else {
                _state.update {
                    it.copy(errorMessage = "ছবি যুক্ত করা যায়নি। আরেকটি পরিষ্কার ছবি নির্বাচন করো।")
                }
            }
        }
    }

    fun removeQuestionPhoto(questionId: String) {
        _state.update { curr ->
            curr.copy(attachedPhotoPaths = curr.attachedPhotoPaths - questionId)
        }
    }

    fun jumpToQuestion(index: Int) {
        _state.update { curr ->
            if (curr.questions.isEmpty()) curr
            else curr.copy(currentQuestionIndex = index.coerceIn(0, curr.questions.lastIndex))
        }
    }

    fun nextQuestion() {
        val curr = _state.value
        if (curr.currentQuestionIndex < curr.questions.lastIndex) {
            _state.update { it.copy(currentQuestionIndex = it.currentQuestionIndex + 1) }
        }
    }

    fun prevQuestion() {
        val curr = _state.value
        if (curr.currentQuestionIndex > 0) {
            _state.update { it.copy(currentQuestionIndex = it.currentQuestionIndex - 1) }
        }
    }

    fun submitExam() {
        val current = _state.value
        val subject = current.selectedSubject ?: return
        val activeCategory = current.selectedCategory ?: WbbseExamCategory.defaultForSubject(subject)
        if (current.questions.isEmpty()) return

        val chaptersLabel = if (current.isFullSyllabus || current.selectedChapters.isEmpty()) {
            activeCategory.shortPillBn
        } else {
            current.selectedChapters.take(3).joinToString(", ") +
                if (current.selectedChapters.size > 3) " +${current.selectedChapters.size - 3}" else ""
        }

        activeJob?.cancel()
        _state.update {
            it.copy(
                stage = OnlineExamStudioStage.EVALUATING,
                evaluationProgressBn = when {
                    current.selectedType == OnlineExamQuestionType.MCQ -> "MCQ উত্তর ও ব্যাখ্যা মেলানো হচ্ছে..."
                    OnlineApiKeyStore.hasActiveApiKey() -> "AI পরীক্ষক তোমার উত্তর ও খাতার ছবি মূল্যায়ন করছে..."
                    else -> "WBBSE অফলাইন রুব্রিকে উত্তর ও কীওয়ার্ড যাচাই হচ্ছে..."
                },
                errorMessage = null
            )
        }

        activeJob = scope.launch {
            val sessionId = "online_exam_${System.currentTimeMillis()}"
            val useOnlineEval = current.selectedType == OnlineExamQuestionType.MCQ || OnlineApiKeyStore.hasActiveApiKey()
            val onlineReport = if (useOnlineEval) {
                service.evaluateExamSubmission(
                    sessionId = sessionId,
                    subject = subject,
                    category = activeCategory,
                    questionType = current.selectedType,
                    chaptersLabelBn = chaptersLabel,
                    questions = current.questions,
                    mcqAnswers = current.mcqAnswers,
                    typedAnswers = current.typedAnswers,
                    attachedPhotoPaths = current.attachedPhotoPaths,
                    onProgress = { msg ->
                        _state.update { it.copy(evaluationProgressBn = msg) }
                    }
                ).getOrNull()
            } else {
                null
            }

            val finalReport = onlineReport ?: withContext(Dispatchers.Default) {
                WbbseCategoryQuestionEngine.gradeOnlineQuestionsOffline(
                    sessionId = sessionId,
                    category = activeCategory,
                    questionType = current.selectedType,
                    chaptersLabelBn = chaptersLabel,
                    questions = current.questions,
                    mcqAnswers = current.mcqAnswers,
                    typedAnswers = current.typedAnswers,
                    attachedPhotoPaths = current.attachedPhotoPaths
                )
            }

            syncReportToResultsMistakesAndXp(finalReport, current)
            _state.update {
                it.copy(
                    stage = OnlineExamStudioStage.RESULT,
                    resultReport = finalReport,
                    errorMessage = null
                )
            }
        }
    }

    private suspend fun syncReportToResultsMistakesAndXp(
        report: OnlineExamResultReport,
        snapshot: OnlineExamStudioUiState
    ) = withContext(Dispatchers.IO) {
        val activeCategory = report.category ?: snapshot.selectedCategory ?: WbbseExamCategory.defaultForSubject(report.subject)
        val typeSpec = WbbseMarkDistribution.getSpec(activeCategory, report.questionType)
        val examTypeTag = when (report.questionType) {
            OnlineExamQuestionType.MCQ -> "ONLINE_MCQ"
            OnlineExamQuestionType.SAQ -> "ONLINE_SAQ"
            OnlineExamQuestionType.ANALYTICAL -> "ONLINE_ANALYTICAL"
            OnlineExamQuestionType.LAQ -> "ONLINE_LAQ"
        }
        val wrongHighlights = report.questionResults
            .filter { !it.isCorrect }
            .take(3)
            .joinToString(" • ") { "প্রশ্ন ${it.questionNumber}: ${it.mistakeSummaryBn.take(55)}" }

        val feedbackSummary = buildString {
            append("${report.overallVerdictBn} (${report.providerBadge})")
            if (wrongHighlights.isNotBlank()) {
                append("\nভুল সংশোধন: $wrongHighlights")
            }
        }.take(380)

        studyRepository.saveExamAttempt(
            ExamAttemptEntity(
                subjectId = report.subject.id,
                examType = examTypeTag,
                questionSummary = "${activeCategory.shortPillBn} • ${typeSpec.labelBn} (${typeSpec.marksBadgeBn} • ${snapshot.questions.size} প্রশ্ন) • ${report.chaptersLabelBn}",
                scoreObtained = report.totalObtained,
                maxMarks = report.totalMaxMarks,
                accuracyPercent = report.accuracyPercent,
                feedbackSummary = feedbackSummary
            )
        )

        // Save full report to Exam Vault
        val questionById = snapshot.questions.associateBy { it.id }
        val vaultItems = report.questionResults.map { eval ->
            val q = questionById[eval.questionId]
            val userAns = if (q != null && q.options.size >= 4) {
                snapshot.mcqAnswers[q.id]?.let { idx -> q.options.getOrNull(idx) } ?: "উত্তর দেওয়া হয়নি"
            } else {
                val typed = q?.let { snapshot.typedAnswers[it.id] }.orEmpty().trim()
                val photo = q?.let { snapshot.attachedPhotoPaths[it.id] }.orEmpty()
                when {
                    typed.isNotBlank() -> typed
                    photo.isNotBlank() -> "📷 খাতার ছবি আপলোড"
                    else -> "উত্তর দেওয়া হয়নি"
                }
            }
            ExamVaultQuestionItem(
                questionText = q?.questionText ?: "প্রশ্ন ${eval.questionNumber}",
                options = q?.options ?: emptyList(),
                userSelectedAnswer = userAns,
                correctAnswer = eval.modelAnswerBn.ifBlank { q?.modelAnswerBn.orEmpty() },
                isCorrect = eval.isCorrect,
                explanation = "${eval.mistakeSummaryBn} | ${eval.feedbackBn}"
            )
        }
        ExamVaultManager.saveExamRecord(
            context = appContext,
            examTitle = "${activeCategory.shortPillBn} (${typeSpec.labelBn} • ${snapshot.questions.size}টি)",
            sourceChannel = "অনলাইন স্টুডিও",
            subjectNameBn = activeCategory.titleBn,
            chapterName = report.chaptersLabelBn,
            score = report.totalObtained,
            maxMarks = report.totalMaxMarks,
            correctCount = report.correctCount,
            wrongCount = report.wrongCount,
            questions = vaultItems
        )

        // Save wrong / low-scoring questions into Mistake Book + Spaced Revision
        val trackId = mapSubjectToTopperTrackId(activeCategory)
        val todayStamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        val mistakeEntities = mutableListOf<TopperMistakeEntity>()
        report.questionResults.filter { !it.isCorrect }.forEach { eval ->
            val q = questionById[eval.questionId] ?: return@forEach
            mistakeEntities.add(
                TopperMistakeEntity(
                    trackId = trackId,
                    questionId = "${report.sessionId}_${q.id}",
                    sectionCode = "${typeSpec.labelBn} (${q.marks} নম্বর)",
                    marks = q.marks,
                    chapter = q.chapterName,
                    questionText = q.questionText,
                    optionsJoined = q.options.joinToString("|||"),
                    correctOptionIndex = q.correctOptionIndex,
                    isTwisted = true,
                    simpleMeaningBn = eval.feedbackBn.take(200),
                    modelAnswer = eval.modelAnswerBn.ifBlank { q.modelAnswerBn },
                    presentationTip = "অনলাইন স্টুডিও ভুলের খাতা: ${eval.mistakeSummaryBn.take(160)}",
                    keyTermsCsv = q.keyTerms.joinToString(","),
                    mistakeNote = eval.mistakeSummaryBn.take(220)
                )
            )

            studyRepository.recordWrongAnswerSilently(
                subjectId = report.subject.id,
                chapterName = q.chapterName,
                topicTitle = q.questionText.take(86),
                keySummary = eval.modelAnswerBn.take(150),
                sourceType = if (report.questionType == OnlineExamQuestionType.MCQ) "QUIZ_WRONG" else "MISTAKE",
                todayDateStamp = todayStamp
            )
        }
        if (mistakeEntities.isNotEmpty()) {
            studyRepository.saveTopperMistakes(mistakeEntities)
        }

        // Award XP & update Daily Study Streak in GamificationController
        gamificationController.recordExternalQuizSolved(
            correctCount = report.correctCount,
            totalQuestions = snapshot.questions.size
        )
    }

    private fun mapSubjectToTopperTrackId(category: WbbseExamCategory): String {
        return TopperSubjectTrack.fromCategory(category).id
    }

    fun dismissError() {
        _state.update { it.copy(errorMessage = null) }
    }
}
