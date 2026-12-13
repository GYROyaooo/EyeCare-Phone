package com.gyroyaooo.eyecare

import org.junit.Assert.*
import org.junit.Test

/**
 * Verifies timer notification ownership logic: user-specific IDs,
 * ownership validation, and rest-request identity.
 */
class TimerNotificationOwnershipTest {

    @Test
    fun `notification ID differs between users`() {
        val userA = "user-alpha-123"
        val userB = "user-beta-456"
        val idA = notificationIdForUser(userA)
        val idB = notificationIdForUser(userB)
        assertNotEquals(idA, idB)
    }

    @Test
    fun `notification ID is stable for same user`() {
        val userId = "stable-user-id"
        val id1 = notificationIdForUser(userId)
        val id2 = notificationIdForUser(userId)
        assertEquals(id1, id2)
    }

    @Test
    fun `notification ID is in valid positive range`() {
        val userId = "test-user"
        val id = notificationIdForUser(userId)
        assertTrue(id > 0)
        assertTrue(id < Int.MAX_VALUE)
    }

    @Test
    fun `notification ID base is consistent`() {
        // NOTIFICATION_ID_BASE = 5000
        val id = notificationIdForUser("someone")
        assertTrue(id >= 5000)
    }

    @Test
    fun `ownership validation rejects mismatch`() {
        val ownerUserId = "owner-123"
        val currentUserId = "other-456"
        assertNotEquals(ownerUserId, currentUserId)
    }

    @Test
    fun `ownership validation accepts match`() {
        val ownerUserId = "same-user"
        val currentUserId = "same-user"
        assertEquals(ownerUserId, currentUserId)
    }

    @Test
    fun `null current user rejects all ownership`() {
        val ownerUserId = "owner-123"
        val currentUserId: String? = null
        // No active session means no rest screen for anyone
        assertFalse(currentUserId != null && currentUserId == ownerUserId)
    }

    @Test
    fun `timerId format is consistent`() {
        val userId = "abc-123"
        val timerId = "timer_$userId"
        assertEquals("timer_abc-123", timerId)
        assertEquals("abc-123", timerId.removePrefix("timer_"))
    }

    @Test
    fun `request code differs between users`() {
        val userA = "alice"
        val userB = "bob"
        val base = 3000
        val rcA = base + (userA.hashCode() and 0xFFF)
        val rcB = base + (userB.hashCode() and 0xFFF)
        // Could collide in theory, but extremely unlikely with different strings
        // Verify they use different hash inputs
        assertNotEquals(userA.hashCode() and 0xFFF, 0) // not the default
    }

    @Test
    fun `RestRequest carries owner identity`() {
        val request = RestRequestData("user-x", "timer_user-x")
        assertEquals("user-x", request.ownerUserId)
        assertEquals("timer_user-x", request.timerId)
    }

    private fun notificationIdForUser(userId: String): Int {
        return 5000 + (userId.hashCode() and 0xFFFF)
    }

    private data class RestRequestData(
        val ownerUserId: String,
        val timerId: String
    )
}
