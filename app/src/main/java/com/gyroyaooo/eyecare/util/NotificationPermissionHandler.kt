package com.gyroyaooo.eyecare.util

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.core.content.ContextCompat

enum class PermissionState {
    GRANTED,
    NOT_REQUESTED,
    DENIED,
    PERMANENTLY_DENIED
}

object NotificationPermissionHandler {

    private const val PREFS_NAME = "eyecare_permission_state"
    private const val KEY_WAS_REQUESTED = "notification_permission_was_requested"

    fun isGranted(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun getState(context: Context, shouldShowRationale: Boolean? = null): PermissionState {
        if (isGranted(context)) return PermissionState.GRANTED

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val wasRequested = prefs.getBoolean(KEY_WAS_REQUESTED, false)
        if (!wasRequested) return PermissionState.NOT_REQUESTED

        // If caller provides shouldShowRationale result (from Activity), use it to detect permanent denial
        if (shouldShowRationale != null && !shouldShowRationale) {
            return PermissionState.PERMANENTLY_DENIED
        }

        return PermissionState.DENIED
    }

    fun markRequested(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_WAS_REQUESTED, true).apply()
    }

    fun openAppSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
