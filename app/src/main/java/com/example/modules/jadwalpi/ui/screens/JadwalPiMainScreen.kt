package com.example.modules.jadwalpi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.modules.jadwalpi.data.model.EnrichedJadwalEvent
import com.example.modules.jadwalpi.ui.JadwalPiViewModel
import com.example.ui.theme.HubAdaptiveNavItem
import com.example.ui.theme.HubAdaptiveNavigationBar
import com.example.ui.theme.HubAdaptiveTopBar
import com.example.ui.theme.HubCanvasBg
import com.example.ui.theme.HubRoyalBlue
import com.example.ui.theme.HubSurfaceColor

@Composable
fun JadwalPiMainScreen(
    viewModel: JadwalPiViewModel,
    onOpenDrawer: () -> Unit,
    onNavigateHome: () -> Unit,
    onCreateBaSebelum: (storeName: String, dateIso: String, groupPi: String) -> Unit,
    onCreateBaSetelah: (storeName: String, dateIso: String) -> Unit,
    onCreateMonitoringPi: (storeName: String, dateIso: String) -> Unit,
    onCreateIdentifikasiPi: (storeName: String, dateIso: String, teamOrLeader: String) -> Unit,
    openCalendarSignal: Int = 0,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(openCalendarSignal) {
        if (openCalendarSignal > 0) {
            currentTab = 0
        }
    }

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val handleCreateBaSebelum: (EnrichedJadwalEvent) -> Unit = { event ->
        val groupLabel = event.teamInfo?.label?.takeIf { it.isNotBlank() } ?: event.store.team
        onCreateBaSebelum(event.store.nama, event.dateIso, groupLabel)
    }

    val handleCreateBaSetelah: (EnrichedJadwalEvent) -> Unit = { event ->
        onCreateBaSetelah(event.store.nama, event.dateIso)
    }

    val handleCreateMonitoringPi: (EnrichedJadwalEvent) -> Unit = { event ->
        onCreateMonitoringPi(event.store.nama, event.dateIso)
    }

    val handleCreateIdentifikasiPi: (EnrichedJadwalEvent) -> Unit = { event ->
        val teamOrLeader = event.leaderNames.ifBlank { event.store.team }
        onCreateIdentifikasiPi(event.store.nama, event.dateIso, teamOrLeader)
    }

    val topBarTitle = if (uiState.selectedDetailEvent != null) {
        "Detail Agenda PI"
    } else {
        when (currentTab) {
            0 -> "Jadwal PI"
            1 -> "Daftar Jadwal PI"
            else -> "Pengaturan Jadwal PI"
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            HubAdaptiveTopBar(
                title = topBarTitle,
                navigationIcon = {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("action_drawer_jadwal_pi")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Buka Menu Modul"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateHome) {
                        Icon(Icons.Default.Home, contentDescription = "Kembali ke Beranda")
                    }
                    IconButton(
                        onClick = { viewModel.refreshAll(forceSheet = false, silent = false) },
                        enabled = !uiState.isLoading,
                        modifier = Modifier.testTag("action_refresh_jadwal_pi")
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang Jadwal")
                        }
                    }
                },
                containerColor = HubRoyalBlue
            )
        },
        bottomBar = {
            HubAdaptiveNavigationBar(
                modifier = Modifier.testTag("jadwal_pi_bottom_nav"),
                containerColor = HubSurfaceColor,
                items = listOf(
                    HubAdaptiveNavItem(
                        label = "Jadwal",
                        icon = Icons.Default.CalendarMonth,
                        selected = currentTab == 0 && uiState.selectedDetailEvent == null,
                        testTag = "nav_jadwal_pi_calendar",
                        onClick = {
                            viewModel.closeDetail()
                            currentTab = 0
                        }
                    ),
                    HubAdaptiveNavItem(
                        label = "Daftar",
                        icon = Icons.Default.ViewList,
                        selected = currentTab == 1 && uiState.selectedDetailEvent == null,
                        testTag = "nav_jadwal_pi_list",
                        onClick = {
                            viewModel.closeDetail()
                            currentTab = 1
                        }
                    ),
                    HubAdaptiveNavItem(
                        label = "Pengaturan",
                        icon = Icons.Default.Settings,
                        selected = currentTab == 2 && uiState.selectedDetailEvent == null,
                        testTag = "nav_jadwal_pi_settings",
                        onClick = {
                            viewModel.closeDetail()
                            currentTab = 2
                        }
                    )
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HubCanvasBg)
                .padding(innerPadding)
        ) {
            val detailEvent = uiState.selectedDetailEvent
            if (detailEvent != null) {
                JadwalPiDetailScreen(
                    event = detailEvent,
                    storeAllEvents = uiState.selectedStoreAllEvents,
                    stokLabel = uiState.metaStokLabel,
                    onBack = { viewModel.closeDetail() },
                    onCreateBaSebelum = { handleCreateBaSebelum(detailEvent) },
                    onCreateBaSetelah = { handleCreateBaSetelah(detailEvent) },
                    onCreateMonitoringPi = { handleCreateMonitoringPi(detailEvent) },
                    onCreateIdentifikasiPi = { handleCreateIdentifikasiPi(detailEvent) }
                )
            } else {
                when (currentTab) {
                    0 -> JadwalPiCalendarTab(
                        uiState = uiState,
                        viewModel = viewModel,
                        onSeeAllList = { currentTab = 1 },
                        onCreateBaSebelum = handleCreateBaSebelum,
                        onCreateBaSetelah = handleCreateBaSetelah,
                        onCreateMonitoringPi = handleCreateMonitoringPi,
                        onCreateIdentifikasiPi = handleCreateIdentifikasiPi
                    )
                    1 -> JadwalPiListTab(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                    else -> JadwalPiSettingsTab(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}
