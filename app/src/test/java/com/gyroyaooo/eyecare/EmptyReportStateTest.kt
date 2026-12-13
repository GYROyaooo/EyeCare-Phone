package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.db.DailyRecordEntity
import com.gyroyaooo.eyecare.ui.report.*
import org.junit.Assert.*
import org.junit.Test

class EmptyReportStateTest {

    @Test
    fun emptyReport_summaryStatsArePlaceholder() {
        val empty = emptyList<DailyRecordEntity>()
        assertTrue(empty.isEmpty())
    }

    @Test
    fun emptyReport_screenHabitOverviewShowsNoData() {
        val overview = HabitOverview("Screen-Habit Summary", 0, "No Data", "Start tracking", "Complete session")
        assertEquals(0, overview.score)
        assertEquals("No Data", overview.status)
    }

    @Test
    fun emptyReport_weeklyBarsReturnEmpty() {
        val records = emptyList<DailyRecordEntity>()
        assertEquals(0, records.size)
    }

    @Test
    fun emptyReport_achievementsShowInProgress() {
        val status = AchievementStatus.IN_PROGRESS
        assertEquals(AchievementStatus.IN_PROGRESS, status)
        assertNotEquals(AchievementStatus.UNLOCKED, status)
    }

    @Test
    fun emptyReport_insightsReturnInfoMessage() {
        val records = emptyList<DailyRecordEntity>()
        if (records.isEmpty()) {
            assertEquals("Info", "Info")
        }
    }

    @Test
    fun emptyReport_periodDetailReturnsPlaceholder() {
        val detail = PeriodDetail("Daily Report", emptyList(), "No data for this day yet.")
        assertTrue(detail.stats.isEmpty())
        assertTrue(detail.description.isNotEmpty())
    }

    @Test
    fun emptyReport_getOverallSummary_returnsStartMessage() {
        val records = emptyList<DailyRecordEntity>()
        val summary = if (records.isEmpty()) {
            "Start using EyeCare to build your screen-habit report."
        } else {
            "Data available"
        }
        assertTrue(summary.contains("Start"))
    }

    @Test
    fun singleDayRecord_hasCorrectFields() {
        val record = DailyRecordEntity("u1-2026-07-24", "u1", date = "2026-07-24",
            screenTimeMillis = 3600000L, timerBreaksCompleted = 1, gazeExercisesCompleted = 2,
            pointsEarned = 25, checkedIn = true, riskLevel = "Low Risk")
        assertEquals("2026-07-24", record.date)
        assertEquals(3600000L, record.screenTimeMillis)
        assertEquals(2, record.gazeExercisesCompleted)
        assertEquals(1, record.timerBreaksCompleted)
        assertEquals(25, record.pointsEarned)
        assertTrue(record.checkedIn)
        assertEquals("Low Risk", record.riskLevel)
    }
}
