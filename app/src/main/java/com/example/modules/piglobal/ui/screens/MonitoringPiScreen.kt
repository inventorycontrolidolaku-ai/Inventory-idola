package com.example.modules.piglobal.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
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
import com.example.modules.piglobal.util.ThousandsSeparatorVisualTransformation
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
                    containerColor = Color(0xFF1E3A8A)
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF1F5F9))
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
                    }
                )
                1 -> MonitoringHistoryContent(
                    records = allMonitoringList,
                    stores = storesList,
                    onRefresh = { viewModel.refreshMonitoringFromRemote() },
                    onUpdateRecord = { viewModel.updateMonitoringRecord(it) },
                    onDeleteRecord = { viewModel.deleteMonitoring(it) },
                    isSyncing = isSyncing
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
    onExportCsv: () -> Unit
) {
    var tanggal by remember { mutableStateOf(PiConstants.todayIso()) }
    var selectedStore by remember { mutableStateOf<StoreItem?>(null) }
    var selectedKategori by remember { mutableStateOf("") }
    var selectedPic by remember { mutableStateOf("") }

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
            .padding(16.dp),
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
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = onFetchStores,
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandNavy),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Tarik Toko", fontSize = 11.5.sp)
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
                        OutlinedTextField(
                            value = stokSistemStr,
                            onValueChange = { input ->
                                val clean = input.filter { it.isDigit() }
                                stokSistemStr = if (clean.startsWith("0") && clean.length > 1) clean.trimStart('0') else clean
                            },
                            label = { Text("Stok Sistem") },
                            placeholder = { Text("0") },
                            visualTransformation = ThousandsSeparatorVisualTransformation(','),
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
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandBlue,
                                unfocusedBorderColor = Slate200
                            )
                        )

                        OutlinedTextField(
                            value = stokFisikStr,
                            onValueChange = { input ->
                                val clean = input.filter { it.isDigit() }
                                stokFisikStr = if (clean.startsWith("0") && clean.length > 1) clean.trimStart('0') else clean
                            },
                            label = { Text("Stok Fisik") },
                            placeholder = { Text("0") },
                            visualTransformation = ThousandsSeparatorVisualTransformation(','),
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
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                                shape = RoundedCornerShape(9.dp)
                            ) {
                                Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Kosongkan", fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = onExportCsv,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(9.dp)
                            ) {
                                Icon(imageVector = Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("CSV", fontSize = 12.sp)
                            }

                            Button(
                                onClick = onSendPending,
                                enabled = !isSyncing,
                                colors = ButtonDefaults.buttonColors(containerColor = StatusGreen),
                                modifier = Modifier.weight(1.5f),
                                shape = RoundedCornerShape(9.dp)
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
                                    Text("Kirim (${pendingList.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                                Text("${i + 1}. ${itm.first}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("${itm.second} baris", fontSize = 12.sp, color = Slate500)
                                    val c = if (itm.third > 0) StatusGreen else if (itm.third < 0) StatusRed else Slate700
                                    Text(PiConstants.formatSigned(itm.third), fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = c)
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

@Composable
fun MonitoringHistoryContent(
    records: List<MonitoringRecord>,
    stores: List<StoreItem>,
    onRefresh: () -> Unit,
    onUpdateRecord: (MonitoringRecord) -> Unit,
    onDeleteRecord: (MonitoringRecord) -> Unit,
    isSyncing: Boolean
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStoreFilter by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("") }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showStoreDialog by remember { mutableStateOf(false) }
    var recordToEdit by remember { mutableStateOf<MonitoringRecord?>(null) }
    var recordToDelete by remember { mutableStateOf<MonitoringRecord?>(null) }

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
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari toko / kategori / PIC…", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandBlue,
                    unfocusedBorderColor = Slate200
                )
            )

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

            IconButton(
                onClick = onRefresh,
                enabled = !isSyncing,
                modifier = Modifier
                    .size(48.dp)
                    .background(BrandNavy, RoundedCornerShape(10.dp))
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.White)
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
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Menampilkan ${filteredRecords.size} baris dari ${records.size} total rekaman",
            fontSize = 11.5.sp,
            color = Slate500
        )

        Spacer(modifier = Modifier.height(8.dp))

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
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(filteredRecords) { index, item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.location,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = Slate900
                                )
                                Text(
                                    text = item.tanggalTxt,
                                    fontSize = 11.5.sp,
                                    color = Slate500
                                )
                            }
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
                                Column {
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
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = null,
                                            tint = BrandBlue,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Edit", fontSize = 12.sp, color = BrandBlue, fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = { recordToDelete = item },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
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
                                        Text("Hapus", fontSize = 12.sp, color = StatusRed, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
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
                    OutlinedTextField(
                        value = stokSistemStr,
                        onValueChange = { input ->
                            val clean = input.filter { it.isDigit() }
                            stokSistemStr = if (clean.startsWith("0") && clean.length > 1) clean.trimStart('0') else clean
                        },
                        label = { Text("Stok Sistem") },
                        placeholder = { Text("0") },
                        visualTransformation = ThousandsSeparatorVisualTransformation(','),
                        supportingText = {
                            if (stokSistemStr.isNotBlank()) {
                                Text("= ${PiConstants.formatNumber(s)}", fontSize = 11.sp, color = BrandBlue)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandBlue,
                            unfocusedBorderColor = Slate200
                        )
                    )

                    OutlinedTextField(
                        value = stokFisikStr,
                        onValueChange = { input ->
                            val clean = input.filter { it.isDigit() }
                            stokFisikStr = if (clean.startsWith("0") && clean.length > 1) clean.trimStart('0') else clean
                        },
                        label = { Text("Stok Fisik") },
                        placeholder = { Text("0") },
                        visualTransformation = ThousandsSeparatorVisualTransformation(','),
                        supportingText = {
                            if (stokFisikStr.isNotBlank()) {
                                Text("= ${PiConstants.formatNumber(f)}", fontSize = 11.sp, color = BrandBlue)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
