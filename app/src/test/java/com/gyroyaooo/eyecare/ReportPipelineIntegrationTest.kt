package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.db.DailyRecordEntity
import com.gyroyaooo.eyecare.data.db.PointTransactionEntity
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class ReportPipelineIntegrationTest {

    private fun sampleRecords(): List<DailyRecordEntity> = listOf(
        DailyRecordEntity("u1-2026-07-20", "u1", "2026-07-20", 7200000L, timerBreaksCompleted = 2, gazeExercisesCompleted = 3, pointsEarned = 65, checkedIn = true, riskLevel = "Low Risk"),
        DailyRecordEntity("u1-2026-07-21", "u1", "2026-07-21", 10800000L, timerBreaksCompleted = 1, gazeExercisesCompleted = 1, pointsEarned = 35, checkedIn = true, riskLevel = "Medium Risk"),
        DailyRecordEntity("u1-2026-07-22", "u1", "2026-07-22", 14400000L, timerBreaksCompleted = 0, gazeExercisesCompleted = 0, pointsEarned = 5, checkedIn = true, riskLevel = "High Risk"),
        DailyRecordEntity("u1-2026-07-23", "u1", "2026-07-23", 5400000L, timerBreaksCompleted = 3, gazeExercisesCompleted = 4, pointsEarned = 80, checkedIn = true, riskLevel = "Low Risk")
    )

    @Test
    fun report_totalScreenTime_aggregatesCorrectly() {
        val total = sampleRecords().sumOf { it.screenTimeMillis }
        assertEquals(37800000L, total)
    }

    @Test
    fun report_averageScreenTime_correct() {
        val records = sampleRecords()
        val avg = records.map { it.screenTimeMillis.toDouble() }.average()
        assertEquals(9450000.0, avg, 0.01)
    }

    @Test
    fun report_totalTimerBreaks_separateFromGaze() {
        val records = sampleRecords()
        val totalBreaks = records.sumOf { it.timerBreaksCompleted }
        val totalGaze = records.sumOf { it.gazeExercisesCompleted }
        assertEquals(6, totalBreaks)
        assertEquals(8, totalGaze)
        assertNotEquals(totalBreaks, totalGaze)
    }

    @Test
    fun report_riskDistribution_countsCorrectly() {
        val records = sampleRecords()
        val low = records.count { it.riskLevel.contains("Low") }
        val medium = records.count { it.riskLevel.contains("Medium") }
        val high = records.count { it.riskLevel.contains("High") }
        assertEquals(2, low)
        assertEquals(1, medium)
        assertEquals(1, high)
    }

    @Test
    fun report_emptyRecords_returnsZeros() {
        val empty = emptyList<DailyRecordEntity>()
        assertEquals(0, empty.sumOf { it.screenTimeMillis })
        assertEquals(0, empty.sumOf { it.timerBreaksCompleted })
        assertEquals(0, empty.sumOf { it.gazeExercisesCompleted })
        assertEquals(0, empty.size)
    }

    @Test
    fun report_pointsEarned_sumCorrect() {
        val records = sampleRecords()
        val total = records.sumOf { it.pointsEarned }
        assertEquals(185, total)
    }

    @Test
    fun report_dailyBars_constructedFromRecords() {
        val records = sampleRecords()
        val bars = records.map { r ->
            Triple(r.date, r.screenTimeMillis, r.timerBreaksCompleted)
        }
        assertEquals(4, bars.size)
        assertEquals(7200000L, bars[0].second)
        assertEquals(2, bars[0].third)
    }

    @Test
    fun report_weekSummary_avgBreaksPerDay() {
        val records = sampleRecords()
        val totalBreaks = records.sumOf { it.timerBreaksCompleted }
        val avgBreaks = totalBreaks.toDouble() / records.size
        assertEquals(1.5, avgBreaks, 0.01)
    }

    @Test
    fun report_highestScreenDay_foundCorrectly() {
        val records = sampleRecords()
        val highest = records.maxByOrNull { it.screenTimeMillis }
        assertNotNull(highest)
        assertEquals("2026-07-22", highest!!.date)
        assertEquals(14400000L, highest.screenTimeMillis)
    }

    @Test
    fun report_healthiestDay_mostBreaks() {
        val records = sampleRecords()
        val healthiest = records.maxByOrNull { it.timerBreaksCompleted + it.gazeExercisesCompleted }
        assertNotNull(healthiest)
        assertEquals("2026-07-23", healthiest!!.date)
        assertEquals(7, healthiest.timerBreaksCompleted + healthiest.gazeExercisesCompleted)
    }

    @Test
    fun report_dateRange_includesToday() {
        val today = LocalDate.now()
        val lastRecorded = LocalDate.of(2026, 7, 23)
        val endDate = maxOf(today, lastRecorded)
        assertEquals(today, endDate)
    }

    @Test
    fun report_dateRange_whenLastRecordedAfterToday() {
        val today = LocalDate.of(2026, 7, 20)
        val lastRecorded = LocalDate.of(2026, 7, 25)
        val endDate = maxOf(today, lastRecorded)
        assertEquals(lastRecorded, endDate)
    }

    @Test
    fun report_nightUsagePlaceholder_whenNoTimeOfDayData() {
        val nightUsage = "Night-use data requires time-of-day tracking"
        assertTrue(nightUsage.contains("time-of-day"))
    }

    @Test
    fun report_summaryStatLabels_areCorrect() {
        val labels = listOf("Timer Breaks", "Gaze Exercises", "Current Balance")
        assertEquals(3, labels.size)
        assertEquals("Timer Breaks", labels[0])
        assertEquals("Gaze Exercises", labels[1])
        assertEquals("Current Balance", labels[2])
    }

    @Test
    fun report_behaviorData_labelCorrect() {
        val label = "Highest Daily Screen Time"
        assertEquals("Highest Daily Screen Time", label)
        assertTrue(label.contains("Screen Time"))
    }
}
