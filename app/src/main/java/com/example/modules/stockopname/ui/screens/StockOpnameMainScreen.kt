package com.example.modules.stockopname.ui.screens

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.stockopname.data.model.StockOpnameConstants
import com.example.modules.stockopname.ui.StockOpnameViewModel
import com.example.modules.stockopname.ui.components.CompanyHeader
import com.example.modules.stockopname.ui.components.MetadataSection
import com.example.modules.stockopname.ui.components.SectionOneInventoryReport
import com.example.modules.stockopname.ui.components.SectionThreeProposals
import com.example.modules.stockopname.ui.components.SectionTwoChecklist
import com.example.modules.stockopname.ui.components.SignaturesFooter
import com.example.modules.stockopname.util.PdfPrintHelper
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubAdaptiveNavItem
import com.example.ui.theme.HubAdaptiveNavigationBar
import com.example.ui.theme.HubAdaptiveTopBar
import com.example.ui.theme.HubCanvasBg
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubRoyalBlue
import com.example.ui.theme.HubStatusError
import com.example.ui.theme.HubStatusWarning
import com.example.ui.theme.HubStatusWarningBg
import com.example.ui.theme.HubSurfaceColor
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.minActionHeight
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun StockOpnameMainScreen(
    viewModel: StockOpnameViewModel,
    modifier: Modifier = Modifier,
    onOpenDrawer: () -> Unit = {},
    onNavigateHome: () -> Unit = {}
) {
    val context = LocalContext.current
    val spec = LocalHubViewportSpec.current
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by rememberSaveable { mutableIntStateOf(0) }
    var tokoExpanded by remember { mutableStateOf(false) }

    val calendar = remember { Calendar.getInstance() }
    val datePickerDialog = remember {
        val initialParts = uiState.tanggal.split("-")
        val year = initialParts.getOrNull(0)?.toIntOrNull() ?: calendar.get(Calendar.YEAR)
        val month = (initialParts.getOrNull(1)?.toIntOrNull() ?: (calendar.get(Calendar.MONTH) + 1)) - 1
        val day = initialParts.getOrNull(2)?.toIntOrNull() ?: calendar.get(Calendar.DAY_OF_MONTH)
        DatePickerDialog(
            context,
            { _, selectedYear, selectedMonth, selectedDay ->
                val formatted = String.format("%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay)
                viewModel.onTanggalChanged(formatted)
            },
            year,
            month,
            day
        )
    }

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        topBar = {
            HubAdaptiveTopBar(
                title = when (currentTab) {
                    0 -> if (uiState.isEditMode) "Edit BA Setelah PI" else "BA Setelah PI"
                    1 -> "Riwayat BA Setelah PI"
                    else -> "Pengaturan BA Setelah PI"
                },
                navigationIcon = {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("action_drawer_button")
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
                    if (currentTab == 0) {
                        IconButton(
                            onClick = { viewModel.startNewRecord() },
                            modifier = Modifier.testTag("action_new_button")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Form Baru")
                        }
                    } else if (currentTab == 1) {
                        IconButton(
                            onClick = { viewModel.loadRiwayat() },
                            enabled = !uiState.isLoadingRiwayat,
                            modifier = Modifier.testTag("action_refresh_history")
                        ) {
                            if (uiState.isLoadingRiwayat) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh Riwayat")
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            HubAdaptiveNavigationBar(
                modifier = Modifier.testTag("stock_opname_bottom_nav"),
                items = listOf(
                    HubAdaptiveNavItem(
                        label = "BA Setelah PI",
                        icon = Icons.Default.Assignment,
                        selected = currentTab == 0,
                        testTag = "tab_ba_pi",
                        onClick = { currentTab = 0 }
                    ),
                    HubAdaptiveNavItem(
                        label = "Riwayat",
                        icon = Icons.Default.History,
                        selected = currentTab == 1,
                        badgeCount = uiState.riwayatList.size,
                        testTag = "tab_riwayat_pi",
                        onClick = {
                            viewModel.loadRiwayat()
                            currentTab = 1
                        }
                    ),
                    HubAdaptiveNavItem(
                        label = "Pengaturan",
                        icon = Icons.Default.Settings,
                        selected = currentTab == 2,
                        testTag = "tab_pengaturan_pi",
                        onClick = { currentTab = 2 }
                    )
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HubCanvasBg)
                .padding(innerPadding)
        ) {
            when (currentTab) {
                0 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                    ) {
                        AnimatedVisibility(visible = !uiState.isOnline) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(HubStatusWarningBg)
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Mode Offline — Data tetap tersimpan di Riwayat Lokal & otomatis tersinkron saat internet aktif.",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = HubStatusWarning
                                )
                            }
                        }

                        AnimatedVisibility(visible = uiState.isEditMode) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(HubStatusWarningBg)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        tint = HubStatusWarning,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Mode Edit",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = HubStatusWarning
                                        )
                                        Text(
                                            text = "ID: ${uiState.currentId}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 11.sp
                                            ),
                                            color = HubStatusWarning
                                        )
                                    }
                                }
                                Button(
                                    onClick = { viewModel.cancelEdit() },
                                    colors = ButtonDefaults.buttonColors(containerColor = HubStatusError, contentColor = Color.White),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .minActionHeight()
                                        .testTag("cancel_edit_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Batalkan", fontSize = 11.sp)
                                }
                            }
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(spec.screenPadding)
                                .testTag("document_card"),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, HubCardBorder),
                            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(spec.cardPadding)
                            ) {
                                CompanyHeader()
                                Spacer(modifier = Modifier.height(if (spec.isCompactPda) 10.dp else 14.dp))
                                Text(
                                    text = StockOpnameConstants.DOC_TITLE,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        textDecoration = TextDecoration.Underline,
                                        fontSize = if (spec.isNarrowWidth) 14.sp else 16.sp
                                    ),
                                    color = HubInkPrimary,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(spec.sectionSpacing))
                                MetadataSection(
                                    uiState = uiState,
                                    onOpenDatePicker = { datePickerDialog.show() },
                                    onTokoChanged = { viewModel.onTokoChanged(it) },
                                    tokoExpanded = tokoExpanded,
                                    onTokoExpandedChange = { tokoExpanded = it },
                                    onTimTokoChanged = { viewModel.onTimTokoChanged(it) },
                                    onTimICChanged = { viewModel.onTimICChanged(it) },
                                    onSpvHadirChanged = { viewModel.onSpvHadirChanged(it) },
                                    onKeteranganSpvChanged = { viewModel.onKeteranganSpvChanged(it) },
                                    onRefreshToko = { viewModel.refreshTokoList() }
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                HorizontalDivider(color = HubCardBorder)
                                Spacer(modifier = Modifier.height(16.dp))
                                SectionOneInventoryReport(
                                    stokSistemText = uiState.stokSistemText,
                                    stokHitungText = uiState.stokHitungText,
                                    selisih = uiState.selisih,
                                    onStokSistemChanged = { viewModel.onStokSistemChanged(it) },
                                    onStokHitungChanged = { viewModel.onStokHitungChanged(it) }
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                HorizontalDivider(color = HubCardBorder)
                                Spacer(modifier = Modifier.height(16.dp))
                                SectionTwoChecklist(
                                    checklist = uiState.checklist,
                                    onToggleChecklist = { viewModel.toggleChecklistItem(it) },
                                    isLainnyaChecked = uiState.isLainnyaChecked,
                                    onToggleLainnya = { viewModel.toggleLainnya(it) },
                                    lainnyaItems = uiState.lainnyaItems,
                                    onAddLainnya = { viewModel.addLainnyaItem() },
                                    onUpdateLainnya = { index, text -> viewModel.updateLainnyaItem(index, text) },
                                    onRemoveLainnya = { viewModel.removeLainnyaItem(it) }
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                HorizontalDivider(color = HubCardBorder)
                                Spacer(modifier = Modifier.height(16.dp))
                                SectionThreeProposals(
                                    usulanItems = uiState.usulanItems,
                                    onAddUsulan = { viewModel.addUsulanItem() },
                                    onUpdateUsulan = { index, text -> viewModel.updateUsulanItem(index, text) },
                                    onRemoveUsulan = { viewModel.removeUsulanItem(it) }
                                )
                                Spacer(modifier = Modifier.height(28.dp))
                                SignaturesFooter(tanggal = uiState.tanggal)
                            }
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spec.screenPadding, vertical = 6.dp)
                                .padding(bottom = 24.dp),
                            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
                            border = BorderStroke(1.dp, HubCardBorder),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(spec.cardPadding),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val current = viewModel.getCurrentStockOpname()
                                        viewModel.saveCurrentRecord {
                                            PdfPrintHelper.printDocument(context, current)
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("print_button"),
                                    enabled = !uiState.isSaving,
                                    colors = ButtonDefaults.buttonColors(containerColor = HubRoyalBlue),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    if (uiState.isSaving) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Menyimpan & Menyiapkan PDF...", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    } else {
                                        Icon(imageVector = Icons.Default.Print, contentDescription = null, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Simpan / Cetak PDF",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        val current = viewModel.getCurrentStockOpname()
                                        if (uiState.toko.isNotBlank()) {
                                            viewModel.saveCurrentRecord {
                                                PdfPrintHelper.sharePdf(context, current)
                                            }
                                        } else {
                                            PdfPrintHelper.sharePdf(context, current)
                                        }
                                    },
                                    enabled = !uiState.isSaving,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("share_pdf_button"),
                                    border = BorderStroke(1.dp, HubAccent.copy(alpha = 0.45f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = HubAccent),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Bagikan PDF", fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                1 -> {
                    StockOpnameHistoryView(
                        riwayatList = uiState.riwayatList,
                        searchQuery = uiState.riwayatQuery,
                        isLoading = uiState.isLoadingRiwayat,
                        isOnline = uiState.isOnline,
                        onSearchChange = { viewModel.onSearchRiwayat(it) },
                        onRefresh = { viewModel.loadRiwayat() },
                        onSyncPending = { viewModel.syncPendingRecords(silent = false) },
                        onEditRecord = { record ->
                            viewModel.loadRecordForEdit(record)
                            currentTab = 0
                            coroutineScope.launch {
                                try {
                                    scrollState.animateScrollTo(0)
                                } catch (_: Exception) {}
                            }
                        },
                        onDeleteRecord = { id -> viewModel.deleteRecord(id) },
                        onPrintRecord = { record -> PdfPrintHelper.printDocument(context, record) },
                        onShareRecord = { record -> PdfPrintHelper.sharePdf(context, record) },
                        onNewRecord = {
                            viewModel.startNewRecord()
                            currentTab = 0
                        }
                    )
                }
                2 -> {
                    StockOpnameSettingsView(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}
