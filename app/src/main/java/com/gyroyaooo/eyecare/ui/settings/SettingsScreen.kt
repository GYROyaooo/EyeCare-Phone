package com.gyroyaooo.eyecare.ui.settings

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Feedback
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import com.gyroyaooo.eyecare.ui.premium.UserInfo
import com.gyroyaooo.eyecare.ui.settings.pages.AboutPage
import com.gyroyaooo.eyecare.ui.settings.pages.DataManagementPage
import com.gyroyaooo.eyecare.ui.settings.pages.ExportReportPage
import com.gyroyaooo.eyecare.ui.settings.pages.FeedbackPage
import com.gyroyaooo.eyecare.ui.settings.pages.FrequencyPage
import com.gyroyaooo.eyecare.ui.settings.pages.HelpCenterPage
import com.gyroyaooo.eyecare.ui.settings.pages.MembershipPage
import com.gyroyaooo.eyecare.ui.settings.pages.NotificationSettingsPage
import com.gyroyaooo.eyecare.ui.settings.pages.OrderHistoryPage
import com.gyroyaooo.eyecare.ui.settings.pages.PermissionsPage
import com.gyroyaooo.eyecare.ui.settings.pages.PointsHistoryPage
import com.gyroyaooo.eyecare.ui.settings.pages.PrivacyPolicyPage
import com.gyroyaooo.eyecare.ui.settings.pages.ProfilePage
import com.gyroyaooo.eyecare.ui.settings.pages.SoundPage
import com.gyroyaooo.eyecare.ui.theme.CardShape
import com.gyroyaooo.eyecare.ui.theme.ChipShape
import com.gyroyaooo.eyecare.ui.theme.SmallButtonShape
import com.gyroyaooo.eyecare.ui.theme.SmallChipShape
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

val SettingsPageBackground = Color(0xFFF7F9FA)
val SettingsCardBackground = Color.White
val SettingsBorder = Color(0xFFE5EBEF)
val SettingsPrimaryText = Color(0xFF1C1B1F)
val SettingsSecondaryText = Color(0xFF6F7780)
val SettingsAccent = Color(0xFF10B981)
val SettingsWarning = Color(0xFFFFA726)
val SettingsDanger = Color(0xFFD84C4C)
val SettingsDisabled = Color(0xFFADB5BD)
val SettingsDivider = Color(0xFFE9EEF2)
val SettingsInfoSurface = Color(0xFFF1F7FF)
val SettingsCreamSurface = Color(0xFFFFF9E8)
val SettingsGreenSurface = Color(0xFFEFFAF5)

enum class SettingsRoute {
    MAIN, PROFILE, MEMBERSHIP, POINTS, ORDERS,
    FREQUENCY, SOUND, NOTIFICATIONS, DATA, EXPORT,
    PRIVACY, PERMISSIONS, HELP, FEEDBACK, ABOUT
}

data class SettingsState(
    val displayName: String,
    val email: String,
    val gender: String,
    val birthDate: String,
    val breakReminder: Boolean,
    val reminderFrequency: String,
    val customFrequency: String,
    val reminderSound: String,
    val breakNotifications: Boolean,
    val dailySummaryNotifications: Boolean,
    val weeklyReportNotifications: Boolean,
    val achievementNotifications: Boolean
)

/**
 * User-scoped UI settings store. Each user gets an isolated SharedPreferences file.
 * Profile fields and notification preferences are stored per-user.
 * The central [com.gyroyaooo.eyecare.data.SettingsStore] handles device-level theme/language
 * and formal consent records (terms, privacy).
 */
class UiSettingsStore(private val context: Context, private val userId: String) {
    private val prefs = context.getSharedPreferences("eyecare_ui_settings_$userId", Context.MODE_PRIVATE)

    fun load(userInfo: UserInfo): SettingsState {
        return SettingsState(
            displayName = prefs.getString("display_name", userInfo.name) ?: userInfo.name,
            email = prefs.getString("email", "") ?: "",
            gender = prefs.getString("gender", "") ?: "",
            birthDate = prefs.getString("birth_date", "") ?: "",
            breakReminder = prefs.getBoolean("break_reminder", true),
            reminderFrequency = prefs.getString("reminder_frequency", "Every 25 minutes") ?: "Every 25 minutes",
            customFrequency = prefs.getString("custom_frequency", "25") ?: "25",
            reminderSound = prefs.getString("reminder_sound", "Soft Bell") ?: "Soft Bell",
            breakNotifications = prefs.getBoolean("notif_break", true),
            dailySummaryNotifications = prefs.getBoolean("notif_daily", true),
            weeklyReportNotifications = prefs.getBoolean("notif_weekly", true),
            achievementNotifications = prefs.getBoolean("notif_achievement", true)
        )
    }

    fun save(state: SettingsState) {
        prefs.edit()
            .putString("display_name", state.displayName)
            .putString("email", state.email)
            .putString("gender", state.gender)
            .putString("birth_date", state.birthDate)
            .putBoolean("break_reminder", state.breakReminder)
            .putString("reminder_frequency", state.reminderFrequency)
            .putString("custom_frequency", state.customFrequency)
            .putString("reminder_sound", state.reminderSound)
            .putBoolean("notif_break", state.breakNotifications)
            .putBoolean("notif_daily", state.dailySummaryNotifications)
            .putBoolean("notif_weekly", state.weeklyReportNotifications)
            .putBoolean("notif_achievement", state.achievementNotifications)
            .apply()
    }

    fun delete() {
        prefs.edit().clear().apply()
    }
}

@Composable
fun SettingsContent(
    userInfo: UserInfo,
    onClose: () -> Unit,
    onManageMembership: () -> Unit = {},
    route: SettingsRoute = SettingsRoute.MAIN,
    onRouteChange: (SettingsRoute) -> Unit = {},
    showClose: Boolean = true,
    mainScrollState: ScrollState? = null,
    onLogout: () -> Unit = {},
    userId: String = ""
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settingsStore = remember { com.gyroyaooo.eyecare.data.SettingsStore(context) }
    val currentLang by settingsStore.language.collectAsState(initial = settingsStore.getLanguageSync())
    val store = remember(context, userId) { UiSettingsStore(context, userId) }
    var settings by remember(userInfo, userId) { mutableStateOf(store.load(userInfo)) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var deletePassword by remember { mutableStateOf("") }
    var deleteError by remember { mutableStateOf<String?>(null) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    val fallbackMainScrollState = rememberScrollState()
    val detailScrollState = rememberScrollState()
    val contentScrollState = if (route == SettingsRoute.MAIN) {
        mainScrollState ?: fallbackMainScrollState
    } else {
        detailScrollState
    }

    fun updateSettings(next: SettingsState, message: String? = null) {
        settings = next
        store.save(next)
        toastMessage = message
    }

    toastMessage?.let { message ->
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        toastMessage = null
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text(strings.logoutTitle, fontWeight = FontWeight.SemiBold) },
            text = { Text(strings.logoutConfirm, fontSize = 14.sp, color = SettingsSecondaryText) },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutConfirm = false
                    onLogout()
                    onClose()
                }) { Text(strings.settingsLogOut, color = SettingsDanger) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = {
                showDeleteConfirm = false
                deletePassword = ""
                deleteError = null
            },
            title = { Text(strings.deleteTitle, fontWeight = FontWeight.SemiBold, color = SettingsDanger) },
            text = {
                Column {
                    Text(
                        strings.deleteConfirmMessage,
                        fontSize = 14.sp,
                        color = SettingsSecondaryText
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = deletePassword,
                        onValueChange = {
                            deletePassword = it
                            deleteError = null
                        },
                        label = { Text(strings.deleteEnterPassword) },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        isError = deleteError != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    deleteError?.let {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(it, fontSize = 12.sp, color = SettingsDanger)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val userId = com.gyroyaooo.eyecare.data.UserManager.getCurrentUserId()
                    if (userId == null) {
                        deleteError = strings.logoutNoAccount
                        return@TextButton
                    }
                    if (deletePassword.isEmpty()) {
                        deleteError = strings.deleteEnterPassword
                        return@TextButton
                    }
                    val success = com.gyroyaooo.eyecare.data.UserManager.deleteUser(userId, deletePassword)
                    if (success) {
                        scope.launch {
                            com.gyroyaooo.eyecare.data.UserSessionCleanupService(context)
                                .deleteAccountCompletely(userId)
                        }
                        showDeleteConfirm = false
                        deletePassword = ""
                        deleteError = null
                        onLogout()
                        onClose()
                    } else {
                        deleteError = strings.deleteIncorrectPassword
                    }
                }) { Text(strings.delete, color = SettingsDanger) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    deletePassword = ""
                    deleteError = null
                }) { Text(strings.cancel) }
            }
        )
    }

    BackHandler(enabled = route != SettingsRoute.MAIN) {
        onRouteChange(SettingsRoute.MAIN)
    }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth()
            .background(SettingsPageBackground)
    ) {
        SettingsTopBar(
            title = when (route) {
                SettingsRoute.MAIN -> strings.settingsTitle
                SettingsRoute.PROFILE -> strings.settingsPersonalProfile
                SettingsRoute.MEMBERSHIP -> strings.settingsMembershipStatus
                SettingsRoute.POINTS -> strings.settingsPointsHistory
                SettingsRoute.ORDERS -> strings.settingsOrderHistory
                SettingsRoute.FREQUENCY -> strings.settingsReminderFrequency
                SettingsRoute.SOUND -> strings.settingsReminderSound
                SettingsRoute.NOTIFICATIONS -> strings.settingsNotificationSettings
                SettingsRoute.DATA -> strings.settingsDataManagement
                SettingsRoute.EXPORT -> strings.settingsExportReport
                SettingsRoute.PRIVACY -> strings.settingsPrivacyPolicy
                SettingsRoute.PERMISSIONS -> strings.settingsSystemPermissions
                SettingsRoute.HELP -> strings.settingsHelpCenter
                SettingsRoute.FEEDBACK -> strings.settingsFeedback
                SettingsRoute.ABOUT -> strings.settingsAbout
            },
            showBack = route != SettingsRoute.MAIN,
            showClose = showClose,
            onBack = { onRouteChange(SettingsRoute.MAIN) },
            onClose = onClose
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(contentScrollState)
                .padding(horizontal = 16.dp)
        ) {
            when (route) {
                SettingsRoute.MAIN -> SettingsHome(
                    userInfo = userInfo,
                    settings = settings,
                    onRoute = onRouteChange,
                    onToggleBreak = { enabled ->
                        updateSettings(settings.copy(breakReminder = enabled), if (enabled) strings.toastBreakRemindersOn else strings.toastBreakRemindersPaused)
                    },
                    onToggleNotification = { key, enabled ->
                        val next = when (key) {
                            "break" -> settings.copy(breakNotifications = enabled)
                            "daily" -> settings.copy(dailySummaryNotifications = enabled)
                            "weekly" -> settings.copy(weeklyReportNotifications = enabled)
                            else -> settings.copy(achievementNotifications = enabled)
                        }
                        updateSettings(next, strings.toastNotificationSaved)
                    },
                    onLogout = { showLogoutConfirm = true },
                    onDeleteAccount = { showDeleteConfirm = true },
                    onToggleLanguage = {
                        val newLang = if (currentLang == "zh") "en" else "zh"
                        scope.launch { settingsStore.setLanguage(newLang) }
                    },
                    currentLang = currentLang
                )
                SettingsRoute.PROFILE -> ProfilePage(
                    settings = settings,
                    onSave = { next -> updateSettings(next, strings.toastProfileUpdated); onRouteChange(SettingsRoute.MAIN) }
                )
                SettingsRoute.MEMBERSHIP -> MembershipPage(userInfo, onManageMembership)
                SettingsRoute.POINTS -> PointsHistoryPage()
                SettingsRoute.ORDERS -> OrderHistoryPage()
                SettingsRoute.FREQUENCY -> FrequencyPage(settings) { next -> updateSettings(next, strings.toastFrequencySaved); onRouteChange(SettingsRoute.MAIN) }
                SettingsRoute.SOUND -> SoundPage(settings) { next -> updateSettings(next, strings.toastSoundSaved); onRouteChange(SettingsRoute.MAIN) }
                SettingsRoute.NOTIFICATIONS -> NotificationSettingsPage(settings, ::updateSettings)
                SettingsRoute.DATA -> DataManagementPage()
                SettingsRoute.EXPORT -> ExportReportPage()
                SettingsRoute.PRIVACY -> PrivacyPolicyPage()
                SettingsRoute.PERMISSIONS -> PermissionsPage()
                SettingsRoute.HELP -> HelpCenterPage()
                SettingsRoute.FEEDBACK -> FeedbackPage()
                SettingsRoute.ABOUT -> AboutPage()
            }
        }
    }
}

@Composable
fun SettingsTopBar(title: String, showBack: Boolean, showClose: Boolean, onBack: () -> Unit, onClose: () -> Unit) {
    val strings = LocalStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SettingsCardBackground)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = strings.settingsBack,
                modifier = Modifier.size(32.dp).clip(CircleShape).clickable(onClick = onBack).padding(6.dp),
                tint = SettingsPrimaryText
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SettingsPrimaryText, modifier = Modifier.weight(1f))
        if (showClose) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = strings.settingsClose,
                modifier = Modifier.size(32.dp).clip(CircleShape).clickable(onClick = onClose).padding(6.dp),
                tint = SettingsSecondaryText
            )
        }
    }
}

@Composable
fun SettingsHome(
    userInfo: UserInfo,
    settings: SettingsState,
    onRoute: (SettingsRoute) -> Unit,
    onToggleBreak: (Boolean) -> Unit,
    onToggleNotification: (String, Boolean) -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit = {},
    onToggleLanguage: () -> Unit = {},
    currentLang: String = "en"
) {
    val strings = LocalStrings.current
    Column(modifier = Modifier.padding(top = 16.dp, bottom = 40.dp)) {
        UserSummaryCard(userInfo, settings, onEdit = { onRoute(SettingsRoute.PROFILE) })
        Spacer(modifier = Modifier.height(22.dp))

        SettingsSection(strings.settingsSectionAccount) {
            SettingsRow(Icons.Outlined.Person, strings.settingsPersonalProfile, strings.settingsPersonalProfileDesc, onClick = { onRoute(SettingsRoute.PROFILE) })
            SettingsRow(Icons.Outlined.WorkspacePremium, strings.settingsMembershipStatus, strings.settingsMembershipDesc, value = userInfo.membershipType, onClick = { onRoute(SettingsRoute.MEMBERSHIP) })
            SettingsRow(Icons.Outlined.StarBorder, strings.settingsPointsHistory, strings.settingsPointsHistoryDesc, value = strings.settingsPreview, onClick = { onRoute(SettingsRoute.POINTS) })
            SettingsRow(Icons.AutoMirrored.Outlined.ReceiptLong, strings.settingsOrderHistory, strings.settingsOrderHistoryDesc, value = strings.settingsPreview, onClick = { onRoute(SettingsRoute.ORDERS) }, showDivider = false)
        }

        SettingsSection(strings.settingsSectionReminders) {
            SettingsToggleRow(Icons.Outlined.Schedule, strings.settingsBreakReminder, strings.settingsBreakReminderDesc, checked = settings.breakReminder, onChange = onToggleBreak)
            SettingsRow(Icons.Outlined.Tune, strings.settingsReminderFrequency, strings.settingsReminderFrequencyDesc, value = shortFrequency(settings.reminderFrequency, strings), disabled = !settings.breakReminder, onClick = { onRoute(SettingsRoute.FREQUENCY) })
            SettingsRow(Icons.AutoMirrored.Outlined.VolumeUp, strings.settingsReminderSound, strings.settingsReminderSoundDesc, value = settings.reminderSound, onClick = { onRoute(SettingsRoute.SOUND) })
            SettingsRow(Icons.Outlined.Notifications, strings.settingsNotificationSettings, strings.settingsNotificationSettingsDesc, onClick = { onRoute(SettingsRoute.NOTIFICATIONS) }, showDivider = false)
        }

        SettingsSection(strings.settingsSectionData) {
            SettingsRow(Icons.Outlined.CloudDownload, strings.settingsDataManagement, strings.settingsDataManagementDesc, onClick = { onRoute(SettingsRoute.DATA) })
            SettingsRow(Icons.Outlined.FileDownload, strings.settingsExportReport, strings.settingsExportReportDesc, value = strings.settingsComingSoon, onClick = { onRoute(SettingsRoute.EXPORT) })
            SettingsRow(Icons.Outlined.PrivacyTip, strings.settingsPrivacyPolicy, strings.settingsPrivacyPolicyDesc, onClick = { onRoute(SettingsRoute.PRIVACY) })
            SettingsRow(Icons.Outlined.Security, strings.settingsSystemPermissions, strings.settingsSystemPermissionsDesc, onClick = { onRoute(SettingsRoute.PERMISSIONS) }, showDivider = false)
        }

        SettingsSection(strings.settingsSectionHelp) {
            SettingsRow(Icons.AutoMirrored.Outlined.HelpOutline, strings.settingsHelpCenter, strings.settingsHelpCenterDesc, onClick = { onRoute(SettingsRoute.HELP) })
            SettingsRow(Icons.Outlined.Feedback, strings.settingsFeedback, strings.settingsFeedbackDesc, onClick = { onRoute(SettingsRoute.FEEDBACK) })
            SettingsRow(Icons.Outlined.Info, strings.settingsAbout, strings.settingsAboutDesc, onClick = { onRoute(SettingsRoute.ABOUT) })
            SettingsRow(Icons.Outlined.Lock, strings.languageLabel, if (currentLang == "zh") strings.languageChinese else strings.languageEnglish, value = if (currentLang == "zh") "中文" else "EN", onClick = onToggleLanguage)
            SettingsDangerRow(Icons.AutoMirrored.Outlined.Logout, strings.settingsLogOut, strings.settingsLogOutDesc, onClick = onLogout)
            SettingsDangerRow(Icons.Outlined.DeleteOutline, strings.settingsDeleteAccount, strings.settingsDeleteAccountDesc, onClick = onDeleteAccount, showDivider = false)
        }

        Text(strings.appVersion, fontSize = 12.sp, color = SettingsSecondaryText, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp))
    }
}

@Composable
fun UserSummaryCard(userInfo: UserInfo, settings: SettingsState, onEdit: () -> Unit) {
    val strings = LocalStrings.current
    SettingsCard {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(SettingsGreenSurface), contentAlignment = Alignment.Center) {
                Text(settings.displayName.take(1).uppercase(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SettingsAccent)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(settings.displayName, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = SettingsPrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(settings.email, fontSize = 12.sp, color = SettingsSecondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    if (userInfo.isPremium) strings.premiumMember else strings.freePlan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (userInfo.isPremium) SettingsAccent else SettingsSecondaryText,
                    modifier = Modifier.clip(SmallChipShape).background(if (userInfo.isPremium) SettingsGreenSurface else SettingsPageBackground).padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            OutlinedButton(onClick = onEdit, shape = SmallButtonShape, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp), tint = SettingsAccent)
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.edit, fontSize = 12.sp, color = SettingsAccent)
            }
        }
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SettingsSecondaryText, modifier = Modifier.padding(bottom = 8.dp))
    SettingsCard { Column(content = content) }
    Spacer(modifier = Modifier.height(22.dp))
}

@Composable
fun SettingsCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = SettingsCardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = BorderStroke(1.dp, SettingsBorder)
    ) {
        content()
    }
}

@Composable
fun SettingsRow(
    icon: ImageVector,
    title: String,
    description: String? = null,
    value: String? = null,
    badge: String? = null,
    disabled: Boolean = false,
    showDivider: Boolean = true,
    onClick: () -> Unit
) {
    Column(modifier = Modifier.alpha(if (disabled) 0.52f else 1f)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable(enabled = !disabled, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, modifier = Modifier.size(20.dp), tint = if (disabled) SettingsDisabled else SettingsAccent)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = SettingsPrimaryText, lineHeight = 19.sp)
                    badge?.let {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(it, fontSize = 11.sp, color = SettingsAccent, fontWeight = FontWeight.SemiBold, modifier = Modifier.clip(SmallChipShape).background(SettingsGreenSurface).padding(horizontal = 7.dp, vertical = 3.dp))
                    }
                }
                description?.let {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(it, fontSize = 12.sp, color = SettingsSecondaryText, lineHeight = 17.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            value?.let {
                Spacer(modifier = Modifier.width(8.dp))
                Text(it, fontSize = 12.sp, color = SettingsSecondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 92.dp))
            }
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp), tint = SettingsSecondaryText)
        }
        if (showDivider) HorizontalDivider(modifier = Modifier.padding(start = 46.dp), color = SettingsDivider, thickness = 1.dp)
    }
}

@Composable
fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    showDivider: Boolean = true,
    onChange: (Boolean) -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, modifier = Modifier.size(20.dp), tint = SettingsAccent)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = SettingsPrimaryText)
                Text(description, fontSize = 12.sp, color = SettingsSecondaryText, lineHeight = 17.sp)
            }
            Switch(checked = checked, onCheckedChange = onChange)
        }
        if (showDivider) HorizontalDivider(modifier = Modifier.padding(start = 46.dp), color = SettingsDivider, thickness = 1.dp)
    }
}

@Composable
fun SettingsDangerRow(icon: ImageVector, title: String, description: String, showDivider: Boolean = true, onClick: () -> Unit) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, modifier = Modifier.size(20.dp), tint = SettingsDanger)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = SettingsDanger)
                Text(description, fontSize = 12.sp, color = SettingsSecondaryText, lineHeight = 17.sp)
            }
        }
        if (showDivider) HorizontalDivider(modifier = Modifier.padding(start = 46.dp), color = SettingsDivider, thickness = 1.dp)
    }
}

@Composable
fun SimpleListPage(header: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(top = 16.dp, bottom = 40.dp)) {
        SettingsCard {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(header, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SettingsPrimaryText)
                Text(subtitle, fontSize = 13.sp, color = SettingsSecondaryText)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        SettingsCard { Column(content = content) }
    }
}

@Composable
fun ListRecord(title: String, subtitle: String, trailing: String, positive: Boolean) {
    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = SettingsPrimaryText)
            Text(subtitle, fontSize = 12.sp, color = SettingsSecondaryText, lineHeight = 17.sp)
        }
        Text(trailing, fontSize = 13.sp, color = if (positive) SettingsAccent else SettingsWarning, fontWeight = FontWeight.SemiBold)
    }
    HorizontalDivider(modifier = Modifier.padding(start = 14.dp), color = SettingsDivider)
}

@Composable
fun EmptySettingsState(title: String, message: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(32.dp), tint = SettingsSecondaryText)
        Spacer(modifier = Modifier.height(10.dp))
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SettingsPrimaryText)
        Spacer(modifier = Modifier.height(4.dp))
        Text(message, fontSize = 13.sp, color = SettingsSecondaryText, lineHeight = 19.sp)
    }
}

@Composable
fun ChoiceRow(title: String, selected: Boolean, showDivider: Boolean = true, onClick: () -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, fontSize = 14.sp, color = SettingsPrimaryText, modifier = Modifier.weight(1f))
            if (selected) Text("✓", fontSize = 16.sp, color = SettingsAccent, fontWeight = FontWeight.Bold)
        }
        if (showDivider) HorizontalDivider(modifier = Modifier.padding(start = 14.dp), color = SettingsDivider)
    }
}

@Composable
fun PolicyBlock(title: String, body: String) {
    Column {
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SettingsPrimaryText)
        Spacer(modifier = Modifier.height(4.dp))
        Text(body, fontSize = 13.sp, color = SettingsSecondaryText, lineHeight = 19.sp)
    }
}

@Composable
fun PermissionCard(title: String, status: String, reason: String, onManage: () -> Unit) {
    val strings = LocalStrings.current
    SettingsCard {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SettingsPrimaryText)
                Text(status, fontSize = 12.sp, color = if (status == strings.permissionsAllowed) SettingsAccent else SettingsWarning)
                Spacer(modifier = Modifier.height(5.dp))
                Text(reason, fontSize = 13.sp, color = SettingsSecondaryText, lineHeight = 19.sp)
            }
            OutlinedButton(onClick = onManage, shape = SmallButtonShape) { Text(strings.settingsManage) }
        }
    }
}

@Composable
fun InfoLine(icon: ImageVector, text: String, color: Color, onClick: (() -> Unit)? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = color)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, fontSize = 13.sp, color = SettingsPrimaryText, lineHeight = 19.sp)
    }
}

fun shortFrequency(value: String, strings: com.gyroyaooo.eyecare.ui.i18n.AppStrings): String {
    return value.replace(strings.frequencyEvery, "").replace(strings.frequencyMinutes, strings.settingsMinutesShort)
}

fun openAppSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.parse("package:${context.packageName}")
    }
    context.startActivity(intent)
}

@Suppress("DEPRECATION")
fun hasUsageAccess(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
    val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), context.packageName)
    } else {
        appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), context.packageName)
    }
    return mode == AppOpsManager.MODE_ALLOWED
}
