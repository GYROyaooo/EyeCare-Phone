package com.gyroyaooo.eyecare.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "assessment_results",
    indices = [Index("userId")]
)
data class AssessmentResultEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val nightUsageScore: Int,
    val prolongedSessionScore: Int,
    val discomfortScore: Int,
    val environmentScore: Int,
    val overallScore: Int,
    val riskLevel: String,
    val answersJson: String,
    val assessmentVersion: Int = 1,
    val completedAt: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "point_transactions",
    indices = [
        Index("userId"),
        Index(value = ["userId", "referenceId"], unique = true)
    ]
)
data class PointTransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val amount: Int,
    val reason: String,
    val createdAt: Long,
    val referenceId: String? = null
)

@Entity(
    tableName = "daily_records",
    indices = [
        Index("userId"),
        Index(value = ["userId", "date"], unique = true)
    ]
)
data class DailyRecordEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val date: String,
    val screenTimeMillis: Long = 0L,
    val timerBreaksCompleted: Int = 0,
    val gazeExercisesCompleted: Int = 0,
    val planTasksCompleted: Int = 0,
    val pointsEarned: Int = 0,
    val checkedIn: Boolean = false,
    val riskLevel: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val screenTimeTracked: Boolean = false
)

@Entity(
    tableName = "task_completions",
    indices = [
        Index("userId"),
        Index(value = ["userId", "date", "taskReference"], unique = true)
    ]
)
data class TaskCompletionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val taskType: String,
    val taskDescription: String,
    val completedAt: Long,
    val pointsEarned: Int = 0,
    val date: String = "",
    val taskReference: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "entitlements",
    indices = [
        Index("userId"),
        Index(value = ["userId", "productId"], unique = true)
    ]
)
data class EntitlementEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val productId: String,
    val status: String, // ACTIVE, EXPIRED, CANCELLED, NONE
    val startedAt: Long? = null,
    val expiresAt: Long? = null,
    val source: String = "NONE", // GOOGLE_PLAY, DEBUG, NONE
    val createdAt: Long = System.currentTimeMillis()
)
