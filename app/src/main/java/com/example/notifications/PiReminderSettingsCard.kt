package com.example.notifications

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.NotificationsPaused
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.modules.jadwalpi.data.model.JadwalDateUtils
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubBlueContainer
import com.example.ui.theme.HubBlueSoft
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubResponsivePair
import com.example.ui.theme.HubRoyalBlue
import com.example.ui.theme.HubStatusSuccess
import com.example.ui.theme.HubStatusSuccessBg
import com.example.ui.theme.HubStatusWarning
import com.example.ui.theme.HubStatusWarningBg
import com.example.ui.theme.HubSubtleBg
import com.example.ui.theme.HubSurfaceColor
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.minActionHeight

@Composable
fun PiReminderSettingsCard(
    modifier: Modifier = Modifier,
    cacheRefreshKey: Any? = null,
    onFeedbackMessage: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isEnabled by remember { mutableStateOf(PiReminderConfig.isReminderEnabled(context)) }
    var hasPermission by remember { mutableStateOf(PiReminderNotificationHelper.hasNotificationPermission(context)) }
    var scheduleSummary by remember { mutableStateOf(PiReminderConfig.getTodayScheduleSummary(context)) }
    var pendingTestSlot by remember { mutableStateOf<PiReminderSlot?>(null) }
    var statusBannerText by remember { mutableStateOf<String?>(null) }

    fun refreshLocalState() {
        isEnabled = PiReminderConfig.isReminderEnabled(context)
        hasPermission = PiReminderNotificationHelper.hasNotificationPermission(context)
        scheduleSummary = PiReminderConfig.getTodayScheduleSummary(context)
    }

    LaunchedEffect(cacheRefreshKey) {
        refreshLocalState()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshLocalState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun executeTestNotification(slot: PiReminderSlot) {
        when (val result = PiReminderNotificationHelper.postReminderNotification(
            context = context,
            slot = slot,
            summary = scheduleSummary,
            isTest = true
        )) {
            is NotificationPostResult.Sent -> {
                val msg = "Notifikasi uji \"${slot.title}\" berhasil dikirim."
                statusBannerText = msg
                onFeedbackMessage?.invoke(msg)
            }
            is NotificationPostResult.PermissionDenied -> {
                val msg = "Izin notifikasi belum aktif. Aktifkan izin notifikasi di perangkat."
                statusBannerText = msg
                onFeedbackMessage?.invoke(msg)
            }
            is NotificationPostResult.Failed -> {
                statusBannerText = result.reason
                onFeedbackMessage?.invoke(result.reason)
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        PiReminderConfig.setPermissionPrompted(context, true)
        hasPermission = granted && PiReminderNotificationHelper.hasNotificationPermission(context)
        if (hasPermission) {
            PiReminderScheduler.syncScheduleState(context)
            val queued = pendingTestSlot
            pendingTestSlot = null
            if (queued != null) {
                executeTestNotification(queued)
            } else {
                val msg = "Izin notifikasi diaktifkan."
                statusBannerText = msg
                onFeedbackMessage?.invoke(msg)
            }
        } else {
            pendingTestSlot = null
            val msg = "Izin notifikasi ditolak. Aktifkan lewat Pengaturan Aplikasi."
            statusBannerText = msg
            onFeedbackMessage?.invoke(msg)
        }
    }

    fun triggerTestWithPermissionCheck(slot: PiReminderSlot) {
        if (PiReminderNotificationHelper.hasNotificationPermission(context)) {
            executeTestNotification(slot)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingTestSlot = slot
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
            runCatching { context.startActivity(intent) }
        }
    }

    val spec = LocalHubViewportSpec.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
        border = BorderStroke(1.dp, HubCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(spec.cardPadding),
            verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)
        ) {
            // Header + Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isEnabled) HubBlueSoft else HubSubtleBg,
                    modifier = Modifier.size(42.dp)
                ) {
                    Icon(
                        imageVector = if (isEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                        contentDescription = null,
                        tint = if (isEnabled) HubAccent else HubInkMuted,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pengingat Jadwal PI Otomatis",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = HubInkPrimary
                    )
                    Text(
                        text = if (isEnabled) "Aktif pada 07:55 & 18:00 WIB" else "Pengingat dinonaktifkan",
                        fontSize = 11.5.sp,
                        color = if (isEnabled) HubAccent else HubInkMuted,
                        fontWeight = FontWeight.Medium
                    )
                }

                Switch(
                    checked = isEnabled,
                    onCheckedChange = { checked ->
                        isEnabled = checked
                        PiReminderConfig.setReminderEnabled(context, checked)
                        PiReminderScheduler.syncScheduleState(context)
                        if (checked && !hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        val msg = if (checked) {
                            "Pengingat otomatis Jadwal PI diaktifkan."
                        } else {
                            "Pengingat otomatis Jadwal PI dinonaktifkan."
                        }
                        statusBannerText = msg
                        onFeedbackMessage?.invoke(msg)
                    },
                    modifier = Modifier.testTag("switch_pi_reminder_enabled"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = HubRoyalBlue
                    )
                )
            }

            // Trigger condition & schedule info
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = HubSubtleBg,
                border = BorderStroke(1.dp, HubCardBorder.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Hanya muncul jika hari ini ada Jadwal PI aktif:",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = HubInkPrimary
                    )
                    Text(
                        text = "• 07:55 — Pengingat Absensi Masuk & HRIS",
                        fontSize = 11.5.sp,
                        color = HubInkMuted
                    )
                    Text(
                        text = "• 18:00 — Pengingat Absensi Pulang & Form Jam Lebih",
                        fontSize = 11.5.sp,
                        color = HubInkMuted
                    )
                }
            }

            // Local Cache Today Status
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (scheduleSummary.hasScheduleToday) HubStatusSuccessBg else HubBlueSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    val todayFormatted = JadwalDateUtils.formatMediumDateId(scheduleSummary.todayIso)
                    Text(
                        text = when {
                            !scheduleSummary.hasCache ->
                                "Hari ini ($todayFormatted): Menunggu sinkronisasi cache Jadwal PI"
                            scheduleSummary.hasScheduleToday ->
                                "Hari ini ($todayFormatted): Ada ${scheduleSummary.storeCount} jadwal PI aktif"
                            else ->
                                "Hari ini ($todayFormatted): Tidak ada jadwal PI"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (scheduleSummary.hasScheduleToday) HubStatusSuccess else HubAccent
                    )
                    if (scheduleSummary.hasScheduleToday) {
                        val preview = scheduleSummary.scheduledStoreNames.take(3).joinToString(", ") +
                            if (scheduleSummary.storeCount > 3) " (+${scheduleSummary.storeCount - 3} lainnya)" else ""
                        Text(
                            text = preview,
                            fontSize = 11.sp,
                            color = HubInkPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Cache lokal offline: ${scheduleSummary.formattedCacheTime()}",
                        fontSize = 10.5.sp,
                        color = HubInkMuted
                    )
                }
            }

            // Permission banner if denied
            if (!hasPermission) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = HubStatusWarningBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsPaused,
                            contentDescription = null,
                            tint = HubStatusWarning,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Izin notifikasi belum aktif.",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HubStatusWarning,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.fromParts("package", context.packageName, null)
                                    }
                                    runCatching { context.startActivity(intent) }
                                }
                            },
                            modifier = Modifier
                                .minActionHeight()
                                .testTag("btn_grant_notification_permission")
                        ) {
                            Text("Izinkan", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HubStatusWarning)
                        }
                    }
                }
            }

            // Test Notification Controls (ignores date/time requirements)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Tes Notifikasi (abaikan syarat tanggal & jam)",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HubInkMuted
                )
                HubResponsivePair(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalSpacing = 8.dp,
                    verticalSpacing = 8.dp,
                    first = { mod ->
                        OutlinedButton(
                            onClick = { triggerTestWithPermissionCheck(PiReminderSlot.MORNING) },
                            border = BorderStroke(1.dp, HubAccent.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = HubAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = mod
                                .minActionHeight()
                                .testTag("btn_test_notif_morning")
                        ) {
                            Icon(
                                imageVector = Icons.Default.WbSunny,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Tes Pagi",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    },
                    second = { mod ->
                        OutlinedButton(
                            onClick = { triggerTestWithPermissionCheck(PiReminderSlot.EVENING) },
                            border = BorderStroke(1.dp, HubBlueContainer),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = HubAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = mod
                                .minActionHeight()
                                .testTag("btn_test_notif_evening")
                        ) {
                            Icon(
                                imageVector = Icons.Default.NightsStay,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Tes Sore",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                )
            }

            if (!statusBannerText.isNullOrBlank()) {
                Text(
                    text = statusBannerText.orEmpty(),
                    fontSize = 11.sp,
                    color = HubAccent,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
