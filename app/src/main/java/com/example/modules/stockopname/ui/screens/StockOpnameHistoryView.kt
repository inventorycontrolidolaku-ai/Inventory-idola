package com.example.modules.stockopname.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.stockopname.data.model.StockOpname
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubBlueContainer
import com.example.ui.theme.HubBlueSoft
import com.example.ui.theme.HubCanvasBg
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubRoyalBlue
import com.example.ui.theme.HubStatusSuccess
import com.example.ui.theme.HubStatusWarning
import com.example.ui.theme.HubSurfaceColor
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaScannerEnter

private enum class StockOpnameSyncFilter(val label: String) {
    ALL("Semua"),
    SYNCED("Tersinkron"),
    DRAFT("Draft Lokal")
}

@Composable
fun StockOpnameHistoryView(
    riwayatList: List<StockOpname>,
    searchQuery: String,
    isLoading: Boolean,
    isOnline: Boolean = true,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onSyncPending: () -> Unit = {},
    onEditRecord: (StockOpname) -> Unit,
    onDeleteRecord: (String) -> Unit,
    onPrintRecord: (StockOpname) -> Unit,
    onShareRecord: (StockOpname) -> Unit,
    onNewRecord: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current
    var selectedFilter by remember { mutableStateOf(StockOpnameSyncFilter.ALL) }

    val syncedCount = remember(riwayatList) { riwayatList.count { it.isSynced } }
    val unsyncedCount = remember(riwayatList) { riwayatList.count { !it.isSynced } }

    val filtered = remember(riwayatList, searchQuery, selectedFilter) {
        val byStatus = when (selectedFilter) {
            StockOpnameSyncFilter.ALL -> riwayatList
            StockOpnameSyncFilter.SYNCED -> riwayatList.filter { it.isSynced }
            StockOpnameSyncFilter.DRAFT -> riwayatList.filter { !it.isSynced }
        }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) byStatus
        else byStatus.filter {
            it.toko.lowercase().contains(q) ||
                it.tanggal.lowercase().contains(q) ||
                it.id.lowercase().contains(q) ||
                it.spvArea.lowercase().contains(q)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HubCanvasBg)
            .padding(horizontal = spec.screenPadding, vertical = if (spec.isCompactPda) 8.dp else 12.dp)
            .testTag("stock_opname_history_view")
    ) {
        // Auto-Sync Pending Banner (Stitch Screen 2 style)
        if (unsyncedCount > 0) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = HubBlueSoft,
                border = BorderStroke(1.dp, HubBlueContainer),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sinkronisasi Lokal Aktif",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = HubInkPrimary
                        )
                        Text(
                            text = if (isOnline) "$unsyncedCount draft menunggu unggahan Google Sheets"
                            else "$unsyncedCount draft tersimpan lokal (otomatis kirim saat online)",
                            fontSize = 11.sp,
                            color = HubInkMuted
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onSyncPending,
                        colors = ButtonDefaults.buttonColors(containerColor = HubRoyalBlue),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.minActionHeight()
                    ) {
                        Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Sinkron", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Compact header count row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Daftar Berita Acara Setelah PI",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = HubInkPrimary
                )
                Text(
                    text = "Audit & verifikasi selisih fisik toko",
                    fontSize = 11.sp,
                    color = HubInkMuted
                )
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = HubBlueSoft,
                border = BorderStroke(1.dp, HubBlueContainer)
            ) {
                Text(
                    text = "${filtered.size} Dokumen",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = HubAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Full-width Rounded Search Bar (Refresh action lives in TopAppBar)
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Cari toko, tanggal, atau ID...", fontSize = 13.sp, color = HubInkMuted) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = HubInkMuted,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Hapus Pencarian",
                            tint = HubInkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = HubSurfaceColor,
                unfocusedContainerColor = HubSurfaceColor,
                focusedTextColor = HubInkPrimary,
                unfocusedTextColor = HubInkPrimary,
                focusedBorderColor = HubAccent,
                unfocusedBorderColor = HubCardBorder
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            modifier = Modifier
                .fillMaxWidth()
                .pdaScannerEnter { focusManager.clearFocus() }
                .testTag("search_history_input"),
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Full-Width Primary CTA: Buat BA Baru
        Button(
            onClick = onNewRecord,
            colors = ButtonDefaults.buttonColors(containerColor = HubRoyalBlue),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("btn_buat_ba_baru_history")
        ) {
            Icon(Icons.Default.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Buat BA Baru (Setelah PI)", fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Horizontal Filter Pills (Semua / Tersinkron / Draft Lokal)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                HistoryFilterPill(
                    label = "Semua (${riwayatList.size})",
                    dotColor = null,
                    selected = selectedFilter == StockOpnameSyncFilter.ALL,
                    onClick = { selectedFilter = StockOpnameSyncFilter.ALL }
                )
            }
            item {
                HistoryFilterPill(
                    label = "Tersinkron ($syncedCount)",
                    dotColor = HubStatusSuccess,
                    selected = selectedFilter == StockOpnameSyncFilter.SYNCED,
                    onClick = { selectedFilter = StockOpnameSyncFilter.SYNCED }
                )
            }
            item {
                HistoryFilterPill(
                    label = "Draft Lokal ($unsyncedCount)",
                    dotColor = HubStatusWarning,
                    selected = selectedFilter == StockOpnameSyncFilter.DRAFT,
                    onClick = { selectedFilter = StockOpnameSyncFilter.DRAFT }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // List or Empty / Loading
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (isLoading && filtered.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = HubRoyalBlue)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Memuat data riwayat...", style = MaterialTheme.typography.bodyMedium, color = HubInkMuted)
                }
            } else if (filtered.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = HubBlueSoft,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Store,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp),
                                tint = HubAccent
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (searchQuery.isNotBlank()) "Tidak ada riwayat yang cocok" else "Belum ada riwayat tersimpan",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = HubInkPrimary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(
                        items = filtered,
                        key = { index, item -> "${item.id}_${item.timestamp}_$index" }
                    ) { _, item ->
                        HistoryItemCard(
                            item = item,
                            onEdit = { onEditRecord(item) },
                            onDelete = { onDeleteRecord(item.id) },
                            onPrint = { onPrintRecord(item) },
                            onShare = { onShareRecord(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryFilterPill(
    label: String,
    dotColor: Color?,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) HubRoyalBlue else HubSurfaceColor,
        border = if (selected) null else BorderStroke(1.dp, HubCardBorder),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (selected) Color.White else dotColor)
                )
            }
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) Color.White else HubInkPrimary
            )
        }
    }
}
