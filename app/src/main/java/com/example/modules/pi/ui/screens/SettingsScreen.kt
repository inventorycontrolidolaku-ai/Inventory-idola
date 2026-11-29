package com.example.modules.pi.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.pi.data.model.ChecklistItem
import com.example.modules.pi.ui.PiUiState
import com.example.modules.pi.ui.PiViewModel
import com.example.modules.pi.ui.components.HeaderTableBlue
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubResponsivePair
import com.example.ui.theme.HubStatusError
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaFormFieldOrder

val GreenSuccessPI = Color(0xFF2E7D32)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: PiUiState,
    viewModel: PiViewModel,
    modifier: Modifier = Modifier
) {
    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    var urlInput by remember(uiState.webAppUrl) { mutableStateOf(uiState.webAppUrl) }
    var newStoreName by remember { mutableStateOf("") }
    var newStoreCode by remember { mutableStateOf("") }
    var selectedChecklistTab by remember { mutableIntStateOf(0) }
    val isSebelum = selectedChecklistTab == 0
    val currentTemplateList = if (isSebelum) uiState.templateSebelum else uiState.templateSaat

    var itemToEditIndex by remember { mutableStateOf<Int?>(null) }
    var editNo by remember { mutableStateOf("") }
    var editUraian by remember { mutableStateOf("") }
    var editDueDate by remember { mutableStateOf("") }
    var editTarget by remember { mutableStateOf("") }
    var editKind by remember { mutableStateOf("task") }
    var showEditDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(spec.screenPadding)
            .testTag("settings_screen")
    ) {
        // ================= KELOLA TEMPLATE CEKLIS OPERASIONAL =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Checklist,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Kelola Template Ceklis Operasional",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Sesuaikan poin ceklis harian secara mandiri",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                SecondaryTabRow(
                    selectedTabIndex = selectedChecklistTab,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Tab(
                        selected = selectedChecklistTab == 0,
                        onClick = { selectedChecklistTab = 0 },
                        text = {
                            Text(
                                "Sebelum PI (${uiState.templateSebelum.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    )
                    Tab(
                        selected = selectedChecklistTab == 1,
                        onClick = { selectedChecklistTab = 1 },
                        text = {
                            Text(
                                "Saat PI (${uiState.templateSaat.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                HubResponsivePair(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalSpacing = 8.dp,
                    verticalSpacing = 8.dp,
                    first = { itemMod ->
                        Button(
                            onClick = {
                                itemToEditIndex = null
                                val nextNo = if (currentTemplateList.isEmpty()) "1" else "${currentTemplateList.size}"
                                editNo = nextNo
                                editUraian = ""
                                editDueDate = "08.00 sd selesai"
                                editTarget = "100%"
                                editKind = "task"
                                showEditDialog = true
                            },
                            modifier = itemMod.minActionHeight(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tambah Poin", fontSize = 11.sp)
                        }
                    },
                    second = { itemMod ->
                        Button(
                            onClick = { viewModel.saveCustomChecklistTemplate(isSebelum) },
                            colors = ButtonDefaults.buttonColors(containerColor = GreenSuccessPI),
                            modifier = itemMod.minActionHeight(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Simpan Template", fontSize = 11.sp)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                HubResponsivePair(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalSpacing = 8.dp,
                    verticalSpacing = 8.dp,
                    firstWeight = 1.3f,
                    secondWeight = 1f,
                    first = { itemMod ->
                        OutlinedButton(
                            onClick = { viewModel.applyTemplateToCurrentForm(isSebelum) },
                            modifier = itemMod.minActionHeight(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Terapkan ke Form", fontSize = 10.5.sp)
                        }
                    },
                    second = { itemMod ->
                        OutlinedButton(
                            onClick = { viewModel.resetTemplateChecklistToDefault(isSebelum) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = itemMod.minActionHeight(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Reset Default", fontSize = 10.5.sp)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    currentTemplateList.forEachIndexed { index, item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = if (item.kind == "section") HeaderTableBlue else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (item.no.isNotBlank()) {
                                            Text(
                                                text = "${item.no}. ",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = HubInkPrimary
                                            )
                                        }
                                        Text(
                                            text = item.uraian,
                                            fontWeight = if (item.kind == "section") FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = HubInkPrimary
                                        )
                                    }
                                    if (item.kind != "section" && (item.dueDate.isNotBlank() || item.target.isNotBlank())) {
                                        Text(
                                            text = "Due: ${item.dueDate} | Target: ${item.target}",
                                            fontSize = 10.sp,
                                            color = HubInkMuted
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            itemToEditIndex = index
                                            editNo = item.no
                                            editUraian = item.uraian
                                            editDueDate = item.dueDate
                                            editTarget = item.target
                                            editKind = item.kind
                                            showEditDialog = true
                                        },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit",
                                            modifier = Modifier.size(16.dp),
                                            tint = HubAccent
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteTemplateItem(isSebelum, index) },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Hapus",
                                            modifier = Modifier.size(16.dp),
                                            tint = HubStatusError
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionSpacing))

        // ================= AUTO-FORMAT GARIS KOTAK CETAK =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            Icons.Default.GridView,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Auto-Format Garis Kotak Tabel Cetak",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Membuat garis kotak (grid border) penuh di setiap sel tabel saat dicetak/PDF",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                    Switch(
                        checked = uiState.autoFormatTableKotak,
                        onCheckedChange = { viewModel.onToggleAutoFormatKotak(it) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionSpacing))

        // ================= CLOUD SYNC & MASTER TOKO CARD =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.CloudDownload,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sinkronisasi Cloud & Master Toko",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Koneksi server Google Sheets sudah terkonfigurasi otomatis untuk menyimpan Berita Acara dan memperbarui daftar lengkap Master Toko.",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(12.dp))
                HubResponsivePair(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalSpacing = 8.dp,
                    verticalSpacing = 8.dp,
                    first = { itemMod ->
                        Button(
                            onClick = { viewModel.loadStores(showAlert = true) },
                            enabled = !uiState.isLoadingStores,
                            modifier = itemMod
                                .minActionHeight()
                                .testTag("btn_pi_sync_stores")
                        ) {
                            if (uiState.isLoadingStores) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Memuat...", fontSize = 12.sp)
                            } else {
                                Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Muat Ulang Toko", fontSize = 12.sp)
                            }
                        }
                    },
                    second = { itemMod ->
                        OutlinedButton(
                            onClick = { viewModel.syncPendingDocuments(silent = false) },
                            modifier = itemMod
                                .minActionHeight()
                                .testTag("btn_pi_sync_pending")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sinkron Draft", fontSize = 12.sp)
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionSpacing))

        // ================= MASTER TOKO CARD =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Store,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Master Toko (${uiState.stores.size} Toko Terdaftar)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Tambah nama toko baru secara manual ke daftar dropdown:",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = newStoreName,
                    onValueChange = { newStoreName = it },
                    label = { Text("Nama Toko (misal: BOS140 KRANJI)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager, moveNextOnEnter = true),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) })
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = newStoreCode,
                    onValueChange = { newStoreCode = it },
                    label = { Text("Kode Toko Opsional (misal: BOS140)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(
                            focusManager = focusManager,
                            moveNextOnEnter = false,
                            onTerminalAction = {
                                if (newStoreName.isNotBlank()) {
                                    viewModel.addCustomStore(newStoreName, newStoreCode.takeIf { it.isNotBlank() })
                                    newStoreName = ""
                                    newStoreCode = ""
                                    focusManager.clearFocus()
                                }
                            }
                        ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (newStoreName.isNotBlank()) {
                                viewModel.addCustomStore(newStoreName, newStoreCode.takeIf { it.isNotBlank() })
                                newStoreName = ""
                                newStoreCode = ""
                            }
                            focusManager.clearFocus()
                        }
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (newStoreName.isNotBlank()) {
                            viewModel.addCustomStore(newStoreName, newStoreCode.takeIf { it.isNotBlank() })
                            newStoreName = ""
                            newStoreCode = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minActionHeight()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tambah ke Master Toko", fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ================= INFO APLIKASI =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tentang Berita Acara PI",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Modul Berita Acara Physical Inventory (PI) Retail.\n- Sinkronisasi otomatis ke Google Sheets\n- Rumus Total PBH/Reward = BTK 0.35% + Selisih (0 jika selisih > 0)\n- Presentase otomatis merumus dari hasil realisasi ceklis\n- Cetak PDF berformat garis kotak penuh (Auto-Format Grid)\n- Menu Pengaturan untuk menyesuaikan template ceklis operasional harian.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = {
                Text(
                    text = if (itemToEditIndex == null) "Tambah Poin Ceklis" else "Edit Poin Ceklis",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = editKind == "task",
                            onClick = { editKind = "task" }
                        )
                        Text("Tugas / Poin Kegiatan", fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        RadioButton(
                            selected = editKind == "section",
                            onClick = { editKind = "section" }
                        )
                        Text("Judul Section", fontSize = 12.sp)
                    }

                    if (editKind != "section") {
                        OutlinedTextField(
                            value = editNo,
                            onValueChange = { editNo = it },
                            label = { Text("Nomor (misal: 1, 2.1)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                    OutlinedTextField(
                        value = editUraian,
                        onValueChange = { editUraian = it },
                        label = { Text("Uraian Pekerjaan / Kegiatan") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4
                    )
                    if (editKind != "section") {
                        OutlinedTextField(
                            value = editDueDate,
                            onValueChange = { editDueDate = it },
                            label = { Text("Due Date (misal: 07.30 sd 08.00)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = editTarget,
                            onValueChange = { editTarget = it },
                            label = { Text("Target (misal: 100%)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newItem = ChecklistItem(
                            no = if (editKind == "section") "" else editNo.trim(),
                            uraian = editUraian.trim(),
                            dueDate = if (editKind == "section") "" else editDueDate.trim(),
                            target = if (editKind == "section") "" else editTarget.trim(),
                            realisasi = "",
                            keterangan = "",
                            kind = editKind
                        )
                        val idx = itemToEditIndex
                        if (idx != null) {
                            viewModel.updateTemplateItem(isSebelum, idx, newItem)
                        } else {
                            viewModel.addTemplateItem(isSebelum, newItem)
                        }
                        showEditDialog = false
                    },
                    modifier = Modifier.minActionHeight()
                ) {
                    Text("Simpan Poin")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showEditDialog = false },
                    modifier = Modifier.minActionHeight()
                ) {
                    Text("Batal")
                }
            }
        )
    }
}
