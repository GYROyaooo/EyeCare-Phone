package com.gyroyaooo.eyecare.ui.settings.pages

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.gyroyaooo.eyecare.ui.settings.PermissionCard
import com.gyroyaooo.eyecare.ui.settings.openAppSettings
import com.gyroyaooo.eyecare.ui.settings.hasUsageAccess
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

@Composable
fun PermissionsPage() {
    val strings = LocalStrings.current
    val context = LocalContext.current
    var notifications by remember { mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled()) }
    var usageAccess by remember { mutableStateOf(hasUsageAccess(context)) }
    val lifecycleOwner = LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notifications = NotificationManagerCompat.from(context).areNotificationsEnabled()
                usageAccess = hasUsageAccess(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(modifier = Modifier.padding(top = 16.dp, bottom = 40.dp)) {
        PermissionCard(
            strings.permissionsNotifications,
            if (notifications) strings.permissionsAllowed else strings.permissionsDisabled,
            strings.permissionsNotificationDesc
        ) { openAppSettings(context) }
        Spacer(modifier = Modifier.height(12.dp))
        PermissionCard(
            strings.permissionsUsageAccess,
            if (usageAccess) strings.permissionsAllowed else strings.permissionsUsageAccessNeedsReview,
            strings.permissionsUsageAccessDesc
        ) {
            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }
        Spacer(modifier = Modifier.height(12.dp))
        PermissionCard(
            strings.permissionsFiles, strings.permissionsNotRequested,
            strings.permissionsFilesDesc
        ) { openAppSettings(context) }
    }
}
