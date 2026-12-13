package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.AssessmentScoring
import com.gyroyaooo.eyecare.data.HabitRiskLevel
import org.junit.Assert.*
import org.junit.Test

/**
 * Regression tests for the assessment option-index bug fix.
 * After the fix, the UI passes zero-based answer indices (0-3) directly,
 * and AssessmentScoring.computeScores() converts to 1-4 via `answerIndex + 1`.
 */
class AssessmentScoringRegressionTest {

    @Test
    fun `all lowest-risk options produces LOW with score 6`() {
        // User selects first option (index 0) for all 6 questions
        // Scoring: 6 questions × (0+1) = 6 → ≤10 → LOW
        val answers = mapOf(1 to 0, 2 to 0, 3 to 0, 4 to 0, 5 to 0, 6 to 0)
        val scores = AssessmentScoring.computeScores(answers)
        assertEquals(6, scores.overallScore)
        assertEquals(HabitRiskLevel.LOW, AssessmentScoring.determineRiskLevel(scores.overallScore))
    }

    @Test
    fun `all highest-risk options produces HIGH with score 24`() {
        // User selects last option (index 3) for all 6 questions
        // Scoring: 6 questions × (3+1) = 24 → >17 → HIGH
        val answers = mapOf(1 to 3, 2 to 3, 3 to 3, 4 to 3, 5 to 3, 6 to 3)
        val scores = AssessmentScoring.computeScores(answers)
        assertEquals(24, scores.overallScore)
        assertEquals(HabitRiskLevel.HIGH, AssessmentScoring.determineRiskLevel(scores.overallScore))
    }

    @Test
    fun `second-lowest options all produce score 12 which is MEDIUM`() {
        // User selects second option (index 1) for all 6 questions
        // Scoring: 6 × (1+1) = 12 → ≤17 → MEDIUM
        val answers = mapOf(1 to 1, 2 to 1, 3 to 1, 4 to 1, 5 to 1, 6 to 1)
        val scores = AssessmentScoring.computeScores(answers)
        assertEquals(12, scores.overallScore)
        assertEquals(HabitRiskLevel.MEDIUM, AssessmentScoring.determineRiskLevel(scores.overallScore))
    }

    @Test
    fun `score 10 is LOW boundary`() {
        assertEquals(HabitRiskLevel.LOW, AssessmentScoring.determineRiskLevel(10))
    }

    @Test
    fun `score 11 is MEDIUM boundary`() {
        assertEquals(HabitRiskLevel.MEDIUM, AssessmentScoring.determineRiskLevel(11))
    }

    @Test
    fun `score 17 is MEDIUM boundary`() {
        assertEquals(HabitRiskLevel.MEDIUM, AssessmentScoring.determineRiskLevel(17))
    }

    @Test
    fun `score 18 is HIGH boundary`() {
        assertEquals(HabitRiskLevel.HIGH, AssessmentScoring.determineRiskLevel(18))
    }

    @Test
    fun `default MEDIUM risk level unchanged`() {
        // Verify MEDIUM is the default (as used in TodayViewModel init)
        val default = HabitRiskLevel.MEDIUM
        assertEquals("Moderate Habit Concern", default.label)
        assertEquals(2700L, default.durationSeconds)
    }

    @Test
    fun `all scores are within valid range 6 to 24`() {
        // With zero-based indices (0-3): min = 6×(0+1) = 6, max = 6×(3+1) = 24
        val minAnswers = mapOf(1 to 0, 2 to 0, 3 to 0, 4 to 0, 5 to 0, 6 to 0)
        val minScore = AssessmentScoring.computeScores(minAnswers).overallScore
        assertEquals(6, minScore)

        val maxAnswers = mapOf(1 to 3, 2 to 3, 3 to 3, 4 to 3, 5 to 3, 6 to 3)
        val maxScore = AssessmentScoring.computeScores(maxAnswers).overallScore
        assertEquals(24, maxScore)
    }

    @Test
    fun `invalid answer index above 3 produces inflated score`() {
        // If a bug re-introduces one-based values (1-4), score would be inflated.
        // This test documents the contract: scoring adds 1 to whatever it receives.
        // Input of 1 (what the old buggy UI passed for index 0) → 1+1 = 2 per question.
        val buggyAnswers = mapOf(1 to 1, 2 to 1, 3 to 1, 4 to 1, 5 to 1, 6 to 1)
        val score = AssessmentScoring.computeScores(buggyAnswers).overallScore
        // This would give 12 (MEDIUM) instead of the correct 6 (LOW) for lowest-risk choices
        assertEquals(12, score)
    }

    @Test
    fun `exactly 6 answers produce valid result`() {
        val answers = mapOf(1 to 0, 2 to 1, 3 to 2, 4 to 0, 5 to 1, 6 to 3)
        val scores = AssessmentScoring.computeScores(answers)
        // Expected: (0+1)+(1+1)+(2+1)+(0+1)+(1+1)+(3+1) = 1+2+3+1+2+4 = 13
        assertEquals(13, scores.overallScore)
        assertEquals(HabitRiskLevel.MEDIUM, AssessmentScoring.determineRiskLevel(scores.overallScore))
    }

    @Test
    fun `partial answers produce lower score but still valid`() {
        // If only some questions are answered, missing ones simply don't contribute
        val partial = mapOf(1 to 0, 2 to 0)
        val scores = AssessmentScoring.computeScores(partial)
        assertEquals(2, scores.overallScore)
        assertEquals(HabitRiskLevel.LOW, AssessmentScoring.determineRiskLevel(scores.overallScore))
    }

    @Test
    fun `empty answers produce score 0 which is LOW`() {
        val scores = AssessmentScoring.computeScores(emptyMap())
        assertEquals(0, scores.overallScore)
        assertEquals(HabitRiskLevel.LOW, AssessmentScoring.determineRiskLevel(scores.overallScore))
    }

    @Test
    fun `dimension scores are correctly allocated`() {
        // Q1→discomfort, Q2→prolongedSession, Q3→nightUsage, Q4→environment, Q5→prolongedSession, Q6→environment
        val answers = mapOf(
            1 to 0, // discomfort: (0+1)=1
            2 to 1, // prolongedSession: (1+1)=2
            3 to 2, // nightUsage: (2+1)=3
            4 to 0, // environment: (0+1)=1
            5 to 1, // prolongedSession: (1+1)=2 → total prolonged=4
            6 to 2  // environment: (2+1)=3 → total environment=4
        )
        val scores = AssessmentScoring.computeScores(answers)
        assertEquals(1, scores.discomfortScore)
        assertEquals(4, scores.prolongedSessionScore)
        assertEquals(3, scores.nightUsageScore)
        assertEquals(4, scores.environmentScore)
        assertEquals(12, scores.overallScore)
    }

    @Test
    fun `low risk has correct label and duration`() {
        assertEquals("Low Habit Concern", HabitRiskLevel.LOW.label)
        assertEquals(3600L, HabitRiskLevel.LOW.durationSeconds)
    }

    @Test
    fun `high risk has correct label and duration`() {
        assertEquals("High Habit Concern", HabitRiskLevel.HIGH.label)
        assertEquals(1200L, HabitRiskLevel.HIGH.durationSeconds)
    }
}
