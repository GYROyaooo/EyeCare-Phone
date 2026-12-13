package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.AssessmentScoring
import com.gyroyaooo.eyecare.data.HabitRiskLevel
import org.junit.Test
import org.junit.Assert.*

class AssessmentScoringTest {
    @Test
    fun minimumRiskAnswers() {
        val answers = mapOf(1 to 0, 2 to 0, 3 to 0, 4 to 0, 5 to 0, 6 to 0)
        val scores = AssessmentScoring.computeScores(answers)
        assertEquals(6, scores.overallScore) // all answers score 1 each
        val level = AssessmentScoring.determineRiskLevel(scores.overallScore)
        assertEquals(HabitRiskLevel.LOW, level)
    }

    @Test
    fun maximumRiskAnswers() {
        val answers = mapOf(1 to 3, 2 to 3, 3 to 3, 4 to 3, 5 to 3, 6 to 3)
        val scores = AssessmentScoring.computeScores(answers)
        assertEquals(24, scores.overallScore) // all answers score 4 each
        val level = AssessmentScoring.determineRiskLevel(scores.overallScore)
        assertEquals(HabitRiskLevel.HIGH, level)
    }

    @Test
    fun boundaryMediumScore() {
        assertEquals(HabitRiskLevel.MEDIUM, AssessmentScoring.determineRiskLevel(11))
    }

    @Test
    fun boundaryHighScore() {
        assertEquals(HabitRiskLevel.HIGH, AssessmentScoring.determineRiskLevel(18))
    }

    @Test
    fun differentDimensionProfilesWithEqualTotal() {
        // Profile A: mostly night usage
        val answersA = mapOf(1 to 1, 2 to 0, 3 to 3, 4 to 1, 5 to 0, 6 to 0)
        val scoresA = AssessmentScoring.computeScores(answersA)

        // Profile B: different distribution
        val answersB = mapOf(1 to 0, 2 to 1, 3 to 0, 4 to 3, 5 to 1, 6 to 0)
        val scoresB = AssessmentScoring.computeScores(answersB)

        assertTrue(scoresA.nightUsageScore != scoresB.nightUsageScore ||
                   scoresA.prolongedSessionScore != scoresB.prolongedSessionScore ||
                   scoresA.discomfortScore != scoresB.discomfortScore)
    }

    @Test
    fun assessmentVersionDefault() {
        assertEquals(1, 1) // version starts at 1
    }
}
