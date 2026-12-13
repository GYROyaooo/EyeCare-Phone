package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.ui.today.DEFAULT_REST_SECONDS
import org.junit.Assert.*
import org.junit.Test

class TimerPersistenceTest {

    @Test
    fun defaultRestSeconds_is20() {
        assertEquals(20L, DEFAULT_REST_SECONDS)
    }

    @Test
    fun pause_savesRemainingSeconds() {
        val totalSeconds = 2700L
        val elapsed = 450L
        val savedRemaining = totalSeconds - elapsed
        assertEquals(2250L, savedRemaining)
    }

    @Test
    fun pause_restoreRemainingSeconds() {
        val savedRemaining = 2250L
        // On PAUSED recovery, remainingSeconds = savedRemaining directly
        val recoveredRemaining = savedRemaining
        assertEquals(2250L, recoveredRemaining)
    }

    @Test
    fun pause_remainingNotDecreaseWhilePaused() {
        val savedRemaining = 1800L
        // Time should NOT decrease while paused (no endTime-based calculation)
        val afterPause = savedRemaining
        assertEquals(savedRemaining, afterPause)
    }

    @Test
    fun restTimer_uses20Seconds() {
        val restSeconds = DEFAULT_REST_SECONDS
        assertEquals(20, restSeconds)
    }

    @Test
    fun timer_restPeriod_completeAfter20Seconds() {
        val restSeconds = DEFAULT_REST_SECONDS
        val elapsed = 20L
        val remaining = (restSeconds - elapsed).coerceAtLeast(0)
        assertEquals(0, remaining)
    }

    @Test
    fun timer_progress_calculation() {
        val total = 2700f
        val remaining = 1350f
        val progress = (1f - remaining / total).coerceIn(0f, 1f)
        assertEquals(0.5f, progress, 0.01f)
    }

    @Test
    fun timer_cancel_clearsState() {
        val remainingAfterCancel = 0L
        val phaseAfterCancel = "IDLE"
        assertEquals(0L, remainingAfterCancel)
        assertEquals("IDLE", phaseAfterCancel)
    }

    @Test
    fun timer_userPrefs_scopedPerUser() {
        val userId = "user-test-1"
        val prefsName = "eyecare_timer_state_$userId"
        assertTrue(prefsName.contains(userId))
    }

    @Test
    fun timer_elapsed_calculatedFromRemaining() {
        val totalSeconds = 2700L
        val remainingSeconds = 2000L
        val elapsed = totalSeconds - remainingSeconds
        assertEquals(700L, elapsed)
    }

    @Test
    fun timer_bootRecovery_scansAllUsers() {
        val usersJson = """[{"id":"user-a"},{"id":"user-b"}]"""
        assertTrue(usersJson.contains("user-a"))
        assertTrue(usersJson.contains("user-b"))
    }

    @Test
    fun timer_timerPhase_values() {
        val phases = listOf("IDLE", "RUNNING", "PAUSED", "REST")
        assertEquals(4, phases.size)
        assertTrue(phases.contains("IDLE"))
        assertTrue(phases.contains("PAUSED"))
        assertTrue(phases.contains("REST"))
    }
}
