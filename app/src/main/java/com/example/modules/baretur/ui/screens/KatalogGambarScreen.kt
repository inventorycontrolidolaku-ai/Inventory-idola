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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.mutableIntStateOf
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.modules.baretur.data.model.MasterItem
import com.example.modules.baretur.ui.BaViewModel
import com.example.modules.baretur.util.FormatUtil
import com.example.modules.baretur.util.PhotoStatusTracker
import com.example.modules.piglobal.ui.components.FastSearchableListDialog
import com.example.modules.piglobal.util.PiConstants
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubAdaptiveTopBar
import com.example.ui.theme.HubBlueSoft
import com.example.ui.theme.HubCanvasBg
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubResponsivePair
import com.example.ui.theme.HubStatusSuccess
import com.example.ui.theme.HubSubtleBg
import com.example.ui.theme.HubSurfaceColor
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.hubAdaptiveDialogWidth
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaScannerEnter

@Composable
fun KatalogGambarScreen(
    viewModel: BaViewModel,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val spec = LocalHubViewportSpec.current
    LaunchedEffect(Unit) {
        PhotoStatusTracker.init(context)
    }

    val masterBarang by viewModel.masterBarang.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var isGridView by remember { mutableStateOf(true) }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var selectedSubCategory by remember { mutableStateOf("Semua Subkategori") }
    var onlyWithPhotos by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var previewItem by remember { mutableStateOf<MasterItem?>(null) }

    // Reset subkategori saat kategori utama berubah
    LaunchedEffect(selectedCategory) {
        selectedSubCategory = "Semua Subkategori"
    }

    // Hanya Kategori Utama (MURNI TANPA SUBKATEGORI)
    val categories = remember(masterBarang) {
        val set = linkedSetOf("Semua")
        masterBarang.forEach { item ->
            val k = item.kategori.trim()
            if (k.isNotBlank()) {
                set.add(k)
            }
        }
        PiConstants.KAT_UMUM.filter { it != "ALL" }.forEach { cat ->
            set.add(cat)
        }
        set.toList()
    }

    // Subkategori yang relevan hanya untuk kategori utama yang dipilih
    val availableSubCategories = remember(masterBarang, selectedCategory) {
        if (selectedCategory == "Semua") emptyList()
        else {
            val subSet = linkedSetOf("Semua Subkategori")
            masterBarang.forEach { item ->
                if (item.matchesCategory(selectedCategory)) {
                    val sub = item.subkategori.trim()
                    if (sub.isNotBlank()) subSet.add(sub)
                }
            }
            if (subSet.size > 1) subSet.toList() else emptyList()
        }
    }

    // Filter asinkron di background thread (Dispatchers.Default) sehingga UI thread 100% mulus dan bebas delay saat ketik
    var filteredList by remember { mutableStateOf<List<MasterItem>>(emptyList()) }
    var photoCount by remember { mutableIntStateOf(0) }
    var isFiltering by remember { mutableStateOf(false) }

    LaunchedEffect(masterBarang, searchQuery, selectedCategory, selectedSubCategory, onlyWithPhotos) {
        isFiltering = true
        val result = withContext(Dispatchers.Default) {
            val q = searchQuery.trim()
            val hasQ = q.isNotEmpty()
            val tokens = if (hasQ) q.lowercase().split("\\s+".toRegex()).filter { it.isNotBlank() } else emptyList()
            val isAllCat = selectedCategory == "Semua" || selectedCategory.isBlank()
            val targetCatCode = if (!isAllCat) selectedCategory.takeWhile { it.isDigit() } else ""
            val selectedCatLower = if (!isAllCat) selectedCategory.lowercase() else ""
            val isAllSub = selectedSubCategory == "Semua Subkategori" || selectedSubCategory.isBlank()

            val scoredItems = ArrayList<Pair<MasterItem, Int>>(minOf(masterBarang.size, 1000))
            var totalPhotos = 0

            for (item in masterBarang) {
                val hasPhoto = item.hasPhoto
                if (hasPhoto) totalPhotos++

                if (onlyWithPhotos && !hasPhoto) continue

                // Fast category check
                val matchesCat = if (isAllCat) true else {
                    val cat = item.kategori.trim()
                    if (cat.isNotEmpty()) {
                        cat.equals(selectedCategory, ignoreCase = true) ||
                        (targetCatCode.isNotEmpty() && cat.startsWith(targetCatCode)) ||
                        cat.contains(selectedCatLower, ignoreCase = true) ||
                        selectedCatLower.contains(cat.lowercase())
                    } else {
                        item.matchesCategory(selectedCategory)
                    }
                }
                if (!matchesCat) continue

                // Fast subcategory check
                val matchesSub = if (isAllSub) true else {
                    item.subkategori.trim().equals(selectedSubCategory, ignoreCase = true)
                }
                if (!matchesSub) continue

                // Fast token query matching
                if (!hasQ) {
                    val score = if (hasPhoto) 1000 else 0
                    scoredItems.add(Pair(item, score))
                } else {
                    val sku = item.sku.lowercase()
                    val barcode = item.barcode.lowercase()
                    val nama = item.nama.lowercase()
                    val cat = item.kategori.lowercase()
                    val sub = item.subkategori.lowercase()

                    val allTokensMatch = tokens.all { t ->
                        sku.contains(t) || barcode.contains(t) || nama.contains(t) || cat.contains(t) || sub.contains(t)
                    }
                    if (!allTokensMatch) continue

                    // Skor ranking numerik tunggal: perbandingan integer sangat cepat (0 delay)
                    var score = if (hasPhoto) 1000 else 0
                    val qLower = q.lowercase()
                    if (sku == qLower || barcode == qLower) {
                        score += 600
                    } else if (sku.startsWith(qLower) || barcode.startsWith(qLower)) {
                        score += 400
                    } else if (nama.startsWith(qLower)) {
                        score += 300
                    } else if (nama.contains(qLower)) {
                        score += 150
                    }
                    scoredItems.add(Pair(item, score))
                }
            }

            // Urutkan berdasarkan skor numerik (descending) lalu nama (ascending)
            scoredItems.sortWith(
                compareByDescending<Pair<MasterItem, Int>> { it.second }
                    .thenBy { it.first.nama }
            )

            val output = ArrayList<MasterItem>(scoredItems.size)
            for (p in scoredItems) {
                output.add(p.first)
            }
            Pair(output, totalPhotos)
        }

        filteredList = result.first
        photoCount = result.second
        isFiltering = false
    }

    // Paging 3 Flow untuk memuat data secara bertahap saat di-scroll (bebas lag & hemat memori)
    val pagingDataFlow = remember(filteredList) {
        viewModel.getPagingDataFlow(filteredList)
    }
    val lazyPagingItems = pagingDataFlow.collectAsLazyPagingItems()

    Scaffold(
        topBar = {
            HubAdaptiveTopBar(
                title = "Katalog Gambar Produk",
                subtitle = "Pencarian SKU & Foto MasterBarang",
                navigationIcon = {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("katalog_gambar_open_drawer")
                    ) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu Drawer", tint = Color.White)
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
                containerColor = Color(0xFF1546B5)
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(HubCanvasBg)
        ) {
            // Header Search & Toggle View
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spec.screenPadding, vertical = if (spec.isCompactPda) 6.dp else 10.dp),
                colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(spec.cardPadding)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        KatalogSearchInput(
                            initialQuery = searchQuery,
                            onQueryChange = { searchQuery = it },
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(Modifier.width(8.dp))

                        // Tombol Filter Kategori di samping pencarian
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selectedCategory != "Semua") Color(0xFF1546B5) else HubSubtleBg,
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(
                                onClick = { showCategoryDialog = true },
                                modifier = Modifier.testTag("katalog_category_filter_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FilterList,
                                    contentDescription = "Pilih Kategori",
                                    tint = if (selectedCategory != "Semua") Color.White else HubAccent
                                )
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        // Grid / List toggle button
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = HubSubtleBg,
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(
                                onClick = { isGridView = !isGridView },
                                modifier = Modifier.testTag("toggle_katalog_view_mode")
                            ) {
                                Icon(
                                    imageVector = if (isGridView) Icons.Default.ViewList else Icons.Default.GridView,
                                    contentDescription = "Ganti Tampilan",
                                    tint = HubAccent
                                )
                            }
                        }
                    }

                    if (isFiltering) {
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().height(2.dp),
                            color = HubAccent,
                            trackColor = HubBlueSoft
                        )
                    }

                    // Banner filter kategori aktif jika ada kategori terpilih
                    if (selectedCategory != "Semua") {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = HubBlueSoft,
                            border = BorderStroke(1.dp, HubAccent.copy(alpha = 0.3f)),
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
                                        tint = HubAccent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "Kategori: $selectedCategory" +
                                                if (selectedSubCategory != "Semua Subkategori") " > $selectedSubCategory" else "",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = HubAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        selectedCategory = "Semua"
                                        selectedSubCategory = "Semua Subkategori"
                                    },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Hapus Filter Kategori",
                                        tint = HubAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Kategori Utama & Filter Ada Foto horizontal pills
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
                                        tint = if (onlyWithPhotos) HubAccent else HubInkMuted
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

                        // Tombol Pilih Kategori Pop-up (Hanya Kategori Utama)
                        item {
                            FilterChip(
                                selected = selectedCategory != "Semua",
                                onClick = { showCategoryDialog = true },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.FilterList,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = if (selectedCategory != "Semua") HubAccent else HubInkMuted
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

                    // Subkategori horizontal pills (hanya muncul saat ada kategori utama yang memiliki subkategori)
                    if (availableSubCategories.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(availableSubCategories) { sub ->
                                FilterChip(
                                    selected = selectedSubCategory == sub,
                                    onClick = { selectedSubCategory = sub },
                                    label = {
                                        Text(
                                            sub,
                                            fontSize = 10.5.sp,
                                            fontWeight = if (selectedSubCategory == sub) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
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
                        color = HubInkMuted,
                        fontWeight = FontWeight.Medium
                    )
                    if (photoCount > 0) {
                        Text(
                            text = " • $photoCount ada foto",
                            fontSize = 11.sp,
                            color = HubAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = if (lazyPagingItems.itemCount < filteredList.size) "Paging 3: ${lazyPagingItems.itemCount} dari ${filteredList.size}" else "Ketuk untuk perbesar",
                    fontSize = 10.5.sp,
                    color = HubAccent,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(4.dp))

            // Main Content: Grid or List via Paging 3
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
                            tint = HubInkMuted
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (searchQuery.isNotBlank()) "Tidak ada produk cocok dengan '$searchQuery'" else "Belum ada data barang",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = HubInkMuted
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Tekan tombol sinkronkan di kanan atas untuk memuat dari spreadsheet",
                            fontSize = 11.5.sp,
                            color = HubInkMuted
                        )
                    }
                } else if (isGridView) {
                    val gridColumns = if (spec.isNarrowWidth) 1 else 2
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(gridColumns),
                        contentPadding = PaddingValues(spec.screenPadding),
                        horizontalArrangement = Arrangement.spacedBy(spec.itemSpacing),
                        verticalArrangement = Arrangement.spacedBy(spec.itemSpacing),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            count = lazyPagingItems.itemCount,
                            key = lazyPagingItems.itemKey { "${it.sku}_${it.barcode}" }
                        ) { index ->
                            val item = lazyPagingItems[index]
                            if (item != null) {
                                ProductImageGridCard(
                                    item = item,
                                    onClick = { previewItem = item }
                                )
                            }
                        }

                        // Paging 3 append loader: memuat halaman berikutnya otomatis saat di-scroll
                        if (lazyPagingItems.loadState.append is LoadState.Loading) {
                            item(span = { GridItemSpan(gridColumns) }) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp,
                                        color = HubAccent
                                    )
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(spec.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(spec.itemSpacing),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            count = lazyPagingItems.itemCount,
                            key = lazyPagingItems.itemKey { "${it.sku}_${it.barcode}" }
                        ) { index ->
                            val item = lazyPagingItems[index]
                            if (item != null) {
                                ProductImageListCard(
                                    item = item,
                                    onClick = { previewItem = item }
                                )
                            }
                        }

                        // Paging 3 append loader: memuat halaman berikutnya otomatis saat di-scroll
                        if (lazyPagingItems.loadState.append is LoadState.Loading) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp,
                                        color = HubAccent
                                    )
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
    val spec = LocalHubViewportSpec.current
    val imageUrl = item.effectiveImageUrl

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("katalog_grid_item_${item.sku}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
        border = BorderStroke(1.dp, HubCardBorder),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            // 1. Header Kode SKU & Kategori (Muncul Seketika saat Pencarian)
            Surface(
                color = HubSubtleBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.sku,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        color = HubAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.hasPhoto) {
                        Surface(
                            color = HubBlueSoft,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "FOTO",
                                color = HubAccent,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            // 2. Container Gambar (Asynchronous, placeholder instan tanpa blocking rendering kode)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(HubSubtleBg),
                contentAlignment = Alignment.Center
            ) {
                // Placeholder ikon yang langsung tampil tanpa menunggu unduh foto
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = null,
                    tint = HubInkMuted,
                    modifier = Modifier.size(36.dp)
                )

                if (imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(imageUrl)
                            .size(if (spec.isLowRamDevice) 240 else 360)
                            .crossfade(!spec.isLowRamDevice)
                            .listener(
                                onSuccess = { _, _ -> PhotoStatusTracker.markHasPhoto(item.sku, true) },
                                onError = { _, _ -> PhotoStatusTracker.markHasPhoto(item.sku, false) }
                            )
                            .build(),
                        contentDescription = item.nama,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }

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
            }

            // 3. Deskripsi Teks Produk
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = item.nama,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = HubInkPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
                if (item.effectiveCategory.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.effectiveCategory,
                        fontSize = 9.5.sp,
                        color = HubAccent,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (item.barcode.isNotBlank() && item.barcode != item.sku) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Bar: ${item.barcode}",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = HubInkMuted,
                        maxLines = 1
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
    val spec = LocalHubViewportSpec.current
    val imageUrl = item.effectiveImageUrl

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("katalog_list_item_${item.sku}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
        border = BorderStroke(1.dp, HubCardBorder),
        elevation = CardDefaults.cardElevation(1.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail kotak instan dengan AsyncImage di atas placeholder
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = HubSubtleBg,
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = HubInkMuted,
                        modifier = Modifier.size(24.dp)
                    )
                    if (imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(imageUrl)
                                .size(if (spec.isLowRamDevice) 112 else 160)
                                .crossfade(!spec.isLowRamDevice)
                                .listener(
                                    onSuccess = { _, _ -> PhotoStatusTracker.markHasPhoto(item.sku, true) },
                                    onError = { _, _ -> PhotoStatusTracker.markHasPhoto(item.sku, false) }
                                )
                                .build(),
                            contentDescription = item.nama,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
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
                            color = HubAccent
                        )
                        if (item.hasPhoto) {
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                color = HubBlueSoft,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "ADA FOTO",
                                    color = HubAccent,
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
                        color = HubStatusSuccess
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = item.nama,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    color = HubInkPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.effectiveCategory.isNotBlank() || item.barcode.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = listOfNotNull(
                            item.barcode.takeIf { it.isNotBlank() }?.let { "Bar: $it" },
                            item.effectiveCategory.takeIf { it.isNotBlank() }
                        ).joinToString(" • "),
                        fontSize = 10.5.sp,
                        color = HubInkMuted,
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
    val spec = LocalHubViewportSpec.current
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
                .hubAdaptiveDialogWidth()
                .padding(vertical = if (spec.isShortHeight) 8.dp else 16.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spec.cardPadding)
            ) {
                // Header Top
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pratinjau Foto Produk",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = HubInkPrimary
                        )
                        Text(
                            text = "SKU: ${item.sku}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.5.sp,
                            color = HubAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Default.Clear, contentDescription = "Tutup")
                    }
                }

                Spacer(Modifier.height(10.dp))

                // High-res Image Box
                val boxHeight = if (spec.isShortHeight) {
                    if (isZoomed) 220.dp else 160.dp
                } else {
                    if (isZoomed) 320.dp else 240.dp
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = HubSubtleBg,
                    border = CardDefaults.outlinedCardBorder(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(boxHeight)
                        .clickable { isZoomed = !isZoomed }
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        SubcomposeAsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(imageUrl)
                                .size(if (spec.isLowRamDevice) 600 else 900)
                                .crossfade(!spec.isLowRamDevice)
                                .build(),
                            contentDescription = item.nama,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            contentScale = if (isZoomed) ContentScale.Crop else ContentScale.Fit,
                            loading = {
                                Box(contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = HubAccent, strokeWidth = 3.dp)
                                }
                            },
                            error = {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.ImageNotSupported, contentDescription = null, tint = HubInkMuted, modifier = Modifier.size(48.dp))
                                    Spacer(Modifier.height(6.dp))
                                    Text("Gambar Belum Tersedia di Server", fontSize = 11.5.sp, color = HubInkMuted, fontWeight = FontWeight.Medium)
                                    Text("URL: $imageUrl", fontSize = 9.sp, color = HubInkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                    color = HubInkPrimary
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
                        color = HubInkMuted
                    )
                    Text(
                        text = FormatUtil.formatRupiah(item.harga),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = HubStatusSuccess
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
                            color = HubInkMuted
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
                                tint = HubAccent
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
                            color = HubInkMuted
                        )
                        Text(
                            text = item.effectiveCategory,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = HubInkPrimary
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Actions row
                if (imageUrl.isNotBlank()) {
                    HubResponsivePair(
                        horizontalSpacing = 8.dp,
                        verticalSpacing = 8.dp,
                        first = { mod ->
                            OutlinedButton(
                                onClick = { copyToClipboard("SKU", item.sku) },
                                modifier = mod.minActionHeight(42.dp),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Salin SKU", fontSize = 11.5.sp)
                            }
                        },
                        second = { mod ->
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
                                modifier = mod.minActionHeight(42.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1546B5)),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                                Spacer(Modifier.width(4.dp))
                                Text("Buka Gambar", fontSize = 11.5.sp, color = Color.White)
                            }
                        }
                    )
                } else {
                    OutlinedButton(
                        onClick = { copyToClipboard("SKU", item.sku) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minActionHeight(42.dp),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Salin SKU", fontSize = 11.5.sp)
                    }
                }
            }
        }
    }
}

/**
 * Isolated search input component:
 * Maintains its own local text state so typing never triggers recomposition of the
 * main catalog screen, categories, or the heavy product grid/list.
 * Automatically debounces parent updates for silky smooth, zero-latency typing.
 */
@Composable
fun KatalogSearchInput(
    initialQuery: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    var text by remember { mutableStateOf(initialQuery) }

    // Sync when cleared or updated externally
    LaunchedEffect(initialQuery) {
        if (initialQuery != text) {
            text = initialQuery
        }
    }

    // Debounce text changes so parent filtering only runs when typing pauses
    LaunchedEffect(text) {
        if (text == initialQuery) return@LaunchedEffect
        if (text.isBlank()) {
            onQueryChange("")
        } else {
            kotlinx.coroutines.delay(200)
            onQueryChange(text)
        }
    }

    OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        placeholder = { Text("Ketik SKU / Barcode / Nama / Kategori...", fontSize = 12.sp) },
        leadingIcon = {
            Icon(
                Icons.Default.Search,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = HubAccent
            )
        },
        trailingIcon = {
            if (text.isNotBlank()) {
                IconButton(
                    onClick = {
                        text = ""
                        onQueryChange("")
                    },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = {
                onQueryChange(text)
                focusManager.clearFocus()
            }
        ),
        modifier = modifier
            .pdaScannerEnter {
                onQueryChange(text)
                focusManager.clearFocus()
            }
            .testTag("katalog_search_input"),
        singleLine = true,
        shape = RoundedCornerShape(10.dp)
    )
}

