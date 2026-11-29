package com.example.modules.pi.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.font.FontFamily
import com.example.modules.pi.data.local.PiEntity
import com.example.modules.pi.data.model.HistoryItem
import com.example.modules.pi.ui.PiUiState
import com.example.modules.pi.ui.PiViewModel
import com.example.modules.pi.util.CurrencyFormatter
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubBlueSoft
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubRoyalBlue
import com.example.ui.theme.HubStatusSuccess
import com.example.ui.theme.HubStatusSuccessBg
import com.example.ui.theme.HubStatusWarning
import com.example.ui.theme.HubStatusWarningBg
import com.example.ui.theme.HubSurfaceColor
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.StoreNameBanner
import com.example.ui.theme.minActionHeight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    uiState: PiUiState,
    viewModel: PiViewModel,
    onNavigateToForm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val spec = LocalHubViewportSpec.current
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        viewModel.loadHistory()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("history_screen")
    ) {
        SecondaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = HubSurfaceColor
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Cloud, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Google Sheets (${uiState.remoteHistory.size})", fontWeight = FontWeight.SemiBold)
                    }
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Storage, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Draft Lokal (${uiState.localDocuments.size})", fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        }

        // Action bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spec.screenPadding, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (selectedTab == 0) "Tab REKAP_PRA_PI Google Sheets" else "Database Penyimpanan Offline",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = HubInkMuted,
                modifier = Modifier.weight(1f)
            )
            if (selectedTab == 0) {
                OutlinedButton(
                    onClick = { viewModel.loadHistory() },
                    modifier = Modifier
                        .minActionHeight()
                        .testTag("btn_refresh_history")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Muat Ulang", fontSize = 11.sp)
                }
            }
        }

        if (uiState.isLoadingHistory && selectedTab == 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Memuat riwayat dari Google Sheets...", fontSize = 12.sp)
                }
            }
        } else if (selectedTab == 0) {
            if (uiState.remoteHistory.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Belum ada berita acara di Google Sheets.", fontSize = 13.sp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = spec.screenPadding)
                ) {
                    items(uiState.remoteHistory) { item ->
                        RemoteHistoryCard(
                            item = item,
                            onEdit = {
                                viewModel.loadDetailForEdit(item.idPi)
                                onNavigateToForm()
                            },
                            onPrint = {
                                viewModel.printDocumentFromHistory(context, item.idPi, preferLocal = false)
                            },
                            onDelete = {
                                viewModel.deleteDocument(item.idPi)
                            },
                            onOpenSheet = { url ->
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(72.dp))
                    }
                }
            }
        } else {
            val unsyncedCount = uiState.localDocuments.count { !it.isSynced }
            if (unsyncedCount > 0) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spec.screenPadding, vertical = 8.dp),
                    color = HubStatusWarningBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$unsyncedCount draft belum disinkronkan",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = HubStatusWarning
                            )
                            Text(
                                text = "Akan otomatis terkirim saat terhubung internet",
                                fontSize = 10.5.sp,
                                color = HubInkMuted
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { viewModel.syncPendingDocuments(silent = false) },
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.minActionHeight()
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Sinkronkan", fontSize = 11.sp)
                        }
                    }
                }
            }

            if (uiState.localDocuments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Belum ada draft tersimpan lokal.", fontSize = 13.sp, color = MaterialTheme.colorScheme.outline)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = spec.screenPadding)
                ) {
                    items(uiState.localDocuments) { doc ->
                        LocalDocCard(
                            doc = doc,
                            onEdit = {
                                viewModel.loadDetailForEdit(doc.idPi)
                                onNavigateToForm()
                            },
                            onPrint = {
                                viewModel.printDocumentFromHistory(context, doc.idPi, preferLocal = true)
                            },
                            onDelete = {
                                viewModel.deleteDocument(doc.idPi)
                            }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(90.dp))
                    }
                }
            }
        }
    }
}

object HistoryAuthUtils {
    fun isAuthorizedDeleteCode(code: String): Boolean {
        val clean = code.trim()
        return clean == "3257" ||
                clean == "4692" ||
                clean == "3257 dan 4692" ||
                clean == "3257dan4692" ||
                clean == "3257 4692" ||
                clean == "3257, 4692" ||
                clean == "3257,4692"
    }
}

@Composable
fun DeleteWithPinDialog(
    itemTitle: String,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isPinVisible by remember { mutableStateOf(false) }

    fun checkAndExecute() {
        if (HistoryAuthUtils.isAuthorizedDeleteCode(pinInput)) {
            onConfirmDelete()
        } else {
            errorMessage = "Kode otorisasi salah! Masukkan kode 3257 atau 4692."
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Hapus Riwayat BA", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Data riwayat hanya dapat dihapus dengan memasukkan kode otorisasi.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = itemTitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it
                        errorMessage = null
                    },
                    label = { Text("Kode Otorisasi (PIN)") },
                    placeholder = { Text("Masukkan kode otorisasi") },
                    singleLine = true,
                    isError = errorMessage != null,
                    supportingText = {
                        if (errorMessage != null) {
                            Text(
                                text = errorMessage!!,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Text(
                                text = "Masukkan kode keamanan otorisasi",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    visualTransformation = if (isPinVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { checkAndExecute() }
                    ),
                    trailingIcon = {
                        IconButton(onClick = { isPinVisible = !isPinVisible }) {
                            Icon(
                                imageVector = if (isPinVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (isPinVisible) "Sembunyikan kode" else "Lihat kode"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { checkAndExecute() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.minActionHeight()
            ) {
                Text("Hapus Data", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.minActionHeight()
            ) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun RemoteHistoryCard(
    item: HistoryItem,
    onEdit: () -> Unit,
    onPrint: () -> Unit,
    onDelete: () -> Unit,
    onOpenSheet: (String) -> Unit
) {
    val spec = LocalHubViewportSpec.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        DeleteWithPinDialog(
            itemTitle = "${item.namaToko ?: "Toko"} - ${item.tanggalPi ?: ""} (ID: ${item.idPi})",
            onDismiss = { showDeleteConfirm = false },
            onConfirmDelete = {
                showDeleteConfirm = false
                onDelete()
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
        border = BorderStroke(1.dp, HubCardBorder),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(spec.cardPadding)) {
            StoreNameBanner(
                storeName = item.namaToko,
                trailingContent = {
                    Surface(
                        color = HubBlueSoft,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = item.groupPi ?: "IHSAN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = HubAccent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tgl PI: ${item.tanggalPi ?: "-"}   •   Waktu: ${item.waktuSimpan ?: "-"}",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = HubInkMuted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "ID: ${item.idPi}",
                fontSize = 10.5.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                color = HubAccent
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (spec.isNarrowWidth) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onEdit,
                            modifier = Modifier
                                .weight(1f)
                                .minActionHeight(),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onPrint,
                            modifier = Modifier
                                .weight(1f)
                                .minActionHeight(),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Cetak PDF", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!item.reportUrl.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = { onOpenSheet(item.reportUrl) },
                                modifier = Modifier
                                    .weight(1f)
                                    .minActionHeight(),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Buka Sheet", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus Riwayat",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onEdit,
                        modifier = Modifier
                            .weight(1f)
                            .minActionHeight(),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onPrint,
                        modifier = Modifier
                            .weight(1.15f)
                            .minActionHeight(),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cetak PDF", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                    if (!item.reportUrl.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = { onOpenSheet(item.reportUrl) },
                            modifier = Modifier
                                .weight(0.95f)
                                .minActionHeight(),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Sheet", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus Riwayat",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LocalDocCard(
    doc: PiEntity,
    onEdit: () -> Unit,
    onPrint: () -> Unit,
    onDelete: () -> Unit
) {
    val spec = LocalHubViewportSpec.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        DeleteWithPinDialog(
            itemTitle = "${doc.namaToko} - ${doc.tglPiDisplay} (ID: ${doc.idPi})",
            onDismiss = { showDeleteConfirm = false },
            onConfirmDelete = {
                showDeleteConfirm = false
                onDelete()
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
        border = BorderStroke(1.dp, HubCardBorder),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(spec.cardPadding)) {
            StoreNameBanner(
                storeName = doc.namaToko,
                trailingContent = {
                    Surface(
                        color = if (doc.isSynced) HubStatusSuccessBg else HubStatusWarningBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (doc.isSynced) "Tersinkron" else "Draft Lokal",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (doc.isSynced) HubStatusSuccess else HubStatusWarning,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tgl PI: ${doc.tglPiDisplay}   •   Selisih: Rp ${CurrencyFormatter.formatRupiah(doc.selisih)}",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = HubInkMuted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "ID: ${doc.idPi}",
                fontSize = 10.5.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                color = HubAccent
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .minActionHeight(),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Buka / Edit", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onPrint,
                    modifier = Modifier
                        .weight(1f)
                        .minActionHeight(),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Cetak PDF", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
                IconButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus Draft",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
