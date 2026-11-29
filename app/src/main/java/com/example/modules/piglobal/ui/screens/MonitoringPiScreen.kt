package com.example.modules.piglobal.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.piglobal.data.model.MonitoringRecord
import com.example.modules.piglobal.data.model.StoreItem
import com.example.modules.piglobal.ui.PiGlobalViewModel
import com.example.modules.piglobal.ui.components.FastSearchableListDialog
import com.example.modules.piglobal.ui.components.GenericDropdownField
import com.example.modules.piglobal.ui.components.SectionHeader
import com.example.modules.piglobal.ui.components.SelisihBox
import com.example.modules.piglobal.ui.components.StatCard
import com.example.modules.piglobal.ui.components.StoreDropdownField
import com.example.modules.piglobal.ui.theme.*
import com.example.modules.piglobal.util.PiConstants
import com.example.modules.piglobal.util.NumericOutlinedTextField
import com.example.modules.piglobal.util.ThousandsSeparatorVisualTransformation
import com.example.ui.theme.StoreNameBanner
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonitoringPiScreen(
    viewModel: PiGlobalViewModel,
    onOpenDrawer: () -> Unit,
    onNavigateHome: () -> Unit = {}
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    val pendingList by viewModel.pendingMonitoring.collectAsState()
    val allMonitoringList by viewModel.allMonitoring.collectAsState()
    val storesList by viewModel.stores.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val context = LocalContext.current

    // Prefill state from Riwayat "Kategori Belum Di-Input" or Jadwal PI
    var prefillStoreName by remember { mutableStateOf<String?>(null) }
    var prefillTanggal by remember { mutableStateOf<String?>(null) }
    var prefillKategori by remember { mutableStateOf<String?>(null) }

    val schedulePrefill by viewModel.monitoringSchedulePrefill.collectAsState()
    androidx.compose.runtime.LaunchedEffect(schedulePrefill) {
        val req = schedulePrefill ?: return@LaunchedEffect
        prefillStoreName = req.storeName
        if (req.dateIso.isNotBlank()) prefillTanggal = req.dateIso
        prefillKategori = null
        selectedSubTab = 0
        viewModel.consumeMonitoringSchedulePrefill()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("monitoring_pi_open_drawer")
                    ) {
                        Icon(Icons.Default.Menu, contentDescription = "Buka Menu", tint = Color.White)
                    }
                },
                title = {
                    Column {
                        Text(
                            "Monitoring Hasil PI",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.5.sp,
                            color = Color.White
                        )
                        Text(
                            "Ceklis & Rekap Release Dokumen",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.refreshMonitoringFromRemote() },
                        enabled = !isSyncing
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang", tint = Color.White)
                        }
                    }
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Pengaturan", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1546B5)
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF4F6FB))
        ) {
            TabRow(
                selectedTabIndex = selectedSubTab,
                containerColor = Color.White,
                contentColor = BrandBlue
            ) {
                Tab(
                    selected = selectedSubTab == 0,
                    onClick = { selectedSubTab = 0 },
                    text = { Text("Input & Antrean (${pendingList.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedSubTab == 1,
                    onClick = { selectedSubTab = 1 },
                    text = { Text("Riwayat Monitoring", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedSubTab == 2,
                    onClick = { selectedSubTab = 2 },
                    text = { Text("Rekap Monitoring", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
            }

            when (selectedSubTab) {
                0 -> MonitoringInputContent(
                    stores = storesList,
                    pendingList = pendingList,
                    isSyncing = isSyncing,
                    onAddItem = { tgl, store, kat, s, f, pic ->
                        viewModel.addMonitoringItem(tgl, store, kat, s, f, pic)
                    },
                    onDeleteItem = { viewModel.deleteMonitoringById(it) },
                    onClearAll = { viewModel.clearPendingMonitoring() },
                    onSendPending = { viewModel.sendPendingMonitoring() },
                    onFetchStores = { viewModel.fetchStoresFromSpreadsheet() },
                    onExportCsv = {
                        val csv = viewModel.exportMonitoringCsv()
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/csv"
                            putExtra(Intent.EXTRA_SUBJECT, "Ceklis_Monitoring_PI_${PiConstants.todayIso()}.csv")
                            putExtra(Intent.EXTRA_TEXT, csv)
                        }
                        context.startActivity(Intent.createChooser(intent, "Bagikan CSV Monitoring"))
                    },
                    prefillStore = prefillStoreName?.let { target ->
                        storesList.find {
                            it.nama.equals(target, ignoreCase = true) ||
                                com.example.modules.jadwalpi.data.model.StoreMatchUtils.isSameStore(
                                    "", target, it.id, it.nama
                                )
                        } ?: StoreItem(
                            id = com.example.modules.jadwalpi.data.model.StoreMatchUtils.extractCode(target),
                            nama = target
                        )
                    },
                    prefillTanggal = prefillTanggal,
                    prefillKategori = prefillKategori,
                    onClearPrefill = {
                        prefillStoreName = null
                        prefillTanggal = null
                        prefillKategori = null
                    }
                )
                1 -> MonitoringHistoryContent(
                    records = allMonitoringList,
                    stores = storesList,
                    onRefresh = { viewModel.refreshMonitoringFromRemote() },
                    onUpdateRecord = { viewModel.updateMonitoringRecord(it) },
                    onDeleteRecord = { viewModel.deleteMonitoring(it) },
                    isSyncing = isSyncing,
                    onQuickInputCategory = { storeName, tanggalIso, kat ->
                        prefillStoreName = storeName
                        prefillTanggal = tanggalIso
                        prefillKategori = kat
                        selectedSubTab = 0
                        Toast.makeText(context, "Membuka form input untuk $kat di $storeName", Toast.LENGTH_SHORT).show()
                    }
                )
                2 -> MonitoringRekapContent(
                    records = allMonitoringList
                )
            }
        }
    }

    if (showSettingsDialog) {
        PiGlobalSettingsDialog(
            viewModel = viewModel,
            onDismiss = { showSettingsDialog = false }
        )
    }
}

@Composable
fun MonitoringInputContent(
    stores: List<StoreItem>,
    pendingList: List<MonitoringRecord>,
    isSyncing: Boolean,
    onAddItem: (String, StoreItem, String, Long, Long, String) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onClearAll: () -> Unit,
    onSendPending: () -> Unit,
    onFetchStores: () -> Unit,
    onExportCsv: () -> Unit,
    prefillStore: StoreItem? = null,
    prefillTanggal: String? = null,
    prefillKategori: String? = null,
    onClearPrefill: () -> Unit = {}
) {
    var tanggal by remember { mutableStateOf(PiConstants.todayIso()) }
    var selectedStore by remember { mutableStateOf<StoreItem?>(null) }
    var selectedKategori by remember { mutableStateOf("") }
    var selectedPic by remember { mutableStateOf("") }

    androidx.compose.runtime.LaunchedEffect(prefillStore, prefillTanggal, prefillKategori) {
        prefillStore?.let { selectedStore = it }
        prefillTanggal?.let { tanggal = it }
        prefillKategori?.let { selectedKategori = it }
        if (prefillStore != null || prefillTanggal != null || prefillKategori != null) {
            onClearPrefill()
        }
    }

    // Numeric inputs without leading 0 bug and without comma disruptions
    var stokSistemStr by remember { mutableStateOf("") }
    var stokFisikStr by remember { mutableStateOf("") }

    var showCategoryDialog by remember { mutableStateOf(false) }

    // BD Store detection
    val isBd = remember(selectedStore) {
        selectedStore?.let { PiConstants.isBdStore(it.id, it.nama) } ?: false
    }

    val kategoriOptions = remember(isBd) {
        if (isBd) PiConstants.KAT_BD else PiConstants.KAT_UMUM
    }

    // Live difference
    val selisih = remember(stokSistemStr, stokFisikStr) {
        val s = PiConstants.parseRawNumber(stokSistemStr)
        val f = PiConstants.parseRawNumber(stokFisikStr)
        f - s
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 220.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(title = "Form Input Ceklis", subtitle = "Stok Sistem vs Fisik")

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = tanggal,
                        onValueChange = { tanggal = it },
                        label = { Text("Tanggal (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandBlue,
                            unfocusedBorderColor = Slate200
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Store dropdown (strictly from spreadsheet)
                    if (stores.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFEF3C7),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Master toko dari spreadsheet belum dimuat.",
                                    fontSize = 12.sp,
                                    color = Color(0xFF92400E),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp)
                                )
                                Button(
                                    onClick = onFetchStores,
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandNavy),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Tarik Toko", fontSize = 11.5.sp, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    } else {
                        StoreDropdownField(
                            stores = stores,
                            selectedStore = selectedStore,
                            onStoreSelected = {
                                selectedStore = it
                                selectedKategori = ""
                            }
                        )
                    }

                    if (isBd) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = StatusPurple.copy(alpha = 0.12f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, StatusPurple.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = "🔒 Mode BD Aktif — 24 Kategori Khusus (BBY01-CAMAN / BOS130)",
                                color = StatusPurple,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Fast Category Selector
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedKategori,
                            onValueChange = {},
                            readOnly = true,
                            enabled = selectedStore != null,
                            label = { Text("Kategori Barang *") },
                            placeholder = { Text(if (selectedStore == null) "Pilih toko terlebih dahulu" else "Ketuk untuk memilih kategori…") },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    modifier = Modifier.clickable(enabled = selectedStore != null) { showCategoryDialog = true }
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = selectedStore != null) { showCategoryDialog = true },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandBlue,
                                unfocusedBorderColor = Slate200
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // PIC Dropdown
                    GenericDropdownField(
                        label = "PIC PI *",
                        options = PiConstants.PIC_LIST,
                        selectedOption = selectedPic,
                        onOptionSelected = { selectedPic = it },
                        enabled = true,
                        placeholder = "Pilih PIC PI…"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Stock inputs row with clean numeric input (no cursor jumps)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        NumericOutlinedTextField(
                            value = stokSistemStr,
                            onValueChange = { stokSistemStr = it },
                            separator = ',',
                            label = { Text("Stok Sistem") },
                            placeholder = { Text("0") },
                            supportingText = {
                                if (stokSistemStr.isNotBlank()) {
                                    val num = stokSistemStr.toLongOrNull() ?: 0L
                                    Text(
                                        text = "= ${PiConstants.formatNumber(num)}",
                                        fontSize = 11.sp,
                                        color = BrandBlue,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandBlue,
                                unfocusedBorderColor = Slate200
                            )
                        )

                        NumericOutlinedTextField(
                            value = stokFisikStr,
                            onValueChange = { stokFisikStr = it },
                            separator = ',',
                            label = { Text("Stok Fisik") },
                            placeholder = { Text("0") },
                            supportingText = {
                                if (stokFisikStr.isNotBlank()) {
                                    val num = stokFisikStr.toLongOrNull() ?: 0L
                                    Text(
                                        text = "= ${PiConstants.formatNumber(num)}",
                                        fontSize = 11.sp,
                                        color = BrandBlue,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandBlue,
                                unfocusedBorderColor = Slate200
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    SelisihBox(
                        label = "Selisih (Fisik − Sistem)",
                        value = selisih,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val store = selectedStore ?: return@Button
                            if (selectedKategori.isBlank() || selectedPic.isBlank()) return@Button
                            val s = PiConstants.parseRawNumber(stokSistemStr)
                            val f = PiConstants.parseRawNumber(stokFisikStr)
                            onAddItem(tanggal, store, selectedKategori, s, f, selectedPic)
                            stokSistemStr = ""
                            stokFisikStr = ""
                            selectedKategori = ""
                        },
                        enabled = selectedStore != null && selectedKategori.isNotBlank() && selectedPic.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tambah ke Antrean Siap Kirim", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Pending Queue Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = "Daftar Siap Kirim",
                        subtitle = "${pendingList.size} item"
                    )

                    if (pendingList.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Belum ada item di antrean.\nIsi form di atas lalu klik Tambah.",
                                color = Slate400,
                                fontSize = 13.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            pendingList.forEachIndexed { index, item ->
                                PendingItemRow(
                                    index = index + 1,
                                    record = item,
                                    onDelete = { onDeleteItem(item.id) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = Slate200)
                        Spacer(modifier = Modifier.height(10.dp))

                        val totSistem = pendingList.sumOf { it.sistem }
                        val totFisik = pendingList.sumOf { it.fisik }
                        val totSelisih = totFisik - totSistem

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("TOTAL SISTEM", fontSize = 10.sp, color = Slate500, fontWeight = FontWeight.Bold)
                                Text(PiConstants.formatNumber(totSistem), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Column {
                                Text("TOTAL FISIK", fontSize = 10.sp, color = Slate500, fontWeight = FontWeight.Bold)
                                Text(PiConstants.formatNumber(totFisik), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Column {
                                Text("TOTAL SELISIH", fontSize = 10.sp, color = Slate500, fontWeight = FontWeight.Bold)
                                val color = if (totSelisih > 0) StatusGreen else if (totSelisih < 0) StatusRed else Slate700
                                Text(
                                    PiConstants.formatSigned(totSelisih),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = color
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onClearAll,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(9.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
                            ) {
                                Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Kosongkan", fontSize = 11.5.sp, maxLines = 1, softWrap = false)
                            }

                            OutlinedButton(
                                onClick = onExportCsv,
                                modifier = Modifier.weight(0.8f),
                                shape = RoundedCornerShape(9.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
                            ) {
                                Icon(imageVector = Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("CSV", fontSize = 11.5.sp, maxLines = 1, softWrap = false)
                            }

                            Button(
                                onClick = onSendPending,
                                enabled = !isSyncing,
                                colors = ButtonDefaults.buttonColors(containerColor = StatusGreen),
                                modifier = Modifier.weight(1.3f),
                                shape = RoundedCornerShape(9.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(imageVector = Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Kirim (${pendingList.size})", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCategoryDialog) {
        FastSearchableListDialog(
            title = "Pilih Kategori Barang",
            items = kategoriOptions,
            onSelect = { selectedKategori = it },
            onDismiss = { showCategoryDialog = false }
        )
    }
}

@Composable
fun MonitoringRekapContent(records: List<MonitoringRecord>) {
    val totalRecords = records.size
    val totSistem = records.sumOf { it.sistem }
    val totFisik = records.sumOf { it.fisik }
    val totSelisih = totFisik - totSistem
    val distinctStores = records.map { it.location }.filter { it.isNotBlank() }.distinct().size

    val byStore = remember(records) {
        records.groupBy { it.location }
            .map { (store, list) ->
                val s = list.sumOf { it.sistem }
                val f = list.sumOf { it.fisik }
                Triple(store, list.size, f - s)
            }
            .sortedByDescending { it.second }
    }

    val byPic = remember(records) {
        records.groupBy { it.pic }
            .map { (pic, list) ->
                Pair(pic, list.size)
            }
            .sortedByDescending { it.second }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(title = "Rekapitulasi Monitoring Release Dokumen")
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard("Total Baris", "$totalRecords", BrandBlue, Modifier.weight(1f))
                        StatCard("Toko Terlibat", "$distinctStores", Slate900, Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard("Total Sistem", PiConstants.formatNumber(totSistem), Slate900, Modifier.weight(1f))
                        StatCard("Total Fisik", PiConstants.formatNumber(totFisik), Slate900, Modifier.weight(1f))
                        val selColor = if (totSelisih > 0) StatusGreen else if (totSelisih < 0) StatusRed else Slate700
                        StatCard("Total Selisih", PiConstants.formatSigned(totSelisih), selColor, Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(title = "Monitoring Per Toko")
                    Spacer(modifier = Modifier.height(8.dp))

                    if (byStore.isEmpty()) {
                        Text("Belum ada data monitoring.", color = Slate400, fontSize = 12.sp)
                    } else {
                        byStore.forEachIndexed { i, itm ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${i + 1}. ${itm.first}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("${itm.second} baris", fontSize = 12.sp, color = Slate500, maxLines = 1, softWrap = false)
                                    val c = if (itm.third > 0) StatusGreen else if (itm.third < 0) StatusRed else Slate700
                                    Text(PiConstants.formatSigned(itm.third), fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = c, maxLines = 1, softWrap = false)
                                }
                            }
                            HorizontalDivider(color = Slate200)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PendingItemRow(index: Int, record: MonitoringRecord, onDelete: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFFF8FAFC),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$index. ${record.location}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Slate900
                )
                Text(
                    text = "${record.kategori} · PIC: ${record.pic}",
                    fontSize = 11.5.sp,
                    color = Slate500
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Sistem: ${record.sistem}", fontSize = 11.sp, color = Slate700)
                    Text("Fisik: ${record.fisik}", fontSize = 11.sp, color = Slate700)
                    val color = if (record.selisih > 0) StatusGreen else if (record.selisih < 0) StatusRed else Slate700
                    Text(
                        "Selisih: ${PiConstants.formatSigned(record.selisih)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                }
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Hapus",
                    tint = StatusRed,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

data class StoreDateGroup(
    val location: String,
    val tanggalTxt: String,
    val tanggalIso: String,
    val records: List<MonitoringRecord>,
    val expectedCategories: List<String>,
    val enteredCategories: Set<String>,
    val missingCategories: List<String>,
    val totalSistem: Long,
    val totalFisik: Long,
    val totalSelisih: Long,
    val isComplete: Boolean,
    val sortDateMillis: Long = 0L,
    val latestCreatedAt: Long = 0L,
    val maxRemoteNo: Long = 0L,
    val maxId: Long = 0L
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MonitoringHistoryContent(
    records: List<MonitoringRecord>,
    stores: List<StoreItem>,
    onRefresh: () -> Unit,
    onUpdateRecord: (MonitoringRecord) -> Unit,
    onDeleteRecord: (MonitoringRecord) -> Unit,
    isSyncing: Boolean,
    onQuickInputCategory: (storeName: String, tanggalIso: String, kategori: String) -> Unit = { _, _, _ -> }
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedStoreFilter by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("") }
    var filterStatus by remember { mutableStateOf("SEMUA") } // "SEMUA", "BELUM_LENGKAP", "LENGKAP"
    var viewMode by remember { mutableStateOf("GRUP") } // "GRUP" or "DAFTAR"
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showStoreDialog by remember { mutableStateOf(false) }
    var recordToEdit by remember { mutableStateOf<MonitoringRecord?>(null) }
    var recordToDelete by remember { mutableStateOf<MonitoringRecord?>(null) }

    // Map of group expanded states
    val expandedMap = remember { androidx.compose.runtime.mutableStateMapOf<String, Boolean>() }

    val categoryOptions = remember(records) {
        val set = linkedSetOf("Semua Kategori")
        records.forEach { if (it.kategori.isNotBlank()) set.add(it.kategori.trim()) }
        PiConstants.KAT_UMUM.forEach { set.add(it) }
        set.toList()
    }

    val storeOptions = remember(records, stores) {
        val set = linkedSetOf("Semua Toko")
        stores.forEach { if (it.nama.isNotBlank()) set.add(it.nama.trim()) }
        records.forEach { if (it.location.isNotBlank()) set.add(it.location.trim()) }
        set.toList()
    }

    val filteredRecords = remember(records, searchQuery, selectedStoreFilter, selectedCategoryFilter) {
        records.filter { r ->
            val matchStore = selectedStoreFilter.isBlank() || selectedStoreFilter == "Semua Toko" || r.location.equals(selectedStoreFilter, ignoreCase = true)
            val matchCategory = selectedCategoryFilter.isBlank() || selectedCategoryFilter == "Semua Kategori" ||
                    r.kategori.equals(selectedCategoryFilter, ignoreCase = true) ||
                    r.kategori.contains(selectedCategoryFilter, ignoreCase = true)
            val matchSearch = searchQuery.isBlank() ||
                    r.location.contains(searchQuery, ignoreCase = true) ||
                    r.kategori.contains(searchQuery, ignoreCase = true) ||
                    r.pic.contains(searchQuery, ignoreCase = true) ||
                    r.tanggalTxt.contains(searchQuery, ignoreCase = true)
            matchStore && matchCategory && matchSearch
        }.sortedWith(
            compareByDescending<MonitoringRecord> {
                PiConstants.parseDateOnlyMillis(it.tanggal.ifBlank { it.tanggalTxt })
            }
                .thenByDescending { it.createdAt }
                .thenByDescending { it.remoteNo }
                .thenByDescending { it.id }
        )
    }

    // Grouping per Toko & per Tanggal
    val groupedData = remember(filteredRecords) {
        filteredRecords.groupBy { "${it.location}___${it.tanggalTxt}" }
            .map { (_, list) ->
                val loc = list.first().location
                val tglTxt = list.first().tanggalTxt
                val tglIso = list.firstOrNull { it.tanggal.isNotBlank() }?.tanggal ?: PiConstants.dmyToIso(tglTxt)
                val isBd = PiConstants.isBdStore("", loc)
                val expected = (if (isBd) PiConstants.KAT_BD else PiConstants.KAT_UMUM).filter { it != "ALL" }
                val entered = list.map { it.kategori.trim().uppercase() }.toSet()
                val missing = expected.filter { exp ->
                    entered.none { it.equals(exp, ignoreCase = true) || it.startsWith(exp.take(3)) }
                }
                val totS = list.sumOf { it.sistem }
                val totF = list.sumOf { it.fisik }
                val sortDate = PiConstants.parseDateOnlyMillis(tglIso.ifBlank { tglTxt })
                val latestCreated = list.maxOfOrNull { it.createdAt } ?: 0L
                val maxRemote = list.maxOfOrNull { it.remoteNo } ?: 0L
                val maxId = list.maxOfOrNull { it.id } ?: 0L
                StoreDateGroup(
                    location = loc,
                    tanggalTxt = tglTxt,
                    tanggalIso = tglIso,
                    records = list,
                    expectedCategories = expected,
                    enteredCategories = entered,
                    missingCategories = missing,
                    totalSistem = totS,
                    totalFisik = totF,
                    totalSelisih = totF - totS,
                    isComplete = missing.isEmpty(),
                    sortDateMillis = sortDate,
                    latestCreatedAt = latestCreated,
                    maxRemoteNo = maxRemote,
                    maxId = maxId
                )
            }
            .sortedWith(
                compareByDescending<StoreDateGroup> { it.sortDateMillis }
                    .thenByDescending { it.latestCreatedAt }
                    .thenByDescending { it.maxRemoteNo }
                    .thenByDescending { it.maxId }
            )
    }

    val displayedGroups = remember(groupedData, filterStatus) {
        when (filterStatus) {
            "BELUM_LENGKAP" -> groupedData.filter { !it.isComplete }
            "LENGKAP" -> groupedData.filter { it.isComplete }
            else -> groupedData
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search & Action Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "Cari toko / kategori / PIC…",
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandBlue,
                    unfocusedBorderColor = Slate200
                )
            )

            // Tombol Filter Toko
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selectedStoreFilter.isNotBlank() && selectedStoreFilter != "Semua Toko") BrandBlue else Color(0xFFF1F5F9),
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(onClick = { showStoreDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Store,
                        contentDescription = "Filter Toko",
                        tint = if (selectedStoreFilter.isNotBlank() && selectedStoreFilter != "Semua Toko") Color.White else BrandNavy,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Tombol Filter Kategori
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selectedCategoryFilter.isNotBlank() && selectedCategoryFilter != "Semua Kategori") BrandBlue else Color(0xFFF1F5F9),
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(onClick = { showCategoryDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Filter Kategori",
                        tint = if (selectedCategoryFilter.isNotBlank() && selectedCategoryFilter != "Semua Kategori") Color.White else BrandNavy,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Active Filter Chips
        if ((selectedCategoryFilter.isNotBlank() && selectedCategoryFilter != "Semua Kategori") ||
            (selectedStoreFilter.isNotBlank() && selectedStoreFilter != "Semua Toko")
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectedStoreFilter.isNotBlank() && selectedStoreFilter != "Semua Toko") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFE2E8F0),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Toko: $selectedStoreFilter",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Slate700
                            )
                            Spacer(Modifier.width(4.dp))
                            IconButton(
                                onClick = { selectedStoreFilter = "" },
                                modifier = Modifier.size(18.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Hapus", tint = Slate700, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }

                if (selectedCategoryFilter.isNotBlank() && selectedCategoryFilter != "Semua Kategori") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFDBEAFE),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BrandBlue.copy(alpha = 0.4f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Kategori: $selectedCategoryFilter",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BrandNavy
                            )
                            Spacer(Modifier.width(4.dp))
                            IconButton(
                                onClick = { selectedCategoryFilter = "" },
                                modifier = Modifier.size(18.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Hapus", tint = BrandNavy, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Status Filter Chips + View Mode Toggle (FlowRow prevents 1-char vertical wrapping on narrow phones)
        val incompleteCount = groupedData.count { !it.isComplete }
        val completeCount = groupedData.count { it.isComplete }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (filterStatus == "SEMUA") BrandBlue else Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, if (filterStatus == "SEMUA") BrandBlue else Slate200),
                modifier = Modifier.clickable { filterStatus = "SEMUA" }
            ) {
                Text(
                    text = "Semua (${groupedData.size})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    color = if (filterStatus == "SEMUA") Color.White else Slate700,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (filterStatus == "BELUM_LENGKAP") Color(0xFFF59E0B) else Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, if (filterStatus == "BELUM_LENGKAP") Color(0xFFF59E0B) else Slate200),
                modifier = Modifier.clickable { filterStatus = "BELUM_LENGKAP" }
            ) {
                Text(
                    text = "⚠ Belum Lengkap ($incompleteCount)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    color = if (filterStatus == "BELUM_LENGKAP") Color.White else Color(0xFFB45309),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (filterStatus == "LENGKAP") StatusGreen else Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, if (filterStatus == "LENGKAP") StatusGreen else Slate200),
                modifier = Modifier.clickable { filterStatus = "LENGKAP" }
            ) {
                Text(
                    text = "✓ Lengkap ($completeCount)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    color = if (filterStatus == "LENGKAP") Color.White else StatusGreen,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, BrandBlue.copy(alpha = 0.35f)),
                modifier = Modifier.clickable {
                    viewMode = if (viewMode == "GRUP") "DAFTAR" else "GRUP"
                }
            ) {
                Text(
                    text = if (viewMode == "GRUP") "Mode: Toko & Tgl" else "Mode: Daftar Baris",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    color = BrandBlue,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredRecords.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tidak ada riwayat monitoring yang cocok.",
                    color = Slate400,
                    fontSize = 13.sp
                )
            }
        } else if (viewMode == "GRUP") {
            // Tampilan Dikelompokkan Per Toko Per Tanggal dengan Kategori Belum Diinput
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .imePadding(),
                contentPadding = PaddingValues(bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(displayedGroups, key = { _, g -> "${g.location}_${g.tanggalTxt}" }) { _, group ->
                    val groupKey = "${group.location}_${group.tanggalTxt}"
                    val isExpanded = expandedMap[groupKey] ?: true // default expanded

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (group.isComplete) Color(0xFFBBF7D0) else Color(0xFFFED7AA)),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // Header: Penanda Toko Berwarna Unik + Tanggal
                            StoreNameBanner(
                                storeName = group.location,
                                trailingContent = {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color.White
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarToday,
                                                contentDescription = null,
                                                tint = Slate500,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = group.tanggalTxt,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Slate700
                                            )
                                        }
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Status Chip & Subtotals Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp)
                                ) {
                                    if (group.isComplete) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFFDCFCE7),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF86EFAC))
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = StatusGreen,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Lengkap (${group.records.size}/${group.expectedCategories.size} Kategori)",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = StatusGreen
                                                )
                                            }
                                        }
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFFFEF3C7),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A))
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Warning,
                                                    contentDescription = null,
                                                    tint = Color(0xFFD97706),
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Belum Lengkap (${group.records.size}/${group.expectedCategories.size} · ${group.missingCategories.size} belum)",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFB45309)
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Tombol Salin Laporan Ringkasan Toko (WhatsApp)
                                    IconButton(
                                        onClick = {
                                            val report = buildString {
                                                appendLine("📋 *LAPORAN MONITORING PI*")
                                                appendLine("🏬 Toko: ${group.location}")
                                                appendLine("📅 Tanggal: ${group.tanggalTxt}")
                                                appendLine("📊 Status: ${if (group.isComplete) "✅ LENGKAP (${group.records.size}/${group.expectedCategories.size})" else "⚠️ BELUM LENGKAP (${group.records.size}/${group.expectedCategories.size}) - ${group.missingCategories.size} Kategori Belum Diinput"}")
                                                appendLine("------------------------------")
                                                appendLine("Total Sistem : ${PiConstants.formatNumber(group.totalSistem)}")
                                                appendLine("Total Fisik  : ${PiConstants.formatNumber(group.totalFisik)}")
                                                appendLine("Total Selisih: ${PiConstants.formatSigned(group.totalSelisih)}")
                                                if (group.missingCategories.isNotEmpty()) {
                                                    appendLine("------------------------------")
                                                    appendLine("❗ *Kategori Belum Diinput (${group.missingCategories.size}):*")
                                                    group.missingCategories.forEach { appendLine("• $it") }
                                                }
                                            }
                                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                            val clip = android.content.ClipData.newPlainText("Laporan PI ${group.location}", report)
                                            clipboard.setPrimaryClip(clip)
                                            Toast.makeText(context, "Laporan ${group.location} disalin ke clipboard", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = "Bagikan Ringkasan",
                                            tint = BrandBlue,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    // Expand / Collapse Chevron
                                    IconButton(
                                        onClick = {
                                            expandedMap[groupKey] = !isExpanded
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = if (isExpanded) "Tutup" else "Buka",
                                            tint = Slate700,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Subtotal Strip
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF8FAFC),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Sistem: ${PiConstants.formatNumber(group.totalSistem)}", fontSize = 11.5.sp, color = Slate600)
                                    Text("Fisik: ${PiConstants.formatNumber(group.totalFisik)}", fontSize = 11.5.sp, color = Slate600)
                                    val selColor = if (group.totalSelisih > 0) StatusGreen else if (group.totalSelisih < 0) StatusRed else Slate700
                                    Text(
                                        "Selisih: ${PiConstants.formatSigned(group.totalSelisih)}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = selColor
                                    )
                                }
                            }

                            // Expanded Section
                            AnimatedVisibility(visible = isExpanded) {
                                Column(modifier = Modifier.padding(top = 10.dp)) {
                                    // SECTION: KATEGORI BELUM DI-INPUT
                                    if (group.missingCategories.isNotEmpty()) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFFFFFBEB),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Warning,
                                                        contentDescription = null,
                                                        tint = Color(0xFFD97706),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = "Kategori Belum Di-Input (${group.missingCategories.size})",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.5.sp,
                                                        color = Color(0xFF92400E)
                                                    )
                                                }

                                                Text(
                                                    text = "Ketuk kategori di bawah untuk langsung input:",
                                                    fontSize = 10.5.sp,
                                                    color = Color(0xFFB45309),
                                                    modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
                                                )

                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    group.missingCategories.forEach { missingCat ->
                                                        Surface(
                                                            shape = RoundedCornerShape(14.dp),
                                                            color = Color.White,
                                                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B)),
                                                            modifier = Modifier.clickable {
                                                                onQuickInputCategory(group.location, group.tanggalIso, missingCat)
                                                            }
                                                        ) {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Add,
                                                                    contentDescription = null,
                                                                    tint = Color(0xFFD97706),
                                                                    modifier = Modifier.size(12.dp)
                                                                )
                                                                Spacer(modifier = Modifier.width(3.dp))
                                                                Text(
                                                                    text = missingCat,
                                                                    fontSize = 11.sp,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    color = Color(0xFF92400E)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))
                                    }

                                    // SECTION: KATEGORI SUDAH DI-INPUT
                                    Text(
                                        text = "Kategori Sudah Di-Input (${group.records.size})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Slate700,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )

                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        group.records.forEach { item ->
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFF8FAFC),
                                                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = item.kategori,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.5.sp,
                                                            color = Slate900,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        Text(
                                                            text = "PIC: ${item.pic}",
                                                            fontSize = 11.sp,
                                                            color = Slate500
                                                        )
                                                    }

                                                    Spacer(modifier = Modifier.height(4.dp))

                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        FlowRow(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .padding(end = 8.dp),
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                                        ) {
                                                            Text("Sistem: ${PiConstants.formatNumber(item.sistem)}", fontSize = 11.sp, color = Slate600, maxLines = 1, softWrap = false)
                                                            Text("Fisik: ${PiConstants.formatNumber(item.fisik)}", fontSize = 11.sp, color = Slate600, maxLines = 1, softWrap = false)
                                                            val color = if (item.selisih > 0) StatusGreen else if (item.selisih < 0) StatusRed else Slate700
                                                            Text(
                                                                "Selisih: ${PiConstants.formatSigned(item.selisih)}",
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = color,
                                                                maxLines = 1,
                                                                softWrap = false
                                                            )
                                                        }

                                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                            OutlinedButton(
                                                                onClick = { recordToEdit = item },
                                                                shape = RoundedCornerShape(6.dp),
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                                modifier = Modifier.height(30.dp)
                                                            ) {
                                                                Icon(Icons.Default.Edit, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(12.dp))
                                                                Spacer(modifier = Modifier.width(3.dp))
                                                                Text("Edit", fontSize = 11.sp, color = BrandBlue, maxLines = 1, softWrap = false)
                                                            }

                                                            OutlinedButton(
                                                                onClick = { recordToDelete = item },
                                                                shape = RoundedCornerShape(6.dp),
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRed),
                                                                border = androidx.compose.foundation.BorderStroke(1.dp, StatusRed.copy(alpha = 0.5f)),
                                                                modifier = Modifier.height(30.dp)
                                                            ) {
                                                                Icon(Icons.Default.Delete, contentDescription = null, tint = StatusRed, modifier = Modifier.size(12.dp))
                                                                Spacer(modifier = Modifier.width(3.dp))
                                                                Text("Hapus", fontSize = 11.sp, color = StatusRed, maxLines = 1, softWrap = false)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Mode Flat List (Daftar Baris Satuan)
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .imePadding(),
                contentPadding = PaddingValues(bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(filteredRecords) { _, item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            StoreNameBanner(
                                storeName = item.location,
                                compact = true,
                                trailingContent = {
                                    Text(
                                        text = item.tanggalTxt,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Slate600
                                    )
                                }
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Kategori: ${item.kategori} · PIC: ${item.pic}",
                                fontSize = 12.sp,
                                color = Slate700
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp)
                                ) {
                                    Text("Sistem: ${PiConstants.formatNumber(item.sistem)} | Fisik: ${PiConstants.formatNumber(item.fisik)}", fontSize = 11.5.sp, color = Slate500)
                                    val color = if (item.selisih > 0) StatusGreen else if (item.selisih < 0) StatusRed else Slate700
                                    Text(
                                        "Selisih: ${PiConstants.formatSigned(item.selisih)}",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = color
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = { recordToEdit = item },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = null,
                                            tint = BrandBlue,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Edit", fontSize = 12.sp, color = BrandBlue, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                    }

                                    OutlinedButton(
                                        onClick = { recordToDelete = item },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRed),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, StatusRed.copy(alpha = 0.5f)),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = null,
                                            tint = StatusRed,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Hapus", fontSize = 12.sp, color = StatusRed, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showStoreDialog) {
        FastSearchableListDialog(
            title = "Pilih Filter Toko",
            items = storeOptions,
            onSelect = {
                selectedStoreFilter = if (it == "Semua Toko") "" else it
                showStoreDialog = false
            },
            onDismiss = { showStoreDialog = false }
        )
    }

    // Delete Confirmation Dialog
    if (recordToDelete != null) {
        val target = recordToDelete!!
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = StatusRed)
                    Text("Hapus Riwayat Monitoring", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text("Yakin ingin menghapus rekaman ${target.location} (${target.kategori}) tanggal ${target.tanggalTxt}?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteRecord(target)
                        recordToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusRed)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }

    // Edit Monitoring Dialog
    if (recordToEdit != null) {
        EditMonitoringDialog(
            record = recordToEdit!!,
            stores = stores,
            onDismiss = { recordToEdit = null },
            onSave = { updated ->
                onUpdateRecord(updated)
                recordToEdit = null
            }
        )
    }

    if (showCategoryDialog) {
        FastSearchableListDialog(
            title = "Pilih Filter Kategori",
            items = categoryOptions,
            onSelect = {
                selectedCategoryFilter = if (it == "Semua Kategori") "" else it
                showCategoryDialog = false
            },
            onDismiss = { showCategoryDialog = false }
        )
    }
}

@Composable
fun EditMonitoringDialog(
    record: MonitoringRecord,
    stores: List<StoreItem>,
    onDismiss: () -> Unit,
    onSave: (MonitoringRecord) -> Unit
) {
    var tanggal by remember { mutableStateOf(record.tanggal) }
    var selectedStore by remember {
        mutableStateOf(stores.find { it.nama.equals(record.location, ignoreCase = true) })
    }
    var selectedKategori by remember { mutableStateOf(record.kategori) }
    var selectedPic by remember { mutableStateOf(record.pic) }
    var stokSistemStr by remember { mutableStateOf(record.sistem.toString()) }
    var stokFisikStr by remember { mutableStateOf(record.fisik.toString()) }
    var showCategoryDialog by remember { mutableStateOf(false) }

    val isBd = remember(selectedStore) {
        selectedStore?.let { PiConstants.isBdStore(it.id, it.nama) } ?: false
    }
    val kategoriOptions = remember(isBd) {
        if (isBd) PiConstants.KAT_BD else PiConstants.KAT_UMUM
    }

    val s = stokSistemStr.toLongOrNull() ?: 0L
    val f = stokFisikStr.toLongOrNull() ?: 0L
    val selisih = f - s

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = BrandBlue)
                Text("Edit Data Monitoring", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            val dialogScrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(dialogScrollState)
                    .imePadding()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = tanggal,
                    onValueChange = { tanggal = it },
                    label = { Text("Tanggal (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandBlue,
                        unfocusedBorderColor = Slate200
                    )
                )

                StoreDropdownField(
                    stores = stores,
                    selectedStore = selectedStore,
                    onStoreSelected = {
                        selectedStore = it
                    }
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedKategori,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori Barang *") },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                modifier = Modifier.clickable { showCategoryDialog = true }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showCategoryDialog = true },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandBlue,
                            unfocusedBorderColor = Slate200
                        )
                    )
                }

                GenericDropdownField(
                    label = "PIC PI *",
                    options = PiConstants.PIC_LIST,
                    selectedOption = selectedPic,
                    onOptionSelected = { selectedPic = it },
                    placeholder = "Pilih PIC PI"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NumericOutlinedTextField(
                        value = stokSistemStr,
                        onValueChange = { stokSistemStr = it },
                        separator = ',',
                        label = { Text("Stok Sistem") },
                        placeholder = { Text("0") },
                        supportingText = {
                            if (stokSistemStr.isNotBlank()) {
                                Text("= ${PiConstants.formatNumber(s)}", fontSize = 11.sp, color = BrandBlue)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandBlue,
                            unfocusedBorderColor = Slate200
                        )
                    )

                    NumericOutlinedTextField(
                        value = stokFisikStr,
                        onValueChange = { stokFisikStr = it },
                        separator = ',',
                        label = { Text("Stok Fisik") },
                        placeholder = { Text("0") },
                        supportingText = {
                            if (stokFisikStr.isNotBlank()) {
                                Text("= ${PiConstants.formatNumber(f)}", fontSize = 11.sp, color = BrandBlue)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandBlue,
                            unfocusedBorderColor = Slate200
                        )
                    )
                }

                SelisihBox(
                    label = "Selisih (Fisik - Sistem)",
                    value = selisih,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val updated = record.copy(
                        tanggal = tanggal,
                        tanggalTxt = PiConstants.isoToDmy(tanggal),
                        location = selectedStore?.nama ?: record.location,
                        idToko = selectedStore?.id ?: record.idToko,
                        kategori = selectedKategori,
                        pic = selectedPic,
                        sistem = s,
                        fisik = f,
                        selisih = selisih
                    )
                    onSave(updated)
                },
                enabled = selectedKategori.isNotBlank() && selectedPic.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Simpan Perubahan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )

    if (showCategoryDialog) {
        FastSearchableListDialog(
            title = "Pilih Kategori Barang",
            items = kategoriOptions,
            onSelect = {
                selectedKategori = it
                showCategoryDialog = false
            },
            onDismiss = { showCategoryDialog = false }
        )
    }
}
