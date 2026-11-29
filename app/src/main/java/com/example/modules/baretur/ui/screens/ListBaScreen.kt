package com.example.modules.baretur.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.baretur.data.model.BaListItem
import com.example.modules.baretur.ui.BaFilter
import com.example.modules.baretur.ui.BaViewModel
import com.example.modules.baretur.ui.components.DetailBaDialog
import com.example.modules.baretur.ui.components.UpdateStatusDialog
import com.example.modules.baretur.util.FormatUtil
import com.example.modules.baretur.util.PdfExporter
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubStatusSuccess
import com.example.ui.theme.HubStatusSuccessBg
import com.example.ui.theme.HubStatusWarning
import com.example.ui.theme.HubStatusWarningBg
import com.example.ui.theme.HubSurfaceColor
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.StoreNameBanner
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaScannerEnter

@Composable
fun ListBaScreen(
    viewModel: BaViewModel
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val spec = LocalHubViewportSpec.current
    val baList by viewModel.baList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val activeFilter by viewModel.activeFilter.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val detailItems by viewModel.detailItems.collectAsState()
    val isDetailLoading by viewModel.isDetailLoading.collectAsState()

    var selectedDetailItem by remember { mutableStateOf<BaListItem?>(null) }
    var selectedEditItem by remember { mutableStateOf<BaListItem?>(null) }

    fun isDone(status: String): Boolean {
        return status == "Selesai dan Diverifikasi" || status == "Telah Diterima DC"
    }

    val filteredList = baList.filter { item ->
        val matchesFilter = when (activeFilter) {
            BaFilter.ALL -> true
            BaFilter.OPEN -> !isDone(item.status)
            BaFilter.DONE -> isDone(item.status)
        }
        val matchesSearch = if (searchQuery.isBlank()) true else {
            item.nomor.contains(searchQuery, ignoreCase = true) || item.toko.contains(searchQuery, ignoreCase = true)
        }
        matchesFilter && matchesSearch
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(spec.screenPadding)
    ) {
        // Top Filter Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = activeFilter == BaFilter.ALL,
                onClick = { viewModel.setFilter(BaFilter.ALL) },
                label = { Text("Semua (${baList.size})", fontSize = 11.5.sp) }
            )
            FilterChip(
                selected = activeFilter == BaFilter.OPEN,
                onClick = { viewModel.setFilter(BaFilter.OPEN) },
                label = { Text("Belum Selesai", fontSize = 11.5.sp) }
            )
            FilterChip(
                selected = activeFilter == BaFilter.DONE,
                onClick = { viewModel.setFilter(BaFilter.DONE) },
                label = { Text("Selesai", fontSize = 11.5.sp) }
            )
        }

        Spacer(Modifier.height(spec.itemSpacing))

        // Full-width Search Bar (Refresh lives in TopAppBar)
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            placeholder = { Text("Cari nomor BA / nama toko...", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(
                        onClick = { viewModel.setSearchQuery("") },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .pdaScannerEnter { focusManager.clearFocus() },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            shape = RoundedCornerShape(10.dp)
        )

        Spacer(Modifier.height(10.dp))

        Text(
            "Menampilkan ${filteredList.size} dari ${baList.size} Berita Acara",
            fontSize = 11.sp,
            color = HubInkMuted
        )

        Spacer(Modifier.height(6.dp))

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(30.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Belum ada data Berita Acara", color = HubInkMuted, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("Tarik data dari spreadsheet dengan tombol refresh", color = HubInkMuted, fontSize = 11.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredList) { item ->
                    BaItemCard(
                        item = item,
                        onDetail = {
                            selectedDetailItem = item
                            viewModel.fetchDetail(item.nomor)
                        },
                        onUpdate = { selectedEditItem = item },
                        onPrint = {
                            viewModel.reprintBa(item, context) { file ->
                                if (file != null) {
                                    PdfExporter.sharePdf(context, file)
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    selectedDetailItem?.let { item ->
        DetailBaDialog(
            nomor = item.nomor,
            toko = item.toko,
            isLoading = isDetailLoading,
            items = detailItems,
            onPrint = {
                viewModel.reprintCurrentDetail(item.nomor, item.toko, context) { file ->
                    if (file != null) {
                        PdfExporter.sharePdf(context, file)
                    }
                }
            },
            onDismiss = { selectedDetailItem = null }
        )
    }

    selectedEditItem?.let { item ->
        UpdateStatusDialog(
            nomor = item.nomor,
            toko = item.toko,
            currentRealisasi = item.realisasi,
            currentBukti = item.bukti,
            currentStatus = item.status,
            onSave = { realisasi, bukti, status ->
                viewModel.updateStatusInSpreadsheet(item.nomor, realisasi, bukti, status)
                selectedEditItem = null
            },
            onDismiss = { selectedEditItem = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BaItemCard(
    item: BaListItem,
    onDetail: () -> Unit,
    onUpdate: () -> Unit,
    onPrint: () -> Unit
) {
    val spec = LocalHubViewportSpec.current
    val isDone = item.status == "Selesai dan Diverifikasi" || item.status == "Telah Diterima DC"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
        border = BorderStroke(1.dp, HubCardBorder),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(spec.cardPadding)) {
            StoreNameBanner(
                storeName = item.toko,
                trailingContent = {
                    Surface(
                        color = if (isDone) HubStatusSuccessBg else HubStatusWarningBg,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            item.status.ifBlank { "Belum Diproses" },
                            color = if (isDone) HubStatusSuccess else HubStatusWarning,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            )

            Spacer(Modifier.height(8.dp))

            Text(
                item.nomor.ifBlank { "BA-RETUR/AUTO" },
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                color = HubAccent
            )
            Text("Pemeriksaan: ${FormatUtil.formatIndonesianDate(item.tanggal)}", fontSize = 11.sp, color = HubInkMuted)

            Spacer(Modifier.height(8.dp))

            Text("Total: ${item.totalQty} pcs", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = HubAccent)

            Spacer(Modifier.height(6.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onDetail,
                    modifier = Modifier.minActionHeight(42.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Detail", fontSize = 11.5.sp)
                }
                OutlinedButton(
                    onClick = onUpdate,
                    modifier = Modifier.minActionHeight(42.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Update", fontSize = 11.5.sp)
                }
                OutlinedButton(
                    onClick = onPrint,
                    modifier = Modifier.minActionHeight(42.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Cetak", fontSize = 11.5.sp)
                }
            }
        }
    }
}
