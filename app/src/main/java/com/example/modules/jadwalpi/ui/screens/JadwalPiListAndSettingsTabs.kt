package com.example.modules.jadwalpi.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.modules.jadwalpi.data.model.JadwalDateUtils
import com.example.modules.jadwalpi.ui.BudgetFilter
import com.example.modules.jadwalpi.ui.JadwalPiUiState
import com.example.modules.jadwalpi.ui.JadwalPiViewModel
import com.example.modules.jadwalpi.ui.StatusListFilter
import com.example.notifications.PiReminderSettingsCard
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubBlueContainer
import com.example.ui.theme.HubBlueSoft
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubResponsivePair
import com.example.ui.theme.HubRoyalBlue
import com.example.ui.theme.HubStatusError
import com.example.ui.theme.HubStatusSuccess
import com.example.ui.theme.HubStatusWarning
import com.example.ui.theme.HubStatusWarningBg
import com.example.ui.theme.HubSubtleBg
import com.example.ui.theme.HubSurfaceColor
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.hubAdaptiveDialogWidth
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaScannerEnter
import java.util.Locale

@Composable
fun JadwalPiListTab(
    uiState: JadwalPiUiState,
    viewModel: JadwalPiViewModel,
    modifier: Modifier = Modifier
) {
    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current
    var showMonthDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = spec.screenPadding, vertical = spec.itemSpacing)
            .testTag("jadwal_pi_list_tab")
    ) {
        // Search field with PDA hardware Enter support
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            placeholder = {
                Text(
                    text = "Cari toko / kode / ASPV / AM...",
                    fontSize = 13.sp,
                    color = HubInkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = HubInkMuted, modifier = Modifier.size(19.dp)) },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Hapus", tint = HubInkMuted, modifier = Modifier.size(18.dp))
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    val exact = uiState.filteredListEvents.firstOrNull {
                        it.store.kode.equals(uiState.searchQuery.trim(), ignoreCase = true)
                    }
                    if (exact != null) {
                        viewModel.openDetail(exact.key)
                    } else if (uiState.filteredListEvents.size == 1) {
                        viewModel.openDetail(uiState.filteredListEvents.first().key)
                    } else {
                        focusManager.clearFocus()
                    }
                }
            ),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = HubSurfaceColor,
                unfocusedContainerColor = HubSurfaceColor,
                focusedBorderColor = HubAccent,
                unfocusedBorderColor = HubCardBorder,
                focusedTextColor = HubInkPrimary,
                unfocusedTextColor = HubInkPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .pdaScannerEnter {
                    val exact = uiState.filteredListEvents.firstOrNull {
                        it.store.kode.equals(uiState.searchQuery.trim(), ignoreCase = true)
                    }
                    if (exact != null) {
                        viewModel.openDetail(exact.key)
                    } else if (uiState.filteredListEvents.size == 1) {
                        viewModel.openDetail(uiState.filteredListEvents.first().key)
                    } else {
                        focusManager.clearFocus()
                    }
                }
                .testTag("jadwal_search_input")
        )

        Spacer(Modifier.height(spec.itemSpacing))

        // Row 1 (Top quick filters): Month picker + Butuh Budget / Tanpa Budget
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = uiState.selectedMonthFilter.isNotBlank(),
                onClick = { showMonthDialog = true },
                leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(15.dp)) },
                trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = {
                    Text(
                        text = if (uiState.selectedMonthFilter.isBlank()) {
                            "Semua Bulan"
                        } else {
                            JadwalDateUtils.formatMonthKeyTitle(uiState.selectedMonthFilter)
                        },
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = HubRoyalBlue,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White,
                    selectedTrailingIconColor = Color.White
                ),
                modifier = Modifier.testTag("chip_filter_month")
            )

            val needBudgetSelected = uiState.budgetFilter == BudgetFilter.NEED_BUDGET
            FilterChip(
                selected = needBudgetSelected,
                onClick = {
                    viewModel.setBudgetFilter(
                        if (needBudgetSelected) BudgetFilter.ALL else BudgetFilter.NEED_BUDGET
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Payments,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                },
                label = {
                    Text(
                        text = "Butuh Budget",
                        fontSize = 11.5.sp,
                        fontWeight = if (needBudgetSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = HubStatusWarningBg,
                    selectedLabelColor = HubStatusWarning,
                    selectedLeadingIconColor = HubStatusWarning
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = needBudgetSelected,
                    selectedBorderColor = HubStatusWarning.copy(alpha = 0.5f),
                    selectedBorderWidth = 1.dp
                ),
                modifier = Modifier.testTag("chip_filter_butuh_budget")
            )

            val noBudgetSelected = uiState.budgetFilter == BudgetFilter.NO_BUDGET
            FilterChip(
                selected = noBudgetSelected,
                onClick = {
                    viewModel.setBudgetFilter(
                        if (noBudgetSelected) BudgetFilter.ALL else BudgetFilter.NO_BUDGET
                    )
                },
                label = {
                    Text(
                        text = "Tanpa Budget",
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = HubBlueContainer,
                    selectedLabelColor = HubAccent
                ),
                modifier = Modifier.testTag("chip_filter_tanpa_budget")
            )
        }

        Spacer(Modifier.height(4.dp))

        // Row 2: Team filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("" to "Semua Tim", "ZAE" to "ZAE", "ISN" to "ISN", "GBG" to "GBG").forEach { (code, label) ->
                FilterChip(
                    selected = uiState.selectedTeamFilter == code,
                    onClick = { viewModel.setTeamFilter(code) },
                    label = {
                        Text(
                            text = label,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = HubBlueContainer,
                        selectedLabelColor = HubAccent
                    )
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        // Row 3: Realization status filter row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusListFilter.values().forEach { filter ->
                FilterChip(
                    selected = uiState.selectedStatusFilter == filter,
                    onClick = { viewModel.setStatusFilter(filter) },
                    label = {
                        Text(
                            text = filter.label,
                            fontSize = 11.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = HubRoyalBlue,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Summary metrics bar (1-col stacked on <=360dp narrow PDA, 2-col grid on >=361dp)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = HubSurfaceColor,
            border = BorderStroke(1.dp, HubCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spec.cardPadding, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HubResponsivePair(
                    horizontalSpacing = 8.dp,
                    verticalSpacing = 6.dp,
                    first = { mod -> SummaryStatChip("Total", uiState.totalFilteredCount, HubInkPrimary, mod) },
                    second = { mod -> SummaryStatChip("Terealisasi", uiState.doneFilteredCount, HubStatusSuccess, mod) }
                )
                HubResponsivePair(
                    horizontalSpacing = 8.dp,
                    verticalSpacing = 6.dp,
                    first = { mod -> SummaryStatChip("Terjadwal", uiState.plannedFilteredCount, HubAccent, mod) },
                    second = { mod -> SummaryStatChip("Belum", uiState.lateFilteredCount, HubStatusError, mod) }
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        if (uiState.filteredListEvents.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tidak ada jadwal PI yang sesuai filter.",
                    fontSize = 13.sp,
                    color = HubInkMuted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.filteredListEvents, key = { "list_${it.key}" }) { ev ->
                    JadwalCompactRowCard(
                        event = ev,
                        onClick = { viewModel.openDetail(ev.key) }
                    )
                }
            }
        }
    }

    if (showMonthDialog) {
        JadwalMonthPickerDialog(
            availableMonths = uiState.availableMonths,
            selectedMonth = uiState.selectedMonthFilter,
            todayIso = uiState.todayIso,
            onSelectMonth = { monthKey ->
                viewModel.setMonthFilter(monthKey)
                showMonthDialog = false
            },
            onDismiss = { showMonthDialog = false }
        )
    }
}

@Composable
private fun JadwalMonthPickerDialog(
    availableMonths: List<String>,
    selectedMonth: String,
    todayIso: String,
    onSelectMonth: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val todayYear = remember(todayIso) { todayIso.take(4).toIntOrNull() ?: 2026 }
    val currentMonthKey = remember(todayIso) { todayIso.take(7) }
    val availableSet = remember(availableMonths) { availableMonths.toSet() }
    val availableYears = remember(availableMonths, todayYear) {
        availableMonths
            .mapNotNull { it.take(4).toIntOrNull() }
            .distinct()
            .sorted()
            .ifEmpty { listOf(todayYear) }
    }

    val initialYear = remember(selectedMonth, availableYears, todayYear) {
        val selectedYear = selectedMonth.take(4).toIntOrNull()
        when {
            selectedYear != null && selectedYear in availableYears -> selectedYear
            todayYear in availableYears -> todayYear
            else -> availableYears.last()
        }
    }
    var activeYear by remember(initialYear) { mutableIntStateOf(initialYear) }
    val yearIndex = availableYears.indexOf(activeYear).coerceAtLeast(0)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = HubSurfaceColor,
            tonalElevation = 0.dp,
            border = BorderStroke(1.dp, HubCardBorder),
            modifier = Modifier
                .hubAdaptiveDialogWidth()
                .testTag("dialog_month_picker")
        ) {
            Column(
                modifier = Modifier.padding(LocalHubViewportSpec.current.cardPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header + Quick "Semua Bulan" pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Pilih Bulan Jadwal",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = HubInkPrimary
                        )
                        Text(
                            text = if (selectedMonth.isBlank()) {
                                "Menampilkan semua bulan"
                            } else {
                                "Aktif: ${JadwalDateUtils.formatMonthKeyTitle(selectedMonth)}"
                            },
                            fontSize = 11.5.sp,
                            color = HubInkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val allSelected = selectedMonth.isBlank()
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (allSelected) HubRoyalBlue else HubBlueSoft,
                        border = if (allSelected) null else BorderStroke(1.dp, HubAccent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clickable { onSelectMonth("") }
                            .testTag("btn_month_all")
                    ) {
                        Text(
                            text = "Semua Bulan",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (allSelected) Color.White else HubAccent,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                // Compact Year Stepper + Pills
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = HubSubtleBg,
                    border = BorderStroke(1.dp, HubCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = {
                                if (yearIndex > 0) activeYear = availableYears[yearIndex - 1]
                            },
                            enabled = yearIndex > 0,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                Icons.Default.ChevronLeft,
                                contentDescription = "Tahun sebelumnya",
                                tint = if (yearIndex > 0) HubAccent else HubInkMuted.copy(alpha = 0.35f)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            availableYears.forEach { yr ->
                                val isYrSelected = yr == activeYear
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isYrSelected) HubRoyalBlue else Color.Transparent,
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .clickable { activeYear = yr }
                                ) {
                                    Text(
                                        text = yr.toString(),
                                        fontSize = 13.sp,
                                        fontWeight = if (isYrSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = if (isYrSelected) Color.White else HubInkMuted,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                if (yearIndex < availableYears.lastIndex) activeYear = availableYears[yearIndex + 1]
                            },
                            enabled = yearIndex < availableYears.lastIndex,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = "Tahun berikutnya",
                                tint = if (yearIndex < availableYears.lastIndex) HubAccent else HubInkMuted.copy(alpha = 0.35f)
                            )
                        }
                    }
                }

                // 3x4 Month Grid (Jan - Des)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (row in 0 until 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (col in 0 until 3) {
                                val monthIndex = row * 3 + col
                                val monthNumber = monthIndex + 1
                                val monthKey = String.format(Locale.US, "%04d-%02d", activeYear, monthNumber)
                                val isAvailable = monthKey in availableSet
                                val isSelected = monthKey == selectedMonth
                                val isCurrent = monthKey == currentMonthKey

                                val bgColor = when {
                                    isSelected -> HubRoyalBlue
                                    isCurrent && isAvailable -> HubBlueSoft
                                    isAvailable -> HubSubtleBg
                                    else -> HubSubtleBg.copy(alpha = 0.45f)
                                }
                                val border = when {
                                    isSelected -> null
                                    isCurrent && isAvailable -> BorderStroke(1.5.dp, HubAccent)
                                    isAvailable -> BorderStroke(1.dp, HubCardBorder)
                                    else -> BorderStroke(1.dp, HubCardBorder.copy(alpha = 0.45f))
                                }
                                val textColor = when {
                                    isSelected -> Color.White
                                    isCurrent && isAvailable -> HubAccent
                                    isAvailable -> HubInkPrimary
                                    else -> HubInkMuted.copy(alpha = 0.35f)
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = bgColor,
                                    border = border,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .then(
                                            if (isAvailable) {
                                                Modifier.clickable { onSelectMonth(monthKey) }
                                            } else {
                                                Modifier
                                            }
                                        )
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = JadwalDateUtils.shortMonth(monthIndex),
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected || isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                                            color = textColor,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        if (isCurrent && !isSelected && isAvailable) {
                                            Text(
                                                text = "Bulan ini",
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = HubAccent,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = HubCardBorder.copy(alpha = 0.6f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.minActionHeight()) {
                        Text("Tutup", fontWeight = FontWeight.Bold, color = HubAccent)
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatChip(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val spec = LocalHubViewportSpec.current
    if (spec.isNarrowWidth) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 11.5.sp,
                color = HubInkMuted,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = count.toString(),
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
        }
    } else {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = HubSubtleBg,
            modifier = modifier
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    color = HubInkMuted,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = count.toString(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = color
                )
            }
        }
    }
}

@Composable
fun JadwalPiSettingsTab(
    uiState: JadwalPiUiState,
    viewModel: JadwalPiViewModel,
    modifier: Modifier = Modifier
) {
    val spec = LocalHubViewportSpec.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(spec.screenPadding)
            .testTag("jadwal_pi_settings_tab"),
        verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            border = BorderStroke(1.dp, HubCardBorder)
        ) {
            Column(
                modifier = Modifier.padding(spec.cardPadding),
                verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)
            ) {
                Text(
                    text = "Sinkronisasi Cloud Jadwal PI",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = HubInkPrimary
                )
                Text(
                    text = "Terhubung otomatis ke server Jadwal PI Global dan diselaraskan dengan BA Sebelum PI, BA Setelah PI, serta Identifikasi Hasil PI.",
                    fontSize = 12.sp,
                    color = HubInkMuted
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = HubBlueSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.CloudSync,
                            contentDescription = null,
                            tint = HubAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Koneksi server terkonfigurasi otomatis & aman",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HubAccent
                        )
                    }
                }

                Button(
                    onClick = { viewModel.refreshAll(forceSheet = false, silent = false) },
                    enabled = !uiState.isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = HubRoyalBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_jadwal_reload")
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Memuat Jadwal...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Muat Ulang Jadwal PI", fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedButton(
                    onClick = { viewModel.refreshAll(forceSheet = true, silent = false) },
                    enabled = !uiState.isLoading,
                    border = BorderStroke(1.dp, HubAccent.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = HubAccent),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("btn_jadwal_force_sheet")
                ) {
                    Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Paksa Baca Sheet Terbaru", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            border = BorderStroke(1.dp, HubCardBorder)
        ) {
            Column(
                modifier = Modifier.padding(spec.cardPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Sinkronisasi Realisasi Input PI",
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = HubInkPrimary
                )
                Text(
                    text = "Jadwal PI otomatis ditandai Terealisasi apabila ditemukan input BA Sebelum PI, BA Setelah PI, atau Identifikasi Hasil PI untuk toko yang sama pada periode jadwal, atau sudah terisi realisasi di spreadsheet.",
                    fontSize = 12.sp,
                    color = HubInkMuted
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = HubBlueSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Total Toko Terbaca: ${uiState.storeCount}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HubInkPrimary
                        )
                        Text(
                            text = "Jadwal Terealisasi via Input Aplikasi: ${uiState.realizedViaBaTotalCount}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = HubAccent
                        )
                        Text(
                            text = "Terakhir diperbarui: ${uiState.metaUpdated}" +
                                (uiState.metaRowsRead?.let { " • $it baris dibaca" } ?: ""),
                            fontSize = 11.sp,
                            color = HubInkMuted
                        )
                    }
                }

                OutlinedButton(
                    onClick = { viewModel.refreshBeritaAcaraOnly() },
                    border = BorderStroke(1.dp, HubAccent.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = HubAccent),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Sinkronkan Semua Data Input PI", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        PiReminderSettingsCard(
            cacheRefreshKey = uiState.metaUpdated
        )
    }
}
