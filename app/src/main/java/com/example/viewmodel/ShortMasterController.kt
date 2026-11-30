package com.example.viewmodel

import android.content.Context
import com.example.data.exam.ShortMasterLocalBank
import com.example.data.local.ExamAttemptEntity
import com.example.data.local.MasterDataEntity
import com.example.data.local.StudyRepository
import com.example.model.ShortMasterAnswerState
import com.example.model.ShortMasterChallengeKind
import com.example.model.ShortMasterQuestion
import com.example.model.ShortMasterQuestionKind
import com.example.model.ShortMasterResultItem
import com.example.model.ShortMasterResultSummary
import com.example.model.ShortMasterScopeMode
import com.example.model.ShortMasterStage
import com.example.model.ShortMasterTestMode
import com.example.model.ShortMasterUiState
import com.example.model.WbbseSubject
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
import kotlin.math.roundToInt

/**
 * Instant, self-contained controller for the "শর্ট মাস্টার (Short Master)" exam module.
 * - Wired directly to pure-Kotlin [ShortMasterLocalBank] (0 external JSON/asset I/O, never 0 questions).
 * - Supports dual modes per subject:
 *   1) Chapter-wise Practice (অধ্যায়ভিত্তিক পরীক্ষা — 10 / 20 / 30 Qs)
 *   2) Full Syllabus Test (সম্পূর্ণ সিলেবাস টেস্ট — 30 / 40 / 50 / 60 / 100 Qs)
 * - Silently feeds wrong question IDs into the existing SQLite 1/3/7-day Auto-Revision engine.
 */
@Suppress("UNUSED_PARAMETER")
class ShortMasterController(
    appContext: Context,
    private val scope: CoroutineScope,
    private val studyRepository: StudyRepository,
    private val getMasterNotes: () -> List<MasterDataEntity>,
    private val gamificationController: GamificationController? = null
) {
    private val _state = MutableStateFlow(
        ShortMasterUiState(
            subjectStats = ShortMasterLocalBank.getHubSubjectStats()
        )
    )
    val state: StateFlow<ShortMasterUiState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var quickWinSubjectCursor: Int = 0

    fun openHub() {
        stopTimer()
        _state.update {
            it.copy(
                isOpen = true,
                stage = ShortMasterStage.HUB,
                hubSessionNonce = it.hubSessionNonce + 1L,
                isLoadingBank = false,
                selectedSubject = null,
                availableChapters = emptyList(),
                selectedChapter = null,
                activeQuestions = emptyList(),
                currentIndex = 0,
                answers = emptyMap(),
                elapsedSeconds = 0,
                result = null,
                subjectStats = ShortMasterLocalBank.getHubSubjectStats(),
                errorMessage = null
            )
        }
    }

    fun close() {
        stopTimer()
        _state.update {
            it.copy(
                isOpen = false,
                stage = ShortMasterStage.HUB,
                selectedSubject = null,
                availableChapters = emptyList(),
                selectedChapter = null,
                activeQuestions = emptyList(),
                currentIndex = 0,
                answers = emptyMap(),
                elapsedSeconds = 0,
                result = null,
                errorMessage = null
            )
        }
    }

    fun selectSubjectForConfig(subject: WbbseSubject) {
        stopTimer()
        val chapters = ShortMasterLocalBank.getChaptersForSubject(subject, getMasterNotes())
        _state.update {
            it.copy(
                isOpen = true,
                stage = ShortMasterStage.CONFIG,
                selectedSubject = subject,
                availableChapters = chapters,
                selectedChapter = chapters.firstOrNull()?.chapterName,
                activeQuestions = emptyList(),
                currentIndex = 0,
                answers = emptyMap(),
                elapsedSeconds = 0,
                result = null,
                errorMessage = null,
                isLoadingBank = false
            )
        }
    }

    fun selectScopeMode(scopeMode: ShortMasterScopeMode) {
        _state.update { it.copy(scopeMode = scopeMode, errorMessage = null) }
    }

    fun selectChapter(chapterName: String) {
        _state.update { it.copy(selectedChapter = chapterName, errorMessage = null) }
    }

    fun backToHub() {
        stopTimer()
        _state.update {
            it.copy(
                stage = ShortMasterStage.HUB,
                hubSessionNonce = it.hubSessionNonce + 1L,
                selectedSubject = null,
                availableChapters = emptyList(),
                selectedChapter = null,
                activeQuestions = emptyList(),
                answers = emptyMap(),
                currentIndex = 0,
                elapsedSeconds = 0,
                result = null,
                errorMessage = null
            )
        }
    }

    fun backToConfig() {
        stopTimer()
        val currentSubject = _state.value.selectedSubject
        if (currentSubject == null) {
            backToHub()
            return
        }
        _state.update {
            it.copy(
                stage = ShortMasterStage.CONFIG,
                activeQuestions = emptyList(),
                answers = emptyMap(),
                currentIndex = 0,
                elapsedSeconds = 0,
                result = null,
                errorMessage = null
            )
        }
    }

    fun selectMode(mode: ShortMasterTestMode) {
        _state.update { it.copy(selectedMode = mode) }
    }

    fun selectQuestionCount(count: Int) {
        _state.update { st ->
            if (st.scopeMode == ShortMasterScopeMode.CHAPTER_WISE) {
                st.copy(chapterQuestionCount = count)
            } else {
                st.copy(selectedQuestionCount = count)
            }
        }
    }

    fun startTest() {
        val current = _state.value
        val subject = current.selectedSubject ?: return
        val isChapterWise = current.scopeMode == ShortMasterScopeMode.CHAPTER_WISE
        val notes = getMasterNotes()

        _state.update { it.copy(isLoadingBank = true, errorMessage = null) }
        scope.launch {
            val (chapters, chosenChapter, paper) = withContext(Dispatchers.Default) {
                val chList = current.availableChapters.ifEmpty {
                    ShortMasterLocalBank.getChaptersForSubject(subject, notes)
                }
                val targetCh = current.selectedChapter ?: chList.firstOrNull()?.chapterName
                val builtPaper = if (isChapterWise && !targetCh.isNullOrBlank()) {
                    ShortMasterLocalBank.buildChapterTestPaper(
                        subject = subject,
                        chapterName = targetCh,
                        mode = current.selectedMode,
                        requestedCount = current.chapterQuestionCount,
                        masterNotes = notes
                    )
                } else {
                    ShortMasterLocalBank.buildTestPaper(
                        subject = subject,
                        mode = current.selectedMode,
                        requestedCount = current.selectedQuestionCount,
                        masterNotes = notes
                    )
                }
                Triple(chList, targetCh, builtPaper)
            }

            _state.update {
                it.copy(
                    isLoadingBank = false,
                    errorMessage = null,
                    stage = ShortMasterStage.ACTIVE_TEST,
                    challengeKind = ShortMasterChallengeKind.STANDARD,
                    availableChapters = chapters,
                    selectedChapter = chosenChapter,
                    activeQuestions = paper,
                    liveConsecutiveCorrect = 0,
                    maxConsecutiveCorrect = 0,
                    liveEarnedXp = 0,
                    currentIndex = 0,
                    answers = emptyMap(),
                    elapsedSeconds = 0,
                    result = null
                )
            }
            startTimer()
        }
    }

    /**
     * Launches a fast 5-question "২ মিনিটের কুইক উইন (2-Min Quick Win)" rapid MCQ quiz for instant XP.
     */
    fun startQuickWinTest(preferredSubject: WbbseSubject? = null) {
        stopTimer()
        val chosenSubject = preferredSubject ?: run {
            val entries = WbbseSubject.entries
            val picked = entries[quickWinSubjectCursor % entries.size]
            quickWinSubjectCursor = (quickWinSubjectCursor + 1) % entries.size
            picked
        }
        val notes = getMasterNotes()

        _state.update { it.copy(isLoadingBank = true, errorMessage = null) }
        scope.launch {
            val paper = withContext(Dispatchers.Default) {
                ShortMasterLocalBank.buildTestPaper(
                    subject = chosenSubject,
                    mode = ShortMasterTestMode.MCQ,
                    requestedCount = 5,
                    masterNotes = notes
                )
            }
            _state.update {
                it.copy(
                    isOpen = true,
                    isLoadingBank = false,
                    errorMessage = null,
                    selectedSubject = chosenSubject,
                    scopeMode = ShortMasterScopeMode.FULL_SYLLABUS,
                    selectedMode = ShortMasterTestMode.MCQ,
                    challengeKind = ShortMasterChallengeKind.QUICK_WIN,
                    stage = ShortMasterStage.ACTIVE_TEST,
                    activeQuestions = paper,
                    liveConsecutiveCorrect = 0,
                    maxConsecutiveCorrect = 0,
                    liveEarnedXp = 0,
                    currentIndex = 0,
                    answers = emptyMap(),
                    elapsedSeconds = 0,
                    result = null
                )
            }
            startTimer()
        }
    }

    /**
     * Launches a 10-question "বস ফাইট (Chapter Boss Challenge)" for the selected chapter.
     * Scoring >= 80% unlocks the Golden Crown badge for that chapter!
     */
    fun startChapterBossFight(chapterName: String? = null) {
        val current = _state.value
        val subject = current.selectedSubject ?: return
        stopTimer()
        val notes = getMasterNotes()

        _state.update { it.copy(isLoadingBank = true, errorMessage = null) }
        scope.launch {
            val (chapters, targetChapter, paper) = withContext(Dispatchers.Default) {
                val chList = current.availableChapters.ifEmpty {
                    ShortMasterLocalBank.getChaptersForSubject(subject, notes)
                }
                val resolvedCh = chapterName?.takeIf { it.isNotBlank() }
                    ?: current.selectedChapter
                    ?: chList.firstOrNull()?.chapterName
                val builtPaper = if (!resolvedCh.isNullOrBlank()) {
                    ShortMasterLocalBank.buildChapterTestPaper(
                        subject = subject,
                        chapterName = resolvedCh,
                        mode = ShortMasterTestMode.MCQ,
                        requestedCount = 10,
                        masterNotes = notes
                    )
                } else {
                    ShortMasterLocalBank.buildTestPaper(
                        subject = subject,
                        mode = ShortMasterTestMode.MCQ,
                        requestedCount = 10,
                        masterNotes = notes
                    )
                }
                Triple(chList, resolvedCh, builtPaper)
            }

            _state.update {
                it.copy(
                    isLoadingBank = false,
                    errorMessage = null,
                    scopeMode = ShortMasterScopeMode.CHAPTER_WISE,
                    selectedMode = ShortMasterTestMode.MCQ,
                    challengeKind = ShortMasterChallengeKind.BOSS_FIGHT,
                    availableChapters = chapters,
                    selectedChapter = targetChapter,
                    stage = ShortMasterStage.ACTIVE_TEST,
                    activeQuestions = paper,
                    liveConsecutiveCorrect = 0,
                    maxConsecutiveCorrect = 0,
                    liveEarnedXp = 0,
                    currentIndex = 0,
                    answers = emptyMap(),
                    elapsedSeconds = 0,
                    result = null
                )
            }
            startTimer()
        }
    }

    fun selectMcqOption(questionId: String, optionIndex: Int) {
        _state.update { st ->
            val updated = st.answers.toMutableMap()
            val prev = updated[questionId] ?: ShortMasterAnswerState()
            updated[questionId] = prev.copy(selectedOptionIndex = optionIndex)
            val (streak, maxStreak, xp) = computeLiveComboAndXp(st.activeQuestions, updated)
            st.copy(
                answers = updated,
                liveConsecutiveCorrect = streak,
                maxConsecutiveCorrect = maxStreak,
                liveEarnedXp = xp
            )
        }
    }

    fun updateSaqTypedAnswer(questionId: String, text: String) {
        _state.update { st ->
            val updated = st.answers.toMutableMap()
            val prev = updated[questionId] ?: ShortMasterAnswerState()
            updated[questionId] = prev.copy(
                saqTypedAnswer = text,
                saqChecked = false
            )
            st.copy(answers = updated)
        }
    }

    fun checkSaqAnswer(questionId: String) {
        val st = _state.value
        val question = st.activeQuestions.firstOrNull { it.id == questionId } ?: return
        val prev = st.answers[questionId] ?: ShortMasterAnswerState()
        val matched = ShortMasterLocalBank.evaluateSaqKeywordMatch(prev.saqTypedAnswer, question)
        _state.update { cur ->
            val updated = cur.answers.toMutableMap()
            updated[questionId] = prev.copy(
                saqChecked = true,
                saqKeywordMatched = matched,
                saqMarkedCorrect = matched
            )
            val (streak, maxStreak, xp) = computeLiveComboAndXp(cur.activeQuestions, updated)
            cur.copy(
                answers = updated,
                liveConsecutiveCorrect = streak,
                maxConsecutiveCorrect = maxStreak,
                liveEarnedXp = xp
            )
        }
    }

    fun setSaqSelfCheck(questionId: String, isCorrect: Boolean) {
        _state.update { st ->
            val updated = st.answers.toMutableMap()
            val prev = updated[questionId] ?: ShortMasterAnswerState()
            updated[questionId] = prev.copy(
                saqChecked = true,
                saqMarkedCorrect = isCorrect
            )
            val (streak, maxStreak, xp) = computeLiveComboAndXp(st.activeQuestions, updated)
            st.copy(
                answers = updated,
                liveConsecutiveCorrect = streak,
                maxConsecutiveCorrect = maxStreak,
                liveEarnedXp = xp
            )
        }
    }

    private fun computeLiveComboAndXp(
        questions: List<ShortMasterQuestion>,
        answers: Map<String, ShortMasterAnswerState>
    ): Triple<Int, Int, Int> {
        var currentStreak = 0
        var maxStreak = 0
        var totalXp = 0
        for (q in questions) {
            val ans = answers[q.id] ?: continue
            val isCorrect: Boolean? = when (q.kind) {
                ShortMasterQuestionKind.MCQ -> ans.selectedOptionIndex?.let { it == q.correctOptionIndex }
                ShortMasterQuestionKind.SAQ -> ans.saqMarkedCorrect
            }
            if (isCorrect == null) continue
            if (isCorrect) {
                currentStreak++
                if (currentStreak > maxStreak) maxStreak = currentStreak
                totalXp += if (currentStreak >= 5) {
                    GamificationController.XP_PER_COMBO_CORRECT
                } else {
                    GamificationController.XP_PER_CORRECT
                }
            } else {
                currentStreak = 0
            }
        }
        return Triple(currentStreak, maxStreak, totalXp)
    }

    fun goToNextQuestion() {
        _state.update { st ->
            if (st.currentIndex < st.activeQuestions.lastIndex) {
                st.copy(currentIndex = st.currentIndex + 1)
            } else {
                st
            }
        }
    }

    fun goToPreviousQuestion() {
        _state.update { st ->
            if (st.currentIndex > 0) {
                st.copy(currentIndex = st.currentIndex - 1)
            } else {
                st
            }
        }
    }

    fun jumpToQuestion(index: Int) {
        _state.update { st ->
            st.copy(currentIndex = index.coerceIn(0, (st.activeQuestions.size - 1).coerceAtLeast(0)))
        }
    }

    fun submitTest() {
        stopTimer()
        val st = _state.value
        val questions = st.activeQuestions
        if (questions.isEmpty()) return

        var correctCount = 0
        var wrongCount = 0
        var skippedCount = 0
        val allItems = mutableListOf<ShortMasterResultItem>()
        val wrongItems = mutableListOf<ShortMasterResultItem>()

        questions.forEachIndexed { idx, q ->
            val ans = st.answers[q.id]
            when (q.kind) {
                ShortMasterQuestionKind.MCQ -> {
                    val chosenIdx = ans?.selectedOptionIndex
                    val correctText = q.options.getOrElse(q.correctOptionIndex) { q.idealAnswer }
                    if (chosenIdx == null) {
                        skippedCount++
                        wrongCount++
                        val item = ShortMasterResultItem(
                            indexNumber = idx + 1,
                            question = q,
                            userAnswerDisplay = "উত্তর দেওয়া হয়নি (Skipped)",
                            correctAnswerDisplay = correctText,
                            isCorrect = false,
                            wasSkipped = true
                        )
                        allItems.add(item)
                        wrongItems.add(item)
                    } else {
                        val chosenText = q.options.getOrElse(chosenIdx) { "" }
                        val isRight = chosenIdx == q.correctOptionIndex
                        if (isRight) correctCount++ else wrongCount++
                        val item = ShortMasterResultItem(
                            indexNumber = idx + 1,
                            question = q,
                            userAnswerDisplay = chosenText,
                            correctAnswerDisplay = correctText,
                            isCorrect = isRight,
                            wasSkipped = false
                        )
                        allItems.add(item)
                        if (!isRight) wrongItems.add(item)
                    }
                }

                ShortMasterQuestionKind.SAQ -> {
                    val typed = ans?.saqTypedAnswer?.trim().orEmpty()
                    val isRight = when {
                        ans?.saqMarkedCorrect != null -> ans.saqMarkedCorrect
                        typed.isNotBlank() -> ShortMasterLocalBank.evaluateSaqKeywordMatch(typed, q)
                        else -> false
                    }
                    val wasSkipped = typed.isBlank() && ans?.saqMarkedCorrect == null
                    if (wasSkipped) skippedCount++
                    if (isRight) correctCount++ else wrongCount++

                    val userDisplay = when {
                        typed.isNotBlank() -> typed
                        ans?.saqMarkedCorrect == true -> "সেল্ফ-চেক: সঠিক"
                        ans?.saqMarkedCorrect == false -> "সেল্ফ-চেক: ভুল"
                        else -> "উত্তর দেওয়া হয়নি (Skipped)"
                    }
                    val item = ShortMasterResultItem(
                        indexNumber = idx + 1,
                        question = q,
                        userAnswerDisplay = userDisplay,
                        correctAnswerDisplay = q.idealAnswer,
                        isCorrect = isRight,
                        wasSkipped = wasSkipped
                    )
                    allItems.add(item)
                    if (!isRight) wrongItems.add(item)
                }
            }
        }

        val total = questions.size
        val resolvedSubject = st.selectedSubject ?: questions.first().subject
        val accuracy = if (total > 0) ((correctCount.toFloat() / total) * 100f).roundToInt().coerceIn(0, 100) else 0
        val autoRevisionCap = wrongItems.take(25)
        val activeChapterLabel = if (st.scopeMode == ShortMasterScopeMode.CHAPTER_WISE) st.selectedChapter else null

        var finalComboStreak = 0
        var finalMaxCombo = 0
        var finalAnswerXp = 0
        allItems.forEach { item ->
            if (item.isCorrect) {
                finalComboStreak++
                if (finalComboStreak > finalMaxCombo) finalMaxCombo = finalComboStreak
                finalAnswerXp += if (finalComboStreak >= 5) {
                    GamificationController.XP_PER_COMBO_CORRECT
                } else {
                    GamificationController.XP_PER_CORRECT
                }
            } else {
                finalComboStreak = 0
            }
        }

        val reward = gamificationController?.recordShortMasterTest(
            subject = resolvedSubject,
            chapterName = activeChapterLabel,
            isBossFight = st.challengeKind == ShortMasterChallengeKind.BOSS_FIGHT,
            totalQuestions = total,
            correctCount = correctCount,
            computedXpFromAnswers = finalAnswerXp,
            maxComboStreak = finalMaxCombo,
            accuracyPercent = accuracy
        )

        val summary = ShortMasterResultSummary(
            subject = resolvedSubject,
            scopeMode = st.scopeMode,
            chapterName = activeChapterLabel,
            testMode = st.selectedMode,
            challengeKind = st.challengeKind,
            totalQuestions = total,
            correctCount = correctCount,
            wrongCount = wrongCount,
            skippedCount = skippedCount,
            accuracyPercent = accuracy,
            elapsedSeconds = st.elapsedSeconds,
            autoRevisionQueuedCount = autoRevisionCap.size,
            earnedXp = reward?.earnedXp ?: finalAnswerXp,
            maxComboStreak = finalMaxCombo,
            hitTwoXCombo = reward?.hitTwoXCombo ?: (finalMaxCombo >= 5),
            bossCrownUnlocked = reward?.bossCrownUnlocked ?: false,
            bossCrownAlreadyOwned = reward?.bossCrownAlreadyOwned ?: false,
            allItems = allItems,
            wrongItems = wrongItems
        )

        _state.update {
            it.copy(
                stage = ShortMasterStage.RESULT,
                result = summary
            )
        }

        // Persist exam score & silently feed wrong question IDs into existing SQLite 1/3/7-day Auto-Revision engine
        scope.launch {
            val todayStamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val summaryTitle = if (!activeChapterLabel.isNullOrBlank()) {
                "শর্ট মাস্টার অধ্যায়: ${activeChapterLabel.take(36)} (${st.selectedMode.shortLabelBn})"
            } else {
                "শর্ট মাস্টার (${st.selectedMode.shortLabelBn}) • $total প্রশ্ন"
            }
            runCatching {
                studyRepository.saveExamAttempt(
                    ExamAttemptEntity(
                        subjectId = resolvedSubject.id,
                        examType = if (activeChapterLabel != null) {
                            "SHORT_MASTER_CH_${st.selectedMode.id.uppercase(Locale.US)}"
                        } else {
                            "SHORT_MASTER_${st.selectedMode.id.uppercase(Locale.US)}"
                        },
                        questionSummary = summaryTitle,
                        scoreObtained = correctCount.toFloat(),
                        maxMarks = total.toFloat(),
                        accuracyPercent = accuracy,
                        feedbackSummary = "ঠিক: $correctCount • ভুল: $wrongCount • সময়: ${formatDuration(st.elapsedSeconds)}"
                    )
                )
            }
            autoRevisionCap.forEach { wrongItem ->
                val q = wrongItem.question
                runCatching {
                    studyRepository.recordWrongAnswerSilently(
                        subjectId = q.subject.id,
                        chapterName = activeChapterLabel ?: q.chapter.ifBlank { "শর্ট মাস্টার" },
                        topicTitle = "[${q.id}] ${q.questionText.replace('\n', ' ').take(68)}",
                        keySummary = "সঠিক উত্তর: ${wrongItem.correctAnswerDisplay} • ${q.explanation}".take(160),
                        sourceType = "QUIZ_WRONG",
                        todayDateStamp = todayStamp
                    )
                }
            }
        }
    }

    private fun startTimer() {
        stopTimer()
        timerJob = scope.launch {
            while (true) {
                delay(1_000L)
                _state.update { st ->
                    if (st.stage == ShortMasterStage.ACTIVE_TEST && st.isOpen) {
                        st.copy(elapsedSeconds = st.elapsedSeconds + 1)
                    } else {
                        st
                    }
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    companion object {
        fun formatDuration(seconds: Int): String {
            val mins = seconds / 60
            val secs = seconds % 60
            return String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }
}
