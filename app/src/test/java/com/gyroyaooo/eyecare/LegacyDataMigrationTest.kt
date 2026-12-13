package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.PasswordHasher
import org.junit.Assert.*
import org.junit.Test

class LegacyDataMigrationTest {

    @Test
    fun migration_hashedPasswordHasAllFields() {
        val result = PasswordHasher.hashPassword("test1234")
        // New passwords have separate hash and salt
        assertTrue(result.hash.isNotEmpty())
        assertTrue(result.salt.isNotEmpty())
        assertEquals(1, result.algorithmVersion)
    }

    @Test
    fun migration_hashedPasswordVerifiesCorrectly() {
        val password = "MySecurePassword123"
        val result = PasswordHasher.hashPassword(password)
        assertTrue(PasswordHasher.verifyPassword(password, result.hash, result.salt))
    }

    @Test
    fun migration_hashedPasswordRejectsWrongPassword() {
        val result = PasswordHasher.hashPassword("correct_pass")
        assertFalse(PasswordHasher.verifyPassword("wrong_pass", result.hash, result.salt))
    }

    @Test
    fun migration_emptySalt_indicatesLegacy() {
        assertTrue(PasswordHasher.isLegacyPlaintext("plaintextpassword"))
        assertFalse(PasswordHasher.isLegacyPlaintext("hash:salt"))
    }

    @Test
    fun migration_differentSaltsProduceDifferentHashes() {
        val r1 = PasswordHasher.hashPassword("same_password")
        val r2 = PasswordHasher.hashPassword("same_password")
        assertNotEquals(r1.hash, r2.hash)
        assertNotEquals(r1.salt, r2.salt)
    }

    @Test
    fun migration_consistentVerification() {
        val password = "TestPassword!@#"
        val result = PasswordHasher.hashPassword(password)
        for (i in 1..10) {
            assertTrue("Verification $i failed", PasswordHasher.verifyPassword(password, result.hash, result.salt))
        }
    }
}
