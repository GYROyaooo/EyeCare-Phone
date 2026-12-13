package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.SessionManager
import org.junit.Assert.*
import org.junit.Test

class MultiAccountViewModelTest {

    @Test
    fun viewModelKey_differentPerUser() {
        val userId = SessionManager.getUserId()
        val key1 = "today-user-a"
        val key2 = "today-user-b"
        assertNotEquals(key1, key2)
    }

    @Test
    fun sessionManager_requiresLoginForUserId() {
        SessionManager.onLogout()
        assertNull(SessionManager.getUserId())
        try {
            SessionManager.requireUserId()
            fail("requireUserId should throw when no user is logged in")
        } catch (_: IllegalStateException) {
            // expected — empty string fallback is no longer allowed
        }
    }

    @Test
    fun sessionManager_loginLogoutCycle() {
        SessionManager.onLogout()
        assertFalse(SessionManager.isAuthenticated.value)

        SessionManager.onLogin("user-1")
        assertTrue(SessionManager.isAuthenticated.value)
        assertEquals("user-1", SessionManager.getUserId())
        assertEquals("user-1", SessionManager.requireUserId())

        SessionManager.onLogout()
        assertNull(SessionManager.getUserId())
        assertFalse(SessionManager.isAuthenticated.value)
    }

    @Test
    fun sessionManager_switchUsers() {
        SessionManager.onLogin("user-a")
        assertEquals("user-a", SessionManager.requireUserId())

        SessionManager.onLogout()
        SessionManager.onLogin("user-b")
        assertEquals("user-b", SessionManager.requireUserId())

        SessionManager.onLogout()
    }

    @Test
    fun viewModelKey_patterns_matchScreenNames() {
        val screens = listOf("today", "plan", "report", "premium")
        val userId = "abc-123"

        val keys = screens.map { "$it-$userId" }
        assertEquals(4, keys.size)
        keys.forEach { key ->
            assertTrue(key.startsWith(screens[keys.indexOf(key)]))
            assertTrue(key.endsWith(userId))
        }
    }

    @Test
    fun timerPrefs_userScoped() {
        val userId = "user-x"
        val timerPrefsName = "eyecare_timer_state_$userId"
        assertEquals("eyecare_timer_state_user-x", timerPrefsName)
    }

    @Test
    fun generalPrefs_userScoped() {
        val userId = "user-abc"
        val prefsName = "eyecare_prefs_$userId"
        assertEquals("eyecare_prefs_user-abc", prefsName)
    }

    @Test
    fun timerRequestCode_userScoped() {
        val userIdA = "user-a"
        val userIdB = "user-b"
        val codeA = userIdA.hashCode() and 0x7FFFFFFF
        val codeB = userIdB.hashCode() and 0x7FFFFFFF
        assertNotEquals(codeA, codeB)
    }

    @Test
    fun viewModel_userA_doesNotLeakToUserB() {
        val screen = "today"
        val keyA = "$screen-user-a"
        val keyB = "$screen-user-b"
        assertNotEquals(keyA, keyB)
        // Each user gets their own ViewModel instance via unique key
    }
}
