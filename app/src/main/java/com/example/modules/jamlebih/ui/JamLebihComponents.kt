package com.example.modules.jamlebih.ui

import android.app.TimePickerDialog
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.modules.jamlebih.data.JamLebihEmployeeEntry
import com.example.modules.jamlebih.data.JamLebihPhotoDraft
import com.example.modules.jamlebih.data.JamLebihStore
import com.example.modules.jamlebih.data.JamLebihSubmitResult
import com.example.modules.pi.util.ImageUtils
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubBlueSoft
import com.example.ui.theme.HubCanvasBg
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubResponsivePair
import com.example.ui.theme.HubRoyalBlue
import com.example.ui.theme.HubStatusSuccess
import com.example.ui.theme.HubStatusSuccessBg
import com.example.ui.theme.HubStatusWarning
import com.example.ui.theme.HubStatusWarningBg
import com.example.ui.theme.HubSurfaceColor
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.hubAdaptiveDialogWidth
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaFormFieldOrder

@Composable
fun JamLebihStorePickerDialog(
    stores: List<JamLebihStore>,
    currentStore: String,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onSelect: (JamLebihStore) -> Unit,
    onDismiss: () -> Unit
) {
    val pickerStores = remember(stores) {
        stores.map { st ->
            com.example.ui.components.PickerStoreItem(
                namaToko = st.namaToko,
                kodeToko = st.kodeToko,
                subtitle = st.alamat
            )
        }
    }
    com.example.ui.components.SharedStorePickerDialog(
        title = "Pilih Toko Kunjungan",
        stores = pickerStores,
        currentStore = currentStore,
        isLoading = isLoading,
        onRefresh = onRefresh,
        onSelect = { picked ->
            val matched = stores.firstOrNull {
                it.namaToko.equals(picked.namaToko, ignoreCase = true)
            }
            onSelect(
                matched ?: JamLebihStore(
                    namaToko = picked.namaToko,
                    alamat = picked.subtitle,
                    kodeToko = picked.kodeToko
                )
            )
        },
        onDismiss = onDismiss,
        dialogTestTag = "dialog_jamlebih_store_picker"
    )
}

@Composable
fun JamLebihEmployeeCard(
    entry: JamLebihEmployeeEntry,
    onToggle: () -> Unit,
    onTimeChange: (startTime: String, endTime: String) -> Unit
) {
    val context = LocalContext.current

    fun openTimePicker(initial: String, onPicked: (String) -> Unit) {
        val parts = initial.split(":")
        val initH = parts.getOrNull(0)?.toIntOrNull() ?: 17
        val initM = parts.getOrNull(1)?.toIntOrNull() ?: 0
        TimePickerDialog(
            context,
            { _, hour, minute ->
                onPicked(String.format("%02d:%02d", hour, minute))
            },
            initH,
            initM,
            true
        ).show()
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (entry.selected) HubBlueSoft else HubSurfaceColor,
        border = BorderStroke(1.dp, if (entry.selected) HubAccent else HubCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = entry.selected,
                    onCheckedChange = { onToggle() },
                    colors = CheckboxDefaults.colors(checkedColor = HubRoyalBlue, checkmarkColor = Color.White)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.nama,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = HubInkPrimary
                    )
                    Text(
                        text = "${entry.nip} • ${entry.jabatan}",
                        fontSize = 11.sp,
                        color = HubInkMuted
                    )
                }
                if (entry.selected) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = HubStatusSuccessBg
                    ) {
                        Text(
                            text = entry.durasiLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = HubStatusSuccess,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (entry.selected) {
                Spacer(Modifier.height(8.dp))
                HubResponsivePair(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalSpacing = 8.dp,
                    verticalSpacing = 6.dp,
                    first = { itemMod ->
                        Surface(
                            modifier = itemMod
                                .minActionHeight()
                                .clickable { openTimePicker(entry.startTime) { onTimeChange(it, entry.endTime) } },
                            shape = RoundedCornerShape(10.dp),
                            color = HubSurfaceColor,
                            border = BorderStroke(1.dp, HubCardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.AccessTime, contentDescription = null, tint = HubAccent, modifier = Modifier.size(16.dp))
                                Column {
                                    Text("Mulai", fontSize = 10.sp, color = HubInkMuted)
                                    Text(entry.startTime, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HubInkPrimary)
                                }
                            }
                        }
                    },
                    second = { itemMod ->
                        Surface(
                            modifier = itemMod
                                .minActionHeight()
                                .clickable { openTimePicker(entry.endTime) { onTimeChange(entry.startTime, it) } },
                            shape = RoundedCornerShape(10.dp),
                            color = HubSurfaceColor,
                            border = BorderStroke(1.dp, HubCardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.AccessTime, contentDescription = null, tint = HubAccent, modifier = Modifier.size(16.dp))
                                Column {
                                    Text("Selesai", fontSize = 10.sp, color = HubInkMuted)
                                    Text(entry.endTime, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HubInkPrimary)
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun JamLebihPhotoTile(
    title: String,
    subtitle: String,
    photo: JamLebihPhotoDraft?,
    isUploaded: Boolean = photo != null,
    onPickUri: (Uri) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalHubViewportSpec.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickUri(uri)
    }

    val bitmap = remember(photo?.base64Data, spec.isLowRamDevice) {
        ImageUtils.decodeSampledBase64Bitmap(
            base64Data = photo?.base64Data.orEmpty(),
            maxDim = if (spec.isLowRamDevice) 320 else 400
        )
    }

    val hasPhoto = bitmap != null || isUploaded

    Surface(
        modifier = modifier
            .height(if (spec.isCompactPda) 128.dp else 144.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
        shape = RoundedCornerShape(12.dp),
        color = when {
            bitmap != null -> HubSurfaceColor
            isUploaded -> HubStatusSuccessBg
            else -> HubCanvasBg
        },
        border = BorderStroke(
            width = if (hasPhoto) 1.5.dp else 1.dp,
            color = if (hasPhoto) HubStatusSuccess else HubCardBorder
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = HubStatusSuccess,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "Sudah Upload",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(28.dp)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Hapus Foto",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.72f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                        Text(
                            text = title,
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.PhotoCamera,
                                contentDescription = null,
                                tint = Color(0xFF86EFAC),
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "Ganti Foto",
                                color = Color(0xFF86EFAC),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            } else if (isUploaded) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = HubStatusSuccess,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "Sudah Upload",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 10.dp, top = 26.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = HubStatusSuccess.copy(alpha = 0.16f),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Sudah Upload",
                                tint = HubStatusSuccess,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = title,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = HubInkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = HubSurfaceColor,
                        border = BorderStroke(1.dp, HubStatusSuccess)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = null,
                                tint = HubStatusSuccess,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Ganti Foto",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = HubStatusSuccess
                            )
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = HubStatusWarningBg,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                ) {
                    Text(
                        text = "Belum Upload",
                        color = HubStatusWarning,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 10.dp, top = 26.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = HubBlueSoft,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.AddAPhoto,
                                contentDescription = title,
                                tint = HubAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = title,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = HubInkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle.ifBlank { "Ketuk Upload Foto" },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = HubAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun AddManualEmployeeDialog(
    onAdd: (nama: String, nip: String, jabatan: String, start: String, end: String) -> Unit,
    onDismiss: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    var nama by remember { mutableStateOf("") }
    var nip by remember { mutableStateOf("") }
    var jabatan by remember { mutableStateOf("Tim IC") }
    var start by remember { mutableStateOf("17:00") }
    var end by remember { mutableStateOf("19:30") }

    fun submitIfValid() {
        if (nama.isNotBlank()) {
            onAdd(nama, nip, jabatan, start, end)
            onDismiss()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Karyawan Jam Lebih", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Karyawan *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager)
                )
                OutlinedTextField(
                    value = nip,
                    onValueChange = { nip = it },
                    label = { Text("NIP / NIK (opsional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager)
                )
                OutlinedTextField(
                    value = jabatan,
                    onValueChange = { jabatan = it },
                    label = { Text("Jabatan") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager)
                )
                HubResponsivePair(
                    horizontalSpacing = 8.dp,
                    verticalSpacing = 8.dp,
                    first = { mod ->
                        OutlinedTextField(
                            value = start,
                            onValueChange = { start = it },
                            label = { Text("Mulai (HH:mm)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
                            modifier = mod.pdaFormFieldOrder(focusManager)
                        )
                    },
                    second = { mod ->
                        OutlinedTextField(
                            value = end,
                            onValueChange = { end = it },
                            label = { Text("Selesai (HH:mm)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { submitIfValid() }),
                            modifier = mod.pdaFormFieldOrder(focusManager, moveNextOnEnter = false, onTerminalAction = { submitIfValid() })
                        )
                    }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { submitIfValid() },
                enabled = nama.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = HubRoyalBlue),
                modifier = Modifier.minActionHeight()
            ) {
                Text("Tambahkan")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minActionHeight()
            ) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun JamLebihPdfResultDialog(
    result: JamLebihSubmitResult,
    onOpenBaPdf: () -> Unit,
    onOpenFotoPdf: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = HubStatusSuccess,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = "Berhasil Tersimpan ke Server!",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = result.message.ifBlank { "Berita Acara dan lampiran foto berhasil disinkronkan." },
                    fontSize = 12.5.sp,
                    color = HubInkMuted
                )
                if (result.submissionId.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = HubBlueSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "ID Submission: ${result.submissionId}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = HubAccent,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Button(
                    onClick = onOpenBaPdf,
                    colors = ButtonDefaults.buttonColors(containerColor = HubRoyalBlue),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minActionHeight()
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Buka / Cetak PDF Berita Acara", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }

                OutlinedButton(
                    onClick = onOpenFotoPdf,
                    border = BorderStroke(1.dp, HubAccent),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minActionHeight()
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp), tint = HubAccent)
                    Spacer(Modifier.width(8.dp))
                    Text("Buka PDF Foto Kunjungan & Absensi", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = HubAccent)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.minActionHeight()) {
                Text("Selesai")
            }
        }
    )
}

@Composable
fun JamLebihPdfPreviewDialog(
    title: String,
    pages: List<Bitmap>,
    hasRemoteUrl: Boolean,
    onPrint: () -> Unit,
    onShare: () -> Unit,
    onOpenBrowser: () -> Unit,
    onDismiss: () -> Unit
) {
    val spec = LocalHubViewportSpec.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .hubAdaptiveDialogWidth()
                .fillMaxHeight(if (spec.isCompactPda) 0.92f else 0.88f)
                .testTag("dialog_jamlebih_pdf_preview"),
            shape = RoundedCornerShape(if (spec.isCompactPda) 14.dp else 18.dp),
            color = HubCanvasBg,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(color = HubRoyalBlue, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title.ifBlank { "Pratinjau Dokumen PDF" },
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${pages.size} halaman siap cetak (tanpa perlu akun)",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color.White)
                        }
                    }
                }

                if (pages.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Default.Description,
                                contentDescription = null,
                                tint = HubAccent,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "Dokumen PDF siap dicetak atau dibagikan.",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = HubInkPrimary
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(pages) { index, pageBitmap ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, HubCardBorder),
                                shadowElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Image(
                                        bitmap = pageBitmap.asImageBitmap(),
                                        contentDescription = "Halaman ${index + 1}",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(
                                                if (pageBitmap.height > 0) {
                                                    pageBitmap.width.toFloat() / pageBitmap.height.toFloat()
                                                } else {
                                                    595f / 842f
                                                }
                                            )
                                    )
                                    HorizontalDivider(color = Color(0xFFE2E8F0))
                                    Text(
                                        text = "Halaman ${index + 1} dari ${pages.size}",
                                        fontSize = 10.5.sp,
                                        color = Color(0xFF475569),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = HubCardBorder)
                Surface(color = HubSurfaceColor, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spec.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HubResponsivePair(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalSpacing = 8.dp,
                            verticalSpacing = 8.dp,
                            firstWeight = 1.4f,
                            secondWeight = 1f,
                            first = { mod ->
                                Button(
                                    onClick = onPrint,
                                    colors = ButtonDefaults.buttonColors(containerColor = HubRoyalBlue),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = mod
                                        .minActionHeight()
                                        .testTag("btn_jamlebih_pdf_print")
                                ) {
                                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Cetak / Simpan PDF", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                }
                            },
                            second = { mod ->
                                OutlinedButton(
                                    onClick = onShare,
                                    border = BorderStroke(1.dp, HubAccent),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = mod
                                        .minActionHeight()
                                        .testTag("btn_jamlebih_pdf_share")
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Bagikan PDF", tint = HubAccent, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Bagikan", color = HubAccent, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                                }
                            }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (hasRemoteUrl) Arrangement.SpaceBetween else Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (hasRemoteUrl) {
                                TextButton(
                                    onClick = onOpenBrowser,
                                    modifier = Modifier
                                        .minActionHeight()
                                        .testTag("btn_jamlebih_pdf_browser")
                                ) {
                                    Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp), tint = HubAccent)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Buka di Browser", fontSize = 12.sp, color = HubAccent)
                                }
                            }
                            TextButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .minActionHeight()
                                    .testTag("btn_jamlebih_pdf_close")
                            ) {
                                Text("Tutup", fontSize = 12.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

