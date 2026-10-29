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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.piglobal.data.model.IdentifikasiRecord
import com.example.modules.piglobal.data.model.SkuMasterItem
import com.example.modules.piglobal.data.model.StoreItem
import com.example.modules.piglobal.ui.PiGlobalViewModel
import com.example.modules.piglobal.ui.components.FastSearchableListDialog
import com.example.modules.piglobal.ui.components.GenericDropdownField
import com.example.modules.piglobal.ui.components.KriteriaBadge
import com.example.modules.piglobal.ui.components.SectionHeader
import com.example.modules.piglobal.ui.components.SelisihBox
import com.example.modules.piglobal.ui.components.StoreDropdownField
import com.example.modules.piglobal.ui.theme.*
import com.example.modules.piglobal.util.PiConstants
import kotlinx.coroutines.launch

@Composable
fun RiwayatScreen(viewModel: PiGlobalViewModel) {
    val records by viewModel.allIdentifikasi.collectAsState()
    val storesList by viewModel.stores.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    var filterToko by remember { mutableStateOf("") }
    var filterKriteria by remember { mutableStateOf("") }

    var recordToDelete by remember { mutableStateOf<IdentifikasiRecord?>(null) }
    var recordToEdit by remember { mutableStateOf<IdentifikasiRecord?>(null) }

    val filteredRecords = remember(records, searchQuery, filterToko, filterKriteria) {
        records.filter { r ->
            val matchToko = filterToko.isBlank() || r.toko.equals(filterToko, ignoreCase = true)
            val matchKrit = filterKriteria.isBlank() || r.kriteria.equals(filterKriteria, ignoreCase = true)
            val matchSearch = searchQuery.isBlank() ||
                    r.sku.contains(searchQuery, ignoreCase = true) ||
                    r.nama.contains(searchQuery, ignoreCase = true) ||
                    r.toko.contains(searchQuery, ignoreCase = true) ||
                    r.pic.contains(searchQuery, ignoreCase = true) ||
                    r.tim.contains(searchQuery, ignoreCase = true) ||
                    r.keterangan.contains(searchQuery, ignoreCase = true) ||
                    r.kriteria.contains(searchQuery, ignoreCase = true)
            matchToko && matchKrit && matchSearch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Filter Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                SectionHeader(title = "Filter & Pencarian Riwayat")

                Spacer(modifier = Modifier.height(8.dp))

                // Search Box
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari SKU, nama, keterangan, PIC…", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandBlue,
                        unfocusedBorderColor = Slate200
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Toko & Kriteria Filter dropdowns
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Toko filter
                    var showTokoDialog by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = if (filterToko.isBlank()) "Semua Toko" else filterToko,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Toko") },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    modifier = Modifier.clickable { showTokoDialog = true }
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showTokoDialog = true },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandBlue,
                                unfocusedBorderColor = Slate200
                            )
                        )

                        if (showTokoDialog) {
                            val tokoItems = remember(storesList) {
                                listOf("Semua Toko") + storesList.map { it.nama }
                            }
                            FastSearchableListDialog(
                                title = "Pilih Filter Toko",
                                items = tokoItems,
                                onSelect = {
                                    filterToko = if (it == "Semua Toko") "" else it
                                    showTokoDialog = false
                                },
                                onDismiss = { showTokoDialog = false }
                            )
                        }
                    }

                    // Kriteria filter
                    var kritExp by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = if (filterKriteria.isBlank()) "Semua Kriteria" else filterKriteria,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Kriteria") },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    modifier = Modifier.clickable { kritExp = true }
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { kritExp = true },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandBlue,
                                unfocusedBorderColor = Slate200
                            )
                        )

                        DropdownMenu(
                            expanded = kritExp,
                            onDismissRequest = { kritExp = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Semua Kriteria", fontWeight = FontWeight.Bold) },
                                onClick = {
                                    filterKriteria = ""
                                    kritExp = false
                                }
                            )
                            PiConstants.DEFAULT_KRITERIA.forEach { k ->
                                DropdownMenuItem(
                                    text = { Text(k, fontSize = 12.sp) },
                                    onClick = {
                                        filterKriteria = k
                                        kritExp = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Actions: Reset filter, Sync, and Export CSV
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            searchQuery = ""
                            filterToko = ""
                            filterKriteria = ""
                        }
                    ) {
                        Icon(imageVector = Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset Filter", fontSize = 12.sp)
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.refreshIdentifikasiFromRemote() },
                            enabled = !isSyncing,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = BrandBlue)
                            } else {
                                Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Sinkron", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                val csv = viewModel.exportIdentifikasiCsv()
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/csv"
                                    putExtra(Intent.EXTRA_SUBJECT, "Identifikasi_PI_${PiConstants.todayIso()}.csv")
                                    putExtra(Intent.EXTRA_TEXT, csv)
                                }
                                context.startActivity(Intent.createChooser(intent, "Bagikan CSV Identifikasi"))
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("CSV", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "${filteredRecords.size} baris ditampilkan dari ${records.size} total rekaman",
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
                    text = "Tidak ada rekaman identifikasi yang sesuai filter.",
                    color = Slate400,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredRecords, key = { it.id }) { item ->
                    IdentifikasiDetailCard(
                        record = item,
                        onEdit = { recordToEdit = item },
                        onDelete = { recordToDelete = item }
                    )
                }
            }
        }
    }

    // Confirm Delete Dialog with Spreadsheet Sync Note
    if (recordToDelete != null) {
        val target = recordToDelete!!
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = StatusRed)
                    Text("Konfirmasi Hapus Data", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column {
                    Text("Apakah Anda yakin ingin menghapus data temuan ini?", color = Slate700)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "${target.sku} - ${target.nama}",
                        fontWeight = FontWeight.Bold,
                        color = Slate900,
                        fontSize = 13.5.sp
                    )
                    Text("Toko: ${target.toko} · PIC: ${target.pic}", fontSize = 12.sp, color = Slate500)
                    if (target.remoteRow > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = BrandBlue.copy(alpha = 0.08f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BrandBlue.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = "✓ Baris #${target.remoteRow} di Google Sheets akan otomatis ikut terhapus dan data langsung disinkronkan konsisten.",
                                fontSize = 11.5.sp,
                                color = BrandNavy,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteIdentifikasiRecord(target)
                        recordToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusRed)
                ) {
                    Text("Hapus Data")
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }

    // Edit Modal Dialog
    if (recordToEdit != null) {
        EditIdentifikasiDialog(
            record = recordToEdit!!,
            storesList = storesList,
            onDismiss = { recordToEdit = null },
            onSave = { updated ->
                viewModel.updateIdentifikasiRecord(updated)
                recordToEdit = null
            },
            onSearchSkus = { query -> viewModel.searchMasterSku(query) }
        )
    }
}

@Composable
fun IdentifikasiDetailCard(
    record: IdentifikasiRecord,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.toko,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = Slate900
                    )
                    Text(
                        text = "${record.timestamp} · TIM: ${record.tim} · PIC: ${record.pic}",
                        fontSize = 11.sp,
                        color = Slate500
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (record.remoteRow > 0) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = StatusGreen.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "Row #${record.remoteRow}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    KriteriaBadge(kriteria = record.kriteria)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = Slate200)
            Spacer(modifier = Modifier.height(8.dp))

            // Item info
            Text(
                text = "${record.sku} - ${record.nama}",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Slate900
            )

            if (record.keterangan.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Ket: ${record.keterangan}",
                    fontSize = 11.5.sp,
                    color = Slate700
                )
            }

            if (record.sumber.isNotBlank()) {
                Text(
                    text = "Sumber: ${record.sumber}",
                    fontSize = 10.5.sp,
                    color = Slate400
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quantities, amounts, and action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Sistem: ${record.qtySistem} | Fisik: ${record.qtyFisik}",
                        fontSize = 11.5.sp,
                        color = Slate500
                    )
                    val selColor = if (record.selisih > 0) StatusGreen else if (record.selisih < 0) StatusRed else Slate700
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Selisih Qty: ${PiConstants.formatSigned(record.selisih)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = selColor
                        )
                        Text(
                            "(${PiConstants.formatRupiah(record.selisihRp)})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = selColor
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onEdit,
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
                        onClick = onDelete,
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

@Composable
fun EditIdentifikasiDialog(
    record: IdentifikasiRecord,
    storesList: List<StoreItem>,
    onDismiss: () -> Unit,
    onSave: (IdentifikasiRecord) -> Unit,
    onSearchSkus: suspend (String) -> List<SkuMasterItem>
) {
    var timestamp by remember { mutableStateOf(record.timestamp) }
    var selectedTim by remember { mutableStateOf(record.tim) }
    var selectedPic by remember { mutableStateOf(record.pic) }
    var selectedToko by remember { mutableStateOf(record.toko) }
    var sku by remember { mutableStateOf(record.sku) }
    var nama by remember { mutableStateOf(record.nama) }
    var qtySistemStr by remember { mutableStateOf(record.qtySistem.toString()) }
    var qtyFisikStr by remember { mutableStateOf(record.qtyFisik.toString()) }
    var hargaSatuan by remember { mutableStateOf(record.hargaSatuan) }
    var kriteria by remember {
        mutableStateOf(if (PiConstants.DEFAULT_KRITERIA.contains(record.kriteria)) record.kriteria else "__OTHER__")
    }
    var customKriteria by remember {
        mutableStateOf(if (!PiConstants.DEFAULT_KRITERIA.contains(record.kriteria)) record.kriteria else "")
    }
    var keterangan by remember { mutableStateOf(record.keterangan) }
    var sumber by remember { mutableStateOf(record.sumber) }

    var suggestions by remember { mutableStateOf<List<SkuMasterItem>>(emptyList()) }
    var showSuggestions by remember { mutableStateOf(false) }
    var activeSearchField by remember { mutableStateOf("sku") }
    val scope = rememberCoroutineScope()

    val selectEditSuggestion: (SkuMasterItem) -> Unit = { itm ->
        sku = itm.sku
        nama = itm.nama
        hargaSatuan = itm.harga
        showSuggestions = false
    }

    val sistemNum = qtySistemStr.toLongOrNull() ?: 0L
    val fisikNum = qtyFisikStr.toLongOrNull() ?: 0L
    val selisihQty = fisikNum - sistemNum
    val selisihRp = selisihQty * hargaSatuan
    val effectiveKriteria = if (kriteria == "__OTHER__") customKriteria.trim() else kriteria

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = BrandBlue)
                Column {
                    Text("Edit Data Temuan", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (record.remoteRow > 0) {
                        Text("Tersinkron di Spreadsheet Baris #${record.remoteRow}", fontSize = 11.sp, color = Slate500)
                    }
                }
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(480.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = timestamp,
                        onValueChange = { timestamp = it },
                        label = { Text("Timestamp") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandBlue,
                            unfocusedBorderColor = Slate200
                        )
                    )
                }

                item {
                    val currentStore = remember(selectedToko, storesList) {
                        storesList.find { it.nama == selectedToko }
                    }
                    StoreDropdownField(
                        stores = storesList,
                        selectedStore = currentStore,
                        onStoreSelected = { store -> selectedToko = store.nama }
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            GenericDropdownField(
                                label = "TIM PI *",
                                options = PiConstants.TIM_LIST,
                                selectedOption = selectedTim,
                                onOptionSelected = { selectedTim = it },
                                placeholder = "Pilih TIM"
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            GenericDropdownField(
                                label = "PIC PI *",
                                options = PiConstants.PIC_LIST,
                                selectedOption = selectedPic,
                                onOptionSelected = { selectedPic = it },
                                placeholder = "Pilih PIC"
                            )
                        }
                    }
                }

                item {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = sku,
                            onValueChange = { input ->
                                sku = input
                                activeSearchField = "sku"
                                showSuggestions = true
                                scope.launch {
                                    if (input.trim().isNotEmpty()) {
                                        suggestions = onSearchSkus(input.trim())
                                    } else {
                                        suggestions = emptyList()
                                    }
                                }
                            },
                            label = { Text("SKU *") },
                            placeholder = { Text("Ketik SKU / nama barang…") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandBlue,
                                unfocusedBorderColor = Slate200
                            )
                        )

                        if (showSuggestions && activeSearchField == "sku" && suggestions.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White,
                                border = androidx.compose.foundation.BorderStroke(1.dp, BrandBlue.copy(alpha = 0.4f)),
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 58.dp)
                            ) {
                                Column {
                                    suggestions.take(6).forEach { itm ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { selectEditSuggestion(itm) }
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(itm.sku, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BrandBlue)
                                                Text(itm.nama, fontSize = 11.sp, color = Slate700)
                                            }
                                            if (itm.harga > 0) {
                                                Text(
                                                    PiConstants.formatRupiah(itm.harga),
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
                }

                item {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = nama,
                            onValueChange = { input ->
                                nama = input
                                activeSearchField = "nama"
                                showSuggestions = true
                                scope.launch {
                                    if (input.trim().isNotEmpty()) {
                                        suggestions = onSearchSkus(input.trim())
                                    } else {
                                        suggestions = emptyList()
                                    }
                                }
                            },
                            label = { Text("Nama Item") },
                            placeholder = { Text("Cari atau ketik nama barang master…") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandBlue,
                                unfocusedBorderColor = Slate200
                            )
                        )

                        if (showSuggestions && activeSearchField == "nama" && suggestions.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White,
                                border = androidx.compose.foundation.BorderStroke(1.dp, BrandBlue.copy(alpha = 0.4f)),
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 58.dp)
                            ) {
                                Column {
                                    suggestions.take(6).forEach { itm ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { selectEditSuggestion(itm) }
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(itm.nama, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BrandNavy)
                                                Text("SKU: ${itm.sku}", fontSize = 11.sp, color = BrandBlue)
                                            }
                                            if (itm.harga > 0) {
                                                Text(
                                                    PiConstants.formatRupiah(itm.harga),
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
                }

                item {
                    // Qty Sistem & Qty Fisik - clean digit typing without cursor jumps!
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = qtySistemStr,
                            onValueChange = { input ->
                                val clean = input.filter { it.isDigit() }
                                qtySistemStr = if (clean.startsWith("0") && clean.length > 1) clean.trimStart('0') else clean
                            },
                            label = { Text("Qty Sistem *") },
                            placeholder = { Text("0") },
                            supportingText = {
                                if (qtySistemStr.isNotBlank()) {
                                    Text("= ${PiConstants.formatNumber(sistemNum)}", fontSize = 11.sp, color = BrandBlue)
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
                            value = qtyFisikStr,
                            onValueChange = { input ->
                                val clean = input.filter { it.isDigit() }
                                qtyFisikStr = if (clean.startsWith("0") && clean.length > 1) clean.trimStart('0') else clean
                            },
                            label = { Text("Qty Fisik *") },
                            placeholder = { Text("0") },
                            supportingText = {
                                if (qtyFisikStr.isNotBlank()) {
                                    Text("= ${PiConstants.formatNumber(fisikNum)}", fontSize = 11.sp, color = BrandBlue)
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
                }

                item {
                    // Live Selisih Box
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SelisihBox(
                            label = "Selisih Qty",
                            value = selisihQty,
                            modifier = Modifier.weight(1f)
                        )
                        SelisihBox(
                            label = "Selisih Rp",
                            value = selisihRp,
                            isCurrency = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    // Kriteria Selector
                    var kritMenuExp by remember { mutableStateOf(false) }
                    val kriteriaOptions = remember { PiConstants.DEFAULT_KRITERIA + listOf("— Lainnya —") }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = if (kriteria == "__OTHER__") "— Lainnya —" else kriteria,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Kriteria Temuan *") },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    modifier = Modifier.clickable { kritMenuExp = true }
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { kritMenuExp = true },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandBlue,
                                unfocusedBorderColor = Slate200
                            )
                        )

                        DropdownMenu(
                            expanded = kritMenuExp,
                            onDismissRequest = { kritMenuExp = false }
                        ) {
                            kriteriaOptions.forEach { k ->
                                DropdownMenuItem(
                                    text = {
                                        if (k == "— Lainnya —") {
                                            Text(k, color = BrandBlue, fontWeight = FontWeight.Bold)
                                        } else {
                                            KriteriaBadge(kriteria = k)
                                        }
                                    },
                                    onClick = {
                                        if (k == "— Lainnya —") {
                                            kriteria = "__OTHER__"
                                        } else {
                                            kriteria = k
                                        }
                                        kritMenuExp = false
                                    }
                                )
                            }
                        }
                    }

                    if (kriteria == "__OTHER__") {
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = customKriteria,
                            onValueChange = { customKriteria = it },
                            label = { Text("Ketik Kriteria Baru *") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandBlue,
                                unfocusedBorderColor = Slate200
                            )
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = keterangan,
                        onValueChange = { keterangan = it },
                        label = { Text("Keterangan Tambahan") },
                        placeholder = { Text("Catatan temuan / investigasi…") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandBlue,
                            unfocusedBorderColor = Slate200
                        )
                    )
                }

                item {
                    OutlinedTextField(
                        value = sumber,
                        onValueChange = { sumber = it },
                        label = { Text("Sumber Informasi") },
                        placeholder = { Text("Kepala Toko, SPV, dll…") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandBlue,
                            unfocusedBorderColor = Slate200
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (sku.isBlank() || qtySistemStr.isBlank() || qtyFisikStr.isBlank() || effectiveKriteria.isBlank()) {
                        return@Button
                    }
                    val updated = record.copy(
                        timestamp = timestamp,
                        tim = selectedTim,
                        pic = selectedPic,
                        toko = selectedToko,
                        sku = sku.trim(),
                        nama = nama.trim(),
                        qtySistem = sistemNum,
                        qtyFisik = fisikNum,
                        selisih = selisihQty,
                        hargaSatuan = hargaSatuan,
                        selisihRp = selisihRp,
                        kriteria = effectiveKriteria,
                        keterangan = keterangan.trim(),
                        sumber = sumber.trim()
                    )
                    onSave(updated)
                },
                enabled = sku.isNotBlank() && qtySistemStr.isNotBlank() && qtyFisikStr.isNotBlank() && effectiveKriteria.isNotBlank() && selectedToko.isNotBlank(),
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
}

