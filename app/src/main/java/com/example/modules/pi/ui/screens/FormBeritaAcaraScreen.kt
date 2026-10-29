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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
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
import com.example.modules.pi.ui.components.RewardGreen
import com.example.modules.pi.ui.components.RewardGreenBorder
import com.example.modules.pi.ui.components.RewardGreenText
import com.example.modules.pi.util.DateUtils
import java.util.Calendar

@Composable
fun FormBeritaAcaraScreen(
    uiState: PiUiState,
    viewModel: PiViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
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
            .padding(16.dp)
            .testTag("form_berita_acara_screen")
    ) {
        if (uiState.isEditMode) {
            EditModeBanner(
                idPi = uiState.idPi,
                onExitEditMode = { viewModel.resetToNewDocument() },
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        // ================= BRAND LOGO IC =================
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("card_pi_brand_logos"),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_template_baru),
                    contentDescription = "Logo Template Idolmart Group",
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(50.dp),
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
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "BERITA ACARA PHYSICAL INVENTORY (PI)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = uiState.namaToko,
                        onValueChange = { viewModel.onNamaTokoChanged(it) },
                        label = { Text("Nama Toko") },
                        leadingIcon = { Icon(Icons.Default.Store, contentDescription = null) },
                        trailingIcon = {
                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                modifier = Modifier.clickable { storeDropdownExpanded = true }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_nama_toko")
                    )

                    DropdownMenu(
                        expanded = storeDropdownExpanded,
                        onDismissRequest = { storeDropdownExpanded = false }
                    ) {
                        uiState.stores.take(40).forEach { store ->
                            DropdownMenuItem(
                                text = { Text(store.namaToko) },
                                onClick = {
                                    viewModel.onNamaTokoChanged(store.namaToko)
                                    storeDropdownExpanded = false
                                }
                            )
                        }
                    }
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.perStart,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Mulai", fontSize = 11.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                showDatePicker(uiState.perStart) {
                                    viewModel.onPeriodeChanged(it, uiState.perEnd)
                                }
                            },
                        enabled = false,
                        colors = androidx.compose.material3.TextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    OutlinedTextField(
                        value = uiState.perEnd,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Selesai", fontSize = 11.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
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

        Spacer(modifier = Modifier.height(16.dp))

        // ================= I. HASIL PI GLOBAL =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Surface(
                    color = HeaderTableBlue,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "I. HASIL PI GLOBAL",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.Black,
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

                CurrencyInputField(
                    label = "3. Omset periode",
                    value = uiState.omset,
                    onValueChange = { viewModel.onOmsetChanged(it) },
                    testTag = "input_omset"
                )

                Spacer(modifier = Modifier.height(8.dp))

                CurrencyInputField(
                    label = "4. BTK 0.35% (Otomatis)",
                    value = uiState.btk,
                    onValueChange = {},
                    isReadOnly = true,
                    subtitle = "Dihitung otomatis: Omset x 0.35%",
                    testTag = "input_btk"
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
                            text = "5. Selisih stok sistem vs hasil PI (+/-)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF880E4F)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Rp ${uiState.selisih}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFB71C1C)
                        )
                        Text(
                            text = "Rumus: Realisasi Stok Fisik - Realisasi Stok System",
                            fontSize = 10.sp,
                            color = Color(0xFF880E4F)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, RewardGreenBorder, RoundedCornerShape(8.dp)),
                    color = RewardGreen,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "6. Total PBH/Reward (Otomatis)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = RewardGreenText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Rp ${uiState.totalPbhReward}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RewardGreenText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Rumus: BTK 0.35% + Selisih (Jika selisih > 0, nilainya Rp 0)",
                            fontSize = 10.sp,
                            color = RewardGreenText
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ================= II. CEKLIST SEBELUM PI =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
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

        Spacer(modifier = Modifier.height(16.dp))

        // ================= III. CEKLIST SAAT PI =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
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

        Spacer(modifier = Modifier.height(16.dp))

        // ================= CATATAN =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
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
                        .testTag("input_catatan"),
                    minLines = 3,
                    maxLines = 6
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ================= TANDA TANGAN =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = DateUtils.getCityDateFormatted(dateStr = uiState.tglPi),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.End)
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("Mengetahui,", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        Text("SPV Area", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(28.dp))
                        Text("(.......................)", fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("Dibuat:", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        Text("Kepala Toko", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(28.dp))
                        Text("(.......................)", fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("", fontSize = 11.sp)
                        Text("Leader PI", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(28.dp))
                        Text("(.......................)", fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ================= LAPORAN STOK TOKO (DATA SPREADSHEET) =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Surface(
                    color = HeaderTableBlue,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "LAPORAN STOK TOKO (Data untuk Spreadsheet)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = uiState.repNamaToko,
                    onValueChange = { viewModel.onRepNamaTokoChanged(it) },
                    label = { Text("Nama Toko") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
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
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ================= DOKUMENTASI FOTO =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PhotoSlotCard(
                        title = "Buffer Foto 1",
                        base64Data = uiState.imgBuffer1Base64,
                        onPhotoSelected = { uri -> viewModel.setPhotoUri("buffer1", uri, context) },
                        onClearPhoto = { viewModel.clearPhoto("buffer1") },
                        modifier = Modifier.weight(1f)
                    )
                    PhotoSlotCard(
                        title = "Buffer Foto 2",
                        base64Data = uiState.imgBuffer2Base64,
                        onPhotoSelected = { uri -> viewModel.setPhotoUri("buffer2", uri, context) },
                        onClearPhoto = { viewModel.clearPhoto("buffer2") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "STOK DISPLAY TOKO",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PhotoSlotCard(
                        title = "Display Foto 1",
                        base64Data = uiState.imgDisplay1Base64,
                        onPhotoSelected = { uri -> viewModel.setPhotoUri("display1", uri, context) },
                        onClearPhoto = { viewModel.clearPhoto("display1") },
                        modifier = Modifier.weight(1f)
                    )
                    PhotoSlotCard(
                        title = "Display Foto 2",
                        base64Data = uiState.imgDisplay2Base64,
                        onPhotoSelected = { uri -> viewModel.setPhotoUri("display2", uri, context) },
                        onClearPhoto = { viewModel.clearPhoto("display2") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ================= TOMBOL CETAK & SIMPAN =================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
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
