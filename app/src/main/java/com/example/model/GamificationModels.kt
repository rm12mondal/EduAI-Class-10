package com.example.model

import androidx.compose.runtime.Immutable

/**
 * Lightweight WBBSE student rank progression tiers based on total earned XP.
 */
enum class StudyRank(
    val titleBn: String,
    val minXp: Int
) {
    SHIKSHANABISH("শিক্ষানবিশ", 0),
    MADHYAMIK_JODDHA("মাধ্যমিক যোদ্ধা", 250),
    BOARD_TOPPER("বোর্ড টপার", 750),
    BRAHMASTRA_MASTER("ব্রহ্মাস্ত্র মাস্টার", 1500);

    companion object {
        fun fromXp(xp: Int): StudyRank = when {
            xp >= BRAHMASTRA_MASTER.minXp -> BRAHMASTRA_MASTER
            xp >= BOARD_TOPPER.minXp -> BOARD_TOPPER
            xp >= MADHYAMIK_JODDHA.minXp -> MADHYAMIK_JODDHA
            else -> SHIKSHANABISH
        }
    }
}

/**
 * Immutable UI snapshot for the lightweight "পড়াশোনার চ্যালেঞ্জ" gamification system.
 * Persisted locally in SharedPreferences for zero-lag 60 FPS startup and updates.
 */
@Immutable
data class GamificationUiState(
    val streakDays: Int = 0,
    val totalXp: Int = 0,
    val rank: StudyRank = StudyRank.SHIKSHANABISH,
    val todaySolvedQuestions: Int = 0,
    val todayCompletedTasks: Int = 0,
    val completedTestsCount: Int = 0,
    val crownedChapterKeys: Set<String> = emptySet(),
    val boardReadinessPercent: Int = 0
) {
    fun hasGoldenCrown(subject: WbbseSubject, chapterName: String): Boolean =
        crownedChapterKeys.contains(chapterCrownKey(subject, chapterName))

    fun crownedCountForSubject(subject: WbbseSubject): Int {
        val prefix = "${subject.id}::"
        return crownedChapterKeys.count { it.startsWith(prefix) }
    }

    companion object {
        fun chapterCrownKey(subject: WbbseSubject, chapterName: String): String =
            "${subject.id}::${chapterName.trim()}"
    }
}

/**
 * Result summary returned when a quiz/test finishes so the Result screen
 * can display earned XP, combo status, and Golden Crown unlock cleanly.
 */
@Immutable
data class TestGamificationReward(
    val earnedXp: Int,
    val hitTwoXCombo: Boolean,
    val bossCrownUnlocked: Boolean,
    val bossCrownAlreadyOwned: Boolean
)
