package com.example.modules.pi.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.pi.data.model.ChecklistItem
import com.example.modules.pi.util.ImageUtils
import com.example.modules.piglobal.util.NumericOutlinedTextField
import com.example.ui.theme.HubBlueContainer
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubResponsivePair
import com.example.ui.theme.HubStatusError
import com.example.ui.theme.HubStatusErrorBg
import com.example.ui.theme.HubStatusSuccess
import com.example.ui.theme.HubStatusSuccessBg
import com.example.ui.theme.HubStatusWarning
import com.example.ui.theme.HubStatusWarningBg
import com.example.ui.theme.HubSurfaceColor
import com.example.ui.theme.LocalHubDarkTheme
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaFormFieldOrder

val BannerEditBg: Color
    @Composable get() = HubStatusWarningBg
val BannerEditBorder: Color
    @Composable get() = HubStatusWarning.copy(alpha = 0.55f)
val HeaderTableBlue: Color
    @Composable get() = if (LocalHubDarkTheme.current) HubBlueContainer else Color(0xFFD9E1F2)
val PinkSelisih: Color
    @Composable get() = HubStatusErrorBg
val PinkSelisihBorder: Color
    @Composable get() = HubStatusError.copy(alpha = 0.5f)
val RewardGreen: Color
    @Composable get() = HubStatusSuccessBg
val RewardGreenBorder: Color
    @Composable get() = HubStatusSuccess.copy(alpha = 0.5f)
val RewardGreenText: Color
    @Composable get() = HubStatusSuccess

@Composable
fun EditModeBanner(
    idPi: String,
    onExitEditMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("edit_mode_banner"),
        color = BannerEditBg,
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BannerEditBorder)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MODE EDIT RIWAYAT",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = HubStatusWarning
                )
                Text(
                    text = "Memperbarui ID: $idPi",
                    fontSize = 11.sp,
                    color = HubInkPrimary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
                onClick = onExitEditMode,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .minActionHeight()
                    .testTag("btn_keluar_edit")
            ) {
                Text("Berita Acara Baru", fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun CurrencyInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isReadOnly: Boolean = false,
    isHighlight: Boolean = false,
    isReward: Boolean = false,
    subtitle: String? = null,
    testTag: String = ""
) {
    val bg = when {
        isHighlight -> PinkSelisih
        isReward -> RewardGreen
        else -> HubSurfaceColor
    }

    Column(modifier = modifier.fillMaxWidth()) {
        NumericOutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            separator = '.',
            readOnly = isReadOnly,
            label = { Text(label, fontSize = 12.sp) },
            prefix = { Text("Rp ", fontWeight = FontWeight.SemiBold, fontSize = 13.sp) },
            modifier = Modifier
                .fillMaxWidth()
                .background(bg, RoundedCornerShape(8.dp))
                .testTag(testTag)
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                fontSize = 10.5.sp,
                color = if (isReward) RewardGreenText else HubInkMuted,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistCardItem(
    item: ChecklistItem,
    onUpdate: (ChecklistItem) -> Unit,
    modifier: Modifier = Modifier,
    allowEditAll: Boolean = false
) {
    if (item.kind == "section") {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            color = HeaderTableBlue,
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(
                text = item.uraian,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = HubInkPrimary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
        return
    }

    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(if (spec.isCompactPda) 8.dp else 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = item.no,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item.uraian,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (item.dueDate.isNotBlank()) {
                    Text(
                        text = "Due: ${item.dueDate}",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
                if (item.target.isNotBlank()) {
                    Text(
                        text = "Target: ${item.target}",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            var keteranganExpanded by remember { mutableStateOf(false) }

            HubResponsivePair(
                modifier = Modifier.fillMaxWidth(),
                horizontalSpacing = 8.dp,
                verticalSpacing = 8.dp,
                firstWeight = 1f,
                secondWeight = 1.2f,
                first = { itemMod ->
                    OutlinedTextField(
                        value = item.realisasi,
                        onValueChange = { onUpdate(item.copy(realisasi = it)) },
                        label = { Text("Realisasi (%)", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                        placeholder = { Text("Isi %", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline) },
                        modifier = itemMod.pdaFormFieldOrder(focusManager, moveNextOnEnter = true),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Next) }
                        )
                    )
                },
                second = { itemMod ->
                    ExposedDropdownMenuBox(
                        expanded = keteranganExpanded,
                        onExpandedChange = { keteranganExpanded = it },
                        modifier = itemMod
                    ) {
                    OutlinedTextField(
                        value = if (item.keterangan.isBlank()) "Pilih..." else item.keterangan,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Keterangan", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = keteranganExpanded) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                            focusedTextColor = when (item.keterangan.lowercase()) {
                                "done" -> HubStatusSuccess
                                "tidak" -> HubStatusError
                                else -> HubInkPrimary
                            },
                            unfocusedTextColor = when (item.keterangan.lowercase()) {
                                "done" -> HubStatusSuccess
                                "tidak" -> HubStatusError
                                else -> if (item.keterangan.isBlank()) HubInkMuted else HubInkPrimary
                            }
                        ),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        singleLine = true
                    )
                    ExposedDropdownMenu(
                        expanded = keteranganExpanded,
                        onDismissRequest = { keteranganExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Done",
                                    fontWeight = FontWeight.Bold,
                                    color = HubStatusSuccess
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = HubStatusSuccess
                                )
                            },
                            onClick = {
                                onUpdate(item.copy(keterangan = "Done"))
                                keteranganExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Tidak",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Cancel,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                onUpdate(item.copy(keterangan = "Tidak"))
                                keteranganExpanded = false
                            }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Kosongkan (-)", color = MaterialTheme.colorScheme.outline) },
                            onClick = {
                                onUpdate(item.copy(keterangan = ""))
                                keteranganExpanded = false
                            }
                        )
                    }
                }
                }
            )
            // Quick preset chips for Realisasi percentage
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Preset:",
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.outline
                )
                listOf("100%", "90%", "80%", "0%").forEach { preset ->
                    val isSelected = item.realisasi.equals(preset, ignoreCase = true)
                    Surface(
                        modifier = Modifier
                            .clickable {
                                if (isSelected) {
                                    onUpdate(item.copy(realisasi = ""))
                                } else {
                                    onUpdate(item.copy(realisasi = preset))
                                }
                            },
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = preset,
                            fontSize = 9.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                if (item.realisasi.isNotBlank()) {
                    Text(
                        text = "Reset",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .clickable { onUpdate(item.copy(realisasi = "")) }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PhotoSlotCard(
    title: String,
    base64Data: String,
    onPhotoSelected: (Uri) -> Unit,
    onClearPhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalHubViewportSpec.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPhotoSelected(uri)
    }

    val bitmap = remember(base64Data, spec.isLowRamDevice) {
        ImageUtils.decodeSampledBase64Bitmap(
            base64Data = base64Data,
            maxDim = if (spec.isLowRamDevice) 360 else 480
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(if (spec.isCompactPda) 140.dp else 180.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(10.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = onClearPhoto,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Hapus foto",
                        tint = Color.White
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AddAPhoto,
                        contentDescription = "Pilih Foto",
                        modifier = Modifier.size(36.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Ketuk untuk upload",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
            Surface(
                color = Color.Black.copy(alpha = 0.6f),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 3.dp)
                )
            }
        }
    }
}
