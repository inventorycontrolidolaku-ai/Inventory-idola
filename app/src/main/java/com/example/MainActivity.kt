package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentReturn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCodeScanner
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
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.outlined.PlaylistAddCheck
import com.example.modules.baretur.ui.screens.KatalogGambarScreen
import com.example.modules.piglobal.ui.PiGlobalViewModel
import com.example.modules.piglobal.ui.screens.MonitoringPiScreen
import com.example.modules.piglobal.ui.screens.IdentifikasiPiScreen
import com.example.modules.stockopname.ui.screens.StockOpnameMainScreen
import com.example.ui.theme.InventoryHubTheme
import kotlinx.coroutines.launch

enum class HubModule(
    val title: String,
    val shortLabel: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val themeColor: Color
) {
    HUB(
        title = "Beranda Hub",
        shortLabel = "Beranda",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        themeColor = Color(0xFF1E3A8A)
    ),
    KATALOG_GAMBAR(
        title = "Katalog Gambar Produk",
        shortLabel = "Katalog Foto",
        selectedIcon = Icons.Filled.PhotoLibrary,
        unselectedIcon = Icons.Outlined.PhotoLibrary,
        themeColor = Color(0xFF0D9488)
    ),
    BA_RETUR(
        title = "BA Retur Barang",
        shortLabel = "BA Retur",
        selectedIcon = Icons.Filled.AssignmentReturn,
        unselectedIcon = Icons.Outlined.AssignmentReturn,
        themeColor = Color(0xFF059669)
    ),
    BA_PI(
        title = "BA PI",
        shortLabel = "BA PI",
        selectedIcon = Icons.Filled.Inventory,
        unselectedIcon = Icons.Outlined.Inventory,
        themeColor = Color(0xFF4F46E5)
    ),
    BA_PRA_PI(
        title = "BA Pra PI",
        shortLabel = "BA Pra PI",
        selectedIcon = Icons.Filled.Storefront,
        unselectedIcon = Icons.Outlined.Storefront,
        themeColor = Color(0xFF0891B2)
    ),
    BARCODE(
        title = "Cetak Barcode EPPOS",
        shortLabel = "Cetak Barcode",
        selectedIcon = Icons.Filled.Print,
        unselectedIcon = Icons.Outlined.Print,
        themeColor = Color(0xFFD97706)
    ),
    MONITORING_PI(
        title = "Monitoring Hasil PI",
        shortLabel = "Monitoring PI",
        selectedIcon = Icons.Filled.FactCheck,
        unselectedIcon = Icons.Outlined.FactCheck,
        themeColor = Color(0xFF1E3A8A)
    ),
    IDENTIFIKASI_PI(
        title = "Identifikasi Hasil PI",
        shortLabel = "Identifikasi PI",
        selectedIcon = Icons.Filled.PlaylistAddCheck,
        unselectedIcon = Icons.Outlined.PlaylistAddCheck,
        themeColor = Color(0xFF7C3AED)
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            com.example.util.configureAppCheck(this, intent)
        } catch (t: Throwable) {
            android.util.Log.w("MainActivity", "AppCheck init non-fatal: ${t.message}")
        }
        enableEdgeToEdge()
        setContent {
            InventoryHubTheme {
                MainAppNavHost()
            }
        }
    }
}

@Composable
fun MainAppNavHost() {
    var currentModule by rememberSaveable { mutableStateOf(HubModule.HUB) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    // Handle drawer back press
    BackHandler(enabled = drawerState.isOpen) {
        coroutineScope.launch { drawerState.close() }
    }

    // Handle back button: return to HUB if not already in HUB
    BackHandler(enabled = !drawerState.isOpen && currentModule != HubModule.HUB) {
        currentModule = HubModule.HUB
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .width(310.dp)
                    .testTag("nav_drawer_sheet"),
                drawerContainerColor = Color.White
            ) {
                // Drawer Header with logo_idola_baru
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    Column {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                            modifier = Modifier
                                .size(width = 110.dp, height = 50.dp)
                                .padding(4.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_idola_baru),
                                contentDescription = "Logo Idolmart",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            "Inventory Hub",
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = Color.White
                        )
                        Text(
                            "PT. IDOLA CAHAYA SEMESTA",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Navigation Items
                HubModule.values().forEach { module ->
                    val selected = currentModule == module
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = if (selected) module.selectedIcon else module.unselectedIcon,
                                contentDescription = null,
                                tint = if (selected) module.themeColor else Color(0xFF64748B)
                            )
                        },
                        label = {
                            Text(
                                module.title,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 14.5.sp,
                                color = if (selected) module.themeColor else Color(0xFF1E293B)
                            )
                        },
                        selected = selected,
                        onClick = {
                            currentModule = module
                            coroutineScope.launch { drawerState.close() }
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = module.themeColor.copy(alpha = 0.12f),
                            unselectedContainerColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                            .testTag("drawer_item_${module.name.lowercase()}")
                    )
                }

                Spacer(modifier = Modifier.weight(1f))
                HorizontalDivider(color = Color(0xFFE2E8F0))

                // Drawer Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Inventory2,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "v2.4 • Idolmart Retail Ops",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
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
                        InventoryHubDashboardScreen(
                            onSelectModule = { currentModule = it },
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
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
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryHubDashboardScreen(
    onSelectModule: (HubModule) -> Unit,
    onOpenDrawer: () -> Unit
) {
    val context = LocalContext.current
    var showInfoDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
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
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.White,
                            modifier = Modifier
                                .size(width = 44.dp, height = 32.dp)
                                .padding(2.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_idola_baru),
                                contentDescription = "Logo Idolmart",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }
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
                    containerColor = Color(0xFF0F172A)
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8FAFC)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Welcome & Announcement Hero Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF10B981).copy(alpha = 0.2f),
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF10B981),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "Sistem Terpadu Aktif",
                                        color = Color(0xFF10B981),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.weight(1f))
                            Text(
                                "PT. IDOLA CAHAYA SEMESTA",
                                fontSize = 11.sp,
                                color = Color.LightGray
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        Text(
                            "Selamat Datang di Inventory Hub",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Kelola seluruh Berita Acara (BA Retur via Impor Excel & Scan PDA, BA PI, BA Pra PI) dan cetak label barcode thermal EPPOS 33x15mm.",
                            fontSize = 12.5.sp,
                            color = Color(0xFFCBD5E1),
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Quick Actions Bar (Unduh Template Excel, Scan PDA, Cetak Barcode)
            item {
                Column {
                    Text(
                        "AKSI CEPAT",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Quick Action: Download Excel Template
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { ExcelHelper.shareTemplateFile(context, asXlsx = true) },
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFA5D6A7))),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF2E7D32),
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text("Template Excel", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF1B5E20))
                                Text("Format resmi .XLSX", fontSize = 10.5.sp, color = Color.DarkGray)
                            }
                        }

                        // Quick Action: Scan PDA / BA Retur
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectModule(HubModule.BA_RETUR) },
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFFDE68A))),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFB45309),
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text("Scan PDA Retur", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF78350F))
                                Text("Impor & Scan PDA", fontSize = 10.5.sp, color = Color.DarkGray)
                            }
                        }

                        // Quick Action: Cetak Barcode EPPOS
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectModule(HubModule.BARCODE) },
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFBFDBFE))),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF1D4ED8),
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Print, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text("Cetak Barcode", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF1E3A8A))
                                Text("EPPOS 33x15mm", fontSize = 10.5.sp, color = Color.DarkGray)
                            }
                        }

                        // Quick Action: Katalog Foto Produk
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectModule(HubModule.KATALOG_GAMBAR) },
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFCCFBF1)),
                            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Color(0xFF99F6E4))),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF0D9488),
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text("Katalog Foto", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF115E59))
                                Text("Cari SKU & Gambar", fontSize = 10.5.sp, color = Color.DarkGray)
                            }
                        }
                    }
                }
            }

            // Section: Modul Utama Terpadu
            item {
                Text(
                    "MODUL OPERASIONAL",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    letterSpacing = 1.sp
                )
            }

            // 0. Module: Katalog Gambar Produk
            item {
                ModuleCard(
                    title = "Katalog Gambar Produk",
                    subtitle = "Pencarian Gambar / Foto sesuai SKU & Nama",
                    badge = "Image Link Master",
                    badgeColor = Color(0xFF0D9488),
                    icon = Icons.Default.PhotoLibrary,
                    iconTint = Color(0xFF0D9488),
                    features = listOf("🖼️ Foto Produk Asli", "🔍 Cari SKU & Barcode", "🔗 Link Gambar Spreadsheet", "📋 Salin SKU & Info"),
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
                    badge = "Excel (.xlsx) & Scan PDA",
                    badgeColor = Color(0xFF059669),
                    icon = Icons.Default.AssignmentReturn,
                    iconTint = Color(0xFF059669),
                    features = listOf("📊 Impor File Excel (.xlsx)", "📥 Download Template", "📱 Scan Barcode PDA", "📄 Export PDF"),
                    description = "Formulir BA Retur otomatis. Mendukung impor langsung berkas Excel (.xlsx & .csv), Scan Barcode terminal PDA handheld, dan ekspor dokumen PDF resmi.",
                    primaryButtonText = "Buka BA Retur",
                    secondaryButtonText = "Download Template",
                    onPrimaryClick = { onSelectModule(HubModule.BA_RETUR) },
                    onSecondaryClick = { ExcelHelper.shareTemplateFile(context, asXlsx = true) }
                )
            }

            // 2. Module: BA PI (previously Stock Opname)
            item {
                ModuleCard(
                    title = "BA PI",
                    subtitle = "Laporan Inventaris, Checklist & Usulan Solusi",
                    badge = "Checklist & Signature",
                    badgeColor = Color(0xFF4F46E5),
                    icon = Icons.Default.Inventory,
                    iconTint = Color(0xFF4F46E5),
                    features = listOf("📋 Laporan Hasil PI", "✅ Checklist Verifikasi", "✍️ Tanda Tangan Digital", "📑 Cetak PDF"),
                    description = "Formulir Berita Acara PI (Stock Opname) toko, rekap selisih inventaris, verifikasi checklist kepatuhan rak & display, serta usulan solusi operasional.",
                    primaryButtonText = "Buka BA PI",
                    onPrimaryClick = { onSelectModule(HubModule.BA_PI) }
                )
            }

            // 3. Module: BA Pra PI (previously Physical Inventory)
            item {
                ModuleCard(
                    title = "BA Pra PI",
                    subtitle = "Pemeriksaan Persiapan Display & Buffer Toko",
                    badge = "Cloud Sheets Sync",
                    badgeColor = Color(0xFF0891B2),
                    icon = Icons.Default.Storefront,
                    iconTint = Color(0xFF0891B2),
                    features = listOf("🏬 Master Toko", "📊 Stok Display vs Buffer", "📸 Foto Bukti Toko", "☁️ Sinkron Spreadsheet"),
                    description = "Pemeriksaan berkala stok fisik toko, perbandingan stok display vs buffer, persentase akurasi, lampiran dokumentasi foto, dan sinkronisasi otomatis ke Google Sheets.",
                    primaryButtonText = "Buka BA Pra PI",
                    onPrimaryClick = { onSelectModule(HubModule.BA_PRA_PI) }
                )
            }

            // 4. Module: Cetak Barcode EPPOS
            item {
                ModuleCard(
                    title = "Cetak Barcode EPPOS",
                    subtitle = "Printer Thermal Bluetooth 33x15mm",
                    badge = "Thermal Label",
                    badgeColor = Color(0xFFD97706),
                    icon = Icons.Default.Print,
                    iconTint = Color(0xFFD97706),
                    features = listOf("🏷️ Label 33x15mm", "📶 Bluetooth Thermal", "📦 Antrean Multi-Item", "🔄 Sinkron Master GAS"),
                    description = "Cetak label harga dan barcode ukuran standar 33x15mm langsung ke printer Bluetooth POS/EPPOS. Dilengkapi simulasi pratinjau label.",
                    primaryButtonText = "Buka Cetak Barcode",
                    onPrimaryClick = { onSelectModule(HubModule.BARCODE) }
                )
            }

            // 5. Module: Monitoring Hasil PI
            item {
                ModuleCard(
                    title = "Monitoring Hasil PI",
                    subtitle = "Ceklis & Rekap Release Dokumen PI Global",
                    badge = "Release Dokumen",
                    badgeColor = Color(0xFF1E3A8A),
                    icon = Icons.Default.FactCheck,
                    iconTint = Color(0xFF1E3A8A),
                    features = listOf("📋 Ceklis Release Toko", "📊 Rekap Monitoring Real-Time", "☁️ Sinkron Google Sheets", "🔄 Mode Offline Otomatis"),
                    description = "Monitoring checklist dan verifikasi dokumen release hasil PI (Stock Opname) per toko Idolmart, status release fisik & sistem, serta sinkronisasi data ke spreadsheet pusat.",
                    primaryButtonText = "Buka Monitoring PI",
                    onPrimaryClick = { onSelectModule(HubModule.MONITORING_PI) }
                )
            }

            // 6. Module: Identifikasi Hasil PI
            item {
                ModuleCard(
                    title = "Identifikasi Hasil PI",
                    subtitle = "Identifikasi Temuan SKU & Rekonsiliasi Selisih",
                    badge = "Temuan SKU",
                    badgeColor = Color(0xFF7C3AED),
                    icon = Icons.Default.PlaylistAddCheck,
                    iconTint = Color(0xFF7C3AED),
                    features = listOf("🔍 Input Multi-SKU Temuan", "🏷️ Kriteria Selisih (Plus/Minus)", "📈 Rekap Rupiah & Fisik", "☁️ Sinkron Tab Temuan"),
                    description = "Formulir pencatatan dan identifikasi selisih fisik vs sistem per SKU temuan hasil PI, kalkulasi otomatis nilai rupiah selisih, kriteria kesalahan, dan integrasi Google Sheets.",
                    primaryButtonText = "Buka Identifikasi PI",
                    onPrimaryClick = { onSelectModule(HubModule.IDENTIFIKASI_PI) }
                )
            }

            // Footer note
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Ketuk ikon garis 3 di kiri atas untuk beralih modul kapan saja.",
                            fontSize = 11.5.sp,
                            color = Color.DarkGray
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
            confirmButton = {
                Button(onClick = { showInfoDialog = false }) {
                    Text("Mengerti")
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.White,
                        modifier = Modifier
                            .size(width = 38.dp, height = 26.dp)
                            .padding(1.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_idola_baru),
                            contentDescription = "Logo Idolmart",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("Tentang Inventory Hub", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Petunjuk Penggunaan Modul:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        "1. BA Retur: Gunakan 'Template Excel' untuk mengisi data barang retur di Excel/WPS, lalu ketuk 'Impor Excel' atau gunakan 'Scan PDA' untuk input scanner handheld.",
                        fontSize = 12.sp
                    )
                    Text(
                        "2. BA PI: Formulir Berita Acara PI (Stock Opname) toko dengan checklist kepatuhan dan tanda tangan digital untuk ekspor PDF resmi.",
                        fontSize = 12.sp
                    )
                    Text(
                        "3. BA Pra PI: Formulir pra-persiapan PI, audit stok display vs buffer, dokumentasi foto toko, dan sinkronisasi Google Sheets.",
                        fontSize = 12.sp
                    )
                    Text(
                        "4. Cetak Barcode EPPOS: Cetak label stiker barcode 33x15mm via Bluetooth Thermal Printer EPPOS.",
                        fontSize = 12.sp
                    )
                    Text(
                        "5. Monitoring Hasil PI: Ceklis dan rekap release dokumen PI Global per toko, status release sistem vs fisik, serta sinkronisasi Google Sheets.",
                        fontSize = 12.sp
                    )
                    Text(
                        "6. Identifikasi Hasil PI: Pencatatan temuan SKU selisih hasil PI, kalkulasi nominal rupiah, kriteria kesalahan, dan integrasi spreadsheet.",
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Gunakan menu garis 3 di sudut kiri atas layar untuk navigasi cepat antar modul.",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1E3A8A)
                    )
                }
            }
        )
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
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_module_${title.lowercase().replace(" ", "_")}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Icon, Title & Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = iconTint.copy(alpha = 0.12f),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        subtitle,
                        fontSize = 11.5.sp,
                        color = Color.Gray
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        badge,
                        color = badgeColor,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Description
            Text(
                description,
                fontSize = 12.5.sp,
                color = Color(0xFF334155),
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(12.dp))

            // Feature Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                features.take(2).forEach { feat ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            feat,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF475569),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            maxLines = 1
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                features.drop(2).take(2).forEach { feat ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            feat,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF475569),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (secondaryButtonText != null && onSecondaryClick != null) {
                    OutlinedButton(
                        onClick = onSecondaryClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            Icons.Default.Download,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = iconTint
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            secondaryButtonText,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = iconTint
                        )
                    }
                }

                Button(
                    onClick = onPrimaryClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = iconTint),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Text(
                        primaryButtonText,
                        fontSize = 12.sp,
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
