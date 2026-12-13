package com.gyroyaooo.eyecare.data

import org.json.JSONArray
import org.json.JSONObject

data class AssessmentResult(
    val id: String,
    val userId: String,
    val overallScore: Int,
    val nightUsageScore: Int,
    val prolongedSessionScore: Int,
    val discomfortScore: Int,
    val environmentScore: Int,
    val completedAt: Long,
    val assessmentVersion: Int
)

enum class HabitRiskLevel(val label: String, val durationSeconds: Long) {
    LOW("Low Habit Concern", 3600),
    MEDIUM("Moderate Habit Concern", 2700),
    HIGH("High Habit Concern", 1200)
}

const val HEALTH_DISCLAIMER =
    "This application is intended for screen-use habit management and general digital wellness. " +
    "It does not provide medical diagnosis, treatment advice, or medical-device services. " +
    "If you experience persistent discomfort during screen use, consult a qualified professional."

object AssessmentScoring {

    data class AssessmentQuestion(
        val id: Int,
        val question: String,
        val options: List<String>,
        val dimension: String
    )

    val questions = listOf(
        AssessmentQuestion(1,
            "In the past week, how often have you experienced dry eyes, soreness, or blurred vision after using screens?",
            listOf("Rarely", "Occasionally (1-2 times/week)", "Often (3-5 times/week)", "Almost daily, affecting daily life"),
            "discomfort"),
        AssessmentQuestion(2,
            "How long do you typically stare at a screen before looking away or taking a break?",
            listOf("Under 30 minutes", "30 to 60 minutes", "1 to 2 hours", "Over 2 hours"),
            "prolongedSession"),
        AssessmentQuestion(3,
            "How often do you use your phone in the dark (e.g., lying in bed before sleep)?",
            listOf("Almost never", "Occasionally (1-2 days/week)", "Often (3-5 days/week)", "Every night before sleep"),
            "nightUsage"),
        AssessmentQuestion(4,
            "At low screen brightness, do you easily experience eye fatigue, tearing, or headaches?",
            listOf("Not at all", "Not sure", "Sometimes uncomfortable", "Very noticeable, quickly painful"),
            "environment"),
        AssessmentQuestion(5,
            "How close is the screen to your eyes during typical phone use?",
            listOf("Over 40 cm (arm's length)", "30-40 cm (normal reading)", "Under 30 cm (very close)", "Often lying down, extremely close"),
            "prolongedSession"),
        AssessmentQuestion(6,
            "Which best describes your primary phone screen?",
            listOf("LCD / E-ink / Anti-flicker enabled", "High PWM dimming OLED (flagship)", "Not sure / Don't know", "Standard OLED with visible flicker"),
            "environment")
    )

    fun computeScores(answers: Map<Int, Int>): AssessmentScores {
        var nightUsage = 0
        var prolongedSession = 0
        var discomfort = 0
        var environment = 0

        answers.forEach { (questionId, answerIndex) ->
            val question = questions.find { it.id == questionId } ?: return@forEach
            val score = (answerIndex + 1)
            when (question.dimension) {
                "nightUsage" -> nightUsage += score
                "prolongedSession" -> prolongedSession += score
                "discomfort" -> discomfort += score
                "environment" -> environment += score
            }
        }

        val overall = nightUsage + prolongedSession + discomfort + environment
        return AssessmentScores(
            nightUsageScore = nightUsage,
            prolongedSessionScore = prolongedSession,
            discomfortScore = discomfort,
            environmentScore = environment,
            overallScore = overall
        )
    }

    fun determineRiskLevel(overallScore: Int): HabitRiskLevel = when {
        overallScore <= 10 -> HabitRiskLevel.LOW
        overallScore <= 17 -> HabitRiskLevel.MEDIUM
        else -> HabitRiskLevel.HIGH
    }

    fun serializeAnswers(answers: Map<Int, Int>): String {
        val arr = JSONArray()
        answers.forEach { (q, a) ->
            arr.put(JSONObject().apply { put("q", q); put("a", a) })
        }
        return arr.toString()
    }

    fun deserializeAnswers(json: String): Map<Int, Int> {
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                obj.getInt("q") to obj.getInt("a")
            }.toMap()
        } catch (_: Exception) { emptyMap() }
    }
}

/**
 * Parses a risk level from legacy or current string values.
 * Returns null for unrecognized non-null input so callers can apply their own default.
 */
fun parseHabitRiskLevel(rawValue: String?): HabitRiskLevel? {
    if (rawValue.isNullOrBlank()) return null
    return when (rawValue.trim().lowercase()) {
        // Enum names
        "low" -> HabitRiskLevel.LOW
        "medium" -> HabitRiskLevel.MEDIUM
        "high" -> HabitRiskLevel.HIGH
        // Legacy labels
        "low risk" -> HabitRiskLevel.LOW
        "medium risk" -> HabitRiskLevel.MEDIUM
        "high risk" -> HabitRiskLevel.HIGH
        // Current labels
        "low habit concern" -> HabitRiskLevel.LOW
        "moderate habit concern" -> HabitRiskLevel.MEDIUM
        "high habit concern" -> HabitRiskLevel.HIGH
        else -> null
    }
}

data class AssessmentScores(
    val nightUsageScore: Int,
    val prolongedSessionScore: Int,
    val discomfortScore: Int,
    val environmentScore: Int,
    val overallScore: Int
)
