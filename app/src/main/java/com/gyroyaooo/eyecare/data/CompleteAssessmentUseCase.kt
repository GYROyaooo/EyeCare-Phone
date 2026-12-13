package com.gyroyaooo.eyecare.data

import android.content.Context
import com.gyroyaooo.eyecare.util.ScreenTimeTracker
import java.time.LocalDate

data class CompleteAssessmentOutcome(
    val completed: CompletedAssessment,
    val sevenDayPlan: List<PlanDay>
)

class CompleteAssessmentUseCase(
    private val context: Context,
    private val repository: EyeCareRepository
) {
    suspend operator fun invoke(
        userId: String,
        answers: Map<Int, Int>,
        regeneratePlan: Boolean = true
    ): CompleteAssessmentOutcome {
        validateAnswers(answers)

        AssessmentRepository.initialize(context, userId)
        val completed = AssessmentRepository.completeAssessment(answers)
        EyeCareDataStore.initializeForUser(context, userId)
        EyeCareDataStore.saveRiskLevel(completed.riskLevel.name)

        repository.upsertDailyRecord(
            date = LocalDate.now().toString(),
            riskLevel = completed.riskLevel.name
        )

        EyeCareDataStore.clearPlanCache()
        val plan = if (regeneratePlan) {
            val info = EyeCareDataStore.getCurrentCycleInfo()
            val screenMillis = if (ScreenTimeTracker.isPermissionGranted(context)) {
                ScreenTimeTracker.getTodayScreenTime(context)
            } else {
                0L
            }
            TaskGenerator.generate(completed.dimensions, screenMillis, info.cycleNumber)
                .also { EyeCareDataStore.savePlan(it, info.cycleNumber) }
        } else {
            emptyList()
        }

        return CompleteAssessmentOutcome(completed, plan)
    }

    suspend fun clear(userId: String) {
        AssessmentRepository.initialize(context, userId)
        AssessmentRepository.clearForUserSwitch()
        EyeCareDataStore.initializeForUser(context, userId)
        EyeCareDataStore.clearPlanCache()
    }

    private fun validateAnswers(answers: Map<Int, Int>) {
        val questionIds = AssessmentScoring.questions.map { it.id }.toSet()
        require(answers.keys == questionIds) { "Assessment requires answers for all six questions." }
        answers.forEach { (questionId, answerIndex) ->
            require(answerIndex in 0..3) {
                "Invalid answer index $answerIndex for question $questionId."
            }
        }
    }
}
