package com.example.notifications

import android.content.Context
import com.example.modules.jadwalpi.data.model.JadwalDateUtils
import com.example.modules.jadwalpi.data.model.JadwalPiDataset
import com.example.modules.jadwalpi.data.remote.JadwalPiRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class PiReminderSlot(
    val key: String,
    val hour: Int,
    val minute: Int,
    val requestCode: Int,
    val notificationId: Int,
    val title: String,
    val body: String,
    val targetModuleKey: String
) {
    MORNING(
        key = "morning",
        hour = 7,
        minute = 55,
        requestCode = 10755,
        notificationId = 40755,
        title = "Pengingat Absensi",
        body = "Selamat Beraktivitas. Jangan lupa absensi masuk. Jika tukar off, izin, sakit, atau cuti, jangan lupa segera input di HRIS.",
        targetModuleKey = "JADWAL_PI"
    ),
    EVENING(
        key = "evening",
        hour = 18,
        minute = 0,
        requestCode = 11800,
        notificationId = 41800,
        title = "Pengingat Absensi Pulang & Lembur",
        body = "Jangan lupa absensi pulang! Jika kegiatan PI hari ini lembur, segera isi form Pengajuan Jam Lebih.",
        targetModuleKey = "FORM_JAM_LEBIH"
    );

    companion object {
        fun fromKey(key: String?): PiReminderSlot? = entries.firstOrNull { it.key == key }
    }
}

data class TodayScheduleSummary(
    val todayIso: String,
    val scheduledStoreNames: List<String>,
    val hasCache: Boolean,
    val lastCacheUpdatedMillis: Long
) {
    val hasScheduleToday: Boolean get() = scheduledStoreNames.isNotEmpty()
    val storeCount: Int get() = scheduledStoreNames.size

    fun formattedCacheTime(): String {
        if (lastCacheUpdatedMillis <= 0L) return "Belum ada cache lokal"
        val fmt = SimpleDateFormat("dd MMM HH:mm", Locale("id", "ID")).apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        }
        return fmt.format(Date(lastCacheUpdatedMillis))
    }
}

object PiReminderConfig {
    private const val PREFS_NAME = "pi_reminder_prefs"
    private const val KEY_ENABLED = "pi_reminder_enabled"
    private const val KEY_PERMISSION_PROMPTED = "pi_reminder_permission_prompted"
    private const val KEY_LAST_MORNING_DATE = "pi_reminder_last_morning_date"
    private const val KEY_LAST_EVENING_DATE = "pi_reminder_last_evening_date"

    const val EXTRA_TARGET_MODULE = "extra_pi_reminder_target_module"
    const val EXTRA_DATE_ISO = "extra_pi_reminder_date_iso"
    const val EXTRA_SLOT_KEY = "extra_pi_reminder_slot"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isReminderEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ENABLED, true)

    fun setReminderEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun wasPermissionPrompted(context: Context): Boolean =
        prefs(context).getBoolean(KEY_PERMISSION_PROMPTED, false)

    fun setPermissionPrompted(context: Context, prompted: Boolean) {
        prefs(context).edit().putBoolean(KEY_PERMISSION_PROMPTED, prompted).apply()
    }

    fun getLastSentDate(context: Context, slot: PiReminderSlot): String = when (slot) {
        PiReminderSlot.MORNING -> prefs(context).getString(KEY_LAST_MORNING_DATE, "").orEmpty()
        PiReminderSlot.EVENING -> prefs(context).getString(KEY_LAST_EVENING_DATE, "").orEmpty()
    }

    fun markSentToday(context: Context, slot: PiReminderSlot, todayIso: String) {
        val key = when (slot) {
            PiReminderSlot.MORNING -> KEY_LAST_MORNING_DATE
            PiReminderSlot.EVENING -> KEY_LAST_EVENING_DATE
        }
        prefs(context).edit().putString(key, todayIso).apply()
    }

    fun getTodayScheduleSummary(
        context: Context,
        datasetOverride: JadwalPiDataset? = null
    ): TodayScheduleSummary {
        val repo = JadwalPiRepository(context.applicationContext)
        val dataset = datasetOverride ?: repo.getCachedDataset()
        val todayIso = JadwalDateUtils.todayIso()
        val updatedAt = repo.getLastCacheUpdatedMillis()

        if (dataset == null) {
            return TodayScheduleSummary(
                todayIso = todayIso,
                scheduledStoreNames = emptyList(),
                hasCache = false,
                lastCacheUpdatedMillis = updatedAt
            )
        }

        val storeNames = findActiveScheduledStoreNames(dataset, todayIso)
        return TodayScheduleSummary(
            todayIso = todayIso,
            scheduledStoreNames = storeNames,
            hasCache = true,
            lastCacheUpdatedMillis = if (updatedAt > 0L) updatedAt else System.currentTimeMillis()
        )
    }

    fun findActiveScheduledStoreNames(
        dataset: JadwalPiDataset,
        dateIso: String
    ): List<String> {
        return dataset.events
            .asSequence()
            .filter { it.dateIso == dateIso }
            .mapNotNull { ev ->
                val store = dataset.stores.getOrNull(ev.storeIndex) ?: return@mapNotNull null
                if (!store.aktif) return@mapNotNull null
                store.nama.ifBlank { store.kode }.ifBlank { "Toko #${ev.storeIndex + 1}" }
            }
            .distinct()
            .toList()
    }
}
