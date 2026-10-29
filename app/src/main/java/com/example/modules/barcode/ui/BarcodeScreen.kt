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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.modules.barcode.data.Item
import com.example.modules.barcode.printer.PrinterStatus
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private val BrandDarkBlue = Color(0xFF0F172A)
private val BrandBlue = Color(0xFF1E3A8A)
private val AccentAmber = Color(0xFFD97706)
private val SuccessGreen = Color(0xFF16A34A)

enum class BarcodeTab(val title: String) {
    CETAK("Cetak"),
    ANTREAN("Antrean"),
    BARANG("Barang"),
    SETTING("Setting")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarcodeScreen(
    onNavigateBack: () -> Unit,
    onOpenDrawer: () -> Unit = {},
    viewModel: BarcodeViewModel = viewModel()
) {
    val context = LocalContext.current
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
            TopAppBar(
                title = {
                    Column {
                        Text(
                            when (currentTab) {
                                BarcodeTab.CETAK -> "Cetak Label Barcode"
                                BarcodeTab.ANTREAN -> "Antrean Cetak Barcode"
                                BarcodeTab.BARANG -> "Master Barang & Barcode"
                                BarcodeTab.SETTING -> "Setting Posisi & Kalibrasi"
                            },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            "Format 33 x 15 mm | Nama - Barcode - SKU - Harga",
                            fontSize = 11.5.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(
                            Icons.Default.Menu,
                            contentDescription = "Buka Menu Modul",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.Home, contentDescription = "Kembali ke Home", tint = Color.White)
                    }

                    // Printer status indicator pill
                    val (statusColor, statusText) = when (printerStatus) {
                        is PrinterStatus.Connected -> Pair(SuccessGreen, "Terhubung")
                        is PrinterStatus.Connecting -> Pair(AccentAmber, "Koneksi...")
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
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                statusText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }

                    if (currentTab == BarcodeTab.BARANG) {
                        IconButton(onClick = { viewModel.syncFromGas() }, enabled = !isSyncing) {
                            if (isSyncing) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.CloudSync, contentDescription = "Sinkron GAS", tint = Color.White)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BrandDarkBlue)
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("barcode_bottom_nav"),
                containerColor = Color.White,
                tonalElevation = 8.dp,
                windowInsets = NavigationBarDefaults.windowInsets
            ) {
                // 1. Menu Cetak
                NavigationBarItem(
                    selected = currentTab == BarcodeTab.CETAK,
                    onClick = { currentTab = BarcodeTab.CETAK },
                    icon = { Icon(Icons.Default.Print, contentDescription = "Cetak") },
                    label = { Text("Cetak", fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandBlue,
                        selectedTextColor = BrandBlue,
                        indicatorColor = BrandBlue.copy(alpha = 0.12f)
                    )
                )

                // 2. Menu Antrean
                NavigationBarItem(
                    selected = currentTab == BarcodeTab.ANTREAN,
                    onClick = { currentTab = BarcodeTab.ANTREAN },
                    icon = {
                        val totalQueueCount = queue.sumOf { it.copies }
                        BadgedBox(
                            badge = {
                                if (totalQueueCount > 0) {
                                    Badge(
                                        containerColor = AccentAmber,
                                        contentColor = Color.White
                                    ) {
                                        Text("$totalQueueCount")
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.FormatListNumbered, contentDescription = "Antrean")
                        }
                    },
                    label = { Text("Antrean", fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandBlue,
                        selectedTextColor = BrandBlue,
                        indicatorColor = BrandBlue.copy(alpha = 0.12f)
                    )
                )

                // 3. Menu Barang
                NavigationBarItem(
                    selected = currentTab == BarcodeTab.BARANG,
                    onClick = { currentTab = BarcodeTab.BARANG },
                    icon = { Icon(Icons.Default.Inventory2, contentDescription = "Barang") },
                    label = { Text("Barang", fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandBlue,
                        selectedTextColor = BrandBlue,
                        indicatorColor = BrandBlue.copy(alpha = 0.12f)
                    )
                )

                // 4. Menu Setting Posisi Label
                NavigationBarItem(
                    selected = currentTab == BarcodeTab.SETTING,
                    onClick = { currentTab = BarcodeTab.SETTING },
                    icon = { Icon(Icons.Default.Tune, contentDescription = "Setting Posisi Label") },
                    label = { Text("Setting", fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandBlue,
                        selectedTextColor = BrandBlue,
                        indicatorColor = BrandBlue.copy(alpha = 0.12f)
                    )
                )
            }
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
                .background(Color(0xFFF8FAFC))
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
        AlertDialog(
            onDismissRequest = { queueItemToEditPrice = null },
            title = { Text("Ubah Harga Item Antrean", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(item.name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("SKU: ${item.sku}", fontSize = 11.sp, color = Color.Gray)
                    OutlinedTextField(
                        value = editPriceStr,
                        onValueChange = { editPriceStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Harga Satuan Baru (Rp)") },
                        prefix = { Text("Rp ") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val np = editPriceStr.toDoubleOrNull() ?: item.price
                        viewModel.updateQueueItemPrice(item, np)
                        queueItemToEditPrice = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) {
                    Text("Simpan Harga")
                }
            },
            dismissButton = {
                TextButton(onClick = { queueItemToEditPrice = null }) { Text("Batal") }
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
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Printer Connection Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val (statusColor, statusDesc) = when (printerStatus) {
                        is PrinterStatus.Connected -> Pair(SuccessGreen, "Printer EPPOS Terhubung")
                        is PrinterStatus.Connecting -> Pair(AccentAmber, "Menghubungkan...")
                        is PrinterStatus.Error -> Pair(Color.Red, "Gagal Terhubung")
                        is PrinterStatus.Disconnected -> Pair(Color.Gray, "Printer Belum Terhubung")
                    }
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(statusDesc, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            "Mode: ${if (currentProtocol == "ESC_POS") "ESC1 (RPP02 / OpenLabel)" else "TSPL"} | Ukuran: ${currentLabelWidth}x${currentLabelHeight}mm",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
                OutlinedButton(
                    onClick = onRequestBluetooth,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Bluetooth, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Pilih Printer", fontSize = 11.sp)
                }
            }
        }

        // PENGATURAN PROTOKOL: MODE ESC1 (RPP02 / OPENLABEL) vs TSPL
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Tune, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Mode Perintah Printer:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Surface(
                        color = if (currentProtocol == "ESC_POS") SuccessGreen.copy(alpha = 0.15f) else Color(0xFFEF4444).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            if (currentProtocol == "ESC_POS") "ESC1 AKTIF (SESUAI OPENLABEL RPP02) ✅" else "TSPL AKTIF (BUKAN RPP02) ⚠️",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (currentProtocol == "ESC_POS") SuccessGreen else Color(0xFFDC2626),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isEsc = currentProtocol == "ESC_POS"
                    Surface(
                        onClick = {
                            currentProtocol = "ESC_POS"
                            onSetProtocol("ESC_POS")
                        },
                        modifier = Modifier.weight(1.15f),
                        shape = RoundedCornerShape(8.dp),
                        color = if (isEsc) SuccessGreen else Color(0xFFF1F5F9),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, if (isEsc) SuccessGreen else Color(0xFFCBD5E1))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Mode ESC1 (RPP02)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = if (isEsc) Color.White else Color.Black
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "Sesuai OpenLabel: Gap GS FF (33x15)",
                                fontSize = 10.sp,
                                color = if (isEsc) Color.White.copy(alpha = 0.95f) else Color(0xFF047857),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                fontWeight = if (isEsc) FontWeight.Normal else FontWeight.SemiBold
                            )
                        }
                    }

                    val isTspl = currentProtocol == "TSPL"
                    Surface(
                        onClick = {
                            currentProtocol = "TSPL"
                            onSetProtocol("TSPL")
                        },
                        modifier = Modifier.weight(0.85f),
                        shape = RoundedCornerShape(8.dp),
                        color = if (isTspl) BrandBlue else Color(0xFFF8FAFC),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isTspl) BrandBlue else Color(0xFFCBD5E1))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Mode TSPL",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (isTspl) Color.White else Color.DarkGray
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "Hanya printer TSC / Zebra",
                                fontSize = 10.sp,
                                color = if (isTspl) Color.White.copy(alpha = 0.9f) else Color.Gray,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                if (currentProtocol == "ESC_POS") {
                    Surface(
                        color = Color(0xFFECFDF5),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA7F3D0))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Mode ESC1 Aktif (RPP02): Layout vertikal dipadatkan ke 15mm dengan perintah GS FF. Printer RPP02 akan berhenti pas tepat di celah gap stiker, tidak akan lompat 1,5 label lagi!",
                                fontSize = 11.sp,
                                color = Color(0xFF065F46),
                                lineHeight = 15.sp
                            )
                        }
                    }
                } else {
                    Surface(
                        color = Color(0xFFFFFBEB),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Peringatan Printer RPP02:", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color(0xFF92400E))
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                "Printer RPP02 Anda tidak mendukung TSPL (akan keluar/menggulung banyak kertas). Silakan klik tombol 'Mode ESC1 (RPP02)' di sebelah kiri agar cetak normal sesuai OpenLabel!",
                                fontSize = 10.5.sp,
                                color = Color(0xFF78350F),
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
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pilih Ukuran Kertas Roll:", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    Text("${currentLabelWidth} x ${currentLabelHeight} mm", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = BrandBlue)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp),
                            color = if (isSelected) BrandBlue else Color(0xFFF1F5F9),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) BrandBlue else Color(0xFFCBD5E1))
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    label,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else Color.Black,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Anti-Lompat Label Status & Quick Fix
                if (currentLabelHeight > 15) {
                    Surface(
                        color = Color(0xFFFEF3C7),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Printer Melompat 2 Label ke Bawah?",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF92400E)
                                )
                            }
                            Text(
                                "Jika kertas roll Anda berukuran 33x15 mm (standar), ukuran ${currentLabelHeight}mm di sistem membuat printer menggulung 2 label sekaligus. Tekan tombol di bawah untuk memperbaikinya.",
                                fontSize = 11.sp,
                                color = Color(0xFF78350F)
                            )
                            Button(
                                onClick = {
                                    currentLabelWidth = 33
                                    currentLabelHeight = 15
                                    onResetToStandard()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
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
                        color = Color(0xFFECFDF5),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Anti-Lompat Aktif (33x15 mm, TEAR OFF)", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF065F46))
                            }
                            TextButton(
                                onClick = onResetToStandard,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("Kalibrasi Ulang", fontSize = 11.sp, color = SuccessGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Action buttons: Kalibrasi Sensor & Feed 1x to fix skipping
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCalibrateSensor,
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(15.dp), tint = BrandBlue)
                        Spacer(Modifier.width(4.dp))
                        Text("Kalibrasi Sensor", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = onFeedOneLabel,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp), tint = SuccessGreen)
                        Spacer(Modifier.width(4.dp))
                        Text("Uji Feed 1x", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Live Realistic Preview
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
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
                    Text("Pratinjau Label ${currentLabelWidth} x ${currentLabelHeight} mm", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Surface(
                        color = Color(0xFFEFF6FF),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            "Offset: X ${preferences.offsetX}mm, Y ${preferences.offsetY}mm",
                            fontSize = 11.sp,
                            color = BrandBlue,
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
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (isCustomMode) "Input Label Manual" else "Pilih Produk dari Master",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    TextButton(onClick = { isCustomMode = !isCustomMode }) {
                        Text(if (isCustomMode) "Pilih dari Master" else "Mode Manual", fontSize = 12.sp)
                    }
                }

                if (!isCustomMode) {
                    if (items.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Belum ada master barang.", fontSize = 12.sp, color = Color.Gray)
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = onGoToBarang,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                            ) {
                                Text("Buka Menu Barang")
                            }
                        }
                        var pdaSearchInput by remember { mutableStateOf("") }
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
                            placeholder = { Text("Arahkan scanner PDA ke stiker barcode...") },
                            leadingIcon = { Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = BrandBlue) },
                            trailingIcon = {
                                if (pdaSearchInput.isNotBlank()) {
                                    IconButton(onClick = { pdaSearchInput = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    val matched = items.firstOrNull {
                                        it.barcode.equals(pdaSearchInput.trim(), ignoreCase = true) ||
                                        it.sku.equals(pdaSearchInput.trim(), ignoreCase = true) ||
                                        it.effectiveBarcode.equals(pdaSearchInput.trim(), ignoreCase = true)
                                    }
                                    if (matched != null) {
                                        selectedItem = matched
                                        pdaSearchInput = ""
                                    }
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Barang Terpilih:", fontSize = 12.sp, color = Color.Gray)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF1F5F9),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(activeItem.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("SKU: ${activeItem.sku} | Barcode: ${activeItem.effectiveBarcode}", fontSize = 11.sp, color = Color.DarkGray)
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        label = { Text("1. Nama Barang (Paling Atas)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customBarcode,
                        onValueChange = { customBarcode = it },
                        label = { Text("2. Nilai Barcode Scan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customSku,
                        onValueChange = { customSku = it },
                        label = { Text("3. Kode SKU (Di Bawah Barcode)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // ==========================================
                // HARGA BISA DI RUBAH JIKA TIDAK SESUAI
                // ==========================================
                OutlinedTextField(
                    value = customPriceStr,
                    onValueChange = { customPriceStr = it.filter { ch -> ch.isDigit() } },
                    label = { Text("4. Harga Satuan (Bisa Dirubah)") },
                    placeholder = { Text("Ketik harga baru jika tidak sesuai...") },
                    singleLine = true,
                    prefix = { Text("Rp ", fontWeight = FontWeight.Bold, color = AccentAmber) },
                    supportingText = {
                        Text("Harga dapat dirubah langsung sebelum dicetak atau ditambahkan ke antrean", color = BrandBlue, fontSize = 11.sp)
                    },
                    modifier = Modifier.fillMaxWidth()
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
                            modifier = Modifier.size(36.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("-", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "$copies",
                            modifier = Modifier.padding(horizontal = 14.dp),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(
                            onClick = { copies++ },
                            modifier = Modifier.size(36.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("+", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Action Buttons: Print Now & Add to Queue
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onAddToQueue(activeItem, copies) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Ke Antrean", fontSize = 12.sp)
                    }

                    Button(
                        onClick = { onDirectPrint(activeItem, copies, currentPrice) },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Cetak Sekarang", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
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
    if (queue.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.FormatListNumbered,
                    contentDescription = null,
                    modifier = Modifier.size(54.dp),
                    tint = Color.LightGray
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    "Antrean Cetak Masih Kosong",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.DarkGray
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Pilih barang dari menu 'Barang' atau masukkan di menu 'Cetak' untuk mengantrekan pencetakan label.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onGoToBarang,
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
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // Header Stats Card
            val totalCopies = queue.sumOf { it.copies }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "${queue.size} Jenis Produk ($totalCopies Label)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = BrandBlue
                        )
                        Text(
                            "Ketuk harga untuk merubah jika tidak sesuai",
                            fontSize = 11.sp,
                            color = Color.DarkGray
                        )
                    }

                    OutlinedButton(
                        onClick = onClearQueue,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Red)
                        Spacer(Modifier.width(4.dp))
                        Text("Kosongkan", fontSize = 11.sp, color = Color.Red)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(queue, key = { it.item.id }) { qItem ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    qItem.item.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "SKU: ${qItem.item.sku} | BC: ${qItem.item.effectiveBarcode}",
                                    fontSize = 11.sp,
                                    color = Color.DarkGray,
                                    fontFamily = FontFamily.Monospace
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { onEditPrice(qItem.item) }
                                ) {
                                    Text(
                                        formatRupiah(qItem.item.price),
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentAmber
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "Ubah Harga",
                                        tint = BrandBlue,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }

                            // Copies controls
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onUpdateCopies(qItem.item, qItem.copies - 1) },
                                    modifier = Modifier.size(32.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("-", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    "${qItem.copies}",
                                    modifier = Modifier.padding(horizontal = 6.dp),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                OutlinedButton(
                                    onClick = { onUpdateCopies(qItem.item, qItem.copies + 1) },
                                    modifier = Modifier.size(32.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("+", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                                IconButton(onClick = { onPrintSingle(qItem.item, qItem.copies) }) {
                                    Icon(Icons.Default.Print, contentDescription = "Cetak", tint = SuccessGreen)
                                }
                                IconButton(onClick = { onRemoveItem(qItem.item) }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Hapus", tint = Color.Gray)
                                }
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
    Column(modifier = Modifier.fillMaxSize()) {
        // Search Bar & Stats Header
        Surface(
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChanged,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_search_barcode_item"),
                    placeholder = { Text("Cari SKU, Barcode, atau Nama Produk…", fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChanged("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Hapus teks")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Total: ${items.size} barang terdaftar",
                        fontSize = 11.5.sp,
                        color = Color.Gray
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onSyncGas) {
                            Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sinkron GAS", fontSize = 12.sp)
                        }
                        TextButton(onClick = onAddItem) {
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
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Inventory2, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.LightGray)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (searchQuery.isBlank()) "Belum ada item master tersimpan" else "Item tidak ditemukan",
                        fontWeight = FontWeight.SemiBold,
                        color = Color.DarkGray
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Ketuk 'Tambah' untuk menambah manual atau 'Sinkron GAS' dari Google Sheets",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onSyncGas,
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
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 80.dp),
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
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Pratinjau Posisi Kalibrasi Label", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Ukuran Fisik: ${labelWidth} x ${labelHeight} mm", fontSize = 11.5.sp, color = Color.Gray)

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
                    color = Color.Gray
                )
            }
        }

        // 2. Setting Posisi (Offset X & Y)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Kalibrasi Posisi Label (Offset)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    "Geser nilai offset bila hasil cetak terlalu ke kiri/kanan atau atas/bawah pada printer EPPOS.",
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )

                // Offset Horizontal X
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Offset Horizontal (X):", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${offsetX.roundToInt()} mm (${if (offsetX.roundToInt() > 0) "Kanan" else if (offsetX.roundToInt() < 0) "Kiri" else "Pas"})",
                        fontWeight = FontWeight.Bold,
                        color = BrandBlue,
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
                    Text("Offset Vertikal (Y):", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${offsetY.roundToInt()} mm (${if (offsetY.roundToInt() > 0) "Bawah" else if (offsetY.roundToInt() < 0) "Atas" else "Pas"})",
                        fontWeight = FontWeight.Bold,
                        color = BrandBlue,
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
                    TextButton(onClick = {
                        offsetX = 0f
                        offsetY = 0f
                        saveNotification = false
                    }) {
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
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Pengaturan Ukuran Barcode & Font", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    "Tingkatkan tinggi barcode agar mudah di-scan dan perbesar font agar terbaca jelas.",
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )

                // Tinggi Barcode Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tinggi Barcode:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${barcodeHeightDots.roundToInt()} dots (${if (barcodeHeightDots.roundToInt() >= 62) "Ekstra Besar" else if (barcodeHeightDots.roundToInt() >= 52) "Besar (Default)" else "Standar"})",
                        fontWeight = FontWeight.Bold,
                        color = BrandBlue,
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
                Text("Tingkat Ukuran Huruf (Font):", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Pair(1, "Standar"),
                        Pair(2, "Besar (Rekomendasi)"),
                        Pair(3, "Ekstra Besar")
                    ).forEach { (level, title) ->
                        val isSelected = fontSizeLevel == level
                        Surface(
                            onClick = {
                                fontSizeLevel = level
                                saveNotification = false
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) BrandBlue else Color(0xFFF1F5F9),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) BrandBlue else Color(0xFFCBD5E1)
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    title,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else Color.Black,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Presets Ukuran Label
                Text("Preset Ukuran Kertas Label:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Triple(33, 15, "33x15 mm (Standar)"),
                        Triple(40, 30, "40x30 mm"),
                        Triple(50, 30, "50x30 mm")
                    ).forEach { (w, h, label) ->
                        val isSelected = labelWidth == w && labelHeight == h
                        OutlinedButton(
                            onClick = {
                                labelWidth = w
                                labelHeight = h
                                saveNotification = false
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = if (isSelected) ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFEFF6FF)) else ButtonDefaults.outlinedButtonColors()
                        ) {
                            Text(label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            }
        }

        // 4. Card Solusi Anti-Lompat Label & Kalibrasi Sensor
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Solusi Printer Melompat Label & Kalibrasi Sensor", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                Surface(
                    color = Color(0xFFEFF6FF),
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
                            color = BrandDarkBlue
                        )
                        Text(
                            "1. Printer RPP02 menggunakan protokol ESC1 (seperti di OpenLabel). Jika menggunakan TSPL, printer akan keluar banyak kertas karena tidak mendukung bahasa TSPL.\n2. Jarak 1,5 label di ESC1 sebelumnya terjadi karena jarak baris terlalu renggang & belum mengirim perintah sensor gap (GS FF).\nSolusi: Gunakan Mode ESC1 (RPP02) yang kini sudah disesuaikan persis dengan OpenLabel, menggunakan GS FF agar tepat 1 label (15mm).",
                            fontSize = 11.sp,
                            color = Color.DarkGray,
                            lineHeight = 16.sp
                        )
                    }
                }

                // Protokol Printer Selection
                Text("Pilihan Mode Protokol Printer:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isEsc = printerProtocol == "ESC_POS"
                    Surface(
                        onClick = {
                            printerProtocol = "ESC_POS"
                            saveNotification = false
                        },
                        modifier = Modifier.weight(1.15f),
                        shape = RoundedCornerShape(8.dp),
                        color = if (isEsc) SuccessGreen else Color(0xFFF1F5F9),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, if (isEsc) SuccessGreen else Color(0xFFCBD5E1))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Mode ESC1 (RPP02)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (isEsc) Color.White else Color.Black
                            )
                            Text(
                                "Sesuai OpenLabel: Gap GS FF",
                                fontSize = 10.sp,
                                color = if (isEsc) Color.White.copy(alpha = 0.95f) else Color(0xFF047857),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }

                    val isTspl = printerProtocol == "TSPL"
                    Surface(
                        onClick = {
                            printerProtocol = "TSPL"
                            saveNotification = false
                        },
                        modifier = Modifier.weight(0.85f),
                        shape = RoundedCornerShape(8.dp),
                        color = if (isTspl) BrandBlue else Color(0xFFF8FAFC),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isTspl) BrandBlue else Color(0xFFCBD5E1))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Mode TSPL",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (isTspl) Color.White else Color.DarkGray
                            )
                            Text(
                                "Hanya printer TSC / Zebra",
                                fontSize = 10.sp,
                                color = if (isTspl) Color.White.copy(alpha = 0.9f) else Color.Gray,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mode Anti-Lompat (SET TEAR OFF)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("Cegah printer memajukan label ekstra ke pemotong", fontSize = 11.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = antiJumpMode,
                        onCheckedChange = {
                            antiJumpMode = it
                            saveNotification = false
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                        modifier = Modifier.weight(1.3f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset TSPL 33x15 & Kalibrasi", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onFeedOneLabel,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(0.8f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp), tint = SuccessGreen)
                        Spacer(Modifier.width(4.dp))
                        Text("Uji 1 Label", fontSize = 11.sp)
                    }
                }
            }
        }

        // 5. Setting Teks & Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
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
                    modifier = Modifier.fillMaxWidth()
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
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Pengaturan Printer Thermal", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Printer Bluetooth:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        val statusDesc = when (printerStatus) {
                            is PrinterStatus.Connected -> "Terhubung"
                            is PrinterStatus.Connecting -> "Menghubungkan..."
                            is PrinterStatus.Error -> "Gagal"
                            is PrinterStatus.Disconnected -> "Belum Terhubung"
                        }
                        Text(statusDesc, fontSize = 11.5.sp, color = Color.Gray)
                    }
                    Button(
                        onClick = onRequestBluetooth,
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
                    Text("Kepadatan Cetak (Density):", fontSize = 13.sp)
                    Text("${density.roundToInt()}", fontWeight = FontWeight.Bold, color = BrandBlue)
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
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Cetak Label Kalibrasi Uji Coba", fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { applySettings() },
                colors = ButtonDefaults.buttonColors(containerColor = BrandDarkBlue),
                modifier = Modifier.fillMaxWidth(),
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
@Composable
fun BarcodeItemCard(
    item: Item,
    onPreview: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAddToQueue: () -> Unit,
    onDirectPrint: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPreview() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "SKU: ${item.sku}",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.DarkGray
                    )
                    if (item.barcode.isNotBlank() && item.barcode != item.sku) {
                        Text(
                            "BC: ${item.barcode}",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color.Gray
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    formatRupiah(item.price),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = AccentAmber
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onAddToQueue) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Antrean", tint = BrandBlue)
                }
                IconButton(onClick = onDirectPrint) {
                    Icon(Icons.Default.Print, contentDescription = "Cetak 1x", tint = SuccessGreen)
                }
                IconButton(onClick = onPreview) {
                    Icon(Icons.Default.Visibility, contentDescription = "Pratinjau", tint = Color.Gray, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Ubah", tint = Color.Gray, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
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
    var copies by remember { mutableIntStateOf(preferences.defaultCopies) }
    var priceStr by remember { mutableStateOf(item.price.toLong().toString()) }
    val currentPrice = priceStr.toDoubleOrNull() ?: item.price

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = { onPrint(copies, currentPrice) },
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
            ) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Cetak ($copies Label)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
        title = {
            Text("Pratinjau Label 33x15mm", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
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
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Harga Cetak (Bisa Dirubah)") },
                    prefix = { Text("Rp ", fontWeight = FontWeight.Bold, color = AccentAmber) },
                    singleLine = true,
                    supportingText = { Text("Ubah harga jika tidak sesuai dengan label", fontSize = 10.sp) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(6.dp))

                // Quantity selector
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("Jumlah Salinan: ", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    OutlinedButton(
                        onClick = { if (copies > 1) copies-- },
                        modifier = Modifier.size(36.dp),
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
                        modifier = Modifier.size(36.dp),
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
    var sku by remember { mutableStateOf(item?.sku ?: "") }
    var barcode by remember { mutableStateOf(item?.barcode ?: "") }
    var name by remember { mutableStateOf(item?.name ?: "") }
    var priceStr by remember { mutableStateOf(item?.price?.toLong()?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    val p = priceStr.toDoubleOrNull() ?: 0.0
                    val newItem = Item(
                        id = item?.id ?: 0L,
                        sku = sku.trim(),
                        barcode = barcode.trim(),
                        name = name.trim(),
                        price = p
                    )
                    onSave(newItem)
                },
                enabled = sku.isNotBlank() && name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
        title = {
            Text(if (item == null) "Tambah Item Master" else "Edit Item Master", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = sku,
                    onValueChange = { sku = it },
                    label = { Text("Kode SKU (Wajib)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = barcode,
                    onValueChange = { barcode = it },
                    label = { Text("Barcode EAN/UPC (Opsional)") },
                    placeholder = { Text("Kosongkan jika sama dengan SKU") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Barang / Deskripsi") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Harga Satuan (Rp)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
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
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Bluetooth, contentDescription = null, tint = BrandBlue)
                Spacer(Modifier.width(8.dp))
                Text("Pilih Printer Bluetooth", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            if (devices.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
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
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(devices) { device ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectDevice(device) },
                            color = Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null, tint = BrandBlue)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        device.name ?: "Perangkat Tanpa Nama",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        device.address,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.Gray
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
