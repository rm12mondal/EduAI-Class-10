package com.example.viewmodel

import android.content.Context
import com.example.data.ai.OnlineApiKeyStore
import com.example.data.exam.ExamVaultManager
import com.example.data.exam.ShortMasterLocalBank
import com.example.data.exam.WbbseExamBank
import com.example.data.gguf.GgufModelManager
import com.example.data.local.DailyPlanTaskEntity
import com.example.data.local.ExamAttemptEntity
import com.example.data.local.MasterDataEntity
import com.example.data.local.StudyRepository
import com.example.data.local.StudyStreakEntity
import com.example.data.local.TopperMistakeEntity
import com.example.data.master.WbbseCategoryQuestionEngine
import com.example.data.planner.DailyPlannerService
import com.example.data.speech.EduTtsManager
import com.example.data.topper.TopperQuestionBank
import com.example.model.AudioRevisionTrack
import com.example.model.AudioRevisionUiState
import com.example.model.DailyPlannerUiState
import com.example.model.ExamVaultQuestionItem
import com.example.model.GgufModelStatus
import com.example.model.InferenceMode
import com.example.model.MapBoardDomain
import com.example.model.MapBoardUiState
import com.example.model.MapPointingLocation
import com.example.model.OnlineExamQuestionType
import com.example.model.RapidFireAnswerRecord
import com.example.model.RapidFireQuestion
import com.example.model.RapidFireQuestionType
import com.example.model.RapidFireResult
import com.example.model.RapidFireTimerMode
import com.example.model.RapidFireUiState
import com.example.model.ShortMasterQuestion
import com.example.model.ShortMasterQuestionKind
import com.example.model.ShortMasterTestMode
import com.example.model.SmartLearningMessage
import com.example.model.TopperSectionType
import com.example.model.TopperSubjectTrack
import com.example.model.TtsVoiceSettings
import com.example.model.WbbseExamCategory
import com.example.model.WbbseSubject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Dedicated controller orchestrating the 4 Topper-Making Flagship Upgrades:
 * 1. AI Daily Study Planner & Streak Tracker (Room + Online Gemini / Offline WBBSE)
 * 2. Interactive Map Pointing Practice Board (History 4-mark & Geography 10-mark)
 * 3. Rapid Fire MCQ & SAQ Speed Booster (20/30 Qs, 30s/Q or 15-min timer, auto-Mistake Notebook)
 * 4. Hands-Free Voice Tutor & Audio Revision Podcast Player (Continuous Bengali/English TTS)
 */
class TopperExtrasController(
    private val appContext: Context,
    private val scope: CoroutineScope,
    private val studyRepository: StudyRepository,
    private val ggufModelManager: GgufModelManager,
    private val ttsManager: EduTtsManager,
    private val getCurrentVoiceSettings: () -> TtsVoiceSettings,
    private val getCurrentInferenceMode: () -> InferenceMode
) {
    private val plannerService = DailyPlannerService(ggufModelManager)
    private val todayStamp: String get() = formatDate(Date())

    private val _plannerState = MutableStateFlow(DailyPlannerUiState(dateStamp = todayStamp))
    val plannerState: StateFlow<DailyPlannerUiState> = _plannerState.asStateFlow()

    private val _mapBoardState = MutableStateFlow(MapBoardUiState())
    val mapBoardState: StateFlow<MapBoardUiState> = _mapBoardState.asStateFlow()

    private val _rapidFireState = MutableStateFlow(RapidFireUiState())
    val rapidFireState: StateFlow<RapidFireUiState> = _rapidFireState.asStateFlow()

    private val _audioRevisionState = MutableStateFlow(AudioRevisionUiState())
    val audioRevisionState: StateFlow<AudioRevisionUiState> = _audioRevisionState.asStateFlow()

    private var rapidFireTimerJob: Job? = null
    private var autoAdvanceDelayJob: Job? = null

    init {
        scope.launch {
            val today = todayStamp
            combine(
                studyRepository.observeDailyPlanTasks(today),
                studyRepository.studyStreak
            ) { tasks, streakEntity ->
                tasks to (streakEntity ?: StudyStreakEntity())
            }.collect { (tasks, streak) ->
                _plannerState.update { current ->
                    current.copy(
                        dateStamp = today,
                        tasks = tasks,
                        streak = streak,
                        selectedHours = tasks.firstOrNull()?.targetHours ?: streak.selectedDailyHours
                    )
                }
            }
        }
    }

    fun ensureTodayPlanInitialized(masterNotes: List<MasterDataEntity>) {
        scope.launch {
            val today = todayStamp
            val existing = studyRepository.getDailyPlanTasks(today)
            val now = System.currentTimeMillis()
            val dueRevisions = studyRepository.getAllRevisionsSnapshot()
                .filter { it.masteryStage < 3 && it.nextReviewAtMs <= now }

            if (existing.isEmpty()) {
                val streak = studyRepository.getStudyStreak()
                val hours = streak.selectedDailyHours.takeIf { it in listOf(2, 4, 6) } ?: 4
                val (tasks, badge) = plannerService.generateDailyPlan(
                    dateStamp = today,
                    targetHours = hours,
                    inferenceMode = InferenceMode.OFFLINE, // fast instant startup; user can regenerate with Online AI anytime
                    allMasterNotes = masterNotes,
                    dueRevisions = dueRevisions
                )
                studyRepository.replaceDailyPlanTasks(today, tasks)
                _plannerState.update { it.copy(sourceBadge = badge) }
            } else if (dueRevisions.isNotEmpty()) {
                // Seamlessly weave up to 2 due 1/3/7-day items into today's already-generated practice plan
                dueRevisions.take(2).forEach { rev ->
                    studyRepository.weaveSpacedRevisionIntoTodayPlan(
                        dateStamp = today,
                        subjectId = rev.subjectId,
                        topicTitle = rev.topicTitle,
                        keySummary = rev.keySummary,
                        sourceType = rev.sourceType
                    )
                }
            }
        }
    }

    // ==================== 1. Daily Study Planner & Streak ====================

    fun setPlannerSheetOpen(open: Boolean) {
        _plannerState.update { it.copy(isSheetOpen = open) }
    }

    fun generateNewDailyPlan(hours: Int, masterNotes: List<MasterDataEntity>) {
        val safeHours = hours.takeIf { it in listOf(2, 4, 6) } ?: 4
        scope.launch {
            _plannerState.update { it.copy(selectedHours = safeHours, isGenerating = true) }
            val currentStreak = studyRepository.getStudyStreak()
            studyRepository.saveStudyStreak(currentStreak.copy(selectedDailyHours = safeHours))

            val today = todayStamp
            val now = System.currentTimeMillis()
            val dueRevisions = studyRepository.getAllRevisionsSnapshot()
                .filter { it.masteryStage < 3 && it.nextReviewAtMs <= now }
            val (tasks, badge) = plannerService.generateDailyPlan(
                dateStamp = today,
                targetHours = safeHours,
                inferenceMode = getCurrentInferenceMode(),
                allMasterNotes = masterNotes,
                dueRevisions = dueRevisions
            )
            studyRepository.replaceDailyPlanTasks(today, tasks)
            _plannerState.update {
                it.copy(
                    isGenerating = false,
                    selectedHours = safeHours,
                    sourceBadge = badge
                )
            }
        }
    }

    fun toggleDailyTaskCompleted(task: DailyPlanTaskEntity) {
        scope.launch {
            val newCompleted = !task.isCompleted
            studyRepository.setDailyTaskCompleted(task.id, newCompleted)

            val streak = studyRepository.getStudyStreak()
            val today = todayStamp
            val updatedTotal = (streak.totalTasksCompleted + if (newCompleted) 1 else -1).coerceAtLeast(0)

            val updatedStreak = if (newCompleted && streak.lastCompletedDateStamp != today) {
                val yesterday = getYesterdayDateStamp()
                val nextStreak = if (streak.lastCompletedDateStamp == yesterday) {
                    streak.currentStreak + 1
                } else {
                    1
                }
                streak.copy(
                    currentStreak = nextStreak,
                    longestStreak = maxOf(streak.longestStreak, nextStreak),
                    lastCompletedDateStamp = today,
                    totalTasksCompleted = updatedTotal
                )
            } else {
                streak.copy(totalTasksCompleted = updatedTotal)
            }
            studyRepository.saveStudyStreak(updatedStreak)
        }
    }

    // ==================== 2. Interactive Map Pointing Board ====================

    fun openMapBoard(domain: MapBoardDomain) {
        _mapBoardState.value = MapBoardUiState(isOpen = true, domain = domain)
    }

    fun switchMapBoardDomain(domain: MapBoardDomain) {
        _mapBoardState.update { it.copy(domain = domain) }
    }

    fun closeMapBoard() {
        _mapBoardState.update { it.copy(isOpen = false) }
    }

    /**
     * Silently records a wrong map-pointing tap into SQLite 1/3/7-day spaced repetition
     * and weaves it into today's daily practice.
     */
    fun recordWrongMapPointSilently(
        domain: MapBoardDomain,
        location: MapPointingLocation
    ) {
        val effectiveDomain = if (domain == MapBoardDomain.MIXED) location.domain else domain
        val subj = if (effectiveDomain == MapBoardDomain.HISTORY) WbbseSubject.HISTORY else WbbseSubject.GEOGRAPHY
        scope.launch {
            studyRepository.recordWrongAnswerSilently(
                subjectId = subj.id,
                chapterName = effectiveDomain.titleBn,
                topicTitle = "ম্যাপ: ${location.nameBn}",
                keySummary = "${location.regionHintBn} • প্রতীক: ${location.symbolType.symbolChar} • ${location.boardTipBn}",
                sourceType = "MAP_WRONG",
                todayDateStamp = todayStamp
            )
        }
    }

    // ==================== 3. Rapid Fire MCQ & SAQ Speed Booster ====================

    fun openRapidFire(subject: WbbseSubject? = null, category: WbbseExamCategory? = null) {
        stopRapidFireTimer()
        _rapidFireState.value = RapidFireUiState(
            isOpen = true,
            selectedSubject = category?.linkedSubject ?: subject,
            selectedCategory = category ?: subject?.let { WbbseExamCategory.defaultForSubject(it) },
            questionType = RapidFireQuestionType.MCQ,
            questionCountTarget = 20,
            timerMode = RapidFireTimerMode.PER_QUESTION_30S
        )
    }

    fun closeRapidFire() {
        stopRapidFireTimer()
        _rapidFireState.update { it.copy(isOpen = false, isRunning = false, isGenerating = false) }
    }

    fun updateRapidFireSetup(
        subject: WbbseSubject? = _rapidFireState.value.selectedSubject,
        category: WbbseExamCategory? = _rapidFireState.value.selectedCategory,
        questionType: RapidFireQuestionType = _rapidFireState.value.questionType,
        questionCount: Int = _rapidFireState.value.questionCountTarget,
        timerMode: RapidFireTimerMode = _rapidFireState.value.timerMode
    ) {
        _rapidFireState.update {
            it.copy(
                selectedSubject = category?.linkedSubject ?: subject,
                selectedCategory = category,
                questionType = questionType,
                questionCountTarget = questionCount.coerceIn(10, 60),
                timerMode = timerMode,
                result = null
            )
        }
    }

    fun startRapidFire(masterNotes: List<MasterDataEntity>) {
        val cfg = _rapidFireState.value
        if (cfg.isGenerating) return
        stopRapidFireTimer()

        _rapidFireState.update {
            it.copy(isGenerating = true, result = null)
        }

        scope.launch {
            val count = cfg.questionCountTarget.coerceIn(10, 60)
            val category = cfg.selectedCategory
            val questions = mutableListOf<RapidFireQuestion>()
            val seen = mutableSetOf<String>()

            fun addUnique(q: RapidFireQuestion) {
                val key = q.questionText.trim().lowercase()
                if (key.length >= 4 && seen.add(key)) {
                    questions.add(q)
                }
            }

            // 1. Optional Online AI fresh pool when Online mode & API Key active
            val onlineActive = getCurrentInferenceMode() == InferenceMode.ONLINE && OnlineApiKeyStore.hasActiveApiKey()
            if (onlineActive && category != null) {
                val onlineQs = runCatching {
                    when (cfg.questionType) {
                        RapidFireQuestionType.MCQ -> WbbseCategoryQuestionEngine.generateOnlineCategoryQuestions(
                            appContext = appContext,
                            category = category,
                            questionType = OnlineExamQuestionType.MCQ,
                            count = count
                        )
                        RapidFireQuestionType.SAQ -> WbbseCategoryQuestionEngine.generateOnlineCategoryQuestions(
                            appContext = appContext,
                            category = category,
                            questionType = OnlineExamQuestionType.SAQ,
                            count = count
                        )
                        RapidFireQuestionType.MIXED -> {
                            val half = (count / 2).coerceAtLeast(10)
                            val m = WbbseCategoryQuestionEngine.generateOnlineCategoryQuestions(
                                appContext = appContext,
                                category = category,
                                questionType = OnlineExamQuestionType.MCQ,
                                count = half
                            )
                            val s = WbbseCategoryQuestionEngine.generateOnlineCategoryQuestions(
                                appContext = appContext,
                                category = category,
                                questionType = OnlineExamQuestionType.SAQ,
                                count = (count - m.size).coerceAtLeast(10)
                            )
                            (m + s).shuffled()
                        }
                    }
                }.getOrElse { emptyList() }

                onlineQs.forEach { oq ->
                    addUnique(
                        RapidFireQuestion(
                            id = "rf_ai_${oq.id}",
                            subject = category.linkedSubject,
                            chapterLabel = "${category.shortPillBn} • ${oq.chapterName}",
                            questionText = oq.questionText,
                            options = oq.options,
                            correctIndex = oq.correctOptionIndex.coerceIn(0, 3),
                            explanation = oq.explanationBn.ifBlank { oq.modelAnswerBn },
                            isSaq = oq.options.size < 4,
                            marks = oq.marks.coerceIn(1, 2),
                            modelAnswer = oq.modelAnswerBn,
                            keyTerms = oq.keyTerms
                        )
                    )
                }
            }

            // 2. Unified 16-category curated & expanded bank
            if (questions.size < count) {
                WbbseCategoryQuestionEngine.buildRapidFireQuestions(
                    category = category,
                    questionType = cfg.questionType,
                    count = count,
                    masterNotes = masterNotes
                ).forEach(::addUnique)
            }

            // 3. Fallback deep subject pool if needed
            if (questions.size < count) {
                buildOfflineRapidFirePool(
                    subject = category?.linkedSubject ?: cfg.selectedSubject,
                    questionType = cfg.questionType,
                    count = count - questions.size + 6,
                    masterNotes = masterNotes
                ).forEach(::addUnique)
            }

            val finalQuestions = questions.take(count)
            if (finalQuestions.isEmpty()) {
                _rapidFireState.update { it.copy(isGenerating = false) }
                return@launch
            }

            val initialSec = when (cfg.timerMode) {
                RapidFireTimerMode.PER_QUESTION_30S -> 30
                RapidFireTimerMode.TOTAL_15_MIN -> 15 * 60
            }
            val ggufHint = when {
                onlineActive && category != null -> "🌐 অনলাইন AI + যাচাইকৃত WBBSE প্রশ্নব্যাংক (${category.shortPillBn})"
                ggufModelManager.state.value.status == GgufModelStatus.READY_LOADED -> "⚡ লোকাল Llama .gguf + যাচাইকৃত WBBSE প্রশ্নব্যাংক সক্রিয় (১০০% অফলাইন)"
                else -> "⚡ ১০০% অফলাইন WBBSE প্রশ্নব্যাংক সক্রিয়"
            }

            _rapidFireState.update {
                it.copy(
                    isGenerating = false,
                    isRunning = true,
                    questions = finalQuestions,
                    currentIndex = 0,
                    secondsRemaining = initialSec,
                    totalElapsedSec = 0,
                    currentQuestionElapsedSec = 0,
                    selectedOptionForCurrent = null,
                    currentSaqInput = "",
                    showFeedbackForCurrent = false,
                    currentStreakCombo = 0,
                    answeredRecords = emptyList(),
                    result = null,
                    ggufTipNote = ggufHint
                )
            }
            startRapidFireTimer()
        }
    }

    fun answerRapidFireOption(optionIndex: Int) {
        val state = _rapidFireState.value
        if (!state.isRunning || state.showFeedbackForCurrent) return
        val q = state.questions.getOrNull(state.currentIndex) ?: return
        if (q.isSaq) return

        val isCorrect = optionIndex == q.correctIndex
        val record = RapidFireAnswerRecord(
            question = q,
            selectedIndex = optionIndex,
            typedSaqAnswer = null,
            isCorrect = isCorrect,
            timeTakenSec = state.currentQuestionElapsedSec.coerceAtLeast(1).toFloat()
        )
        _rapidFireState.update {
            it.copy(
                selectedOptionForCurrent = optionIndex,
                showFeedbackForCurrent = true,
                currentStreakCombo = if (isCorrect) it.currentStreakCombo + 1 else 0,
                answeredRecords = it.answeredRecords + record
            )
        }

        if (!isCorrect) {
            val correctAnswerText = q.options.getOrNull(q.correctIndex).orEmpty()
            scope.launch {
                studyRepository.recordWrongAnswerSilently(
                    subjectId = q.subject.id,
                    chapterName = q.chapterLabel,
                    topicTitle = q.questionText.take(78),
                    keySummary = "সঠিক উত্তর: $correctAnswerText • ${q.explanation}",
                    sourceType = "QUIZ_WRONG",
                    todayDateStamp = todayStamp
                )
            }
        }
    }

    fun updateRapidFireSaqInput(input: String) {
        val state = _rapidFireState.value
        if (!state.isRunning || state.showFeedbackForCurrent) return
        _rapidFireState.update { it.copy(currentSaqInput = input) }
    }

    fun submitRapidFireSaqAnswer() {
        val state = _rapidFireState.value
        if (!state.isRunning || state.showFeedbackForCurrent) return
        val q = state.questions.getOrNull(state.currentIndex) ?: return
        if (!q.isSaq) return

        val trimmed = state.currentSaqInput.trim()
        val isCorrect = evaluateRapidFireSaq(trimmed, q)
        val record = RapidFireAnswerRecord(
            question = q,
            selectedIndex = null,
            typedSaqAnswer = trimmed,
            isCorrect = isCorrect,
            timeTakenSec = state.currentQuestionElapsedSec.coerceAtLeast(1).toFloat()
        )
        _rapidFireState.update {
            it.copy(
                selectedOptionForCurrent = null,
                currentSaqInput = trimmed,
                showFeedbackForCurrent = true,
                currentStreakCombo = if (isCorrect) it.currentStreakCombo + 1 else 0,
                answeredRecords = it.answeredRecords + record
            )
        }

        if (!isCorrect) {
            scope.launch {
                studyRepository.recordWrongAnswerSilently(
                    subjectId = q.subject.id,
                    chapterName = q.chapterLabel,
                    topicTitle = q.questionText.take(78),
                    keySummary = "আদর্শ উত্তর: ${q.modelAnswer} • ${q.explanation}",
                    sourceType = "QUIZ_WRONG",
                    todayDateStamp = todayStamp
                )
            }
        }
    }

    private fun evaluateRapidFireSaq(userInput: String, q: RapidFireQuestion): Boolean {
        if (userInput.isBlank()) return false
        val synthetic = ShortMasterQuestion(
            id = q.id,
            subject = q.subject,
            chapter = q.chapterLabel,
            kind = ShortMasterQuestionKind.SAQ,
            questionText = q.questionText,
            idealAnswer = q.modelAnswer,
            matchKeywords = q.keyTerms,
            explanation = q.explanation
        )
        return ShortMasterLocalBank.evaluateSaqKeywordMatch(userInput, synthetic)
    }

    fun advanceRapidFireNext() {
        val state = _rapidFireState.value
        if (!state.isRunning) return

        val nextIdx = state.currentIndex + 1
        if (nextIdx >= state.questions.size) {
            finishRapidFire()
            return
        }

        _rapidFireState.update {
            it.copy(
                currentIndex = nextIdx,
                currentQuestionElapsedSec = 0,
                selectedOptionForCurrent = null,
                currentSaqInput = "",
                showFeedbackForCurrent = false,
                secondsRemaining = if (it.timerMode == RapidFireTimerMode.PER_QUESTION_30S) 30 else it.secondsRemaining
            )
        }
    }

    fun finishRapidFireEarly() {
        finishRapidFire()
    }

    private fun startRapidFireTimer() {
        stopRapidFireTimer()
        rapidFireTimerJob = scope.launch {
            while (true) {
                delay(1_000L)
                val state = _rapidFireState.value
                if (!state.isRunning) break
                if (state.showFeedbackForCurrent) continue

                val nextRemaining = (state.secondsRemaining - 1).coerceAtLeast(0)
                val nextTotalElapsed = state.totalElapsedSec + 1
                val nextQElapsed = state.currentQuestionElapsedSec + 1

                if (nextRemaining == 0) {
                    if (state.timerMode == RapidFireTimerMode.PER_QUESTION_30S) {
                        val q = state.questions.getOrNull(state.currentIndex)
                        if (q != null) {
                            val timeoutRecord = RapidFireAnswerRecord(
                                question = q,
                                selectedIndex = null,
                                typedSaqAnswer = if (q.isSaq) state.currentSaqInput.trim().ifBlank { null } else null,
                                isCorrect = false,
                                timeTakenSec = 30f
                            )
                            _rapidFireState.update {
                                it.copy(
                                    secondsRemaining = 0,
                                    totalElapsedSec = nextTotalElapsed,
                                    currentQuestionElapsedSec = nextQElapsed,
                                    showFeedbackForCurrent = true,
                                    selectedOptionForCurrent = null,
                                    currentStreakCombo = 0,
                                    answeredRecords = it.answeredRecords + timeoutRecord
                                )
                            }
                            val correctAnswerText = if (q.isSaq) {
                                q.modelAnswer
                            } else {
                                q.options.getOrNull(q.correctIndex).orEmpty()
                            }
                            scope.launch {
                                studyRepository.recordWrongAnswerSilently(
                                    subjectId = q.subject.id,
                                    chapterName = q.chapterLabel,
                                    topicTitle = q.questionText.take(78),
                                    keySummary = "সময় শেষ হয়েছিল • সঠিক উত্তর: $correctAnswerText",
                                    sourceType = "QUIZ_WRONG",
                                    todayDateStamp = todayStamp
                                )
                            }
                        }
                    } else {
                        _rapidFireState.update {
                            it.copy(secondsRemaining = 0, totalElapsedSec = nextTotalElapsed)
                        }
                        finishRapidFire()
                        break
                    }
                } else {
                    _rapidFireState.update {
                        it.copy(
                            secondsRemaining = nextRemaining,
                            totalElapsedSec = nextTotalElapsed,
                            currentQuestionElapsedSec = nextQElapsed
                        )
                    }
                }
            }
        }
    }

    private fun stopRapidFireTimer() {
        rapidFireTimerJob?.cancel()
        rapidFireTimerJob = null
    }

    private fun finishRapidFire() {
        stopRapidFireTimer()
        val state = _rapidFireState.value
        val records = state.answeredRecords
        val total = records.size.coerceAtLeast(1)
        val correct = records.count { it.isCorrect }
        val timeouts = records.count {
            if (it.question.isSaq) it.typedSaqAnswer.isNullOrBlank() && !it.isCorrect
            else it.selectedIndex == null
        }
        val wrong = records.count { !it.isCorrect }
        val accuracy = ((correct * 100f) / total).roundToInt()
        val avgSec = if (records.isEmpty()) 0f else {
            (records.sumOf { it.timeTakenSec.toDouble() } / records.size).toFloat()
        }

        val rating = when {
            accuracy >= 85 && avgSec <= 15f -> "⚡ সুপার ফাস্ট টপার!"
            accuracy >= 70 && avgSec <= 22f -> "🔥 দারুণ বোর্ড স্পিড"
            accuracy >= 50 -> "👍 ভালো চেষ্টা — আরও দ্রুত করো"
            else -> "📚 ভুলের খাতা থেকে এখনই রিভিশন দাও"
        }

        val wrongRecords = records.filter { !it.isCorrect }
        val result = RapidFireResult(
            subject = state.selectedSubject,
            category = state.selectedCategory,
            questionType = state.questionType,
            totalQuestions = records.size,
            correctCount = correct,
            wrongCount = wrong,
            timeoutCount = timeouts,
            accuracyPercent = accuracy,
            avgSecondsPerQuestion = avgSec,
            totalSecondsElapsed = state.totalElapsedSec,
            mistakesSavedCount = wrongRecords.size,
            speedRatingBn = rating,
            records = records
        )

        _rapidFireState.update {
            it.copy(isRunning = false, result = result)
        }

        scope.launch {
            val subjectForAttempt = state.selectedCategory?.linkedSubject
                ?: state.selectedSubject
                ?: WbbseSubject.PHYSICAL_SCIENCE
            val titleSubject = state.selectedCategory?.titleBn
                ?: state.selectedSubject?.bengaliName
                ?: "সকল ১৬টি বিভাগ মিক্স"
            studyRepository.saveExamAttempt(
                ExamAttemptEntity(
                    subjectId = subjectForAttempt.id,
                    examType = "RAPID_FIRE_${state.questionType.name}",
                    questionSummary = "র্যাপিড ফায়ার ${state.questionType.shortLabelBn} ($titleSubject • ${records.size} প্রশ্ন)",
                    scoreObtained = correct.toFloat(),
                    maxMarks = records.size.coerceAtLeast(1).toFloat(),
                    accuracyPercent = accuracy,
                    feedbackSummary = "$rating | গড় সময়: ${"%.1f".format(avgSec)} সেকেন্ড/প্রশ্ন"
                )
            )

            if (records.isNotEmpty()) {
                val vaultItems = records.map { rec ->
                    val q = rec.question
                    val userAns = if (q.isSaq) {
                        rec.typedSaqAnswer.orEmpty().ifBlank { "সময় শেষ / উত্তর দেওয়া হয়নি" }
                    } else {
                        rec.selectedIndex?.let { idx -> q.options.getOrNull(idx) } ?: "সময় শেষ / উত্তর দেওয়া হয়নি"
                    }
                    val correctAns = if (q.isSaq) {
                        q.modelAnswer
                    } else {
                        q.options.getOrNull(q.correctIndex).orEmpty()
                    }
                    ExamVaultQuestionItem(
                        questionText = q.questionText,
                        options = q.options,
                        userSelectedAnswer = userAns,
                        correctAnswer = correctAns,
                        isCorrect = rec.isCorrect,
                        explanation = q.explanation.ifBlank { q.modelAnswer }
                    )
                }
                ExamVaultManager.saveExamRecord(
                    context = appContext,
                    examTitle = "র্যাপিড ফায়ার ${state.questionType.shortLabelBn} ($titleSubject)",
                    sourceChannel = "র্যাপিড ফায়ার",
                    subjectNameBn = titleSubject,
                    chapterName = "${state.questionType.labelBn} • ${state.timerMode.labelBn}",
                    score = correct.toFloat(),
                    maxMarks = records.size.toFloat(),
                    correctCount = correct,
                    wrongCount = wrong,
                    questions = vaultItems
                )
            }

            if (wrongRecords.isNotEmpty()) {
                val mistakeEntities = wrongRecords.map { rec ->
                    val q = rec.question
                    val track = mapSubjectToTopperTrack(q.subject)
                    if (q.isSaq) {
                        TopperMistakeEntity(
                            trackId = track.id,
                            questionId = "rf_saq_${q.id}",
                            sectionCode = TopperSectionType.SECTION_B_VSAQ.name,
                            marks = q.marks,
                            chapter = q.chapterLabel,
                            questionText = q.questionText,
                            optionsJoined = "",
                            correctOptionIndex = 0,
                            isTwisted = false,
                            simpleMeaningBn = q.explanation.ifBlank { q.modelAnswer },
                            modelAnswer = q.modelAnswer,
                            presentationTip = "র্যাপিড ফায়ার SAQ-তে ভুল বা অসম্পূর্ণ উত্তর — মূল শব্দ মনে রাখো।",
                            keyTermsCsv = q.keyTerms.joinToString(","),
                            mistakeNote = if (rec.typedSaqAnswer.isNullOrBlank()) "সময় শেষ হয়ে গিয়েছিল" else "SAQ উত্তরে মূল তথ্য বাদ পড়েছিল"
                        )
                    } else {
                        TopperMistakeEntity(
                            trackId = track.id,
                            questionId = "rf_${q.id}",
                            sectionCode = TopperSectionType.SECTION_A_MCQ.name,
                            marks = 1,
                            chapter = q.chapterLabel,
                            questionText = q.questionText,
                            optionsJoined = q.options.joinToString("|||"),
                            correctOptionIndex = q.correctIndex,
                            isTwisted = false,
                            simpleMeaningBn = q.explanation,
                            modelAnswer = q.options.getOrElse(q.correctIndex) { "" },
                            presentationTip = "র্যাপিড ফায়ারে ভুল হয়েছিল (${if (rec.selectedIndex == null) "সময় শেষ" else "ভুল অপশন"}) — সঠিক তথ্য মনে রাখো।",
                            keyTermsCsv = q.chapterLabel,
                            mistakeNote = if (rec.selectedIndex == null) "সময় শেষ হয়ে গিয়েছিল" else "র্যাপিড ফায়ারে ভুল উত্তর"
                        )
                    }
                }
                studyRepository.saveTopperMistakes(mistakeEntities)
            }
        }
    }

    private fun buildOfflineRapidFirePool(
        subject: WbbseSubject?,
        questionType: RapidFireQuestionType,
        count: Int,
        masterNotes: List<MasterDataEntity>
    ): List<RapidFireQuestion> {
        val mcqPool = if (questionType == RapidFireQuestionType.SAQ) emptyList()
        else buildMcqRapidFirePool(subject, count, masterNotes)

        val saqPool = if (questionType == RapidFireQuestionType.MCQ) emptyList()
        else buildSaqRapidFirePool(subject, count, masterNotes)

        return when (questionType) {
            RapidFireQuestionType.MCQ -> mcqPool.shuffled().take(count)
            RapidFireQuestionType.SAQ -> saqPool.shuffled().take(count)
            RapidFireQuestionType.MIXED -> {
                val saqTarget = (count / 2).coerceAtLeast(1)
                val mcqTarget = count - saqTarget
                val chosenMcqs = mcqPool.shuffled().take(mcqTarget)
                val chosenSaqs = saqPool.shuffled().take(saqTarget)
                val combined = (chosenMcqs + chosenSaqs).toMutableList()
                if (combined.size < count) {
                    val remaining = count - combined.size
                    val extra = (mcqPool + saqPool).filterNot { item -> combined.any { it.id == item.id } }
                        .shuffled()
                        .take(remaining)
                    combined.addAll(extra)
                }
                combined.shuffled().take(count)
            }
        }
    }

    private fun buildMcqRapidFirePool(
        subject: WbbseSubject?,
        count: Int,
        masterNotes: List<MasterDataEntity>
    ): List<RapidFireQuestion> {
        val subjects = if (subject != null) listOf(subject) else WbbseSubject.entries
        val pool = mutableListOf<RapidFireQuestion>()
        val seenTexts = mutableSetOf<String>()

        subjects.forEach { subj ->
            WbbseExamBank.getMcqs(subj).forEach { mcq ->
                val norm = mcq.question.trim()
                if (seenTexts.add(norm)) {
                    pool.add(
                        RapidFireQuestion(
                            id = mcq.id,
                            subject = subj,
                            chapterLabel = subj.bengaliName,
                            questionText = mcq.question,
                            options = mcq.options,
                            correctIndex = mcq.correctIndex,
                            explanation = mcq.explanation,
                            isSaq = false,
                            marks = 1
                        )
                    )
                }
            }
        }

        val tracks = if (subject != null) {
            TopperSubjectTrack.entries.filter { it.linkedSubject == subject }
        } else {
            TopperSubjectTrack.entries
        }
        tracks.forEach { track ->
            TopperQuestionBank.getTwistedQuestions(track)
                .filter { it.options.size >= 4 && it.correctOptionIndex in it.options.indices }
                .forEach { tq ->
                    val norm = tq.questionText.trim()
                    if (seenTexts.add(norm)) {
                        pool.add(
                            RapidFireQuestion(
                                id = tq.id,
                                subject = track.linkedSubject,
                                chapterLabel = tq.chapter,
                                questionText = tq.questionText,
                                options = tq.options,
                                correctIndex = tq.correctOptionIndex,
                                explanation = tq.simpleMeaningBn.ifBlank { tq.modelAnswer },
                                isSaq = false,
                                marks = 1
                            )
                        )
                    }
                }
        }

        if (pool.size < count) {
            subjects.forEach { subj ->
                ShortMasterLocalBank.buildTestPaper(
                    subject = subj,
                    mode = ShortMasterTestMode.MCQ,
                    requestedCount = count,
                    masterNotes = masterNotes
                ).forEach { smq ->
                    val norm = smq.questionText.trim()
                    if (smq.options.size >= 4 &&
                        smq.correctOptionIndex in smq.options.indices &&
                        seenTexts.add(norm)
                    ) {
                        pool.add(
                            RapidFireQuestion(
                                id = "sm_mcq_${smq.id}",
                                subject = subj,
                                chapterLabel = smq.chapter,
                                questionText = smq.questionText,
                                options = smq.options,
                                correctIndex = smq.correctOptionIndex,
                                explanation = smq.explanation,
                                isSaq = false,
                                marks = 1
                            )
                        )
                    }
                }
            }
        }

        return pool
    }

    private fun buildSaqRapidFirePool(
        subject: WbbseSubject?,
        count: Int,
        masterNotes: List<MasterDataEntity>
    ): List<RapidFireQuestion> {
        val subjects = if (subject != null) listOf(subject) else WbbseSubject.entries
        val pool = mutableListOf<RapidFireQuestion>()
        val seenTexts = mutableSetOf<String>()

        // 1. Curated WbbseExamBank SAQs (1-2 marks)
        subjects.forEach { subj ->
            WbbseExamBank.getSaqs(subj).forEach { saq ->
                val norm = saq.question.trim()
                if (seenTexts.add(norm)) {
                    pool.add(
                        RapidFireQuestion(
                            id = "saq_${saq.id}",
                            subject = subj,
                            chapterLabel = subj.bengaliName,
                            questionText = saq.question,
                            explanation = saq.modelAnswer,
                            isSaq = true,
                            marks = saq.maxMarks.coerceIn(1, 2),
                            modelAnswer = saq.modelAnswer,
                            keyTerms = saq.keyTerms
                        )
                    )
                }
            }
        }

        // 2. ShortMasterLocalBank rich 1-mark SAQs across chapters
        val perSubjectTarget = if (subject != null) count + 6 else ((count / subjects.size) + 4)
        subjects.forEach { subj ->
            ShortMasterLocalBank.buildTestPaper(
                subject = subj,
                mode = ShortMasterTestMode.SAQ,
                requestedCount = perSubjectTarget,
                masterNotes = masterNotes
            ).forEach { smq ->
                val norm = smq.questionText.trim()
                if (seenTexts.add(norm)) {
                    pool.add(
                        RapidFireQuestion(
                            id = "sm_saq_${smq.id}",
                            subject = subj,
                            chapterLabel = smq.chapter,
                            questionText = smq.questionText,
                            explanation = smq.explanation.ifBlank { smq.idealAnswer },
                            isSaq = true,
                            marks = 1,
                            modelAnswer = smq.idealAnswer,
                            keyTerms = smq.matchKeywords
                        )
                    )
                }
            }
        }

        // 3. Topper Twisted 1-2 mark SAQs
        val tracks = if (subject != null) {
            TopperSubjectTrack.entries.filter { it.linkedSubject == subject }
        } else {
            TopperSubjectTrack.entries
        }
        tracks.forEach { track ->
            TopperQuestionBank.getTwistedQuestions(track)
                .filter { it.options.isEmpty() && it.marks in 1..2 }
                .forEach { tq ->
                    val norm = tq.questionText.trim()
                    if (seenTexts.add(norm)) {
                        pool.add(
                            RapidFireQuestion(
                                id = "tq_saq_${tq.id}",
                                subject = track.linkedSubject,
                                chapterLabel = tq.chapter,
                                questionText = tq.questionText,
                                explanation = tq.simpleMeaningBn.ifBlank { tq.modelAnswer },
                                isSaq = true,
                                marks = tq.marks,
                                modelAnswer = tq.modelAnswer,
                                keyTerms = tq.keyTerms
                            )
                        )
                    }
                }
        }

        return pool
    }

    // ==================== 4. Hands-Free Voice Tutor & Audio Revision ====================

    fun openAudioRevisionForChapter(
        subject: WbbseSubject,
        chapterName: String,
        chapterNotes: List<MasterDataEntity>
    ) {
        val tracks = buildAudioTracksForNotes(
            subject = subject,
            notes = chapterNotes,
            includeMcqQa = true
        )
        startAudioRevisionPlaylist(
            title = chapterName,
            subtitle = "${subject.bengaliName} • হ্যান্ডস-ফ্রি অডিও পডকাস্ট",
            tracks = tracks
        )
    }

    fun openAudioRevisionForSubject(
        subject: WbbseSubject,
        subjectNotes: List<MasterDataEntity>
    ) {
        // Prioritize VVI topics first for high-impact hands-free revision
        val sorted = subjectNotes.sortedBy { if (it.importanceLevel == "VVI") 0 else 1 }
        val tracks = buildAudioTracksForNotes(
            subject = subject,
            notes = sorted.take(18),
            includeMcqQa = true
        )
        startAudioRevisionPlaylist(
            title = "${subject.bengaliName} — সম্পূর্ণ অডিও রিভিশন",
            subtitle = "VVI সারাংশ, সূত্র ও প্রশ্নোত্তর পডকাস্ট",
            tracks = tracks
        )
    }

    fun openAudioRevisionForSmartLearning(
        subject: WbbseSubject?,
        chapterName: String?,
        messages: List<SmartLearningMessage>,
        masterNotes: List<MasterDataEntity>
    ) {
        val assistantTracks = messages
            .filter { it.role != "user" && it.content.isNotBlank() }
            .mapIndexed { idx, msg ->
                AudioRevisionTrack(
                    id = 80_000L + idx,
                    subjectNameBn = subject?.bengaliName ?: "স্মার্ট লার্নিং",
                    chapterName = chapterName ?: "AI টিউটর সেশন",
                    title = "টিউটর ব্যাখ্যা ${idx + 1}",
                    categoryLabel = "স্মার্ট লার্নিং ব্যাখ্যা",
                    spokenScript = msg.content,
                    displayPreview = msg.content.take(260)
                )
            }

        val fallbackNotes = if (subject != null) {
            masterNotes.filter {
                it.subjectId == subject.id &&
                    (chapterName.isNullOrBlank() || it.chapterName == chapterName)
            }.take(10)
        } else {
            masterNotes.filter { it.importanceLevel == "VVI" }.take(10)
        }

        val combined = assistantTracks + buildAudioTracksForNotes(
            subject = subject ?: WbbseSubject.PHYSICAL_SCIENCE,
            notes = fallbackNotes,
            includeMcqQa = assistantTracks.isEmpty()
        )

        startAudioRevisionPlaylist(
            title = chapterName ?: "${subject?.bengaliName ?: "WBBSE"} স্মার্ট অডিও টিউটর",
            subtitle = "চোখ বন্ধ করে শুনে রিভিশন দাও",
            tracks = combined
        )
    }

    private fun buildAudioTracksForNotes(
        subject: WbbseSubject,
        notes: List<MasterDataEntity>,
        includeMcqQa: Boolean
    ): List<AudioRevisionTrack> {
        val tracks = mutableListOf<AudioRevisionTrack>()
        var nextId = 70_000L

        notes.forEach { note ->
            val spoken = buildString {
                append("${note.chapterName}। টপিক: ${note.topicTitle}। ")
                append(note.content)
                if (note.keyFormulaOrFact.isNotBlank()) {
                    append(" গুরুত্বপূর্ণ সূত্র ও তথ্য: ${note.keyFormulaOrFact}। ")
                }
                if (note.examTip.isNotBlank()) {
                    append(" মাধ্যমিক পরীক্ষার টিপস: ${note.examTip}")
                }
            }
            tracks.add(
                AudioRevisionTrack(
                    id = nextId++,
                    subjectNameBn = subject.bengaliName,
                    chapterName = note.chapterName,
                    title = note.topicTitle,
                    categoryLabel = if (note.importanceLevel == "VVI") "VVI অধ্যায় সারাংশ ও সূত্র" else "অধ্যায় সারাংশ",
                    spokenScript = spoken,
                    displayPreview = "${note.content}\n\n📌 ${note.keyFormulaOrFact}"
                )
            )
        }

        if (includeMcqQa) {
            WbbseExamBank.getMcqs(subject).take(4).forEachIndexed { idx, mcq ->
                val ans = mcq.options.getOrElse(mcq.correctIndex) { "" }
                val spoken = "VVI প্রশ্ন ${idx + 1}: ${mcq.question}। সঠিক উত্তর হলো: $ans। ব্যাখ্যা: ${mcq.explanation}"
                tracks.add(
                    AudioRevisionTrack(
                        id = nextId++,
                        subjectNameBn = subject.bengaliName,
                        chapterName = "${subject.bengaliName} VVI প্রশ্নোত্তর",
                        title = "VVI প্রশ্নোত্তর #${idx + 1}",
                        categoryLabel = "VVI প্রশ্নোত্তর",
                        spokenScript = spoken,
                        displayPreview = "প্রশ্ন: ${mcq.question}\n\n✅ উত্তর: $ans\n💡 ${mcq.explanation}"
                    )
                )
            }
        }
        return tracks
    }

    private fun startAudioRevisionPlaylist(
        title: String,
        subtitle: String,
        tracks: List<AudioRevisionTrack>
    ) {
        if (tracks.isEmpty()) return
        autoAdvanceDelayJob?.cancel()
        ttsManager.stop()
        _audioRevisionState.value = AudioRevisionUiState(
            isOpen = true,
            playlistTitle = title,
            playlistSubtitle = subtitle,
            tracks = tracks,
            currentIndex = 0,
            isPlaying = false,
            autoAdvance = true,
            playbackSpeed = 1.0f
        )
        playCurrentAudioTrack()
    }

    fun toggleAudioPlayPause() {
        val state = _audioRevisionState.value
        if (state.isPlaying) {
            autoAdvanceDelayJob?.cancel()
            ttsManager.stop()
            _audioRevisionState.update { it.copy(isPlaying = false) }
        } else {
            playCurrentAudioTrack()
        }
    }

    fun nextAudioTrack() {
        val state = _audioRevisionState.value
        if (state.tracks.isEmpty()) return
        val next = (state.currentIndex + 1).coerceAtMost(state.tracks.lastIndex)
        _audioRevisionState.update { it.copy(currentIndex = next) }
        playCurrentAudioTrack()
    }

    fun previousAudioTrack() {
        val state = _audioRevisionState.value
        if (state.tracks.isEmpty()) return
        val prev = (state.currentIndex - 1).coerceAtLeast(0)
        _audioRevisionState.update { it.copy(currentIndex = prev) }
        playCurrentAudioTrack()
    }

    fun selectAudioTrack(index: Int) {
        val state = _audioRevisionState.value
        if (index !in state.tracks.indices) return
        _audioRevisionState.update { it.copy(currentIndex = index) }
        playCurrentAudioTrack()
    }

    fun setAudioPlaybackSpeed(speed: Float) {
        val safeSpeed = speed.coerceIn(0.75f, 1.5f)
        val wasPlaying = _audioRevisionState.value.isPlaying
        _audioRevisionState.update { it.copy(playbackSpeed = safeSpeed) }
        if (wasPlaying) {
            playCurrentAudioTrack()
        }
    }

    fun toggleAudioAutoAdvance() {
        _audioRevisionState.update { it.copy(autoAdvance = !it.autoAdvance) }
    }

    fun closeAudioRevision() {
        autoAdvanceDelayJob?.cancel()
        ttsManager.stop()
        _audioRevisionState.update { it.copy(isOpen = false, isPlaying = false) }
    }

    private fun playCurrentAudioTrack() {
        autoAdvanceDelayJob?.cancel()
        val state = _audioRevisionState.value
        val track = state.currentTrack ?: return

        val started = ttsManager.speakRevisionTrack(
            trackMessageId = track.id,
            rawText = track.spokenScript,
            settings = getCurrentVoiceSettings(),
            speedOverride = state.playbackSpeed,
            onComplete = {
                scope.launch {
                    val latest = _audioRevisionState.value
                    if (!latest.isOpen || !latest.isPlaying) return@launch
                    if (latest.autoAdvance && latest.currentIndex < latest.tracks.lastIndex) {
                        autoAdvanceDelayJob?.cancel()
                        autoAdvanceDelayJob = scope.launch {
                            delay(800L) // gentle breath pause between podcast tracks
                            val afterPause = _audioRevisionState.value
                            if (afterPause.isOpen && afterPause.isPlaying && afterPause.currentIndex < afterPause.tracks.lastIndex) {
                                _audioRevisionState.update { it.copy(currentIndex = it.currentIndex + 1) }
                                playCurrentAudioTrack()
                            }
                        }
                    } else {
                        _audioRevisionState.update { it.copy(isPlaying = false) }
                    }
                }
            }
        )
        _audioRevisionState.update { it.copy(isPlaying = started) }
    }

    fun stopAll() {
        stopRapidFireTimer()
        autoAdvanceDelayJob?.cancel()
    }

    private fun mapSubjectToTopperTrack(subject: WbbseSubject): TopperSubjectTrack =
        TopperSubjectTrack.fromSubject(subject)

    private fun formatDate(date: Date): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)

    private fun getYesterdayDateStamp(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return formatDate(cal.time)
    }
}
