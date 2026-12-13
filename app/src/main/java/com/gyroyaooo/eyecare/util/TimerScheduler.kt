package com.gyroyaooo.eyecare.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.gyroyaooo.eyecare.BuildConfig

sealed interface TimerScheduleResult {
    data object ExactScheduled : TimerScheduleResult
    data object InexactScheduled : TimerScheduleResult
    data class Failed(val reason: String) : TimerScheduleResult
}

object TimerScheduler {

    @Deprecated("Use TimerAlarmIdentity.requestCode(userId, timerId).")
    fun getRequestCodeForUser(userId: String): Int {
        return TimerAlarmIdentity.requestCode(userId, "timer_$userId")
    }

    fun scheduleTimerEnd(context: Context, endTimeMillis: Long, timerId: String): TimerScheduleResult {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            ?: return TimerScheduleResult.Failed("AlarmManager not available")

        val userId = timerId.removePrefix("timer_")
        val intent = TimerAlarmIdentity.buildIntent(context, userId, timerId)
            .putExtra(TimerAlarmIdentity.EXTRA_TIMER_END_TIME, endTimeMillis)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            TimerAlarmIdentity.requestCode(userId, timerId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, endTimeMillis, pendingIntent)
                TimerScheduleResult.ExactScheduled
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, endTimeMillis, pendingIntent)
                TimerScheduleResult.InexactScheduled
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, endTimeMillis, pendingIntent)
            TimerScheduleResult.ExactScheduled
        }
    }

    fun cancelTimerEnd(context: Context, timerId: String?) {
        if (timerId.isNullOrBlank()) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val userId = timerId.removePrefix("timer_")
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            TimerAlarmIdentity.requestCode(userId, timerId),
            TimerAlarmIdentity.buildIntent(context, userId, timerId),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun cleanupUserTimerOnLogout(context: Context, userId: String) {
        val timerPrefs = context.getSharedPreferences("eyecare_timer_state_$userId", Context.MODE_PRIVATE)
        val timerId = timerPrefs.getString("timer_id", null) ?: "timer_$userId"
        cancelTimerEnd(context, timerId)
        TimerNotificationHelper.cancelNotification(context, userId)
        timerPrefs.edit().clear().apply()
    }
}

class TimerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TimerAlarmIdentity.ACTION_TIMER_EXPIRED) {
            debugLog("Ignoring timer alarm with unexpected action: ${intent.action}")
            return
        }

        val ownerUserId = intent.getStringExtra(TimerAlarmIdentity.EXTRA_TIMER_OWNER_USER_ID)
        val timerId = intent.getStringExtra(TimerAlarmIdentity.EXTRA_TIMER_ID)
        if (ownerUserId.isNullOrBlank() || timerId.isNullOrBlank()) {
            debugLog("Ignoring timer alarm without owner or timer id.")
            return
        }

        val prefs = context.getSharedPreferences("eyecare_timer_state_$ownerUserId", Context.MODE_PRIVATE)
        val savedOwner = prefs.getString("timer_owner_user_id", null)
        val savedTimerId = prefs.getString("timer_id", null)
        val savedStatus = prefs.getString("timer_status", null)
        val savedEndTime = prefs.getLong("timer_end_time", 0L)
        val now = System.currentTimeMillis()

        when {
            savedOwner != ownerUserId -> {
                debugLog("Ignoring timer alarm for mismatched owner.")
                return
            }
            savedTimerId != timerId -> {
                debugLog("Ignoring stale or superseded timer alarm.")
                return
            }
            savedStatus != "RUNNING" -> {
                debugLog("Ignoring timer alarm with status=$savedStatus.")
                return
            }
            savedEndTime <= 0L -> {
                debugLog("Ignoring timer alarm without persisted end time.")
                return
            }
            now + EARLY_ALARM_TOLERANCE_MILLIS < savedEndTime -> {
                debugLog("Ignoring early timer alarm.")
                return
            }
        }

        TimerNotificationHelper.sendBreakNotification(context, ownerUserId, timerId)
        prefs.edit().clear().commit()
    }

    private fun debugLog(message: String) {
        if (BuildConfig.DEBUG) {
            Log.d(TAG, message)
        }
    }

    companion object {
        private const val TAG = "TimerAlarmReceiver"
        private const val EARLY_ALARM_TOLERANCE_MILLIS = 1_000L
    }
}
