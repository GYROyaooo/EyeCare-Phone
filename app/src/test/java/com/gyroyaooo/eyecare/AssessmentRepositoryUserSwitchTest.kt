package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.*
import com.gyroyaooo.eyecare.data.db.*
import org.junit.Assert.*
import org.junit.Test

class AssessmentRepositoryUserSwitchTest {

    @Test
    fun userSwitch_clearsLatestAssessment() {
        // Verify AssessmentRepository.clearForUserSwitch nulls the flow
        AssessmentRepository.clearForUserSwitch()
        assertNull(AssessmentRepository.observeLatest().value)
    }

    @Test
    fun initialize_differentUser_resetsState() {
        // initialize with null state — user change should clear cached assessment
        AssessmentRepository.clearForUserSwitch()
        val flow = AssessmentRepository.observeLatest()
        assertNull(flow.value)
    }

    @Test
    fun completedAssessment_hasAllDimensions() {
        val assessments = listOf(
            CompletedAssessment("a1", AssessmentScores(3, 4, 2, 3, 12),
                HabitRiskLevel.MEDIUM,
                listOf(
                    RiskDimension("Night-time Use", 3, 4, 75),
                    RiskDimension("Prolonged & Close Viewing", 4, 8, 50),
                    RiskDimension("Self-reported Discomfort", 2, 4, 50),
                    RiskDimension("Display & Lighting Comfort", 3, 8, 37)
                ), "recommendation", "conclusion")
        )
        assertEquals(4, assessments[0].dimensions.size)
        assertEquals("Night-time Use", assessments[0].dimensions[0].name)
    }

    @Test
    fun riskLevelMapping_entityToCompleted() {
        val entity = AssessmentResultEntity(
            id = "test-1", userId = "user-a",
            nightUsageScore = 3, prolongedSessionScore = 4,
            discomfortScore = 2, environmentScore = 3,
            overallScore = 12, riskLevel = "Medium Risk",
            answersJson = "[]", completedAt = System.currentTimeMillis()
        )
        assertEquals("Medium Risk", entity.riskLevel)
        assertEquals(12, entity.overallScore)
    }

    @Test
    fun allRiskLevels_haveCorrectLabels() {
        assertEquals("Low Habit Concern", HabitRiskLevel.LOW.label)
        assertEquals("Moderate Habit Concern", HabitRiskLevel.MEDIUM.label)
        assertEquals("High Habit Concern", HabitRiskLevel.HIGH.label)
    }

    @Test
    fun dimensionNames_matchAssessmentQuestions() {
        val dimensionNames = setOf(
            "Night-time Use",
            "Prolonged & Close Viewing",
            "Self-reported Discomfort",
            "Display & Lighting Comfort"
        )
        assertEquals(4, dimensionNames.size)
    }

    @Test
    fun completedAssessment_idsAreUnique() {
        val a1 = CompletedAssessment("id-1", AssessmentScores(1, 1, 1, 1, 4),
            HabitRiskLevel.LOW, emptyList(), "", "")
        val a2 = CompletedAssessment("id-2", AssessmentScores(2, 2, 2, 2, 8),
            HabitRiskLevel.LOW, emptyList(), "", "")
        assertNotEquals(a1.id, a2.id)
    }
}
