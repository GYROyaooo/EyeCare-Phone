package com.gyroyaooo.eyecare.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class TimerBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        // Check all user-specific timer states and reschedule as needed
        val usersPrefs = context.getSharedPreferences("eyecare_users", Context.MODE_PRIVATE)
        val usersJson = usersPrefs.getString("users_list", null) ?: return
        try {
            val arr = org.json.JSONArray(usersJson)
            for (i in 0 until arr.length()) {
                val userId = arr.getJSONObject(i).getString("id")
                val timerPrefs = context.getSharedPreferences("eyecare_timer_state_$userId", Context.MODE_PRIVATE)
                val savedEndTime = timerPrefs.getLong("timer_end_time", 0L)
                val savedStatus = timerPrefs.getString("timer_status", null)
                val timerId = timerPrefs.getString("timer_id", null) ?: "timer_$userId"
                val savedOwner = timerPrefs.getString("timer_owner_user_id", null) ?: userId

                if (savedOwner == userId && savedEndTime > 0 && savedStatus == "RUNNING") {
                    val now = System.currentTimeMillis()
                    if (savedEndTime > now) {
                        TimerScheduler.scheduleTimerEnd(context, savedEndTime, timerId)
                    } else {
                        TimerNotificationHelper.sendBreakNotification(context, userId, timerId)
                        timerPrefs.edit().clear().apply()
                    }
                    // Continue checking other users; do not break after first found
                }
            }
        } catch (e: Exception) {
            Log.e("TimerBootReceiver", "Failed to reschedule timers on boot", e)
        }
    }
}
