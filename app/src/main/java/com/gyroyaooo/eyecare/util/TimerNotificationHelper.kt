package com.gyroyaooo.eyecare.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.gyroyaooo.eyecare.MainActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RestRequest(
    val ownerUserId: String,
    val timerId: String
)

object TimerNotificationHelper {

    private const val CHANNEL_ID = "eyecare_break"
    private const val NOTIFICATION_ID_BASE = 5000

    private val _notificationRestRequested = MutableStateFlow<RestRequest?>(null)
    val notificationRestRequested: StateFlow<RestRequest?> = _notificationRestRequested.asStateFlow()

    fun requestRestFromNotification(ownerUserId: String, timerId: String) {
        _notificationRestRequested.value = RestRequest(ownerUserId, timerId)
    }

    fun consumeNotificationRestRequest() {
        _notificationRestRequested.value = null
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Eye Break Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts you when your focus session ends and it's time to rest your eyes"
                enableVibration(true)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    fun sendBreakNotification(context: Context, ownerUserId: String, timerId: String) {
        createChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            action = "SHOW_REST"
            putExtra(EXTRA_TIMER_OWNER_USER_ID, ownerUserId)
            putExtra(EXTRA_TIMER_ID, timerId)
            data = android.net.Uri.parse("eyecare://timer/${java.net.URLEncoder.encode(ownerUserId, "UTF-8")}/$timerId")
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val notificationId = notificationIdForUser(ownerUserId)
        val pendingIntent = PendingIntent.getActivity(
            context, notificationId, intent, pendingFlags
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Time to Rest Your Eyes")
            .setContentText("Your focus session is over. Tap to start a 20-second eye rest.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(notificationId, notification)
    }

    fun cancelNotification(context: Context, ownerUserId: String? = null) {
        val manager = context.getSystemService(NotificationManager::class.java)
        if (ownerUserId != null) {
            manager.cancel(notificationIdForUser(ownerUserId))
        } else {
            manager.cancelAll()
        }
    }

    private fun notificationIdForUser(userId: String): Int {
        return NOTIFICATION_ID_BASE + (userId.hashCode() and 0xFFFF)
    }
}
