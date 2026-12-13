package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.db.DailyRecordEntity
import org.junit.Assert.*
import org.junit.Test

class ReportAggregationTest {

    private fun sampleRecords(): List<DailyRecordEntity> = listOf(
        DailyRecordEntity("u1-2026-07-20", "u1", "2026-07-20", 7200000, timerBreaksCompleted = 2, gazeExercisesCompleted = 3, pointsEarned = 65, checkedIn = true, riskLevel = "Low Risk"),
        DailyRecordEntity("u1-2026-07-21", "u1", "2026-07-21", 10800000, timerBreaksCompleted = 1, gazeExercisesCompleted = 1, pointsEarned = 35, checkedIn = true, riskLevel = "Medium Risk"),
        DailyRecordEntity("u1-2026-07-22", "u1", "2026-07-22", 14400000, timerBreaksCompleted = 0, gazeExercisesCompleted = 0, pointsEarned = 5, checkedIn = true, riskLevel = "High Risk"),
        DailyRecordEntity("u1-2026-07-23", "u1", "2026-07-23", 5400000, timerBreaksCompleted = 3, gazeExercisesCompleted = 4, pointsEarned = 80, checkedIn = true, riskLevel = "Low Risk")
    )

    @Test
    fun aggregate_totalScreenTime() {
        val total = sampleRecords().sumOf { it.screenTimeMillis }
        assertEquals(7200000 + 10800000 + 14400000 + 5400000, total)
    }

    @Test
    fun aggregate_totalTimerBreaks() {
        val total = sampleRecords().sumOf { it.timerBreaksCompleted }
        assertEquals(2 + 1 + 0 + 3, total)
    }

    @Test
    fun aggregate_totalGazeExercises() {
        val total = sampleRecords().sumOf { it.gazeExercisesCompleted }
        assertEquals(3 + 1 + 0 + 4, total)
    }

    @Test
    fun aggregate_daysCount() {
        assertEquals(4, sampleRecords().size)
    }

    @Test
    fun aggregate_emptyHistory_returnsZero() {
        val empty = emptyList<DailyRecordEntity>()
        assertEquals(0, empty.sumOf { it.screenTimeMillis })
        assertEquals(0, empty.size)
    }

    @Test
    fun aggregate_averageScreenTime() {
        val records = sampleRecords()
        val avg = records.map { it.screenTimeMillis }.average()
        val expected = (7200000.0 + 10800000.0 + 14400000.0 + 5400000.0) / 4.0
        assertEquals(expected, avg, 0.01)
    }

    @Test
    fun aggregate_pointsSum() {
        val totalPoints = sampleRecords().sumOf { it.pointsEarned }
        assertEquals(185, totalPoints)
    }

    @Test
    fun aggregate_riskLevelDistribution() {
        val records = sampleRecords()
        val lowCount = records.count { it.riskLevel.contains("Low") }
        val mediumCount = records.count { it.riskLevel.contains("Medium") }
        val highCount = records.count { it.riskLevel.contains("High") }
        assertEquals(2, lowCount)
        assertEquals(1, mediumCount)
        assertEquals(1, highCount)
    }

    @Test
    fun singleDayRecord_aggregatesCorrectly() {
        val single = listOf(DailyRecordEntity("u1-2026-07-24", "u1", date = "2026-07-24", screenTimeMillis = 3600000, timerBreaksCompleted = 1, gazeExercisesCompleted = 2, pointsEarned = 25))
        assertEquals(3600000, single.sumOf { it.screenTimeMillis })
        assertEquals(25, single.sumOf { it.pointsEarned })
        assertEquals(1, single.size)
    }
}
