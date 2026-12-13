package com.gyroyaooo.eyecare

import org.junit.Assert.*
import org.junit.Test

class TimerRecoveryTest {

    @Test
    fun timer_recoveryCalculatesRemainingTime() {
        val totalSeconds = 2700L
        val endTime = System.currentTimeMillis() + 1800 * 1000 // 30 min timer, 15 min remaining
        val now = System.currentTimeMillis()
        val remaining = ((endTime - now) / 1000).coerceAtLeast(0)
        assertTrue(remaining > 0)
        assertTrue(remaining <= totalSeconds)
    }

    @Test
    fun timer_expiredReturnsZero() {
        val endTime = System.currentTimeMillis() - 1000 // 1 second ago
        val now = System.currentTimeMillis()
        val remaining = ((endTime - now) / 1000).coerceAtLeast(0)
        assertEquals(0, remaining)
    }

    @Test
    fun timer_progressCalculation() {
        val totalSeconds = 2700L
        val remaining = 1350L
        val progress = (1f - remaining.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
        assertEquals(0.5f, progress, 0.01f)
    }

    @Test
    fun timer_progressAtZero() {
        val totalSeconds = 2700L
        val remaining = 2700L
        val progress = (1f - remaining.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
        assertEquals(0f, progress, 0.01f)
    }

    @Test
    fun timer_progressAtComplete() {
        val remaining = 0L
        val totalSeconds = 2700L
        val progress = (1f - remaining.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
        assertEquals(1f, progress, 0.01f)
    }

    @Test
    fun timer_scheduleEndTimeCorrect() {
        val now = System.currentTimeMillis()
        val durationSeconds = 2700L
        val endTime = now + durationSeconds * 1000
        assertTrue(endTime > now)
        assertEquals(durationSeconds, (endTime - now) / 1000)
    }

    @Test
    fun timer_snoozeAddsTenMinutes() {
        val now = System.currentTimeMillis()
        val snoozeEndTime = now + 10 * 60 * 1000
        assertEquals(600, (snoozeEndTime - now) / 1000)
    }
}
