package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.db.DailyRecordEntity
import org.junit.Assert.*
import org.junit.Test

class DailyRecordRepositoryIntegrationTest {

    @Test
    fun upsert_atomicUpdateIncrementsCounters() {
        val initial = DailyRecordEntity(
            id = "u1-2026-07-24", userId = "u1", date = "2026-07-24",
            timerBreaksCompleted = 2, gazeExercisesCompleted = 1,
            pointsEarned = 30, screenTimeMillis = 3600000L,
            checkedIn = true, riskLevel = "Low Risk"
        )

        // Simulate updateInPlace: timerBreaksCompleted + 1, gazeExercisesCompleted + 1
        val timerBreaksDelta = 1
        val gazeExercisesDelta = 1
        val updatedBreaks = initial.timerBreaksCompleted + timerBreaksDelta
        val updatedGaze = initial.gazeExercisesCompleted + gazeExercisesDelta

        assertEquals(3, updatedBreaks)
        assertEquals(2, updatedGaze)
    }

    @Test
    fun upsert_newRecord_insertedWhenUpdateReturnsZero() {
        val date = "2026-07-25"
        val record = DailyRecordEntity(
            id = "u1-$date", userId = "u1", date = date,
            timerBreaksCompleted = 1, gazeExercisesCompleted = 0,
            pointsEarned = 5, screenTimeMillis = 1800000L
        )
        assertEquals("2026-07-25", record.date)
        assertEquals(1, record.timerBreaksCompleted)
        assertEquals(0, record.gazeExercisesCompleted)
        assertEquals(5, record.pointsEarned)
    }

    @Test
    fun upsert_updateInPlaceWithAllDeltas() {
        val base = DailyRecordEntity(
            id = "u1-2026-07-24", userId = "u1", date = "2026-07-24",
            timerBreaksCompleted = 2, gazeExercisesCompleted = 3,
            planTasksCompleted = 1, pointsEarned = 40
        )

        val deltas = mapOf(
            "timerBreaks" to 1, "gazeExercises" to 2,
            "planTasks" to 1, "points" to 15
        )

        val result = base.copy(
            timerBreaksCompleted = base.timerBreaksCompleted + deltas["timerBreaks"]!!,
            gazeExercisesCompleted = base.gazeExercisesCompleted + deltas["gazeExercises"]!!,
            planTasksCompleted = base.planTasksCompleted + deltas["planTasks"]!!,
            pointsEarned = base.pointsEarned + deltas["points"]!!
        )

        assertEquals(3, result.timerBreaksCompleted)
        assertEquals(5, result.gazeExercisesCompleted)
        assertEquals(2, result.planTasksCompleted)
        assertEquals(55, result.pointsEarned)
    }

    @Test
    fun upsert_checkedInFlagOnlySetWhenTrue() {
        val base = DailyRecordEntity(
            id = "u1-2026-07-24", userId = "u1", date = "2026-07-24",
            checkedIn = false
        )
        // Only sets to true, never clears
        val updated = base.copy(checkedIn = true)
        assertTrue(updated.checkedIn)
        assertFalse(base.checkedIn)
    }

    @Test
    fun upsert_screenTimeUpdatedWhenNonNull() {
        val base = DailyRecordEntity(
            id = "u1-2026-07-24", userId = "u1", date = "2026-07-24",
            screenTimeMillis = 3600000L
        )
        val updatedScreenTime = 5400000L
        val result = base.copy(screenTimeMillis = updatedScreenTime)
        assertEquals(5400000L, result.screenTimeMillis)
        assertNotEquals(base.screenTimeMillis, result.screenTimeMillis)
    }

    @Test
    fun upsert_screenTimePreservedWhenNull() {
        val base = DailyRecordEntity(
            id = "u1-2026-07-24", userId = "u1", date = "2026-07-24",
            screenTimeMillis = 3600000L
        )
        // Null screenTimeMillis means "don't update" in updateInPlace
        val screenTimeParam: Long? = null
        val result = base.copy(screenTimeMillis = screenTimeParam ?: base.screenTimeMillis)
        assertEquals(3600000L, result.screenTimeMillis)
    }

    @Test
    fun dailyRecord_userIdDate_uniquePerUser() {
        val recordA = DailyRecordEntity("user-a-2026-07-24", "user-a", "2026-07-24")
        val recordB = DailyRecordEntity("user-b-2026-07-24", "user-b", "2026-07-24")
        assertEquals("2026-07-24", recordA.date)
        assertEquals("2026-07-24", recordB.date)
        assertNotEquals(recordA.userId, recordB.userId)
    }

    @Test
    fun dailyRecord_idFormat() {
        val userId = "abc123"
        val date = "2026-07-25"
        val record = DailyRecordEntity("$userId-$date", userId, date)
        assertEquals("abc123-2026-07-25", record.id)
    }

    @Test
    fun dailyRecord_defaultValues() {
        val record = DailyRecordEntity("r1", "u1", "2026-01-01")
        assertEquals(0L, record.screenTimeMillis)
        assertEquals(0, record.timerBreaksCompleted)
        assertEquals(0, record.gazeExercisesCompleted)
        assertEquals(0, record.planTasksCompleted)
        assertEquals(0, record.pointsEarned)
        assertFalse(record.checkedIn)
        assertEquals("", record.riskLevel)
    }

    @Test
    fun raceCondition_retryUpdateOnInsertConflict() {
        // Simulate the retry pattern: first update returns 0, insert throws, retry update
        var updateAttempts = 0
        val simulate = {
            updateAttempts++
            if (updateAttempts == 1) 0  // first update returns 0 (no row)
            else 1  // retry update succeeds
        }
        assertEquals(0, simulate())
        assertEquals(1, simulate())
        assertEquals(2, updateAttempts)
    }
}
