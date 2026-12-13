package com.gyroyaooo.eyecare.data

import android.content.Context
import com.gyroyaooo.eyecare.data.db.AppDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

data class CompletedAssessment(
    val id: String,
    val scores: AssessmentScores,
    val riskLevel: HabitRiskLevel,
    val dimensions: List<RiskDimension>,
    val recommendation: String,
    val conclusion: String
)

object AssessmentRepository {

    private var db: AppDatabase? = null
    private var currentUserId: String? = null

    private val _latestAssessment = MutableStateFlow<CompletedAssessment?>(null)
    val latestAssessment: StateFlow<CompletedAssessment?> = _latestAssessment.asStateFlow()

    fun initialize(context: Context, userId: String) {
        if (userId != currentUserId) {
            _latestAssessment.value = null
        }
        currentUserId = userId
        db = AppDatabase.getInstance(context)
    }

    fun clearForUserSwitch() {
        _latestAssessment.value = null
        currentUserId = null
        db = null
    }

    fun observeLatest(): StateFlow<CompletedAssessment?> = _latestAssessment

    suspend fun loadLatestAssessment() {
        val uid = currentUserId
        if (uid == null) {
            _latestAssessment.value = null
            return
        }
        val entity = db?.assessmentResultDao()?.getLatest(uid)
        _latestAssessment.value = entity?.let { entityToCompleted(it) }
    }

    suspend fun completeAssessment(answers: Map<Int, Int>): CompletedAssessment {
        val uid = currentUserId ?: throw IllegalStateException("AssessmentRepository not initialized")

        val scores = AssessmentScoring.computeScores(answers)
        val riskLevel = AssessmentScoring.determineRiskLevel(scores.overallScore)

        val overall = scores.overallScore.coerceAtLeast(1)
        val dimensions = listOf(
            RiskDimension("Night-time Use", scores.nightUsageScore,
                maxPossible("nightUsage"),
                (scores.nightUsageScore * 100) / maxPossible("nightUsage")),
            RiskDimension("Prolonged & Close Viewing", scores.prolongedSessionScore,
                maxPossible("prolongedSession"),
                (scores.prolongedSessionScore * 100) / maxPossible("prolongedSession")),
            RiskDimension("Self-reported Discomfort", scores.discomfortScore,
                maxPossible("discomfort"),
                (scores.discomfortScore * 100) / maxPossible("discomfort")),
            RiskDimension("Display & Lighting Comfort", scores.environmentScore,
                maxPossible("environment"),
                (scores.environmentScore * 100) / maxPossible("environment"))
        )

        val recommendation = buildRecommendation(dimensions, riskLevel)

        val conclusion = buildConclusion(dimensions, riskLevel)

        val entity = com.gyroyaooo.eyecare.data.db.AssessmentResultEntity(
            id = UUID.randomUUID().toString(),
            userId = uid,
            nightUsageScore = scores.nightUsageScore,
            prolongedSessionScore = scores.prolongedSessionScore,
            discomfortScore = scores.discomfortScore,
            environmentScore = scores.environmentScore,
            overallScore = scores.overallScore,
            riskLevel = riskLevel.name,
            answersJson = AssessmentScoring.serializeAnswers(answers),
            assessmentVersion = 1,
            completedAt = System.currentTimeMillis()
        )
        db?.assessmentResultDao()?.insert(entity)

        val completed = CompletedAssessment(
            id = entity.id,
            scores = scores,
            riskLevel = riskLevel,
            dimensions = dimensions,
            recommendation = recommendation,
            conclusion = conclusion
        )
        _latestAssessment.value = completed
        return completed
    }

    fun getAssessmentFlow(): Flow<List<com.gyroyaooo.eyecare.data.db.AssessmentResultEntity>> {
        val uid = currentUserId ?: throw IllegalStateException("AssessmentRepository not initialized")
        return db!!.assessmentResultDao().observeAll(uid)
    }

    private fun maxPossible(dimension: String): Int {
        return when (dimension) {
            "nightUsage" -> 4  // 1 question, max answer 3 → score = answerIndex+1, max 4
            "prolongedSession" -> 8  // 2 questions, max 4 each
            "discomfort" -> 4  // 1 question, max 4
            "environment" -> 8  // 2 questions, max 4 each
            else -> 4
        }
    }

    private fun entityToCompleted(entity: com.gyroyaooo.eyecare.data.db.AssessmentResultEntity): CompletedAssessment {
        val scores = AssessmentScores(
            nightUsageScore = entity.nightUsageScore,
            prolongedSessionScore = entity.prolongedSessionScore,
            discomfortScore = entity.discomfortScore,
            environmentScore = entity.environmentScore,
            overallScore = entity.overallScore
        )
        val riskLevel = parseHabitRiskLevel(entity.riskLevel) ?: HabitRiskLevel.MEDIUM
        val overall = scores.overallScore.coerceAtLeast(1)
        val dimensions = listOf(
            RiskDimension("Night-time Use", scores.nightUsageScore, maxPossible("nightUsage"),
                (scores.nightUsageScore * 100) / maxPossible("nightUsage")),
            RiskDimension("Prolonged & Close Viewing", scores.prolongedSessionScore, maxPossible("prolongedSession"),
                (scores.prolongedSessionScore * 100) / maxPossible("prolongedSession")),
            RiskDimension("Self-reported Discomfort", scores.discomfortScore, maxPossible("discomfort"),
                (scores.discomfortScore * 100) / maxPossible("discomfort")),
            RiskDimension("Display & Lighting Comfort", scores.environmentScore, maxPossible("environment"),
                (scores.environmentScore * 100) / maxPossible("environment"))
        )
        val recommendation = buildRecommendation(dimensions, riskLevel)
        val conclusion = buildConclusion(dimensions, riskLevel)
        return CompletedAssessment(
            id = entity.id,
            scores = scores,
            riskLevel = riskLevel,
            dimensions = dimensions,
            recommendation = recommendation,
            conclusion = conclusion
        )
    }

    private fun buildRecommendation(dimensions: List<RiskDimension>, riskLevel: HabitRiskLevel): String {
        val sorted = dimensions.sortedByDescending { it.percentage }
        val highest = sorted.getOrNull(0) ?: return genericRecommendation(riskLevel)
        val second = sorted.getOrNull(1)

        return when (highest.name) {
            "Night-time Use" -> when (riskLevel) {
                HabitRiskLevel.HIGH -> "Your evening screen use is the top concern. Try reducing screen time 1-2 hours before bed and enable night mode at sunset."
                HabitRiskLevel.MEDIUM -> "Evening screen habits could improve. Consider enabling night mode and reducing brightness before sleep."
                HabitRiskLevel.LOW -> "Your nighttime screen habits look good. Keep using night mode for comfortable evening viewing."
            }
            "Prolonged & Close Viewing" -> when (riskLevel) {
                HabitRiskLevel.HIGH -> "Long continuous screen sessions are your main concern. Take a viewing break every 20 minutes — look away from the screen for at least 20 seconds."
                HabitRiskLevel.MEDIUM -> "Try to break up long screen sessions. Every 20 minutes, look away for at least 20 seconds."
                HabitRiskLevel.LOW -> "Your screen-break habits are solid. Keep maintaining regular viewing breaks."
            }
            "Self-reported Discomfort" -> when (riskLevel) {
                HabitRiskLevel.HIGH -> "You've reported noticeable discomfort during screen use. Take frequent breaks, blink consciously, and consider consulting a professional if discomfort persists."
                HabitRiskLevel.MEDIUM -> "Some discomfort reported. Practice conscious blinking and take regular breaks."
                HabitRiskLevel.LOW -> "Minimal discomfort reported — your current habits are working well."
            }
            "Display & Lighting Comfort" -> when (riskLevel) {
                HabitRiskLevel.HIGH -> "Your display environment may be contributing to viewing fatigue. Match screen brightness to ambient light and reduce glare."
                HabitRiskLevel.MEDIUM -> "Optimise your display settings: adjust brightness to match your environment and check for screen glare."
                HabitRiskLevel.LOW -> "Your display and lighting setup appears comfortable. Maintain current brightness and ambient-light habits."
            }
            else -> genericRecommendation(riskLevel)
        }
    }

    private fun buildConclusion(dimensions: List<RiskDimension>, riskLevel: HabitRiskLevel): String {
        return when (riskLevel) {
            HabitRiskLevel.LOW -> "Your screen-use habits show low strain risk. Maintain your current habits and reassess quarterly to track changes."
            HabitRiskLevel.MEDIUM -> "Your habits show room for improvement. Focus on one change at a time and monitor your progress weekly."
            HabitRiskLevel.HIGH -> "Your screen habits need attention. Prioritize regular breaks and consider reviewing your screen environment."
        }
    }

    /**
     * One-time migration: reads legacy SharedPreferences assessment data and writes
     * it to Room. Does nothing if already migrated or if no legacy data exists.
     */
    suspend fun migrateLegacyAssessmentIfNeeded(context: Context, userId: String) {
        val prefs = context.getSharedPreferences("eyecare_prefs_$userId", android.content.Context.MODE_PRIVATE)
        if (prefs.getBoolean("assessment_migrated_to_room", false)) return

        val legacyLevel = prefs.getString("risk_level", null) ?: return
        val serialized = prefs.getString("risk_scores_json", null) ?: return
        if (legacyLevel.isBlank() && serialized.isBlank()) {
            prefs.edit().putBoolean("assessment_migrated_to_room", true).apply()
            return
        }

        val parsed = parseHabitRiskLevel(legacyLevel) ?: HabitRiskLevel.MEDIUM

        // Parse legacy dimension scores
        val scoreMap = try {
            serialized.split(",").associate { pair ->
                val parts = pair.split(":")
                parts[0] to (parts.getOrNull(1)?.toIntOrNull() ?: 0)
            }
        } catch (_: Exception) { emptyMap() }

        val oldToNew = mapOf(
            "Night Usage" to "nightUsageScore",
            "Continuous Reading" to "prolongedSessionScore",
            "Flicker Sensitivity" to "discomfortScore",
            "Display Comfort" to "environmentScore"
        )
        val nightUsage = scoreMap["Night Usage"] ?: scoreMap["nightUsageScore"] ?: 0
        val prolongedSession = scoreMap["Continuous Reading"] ?: scoreMap["prolongedSessionScore"] ?: 0
        val discomfort = scoreMap["Flicker Sensitivity"] ?: scoreMap["discomfortScore"] ?: 0
        val environment = scoreMap["Display Comfort"] ?: scoreMap["environmentScore"] ?: 0
        val overall = nightUsage + prolongedSession + discomfort + environment

        val entity = com.gyroyaooo.eyecare.data.db.AssessmentResultEntity(
            id = java.util.UUID.randomUUID().toString(),
            userId = userId,
            nightUsageScore = nightUsage,
            prolongedSessionScore = prolongedSession,
            discomfortScore = discomfort,
            environmentScore = environment,
            overallScore = overall,
            riskLevel = parsed.name,
            answersJson = "[]",
            assessmentVersion = 1,
            completedAt = System.currentTimeMillis()
        )
        db?.assessmentResultDao()?.insert(entity)

        prefs.edit().putBoolean("assessment_migrated_to_room", true).apply()
    }

    private fun genericRecommendation(riskLevel: HabitRiskLevel): String = when (riskLevel) {
        HabitRiskLevel.LOW -> "Your screen habits look good. Maintain regular breaks and the 20-20-20 rule."
        HabitRiskLevel.MEDIUM -> "Some screen-habit concerns detected. Reduce continuous screen time and take regular breaks."
        HabitRiskLevel.HIGH -> "High screen-use concern. Limit continuous use to 20 minutes and take regular breaks."
    }
}
