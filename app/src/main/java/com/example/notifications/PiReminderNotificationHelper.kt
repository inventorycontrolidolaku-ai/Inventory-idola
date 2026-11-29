package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

sealed class NotificationPostResult {
    data object Sent : NotificationPostResult()
    data object PermissionDenied : NotificationPostResult()
    data class Failed(val reason: String) : NotificationPostResult()
}

object PiReminderNotificationHelper {

    const val CHANNEL_ID = "pi_schedule_reminder_channel"
    private const val CHANNEL_NAME = "Pengingat Jadwal PI & Absensi"
    private const val CHANNEL_DESC =
        "Pengingat otomatis pagi (07:55) dan sore (18:00) saat terdapat jadwal PI hari ini."

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESC
            enableVibration(true)
            enableLights(true)
        }
        manager.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        val permOk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        if (!permOk) return false
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun postReminderNotification(
        context: Context,
        slot: PiReminderSlot,
        summary: TodayScheduleSummary,
        isTest: Boolean = false
    ): NotificationPostResult {
        if (!hasNotificationPermission(context)) {
            return NotificationPostResult.PermissionDenied
        }

        ensureChannel(context)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(PiReminderConfig.EXTRA_TARGET_MODULE, slot.targetModuleKey)
            putExtra(PiReminderConfig.EXTRA_DATE_ISO, summary.todayIso)
            putExtra(PiReminderConfig.EXTRA_SLOT_KEY, slot.key)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            slot.requestCode + if (isTest) 50 else 0,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val largeIcon = com.example.modules.pi.util.ImageUtils.decodeSampledResourceBitmap(
            context = context,
            resId = R.drawable.logo_inventory_control,
            maxDim = 192
        )

        val subText = when {
            isTest -> "Mode Uji Notifikasi"
            summary.storeCount == 1 -> "Jadwal PI: ${summary.scheduledStoreNames.first()}"
            summary.storeCount > 1 -> "Jadwal PI Hari Ini: ${summary.storeCount} Toko"
            else -> "Jadwal PI Hari Ini"
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_pi_reminder)
            .setContentTitle(slot.title)
            .setContentText(slot.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(slot.body))
            .setSubText(subText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (largeIcon != null) {
            builder.setLargeIcon(largeIcon)
        }

        return try {
            val notifId = if (isTest) slot.notificationId + 50 else slot.notificationId
            NotificationManagerCompat.from(context).notify(notifId, builder.build())
            NotificationPostResult.Sent
        } catch (se: SecurityException) {
            NotificationPostResult.PermissionDenied
        } catch (e: Exception) {
            NotificationPostResult.Failed(e.message ?: "Gagal mengirim notifikasi")
        }
    }
}
