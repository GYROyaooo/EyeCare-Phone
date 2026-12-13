package com.gyroyaooo.eyecare.data

import android.content.Context
import androidx.room.withTransaction
import com.gyroyaooo.eyecare.data.db.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

sealed interface TaskCompletionResult {
    data class Success(val pointsAwarded: Int, val taskReference: String) : TaskCompletionResult
    data object AlreadyCompleted : TaskCompletionResult
    data class Failure(val message: String) : TaskCompletionResult
}

sealed interface RedemptionResult {
    data class Success(val pointsDeducted: Int, val entitlement: EntitlementEntity) : RedemptionResult
    data object InsufficientBalance : RedemptionResult
    data object AlreadyOwned : RedemptionResult
    data object PreviewUnavailable : RedemptionResult
    data class Failure(val message: String) : RedemptionResult
}

class EyeCareRepository(private val context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val assessmentDao = db.assessmentResultDao()
    private val pointsDao = db.pointTransactionDao()
    private val dailyDao = db.dailyRecordDao()
    private val taskDao = db.taskCompletionDao()
    private val entitlementDao = db.entitlementDao()

    private fun requireUserId(): String = SessionManager.requireUserId()

    // ── Local day helpers ──

    private fun todayDate(): String = LocalDate.now().toString()

    private fun dayBoundaries(localDate: LocalDate): Pair<Long, Long> {
        val zone = ZoneId.systemDefault()
        val start = localDate.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = localDate.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return start to end
    }

    // ── Assessment ──

    suspend fun getLatestAssessment(): AssessmentResultEntity? {
        return assessmentDao.getLatest(requireUserId())
    }

    fun observeAssessments(): Flow<List<AssessmentResultEntity>> {
        return assessmentDao.observeAll(requireUserId())
    }

    suspend fun saveAssessment(
        nightUsageScore: Int,
        prolongedSessionScore: Int,
        discomfortScore: Int,
        environmentScore: Int,
        overallScore: Int,
        riskLevel: String,
        answersJson: String
    ) {
        assessmentDao.insert(AssessmentResultEntity(
            id = UUID.randomUUID().toString(),
            userId = requireUserId(),
            nightUsageScore = nightUsageScore,
            prolongedSessionScore = prolongedSessionScore,
            discomfortScore = discomfortScore,
            environmentScore = environmentScore,
            overallScore = overallScore,
            riskLevel = riskLevel,
            answersJson = answersJson,
            assessmentVersion = 1,
            completedAt = System.currentTimeMillis()
        ))
    }

    // ── Points ──

    suspend fun getPointsBalance(): Int = pointsDao.getBalance(requireUserId())

    suspend fun getTotalEarned(): Int = pointsDao.getTotalEarned(requireUserId())

    suspend fun getTotalRedeemed(): Int = pointsDao.getTotalRedeemed(requireUserId())

    fun observeBalance(): Flow<Int> = pointsDao.observeBalance(requireUserId())

    fun observeTotalEarned(): Flow<Int> = pointsDao.observeTotalEarned(requireUserId())

    fun observeTotalRedeemed(): Flow<Int> = pointsDao.observeTotalRedeemed(requireUserId())

    suspend fun getTodayPointsEarned(): Int {
        val today = LocalDate.now()
        val (start, end) = dayBoundaries(today)
        return pointsDao.getTodayEarned(requireUserId(), start, end)
    }

    /**
     * Award points using a single Room @Transaction.
     * Daily cap check and insert are atomic — no race between read and write.
     * Returns the actual amount awarded (0 if duplicate or cap reached).
     */
    suspend fun awardPoints(
        amount: Int,
        reason: String,
        referenceId: String,
        dailyCap: Int = 150
    ): Int {
        val userId = requireUserId()
        if (amount <= 0) return 0
        if (referenceId.isBlank()) return 0

        val today = LocalDate.now()
        val (start, end) = dayBoundaries(today)

        val tx = PointTransactionEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            amount = amount,
            reason = reason,
            createdAt = System.currentTimeMillis(),
            referenceId = referenceId
        )
        return pointsDao.awardPointsTransactional(tx, userId, start, end, dailyCap)
    }

    /**
     * Deduct points. Balance check precedes insert.
     * Unique referenceId index on positive transactions prevents duplicate awards;
     * deductions use unique IDs so no conflict risk.
     * Returns true if deduction succeeded.
     */
    suspend fun deductPoints(amount: Int, reason: String): Boolean {
        val userId = requireUserId()
        if (amount <= 0) return false
        val balance = pointsDao.getBalance(userId)
        if (balance < amount) return false
        val tx = PointTransactionEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            amount = -amount,
            reason = reason,
            createdAt = System.currentTimeMillis()
        )
        pointsDao.insert(tx)
        return true
    }

    suspend fun isDuplicateReward(referenceId: String): Boolean {
        return pointsDao.countByReference(requireUserId(), referenceId) > 0
    }

    fun observePointsBalance(): Flow<List<PointTransactionEntity>> {
        return pointsDao.observeAll(requireUserId())
    }

    // ── Daily Records ──

    suspend fun getDailyRecord(date: String): DailyRecordEntity? {
        return dailyDao.getByDate(requireUserId(), date)
    }

    suspend fun getAllDailyRecords(): List<DailyRecordEntity> {
        return dailyDao.getAll(requireUserId())
    }

    fun observeDailyRecords(): Flow<List<DailyRecordEntity>> {
        return dailyDao.observeAllForUser(requireUserId())
    }

    suspend fun getDailyRecordsInRange(from: String, to: String): List<DailyRecordEntity> {
        return dailyDao.getRange(requireUserId(), from, to)
    }

    /**
     * Atomic upsert using INSERT OR IGNORE + UPDATE in a single DAO @Transaction.
     * Concurrent first writes produce exactly one row; all deltas are preserved.
     */
    suspend fun upsertDailyRecord(
        date: String,
        screenTimeMillis: Long? = null,
        screenTimeTracked: Boolean? = null,
        timerBreaksDelta: Int = 0,
        gazeExercisesDelta: Int = 0,
        planTasksDelta: Int = 0,
        pointsDelta: Int = 0,
        checkedIn: Boolean? = null,
        riskLevel: String? = null
    ) {
        val userId = requireUserId()
        val now = System.currentTimeMillis()
        val checkInFlag = checkedIn ?: false

        val record = DailyRecordEntity(
            id = "$userId-$date",
            userId = userId,
            date = date,
            screenTimeMillis = screenTimeMillis ?: 0L,
            screenTimeTracked = screenTimeTracked ?: false,
            timerBreaksCompleted = 0,
            gazeExercisesCompleted = 0,
            planTasksCompleted = 0,
            pointsEarned = 0,
            checkedIn = false,
            riskLevel = "",
            updatedAt = now
        )

        dailyDao.atomicUpsert(
            record = record,
            userId = userId,
            date = date,
            timerBreaksDelta = timerBreaksDelta,
            gazeExercisesDelta = gazeExercisesDelta,
            planTasksDelta = planTasksDelta,
            pointsDelta = pointsDelta,
            checkedIn = checkInFlag,
            screenTimeMillis = screenTimeMillis,
            screenTimeTracked = screenTimeTracked,
            riskLevel = riskLevel,
            updatedAt = now
        )
    }

    suspend fun saveDailyRecord(record: DailyRecordEntity) {
        dailyDao.insert(record)
    }

    // ── Task Completions ──

    suspend fun getTodayTaskCompletions(): List<TaskCompletionEntity> {
        val today = LocalDate.now()
        val (start, end) = dayBoundaries(today)
        return taskDao.getTodayCompletions(requireUserId(), start, end)
    }

    suspend fun getTaskCompletionsForRange(
        userId: String,
        fromDate: String,
        toDate: String
    ): List<TaskCompletionEntity> {
        return taskDao.getByDateRange(userId, fromDate, toDate)
    }

    suspend fun recordTaskCompletion(
        taskType: String,
        taskDescription: String,
        pointsEarned: Int,
        taskReference: String = ""
    ): Boolean {
        val now = System.currentTimeMillis()
        val todayStr = LocalDate.now().toString()
        val rowId = taskDao.insert(TaskCompletionEntity(
            id = UUID.randomUUID().toString(),
            userId = requireUserId(),
            taskType = taskType,
            taskDescription = taskDescription,
            completedAt = now,
            pointsEarned = pointsEarned,
            date = todayStr,
            taskReference = taskReference.ifBlank { "task_$now" }
        ))
        return rowId >= 0
    }

    suspend fun completeTaskAndReward(
        taskId: String,
        taskType: String,
        taskName: String,
        points: Int,
        reason: String,
        date: LocalDate = LocalDate.now(),
        dailyCap: Int = 150
    ): TaskCompletionResult {
        val userId = requireUserId()
        if (taskId.isBlank()) return TaskCompletionResult.Failure("Task id is blank")

        val dateString = date.toString()
        val taskReference = "task:$userId:$dateString:$taskId"
        val (start, end) = dayBoundaries(date)

        return try {
            db.withTransaction {
                val todayEarned = pointsDao.getTodayEarned(userId, start, end)
                val available = (dailyCap - todayEarned).coerceAtLeast(0)
                val actualAward = points.coerceAtMost(available).coerceAtLeast(0)
                val now = System.currentTimeMillis()

                val completionRow = taskDao.insert(
                    TaskCompletionEntity(
                        id = UUID.randomUUID().toString(),
                        userId = userId,
                        taskType = taskType,
                        taskDescription = taskName,
                        completedAt = now,
                        pointsEarned = actualAward,
                        date = dateString,
                        taskReference = taskReference
                    )
                )
                if (completionRow < 0) return@withTransaction TaskCompletionResult.AlreadyCompleted

                if (actualAward > 0) {
                    val pointRow = pointsDao.insert(
                        PointTransactionEntity(
                            id = UUID.randomUUID().toString(),
                            userId = userId,
                            amount = actualAward,
                            reason = reason,
                            createdAt = now,
                            referenceId = taskReference
                        )
                    )
                    check(pointRow >= 0) { "Point transaction conflict for $taskReference" }
                }

                dailyDao.atomicUpsert(
                    record = DailyRecordEntity(id = "$userId-$dateString", userId = userId, date = dateString),
                    userId = userId,
                    date = dateString,
                    timerBreaksDelta = 0,
                    gazeExercisesDelta = 0,
                    planTasksDelta = 1,
                    pointsDelta = actualAward,
                    checkedIn = false,
                    screenTimeMillis = null,
                    screenTimeTracked = null,
                    riskLevel = null,
                    updatedAt = now
                )

                TaskCompletionResult.Success(actualAward, taskReference)
            }
        } catch (e: Exception) {
            TaskCompletionResult.Failure(e.message ?: "Task completion failed")
        }
    }

    // ── Entitlement ──

    suspend fun getEntitlement(): EntitlementEntity? {
        return entitlementDao.getActive(requireUserId())
    }

    suspend fun getActiveEntitlements(): List<EntitlementEntity> {
        return entitlementDao.getAllActive(requireUserId())
    }

    suspend fun getEntitlementForProduct(productId: String): EntitlementEntity? {
        return entitlementDao.getByProduct(requireUserId(), productId)
    }

    suspend fun setEntitlement(entitlement: EntitlementEntity) {
        entitlementDao.insert(entitlement)
    }

    // ── Deletion ──

    suspend fun redeemReward(
        productId: String,
        pointsCost: Int,
        previewOnly: Boolean,
        source: String = "POINTS"
    ): RedemptionResult {
        val userId = requireUserId()
        if (previewOnly) return RedemptionResult.PreviewUnavailable
        if (pointsCost <= 0) return RedemptionResult.Failure("Invalid points cost")

        return try {
            db.withTransaction {
                val existing = entitlementDao.getByProduct(userId, productId)
                if (existing != null && existing.status == "ACTIVE") {
                    return@withTransaction RedemptionResult.AlreadyOwned
                }
                val balance = pointsDao.getBalance(userId)
                if (balance < pointsCost) {
                    return@withTransaction RedemptionResult.InsufficientBalance
                }

                val now = System.currentTimeMillis()
                val pointRow = pointsDao.insert(
                    PointTransactionEntity(
                        id = UUID.randomUUID().toString(),
                        userId = userId,
                        amount = -pointsCost,
                        reason = "reward_redemption",
                        createdAt = now,
                        referenceId = "redeem:$userId:$productId"
                    )
                )
                check(pointRow >= 0) { "Redemption point transaction conflict" }

                val entitlement = EntitlementEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    productId = productId,
                    status = "ACTIVE",
                    startedAt = now,
                    source = source
                )
                val entitlementRow = entitlementDao.insert(entitlement)
                if (entitlementRow < 0) {
                    throw IllegalStateException("Entitlement already exists")
                }
                RedemptionResult.Success(pointsCost, entitlement)
            }
        } catch (e: Exception) {
            RedemptionResult.Failure(e.message ?: "Redemption failed")
        }
    }

    suspend fun deleteAllUserData(userId: String) {
        assessmentDao.deleteAllForUser(userId)
        pointsDao.deleteAllForUser(userId)
        dailyDao.deleteAllForUser(userId)
        taskDao.deleteAllForUser(userId)
        entitlementDao.deleteAllForUser(userId)
    }

    // ── Point migration from legacy SharedPreferences ──

    /**
     * One-time migration: reads legacy preference point balance and creates a
     * corresponding Room transaction. Does nothing if already migrated.
     */
    suspend fun migrateLegacyPoints(userId: String, legacyBalance: Int) {
        val prefs = context.getSharedPreferences("eyecare_prefs_$userId", Context.MODE_PRIVATE)
        val migrated = prefs.getBoolean("points_migrated_to_room", false)
        if (migrated || legacyBalance <= 0) return

        val tx = PointTransactionEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            amount = legacyBalance,
            reason = "legacy_migration",
            createdAt = System.currentTimeMillis(),
            referenceId = "migration_$userId"
        )
        pointsDao.insert(tx)
        prefs.edit().putBoolean("points_migrated_to_room", true).apply()
        // Remove legacy points key so it's never read again
        prefs.edit().remove("points_balance").apply()
    }
}
