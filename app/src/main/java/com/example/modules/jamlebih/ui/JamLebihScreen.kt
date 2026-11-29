package com.example.modules.jamlebih.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.History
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HubAdaptiveNavItem
import com.example.ui.theme.HubAdaptiveNavigationBar
import com.example.ui.theme.HubAdaptiveTopBar
import com.example.ui.theme.HubCanvasBg
import com.example.ui.theme.HubRoyalBlue
import kotlinx.coroutines.flow.collectLatest

@Composable
fun JamLebihMainScreen(
    viewModel: JamLebihViewModel,
    onOpenDrawer: () -> Unit,
    onNavigateHome: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val pendingCount = uiState.pendingPhotoBas.size
    val statusSubtitle = when {
        uiState.isLoadingMaster -> "Menyinkronkan master data..."
        uiState.masterStatusNote.isNotBlank() -> uiState.masterStatusNote
        uiState.isOnline -> "Online • Kunjungan & BA Otomatis"
        else -> "Mode Offline"
    }

    Scaffold(
        containerColor = HubCanvasBg,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            HubAdaptiveTopBar(
                title = "Form Jam Lebih",
                subtitle = statusSubtitle,
                containerColor = HubRoyalBlue,
                navigationIcon = {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("btn_jamlebih_drawer")
                    ) {
                        Icon(Icons.Default.Menu, contentDescription = "Buka Menu", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(
                        onClick = onNavigateHome,
                        modifier = Modifier.testTag("btn_jamlebih_home")
                    ) {
                        Icon(Icons.Default.Home, contentDescription = "Beranda", tint = Color.White)
                    }
                    IconButton(
                        onClick = { viewModel.refreshAll(silent = false) },
                        enabled = !uiState.isLoadingMaster,
                        modifier = Modifier.testTag("btn_jamlebih_refresh")
                    ) {
                        if (uiState.isLoadingMaster || uiState.isGeneratingPdf) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang", tint = Color.White)
                        }
                    }
                }
            )
        },
        bottomBar = {
            HubAdaptiveNavigationBar(
                items = listOf(
                    HubAdaptiveNavItem(
                        label = "Input BA",
                        icon = if (uiState.activeTab == 0) Icons.Filled.EditNote else Icons.Outlined.EditNote,
                        selected = uiState.activeTab == 0,
                        testTag = "tab_jamlebih_input",
                        onClick = { viewModel.selectTab(0) }
                    ),
                    HubAdaptiveNavItem(
                        label = "Upload Foto",
                        icon = if (uiState.activeTab == 1) Icons.Filled.AddPhotoAlternate else Icons.Outlined.AddPhotoAlternate,
                        selected = uiState.activeTab == 1,
                        badgeCount = pendingCount,
                        testTag = "tab_jamlebih_upload_foto",
                        onClick = { viewModel.selectTab(1) }
                    ),
                    HubAdaptiveNavItem(
                        label = "Riwayat",
                        icon = if (uiState.activeTab == 2) Icons.Filled.History else Icons.Outlined.History,
                        selected = uiState.activeTab == 2,
                        testTag = "tab_jamlebih_history",
                        onClick = {
                            viewModel.selectTab(2)
                            viewModel.refreshHistoryOnly()
                        }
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
            when (uiState.activeTab) {
                0 -> JamLebihInputTab(uiState = uiState, viewModel = viewModel)
                1 -> JamLebihUploadFotoTab(uiState = uiState, viewModel = viewModel)
                else -> JamLebihHistoryTab(uiState = uiState, viewModel = viewModel)
            }
        }
    }

    val pdfDialog = uiState.pdfResultDialog
    if (pdfDialog != null) {
        JamLebihPdfResultDialog(
            result = pdfDialog,
            onOpenBaPdf = {
                viewModel.openPdfFromSubmitResult(context, pdfDialog, "ba")
            },
            onOpenFotoPdf = {
                viewModel.openPdfFromSubmitResult(context, pdfDialog, "foto")
            },
            onDismiss = { viewModel.dismissPdfResultDialog() }
        )
    }

    if (uiState.pdfPreviewFile != null) {
        JamLebihPdfPreviewDialog(
            title = uiState.pdfPreviewTitle,
            pages = uiState.pdfPreviewBitmaps,
            hasRemoteUrl = uiState.pdfPreviewRemoteUrl.isNotBlank(),
            onPrint = { viewModel.printPreviewedPdf(context) },
            onShare = { viewModel.sharePreviewedPdf(context) },
            onOpenBrowser = { viewModel.openRemoteLinkInBrowserOnly(context) },
            onDismiss = { viewModel.dismissPdfPreview() }
        )
    }
}
