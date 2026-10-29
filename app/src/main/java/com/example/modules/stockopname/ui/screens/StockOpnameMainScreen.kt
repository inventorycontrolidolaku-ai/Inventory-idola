package com.example.modules.stockopname.ui.screens

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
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
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockOpnameMainScreen(
    viewModel: StockOpnameViewModel,
    modifier: Modifier = Modifier,
    onOpenDrawer: () -> Unit = {},
    onNavigateHome: () -> Unit = {}
) {
    val context = LocalContext.current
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
            TopAppBar(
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
                title = {
                    Text(
                        text = when (currentTab) {
                            0 -> if (uiState.isEditMode) "Edit Berita Acara PI" else "BA PI"
                            1 -> "Riwayat BA PI"
                            else -> "Pengaturan BA PI"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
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
                            modifier = Modifier.testTag("action_refresh_history")
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh Riwayat")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("stock_opname_bottom_nav"),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                windowInsets = NavigationBarDefaults.windowInsets
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Assignment,
                            contentDescription = "BA PI"
                        )
                    },
                    label = {
                        Text(
                            text = "BA PI",
                            fontWeight = if (currentTab == 0) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 11.5.sp
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("tab_ba_pi")
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = {
                        viewModel.loadRiwayat()
                        currentTab = 1
                    },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (uiState.riwayatList.isNotEmpty()) {
                                    Badge { Text("${uiState.riwayatList.size}") }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "Riwayat"
                            )
                        }
                    },
                    label = {
                        Text(
                            text = "Riwayat",
                            fontWeight = if (currentTab == 1) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 11.5.sp
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("tab_riwayat_pi")
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Pengaturan"
                        )
                    },
                    label = {
                        Text(
                            text = "Pengaturan",
                            fontWeight = if (currentTab == 2) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 11.5.sp
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("tab_pengaturan_pi")
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                0 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                    ) {
                        AnimatedVisibility(visible = uiState.isEditMode) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFFFF3CD))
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
                                        tint = Color(0xFFD97706),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Mode Edit",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF856404)
                                        )
                                        Text(
                                            text = "ID: ${uiState.currentId}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 11.sp
                                            ),
                                            color = Color(0xFF856404)
                                        )
                                    }
                                }
                                Button(
                                    onClick = { viewModel.cancelEdit() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC3545)),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.testTag("cancel_edit_button")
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
                                .padding(12.dp)
                                .testTag("document_card"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                CompanyHeader()
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = StockOpnameConstants.DOC_TITLE,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        textDecoration = TextDecoration.Underline,
                                        fontSize = 16.sp
                                    ),
                                    color = Color.Black,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                MetadataSection(
                                    uiState = uiState,
                                    onOpenDatePicker = { datePickerDialog.show() },
                                    onTokoChanged = { viewModel.onTokoChanged(it) },
                                    tokoExpanded = tokoExpanded,
                                    onTokoExpandedChange = { tokoExpanded = it },
                                    onTimTokoChanged = { viewModel.onTimTokoChanged(it) },
                                    onTimICChanged = { viewModel.onTimICChanged(it) },
                                    onSpvHadirChanged = { viewModel.onSpvHadirChanged(it) },
                                    onKeteranganSpvChanged = { viewModel.onKeteranganSpvChanged(it) }
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                HorizontalDivider(color = Color(0xFFE0E0E0))
                                Spacer(modifier = Modifier.height(16.dp))
                                SectionOneInventoryReport(
                                    stokSistemText = uiState.stokSistemText,
                                    stokHitungText = uiState.stokHitungText,
                                    selisih = uiState.selisih,
                                    onStokSistemChanged = { viewModel.onStokSistemChanged(it) },
                                    onStokHitungChanged = { viewModel.onStokHitungChanged(it) }
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                HorizontalDivider(color = Color(0xFFE0E0E0))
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
                                HorizontalDivider(color = Color(0xFFE0E0E0))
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
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .padding(bottom = 24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.saveCurrentRecord() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("save_button"),
                                    enabled = !uiState.isSaving,
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    if (uiState.isSaving) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Menyimpan...", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    } else {
                                        Icon(imageVector = Icons.Default.Save, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (uiState.isEditMode) "Update Berita Acara" else "Simpan ke Database",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            val current = viewModel.getCurrentStockOpname()
                                            viewModel.saveCurrentRecord {
                                                PdfPrintHelper.printDocument(context, current)
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("print_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28A745)),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Cetak / PDF", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            val current = viewModel.getCurrentStockOpname()
                                            PdfPrintHelper.sharePdf(context, current)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("share_pdf_button"),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Bagikan PDF", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                FilledTonalButton(
                                    onClick = {
                                        viewModel.loadRiwayat()
                                        currentTab = 1
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                        .testTag("riwayat_button"),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Riwayat Berita Acara (${uiState.riwayatList.size})", fontWeight = FontWeight.SemiBold)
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
                        onSearchChange = { viewModel.onSearchRiwayat(it) },
                        onRefresh = { viewModel.loadRiwayat() },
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
