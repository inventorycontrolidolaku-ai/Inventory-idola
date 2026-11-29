package com.example.modules.jadwalpi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.jadwalpi.data.model.EnrichedJadwalEvent
import com.example.modules.jadwalpi.data.model.JadwalDateUtils
import com.example.modules.jadwalpi.ui.BudgetFilter
import com.example.modules.jadwalpi.ui.JadwalDayDot
import com.example.modules.jadwalpi.ui.JadwalPiUiState
import com.example.modules.jadwalpi.ui.JadwalPiViewModel
import com.example.modules.jadwalpi.ui.StoreActiveFilter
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
import com.example.ui.theme.HubSubtleBg
import com.example.ui.theme.HubSurfaceColor
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.minActionHeight

@Composable
fun JadwalPiCalendarTab(
    uiState: JadwalPiUiState,
    viewModel: JadwalPiViewModel,
    onSeeAllList: () -> Unit,
    onCreateBaSebelum: (EnrichedJadwalEvent) -> Unit,
    onCreateBaSetelah: (EnrichedJadwalEvent) -> Unit,
    onCreateMonitoringPi: (EnrichedJadwalEvent) -> Unit,
    onCreateIdentifikasiPi: (EnrichedJadwalEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalHubViewportSpec.current
    var showStoreDialog by remember { mutableStateOf(false) }

    if (showStoreDialog) {
        JadwalStorePickerDialog(
            stores = uiState.storeNames,
            selectedStore = uiState.selectedStoreFilter,
            onSelect = { viewModel.setStoreFilter(it) },
            onDismiss = { showStoreDialog = false }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("jadwal_pi_calendar_tab"),
        contentPadding = PaddingValues(horizontal = spec.screenPadding, vertical = spec.itemSpacing),
        verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)
    ) {
        // Error banner if offline and error occurred
        if (!uiState.errorMessage.isNullOrBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = HubStatusErrorBg,
                    border = BorderStroke(1.dp, HubStatusError.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CloudOff, contentDescription = null, tint = HubStatusError, modifier = Modifier.size(18.dp))
                        Text(
                            text = uiState.errorMessage,
                            fontSize = 12.sp,
                            color = HubStatusError,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Compact Status & Sync Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Jadwal Physical Inventory",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = HubInkPrimary
                    )
                    Text(
                        text = "${uiState.storeCount} toko • ${uiState.realizedViaBaTotalCount} terealisasi via Input",
                        fontSize = 11.5.sp,
                        color = HubInkMuted
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (uiState.isOnlineData) HubStatusSuccessBg else HubBlueSoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.isOnlineData) Icons.Default.CloudDone else Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = if (uiState.isOnlineData) HubStatusSuccess else HubAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (uiState.isOnlineData) "Online" else "Cache",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.isOnlineData) HubStatusSuccess else HubAccent
                        )
                    }
                }
            }
        }

        // Quick Filter Chips Row (Toko, Aktif, Budget)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = uiState.selectedStoreFilter.isNotBlank(),
                    onClick = { showStoreDialog = true },
                    leadingIcon = {
                        Icon(Icons.Default.Store, contentDescription = null, modifier = Modifier.size(15.dp))
                    },
                    label = {
                        Text(
                            text = uiState.selectedStoreFilter.ifBlank { "Semua Toko" },
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = HubRoyalBlue,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    )
                )

                val nextActive = when (uiState.activeFilter) {
                    StoreActiveFilter.ACTIVE_ONLY -> StoreActiveFilter.ALL
                    StoreActiveFilter.ALL -> StoreActiveFilter.INACTIVE_ONLY
                    StoreActiveFilter.INACTIVE_ONLY -> StoreActiveFilter.ACTIVE_ONLY
                }
                FilterChip(
                    selected = uiState.activeFilter != StoreActiveFilter.ALL,
                    onClick = { viewModel.setActiveFilter(nextActive) },
                    leadingIcon = {
                        Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(15.dp))
                    },
                    label = { Text(uiState.activeFilter.label, fontSize = 11.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = HubBlueContainer,
                        selectedLabelColor = HubAccent,
                        selectedLeadingIconColor = HubAccent
                    )
                )

                val nextBudget = when (uiState.budgetFilter) {
                    BudgetFilter.ALL -> BudgetFilter.NEED_BUDGET
                    BudgetFilter.NEED_BUDGET -> BudgetFilter.NO_BUDGET
                    BudgetFilter.NO_BUDGET -> BudgetFilter.ALL
                }
                FilterChip(
                    selected = uiState.budgetFilter != BudgetFilter.ALL,
                    onClick = { viewModel.setBudgetFilter(nextBudget) },
                    label = { Text(uiState.budgetFilter.label, fontSize = 11.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = HubBlueContainer,
                        selectedLabelColor = HubAccent
                    )
                )
            }
        }

        // 7-Day Week Strip Card (Stitch Screen 1 style)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
                border = BorderStroke(1.dp, HubCardBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(spec.cardPadding)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.weekHeaderTitle,
                                fontSize = if (spec.isNarrowWidth) 12.5.sp else 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = HubInkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(3.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DotLegend("Terealisasi", HubStatusSuccess)
                                DotLegend("Terjadwal", HubRoyalBlue)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (uiState.weekBaseIso != uiState.todayIso || uiState.selectedDateIso != uiState.todayIso) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = HubBlueSoft,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .minActionHeight()
                                        .clickable { viewModel.jumpToToday() }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "Hari Ini",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = HubAccent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(4.dp))
                            }
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = HubBlueSoft,
                                modifier = Modifier.size(44.dp)
                            ) {
                                IconButton(
                                    onClick = { viewModel.shiftWeek(-7) },
                                    modifier = Modifier.testTag("btn_prev_week")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = "Minggu Sebelumnya",
                                        tint = HubAccent
                                    )
                                }
                            }
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = HubBlueSoft,
                                modifier = Modifier.size(44.dp)
                            ) {
                                IconButton(
                                    onClick = { viewModel.shiftWeek(7) },
                                    modifier = Modifier.testTag("btn_next_week")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Minggu Berikutnya",
                                        tint = HubAccent
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        uiState.weekDays.forEach { day ->
                            WeekDayTile(
                                day = day,
                                onClick = { viewModel.selectDate(day.dateIso) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Selected Date Heading
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = JadwalDateUtils.formatFullDateId(uiState.selectedDateIso),
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = HubInkPrimary
                )
                if (uiState.selectedDayEvents.isNotEmpty()) {
                    Surface(shape = RoundedCornerShape(50), color = HubBlueSoft) {
                        Text(
                            text = "${uiState.selectedDayEvents.size} Jadwal",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = HubAccent,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // Agenda Cards for Selected Day
        if (uiState.selectedDayEvents.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
                    border = BorderStroke(1.dp, HubCardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.EventBusy,
                            contentDescription = null,
                            tint = HubInkMuted,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Tidak ada jadwal PI pada tanggal ini.",
                            fontSize = 13.sp,
                            color = HubInkMuted,
                            textAlign = TextAlign.Center
                        )
                        val nearest = uiState.nearestUpcomingEvent
                        if (nearest != null) {
                            Spacer(Modifier.height(6.dp))
                            TextButton(onClick = { viewModel.jumpToDate(nearest.dateIso) }) {
                                Text(
                                    text = "Jadwal terdekat: ${JadwalDateUtils.formatMediumDateId(nearest.dateIso)} (${nearest.store.nama}) →",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HubAccent,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        } else {
            items(uiState.selectedDayEvents, key = { it.key }) { event ->
                JadwalAgendaHeroCard(
                    event = event,
                    onOpenDetail = { viewModel.openDetail(event.key) },
                    onCreateBaSebelum = { onCreateBaSebelum(event) },
                    onCreateBaSetelah = { onCreateBaSetelah(event) },
                    onCreateMonitoringPi = { onCreateMonitoringPi(event) },
                    onCreateIdentifikasiPi = { onCreateIdentifikasiPi(event) }
                )
            }
        }

        // Section: Daftar Jadwal Berikutnya
        item {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daftar Jadwal Berikutnya",
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = HubInkPrimary
                )
                TextButton(onClick = onSeeAllList, modifier = Modifier.minActionHeight()) {
                    Text(
                        text = "Lihat Semua",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = HubAccent
                    )
                }
            }
        }

        if (uiState.upcomingEvents.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = HubSurfaceColor,
                    border = BorderStroke(1.dp, HubCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Tidak ada jadwal berikutnya untuk filter saat ini.",
                        fontSize = 12.5.sp,
                        color = HubInkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(uiState.upcomingEvents, key = { "up_${it.key}" }) { ev ->
                JadwalCompactRowCard(
                    event = ev,
                    onClick = { viewModel.openDetail(ev.key) }
                )
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun DotLegend(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, fontSize = 10.5.sp, color = HubInkMuted)
    }
}

@Composable
private fun WeekDayTile(
    day: JadwalDayDot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when {
        day.isSelected -> HubRoyalBlue
        day.isToday -> HubBlueContainer
        else -> HubSubtleBg
    }
    val dayNameColor = if (day.isSelected) Color(0xFFDBE4FF) else HubInkMuted
    val dayNumColor = if (day.isSelected) Color.White else HubInkPrimary
    val dotColor = when {
        day.eventCount == 0 -> Color.Transparent
        day.allRealized -> if (day.isSelected) Color(0xFF6EE7B7) else HubStatusSuccess
        else -> if (day.isSelected) Color(0xFFBFDBFE) else HubAccent
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = if (day.isToday && !day.isSelected) BorderStroke(1.dp, HubAccent.copy(alpha = 0.55f)) else null,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = day.weekdayShort,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                color = dayNameColor
            )
            Text(
                text = day.dayNumber,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = dayNumColor
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}
