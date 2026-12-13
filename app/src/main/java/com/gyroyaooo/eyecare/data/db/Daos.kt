package com.gyroyaooo.eyecare.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AssessmentResultDao {
    @Query("SELECT * FROM assessment_results WHERE userId = :userId ORDER BY completedAt DESC LIMIT 1")
    suspend fun getLatest(userId: String): AssessmentResultEntity?

    @Query("SELECT * FROM assessment_results WHERE userId = :userId ORDER BY completedAt DESC")
    fun observeAll(userId: String): Flow<List<AssessmentResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(result: AssessmentResultEntity)

    @Query("DELETE FROM assessment_results WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}

@Dao
abstract class PointTransactionDao {
    @Query("SELECT COALESCE(SUM(amount), 0) FROM point_transactions WHERE userId = :userId")
    abstract suspend fun getBalance(userId: String): Int

    @Query("SELECT COALESCE(SUM(amount), 0) FROM point_transactions WHERE userId = :userId AND amount > 0 AND createdAt >= :startOfDayMillis AND createdAt < :endOfDayMillis")
    abstract suspend fun getTodayEarned(userId: String, startOfDayMillis: Long, endOfDayMillis: Long): Int

    @Query("SELECT COALESCE(SUM(amount), 0) FROM point_transactions WHERE userId = :userId AND amount > 0")
    abstract suspend fun getTotalEarned(userId: String): Int

    @Query("SELECT COALESCE(SUM(amount), 0) FROM point_transactions WHERE userId = :userId AND amount < 0")
    abstract suspend fun getTotalRedeemed(userId: String): Int

    @Query("SELECT COALESCE(SUM(amount), 0) FROM point_transactions WHERE userId = :userId")
    abstract fun observeBalance(userId: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM point_transactions WHERE userId = :userId AND amount > 0")
    abstract fun observeTotalEarned(userId: String): Flow<Int>

    @Query("SELECT ABS(COALESCE(SUM(amount), 0)) FROM point_transactions WHERE userId = :userId AND amount < 0")
    abstract fun observeTotalRedeemed(userId: String): Flow<Int>

    @Query("SELECT * FROM point_transactions WHERE userId = :userId ORDER BY createdAt DESC")
    abstract fun observeAll(userId: String): Flow<List<PointTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insert(transaction: PointTransactionEntity): Long

    @Query("SELECT COUNT(*) FROM point_transactions WHERE userId = :userId AND referenceId = :referenceId")
    abstract suspend fun countByReference(userId: String, referenceId: String): Int

    @Query("DELETE FROM point_transactions WHERE userId = :userId")
    abstract suspend fun deleteAllForUser(userId: String)

    /**
     * Atomic point award: checks daily cap and inserts in one transaction.
     * Returns the actual amount awarded (0 if cap reached or duplicate).
     */
    @Transaction
    open suspend fun awardPointsTransactional(
        transaction: PointTransactionEntity,
        userId: String,
        startOfDayMillis: Long,
        endOfDayMillis: Long,
        dailyCap: Int = 150
    ): Int {
        if (transaction.amount <= 0) return 0
        val todayEarned = getTodayEarned(userId, startOfDayMillis, endOfDayMillis)
        val available = (dailyCap - todayEarned).coerceAtLeast(0)
        if (available <= 0) return 0
        val awarded = transaction.amount.coerceAtMost(available)
        // Use a copy with the capped amount
        val cappedTx = if (awarded == transaction.amount) transaction
            else transaction.copy(amount = awarded)
        val rowId = insert(cappedTx)
        return if (rowId >= 0) awarded else 0
    }
}

@Dao
abstract class DailyRecordDao {
    @Query("SELECT * FROM daily_records WHERE userId = :userId AND date = :date LIMIT 1")
    abstract suspend fun getByDate(userId: String, date: String): DailyRecordEntity?

    @Query("SELECT * FROM daily_records WHERE userId = :userId ORDER BY date ASC")
    abstract suspend fun getAll(userId: String): List<DailyRecordEntity>

    @Query("SELECT * FROM daily_records WHERE userId = :userId ORDER BY date ASC")
    abstract fun observeAllForUser(userId: String): Flow<List<DailyRecordEntity>>

    @Query("SELECT * FROM daily_records WHERE userId = :userId AND date BETWEEN :from AND :to ORDER BY date ASC")
    abstract suspend fun getRange(userId: String, from: String, to: String): List<DailyRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insert(record: DailyRecordEntity)

    @Query("""
        UPDATE daily_records SET
            timerBreaksCompleted = timerBreaksCompleted + :timerBreaksDelta,
            gazeExercisesCompleted = gazeExercisesCompleted + :gazeExercisesDelta,
            planTasksCompleted = planTasksCompleted + :planTasksDelta,
            pointsEarned = pointsEarned + :pointsDelta,
            checkedIn = CASE WHEN :checkedIn = 1 THEN 1 ELSE checkedIn END,
            screenTimeMillis = CASE WHEN :screenTimeMillis IS NULL THEN screenTimeMillis ELSE :screenTimeMillis END,
            screenTimeTracked = CASE WHEN :screenTimeTracked IS NULL THEN screenTimeTracked ELSE :screenTimeTracked END,
            riskLevel = CASE WHEN :riskLevel IS NULL THEN riskLevel ELSE :riskLevel END,
            updatedAt = :updatedAt
        WHERE userId = :userId AND date = :date
    """)
    abstract suspend fun updateInPlace(
        userId: String,
        date: String,
        timerBreaksDelta: Int,
        gazeExercisesDelta: Int,
        planTasksDelta: Int,
        pointsDelta: Int,
        checkedIn: Boolean,
        screenTimeMillis: Long?,
        screenTimeTracked: Boolean?,
        riskLevel: String?,
        updatedAt: Long
    ): Int

    @Query("DELETE FROM daily_records WHERE userId = :userId")
    abstract suspend fun deleteAllForUser(userId: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertIgnored(record: DailyRecordEntity): Long

    @Transaction
    open suspend fun atomicUpsert(
        record: DailyRecordEntity,
        userId: String,
        date: String,
        timerBreaksDelta: Int,
        gazeExercisesDelta: Int,
        planTasksDelta: Int,
        pointsDelta: Int,
        checkedIn: Boolean,
        screenTimeMillis: Long?,
        screenTimeTracked: Boolean?,
        riskLevel: String?,
        updatedAt: Long
    ) {
        insertIgnored(record)
        updateInPlace(
            userId, date,
            timerBreaksDelta, gazeExercisesDelta, planTasksDelta, pointsDelta,
            checkedIn, screenTimeMillis, screenTimeTracked, riskLevel, updatedAt
        )
    }
}

@Dao
interface TaskCompletionDao {
    @Query("SELECT * FROM task_completions WHERE userId = :userId AND completedAt >= :startOfDayMillis AND completedAt < :endOfDayMillis")
    suspend fun getTodayCompletions(userId: String, startOfDayMillis: Long, endOfDayMillis: Long): List<TaskCompletionEntity>

    @Query("SELECT * FROM task_completions WHERE userId = :userId AND date BETWEEN :fromDate AND :toDate ORDER BY completedAt ASC")
    suspend fun getByDateRange(userId: String, fromDate: String, toDate: String): List<TaskCompletionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(completion: TaskCompletionEntity): Long

    @Query("DELETE FROM task_completions WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}

@Dao
interface EntitlementDao {
    @Query("SELECT * FROM entitlements WHERE userId = :userId ORDER BY startedAt DESC LIMIT 1")
    suspend fun getActive(userId: String): EntitlementEntity?

    @Query("SELECT * FROM entitlements WHERE userId = :userId AND status = 'ACTIVE'")
    suspend fun getAllActive(userId: String): List<EntitlementEntity>

    @Query("SELECT * FROM entitlements WHERE userId = :userId AND productId = :productId LIMIT 1")
    suspend fun getByProduct(userId: String, productId: String): EntitlementEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entitlement: EntitlementEntity): Long

    @Query("DELETE FROM entitlements WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}
