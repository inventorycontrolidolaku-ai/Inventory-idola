package com.example.modules.jadwalpi.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.jadwalpi.data.model.EnrichedJadwalEvent
import com.example.modules.jadwalpi.data.model.JadwalDateUtils
import com.example.modules.jadwalpi.data.model.JadwalStatus
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubBlueContainer
import com.example.ui.theme.HubBlueSoft
import com.example.ui.theme.HubCanvasBg
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubRoyalBlue
import com.example.ui.theme.HubRoyalBlueDark
import com.example.ui.theme.HubStatusError
import com.example.ui.theme.HubStatusSuccess
import com.example.ui.theme.HubStatusSuccessBg
import com.example.ui.theme.HubStatusWarning
import com.example.ui.theme.HubStatusWarningBg
import com.example.ui.theme.HubSubtleBg
import com.example.ui.theme.HubSurfaceColor
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.HubResponsivePair
import com.example.ui.theme.minActionHeight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JadwalPiDetailScreen(
    event: EnrichedJadwalEvent,
    storeAllEvents: List<EnrichedJadwalEvent>,
    stokLabel: String,
    onBack: () -> Unit,
    onCreateBaSebelum: () -> Unit,
    onCreateBaSetelah: () -> Unit,
    onCreateMonitoringPi: () -> Unit,
    onCreateIdentifikasiPi: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val spec = LocalHubViewportSpec.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(HubCanvasBg)
            .testTag("jadwal_pi_detail_screen"),
        contentPadding = PaddingValues(horizontal = spec.screenPadding, vertical = spec.itemSpacing),
        verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)
    ) {
        // Top Back Link + Countdown Pill (Stitch Screen 2 style)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.minActionHeight(),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = HubAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Kembali ke Jadwal",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = HubAccent
                    )
                }
                JadwalCountdownChip(
                    label = event.countdownLabel,
                    isUrgent = event.status == JadwalStatus.LATE || event.dayDiffFromToday in 0..1
                )
            }
        }

        // Royal Blue Gradient Hero Banner (Stitch Screen 2 style)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(HubRoyalBlue, HubRoyalBlueDark)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "AGENDA PI GLOBAL ${event.round}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFBFDBFE),
                                letterSpacing = 0.8.sp
                            )
                            JadwalStatusPill(status = event.status)
                        }

                        Text(
                            text = event.store.nama,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            lineHeight = 25.sp
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Store,
                                contentDescription = null,
                                tint = Color(0xFFDBE4FF),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = listOf(event.store.kode, event.store.area)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" • ")
                                    .ifBlank { "-" },
                                fontSize = 12.5.sp,
                                color = Color(0xFFDBE4FF)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = Color(0xFFDBE4FF),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = buildString {
                                    append(JadwalDateUtils.formatFullDateId(event.dateIso))
                                    if (event.jamWib.isNotBlank()) append(" • ${event.jamWib} WIB")
                                },
                                fontSize = 12.5.sp,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (event.store.stok != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Inventory,
                                    contentDescription = null,
                                    tint = Color(0xFFDBE4FF),
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "$stokLabel: ${JadwalDateUtils.formatRupiah(event.store.stok)}",
                                    fontSize = 12.5.sp,
                                    color = Color(0xFFDBE4FF)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Card 1: Sinkronisasi Dokumen & Hasil PI (3 Modul Aktif)
        item {
            val visibleCompletedCount = listOf(event.hasBaSebelum, event.hasBaSetelah, event.hasIdentifikasiPi).count { it }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
                border = BorderStroke(1.dp, HubCardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.EventNote,
                                contentDescription = null,
                                tint = HubAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Sinkronisasi Input PI",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = HubInkPrimary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (visibleCompletedCount > 0) HubStatusSuccessBg else HubBlueSoft
                        ) {
                            Text(
                                text = "$visibleCompletedCount/3 Siap",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (visibleCompletedCount > 0) HubStatusSuccess else HubAccent,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { visibleCompletedCount / 3f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (visibleCompletedCount > 0) HubStatusSuccess else HubAccent,
                        trackColor = HubBlueSoft
                    )

                    DetailBaStatusRow(
                        title = "BA Sebelum PI",
                        subtitle = event.matchedBaSebelum?.let {
                            "Input: ${JadwalDateUtils.formatMediumDateId(it.dateIso)} • ID ${it.idPi}"
                        } ?: "Belum ada input BA Sebelum PI untuk jadwal ini",
                        isDone = event.hasBaSebelum,
                        actionLabel = if (event.hasBaSebelum) "Input Baru" else "Buat BA",
                        onAction = onCreateBaSebelum
                    )

                    DetailBaStatusRow(
                        title = "BA Setelah PI",
                        subtitle = event.matchedBaSetelah?.let {
                            "Input: ${JadwalDateUtils.formatMediumDateId(it.dateIso)} • Selisih ${JadwalDateUtils.formatRupiah(it.selisih)}"
                        } ?: "Belum ada input BA Setelah PI untuk jadwal ini",
                        isDone = event.hasBaSetelah,
                        actionLabel = if (event.hasBaSetelah) "Input Baru" else "Buat BA",
                        onAction = onCreateBaSetelah
                    )

                    DetailBaStatusRow(
                        title = "Identifikasi Hasil PI",
                        subtitle = event.matchedIdentifikasiPi?.let { iden ->
                            val kritSuffix = if (iden.topKriteria.isNotBlank()) " • ${iden.topKriteria}" else ""
                            "${JadwalDateUtils.formatMediumDateId(iden.dateIso)} • ${iden.skuCount} SKU (${JadwalDateUtils.formatRupiah(iden.totalSelisihRp)})$kritSuffix"
                        } ?: "Belum ada input Identifikasi Hasil PI untuk jadwal ini",
                        isDone = event.hasIdentifikasiPi,
                        actionLabel = if (event.hasIdentifikasiPi) "Tambah" else "Input",
                        onAction = onCreateIdentifikasiPi
                    )

                    if (!event.realisasiSourceLabel.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = HubStatusSuccessBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Status terbaca Terealisasi otomatis dari: ${event.realisasiSourceLabel}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = HubStatusSuccess,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Card 2: Hasil PI Global (shown when realized via BA Setelah PI or Spreadsheet)
        if (event.status == JadwalStatus.DONE) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
                    border = BorderStroke(1.dp, HubStatusSuccess.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Hasil PI Global",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = HubAccent
                        )
                        DetailKvRow(
                            "Tanggal Realisasi",
                            event.effectiveRealisasiDate?.let { JadwalDateUtils.formatMediumDateId(it) } ?: "-"
                        )
                        DetailKvRow("Stok Sistem", JadwalDateUtils.formatRupiah(event.effectiveStokSistem))
                        DetailKvRow("Stok Fisik", JadwalDateUtils.formatRupiah(event.effectiveStokFisik))
                        val selisih = event.effectiveSelisih
                        DetailKvRow(
                            label = "Selisih",
                            value = JadwalDateUtils.formatRupiah(selisih),
                            valueColor = when {
                                selisih == null -> HubInkPrimary
                                selisih < 0 -> HubStatusError
                                selisih > 0 -> HubStatusSuccess
                                else -> HubInkPrimary
                            }
                        )
                        if (event.store.kirim.isNotBlank()) {
                            DetailKvRow("Detail Dikirim ke SPV", JadwalDateUtils.formatMediumDateId(event.store.kirim))
                        }
                        if (event.store.ket.isNotBlank()) {
                            DetailKvRow("Keterangan", event.store.ket)
                        }
                    }
                }
            }
        }

        // Card 3: Tim & Penanggung Jawab (Stitch Screen 2 2-column soft-blue boxes)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
                border = BorderStroke(1.dp, HubCardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Group, contentDescription = null, tint = HubAccent, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Tim & Penanggung Jawab",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = HubInkPrimary
                        )
                    }

                    HubResponsivePair(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalSpacing = 10.dp,
                        verticalSpacing = 8.dp,
                        first = { mod ->
                            PersonInfoBox(
                                roleLabel = "Tim PI",
                                name = buildString {
                                    append(event.store.team.ifBlank { "-" })
                                    event.teamInfo?.label?.takeIf { it.isNotBlank() && it != event.store.team }?.let {
                                        append(" ($it)")
                                    }
                                },
                                sub = event.leaderNames.ifBlank { "Tim Pelaksana PI" },
                                modifier = mod
                            )
                        },
                        second = { mod ->
                            PersonInfoBox(
                                roleLabel = "ASPV & AM",
                                name = event.store.aspv.ifBlank { "-" },
                                sub = if (event.store.am.isNotBlank()) "AM: ${event.store.am}" else "Area Supervision",
                                modifier = mod
                            )
                        }
                    )

                    val members = event.teamInfo?.members.orEmpty()
                    if (members.isNotEmpty()) {
                        HorizontalDivider(color = HubCardBorder)
                        Text(
                            text = "Anggota Tim Lapangan (${members.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HubInkMuted
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            members.forEach { member ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = HubBlueSoft
                                ) {
                                    Text(
                                        text = "${member.name} (${member.role})",
                                        fontSize = 11.sp,
                                        color = HubAccent,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Card 4: Info Toko & Semua Jadwal Toko Ini
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
                border = BorderStroke(1.dp, HubCardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Informasi Toko & Semua Jadwal",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = HubInkPrimary
                    )
                    DetailKvRow("Kode Toko", event.store.kode.ifBlank { "-" })
                    DetailKvRow("Area / Cluster", event.store.area.ifBlank { "-" })
                    DetailKvRow(
                        "Status Toko",
                        if (event.store.aktif) "Aktif" else "Tidak Aktif",
                        valueColor = if (event.store.aktif) HubStatusSuccess else HubStatusError
                    )
                    DetailKvRow("Butuh Budget", if (event.store.budget) "Ya" else "Tidak")

                    if (storeAllEvents.isNotEmpty()) {
                        HorizontalDivider(color = HubCardBorder)
                        Text(
                            text = "Semua Jadwal Toko Ini (${storeAllEvents.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = HubAccent
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            storeAllEvents.forEach { item ->
                                val isCurrent = item.key == event.key
                                val bg = when {
                                    item.status == JadwalStatus.DONE -> HubStatusSuccessBg
                                    isCurrent -> HubBlueContainer
                                    else -> HubSubtleBg
                                }
                                val fg = when {
                                    item.status == JadwalStatus.DONE -> HubStatusSuccess
                                    isCurrent -> HubAccent
                                    else -> HubInkMuted
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = bg) {
                                    Text(
                                        text = "PI #${item.round} • ${JadwalDateUtils.formatShortDateYear2(item.dateIso)}",
                                        fontSize = 11.sp,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                        color = fg,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom CTA Buttons (3 Active PI Input Modules; Monitoring Hasil PI hidden temporarily)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HubResponsivePair(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalSpacing = 8.dp,
                    verticalSpacing = 8.dp,
                    first = { mod ->
                        Button(
                            onClick = onCreateBaSebelum,
                            colors = ButtonDefaults.buttonColors(containerColor = HubRoyalBlue),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = mod
                                .minActionHeight(46.dp)
                                .testTag("btn_detail_buat_ba_sebelum")
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("BA Sebelum PI", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    },
                    second = { mod ->
                        Button(
                            onClick = onCreateBaSetelah,
                            colors = ButtonDefaults.buttonColors(containerColor = HubRoyalBlue),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = mod
                                .minActionHeight(46.dp)
                                .testTag("btn_detail_buat_ba_setelah")
                        ) {
                            Icon(Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("BA Setelah PI", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                )

                OutlinedButton(
                    onClick = onCreateIdentifikasiPi,
                    border = BorderStroke(1.dp, HubAccent.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = HubAccent),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minActionHeight(46.dp)
                        .testTag("btn_detail_identifikasi_pi")
                ) {
                    Icon(Icons.Default.PlaylistAddCheck, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Identifikasi Hasil PI", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun DetailBaStatusRow(
    title: String,
    subtitle: String,
    isDone: Boolean,
    actionLabel: String,
    onAction: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isDone) HubStatusSuccessBg.copy(alpha = 0.6f) else HubStatusWarningBg.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, if (isDone) HubStatusSuccess.copy(alpha = 0.35f) else HubStatusWarning.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.Schedule,
                contentDescription = null,
                tint = if (isDone) HubStatusSuccess else HubStatusWarning,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = HubInkPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = HubInkMuted
                )
            }
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDone) Color(0xFF065F46) else HubRoyalBlue
                ),
                shape = RoundedCornerShape(9.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.minActionHeight()
            ) {
                Text(actionLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
private fun PersonInfoBox(
    roleLabel: String,
    name: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = HubSubtleBg,
        border = BorderStroke(1.dp, HubCardBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = roleLabel, fontSize = 11.sp, color = HubInkMuted)
            Spacer(Modifier.height(2.dp))
            Text(text = name, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = HubInkPrimary)
            Spacer(Modifier.height(2.dp))
            Text(text = sub, fontSize = 11.sp, color = HubAccent, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun DetailKvRow(
    label: String,
    value: String,
    valueColor: Color = HubInkPrimary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 12.5.sp, color = HubInkMuted)
        Text(text = value, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}
