package com.example.viewmodel

import android.content.Context
import android.net.Uri
import com.example.data.ai.MultiProviderOnlineAiClient
import com.example.data.exam.TenYearsBoardBank
import com.example.data.local.ExamAttemptEntity
import com.example.data.local.StudyRepository
import com.example.data.local.TopperMistakeEntity
import com.example.data.media.NotebookImageHelper
import com.example.model.InferenceMode
import com.example.model.TenYearsExamUiState
import com.example.model.TenYearsPaperSlot
import com.example.model.TenYearsQuestionKind
import com.example.model.TenYearsStage
import com.example.model.TenYearsTestResult
import com.example.model.TopperSubjectTrack
import com.example.model.WbbseSubject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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
 * StateFlow controller for the WBBSE "Ten Years Exam" (2017–2026 + Test Paper Sets 1–3) module.
 * Supports Read/Revise mode -> Interactive Timed Test -> Immediate Grading + Report Card sync.
 */
class TenYearsExamController(
    private val appContext: Context,
    private val scope: CoroutineScope,
    private val studyRepository: StudyRepository,
    private val gamificationController: GamificationController,
    private val getInferenceMode: () -> InferenceMode
) {
    private val _state = MutableStateFlow(TenYearsExamUiState())
    val state: StateFlow<TenYearsExamUiState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var asyncJob: Job? = null

    fun open(initialSubject: WbbseSubject? = null) {
        val subj = initialSubject ?: _state.value.selectedSubject
        val slot = _state.value.selectedSlot
        val paper = TenYearsBoardBank.getOfflineBoardPaper(subj, slot)
        timerJob?.cancel()
        _state.update {
            it.copy(
                isOpen = true,
                stage = TenYearsStage.READ_REVISE,
                selectedSubject = subj,
                selectedSlot = slot,
                currentPaper = paper,
                isGeneratingOnlinePaper = false,
                isSubmittingTest = false,
                testResult = null,
                errorMessage = null
            )
        }
    }

    fun close() {
        timerJob?.cancel()
        asyncJob?.cancel()
        _state.update { it.copy(isOpen = false, errorMessage = null) }
    }

    fun goBack() {
        val curr = _state.value
        when (curr.stage) {
            TenYearsStage.READ_REVISE -> close()
            TenYearsStage.TIMED_TEST, TenYearsStage.TEST_RESULT -> {
                timerJob?.cancel()
                _state.update {
                    it.copy(
                        stage = TenYearsStage.READ_REVISE,
                        isTimerPaused = false,
                        isSubmittingTest = false,
                        errorMessage = null
                    )
                }
            }
        }
    }

    fun selectSubject(subject: WbbseSubject) {
        timerJob?.cancel()
        asyncJob?.cancel()
        val slot = _state.value.selectedSlot
        val paper = TenYearsBoardBank.getOfflineBoardPaper(subject, slot)
        _state.update {
            it.copy(
                selectedSubject = subject,
                currentPaper = paper,
                stage = TenYearsStage.READ_REVISE,
                isGeneratingOnlinePaper = false,
                errorMessage = null
            )
        }
    }

    fun selectSlot(slot: TenYearsPaperSlot) {
        timerJob?.cancel()
        asyncJob?.cancel()
        val subject = _state.value.selectedSubject
        val paper = TenYearsBoardBank.getOfflineBoardPaper(subject, slot)
        _state.update {
            it.copy(
                selectedSlot = slot,
                currentPaper = paper,
                stage = TenYearsStage.READ_REVISE,
                isGeneratingOnlinePaper = false,
                errorMessage = null
            )
        }
    }

    fun toggleShowAnswersInReadMode() {
        _state.update { it.copy(showAnswersInReadMode = !it.showAnswersInReadMode) }
    }

    fun generateOnlineFreshSet() {
        val curr = _state.value
        if (curr.isGeneratingOnlinePaper) return
        if (getInferenceMode() != InferenceMode.ONLINE) {
            _state.update {
                it.copy(
                    errorMessage = "অনলাইন ফ্রেশ বোর্ড সেট বানাতে উপরের সুইচ বা স্মার্ট সেটিংস থেকে অনলাইন মোড চালু করো। অফলাইন বোর্ড সেট এখনই পড়া ও পরীক্ষা দেওয়া যাবে!"
                )
            }
            return
        }

        asyncJob?.cancel()
        _state.update { it.copy(isGeneratingOnlinePaper = true, errorMessage = null) }
        asyncJob = scope.launch {
            try {
                val freshPaper = TenYearsBoardBank.generateOnlineFreshBoardPaper(
                    appContext = appContext,
                    subject = curr.selectedSubject,
                    slot = curr.selectedSlot
                )
                _state.update {
                    it.copy(
                        currentPaper = freshPaper,
                        isGeneratingOnlinePaper = false,
                        errorMessage = null
                    )
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isGeneratingOnlinePaper = false,
                        errorMessage = "${MultiProviderOnlineAiClient.toCleanBengaliErrorMessage(e)} অফলাইন বোর্ড সেট ব্যবহার করো।"
                    )
                }
            }
        }
    }

    fun startTimedTest() {
        val paper = _state.value.currentPaper ?: TenYearsBoardBank.getOfflineBoardPaper(
            _state.value.selectedSubject,
            _state.value.selectedSlot
        )
        val totalSec = (paper.durationMinutes * 60).coerceAtLeast(300)
        _state.update {
            it.copy(
                currentPaper = paper,
                stage = TenYearsStage.TIMED_TEST,
                remainingSeconds = totalSec,
                totalDurationSeconds = totalSec,
                isTimerPaused = false,
                selectedMcqAnswers = emptyMap(),
                typedAnswers = emptyMap(),
                attachedPhotoPaths = emptyMap(),
                testResult = null,
                isSubmittingTest = false,
                errorMessage = null
            )
        }
        startCountdownTicker()
    }

    private fun startCountdownTicker() {
        timerJob?.cancel()
        timerJob = scope.launch {
            while (true) {
                delay(1000L)
                val curr = _state.value
                if (!curr.isOpen || curr.stage != TenYearsStage.TIMED_TEST) break
                if (curr.isTimerPaused || curr.isSubmittingTest) continue
                val next = (curr.remainingSeconds - 1).coerceAtLeast(0)
                _state.update { it.copy(remainingSeconds = next) }
                if (next == 0) {
                    submitTest()
                    break
                }
            }
        }
    }

    fun toggleTimerPause() {
        _state.update { it.copy(isTimerPaused = !it.isTimerPaused) }
    }

    fun selectMcqOption(questionId: String, optionIndex: Int) {
        _state.update { curr ->
            curr.copy(selectedMcqAnswers = curr.selectedMcqAnswers + (questionId to optionIndex))
        }
    }

    fun updateTypedAnswer(questionId: String, text: String) {
        _state.update { curr ->
            curr.copy(typedAnswers = curr.typedAnswers + (questionId to text))
        }
    }

    fun attachPhotoUri(questionId: String, uri: Uri) {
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
                    it.copy(errorMessage = "খাতার ছবি যুক্ত করা যায়নি। আরেকটি পরিষ্কার ছবি নির্বাচন করো।")
                }
            }
        }
    }

    fun clearPhoto(questionId: String) {
        _state.update { curr ->
            curr.copy(attachedPhotoPaths = curr.attachedPhotoPaths - questionId)
        }
    }

    fun submitTest() {
        val curr = _state.value
        val paper = curr.currentPaper ?: return
        if (curr.isSubmittingTest) return

        timerJob?.cancel()
        _state.update { it.copy(isSubmittingTest = true, errorMessage = null) }

        asyncJob?.cancel()
        asyncJob = scope.launch {
            try {
                val evaluations = TenYearsBoardBank.gradeTenYearsPaper(
                    appContext = appContext,
                    paper = paper,
                    selectedMcqAnswers = curr.selectedMcqAnswers,
                    typedAnswers = curr.typedAnswers,
                    attachedPhotoPaths = curr.attachedPhotoPaths,
                    inferenceMode = getInferenceMode()
                )
                val totalObtained = evaluations.sumOf { it.marksObtained }
                val totalMax = evaluations.sumOf { it.maxMarks }.coerceAtLeast(1)
                val pct = ((totalObtained * 100f) / totalMax).toInt().coerceIn(0, 100)
                val spentSeconds = (curr.totalDurationSeconds - curr.remainingSeconds).coerceAtLeast(1)
                val correctOrPassCount = evaluations.count { it.isCorrectOrPass }
                val xpAwarded = (correctOrPassCount * 10 + 25).coerceAtLeast(20)

                // Persist to Room ExamAttemptEntity so Results / Report Card tab immediately updates!
                withContext(Dispatchers.IO) {
                    val slotTag = paper.slot.labelBn
                    studyRepository.saveExamAttempt(
                        ExamAttemptEntity(
                            subjectId = paper.subject.id,
                            examType = "TEN_YEARS_${paper.slot.id}",
                            questionSummary = "Ten Years Exam • $slotTag (${paper.questions.size} প্রশ্ন)",
                            scoreObtained = totalObtained.toFloat(),
                            maxMarks = totalMax.toFloat(),
                            accuracyPercent = pct,
                            feedbackSummary = "Ten Years ($slotTag): $totalObtained/$totalMax নম্বর ($pct%) • ${paper.sourceLabel}"
                        )
                    )

                    // Also push wrong MCQs to Mistake Notebook silently
                    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                    val trackId = mapSubjectToTopperTrack(paper.subject).id
                    val wrongMcqs = evaluations
                        .filter { it.question.kind == TenYearsQuestionKind.MCQ && !it.isCorrectOrPass }
                        .mapIndexed { idx, ev ->
                            studyRepository.recordWrongAnswerSilently(
                                subjectId = paper.subject.id,
                                chapterName = ev.question.chapterTagBn.ifBlank { slotTag },
                                topicTitle = ev.question.questionText.take(86),
                                keySummary = ev.question.modelAnswerBn.take(150),
                                sourceType = "QUIZ_WRONG",
                                todayDateStamp = todayStr
                            )
                            TopperMistakeEntity(
                                trackId = trackId,
                                questionId = "tenyears_${paper.slot.id}_${System.currentTimeMillis()}_$idx",
                                sectionCode = "MCQ",
                                marks = 1,
                                chapter = slotTag,
                                questionText = ev.question.questionText,
                                optionsJoined = ev.question.options.joinToString("|||"),
                                correctOptionIndex = ev.question.correctOptionIndex,
                                isTwisted = false,
                                simpleMeaningBn = ev.question.modelAnswerBn.take(200),
                                modelAnswer = ev.question.modelAnswerBn,
                                presentationTip = "Ten Years ভুলের খাতা ($slotTag)",
                                keyTermsCsv = ev.question.keyTerms.joinToString(","),
                                mistakeNote = ev.feedbackBn
                            )
                        }
                    if (wrongMcqs.isNotEmpty()) {
                        studyRepository.saveTopperMistakes(wrongMcqs)
                    }
                }

                gamificationController.recordExternalQuizSolved(
                    correctCount = correctOrPassCount,
                    totalQuestions = evaluations.size
                )

                _state.update {
                    it.copy(
                        stage = TenYearsStage.TEST_RESULT,
                        isSubmittingTest = false,
                        testResult = TenYearsTestResult(
                            subject = paper.subject,
                            slot = paper.slot,
                            totalMarksObtained = totalObtained,
                            totalMaxMarks = totalMax,
                            percentage = pct,
                            timeSpentSeconds = spentSeconds,
                            xpAwarded = xpAwarded,
                            sourceLabel = paper.sourceLabel,
                            evaluations = evaluations
                        )
                    )
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isSubmittingTest = false,
                        errorMessage = MultiProviderOnlineAiClient.toCleanBengaliErrorMessage(e)
                    )
                }
            }
        }
    }

    fun dismissError() {
        _state.update { it.copy(errorMessage = null) }
    }

    private fun mapSubjectToTopperTrack(subject: WbbseSubject): TopperSubjectTrack = when (subject) {
        WbbseSubject.BENGALI -> TopperSubjectTrack.BENGALI
        WbbseSubject.ENGLISH -> TopperSubjectTrack.ENGLISH
        WbbseSubject.MATHEMATICS -> TopperSubjectTrack.MATHEMATICS
        WbbseSubject.PHYSICAL_SCIENCE -> TopperSubjectTrack.PHYSICAL_SCIENCE
        WbbseSubject.LIFE_SCIENCE -> TopperSubjectTrack.LIFE_SCIENCE
        WbbseSubject.HISTORY -> TopperSubjectTrack.HISTORY
        WbbseSubject.GEOGRAPHY -> TopperSubjectTrack.GEOGRAPHY
    }
}
