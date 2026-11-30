package com.example.viewmodel

import android.content.Context
import android.content.SharedPreferences
import com.example.model.GamificationUiState
import com.example.model.StudyRank
import com.example.model.TestGamificationReward
import com.example.model.WbbseSubject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Zero-lag SharedPreferences-backed controller for "পড়াশোনার চ্যালেঞ্জ" gamification:
 * - Daily Study Streak Flame (auto-increments once per day when >= 5 questions solved or >= 1 study task completed)
 * - XP & Rank progression (শিক্ষানবিশ -> মাধ্যমিক যোদ্ধা -> বোর্ড টপার -> ব্রহ্মাস্ত্র মাস্টার)
 * - Board Readiness Meter % based on completed chapters/crowned bosses and completed tests
 * - Chapter Boss Challenge Golden Crown unlocks (score >= 80%)
 */
class GamificationController(appContext: Context) {

    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<GamificationUiState> = _state.asStateFlow()

    private fun loadInitialState(): GamificationUiState {
        val today = todayDateKey()
        val savedToday = prefs.getString(KEY_TODAY_DATE, "") ?: ""
        val isSameDay = savedToday == today

        val totalXp = prefs.getInt(KEY_TOTAL_XP, 0).coerceAtLeast(0)
        val rawStreak = prefs.getInt(KEY_STREAK_DAYS, 0).coerceAtLeast(0)
        val lastStreakDate = prefs.getString(KEY_LAST_STREAK_DATE, "") ?: ""
        val effectiveStreak = when {
            lastStreakDate == today -> rawStreak
            lastStreakDate == yesterdayDateKey() -> rawStreak
            else -> 0
        }

        val todaySolved = if (isSameDay) prefs.getInt(KEY_TODAY_SOLVED_QS, 0).coerceAtLeast(0) else 0
        val todayTasks = if (isSameDay) prefs.getInt(KEY_TODAY_TASKS_DONE, 0).coerceAtLeast(0) else 0
        val completedTests = prefs.getInt(KEY_COMPLETED_TESTS, 0).coerceAtLeast(0)
        val crowned = prefs.getStringSet(KEY_CROWNED_CHAPTERS, emptySet())?.toSet() ?: emptySet()

        return GamificationUiState(
            streakDays = effectiveStreak,
            totalXp = totalXp,
            rank = StudyRank.fromXp(totalXp),
            todaySolvedQuestions = todaySolved,
            todayCompletedTasks = todayTasks,
            completedTestsCount = completedTests,
            crownedChapterKeys = crowned,
            boardReadinessPercent = computeBoardReadiness(
                completedTests = completedTests,
                crownedChapters = crowned.size,
                totalXp = totalXp
            )
        )
    }

    /**
     * Records a completed Short Master test (Standard, 2-Min Quick Win, or Chapter Boss Challenge).
     * Awards +10 XP per correct answer (+20 XP per consecutive right answer during a 5+ 2x Combo)
     * plus +50 XP bonus when unlocking a Chapter Boss Golden Crown (>= 80%).
     */
    fun recordShortMasterTest(
        subject: WbbseSubject,
        chapterName: String?,
        isBossFight: Boolean,
        totalQuestions: Int,
        correctCount: Int,
        computedXpFromAnswers: Int,
        maxComboStreak: Int,
        accuracyPercent: Int
    ): TestGamificationReward {
        val current = ensureTodayBucket(_state.value)
        val hitTwoXCombo = maxComboStreak >= 5

        val crownKey = if (isBossFight && !chapterName.isNullOrBlank()) {
            GamificationUiState.chapterCrownKey(subject, chapterName)
        } else {
            null
        }
        val alreadyOwned = crownKey != null && current.crownedChapterKeys.contains(crownKey)
        val newlyUnlockedCrown = crownKey != null && accuracyPercent >= 80 && !alreadyOwned
        val bossBonusXp = if (newlyUnlockedCrown) BOSS_CROWN_BONUS_XP else 0

        val baseAnswerXp = computedXpFromAnswers.coerceAtLeast(correctCount * XP_PER_CORRECT)
        val earnedXp = (baseAnswerXp + bossBonusXp).coerceAtLeast(0)

        val updatedXp = current.totalXp + earnedXp
        val updatedSolvedToday = current.todaySolvedQuestions + totalQuestions.coerceAtLeast(0)
        val updatedCompletedTests = current.completedTestsCount + 1
        val updatedCrowns = if (newlyUnlockedCrown && crownKey != null) {
            current.crownedChapterKeys + crownKey
        } else {
            current.crownedChapterKeys
        }

        val updatedStreak = evaluateAndIncrementStreakIfQualified(
            currentStreak = current.streakDays,
            todaySolvedQuestions = updatedSolvedToday,
            todayCompletedTasks = current.todayCompletedTasks
        )

        val nextState = current.copy(
            streakDays = updatedStreak,
            totalXp = updatedXp,
            rank = StudyRank.fromXp(updatedXp),
            todaySolvedQuestions = updatedSolvedToday,
            completedTestsCount = updatedCompletedTests,
            crownedChapterKeys = updatedCrowns,
            boardReadinessPercent = computeBoardReadiness(
                completedTests = updatedCompletedTests,
                crownedChapters = updatedCrowns.size,
                totalXp = updatedXp
            )
        )
        _state.value = nextState
        persist(nextState)

        return TestGamificationReward(
            earnedXp = earnedXp,
            hitTwoXCombo = hitTwoXCombo,
            bossCrownUnlocked = newlyUnlockedCrown,
            bossCrownAlreadyOwned = alreadyOwned && accuracyPercent >= 80
        )
    }

    /**
     * Records a completed daily study task (increments daily streak automatically & awards +15 XP).
     */
    fun recordStudyTaskCompleted() {
        val current = ensureTodayBucket(_state.value)
        val updatedTasks = current.todayCompletedTasks + 1
        val updatedXp = current.totalXp + XP_PER_STUDY_TASK
        val updatedStreak = evaluateAndIncrementStreakIfQualified(
            currentStreak = current.streakDays,
            todaySolvedQuestions = current.todaySolvedQuestions,
            todayCompletedTasks = updatedTasks
        )

        val nextState = current.copy(
            streakDays = updatedStreak,
            totalXp = updatedXp,
            rank = StudyRank.fromXp(updatedXp),
            todayCompletedTasks = updatedTasks,
            boardReadinessPercent = computeBoardReadiness(
                completedTests = current.completedTestsCount,
                crownedChapters = current.crownedChapterKeys.size,
                totalXp = updatedXp
            )
        )
        _state.value = nextState
        persist(nextState)
    }

    /**
     * Records a general test or quiz solved outside Short Master (e.g., Topper Mock / Rapid Fire).
     */
    fun recordExternalQuizSolved(correctCount: Int, totalQuestions: Int) {
        if (totalQuestions <= 0) return
        val current = ensureTodayBucket(_state.value)
        val earnedXp = (correctCount.coerceAtLeast(0) * XP_PER_CORRECT)
        val updatedXp = current.totalXp + earnedXp
        val updatedSolvedToday = current.todaySolvedQuestions + totalQuestions
        val updatedTests = current.completedTestsCount + 1
        val updatedStreak = evaluateAndIncrementStreakIfQualified(
            currentStreak = current.streakDays,
            todaySolvedQuestions = updatedSolvedToday,
            todayCompletedTasks = current.todayCompletedTasks
        )

        val nextState = current.copy(
            streakDays = updatedStreak,
            totalXp = updatedXp,
            rank = StudyRank.fromXp(updatedXp),
            todaySolvedQuestions = updatedSolvedToday,
            completedTestsCount = updatedTests,
            boardReadinessPercent = computeBoardReadiness(
                completedTests = updatedTests,
                crownedChapters = current.crownedChapterKeys.size,
                totalXp = updatedXp
            )
        )
        _state.value = nextState
        persist(nextState)
    }

    private fun ensureTodayBucket(current: GamificationUiState): GamificationUiState {
        val today = todayDateKey()
        val savedToday = prefs.getString(KEY_TODAY_DATE, "") ?: ""
        return if (savedToday == today) {
            current
        } else {
            val lastStreakDate = prefs.getString(KEY_LAST_STREAK_DATE, "") ?: ""
            val preservedStreak = if (lastStreakDate == yesterdayDateKey()) current.streakDays else 0
            current.copy(
                streakDays = preservedStreak,
                todaySolvedQuestions = 0,
                todayCompletedTasks = 0
            )
        }
    }

    private fun evaluateAndIncrementStreakIfQualified(
        currentStreak: Int,
        todaySolvedQuestions: Int,
        todayCompletedTasks: Int
    ): Int {
        val today = todayDateKey()
        val lastStreakDate = prefs.getString(KEY_LAST_STREAK_DATE, "") ?: ""
        if (lastStreakDate == today) {
            return currentStreak.coerceAtLeast(1)
        }
        val qualifiedToday = todaySolvedQuestions >= STREAK_MIN_QUESTIONS || todayCompletedTasks >= 1
        if (!qualifiedToday) return currentStreak

        val nextStreak = if (lastStreakDate == yesterdayDateKey()) {
            currentStreak + 1
        } else {
            1
        }
        prefs.edit().putString(KEY_LAST_STREAK_DATE, today).apply()
        return nextStreak
    }

    private fun persist(state: GamificationUiState) {
        prefs.edit()
            .putInt(KEY_TOTAL_XP, state.totalXp)
            .putInt(KEY_STREAK_DAYS, state.streakDays)
            .putString(KEY_TODAY_DATE, todayDateKey())
            .putInt(KEY_TODAY_SOLVED_QS, state.todaySolvedQuestions)
            .putInt(KEY_TODAY_TASKS_DONE, state.todayCompletedTasks)
            .putInt(KEY_COMPLETED_TESTS, state.completedTestsCount)
            .putStringSet(KEY_CROWNED_CHAPTERS, state.crownedChapterKeys)
            .apply()
    }

    private fun computeBoardReadiness(
        completedTests: Int,
        crownedChapters: Int,
        totalXp: Int
    ): Int {
        // Weighted readiness out of 100%: chapters crowned (up to 45%), tests finished (up to 35%), XP momentum (up to 20%)
        val chapterScore = ((crownedChapters.coerceAtMost(30) / 30f) * 45f)
        val testScore = ((completedTests.coerceAtMost(25) / 25f) * 35f)
        val xpScore = ((totalXp.coerceAtMost(1500) / 1500f) * 20f)
        return (chapterScore + testScore + xpScore).toInt().coerceIn(0, 100)
    }

    private fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayDateKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    companion object {
        private const val PREFS_NAME = "eduai_gamification_prefs"
        private const val KEY_TOTAL_XP = "total_xp"
        private const val KEY_STREAK_DAYS = "streak_days"
        private const val KEY_LAST_STREAK_DATE = "last_streak_date"
        private const val KEY_TODAY_DATE = "today_date"
        private const val KEY_TODAY_SOLVED_QS = "today_solved_qs"
        private const val KEY_TODAY_TASKS_DONE = "today_tasks_done"
        private const val KEY_COMPLETED_TESTS = "completed_tests"
        private const val KEY_CROWNED_CHAPTERS = "crowned_chapters"

        const val XP_PER_CORRECT = 10
        const val XP_PER_COMBO_CORRECT = 20
        const val XP_PER_STUDY_TASK = 15
        const val BOSS_CROWN_BONUS_XP = 50
        const val STREAK_MIN_QUESTIONS = 5
    }
}
