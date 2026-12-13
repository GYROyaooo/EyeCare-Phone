package com.gyroyaooo.eyecare.util

import android.content.Context
import android.content.Intent
import android.net.Uri

object TimerAlarmIdentity {
    const val ACTION_TIMER_EXPIRED = "com.gyroyaooo.eyecare.ACTION_TIMER_EXPIRED"
    const val EXTRA_TIMER_OWNER_USER_ID = "timer_owner_user_id"
    const val EXTRA_TIMER_ID = "timer_id"
    const val EXTRA_TIMER_END_TIME = "end_time"

    fun buildIntent(
        context: Context,
        userId: String,
        timerId: String
    ): Intent {
        return Intent(context, TimerAlarmReceiver::class.java).apply {
            action = ACTION_TIMER_EXPIRED
            data = Uri.parse(
                "eyecare://timer/" +
                    Uri.encode(userId) +
                    "/" +
                    Uri.encode(timerId)
            )
            putExtra(EXTRA_TIMER_OWNER_USER_ID, userId)
            putExtra(EXTRA_TIMER_ID, timerId)
        }
    }

    fun requestCode(userId: String, timerId: String): Int {
        var result = 17
        result = 31 * result + userId.hashCode()
        result = 31 * result + timerId.hashCode()
        return result and 0x7fffffff
    }
}

const val EXTRA_TIMER_OWNER_USER_ID = TimerAlarmIdentity.EXTRA_TIMER_OWNER_USER_ID
const val EXTRA_TIMER_ID = TimerAlarmIdentity.EXTRA_TIMER_ID
