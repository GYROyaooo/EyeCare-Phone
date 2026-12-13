package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.ui.report.calculateHabitConcernIndex
import org.junit.Assert.*
import org.junit.Test

class HabitConcernIndexFormulaTest {

    @Test
    fun allLow_returns100() {
        val result = calculateHabitConcernIndex(lowCount = 30, moderateCount = 0, highCount = 0)
        assertNotNull(result)
        assertEquals(100f, result!!, 0.01f)
    }

    @Test
    fun allModerate_returns65() {
        val result = calculateHabitConcernIndex(lowCount = 0, moderateCount = 15, highCount = 0)
        assertNotNull(result)
        assertEquals(65f, result!!, 0.01f)
    }

    @Test
    fun allHigh_returns25() {
        val result = calculateHabitConcernIndex(lowCount = 0, moderateCount = 0, highCount = 10)
        assertNotNull(result)
        assertEquals(25f, result!!, 0.01f)
    }

    @Test
    fun noRecords_returnsNull() {
        val result = calculateHabitConcernIndex(lowCount = 0, moderateCount = 0, highCount = 0)
        assertNull(result)
    }

    @Test
    fun mixedRecords_weightedPercentage() {
        // 10 LOW, 5 MOD, 5 HIGH
        // Expected: (10*1.00 + 5*0.65 + 5*0.25) / 20 * 100
        // = (10 + 3.25 + 1.25) / 20 * 100 = 14.5/20*100 = 72.5
        val result = calculateHabitConcernIndex(lowCount = 10, moderateCount = 5, highCount = 5)
        assertNotNull(result)
        assertEquals(72.5f, result!!, 0.1f)
    }

    @Test
    fun mostlyHigh_towardLowerEnd() {
        // 1 LOW, 1 MOD, 8 HIGH
        // (1*1.00 + 1*0.65 + 8*0.25) / 10 * 100
        // = (1.0 + 0.65 + 2.0) / 10 * 100 = 36.5
        val result = calculateHabitConcernIndex(lowCount = 1, moderateCount = 1, highCount = 8)
        assertNotNull(result)
        assertEquals(36.5f, result!!, 0.1f)
    }

    @Test
    fun rangeIs25to100() {
        // Test the full range: any valid input must be in [25, 100]
        val testCases = listOf(
            Triple(100, 0, 0),
            Triple(0, 100, 0),
            Triple(0, 0, 100),
            Triple(50, 50, 0),
            Triple(0, 50, 50),
            Triple(50, 0, 50),
            Triple(33, 33, 34),
            Triple(1, 0, 0),
            Triple(0, 0, 1)
        )
        for ((low, mod, high) in testCases) {
            val result = calculateHabitConcernIndex(low, mod, high)
            assertNotNull("Result should not be null for ($low, $mod, $high)", result)
            assertTrue(
                "Result $result should be in [25, 100] for ($low, $mod, $high)",
                result!! in 25f..100f
            )
        }
    }

    @Test
    fun formulaNotCalledClinicalScore() {
        // Verify the function exists and returns a percentage, not a raw sum.
        val result = calculateHabitConcernIndex(5, 0, 0)
        // If formula were raw sum: 5*1.0 = 5. Correct formula: (5*1.0)/5*100 = 100.
        assertEquals(100f, result!!, 0.01f)
    }
}
