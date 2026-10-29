package com.example.modules.baretur.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.baretur.ui.BaViewModel
import com.example.modules.baretur.ui.components.GreenDarkRetur
import com.example.modules.baretur.ui.components.GreenLightRetur
import com.example.modules.baretur.ui.components.GreenPrimaryRetur

@OptIn(ExperimentalMaterial3Api::class)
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
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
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
                title = {
                    Text(
                        text = when (selectedScreen) {
                            0 -> "Buat BA Retur"
                            1 -> "Daftar BA Retur"
                            2 -> "Master Data Retur"
                            else -> "Pengaturan BA Retur"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Color.White
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateHome) {
                        Icon(Icons.Default.Home, contentDescription = "Kembali ke Home", tint = Color.White)
                    }
                    IconButton(onClick = { viewModel.refreshAllFromServer() }) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.padding(8.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Sinkronkan", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GreenPrimaryRetur
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("baretur_bottom_nav"),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                windowInsets = NavigationBarDefaults.windowInsets
            ) {
                NavigationBarItem(
                    selected = selectedScreen == 0,
                    onClick = { selectedScreen = 0 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = "Buat BA"
                        )
                    },
                    label = {
                        Text(
                            text = "Buat BA",
                            fontWeight = if (selectedScreen == 0) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 11.5.sp
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GreenDarkRetur,
                        selectedTextColor = GreenDarkRetur,
                        indicatorColor = GreenLightRetur
                    ),
                    modifier = Modifier.testTag("tab_buat_ba_retur")
                )
                NavigationBarItem(
                    selected = selectedScreen == 1,
                    onClick = { selectedScreen = 1 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Assignment,
                            contentDescription = "Daftar BA"
                        )
                    },
                    label = {
                        Text(
                            text = "Daftar BA",
                            fontWeight = if (selectedScreen == 1) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 11.5.sp
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GreenDarkRetur,
                        selectedTextColor = GreenDarkRetur,
                        indicatorColor = GreenLightRetur
                    ),
                    modifier = Modifier.testTag("tab_daftar_ba_retur")
                )
                NavigationBarItem(
                    selected = selectedScreen == 2,
                    onClick = { selectedScreen = 2 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Inventory,
                            contentDescription = "Master Data"
                        )
                    },
                    label = {
                        Text(
                            text = "Master Data",
                            fontWeight = if (selectedScreen == 2) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 11.5.sp
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GreenDarkRetur,
                        selectedTextColor = GreenDarkRetur,
                        indicatorColor = GreenLightRetur
                    ),
                    modifier = Modifier.testTag("tab_master_data_retur")
                )
                NavigationBarItem(
                    selected = selectedScreen == 3,
                    onClick = { selectedScreen = 3 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Pengaturan"
                        )
                    },
                    label = {
                        Text(
                            text = "Pengaturan",
                            fontWeight = if (selectedScreen == 3) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 11.5.sp
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GreenDarkRetur,
                        selectedTextColor = GreenDarkRetur,
                        indicatorColor = GreenLightRetur
                    ),
                    modifier = Modifier.testTag("tab_pengaturan_retur")
                )
            }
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
