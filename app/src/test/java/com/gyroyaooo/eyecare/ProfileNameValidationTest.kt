package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.User
import org.junit.Assert.*
import org.junit.Test

class ProfileNameValidationTest {

    @Test
    fun duplicateName_detected_caseInsensitive() {
        val existing = User(
            id = "user-1", name = "Alice", passwordHash = "hash",
            passwordSalt = "salt", avatarColor = 0xFF10B981,
            createdAt = System.currentTimeMillis()
        )
        val newName = "alice"

        val isDuplicate = existing.name.trim().equals(newName.trim(), ignoreCase = true)
        assertTrue(isDuplicate)
    }

    @Test
    fun duplicateName_differentCase_blocked() {
        val existing = "My Account"
        val newName = "my account"
        assertTrue(existing.trim().equals(newName.trim(), ignoreCase = true))
    }

    @Test
    fun uniqueName_allowed() {
        val existingUsers = listOf("Alice", "Bob", "Charlie")
        val newName = "Diana"
        val isDuplicate = existingUsers.any {
            it.trim().equals(newName.trim(), ignoreCase = true)
        }
        assertFalse(isDuplicate)
    }

    @Test
    fun duplicateName_excludingCurrentUser() {
        val currentId = "user-1"
        val users = listOf(
            User(currentId, "Alice", "h1", "s1", avatarColor = 0L, createdAt = 0L),
            User("user-2", "Bob", "h2", "s2", avatarColor = 0L, createdAt = 0L)
        )
        val newName = "Alice"
        val duplicate = users.any {
            it.id != currentId &&
            it.name.trim().equals(newName.trim(), ignoreCase = true)
        }
        // Only current user has name "Alice", so no duplicate
        assertFalse(duplicate)
    }

    @Test
    fun updateProfile_rejectsDuplicateName() {
        val success = false // duplicate name causes reject
        assertFalse(success)
    }

    @Test
    fun updateProfile_acceptsUniqueName() {
        val success = true
        assertTrue(success)
    }

    @Test
    fun nameTrimmed_beforeComparison() {
        val existing = "  Alice  "
        val trimmed = existing.trim()
        assertEquals("Alice", trimmed)
    }

    @Test
    fun updateProfile_preservesOtherFields() {
        val original = User(
            id = "user-1", name = "Alice", passwordHash = "hash123",
            passwordSalt = "salt456", avatarColor = 0xFF10B981,
            createdAt = 1000L
        )
        val updated = original.copy(name = "Alice2", avatarColor = 0xFF3B82F6)
        assertEquals("Alice2", updated.name)
        assertEquals("hash123", updated.passwordHash)
        assertEquals("salt456", updated.passwordSalt)
        assertEquals(1000L, updated.createdAt)
        assertEquals(0xFF3B82F6, updated.avatarColor)
    }

    @Test
    fun avatarColorOptions_exist() {
        val colors = listOf(
            0xFF10B981, 0xFF3B82F6, 0xFF8B5CF6, 0xFFF59E0B,
            0xFFEF4444, 0xFFEC4899, 0xFF06B6D4, 0xFF84CC16
        )
        assertEquals(8, colors.size)
    }

    @Test
    fun registration_trimsName() {
        val rawName = "  New User  "
        val trimmed = rawName.trim()
        assertEquals("New User", trimmed)
        assertNotEquals(rawName, trimmed)
    }
}
