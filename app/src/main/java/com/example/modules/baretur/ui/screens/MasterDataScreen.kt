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
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Store
import com.example.modules.piglobal.ui.components.FastSearchableListDialog
import com.example.modules.piglobal.util.PiConstants
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.baretur.ui.BaViewModel
import com.example.modules.baretur.ui.components.GreenDarkRetur
import com.example.modules.baretur.ui.components.GreenLightRetur
import com.example.modules.baretur.ui.components.GreenPrimaryRetur
import com.example.modules.baretur.util.FormatUtil

@Composable
fun MasterDataScreen(
    viewModel: BaViewModel
) {
    val masterBarang by viewModel.masterBarang.collectAsState()
    val masterToko by viewModel.masterToko.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Master Data Spreadsheet", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            "${masterBarang.size} SKU Barang   ${masterToko.size} Toko",
                            fontSize = 11.5.sp,
                            color = Color.Gray
                        )
                    }
                    Button(
                        onClick = { viewModel.refreshAllFromServer() },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimaryRetur),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sinkronkan", fontSize = 11.5.sp)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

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
                if (item.kategori.isNotBlank()) set.add(item.kategori.trim())
                if (item.subkategori.isNotBlank()) set.add(item.subkategori.trim())
            }
            PiConstants.KAT_UMUM.forEach { cat ->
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
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(10.dp)
            )

            if (selectedTab != 2) {
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selectedCategory != "Semua") GreenPrimaryRetur else Color(0xFFF1F5F9),
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(onClick = { showCategoryDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filter Kategori",
                            tint = if (selectedCategory != "Semua") Color.White else GreenDarkRetur,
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
                color = GreenLightRetur,
                border = androidx.compose.foundation.BorderStroke(1.dp, GreenPrimaryRetur.copy(alpha = 0.4f)),
                modifier = Modifier.padding(vertical = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = null,
                        tint = GreenDarkRetur,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Kategori: $selectedCategory",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GreenDarkRetur
                    )
                    Spacer(Modifier.width(4.dp))
                    IconButton(
                        onClick = { selectedCategory = "Semua" },
                        modifier = Modifier.size(18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Hapus Filter",
                            tint = GreenDarkRetur,
                            modifier = Modifier.size(14.dp)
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
                        item.kategori.lowercase().contains(q) ||
                        item.subkategori.lowercase().contains(q) ||
                        item.effectiveCategory.lowercase().contains(q)

                val matchesCat = selectedCategory == "Semua" ||
                        item.kategori.equals(selectedCategory, ignoreCase = true) ||
                        item.kategori.contains(selectedCategory, ignoreCase = true) ||
                        selectedCategory.contains(item.kategori.takeIf { it.isNotBlank() } ?: "___", ignoreCase = true) ||
                        item.subkategori.contains(selectedCategory, ignoreCase = true) ||
                        item.effectiveCategory.contains(selectedCategory, ignoreCase = true)

                matchesQuery && matchesCat
            }
        }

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
                    itemsIndexed(filteredBarang, key = { index, item -> "${item.sku}_$index" }) { _, item ->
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
                                    color = Color(0xFFF1F5F9),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    coil.compose.SubcomposeAsyncImage(
                                        model = item.effectiveImageUrl,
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
                                                Icon(Icons.Default.Image, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.sku, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.primary)
                                    Text(item.nama, fontSize = 11.5.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                }
                                Text(
                                    FormatUtil.formatRupiah(item.harga),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = GreenDarkRetur
                                )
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
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(filteredBarang, key = { index, item -> "${item.sku}_$index" }) { _, item ->
                        ProductImageGridCard(
                            item = item,
                            onClick = { previewItem = item }
                        )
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
                                    color = GreenLightRetur,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        item.kode,
                                        color = GreenDarkRetur,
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
