package com.gyroyaooo.eyecare.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

sealed class LoginResult {
    data object SUCCESS : LoginResult()
    data object USER_NOT_FOUND : LoginResult()
    data class WRONG_PIN(val remainingAttempts: Int) : LoginResult()
    data class LOCKED_OUT(val remainingSeconds: Int) : LoginResult()
    data object PASSWORD_RESET_REQUIRED : LoginResult()
}

data class User(
    val id: String,
    val name: String,
    val passwordHash: String,
    val passwordSalt: String,
    val algorithmVersion: Int = 1,
    val avatarColor: Long,
    val createdAt: Long,
    val inviteCode: String = ""
)

object UserManager {

    // NOTE: User credentials (PBKDF2-hashed passwords + salts) are stored in
    // SharedPreferences with MODE_PRIVATE. Backup is disabled in the manifest.
    // For a production app, migrate to EncryptedSharedPreferences (androidx.security).
    private const val USERS_PREFS = "eyecare_users"
    private const val KEY_USERS_JSON = "users_list"
    private const val KEY_CURRENT_USER = "current_user_id"
    private const val KEY_CURRENT_USER_ID = "current_user_id"

    val avatarColors = listOf(
        0xFF10B981, 0xFF3B82F6, 0xFF8B5CF6, 0xFFF59E0B,
        0xFFEF4444, 0xFFEC4899, 0xFF06B6D4, 0xFF84CC16
    )

    val avatarColorOptions: List<Long> get() = avatarColors

    private lateinit var prefs: SharedPreferences
    private var initialized = false

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    fun initialize(context: Context) {
        if (initialized) return
        prefs = context.getSharedPreferences(USERS_PREFS, Context.MODE_PRIVATE)
        initialized = true

        val savedUserId = prefs.getString(KEY_CURRENT_USER, null)
        val users = loadUsers()
        val user = users.find { it.id == savedUserId }
        if (user != null && !requiresPasswordReset(user.id)) {
            _currentUser.value = user
        } else if (user != null) {
            prefs.edit().remove(KEY_CURRENT_USER).apply()
        }
    }

    val isLoggedIn: Boolean get() = _currentUser.value != null

    fun login(userId: String, password: String): LoginResult {
        ensureInit()
        val users = loadUsers()
        val user = users.find { it.id == userId }
            ?: return LoginResult.USER_NOT_FOUND

        if (requiresPasswordReset(userId)) {
            return LoginResult.PASSWORD_RESET_REQUIRED
        }

        val attemptsKey = "pin_attempts_${userId}"
        val lockoutKey = "pin_lockout_${userId}"
        val attempts = prefs.getInt(attemptsKey, 0)
        val lockoutUntil = prefs.getLong(lockoutKey, 0L)
        if (System.currentTimeMillis() < lockoutUntil) {
            val remaining = ((lockoutUntil - System.currentTimeMillis()) / 1000).toInt()
            return LoginResult.LOCKED_OUT(remaining)
        }

        val verified = PasswordHasher.verifyPassword(password, user.passwordHash, user.passwordSalt)

        if (!verified) {
            val newAttempts = attempts + 1
            if (newAttempts >= 3) {
                prefs.edit()
                    .putLong(lockoutKey, System.currentTimeMillis() + 30_000)
                    .putInt(attemptsKey, 0)
                    .apply()
                return LoginResult.LOCKED_OUT(30)
            }
            prefs.edit().putInt(attemptsKey, newAttempts).apply()
            return LoginResult.WRONG_PIN(3 - newAttempts)
        }

        establishAuthenticatedSessionNow(userId)
        prefs.edit()
            .putInt(attemptsKey, 0)
            .putLong(lockoutKey, 0L)
            .apply()
        return LoginResult.SUCCESS
    }

    fun register(name: String, password: String, avatarColor: Long): User {
        ensureInit()
        val hashResult = PasswordHasher.hashPassword(password)
        val user = User(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            passwordHash = hashResult.hash,
            passwordSalt = hashResult.salt,
            algorithmVersion = hashResult.algorithmVersion,
            avatarColor = avatarColor,
            createdAt = System.currentTimeMillis(),
            inviteCode = generateInviteCode()
        )
        val users = loadUsers().toMutableList()
        users.add(user)
        saveUsers(users)

        prefs.edit().putString(KEY_CURRENT_USER, user.id).apply()
        _currentUser.value = user
        return user
    }

    fun logout(context: android.content.Context? = null) {
        ensureInit()
        val userId = _currentUser.value?.id
        _currentUser.value = null
        prefs.edit().remove(KEY_CURRENT_USER).apply()
        // Clean up timer state for the logged-out user
        if (userId != null && context != null) {
            com.gyroyaooo.eyecare.util.TimerScheduler.cleanupUserTimerOnLogout(context, userId)
        }
        SessionManager.onLogout()
    }

    fun clearCurrentUser() {
        ensureInit()
        _currentUser.value = null
        prefs.edit().remove(KEY_CURRENT_USER).apply()
    }

    fun switchUser(userId: String) {
        ensureInit()
        val user = loadUsers().find { it.id == userId } ?: return
        _currentUser.value = user
        prefs.edit().putString(KEY_CURRENT_USER, userId).apply()
    }

    fun updateProfile(name: String, avatarColor: Long): Boolean {
        val current = _currentUser.value ?: return false
        val trimmed = name.trim()
        // Check for duplicate name (case-insensitive, excluding current user)
        val duplicate = loadUsers().any {
            it.id != current.id && it.name.trim().equals(trimmed, ignoreCase = true)
        }
        if (duplicate) return false

        val updated = current.copy(name = trimmed, avatarColor = avatarColor)
        val users = loadUsers().toMutableList()
        val idx = users.indexOfFirst { it.id == current.id }
        if (idx >= 0) {
            users[idx] = updated
            saveUsers(users)
            _currentUser.value = updated
        }
        return true
    }

    fun changePassword(oldPassword: String, newPassword: String): Boolean {
        val current = _currentUser.value ?: return false
        if (!PasswordHasher.verifyPassword(oldPassword, current.passwordHash, current.passwordSalt)) return false
        val hashResult = PasswordHasher.hashPassword(newPassword)
        val updated = current.copy(
            passwordHash = hashResult.hash,
            passwordSalt = hashResult.salt,
            algorithmVersion = hashResult.algorithmVersion
        )
        val users = loadUsers().toMutableList()
        val idx = users.indexOfFirst { it.id == current.id }
        if (idx >= 0) {
            users[idx] = updated
            saveUsers(users)
            _currentUser.value = updated
        }
        return true
    }

    fun deleteUser(userId: String, password: String): Boolean {
        ensureInit()
        val users = loadUsers()
        val user = users.find { it.id == userId } ?: return false
        if (!PasswordHasher.verifyPassword(password, user.passwordHash, user.passwordSalt)) return false

        val updated = users.filter { it.id != userId }
        saveUsers(updated)

        if (_currentUser.value?.id == userId) {
            logout()
        }
        return true
    }

    suspend fun deleteUserData(context: Context, userId: String) {
        // Clear user SharedPreferences
        context.getSharedPreferences("eyecare_prefs_$userId", Context.MODE_PRIVATE)
            .edit().clear().apply()
        // Clear user timer state
        context.getSharedPreferences("eyecare_timer_state_$userId", Context.MODE_PRIVATE)
            .edit().clear().apply()
        // Clear Room database records
        EyeCareRepository(context).deleteAllUserData(userId)
        // Clear in-memory assessment state
        AssessmentRepository.clearForUserSwitch()
    }

    fun getAllUsers(): List<User> = loadUsers()

    fun findUserByInviteCode(code: String): User? {
        if (code.isBlank()) return null
        return loadUsers().find { it.inviteCode.equals(code, ignoreCase = true) }
    }

    fun getCurrentInviteCode(): String {
        val user = _currentUser.value ?: return ""
        if (user.inviteCode.isNotEmpty()) return user.inviteCode
        val code = generateInviteCode()
        val updated = user.copy(inviteCode = code)
        _currentUser.value = updated
        val users = loadUsers().toMutableList()
        val idx = users.indexOfFirst { it.id == user.id }
        if (idx >= 0) { users[idx] = updated; saveUsers(users) }
        return code
    }

    fun getCurrentUserId(): String? = _currentUser.value?.id

    private fun generateInviteCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..8).map { chars.random() }.joinToString("")
    }

    fun migrateLegacyData(context: Context): Boolean {
        ensureInit()
        val legacyPrefs = context.getSharedPreferences("eyecare_prefs", Context.MODE_PRIVATE)
        val hasData = legacyPrefs.contains("points_balance") ||
                legacyPrefs.contains("cycle_start_date") ||
                legacyPrefs.contains("assessment_completed")
        if (!hasData) return false

        // Generate a random password for the migrated account — user must reset
        val randomPassword = (1..16).map {
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789!@#$%".random()
        }.joinToString("")
        val hashResult = PasswordHasher.hashPassword(randomPassword)
        val defaultUser = User(
            id = UUID.randomUUID().toString(),
            name = "My Account",
            passwordHash = hashResult.hash,
            passwordSalt = hashResult.salt,
            algorithmVersion = hashResult.algorithmVersion,
            avatarColor = avatarColors[0],
            createdAt = System.currentTimeMillis(),
            inviteCode = "EYE4LIFE"
        )
        val users = loadUsers().toMutableList()
        users.add(defaultUser)
        saveUsers(users)
        // Mark that this account needs a password reset
        prefs.edit().putBoolean("requires_password_reset_${defaultUser.id}", true).apply()

        val userPrefs = context.getSharedPreferences("eyecare_prefs_${defaultUser.id}", Context.MODE_PRIVATE)
        legacyPrefs.all.entries.forEach { (key, value) ->
            when (value) {
                is String -> userPrefs.edit().putString(key, value as String).apply()
                is Int -> userPrefs.edit().putInt(key, value as Int).apply()
                is Long -> userPrefs.edit().putLong(key, value as Long).apply()
                is Boolean -> userPrefs.edit().putBoolean(key, value as Boolean).apply()
            }
        }
        legacyPrefs.edit().clear().apply()
        return true
    }

    fun findUserByName(name: String): User? {
        ensureInit()
        return loadUsers().find { it.name.equals(name.trim(), ignoreCase = true) }
    }

    fun requiresPasswordReset(userId: String): Boolean {
        return prefs.getBoolean("requires_password_reset_$userId", false)
    }

    fun clearPasswordResetFlag(userId: String) {
        prefs.edit().remove("requires_password_reset_$userId").apply()
    }

    fun resetPassword(userId: String, newPassword: String): Boolean {
        ensureInit()
        val users = loadUsers()
        val user = users.find { it.id == userId } ?: return false
        val hashResult = PasswordHasher.hashPassword(newPassword)
        val updated = user.copy(
            passwordHash = hashResult.hash,
            passwordSalt = hashResult.salt,
            algorithmVersion = hashResult.algorithmVersion
        )
        val updatedUsers = users.toMutableList()
        val idx = updatedUsers.indexOfFirst { it.id == userId }
        if (idx >= 0) {
            updatedUsers[idx] = updated
            saveUsers(updatedUsers)
            if (_currentUser.value?.id == userId) {
                _currentUser.value = updated
            }
            clearPasswordResetFlag(userId)
            return true
        }
        return false
    }

    suspend fun establishAuthenticatedSession(userId: String): Result<User> {
        ensureInit()
        return runCatching { establishAuthenticatedSessionNow(userId) }
    }

    fun removeUserWithoutPassword(userId: String): Boolean {
        ensureInit()
        val users = loadUsers()
        if (users.none { it.id == userId }) return false
        saveUsers(users.filter { it.id != userId })
        prefs.edit()
            .remove("requires_password_reset_$userId")
            .apply()
        if (_currentUser.value?.id == userId) {
            clearCurrentUser()
        }
        return true
    }

    fun migrateLegacyCredentials(): List<String> {
        val users = loadUsers()
        val migrated = mutableListOf<String>()
        val updatedUsers = users.map { user ->
            if (PasswordHasher.isLegacyPlaintext(user.passwordHash)) {
                val hashResult = PasswordHasher.hashPassword(user.passwordHash)
                migrated.add(user.id)
                user.copy(
                    passwordHash = hashResult.hash,
                    passwordSalt = hashResult.salt,
                    algorithmVersion = hashResult.algorithmVersion
                )
            } else {
                user
            }
        }
        if (migrated.isNotEmpty()) {
            saveUsers(updatedUsers)
        }
        return migrated
    }

    private fun loadUsers(): List<User> {
        val json = prefs.getString(KEY_USERS_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                val rawPin = obj.optString("pin", "")
                val (hash, salt, algoVer) = if (rawPin.isNotEmpty() && !rawPin.contains(":")) {
                    val hr = PasswordHasher.hashPassword(rawPin)
                    Triple(hr.hash, hr.salt, hr.algorithmVersion)
                } else {
                    Triple(
                        obj.optString("passwordHash", rawPin),
                        obj.optString("passwordSalt", ""),
                        obj.optInt("algorithmVersion", 1)
                    )
                }
                User(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    passwordHash = hash,
                    passwordSalt = salt,
                    algorithmVersion = algoVer,
                    avatarColor = obj.getLong("avatarColor"),
                    createdAt = obj.getLong("createdAt"),
                    inviteCode = obj.optString("inviteCode", "")
                )
            }
        } catch (e: Exception) {
            Log.e("UserManager", "Failed to load users from prefs", e)
            emptyList()
        }
    }

    private fun saveUsers(users: List<User>) {
        val arr = JSONArray()
        users.forEach { u ->
            arr.put(JSONObject().apply {
                put("id", u.id)
                put("name", u.name)
                put("passwordHash", u.passwordHash)
                put("passwordSalt", u.passwordSalt)
                put("algorithmVersion", u.algorithmVersion)
                put("avatarColor", u.avatarColor)
                put("createdAt", u.createdAt)
                put("inviteCode", u.inviteCode)
            })
        }
        prefs.edit().putString(KEY_USERS_JSON, arr.toString()).apply()
    }

    private fun ensureInit() {
        if (!initialized) throw IllegalStateException("UserManager not initialized")
    }

    private fun establishAuthenticatedSessionNow(userId: String): User {
        val user = loadUsers().find { it.id == userId }
            ?: throw IllegalStateException("User not found")
        check(!requiresPasswordReset(userId)) { "Password reset is still required" }
        _currentUser.value = user
        prefs.edit().putString(KEY_CURRENT_USER, userId).apply()
        SessionManager.onLogin(userId)
        return user
    }
}
