package com.example.modules.stockopname.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.pi.data.model.DefaultData
import com.example.modules.piglobal.util.NumericOutlinedTextField
import com.example.modules.stockopname.ui.StockOpnameUiState
import com.example.ui.components.PickerStoreItem
import com.example.ui.components.SharedStorePickerDialog
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubStatusError
import com.example.ui.theme.HubStatusSuccess
import com.example.ui.theme.HubSubtleBg
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaFormFieldOrder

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
    onRefreshToko: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Tanggal
        if (spec.isNarrowWidth) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Tanggal",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = HubInkPrimary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minActionHeight()
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onOpenDatePicker() }
                        .background(HubSubtleBg)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("date_picker_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Pilih Tanggal",
                        tint = HubAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = uiState.tanggal,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = HubInkPrimary
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tanggal",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = HubInkPrimary,
                    modifier = Modifier.width(130.dp)
                )
                Text(text = ": ", color = HubInkPrimary)
                Row(
                    modifier = Modifier
                        .minActionHeight()
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onOpenDatePicker() }
                        .background(HubSubtleBg)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("date_picker_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Pilih Tanggal",
                        tint = HubAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = uiState.tanggal,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = HubInkPrimary
                    )
                }
            }
        }

        // BOS-TOKO (Dialog Pencarian Toko seperti BA Sebelum PI)
        val pickerStores = remember(uiState.tokoList) {
            uiState.tokoList.mapNotNull { raw ->
                val info = DefaultData.formatCompleteStoreInfo(raw, null) ?: return@mapNotNull null
                PickerStoreItem(
                    namaToko = info.namaToko,
                    kodeToko = info.kodeToko
                )
            }
        }

        @Composable
        fun TokoFieldBox(fieldModifier: Modifier) {
            Box(modifier = fieldModifier) {
                OutlinedTextField(
                    value = uiState.toko,
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text("Ketuk / pilih toko...", fontSize = 13.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_toko"),
                    singleLine = true,
                    trailingIcon = {
                        IconButton(
                            onClick = { onTokoExpandedChange(true) },
                            modifier = Modifier.testTag("btn_open_store_picker_setelah_pi")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Pilih dari semua toko"
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = HubInkPrimary,
                        unfocusedTextColor = HubInkPrimary,
                        focusedBorderColor = HubAccent,
                        unfocusedBorderColor = HubCardBorder
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { onTokoExpandedChange(true) }
                )
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            if (spec.isNarrowWidth) {
                Text(
                    text = "BOS-TOKO",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = HubInkPrimary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                TokoFieldBox(Modifier.fillMaxWidth())
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "BOS-TOKO",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = HubInkPrimary,
                        modifier = Modifier.width(130.dp)
                    )
                    Text(text = ": ", color = HubInkPrimary)
                    TokoFieldBox(Modifier.weight(1f))
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = if (spec.isNarrowWidth) 0.dp else 136.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = { onTokoExpandedChange(true) },
                    modifier = Modifier
                        .minActionHeight()
                        .testTag("btn_browse_all_stores_setelah_pi")
                ) {
                    Text(
                        text = "Pilih dari Daftar (${pickerStores.size})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (tokoExpanded) {
            SharedStorePickerDialog(
                title = "Pilih Toko Pelaksanaan PI",
                stores = pickerStores,
                currentStore = uiState.toko,
                isLoading = uiState.isLoadingStores,
                onRefresh = onRefreshToko,
                onSelect = { selected ->
                    onTokoChanged(selected.namaToko)
                    onTokoExpandedChange(false)
                },
                onDismiss = { onTokoExpandedChange(false) },
                dialogTestTag = "dialog_ba_setelah_pi_store_picker"
            )
        }

        // Jumlah Tim Toko
        if (spec.isNarrowWidth) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Jumlah Tim Toko",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = HubInkPrimary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NumericOutlinedTextField(
                        value = uiState.timToko,
                        onValueChange = onTimTokoChanged,
                        separator = null,
                        maxDigits = 4,
                        imeAction = ImeAction.Next,
                        placeholder = { Text("0", fontSize = 13.sp) },
                        modifier = Modifier
                            .width(100.dp)
                            .testTag("input_tim_toko"),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = HubInkPrimary,
                            unfocusedTextColor = HubInkPrimary,
                            focusedBorderColor = HubAccent,
                            unfocusedBorderColor = HubCardBorder
                        )
                    )
                    if (uiState.timToko.isNotBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "orang", color = HubInkPrimary, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Jumlah Tim Toko",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = HubInkPrimary,
                    modifier = Modifier.width(130.dp)
                )
                Text(text = ": ", color = HubInkPrimary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NumericOutlinedTextField(
                        value = uiState.timToko,
                        onValueChange = onTimTokoChanged,
                        separator = null,
                        maxDigits = 4,
                        imeAction = ImeAction.Next,
                        placeholder = { Text("0", fontSize = 13.sp) },
                        modifier = Modifier
                            .width(80.dp)
                            .testTag("input_tim_toko"),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = HubInkPrimary,
                            unfocusedTextColor = HubInkPrimary,
                            focusedBorderColor = HubAccent,
                            unfocusedBorderColor = HubCardBorder
                        )
                    )
                    if (uiState.timToko.isNotBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "orang", color = HubInkPrimary, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Jumlah Tim IC
        if (spec.isNarrowWidth) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Jumlah Tim IC",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = HubInkPrimary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NumericOutlinedTextField(
                        value = uiState.timIC,
                        onValueChange = onTimICChanged,
                        separator = null,
                        maxDigits = 4,
                        imeAction = ImeAction.Next,
                        placeholder = { Text("0", fontSize = 13.sp) },
                        modifier = Modifier
                            .width(100.dp)
                            .testTag("input_tim_ic"),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = HubInkPrimary,
                            unfocusedTextColor = HubInkPrimary,
                            focusedBorderColor = HubAccent,
                            unfocusedBorderColor = HubCardBorder
                        )
                    )
                    if (uiState.timIC.isNotBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "orang", color = HubInkPrimary, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Jumlah Tim IC",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = HubInkPrimary,
                    modifier = Modifier.width(130.dp)
                )
                Text(text = ": ", color = HubInkPrimary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NumericOutlinedTextField(
                        value = uiState.timIC,
                        onValueChange = onTimICChanged,
                        separator = null,
                        maxDigits = 4,
                        imeAction = ImeAction.Next,
                        placeholder = { Text("0", fontSize = 13.sp) },
                        modifier = Modifier
                            .width(80.dp)
                            .testTag("input_tim_ic"),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = HubInkPrimary,
                            unfocusedTextColor = HubInkPrimary,
                            focusedBorderColor = HubAccent,
                            unfocusedBorderColor = HubCardBorder
                        )
                    )
                    if (uiState.timIC.isNotBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "orang", color = HubInkPrimary, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Kehadiran SPV Area
        Column(modifier = Modifier.fillMaxWidth()) {
            if (spec.isNarrowWidth) {
                Text(
                    text = "Kehadiran SPV Area",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = HubInkPrimary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minActionHeight()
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
                        color = if (uiState.isSpvHadir) HubStatusSuccess else HubStatusError,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kehadiran SPV Area",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = HubInkPrimary,
                        modifier = Modifier.width(130.dp)
                    )
                    Text(text = ": ", color = HubInkPrimary)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .minActionHeight()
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
                            color = if (uiState.isSpvHadir) HubStatusSuccess else HubStatusError,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            AnimatedVisibility(visible = !uiState.isSpvHadir) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = if (spec.isNarrowWidth) 0.dp else 140.dp, top = 4.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.keteranganSpv,
                        onValueChange = onKeteranganSpvChanged,
                        placeholder = { Text("Ketik alasan tidak hadir...", fontStyle = FontStyle.Italic, fontSize = 12.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .pdaFormFieldOrder(focusManager, moveNextOnEnter = true)
                            .testTag("input_keterangan_spv"),
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            color = HubStatusError,
                            fontStyle = FontStyle.Italic
                        ),
                        singleLine = true,
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = HubStatusError,
                            unfocusedTextColor = HubStatusError,
                            focusedBorderColor = HubStatusError,
                            unfocusedBorderColor = HubStatusError.copy(alpha = 0.5f)
                        )
                    )
                }
            }
        }
    }
}
