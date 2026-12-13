package com.gyroyaooo.eyecare.ui.settings.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import com.gyroyaooo.eyecare.ui.settings.SettingsCard
import com.gyroyaooo.eyecare.ui.settings.SettingsSection
import com.gyroyaooo.eyecare.ui.settings.SettingsState
import com.gyroyaooo.eyecare.ui.settings.SettingsToggleRow
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.settings.SettingsPrimaryText
import com.gyroyaooo.eyecare.ui.settings.SettingsSecondaryText
import com.gyroyaooo.eyecare.ui.settings.openAppSettings
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

@Composable
fun NotificationSettingsPage(settings: SettingsState, onSave: (SettingsState, String?) -> Unit) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val systemEnabled = remember { NotificationManagerCompat.from(context).areNotificationsEnabled() }

    Column(modifier = Modifier.padding(top = 16.dp, bottom = 40.dp)) {
        if (!systemEnabled) {
            SettingsCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        strings.notificationDisabledMessage,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SettingsPrimaryText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        strings.notificationDisabledMessage,
                        fontSize = 13.sp,
                        color = SettingsSecondaryText,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { openAppSettings(context) },
                        shape = SmallButtonShape
                    ) { Text(strings.notificationOpenSettings) }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        SettingsSection(strings.notificationAppPreferences) {
            SettingsToggleRow(
                Icons.Outlined.Schedule, strings.notificationBreakReminders, strings.notificationBreakRemindersDesc,
                settings.breakNotifications
            ) { onSave(settings.copy(breakNotifications = it), strings.toastNotificationSaved) }
            SettingsToggleRow(
                Icons.AutoMirrored.Outlined.Article, strings.notificationDailySummary, strings.notificationDailySummaryDesc,
                settings.dailySummaryNotifications
            ) { onSave(settings.copy(dailySummaryNotifications = it), strings.toastNotificationSaved) }
            SettingsToggleRow(
                Icons.Outlined.History, strings.notificationWeeklyReport, strings.notificationWeeklyReportDesc,
                settings.weeklyReportNotifications
            ) { onSave(settings.copy(weeklyReportNotifications = it), strings.toastNotificationSaved) }
            SettingsToggleRow(
                Icons.Outlined.StarBorder, strings.notificationAchievement, strings.notificationAchievementDesc,
                settings.achievementNotifications, showDivider = false
            ) { onSave(settings.copy(achievementNotifications = it), strings.toastNotificationSaved) }
        }
    }
}
