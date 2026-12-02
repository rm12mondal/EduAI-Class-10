package com.example.viewmodel

import android.content.Context
import android.net.Uri
import com.example.data.ai.MultiProviderOnlineAiClient
import com.example.data.ai.OnlineApiKeyStore
import com.example.data.local.ExamAttemptEntity
import com.example.data.local.MasterDataEntity
import com.example.data.local.StudyRepository
import com.example.data.local.TopperMistakeEntity
import com.example.data.media.NotebookImageHelper
import com.example.data.reading.ReadingAudioEngine
import com.example.data.reading.ReadingQuickTestService
import com.example.data.reading.ReadingScienceMathSstBank
import com.example.data.reading.ReadingSpeechUnit
import com.example.model.InferenceMode
import com.example.model.ReadingChapterContent
import com.example.model.ReadingChapterTab
import com.example.model.ReadingDeepDiveItem
import com.example.model.ReadingLearningUiState
import com.example.model.ReadingQuickTestResult
import com.example.model.ReadingQuizItemFeedback
import com.example.model.ReadingStage
import com.example.model.TopperSubjectTrack
import com.example.model.VoiceSpeakerRole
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
 * Zero-lag StateFlow controller for the "রিডিং লার্নিং (Reading Learning)" module.
 * Coordinates:
 * - 7 WBBSE Subject Grid -> Chapter List -> Interactive Reader -> End-of-Chapter Quick Test
 * - Dedicated ReadingAudioEngine (Male/Female dialogue voices for Bengali, English + Bengali translation TTS, Math audio)
 * - Math Notebook Photo Checker with automatic sync to "ফলাফল" (Results), "ভুলের খাতা", and XP.
 */
class ReadingLearningController(
    private val appContext: Context,
    private val scope: CoroutineScope,
    private val studyRepository: StudyRepository,
    private val gamificationController: GamificationController,
    private val getMasterNotes: () -> List<MasterDataEntity>,
    private val getInferenceMode: () -> InferenceMode
) {
    private val audioEngine = ReadingAudioEngine(appContext)
    private val testService = ReadingQuickTestService(appContext)
    private val readingPrefs = appContext.getSharedPreferences(READING_PROGRESS_PREFS, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(ReadingLearningUiState())
    val state: StateFlow<ReadingLearningUiState> = _state.asStateFlow()

    private val _readChapterKeys = MutableStateFlow(
        readingPrefs.getStringSet(KEY_READ_CHAPTER_KEYS, emptySet())?.toSet().orEmpty()
    )
    val readChapterKeys: StateFlow<Set<String>> = _readChapterKeys.asStateFlow()

    private var activeTaskJob: Job? = null

    init {
        scope.launch {
            audioEngine.state.collect { audio ->
                _state.update { it.copy(audioState = audio) }
            }
        }
    }

    fun open() {
        openForSubject(null)
    }

    fun openForSubject(subject: WbbseSubject?) {
        audioEngine.stop()
        if (subject == null) {
            _state.update {
                it.copy(
                    isOpen = true,
                    stage = ReadingStage.SUBJECT_GRID,
                    errorMessage = null
                )
            }
        } else {
            _state.update {
                it.copy(
                    isOpen = true,
                    selectedSubject = subject,
                    stage = ReadingStage.CHAPTER_LIST,
                    errorMessage = null
                )
            }
            selectSubject(subject)
        }
    }

    fun close() {
        activeTaskJob?.cancel()
        activeTaskJob = null
        audioEngine.stop()
        _state.update { it.copy(isOpen = false, errorMessage = null) }
    }

    fun goBack() {
        val current = _state.value
        audioEngine.stop()
        when (current.stage) {
            ReadingStage.SUBJECT_GRID -> close()
            ReadingStage.CHAPTER_LIST -> _state.update {
                it.copy(stage = ReadingStage.SUBJECT_GRID, errorMessage = null)
            }
            ReadingStage.READER -> _state.update {
                it.copy(stage = ReadingStage.CHAPTER_LIST, errorMessage = null)
            }
            ReadingStage.QUICK_TEST, ReadingStage.TEST_RESULT -> {
                activeTaskJob?.cancel()
                _state.update {
                    it.copy(
                        stage = ReadingStage.READER,
                        isPreparingQuiz = false,
                        isEvaluatingMathPhoto = false,
                        errorMessage = null
                    )
                }
            }
        }
    }

    fun selectSubject(subject: WbbseSubject) {
        audioEngine.stop()
        scope.launch {
            val chapters = withContext(Dispatchers.Default) {
                ReadingScienceMathSstBank.getChaptersForSubject(subject)
            }
            _state.update {
                it.copy(
                    selectedSubject = subject,
                    chaptersForSubject = chapters,
                    selectedChapter = null,
                    stage = ReadingStage.CHAPTER_LIST,
                    showEnglishBengaliTranslation = false,
                    isLoadingDeepDive = false,
                    deepDiveItems = emptyList(),
                    errorMessage = null
                )
            }
        }
    }

    fun selectChapter(chapter: ReadingChapterContent) {
        audioEngine.stop()
        activeTaskJob?.cancel()
        markChapterRead(chapter.subject, chapter.id)
        _state.update {
            it.copy(
                selectedChapter = chapter,
                stage = ReadingStage.READER,
                activeChapterTab = ReadingChapterTab.READING_AUDIO,
                showEnglishBengaliTranslation = false,
                isLoadingDeepDive = false,
                deepDiveItems = emptyList(),
                feynmanInputText = "",
                isEvaluatingFeynman = false,
                feynmanScoreOutOf10 = null,
                feynmanFeedbackBn = null,
                quizItems = emptyList(),
                mcqAnswers = emptyMap(),
                saqAnswers = emptyMap(),
                testResult = null,
                activeMathProblemIndex = 0,
                mathPhotoPaths = emptyMap(),
                mathEvaluations = emptyMap(),
                errorMessage = null
            )
        }
    }

    fun selectChapterTab(tab: ReadingChapterTab) {
        if (tab != ReadingChapterTab.READING_AUDIO) {
            audioEngine.stop()
        }
        _state.update { it.copy(activeChapterTab = tab, errorMessage = null) }
    }

    fun updateFeynmanInput(text: String) {
        _state.update { it.copy(feynmanInputText = text, errorMessage = null) }
    }

    fun submitInlineFeynmanCheck() {
        val curr = _state.value
        val chapter = curr.selectedChapter ?: return
        val input = curr.feynmanInputText.trim()
        if (input.length < 4) {
            _state.update {
                it.copy(errorMessage = "অধ্যায়টি সম্পর্কে অন্তত ১-২ লাইন নিজের ভাষায় লিখে 'যাচাই করো' চাপো।")
            }
            return
        }
        if (curr.isEvaluatingFeynman) return

        activeTaskJob?.cancel()
        _state.update { it.copy(isEvaluatingFeynman = true, errorMessage = null) }

        activeTaskJob = scope.launch {
            try {
                val (score, feedback) = testService.evaluateInlineFeynmanExplanation(
                    chapter = chapter,
                    studentExplanation = input,
                    inferenceMode = getInferenceMode()
                )
                gamificationController.recordExternalQuizSolved(
                    correctCount = if (score >= 7) 1 else 0,
                    totalQuestions = 1
                )
                _state.update {
                    it.copy(
                        isEvaluatingFeynman = false,
                        feynmanScoreOutOf10 = score,
                        feynmanFeedbackBn = feedback,
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isEvaluatingFeynman = false,
                        errorMessage = MultiProviderOnlineAiClient.toCleanBengaliErrorMessage(e)
                    )
                }
            }
        }
    }

    // ==================== Online AI Deep Dive ("AI দিয়ে আরও বিস্তারিত পড়ো") ====================

    fun loadOnlineDeepDive() {
        val curr = _state.value
        val chapter = curr.selectedChapter ?: return
        if (curr.isLoadingDeepDive) return

        val canUseOnline = getInferenceMode() == InferenceMode.ONLINE && OnlineApiKeyStore.hasActiveApiKey()
        if (!canUseOnline) {
            _state.update {
                it.copy(
                    errorMessage = "অতিরিক্ত AI ডিপ-ডাইভ নোট ও অঙ্ক পেতে 'মডেল' ট্যাবে অনলাইন মোড চালু করো এবং Gemini / OpenAI / Claude API Key সেভ করো।"
                )
            }
            return
        }

        activeTaskJob?.cancel()
        _state.update { it.copy(isLoadingDeepDive = true, errorMessage = null) }

        activeTaskJob = scope.launch {
            try {
                val item = testService.generateChapterDeepDive(
                    chapter = chapter,
                    existingCount = curr.deepDiveItems.size
                )
                _state.update { s ->
                    s.copy(
                        isLoadingDeepDive = false,
                        deepDiveItems = s.deepDiveItems + item,
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoadingDeepDive = false,
                        errorMessage = MultiProviderOnlineAiClient.toCleanBengaliErrorMessage(e)
                    )
                }
            }
        }
    }

    fun speakDeepDiveItem(item: ReadingDeepDiveItem) {
        val unit = ReadingSpeechUnit(
            index = 0,
            text = "${item.titleBn}। ${item.bodyBn}",
            isEnglish = false,
            speakerRole = VoiceSpeakerRole.NARRATOR,
            speakerLabel = "AI শিক্ষক"
        )
        audioEngine.playUnits(
            units = listOf(unit),
            startIndex = 0,
            isTranslationAudio = false
        )
    }

    // ==================== Multi-Voice Audio Controls ====================

    fun toggleEnglishBengaliTranslation() {
        val wasPlaying = _state.value.audioState.isPlaying
        val nextShowTranslation = !_state.value.showEnglishBengaliTranslation
        audioEngine.stop()
        _state.update { it.copy(showEnglishBengaliTranslation = nextShowTranslation) }
        // If audio was actively playing, seamlessly resume narration in the toggled language!
        if (wasPlaying) {
            playChapterAudioFrom(0)
        }
    }

    fun togglePlayPauseChapterAudio() {
        val curr = _state.value
        val chapter = curr.selectedChapter ?: return
        val useBnTranslation = chapter.subject == WbbseSubject.ENGLISH && curr.showEnglishBengaliTranslation
        audioEngine.togglePlayPause(
            fallbackUnits = { buildSpeechUnitsForChapter(chapter, useBnTranslation) },
            isTranslationAudio = useBnTranslation
        )
    }

    fun playChapterAudioFrom(index: Int) {
        val curr = _state.value
        val chapter = curr.selectedChapter ?: return
        val useBnTranslation = chapter.subject == WbbseSubject.ENGLISH && curr.showEnglishBengaliTranslation
        val units = buildSpeechUnitsForChapter(chapter, useBnTranslation)
        audioEngine.playUnits(
            units = units,
            startIndex = index,
            isTranslationAudio = useBnTranslation
        )
    }

    fun stopChapterAudio() {
        audioEngine.stop()
    }

    fun setAudioSpeed(speed: Float) {
        audioEngine.setSpeed(speed)
    }

    private fun buildSpeechUnitsForChapter(
        chapter: ReadingChapterContent,
        useEnglishBengaliTranslation: Boolean
    ): List<ReadingSpeechUnit> {
        if (chapter.subject == WbbseSubject.MATHEMATICS) {
            return chapter.mathProblems.mapIndexed { idx, prob ->
                val narrationText = buildString {
                    append("${prob.title}। ")
                    append("প্রশ্ন: ${prob.problemStatement}। ")
                    append("কীভাবে অঙ্কটি করবে: ${prob.methodAndFormulaBn}। ")
                    prob.steps.forEach { step -> append("$step। ") }
                    append("চূড়ান্ত উত্তর: ${prob.finalAnswer}।")
                }
                ReadingSpeechUnit(
                    index = idx,
                    text = narrationText,
                    isEnglish = false,
                    speakerRole = VoiceSpeakerRole.NARRATOR,
                    speakerLabel = "গণিত শিক্ষক"
                )
            }
        }

        val isEnglishPrimary = chapter.subject == WbbseSubject.ENGLISH && !useEnglishBengaliTranslation
        return chapter.segments.mapIndexed { idx, seg ->
            val textToSpeak = when {
                chapter.subject == WbbseSubject.ENGLISH && useEnglishBengaliTranslation -> {
                    seg.bengaliTranslation.ifBlank { seg.text }
                }
                else -> seg.text
            }
            val role = if (chapter.subject == WbbseSubject.BENGALI) {
                if (seg.speakerRole != VoiceSpeakerRole.NARRATOR) {
                    seg.speakerRole
                } else {
                    ReadingAudioEngine.inferBengaliSpeakerRole(seg.speakerName, seg.text)
                }
            } else {
                VoiceSpeakerRole.NARRATOR
            }
            ReadingSpeechUnit(
                index = idx,
                text = textToSpeak,
                isEnglish = isEnglishPrimary,
                speakerRole = role,
                speakerLabel = seg.speakerName
            )
        }
    }

    // ==================== End-of-Chapter Quick Test ====================

    fun startEndOfChapterQuickTest() {
        val chapter = _state.value.selectedChapter ?: return
        audioEngine.stop()

        if (chapter.subject == WbbseSubject.MATHEMATICS) {
            _state.update {
                it.copy(
                    stage = ReadingStage.QUICK_TEST,
                    activeMathProblemIndex = 0,
                    isPreparingQuiz = false,
                    errorMessage = null
                )
            }
            return
        }

        activeTaskJob?.cancel()
        _state.update {
            it.copy(
                stage = ReadingStage.QUICK_TEST,
                isPreparingQuiz = true,
                quizItems = emptyList(),
                mcqAnswers = emptyMap(),
                saqAnswers = emptyMap(),
                testResult = null,
                errorMessage = null
            )
        }

        activeTaskJob = scope.launch {
            try {
                val (items, sourceLabel) = testService.buildChapterQuickTest(
                    chapter = chapter,
                    inferenceMode = getInferenceMode(),
                    masterNotes = getMasterNotes()
                )
                _state.update {
                    it.copy(
                        isPreparingQuiz = false,
                        quizItems = items,
                        quizSourceLabel = sourceLabel,
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isPreparingQuiz = false,
                        errorMessage = MultiProviderOnlineAiClient.toCleanBengaliErrorMessage(e)
                    )
                }
            }
        }
    }

    fun selectQuizMcqOption(itemId: String, optionIndex: Int) {
        _state.update { curr ->
            curr.copy(mcqAnswers = curr.mcqAnswers + (itemId to optionIndex))
        }
    }

    fun updateQuizSaqAnswer(itemId: String, text: String) {
        _state.update { curr ->
            curr.copy(saqAnswers = curr.saqAnswers + (itemId to text))
        }
    }

    fun submitNonMathQuickTest() {
        val curr = _state.value
        val chapter = curr.selectedChapter ?: return
        if (curr.quizItems.isEmpty()) return

        scope.launch {
            val feedbacks = withContext(Dispatchers.Default) {
                curr.quizItems.map { item ->
                    if (item.isMcq) {
                        val picked = curr.mcqAnswers[item.id]
                        val ok = picked != null && picked == item.correctIndex
                        ReadingQuizItemFeedback(
                            item = item,
                            userSelectedMcqIndex = picked,
                            userTypedSaq = "",
                            isCorrect = ok
                        )
                    } else {
                        val typed = curr.saqAnswers[item.id].orEmpty().trim()
                        val ok = testService.evaluateSaqAnswer(typed, item.modelAnswer)
                        ReadingQuizItemFeedback(
                            item = item,
                            userSelectedMcqIndex = null,
                            userTypedSaq = typed,
                            isCorrect = ok
                        )
                    }
                }
            }

            val total = feedbacks.size.coerceAtLeast(1)
            val correct = feedbacks.count { it.isCorrect }
            val percentage = ((correct * 100f) / total).toInt().coerceIn(0, 100)
            val xp = (correct * 10 + 15).coerceAtLeast(15)

            // Sync to Results ("ফলাফল") tab + Mistake Book ("ভুলের খাতা") + XP
            withContext(Dispatchers.IO) {
                studyRepository.saveExamAttempt(
                    ExamAttemptEntity(
                        subjectId = chapter.subject.id,
                        examType = "READING_QUICK_TEST",
                        questionSummary = "রিডিং লার্নিং • ${chapter.title} ($total প্রশ্ন)",
                        scoreObtained = correct.toFloat(),
                        maxMarks = total.toFloat(),
                        accuracyPercent = percentage,
                        feedbackSummary = "রিডিং লার্নিং (${chapter.title}): $correct/$total ($percentage%) • ${curr.quizSourceLabel}"
                    )
                )

                val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                val trackId = mapSubjectToTopperTrack(chapter.subject).id
                val wrongEntities = feedbacks.filterNot { it.isCorrect }.mapIndexed { idx, fb ->
                    val studentAns = if (fb.item.isMcq) {
                        fb.userSelectedMcqIndex?.let { fb.item.options.getOrNull(it) } ?: "উত্তর দেওয়া হয়নি"
                    } else {
                        fb.userTypedSaq.ifBlank { "উত্তর দেওয়া হয়নি" }
                    }
                    studyRepository.recordWrongAnswerSilently(
                        subjectId = chapter.subject.id,
                        chapterName = chapter.title,
                        topicTitle = fb.item.question.take(86),
                        keySummary = fb.item.modelAnswer.take(150),
                        sourceType = if (fb.item.isMcq) "QUIZ_WRONG" else "MISTAKE",
                        todayDateStamp = todayStr
                    )
                    TopperMistakeEntity(
                        trackId = trackId,
                        questionId = "reading_${chapter.id}_${System.currentTimeMillis()}_$idx",
                        sectionCode = if (fb.item.isMcq) "MCQ" else "SAQ",
                        marks = 1,
                        chapter = chapter.title,
                        questionText = fb.item.question,
                        optionsJoined = fb.item.options.joinToString("|||"),
                        correctOptionIndex = fb.item.correctIndex,
                        isTwisted = false,
                        simpleMeaningBn = fb.item.explanationBn.take(200),
                        modelAnswer = fb.item.modelAnswer,
                        presentationTip = "রিডিং লার্নিং ভুলের খাতা: তোমার উত্তর ছিল '$studentAns'",
                        keyTermsCsv = chapter.title,
                        mistakeNote = fb.item.explanationBn.take(220)
                    )
                }
                if (wrongEntities.isNotEmpty()) {
                    studyRepository.saveTopperMistakes(wrongEntities)
                }
            }

            gamificationController.recordExternalQuizSolved(
                correctCount = correct,
                totalQuestions = total
            )

            _state.update {
                it.copy(
                    stage = ReadingStage.TEST_RESULT,
                    testResult = ReadingQuickTestResult(
                        chapterTitle = chapter.title,
                        subject = chapter.subject,
                        totalQuestions = total,
                        correctCount = correct,
                        percentage = percentage,
                        xpAwarded = xp,
                        sourceLabel = curr.quizSourceLabel,
                        itemFeedbacks = feedbacks
                    )
                )
            }
        }
    }

    // ==================== Math Practice Notebook Photo Checker ====================

    fun selectMathPracticeProblem(index: Int) {
        val chapter = _state.value.selectedChapter ?: return
        val maxIdx = chapter.mathPracticePrompts.lastIndex.coerceAtLeast(0)
        _state.update {
            it.copy(
                activeMathProblemIndex = index.coerceIn(0, maxIdx),
                errorMessage = null
            )
        }
    }

    fun attachMathPhotoUri(problemIndex: Int, uri: Uri) {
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
                        mathPhotoPaths = curr.mathPhotoPaths + (problemIndex to savedPath),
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

    fun clearMathPhoto(problemIndex: Int) {
        _state.update { curr ->
            curr.copy(
                mathPhotoPaths = curr.mathPhotoPaths - problemIndex,
                mathEvaluations = curr.mathEvaluations - problemIndex
            )
        }
    }

    fun evaluateActiveMathPhoto() {
        val curr = _state.value
        val chapter = curr.selectedChapter ?: return
        val idx = curr.activeMathProblemIndex
        val problemText = chapter.mathPracticePrompts.getOrNull(idx) ?: return
        val photoPath = curr.mathPhotoPaths[idx]
        if (photoPath.isNullOrBlank()) {
            _state.update { it.copy(errorMessage = "প্রথমে ক্যামেরা বা গ্যালারি থেকে খাতায় করা অঙ্কের ছবি দাও।") }
            return
        }

        activeTaskJob?.cancel()
        _state.update { it.copy(isEvaluatingMathPhoto = true, errorMessage = null) }

        activeTaskJob = scope.launch {
            try {
                val eval = testService.evaluateMathNotebookPhoto(
                    chapter = chapter,
                    problemIndex = idx,
                    problemText = problemText,
                    photoPath = photoPath
                )

                // Sync math notebook check directly into "ফলাফল" (Results) tab & XP!
                val accuracyPct = ((eval.marksObtained * 100f) / eval.maxMarks.coerceAtLeast(1)).toInt().coerceIn(0, 100)
                withContext(Dispatchers.IO) {
                    studyRepository.saveExamAttempt(
                        ExamAttemptEntity(
                            subjectId = WbbseSubject.MATHEMATICS.id,
                            examType = "READING_MATH_CHECK",
                            questionSummary = "গণিত খাতা যাচাই • ${chapter.title} (অঙ্ক ${idx + 1})",
                            scoreObtained = eval.marksObtained.toFloat(),
                            maxMarks = eval.maxMarks.toFloat(),
                            accuracyPercent = accuracyPct,
                            feedbackSummary = "গণিত খাতা যাচাই (${chapter.title}): ${eval.marksObtained}/${eval.maxMarks} • ${eval.overallFeedbackBn.take(120)}"
                        )
                    )
                }

                gamificationController.recordExternalQuizSolved(
                    correctCount = if (eval.marksObtained >= 3) 1 else 0,
                    totalQuestions = 1
                )

                _state.update { s ->
                    s.copy(
                        isEvaluatingMathPhoto = false,
                        mathEvaluations = s.mathEvaluations + (idx to eval),
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isEvaluatingMathPhoto = false,
                        errorMessage = MultiProviderOnlineAiClient.toCleanBengaliErrorMessage(e)
                    )
                }
            }
        }
    }

    fun dismissError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun shutdown() {
        activeTaskJob?.cancel()
        audioEngine.shutdown()
    }

    private fun markChapterRead(subject: WbbseSubject, chapterId: String) {
        val key = "${subject.id}::$chapterId"
        val current = _readChapterKeys.value
        if (current.contains(key)) return
        val updated = current + key
        _readChapterKeys.value = updated
        readingPrefs.edit().putStringSet(KEY_READ_CHAPTER_KEYS, updated).apply()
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

    companion object {
        private const val READING_PROGRESS_PREFS = "eduai_reading_progress_prefs"
        private const val KEY_READ_CHAPTER_KEYS = "read_chapter_keys"
    }
}
