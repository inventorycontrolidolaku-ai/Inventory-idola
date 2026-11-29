package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.AlarmManagerCompat
import java.util.Calendar
import java.util.TimeZone

object PiReminderScheduler {

    private val JAKARTA_TZ: TimeZone = TimeZone.getTimeZone("Asia/Jakarta")

    fun syncScheduleState(context: Context) {
        val appContext = context.applicationContext
        PiReminderNotificationHelper.ensureChannel(appContext)
        if (PiReminderConfig.isReminderEnabled(appContext)) {
            scheduleAllReminders(appContext)
        } else {
            cancelAllReminders(appContext)
        }
    }

    fun scheduleAllReminders(context: Context) {
        val appContext = context.applicationContext
        PiReminderNotificationHelper.ensureChannel(appContext)
        scheduleSlot(appContext, PiReminderSlot.MORNING)
        scheduleSlot(appContext, PiReminderSlot.EVENING)
    }

    fun scheduleSlot(context: Context, slot: PiReminderSlot) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildReceiverPendingIntent(appContext, slot)
        val triggerAtMillis = nextTriggerTimeMillis(slot.hour, slot.minute)

        // Use setAndAllowWhileIdle so reminders work reliably across Doze without requiring
        // restricted SCHEDULE_EXACT_ALARM permission.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            AlarmManagerCompat.setAndAllowWhileIdle(
                alarmManager,
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    fun cancelAllReminders(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        PiReminderSlot.entries.forEach { slot ->
            val pendingIntent = buildReceiverPendingIntent(appContext, slot)
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun nextTriggerTimeMillis(
        hour: Int,
        minute: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val cal = Calendar.getInstance(JAKARTA_TZ).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= nowMillis) {
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.timeInMillis
    }

    private fun buildReceiverPendingIntent(context: Context, slot: PiReminderSlot): PendingIntent {
        val intent = Intent(context, PiReminderReceiver::class.java).apply {
            action = "com.example.notifications.ACTION_PI_REMINDER_${slot.key.uppercase()}"
            putExtra(PiReminderConfig.EXTRA_SLOT_KEY, slot.key)
        }
        return PendingIntent.getBroadcast(
            context,
            slot.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
