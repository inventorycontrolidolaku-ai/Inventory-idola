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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.ui.zIndex
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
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
import com.example.modules.piglobal.data.model.IdentifikasiRecord
import com.example.modules.piglobal.data.model.SkuMasterItem
import com.example.modules.piglobal.data.model.StoreItem
import com.example.modules.piglobal.ui.PiGlobalViewModel
import com.example.modules.piglobal.ui.SkuDraftRow
import com.example.modules.piglobal.ui.components.GenericDropdownField
import com.example.modules.piglobal.ui.components.KriteriaBadge
import com.example.modules.piglobal.ui.components.SectionHeader
import com.example.modules.piglobal.ui.components.SelisihBox
import com.example.modules.piglobal.ui.components.StoreDropdownField
import com.example.modules.piglobal.ui.theme.*
import com.example.modules.piglobal.util.PiConstants
import com.example.modules.piglobal.util.ThousandsSeparatorVisualTransformation

val SUMBER_PRESETS = listOf(
    "Kepala Toko",
    "Wakil Kepala Toko",
    "SPV Area",
    "Temuan Fisik",
    "Laporan Kasir",
    "Cek Rutin PI"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdentifikasiPiScreen(
    viewModel: PiGlobalViewModel,
    onOpenDrawer: () -> Unit,
    onNavigateHome: () -> Unit = {}
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    val allIdentifikasiList by viewModel.allIdentifikasi.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("identifikasi_pi_open_drawer")
                    ) {
                        Icon(Icons.Default.Menu, contentDescription = "Buka Menu", tint = Color.White)
                    }
                },
                title = {
                    Column {
                        Text(
                            "Identifikasi Hasil PI",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.5.sp,
                            color = Color.White
                        )
                        Text(
                            "Identifikasi, Riwayat & Rekap Temuan SKU",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.refreshIdentifikasiFromRemote() },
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
                    containerColor = Color(0xFF7C3AED)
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
                    text = { Text("Input Temuan SKU", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedSubTab == 1,
                    onClick = { selectedSubTab = 1 },
                    text = { Text("Riwayat (${allIdentifikasiList.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedSubTab == 2,
                    onClick = { selectedSubTab = 2 },
                    text = { Text("Rekap Temuan", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
            }

            when (selectedSubTab) {
                0 -> IdentifikasiInputContent(viewModel = viewModel)
                1 -> RiwayatScreen(viewModel = viewModel)
                2 -> RekapScreen(viewModel = viewModel)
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
fun IdentifikasiInputContent(viewModel: PiGlobalViewModel) {
    var timestamp by remember { mutableStateOf(PiConstants.nowTimestamp()) }
    var selectedTim by remember { mutableStateOf("") }
    var selectedPic by remember { mutableStateOf("") }
    var selectedToko by remember { mutableStateOf("") }
    var sumberInformasi by remember { mutableStateOf("") }

    val skuRows by viewModel.skuDraftRows.collectAsState()
    val storesList by viewModel.stores.collectAsState()
    val recentItems by viewModel.recentIdentifikasi.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()

    var showSumberMenu by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Form Header Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(title = "Form Identifikasi Temuan PI", subtitle = "Input Temuan SKU")

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = timestamp,
                        onValueChange = { timestamp = it },
                        label = { Text("Timestamp (Waktu)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandBlue,
                            unfocusedBorderColor = Slate200
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            GenericDropdownField(
                                label = "TIM PI *",
                                options = PiConstants.TIM_LIST,
                                selectedOption = selectedTim,
                                onOptionSelected = { selectedTim = it },
                                placeholder = "Pilih TIM…"
                            )
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            GenericDropdownField(
                                label = "PIC PI *",
                                options = PiConstants.PIC_LIST,
                                selectedOption = selectedPic,
                                onOptionSelected = { selectedPic = it },
                                placeholder = "Pilih PIC…"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Store Selector - strictly from spreadsheet
                    if (storesList.isEmpty()) {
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
                                    text = "Belum ada master toko dari spreadsheet.",
                                    fontSize = 12.sp,
                                    color = Color(0xFF92400E),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = { viewModel.fetchStoresFromSpreadsheet() },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandNavy),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Tarik Toko", fontSize = 11.5.sp)
                                }
                            }
                        }
                    } else {
                        val currentStore = remember(selectedToko, storesList) {
                            storesList.find { it.nama == selectedToko }
                        }
                        StoreDropdownField(
                            stores = storesList,
                            selectedStore = currentStore,
                            onStoreSelected = { store ->
                                selectedToko = store.nama
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Sumber Informasi with preset options & custom text
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = sumberInformasi,
                            onValueChange = { sumberInformasi = it },
                            label = { Text("Sumber Informasi") },
                            placeholder = { Text("Pilih atau ketik sumber informasi…") },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    modifier = Modifier.clickable { showSumberMenu = true }
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandBlue,
                                unfocusedBorderColor = Slate200
                            )
                        )

                        DropdownMenu(
                            expanded = showSumberMenu,
                            onDismissRequest = { showSumberMenu = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            SUMBER_PRESETS.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text(s, fontSize = 13.sp) },
                                    onClick = {
                                        sumberInformasi = s
                                        showSumberMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // Preset chips below field
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Kepala Toko", "Wakil Kepala Toko", "SPV Area").forEach { preset ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BrandBlue.copy(alpha = 0.08f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BrandBlue.copy(alpha = 0.25f)),
                                modifier = Modifier.clickable { sumberInformasi = preset }
                            ) {
                                Text(
                                    text = preset,
                                    fontSize = 10.5.sp,
                                    color = BrandBlue,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // SKU Item Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daftar Baris SKU (${skuRows.size})",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Slate700
                    )
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { viewModel.fetchMasterSkusFromSpreadsheet() },
                        enabled = !isSyncing,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tarik Master SKU", fontSize = 11.5.sp)
                    }

                    Button(
                        onClick = { viewModel.addSkuRow() },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tambah Baris", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Dynamic SKU items with live search
        itemsIndexed(skuRows, key = { _, row -> row.id }) { index, row ->
            SkuRowCard(
                index = index + 1,
                row = row,
                onQueryChange = { query ->
                    viewModel.searchSkuForRow(row.id, query)
                },
                onUpdate = { transform -> viewModel.updateSkuRow(row.id, transform) },
                onRemove = { viewModel.removeSkuRow(row.id) },
                canRemove = skuRows.size > 1
            )
        }

        // Action Buttons: Save & Reset
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.resetSkuRows()
                            timestamp = PiConstants.nowTimestamp()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset Form", fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            viewModel.saveIdentifikasiBatch(
                                timestamp = timestamp,
                                tim = selectedTim,
                                pic = selectedPic,
                                toko = selectedToko,
                                sumber = sumberInformasi
                            )
                        },
                        enabled = !isSyncing && selectedTim.isNotBlank() && selectedPic.isNotBlank() && selectedToko.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        modifier = Modifier.weight(1.5f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simpan Rekaman", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // 5 Data Terakhir Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(title = "5 Data Terakhir Disimpan")

                    if (recentItems.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Belum ada data identifikasi tersimpan.", color = Slate400, fontSize = 12.5.sp)
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            recentItems.forEach { item ->
                                RecentItemRow(item)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SkuRowCard(
    index: Int,
    row: SkuDraftRow,
    onQueryChange: (String) -> Unit,
    onUpdate: ((SkuDraftRow) -> SkuDraftRow) -> Unit,
    onRemove: () -> Unit,
    canRemove: Boolean
) {
    var showSuggestions by remember { mutableStateOf(false) }
    var activeSearchField by remember { mutableStateOf("sku") } // "sku" or "nama"

    val selectSuggestion: (SkuMasterItem) -> Unit = { item ->
        onUpdate {
            it.copy(
                sku = item.sku,
                nama = item.nama,
                hargaSatuan = item.harga,
                suggestions = emptyList()
            )
        }
        showSuggestions = false
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = BrandBlue.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "Baris #$index",
                        color = BrandBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                if (canRemove) {
                    IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Hapus", tint = StatusRed, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // SKU Search Field with live Master Data lookup
            Box(modifier = Modifier.fillMaxWidth().zIndex(if (showSuggestions && activeSearchField == "sku") 10f else 1f)) {
                OutlinedTextField(
                    value = row.sku,
                    onValueChange = { input ->
                        onUpdate { it.copy(sku = input) }
                        activeSearchField = "sku"
                        showSuggestions = true
                        onQueryChange(input)
                    },
                    label = { Text("SKU *") },
                    placeholder = { Text("Ketik kode SKU / nama barang…") },
                    trailingIcon = {
                        if (row.sku.isNotEmpty()) {
                            IconButton(onClick = {
                                onUpdate { it.copy(sku = "", suggestions = emptyList()) }
                                showSuggestions = false
                            }) {
                                Icon(Icons.Default.Clear, contentDescription = "Hapus", tint = Slate400, modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandBlue,
                        unfocusedBorderColor = Slate200
                    )
                )

                // Live suggestion dropdown when typing in SKU
                if (showSuggestions && activeSearchField == "sku" && row.suggestions.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BrandBlue.copy(alpha = 0.5f)),
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(10f)
                            .padding(top = 58.dp)
                    ) {
                        Column {
                            row.suggestions.take(8).forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectSuggestion(item) }
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.sku, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = BrandBlue)
                                        Text(item.nama, fontSize = 11.sp, color = Slate700)
                                    }
                                    if (item.harga > 0) {
                                        Text(
                                            PiConstants.formatRupiah(item.harga),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = StatusGreen
                                        )
                                    }
                                }
                                HorizontalDivider(color = Slate100)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Nama Item Search Field with live Master Data lookup
            Box(modifier = Modifier.fillMaxWidth().zIndex(if (showSuggestions && activeSearchField == "nama") 10f else 1f)) {
                OutlinedTextField(
                    value = row.nama,
                    onValueChange = { input ->
                        onUpdate { it.copy(nama = input) }
                        activeSearchField = "nama"
                        showSuggestions = true
                        onQueryChange(input)
                    },
                    label = { Text("Nama Item") },
                    placeholder = { Text("Cari atau ketik nama barang master…") },
                    trailingIcon = {
                        if (row.nama.isNotEmpty()) {
                            IconButton(onClick = {
                                onUpdate { it.copy(nama = "", suggestions = emptyList()) }
                                showSuggestions = false
                            }) {
                                Icon(Icons.Default.Clear, contentDescription = "Hapus", tint = Slate400, modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandBlue,
                        unfocusedBorderColor = Slate200
                    )
                )

                // Live suggestion dropdown when typing in Nama Item
                if (showSuggestions && activeSearchField == "nama" && row.suggestions.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BrandBlue.copy(alpha = 0.5f)),
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(10f)
                            .padding(top = 58.dp)
                    ) {
                        Column {
                            row.suggestions.take(8).forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectSuggestion(item) }
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.nama, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = BrandNavy)
                                        Text("SKU: ${item.sku}", fontSize = 11.sp, color = BrandBlue)
                                    }
                                    if (item.harga > 0) {
                                        Text(
                                            PiConstants.formatRupiah(item.harga),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = StatusGreen
                                        )
                                    }
                                }
                                HorizontalDivider(color = Slate100)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Qty Sistem & Qty Fisik - clean input without leading 0 bug
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = row.qtySistem,
                    onValueChange = { input ->
                        val clean = input.filter { it.isDigit() }
                        val res = if (clean.startsWith("0") && clean.length > 1) clean.trimStart('0') else clean
                        onUpdate { it.copy(qtySistem = res) }
                    },
                    label = { Text("Qty Sistem *") },
                    placeholder = { Text("0") },
                    visualTransformation = ThousandsSeparatorVisualTransformation(','),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandBlue,
                        unfocusedBorderColor = Slate200
                    )
                )

                OutlinedTextField(
                    value = row.qtyFisik,
                    onValueChange = { input ->
                        val clean = input.filter { it.isDigit() }
                        val res = if (clean.startsWith("0") && clean.length > 1) clean.trimStart('0') else clean
                        onUpdate { it.copy(qtyFisik = res) }
                    },
                    label = { Text("Qty Fisik *") },
                    placeholder = { Text("0") },
                    visualTransformation = ThousandsSeparatorVisualTransformation(','),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandBlue,
                        unfocusedBorderColor = Slate200
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Selisih Display row: Qty & Rp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SelisihBox(
                    label = "Selisih Qty",
                    value = row.selisihQty,
                    isCurrency = false,
                    modifier = Modifier.weight(1f)
                )

                SelisihBox(
                    label = "Selisih Rp",
                    value = row.selisihRp,
                    isCurrency = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Kriteria Selector
            var kritExpanded by remember { mutableStateOf(false) }
            val kriteriaList = remember { PiConstants.DEFAULT_KRITERIA + listOf("＋ Lainnya…") }

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = if (row.kriteria == "__OTHER__") "＋ Lainnya…" else row.kriteria,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Kriteria Temuan *") },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            modifier = Modifier.clickable { kritExpanded = true }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { kritExpanded = true },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandBlue,
                        unfocusedBorderColor = Slate200
                    )
                )

                DropdownMenu(
                    expanded = kritExpanded,
                    onDismissRequest = { kritExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    kriteriaList.forEach { k ->
                        DropdownMenuItem(
                            text = {
                                if (k == "＋ Lainnya…") {
                                    Text(k, color = BrandBlue, fontWeight = FontWeight.Bold)
                                } else {
                                    KriteriaBadge(kriteria = k)
                                }
                            },
                            onClick = {
                                if (k == "＋ Lainnya…") {
                                    onUpdate { it.copy(kriteria = "__OTHER__") }
                                } else {
                                    onUpdate { it.copy(kriteria = k) }
                                }
                                kritExpanded = false
                            }
                        )
                    }
                }
            }

            // Custom Kriteria input if "__OTHER__"
            if (row.kriteria == "__OTHER__") {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = row.customKriteria,
                    onValueChange = { input -> onUpdate { it.copy(customKriteria = input) } },
                    label = { Text("Ketik Kriteria Baru *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandBlue,
                        unfocusedBorderColor = Slate200
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Keterangan
            OutlinedTextField(
                value = row.keterangan,
                onValueChange = { input -> onUpdate { it.copy(keterangan = input) } },
                label = { Text("Keterangan Tambahan") },
                placeholder = { Text("Catatan temuan / investigasi…") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = false,
                maxLines = 2,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandBlue,
                    unfocusedBorderColor = Slate200
                )
            )
        }
    }
}

@Composable
fun RecentItemRow(item: IdentifikasiRecord) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFFF8FAFC),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${item.toko} · ${item.sku}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = Slate900
                )
                KriteriaBadge(kriteria = item.kriteria)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.nama,
                fontSize = 11.5.sp,
                color = Slate700
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Sistem: ${item.qtySistem} | Fisik: ${item.qtyFisik}",
                    fontSize = 11.sp,
                    color = Slate500
                )
                val color = if (item.selisih > 0) StatusGreen else if (item.selisih < 0) StatusRed else Slate700
                Text(
                    "Sel: ${PiConstants.formatSigned(item.selisih)} (${PiConstants.formatRupiah(item.selisihRp)})",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }
        }
    }
}
