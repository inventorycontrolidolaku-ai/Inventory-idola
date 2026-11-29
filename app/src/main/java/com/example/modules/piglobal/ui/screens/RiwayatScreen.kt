package com.example.modules.piglobal.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Store
import androidx.compose.runtime.mutableStateMapOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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
import com.example.modules.piglobal.util.NumericOutlinedTextField
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.theme.HubResponsivePair
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.StoreNameBanner
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaFormFieldOrder
import com.example.ui.theme.pdaScannerEnter
import kotlinx.coroutines.launch

data class IdentifikasiGroup(
    val toko: String,
    val tanggal: String,
    val pics: List<String>,
    val tims: List<String>,
    val records: List<IdentifikasiRecord>,
    val totalQtySelisih: Long,
    val totalRpSelisih: Long,
    val latestTimeMillis: Long = 0L,
    val maxRemoteRow: Int = 0,
    val maxId: Long = 0L
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RiwayatScreen(viewModel: PiGlobalViewModel) {
    val records by viewModel.allIdentifikasi.collectAsState()
    val storesList by viewModel.stores.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val context = LocalContext.current
    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current

    var searchQuery by remember { mutableStateOf("") }
    var filterToko by remember { mutableStateOf("") }
    var filterKriteria by remember { mutableStateOf("") }
    var viewMode by remember { mutableStateOf("GRUP") } // "GRUP" = Per Toko & Tanggal, "SEMUA" = Semua Baris
    val expandedMap = remember { mutableStateMapOf<String, Boolean>() }

    var recordToDelete by remember { mutableStateOf<IdentifikasiRecord?>(null) }
    var recordToEdit by remember { mutableStateOf<IdentifikasiRecord?>(null) }

    fun extractDate(r: IdentifikasiRecord): String {
        val raw = r.timestamp.trim()
        if (raw.isNotBlank()) {
            val datePart = raw.split(" ", "T").firstOrNull() ?: ""
            if (datePart.isNotBlank()) {
                if (datePart.contains("-")) {
                    val parts = datePart.split("-")
                    if (parts.size == 3) {
                        return if (parts[0].length == 4) "${parts[2]}-${parts[1]}-${parts[0]}" else datePart
                    }
                } else if (datePart.contains("/")) {
                    val parts = datePart.split("/")
                    if (parts.size == 3) {
                        return if (parts[0].length == 4) "${parts[2]}-${parts[1]}-${parts[0]}" else "${parts[0]}-${parts[1]}-${parts[2]}"
                    }
                }
                return datePart
            }
        }
        return try {
            SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date(r.createdAt))
        } catch (e: Exception) {
            "-"
        }
    }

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
        }.sortedWith(
            compareByDescending<IdentifikasiRecord> { PiConstants.parseDateTimeMillis(it.timestamp, it.createdAt) }
                .thenByDescending { it.remoteRow }
                .thenByDescending { it.id }
        )
    }

    val groupedRecords = remember(filteredRecords) {
        filteredRecords
            .groupBy { r -> Pair(r.toko, extractDate(r)) }
            .map { (key, groupItems) ->
                val toko = key.first
                val tanggal = key.second
                val pics = groupItems.map { it.pic.trim() }.filter { it.isNotBlank() }.distinct()
                val tims = groupItems.map { it.tim.trim() }.filter { it.isNotBlank() }.distinct()
                val totalQty = groupItems.sumOf { it.selisih }
                val totalRp = groupItems.sumOf { it.selisihRp }
                val latestTime = groupItems.maxOfOrNull {
                    PiConstants.parseDateTimeMillis(it.timestamp, it.createdAt)
                } ?: 0L
                val maxRow = groupItems.maxOfOrNull { it.remoteRow } ?: 0
                val maxId = groupItems.maxOfOrNull { it.id } ?: 0L

                IdentifikasiGroup(
                    toko = toko,
                    tanggal = tanggal,
                    pics = pics,
                    tims = tims,
                    records = groupItems,
                    totalQtySelisih = totalQty,
                    totalRpSelisih = totalRp,
                    latestTimeMillis = latestTime,
                    maxRemoteRow = maxRow,
                    maxId = maxId
                )
            }
            .sortedWith(
                compareByDescending<IdentifikasiGroup> { it.latestTimeMillis }
                    .thenByDescending { it.maxRemoteRow }
                    .thenByDescending { it.maxId }
            )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(spec.screenPadding)
    ) {
        // Filter Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateCardBg),
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                SectionHeader(title = "Filter & Pencarian Riwayat")

                Spacer(modifier = Modifier.height(8.dp))

                // Search Box
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari SKU, nama, keterangan, PIC…", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaScannerEnter { focusManager.clearFocus() },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandBlue,
                        unfocusedBorderColor = Slate200
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Toko & Kriteria Filter dropdowns
                HubResponsivePair(
                    horizontalSpacing = 10.dp,
                    verticalSpacing = 8.dp,
                    first = { m ->
                        // Toko filter
                        var showTokoDialog by remember { mutableStateOf(false) }
                        Box(modifier = m) {
                            OutlinedTextField(
                                value = if (filterToko.isBlank()) "Semua Toko" else filterToko,
                                onValueChange = {},
                                readOnly = true,
                                singleLine = true,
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
                    },
                    second = { m ->
                        // Kriteria filter
                        var kritExp by remember { mutableStateOf(false) }
                        Box(modifier = m) {
                            OutlinedTextField(
                                value = if (filterKriteria.isBlank()) "Semua Kriteria" else filterKriteria,
                                onValueChange = {},
                                readOnly = true,
                                singleLine = true,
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
                )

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
                        },
                        modifier = Modifier.minActionHeight(42.dp)
                    ) {
                        Icon(imageVector = Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset Filter", fontSize = 12.sp)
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
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.minActionHeight(42.dp)
                    ) {
                        Icon(imageVector = Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("CSV", fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // View Mode Switch: Per Toko & Tanggal vs Semua Baris
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (viewMode == "GRUP") "${groupedRecords.size} Toko-Tanggal (${filteredRecords.size} SKU)" else "${filteredRecords.size} Baris Rekaman",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Slate600,
                modifier = Modifier.align(Alignment.CenterVertically)
            )

            Row(
                modifier = Modifier
                    .background(Slate200, RoundedCornerShape(8.dp))
                    .padding(2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (viewMode == "GRUP") BrandBlue else Color.Transparent,
                    modifier = Modifier.clickable { viewMode = "GRUP" }
                ) {
                    Text(
                        "Per Toko & Tanggal",
                        fontSize = 11.sp,
                        maxLines = 1,
                        softWrap = false,
                        fontWeight = if (viewMode == "GRUP") FontWeight.Bold else FontWeight.Normal,
                        color = if (viewMode == "GRUP") Color.White else Slate700,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (viewMode == "SEMUA") BrandBlue else Color.Transparent,
                    modifier = Modifier.clickable { viewMode = "SEMUA" }
                ) {
                    Text(
                        "Semua Baris",
                        fontSize = 11.sp,
                        maxLines = 1,
                        softWrap = false,
                        fontWeight = if (viewMode == "SEMUA") FontWeight.Bold else FontWeight.Normal,
                        color = if (viewMode == "SEMUA") Color.White else Slate700,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }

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
        } else if (viewMode == "GRUP") {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(groupedRecords, key = { "${it.toko}_${it.tanggal}" }) { group ->
                    val groupKey = "${group.toko}_${group.tanggal}"
                    val isExpanded = expandedMap[groupKey] ?: true // default expanded

                    IdentifikasiGroupCard(
                        group = group,
                        isExpanded = isExpanded,
                        onToggleExpand = {
                            expandedMap[groupKey] = !isExpanded
                        },
                        onEdit = { recordToEdit = it },
                        onDelete = { recordToDelete = it },
                        onShare = {
                            val report = buildString {
                                appendLine("📋 *IDENTIFIKASI TEMUAN PI*")
                                appendLine("🏬 *Toko:* ${group.toko}")
                                appendLine("📅 *Tanggal:* ${group.tanggal}")
                                appendLine("👤 *Diisi oleh PIC:* ${group.pics.joinToString(", ").ifBlank { "-" }}")
                                if (group.tims.isNotEmpty()) {
                                    appendLine("👥 *TIM:* ${group.tims.joinToString(", ")}")
                                }
                                appendLine("📦 *Total Temuan:* ${group.records.size} SKU")
                                appendLine("📊 *Total Selisih Qty:* ${PiConstants.formatSigned(group.totalQtySelisih)} pcs")
                                appendLine("💰 *Total Selisih Rp:* ${PiConstants.formatRupiah(group.totalRpSelisih)}")
                                appendLine("----------------------------------")
                                group.records.forEachIndexed { i, itm ->
                                    val sel = if (itm.selisih > 0) "+${itm.selisih}" else "${itm.selisih}"
                                    appendLine("${i + 1}. ${itm.sku} - ${itm.nama}")
                                    appendLine("   Fisik: ${itm.qtyFisik} | Sis: ${itm.qtySistem} | Sel: $sel (${PiConstants.formatRupiah(itm.selisihRp)})")
                                    appendLine("   Kriteria: ${itm.kriteria} · PIC: ${itm.pic}")
                                    if (itm.keterangan.isNotBlank()) appendLine("   Ket: ${itm.keterangan}")
                                }
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Identifikasi PI - ${group.toko} (${group.tanggal})")
                                putExtra(Intent.EXTRA_TEXT, report)
                            }
                            context.startActivity(Intent.createChooser(intent, "Bagikan Hasil Identifikasi"))
                        }
                    )
                }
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
                            color = BrandBlueAccent.copy(alpha = 0.12f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BrandBlueAccent.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = "✓ Baris #${target.remoteRow} di Google Sheets akan otomatis ikut terhapus dan data langsung disinkronkan konsisten.",
                                fontSize = 11.5.sp,
                                color = BrandBlueAccent,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IdentifikasiGroupCard(
    group: IdentifikasiGroup,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onEdit: (IdentifikasiRecord) -> Unit,
    onDelete: (IdentifikasiRecord) -> Unit,
    onShare: () -> Unit
) {
    val spec = LocalHubViewportSpec.current
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateCardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(spec.cardPadding)) {
            // Header: Penanda Toko Berwarna Unik, Tanggal, & Actions
            StoreNameBanner(
                storeName = group.toko,
                modifier = Modifier.clickable { onToggleExpand() },
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onShare, modifier = Modifier.size(44.dp)) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Bagikan Laporan",
                                tint = StatusGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = onToggleExpand, modifier = Modifier.size(44.dp)) {
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = if (isExpanded) "Ciutkan" else "Bentangkan",
                                tint = Slate600,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = Slate500,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Tanggal: ${group.tanggal}",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Slate600
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // KETERANGAN PIC YANG MENGISI (PROMINENT BANNER)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = com.example.ui.theme.HubBlueSoft,
                border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.HubBlueContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = BrandBlue,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PIC Pengisi: ${group.pics.joinToString(", ").ifBlank { "-" }}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate900
                        )
                        if (group.tims.isNotEmpty()) {
                            Text(
                                text = "TIM PI: ${group.tims.joinToString(", ")}",
                                fontSize = 10.5.sp,
                                color = BrandBlueAccent,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = com.example.ui.theme.HubBlueContainer
                    ) {
                        Text(
                            text = "${group.records.size} SKU",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandBlueAccent,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Ringkasan Subtotal Qty & Rupiah Selisih
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Slate100,
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                modifier = Modifier.fillMaxWidth()
            ) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Total Selisih Qty: ${PiConstants.formatSigned(group.totalQtySelisih)} pcs",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (group.totalQtySelisih != 0L) StatusRed else Slate700
                    )
                    Text(
                        text = "Total Rp: ${PiConstants.formatRupiah(group.totalRpSelisih)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (group.totalRpSelisih < 0) StatusRed else if (group.totalRpSelisih > 0) StatusGreen else Slate700
                    )
                }
            }

            // Expanded Item List
            if (isExpanded) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Slate200)
                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    group.records.forEach { item ->
                        IdentifikasiDetailCard(
                            record = item,
                            onEdit = { onEdit(item) },
                            onDelete = { onDelete(item) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IdentifikasiDetailCard(
    record: IdentifikasiRecord,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val spec = LocalHubViewportSpec.current
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateCardBg),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(spec.cardPadding)) {
            StoreNameBanner(
                storeName = record.toko,
                compact = true,
                trailingContent = if (record.remoteRow > 0) {
                    {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = StatusGreen.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "Row #${record.remoteRow}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusGreen,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                } else null
            )

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = com.example.ui.theme.HubBlueSoft
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = BrandBlueAccent, modifier = Modifier.size(11.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "PIC: ${record.pic.ifBlank { "-" }}",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandBlueAccent,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                KriteriaBadge(kriteria = record.kriteria)
                if (record.timestamp.isNotBlank()) {
                    Text(
                        text = record.timestamp,
                        fontSize = 10.5.sp,
                        color = Slate500,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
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

            // Quantities, amounts, and action buttons (FlowRow so Edit/Hapus never clip on narrow screens)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.padding(end = 8.dp)) {
                    Text(
                        "Sistem: ${record.qtySistem} | Fisik: ${record.qtyFisik}",
                        fontSize = 11.5.sp,
                        color = Slate500
                    )
                    val selColor = if (record.selisih > 0) StatusGreen else if (record.selisih < 0) StatusRed else Slate700
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            "Selisih Qty: ${PiConstants.formatSigned(record.selisih)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = selColor,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            "(${PiConstants.formatRupiah(record.selisihRp)})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = selColor,
                            maxLines = 1,
                            softWrap = false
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
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.minActionHeight(42.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = BrandBlueAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", fontSize = 12.sp, color = BrandBlueAccent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }

                    OutlinedButton(
                        onClick = onDelete,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRed),
                        border = androidx.compose.foundation.BorderStroke(1.dp, StatusRed.copy(alpha = 0.5f)),
                        modifier = Modifier.minActionHeight(42.dp)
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

    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current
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
                Icon(Icons.Default.Edit, contentDescription = null, tint = BrandBlueAccent)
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
                    .heightIn(max = if (spec.isCompactPda) 360.dp else 480.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = timestamp,
                        onValueChange = { timestamp = it },
                        label = { Text("Timestamp") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .pdaFormFieldOrder(focusManager),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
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
                    HubResponsivePair(
                        horizontalSpacing = 8.dp,
                        verticalSpacing = 8.dp,
                        first = { m ->
                            Box(modifier = m) {
                                GenericDropdownField(
                                    label = "TIM PI *",
                                    options = PiConstants.TIM_LIST,
                                    selectedOption = selectedTim,
                                    onOptionSelected = { selectedTim = it },
                                    placeholder = "Pilih TIM"
                                )
                            }
                        },
                        second = { m ->
                            Box(modifier = m) {
                                GenericDropdownField(
                                    label = "PIC PI *",
                                    options = PiConstants.PIC_LIST,
                                    selectedOption = selectedPic,
                                    onOptionSelected = { selectedPic = it },
                                    placeholder = "Pilih PIC"
                                )
                            }
                        }
                    )
                }

                item {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        val handleEditSkuEnter: () -> Unit = {
                            val match = suggestions.firstOrNull { it.sku.equals(sku.trim(), ignoreCase = true) }
                                ?: suggestions.firstOrNull()
                            if (match != null) selectEditSuggestion(match)
                            focusManager.moveFocus(FocusDirection.Next)
                        }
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
                            label = { Text("SKU / Barcode *") },
                            placeholder = { Text("Scan barcode / ketik SKU…") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .pdaScannerEnter(onEnter = handleEditSkuEnter),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { handleEditSkuEnter() }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandBlue,
                                unfocusedBorderColor = Slate200
                            )
                        )

                        if (showSuggestions && activeSearchField == "sku" && suggestions.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SlateCardBg,
                                border = androidx.compose.foundation.BorderStroke(1.dp, BrandBlueAccent.copy(alpha = 0.45f)),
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
                                                Text(itm.sku, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BrandBlueAccent)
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
                                color = SlateCardBg,
                                border = androidx.compose.foundation.BorderStroke(1.dp, BrandBlueAccent.copy(alpha = 0.45f)),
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
                                                Text(itm.nama, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Slate900)
                                                Text("SKU: ${itm.sku}", fontSize = 11.sp, color = BrandBlueAccent)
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
                    HubResponsivePair(
                        horizontalSpacing = 8.dp,
                        verticalSpacing = 8.dp,
                        first = { m ->
                            NumericOutlinedTextField(
                                value = qtySistemStr,
                                onValueChange = { qtySistemStr = it },
                                separator = ',',
                                label = { Text("Qty Sistem *") },
                                placeholder = { Text("0") },
                                supportingText = {
                                    if (qtySistemStr.isNotBlank()) {
                                        Text("= ${PiConstants.formatNumber(sistemNum)}", fontSize = 11.sp, color = BrandBlueAccent)
                                    }
                                },
                                modifier = m,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BrandBlue,
                                    unfocusedBorderColor = Slate200
                                )
                            )
                        },
                        second = { m ->
                            NumericOutlinedTextField(
                                value = qtyFisikStr,
                                onValueChange = { qtyFisikStr = it },
                                separator = ',',
                                label = { Text("Qty Fisik *") },
                                placeholder = { Text("0") },
                                supportingText = {
                                    if (qtyFisikStr.isNotBlank()) {
                                        Text("= ${PiConstants.formatNumber(fisikNum)}", fontSize = 11.sp, color = BrandBlueAccent)
                                    }
                                },
                                modifier = m,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BrandBlue,
                                    unfocusedBorderColor = Slate200
                                )
                            )
                        }
                    )
                }

                item {
                    // Live Selisih Box
                    HubResponsivePair(
                        horizontalSpacing = 8.dp,
                        verticalSpacing = 8.dp,
                        first = { m ->
                            SelisihBox(
                                label = "Selisih Qty",
                                value = selisihQty,
                                modifier = m
                            )
                        },
                        second = { m ->
                            SelisihBox(
                                label = "Selisih Rp",
                                value = selisihRp,
                                isCurrency = true,
                                modifier = m
                            )
                        }
                    )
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
                                            Text(k, color = BrandBlueAccent, fontWeight = FontWeight.Bold)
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

