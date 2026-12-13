package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.*
import org.junit.Assert.*
import org.junit.Test

class TaskGeneratorTest {

    @Test
    fun generate_returnsSevenDays() {
        val dims = listOf(
            RiskDimension("Night-time Use", 4, 4, 100),
            RiskDimension("Prolonged & Close Viewing", 2, 8, 25),
            RiskDimension("Self-reported Discomfort", 2, 4, 50),
            RiskDimension("Display & Lighting Comfort", 2, 8, 25)
        )
        val plan = TaskGenerator.generate(dims, screenTimeMillis = 3600000L, cycleNumber = 1)
        assertEquals(7, plan.size)
        plan.forEachIndexed { i, day -> assertEquals(i + 1, day.day) }
    }

    @Test
    fun generate_allDaysHaveTask() {
        val dims = listOf(
            RiskDimension("Night-time Use", 3, 4, 75),
            RiskDimension("Prolonged & Close Viewing", 4, 8, 50),
            RiskDimension("Self-reported Discomfort", 2, 4, 50),
            RiskDimension("Display & Lighting Comfort", 3, 8, 37)
        )
        val plan = TaskGenerator.generate(dims, screenTimeMillis = 5400000L, cycleNumber = 2)
        plan.forEach { day ->
            assertTrue(day.task.isNotBlank())
            assertTrue(day.dimension.isNotBlank())
            assertTrue(day.difficulty in 1..2)
        }
    }

    @Test
    fun generate_emptyRiskDimensions_usesDefaults() {
        val plan = TaskGenerator.generate(emptyList(), screenTimeMillis = 0L, cycleNumber = 1)
        assertEquals(7, plan.size)
        plan.forEach { day ->
            assertTrue(day.task.isNotBlank())
            assertTrue(day.dimension.isNotBlank())
        }
    }

    @Test
    fun generate_differentCycles_produceDifferentPlans() {
        val dims = listOf(
            RiskDimension("Night-time Use", 4, 4, 100),
            RiskDimension("Prolonged & Close Viewing", 2, 8, 25),
            RiskDimension("Self-reported Discomfort", 2, 4, 50),
            RiskDimension("Display & Lighting Comfort", 2, 8, 25)
        )
        val plan1 = TaskGenerator.generate(dims, screenTimeMillis = 3600000L, cycleNumber = 1)
        val plan2 = TaskGenerator.generate(dims, screenTimeMillis = 3600000L, cycleNumber = 5)
        val tasks1 = plan1.map { it.task }.toSet()
        val tasks2 = plan2.map { it.task }.toSet()
        assertNotEquals(tasks1, tasks2)
    }

    @Test
    fun generate_allDimensionsRepresented() {
        val dims = listOf(
            RiskDimension("Night-time Use", 4, 4, 100),
            RiskDimension("Prolonged & Close Viewing", 3, 8, 37),
            RiskDimension("Self-reported Discomfort", 2, 4, 50),
            RiskDimension("Display & Lighting Comfort", 2, 8, 25)
        )
        val plan = TaskGenerator.generate(dims, screenTimeMillis = 3600000L, cycleNumber = 1)
        val dimsInPlan = plan.map { it.dimension }.toSet()
        assertTrue(dimsInPlan.size >= 2)
    }

    @Test
    fun generate_highScreenTime_hasProgressiveTasks() {
        val dims = listOf(
            RiskDimension("Night-time Use", 4, 4, 100),
            RiskDimension("Prolonged & Close Viewing", 2, 8, 25),
            RiskDimension("Self-reported Discomfort", 2, 4, 50),
            RiskDimension("Display & Lighting Comfort", 2, 8, 25)
        )
        val plan = TaskGenerator.generate(dims, screenTimeMillis = 8L * 3600_000L, cycleNumber = 1)
        val hasDifficulty2 = plan.any { it.difficulty == 2 }
        assertTrue(hasDifficulty2)
    }

    @Test
    fun generate_lowScreenTime_prefersBasicTasks() {
        val dims = listOf(
            RiskDimension("Night-time Use", 4, 4, 100),
            RiskDimension("Prolonged & Close Viewing", 2, 8, 25),
            RiskDimension("Self-reported Discomfort", 2, 4, 50),
            RiskDimension("Display & Lighting Comfort", 2, 8, 25)
        )
        val plan = TaskGenerator.generate(dims, screenTimeMillis = 1800_000L, cycleNumber = 1)
        val basicCount = plan.count { it.difficulty == 1 }
        assertTrue(basicCount >= 3)
    }

    @Test
    fun generate_planDayFields_areConsistent() {
        val dims = listOf(
            RiskDimension("Self-reported Discomfort", 4, 4, 100),
            RiskDimension("Night-time Use", 2, 4, 50),
            RiskDimension("Prolonged & Close Viewing", 2, 8, 25),
            RiskDimension("Display & Lighting Comfort", 1, 8, 12)
        )
        val plan = TaskGenerator.generate(dims, screenTimeMillis = 5400000L, cycleNumber = 1)
        plan.forEach { day ->
            assertTrue(day.pointsReward in 10..15)
            assertTrue(day.durationSeconds >= 0)
            assertTrue(day.completionType in listOf("manual", "timer", "gaze"))
        }
    }

    @Test
    fun generate_maxRiskDimension_getsMostAllocation() {
        val dims = listOf(
            RiskDimension("Night-time Use", 4, 4, 100),
            RiskDimension("Prolonged & Close Viewing", 1, 8, 12),
            RiskDimension("Self-reported Discomfort", 1, 4, 25),
            RiskDimension("Display & Lighting Comfort", 1, 8, 12)
        )
        val plan = TaskGenerator.generate(dims, screenTimeMillis = 3600000L, cycleNumber = 1)
        val nightCount = plan.count { it.dimension == "Night-time Use" }
        assertTrue(nightCount >= 2)
    }

    @Test
    fun generate_discomfortTasks_notPwmOrFlicker() {
        val dims = listOf(
            RiskDimension("Self-reported Discomfort", 4, 4, 100),
            RiskDimension("Night-time Use", 2, 4, 50),
            RiskDimension("Prolonged & Close Viewing", 2, 8, 25),
            RiskDimension("Display & Lighting Comfort", 1, 8, 12)
        )
        val plan = TaskGenerator.generate(dims, screenTimeMillis = 3600000L, cycleNumber = 1)
        val discomfortTasks = plan.filter { it.dimension == "Self-reported Discomfort" }
        discomfortTasks.forEach { day ->
            assertFalse(day.task.contains("flicker", ignoreCase = true))
            assertFalse(day.task.contains("PWM", ignoreCase = true))
        }
    }
}
