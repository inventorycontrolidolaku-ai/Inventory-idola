package com.example.modules.baretur.ui.screens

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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Store
import com.example.modules.piglobal.ui.components.FastSearchableListDialog
import com.example.modules.piglobal.util.PiConstants
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.request.ImageRequest
import com.example.modules.baretur.ui.BaViewModel
import com.example.modules.baretur.ui.components.GreenPrimaryRetur
import com.example.modules.baretur.util.FormatUtil
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubBlueSoft
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubSubtleBg
import com.example.ui.theme.HubSurfaceColor
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.pdaScannerEnter

@Composable
fun MasterDataScreen(
    viewModel: BaViewModel
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val spec = LocalHubViewportSpec.current
    val masterBarang by viewModel.masterBarang.collectAsState()
    val masterToko by viewModel.masterToko.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(spec.screenPadding)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Column(modifier = Modifier.padding(spec.cardPadding)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Master Data Spreadsheet", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        "${masterBarang.size} SKU Barang  •  ${masterToko.size} Toko",
                        fontSize = 11.5.sp,
                        color = HubInkMuted
                    )
                }
            }
        }

        Spacer(Modifier.height(spec.itemSpacing))

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Master SKU (${masterBarang.size})", fontSize = 11.5.sp) },
                icon = { Icon(Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Katalog Foto", fontSize = 11.5.sp) },
                icon = { Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Toko (${masterToko.size})", fontSize = 11.5.sp) },
                icon = { Icon(Icons.Default.Store, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
        }

        Spacer(Modifier.height(10.dp))

        var previewItem by remember { mutableStateOf<com.example.modules.baretur.data.model.MasterItem?>(null) }
        var selectedCategory by remember { mutableStateOf("Semua") }
        var showCategoryDialog by remember { mutableStateOf(false) }

        val categories = remember(masterBarang) {
            val set = linkedSetOf("Semua")
            masterBarang.forEach { item ->
                val k = item.kategori.trim()
                if (k.isNotBlank()) set.add(k)
            }
            PiConstants.KAT_UMUM.filter { it != "ALL" }.forEach { cat ->
                set.add(cat)
            }
            set.toList()
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        if (selectedTab != 2) "Cari SKU / Barcode / Nama / Kategori..." else "Cari Nama / Kode Toko...",
                        fontSize = 12.sp
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .pdaScannerEnter { focusManager.clearFocus() },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                shape = RoundedCornerShape(10.dp)
            )

            if (selectedTab != 2) {
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selectedCategory != "Semua") GreenPrimaryRetur else HubSubtleBg,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(onClick = { showCategoryDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filter Kategori",
                            tint = if (selectedCategory != "Semua") Color.White else HubAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        if (selectedTab != 2 && selectedCategory != "Semua") {
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = HubBlueSoft,
                border = androidx.compose.foundation.BorderStroke(1.dp, HubAccent.copy(alpha = 0.4f)),
                modifier = Modifier.padding(vertical = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = null,
                        tint = HubAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Kategori: $selectedCategory",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = HubAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    IconButton(
                        onClick = { selectedCategory = "Semua" },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Hapus Filter",
                            tint = HubAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        val filteredBarang = remember(masterBarang, searchQuery, selectedCategory) {
            val q = searchQuery.trim().lowercase()
            masterBarang.filter { item ->
                val matchesQuery = q.isBlank() ||
                        item.sku.lowercase().contains(q) ||
                        item.barcode.lowercase().contains(q) ||
                        item.nama.lowercase().contains(q) ||
                        item.effectiveCategory.lowercase().contains(q)

                val matchesCat = item.matchesCategory(selectedCategory)

                matchesQuery && matchesCat
            }
        }

        val pagingDataFlow = remember(filteredBarang) {
            viewModel.getPagingDataFlow(filteredBarang)
        }
        val lazyPagingItems = pagingDataFlow.collectAsLazyPagingItems()

        if (selectedTab == 0) {
            if (filteredBarang.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Tidak ada data barang", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(
                        count = lazyPagingItems.itemCount,
                        key = lazyPagingItems.itemKey { "${it.sku}_${it.barcode}" }
                    ) { index ->
                        val item = lazyPagingItems[index]
                        if (item != null) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { previewItem = item },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = CardDefaults.outlinedCardBorder()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Thumbnail foto
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = HubSubtleBg,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        coil.compose.SubcomposeAsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(item.effectiveImageUrl)
                                                .size(if (spec.isLowRamDevice) 96 else 144)
                                                .crossfade(!spec.isLowRamDevice)
                                                .build(),
                                            contentDescription = item.nama,
                                            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize(),
                                            loading = {
                                                Box(contentAlignment = Alignment.Center) {
                                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                                }
                                            },
                                            error = {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Default.Image, contentDescription = null, tint = HubInkMuted, modifier = Modifier.size(20.dp))
                                                }
                                            }
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.sku, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = HubAccent)
                                        Text(item.nama, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        if (item.effectiveCategory.isNotBlank()) {
                                            Text(item.effectiveCategory, fontSize = 10.sp, color = HubInkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    Text(
                                        FormatUtil.formatRupiah(item.harga),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = HubAccent
                                    )
                                }
                            }
                        }
                    }

                    if (lazyPagingItems.loadState.append is LoadState.Loading) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            }
                        }
                    }
                }
            }
        } else if (selectedTab == 1) {
            // Katalog Foto Grid
            if (filteredBarang.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Tidak ada gambar produk", color = Color.Gray)
                }
            } else {
                val gridColumns = if (spec.isNarrowWidth) 1 else 2
                LazyVerticalGrid(
                    columns = GridCells.Fixed(gridColumns),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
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

                    if (lazyPagingItems.loadState.append is LoadState.Loading) {
                        item(span = { GridItemSpan(gridColumns) }) {
                            Box(modifier = Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            }
                        }
                    }
                }
            }
        } else {
            val filteredToko = masterToko.filter {
                searchQuery.isBlank() ||
                it.nama.contains(searchQuery, ignoreCase = true) ||
                it.kode.contains(searchQuery, ignoreCase = true)
            }

            if (filteredToko.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Tidak ada data toko", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(filteredToko, key = { index, item -> "${item.kode}_$index" }) { _, item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.nama, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                Surface(
                                    color = HubBlueSoft,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        item.kode,
                                        color = HubAccent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        previewItem?.let { item ->
            ProductImageDetailModal(
                item = item,
                onDismiss = { previewItem = null }
            )
        }

        if (showCategoryDialog) {
            FastSearchableListDialog(
                title = "Pilih Filter Kategori",
                items = categories,
                onSelect = {
                    selectedCategory = it
                    showCategoryDialog = false
                },
                onDismiss = { showCategoryDialog = false }
            )
        }
    }
}
