package com.example.modules.baretur.ui.screens

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.modules.piglobal.util.NumericOutlinedTextField
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.modules.baretur.data.model.BaPayload
import com.example.modules.baretur.data.model.BarangReturItem
import com.example.modules.baretur.data.model.MasterItem
import com.example.modules.baretur.ui.BaViewModel
import com.example.modules.baretur.ui.components.BarcodeScannerDialog
import com.example.modules.baretur.ui.components.EmailDialog
import com.example.modules.baretur.ui.components.GreenPrimaryRetur
import com.example.modules.baretur.ui.components.ImportExcelDialog
import com.example.modules.baretur.ui.components.RedDangerRetur
import com.example.modules.baretur.ui.components.SignatureDialog
import com.example.modules.baretur.util.ExcelHelper
import com.example.modules.baretur.util.FormatUtil
import com.example.modules.baretur.util.PdfExporter
import com.example.ui.components.PickerStoreItem
import com.example.ui.components.SharedStorePickerDialog
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubBlueSoft
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubResponsivePair
import com.example.ui.theme.HubResponsiveThree
import com.example.ui.theme.HubStatusWarning
import com.example.ui.theme.HubStatusWarningBg
import com.example.ui.theme.HubSubtleBg
import com.example.ui.theme.HubSurfaceColor
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaFormFieldOrder
import com.example.ui.theme.pdaScannerEnter
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormBaScreen(
    viewModel: BaViewModel
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val spec = LocalHubViewportSpec.current
    val formState by viewModel.formState.collectAsState()
    val masterBarang by viewModel.masterBarang.collectAsState()
    val masterToko by viewModel.masterToko.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val scanQueue by viewModel.scanQueue.collectAsState()

    var showScannerDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showEmailDialog by remember { mutableStateOf(false) }
    var signatureTarget by remember { mutableStateOf<String?>(null) }
    var tokoExpanded by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    fun showDatePicker(initialIso: String, onDateSelected: (String) -> Unit) {
        val cal = Calendar.getInstance()
        val parts = initialIso.split("-")
        if (parts.size == 3) {
            cal.set(Calendar.YEAR, parts[0].toIntOrNull() ?: cal.get(Calendar.YEAR))
            cal.set(Calendar.MONTH, (parts[1].toIntOrNull() ?: 1) - 1)
            cal.set(Calendar.DAY_OF_MONTH, parts[2].toIntOrNull() ?: cal.get(Calendar.DAY_OF_MONTH))
        }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val formatted = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
                onDateSelected(formatted)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(spec.screenPadding)
            .testTag("form_ba_screen")
    ) {
        // --- 1. Company Letterhead Header ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_idola_baru),
                        contentDescription = "Logo Idolmart",
                        modifier = Modifier
                            .width(if (spec.isNarrowWidth) 68.dp else 86.dp)
                            .height(if (spec.isNarrowWidth) 46.dp else 56.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White),
                        contentScale = ContentScale.Fit
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "PT. IDOLA CAHAYA SEMESTA",
                            fontWeight = FontWeight.Bold,
                            fontSize = if (spec.isNarrowWidth) 13.5.sp else 15.sp,
                            color = HubAccent
                        )
                        Text(
                            "Office: Jl. Raya Jati Bening No. 60A, Pondok Gede, Bekasi 17412",
                            fontSize = 10.5.sp,
                            color = HubInkMuted
                        )
                        Text(
                            "Tlp: (021) 296 808 38 | Fax: 021 - 84 900 387",
                            fontSize = 10.5.sp,
                            color = HubInkMuted
                        )
                    }
                }
                Divider(modifier = Modifier.padding(vertical = 10.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "BERITA ACARA TEMUAN BARANG RETUR / TIDAK LAYAK JUAL",
                        fontWeight = FontWeight.Bold,
                        fontSize = if (spec.isNarrowWidth) 11.5.sp else 12.5.sp,
                        color = HubAccent
                    )
                }
            }
        }

        Spacer(Modifier.height(spec.sectionSpacing))

        // --- 2. Metadata Section ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                Text("Informasi Pemeriksaan", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))

                OutlinedTextField(
                    value = formState.nomor,
                    onValueChange = { viewModel.updateNomor(it) },
                    label = { Text("Nomor Berita Acara") },
                    placeholder = { Text("Kosongkan untuk nomor otomatis spreadsheet") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager),
                    supportingText = { Text("Otomatis digenerate oleh sistem jika kosong", fontSize = 10.sp) }
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = FormatUtil.formatIndonesianDate(formState.tanggal),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal Pemeriksaan") },
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker(formState.tanggal) { viewModel.updateTanggal(it) } }) {
                            Icon(Icons.Default.CalendarToday, contentDescription = "Pilih Tanggal")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                val pickerStores = remember(masterToko) {
                    masterToko.map {
                        PickerStoreItem(
                            namaToko = it.nama,
                            kodeToko = it.kode.takeIf { code -> code.isNotBlank() && code != "TOKO" }
                        )
                    }
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = formState.toko,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Nama Toko (${masterToko.size} tersedia)") },
                        placeholder = { Text("Ketuk untuk memilih toko...") },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (formState.kodeToko.isNotBlank() && formState.kodeToko != "TOKO") {
                                    Surface(
                                        color = HubBlueSoft,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.padding(end = 4.dp)
                                    ) {
                                        Text(
                                            formState.kodeToko,
                                            color = HubAccent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Pilih dari semua toko"
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { tokoExpanded = true }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { tokoExpanded = true }) {
                        Text(
                            text = "Pilih dari Daftar (${masterToko.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (tokoExpanded) {
                    SharedStorePickerDialog(
                        title = "Pilih Toko Pelaksanaan Retur",
                        stores = pickerStores,
                        currentStore = formState.toko,
                        isLoading = isLoading,
                        onRefresh = { viewModel.refreshAllFromServer() },
                        onSelect = { selected ->
                            viewModel.updateToko(selected.namaToko)
                            tokoExpanded = false
                        },
                        onDismiss = { tokoExpanded = false },
                        dialogTestTag = "dialog_ba_retur_store_picker"
                    )
                }

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = formState.pic,
                    onValueChange = { viewModel.updatePic(it) },
                    label = { Text("Nama PIC / Kepala Toko") },
                    placeholder = { Text("Nama lengkap kepala toko / PIC") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager)
                )
            }
        }

        Spacer(Modifier.height(spec.sectionSpacing))

        // --- 3. Section A: Data Temuan Barang ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("A. DATA TEMUAN BARANG", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                    Text("${formState.barang.size} baris item tercatat", fontSize = 11.sp, color = HubInkMuted)
                    Spacer(Modifier.height(8.dp))
                    HubResponsiveThree(
                        spacing = 6.dp,
                        first = { mod ->
                            OutlinedButton(
                                onClick = { ExcelHelper.shareTemplateFile(context, asXlsx = true) },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                modifier = mod
                                    .minActionHeight(42.dp)
                                    .testTag("btn_download_template_excel_toolbar")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(14.dp), tint = HubAccent)
                                Spacer(Modifier.width(4.dp))
                                Text("Template", fontSize = 11.sp, color = HubAccent, fontWeight = FontWeight.SemiBold)
                            }
                        },
                        second = { mod ->
                            FilledTonalButton(
                                onClick = { showImportDialog = true },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = HubBlueSoft,
                                    contentColor = HubAccent
                                ),
                                modifier = mod
                                    .minActionHeight(42.dp)
                                    .testTag("btn_import_excel_toolbar")
                            ) {
                                Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Impor Excel", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        },
                        third = { mod ->
                            FilledTonalButton(
                                onClick = { showScannerDialog = true },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = HubStatusWarningBg,
                                    contentColor = HubStatusWarning
                                ),
                                modifier = mod
                                    .minActionHeight(42.dp)
                                    .testTag("btn_scan_pda_toolbar")
                            ) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(14.dp), tint = HubStatusWarning)
                                Spacer(Modifier.width(4.dp))
                                Text("Scan PDA", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }

                Spacer(Modifier.height(10.dp))

                formState.barang.forEachIndexed { index, item ->
                    ItemRowCard(
                        index = index,
                        item = item,
                        masterBarang = masterBarang,
                        onSkuChanged = { sku -> viewModel.onSkuChanged(index, sku) },
                        onNamaChanged = { nama -> viewModel.updateRow(index, item.copy(nama = nama)) },
                        onQtyChanged = { qty -> viewModel.updateRow(index, item.copy(qty = qty)) },
                        onHargaChanged = { harga -> viewModel.updateRow(index, item.copy(harga = harga)) },
                        onAlasanChanged = { alasan -> viewModel.updateRow(index, item.copy(alasan = alasan)) },
                        onDelete = { viewModel.removeRow(index) }
                    )
                    Spacer(Modifier.height(10.dp))
                }

                HubResponsiveThree(
                    spacing = 6.dp,
                    first = { mod ->
                        OutlinedButton(
                            onClick = { viewModel.addRow() },
                            modifier = mod.minActionHeight(42.dp),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah Baris", fontSize = 11.5.sp)
                        }
                    },
                    second = { mod ->
                        FilledTonalButton(
                            onClick = { showScannerDialog = true },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = HubStatusWarningBg,
                                contentColor = HubStatusWarning
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                            modifier = mod
                                .minActionHeight(42.dp)
                                .testTag("btn_scan_pda_bottom")
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(15.dp), tint = HubStatusWarning)
                            Spacer(Modifier.width(4.dp))
                            Text("Scan PDA", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    third = { mod ->
                        Button(
                            onClick = { showImportDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimaryRetur),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                            modifier = mod
                                .minActionHeight(42.dp)
                                .testTag("btn_import_excel_bottom")
                        ) {
                            Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Impor Excel", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                )

                Spacer(Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = HubSubtleBg),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Qty Barang:", fontSize = 11.5.sp, color = HubInkMuted)
                            Text("${FormatUtil.formatNumber(formState.totalQty.toLong())} pcs", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = HubAccent)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total Nilai Retur:", fontSize = 11.5.sp, color = HubInkMuted)
                            Text(FormatUtil.formatRupiah(formState.totalNilai), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = HubAccent)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // --- 4. Section B & C ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("B. HASIL PEMERIKSAAN", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Berdasarkan hasil pemeriksaan di area toko, barang teridentifikasi sebagai barang retur / tidak layak jual yang wajib diproses retur ke DC (Distribution Center). Barang tersebut tidak diperkenankan dipajang atau dicampur kembali dengan barang layak jual.",
                    fontSize = 11.5.sp,
                    color = HubInkMuted,
                    lineHeight = 16.sp
                )

                Divider(modifier = Modifier.padding(vertical = 10.dp))

                Text("C. TINDAK LANJUT DAN TANGGUNG JAWAB TOKO", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))
                listOf(
                    "1. Memisahkan dan mengamankan barang retur dari barang layak jual.",
                    "2. Melakukan verifikasi ulang SKU, kuantitas, dan kondisi fisik barang.",
                    "3. Melakukan proses administrasi retur sesuai prosedur yang berlaku.",
                    "4. Mengirimkan seluruh barang retur ke DC sesuai jadwal pengiriman.",
                    "5. Memastikan tidak ada barang retur yang tertinggal atau tercampur.",
                    "6. Melakukan monitoring hingga proses retur selesai dan terverifikasi."
                ).forEach { point ->
                    Text(point, fontSize = 11.5.sp, color = HubInkMuted, modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // --- 5. Section D: Rencana Tindak Lanjut ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("D. RENCANA TINDAK LANJUT", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = FormatUtil.formatIndonesianDate(formState.batas),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Batas Waktu Retur ke DC") },
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker(formState.batas.ifBlank { FormatUtil.todayIso() }) { viewModel.updateBatas(it) } }) {
                            Icon(Icons.Default.CalendarToday, contentDescription = "Pilih Tanggal")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = formState.picRetur,
                    onValueChange = { viewModel.updatePicRetur(it) },
                    label = { Text("PIC / Penanggung Jawab Retur") },
                    placeholder = { Text("Nama penanggung jawab") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager)
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = FormatUtil.formatIndonesianDate(formState.realisasi),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal Realisasi Retur") },
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker(formState.realisasi.ifBlank { FormatUtil.todayIso() }) { viewModel.updateRealisasi(it) } }) {
                            Icon(Icons.Default.CalendarToday, contentDescription = "Pilih Tanggal")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = formState.bukti,
                    onValueChange = { viewModel.updateBukti(it) },
                    label = { Text("Nomor Dokumen / Bukti Retur") },
                    placeholder = { Text("contoh: SJ-DC/2026/01") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager)
                )

                Spacer(Modifier.height(10.dp))

                Text("Status Penyelesaian:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))

                val statusOptions = listOf(
                    "Belum Diproses",
                    "Dalam Proses Retur",
                    "Telah Dikirim ke DC",
                    "Telah Diterima DC",
                    "Selesai dan Diverifikasi"
                )

                Column {
                    statusOptions.forEach { opt ->
                        FilterChip(
                            selected = formState.status == opt,
                            onClick = { viewModel.updateStatus(opt) },
                            label = { Text(opt, fontSize = 11.5.sp) },
                            leadingIcon = if (formState.status == opt) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HubBlueSoft,
                                selectedLabelColor = HubAccent
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = formState.catatan,
                    onValueChange = { viewModel.updateCatatan(it) },
                    label = { Text("Catatan / Keterangan Tambahan") },
                    placeholder = { Text("Tuliskan catatan tindak lanjut...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager, moveNextOnEnter = false),
                    minLines = 2
                )
            }
        }

        Spacer(Modifier.height(spec.sectionSpacing))

        // --- 6. Section E & Tanda Tangan ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                Text("E. PERNYATAAN DAN TANDA TANGAN", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Dengan ditandatanganinya Berita Acara ini, pihak toko bertanggung jawab menindaklanjuti temuan barang retur sesuai prosedur yang berlaku.",
                    fontSize = 11.sp,
                    color = HubInkMuted
                )
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${formState.dibuatDi}, ${FormatUtil.formatIndonesianDate(formState.tanggalBuat)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                Spacer(Modifier.height(10.dp))

                HubResponsiveThree(
                    spacing = 8.dp,
                    first = { mod ->
                        SignatureCard(
                            role = "TIM INVENTORY CONTROL",
                            name = formState.signerIc.ifBlank { "Tim IC" },
                            modifier = mod,
                            onClick = { signatureTarget = "ic" }
                        )
                    },
                    second = { mod ->
                        SignatureCard(
                            role = "KEPALA TOKO / PIC",
                            name = formState.signerPic.ifBlank { formState.pic.ifBlank { "Kepala Toko" } },
                            modifier = mod,
                            onClick = { signatureTarget = "pic" }
                        )
                    },
                    third = { mod ->
                        SignatureCard(
                            role = "SAKSI",
                            name = formState.signerSaksi.ifBlank { "Saksi" },
                            modifier = mod,
                            onClick = { signatureTarget = "saksi" }
                        )
                    }
                )
            }
        }

        Spacer(Modifier.height(spec.sectionSpacing))

        // --- 7. Bottom Action Buttons ---
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    viewModel.submitBa(kirimEmail = false) { assignedNomor ->
                        val payload = BaPayload(
                            nomor = assignedNomor,
                            tanggal = formState.tanggal,
                            toko = formState.toko,
                            kodeToko = formState.kodeToko,
                            pic = formState.pic,
                            barang = formState.barang.filter { it.sku.isNotBlank() || it.nama.isNotBlank() },
                            batas = formState.batas,
                            picRetur = formState.picRetur,
                            realisasi = formState.realisasi,
                            bukti = formState.bukti,
                            status = formState.status,
                            catatan = formState.catatan,
                            dibuatDi = formState.dibuatDi,
                            tanggalBuat = formState.tanggalBuat
                        )
                        val file = PdfExporter.generatePdf(
                            context,
                            payload,
                            signerIc = formState.signerIc,
                            signerPic = formState.signerPic.ifBlank { formState.pic },
                            signerSaksi = formState.signerSaksi
                        )
                        PdfExporter.sharePdf(context, file)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .minActionHeight(48.dp)
                    .testTag("btn_simpan_ba_retur"),
                enabled = !isSubmitting
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Menyimpan & Membuat PDF...", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                } else {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Simpan ke Spreadsheet & Cetak PDF", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                }
            }

            HubResponsivePair(
                horizontalSpacing = 8.dp,
                verticalSpacing = 8.dp,
                first = { mod ->
                    Button(
                        onClick = { showEmailDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = mod.minActionHeight(44.dp)
                    ) {
                        Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Kirim Email", fontSize = 12.sp)
                    }
                },
                second = { mod ->
                    OutlinedButton(
                        onClick = { viewModel.resetForm() },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF6C757D)),
                        modifier = mod.minActionHeight(44.dp)
                    ) {
                        Text("Reset Form", fontSize = 12.sp)
                    }
                }
            )
            Spacer(Modifier.height(20.dp))
        }
    }

    if (showScannerDialog) {
        BarcodeScannerDialog(
            queue = scanQueue,
            onAddToQueue = { sku, alasan, qty -> viewModel.addToScanQueue(sku, alasan, qty) },
            onRemoveFromQueue = { viewModel.removeScanQueueItem(it) },
            onClearQueue = { viewModel.clearScanQueue() },
            onCommitQueue = {
                viewModel.commitScanQueue()
                showScannerDialog = false
            },
            onDismiss = { showScannerDialog = false }
        )
    }

    if (showImportDialog) {
        ImportExcelDialog(
            onImportRows = { rows -> viewModel.importExcelRows(rows) },
            onDismiss = { showImportDialog = false }
        )
    }

    if (showEmailDialog) {
        EmailDialog(
            initialEmail = viewModel.getLastEmail(),
            onSendEmail = { email ->
                viewModel.submitBa(kirimEmail = true, emailTujuan = email)
            },
            onDismiss = { showEmailDialog = false }
        )
    }

    signatureTarget?.let { target ->
        val title = when (target) {
            "ic" -> "Tanda Tangan Tim Inventory Control"
            "pic" -> "Tanda Tangan Kepala Toko / PIC"
            else -> "Tanda Tangan Saksi"
        }
        val initial = when (target) {
            "ic" -> formState.signerIc
            "pic" -> formState.signerPic.ifBlank { formState.pic }
            else -> formState.signerSaksi
        }
        SignatureDialog(
            title = title,
            initialName = initial,
            onSave = { name ->
                when (target) {
                    "ic" -> viewModel.updateSigner(ic = name)
                    "pic" -> viewModel.updateSigner(pic = name)
                    else -> viewModel.updateSigner(saksi = name)
                }
                signatureTarget = null
            },
            onDismiss = { signatureTarget = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemRowCard(
    index: Int,
    item: BarangReturItem,
    masterBarang: List<MasterItem>,
    onSkuChanged: (String) -> Unit,
    onNamaChanged: (String) -> Unit,
    onQtyChanged: (Int) -> Unit,
    onHargaChanged: (Long) -> Unit,
    onAlasanChanged: (String) -> Unit,
    onDelete: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val spec = LocalHubViewportSpec.current
    var alasanExpanded by remember { mutableStateOf(false) }
    var skuExpanded by remember { mutableStateOf(false) }
    val alasanOptions = listOf("Rusak/Mati", "Pecah/Patah", "Kotor", "Kemasan Rusak", "Lainnya")

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = HubSubtleBg),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(spec.cardPadding)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("#${index + 1}", fontWeight = FontWeight.Bold, color = HubAccent, fontSize = 12.sp)
                IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = RedDangerRetur, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(Modifier.height(4.dp))

            ExposedDropdownMenuBox(
                expanded = skuExpanded,
                onExpandedChange = { skuExpanded = !skuExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = item.sku,
                    onValueChange = {
                        onSkuChanged(it.uppercase())
                        skuExpanded = it.isNotBlank()
                    },
                    label = { Text("SKU / Barcode") },
                    placeholder = { Text("Ketik SKU...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            val match = masterBarang.firstOrNull {
                                it.sku.equals(item.sku, ignoreCase = true) ||
                                        it.barcode.equals(item.sku, ignoreCase = true)
                            }
                            if (match != null) onSkuChanged(match.sku)
                            skuExpanded = false
                            focusManager.moveFocus(FocusDirection.Next)
                        }
                    ),
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                        .pdaScannerEnter {
                            val match = masterBarang.firstOrNull {
                                it.sku.equals(item.sku, ignoreCase = true) ||
                                        it.barcode.equals(item.sku, ignoreCase = true)
                            }
                            if (match != null) onSkuChanged(match.sku)
                            skuExpanded = false
                            focusManager.moveFocus(FocusDirection.Next)
                        }
                        .pdaFormFieldOrder(focusManager)
                )

                val suggestions = masterBarang.filter {
                    it.sku.contains(item.sku, ignoreCase = true) || it.nama.contains(item.sku, ignoreCase = true)
                }.take(5)

                if (suggestions.isNotEmpty() && item.sku.isNotBlank()) {
                    ExposedDropdownMenu(
                        expanded = skuExpanded,
                        onDismissRequest = { skuExpanded = false }
                    ) {
                        suggestions.forEach { suggestion ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(suggestion.sku, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text("${suggestion.nama}   ${FormatUtil.formatRupiah(suggestion.harga)}", fontSize = 10.sp, color = Color.Gray)
                                    }
                                },
                                onClick = {
                                    onSkuChanged(suggestion.sku)
                                    skuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            OutlinedTextField(
                value = item.nama,
                onValueChange = onNamaChanged,
                label = { Text("Nama Item") },
                placeholder = { Text("Otomatis terisi dari master barang") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier
                    .fillMaxWidth()
                    .pdaFormFieldOrder(focusManager)
            )

            Spacer(Modifier.height(6.dp))

            HubResponsivePair(
                horizontalSpacing = 8.dp,
                verticalSpacing = 6.dp,
                firstWeight = 1f,
                secondWeight = 1.5f,
                first = { mod ->
                    NumericOutlinedTextField(
                        value = if (item.qty == 0) "" else item.qty.toString(),
                        onValueChange = { onQtyChanged(it.toIntOrNull() ?: 0) },
                        separator = null,
                        maxDigits = 9,
                        label = { Text("Qty") },
                        modifier = mod
                    )
                },
                second = { mod ->
                    NumericOutlinedTextField(
                        value = if (item.harga == 0L) "" else item.harga.toString(),
                        onValueChange = { onHargaChanged(it.toLongOrNull() ?: 0L) },
                        separator = '.',
                        label = { Text("Harga (Rp)") },
                        modifier = mod
                    )
                }
            )

            Spacer(Modifier.height(6.dp))

            ExposedDropdownMenuBox(
                expanded = alasanExpanded,
                onExpandedChange = { alasanExpanded = !alasanExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = item.alasan,
                    onValueChange = onAlasanChanged,
                    label = { Text("Alasan Retur") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = alasanExpanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = alasanExpanded,
                    onDismissRequest = { alasanExpanded = false }
                ) {
                    alasanOptions.forEach { opt ->
                        DropdownMenuItem(
                            text = { Text(opt) },
                            onClick = {
                                onAlasanChanged(opt)
                                alasanExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    "Subtotal: ${FormatUtil.formatRupiah(item.totalNilai)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    color = HubAccent
                )
            }
        }
    }
}

@Composable
fun SignatureCard(
    role: String,
    name: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(role, fontWeight = FontWeight.Bold, fontSize = 9.sp, maxLines = 1)
            Spacer(Modifier.height(18.dp))
            Icon(Icons.Default.Draw, contentDescription = null, tint = HubInkMuted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.height(18.dp))
            Text(name, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}
