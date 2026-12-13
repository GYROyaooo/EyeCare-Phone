package com.gyroyaooo.eyecare.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        AssessmentResultEntity::class,
        PointTransactionEntity::class,
        DailyRecordEntity::class,
        TaskCompletionEntity::class,
        EntitlementEntity::class
    ],
    version = 5,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun assessmentResultDao(): AssessmentResultDao
    abstract fun pointTransactionDao(): PointTransactionDao
    abstract fun dailyRecordDao(): DailyRecordDao
    abstract fun taskCompletionDao(): TaskCompletionDao
    abstract fun entitlementDao(): EntitlementDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS daily_records_new (
                        id TEXT NOT NULL,
                        userId TEXT NOT NULL,
                        date TEXT NOT NULL,
                        screenTimeMillis INTEGER NOT NULL,
                        timerBreaksCompleted INTEGER NOT NULL,
                        gazeExercisesCompleted INTEGER NOT NULL,
                        planTasksCompleted INTEGER NOT NULL,
                        pointsEarned INTEGER NOT NULL,
                        checkedIn INTEGER NOT NULL,
                        riskLevel TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                """)
                database.execSQL("""
                    INSERT INTO daily_records_new (
                        id, userId, date, screenTimeMillis, timerBreaksCompleted,
                        gazeExercisesCompleted, planTasksCompleted, pointsEarned,
                        checkedIn, riskLevel, createdAt, updatedAt
                    )
                    SELECT
                        id, userId, date, screenTimeMillis, breaksCompleted,
                        gazeCount, 0, points, checkIn, riskLevel, createdAt, 0
                    FROM daily_records
                """)
                database.execSQL("DROP TABLE daily_records")
                database.execSQL("ALTER TABLE daily_records_new RENAME TO daily_records")

                database.execSQL("""
                    CREATE UNIQUE INDEX IF NOT EXISTS index_daily_records_userId_date
                    ON daily_records (userId, date)
                """)
                database.execSQL("CREATE INDEX IF NOT EXISTS index_daily_records_userId ON daily_records (userId)")

                // Ensure indexes declared in v1 entities exist (Room may not have created them in v1 schema)
                database.execSQL("CREATE INDEX IF NOT EXISTS index_assessment_results_userId ON assessment_results (userId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_point_transactions_userId ON point_transactions (userId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_point_transactions_referenceId ON point_transactions (referenceId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_task_completions_userId ON task_completions (userId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_entitlements_userId ON entitlements (userId)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Deduplication rule: for duplicate same-user non-null references,
                // preserve the earliest row by createdAt then id and remove later
                // duplicate reward records before creating the unique index.
                database.execSQL("""
                    DELETE FROM point_transactions
                    WHERE referenceId IS NOT NULL
                      AND EXISTS (
                        SELECT 1
                        FROM point_transactions AS kept
                        WHERE kept.userId = point_transactions.userId
                          AND kept.referenceId = point_transactions.referenceId
                          AND (
                            kept.createdAt < point_transactions.createdAt
                            OR (kept.createdAt = point_transactions.createdAt AND kept.id < point_transactions.id)
                          )
                      )
                """)
                // Remove the legacy single-column index created in v1/v2 schema before
                // adding the composite unique index that replaces it.
                database.execSQL("DROP INDEX IF EXISTS index_point_transactions_referenceId")
                database.execSQL("""
                    CREATE UNIQUE INDEX IF NOT EXISTS index_point_transactions_userId_referenceId
                    ON point_transactions (userId, referenceId)
                """)
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE daily_records ADD COLUMN screenTimeTracked INTEGER NOT NULL DEFAULT 0")
                // Conservative legacy rule: positive screen time was tracked;
                // zero could mean permission unavailable or no refresh, so it
                // remains untracked unless new code records a tracked zero.
                database.execSQL("UPDATE daily_records SET screenTimeTracked = 1 WHERE screenTimeMillis > 0")
                database.execSQL("""
                    DELETE FROM entitlements
                    WHERE EXISTS (
                        SELECT 1
                        FROM entitlements AS kept
                        WHERE kept.userId = entitlements.userId
                          AND kept.productId = entitlements.productId
                          AND (
                            COALESCE(kept.startedAt, kept.createdAt) > COALESCE(entitlements.startedAt, entitlements.createdAt)
                            OR (
                                COALESCE(kept.startedAt, kept.createdAt) = COALESCE(entitlements.startedAt, entitlements.createdAt)
                                AND kept.id < entitlements.id
                            )
                          )
                    )
                """)
                database.execSQL("""
                    CREATE UNIQUE INDEX IF NOT EXISTS index_entitlements_userId_productId
                    ON entitlements (userId, productId)
                """)
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Safe table-copy migration: preserves every legacy task record.
                // v3 table has 7 columns (no date, no taskReference).
                // v4 adds date (derived from completedAt) and taskReference (derived from id).

                // 1. Create new table with full v4 schema
                database.execSQL("""
                    CREATE TABLE task_completions_new (
                        id TEXT NOT NULL PRIMARY KEY,
                        userId TEXT NOT NULL,
                        taskType TEXT NOT NULL,
                        taskDescription TEXT NOT NULL,
                        completedAt INTEGER NOT NULL,
                        pointsEarned INTEGER NOT NULL,
                        date TEXT NOT NULL,
                        taskReference TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                """)

                // 2. Copy all legacy rows with derived date and unique taskReference.
                //    completedAt is epoch millis; divide by 1000 for SQLite unixepoch.
                //    'legacy_' prefix ensures every old row gets a unique, non-empty reference.
                database.execSQL("""
                    INSERT INTO task_completions_new
                        (id, userId, taskType, taskDescription, completedAt,
                         pointsEarned, date, taskReference, createdAt)
                    SELECT
                        id, userId, taskType, taskDescription, completedAt,
                        pointsEarned,
                        date(completedAt / 1000, 'unixepoch', 'localtime'),
                        'legacy_' || id,
                        createdAt
                    FROM task_completions
                """)

                // 3. Drop the old table and rename the new one
                database.execSQL("DROP TABLE task_completions")
                database.execSQL("ALTER TABLE task_completions_new RENAME TO task_completions")

                // 4. Recreate indexes
                database.execSQL("""
                    CREATE INDEX IF NOT EXISTS index_task_completions_userId
                    ON task_completions (userId)
                """)
                database.execSQL("""
                    CREATE UNIQUE INDEX IF NOT EXISTS index_task_completions_userId_date_taskReference
                    ON task_completions (userId, date, taskReference)
                """)
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "eyecare_db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        fun reset() {
            INSTANCE?.close()
            INSTANCE = null
        }
    }
}
