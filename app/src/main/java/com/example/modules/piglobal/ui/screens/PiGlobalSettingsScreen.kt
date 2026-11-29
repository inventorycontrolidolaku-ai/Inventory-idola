package com.example.modules.piglobal.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.piglobal.ui.PiGlobalViewModel
import com.example.modules.piglobal.ui.components.SectionHeader
import com.example.modules.piglobal.ui.theme.*
import com.example.modules.piglobal.util.PiConstants
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.hubAdaptiveDialogWidth
import com.example.ui.theme.minActionHeight

@Composable
fun PiGlobalSettingsDialog(
    viewModel: PiGlobalViewModel,
    onDismiss: () -> Unit
) {
    val spec = LocalHubViewportSpec.current
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.hubAdaptiveDialogWidth(),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Settings, contentDescription = null, tint = BrandBlueAccent)
                Spacer(Modifier.width(8.dp))
                Text("Pengaturan PI Global", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (spec.isCompactPda) 340.dp else 480.dp)
            ) {
                PiGlobalSettingsContent(viewModel = viewModel)
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minActionHeight(42.dp)
            ) {
                Text("Tutup")
            }
        }
    )
}

@Composable
fun PiGlobalSettingsContent(viewModel: PiGlobalViewModel) {
    val spec = LocalHubViewportSpec.current
    val monUrl by viewModel.monitoringUrl.collectAsState()
    val idenUrl by viewModel.identifikasiUrl.collectAsState()
    val connectionStatus by viewModel.connectionStatus.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val stores by viewModel.stores.collectAsState()
    val skus by viewModel.skus.collectAsState()

    var monInput by remember(monUrl) { mutableStateOf(monUrl) }
    var idenInput by remember(idenUrl) { mutableStateOf(idenUrl) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(spec.screenPadding),
        verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)
    ) {
        // Connection settings card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCardBg),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(spec.cardPadding)) {
                    SectionHeader(title = "Sinkronisasi Cloud PI Global", subtitle = "Monitoring & Identifikasi PI")

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Status: $connectionStatus",
                        fontWeight = FontWeight.Bold,
                        color = if (connectionStatus.contains("Terhubung")) StatusGreen else StatusRed,
                        fontSize = 12.5.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Koneksi ke spreadsheet Monitoring Hasil PI & Identifikasi Hasil PI sudah terkonfigurasi otomatis.",
                        fontSize = 11.5.sp,
                        color = Slate500
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { viewModel.testConnection(monUrl) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minActionHeight(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.CloudDone, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Uji Koneksi Server", fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { viewModel.refreshMonitoringFromRemote() },
                        enabled = !isSyncing,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandNavy),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minActionHeight()
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Muat Ulang Data dari Spreadsheet", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Master Toko Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCardBg),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(spec.cardPadding)) {
                    SectionHeader(title = "Master Toko Spreadsheet (${stores.size})")
                    Button(
                        onClick = { viewModel.fetchStoresFromSpreadsheet() },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandNavy),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minActionHeight()
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tarik Toko", fontSize = 11.5.sp)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Master toko disinkronkan murni dari Google Sheets (tanpa toko dummy).",
                        fontSize = 11.sp,
                        color = Slate500
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (stores.isEmpty()) {
                        Text(
                            text = "Belum ada data toko. Ketuk 'Tarik Toko' untuk mengunduh dari Spreadsheet.",
                            fontSize = 12.sp,
                            color = Slate400,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            stores.forEach { store ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Slate100,
                                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("${store.id} - ${store.nama}", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        Text("${store.region} · SPV: ${store.spv}", fontSize = 11.sp, color = Slate500)
                                    }
                                    if (PiConstants.isBdStore(store.id, store.nama)) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = Color(0xFF7C3AED).copy(alpha = 0.15f)
                                        ) {
                                            Text(
                                                "BD STORE",
                                                color = Color(0xFF7C3AED),
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Master SKU Barang Card
    item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCardBg),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(spec.cardPadding)) {
                    SectionHeader(title = "Master SKU Barang (${skus.size})")
                    Button(
                        onClick = { viewModel.fetchMasterSkusFromSpreadsheet() },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandNavy),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minActionHeight()
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tarik Master SKU", fontSize = 11.5.sp)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Sinkronkan katalog master barang dari sheet MasterBarang untuk pencarian SKU & nama barang offline yang cepat tanpa delay.",
                        fontSize = 11.sp,
                        color = Slate500
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (skus.isEmpty()) {
                        Text(
                            text = "Belum ada master SKU tersimpan. Ketuk 'Tarik Master SKU' untuk mengunduh.",
                            fontSize = 12.sp,
                            color = Slate400,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            skus.take(5).forEach { sku ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Slate100,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(sku.sku, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = BrandBlueAccent)
                                            Text(sku.nama, fontSize = 11.sp, color = Slate700)
                                        }
                                        if (sku.harga > 0) {
                                            Text(
                                                PiConstants.formatRupiah(sku.harga),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp,
                                                color = StatusGreen
                                            )
                                        }
                                    }
                                }
                            }
                            if (skus.size > 5) {
                                Text(
                                    text = "… dan ${skus.size - 5} SKU lainnya tersimpan di database lokal",
                                    fontSize = 11.sp,
                                    color = Slate400,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // About Application Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCardBg),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = BrandBlueAccent)
                        Text("Tentang Aplikasi", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "PI Global — Aplikasi Android Native untuk Ceklis Monitoring dan Identifikasi Temuan PI Global Tim. Mendukung kalkulasi selisih otomatis, klasifikasi kriteria, offline local database (Room SQLite), serta integrasi dua arah dengan Google Apps Script Web App.",
                        fontSize = 12.sp,
                        color = Slate700,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}
