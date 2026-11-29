package com.example.modules.pi.ui.screens

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Store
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.modules.pi.ui.PiUiState
import com.example.modules.pi.ui.PiViewModel
import com.example.modules.pi.ui.components.ChecklistCardItem
import com.example.modules.pi.ui.components.CurrencyInputField
import com.example.modules.pi.ui.components.EditModeBanner
import com.example.modules.pi.ui.components.HeaderTableBlue
import com.example.modules.pi.ui.components.PhotoSlotCard
import com.example.modules.pi.ui.components.PinkSelisih
import com.example.modules.pi.ui.components.PinkSelisihBorder
import com.example.modules.pi.util.DateUtils
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubResponsivePair
import com.example.ui.theme.HubResponsiveThree
import com.example.ui.theme.HubStatusError
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.hubAdaptiveDialogWidth
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaFormFieldOrder
import com.example.ui.theme.pdaScannerEnter
import java.util.Calendar

@Composable
fun FormBeritaAcaraScreen(
    uiState: PiUiState,
    viewModel: PiViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    var storeDropdownExpanded by remember { mutableStateOf(false) }
    var groupDropdownExpanded by remember { mutableStateOf(false) }
    var expandSebelum by remember { mutableStateOf(true) }
    var expandSaat by remember { mutableStateOf(true) }

    fun showDatePicker(currentDate: String, onDateSelected: (String) -> Unit) {
        val cal = Calendar.getInstance()
        val parts = currentDate.split("-")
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
        modifier = modifier
            .verticalScroll(scrollState)
            .padding(spec.screenPadding)
            .testTag("form_berita_acara_screen")
    ) {
        if (uiState.isEditMode) {
            EditModeBanner(
                idPi = uiState.idPi,
                onExitEditMode = { viewModel.resetToNewDocument() },
                modifier = Modifier.padding(bottom = spec.itemSpacing)
            )
        }

        // ================= BRAND LOGO IC =================
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = spec.itemSpacing)
                .testTag("card_pi_brand_logos"),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spec.cardPadding, vertical = if (spec.isCompactPda) 6.dp else 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_template_baru),
                    contentDescription = "Logo Template Idolmart Group",
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(if (spec.isCompactPda) 38.dp else 50.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }

        // ================= HEADER TOKO & PERIODE =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                Text(
                    text = "BERITA ACARA PHYSICAL INVENTORY (PI)",
                    fontWeight = FontWeight.Bold,
                    fontSize = if (spec.isNarrowWidth) 13.5.sp else 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(spec.itemSpacing))

                val filteredDropdownStores = remember(uiState.stores, uiState.namaToko) {
                    val q = uiState.namaToko.trim()
                    if (q.isBlank()) {
                        uiState.stores
                    } else {
                        uiState.stores.filter {
                            it.namaToko.contains(q, ignoreCase = true) ||
                                (it.kodeToko?.contains(q, ignoreCase = true) == true)
                        }
                    }
                }
                var showStorePickerDialog by remember { mutableStateOf(false) }

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = uiState.namaToko,
                        onValueChange = {
                            viewModel.onNamaTokoChanged(it)
                            if (it.isNotBlank()) {
                                storeDropdownExpanded = true
                            }
                        },
                        label = { Text("Nama Toko (${uiState.stores.size} tersedia)") },
                        placeholder = { Text("Ketik nama/kode atau ketuk daftar toko...") },
                        leadingIcon = { Icon(Icons.Default.Store, contentDescription = null) },
                        trailingIcon = {
                            IconButton(
                                onClick = { showStorePickerDialog = true },
                                modifier = Modifier.testTag("btn_open_store_picker")
                            ) {
                                Icon(
                                    Icons.Default.ArrowDropDown,
                                    contentDescription = "Pilih dari semua toko"
                                )
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = { showStorePickerDialog = true }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .pdaScannerEnter { showStorePickerDialog = true }
                            .testTag("input_nama_toko")
                    )

                    DropdownMenu(
                        expanded = storeDropdownExpanded && filteredDropdownStores.isNotEmpty(),
                        onDismissRequest = { storeDropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.88f)
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Cari di Semua Daftar Toko (${uiState.stores.size} Toko)...",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            },
                            onClick = {
                                storeDropdownExpanded = false
                                showStorePickerDialog = true
                            }
                        )
                        androidx.compose.material3.HorizontalDivider()
                        filteredDropdownStores.take(50).forEach { store ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = store.namaToko,
                                        fontWeight = FontWeight.Medium
                                    )
                                },
                                onClick = {
                                    viewModel.onNamaTokoChanged(store.namaToko)
                                    storeDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${uiState.stores.size} toko aktif tersinkron",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.weight(1f)
                    )
                    androidx.compose.material3.TextButton(
                        onClick = { showStorePickerDialog = true },
                        modifier = Modifier
                            .minActionHeight()
                            .testTag("btn_browse_all_stores")
                    ) {
                        Text(
                            text = "Pilih dari Daftar (${uiState.stores.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (showStorePickerDialog) {
                    PiFullStorePickerDialog(
                        stores = uiState.stores,
                        currentStore = uiState.namaToko,
                        isLoading = uiState.isLoadingStores,
                        onRefresh = { viewModel.loadStores(showAlert = false) },
                        onSelect = { selected ->
                            viewModel.onNamaTokoChanged(selected)
                            showStorePickerDialog = false
                            storeDropdownExpanded = false
                        },
                        onDismiss = { showStorePickerDialog = false }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker(uiState.tglPi) { viewModel.onTglPiChanged(it) } },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = "${DateUtils.formatTanggalIndo(uiState.tglPi)} (${uiState.tglPi})",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tanggal PI") },
                        leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_tanggal_pi"),
                        enabled = false,
                        colors = androidx.compose.material3.TextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledLeadingIconColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Periode PI: ${DateUtils.formatPeriodeIndo(uiState.perStart, uiState.perEnd)}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.outline
                )

                HubResponsivePair(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalSpacing = 8.dp,
                    verticalSpacing = 8.dp,
                    first = { itemMod ->
                        OutlinedTextField(
                            value = uiState.perStart,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Mulai", fontSize = 11.sp) },
                            modifier = itemMod.clickable {
                                showDatePicker(uiState.perStart) {
                                    viewModel.onPeriodeChanged(it, uiState.perEnd)
                                }
                            },
                            enabled = false,
                            colors = androidx.compose.material3.TextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    },
                    second = { itemMod ->
                        OutlinedTextField(
                            value = uiState.perEnd,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Selesai", fontSize = 11.sp) },
                            modifier = itemMod.clickable {
                                showDatePicker(uiState.perEnd) {
                                    viewModel.onPeriodeChanged(uiState.perStart, it)
                                }
                            },
                            enabled = false,
                            colors = androidx.compose.material3.TextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = uiState.groupPi,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Group PI") },
                        trailingIcon = {
                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                modifier = Modifier.clickable { groupDropdownExpanded = true }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { groupDropdownExpanded = true }
                            .testTag("input_group_pi"),
                        enabled = false,
                        colors = androidx.compose.material3.TextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    DropdownMenu(
                        expanded = groupDropdownExpanded,
                        onDismissRequest = { groupDropdownExpanded = false }
                    ) {
                        listOf("IHSAN & ZAENAL", "IHSAN", "ZAENAL").forEach { grp ->
                            DropdownMenuItem(
                                text = { Text(grp) },
                                onClick = {
                                    viewModel.onGroupPiChanged(grp)
                                    groupDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionSpacing))

        // ================= I. HASIL PI GLOBAL =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                Surface(
                    color = HeaderTableBlue,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "I. HASIL PI GLOBAL",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = HubInkPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                CurrencyInputField(
                    label = "1. Realisasi Stok System toko",
                    value = uiState.sistem,
                    onValueChange = { viewModel.onSistemChanged(it) },
                    testTag = "input_stok_sistem"
                )

                Spacer(modifier = Modifier.height(8.dp))

                CurrencyInputField(
                    label = "2. Realisasi Stok Fisik (Hasil PI)",
                    value = uiState.fisik,
                    onValueChange = { viewModel.onFisikChanged(it) },
                    testTag = "input_stok_fisik"
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, PinkSelisihBorder, RoundedCornerShape(8.dp)),
                    color = PinkSelisih,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "3. Selisih stok sistem vs hasil PI (+/-)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = HubStatusError
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Rp ${uiState.selisih}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = HubStatusError
                        )
                        Text(
                            text = "Rumus: Realisasi Stok Fisik - Realisasi Stok System",
                            fontSize = 10.sp,
                            color = HubStatusError.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionSpacing))

        // ================= II. CEKLIST SEBELUM PI =================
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = Color(0xFFFFEB3B),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = uiState.pctSebelum,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color.Black,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "II. CEKLIST SEBELUM PI",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Presentase merumus otomatis dari Realisasi",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    IconButton(onClick = { expandSebelum = !expandSebelum }) {
                        Icon(
                            imageVector = if (expandSebelum) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null
                        )
                    }
                }

                AnimatedVisibility(visible = expandSebelum) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            text = "Edit kolom Realisasi dan Keterangan di bawah untuk memperbarui persentase:",
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        uiState.checklistSebelum.forEachIndexed { index, item ->
                            ChecklistCardItem(
                                item = item,
                                onUpdate = { updated ->
                                    viewModel.updateChecklistItem(isSebelum = true, index = index, updatedItem = updated)
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionSpacing))

        // ================= III. CEKLIST SAAT PI =================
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = Color(0xFFFFEB3B),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = uiState.pctSaat,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color.Black,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "III. CEKLIST SAAT PI",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Presentase merumus otomatis dari Realisasi",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    IconButton(onClick = { expandSaat = !expandSaat }) {
                        Icon(
                            imageVector = if (expandSaat) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null
                        )
                    }
                }

                AnimatedVisibility(visible = expandSaat) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            text = "Edit kolom Realisasi dan Keterangan di bawah untuk memperbarui persentase:",
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        uiState.checklistSaat.forEachIndexed { index, item ->
                            ChecklistCardItem(
                                item = item,
                                onUpdate = { updated ->
                                    viewModel.updateChecklistItem(isSebelum = false, index = index, updatedItem = updated)
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionSpacing))

        // ================= CATATAN =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                Text(
                    text = "Catatan Berita Acara",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = uiState.catatan,
                    onValueChange = { viewModel.onCatatanChanged(it) },
                    placeholder = { Text("Tulis catatan dokumen toko, retur, MKT, LSPB, dll...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager, moveNextOnEnter = false)
                        .testTag("input_catatan"),
                    minLines = 3,
                    maxLines = 6
                )
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionSpacing))

        // ================= TANDA TANGAN =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                Text(
                    text = DateUtils.getCityDateFormatted(dateStr = uiState.tglPi),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.End)
                )
                Spacer(modifier = Modifier.height(12.dp))

                HubResponsiveThree(
                    modifier = Modifier.fillMaxWidth(),
                    spacing = 8.dp,
                    first = { mod ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = mod) {
                            Text("Mengetahui,", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Text("SPV Area", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(if (spec.isCompactPda) 18.dp else 28.dp))
                            Text("(.......................)", fontSize = 11.sp)
                        }
                    },
                    second = { mod ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = mod) {
                            Text("Dibuat:", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Text("Kepala Toko", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(if (spec.isCompactPda) 18.dp else 28.dp))
                            Text("(.......................)", fontSize = 11.sp)
                        }
                    },
                    third = { mod ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = mod) {
                            if (!spec.isNarrowWidth) Text("", fontSize = 11.sp)
                            Text("Leader PI", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(if (spec.isCompactPda) 18.dp else 28.dp))
                            Text("(.......................)", fontSize = 11.sp)
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionSpacing))

        // ================= LAPORAN STOK TOKO (DATA SPREADSHEET) =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                Surface(
                    color = HeaderTableBlue,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "LAPORAN STOK TOKO (Data untuk Spreadsheet)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = HubInkPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = uiState.repNamaToko,
                    onValueChange = { viewModel.onRepNamaTokoChanged(it) },
                    label = { Text("Nama Toko") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager, moveNextOnEnter = true),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) })
                )
                Spacer(modifier = Modifier.height(8.dp))

                CurrencyInputField(
                    label = "Stok System",
                    value = uiState.repStokSystem,
                    onValueChange = { viewModel.onRepStokSystemChanged(it) }
                )
                Spacer(modifier = Modifier.height(8.dp))

                CurrencyInputField(
                    label = "Stok Terdisplay",
                    value = uiState.repStokDisplay,
                    onValueChange = { viewModel.onRepStokDisplayChanged(it) }
                )
                Spacer(modifier = Modifier.height(8.dp))

                CurrencyInputField(
                    label = "Stok Buffer",
                    value = uiState.repStokBuffer,
                    onValueChange = { viewModel.onRepStokBufferChanged(it) }
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = uiState.repPersenBuffer,
                    onValueChange = { viewModel.onRepPersenBufferChanged(it) },
                    label = { Text("% Buffer") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager, moveNextOnEnter = false, onTerminalAction = { focusManager.clearFocus() }),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                )
            }
        }

        Spacer(modifier = Modifier.height(spec.sectionSpacing))

        // ================= DOKUMENTASI FOTO =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                Text(
                    text = "DOKUMENTASI FOTO INVENTORY",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Foto otomatis dikompresi untuk sinkronisasi ke spreadsheet.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "STOK BUFFER TOKO",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                HubResponsivePair(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalSpacing = 10.dp,
                    verticalSpacing = 10.dp,
                    first = { itemMod ->
                        PhotoSlotCard(
                            title = "Buffer Foto 1",
                            base64Data = uiState.imgBuffer1Base64,
                            onPhotoSelected = { uri -> viewModel.setPhotoUri("buffer1", uri, context) },
                            onClearPhoto = { viewModel.clearPhoto("buffer1") },
                            modifier = itemMod
                        )
                    },
                    second = { itemMod ->
                        PhotoSlotCard(
                            title = "Buffer Foto 2",
                            base64Data = uiState.imgBuffer2Base64,
                            onPhotoSelected = { uri -> viewModel.setPhotoUri("buffer2", uri, context) },
                            onClearPhoto = { viewModel.clearPhoto("buffer2") },
                            modifier = itemMod
                        )
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "STOK DISPLAY TOKO",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                HubResponsivePair(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalSpacing = 10.dp,
                    verticalSpacing = 10.dp,
                    first = { itemMod ->
                        PhotoSlotCard(
                            title = "Display Foto 1",
                            base64Data = uiState.imgDisplay1Base64,
                            onPhotoSelected = { uri -> viewModel.setPhotoUri("display1", uri, context) },
                            onClearPhoto = { viewModel.clearPhoto("display1") },
                            modifier = itemMod
                        )
                    },
                    second = { itemMod ->
                        PhotoSlotCard(
                            title = "Display Foto 2",
                            base64Data = uiState.imgDisplay2Base64,
                            onPhotoSelected = { uri -> viewModel.setPhotoUri("display2", uri, context) },
                            onClearPhoto = { viewModel.clearPhoto("display2") },
                            modifier = itemMod
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(if (spec.isCompactPda) 16.dp else 24.dp))

        // ================= TOMBOL CETAK & SIMPAN =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                Text(
                    text = "Cetak Berita Acara & Simpan ke Spreadsheet",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Data otomatis tersimpan ke Google Sheets dan dokumen PDF 1 lembar A4 siap dicetak.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                )

                Button(
                    onClick = { viewModel.generateAndSharePdf(context) },
                    enabled = !uiState.isSubmitting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("btn_cetak_dan_simpan_bawah"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Menyimpan ke Sheets & Menyiapkan PDF...", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Cetak / PDF & Simpan ke Google Sheets",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(90.dp))
    }
}

@Composable
private fun PiFullStorePickerDialog(
    stores: List<com.example.modules.pi.data.model.StoreInfo>,
    currentStore: String,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredStores = remember(stores, searchQuery) {
        val q = searchQuery.trim()
        if (q.isBlank()) {
            stores
        } else {
            stores.filter {
                it.namaToko.contains(q, ignoreCase = true) ||
                    (it.kodeToko?.contains(q, ignoreCase = true) == true)
            }
        }
    }

    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .hubAdaptiveDialogWidth()
                .fillMaxHeight(if (spec.isCompactPda) 0.94f else 0.84f)
                .testTag("dialog_pi_store_picker"),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = if (spec.isCompactPda) 12.dp else 16.dp,
                                vertical = if (spec.isCompactPda) 6.dp else 12.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pilih Toko Pelaksanaan PI",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (spec.isCompactPda) 14.sp else 15.sp
                            )
                            Text(
                                text = "Total ${stores.size} toko aktif • Menampilkan ${filteredStores.size}",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp
                            )
                        }
                        IconButton(
                            onClick = onRefresh,
                            enabled = !isLoading
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = "Muat ulang toko",
                                    tint = Color.White
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Tutup",
                                tint = Color.White
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari kode atau nama toko...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Bersihkan pencarian")
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (filteredStores.size == 1) {
                                onSelect(filteredStores.first().namaToko)
                            } else {
                                focusManager.clearFocus()
                            }
                        }
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(if (spec.isCompactPda) 10.dp else 14.dp)
                        .pdaScannerEnter {
                            if (filteredStores.size == 1) {
                                onSelect(filteredStores.first().namaToko)
                            } else {
                                focusManager.clearFocus()
                            }
                        }
                        .testTag("input_search_store_dialog")
                )

                HorizontalDivider()

                if (filteredStores.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Toko tidak ditemukan untuk \"$searchQuery\"",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                            if (searchQuery.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = { onSelect(searchQuery.trim().uppercase()) },
                                    modifier = Modifier.minActionHeight()
                                ) {
                                    Text("Gunakan \"${searchQuery.trim().uppercase()}\"")
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredStores, key = { "${it.kodeToko}_${it.namaToko}" }) { store ->
                            val isSelected = currentStore.equals(store.namaToko, ignoreCase = true)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minActionHeight()
                                    .clickable { onSelect(store.namaToko) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (!store.kodeToko.isNullOrBlank()) {
                                        Surface(
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = store.kodeToko,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = store.namaToko,
                                        fontSize = 13.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isSelected) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = "Terpilih",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.minActionHeight()
                    ) {
                        Text("Tutup")
                    }
                }
            }
        }
    }
}
