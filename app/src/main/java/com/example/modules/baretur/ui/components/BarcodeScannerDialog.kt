package com.example.modules.baretur.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.modules.baretur.data.model.BarangReturItem
import com.example.modules.baretur.util.BarcodeAnalyzer
import com.example.modules.baretur.util.FormatUtil
import com.example.modules.barcode.ui.BarcodeVisualGraphic
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubBlueSoft
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubStatusError
import com.example.ui.theme.HubStatusErrorBg
import com.example.ui.theme.HubStatusWarning
import com.example.ui.theme.HubStatusWarningBg
import com.example.ui.theme.HubSubtleBg
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.hubAdaptiveDialogWidth
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaScannerEnter
import java.util.concurrent.Executors

val GreenDarkRetur = Color(0xFF0F358E)
val GreenLightRetur = Color(0xFFE0EAFF)
val GreenPrimaryRetur = Color(0xFF1546B5)
val RedDangerRetur = Color(0xFFDC2626)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarcodeScannerDialog(
    queue: List<BarangReturItem>,
    onAddToQueue: (inputCode: String, alasan: String, qty: Int) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onClearQueue: () -> Unit,
    onCommitQueue: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val spec = LocalHubViewportSpec.current

    var pdaSkuInput by remember { mutableStateOf("") }
    var selectedAlasan by remember { mutableStateOf("Rusak/Mati") }
    var customAlasan by remember { mutableStateOf("") }
    var alasanExpanded by remember { mutableStateOf(false) }
    var lastScannedInfo by remember { mutableStateOf<String?>(null) }
    var previewItem by remember { mutableStateOf<BarangReturItem?>(null) }
    var isCameraMode by remember { mutableStateOf(false) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val focusRequester = remember { FocusRequester() }
    val alasanOptions = listOf("Rusak/Mati", "Pecah/Patah", "Kotor", "Kemasan Rusak", "Lainnya")
    val finalAlasan = if (selectedAlasan == "Lainnya") customAlasan.ifBlank { "Lainnya" } else selectedAlasan

    val toneGenerator = remember {
        try { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100) } catch (e: Exception) { null }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted) {
            isCameraMode = true
        }
    }

    LaunchedEffect(Unit) {
        if (!isCameraMode) {
            focusRequester.requestFocus()
        }
    }

    fun submitScan(codeToScan: String? = null) {
        val targetCode = (codeToScan ?: pdaSkuInput).trim()
        if (targetCode.isNotBlank()) {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
            onAddToQueue(targetCode, finalAlasan, 1)
            lastScannedInfo = "Berhasil scan: $targetCode ($finalAlasan)"
            pdaSkuInput = ""
            if (!isCameraMode) {
                focusRequester.requestFocus()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .hubAdaptiveDialogWidth()
            .heightIn(max = if (spec.isShortHeight) 520.dp else 740.dp)
            .testTag("dialog_barcode_scanner_pda"),
        confirmButton = {
            Button(
                onClick = onCommitQueue,
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimaryRetur),
                enabled = queue.isNotEmpty(),
                modifier = Modifier
                    .minActionHeight(42.dp)
                    .testTag("btn_commit_scan_queue")
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Tambahkan (${queue.sumOf { it.qty }} pcs)", fontSize = 12.sp)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minActionHeight(42.dp)
            ) {
                Text("Tutup")
            }
        },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.PointOfSale, contentDescription = null, tint = GreenPrimaryRetur)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("Scan Barcode PDA", fontWeight = FontWeight.Bold, fontSize = if (spec.isNarrowWidth) 14.5.sp else 16.sp)
                        Text("Scanner Handheld & Barcode", fontSize = 10.5.sp, color = HubInkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
            Column(modifier = Modifier.fillMaxWidth()) {
                // Info banner explaining printed barcode & scanner input
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(HubStatusWarningBg)
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        "Pindai barcode stiker tercetak (misal: EPPOS / Idolmart) atau SKU. Data nama & harga otomatis terbaca sesuai master catalog.",
                        fontSize = 11.sp,
                        color = HubStatusWarning,
                        lineHeight = 15.sp
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Mode Selector: Scanner PDA Handheld vs Kamera HP
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isCameraMode,
                        onClick = {
                            isCameraMode = false
                            focusRequester.requestFocus()
                        },
                        label = { Text("Scanner PDA / Teks", fontSize = 11.5.sp) },
                        leadingIcon = { Icon(Icons.Default.Keyboard, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HubBlueSoft,
                            selectedLabelColor = HubAccent
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    FilterChip(
                        selected = isCameraMode,
                        onClick = {
                            if (!hasCameraPermission) {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            } else {
                                isCameraMode = true
                            }
                        },
                        label = { Text("Kamera HP", fontSize = 11.5.sp) },
                        leadingIcon = { Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HubBlueSoft,
                            selectedLabelColor = HubAccent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(6.dp))

                // Camera Preview Container (if Camera Mode is active)
                AnimatedVisibility(visible = isCameraMode) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        if (hasCameraPermission) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (spec.isCompactPda) 110.dp else 140.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.5.dp, GreenPrimaryRetur, RoundedCornerShape(10.dp))
                            ) {
                                AndroidView(
                                    factory = { ctx ->
                                        val previewView = PreviewView(ctx)
                                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                                        val cameraExecutor = Executors.newSingleThreadExecutor()

                                        cameraProviderFuture.addListener({
                                            val cameraProvider = cameraProviderFuture.get()
                                            val preview = Preview.Builder().build().also {
                                                it.setSurfaceProvider(previewView.surfaceProvider)
                                            }
                                            val imageAnalysis = ImageAnalysis.Builder()
                                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                                .build()
                                                .also {
                                                    it.setAnalyzer(cameraExecutor, BarcodeAnalyzer { detectedBarcode ->
                                                        submitScan(detectedBarcode)
                                                    })
                                                }
                                            try {
                                                cameraProvider.unbindAll()
                                                cameraProvider.bindToLifecycle(
                                                    lifecycleOwner,
                                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                                    preview,
                                                    imageAnalysis
                                                )
                                            } catch (e: Exception) {
                                                e.printStackTrace()
                                            }
                                        }, ContextCompat.getMainExecutor(ctx))
                                        previewView
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(width = 160.dp, height = 70.dp)
                                        .border(2.dp, Color.Red, RoundedCornerShape(6.dp))
                                )
                            }
                        } else {
                            Button(
                                onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimaryRetur),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Berikan Izin Kamera", fontSize = 12.sp)
                            }
                        }
                    }
                }

                // Dropdown Alasan Retur
                ExposedDropdownMenuBox(
                    expanded = alasanExpanded,
                    onExpandedChange = { alasanExpanded = !alasanExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedAlasan,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Alasan Retur Item Scan", fontSize = 12.sp) },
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
                                text = { Text(opt, fontSize = 13.sp) },
                                onClick = {
                                    selectedAlasan = opt
                                    alasanExpanded = false
                                    if (!isCameraMode) focusRequester.requestFocus()
                                }
                            )
                        }
                    }
                }

                if (selectedAlasan == "Lainnya") {
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = customAlasan,
                        onValueChange = { customAlasan = it },
                        label = { Text("Ketik Alasan Retur Lainnya", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Scan Input Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = pdaSkuInput,
                        onValueChange = { pdaSkuInput = it },
                        label = { Text("Scan Barcode / SKU") },
                        placeholder = { Text("Arahkan scanner PDA di sini...") },
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester)
                            .pdaScannerEnter { submitScan() }
                            .testTag("input_scan_barcode_pda"),
                        leadingIcon = {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = GreenPrimaryRetur)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { submitScan() }
                        )
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { submitScan() },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimaryRetur),
                        modifier = Modifier
                            .minActionHeight(52.dp)
                            .testTag("btn_tambah_scan_pda")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Tambah")
                    }
                }

                // Feedback status
                lastScannedInfo?.let { msg ->
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        color = HubBlueSoft,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            msg,
                            color = HubAccent,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Header for Scanned Items List below
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Item Yang Sudah Di-scan (${queue.size} jenis)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = HubAccent
                        )
                        Text(
                            "Total Qty: ${queue.sumOf { it.qty }} pcs",
                            fontSize = 10.5.sp,
                            color = HubInkMuted
                        )
                    }
                    if (queue.isNotEmpty()) {
                        TextButton(onClick = onClearQueue) {
                            Text("Kosongkan Antrean", color = RedDangerRetur, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                // SCANNED ITEMS LIST WITH PREVIEW BUTTON
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (spec.isCompactPda) 140.dp else 210.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    if (queue.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = HubInkMuted, modifier = Modifier.size(36.dp))
                                Spacer(Modifier.height(6.dp))
                                Text("Belum ada barcode yang di-scan", color = HubInkMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Text("Arahkan scanner PDA ke stiker barcode untuk memulai", color = HubInkMuted, fontSize = 10.5.sp, textAlign = TextAlign.Center)
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            itemsIndexed(queue) { index, item ->
                                ScannedQueueItemCard(
                                    item = item,
                                    onPreview = { previewItem = item },
                                    onQtyChanged = { delta ->
                                        if (item.qty + delta > 0) {
                                            onAddToQueue(item.sku, item.alasan, delta)
                                        } else {
                                            onRemoveFromQueue(index)
                                        }
                                    },
                                    onDelete = { onRemoveFromQueue(index) }
                                )
                            }
                        }
                    }
                }
            }
        }
    )

    // Dedicated Live Sticker Preview Modal for Scanned Item
    previewItem?.let { item ->
        ScannedItemLabelPreviewDialog(
            item = item,
            onDismiss = { previewItem = null }
        )
    }
}

@Composable
fun ScannedQueueItemCard(
    item: BarangReturItem,
    onPreview: () -> Unit,
    onQtyChanged: (Int) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("item_scanned_${item.sku}"),
        colors = CardDefaults.cardColors(containerColor = HubSubtleBg),
        border = CardDefaults.outlinedCardBorder(),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            // Row 1: Item Name & Alasan Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.nama.ifBlank { "Item Baru (SKU: ${item.sku})" },
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    color = HubStatusErrorBg,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.padding(start = 6.dp)
                ) {
                    Text(
                        item.alasan,
                        color = HubStatusError,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // Row 2: SKU, Barcode, and Price Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        "SKU: ${item.sku}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = HubInkPrimary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }

                if (item.barcode.isNotBlank() && item.barcode != item.sku) {
                    Surface(
                        color = HubBlueSoft,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            "Barcode: ${item.barcode}",
                            fontSize = 10.sp,
                            color = HubAccent,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                if (item.harga > 0) {
                    Text(
                        FormatUtil.formatRupiah(item.harga),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = HubAccent
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Row 3: Action Buttons (Preview Button, Stepper, Delete)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Tombol Preview Label
                OutlinedButton(
                    onClick = onPreview,
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .minActionHeight(42.dp)
                        .testTag("btn_preview_scanned_${item.sku}")
                ) {
                    Icon(
                        Icons.Default.Visibility,
                        contentDescription = "Pratinjau Label",
                        modifier = Modifier.size(14.dp),
                        tint = HubAccent
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Preview", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HubAccent)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onQtyChanged(-1) },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Remove, contentDescription = "Kurang", modifier = Modifier.size(14.dp))
                            }
                        }
                    }

                    Text(
                        "${item.qty}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 2.dp),
                        color = HubAccent
                    )

                    IconButton(
                        onClick = { onQtyChanged(1) },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = HubBlueSoft,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Add, contentDescription = "Tambah", modifier = Modifier.size(14.dp), tint = HubAccent)
                            }
                        }
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = RedDangerRetur,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScannedItemLabelPreviewDialog(
    item: BarangReturItem,
    onDismiss: () -> Unit
) {
    val effectiveCode = if (item.barcode.isNotBlank()) item.barcode else item.sku
    val priceFormatted = if (item.harga > 0) FormatUtil.formatRupiah(item.harga) else "Rp 0"

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.hubAdaptiveDialogWidth(),
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimaryRetur),
                modifier = Modifier.minActionHeight(42.dp)
            ) {
                Text("Tutup Pratinjau")
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Visibility, contentDescription = null, tint = GreenPrimaryRetur)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Pratinjau Label Barcode", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Standar Ukuran 33 x 15 mm (Stiker EPPOS)", fontSize = 11.sp, color = Color.Gray)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Realistic Thermal Label Container (33x15mm ratio)
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .aspectRatio(33f / 15f)
                        .border(1.5.dp, Color(0xFF0F172A), RoundedCornerShape(6.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(6.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // 1. Company / Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "IDOLMART",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.Black,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                "RETAIL",
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                        }

                        // 2. Product Name
                        Text(
                            text = item.nama.ifBlank { "Barang Retur Toko" },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        // 3. Realistic Barcode Graphic
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            BarcodeVisualGraphic(height = 36.dp, barScale = 1.35f)
                            Spacer(Modifier.height(1.dp))
                            // Barcode / SKU number text
                            Text(
                                text = effectiveCode,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }

                        // 4. Price & SKU
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "SKU: ${item.sku}",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.DarkGray
                            )
                            Text(
                                priceFormatted,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.Black
                            )
                        }
                    }
                }

                // Scanned Details breakdown
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = HubSubtleBg),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Kode Terbaca PDA:", fontSize = 11.sp, color = HubInkMuted)
                            Text(effectiveCode, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, fontFamily = FontFamily.Monospace)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Kondisi / Alasan:", fontSize = 11.sp, color = HubInkMuted)
                            Text(item.alasan, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = HubStatusError)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Kuantitas Scan:", fontSize = 11.sp, color = HubInkMuted)
                            Text("${item.qty} pcs", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = HubAccent)
                        }
                        if (item.harga > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total Nilai:", fontSize = 11.sp, color = HubInkMuted)
                                Text(FormatUtil.formatRupiah(item.totalNilai), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = HubAccent)
                            }
                        }
                    }
                }
            }
        }
    )
}
