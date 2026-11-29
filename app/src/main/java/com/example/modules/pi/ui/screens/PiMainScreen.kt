package com.example.modules.pi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.example.modules.pi.ui.PiViewModel
import com.example.modules.pi.ui.components.PdfPreviewDialog
import com.example.ui.theme.HubAdaptiveNavItem
import com.example.ui.theme.HubAdaptiveNavigationBar
import com.example.ui.theme.HubAdaptiveTopBar
import com.example.ui.theme.HubCanvasBg

@Composable
fun PiMainScreen(
    viewModel: PiViewModel,
    modifier: Modifier = Modifier,
    onOpenDrawer: () -> Unit = {},
    onNavigateHome: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            HubAdaptiveTopBar(
                title = when (currentTab) {
                    0 -> if (uiState.isEditMode) "Edit BA Sebelum PI" else "BA Sebelum PI"
                    1 -> "Riwayat BA Sebelum PI"
                    else -> "Pengaturan Sebelum PI"
                },
                navigationIcon = {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("action_drawer_button_pi")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Buka Menu Modul"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateHome) {
                        Icon(Icons.Default.Home, contentDescription = "Kembali ke Home")
                    }
                }
            )
        },
        bottomBar = {
            HubAdaptiveNavigationBar(
                modifier = Modifier.testTag("pi_bottom_nav"),
                items = listOf(
                    HubAdaptiveNavItem(
                        label = "Form Sebelum PI",
                        icon = Icons.Default.Assignment,
                        selected = currentTab == 0,
                        testTag = "nav_form_berita_acara",
                        onClick = { currentTab = 0 }
                    ),
                    HubAdaptiveNavItem(
                        label = "Riwayat",
                        icon = Icons.Default.History,
                        selected = currentTab == 1,
                        testTag = "nav_riwayat_pra_pi",
                        onClick = { currentTab = 1 }
                    ),
                    HubAdaptiveNavItem(
                        label = "Pengaturan",
                        icon = Icons.Default.Settings,
                        selected = currentTab == 2,
                        testTag = "nav_pengaturan",
                        onClick = { currentTab = 2 }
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
            when (currentTab) {
                0 -> FormBeritaAcaraScreen(
                    uiState = uiState,
                    viewModel = viewModel
                )
                1 -> HistoryScreen(
                    uiState = uiState,
                    viewModel = viewModel,
                    onNavigateToForm = { currentTab = 0 }
                )
                else -> SettingsScreen(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }

            if (uiState.showPdfPreview) {
                PdfPreviewDialog(
                    bitmap = uiState.pdfPreviewBitmap,
                    viewModel = viewModel,
                    onDismiss = { viewModel.dismissPdfPreview() }
                )
            }
        }
    }
}
