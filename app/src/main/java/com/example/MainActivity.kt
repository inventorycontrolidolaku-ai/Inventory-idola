package com.example

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentReturn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AssignmentReturn
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.modules.baretur.ui.BaViewModel
import com.example.modules.baretur.ui.screens.BaReturMainScreen
import com.example.modules.baretur.util.ExcelHelper
import com.example.modules.barcode.ui.BarcodeScreen
import com.example.modules.barcode.ui.BarcodeViewModel
import com.example.modules.pi.ui.PiViewModel
import com.example.modules.pi.ui.screens.PiMainScreen
import com.example.modules.stockopname.ui.StockOpnameViewModel
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.outlined.PlaylistAddCheck
import com.example.modules.baretur.ui.screens.KatalogGambarScreen
import com.example.modules.jadwalpi.ui.JadwalPiViewModel
import com.example.modules.jadwalpi.ui.screens.JadwalPiMainScreen
import com.example.modules.jamlebih.ui.JamLebihMainScreen
import com.example.modules.jamlebih.ui.JamLebihViewModel
import com.example.modules.piglobal.ui.PiGlobalViewModel
import com.example.modules.piglobal.ui.screens.MonitoringPiScreen
import com.example.modules.piglobal.ui.screens.IdentifikasiPiScreen
import com.example.modules.stockopname.ui.screens.StockOpnameMainScreen
import com.example.notifications.PiReminderConfig
import com.example.notifications.PiReminderNotificationHelper
import com.example.notifications.PiReminderScheduler
import com.example.notifications.PiReminderSettingsCard
import com.example.ui.dashboard.DashboardViewModel
import com.example.ui.dashboard.HomeMonitoringDashboardSection
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.HubBlueContainer
import com.example.ui.theme.HubBlueSoft
import com.example.ui.theme.HubCanvasBg
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubResponsivePair
import com.example.ui.theme.HubRoyalBlue
import com.example.ui.theme.HubRoyalBlueDark
import com.example.ui.theme.InventoryHubTheme
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.ProvideHubViewportSpec
import com.example.ui.theme.hubAdaptivePalette
import com.example.ui.theme.minActionHeight
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.launch

enum class HubModule(
    val title: String,
    val shortLabel: String,
    val subtitle: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val themeColor: Color,
    val isVisibleInMenu: Boolean = true
) {
    HUB(
        title = "Beranda Hub",
        shortLabel = "Beranda",
        subtitle = "Monitoring & akses cepat",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        themeColor = HubRoyalBlue
    ),
    JADWAL_PI(
        title = "Jadwal PI",
        shortLabel = "Jadwal PI",
        subtitle = "Agenda PI & sinkron BA, Identifikasi",
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        themeColor = HubRoyalBlue
    ),
    KATALOG_GAMBAR(
        title = "Katalog Gambar Produk",
        shortLabel = "Katalog Foto",
        subtitle = "Cari SKU, barcode & foto produk",
        selectedIcon = Icons.Filled.PhotoLibrary,
        unselectedIcon = Icons.Outlined.PhotoLibrary,
        themeColor = HubRoyalBlue
    ),
    BA_RETUR(
        title = "BA Retur Barang",
        shortLabel = "BA Retur",
        subtitle = "Berita acara retur fisik & PDA",
        selectedIcon = Icons.Filled.AssignmentReturn,
        unselectedIcon = Icons.Outlined.AssignmentReturn,
        themeColor = HubRoyalBlue
    ),
    BA_PI(
        title = "BA Setelah PI",
        shortLabel = "BA Setelah PI",
        subtitle = "Penyesuaian hasil stock opname",
        selectedIcon = Icons.Filled.Inventory,
        unselectedIcon = Icons.Outlined.Inventory,
        themeColor = HubRoyalBlue
    ),
    BA_PRA_PI(
        title = "BA Sebelum PI",
        shortLabel = "BA Sebelum PI",
        subtitle = "Pemeriksaan persiapan & pra-PI",
        selectedIcon = Icons.Filled.Storefront,
        unselectedIcon = Icons.Outlined.Storefront,
        themeColor = HubRoyalBlue
    ),
    BARCODE(
        title = "Cetak Barcode EPPOS",
        shortLabel = "Cetak Barcode",
        subtitle = "Label harga & barcode 33x15mm",
        selectedIcon = Icons.Filled.Print,
        unselectedIcon = Icons.Outlined.Print,
        themeColor = HubRoyalBlue
    ),
    MONITORING_PI(
        title = "Monitoring Hasil PI",
        shortLabel = "Monitoring PI",
        subtitle = "Ceklis & rekap release dokumen",
        selectedIcon = Icons.Filled.FactCheck,
        unselectedIcon = Icons.Outlined.FactCheck,
        themeColor = HubRoyalBlue,
        isVisibleInMenu = false
    ),
    IDENTIFIKASI_PI(
        title = "Identifikasi Hasil PI",
        shortLabel = "Identifikasi PI",
        subtitle = "Temuan SKU & akar selisih",
        selectedIcon = Icons.Filled.PlaylistAddCheck,
        unselectedIcon = Icons.Outlined.PlaylistAddCheck,
        themeColor = HubRoyalBlue
    ),
    FORM_JAM_LEBIH(
        title = "Form Jam Lebih",
        shortLabel = "Jam Lebih",
        subtitle = "Jam lebih & foto menyusul",
        selectedIcon = Icons.Filled.AccessTime,
        unselectedIcon = Icons.Outlined.AccessTime,
        themeColor = HubRoyalBlue
    )
}

data class NotificationRouteRequest(
    val targetModule: HubModule,
    val dateIso: String,
    val nonce: Long = System.nanoTime()
)

class MainActivity : ComponentActivity() {
    private var pendingNotificationRoute by mutableStateOf<NotificationRouteRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            com.example.util.configureAppCheck(this, intent)
        } catch (t: Throwable) {
            android.util.Log.w("MainActivity", "AppCheck init non-fatal: ${t.message}")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.decorView.isForceDarkAllowed = false
        }
        pendingNotificationRoute = extractNotificationRoute(intent)

        setContent {
            val isAppDark = isSystemInDarkTheme()

            DisposableEffect(isAppDark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
                    navigationBarStyle = if (isAppDark) {
                        SystemBarStyle.dark(android.graphics.Color.parseColor("#0F172A"))
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.WHITE,
                            android.graphics.Color.WHITE
                        )
                    }
                )
                onDispose {}
            }

            InventoryHubTheme(darkTheme = isAppDark, dynamicColor = false) {
                ProvideHubViewportSpec {
                    MainAppNavHost(
                        pendingNotificationRoute = pendingNotificationRoute,
                        onConsumeNotificationRoute = { pendingNotificationRoute = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractNotificationRoute(intent)?.let { route ->
            pendingNotificationRoute = route
        }
    }

    private fun extractNotificationRoute(intent: Intent?): NotificationRouteRequest? {
        val targetKey = intent?.getStringExtra(PiReminderConfig.EXTRA_TARGET_MODULE) ?: return null
        val targetModule = runCatching { HubModule.valueOf(targetKey) }.getOrNull() ?: return null
        val dateIso = intent.getStringExtra(PiReminderConfig.EXTRA_DATE_ISO).orEmpty()
        return NotificationRouteRequest(
            targetModule = targetModule,
            dateIso = dateIso
        )
    }
}

@Composable
fun MainAppNavHost(
    pendingNotificationRoute: NotificationRouteRequest? = null,
    onConsumeNotificationRoute: () -> Unit = {}
) {
    val context = LocalContext.current
    var currentModule by rememberSaveable { mutableStateOf(HubModule.HUB) }
    var pendingJadwalDateIso by rememberSaveable { mutableStateOf<String?>(null) }
    var jadwalOpenCalendarSignal by rememberSaveable { mutableStateOf(0) }
    var pendingOpenJamLebihInput by rememberSaveable { mutableStateOf(false) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val palette = hubAdaptivePalette()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        PiReminderConfig.setPermissionPrompted(context, true)
        if (granted) {
            PiReminderScheduler.syncScheduleState(context)
        }
    }

    LaunchedEffect(Unit) {
        PiReminderScheduler.syncScheduleState(context)
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !PiReminderNotificationHelper.hasNotificationPermission(context) &&
            !PiReminderConfig.wasPermissionPrompted(context)
        ) {
            PiReminderConfig.setPermissionPrompted(context, true)
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(pendingNotificationRoute?.nonce) {
        val route = pendingNotificationRoute ?: return@LaunchedEffect
        when (route.targetModule) {
            HubModule.JADWAL_PI -> {
                pendingJadwalDateIso = route.dateIso
                jadwalOpenCalendarSignal++
                currentModule = HubModule.JADWAL_PI
            }
            HubModule.FORM_JAM_LEBIH -> {
                pendingOpenJamLebihInput = true
                currentModule = HubModule.FORM_JAM_LEBIH
            }
            else -> {
                currentModule = route.targetModule
            }
        }
        onConsumeNotificationRoute()
    }

    // Handle drawer back press
    BackHandler(enabled = drawerState.isOpen) {
        coroutineScope.launch { drawerState.close() }
    }

    // Handle back button: return to HUB if not already in HUB
    BackHandler(enabled = !drawerState.isOpen && currentModule != HubModule.HUB) {
        currentModule = HubModule.HUB
    }

    val spec = LocalHubViewportSpec.current
    val drawerWidth = if (spec.isNarrowWidth) {
        (spec.maxWidth * 0.86f).coerceAtMost(280.dp)
    } else {
        316.dp
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        scrimColor = palette.scrim,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .width(drawerWidth)
                    .testTag("nav_drawer_sheet"),
                drawerContainerColor = palette.drawerBg,
                drawerContentColor = palette.inkPrimary,
                drawerTonalElevation = 0.dp,
                drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
                windowInsets = WindowInsets(0, 0, 0, 0)
            ) {
                // Royal Blue Gradient Drawer Header (Stitch v4.0)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = if (palette.isDark) {
                                    listOf(Color(0xFF1E3A8A), Color(0xFF0F2557))
                                } else {
                                    listOf(HubRoyalBlue, HubRoyalBlueDark)
                                }
                            )
                        )
                        .statusBarsPadding()
                        .padding(
                            horizontal = if (spec.isNarrowWidth) 16.dp else 20.dp,
                            vertical = if (spec.isCompactPda) 14.dp else 20.dp
                        )
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_idola_baru),
                                contentDescription = "Logo Idolmart",
                                modifier = Modifier
                                    .width(98.dp)
                                    .height(50.dp),
                                contentScale = ContentScale.Fit
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.size(36.dp)
                            ) {
                                IconButton(
                                    onClick = { coroutineScope.launch { drawerState.close() } },
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Tutup Menu",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Inventory Hub v4.0",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = Color.White
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    "RETAIL",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    letterSpacing = 0.8.sp,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "PT. Idola Cahaya Semesta",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                }

                // Scrollable Navigation Items
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "MODUL OPERASIONAL",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.inkMuted,
                        letterSpacing = 0.9.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )

                    HubModule.values().filter { it.isVisibleInMenu }.forEach { module ->
                        val selected = currentModule == module
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) palette.drawerItemSelectedBg else Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    currentModule = module
                                    coroutineScope.launch { drawerState.close() }
                                }
                                .testTag("drawer_item_${module.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) palette.drawerIconBoxSelected else palette.drawerIconBox,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (selected) module.selectedIcon else module.unselectedIcon,
                                            contentDescription = null,
                                            tint = if (selected) {
                                                if (palette.isDark) Color.White else palette.accent
                                            } else {
                                                palette.inkMuted
                                            },
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = module.title,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                        fontSize = 13.5.sp,
                                        color = if (selected) palette.accent else palette.inkPrimary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = module.subtitle,
                                        fontSize = 11.sp,
                                        color = palette.inkMuted,
                                        maxLines = 1
                                    )
                                }
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .height(22.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(palette.accent)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = currentModule,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "module_transition"
            ) { target ->
                when (target) {
                    HubModule.HUB -> {
                        val dashboardViewModel: DashboardViewModel = viewModel()
                        InventoryHubDashboardScreen(
                            dashboardViewModel = dashboardViewModel,
                            onSelectModule = { currentModule = it },
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                        )
                    }
                    HubModule.JADWAL_PI -> {
                        val jadwalPiViewModel: JadwalPiViewModel = viewModel()
                        val piViewModel: PiViewModel = viewModel()
                        val stockOpnameViewModel: StockOpnameViewModel = viewModel()
                        val piGlobalViewModel: PiGlobalViewModel = viewModel()
                        LaunchedEffect(pendingJadwalDateIso) {
                            val dateToOpen = pendingJadwalDateIso ?: return@LaunchedEffect
                            jadwalPiViewModel.openDateFromReminder(dateToOpen)
                            pendingJadwalDateIso = null
                        }
                        JadwalPiMainScreen(
                            viewModel = jadwalPiViewModel,
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                            onNavigateHome = { currentModule = HubModule.HUB },
                            onCreateBaSebelum = { storeName, dateIso, groupPi ->
                                piViewModel.prefillFromSchedule(storeName, dateIso, groupPi)
                                currentModule = HubModule.BA_PRA_PI
                            },
                            onCreateBaSetelah = { storeName, dateIso ->
                                stockOpnameViewModel.prefillFromSchedule(storeName, dateIso)
                                currentModule = HubModule.BA_PI
                            },
                            onCreateMonitoringPi = { storeName, dateIso ->
                                piGlobalViewModel.prefillMonitoringFromSchedule(storeName, dateIso)
                                currentModule = HubModule.MONITORING_PI
                            },
                            onCreateIdentifikasiPi = { storeName, dateIso, teamOrLeader ->
                                piGlobalViewModel.prefillIdentifikasiFromSchedule(storeName, dateIso, teamOrLeader)
                                currentModule = HubModule.IDENTIFIKASI_PI
                            },
                            openCalendarSignal = jadwalOpenCalendarSignal
                        )
                    }
                    HubModule.KATALOG_GAMBAR -> {
                        val baViewModel: BaViewModel = viewModel()
                        KatalogGambarScreen(
                            viewModel = baViewModel,
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                        )
                    }
                    HubModule.BA_RETUR -> {
                        val baViewModel: BaViewModel = viewModel()
                        BaReturMainScreen(
                            viewModel = baViewModel,
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                            onNavigateHome = { currentModule = HubModule.HUB }
                        )
                    }
                    HubModule.BA_PI -> {
                        val stockOpnameViewModel: StockOpnameViewModel = viewModel()
                        StockOpnameMainScreen(
                            viewModel = stockOpnameViewModel,
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                            onNavigateHome = { currentModule = HubModule.HUB }
                        )
                    }
                    HubModule.BA_PRA_PI -> {
                        val piViewModel: PiViewModel = viewModel()
                        PiMainScreen(
                            viewModel = piViewModel,
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                            onNavigateHome = { currentModule = HubModule.HUB }
                        )
                    }
                    HubModule.BARCODE -> {
                        val barcodeViewModel: BarcodeViewModel = viewModel()
                        BarcodeScreen(
                            onNavigateBack = { currentModule = HubModule.HUB },
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                            viewModel = barcodeViewModel
                        )
                    }
                    HubModule.MONITORING_PI -> {
                        val piGlobalViewModel: PiGlobalViewModel = viewModel()
                        MonitoringPiScreen(
                            viewModel = piGlobalViewModel,
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                            onNavigateHome = { currentModule = HubModule.HUB }
                        )
                    }
                    HubModule.IDENTIFIKASI_PI -> {
                        val piGlobalViewModel: PiGlobalViewModel = viewModel()
                        IdentifikasiPiScreen(
                            viewModel = piGlobalViewModel,
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                            onNavigateHome = { currentModule = HubModule.HUB }
                        )
                    }
                        HubModule.FORM_JAM_LEBIH -> {
                            val jamLebihViewModel: JamLebihViewModel = viewModel()
                            LaunchedEffect(pendingOpenJamLebihInput) {
                                if (pendingOpenJamLebihInput) {
                                    jamLebihViewModel.selectTab(0)
                                    pendingOpenJamLebihInput = false
                                }
                            }
                            JamLebihMainScreen(
                                viewModel = jamLebihViewModel,
                                onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                                onNavigateHome = { currentModule = HubModule.HUB }
                            )
                        }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryHubDashboardScreen(
    dashboardViewModel: DashboardViewModel,
    onSelectModule: (HubModule) -> Unit,
    onOpenDrawer: () -> Unit
) {
    val context = LocalContext.current
    var showInfoDialog by remember { mutableStateOf(false) }
    val monitoringState by dashboardViewModel.uiState.collectAsState()
    val palette = hubAdaptivePalette()
    val spec = LocalHubViewportSpec.current

    LaunchedEffect(Unit) {
        dashboardViewModel.refreshAllSources()
    }

    Scaffold(
        containerColor = palette.canvasBg,
        topBar = {
            val barColor = if (palette.isDark) Color(0xFF1E3A8A) else HubRoyalBlue
            if (spec.isCompactPda) {
                Surface(
                    color = barColor,
                    contentColor = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .height(44.dp)
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier.testTag("action_open_drawer_topbar")
                        ) {
                            Icon(
                                Icons.Default.Menu,
                                contentDescription = "Buka Menu Modul",
                                tint = Color.White
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_idola_baru),
                                contentDescription = "Logo Idolmart",
                                modifier = Modifier
                                    .width(44.dp)
                                    .height(24.dp),
                                contentScale = ContentScale.Fit
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Inventory Hub",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { showInfoDialog = true }) {
                            Icon(
                                Icons.Default.HelpOutline,
                                contentDescription = "Bantuan & Info",
                                tint = Color.White
                            )
                        }
                    }
                }
            } else {
                TopAppBar(
                    navigationIcon = {
                        IconButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier.testTag("action_open_drawer_topbar")
                        ) {
                            Icon(
                                Icons.Default.Menu,
                                contentDescription = "Buka Menu Modul",
                                tint = Color.White
                            )
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_idola_baru),
                                contentDescription = "Logo Idolmart",
                                modifier = Modifier
                                    .width(62.dp)
                                    .height(34.dp),
                                contentScale = ContentScale.Fit
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    "Inventory Hub",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = Color.White
                                )
                                Text(
                                    "PT. IDOLA CAHAYA SEMESTA",
                                    fontSize = 10.5.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { showInfoDialog = true }) {
                            Icon(
                                Icons.Default.HelpOutline,
                                contentDescription = "Bantuan & Info",
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = barColor
                    )
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(palette.canvasBg),
            contentPadding = PaddingValues(spec.screenPadding),
            verticalArrangement = Arrangement.spacedBy(spec.sectionSpacing)
        ) {
            // Monitoring Kegiatan Input Harian & Bulanan (Real-Time dari Semua Modul)
            item {
                HomeMonitoringDashboardSection(
                    state = monitoringState,
                    onSelectPeriod = { dashboardViewModel.setPeriod(it) },
                    onShiftPeriod = { dashboardViewModel.shiftPeriod(it) },
                    onJumpTodayOrMonth = { dashboardViewModel.jumpToCurrentPeriod() },
                    onSelectBarKey = { dashboardViewModel.selectBarKey(it) },
                    onToggleModuleFilter = { dashboardViewModel.toggleModuleFilter(it) },
                    onOpenModule = onSelectModule,
                    onRefresh = { dashboardViewModel.refreshAllSources() }
                )
            }

            // Quick Actions Grid (1 column on 4" narrow PDA, 2x2 grid on >= 361dp)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)) {
                    Text(
                        "AKSI CEPAT OPERASIONAL",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.inkMuted,
                        letterSpacing = 0.9.sp
                    )
                    HubResponsivePair(
                        horizontalSpacing = 10.dp,
                        verticalSpacing = 8.dp,
                        first = { mod ->
                            QuickActionTile(
                                title = "Template Excel",
                                subtitle = "Format resmi .XLSX",
                                icon = Icons.Default.Download,
                                onClick = { ExcelHelper.shareTemplateFile(context, asXlsx = true) },
                                modifier = mod.testTag("quick_action_template_excel")
                            )
                        },
                        second = { mod ->
                            QuickActionTile(
                                title = "Scan PDA Retur",
                                subtitle = "Impor & Scan PDA",
                                icon = Icons.Default.QrCodeScanner,
                                onClick = { onSelectModule(HubModule.BA_RETUR) },
                                modifier = mod.testTag("quick_action_scan_pda")
                            )
                        }
                    )
                    HubResponsivePair(
                        horizontalSpacing = 10.dp,
                        verticalSpacing = 8.dp,
                        first = { mod ->
                            QuickActionTile(
                                title = "Cetak Barcode",
                                subtitle = "Label EPPOS 33x15mm",
                                icon = Icons.Default.Print,
                                onClick = { onSelectModule(HubModule.BARCODE) },
                                modifier = mod.testTag("quick_action_cetak_barcode")
                            )
                        },
                        second = { mod ->
                            QuickActionTile(
                                title = "Katalog Foto",
                                subtitle = "Cari SKU & Gambar",
                                icon = Icons.Default.PhotoLibrary,
                                onClick = { onSelectModule(HubModule.KATALOG_GAMBAR) },
                                modifier = mod.testTag("quick_action_katalog_foto")
                            )
                        }
                    )
                }
            }

            // Pengaturan & Uji Pengingat Otomatis Jadwal PI
            item {
                PiReminderSettingsCard(
                    cacheRefreshKey = monitoringState.lastSyncText
                )
            }

            // Section: Modul Utama Terpadu
            item {
                Text(
                    "MODUL OPERASIONAL",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.inkMuted,
                    letterSpacing = 0.9.sp
                )
            }

            // Module: Jadwal PI (Tersinkron dengan BA, Monitoring & Identifikasi PI)
            item {
                ModuleCard(
                    title = "Jadwal PI",
                    subtitle = "Agenda PI Global & Status Realisasi Modul PI",
                    badge = "Sinkron Modul PI",
                    badgeColor = HubRoyalBlue,
                    icon = Icons.Default.CalendarMonth,
                    iconTint = HubRoyalBlue,
                    features = listOf("Kalender H-3 s/d H+3", "Sinkron BA Sblm/Stlh", "Sinkron Identifikasi PI"),
                    description = "Pantau jadwal Physical Inventory seluruh toko, cek status realisasi otomatis dari BA Sebelum/Setelah PI & Identifikasi Hasil PI, lalu langsung input dari agenda.",
                    primaryButtonText = "Buka Jadwal PI",
                    onPrimaryClick = { onSelectModule(HubModule.JADWAL_PI) }
                )
            }

            // 0. Module: Katalog Gambar Produk
            item {
                ModuleCard(
                    title = "Katalog Gambar Produk",
                    subtitle = "Pencarian Gambar / Foto sesuai SKU & Nama",
                    badge = "Image Link Master",
                    badgeColor = HubRoyalBlue,
                    icon = Icons.Default.PhotoLibrary,
                    iconTint = HubRoyalBlue,
                    features = listOf("Foto Produk Asli", "Cari SKU & Barcode", "Link Spreadsheet", "Salin SKU & Info"),
                    description = "Lihat visual foto produk resolusi tinggi dari kolom Image Link MasterBarang Google Spreadsheet. Cari cepat berdasarkan SKU, Barcode, atau Nama Produk.",
                    primaryButtonText = "Buka Katalog Foto",
                    onPrimaryClick = { onSelectModule(HubModule.KATALOG_GAMBAR) }
                )
            }

            // 1. Module: BA Retur Barang (With Impor Excel & Scan PDA highlights)
            item {
                ModuleCard(
                    title = "BA Retur Barang",
                    subtitle = "Temuan Barang Retur & Tidak Layak Jual",
                    badge = "Excel & Scan PDA",
                    badgeColor = HubRoyalBlue,
                    icon = Icons.Default.AssignmentReturn,
                    iconTint = HubRoyalBlue,
                    features = listOf("Impor Excel (.xlsx)", "Download Template", "Scan Barcode PDA", "Export PDF"),
                    description = "Formulir BA Retur otomatis. Mendukung impor langsung berkas Excel (.xlsx & .csv), Scan Barcode terminal PDA handheld, dan ekspor dokumen PDF resmi.",
                    primaryButtonText = "Buka BA Retur",
                    secondaryButtonText = "Template Excel",
                    onPrimaryClick = { onSelectModule(HubModule.BA_RETUR) },
                    onSecondaryClick = { ExcelHelper.shareTemplateFile(context, asXlsx = true) }
                )
            }

            // 2. Module: BA Setelah PI (previously Stock Opname)
            item {
                ModuleCard(
                    title = "BA Setelah PI",
                    subtitle = "Laporan Inventaris, Checklist & Usulan Solusi",
                    badge = "Checklist & PDF",
                    badgeColor = HubRoyalBlue,
                    icon = Icons.Default.Inventory,
                    iconTint = HubRoyalBlue,
                    features = listOf("Laporan Hasil PI", "Checklist Verifikasi", "Tanda Tangan", "Cetak PDF"),
                    description = "Formulir Berita Acara setelah pelaksanaan PI (Stock Opname) toko, rekap selisih inventaris, verifikasi checklist kepatuhan rak & display, serta usulan solusi operasional.",
                    primaryButtonText = "Buka BA Setelah PI",
                    onPrimaryClick = { onSelectModule(HubModule.BA_PI) }
                )
            }

            // 3. Module: BA Sebelum PI (previously Physical Inventory)
            item {
                ModuleCard(
                    title = "BA Sebelum PI",
                    subtitle = "Pemeriksaan Persiapan Display & Buffer Toko",
                    badge = "Cloud Sheets Sync",
                    badgeColor = HubRoyalBlue,
                    icon = Icons.Default.Storefront,
                    iconTint = HubRoyalBlue,
                    features = listOf("Master Toko", "Display vs Buffer", "Foto Bukti Toko", "Sinkron Sheets"),
                    description = "Pemeriksaan berkala sebelum pelaksanaan PI, perbandingan stok display vs buffer, persentase akurasi, lampiran dokumentasi foto, dan sinkronisasi otomatis ke Google Sheets.",
                    primaryButtonText = "Buka BA Sebelum PI",
                    onPrimaryClick = { onSelectModule(HubModule.BA_PRA_PI) }
                )
            }

            // 4. Module: Cetak Barcode EPPOS
            item {
                ModuleCard(
                    title = "Cetak Barcode EPPOS",
                    subtitle = "Printer Thermal Bluetooth 33x15mm",
                    badge = "Thermal Label",
                    badgeColor = HubRoyalBlue,
                    icon = Icons.Default.Print,
                    iconTint = HubRoyalBlue,
                    features = listOf("Label 33x15mm", "Bluetooth Thermal", "Antrean Multi-Item", "Sinkron Master"),
                    description = "Cetak label harga dan barcode ukuran standar 33x15mm langsung ke printer Bluetooth POS/EPPOS. Dilengkapi simulasi pratinjau label.",
                    primaryButtonText = "Buka Cetak Barcode",
                    onPrimaryClick = { onSelectModule(HubModule.BARCODE) }
                )
            }

            // 5. Module: Monitoring Hasil PI (sementara disembunyikan)
            if (HubModule.MONITORING_PI.isVisibleInMenu) {
                item {
                    ModuleCard(
                        title = "Monitoring Hasil PI",
                        subtitle = "Ceklis & Rekap Release Dokumen PI Global",
                        badge = "Release Dokumen",
                        badgeColor = HubRoyalBlue,
                        icon = Icons.Default.FactCheck,
                        iconTint = HubRoyalBlue,
                        features = listOf("Ceklis Release Toko", "Rekap Real-Time", "Sinkron Sheets", "Mode Offline"),
                        description = "Monitoring checklist dan verifikasi dokumen release hasil PI (Stock Opname) per toko Idolmart, status release fisik & sistem, serta sinkronisasi data ke spreadsheet pusat.",
                        primaryButtonText = "Buka Monitoring PI",
                        onPrimaryClick = { onSelectModule(HubModule.MONITORING_PI) }
                    )
                }
            }

            // 6. Module: Identifikasi Hasil PI
            item {
                ModuleCard(
                    title = "Identifikasi Hasil PI",
                    subtitle = "Identifikasi Temuan SKU & Rekonsiliasi Selisih",
                    badge = "Temuan SKU",
                    badgeColor = HubRoyalBlue,
                    icon = Icons.Default.PlaylistAddCheck,
                    iconTint = HubRoyalBlue,
                    features = listOf("Input Multi-SKU", "Kriteria Selisih", "Rekap Rupiah", "Sinkron Tab Temuan"),
                    description = "Formulir pencatatan dan identifikasi selisih fisik vs sistem per SKU temuan hasil PI, kalkulasi otomatis nilai rupiah selisih, kriteria kesalahan, dan integrasi Google Sheets.",
                    primaryButtonText = "Buka Identifikasi PI",
                    onPrimaryClick = { onSelectModule(HubModule.IDENTIFIKASI_PI) }
                )
            }

            // 7. Module: Form Jam Lebih & Kunjungan
            item {
                ModuleCard(
                    title = "Form Jam Lebih & Kunjungan",
                    subtitle = "BA Otomatis, Simpan Dulu & Upload Foto Menyusul",
                    badge = "Foto Menyusul",
                    badgeColor = HubRoyalBlue,
                    icon = Icons.Default.AccessTime,
                    iconTint = HubRoyalBlue,
                    features = listOf("No. BA Otomatis", "Simpan BA Dulu", "Upload Foto Menyusul", "PDF BA & Foto"),
                    description = "Catat jam lebih tim & kunjungan toko dengan Nomor Berita Acara otomatis. Simpan BA terlebih dahulu lalu pilih BA untuk upload foto kunjungan dan absensi menyusul.",
                    primaryButtonText = "Buka Form Jam Lebih",
                    onPrimaryClick = { onSelectModule(HubModule.FORM_JAM_LEBIH) }
                )
            }

            // Footer note
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = palette.accentSoftBg,
                    border = BorderStroke(1.dp, palette.accentContainer),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Ketuk ikon garis 3 di kiri atas untuk beralih modul kapan saja • Inventory Hub v4.0",
                            fontSize = 11.5.sp,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            item {
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    // Help & Information Dialog
    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            containerColor = palette.surface,
            titleContentColor = palette.inkPrimary,
            textContentColor = palette.inkMuted,
            confirmButton = {
                Button(
                    onClick = { showInfoDialog = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accentButton,
                        contentColor = Color.White
                    )
                ) {
                    Text("Mengerti")
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_idola_baru),
                        contentDescription = "Logo Idolmart",
                        modifier = Modifier
                            .width(52.dp)
                            .height(28.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Tentang Inventory Hub v4.0",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = palette.inkPrimary
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Petunjuk Penggunaan Modul:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = palette.inkPrimary
                    )
                    Text(
                        "1. BA Retur: Gunakan 'Template Excel' untuk mengisi data barang retur di Excel/WPS, lalu ketuk 'Impor Excel' atau gunakan 'Scan PDA' untuk input scanner handheld.",
                        fontSize = 12.sp
                    )
                    Text(
                        "2. BA Setelah PI: Formulir Berita Acara setelah pelaksanaan PI (Stock Opname) toko dengan checklist kepatuhan dan tanda tangan digital untuk ekspor PDF resmi.",
                        fontSize = 12.sp
                    )
                    Text(
                        "3. BA Sebelum PI: Formulir persiapan sebelum pelaksanaan PI, audit stok display vs buffer, dokumentasi foto toko, dan sinkronisasi Google Sheets.",
                        fontSize = 12.sp
                    )
                    Text(
                        "4. Cetak Barcode EPPOS: Cetak label stiker barcode 33x15mm via Bluetooth Thermal Printer EPPOS.",
                        fontSize = 12.sp
                    )
                    Text(
                        "5. Identifikasi Hasil PI: Pencatatan temuan SKU selisih hasil PI, kalkulasi nominal rupiah, kriteria kesalahan, dan integrasi spreadsheet.",
                        fontSize = 12.sp
                    )
                    Text(
                        "6. Form Jam Lebih & Kunjungan: Pencatatan jam lebih karyawan dengan nomor Berita Acara otomatis, simpan BA dulu, serta upload foto kunjungan & absensi menyusul.",
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Gunakan menu garis 3 di sudut kiri atas layar untuk navigasi cepat antar modul.",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.accent
                    )
                }
            }
        )
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = hubAdaptivePalette()
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.accentSoftBg,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = palette.inkPrimary,
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = palette.inkMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ModuleCard(
    title: String,
    subtitle: String,
    badge: String,
    badgeColor: Color,
    icon: ImageVector,
    iconTint: Color,
    features: List<String>,
    description: String,
    primaryButtonText: String,
    secondaryButtonText: String? = null,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: (() -> Unit)? = null
) {
    val palette = hubAdaptivePalette()
    val spec = LocalHubViewportSpec.current
    val effectiveAccent = if (palette.isDark && iconTint == HubRoyalBlue) palette.accent else iconTint
    val effectiveBadgeColor = if (palette.isDark && badgeColor == HubRoyalBlue) palette.accent else badgeColor
    val effectiveButtonColor = if (palette.isDark && iconTint == HubRoyalBlue) palette.accentButton else iconTint

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_module_${title.lowercase().replace(" ", "_")}"),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
        elevation = CardDefaults.cardElevation(1.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(spec.cardPadding)) {
            // Header Row: Icon, Title & Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.accentSoftBg,
                    modifier = Modifier.size(if (spec.isCompactPda) 40.dp else 46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = effectiveAccent,
                            modifier = Modifier.size(if (spec.isCompactPda) 20.dp else 24.dp)
                        )
                    }
                }

                Spacer(Modifier.width(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 6.dp)
                ) {
                    Text(
                        title,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (spec.isCompactPda) 14.5.sp else 15.5.sp,
                        color = palette.inkPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        subtitle,
                        fontSize = 11.sp,
                        color = palette.inkMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (!spec.isNarrowWidth) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.accentSoftBg
                    ) {
                        Text(
                            badge,
                            color = effectiveBadgeColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(if (spec.isCompactPda) 8.dp else 10.dp))

            // Description
            Text(
                description,
                fontSize = 12.sp,
                color = palette.inkMuted,
                lineHeight = 17.sp
            )

            Spacer(Modifier.height(10.dp))

            // Feature Chips (1 col on narrow 4" PDA, 2 col on standard screens)
            val pairOne = features.take(2)
            if (pairOne.size == 2) {
                HubResponsivePair(
                    horizontalSpacing = 6.dp,
                    verticalSpacing = 6.dp,
                    first = { mod ->
                        ModuleFeatureChip(pairOne[0], palette, mod)
                    },
                    second = { mod ->
                        ModuleFeatureChip(pairOne[1], palette, mod)
                    }
                )
            }
            val pairTwo = features.drop(2).take(2)
            if (pairTwo.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                if (pairTwo.size == 2) {
                    HubResponsivePair(
                        horizontalSpacing = 6.dp,
                        verticalSpacing = 6.dp,
                        first = { mod ->
                            ModuleFeatureChip(pairTwo[0], palette, mod)
                        },
                        second = { mod ->
                            ModuleFeatureChip(pairTwo[1], palette, mod)
                        }
                    )
                } else {
                    ModuleFeatureChip(pairTwo[0], palette, Modifier.fillMaxWidth())
                }
            }

            Spacer(Modifier.height(12.dp))

            // Action Buttons (stacked full-width on 4" narrow PDA, side-by-side otherwise)
            if (secondaryButtonText != null && onSecondaryClick != null) {
                HubResponsivePair(
                    horizontalSpacing = 8.dp,
                    verticalSpacing = 8.dp,
                    first = { mod ->
                        OutlinedButton(
                            onClick = onSecondaryClick,
                            modifier = mod.minActionHeight(),
                            border = BorderStroke(1.dp, effectiveAccent.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                Icons.Default.Download,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = effectiveAccent
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                secondaryButtonText,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = effectiveAccent
                            )
                        }
                    },
                    second = { mod ->
                        Button(
                            onClick = onPrimaryClick,
                            modifier = mod.minActionHeight(),
                            colors = ButtonDefaults.buttonColors(containerColor = effectiveButtonColor),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Text(
                                primaryButtonText,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color.White
                            )
                        }
                    }
                )
            } else {
                Button(
                    onClick = onPrimaryClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minActionHeight(),
                    colors = ButtonDefaults.buttonColors(containerColor = effectiveButtonColor),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Text(
                        primaryButtonText,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun ModuleFeatureChip(
    feat: String,
    palette: com.example.ui.theme.HubAdaptivePalette,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = palette.surfaceSubtle,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
    ) {
        Text(
            feat,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Medium,
            color = palette.inkPrimary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
