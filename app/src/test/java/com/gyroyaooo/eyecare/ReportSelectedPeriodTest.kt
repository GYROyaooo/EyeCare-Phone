package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.db.DailyRecordEntity
import org.junit.Assert.*
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.WeekFields

/**
 * Tests that ISO week-based year and week calculation produce correct results
 * for boundary dates (New Year crossover).
 */
class ReportSelectedPeriodTest {

    private val isoWeekFields = WeekFields.ISO

    private fun formatIsoWeek(date: LocalDate): String {
        val weekYear = date.get(isoWeekFields.weekBasedYear())
        val weekNum = date.get(isoWeekFields.weekOfWeekBasedYear())
        return "${weekYear}-W%02d".format(weekNum)
    }

    @Test
    fun `ISO week - December 29 2025 belongs to week 1 of 2026`() {
        val date = LocalDate.of(2025, 12, 29)
        val week = formatIsoWeek(date)
        assertEquals("2026-W01", week)
    }

    @Test
    fun `ISO week - December 31 2025 belongs to week 1 of 2026`() {
        val date = LocalDate.of(2025, 12, 31)
        val week = formatIsoWeek(date)
        assertEquals("2026-W01", week)
    }

    @Test
    fun `ISO week - January 1 2026 belongs to week 1 of 2026`() {
        val date = LocalDate.of(2026, 1, 1)
        val week = formatIsoWeek(date)
        assertEquals("2026-W01", week)
    }

    @Test
    fun `ISO week - January 4 2026 belongs to week 1 of 2026`() {
        val date = LocalDate.of(2026, 1, 4)
        val week = formatIsoWeek(date)
        assertEquals("2026-W01", week)
    }

    @Test
    fun `ISO week - January 5 2026 belongs to week 2 of 2026`() {
        val date = LocalDate.of(2026, 1, 5) // Monday of week 2
        val week = formatIsoWeek(date)
        assertEquals("2026-W02", week)
    }

    @Test
    fun `ISO week 53 in leap year`() {
        // 2020 was a leap year, Dec 28-31 2020 is week 53 of 2020
        val date = LocalDate.of(2020, 12, 28)
        val week = formatIsoWeek(date)
        assertEquals("2020-W53", week)
    }

    @Test
    fun `ISO week 52 boundary`() {
        val date = LocalDate.of(2026, 12, 21) // Monday of last full week
        val wk = isoWeekFields.weekOfWeekBasedYear().getFrom(date)
        assertTrue(wk in 51..53)
    }

    @Test
    fun `week navigation is chronological`() {
        val start = LocalDate.of(2025, 12, 22) // Week 52 of 2025
        val weeks = (0..3).map { start.plusWeeks(it.toLong()) }.map { formatIsoWeek(it) }
        assertEquals(listOf("2025-W52", "2026-W01", "2026-W02", "2026-W03"), weeks)
    }

    @Test
    fun `records filtered to selected week`() {
        val records = listOf(
            DailyRecordEntity("1", "u1", "2025-12-29", 3600000, riskLevel = "Low Habit Concern"),
            DailyRecordEntity("2", "u1", "2025-12-30", 3600000, riskLevel = "Low Habit Concern"),
            DailyRecordEntity("3", "u1", "2025-12-31", 3600000, riskLevel = "Moderate Habit Concern"),
            DailyRecordEntity("4", "u1", "2026-01-01", 3600000, riskLevel = "Low Habit Concern"),
            DailyRecordEntity("5", "u1", "2026-01-05", 3600000, riskLevel = "High Habit Concern"),
        )
        // Week 1 of 2026 (2025-12-29 through 2026-01-04)
        val weekStart = LocalDate.of(2026, 1, 1)
            .with(isoWeekFields.weekBasedYear(), 2026)
            .with(isoWeekFields.weekOfWeekBasedYear(), 1)
            .with(DayOfWeek.MONDAY)
        val weekEnd = weekStart.plusDays(6)

        val weekRecords = records.filter { it.date in weekStart.toString()..weekEnd.toString() }
        assertEquals(4, weekRecords.size) // Dec 29-31 + Jan 1, but not Jan 5
    }

    @Test
    fun `risk distribution excludes blank risk levels`() {
        val records = listOf(
            DailyRecordEntity("1", "u1", "2026-07-20", 3600000, riskLevel = "Low Habit Concern"),
            DailyRecordEntity("2", "u1", "2026-07-21", 3600000, riskLevel = ""),
            DailyRecordEntity("3", "u1", "2026-07-22", 3600000, riskLevel = "Moderate Habit Concern"),
            DailyRecordEntity("4", "u1", "2026-07-23", 3600000, riskLevel = "High Habit Concern"),
        )
        val validRecords = records.filter { it.riskLevel.isNotBlank() }
        assertEquals(3, validRecords.size)

        // Use "Low" and "High" for classification; everything else is Moderate
        val lowCount = validRecords.count { it.riskLevel.contains("Low") }
        val highCount = validRecords.count { it.riskLevel.contains("High") }
        val medCount = validRecords.size - lowCount - highCount

        val lowPct = lowCount.toFloat() / validRecords.size * 100
        val medPct = medCount.toFloat() / validRecords.size * 100
        val highPct = highCount.toFloat() / validRecords.size * 100
        val total = lowPct + medPct + highPct

        assertEquals(100f, total, 0.01f)
    }

    @Test
    fun `empty risk data returns zeros`() {
        val records = listOf(
            DailyRecordEntity("1", "u1", "2026-07-20", 3600000, riskLevel = ""),
            DailyRecordEntity("2", "u1", "2026-07-21", 3600000, riskLevel = ""),
        )
        val validRecords = records.filter { it.riskLevel.isNotBlank() }
        assertTrue(validRecords.isEmpty())
    }

    @Test
    fun `records for selected month filter correctly`() {
        val records = listOf(
            DailyRecordEntity("1", "u1", "2026-06-30", 3600000),
            DailyRecordEntity("2", "u1", "2026-07-01", 3600000),
            DailyRecordEntity("3", "u1", "2026-07-15", 3600000),
            DailyRecordEntity("4", "u1", "2026-07-31", 3600000),
            DailyRecordEntity("5", "u1", "2026-08-01", 3600000),
        )
        val monthRecords = records.filter { it.date.startsWith("2026-07") }
        assertEquals(3, monthRecords.size)
    }

    @Test
    fun `records for selected year filter correctly`() {
        val records = listOf(
            DailyRecordEntity("1", "u1", "2025-12-31", 3600000),
            DailyRecordEntity("2", "u1", "2026-01-01", 3600000),
            DailyRecordEntity("3", "u1", "2026-06-15", 3600000),
            DailyRecordEntity("4", "u1", "2027-01-01", 3600000),
        )
        val yearRecords = records.filter { it.date.startsWith("2026") }
        assertEquals(2, yearRecords.size)
    }
}
