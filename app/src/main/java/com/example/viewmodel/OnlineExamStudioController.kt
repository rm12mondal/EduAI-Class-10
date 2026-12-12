package com.example.viewmodel

import android.content.Context
import android.net.Uri
import com.example.data.ai.MultiProviderOnlineAiClient
import com.example.data.ai.OnlineApiKeyStore
import com.example.data.exam.OnlineExamStudioService
import com.example.data.exam.ShortMasterLocalBank
import com.example.data.local.ExamAttemptEntity
import com.example.data.local.MasterDataEntity
import com.example.data.local.StudyRepository
import com.example.data.local.TopperMistakeEntity
import com.example.data.media.NotebookImageHelper
import com.example.model.OnlineExamQuestionType
import com.example.model.OnlineExamResultReport
import com.example.model.OnlineExamStudioStage
import com.example.model.OnlineExamStudioUiState
import com.example.model.TopperSubjectTrack
import com.example.model.WbbseMarkDistribution
import com.example.model.WbbseSubject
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
        scope.launch {
            val chapters = withContext(Dispatchers.Default) {
                ShortMasterLocalBank.getChaptersForSubject(subject, getMasterNotes()).map { it.chapterName }
            }
            _state.update {
                val normalizedType = WbbseMarkDistribution.normalizeType(subject, it.selectedType)
                it.copy(
                    selectedSubject = subject,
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

        if (!OnlineApiKeyStore.hasActiveApiKey()) {
            _state.update {
                it.copy(
                    errorMessage = "অনলাইন পরীক্ষা তৈরি করতে প্রথমে 'মডেল' সেটিংস থেকে Gemini, ChatGPT বা Claude-এর API Key সেভ করো।"
                )
            }
            return
        }

        val targetChapters = if (current.isFullSyllabus || current.selectedChapters.isEmpty()) {
            current.availableChapters
        } else {
            current.availableChapters.filter { it in current.selectedChapters }
                .ifEmpty { current.selectedChapters.toList() }
        }

        activeJob?.cancel()
        _state.update {
            it.copy(
                stage = OnlineExamStudioStage.GENERATING,
                generationProgressCurrent = 0,
                generationProgressTotal = current.selectedCount,
                generationStatusBn = "১০০% নতুন ও ইউনিক প্রশ্নপত্র তৈরি শুরু হচ্ছে...",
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
            val result = service.generateUniqueExamPaper(
                subject = subject,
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
            )

            result.onSuccess { generatedQuestions ->
                _state.update {
                    it.copy(
                        stage = OnlineExamStudioStage.ACTIVE_EXAM,
                        questions = generatedQuestions,
                        currentQuestionIndex = 0,
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                if (err is CancellationException) return@onFailure
                _state.update {
                    it.copy(
                        stage = OnlineExamStudioStage.CONFIG,
                        errorMessage = MultiProviderOnlineAiClient.toCleanBengaliErrorMessage(err)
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
        if (current.questions.isEmpty()) return

        if (current.selectedType != OnlineExamQuestionType.MCQ && !OnlineApiKeyStore.hasActiveApiKey()) {
            _state.update {
                it.copy(errorMessage = "লিখিত খাতা AI মূল্যায়নের জন্য 'মডেল' সেটিংসে API Key সেভ থাকা প্রয়োজন।")
            }
            return
        }

        val chaptersLabel = if (current.isFullSyllabus || current.selectedChapters.isEmpty()) {
            "সম্পূর্ণ সিলেবাস"
        } else {
            current.selectedChapters.take(3).joinToString(", ") +
                if (current.selectedChapters.size > 3) " +${current.selectedChapters.size - 3}" else ""
        }

        activeJob?.cancel()
        _state.update {
            it.copy(
                stage = OnlineExamStudioStage.EVALUATING,
                evaluationProgressBn = if (current.selectedType == OnlineExamQuestionType.MCQ) {
                    "MCQ উত্তর ও ব্যাখ্যা মেলানো হচ্ছে..."
                } else {
                    "AI পরীক্ষক তোমার উত্তর ও খাতার ছবি মূল্যায়ন করছে..."
                },
                errorMessage = null
            )
        }

        activeJob = scope.launch {
            val sessionId = "online_exam_${System.currentTimeMillis()}"
            val evalResult = service.evaluateExamSubmission(
                sessionId = sessionId,
                subject = subject,
                questionType = current.selectedType,
                chaptersLabelBn = chaptersLabel,
                questions = current.questions,
                mcqAnswers = current.mcqAnswers,
                typedAnswers = current.typedAnswers,
                attachedPhotoPaths = current.attachedPhotoPaths,
                onProgress = { msg ->
                    _state.update { it.copy(evaluationProgressBn = msg) }
                }
            )

            evalResult.onSuccess { report ->
                syncReportToResultsMistakesAndXp(report, current)
                _state.update {
                    it.copy(
                        stage = OnlineExamStudioStage.RESULT,
                        resultReport = report,
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                if (err is CancellationException) return@onFailure
                _state.update {
                    it.copy(
                        stage = OnlineExamStudioStage.ACTIVE_EXAM,
                        errorMessage = MultiProviderOnlineAiClient.toCleanBengaliErrorMessage(err)
                    )
                }
            }
        }
    }

    private suspend fun syncReportToResultsMistakesAndXp(
        report: OnlineExamResultReport,
        snapshot: OnlineExamStudioUiState
    ) = withContext(Dispatchers.IO) {
        // 1. Save full report directly into "ফলাফল" (Results) tab via ExamAttemptEntity
        val typeSpec = WbbseMarkDistribution.getSpec(report.subject, report.questionType)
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
                questionSummary = "অনলাইন ${typeSpec.labelBn} (${typeSpec.marksBadgeBn} • ${snapshot.questions.size} প্রশ্ন) • ${report.chaptersLabelBn}",
                scoreObtained = report.totalObtained,
                maxMarks = report.totalMaxMarks,
                accuracyPercent = report.accuracyPercent,
                feedbackSummary = feedbackSummary
            )
        )

        // 2. Save all wrong / low-scoring questions into "ভুলের খাতা" (TopperMistakeEntity) + Spaced Revision
        val trackId = mapSubjectToTopperTrackId(report.subject)
        val todayStamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val questionById = snapshot.questions.associateBy { it.id }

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

        // 3. Award XP & update Daily Study Streak in GamificationController
        gamificationController.recordExternalQuizSolved(
            correctCount = report.correctCount,
            totalQuestions = snapshot.questions.size
        )
    }

    private fun mapSubjectToTopperTrackId(subject: WbbseSubject): String {
        return TopperSubjectTrack.entries.firstOrNull { it.linkedSubject == subject }?.id
            ?: "topper_${subject.id}"
    }

    fun dismissError() {
        _state.update { it.copy(errorMessage = null) }
    }
}
