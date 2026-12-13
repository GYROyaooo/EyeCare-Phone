package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.*
import org.junit.Test
import org.junit.Assert.*

class PasswordHasherTest {
    @Test
    fun validPasswordVerification() {
        val result = PasswordHasher.hashPassword("testPassword123")
        assertTrue(PasswordHasher.verifyPassword("testPassword123", result.hash, result.salt))
    }

    @Test
    fun invalidPasswordRejection() {
        val result = PasswordHasher.hashPassword("correctPassword")
        assertFalse(PasswordHasher.verifyPassword("wrongPassword", result.hash, result.salt))
    }

    @Test
    fun differentSaltsProduceDifferentHashes() {
        val r1 = PasswordHasher.hashPassword("samePassword")
        val r2 = PasswordHasher.hashPassword("samePassword")
        assertNotEquals(r1.hash, r2.hash)
        assertNotEquals(r1.salt, r2.salt)
    }

    @Test
    fun legacyPlaintextDetection() {
        assertTrue(PasswordHasher.isLegacyPlaintext("0000"))
        assertTrue(PasswordHasher.isLegacyPlaintext("1234"))
        assertFalse(PasswordHasher.isLegacyPlaintext("a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2"))
    }
}
