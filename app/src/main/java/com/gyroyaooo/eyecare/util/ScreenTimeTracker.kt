package com.gyroyaooo.eyecare.util

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Process
import android.provider.Settings
import android.util.Log
import com.gyroyaooo.eyecare.BuildConfig
import java.util.Calendar

object ScreenTimeTracker {

    private const val TAG = "ScreenTimeTracker"

    fun isPermissionGranted(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun openPermissionSettings(context: Context) {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun getTodayScreenTime(context: Context): Long {
        if (!isPermissionGranted(context)) {
            if (BuildConfig.DEBUG) Log.d(TAG, "Permission not granted")
            return 0L
        }

        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTime = calendar.timeInMillis
        val endTime = System.currentTimeMillis()

        // Primary: queryUsageStats with INTERVAL_BEST for today's live data
        val usageStats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_BEST,
            startTime,
            endTime
        )

        var totalTime = 0L
        usageStats.forEach { stats ->
            totalTime += stats.totalTimeInForeground
        }

        if (BuildConfig.DEBUG) Log.d(TAG, "queryUsageStats returned ${usageStats.size} entries, totalTime=$totalTime")

        // Fallback: if queryUsageStats returns 0, use UsageEvents
        if (totalTime == 0L) {
            totalTime = getScreenTimeFromEvents(usageStatsManager, startTime, endTime)
            if (BuildConfig.DEBUG) Log.d(TAG, "UsageEvents fallback totalTime=$totalTime")
        }

        return totalTime
    }

    private fun getScreenTimeFromEvents(
        usageStatsManager: UsageStatsManager,
        startTime: Long,
        endTime: Long
    ): Long {
        val usageEvents = usageStatsManager.queryEvents(startTime, endTime)
        val foregroundStartMap = mutableMapOf<String, Long>()
        var totalTime = 0L
        val event = UsageEvents.Event()

        while (usageEvents.hasNextEvent()) {
            usageEvents.getNextEvent(event)
            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> {
                    foregroundStartMap[event.packageName] = event.timeStamp
                }
                UsageEvents.Event.MOVE_TO_BACKGROUND,
                UsageEvents.Event.ACTIVITY_STOPPED -> {
                    val start = foregroundStartMap.remove(event.packageName)
                    if (start != null && event.timeStamp > start) {
                        totalTime += event.timeStamp - start
                    }
                }
            }
        }

        // Apps still in foreground — count until endTime
        val now = System.currentTimeMillis()
        foregroundStartMap.values.forEach { start ->
            if (now > start) {
                totalTime += now - start
            }
        }

        return totalTime
    }

    fun formatScreenTime(millis: Long): String {
        if (millis <= 0) return "0m"
        val totalMinutes = millis / 1000 / 60
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
    }
}
