package com.gyroyaooo.eyecare.data

import android.content.Context
import com.gyroyaooo.eyecare.util.TimerNotificationHelper
import com.gyroyaooo.eyecare.util.TimerScheduler

class UserSessionCleanupService(private val context: Context) {

    /**
     * Clears wellness-related data only: assessments, daily records, task completions,
     * plan cache, streak, check-ins, timer state, and wellness notifications.
     * Preserves: account, point balance, entitlements, profile, device theme.
     */
    suspend fun clearWellnessData(userId: String) {
        val db = com.gyroyaooo.eyecare.data.db.AppDatabase.getInstance(context)
        // Delete wellness data: assessments, daily records, task completions
        db.assessmentResultDao().deleteAllForUser(userId)
        db.dailyRecordDao().deleteAllForUser(userId)
        db.taskCompletionDao().deleteAllForUser(userId)
        // NOTE: point_transactions and entitlements are preserved
        // Clear SharedPreferences data (plan cache, streak, check-ins)
        EyeCareDataStore.clearAll()
        // Clear timer state and user-specific notification
        cleanupTimerState(userId)
        // Clear in-memory assessment state
        AssessmentRepository.clearForUserSwitch()
    }

    /**
     * Clears all local user data: wellness data + points + entitlements + cart +
     * user-specific settings. Preserves the account record and device theme.
     */
    suspend fun clearAllLocalUserData(userId: String) {
        clearWellnessData(userId)
        // Clear points and entitlements
        val repo = EyeCareRepository(context)
        repo.deleteAllUserData(userId)
        // Clear cart
        EyeCareDataStore.setCartJson("")
        // Clear user-specific settings (preserves device theme)
        SettingsStore(context).deleteUserSettings(userId)
    }

    /**
     * Deletes the account and all associated data: wellness, points, entitlements,
     * user-specific settings, account record, session. Device theme is preserved.
     */
    suspend fun deleteAccountCompletely(userId: String) {
        // Clear all local data first (before removing the account record)
        clearAllLocalUserData(userId)
        // Clear timer state and user-specific notification
        cleanupTimerState(userId)
        // Clear legacy per-user SharedPreferences
        context.getSharedPreferences("eyecare_prefs_$userId", Context.MODE_PRIVATE)
            .edit().clear().apply()
        // Delete user-specific settings from DataStore
        SettingsStore(context).deleteUserSettings(userId)
        // Delete user-scoped UI settings (SharedPreferences)
        context.getSharedPreferences("eyecare_ui_settings_$userId", Context.MODE_PRIVATE)
            .edit().clear().apply()
        // Remove the user record
        UserManager.removeUserWithoutPassword(userId)
        // Clear in-memory state
        AssessmentRepository.clearForUserSwitch()
        // Clear session last
        if (SessionManager.getUserId() == userId || UserManager.currentUser.value?.id == userId) {
            UserManager.clearCurrentUser()
            SessionManager.onLogout()
        }
    }

    suspend fun logoutAndCleanupSession(userId: String) {
        cleanupTimerState(userId)
        AssessmentRepository.clearForUserSwitch()
        UserManager.clearCurrentUser()
        SessionManager.onLogout()
    }

    private fun cleanupTimerState(userId: String) {
        val timerPrefs = context.getSharedPreferences("eyecare_timer_state_$userId", Context.MODE_PRIVATE)
        val timerId = timerPrefs.getString("timer_id", null) ?: "timer_$userId"
        TimerScheduler.cancelTimerEnd(context, timerId)
        // Cancel only this user's notification — never use cancelAll()
        TimerNotificationHelper.cancelNotification(context, userId)
        TimerNotificationHelper.consumeNotificationRestRequest()
        timerPrefs.edit().clear().apply()
    }
}
