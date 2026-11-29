package com.example.modules.baretur.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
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
import com.example.modules.baretur.ui.BaViewModel
import com.example.modules.baretur.ui.components.GreenPrimaryRetur
import com.example.ui.theme.HubAdaptiveNavItem
import com.example.ui.theme.HubAdaptiveNavigationBar
import com.example.ui.theme.HubAdaptiveTopBar
import com.example.ui.theme.HubCanvasBg

@Composable
fun BaReturMainScreen(
    viewModel: BaViewModel,
    modifier: Modifier = Modifier,
    onOpenDrawer: () -> Unit = {},
    onNavigateHome: () -> Unit = {}
) {
    var selectedScreen by remember { mutableIntStateOf(0) }
    val userMessage by viewModel.userMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(userMessage) {
        userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearUserMessage()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = HubCanvasBg,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            HubAdaptiveTopBar(
                title = when (selectedScreen) {
                    0 -> "Buat BA Retur"
                    1 -> "Daftar BA Retur"
                    2 -> "Master Data Retur"
                    else -> "Pengaturan BA Retur"
                },
                navigationIcon = {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("action_drawer_baretur")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Buka Menu Modul",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateHome) {
                        Icon(Icons.Default.Home, contentDescription = "Kembali ke Home", tint = Color.White)
                    }
                    IconButton(onClick = { viewModel.refreshAllFromServer() }) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Sinkronkan", tint = Color.White)
                        }
                    }
                },
                containerColor = GreenPrimaryRetur
            )
        },
        bottomBar = {
            HubAdaptiveNavigationBar(
                modifier = Modifier.testTag("baretur_bottom_nav"),
                items = listOf(
                    HubAdaptiveNavItem(
                        label = "Buat BA",
                        icon = Icons.Default.Description,
                        selected = selectedScreen == 0,
                        testTag = "tab_buat_ba_retur",
                        onClick = { selectedScreen = 0 }
                    ),
                    HubAdaptiveNavItem(
                        label = "Daftar BA",
                        icon = Icons.Default.Assignment,
                        selected = selectedScreen == 1,
                        testTag = "tab_daftar_ba_retur",
                        onClick = { selectedScreen = 1 }
                    ),
                    HubAdaptiveNavItem(
                        label = "Master Data",
                        icon = Icons.Default.Inventory,
                        selected = selectedScreen == 2,
                        testTag = "tab_master_data_retur",
                        onClick = { selectedScreen = 2 }
                    ),
                    HubAdaptiveNavItem(
                        label = "Pengaturan",
                        icon = Icons.Default.Settings,
                        selected = selectedScreen == 3,
                        testTag = "tab_pengaturan_retur",
                        onClick = { selectedScreen = 3 }
                    )
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedScreen) {
                0 -> FormBaScreen(viewModel = viewModel)
                1 -> ListBaScreen(viewModel = viewModel)
                2 -> MasterDataScreen(viewModel = viewModel)
                3 -> SettingsScreen(viewModel = viewModel)
            }
        }
    }
}
