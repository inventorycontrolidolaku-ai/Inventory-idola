package com.example.modules.baretur.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.modules.baretur.data.model.MasterItem
import com.example.modules.baretur.ui.BaViewModel
import com.example.modules.baretur.util.FormatUtil
import com.example.modules.piglobal.ui.components.FastSearchableListDialog
import com.example.modules.piglobal.util.PiConstants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogGambarScreen(
    viewModel: BaViewModel,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val masterBarang by viewModel.masterBarang.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }
    var isGridView by remember { mutableStateOf(true) }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var onlyWithPhotos by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var previewItem by remember { mutableStateOf<MasterItem?>(null) }
    var displayLimit by remember { mutableStateOf(80) }

    // Debounce input pencarian untuk menghilangkan delay saat mengetik
    LaunchedEffect(searchQuery) {
        if (searchQuery.isBlank()) {
            debouncedQuery = ""
        } else {
            delay(100)
            debouncedQuery = searchQuery
        }
    }

    // Reset pagination display limit saat query / kategori berubah
    LaunchedEffect(debouncedQuery, selectedCategory, onlyWithPhotos) {
        displayLimit = 80
    }

    // Ekstrak kategori unik dari data produk + seluruh kategori standar Idolmart
    val categories = remember(masterBarang) {
        val set = linkedSetOf("Semua")
        masterBarang.forEach { item ->
            if (item.kategori.isNotBlank()) set.add(item.kategori.trim())
            if (item.subkategori.isNotBlank()) set.add(item.subkategori.trim())
        }
        PiConstants.KAT_UMUM.forEach { cat ->
            set.add(cat)
        }
        set.toList()
    }

    // Filter cepat di background thread & utamakan produk yang memiliki foto
    var filteredList by remember(masterBarang) { mutableStateOf(masterBarang) }

    LaunchedEffect(masterBarang, debouncedQuery, selectedCategory, onlyWithPhotos) {
        withContext(Dispatchers.Default) {
            val q = debouncedQuery.trim()
            val hasQ = q.isNotEmpty()

            val filtered = masterBarang.filter { item ->
                val matchesQuery = !hasQ ||
                        item.sku.contains(q, ignoreCase = true) ||
                        item.barcode.contains(q, ignoreCase = true) ||
                        item.nama.contains(q, ignoreCase = true) ||
                        item.kategori.contains(q, ignoreCase = true) ||
                        item.subkategori.contains(q, ignoreCase = true) ||
                        item.effectiveCategory.contains(q, ignoreCase = true)

                val matchesCat = selectedCategory == "Semua" ||
                        item.kategori.equals(selectedCategory, ignoreCase = true) ||
                        item.kategori.contains(selectedCategory, ignoreCase = true) ||
                        selectedCategory.contains(item.kategori.takeIf { it.isNotBlank() } ?: "___", ignoreCase = true) ||
                        item.subkategori.contains(selectedCategory, ignoreCase = true) ||
                        item.effectiveCategory.contains(selectedCategory, ignoreCase = true)

                val matchesPhoto = !onlyWithPhotos || item.hasPhoto

                matchesQuery && matchesCat && matchesPhoto
            }.sortedWith(
                // 1. UTAMAKAN PRODUK YANG MEMILIKI FOTO
                compareByDescending<MasterItem> { it.hasPhoto }
                    // 2. Prioritas kecocokan query
                    .thenBy { if (hasQ && it.sku.equals(q, ignoreCase = true)) 0 else 1 }
                    .thenBy { if (hasQ && it.sku.startsWith(q, ignoreCase = true)) 0 else 1 }
                    .thenBy { if (hasQ && it.nama.startsWith(q, ignoreCase = true)) 0 else 1 }
                    .thenBy { it.nama }
            )
            filteredList = filtered
        }
    }

    val displayedItems = remember(filteredList, displayLimit) {
        filteredList.take(displayLimit)
    }

    val photoCount = remember(filteredList) {
        filteredList.count { it.hasPhoto }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("katalog_gambar_open_drawer")
                    ) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu Drawer", tint = Color.White)
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF0F766E),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Katalog Gambar Produk", fontWeight = FontWeight.Bold, fontSize = 16.5.sp, color = Color.White)
                            Text("Pencarian SKU & Foto MasterBarang", fontSize = 11.sp, color = Color(0xFFCCFBF1))
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refreshAllFromServer() }) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Sinkronkan", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0D9488)
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8FAFC))
        ) {
            // Header Search & Toggle View
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Ketik SKU / Barcode / Nama / Kategori...", fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color(0xFF0D9488)) },
                            trailingIcon = {
                                if (searchQuery.isNotBlank()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("katalog_search_input"),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp)
                        )

                        Spacer(Modifier.width(8.dp))

                        // Tombol Filter Kategori di samping pencarian
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selectedCategory != "Semua") Color(0xFF0D9488) else Color(0xFFF1F5F9),
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(
                                onClick = { showCategoryDialog = true },
                                modifier = Modifier.testTag("katalog_category_filter_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FilterList,
                                    contentDescription = "Pilih Kategori",
                                    tint = if (selectedCategory != "Semua") Color.White else Color(0xFF0D9488)
                                )
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        // Grid / List toggle button
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF1F5F9),
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(
                                onClick = { isGridView = !isGridView },
                                modifier = Modifier.testTag("toggle_katalog_view_mode")
                            ) {
                                Icon(
                                    imageVector = if (isGridView) Icons.Default.ViewList else Icons.Default.GridView,
                                    contentDescription = "Ganti Tampilan",
                                    tint = Color(0xFF0D9488)
                                )
                            }
                        }
                    }

                    // Banner filter kategori aktif jika ada kategori terpilih
                    if (selectedCategory != "Semua") {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFCCFBF1),
                            border = BorderStroke(1.dp, Color(0xFF0D9488).copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.FilterList,
                                        contentDescription = null,
                                        tint = Color(0xFF0F766E),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "Filter Kategori: $selectedCategory",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F766E),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { selectedCategory = "Semua" },
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Hapus Filter Kategori",
                                        tint = Color(0xFF0F766E),
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Kategori & Filter Ada Foto horizontal pills
                    Spacer(Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Filter Cepat: Hanya yang Ada Foto
                        item {
                            FilterChip(
                                selected = onlyWithPhotos,
                                onClick = { onlyWithPhotos = !onlyWithPhotos },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                        tint = if (onlyWithPhotos) Color(0xFF0D9488) else Color.Gray
                                    )
                                },
                                label = {
                                    Text(
                                        "📷 Ada Foto (${photoCount})",
                                        fontSize = 11.sp,
                                        fontWeight = if (onlyWithPhotos) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            )
                        }

                        // Tombol Pilih Kategori Pop-up
                        item {
                            FilterChip(
                                selected = selectedCategory != "Semua",
                                onClick = { showCategoryDialog = true },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.FilterList,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = if (selectedCategory != "Semua") Color(0xFF0D9488) else Color.Gray
                                    )
                                },
                                label = {
                                    Text(
                                        if (selectedCategory == "Semua") "Pilih Kategori…" else selectedCategory,
                                        fontSize = 11.sp,
                                        fontWeight = if (selectedCategory != "Semua") FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            )
                        }

                        items(categories.take(15)) { cat ->
                            if (cat != "Semua") {
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = if (selectedCategory == cat) "Semua" else cat },
                                    label = { Text(cat, fontSize = 11.sp, fontWeight = if (selectedCategory == cat) FontWeight.Bold else FontWeight.Normal) }
                                )
                            }
                        }
                    }
                }
            }

            // Status bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Ditemukan ${filteredList.size} produk",
                        fontSize = 11.5.sp,
                        color = Color.DarkGray,
                        fontWeight = FontWeight.Medium
                    )
                    if (photoCount > 0) {
                        Text(
                            text = " • $photoCount ada foto",
                            fontSize = 11.sp,
                            color = Color(0xFF0D9488),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = if (displayedItems.size < filteredList.size) "Menampilkan ${displayedItems.size} teratas" else "Ketuk untuk perbesar",
                    fontSize = 10.5.sp,
                    color = Color(0xFF0D9488),
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(4.dp))

            // Main Content: Grid or List
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                if (filteredList.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ImageNotSupported,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = Color.LightGray
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (searchQuery.isNotBlank()) "Tidak ada produk cocok dengan '$searchQuery'" else "Belum ada data barang",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Tekan tombol sinkronkan di kanan atas untuk memuat dari spreadsheet",
                            fontSize = 11.5.sp,
                            color = Color.Gray
                        )
                    }
                } else if (isGridView) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(displayedItems, key = { index, item -> "${item.sku}_$index" }) { _, item ->
                            ProductImageGridCard(
                                item = item,
                                onClick = { previewItem = item }
                            )
                        }

                        if (displayedItems.size < filteredList.size) {
                            item(span = { GridItemSpan(2) }) {
                                OutlinedButton(
                                    onClick = { displayLimit += 80 },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Muat 80 Produk Lainnya (${filteredList.size - displayedItems.size} tersisa)", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(displayedItems, key = { index, item -> "${item.sku}_$index" }) { _, item ->
                            ProductImageListCard(
                                item = item,
                                onClick = { previewItem = item }
                            )
                        }

                        if (displayedItems.size < filteredList.size) {
                            item {
                                OutlinedButton(
                                    onClick = { displayLimit += 80 },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Muat 80 Produk Lainnya (${filteredList.size - displayedItems.size} tersisa)", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal detail gambar produk resolusi tinggi
    previewItem?.let { item ->
        ProductImageDetailModal(
            item = item,
            onDismiss = { previewItem = null }
        )
    }

    // Dialog Pencarian & Pemilihan Kategori Cepat
    if (showCategoryDialog) {
        FastSearchableListDialog(
            title = "Pilih Filter Kategori Barang",
            items = categories,
            onSelect = {
                selectedCategory = it
                showCategoryDialog = false
            },
            onDismiss = { showCategoryDialog = false }
        )
    }
}

@Composable
fun ProductImageGridCard(
    item: MasterItem,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val imageUrl = item.effectiveImageUrl

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("katalog_grid_item_${item.sku}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            // Container Gambar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
            ) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = item.nama,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                    loading = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = Color(0xFF0D9488))
                        }
                    },
                    error = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(8.dp)
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.height(4.dp))
                            Text("Foto Belum Tersedia", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                        }
                    }
                )

                // Badge harga di atas gambar
                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                ) {
                    Text(
                        FormatUtil.formatRupiah(item.harga),
                        color = Color.White,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Badge Ada Foto jika produk memiliki foto
                if (item.hasPhoto) {
                    Surface(
                        color = Color(0xFF0D9488),
                        shape = RoundedCornerShape(bottomEnd = 8.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("Ada Foto", color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Deskripsi Teks
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = item.sku,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color(0xFF0D9488),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = item.nama,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = Color(0xFF1E293B),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
                if (item.kategori.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.kategori,
                        fontSize = 9.5.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ProductImageListCard(
    item: MasterItem,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val imageUrl = item.effectiveImageUrl

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("katalog_list_item_${item.sku}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail kotak
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFF1F5F9),
                modifier = Modifier.size(72.dp)
            ) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = item.nama,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                    loading = {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color(0xFF0D9488))
                        }
                    },
                    error = {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(24.dp))
                        }
                    }
                )
            }

            Spacer(Modifier.width(12.dp))

            // Info produk
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.sku,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color(0xFF0D9488)
                        )
                        if (item.hasPhoto) {
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                color = Color(0xFFCCFBF1),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "ADA FOTO",
                                    color = Color(0xFF0F766E),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = FormatUtil.formatRupiah(item.harga),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF059669)
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = item.nama,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    color = Color(0xFF1E293B),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.kategori.isNotBlank() || item.barcode.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = listOfNotNull(
                            item.barcode.takeIf { it.isNotBlank() }?.let { "Bar: $it" },
                            item.kategori.takeIf { it.isNotBlank() }
                        ).joinToString(" • "),
                        fontSize = 10.5.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ProductImageDetailModal(
    item: MasterItem,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val imageUrl = item.effectiveImageUrl
    var isZoomed by remember { mutableStateOf(false) }

    fun copyToClipboard(label: String, text: String) {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val clip = ClipData.newPlainText(label, text)
            clipboard?.setPrimaryClip(clip)
            Toast.makeText(context, "$label disalin ke clipboard", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal menyalin: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Header Top
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Pratinjau Foto Produk",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "SKU: ${item.sku}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.5.sp,
                            color = Color(0xFF0D9488),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Clear, contentDescription = "Tutup")
                    }
                }

                Spacer(Modifier.height(10.dp))

                // High-res Image Box
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF8FAFC),
                    border = CardDefaults.outlinedCardBorder(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isZoomed) 320.dp else 240.dp)
                        .clickable { isZoomed = !isZoomed }
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        SubcomposeAsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(imageUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = item.nama,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            contentScale = if (isZoomed) ContentScale.Crop else ContentScale.Fit,
                            loading = {
                                Box(contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = Color(0xFF0D9488), strokeWidth = 3.dp)
                                }
                            },
                            error = {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.ImageNotSupported, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(48.dp))
                                    Spacer(Modifier.height(6.dp))
                                    Text("Gambar Belum Tersedia di Server", fontSize = 11.5.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                                    Text("URL: $imageUrl", fontSize = 9.sp, color = Color.LightGray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        )

                        // Zoom indicator badge
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.5f),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isZoomed) "Normal" else "Zoom", color = Color.White, fontSize = 10.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Detail info
                Text(
                    text = item.nama,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF1E293B)
                )

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Harga Jual:",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = FormatUtil.formatRupiah(item.harga),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF059669)
                    )
                }

                if (item.barcode.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Barcode:",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = item.barcode,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.Default.ContentCopy,
                                contentDescription = "Salin Barcode",
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { copyToClipboard("Barcode", item.barcode) },
                                tint = Color(0xFF0D9488)
                            )
                        }
                    }
                }

                if (item.kategori.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Kategori:",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = item.effectiveCategory,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.DarkGray
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Actions row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { copyToClipboard("SKU", item.sku) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Salin SKU", fontSize = 11.5.sp)
                    }

                    if (imageUrl.isNotBlank()) {
                        Button(
                            onClick = {
                                try {
                                    if (imageUrl.startsWith("file://")) {
                                        Toast.makeText(context, "Foto aset lokal sudah tampil dalam resolusi penuh", Toast.LENGTH_SHORT).show()
                                    } else {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(imageUrl)).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        context.startActivity(intent)
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Tidak dapat membuka tautan gambar: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                            Spacer(Modifier.width(4.dp))
                            Text("Buka Gambar", fontSize = 11.5.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
