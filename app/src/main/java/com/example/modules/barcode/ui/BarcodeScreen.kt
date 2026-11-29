package com.example.modules.barcode.ui

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.modules.barcode.data.Item
import com.example.modules.barcode.printer.PrinterStatus
import com.example.modules.piglobal.util.NumericOutlinedTextField
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubAdaptiveNavItem
import com.example.ui.theme.HubAdaptiveNavigationBar
import com.example.ui.theme.HubAdaptiveTopBar
import com.example.ui.theme.HubBlueSoft
import com.example.ui.theme.HubCanvasBg
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubResponsivePair
import com.example.ui.theme.HubResponsiveThree
import com.example.ui.theme.HubStatusError
import com.example.ui.theme.HubStatusErrorBg
import com.example.ui.theme.HubStatusSuccess
import com.example.ui.theme.HubStatusSuccessBg
import com.example.ui.theme.HubStatusWarning
import com.example.ui.theme.HubStatusWarningBg
import com.example.ui.theme.HubSubtleBg
import com.example.ui.theme.HubSurfaceColor
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.hubAdaptiveDialogWidth
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaFormFieldOrder
import com.example.ui.theme.pdaScannerEnter
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private val BrandDarkBlue = Color(0xFF1546B5)
private val BrandBlue = Color(0xFF1546B5)
private val AccentAmber = Color(0xFFD97706)
private val SuccessGreen = Color(0xFF059669)

enum class BarcodeTab(val title: String) {
    CETAK("Cetak"),
    ANTREAN("Antrean"),
    BARANG("Barang"),
    SETTING("Setting")
}

@Composable
fun BarcodeScreen(
    onNavigateBack: () -> Unit,
    onOpenDrawer: () -> Unit = {},
    viewModel: BarcodeViewModel = viewModel()
) {
    val context = LocalContext.current
    val spec = LocalHubViewportSpec.current
    var currentTab by remember { mutableStateOf(BarcodeTab.CETAK) }

    val items by viewModel.items.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val printerStatus by viewModel.printerStatus.collectAsState()
    val queue by viewModel.printQueue.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showDevicePicker by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<Item?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var previewItem by remember { mutableStateOf<Item?>(null) }
    var queueItemToEditPrice by remember { mutableStateOf<Item?>(null) }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    val bluetoothPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms.values.all { it }
        if (granted) {
            showDevicePicker = true
        }
    }

    fun requestBluetoothAndShowPicker() {
        val needed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            listOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN)
        } else {
            listOf(Manifest.permission.BLUETOOTH, Manifest.permission.BLUETOOTH_ADMIN)
        }

        val allGranted = needed.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }

        if (allGranted) {
            showDevicePicker = true
        } else {
            bluetoothPermissionLauncher.launch(needed.toTypedArray())
        }
    }

    Scaffold(
        topBar = {
            HubAdaptiveTopBar(
                title = when (currentTab) {
                    BarcodeTab.CETAK -> "Cetak Label Barcode"
                    BarcodeTab.ANTREAN -> "Antrean Cetak Barcode"
                    BarcodeTab.BARANG -> "Master Barang & Barcode"
                    BarcodeTab.SETTING -> "Setting Posisi & Kalibrasi"
                },
                subtitle = "Format 33 x 15 mm | Nama - Barcode - SKU - Harga",
                containerColor = BrandDarkBlue,
                contentColor = Color.White,
                navigationIcon = {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            Icons.Default.Menu,
                            contentDescription = "Buka Menu Modul",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(Icons.Default.Home, contentDescription = "Kembali ke Home", tint = Color.White)
                    }

                    // Printer status indicator pill
                    val (statusColor, statusText) = when (printerStatus) {
                        is PrinterStatus.Connected -> Pair(SuccessGreen, if (spec.isNarrowWidth) "OK" else "Terhubung")
                        is PrinterStatus.Connecting -> Pair(AccentAmber, if (spec.isNarrowWidth) "..." else "Koneksi...")
                        is PrinterStatus.Error -> Pair(Color(0xFFDC2626), "Error")
                        is PrinterStatus.Disconnected -> Pair(Color.LightGray, "Putus")
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .clickable { requestBluetoothAndShowPicker() }
                            .padding(end = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = if (spec.isNarrowWidth) 6.dp else 8.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                            Spacer(Modifier.width(if (spec.isNarrowWidth) 4.dp else 6.dp))
                            Text(
                                statusText,
                                fontSize = if (spec.isNarrowWidth) 10.sp else 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }

                    if (currentTab == BarcodeTab.BARANG) {
                        IconButton(
                            onClick = { viewModel.syncFromGas() },
                            enabled = !isSyncing,
                            modifier = Modifier.size(44.dp)
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.CloudSync, contentDescription = "Sinkron GAS", tint = Color.White)
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            val totalQueueCount = queue.sumOf { it.copies }
            HubAdaptiveNavigationBar(
                modifier = Modifier.testTag("barcode_bottom_nav"),
                containerColor = HubSurfaceColor,
                items = listOf(
                    HubAdaptiveNavItem(
                        label = "Cetak",
                        icon = Icons.Default.Print,
                        selected = currentTab == BarcodeTab.CETAK,
                        testTag = "tab_barcode_cetak",
                        onClick = { currentTab = BarcodeTab.CETAK }
                    ),
                    HubAdaptiveNavItem(
                        label = "Antrean",
                        icon = Icons.Default.FormatListNumbered,
                        selected = currentTab == BarcodeTab.ANTREAN,
                        badgeCount = totalQueueCount,
                        testTag = "tab_barcode_antrean",
                        onClick = { currentTab = BarcodeTab.ANTREAN }
                    ),
                    HubAdaptiveNavItem(
                        label = "Barang",
                        icon = Icons.Default.Inventory2,
                        selected = currentTab == BarcodeTab.BARANG,
                        testTag = "tab_barcode_barang",
                        onClick = { currentTab = BarcodeTab.BARANG }
                    ),
                    HubAdaptiveNavItem(
                        label = "Setting",
                        icon = Icons.Default.Tune,
                        selected = currentTab == BarcodeTab.SETTING,
                        testTag = "tab_barcode_setting",
                        onClick = { currentTab = BarcodeTab.SETTING }
                    )
                )
            )
        },
        floatingActionButton = {
            when (currentTab) {
                BarcodeTab.BARANG -> {
                    FloatingActionButton(
                        onClick = { showAddDialog = true },
                        containerColor = BrandBlue,
                        contentColor = Color.White,
                        modifier = Modifier.testTag("fab_add_barcode_item")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Tambah Barang")
                    }
                }
                BarcodeTab.ANTREAN -> {
                    if (queue.isNotEmpty()) {
                        ExtendedFloatingActionButton(
                            onClick = { viewModel.printAllQueue() },
                            containerColor = SuccessGreen,
                            contentColor = Color.White,
                            icon = { Icon(Icons.Default.Print, contentDescription = null) },
                            text = { Text("Cetak Semua (${queue.sumOf { it.copies }})", fontWeight = FontWeight.Bold) }
                        )
                    }
                }
                else -> {}
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(HubCanvasBg)
        ) {
            when (currentTab) {
                BarcodeTab.CETAK -> {
                    CetakTabContent(
                        items = items,
                        preferences = viewModel.preferences,
                        printerStatus = printerStatus,
                        onRequestBluetooth = { requestBluetoothAndShowPicker() },
                        onDirectPrint = { item, copies, customPrice ->
                            viewModel.printSingleItem(item, copies, customPrice)
                        },
                        onAddToQueue = { item, copies ->
                            viewModel.addItemToQueue(item, copies)
                        },
                        onGoToBarang = { currentTab = BarcodeTab.BARANG },
                        onCalibrateSensor = { viewModel.calibrateLabelSensor() },
                        onFeedOneLabel = { viewModel.feedOneLabel() },
                        onResetToStandard = { viewModel.resetToStandard33x15() },
                        onSetProtocol = { viewModel.setPrinterProtocol(it) }
                    )
                }

                BarcodeTab.ANTREAN -> {
                    AntreanTabContent(
                        queue = queue,
                        onUpdateCopies = { item, copies -> viewModel.updateQueueCopies(item, copies) },
                        onEditPrice = { item -> queueItemToEditPrice = item },
                        onRemoveItem = { item -> viewModel.removeFromQueue(item) },
                        onClearQueue = { viewModel.clearQueue() },
                        onPrintAll = { viewModel.printAllQueue() },
                        onPrintSingle = { item, copies -> viewModel.printSingleItem(item, copies) },
                        onGoToBarang = { currentTab = BarcodeTab.BARANG }
                    )
                }

                BarcodeTab.BARANG -> {
                    BarangTabContent(
                        items = items,
                        searchQuery = searchQuery,
                        onSearchChanged = { viewModel.onSearchQueryChanged(it) },
                        onPreview = { previewItem = it },
                        onEdit = { itemToEdit = it },
                        onDelete = { viewModel.deleteItem(it) },
                        onAddToQueue = { viewModel.addItemToQueue(it, 1) },
                        onDirectPrint = { item -> viewModel.printSingleItem(item, 1) },
                        onSyncGas = { viewModel.syncFromGas() },
                        onAddItem = { showAddDialog = true }
                    )
                }

                BarcodeTab.SETTING -> {
                    SettingPosisiLabelTabContent(
                        preferences = viewModel.preferences,
                        printerStatus = printerStatus,
                        onRequestBluetooth = { requestBluetoothAndShowPicker() },
                        onPrintTestCalibration = { viewModel.printTestCalibrationLabel() },
                        onCalibrateSensor = { viewModel.calibrateLabelSensor() },
                        onFeedOneLabel = { viewModel.feedOneLabel() },
                        onResetToStandard = { viewModel.resetToStandard33x15() },
                        onSetProtocol = { viewModel.setPrinterProtocol(it) }
                    )
                }
            }
        }
    }

    // Live Label Preview Dialog with Editable Price
    previewItem?.let { item ->
        LabelPreviewDialog(
            item = item,
            preferences = viewModel.preferences,
            onDismiss = { previewItem = null },
            onPrint = { copies, customPrice ->
                viewModel.printSingleItem(item, copies, customPrice)
                previewItem = null
            }
        )
    }

    // Edit Price of Queue Item Dialog
    queueItemToEditPrice?.let { item ->
        var editPriceStr by remember { mutableStateOf(item.price.toLong().toString()) }
        val commitEditPrice = {
            val np = editPriceStr.toDoubleOrNull() ?: item.price
            viewModel.updateQueueItemPrice(item, np)
            queueItemToEditPrice = null
        }
        AlertDialog(
            onDismissRequest = { queueItemToEditPrice = null },
            modifier = Modifier.hubAdaptiveDialogWidth(),
            title = { Text("Ubah Harga Item Antrean", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(item.name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("SKU: ${item.sku}", fontSize = 11.sp, color = HubInkMuted)
                    OutlinedTextField(
                        value = editPriceStr,
                        onValueChange = { editPriceStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Harga Satuan Baru (Rp)") },
                        prefix = { Text("Rp ") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { commitEditPrice() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .pdaScannerEnter { commitEditPrice() }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = commitEditPrice,
                    modifier = Modifier.minActionHeight(42.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) {
                    Text("Simpan Harga")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { queueItemToEditPrice = null },
                    modifier = Modifier.minActionHeight(42.dp)
                ) { Text("Batal") }
            }
        )
    }

    // Add or Edit Item Dialog
    if (showAddDialog || itemToEdit != null) {
        val currentItem = itemToEdit
        AddEditItemDialog(
            item = currentItem,
            onDismiss = {
                showAddDialog = false
                itemToEdit = null
            },
            onSave = { saved ->
                viewModel.saveItem(saved)
                showAddDialog = false
                itemToEdit = null
            }
        )
    }

    // Bluetooth Device Picker Dialog
    if (showDevicePicker) {
        BluetoothDevicePickerDialog(
            devices = viewModel.printerManager.getPairedDevices(),
            onSelectDevice = { device ->
                viewModel.connectToDevice(device)
                showDevicePicker = false
            },
            onDismiss = { showDevicePicker = false }
        )
    }
}

// =========================================================================
// 1. TAB MENU CETAK
// =========================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CetakTabContent(
    items: List<Item>,
    preferences: com.example.modules.barcode.printer.PrinterPreferences,
    printerStatus: PrinterStatus,
    onRequestBluetooth: () -> Unit,
    onDirectPrint: (Item, Int, Double) -> Unit,
    onAddToQueue: (Item, Int) -> Unit,
    onGoToBarang: () -> Unit,
    onCalibrateSensor: () -> Unit,
    onFeedOneLabel: () -> Unit,
    onResetToStandard: () -> Unit,
    onSetProtocol: (String) -> Unit
) {
    val scrollState = rememberScrollState()
    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current

    var selectedItem by remember { mutableStateOf<Item?>(items.firstOrNull()) }
    var customSku by remember { mutableStateOf("") }
    var customBarcode by remember { mutableStateOf("") }
    var customName by remember { mutableStateOf("") }
    var customPriceStr by remember { mutableStateOf("") }
    var copies by remember { mutableIntStateOf(preferences.defaultCopies) }
    var isCustomMode by remember { mutableStateOf(false) }

    var currentLabelWidth by remember { mutableIntStateOf(preferences.labelWidthMm) }
    var currentLabelHeight by remember { mutableIntStateOf(preferences.labelHeightMm) }
    var currentProtocol by remember { mutableStateOf(preferences.printerProtocol) }

    LaunchedEffect(items) {
        if (selectedItem == null && items.isNotEmpty()) {
            selectedItem = items.first()
        }
    }

    LaunchedEffect(selectedItem) {
        if (!isCustomMode && selectedItem != null) {
            customPriceStr = selectedItem?.price?.toLong()?.toString() ?: ""
        }
    }

    val currentPrice = customPriceStr.toDoubleOrNull() ?: (selectedItem?.price ?: 25000.0)

    val activeItem = if (isCustomMode) {
        Item(
            id = 0L,
            sku = customSku.ifBlank { "202306150001" },
            barcode = customBarcode.ifBlank { customSku.ifBlank { "202306150001" } },
            name = customName.ifBlank { "T-shirt Black" },
            price = currentPrice
        )
    } else {
        (selectedItem ?: Item(0L, "202306150001", "202306150001", "T-shirt Black", currentPrice)).copy(price = currentPrice)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(spec.screenPadding),
        verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)
    ) {
        // Printer Connection Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spec.cardPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    val (statusColor, statusDesc) = when (printerStatus) {
                        is PrinterStatus.Connected -> Pair(HubStatusSuccess, "Printer EPPOS Terhubung")
                        is PrinterStatus.Connecting -> Pair(HubStatusWarning, "Menghubungkan...")
                        is PrinterStatus.Error -> Pair(HubStatusError, "Gagal Terhubung")
                        is PrinterStatus.Disconnected -> Pair(HubInkMuted, "Printer Belum Terhubung")
                    }
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            statusDesc,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = HubInkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "Mode: ${if (currentProtocol == "ESC_POS") "ESC1 (RPP02)" else "TSPL"} | ${currentLabelWidth}x${currentLabelHeight}mm",
                            fontSize = 11.sp,
                            color = HubInkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                OutlinedButton(
                    onClick = onRequestBluetooth,
                    modifier = Modifier.minActionHeight(42.dp),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Bluetooth, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Pilih", fontSize = 11.sp)
                }
            }
        }

        // PENGATURAN PROTOKOL: MODE ESC1 (RPP02 / OPENLABEL) vs TSPL
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spec.cardPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Tune, contentDescription = null, tint = HubAccent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Mode Perintah Printer:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = HubInkPrimary)
                    }
                    Surface(
                        color = if (currentProtocol == "ESC_POS") HubStatusSuccessBg else HubStatusErrorBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            if (currentProtocol == "ESC_POS") "ESC1 AKTIF (RPP02)" else "TSPL AKTIF",
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            color = if (currentProtocol == "ESC_POS") HubStatusSuccess else HubStatusError,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                HubResponsivePair(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalSpacing = 8.dp,
                    verticalSpacing = 8.dp,
                    firstWeight = 1.15f,
                    secondWeight = 0.85f,
                    first = { mod ->
                        val isEsc = currentProtocol == "ESC_POS"
                        Surface(
                            onClick = {
                                currentProtocol = "ESC_POS"
                                onSetProtocol("ESC_POS")
                            },
                            modifier = mod.minActionHeight(48.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = if (isEsc) SuccessGreen else HubSubtleBg,
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, if (isEsc) SuccessGreen else HubCardBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "Mode ESC1 (RPP02)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = if (isEsc) Color.White else HubInkPrimary
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "Sesuai OpenLabel: Gap GS FF (33x15)",
                                    fontSize = 10.sp,
                                    color = if (isEsc) Color.White.copy(alpha = 0.95f) else HubStatusSuccess,
                                    textAlign = TextAlign.Center,
                                    fontWeight = if (isEsc) FontWeight.Normal else FontWeight.SemiBold
                                )
                            }
                        }
                    },
                    second = { mod ->
                        val isTspl = currentProtocol == "TSPL"
                        Surface(
                            onClick = {
                                currentProtocol = "TSPL"
                                onSetProtocol("TSPL")
                            },
                            modifier = mod.minActionHeight(48.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = if (isTspl) BrandBlue else HubSubtleBg,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isTspl) BrandBlue else HubCardBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "Mode TSPL",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isTspl) Color.White else HubInkPrimary
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "Hanya printer TSC / Zebra",
                                    fontSize = 10.sp,
                                    color = if (isTspl) Color.White.copy(alpha = 0.9f) else HubInkMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                )

                if (currentProtocol == "ESC_POS") {
                    Surface(
                        color = HubStatusSuccessBg,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HubStatusSuccess.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = HubStatusSuccess, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Mode ESC1 Aktif (RPP02): Layout vertikal dipadatkan ke 15mm dengan perintah GS FF. Printer RPP02 akan berhenti pas tepat di celah gap stiker, tidak akan lompat 1,5 label lagi!",
                                fontSize = 11.sp,
                                color = HubInkPrimary,
                                lineHeight = 15.sp
                            )
                        }
                    }
                } else {
                    Surface(
                        color = HubStatusWarningBg,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HubStatusWarning.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = HubStatusWarning, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Peringatan Printer RPP02:", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = HubStatusWarning)
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                "Printer RPP02 Anda tidak mendukung TSPL (akan keluar/menggulung banyak kertas). Silakan klik tombol 'Mode ESC1 (RPP02)' di sebelah kiri agar cetak normal sesuai OpenLabel!",
                                fontSize = 10.5.sp,
                                color = HubInkPrimary,
                                lineHeight = 15.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    currentProtocol = "ESC_POS"
                                    onSetProtocol("ESC_POS")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Ganti ke Mode ESC1 (RPP02)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Quick Label Size Selector & Anti-Lompat Label Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spec.cardPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pilih Ukuran Kertas Roll:", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = HubInkPrimary)
                    Text("${currentLabelWidth} x ${currentLabelHeight} mm", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = HubAccent)
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        Pair(33, 15) to "33x15 mm (Standar)",
                        Pair(40, 30) to "40x30 mm",
                        Pair(40, 20) to "40x20 mm",
                        Pair(50, 30) to "50x30 mm"
                    ).forEach { (dim, label) ->
                        val isSelected = currentLabelWidth == dim.first && currentLabelHeight == dim.second
                        Surface(
                            onClick = {
                                currentLabelWidth = dim.first
                                currentLabelHeight = dim.second
                                preferences.markSizeExplicitlySet(dim.first, dim.second)
                            },
                            modifier = Modifier.minActionHeight(40.dp),
                            shape = RoundedCornerShape(6.dp),
                            color = if (isSelected) BrandBlue else HubSubtleBg,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) BrandBlue else HubCardBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    label,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else HubInkPrimary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Anti-Lompat Label Status & Quick Fix
                if (currentLabelHeight > 15) {
                    Surface(
                        color = HubStatusWarningBg,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HubStatusWarning.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = HubStatusWarning, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Printer Melompat 2 Label ke Bawah?",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = HubStatusWarning
                                )
                            }
                            Text(
                                "Jika kertas roll Anda berukuran 33x15 mm (standar), ukuran ${currentLabelHeight}mm di sistem membuat printer menggulung 2 label sekaligus. Tekan tombol di bawah untuk memperbaikinya.",
                                fontSize = 11.sp,
                                color = HubInkPrimary
                            )
                            Button(
                                onClick = {
                                    currentLabelWidth = 33
                                    currentLabelHeight = 15
                                    onResetToStandard()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentAmber),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Perbaiki: Set ke 33x15 mm & Kalibrasi Gap", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    Surface(
                        color = HubStatusSuccessBg,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HubStatusSuccess.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = HubStatusSuccess, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Anti-Lompat Aktif (33x15 mm, TEAR OFF)", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = HubStatusSuccess)
                            }
                            TextButton(
                                onClick = onResetToStandard,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("Kalibrasi Ulang", fontSize = 11.sp, color = HubStatusSuccess, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Action buttons: Kalibrasi Sensor & Feed 1x to fix skipping
                HubResponsivePair(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalSpacing = 8.dp,
                    verticalSpacing = 8.dp,
                    firstWeight = 1.2f,
                    secondWeight = 1f,
                    first = { mod ->
                        OutlinedButton(
                            onClick = onCalibrateSensor,
                            modifier = mod.minActionHeight(42.dp),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(15.dp), tint = HubAccent)
                            Spacer(Modifier.width(4.dp))
                            Text("Kalibrasi Sensor", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    },
                    second = { mod ->
                        OutlinedButton(
                            onClick = onFeedOneLabel,
                            modifier = mod.minActionHeight(42.dp),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp), tint = SuccessGreen)
                            Spacer(Modifier.width(4.dp))
                            Text("Uji Feed 1x", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                )
            }
        }

        // Live Realistic Preview
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pratinjau Label ${currentLabelWidth} x ${currentLabelHeight} mm", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = HubInkPrimary)
                    Surface(
                        color = HubBlueSoft,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            "Offset: X ${preferences.offsetX}mm, Y ${preferences.offsetY}mm",
                            fontSize = 11.sp,
                            color = HubAccent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Realistic Label Simulation Card (Besar & Jelas)
                val labelAspect = (currentLabelWidth.toFloat() / currentLabelHeight.toFloat()).coerceIn(1.1f, 2.5f)
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.94f)
                        .aspectRatio(labelAspect)
                        .border(1.2.dp, Color(0xFFCBD5E1), RoundedCornerShape(6.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    val pxOffsetX = (preferences.offsetX * 2).dp
                    val pxOffsetY = (preferences.offsetY * 2).dp
                    val barcodeDpHeight = (preferences.barcodeHeightDots * 1.05f).coerceIn(48f, 75f).dp

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .offset(x = pxOffsetX, y = pxOffsetY)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // 1. Paling atas: Nama Barang (Besar & Jelas)
                        Text(
                            activeItem.name,
                            fontSize = if (preferences.fontSizeLevel >= 3) 17.sp else 15.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = Color.Black
                        )

                        // 2. Barcode scan lines (Besar, padat & tinggi)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            BarcodeVisualGraphic(height = barcodeDpHeight, barScale = 1.9f)
                            Spacer(Modifier.height(2.dp))
                            // 3. Di bawahnya barcode: SKU (Besar & Jelas)
                            Text(
                                activeItem.sku.ifBlank { activeItem.effectiveBarcode },
                                fontSize = if (preferences.fontSizeLevel >= 3) 14.sp else 12.5.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black
                            )
                        }

                        // 4. Di bawahnya: Harga (Sangat Besar & Tebal)
                        Text(
                            formatRupiah(currentPrice),
                            fontSize = if (preferences.fontSizeLevel >= 3) 24.sp else 21.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black
                        )
                    }
                }
            }
        }

        // Selection & Editable Price Controls
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spec.cardPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (isCustomMode) "Input Label Manual" else "Pilih Produk dari Master",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = HubInkPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { isCustomMode = !isCustomMode },
                        modifier = Modifier.minActionHeight(40.dp)
                    ) {
                        Text(if (isCustomMode) "Pilih Master" else "Mode Manual", fontSize = 12.sp)
                    }
                }

                if (!isCustomMode) {
                    if (items.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Belum ada master barang.", fontSize = 12.sp, color = HubInkMuted)
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = onGoToBarang,
                                modifier = Modifier.minActionHeight(42.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                            ) {
                                Text("Buka Menu Barang")
                            }
                        }
                    } else {
                        var pdaSearchInput by remember { mutableStateOf("") }
                        val submitPdaBarcode = {
                            val q = pdaSearchInput.trim()
                            if (q.isNotBlank()) {
                                val matched = items.firstOrNull {
                                    it.barcode.equals(q, ignoreCase = true) ||
                                        it.sku.equals(q, ignoreCase = true) ||
                                        it.effectiveBarcode.equals(q, ignoreCase = true)
                                } ?: items.firstOrNull {
                                    it.name.contains(q, ignoreCase = true) ||
                                        it.sku.contains(q, ignoreCase = true) ||
                                        it.barcode.contains(q, ignoreCase = true)
                                }
                                if (matched != null) {
                                    selectedItem = matched
                                    pdaSearchInput = ""
                                }
                                focusManager.clearFocus()
                            }
                        }
                        OutlinedTextField(
                            value = pdaSearchInput,
                            onValueChange = { input ->
                                pdaSearchInput = input
                                val matched = items.firstOrNull {
                                    it.barcode.equals(input.trim(), ignoreCase = true) ||
                                        it.sku.equals(input.trim(), ignoreCase = true) ||
                                        it.effectiveBarcode.equals(input.trim(), ignoreCase = true)
                                }
                                if (matched != null) {
                                    selectedItem = matched
                                }
                            },
                            label = { Text("Scan Barcode PDA / Cari Barang") },
                            placeholder = { Text("Scan stiker barcode atau ketik SKU...") },
                            leadingIcon = { Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = HubAccent) },
                            trailingIcon = {
                                if (pdaSearchInput.isNotBlank()) {
                                    IconButton(
                                        onClick = { pdaSearchInput = "" },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { submitPdaBarcode() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .pdaScannerEnter { submitPdaBarcode() }
                        )

                        Text("Barang Terpilih:", fontSize = 12.sp, color = HubInkMuted)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = HubSubtleBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(activeItem.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = HubInkPrimary)
                                Text("SKU: ${activeItem.sku} | Barcode: ${activeItem.effectiveBarcode}", fontSize = 11.sp, color = HubInkMuted)
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        label = { Text("1. Nama Barang (Paling Atas)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier
                            .fillMaxWidth()
                            .pdaFormFieldOrder(focusManager)
                    )
                    OutlinedTextField(
                        value = customBarcode,
                        onValueChange = { customBarcode = it },
                        label = { Text("2. Nilai Barcode Scan") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier
                            .fillMaxWidth()
                            .pdaFormFieldOrder(focusManager)
                    )
                    OutlinedTextField(
                        value = customSku,
                        onValueChange = { customSku = it },
                        label = { Text("3. Kode SKU (Di Bawah Barcode)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier
                            .fillMaxWidth()
                            .pdaFormFieldOrder(focusManager)
                    )
                }

                // ==========================================
                // HARGA BISA DI RUBAH JIKA TIDAK SESUAI
                // ==========================================
                NumericOutlinedTextField(
                    value = customPriceStr,
                    onValueChange = { customPriceStr = it },
                    separator = '.',
                    label = { Text("4. Harga Satuan (Bisa Dirubah)") },
                    placeholder = { Text("Ketik harga baru jika tidak sesuai...") },
                    prefix = { Text("Rp ", fontWeight = FontWeight.Bold, color = HubStatusWarning) },
                    supportingText = {
                        Text("Harga dapat dirubah langsung sebelum dicetak atau ditambahkan ke antrean", color = HubAccent, fontSize = 11.sp)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager, moveNextOnEnter = false)
                )

                // Quantity selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Jumlah Salinan Cetak:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = { if (copies > 1) copies-- },
                            modifier = Modifier.size(44.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("-", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "$copies",
                            modifier = Modifier.padding(horizontal = 12.dp),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(
                            onClick = { copies++ },
                            modifier = Modifier.size(44.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("+", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Action Buttons: Print Now & Add to Queue
                HubResponsivePair(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalSpacing = 10.dp,
                    verticalSpacing = 8.dp,
                    first = { mod ->
                        OutlinedButton(
                            onClick = { onAddToQueue(activeItem, copies) },
                            modifier = mod.minActionHeight(44.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Ke Antrean", fontSize = 12.sp)
                        }
                    },
                    second = { mod ->
                        Button(
                            onClick = { onDirectPrint(activeItem, copies, currentPrice) },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            modifier = mod.minActionHeight(44.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Cetak Sekarang", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }
        }
    }
}

// =========================================================================
// 2. TAB MENU ANTREAN
// =========================================================================
@Composable
private fun AntreanTabContent(
    queue: List<QueueItem>,
    onUpdateCopies: (Item, Int) -> Unit,
    onEditPrice: (Item) -> Unit,
    onRemoveItem: (Item) -> Unit,
    onClearQueue: () -> Unit,
    onPrintAll: () -> Unit,
    onPrintSingle: (Item, Int) -> Unit,
    onGoToBarang: () -> Unit
) {
    val spec = LocalHubViewportSpec.current
    if (queue.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(spec.screenPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.FormatListNumbered,
                    contentDescription = null,
                    modifier = Modifier.size(if (spec.isCompactPda) 42.dp else 54.dp),
                    tint = HubInkMuted.copy(alpha = 0.5f)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Antrean Cetak Masih Kosong",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = HubInkPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Pilih barang dari menu 'Barang' atau masukkan di menu 'Cetak' untuk mengantrekan pencetakan label.",
                    fontSize = 12.sp,
                    color = HubInkMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onGoToBarang,
                    modifier = Modifier.minActionHeight(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) {
                    Icon(Icons.Default.Inventory2, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pilih dari Master Barang")
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = spec.screenPadding, vertical = spec.itemSpacing)
        ) {
            // Header Stats Card
            val totalCopies = queue.sumOf { it.copies }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = HubBlueSoft),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spec.cardPadding),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        Text(
                            "${queue.size} Jenis Produk ($totalCopies Label)",
                            fontWeight = FontWeight.Bold,
                            fontSize = if (spec.isCompactPda) 13.5.sp else 15.sp,
                            color = HubAccent
                        )
                        Text(
                            "Ketuk harga untuk merubah jika tidak sesuai",
                            fontSize = 11.sp,
                            color = HubInkMuted
                        )
                    }

                    OutlinedButton(
                        onClick = onClearQueue,
                        modifier = Modifier.minActionHeight(42.dp),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp), tint = HubStatusError)
                        Spacer(Modifier.width(4.dp))
                        Text("Kosongkan", fontSize = 11.sp, color = HubStatusError)
                    }
                }
            }

            Spacer(Modifier.height(spec.itemSpacing))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(queue, key = { it.item.id }) { qItem ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
                        shape = RoundedCornerShape(10.dp),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        val infoBlock: @Composable (Modifier) -> Unit = { mod ->
                            Column(modifier = mod) {
                                Text(
                                    qItem.item.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = if (spec.isNarrowWidth) 2 else 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = HubInkPrimary
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "SKU: ${qItem.item.sku} | BC: ${qItem.item.effectiveBarcode}",
                                    fontSize = 11.sp,
                                    color = HubInkMuted,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .minActionHeight(36.dp)
                                        .clickable { onEditPrice(qItem.item) }
                                ) {
                                    Text(
                                        formatRupiah(qItem.item.price),
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = HubStatusWarning
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "Ubah Harga",
                                        tint = HubAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }

                        val controlsBlock: @Composable () -> Unit = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onUpdateCopies(qItem.item, qItem.copies - 1) },
                                    modifier = Modifier.size(44.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("-", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    "${qItem.copies}",
                                    modifier = Modifier.padding(horizontal = 6.dp),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HubInkPrimary
                                )
                                OutlinedButton(
                                    onClick = { onUpdateCopies(qItem.item, qItem.copies + 1) },
                                    modifier = Modifier.size(44.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("+", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                                IconButton(
                                    onClick = { onPrintSingle(qItem.item, qItem.copies) },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Default.Print, contentDescription = "Cetak", tint = HubStatusSuccess)
                                }
                                IconButton(
                                    onClick = { onRemoveItem(qItem.item) },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Default.Clear, contentDescription = "Hapus", tint = HubInkMuted)
                                }
                            }
                        }

                        if (spec.isNarrowWidth) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(spec.cardPadding),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                infoBlock(Modifier.fillMaxWidth())
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    controlsBlock()
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(spec.cardPadding),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                infoBlock(Modifier.weight(1f))
                                controlsBlock()
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 3. TAB MENU BARANG
// =========================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BarangTabContent(
    items: List<Item>,
    searchQuery: String,
    onSearchChanged: (String) -> Unit,
    onPreview: (Item) -> Unit,
    onEdit: (Item) -> Unit,
    onDelete: (Item) -> Unit,
    onAddToQueue: (Item) -> Unit,
    onDirectPrint: (Item) -> Unit,
    onSyncGas: () -> Unit,
    onAddItem: () -> Unit
) {
    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current
    Column(modifier = Modifier.fillMaxSize()) {
        // Search Bar & Stats Header
        Surface(
            color = HubSurfaceColor,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChanged,
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaScannerEnter { focusManager.clearFocus() }
                        .testTag("input_search_barcode_item"),
                    placeholder = { Text("Cari SKU, Barcode, atau Nama Produk…", fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = HubInkMuted)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChanged("") },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(Icons.Default.Clear, contentDescription = "Hapus teks")
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(Modifier.height(6.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        "Total: ${items.size} barang terdaftar",
                        fontSize = 11.5.sp,
                        color = HubInkMuted,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(
                            onClick = onSyncGas,
                            modifier = Modifier.minActionHeight(40.dp)
                        ) {
                            Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sinkron GAS", fontSize = 12.sp)
                        }
                        TextButton(
                            onClick = onAddItem,
                            modifier = Modifier.minActionHeight(40.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // List
        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(spec.screenPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Inventory2, contentDescription = null, modifier = Modifier.size(44.dp), tint = HubInkMuted.copy(alpha = 0.5f))
                    Spacer(Modifier.height(10.dp))
                    Text(
                        if (searchQuery.isBlank()) "Belum ada item master tersimpan" else "Item tidak ditemukan",
                        fontWeight = FontWeight.SemiBold,
                        color = HubInkPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Ketuk 'Tambah' untuk menambah manual atau 'Sinkron GAS' dari Google Sheets",
                        fontSize = 12.sp,
                        color = HubInkMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onSyncGas,
                        modifier = Modifier.minActionHeight(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ambil Master dari Google Sheets")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = spec.screenPadding, end = spec.screenPadding, top = 8.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    BarcodeItemCard(
                        item = item,
                        onPreview = { onPreview(item) },
                        onEdit = { onEdit(item) },
                        onDelete = { onDelete(item) },
                        onAddToQueue = { onAddToQueue(item) },
                        onDirectPrint = { onDirectPrint(item) }
                    )
                }
            }
        }
    }
}

// =========================================================================
// 4. TAB MENU SETTING POSISI LABEL & KALIBRASI
// =========================================================================
@Composable
private fun SettingPosisiLabelTabContent(
    preferences: com.example.modules.barcode.printer.PrinterPreferences,
    printerStatus: PrinterStatus,
    onRequestBluetooth: () -> Unit,
    onPrintTestCalibration: () -> Unit,
    onCalibrateSensor: () -> Unit,
    onFeedOneLabel: () -> Unit,
    onResetToStandard: () -> Unit,
    onSetProtocol: (String) -> Unit
) {
    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    var storeHeader by remember { mutableStateOf(preferences.storeHeader) }
    var showStore by remember { mutableStateOf(preferences.showStoreName) }
    var showPrice by remember { mutableStateOf(preferences.showPrice) }
    var labelWidth by remember { mutableIntStateOf(preferences.labelWidthMm) }
    var labelHeight by remember { mutableIntStateOf(preferences.labelHeightMm) }
    var density by remember { mutableFloatStateOf(preferences.printDensity.toFloat()) }
    var offsetX by remember { mutableFloatStateOf(preferences.offsetX.toFloat()) }
    var offsetY by remember { mutableFloatStateOf(preferences.offsetY.toFloat()) }
    var barcodeHeightDots by remember { mutableFloatStateOf(preferences.barcodeHeightDots.toFloat()) }
    var fontSizeLevel by remember { mutableIntStateOf(preferences.fontSizeLevel) }
    var gapMm by remember { mutableIntStateOf(preferences.gapMm) }
    var antiJumpMode by remember { mutableStateOf(preferences.antiJumpMode) }
    var printerProtocol by remember { mutableStateOf(preferences.printerProtocol) }

    var saveNotification by remember { mutableStateOf(false) }

    fun applySettings() {
        preferences.storeHeader = storeHeader
        preferences.showStoreName = showStore
        preferences.showPrice = showPrice
        preferences.markSizeExplicitlySet(labelWidth, labelHeight)
        preferences.printDensity = density.roundToInt()
        preferences.offsetX = offsetX.roundToInt()
        preferences.offsetY = offsetY.roundToInt()
        preferences.barcodeHeightDots = barcodeHeightDots.roundToInt()
        preferences.fontSizeLevel = fontSizeLevel
        preferences.gapMm = gapMm
        preferences.antiJumpMode = antiJumpMode
        preferences.markProtocolExplicitlySet(printerProtocol)
        onSetProtocol(printerProtocol)
        saveNotification = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(spec.screenPadding),
        verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)
    ) {
        if (saveNotification) {
            Surface(
                color = SuccessGreen.copy(alpha = 0.15f),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SuccessGreen)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = SuccessGreen)
                    Spacer(Modifier.width(8.dp))
                    Text("Pengaturan posisi label berhasil disimpan!", color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // 1. Live Visual Calibration Preview
        // Format: Nama barang -> Barcode scan -> SKU -> Harga (Besar & Jelas)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spec.cardPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Pratinjau Posisi Kalibrasi Label", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = HubInkPrimary)
                Text("Ukuran Fisik: ${labelWidth} x ${labelHeight} mm", fontSize = 11.5.sp, color = HubInkMuted)

                Spacer(Modifier.height(14.dp))

                // Simulated Label with Coordinate Boundary
                val labelAspect = (labelWidth.toFloat() / labelHeight.toFloat()).coerceIn(1.1f, 2.5f)
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .aspectRatio(labelAspect)
                        .border(1.5.dp, Color(0xFF3B82F6), RoundedCornerShape(6.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    val pxOffsetX = (offsetX.roundToInt() * 2).dp
                    val pxOffsetY = (offsetY.roundToInt() * 2).dp
                    val barcodeDpHeight = (barcodeHeightDots * 1.05f).coerceIn(48f, 75f).dp

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .offset(x = pxOffsetX, y = pxOffsetY)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // 1. Paling atas: Nama barang (Besar & Jelas)
                        Text(
                            "T-shirt Black",
                            fontSize = if (fontSizeLevel >= 3) 17.sp else 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black
                        )

                        // 2. Barcode representation (Tinggi & Padat)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            BarcodeVisualGraphic(height = barcodeDpHeight, barScale = 1.9f)
                            Spacer(Modifier.height(2.dp))
                            // 3. Di bawahnya: SKU (Besar & Jelas)
                            Text(
                                "202306150001",
                                fontSize = if (fontSizeLevel >= 3) 14.sp else 12.5.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black
                            )
                        }

                        // 4. Di bawahnya: Harga (Sangat Besar & Tebal)
                        Text(
                            "Rp 45.000",
                            fontSize = if (fontSizeLevel >= 3) 24.sp else 21.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    "Garis biru mensimulasikan batas fisik label ${labelWidth}x${labelHeight}mm",
                    fontSize = 11.sp,
                    color = HubInkMuted
                )
            }
        }

        // 2. Setting Posisi (Offset X & Y)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spec.cardPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Kalibrasi Posisi Label (Offset)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = HubInkPrimary)
                Text(
                    "Geser nilai offset bila hasil cetak terlalu ke kiri/kanan atau atas/bawah pada printer EPPOS.",
                    fontSize = 12.sp,
                    color = HubInkMuted
                )

                // Offset Horizontal X
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Offset Horizontal (X):", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = HubInkPrimary)
                    Text(
                        "${offsetX.roundToInt()} mm (${if (offsetX.roundToInt() > 0) "Kanan" else if (offsetX.roundToInt() < 0) "Kiri" else "Pas"})",
                        fontWeight = FontWeight.Bold,
                        color = HubAccent,
                        fontSize = 13.sp
                    )
                }
                Slider(
                    value = offsetX,
                    onValueChange = {
                        offsetX = it
                        saveNotification = false
                    },
                    valueRange = -10f..10f,
                    steps = 19
                )

                // Offset Vertikal Y
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Offset Vertikal (Y):", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = HubInkPrimary)
                    Text(
                        "${offsetY.roundToInt()} mm (${if (offsetY.roundToInt() > 0) "Bawah" else if (offsetY.roundToInt() < 0) "Atas" else "Pas"})",
                        fontWeight = FontWeight.Bold,
                        color = HubAccent,
                        fontSize = 13.sp
                    )
                }
                Slider(
                    value = offsetY,
                    onValueChange = {
                        offsetY = it
                        saveNotification = false
                    },
                    valueRange = -10f..10f,
                    steps = 19
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = {
                            offsetX = 0f
                            offsetY = 0f
                            saveNotification = false
                        },
                        modifier = Modifier.minActionHeight(42.dp)
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset Posisi (0, 0)", fontSize = 12.sp)
                    }
                }
            }
        }

        // 3. Setting Ukuran Barcode & Font
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spec.cardPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Pengaturan Ukuran Barcode & Font", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = HubInkPrimary)
                Text(
                    "Tingkatkan tinggi barcode agar mudah di-scan dan perbesar font agar terbaca jelas.",
                    fontSize = 12.sp,
                    color = HubInkMuted
                )

                // Tinggi Barcode Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tinggi Barcode:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = HubInkPrimary)
                    Text(
                        "${barcodeHeightDots.roundToInt()} dots (${if (barcodeHeightDots.roundToInt() >= 62) "Ekstra Besar" else if (barcodeHeightDots.roundToInt() >= 52) "Besar (Default)" else "Standar"})",
                        fontWeight = FontWeight.Bold,
                        color = HubAccent,
                        fontSize = 13.sp
                    )
                }
                Slider(
                    value = barcodeHeightDots,
                    onValueChange = {
                        barcodeHeightDots = it
                        saveNotification = false
                    },
                    valueRange = 40f..75f,
                    steps = 34
                )

                // Ukuran Font Selection
                Text("Tingkat Ukuran Huruf (Font):", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = HubInkPrimary)
                val fontOptions = listOf(
                    Pair(1, "Standar"),
                    Pair(2, "Besar (Rekomendasi)"),
                    Pair(3, "Ekstra Besar")
                )
                HubResponsiveThree(
                    first = { mod ->
                        val (level, title) = fontOptions[0]
                        val isSelected = fontSizeLevel == level
                        Surface(
                            onClick = {
                                fontSizeLevel = level
                                saveNotification = false
                            },
                            modifier = mod.minActionHeight(42.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) BrandBlue else HubSubtleBg,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) BrandBlue else HubCardBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    title,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else HubInkPrimary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    },
                    second = { mod ->
                        val (level, title) = fontOptions[1]
                        val isSelected = fontSizeLevel == level
                        Surface(
                            onClick = {
                                fontSizeLevel = level
                                saveNotification = false
                            },
                            modifier = mod.minActionHeight(42.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) BrandBlue else HubSubtleBg,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) BrandBlue else HubCardBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    title,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else HubInkPrimary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    },
                    third = { mod ->
                        val (level, title) = fontOptions[2]
                        val isSelected = fontSizeLevel == level
                        Surface(
                            onClick = {
                                fontSizeLevel = level
                                saveNotification = false
                            },
                            modifier = mod.minActionHeight(42.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) BrandBlue else HubSubtleBg,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) BrandBlue else HubCardBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    title,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else HubInkPrimary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                )

                // Presets Ukuran Label
                Text("Preset Ukuran Kertas Label:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = HubInkPrimary)
                val sizePresets = listOf(
                    Triple(33, 15, "33x15 mm (Standar)"),
                    Triple(40, 30, "40x30 mm"),
                    Triple(50, 30, "50x30 mm")
                )
                HubResponsiveThree(
                    first = { mod ->
                        val (w, h, label) = sizePresets[0]
                        val isSelected = labelWidth == w && labelHeight == h
                        OutlinedButton(
                            onClick = {
                                labelWidth = w
                                labelHeight = h
                                saveNotification = false
                            },
                            modifier = mod.minActionHeight(42.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = if (isSelected) ButtonDefaults.outlinedButtonColors(containerColor = HubBlueSoft) else ButtonDefaults.outlinedButtonColors()
                        ) {
                            Text(label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                        }
                    },
                    second = { mod ->
                        val (w, h, label) = sizePresets[1]
                        val isSelected = labelWidth == w && labelHeight == h
                        OutlinedButton(
                            onClick = {
                                labelWidth = w
                                labelHeight = h
                                saveNotification = false
                            },
                            modifier = mod.minActionHeight(42.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = if (isSelected) ButtonDefaults.outlinedButtonColors(containerColor = HubBlueSoft) else ButtonDefaults.outlinedButtonColors()
                        ) {
                            Text(label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                        }
                    },
                    third = { mod ->
                        val (w, h, label) = sizePresets[2]
                        val isSelected = labelWidth == w && labelHeight == h
                        OutlinedButton(
                            onClick = {
                                labelWidth = w
                                labelHeight = h
                                saveNotification = false
                            },
                            modifier = mod.minActionHeight(42.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = if (isSelected) ButtonDefaults.outlinedButtonColors(containerColor = HubBlueSoft) else ButtonDefaults.outlinedButtonColors()
                        ) {
                            Text(label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                )
            }
        }

        // 4. Card Solusi Anti-Lompat Label & Kalibrasi Sensor
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spec.cardPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = HubAccent, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Solusi Printer Melompat Label & Kalibrasi Sensor", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = HubInkPrimary)
                }

                Surface(
                    color = HubBlueSoft,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "Mengapa printer melompat label atau jarak jadi 1,5?",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = HubAccent
                        )
                        Text(
                            "1. Printer RPP02 menggunakan protokol ESC1 (seperti di OpenLabel). Jika menggunakan TSPL, printer akan keluar banyak kertas karena tidak mendukung bahasa TSPL.\n2. Jarak 1,5 label di ESC1 sebelumnya terjadi karena jarak baris terlalu renggang & belum mengirim perintah sensor gap (GS FF).\nSolusi: Gunakan Mode ESC1 (RPP02) yang kini sudah disesuaikan persis dengan OpenLabel, menggunakan GS FF agar tepat 1 label (15mm).",
                            fontSize = 11.sp,
                            color = HubInkPrimary,
                            lineHeight = 16.sp
                        )
                    }
                }

                // Protokol Printer Selection
                Text("Pilihan Mode Protokol Printer:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = HubInkPrimary)
                HubResponsivePair(
                    horizontalSpacing = 8.dp,
                    firstWeight = 1.15f,
                    secondWeight = 0.85f,
                    first = { mod ->
                        val isEsc = printerProtocol == "ESC_POS"
                        Surface(
                            onClick = {
                                printerProtocol = "ESC_POS"
                                saveNotification = false
                            },
                            modifier = mod.minActionHeight(44.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = if (isEsc) SuccessGreen else HubSubtleBg,
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, if (isEsc) SuccessGreen else HubCardBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "Mode ESC1 (RPP02)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isEsc) Color.White else HubInkPrimary
                                )
                                Text(
                                    "Sesuai OpenLabel: Gap GS FF",
                                    fontSize = 10.sp,
                                    color = if (isEsc) Color.White.copy(alpha = 0.95f) else HubStatusSuccess,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    },
                    second = { mod ->
                        val isTspl = printerProtocol == "TSPL"
                        Surface(
                            onClick = {
                                printerProtocol = "TSPL"
                                saveNotification = false
                            },
                            modifier = mod.minActionHeight(44.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = if (isTspl) BrandBlue else HubSubtleBg,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isTspl) BrandBlue else HubCardBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "Mode TSPL",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isTspl) Color.White else HubInkPrimary
                                )
                                Text(
                                    "Hanya printer TSC / Zebra",
                                    fontSize = 10.sp,
                                    color = if (isTspl) Color.White.copy(alpha = 0.9f) else HubInkMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mode Anti-Lompat (SET TEAR OFF)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = HubInkPrimary)
                        Text("Cegah printer memajukan label ekstra ke pemotong", fontSize = 11.sp, color = HubInkMuted)
                    }
                    Switch(
                        checked = antiJumpMode,
                        onCheckedChange = {
                            antiJumpMode = it
                            saveNotification = false
                        }
                    )
                }

                HubResponsivePair(
                    horizontalSpacing = 8.dp,
                    firstWeight = 1.3f,
                    secondWeight = 0.8f,
                    first = { mod ->
                        Button(
                            onClick = {
                                labelWidth = 33
                                labelHeight = 15
                                gapMm = 2
                                offsetX = 0f
                                offsetY = 0f
                                antiJumpMode = true
                                printerProtocol = "TSPL"
                                applySettings()
                                onResetToStandard()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = mod.minActionHeight(42.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Reset TSPL 33x15 & Kalibrasi", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    second = { mod ->
                        OutlinedButton(
                            onClick = onFeedOneLabel,
                            shape = RoundedCornerShape(8.dp),
                            modifier = mod.minActionHeight(42.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp), tint = HubStatusSuccess)
                            Spacer(Modifier.width(4.dp))
                            Text("Uji 1 Label", fontSize = 11.sp)
                        }
                    }
                )
            }
        }

        // 5. Setting Teks & Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spec.cardPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Pengaturan Teks & Konten Label", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                OutlinedTextField(
                    value = storeHeader,
                    onValueChange = {
                        storeHeader = it
                        saveNotification = false
                    },
                    label = { Text("Teks Header Toko") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager, moveNextOnEnter = false) {
                            focusManager.clearFocus()
                        }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tampilkan Nama Toko di Label", fontSize = 13.sp)
                    Switch(
                        checked = showStore,
                        onCheckedChange = {
                            showStore = it
                            saveNotification = false
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tampilkan Harga Produk di Label", fontSize = 13.sp)
                    Switch(
                        checked = showPrice,
                        onCheckedChange = {
                            showPrice = it
                            saveNotification = false
                        }
                    )
                }
            }
        }

        // 4. Setting Hardware & Kepadatan
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spec.cardPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Pengaturan Printer Thermal", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = HubInkPrimary)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text("Printer Bluetooth:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = HubInkPrimary)
                        val statusDesc = when (printerStatus) {
                            is PrinterStatus.Connected -> "Terhubung"
                            is PrinterStatus.Connecting -> "Menghubungkan..."
                            is PrinterStatus.Error -> "Gagal"
                            is PrinterStatus.Disconnected -> "Belum Terhubung"
                        }
                        Text(statusDesc, fontSize = 11.5.sp, color = HubInkMuted)
                    }
                    Button(
                        onClick = onRequestBluetooth,
                        modifier = Modifier.minActionHeight(42.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                    ) {
                        Icon(Icons.Default.Bluetooth, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pilih Printer", fontSize = 12.sp)
                    }
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Kepadatan Cetak (Density):", fontSize = 13.sp, color = HubInkPrimary)
                    Text("${density.roundToInt()}", fontWeight = FontWeight.Bold, color = HubAccent)
                }
                Slider(
                    value = density,
                    onValueChange = {
                        density = it
                        saveNotification = false
                    },
                    valueRange = 1f..15f,
                    steps = 13
                )
            }
        }

        // 5. Test Print & Save Action Buttons
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    applySettings()
                    onPrintTestCalibration()
                },
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .minActionHeight(44.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Cetak Label Kalibrasi Uji Coba", fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { applySettings() },
                colors = ButtonDefaults.buttonColors(containerColor = BrandDarkBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .minActionHeight(44.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Simpan Pengaturan Posisi")
            }
        }

        Spacer(Modifier.height(30.dp))
    }
}

// =========================================================================
// HELPER COMPOSABLES & DIALOGS
// =========================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BarcodeItemCard(
    item: Item,
    onPreview: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAddToQueue: () -> Unit,
    onDirectPrint: () -> Unit
) {
    val spec = LocalHubViewportSpec.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPreview() },
        colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(10.dp)
    ) {
        if (spec.isNarrowWidth) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spec.cardPadding),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    item.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = HubInkPrimary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        "SKU: ${item.sku}",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = HubInkMuted
                    )
                    if (item.barcode.isNotBlank() && item.barcode != item.sku) {
                        Text(
                            "BC: ${item.barcode}",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = HubInkMuted
                        )
                    }
                }
                Text(
                    formatRupiah(item.price),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = HubStatusWarning
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(onClick = onAddToQueue, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Default.Add, contentDescription = "Tambah Antrean", tint = HubAccent)
                    }
                    IconButton(onClick = onDirectPrint, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Default.Print, contentDescription = "Cetak 1x", tint = HubStatusSuccess)
                    }
                    IconButton(onClick = onPreview, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Default.Visibility, contentDescription = "Pratinjau", tint = HubInkMuted, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Ubah", tint = HubInkMuted, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = HubStatusError, modifier = Modifier.size(18.dp))
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spec.cardPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        item.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = HubInkPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "SKU: ${item.sku}",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = HubInkMuted
                        )
                        if (item.barcode.isNotBlank() && item.barcode != item.sku) {
                            Text(
                                "BC: ${item.barcode}",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = HubInkMuted
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        formatRupiah(item.price),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = HubStatusWarning
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onAddToQueue, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Default.Add, contentDescription = "Tambah Antrean", tint = HubAccent)
                    }
                    IconButton(onClick = onDirectPrint, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Default.Print, contentDescription = "Cetak 1x", tint = HubStatusSuccess)
                    }
                    IconButton(onClick = onPreview, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Default.Visibility, contentDescription = "Pratinjau", tint = HubInkMuted, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Ubah", tint = HubInkMuted, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = HubStatusError, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun BarcodeVisualGraphic(
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 58.dp,
    barScale: Float = 1.9f
) {
    // Dense realistic retail barcode pattern (EAN-13 / Code-128 style)
    val barPattern = remember {
        listOf(
            2, 1, 1, 2, 3, 1, 1, 2, 2, 1, 3, 2, 1, 1, 2, 1, 3, 1, 2, 2, 1, 1, 1, 3,
            2, 1, 2, 2, 1, 3, 1, 1, 2, 1, 1, 2, 3, 2, 1, 1, 2, 1, 3, 1, 2, 2, 1, 1,
            1, 2, 3, 1, 2, 1, 1, 3, 2, 1, 2, 2, 1, 1, 3, 1, 2, 1, 1, 2, 2, 3, 1, 2
        )
    }
    Row(
        modifier = modifier
            .fillMaxWidth(0.96f)
            .height(height),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        barPattern.forEachIndexed { index, widthUnit ->
            val isBar = index % 2 == 0
            Box(
                modifier = Modifier
                    .width((widthUnit * barScale).dp)
                    .height(height)
                    .background(if (isBar) Color.Black else Color.Transparent)
            )
        }
    }
}

@Composable
fun LabelPreviewDialog(
    item: Item,
    preferences: com.example.modules.barcode.printer.PrinterPreferences,
    onDismiss: () -> Unit,
    onPrint: (copies: Int, customPrice: Double) -> Unit
) {
    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current
    var copies by remember { mutableIntStateOf(preferences.defaultCopies) }
    var priceStr by remember { mutableStateOf(item.price.toLong().toString()) }
    val currentPrice = priceStr.toDoubleOrNull() ?: item.price

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.hubAdaptiveDialogWidth(),
        confirmButton = {
            Button(
                onClick = { onPrint(copies, currentPrice) },
                modifier = Modifier.minActionHeight(42.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
            ) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Cetak ($copies Label)")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minActionHeight(42.dp)
            ) { Text("Batal") }
        },
        title = {
            Text("Pratinjau Label 33x15mm", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Realistic label simulation (Besar & Jelas)
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .aspectRatio(33f / 15f)
                        .border(1.dp, Color.LightGray, RoundedCornerShape(6.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    val pxOffsetX = (preferences.offsetX * 2).dp
                    val pxOffsetY = (preferences.offsetY * 2).dp
                    val barcodeDpHeight = (preferences.barcodeHeightDots * 1.05f).coerceIn(48f, 75f).dp

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .offset(x = pxOffsetX, y = pxOffsetY)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // 1. Paling atas: Nama Barang (Besar & Jelas)
                        Text(
                            item.name,
                            fontSize = if (preferences.fontSizeLevel >= 3) 17.sp else 15.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = Color.Black
                        )

                        // 2. Barcode lines visual simulation (Besar, padat & tinggi)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            BarcodeVisualGraphic(height = barcodeDpHeight, barScale = 1.9f)
                            Spacer(Modifier.height(2.dp))
                            // 3. Di bawahnya: SKU (Besar & Jelas)
                            Text(
                                item.sku.ifBlank { item.effectiveBarcode },
                                fontSize = if (preferences.fontSizeLevel >= 3) 14.sp else 12.5.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black
                            )
                        }

                        // 4. Di bawahnya: Harga (Sangat Besar & Tebal)
                        Text(
                            formatRupiah(currentPrice),
                            fontSize = if (preferences.fontSizeLevel >= 3) 24.sp else 21.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Editable Price
                NumericOutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    separator = '.',
                    imeAction = ImeAction.Done,
                    label = { Text("Harga Cetak (Bisa Dirubah)") },
                    prefix = { Text("Rp ", fontWeight = FontWeight.Bold, color = AccentAmber) },
                    supportingText = { Text("Ubah harga jika tidak sesuai dengan label", fontSize = 10.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager, moveNextOnEnter = false) {
                            focusManager.clearFocus()
                        }
                )

                Spacer(Modifier.height(6.dp))

                // Quantity selector
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        if (spec.isNarrowWidth) "Salinan: " else "Jumlah Salinan: ",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedButton(
                        onClick = { if (copies > 1) copies-- },
                        modifier = Modifier.size(44.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("-", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "$copies",
                        modifier = Modifier.padding(horizontal = 12.dp),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = { copies++ },
                        modifier = Modifier.size(44.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("+", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    )
}

@Composable
fun AddEditItemDialog(
    item: Item?,
    onDismiss: () -> Unit,
    onSave: (Item) -> Unit
) {
    val focusManager = LocalFocusManager.current
    var sku by remember { mutableStateOf(item?.sku ?: "") }
    var barcode by remember { mutableStateOf(item?.barcode ?: "") }
    var name by remember { mutableStateOf(item?.name ?: "") }
    var priceStr by remember { mutableStateOf(item?.price?.toLong()?.toString() ?: "") }

    fun submitItem() {
        if (sku.isBlank() || name.isBlank()) return
        val p = priceStr.toDoubleOrNull() ?: 0.0
        onSave(
            Item(
                id = item?.id ?: 0L,
                sku = sku.trim(),
                barcode = barcode.trim(),
                name = name.trim(),
                price = p
            )
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.hubAdaptiveDialogWidth(),
        confirmButton = {
            Button(
                onClick = { submitItem() },
                enabled = sku.isNotBlank() && name.isNotBlank(),
                modifier = Modifier.minActionHeight(42.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minActionHeight(42.dp)
            ) { Text("Batal") }
        },
        title = {
            Text(if (item == null) "Tambah Item Master" else "Edit Item Master", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = sku,
                    onValueChange = { sku = it },
                    label = { Text("Kode SKU (Wajib)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Next) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager)
                )
                OutlinedTextField(
                    value = barcode,
                    onValueChange = { barcode = it },
                    label = { Text("Barcode EAN/UPC (Opsional)") },
                    placeholder = { Text("Kosongkan jika sama dengan SKU") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Next) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager)
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Barang / Deskripsi") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Next) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager)
                )
                NumericOutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    separator = '.',
                    imeAction = ImeAction.Done,
                    label = { Text("Harga Satuan (Rp)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pdaFormFieldOrder(focusManager, moveNextOnEnter = false) {
                            submitItem()
                        }
                )
            }
        }
    )
}

@SuppressLint("MissingPermission")
@Composable
fun BluetoothDevicePickerDialog(
    devices: List<BluetoothDevice>,
    onSelectDevice: (BluetoothDevice) -> Unit,
    onDismiss: () -> Unit
) {
    val spec = LocalHubViewportSpec.current
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.hubAdaptiveDialogWidth(),
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minActionHeight(42.dp)
            ) { Text("Tutup") }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Bluetooth, contentDescription = null, tint = HubAccent)
                Spacer(Modifier.width(8.dp))
                Text("Pilih Printer Bluetooth", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            if (devices.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Tidak ada printer Bluetooth yang terpasang (paired).",
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Buka Pengaturan Android -> Bluetooth, pasangkan printer thermal EPPOS terlebih dahulu.",
                        fontSize = 11.sp,
                        color = HubInkMuted,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = if (spec.isShortHeight) 300.dp else 440.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(devices) { device ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minActionHeight(44.dp)
                                .clickable { onSelectDevice(device) },
                            color = HubSubtleBg,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null, tint = HubAccent)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        device.name ?: "Perangkat Tanpa Nama",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = HubInkPrimary
                                    )
                                    Text(
                                        device.address,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = HubInkMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}

private fun formatRupiah(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    return format.format(amount).replace("Rp", "Rp ").substringBefore(",")
}
