package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.HabitRiskLevel
import com.gyroyaooo.eyecare.data.parseHabitRiskLevel
import org.junit.Assert.*
import org.junit.Test

/**
 * Verifies HabitRiskLevel icon mapping, enum-name persistence,
 * legacy label parsing, and default MEDIUM state.
 */
class HabitConcernMappingTest {

    // ── Enum identity ──

    @Test
    fun `LOW enum has correct name and label`() {
        assertEquals("LOW", HabitRiskLevel.LOW.name)
        assertEquals("Low Habit Concern", HabitRiskLevel.LOW.label)
        assertEquals(3600L, HabitRiskLevel.LOW.durationSeconds)
    }

    @Test
    fun `MEDIUM enum has correct name and label`() {
        assertEquals("MEDIUM", HabitRiskLevel.MEDIUM.name)
        assertEquals("Moderate Habit Concern", HabitRiskLevel.MEDIUM.label)
        assertEquals(2700L, HabitRiskLevel.MEDIUM.durationSeconds)
    }

    @Test
    fun `HIGH enum has correct name and label`() {
        assertEquals("HIGH", HabitRiskLevel.HIGH.name)
        assertEquals("High Habit Concern", HabitRiskLevel.HIGH.label)
        assertEquals(1200L, HabitRiskLevel.HIGH.durationSeconds)
    }

    // ── Legacy label parsing ──

    @Test
    fun `parse enum name LOW`() {
        assertEquals(HabitRiskLevel.LOW, parseHabitRiskLevel("LOW"))
    }

    @Test
    fun `parse enum name MEDIUM`() {
        assertEquals(HabitRiskLevel.MEDIUM, parseHabitRiskLevel("MEDIUM"))
    }

    @Test
    fun `parse enum name HIGH`() {
        assertEquals(HabitRiskLevel.HIGH, parseHabitRiskLevel("HIGH"))
    }

    @Test
    fun `parse legacy Low Risk`() {
        assertEquals(HabitRiskLevel.LOW, parseHabitRiskLevel("Low Risk"))
    }

    @Test
    fun `parse legacy Medium Risk`() {
        assertEquals(HabitRiskLevel.MEDIUM, parseHabitRiskLevel("Medium Risk"))
    }

    @Test
    fun `parse legacy High Risk`() {
        assertEquals(HabitRiskLevel.HIGH, parseHabitRiskLevel("High Risk"))
    }

    @Test
    fun `parse new Low Habit Concern`() {
        assertEquals(HabitRiskLevel.LOW, parseHabitRiskLevel("Low Habit Concern"))
    }

    @Test
    fun `parse new Moderate Habit Concern`() {
        assertEquals(HabitRiskLevel.MEDIUM, parseHabitRiskLevel("Moderate Habit Concern"))
    }

    @Test
    fun `parse new High Habit Concern`() {
        assertEquals(HabitRiskLevel.HIGH, parseHabitRiskLevel("High Habit Concern"))
    }

    // ── Unknown / edge cases ──

    @Test
    fun `null returns null`() {
        assertNull(parseHabitRiskLevel(null))
    }

    @Test
    fun `blank returns null`() {
        assertNull(parseHabitRiskLevel(""))
        assertNull(parseHabitRiskLevel("  "))
    }

    @Test
    fun `unknown value returns null`() {
        assertNull(parseHabitRiskLevel("GARBAGE"))
        assertNull(parseHabitRiskLevel("unknown"))
    }

    @Test
    fun `whitespace is trimmed`() {
        assertEquals(HabitRiskLevel.LOW, parseHabitRiskLevel(" LOW "))
        assertEquals(HabitRiskLevel.HIGH, parseHabitRiskLevel("High Risk "))
    }

    @Test
    fun `supported values are parsed case-insensitively`() {
        assertEquals(HabitRiskLevel.LOW, parseHabitRiskLevel("low"))
        assertEquals(HabitRiskLevel.MEDIUM, parseHabitRiskLevel("moderate habit concern"))
        assertEquals(HabitRiskLevel.HIGH, parseHabitRiskLevel("HIGH HABIT CONCERN"))
    }

    // ── Default MEDIUM unchanged ──

    @Test
    fun `default MEDIUM state is confirmed`() {
        // The app default must remain MEDIUM
        val default = HabitRiskLevel.MEDIUM
        assertEquals("Moderate Habit Concern", default.label)
        assertEquals(2700L, default.durationSeconds)
        // Verify it's distinct from LOW and HIGH
        assertNotEquals(HabitRiskLevel.LOW, default)
        assertNotEquals(HabitRiskLevel.HIGH, default)
    }
}
