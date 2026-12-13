package com.gyroyaooo.eyecare.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.preferencesDataStoreFile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Device-level DataStore for theme and language (shared across all users).
private val Context.deviceDataStore: DataStore<Preferences> by preferencesDataStore(name = "eyecare_device_settings")

class SettingsStore(private val context: Context) {

    companion object {
        // Device-level keys (shared across all users)
        private val KEY_THEME = stringPreferencesKey("theme")
        private val KEY_LANGUAGE = stringPreferencesKey("language")

        // User-level keys (scoped per user)
        private val KEY_NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        private val KEY_REMINDER_INTERVAL = intPreferencesKey("reminder_interval_minutes")
        private val KEY_QUIET_HOURS_START = stringPreferencesKey("quiet_hours_start")
        private val KEY_QUIET_HOURS_END = stringPreferencesKey("quiet_hours_end")
        private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        private val KEY_TERMS_AGREED = booleanPreferencesKey("terms_agreed")
        private val KEY_TERMS_VERSION = stringPreferencesKey("terms_version")
        private val KEY_PRIVACY_VERSION = stringPreferencesKey("privacy_version")
        private val KEY_CONSENT_TIMESTAMP = longPreferencesKey("consent_timestamp")
        private val KEY_NOTIFICATION_PERMISSION_STATE = stringPreferencesKey("notification_permission_state")
    }

    // Per-user DataStore instances keyed by userId
    private val userStores = mutableMapOf<String, DataStore<Preferences>>()

    private fun userStore(userId: String): DataStore<Preferences> {
        return userStores.getOrPut(userId) {
            PreferenceDataStoreFactory.create {
                context.preferencesDataStoreFile("eyecare_user_$userId")
            }
        }
    }

    // Sync-accessible language preference (for Activity.attachBaseContext before DataStore is ready)
    private val langPrefs = context.getSharedPreferences("eyecare_lang", Context.MODE_PRIVATE)

    fun getLanguageSync(): String = langPrefs.getString("lang", "zh") ?: "zh"

    fun setLanguageSync(lang: String) {
        langPrefs.edit().putString("lang", lang).apply()
    }

    // Device-level flows (shared across all users)
    val theme: Flow<String> = context.deviceDataStore.data.map { it[KEY_THEME] ?: "system" }
    val language: Flow<String> = context.deviceDataStore.data.map { it[KEY_LANGUAGE] ?: getLanguageSync() }

    // User-level flows
    fun notificationsEnabled(userId: String): Flow<Boolean> =
        userStore(userId).data.map { it[KEY_NOTIFICATIONS_ENABLED] ?: false }

    fun reminderIntervalMinutes(userId: String): Flow<Int> =
        userStore(userId).data.map { it[KEY_REMINDER_INTERVAL] ?: 20 }

    fun quietHoursStart(userId: String): Flow<String> =
        userStore(userId).data.map { it[KEY_QUIET_HOURS_START] ?: "22:00" }

    fun quietHoursEnd(userId: String): Flow<String> =
        userStore(userId).data.map { it[KEY_QUIET_HOURS_END] ?: "07:00" }

    fun onboardingDone(userId: String): Flow<Boolean> =
        userStore(userId).data.map { it[KEY_ONBOARDING_DONE] ?: false }

    fun termsAgreed(userId: String): Flow<Boolean> =
        userStore(userId).data.map { it[KEY_TERMS_AGREED] ?: false }

    fun termsVersion(userId: String): Flow<String> =
        userStore(userId).data.map { it[KEY_TERMS_VERSION] ?: "" }

    fun privacyVersion(userId: String): Flow<String> =
        userStore(userId).data.map { it[KEY_PRIVACY_VERSION] ?: "" }

    fun consentTimestamp(userId: String): Flow<Long> =
        userStore(userId).data.map { it[KEY_CONSENT_TIMESTAMP] ?: 0L }

    // Device-level setters
    suspend fun setTheme(value: String) {
        context.deviceDataStore.edit { it[KEY_THEME] = value }
    }
    suspend fun setLanguage(value: String) {
        context.deviceDataStore.edit { it[KEY_LANGUAGE] = value }
        setLanguageSync(value)
    }

    // User-level setters
    suspend fun setNotificationsEnabled(userId: String, value: Boolean) {
        userStore(userId).edit { it[KEY_NOTIFICATIONS_ENABLED] = value }
    }
    suspend fun setReminderInterval(userId: String, value: Int) {
        userStore(userId).edit { it[KEY_REMINDER_INTERVAL] = value }
    }
    suspend fun setQuietHours(userId: String, start: String, end: String) {
        userStore(userId).edit {
            it[KEY_QUIET_HOURS_START] = start
            it[KEY_QUIET_HOURS_END] = end
        }
    }
    suspend fun setOnboardingDone(userId: String) {
        userStore(userId).edit { it[KEY_ONBOARDING_DONE] = true }
    }
    suspend fun agreeToTerms(userId: String, termsVer: String, privacyVer: String) {
        userStore(userId).edit {
            it[KEY_TERMS_AGREED] = true
            it[KEY_TERMS_VERSION] = termsVer
            it[KEY_PRIVACY_VERSION] = privacyVer
            it[KEY_CONSENT_TIMESTAMP] = System.currentTimeMillis()
        }
    }
    suspend fun setNotificationPermissionState(userId: String, state: String) {
        userStore(userId).edit { it[KEY_NOTIFICATION_PERMISSION_STATE] = state }
    }

    suspend fun deleteUserSettings(userId: String) {
        userStore(userId).edit { it.clear() }
    }
}
