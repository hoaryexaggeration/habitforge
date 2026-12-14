package com.habitforge.app.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.habitforge.app.alarm.AlarmReceiver
import java.time.LocalDateTime
import java.time.ZoneId

class AlarmScheduler(private val context: Context) {

    private val alarmManager: AlarmManager? =
        context.getSystemService(AlarmManager::class.java)

    fun canScheduleExact(): Boolean =
        Build.VERSION.SDK_INT < 31 || alarmManager?.canScheduleExactAlarms() == true

    fun schedule(
        id: Long,
        triggerType: String,
        title: String,
        body: String,
        when_: LocalDateTime,
        notificationId: Int,
        habitId: Long? = null,
    ) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_FIRE
            data = Uri.parse("habitforge://alarm/$triggerType/$id")
            putExtra(Keys.EXTRA_TRIGGER_TYPE, triggerType)
            putExtra(Keys.EXTRA_TRIGGER_ID, id)
            putExtra(Keys.EXTRA_TITLE, title)
            putExtra(Keys.EXTRA_BODY, body)
            putExtra(Keys.EXTRA_NOTIFICATION_ID, notificationId)
            if (habitId != null) putExtra(Keys.EXTRA_HABIT_ID, habitId)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            stableRequestCode(triggerType, id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val epochMillis = when_.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val manager = alarmManager ?: return
        if (canScheduleExact()) {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, epochMillis, pending)
        } else {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, epochMillis, pending)
        }
    }

    fun cancel(triggerType: String, id: Long) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_FIRE
            data = Uri.parse("habitforge://alarm/$triggerType/$id")
        }
        val pending = PendingIntent.getBroadcast(
            context,
            stableRequestCode(triggerType, id),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pending != null) alarmManager?.cancel(pending)
    }

    private fun stableRequestCode(triggerType: String, id: Long): Int =
        ((triggerType.hashCode() * 31) + id.hashCode()) and Int.MAX_VALUE

    companion object {
        const val ACTION_FIRE = "com.habitforge.app.ALARM_FIRE"
    }
}
