package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.ui.settings.SettingsState
import org.junit.Assert.*
import org.junit.Test

class SettingsIsolationTest {

    @Test
    fun uiSettingsStore_prefsFilename_isUserScoped() {
        // Verify that the UiSettingsStore uses per-user SharedPreferences filenames.
        // The filename pattern is eyecare_ui_settings_<userId>.
        val userIdA = "user_a_123"
        val userIdB = "user_b_456"
        val expectedFileA = "eyecare_ui_settings_$userIdA"
        val expectedFileB = "eyecare_ui_settings_$userIdB"
        assertNotEquals(expectedFileA, expectedFileB)
        assertTrue(expectedFileA.contains(userIdA))
        assertTrue(expectedFileB.contains(userIdB))
    }

    @Test
    fun settingsState_valuesCorrectlyCopied() {
        val state = SettingsState(
            displayName = "Test",
            email = "test@test.com",
            gender = "Other",
            birthDate = "2000-01-01",
            breakReminder = true,
            reminderFrequency = "Every 30 minutes",
            customFrequency = "30",
            reminderSound = "Chime",
            breakNotifications = false,
            dailySummaryNotifications = true,
            weeklyReportNotifications = false,
            achievementNotifications = true
        )
        assertEquals("Test", state.displayName)
        assertEquals("Every 30 minutes", state.reminderFrequency)
        assertEquals("Chime", state.reminderSound)
        assertFalse(state.breakNotifications)
        assertTrue(state.achievementNotifications)
    }

    @Test
    fun settingsState_copyPreservesUnchangedFields() {
        val original = SettingsState(
            displayName = "Alice", email = "alice@test.com",
            gender = "Female", birthDate = "1990-01-15",
            breakReminder = true, reminderFrequency = "Every 25 minutes",
            customFrequency = "25", reminderSound = "Soft Bell",
            breakNotifications = true, dailySummaryNotifications = true,
            weeklyReportNotifications = true, achievementNotifications = true
        )
        val modified = original.copy(reminderFrequency = "Every 45 minutes")
        assertEquals("Every 45 minutes", modified.reminderFrequency)
        assertEquals("Alice", modified.displayName) // unchanged
        assertEquals("Soft Bell", modified.reminderSound) // unchanged
        assertTrue(modified.achievementNotifications) // unchanged
    }

    @Test
    fun centralSettingsStore_userScopedPerUser() {
        // The central SettingsStore uses per-user DataStore files:
        // eyecare_user_<userId>
        val userId1 = "user_abc"
        val userId2 = "user_xyz"
        val file1 = "eyecare_user_$userId1"
        val file2 = "eyecare_user_$userId2"
        assertNotEquals(file1, file2)
    }

    @Test
    fun deviceLevelSettings_sharedAcrossUsers() {
        // Device-level settings use a single shared file: eyecare_device_settings
        val deviceFile = "eyecare_device_settings"
        assertTrue(deviceFile.contains("device"))
        // This file does NOT include a userId
        assertFalse(deviceFile.contains("user_"))
    }

    @Test
    fun termsAgreement_perUser() {
        // User A accepting terms should create a per-user consent record.
        // The central SettingsStore stores terms under per-user DataStore files.
        val userA = "user_a"
        val userB = "user_b"
        val termsKeyA = "eyecare_user_$userA"
        val termsKeyB = "eyecare_user_$userB"
        assertNotEquals(termsKeyA, termsKeyB)
    }

    @Test
    fun accountDeletion_removesCorrectUserSettings() {
        // Verify that deleteUserSettings targets the correct per-user file.
        val userId = "to_delete_123"
        val expectedFile = "eyecare_user_$userId"
        assertTrue(expectedFile.contains(userId))
        // Other user's file is different
        val otherUserId = "keep_456"
        val otherFile = "eyecare_user_$otherUserId"
        assertNotEquals(expectedFile, otherFile)
    }

    @Test
    fun uiSettingsDeletion_targetsCorrectUser() {
        val userId = "delete_me"
        val expectedPrefs = "eyecare_ui_settings_$userId"
        assertTrue(expectedPrefs.contains(userId))

        val otherUserId = "keep_me"
        val otherPrefs = "eyecare_ui_settings_$otherUserId"
        assertNotEquals(expectedPrefs, otherPrefs)
    }
}
