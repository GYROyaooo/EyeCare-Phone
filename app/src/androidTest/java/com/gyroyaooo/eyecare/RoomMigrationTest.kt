package com.gyroyaooo.eyecare

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.gyroyaooo.eyecare.data.db.AppDatabase
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class RoomMigrationTest {

    private val TEST_DB = "migration-test"

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        FrameworkSQLiteOpenHelperFactory()
    )

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        // Ensure no stale test db
        context.deleteDatabase(TEST_DB)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(TEST_DB)
    }

    @Test
    fun migrate1To2_preservesData() {
        // Create DB at version 1
        val dbV1 = helper.createDatabase(TEST_DB, 1).apply {
            execSQL("""
                INSERT INTO daily_records (id, userId, date, screenTimeMillis,
                    gazeCount, breaksCompleted, points, checkIn, riskLevel)
                VALUES ('u1-2026-07-20','u1','2026-07-20',7200000,3,2,65,1,'Low Risk')
            """)
            close()
        }

        // Migrate to version 2
        val dbV2 = helper.runMigrationsAndValidate(
            TEST_DB, 2, true,
            AppDatabase.MIGRATION_1_2
        )

        // Verify column renames
        val cursor = dbV2.query(
            "SELECT * FROM daily_records WHERE id = 'u1-2026-07-20'"
        )
        assertTrue(cursor.moveToFirst())
        val gazeIdx = cursor.getColumnIndex("gazeExercisesCompleted")
        val breaksIdx = cursor.getColumnIndex("timerBreaksCompleted")
        val pointsIdx = cursor.getColumnIndex("pointsEarned")
        val checkinIdx = cursor.getColumnIndex("checkedIn")

        assertTrue(gazeIdx >= 0)
        assertTrue(breaksIdx >= 0)
        assertTrue(pointsIdx >= 0)
        assertTrue(checkinIdx >= 0)

        assertEquals(3, cursor.getInt(gazeIdx))
        assertEquals(2, cursor.getInt(breaksIdx))
        assertEquals(65, cursor.getInt(pointsIdx))
        assertEquals(1, cursor.getInt(checkinIdx))

        // Verify new columns exist with defaults
        val planTasksIdx = cursor.getColumnIndex("planTasksCompleted")
        val updatedAtIdx = cursor.getColumnIndex("updatedAt")
        assertTrue(planTasksIdx >= 0)
        assertTrue(updatedAtIdx >= 0)
        assertEquals(0, cursor.getInt(planTasksIdx))

        cursor.close()
        dbV2.close()
    }

    @Test
    fun migrate1To2_columnRenamesCorrect() {
        val dbV1 = helper.createDatabase(TEST_DB, 1).apply { close() }
        val dbV2 = helper.runMigrationsAndValidate(
            TEST_DB, 2, true,
            AppDatabase.MIGRATION_1_2
        )

        // Verify old column names are gone
        val cursor = dbV2.query("SELECT * FROM daily_records LIMIT 1")
        val oldColumns = listOf("gazeCount", "breaksCompleted", "points", "checkIn")
        oldColumns.forEach { oldCol ->
            assertEquals(-1, cursor.getColumnIndex(oldCol))
        }

        val newColumns = listOf(
            "gazeExercisesCompleted", "timerBreaksCompleted",
            "pointsEarned", "checkedIn", "planTasksCompleted", "updatedAt"
        )
        newColumns.forEach { newCol ->
            assertTrue("Column $newCol should exist", cursor.getColumnIndex(newCol) >= 0)
        }

        cursor.close()
        dbV2.close()
    }

    @Test
    fun migrate2To3_addsUniqueIndex() {
        val dbV2 = helper.createDatabase(TEST_DB, 2).apply {
            execSQL("""
                INSERT INTO point_transactions (id, userId, amount, reason, createdAt, referenceId)
                VALUES ('pt1','u1',30,'test',${System.currentTimeMillis()},'ref-abc')
            """)
            close()
        }

        val dbV3 = helper.runMigrationsAndValidate(
            TEST_DB, 3, true,
            AppDatabase.MIGRATION_1_2,
            AppDatabase.MIGRATION_2_3
        )

        // Verify data survives migration
        val cursor = dbV3.query(
            "SELECT * FROM point_transactions WHERE referenceId = 'ref-abc'"
        )
        assertTrue(cursor.moveToFirst())
        assertEquals(30, cursor.getInt(cursor.getColumnIndexOrThrow("amount")))
        cursor.close()

        // Verify unique index prevents duplicate (userId, referenceId)
        try {
            dbV3.execSQL("""
                INSERT INTO point_transactions (id, userId, amount, reason, createdAt, referenceId)
                VALUES ('pt2','u1',40,'test2',${System.currentTimeMillis()},'ref-abc')
            """)
            fail("Should throw UNIQUE constraint violation")
        } catch (_: Exception) {
            // expected
        }

        dbV3.close()
    }

    @Test
    fun migrate1To3_fullPath() {
        val dbV1 = helper.createDatabase(TEST_DB, 1).apply {
            execSQL("""
                INSERT INTO daily_records (id, userId, date, screenTimeMillis,
                    gazeCount, breaksCompleted, points, checkIn, riskLevel)
                VALUES ('u1-2026-07-20','u1','2026-07-20',7200000,3,2,65,1,'Low Risk')
            """)
            execSQL("""
                INSERT INTO point_transactions (id, userId, amount, reason, createdAt, referenceId)
                VALUES ('pt-old','u1',100,'legacy',${System.currentTimeMillis()},'old-ref')
            """)
            close()
        }

        val dbV3 = helper.runMigrationsAndValidate(
            TEST_DB, 3, true,
            AppDatabase.MIGRATION_1_2,
            AppDatabase.MIGRATION_2_3
        )

        // Daily record: verify renamed columns
        val drCursor = dbV3.query(
            "SELECT * FROM daily_records WHERE id = 'u1-2026-07-20'"
        )
        assertTrue(drCursor.moveToFirst())
        assertEquals(3, drCursor.getInt(drCursor.getColumnIndexOrThrow("gazeExercisesCompleted")))
        assertEquals(2, drCursor.getInt(drCursor.getColumnIndexOrThrow("timerBreaksCompleted")))
        assertEquals(65, drCursor.getInt(drCursor.getColumnIndexOrThrow("pointsEarned")))
        drCursor.close()

        // Point transaction: verify data preserved
        val ptCursor = dbV3.query(
            "SELECT * FROM point_transactions WHERE id = 'pt-old'"
        )
        assertTrue(ptCursor.moveToFirst())
        assertEquals(100, ptCursor.getInt(ptCursor.getColumnIndexOrThrow("amount")))
        ptCursor.close()

        dbV3.close()
    }

    @Test
    fun migrate4To5_marksPositiveScreenTimeTrackedAndZeroUntracked() {
        val dbV4 = helper.createDatabase(TEST_DB, 4).apply {
            execSQL("""
                INSERT INTO daily_records (id, userId, date, screenTimeMillis,
                    timerBreaksCompleted, gazeExercisesCompleted, planTasksCompleted,
                    pointsEarned, checkedIn, riskLevel, createdAt, updatedAt)
                VALUES ('u1-2026-07-20','u1','2026-07-20',7200000,2,3,1,65,1,'LOW',1,1)
            """)
            execSQL("""
                INSERT INTO daily_records (id, userId, date, screenTimeMillis,
                    timerBreaksCompleted, gazeExercisesCompleted, planTasksCompleted,
                    pointsEarned, checkedIn, riskLevel, createdAt, updatedAt)
                VALUES ('u1-2026-07-21','u1','2026-07-21',0,0,0,0,0,0,'',1,1)
            """)
            close()
        }

        val dbV5 = helper.runMigrationsAndValidate(
            TEST_DB, 5, true,
            AppDatabase.MIGRATION_4_5
        )

        val positive = dbV5.query("SELECT screenTimeTracked FROM daily_records WHERE id = 'u1-2026-07-20'")
        assertTrue(positive.moveToFirst())
        assertEquals(1, positive.getInt(0))
        positive.close()

        val zero = dbV5.query("SELECT screenTimeTracked FROM daily_records WHERE id = 'u1-2026-07-21'")
        assertTrue(zero.moveToFirst())
        assertEquals(0, zero.getInt(0))
        zero.close()
        dbV5.close()
    }

    @Test
    fun useAppContext() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.gyroyaooo.eyecare", appContext.packageName)
    }
}
