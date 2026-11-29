package com.example.modules.jadwalpi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.jadwalpi.data.model.EnrichedJadwalEvent
import com.example.modules.jadwalpi.data.model.JadwalDateUtils
import com.example.modules.jadwalpi.data.model.JadwalStatus
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubBlueContainer
import com.example.ui.theme.HubBlueSoft
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubRoyalBlue
import com.example.ui.theme.HubStatusError
import com.example.ui.theme.HubStatusErrorBg
import com.example.ui.theme.HubStatusSuccess
import com.example.ui.theme.HubStatusSuccessBg
import com.example.ui.theme.HubStatusWarning
import com.example.ui.theme.HubStatusWarningBg
import com.example.ui.theme.HubSubtleBg
import com.example.ui.theme.HubSurfaceColor
import com.example.ui.theme.HubResponsivePair
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.StoreNameBanner
import com.example.ui.theme.minActionHeight

@Composable
fun statusColors(status: JadwalStatus): Triple<Color, Color, Color> = when (status) {
    JadwalStatus.DONE -> Triple(HubStatusSuccessBg, HubStatusSuccess, HubStatusSuccess)
    JadwalStatus.TODAY -> Triple(HubStatusWarningBg, HubStatusWarning, HubStatusWarning)
    JadwalStatus.PLAN -> Triple(HubBlueContainer, HubAccent, HubAccent)
    JadwalStatus.LATE -> Triple(HubStatusErrorBg, HubStatusError, HubStatusError)
    JadwalStatus.HIST -> Triple(HubSubtleBg, HubInkMuted, HubInkMuted)
}

@Composable
fun JadwalStatusPill(
    status: JadwalStatus,
    labelOverride: String? = null,
    modifier: Modifier = Modifier
) {
    val (bg, textColor, dotColor) = statusColors(status)
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = labelOverride ?: status.label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun JadwalCountdownChip(
    label: String,
    isUrgent: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = if (isUrgent) HubStatusErrorBg else HubBlueSoft
    val fg = if (isUrgent) HubStatusError else HubAccent
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        modifier = modifier
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun JadwalDateBox(
    dateIso: String,
    isDone: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = if (isDone) HubStatusSuccessBg else HubBlueSoft
    val fg = if (isDone) HubStatusSuccess else HubAccent
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        modifier = modifier.width(52.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = JadwalDateUtils.shortMonthUpper(dateIso),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = fg
            )
            Text(
                text = JadwalDateUtils.dayNumber(dateIso),
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = fg,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun JadwalAgendaHeroCard(
    event: EnrichedJadwalEvent,
    onOpenDetail: () -> Unit,
    onCreateBaSebelum: () -> Unit,
    onCreateBaSetelah: () -> Unit,
    onCreateMonitoringPi: () -> Unit,
    onCreateIdentifikasiPi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (_, _, accentColor) = statusColors(event.status)
    val spec = LocalHubViewportSpec.current
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .testTag("jadwal_agenda_card_${event.key}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
        border = BorderStroke(1.dp, HubCardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(modifier = Modifier.padding(spec.cardPadding)) {
            // Top bar: Countdown + Jam WIB + Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    JadwalCountdownChip(
                        label = event.countdownLabel,
                        isUrgent = event.status == JadwalStatus.LATE || event.dayDiffFromToday in 0..1
                    )
                    if (event.jamWib.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = HubInkMuted,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "${event.jamWib} WIB",
                                fontSize = 11.5.sp,
                                color = HubInkMuted,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                JadwalStatusPill(status = event.status)
            }

            Spacer(Modifier.height(10.dp))

            // Color-coded Store Banner (consistent with Riwayat v4.0)
            StoreNameBanner(
                storeName = event.store.nama,
                trailingContent = {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.White.copy(alpha = 0.88f)
                    ) {
                        Text(
                            text = if (event.store.team.isNotBlank()) "Tim ${event.store.team}" else "PI #${event.round}",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = HubRoyalBlue,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            )

            Spacer(Modifier.height(8.dp))

            // Sub-info: Area • ASPV • PI Global Round
            val subParts = buildList {
                add("PI Global ${event.round}")
                if (event.store.area.isNotBlank()) add(event.store.area)
                if (event.store.aspv.isNotBlank()) add("ASPV ${event.store.aspv}")
            }.joinToString(" • ")
            Text(
                text = subParts,
                fontSize = 12.sp,
                color = HubInkMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (event.store.budget || !event.store.aktif) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (event.store.budget) {
                        Surface(shape = RoundedCornerShape(50), color = HubStatusWarningBg) {
                            Text(
                                text = "Butuh Budget",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = HubStatusWarning,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (!event.store.aktif) {
                        Surface(shape = RoundedCornerShape(50), color = HubSubtleBg) {
                            Text(
                                text = "Toko Tidak Aktif",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = HubInkMuted,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Embedded 3-Module PI Sync Checklist Box (Monitoring Hasil PI hidden temporarily)
            val visibleCompletedCount = listOf(event.hasBaSebelum, event.hasBaSetelah, event.hasIdentifikasiPi).count { it }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = HubSubtleBg,
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(11.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sinkronisasi Input PI",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = HubInkPrimary
                        )
                        val countBg = if (visibleCompletedCount > 0 || event.status == JadwalStatus.DONE) HubStatusSuccessBg else HubBlueContainer
                        val countFg = if (visibleCompletedCount > 0 || event.status == JadwalStatus.DONE) HubStatusSuccess else HubAccent
                        Surface(shape = RoundedCornerShape(50), color = countBg) {
                            Text(
                                text = "$visibleCompletedCount/3 Terinput",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = countFg,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    BaChecklistMiniRow(
                        title = "BA Sebelum PI",
                        isDone = event.hasBaSebelum,
                        doneSubtitle = event.matchedBaSebelum?.let { JadwalDateUtils.formatMediumDateId(it.dateIso) },
                        onClick = onCreateBaSebelum
                    )
                    BaChecklistMiniRow(
                        title = "BA Setelah PI",
                        isDone = event.hasBaSetelah,
                        doneSubtitle = event.matchedBaSetelah?.let {
                            "Selisih ${JadwalDateUtils.formatRupiah(it.selisih)}"
                        },
                        onClick = onCreateBaSetelah
                    )
                    BaChecklistMiniRow(
                        title = "Identifikasi Hasil PI",
                        isDone = event.hasIdentifikasiPi,
                        doneSubtitle = event.matchedIdentifikasiPi?.let { iden ->
                            "${iden.skuCount} SKU • ${JadwalDateUtils.formatRupiah(iden.totalSelisihRp)}"
                        },
                        onClick = onCreateIdentifikasiPi
                    )

                    if (!event.isRealizedByAppInput && event.realisasiSheetDate != null) {
                        Text(
                            text = "Terealisasi di Spreadsheet: ${JadwalDateUtils.formatMediumDateId(event.realisasiSheetDate)}",
                            fontSize = 11.sp,
                            color = HubStatusSuccess,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            if (event.leaderNames.isNotBlank() || event.store.team.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = null,
                            tint = HubAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = event.leaderNames.ifBlank {
                                event.teamInfo?.label ?: "Tim ${event.store.team}"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HubInkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Detail →",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = HubAccent
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Quick Action Buttons (Row 1: BA Sebelum & BA Setelah PI; Row 2: Identifikasi PI)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HubResponsivePair(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalSpacing = 8.dp,
                    verticalSpacing = 8.dp,
                    first = { mod ->
                        if (!event.hasBaSebelum) {
                            Button(
                                onClick = onCreateBaSebelum,
                                colors = ButtonDefaults.buttonColors(containerColor = HubRoyalBlue),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = mod
                                    .minActionHeight()
                                    .testTag("btn_jadwal_buat_ba_sebelum_${event.key}")
                            ) {
                                Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("BA Sebelum PI", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        } else {
                            OutlinedButton(
                                onClick = onCreateBaSebelum,
                                border = BorderStroke(1.dp, HubStatusSuccess.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = HubStatusSuccess),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = mod.minActionHeight()
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("BA Sebelum ✓", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    },
                    second = { mod ->
                        if (!event.hasBaSetelah) {
                            if (event.hasBaSebelum) {
                                Button(
                                    onClick = onCreateBaSetelah,
                                    colors = ButtonDefaults.buttonColors(containerColor = HubRoyalBlue),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    modifier = mod
                                        .minActionHeight()
                                        .testTag("btn_jadwal_buat_ba_setelah_${event.key}")
                                ) {
                                    Icon(Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("BA Setelah PI", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = onCreateBaSetelah,
                                    border = BorderStroke(1.dp, HubAccent.copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = HubAccent),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    modifier = mod
                                        .minActionHeight()
                                        .testTag("btn_jadwal_buat_ba_setelah_${event.key}")
                                ) {
                                    Icon(Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("BA Setelah PI", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        } else {
                            OutlinedButton(
                                onClick = onCreateBaSetelah,
                                border = BorderStroke(1.dp, HubStatusSuccess.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = HubStatusSuccess),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = mod.minActionHeight()
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("BA Setelah ✓", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                )

                OutlinedButton(
                    onClick = onCreateIdentifikasiPi,
                    border = BorderStroke(
                        1.dp,
                        if (event.hasIdentifikasiPi) HubStatusSuccess.copy(alpha = 0.5f) else HubAccent.copy(alpha = 0.5f)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (event.hasIdentifikasiPi) HubStatusSuccess else HubAccent
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minActionHeight()
                        .testTag("btn_jadwal_identifikasi_pi_${event.key}")
                ) {
                    Icon(
                        imageVector = if (event.hasIdentifikasiPi) Icons.Default.CheckCircle else Icons.Default.PlaylistAddCheck,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (event.hasIdentifikasiPi) "Identifikasi Hasil PI ✓" else "Identifikasi Hasil PI",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun BaChecklistMiniRow(
    title: String,
    isDone: Boolean,
    doneSubtitle: String?,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = HubSurfaceColor,
        border = BorderStroke(1.dp, if (isDone) HubStatusSuccess.copy(alpha = 0.35f) else HubCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.Schedule,
                    contentDescription = null,
                    tint = if (isDone) HubStatusSuccess else HubStatusWarning,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.padding(end = 6.dp)) {
                    Text(
                        text = title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = HubInkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isDone && !doneSubtitle.isNullOrBlank()) {
                        Text(
                            text = doneSubtitle,
                            fontSize = 10.5.sp,
                            color = HubInkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isDone) HubStatusSuccessBg else HubStatusWarningBg
            ) {
                Text(
                    text = if (isDone) "Terealisasi" else "Belum Input",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDone) HubStatusSuccess else HubStatusWarning,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JadwalCompactRowCard(
    event: EnrichedJadwalEvent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalHubViewportSpec.current
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("jadwal_row_${event.key}"),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
        border = BorderStroke(1.dp, HubCardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (spec.isCompactPda) 10.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (spec.isNarrowWidth) 8.dp else 11.dp)
        ) {
            JadwalDateBox(
                dateIso = event.dateIso,
                isDone = event.status == JadwalStatus.DONE
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.store.nama,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = HubInkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                val metaText = buildList {
                    if (event.jamWib.isNotBlank()) add("${event.jamWib} WIB")
                    if (event.store.team.isNotBlank()) add("Tim ${event.store.team}")
                    add("PI Global ${event.round}")
                }.joinToString(" • ")
                Text(
                    text = metaText,
                    fontSize = 11.5.sp,
                    color = HubInkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(5.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (event.hasBaSebelum) {
                        MiniTag("BA Sblm ✓", HubStatusSuccessBg, HubStatusSuccess)
                    }
                    if (event.hasBaSetelah) {
                        MiniTag("BA Stlh ✓", HubStatusSuccessBg, HubStatusSuccess)
                    }
                    if (event.hasIdentifikasiPi) {
                        MiniTag("Iden PI ✓", HubStatusSuccessBg, HubStatusSuccess)
                    }
                    if (event.store.budget) {
                        MiniTag("Budget", HubStatusWarningBg, HubStatusWarning)
                    }
                    if (!event.store.aktif) {
                        MiniTag("Non-Aktif", HubSubtleBg, HubInkMuted)
                    }
                }
            }

            JadwalStatusPill(status = event.status)
        }
    }
}

@Composable
private fun MiniTag(text: String, bg: Color, fg: Color) {
    Surface(shape = RoundedCornerShape(6.dp), color = bg) {
        Text(
            text = text,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun JadwalStorePickerDialog(
    stores: List<String>,
    selectedStore: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val pickerStores = remember(stores) {
        stores.map { raw ->
            val info = com.example.modules.pi.data.model.DefaultData.formatCompleteStoreInfo(raw, null)
            com.example.ui.components.PickerStoreItem(
                namaToko = info?.namaToko ?: raw,
                kodeToko = info?.kodeToko
            )
        }
    }
    com.example.ui.components.SharedStorePickerDialog(
        title = "Pilih Filter Toko",
        stores = pickerStores,
        currentStore = selectedStore,
        allowAllOption = true,
        allowCustomInput = false,
        onSelect = { picked ->
            onSelect(picked.namaToko)
            onDismiss()
        },
        onDismiss = onDismiss,
        dialogTestTag = "dialog_jadwal_store_picker"
    )
}
