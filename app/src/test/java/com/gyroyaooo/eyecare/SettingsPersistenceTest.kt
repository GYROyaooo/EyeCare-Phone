package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.ui.settings.SettingsState
import org.junit.Assert.*
import org.junit.Test

class SettingsPersistenceTest {

    @Test
    fun settingsState_defaultValues() {
        val settings = SettingsState(
            displayName = "", email = "", gender = "", birthDate = "",
            breakReminder = true, reminderFrequency = "Every 20 minutes", customFrequency = "",
            reminderSound = "Chime", breakNotifications = true,
            dailySummaryNotifications = false, weeklyReportNotifications = true,
            achievementNotifications = true
        )
        assertTrue(settings.breakReminder)
        assertEquals("Chime", settings.reminderSound)
        assertTrue(settings.breakNotifications)
        assertFalse(settings.dailySummaryNotifications)
        assertTrue(settings.achievementNotifications)
    }

    @Test
    fun settingsState_copyPreservesValues() {
        val original = SettingsState(
            displayName = "Test", email = "test@test.com", gender = "", birthDate = "",
            breakReminder = false, reminderFrequency = "Every 30 minutes", customFrequency = "",
            reminderSound = "Bell", breakNotifications = false,
            dailySummaryNotifications = true, weeklyReportNotifications = false,
            achievementNotifications = false
        )
        val copy = original.copy(breakReminder = true)
        assertTrue(copy.breakReminder)
        assertEquals("Every 30 minutes", copy.reminderFrequency)
        assertFalse(copy.breakNotifications)
        assertEquals("Test", copy.displayName)
    }

    @Test
    fun settingsState_individualToggle() {
        val settings = SettingsState(
            displayName = "", email = "", gender = "", birthDate = "",
            breakReminder = true, reminderFrequency = "", customFrequency = "",
            reminderSound = "", breakNotifications = true,
            dailySummaryNotifications = false, weeklyReportNotifications = false,
            achievementNotifications = true
        )
        val updated = settings.copy(breakNotifications = false)
        assertTrue(updated.breakReminder)
        assertFalse(updated.breakNotifications)
        assertEquals(settings.reminderFrequency, updated.reminderFrequency)
    }

    @Test
    fun settingsState_allNotificationToggles() {
        val settings = SettingsState(
            displayName = "User", email = "user@test.com", gender = "Other", birthDate = "2000-01-01",
            breakReminder = true, reminderFrequency = "Every 20 minutes", customFrequency = "45",
            reminderSound = "Default", breakNotifications = true, dailySummaryNotifications = true,
            weeklyReportNotifications = true, achievementNotifications = false
        )
        assertTrue(settings.breakNotifications)
        assertTrue(settings.dailySummaryNotifications)
        assertTrue(settings.weeklyReportNotifications)
        assertFalse(settings.achievementNotifications)
    }
}
