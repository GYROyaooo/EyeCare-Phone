package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.util.TimerAlarmIdentity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimerAlarmIdentityTest {

    @Test
    fun `request code is stable for same user and timer`() {
        val first = TimerAlarmIdentity.requestCode("user-a", "timer-a")
        val second = TimerAlarmIdentity.requestCode("user-a", "timer-a")
        assertEquals(first, second)
        assertTrue(first >= 0)
    }

    @Test
    fun `request code differs for unrelated timers where practical`() {
        val first = TimerAlarmIdentity.requestCode("user-a", "timer-a")
        val second = TimerAlarmIdentity.requestCode("user-b", "timer-b")
        assertNotEquals(first, second)
    }
}
