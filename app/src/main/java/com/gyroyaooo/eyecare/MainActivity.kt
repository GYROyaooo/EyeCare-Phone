package com.gyroyaooo.eyecare

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.gyroyaooo.eyecare.data.EyeCareDataStore
import com.gyroyaooo.eyecare.data.SessionManager
import com.gyroyaooo.eyecare.data.SettingsStore
import com.gyroyaooo.eyecare.data.UserSessionCleanupService
import com.gyroyaooo.eyecare.data.UserManager
import com.gyroyaooo.eyecare.ui.auth.AuthScreen
import com.gyroyaooo.eyecare.ui.auth.LoginScreen
import com.gyroyaooo.eyecare.ui.auth.RegisterScreen
import com.gyroyaooo.eyecare.ui.i18n.AppStrings
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import com.gyroyaooo.eyecare.ui.i18n.chineseStrings
import com.gyroyaooo.eyecare.ui.i18n.englishStrings
import com.gyroyaooo.eyecare.ui.theme.EyeCareTheme
import com.gyroyaooo.eyecare.ui.today.TodayScreen
import com.gyroyaooo.eyecare.ui.plan.PlanScreen
import com.gyroyaooo.eyecare.ui.premium.PremiumScreen
import com.gyroyaooo.eyecare.ui.report.ReportScreen
import com.gyroyaooo.eyecare.util.LocaleHelper
import com.gyroyaooo.eyecare.util.NotificationPermissionHandler
import com.gyroyaooo.eyecare.util.EXTRA_TIMER_ID
import com.gyroyaooo.eyecare.util.EXTRA_TIMER_OWNER_USER_ID
import com.gyroyaooo.eyecare.util.TimerNotificationHelper
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {

    private var pendingNotificationGranted: (() -> Unit)? = null
    private var pendingNotificationDenied: (() -> Unit)? = null

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        NotificationPermissionHandler.markRequested(this)
        val onGranted = pendingNotificationGranted
        val onDenied = pendingNotificationDenied
        pendingNotificationGranted = null
        pendingNotificationDenied = null
        if (granted) {
            onGranted?.invoke()
        } else {
            val s = getAppStrings()
            Toast.makeText(this, s.timerNotificationDenied, Toast.LENGTH_LONG).show()
            onDenied?.invoke()
        }
    }

    // Deferred rest intent for cold-start where session is not yet restored.
    private var pendingRestIntent: Intent? = null

    private fun getAppStrings(): AppStrings {
        val lang = SettingsStore(this).getLanguageSync()
        return if (lang == LocaleHelper.LANG_ZH) chineseStrings else englishStrings
    }

    private fun saveCrashLog(ex: Throwable) {
        try {
            val sw = java.io.StringWriter()
            ex.printStackTrace(java.io.PrintWriter(sw))
            applicationContext.getSharedPreferences("crash_log", Context.MODE_PRIVATE)
                .edit().putString("last_crash", sw.toString()).apply()
        } catch (_: Exception) {}
    }

    override fun attachBaseContext(newBase: Context) {
        val prevHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, ex ->
            try {
                val sw = java.io.StringWriter()
                ex.printStackTrace(java.io.PrintWriter(sw))
                newBase.getSharedPreferences("crash_log", Context.MODE_PRIVATE)
                    .edit().putString("last_crash", sw.toString()).apply()
            } catch (_: Exception) {}
            prevHandler?.uncaughtException(thread, ex)
        }

        try {
            val lang = newBase.getSharedPreferences("eyecare_lang", Context.MODE_PRIVATE)
                .getString("lang", "zh") ?: "zh"
            val locale = LocaleHelper.getLocale(lang)
            Locale.setDefault(locale)
            val config = Configuration(newBase.resources.configuration)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                config.setLocales(android.os.LocaleList(locale))
            } else {
                @Suppress("DEPRECATION")
                config.setLocale(locale)
            }
            super.attachBaseContext(newBase.createConfigurationContext(config))
        } catch (e: Exception) {
            super.attachBaseContext(newBase)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        UserManager.initialize(applicationContext)
        UserManager.migrateLegacyData(applicationContext)
        UserManager.migrateLegacyCredentials()

        val persistedUserId = UserManager.currentUser.value?.id
        if (persistedUserId != null) {
            EyeCareDataStore.initializeForUser(applicationContext, persistedUserId)
            SessionManager.onLogin(persistedUserId)
        } else {
            EyeCareDataStore.initialize(applicationContext)
        }

        handleRestIntent(intent)

        setContent {
            val settingsStore = remember { SettingsStore(applicationContext) }
            val langFlow = settingsStore.language
            val lang by langFlow.collectAsState(initial = settingsStore.getLanguageSync())

            val strings = if (lang == LocaleHelper.LANG_ZH) chineseStrings else englishStrings

            CompositionLocalProvider(LocalStrings provides strings) {
                EyeCareTheme(darkTheme = false) {
                    var authState by remember { mutableStateOf<AuthScreen?>(null) }

                    val currentUser by UserManager.currentUser.collectAsState()
                    val sessionUserId by SessionManager.activeUserId.collectAsState()

                    val userId = sessionUserId
                    if (currentUser != null && userId != null) {
                        LaunchedEffect(userId) {
                            EyeCareDataStore.switchToUser(applicationContext, userId)
                        }

                        EyeCareApp(
                            strings = strings,
                            onLogout = {
                                val uid = SessionManager.getUserId()
                                if (uid != null) {
                                    lifecycleScope.launch {
                                        UserSessionCleanupService(applicationContext)
                                            .logoutAndCleanupSession(uid)
                                    }
                                } else {
                                    UserManager.clearCurrentUser()
                                    SessionManager.onLogout()
                                }
                                authState = null
                            },
                            requestNotificationPermission = { onGranted, onDenied ->
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val shouldShowRationale = shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)
                                    val state = NotificationPermissionHandler.getState(this, shouldShowRationale)
                                    when (state) {
                                        com.gyroyaooo.eyecare.util.PermissionState.GRANTED -> onGranted()
                                        com.gyroyaooo.eyecare.util.PermissionState.PERMANENTLY_DENIED -> {
                                            NotificationPermissionHandler.openAppSettings(this)
                                            onDenied()
                                        }
                                        else -> {
                                            pendingNotificationGranted = onGranted
                                            pendingNotificationDenied = onDenied
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    }
                                } else {
                                    onGranted()
                                }
                            }
                        )
                    } else {
                        when (authState) {
                            AuthScreen.REGISTER -> RegisterScreen(
                                onBack = { authState = AuthScreen.LOGIN },
                                onRegisterSuccess = { authState = null }
                            )
                            else -> LoginScreen(
                                onLoginSuccess = { authState = null },
                                onRegister = { authState = AuthScreen.REGISTER }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // onNewIntent is only delivered on warm start where session is already
        // established, but if the session somehow reset, defer until restored.
        if (SessionManager.getUserId() == null) {
            pendingRestIntent = intent
            return
        }
        handleRestIntent(intent)
    }

    private fun handleRestIntent(intent: Intent?) {
        val toProcess = intent ?: pendingRestIntent ?: return
        pendingRestIntent = null

        if (toProcess.action == "SHOW_REST") {
            val ownerUserId = toProcess.getStringExtra(EXTRA_TIMER_OWNER_USER_ID) ?: return
            val timerId = toProcess.getStringExtra(EXTRA_TIMER_ID) ?: return
            val currentUserId = SessionManager.getUserId()

            if (currentUserId != null && currentUserId == ownerUserId) {
                TimerNotificationHelper.requestRestFromNotification(ownerUserId, timerId)
                TimerNotificationHelper.cancelNotification(this, ownerUserId)
            }
        }
    }
}

@Composable
fun EyeCareApp(
    strings: AppStrings,
    onLogout: () -> Unit = {},
    requestNotificationPermission: (() -> Unit, () -> Unit) -> Unit = { onGranted, _ -> onGranted() }
) {
    var selectedTab by remember { mutableStateOf("today") }

    val notifRestRequested by TimerNotificationHelper.notificationRestRequested.collectAsState()
    LaunchedEffect(notifRestRequested) {
        if (notifRestRequested != null) {
            selectedTab = "today"
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == "today",
                    onClick = { selectedTab = "today" },
                    icon = { Icon(Icons.Rounded.Visibility, contentDescription = strings.navToday, modifier = Modifier.size(22.dp)) },
                    label = { Text(strings.navToday) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF10B981),
                        selectedTextColor = Color(0xFF10B981),
                        indicatorColor = Color(0xFFECFDF5)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == "plan",
                    onClick = { selectedTab = "plan" },
                    icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = strings.navPlan, modifier = Modifier.size(22.dp)) },
                    label = { Text(strings.navPlan) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF10B981),
                        selectedTextColor = Color(0xFF10B981),
                        indicatorColor = Color(0xFFECFDF5)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == "report",
                    onClick = { selectedTab = "report" },
                    icon = { Icon(Icons.Rounded.BarChart, contentDescription = strings.navReport, modifier = Modifier.size(22.dp)) },
                    label = { Text(strings.navReport) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF10B981),
                        selectedTextColor = Color(0xFF10B981),
                        indicatorColor = Color(0xFFECFDF5)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == "rewards",
                    onClick = { selectedTab = "rewards" },
                    icon = { Icon(Icons.Rounded.CardGiftcard, contentDescription = strings.navRewards, modifier = Modifier.size(22.dp)) },
                    label = { Text(strings.navRewards) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF10B981),
                        selectedTextColor = Color(0xFF10B981),
                        indicatorColor = Color(0xFFECFDF5)
                    )
                )
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            "today" -> Box(modifier = Modifier.padding(innerPadding)) {
                TodayScreen(onRequestNotificationPermission = requestNotificationPermission)
            }
            "plan" -> Box(modifier = Modifier.padding(innerPadding)) {
                PlanScreen(onNavigateToRewards = { selectedTab = "rewards" })
            }
            "report" -> Box(modifier = Modifier.padding(innerPadding)) {
                ReportScreen(onGoToDashboard = { selectedTab = "today" })
            }
            "rewards" -> Box(modifier = Modifier.padding(innerPadding)) {
                PremiumScreen(onLogout = onLogout)
            }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.headlineMedium)
            Text(text = subtitle, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
