package com.example.modules.jamlebih.ui

import android.app.DatePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.jamlebih.data.JamLebihEmployeeEntry
import com.example.modules.jamlebih.data.JamLebihTeamMatcher
import com.example.modules.jamlebih.data.JamLebihTimeUtils
import com.example.modules.jamlebih.data.SavedBaJamLebih
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubBlueContainer
import com.example.ui.theme.HubBlueSoft
import com.example.ui.theme.HubCanvasBg
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubRoyalBlue
import com.example.ui.theme.HubStatusError
import com.example.ui.theme.HubStatusSuccess
import com.example.ui.theme.HubStatusSuccessBg
import com.example.ui.theme.HubStatusWarning
import com.example.ui.theme.HubStatusWarningBg
import com.example.ui.theme.HubResponsiveThree
import com.example.ui.theme.HubSurfaceColor
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.StoreNameBanner
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaFormFieldOrder
import com.example.ui.theme.pdaScannerEnter
import java.util.Calendar

@Composable
fun JamLebihInputTab(
    uiState: JamLebihUiState,
    viewModel: JamLebihViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    var showStorePicker by remember { mutableStateOf(false) }
    var showTeamDropdown by remember { mutableStateOf(false) }
    var showAddEmployeeDialog by remember { mutableStateOf(false) }

    val addDocPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.addFormDocPhoto(context, uri)
    }

    fun showDatePicker() {
        val cal = Calendar.getInstance()
        val parts = uiState.tanggal.split("-")
        if (parts.size == 3) {
            cal.set(Calendar.YEAR, parts[0].toIntOrNull() ?: cal.get(Calendar.YEAR))
            cal.set(Calendar.MONTH, (parts[1].toIntOrNull() ?: 1) - 1)
            cal.set(Calendar.DAY_OF_MONTH, parts[2].toIntOrNull() ?: cal.get(Calendar.DAY_OF_MONTH))
        }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val formatted = String.format("%04d-%02d-%02d", year, month + 1, day)
                viewModel.onTanggalChanged(formatted)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    val selectedTeamObj = remember(uiState.teams, uiState.selectedTeamId, uiState.selectedTeamName) {
        uiState.teams.firstOrNull {
            it.timId.equals(uiState.selectedTeamId, ignoreCase = true) ||
                it.namaTim.equals(uiState.selectedTeamName, ignoreCase = true)
        }
    }

    val isGbgSelected = remember(selectedTeamObj) {
        JamLebihTeamMatcher.isGbgTeam(selectedTeamObj)
    }

    val displayedEmployees = remember(
        uiState.employeeEntries,
        uiState.employeeSearchQuery,
        uiState.showOnlyTeamMembers,
        selectedTeamObj,
        uiState.teams
    ) {
        val teamFiltered = if (uiState.showOnlyTeamMembers && selectedTeamObj != null) {
            JamLebihTeamMatcher.filterEmployeesForTeam(
                allEmployees = uiState.employeeEntries,
                selectedTeam = selectedTeamObj,
                allTeams = uiState.teams,
                includeAlreadySelected = true
            )
        } else {
            uiState.employeeEntries
        }

        val q = uiState.employeeSearchQuery.trim()
        if (q.isBlank()) {
            teamFiltered
        } else {
            teamFiltered.filter { emp ->
                emp.nama.contains(q, ignoreCase = true) ||
                    emp.nip.contains(q, ignoreCase = true) ||
                    emp.jabatan.contains(q, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(spec.screenPadding)
            .testTag("jam_lebih_input_tab"),
        verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)
    ) {
        // Banner BA menunggu foto jika ada
        if (uiState.pendingPhotoBas.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = HubStatusWarningBg,
                border = BorderStroke(1.dp, HubStatusWarning.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.selectTab(1) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${uiState.pendingPhotoBas.size} Berita Acara Menunggu Foto Kunjungan",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = HubStatusWarning
                        )
                        Text(
                            text = "Ketuk untuk memilih BA & upload foto kunjungan/absensi menyusul.",
                            fontSize = 11.sp,
                            color = HubInkPrimary
                        )
                    }
                    TextButton(
                        onClick = { viewModel.selectTab(1) },
                        modifier = Modifier.minActionHeight(42.dp)
                    ) {
                        Text("Upload Foto", fontWeight = FontWeight.Bold, color = HubAccent)
                    }
                }
            }
        }

        // 1. Card Informasi Berita Acara & No Otomatis
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            border = BorderStroke(1.dp, HubCardBorder)
        ) {
            Column(
                modifier = Modifier.padding(spec.cardPadding),
                verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Berita Acara Jam Lebih & Kunjungan",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = HubInkPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = HubBlueSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = HubAccent, modifier = Modifier.size(13.dp))
                            Text(
                                text = "No. Otomatis",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = HubAccent,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                // No Berita Acara Otomatis
                OutlinedTextField(
                    value = uiState.baNumber,
                    onValueChange = { viewModel.onBaNumberChanged(it) },
                    label = { Text("No. Berita Acara (Otomatis)") },
                    leadingIcon = { Icon(Icons.Default.Description, contentDescription = null, tint = HubAccent) },
                    trailingIcon = {
                        IconButton(
                            onClick = { viewModel.regenerateAutoBaNumber() },
                            modifier = Modifier.testTag("btn_regen_ba_number")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Buat Nomor Baru", tint = HubAccent)
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager)
                        .testTag("input_no_ba_otomatis")
                )

                // Tanggal Kunjungan
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker() }
                        .testTag("btn_pick_tanggal_jamlebih"),
                    shape = RoundedCornerShape(12.dp),
                    color = HubCanvasBg,
                    border = BorderStroke(1.dp, HubCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = HubAccent)
                            Column {
                                Text("Tanggal Pelaksanaan", fontSize = 11.sp, color = HubInkMuted)
                                Text(
                                    text = "${JamLebihTimeUtils.formatDateIndo(uiState.tanggal)} (${uiState.tanggal})",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HubInkPrimary
                                )
                            }
                        }
                        Text("Ubah", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HubAccent)
                    }
                }

                // Toko Kunjungan (Searchable Full Catalog)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showStorePicker = true }
                        .testTag("btn_pick_toko_jamlebih"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (uiState.selectedToko.isNotBlank()) HubBlueSoft else HubCanvasBg,
                    border = BorderStroke(1.dp, if (uiState.selectedToko.isNotBlank()) HubAccent else HubCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Store, contentDescription = null, tint = HubAccent)
                            Column {
                                Text("Toko Tujuan (${uiState.stores.size} toko)", fontSize = 11.sp, color = HubInkMuted)
                                Text(
                                    text = uiState.selectedToko.ifBlank { "Ketuk untuk memilih toko..." },
                                    fontSize = 13.5.sp,
                                    fontWeight = if (uiState.selectedToko.isNotBlank()) FontWeight.Bold else FontWeight.Medium,
                                    color = if (uiState.selectedToko.isNotBlank()) HubInkPrimary else HubInkMuted
                                )
                                if (uiState.selectedTokoAlamat.isNotBlank()) {
                                    Text(
                                        text = uiState.selectedTokoAlamat,
                                        fontSize = 11.sp,
                                        color = HubInkMuted
                                    )
                                }
                            }
                        }
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = HubAccent)
                    }
                }

                // Regu / Tim Selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = uiState.selectedTeamName,
                        onValueChange = { viewModel.onTeamNameManualChanged(it) },
                        label = { Text("Tim / Regu Pelaksana") },
                        placeholder = { Text("Pilih tim atau ketik nama tim...") },
                        leadingIcon = { Icon(Icons.Default.Groups, contentDescription = null, tint = HubAccent) },
                        trailingIcon = {
                            if (uiState.teams.isNotEmpty()) {
                                IconButton(
                                    onClick = { showTeamDropdown = true },
                                    modifier = Modifier.testTag("btn_pick_team_jamlebih")
                                ) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih Tim")
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .pdaFormFieldOrder(focusManager)
                    )
                    DropdownMenu(
                        expanded = showTeamDropdown && uiState.teams.isNotEmpty(),
                        onDismissRequest = { showTeamDropdown = false }
                    ) {
                        uiState.teams.forEach { team ->
                            val isGbg = JamLebihTeamMatcher.isGbgTeam(team)
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(team.namaTim, fontWeight = FontWeight.Bold)
                                        val subText = if (isGbg) {
                                            "Gabungan semua karyawan Tim ISN & Tim ZAE"
                                        } else {
                                            team.anggota.joinToString(", ")
                                        }
                                        if (subText.isNotBlank()) {
                                            Text(
                                                subText,
                                                fontSize = 11.sp,
                                                color = HubInkMuted
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    viewModel.onTeamSelected(team)
                                    showTeamDropdown = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // 2. Card Pilih Karyawan & Jam Lebih
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            border = BorderStroke(1.dp, HubCardBorder)
        ) {
            Column(
                modifier = Modifier.padding(spec.cardPadding),
                verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)
            ) {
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
                        Text(
                            text = "Daftar Karyawan Jam Lebih",
                            fontWeight = FontWeight.Bold,
                            fontSize = if (spec.isNarrowWidth) 13.5.sp else 15.sp,
                            color = HubInkPrimary
                        )
                        Text(
                            text = "${uiState.selectedEmployees.size} dipilih • Total: ${uiState.totalDurationLabel}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HubAccent
                        )
                    }
                    OutlinedButton(
                        onClick = { showAddEmployeeDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.minActionHeight()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Tambah", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }

                OutlinedTextField(
                    value = uiState.employeeSearchQuery,
                    onValueChange = { viewModel.onEmployeeSearchChanged(it) },
                    placeholder = { Text("Cari nama atau NIP karyawan...", fontSize = 12.5.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (uiState.employeeSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onEmployeeSearchChanged("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Bersihkan", modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaScannerEnter { focusManager.clearFocus() }
                )

                if (selectedTeamObj != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = uiState.showOnlyTeamMembers,
                            onClick = { viewModel.onToggleShowOnlyTeamMembers(true) },
                            label = {
                                Text(
                                    text = if (isGbgSelected) {
                                        "Tim GBG (ISN + ZAE)"
                                    } else {
                                        "Anggota ${selectedTeamObj.namaTim}"
                                    },
                                    fontSize = 11.5.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HubRoyalBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = !uiState.showOnlyTeamMembers,
                            onClick = { viewModel.onToggleShowOnlyTeamMembers(false) },
                            label = { Text("Semua Karyawan (${uiState.employeeEntries.size})", fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HubRoyalBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                        if (displayedEmployees.isNotEmpty()) {
                            val allDisplayedSelected = displayedEmployees.all { it.selected }
                            FilterChip(
                                selected = allDisplayedSelected,
                                onClick = {
                                    viewModel.selectAllDisplayedEmployees(displayedEmployees, !allDisplayedSelected)
                                },
                                label = {
                                    Text(
                                        if (allDisplayedSelected) "Batal Pilih Semua" else "Pilih Semua (${displayedEmployees.size})",
                                        fontSize = 11.5.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = HubBlueContainer,
                                    selectedLabelColor = HubAccent
                                )
                            )
                        }
                    }
                }

                if (uiState.selectedEmployees.size >= 2) {
                    val firstEmp = uiState.selectedEmployees.first()
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = HubBlueSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Samakan jam (${firstEmp.startTime}–${firstEmp.endTime}) ke semua terpilih",
                                fontSize = 11.sp,
                                color = HubInkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { viewModel.applyTimeToAllSelected(firstEmp.startTime, firstEmp.endTime) },
                                modifier = Modifier.minActionHeight(42.dp)
                            ) {
                                Text("Terapkan", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = HubAccent)
                            }
                        }
                    }
                }

                if (displayedEmployees.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = HubCanvasBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (uiState.isLoadingMaster) {
                                "Memuat daftar karyawan..."
                            } else {
                                "Belum ada data karyawan tampil. Coba klik 'Semua Karyawan' atau tombol '+ Tambah'."
                            },
                            fontSize = 12.sp,
                            color = HubInkMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        displayedEmployees.forEach { emp ->
                            JamLebihEmployeeCard(
                                entry = emp,
                                onToggle = { viewModel.toggleEmployeeSelection(emp.nip, emp.nama) },
                                onTimeChange = { st, en ->
                                    viewModel.updateEmployeeTime(emp.nip, emp.nama, st, en)
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = uiState.catatan,
                    onValueChange = { viewModel.onCatatanChanged(it) },
                    label = { Text("Catatan / Uraian Kegiatan Kunjungan") },
                    placeholder = { Text("Contoh: Penyelesaian selisih & perapihan gudang toko...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager, moveNextOnEnter = false)
                )
            }
        }

        // 3. Card Lampiran Foto Opsional
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            border = BorderStroke(1.dp, HubCardBorder)
        ) {
            Column(
                modifier = Modifier.padding(spec.cardPadding),
                verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)
            ) {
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
                        Text(
                            text = "Foto Kunjungan & Absensi (Opsional)",
                            fontWeight = FontWeight.Bold,
                            fontSize = if (spec.isNarrowWidth) 13.5.sp else 14.5.sp,
                            color = HubInkPrimary
                        )
                        Text(
                            text = "Boleh dikosongkan dulu dan di-upload menyusul setelah BA disimpan.",
                            fontSize = 11.sp,
                            color = HubInkMuted
                        )
                    }
                    if (uiState.docPhotos.size < 3) {
                        OutlinedButton(
                            onClick = {
                                addDocPhotoLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.minActionHeight()
                        ) {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Foto (${uiState.docPhotos.size}/3)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                HubResponsiveThree(
                    spacing = 8.dp,
                    first = { tileMod ->
                        val existing = uiState.docPhotos.getOrNull(0)
                        JamLebihPhotoTile(
                            title = "Kunjungan 1",
                            subtitle = "Upload Foto",
                            photo = existing,
                            isUploaded = existing != null,
                            onPickUri = { viewModel.replaceOrSetFormDocPhoto(context, 0, it) },
                            onRemove = { existing?.let { p -> viewModel.removeFormDocPhoto(p.id) } },
                            modifier = tileMod
                        )
                    },
                    second = { tileMod ->
                        val existing = uiState.docPhotos.getOrNull(1)
                        JamLebihPhotoTile(
                            title = "Kunjungan 2",
                            subtitle = "Upload Foto",
                            photo = existing,
                            isUploaded = existing != null,
                            onPickUri = { viewModel.replaceOrSetFormDocPhoto(context, 1, it) },
                            onRemove = { existing?.let { p -> viewModel.removeFormDocPhoto(p.id) } },
                            modifier = tileMod
                        )
                    },
                    third = { tileMod ->
                        val existing = uiState.docPhotos.getOrNull(2)
                        JamLebihPhotoTile(
                            title = "Kunjungan 3",
                            subtitle = "Upload Foto",
                            photo = existing,
                            isUploaded = existing != null,
                            onPickUri = { viewModel.replaceOrSetFormDocPhoto(context, 2, it) },
                            onRemove = { existing?.let { p -> viewModel.removeFormDocPhoto(p.id) } },
                            modifier = tileMod
                        )
                    }
                )

                val absensiEmployeesToShow = if (uiState.selectedEmployees.isNotEmpty()) {
                    uiState.selectedEmployees
                } else {
                    displayedEmployees
                }

                if (absensiEmployeesToShow.isNotEmpty()) {
                    val uploadedAbsCount = absensiEmployeesToShow.count { emp ->
                        uiState.absensiPhotos.containsKey("${emp.nip}|${emp.nama}")
                    }
                    HorizontalDivider(color = HubCardBorder)
                    Text(
                        text = "Foto Absensi Per Karyawan ($uploadedAbsCount/${absensiEmployeesToShow.size} sudah upload)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = HubInkPrimary
                    )
                    val chunked = absensiEmployeesToShow.chunked(if (spec.isNarrowWidth) 1 else 2)
                    chunked.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { emp ->
                                val key = "${emp.nip}|${emp.nama}"
                                val empPhoto = uiState.absensiPhotos[key]
                                JamLebihPhotoTile(
                                    title = emp.nama,
                                    subtitle = if (emp.nip.isNotBlank()) "Upload • ${emp.nip}" else "Upload Foto",
                                    photo = empPhoto,
                                    isUploaded = empPhoto != null,
                                    onPickUri = { viewModel.setFormAbsensiPhoto(context, emp, it) },
                                    onRemove = { viewModel.clearFormAbsensiPhoto(key) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1 && !spec.isNarrowWidth) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 4. Dual Action Buttons + Cetak PDF BA Lokal
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = HubBlueSoft),
            border = BorderStroke(1.dp, HubBlueContainer)
        ) {
            Column(
                modifier = Modifier.padding(spec.cardPadding),
                verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)
            ) {
                OutlinedButton(
                    onClick = { viewModel.saveBaForLater() },
                    enabled = !uiState.isSubmitting,
                    border = BorderStroke(1.5.dp, HubAccent),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = HubSurfaceColor,
                        contentColor = HubAccent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("btn_simpan_ba_dulu")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Simpan BA Dulu (Foto Menyusul)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                OutlinedButton(
                    onClick = { viewModel.printCurrentFormDraftBa(context) },
                    enabled = !uiState.isSubmitting && !uiState.isGeneratingPdf,
                    border = BorderStroke(1.dp, HubAccent.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = HubSurfaceColor,
                        contentColor = HubAccent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("btn_cetak_draft_ba")
                ) {
                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Pratinjau & Cetak PDF BA",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }

                Button(
                    onClick = { viewModel.submitCompleteForm() },
                    enabled = !uiState.isSubmitting,
                    colors = ButtonDefaults.buttonColors(containerColor = HubRoyalBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("btn_kirim_lengkap_jam_lebih")
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Mengirim & Menyiapkan PDF...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Kirim Lengkap & Cetak PDF",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }

    if (showStorePicker) {
        JamLebihStorePickerDialog(
            stores = uiState.stores,
            currentStore = uiState.selectedToko,
            isLoading = uiState.isLoadingMaster,
            onRefresh = { viewModel.refreshAll(silent = false) },
            onSelect = { st ->
                viewModel.onStoreSelected(st.namaToko, st.alamat)
                showStorePicker = false
            },
            onDismiss = { showStorePicker = false }
        )
    }

    if (showAddEmployeeDialog) {
        AddManualEmployeeDialog(
            onAdd = { nama, nip, jab, st, en ->
                viewModel.addManualEmployee(nama, nip, jab, st, en)
            },
            onDismiss = { showAddEmployeeDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JamLebihUploadFotoTab(
    uiState: JamLebihUiState,
    viewModel: JamLebihViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    val addFollowDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.addFollowUpDocPhoto(context, uri)
    }

    val filteredSavedBas = remember(uiState.savedBas, uiState.baSearchQuery) {
        val q = uiState.baSearchQuery.trim()
        uiState.savedBas
            .filter {
                q.isBlank() ||
                    it.baId.contains(q, ignoreCase = true) ||
                    it.toko.contains(q, ignoreCase = true) ||
                    it.tanggal.contains(q, ignoreCase = true)
            }
            .sortedBy { it.photosUploaded }
    }

    val filteredRemoteBa = remember(uiState.remoteBaList, uiState.savedBas, uiState.baSearchQuery) {
        val localIds = uiState.savedBas.map { it.baId.uppercase() }.toSet()
        val q = uiState.baSearchQuery.trim()
        uiState.remoteBaList
            .filterNot { localIds.contains(it.baId.uppercase()) }
            .filter {
                q.isBlank() ||
                    it.baId.contains(q, ignoreCase = true) ||
                    it.namaBa.contains(q, ignoreCase = true) ||
                    it.toko.contains(q, ignoreCase = true) ||
                    it.tanggal.contains(q, ignoreCase = true)
            }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(spec.screenPadding)
            .testTag("jam_lebih_upload_foto_tab"),
        verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)
    ) {
        // 1. Pilih Berita Acara
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            border = BorderStroke(1.dp, HubCardBorder)
        ) {
            Column(
                modifier = Modifier.padding(spec.cardPadding),
                verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)
            ) {
                Text(
                    text = "1. Pilih Berita Acara",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = HubInkPrimary
                )
                Text(
                    text = "Pilih Nomor Berita Acara untuk melengkapi foto yang belum di-upload atau mengganti foto yang sudah di-upload.",
                    fontSize = 11.5.sp,
                    color = HubInkMuted
                )

                OutlinedTextField(
                    value = uiState.baSearchQuery,
                    onValueChange = { viewModel.onBaSearchQueryChanged(it) },
                    placeholder = { Text("Cari No. BA / Toko / Tanggal...", fontSize = 12.5.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaScannerEnter { focusManager.clearFocus() }
                )

                if (filteredSavedBas.isEmpty() && filteredRemoteBa.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = HubCanvasBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Belum ada Berita Acara tersimpan.",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = HubInkMuted,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { viewModel.selectTab(0) },
                                modifier = Modifier.minActionHeight()
                            ) {
                                Text("Buat BA Baru di Tab Input BA", fontSize = 12.sp)
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filteredSavedBas.forEach { ba ->
                            val isSelected = uiState.selectedBaForPhoto?.baId == ba.baId
                            val hasAnyUploaded = ba.photosUploaded || ba.uploadedDocCount > 0 || ba.uploadedAbsensiKeys.isNotEmpty()
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) HubBlueSoft else HubCanvasBg,
                                border = BorderStroke(1.5.dp, if (isSelected) HubAccent else HubCardBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectBaForFollowUpPhoto(ba) }
                                    .testTag("select_ba_item_${ba.baId}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = ba.baId,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 13.sp,
                                                color = HubAccent
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = if (hasAnyUploaded) HubStatusSuccessBg else HubStatusWarningBg
                                            ) {
                                                Text(
                                                    text = if (hasAnyUploaded) {
                                                        "Sudah Upload (${ba.uploadedAbsensiKeys.size} absensi)"
                                                    } else {
                                                        "Belum Upload"
                                                    },
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    color = if (hasAnyUploaded) HubStatusSuccess else HubStatusWarning,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = ba.toko,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = HubInkPrimary
                                        )
                                        Text(
                                            text = "${JamLebihTimeUtils.formatDateIndo(ba.tanggal)} • ${ba.teamName} • ${ba.karyawan.size} org (${ba.totalJamLabel})",
                                            fontSize = 11.sp,
                                            color = HubInkMuted
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Dipilih", tint = HubAccent)
                                    }
                                }
                            }
                        }

                        filteredRemoteBa.take(20).forEach { rec ->
                            val isSelected = uiState.selectedBaForPhoto?.baId == rec.baId
                            val remoteUploaded = uiState.historyItems.any { h ->
                                (h.baId.equals(rec.baId, ignoreCase = true) ||
                                    (h.toko.equals(rec.toko, ignoreCase = true) && h.tanggal == rec.tanggal)) &&
                                    h.effectiveFotoPdfUrl.isNotBlank()
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) HubBlueSoft else HubSurfaceColor,
                                border = BorderStroke(1.dp, if (isSelected) HubAccent else HubCardBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectRemoteBaForFollowUpPhoto(rec) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = rec.baId,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 12.5.sp,
                                                color = HubAccent
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = if (remoteUploaded) HubStatusSuccessBg else HubStatusWarningBg
                                            ) {
                                                Text(
                                                    text = if (remoteUploaded) "Sudah Upload" else "Belum Upload",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    color = if (remoteUploaded) HubStatusSuccess else HubStatusWarning,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = rec.toko.ifBlank { rec.namaBa },
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp,
                                            color = HubInkPrimary
                                        )
                                        if (rec.tanggal.isNotBlank()) {
                                            Text(
                                                text = "Server BA • ${rec.tanggal}",
                                                fontSize = 11.sp,
                                                color = HubInkMuted
                                            )
                                        }
                                    }
                                    if (isSelected) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Dipilih", tint = HubAccent)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Detail BA Terpilih & Upload Foto Kunjungan + Absensi Per Karyawan
        val selectedBa = uiState.selectedBaForPhoto
        if (selectedBa != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
                border = BorderStroke(1.dp, HubCardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(spec.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)
                ) {
                    Text(
                        text = "2. Upload Foto Kunjungan & Absensi",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = HubInkPrimary
                    )

                    StoreNameBanner(storeName = selectedBa.toko, compact = true)

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = HubBlueSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "No. BA: ${selectedBa.baId}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = HubAccent
                            )
                            Text(
                                text = "Tanggal: ${JamLebihTimeUtils.formatDateIndo(selectedBa.tanggal)} • Tim: ${selectedBa.teamName}",
                                fontSize = 11.5.sp,
                                color = HubInkPrimary
                            )
                            if (selectedBa.karyawan.isNotEmpty()) {
                                Text(
                                    text = "Karyawan BA (${selectedBa.karyawan.size}): " +
                                        selectedBa.karyawan.joinToString(", ") { "${it.nama} (${it.startTime}-${it.endTime})" },
                                    fontSize = 11.sp,
                                    color = HubInkMuted
                                )
                            }
                        }
                    }

                    // Foto Kunjungan / Dokumentasi (Max 3)
                    val uploadedDocTotal = maxOf(uiState.followUpDocPhotos.size, selectedBa.uploadedDocCount).coerceAtMost(3)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Foto Kunjungan ($uploadedDocTotal/3 sudah upload)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = HubInkPrimary,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )
                        if (uiState.followUpDocPhotos.size < 3) {
                            OutlinedButton(
                                onClick = {
                                    addFollowDocLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .minActionHeight()
                                    .testTag("btn_add_followup_doc_photo")
                            ) {
                                Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Tambah Foto", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                        }
                    }

                    HubResponsiveThree(
                        spacing = 8.dp,
                        first = { tileMod ->
                            val existing = uiState.followUpDocPhotos.getOrNull(0)
                            val wasUploadedBefore = 0 < selectedBa.uploadedDocCount
                            JamLebihPhotoTile(
                                title = "Kunjungan 1",
                                subtitle = "Upload Foto",
                                photo = existing,
                                isUploaded = existing != null || wasUploadedBefore,
                                onPickUri = { viewModel.replaceOrSetFollowUpDocPhoto(context, 0, it) },
                                onRemove = { existing?.let { p -> viewModel.removeFollowUpDocPhoto(p.id) } },
                                modifier = tileMod
                            )
                        },
                        second = { tileMod ->
                            val existing = uiState.followUpDocPhotos.getOrNull(1)
                            val wasUploadedBefore = 1 < selectedBa.uploadedDocCount
                            JamLebihPhotoTile(
                                title = "Kunjungan 2",
                                subtitle = "Upload Foto",
                                photo = existing,
                                isUploaded = existing != null || wasUploadedBefore,
                                onPickUri = { viewModel.replaceOrSetFollowUpDocPhoto(context, 1, it) },
                                onRemove = { existing?.let { p -> viewModel.removeFollowUpDocPhoto(p.id) } },
                                modifier = tileMod
                            )
                        },
                        third = { tileMod ->
                            val existing = uiState.followUpDocPhotos.getOrNull(2)
                            val wasUploadedBefore = 2 < selectedBa.uploadedDocCount
                            JamLebihPhotoTile(
                                title = "Kunjungan 3",
                                subtitle = "Upload Foto",
                                photo = existing,
                                isUploaded = existing != null || wasUploadedBefore,
                                onPickUri = { viewModel.replaceOrSetFollowUpDocPhoto(context, 2, it) },
                                onRemove = { existing?.let { p -> viewModel.removeFollowUpDocPhoto(p.id) } },
                                modifier = tileMod
                            )
                        }
                    )

                    HorizontalDivider(color = HubCardBorder)

                    // Foto Absensi Per Karyawan yang ada di list (baik dari BA terpilih maupun seluruh daftar tim/karyawan)
                    Text(
                        text = "Foto Absensi Per Karyawan",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = HubInkPrimary
                    )
                    Text(
                        text = "Foto yang sudah di-upload bertanda hijau ('Ganti Foto') agar mudah membedakan mana yang sudah dan belum di-upload:",
                        fontSize = 11.sp,
                        color = HubInkMuted
                    )

                    // Filter tim & pencarian karyawan untuk absensi menyusul
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = uiState.followUpTeamFilterId == "BA_ONLY" && selectedBa.karyawan.isNotEmpty(),
                            onClick = { viewModel.onFollowUpTeamFilterChanged("BA_ONLY") },
                            enabled = selectedBa.karyawan.isNotEmpty(),
                            label = { Text("Karyawan BA (${selectedBa.karyawan.size})", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HubRoyalBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = uiState.followUpTeamFilterId == "ALL",
                            onClick = { viewModel.onFollowUpTeamFilterChanged("ALL") },
                            label = { Text("Semua (${uiState.employeeEntries.size})", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HubRoyalBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                        uiState.teams.forEach { team ->
                            FilterChip(
                                selected = uiState.followUpTeamFilterId == team.timId,
                                onClick = { viewModel.onFollowUpTeamFilterChanged(team.timId) },
                                label = { Text(team.namaTim, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = HubRoyalBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = uiState.followUpEmployeeSearch,
                        onValueChange = { viewModel.onFollowUpEmployeeSearchChanged(it) },
                        placeholder = { Text("Cari nama / NIP karyawan untuk absensi...", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(17.dp)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .pdaScannerEnter { focusManager.clearFocus() }
                    )

                    val absensiEmployeeList: List<JamLebihEmployeeEntry> = remember(
                        selectedBa,
                        uiState.employeeEntries,
                        uiState.teams,
                        uiState.followUpTeamFilterId,
                        uiState.followUpEmployeeSearch
                    ) {
                        val baseList = when {
                            uiState.followUpTeamFilterId == "BA_ONLY" && selectedBa.karyawan.isNotEmpty() -> {
                                selectedBa.karyawan
                            }
                            uiState.followUpTeamFilterId != "ALL" && uiState.followUpTeamFilterId != "BA_ONLY" -> {
                                val tObj = uiState.teams.firstOrNull { it.timId == uiState.followUpTeamFilterId }
                                val teamEmps = JamLebihTeamMatcher.filterEmployeesForTeam(
                                    allEmployees = uiState.employeeEntries,
                                    selectedTeam = tObj,
                                    allTeams = uiState.teams,
                                    includeAlreadySelected = false
                                )
                                val mergedMap = linkedMapOf<String, JamLebihEmployeeEntry>()
                                selectedBa.karyawan.forEach { mergedMap["${it.nip}|${it.nama}"] = it }
                                teamEmps.forEach {
                                    val k = "${it.nip}|${it.nama}"
                                    if (!mergedMap.containsKey(k)) mergedMap[k] = it
                                }
                                mergedMap.values.toList()
                            }
                            else -> {
                                val mergedMap = linkedMapOf<String, JamLebihEmployeeEntry>()
                                selectedBa.karyawan.forEach { mergedMap["${it.nip}|${it.nama}"] = it }
                                uiState.employeeEntries.forEach {
                                    val k = "${it.nip}|${it.nama}"
                                    if (!mergedMap.containsKey(k)) mergedMap[k] = it
                                }
                                mergedMap.values.toList()
                            }
                        }

                        val q = uiState.followUpEmployeeSearch.trim()
                        if (q.isBlank()) baseList
                        else baseList.filter {
                            it.nama.contains(q, ignoreCase = true) ||
                                it.nip.contains(q, ignoreCase = true) ||
                                it.jabatan.contains(q, ignoreCase = true)
                        }
                    }

                    if (absensiEmployeeList.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = HubCanvasBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Daftar karyawan kosong. Ketuk tombol Muat Ulang di kanan atas untuk menyinkronkan master karyawan.",
                                fontSize = 12.sp,
                                color = HubInkMuted,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        val uploadedAbsCount = absensiEmployeeList.count { emp ->
                            val key = "${emp.nip}|${emp.nama}"
                            uiState.followUpAbsensiPhotos.containsKey(key) || selectedBa.isEmployeePhotoUploaded(emp)
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = HubBlueSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Status Absensi: $uploadedAbsCount dari ${absensiEmployeeList.size} karyawan sudah ada foto",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = HubAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }

                        absensiEmployeeList.chunked(if (spec.isNarrowWidth) 1 else 2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { emp ->
                                    val key = "${emp.nip}|${emp.nama}"
                                    val currentPhoto = uiState.followUpAbsensiPhotos[key]
                                    val wasUploadedBefore = selectedBa.isEmployeePhotoUploaded(emp)
                                    JamLebihPhotoTile(
                                        title = emp.nama,
                                        subtitle = if (emp.nip.isNotBlank()) "Upload • ${emp.nip}" else "Upload Foto",
                                        photo = currentPhoto,
                                        isUploaded = currentPhoto != null || wasUploadedBefore,
                                        onPickUri = { viewModel.setFollowUpAbsensiPhoto(context, key, emp, it) },
                                        onRemove = { viewModel.clearFollowUpAbsensiPhoto(key) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1 && !spec.isNarrowWidth) Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Button(
                        onClick = { viewModel.submitFollowUpPhotos() },
                        enabled = !uiState.isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = HubRoyalBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("btn_upload_foto_menyusul")
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Mengupload Foto ke Server...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Upload Foto Kunjungan & Sinkronkan BA",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun JamLebihHistoryTab(
    uiState: JamLebihUiState,
    viewModel: JamLebihViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current
    val q = uiState.historySearchQuery.trim()

    val pendingLocal = remember(uiState.savedBas, q) {
        uiState.savedBas
            .filter { !it.photosUploaded }
            .filter {
                q.isBlank() ||
                    it.baId.contains(q, ignoreCase = true) ||
                    it.toko.contains(q, ignoreCase = true) ||
                    it.teamName.contains(q, ignoreCase = true)
            }
    }

    val filteredHistory = remember(uiState.historyItems, q) {
        uiState.historyItems.filter {
            q.isBlank() ||
                it.toko.contains(q, ignoreCase = true) ||
                it.baId.contains(q, ignoreCase = true) ||
                it.team.contains(q, ignoreCase = true) ||
                it.karyawanSummary.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = spec.screenPadding, vertical = spec.itemSpacing)
            .testTag("jam_lebih_history_tab")
    ) {
        OutlinedTextField(
            value = uiState.historySearchQuery,
            onValueChange = { viewModel.onHistorySearchChanged(it) },
            placeholder = { Text("Cari toko, no. BA, tim, atau karyawan...", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = HubInkMuted) },
            trailingIcon = {
                if (uiState.historySearchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onHistorySearchChanged("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Bersihkan")
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = HubSurfaceColor,
                unfocusedContainerColor = HubSurfaceColor,
                focusedBorderColor = HubAccent,
                unfocusedBorderColor = HubCardBorder,
                focusedTextColor = HubInkPrimary,
                unfocusedTextColor = HubInkPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .pdaScannerEnter { focusManager.clearFocus() }
        )

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (pendingLocal.isNotEmpty()) {
                item {
                    Text(
                        text = "MENUNGGU UPLOAD FOTO (${pendingLocal.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = HubStatusWarning,
                        letterSpacing = 0.8.sp
                    )
                }
                items(pendingLocal, key = { "pending_${it.baId}" }) { ba ->
                    PendingPhotoBaCard(
                        ba = ba,
                        onUploadPhotoClick = { viewModel.jumpToUploadPhotoForBa(ba) },
                        onPrintBaClick = { viewModel.openPdfFromSavedBa(context, ba) },
                        onDeleteClick = { viewModel.deleteSavedBa(ba.baId) }
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RIWAYAT TERKIRIM (${filteredHistory.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = HubInkMuted,
                        letterSpacing = 0.8.sp
                    )
                    if (uiState.isLoadingHistory) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = HubAccent)
                    }
                }
            }

            if (filteredHistory.isEmpty() && !uiState.isLoadingHistory) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = HubSurfaceColor,
                        border = BorderStroke(1.dp, HubCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Belum ada riwayat jam lebih dari server.",
                            fontSize = 13.sp,
                            color = HubInkMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else {
                items(filteredHistory, key = { "hist_${it.submissionId}_${it.timestamp}" }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
                        border = BorderStroke(1.dp, HubCardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(spec.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StoreNameBanner(
                                storeName = item.toko,
                                compact = true,
                                trailingContent = {
                                    Surface(shape = RoundedCornerShape(6.dp), color = HubStatusSuccessBg) {
                                        Text(
                                            text = "Selesai",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = HubStatusSuccess,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${item.tanggal} • ${item.team}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = HubInkPrimary,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp)
                                )
                                if (item.totalJam.isNotBlank()) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = HubBlueSoft) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Default.Schedule, contentDescription = null, tint = HubAccent, modifier = Modifier.size(12.dp))
                                            Text(
                                                text = item.totalJam,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = HubAccent,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }

                            if (item.baId.isNotBlank()) {
                                Text(
                                    text = "No. BA: ${item.baId}",
                                    fontSize = 11.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = HubAccent
                                )
                            }

                            if (item.karyawanSummary.isNotBlank()) {
                                Text(
                                    text = item.karyawanSummary,
                                    fontSize = 11.5.sp,
                                    color = HubInkMuted
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.openPdfFromHistory(context, item, "ba") },
                                    colors = ButtonDefaults.buttonColors(containerColor = HubRoyalBlue),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minActionHeight()
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("PDF BA", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.openPdfFromHistory(context, item, "foto") },
                                    border = BorderStroke(1.dp, HubAccent.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minActionHeight()
                                ) {
                                    Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(15.dp), tint = HubAccent)
                                    Spacer(Modifier.width(5.dp))
                                    Text("PDF Foto", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = HubAccent)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PendingPhotoBaCard(
    ba: SavedBaJamLebih,
    onUploadPhotoClick: () -> Unit,
    onPrintBaClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val spec = LocalHubViewportSpec.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
        border = BorderStroke(1.dp, HubStatusWarning.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(spec.cardPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StoreNameBanner(
                storeName = ba.toko,
                compact = true,
                trailingContent = {
                    Surface(shape = RoundedCornerShape(6.dp), color = HubStatusWarningBg) {
                        Text(
                            text = "Menunggu Foto",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = HubStatusWarning,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            )
            Text(
                text = "No. BA: ${ba.baId}",
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                color = HubAccent
            )
            Text(
                text = "${JamLebihTimeUtils.formatDateIndo(ba.tanggal)} • ${ba.teamName} • ${ba.karyawan.size} karyawan (${ba.totalJamLabel})",
                fontSize = 11.5.sp,
                color = HubInkMuted
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onUploadPhotoClick,
                    colors = ButtonDefaults.buttonColors(containerColor = HubRoyalBlue),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minActionHeight()
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Upload Foto", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onPrintBaClick,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, HubAccent.copy(alpha = 0.5f)),
                    modifier = Modifier.minActionHeight()
                ) {
                    Icon(Icons.Default.Print, contentDescription = "Cetak BA", tint = HubAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Cetak", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HubAccent)
                }
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus Draft", tint = HubStatusError)
                }
            }
        }
    }
}
