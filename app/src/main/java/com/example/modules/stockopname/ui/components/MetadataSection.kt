package com.example.modules.stockopname.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.stockopname.ui.StockOpnameUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetadataSection(
    uiState: StockOpnameUiState,
    onOpenDatePicker: () -> Unit,
    onTokoChanged: (String) -> Unit,
    tokoExpanded: Boolean,
    onTokoExpandedChange: (Boolean) -> Unit,
    onTimTokoChanged: (String) -> Unit,
    onTimICChanged: (String) -> Unit,
    onSpvHadirChanged: (Boolean) -> Unit,
    onKeteranganSpvChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Tanggal
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tanggal",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = Color.Black,
                modifier = Modifier.width(130.dp)
            )
            Text(text = ": ", color = Color.Black)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onOpenDatePicker() }
                    .background(Color(0xFFF1F5F9))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("date_picker_button"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = "Pilih Tanggal",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = uiState.tanggal,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.Black
                )
            }
        }

        // BOS-TOKO
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "BOS-TOKO",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = Color.Black,
                modifier = Modifier.width(130.dp)
            )
            Text(text = ": ", color = Color.Black)
            ExposedDropdownMenuBox(
                expanded = tokoExpanded,
                onExpandedChange = onTokoExpandedChange,
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = uiState.toko,
                    onValueChange = {
                        onTokoChanged(it)
                        onTokoExpandedChange(true)
                    },
                    placeholder = { Text("Ketik / pilih toko...", fontSize = 13.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                        .testTag("input_toko"),
                    singleLine = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = tokoExpanded) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color(0xFFCCCCCC)
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                val suggestions = remember(uiState.tokoList, uiState.toko) {
                    if (uiState.toko.isBlank()) uiState.tokoList
                    else uiState.tokoList.filter { it.contains(uiState.toko, ignoreCase = true) }
                }

                if (suggestions.isNotEmpty()) {
                    ExposedDropdownMenu(
                        expanded = tokoExpanded,
                        onDismissRequest = { onTokoExpandedChange(false) }
                    ) {
                        suggestions.take(8).forEach { suggestion ->
                            DropdownMenuItem(
                                text = { Text(suggestion, fontSize = 13.sp) },
                                onClick = {
                                    onTokoChanged(suggestion)
                                    onTokoExpandedChange(false)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Jumlah Tim Toko
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Jumlah Tim Toko",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = Color.Black,
                modifier = Modifier.width(130.dp)
            )
            Text(text = ": ", color = Color.Black)
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = uiState.timToko,
                    onValueChange = onTimTokoChanged,
                    placeholder = { Text("0", fontSize = 13.sp) },
                    modifier = Modifier
                        .width(80.dp)
                        .testTag("input_tim_toko"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
                if (uiState.timToko.isNotBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "orang", color = Color.Black, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // Jumlah Tim IC
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Jumlah Tim IC",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = Color.Black,
                modifier = Modifier.width(130.dp)
            )
            Text(text = ": ", color = Color.Black)
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = uiState.timIC,
                    onValueChange = onTimICChanged,
                    placeholder = { Text("0", fontSize = 13.sp) },
                    modifier = Modifier
                        .width(80.dp)
                        .testTag("input_tim_ic"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
                if (uiState.timIC.isNotBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "orang", color = Color.Black, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // Kehadiran SPV Area
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kehadiran SPV Area",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = Color.Black,
                    modifier = Modifier.width(130.dp)
                )
                Text(text = ": ", color = Color.Black)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onSpvHadirChanged(!uiState.isSpvHadir) }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Checkbox(
                        checked = uiState.isSpvHadir,
                        onCheckedChange = { onSpvHadirChanged(it) },
                        modifier = Modifier.testTag("checkbox_spv_area"),
                        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                    )
                    Text(
                        text = if (uiState.isSpvHadir) "Hadir" else "Tidak Hadir",
                        fontWeight = if (uiState.isSpvHadir) FontWeight.Bold else FontWeight.Normal,
                        color = if (uiState.isSpvHadir) Color(0xFF2E7D32) else Color(0xFFC62828),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            AnimatedVisibility(visible = !uiState.isSpvHadir) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 140.dp, top = 4.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.keteranganSpv,
                        onValueChange = onKeteranganSpvChanged,
                        placeholder = { Text("Ketik alasan tidak hadir...", fontStyle = FontStyle.Italic, fontSize = 12.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_keterangan_spv"),
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFC62828),
                            fontStyle = FontStyle.Italic
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFC62828),
                            unfocusedBorderColor = Color(0xFFE57373)
                        )
                    )
                }
            }
        }
    }
}
