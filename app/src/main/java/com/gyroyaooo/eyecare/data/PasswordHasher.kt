package com.gyroyaooo.eyecare.data

import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class PasswordHash(
    val hash: String,
    val salt: String,
    val algorithmVersion: Int = 1
)

object PasswordHasher {

    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH = 256
    private const val SALT_BYTES = 16
    private const val DELIMITER = ":"

    private val secureRandom = SecureRandom()

    fun hashPassword(password: String): PasswordHash {
        val salt = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(salt)
        val saltHex = bytesToHex(salt)
        val hash = computeHash(password, salt)
        return PasswordHash(
            hash = bytesToHex(hash),
            salt = saltHex,
            algorithmVersion = 1
        )
    }

    fun verifyPassword(password: String, storedHash: String, storedSalt: String): Boolean {
        return try {
            val salt = hexToBytes(storedSalt)
            val computedHash = computeHash(password, salt)
            constantTimeEquals(bytesToHex(computedHash), storedHash)
        } catch (_: Exception) {
            false
        }
    }

    private fun computeHash(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance(ALGORITHM)
        return factory.generateSecret(spec).encoded
    }

    fun isLegacyPlaintext(storedPassword: String): Boolean {
        return storedPassword.length < 32 && !storedPassword.contains(DELIMITER)
    }

    private fun bytesToHex(bytes: ByteArray): String {
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hexToBytes(hex: String): ByteArray {
        return hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var result = 0
        for (i in a.indices) {
            result = result or (a[i].code xor b[i].code)
        }
        return result == 0
    }
}
