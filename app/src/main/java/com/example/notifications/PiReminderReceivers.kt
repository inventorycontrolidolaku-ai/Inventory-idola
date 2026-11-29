package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.modules.jadwalpi.data.model.JadwalDateUtils
import com.example.modules.jadwalpi.data.remote.JadwalPiRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class PiReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val slot = PiReminderSlot.fromKey(intent?.getStringExtra(PiReminderConfig.EXTRA_SLOT_KEY))
            ?: return
        val appContext = context.applicationContext

        // Always reschedule the next occurrence when enabled
        if (PiReminderConfig.isReminderEnabled(appContext)) {
            PiReminderScheduler.scheduleSlot(appContext, slot)
        } else {
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val todayIso = JadwalDateUtils.todayIso()
                if (PiReminderConfig.getLastSentDate(appContext, slot) == todayIso) {
                    return@launch
                }

                val repo = JadwalPiRepository(appContext)
                var dataset = repo.getCachedDataset()

                // Try a fast background refresh only if network is connected so weak/offline
                // signals seamlessly rely on the local cache without blocking or failing.
                if (isNetworkConnected(appContext)) {
                    val fresh = withTimeoutOrNull(8_000L) {
                        repo.fetchSchedule(forceSheet = false).getOrNull()
                    }
                    if (fresh != null) {
                        dataset = fresh
                    }
                }

                val summary = PiReminderConfig.getTodayScheduleSummary(
                    context = appContext,
                    datasetOverride = dataset
                )

                // Mandatory trigger rule: ONLY post notification if today has an active PI schedule
                if (summary.hasScheduleToday) {
                    val result = PiReminderNotificationHelper.postReminderNotification(
                        context = appContext,
                        slot = slot,
                        summary = summary,
                        isTest = false
                    )
                    if (result is NotificationPostResult.Sent) {
                        PiReminderConfig.markSentToday(appContext, slot, todayIso)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun isNetworkConnected(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}

class PiReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            PiReminderScheduler.syncScheduleState(context.applicationContext)
        }
    }
}
