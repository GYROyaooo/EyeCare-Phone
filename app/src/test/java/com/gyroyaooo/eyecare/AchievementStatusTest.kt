package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.ui.report.Achievement
import com.gyroyaooo.eyecare.ui.report.AchievementStatus
import org.junit.Assert.*
import org.junit.Test

class AchievementStatusTest {

    @Test
    fun unlockedAchievement_hasCorrectStatus() {
        val achievement = Achievement(
            icon = "achievement",
            title = "Screen Habit Tracker",
            description = "Tracked screen time for 7 days",
            unlockedAt = "2026-07-20",
            status = AchievementStatus.UNLOCKED,
            progress = "7 / 7 screen-time days"
        )
        assertEquals(AchievementStatus.UNLOCKED, achievement.status)
        assertEquals("2026-07-20", achievement.unlockedAt)
    }

    @Test
    fun inProgressAchievement_hasCorrectStatus() {
        val achievement = Achievement(
            icon = "chart",
            title = "Active Routine",
            description = "Recorded eye care activity for 7 days",
            unlockedAt = "",
            status = AchievementStatus.IN_PROGRESS,
            progress = "3 / 7 active days"
        )
        assertEquals(AchievementStatus.IN_PROGRESS, achievement.status)
        assertTrue(achievement.unlockedAt.isEmpty())
        assertTrue(achievement.progress.isNotBlank())
    }

    @Test
    fun lockedAchievement_hasCorrectStatus() {
        val achievement = Achievement(
            icon = "badge_super_star",
            title = "Consistent Break Routine",
            description = "Completed timer breaks on 10 days",
            unlockedAt = "",
            status = AchievementStatus.LOCKED,
            progress = "0 / 10 break days"
        )
        assertEquals(AchievementStatus.LOCKED, achievement.status)
    }

    @Test
    fun unlockedWithoutDate_hasEmptyUnlockedAt() {
        val achievement = Achievement(
            icon = "achievement",
            title = "Test",
            description = "Test",
            unlockedAt = "",
            status = AchievementStatus.UNLOCKED,
            progress = "7 / 7"
        )
        assertEquals(AchievementStatus.UNLOCKED, achievement.status)
        assertTrue(achievement.unlockedAt.isEmpty())
    }

    @Test
    fun inProgress_neverShowsUnlocked() {
        val achievement = Achievement(
            icon = "chart",
            title = "Active Routine",
            description = "Recorded eye care activity for 7 days",
            unlockedAt = "2026-07-20", // stale date should not matter
            status = AchievementStatus.IN_PROGRESS,
            progress = "4 / 7 active days"
        )
        // Even if unlockedAt has a value, status is what matters
        assertNotEquals(AchievementStatus.UNLOCKED, achievement.status)
        assertEquals(AchievementStatus.IN_PROGRESS, achievement.status)
    }

    @Test
    fun locked_neverShowsUnlocked() {
        val achievement = Achievement(
            icon = "badge_super_star",
            title = "Consistent Break Routine",
            description = "Completed timer breaks on 10 days",
            unlockedAt = "",
            status = AchievementStatus.LOCKED,
            progress = "0 / 10 break days"
        )
        assertNotEquals(AchievementStatus.UNLOCKED, achievement.status)
    }

    @Test
    fun footersForStatus() {
        // Verify expected footer strings per status
        val testCases = listOf(
            Triple(AchievementStatus.UNLOCKED, "2026-07-20", "Unlocked 2026-07-20"),
            Triple(AchievementStatus.UNLOCKED, "", "Unlocked"),
            Triple(AchievementStatus.IN_PROGRESS, "", "In progress"),
            Triple(AchievementStatus.LOCKED, "", "Locked")
        )
        for ((status, unlockedAt, expectedFooter) in testCases) {
            val footer = when (status) {
                AchievementStatus.UNLOCKED ->
                    if (unlockedAt.isNotBlank()) "Unlocked $unlockedAt" else "Unlocked"
                AchievementStatus.IN_PROGRESS -> "In progress"
                AchievementStatus.LOCKED -> "Locked"
            }
            assertEquals("Footer mismatch for status $status", expectedFooter, footer)
        }
    }

    @Test
    fun emptyAchievementList_isHandled() {
        val achievements = emptyList<Achievement>()
        assertTrue(achievements.isEmpty())
        val primary = achievements.firstOrNull { it.status == AchievementStatus.UNLOCKED }
            ?: achievements.maxByOrNull { parseProgress(it.progress) }
            ?: achievements.firstOrNull()
        assertNull(primary)
    }

    @Test
    fun primarySelection_prefersUnlocked() {
        val achievements = listOf(
            Achievement("chart", "Active Routine", "", "", AchievementStatus.IN_PROGRESS, "3 / 7 active days"),
            Achievement("achievement", "Screen Habit Tracker", "", "2026-07-20", AchievementStatus.UNLOCKED, "7 / 7"),
            Achievement("badge", "Break Routine", "", "", AchievementStatus.IN_PROGRESS, "5 / 10 break days")
        )
        val primary = achievements.firstOrNull { it.status == AchievementStatus.UNLOCKED }
            ?: achievements.maxByOrNull { parseProgress(it.progress) }
            ?: achievements.first()
        assertEquals("Screen Habit Tracker", primary.title)
        assertEquals(AchievementStatus.UNLOCKED, primary.status)
    }

    @Test
    fun primarySelection_fallsBackToHighestProgress() {
        val achievements = listOf(
            Achievement("chart", "Active Routine", "", "", AchievementStatus.IN_PROGRESS, "3 / 7 active days"),
            Achievement("badge", "Break Routine", "", "", AchievementStatus.IN_PROGRESS, "8 / 10 break days")
        )
        val primary = achievements.firstOrNull { it.status == AchievementStatus.UNLOCKED }
            ?: achievements.maxByOrNull { parseProgress(it.progress) }
            ?: achievements.first()
        // All are IN_PROGRESS, so highest progress: 8/10 > 3/7
        assertEquals("Break Routine", primary.title)
    }

    private fun parseProgress(progress: String): Float {
        val parts = progress.split("/")
        if (parts.size < 2) return 0f
        val current = parts[0].filter { it.isDigit() }.toFloatOrNull() ?: return 0f
        val total = parts[1].filter { it.isDigit() }.toFloatOrNull() ?: return 0f
        if (total <= 0f) return 0f
        return (current / total).coerceIn(0f, 1f)
    }
}
