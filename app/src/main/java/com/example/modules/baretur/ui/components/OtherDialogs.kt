package com.example.modules.baretur.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.baretur.data.model.BaDetailItem
import com.example.modules.baretur.data.model.BarangReturItem
import com.example.modules.baretur.util.ExcelHelper
import com.example.modules.baretur.util.ExcelRow
import com.example.modules.baretur.util.FormatUtil
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubResponsivePair
import com.example.ui.theme.HubStatusSuccess
import com.example.ui.theme.HubStatusSuccessBg
import com.example.ui.theme.HubSubtleBg
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.hubAdaptiveDialogWidth
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaFormFieldOrder

@Composable
fun ImportExcelDialog(
    onImportRows: (List<ExcelRow>) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = File Excel (.xlsx / .csv), 1 = Tempel Teks Manual
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var parsedRows by remember { mutableStateOf<List<ExcelRow>>(emptyList()) }
    var isProcessing by remember { mutableStateOf(false) }
    var textInput by remember { mutableStateOf("") }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            isProcessing = true
            try {
                val cursor = context.contentResolver.query(uri, null, null, null, null)
                val displayName = cursor?.use {
                    if (it.moveToFirst()) {
                        val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                        if (nameIndex != -1) it.getString(nameIndex) else "File Excel"
                    } else "File Excel"
                } ?: "File Excel"

                selectedFileName = displayName
                val rows = ExcelHelper.parseExcelOrCsv(context, uri)
                parsedRows = rows

                if (rows.isEmpty()) {
                    Toast.makeText(context, "Tidak ada data valid yang ditemukan dalam file", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Berhasil membaca ${rows.size} baris dari $displayName", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Gagal membaca file: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isProcessing = false
            }
        }
    }

    val sampleTemplateText = """
SKU,Qty,Alasan Retur
8300200000056,5,Kemasan Rusak
804004973,2,Rusak/Mati
899990900123,10,Pecah/Patah
899275321001,3,Kotor
8040000000111,1,Lainnya
    """.trimIndent()

    val spec = LocalHubViewportSpec.current

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .hubAdaptiveDialogWidth()
            .heightIn(max = if (spec.isShortHeight) 500.dp else 660.dp),
        confirmButton = {
            val rowsToCommit = if (selectedTab == 0) {
                parsedRows
            } else {
                ExcelHelper.parseCsvText(textInput)
            }

            Button(
                onClick = {
                    if (rowsToCommit.isNotEmpty()) {
                        onImportRows(rowsToCommit)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimaryRetur),
                enabled = rowsToCommit.isNotEmpty() && !isProcessing,
                modifier = Modifier
                    .minActionHeight(42.dp)
                    .testTag("btn_commit_import_excel")
            ) {
                Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Impor (${rowsToCommit.size} Item)")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minActionHeight(42.dp)
            ) { Text("Batal") }
        },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.TableChart, contentDescription = null, tint = GreenPrimaryRetur)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("Impor Data Item Retur", fontWeight = FontWeight.Bold, fontSize = if (spec.isCompactPda) 14.5.sp else 16.sp)
                        Text("Mendukung Excel (.xlsx) & CSV", fontSize = 11.sp, color = HubInkMuted)
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Template Download Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = HubStatusSuccessBg),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Download, contentDescription = null, tint = HubStatusSuccess, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Column {
                                    Text("Template Resmi Excel Retur", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = HubStatusSuccess)
                                    Text("Unduh atau bagikan template standar", fontSize = 10.sp, color = HubInkMuted)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        HubResponsivePair(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalSpacing = 6.dp,
                            verticalSpacing = 6.dp,
                            first = { mod ->
                                Button(
                                    onClick = { ExcelHelper.shareTemplateFile(context, asXlsx = true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimaryRetur),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = mod.minActionHeight(42.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Template .XLSX", fontSize = 11.sp)
                                }
                            },
                            second = { mod ->
                                OutlinedButton(
                                    onClick = { ExcelHelper.shareTemplateFile(context, asXlsx = false) },
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = mod.minActionHeight(42.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Template .CSV", fontSize = 11.sp)
                                }
                            }
                        )
                    }
                }

                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Upload File Excel", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Tempel Teks (Paste)", fontSize = 12.sp) }
                    )
                }

                if (selectedTab == 0) {
                    // Upload Excel Tab
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                filePickerLauncher.launch("*/*")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("btn_pick_excel_file"),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Pilih File Excel / CSV dari HP", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        }

                        if (isProcessing) {
                            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Sedang membaca file Excel...", fontSize = 12.sp)
                                }
                            }
                        } else if (selectedFileName != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Default.Description, contentDescription = null, tint = GreenPrimaryRetur, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Column {
                                            Text(selectedFileName!!, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            Text("${parsedRows.size} baris terbaca", fontSize = 11.sp, color = GreenPrimaryRetur)
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            selectedFileName = null
                                            parsedRows = emptyList()
                                        },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Hapus", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        // Preview Table of Parsed Excel Rows
                        if (parsedRows.isNotEmpty()) {
                            Text(
                                "Pratinjau Hasil Pembacaan Excel (${parsedRows.size} item):",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = CardDefaults.outlinedCardBorder()
                            ) {
                                LazyColumn(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                                    itemsIndexed(parsedRows) { idx, r ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 2.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("${idx + 1}. ${r.sku}", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1.5f))
                                            Text("${r.qty} pcs", fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = HubAccent, modifier = Modifier.weight(0.7f))
                                            Text(r.alasan, fontSize = 10.5.sp, color = HubInkMuted, modifier = Modifier.weight(1.3f))
                                        }
                                        Divider(color = HubCardBorder)
                                    }
                                }
                            }
                        } else {
                            Surface(
                                color = HubSubtleBg,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Format Kolom Excel yang Didukung:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text("Kolom 1: SKU / Kode Barcode", fontSize = 10.5.sp, color = HubInkMuted)
                                    Text("Kolom 2: Qty (Jumlah Barang)", fontSize = 10.5.sp, color = HubInkMuted)
                                    Text("Kolom 3: Alasan Retur (Rusak/Mati, Pecah/Patah, Kotor, Kemasan Rusak, Lainnya)", fontSize = 10.5.sp, color = HubInkMuted)
                                    Spacer(Modifier.height(4.dp))
                                    Text("* Nama barang dan harga akan otomatis dicari dan diisi dari Master Barang.", fontSize = 10.sp, color = HubAccent, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                                }
                            }
                        }
                    }
                } else {
                    // Manual Text Tab (Copy-Paste)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Format: SKU, Qty, Alasan Retur", fontSize = 11.sp, color = Color.Gray)
                            TextButton(onClick = { textInput = sampleTemplateText }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Isi Contoh", fontSize = 11.sp)
                            }
                        }
                        OutlinedTextField(
                            value = textInput,
                            onValueChange = { textInput = it },
                            placeholder = { Text("Contoh:\n8300200000056,5,Kemasan Rusak\n804004973,2,Rusak/Mati", fontSize = 11.5.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp),
                            shape = RoundedCornerShape(8.dp),
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun EmailDialog(
    initialEmail: String,
    onSendEmail: (email: String) -> Unit,
    onDismiss: () -> Unit
) {
    var emailInput by remember { mutableStateOf(initialEmail.ifBlank { "inventorycontrolidolaku@gmail.com" }) }
    var isError by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.hubAdaptiveDialogWidth(),
        confirmButton = {
            Button(
                onClick = {
                    if (emailInput.isNotBlank() && emailInput.contains("@")) {
                        onSendEmail(emailInput)
                        onDismiss()
                    } else {
                        isError = true
                    }
                },
                modifier = Modifier.minActionHeight(42.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Kirim Sekarang")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minActionHeight(42.dp)
            ) { Text("Batal") }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Email, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(8.dp))
                Text("Kirim BA ke Email", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    "Masukkan alamat email penerima. Laporan BA dan data item temuan akan dikirimkan otomatis melalui Google Apps Script & tersimpan di Spreadsheet.",
                    fontSize = 12.sp,
                    color = HubInkMuted
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = {
                        emailInput = it
                        isError = false
                    },
                    label = { Text("Email Penerima") },
                    placeholder = { Text("atasan@perusahaan.com, hrd@...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(
                            focusManager = focusManager,
                            moveNextOnEnter = false,
                            onTerminalAction = {
                                if (emailInput.isNotBlank() && emailInput.contains("@")) {
                                    onSendEmail(emailInput)
                                    onDismiss()
                                } else {
                                    isError = true
                                }
                            }
                        ),
                    isError = isError,
                    supportingText = {
                        if (isError) {
                            Text("Format email tidak valid", color = RedDangerRetur)
                        } else {
                            Text("Gunakan koma (,) untuk beberapa penerima")
                        }
                    }
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateStatusDialog(
    nomor: String,
    toko: String,
    currentRealisasi: String,
    currentBukti: String,
    currentStatus: String,
    onSave: (realisasi: String, bukti: String, status: String) -> Unit,
    onDismiss: () -> Unit
) {
    var realisasi by remember { mutableStateOf(currentRealisasi) }
    var bukti by remember { mutableStateOf(currentBukti) }
    var status by remember { mutableStateOf(currentStatus.ifBlank { "Belum Diproses" }) }
    var statusExpanded by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val statusOptions = listOf(
        "Belum Diproses",
        "Dalam Proses Retur",
        "Telah Dikirim ke DC",
        "Telah Diterima DC",
        "Selesai dan Diverifikasi"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.hubAdaptiveDialogWidth(),
        confirmButton = {
            Button(
                onClick = { onSave(realisasi, bukti, status) },
                modifier = Modifier.minActionHeight(42.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimaryRetur)
            ) {
                Text("Simpan Status")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minActionHeight(42.dp)
            ) { Text("Batal") }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = GreenPrimaryRetur)
                Spacer(Modifier.width(8.dp))
                Text("Update Status BA", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Text("Nomor BA: $nomor", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Toko: $toko", fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = realisasi,
                    onValueChange = { realisasi = it },
                    label = { Text("Tanggal Realisasi (YYYY-MM-DD)") },
                    placeholder = { Text(FormatUtil.todayIso()) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = bukti,
                    onValueChange = { bukti = it },
                    label = { Text("Nomor Dokumen / Bukti Retur") },
                    placeholder = { Text("contoh: SJ-DC-2026/001") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager, moveNextOnEnter = false)
                )
                Spacer(Modifier.height(8.dp))
                ExposedDropdownMenuBox(
                    expanded = statusExpanded,
                    onExpandedChange = { statusExpanded = !statusExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = status,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Status Penyelesaian") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = statusExpanded,
                        onDismissRequest = { statusExpanded = false }
                    ) {
                        statusOptions.forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt) },
                                onClick = {
                                    status = opt
                                    statusExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    )
}

@Composable
fun DetailBaDialog(
    nomor: String,
    toko: String,
    isLoading: Boolean,
    items: List<BaDetailItem>,
    onPrint: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val spec = LocalHubViewportSpec.current
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.hubAdaptiveDialogWidth(),
        confirmButton = {
            if (onPrint != null && !isLoading && items.isNotEmpty()) {
                HubResponsivePair(
                    horizontalSpacing = 8.dp,
                    verticalSpacing = 6.dp,
                    first = { mod ->
                        Button(
                            onClick = onPrint,
                            modifier = mod.minActionHeight(42.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimaryRetur)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Cetak PDF")
                        }
                    },
                    second = { mod ->
                        Button(
                            onClick = onDismiss,
                            modifier = mod.minActionHeight(42.dp)
                        ) { Text("Tutup") }
                    }
                )
            } else {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.minActionHeight(42.dp)
                ) { Text("Tutup") }
            }
        },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Detail Item Temuan", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("BA: $nomor   $toko", fontSize = 11.sp, color = HubInkMuted)
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = if (spec.isShortHeight) 320.dp else 420.dp)
            ) {
                if (isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GreenPrimaryRetur)
                    }
                } else if (items.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Tidak ada rincian item untuk BA ini", color = Color.Gray)
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(HubSubtleBg)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("SKU & Nama", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(2f))
                        Text("Qty", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(0.7f))
                        Text("Alasan", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1.3f))
                    }
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        itemsIndexed(items) { _, it ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(2f)) {
                                        Text(it.sku, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                        Text(it.nama.ifBlank { "-" }, fontSize = 10.5.sp, color = HubInkMuted)
                                    }
                                    Text("${it.qty} pcs", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(0.7f))
                                    Text(it.alasan.ifBlank { "-" }, fontSize = 10.5.sp, modifier = Modifier.weight(1.3f))
                                }
                                Divider(modifier = Modifier.padding(top = 4.dp), color = HubCardBorder)
                            }
                        }
                    }
                    Divider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Barang:", fontWeight = FontWeight.Bold)
                        Text("${items.sumOf { it.qty }} pcs (${items.size} item)", fontWeight = FontWeight.Bold, color = HubAccent)
                    }
                }
            }
        }
    )
}

@Composable
fun SignatureDialog(
    title: String,
    initialName: String,
    onSave: (signerName: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    val points = remember { mutableStateListOf<Offset?>() }
    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.hubAdaptiveDialogWidth(),
        confirmButton = {
            Button(
                onClick = {
                    onSave(name)
                    onDismiss()
                },
                modifier = Modifier.minActionHeight(42.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimaryRetur)
            ) {
                Text("Simpan Tanda Tangan")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minActionHeight(42.dp)
            ) { Text("Batal") }
        },
        title = {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Lengkap Penandatangan") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager, moveNextOnEnter = false)
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Goreskan Tanda Tangan:", fontSize = 11.sp, color = HubInkMuted)
                    TextButton(
                        onClick = { points.clear() },
                        modifier = Modifier.minActionHeight(40.dp)
                    ) {
                        Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Bersihkan", fontSize = 11.sp, color = RedDangerRetur)
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (spec.isShortHeight) 115.dp else 140.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset -> points.add(offset) },
                                onDragEnd = { points.add(null) },
                                onDrag = { change, _ ->
                                    points.add(change.position)
                                }
                            )
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        for (i in 0 until points.size - 1) {
                            val p1 = points[i]
                            val p2 = points[i + 1]
                            if (p1 != null && p2 != null) {
                                drawLine(
                                    color = Color.Black,
                                    start = p1,
                                    end = p2,
                                    strokeWidth = 3f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                    if (points.isEmpty()) {
                        Text(
                            "Tanda tangan di sini...",
                            color = Color(0xFF64748B),
                            fontSize = 12.sp,
                            modifier = Modifier
                                .align(Alignment.Center)
                        )
                    }
                }
            }
        }
    )
}
