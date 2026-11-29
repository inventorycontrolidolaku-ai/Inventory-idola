package com.example.modules.stockopname.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.stockopname.data.model.StockOpname
import com.example.modules.stockopname.util.FormatUtils
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubBlueSoft
import com.example.ui.theme.HubCanvasBg
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubRoyalBlue
import com.example.ui.theme.HubStatusError
import com.example.ui.theme.HubStatusErrorBg
import com.example.ui.theme.HubStatusSuccess
import com.example.ui.theme.HubStatusSuccessBg
import com.example.ui.theme.HubStatusWarning
import com.example.ui.theme.HubStatusWarningBg
import com.example.ui.theme.HubSurfaceColor
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.StoreNameBanner
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaScannerEnter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryBottomSheet(
    isOpen: Boolean,
    onDismissRequest: () -> Unit,
    riwayatList: List<StockOpname>,
    searchQuery: String,
    isLoading: Boolean,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onEditRecord: (StockOpname) -> Unit,
    onDeleteRecord: (String) -> Unit,
    onPrintRecord: (StockOpname) -> Unit,
    onShareRecord: (StockOpname) -> Unit,
    onNewRecord: () -> Unit
) {
    if (!isOpen) return
    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxHeight(0.92f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = spec.screenPadding, vertical = 8.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Riwayat Berita Acara",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onDismissRequest,
                    modifier = Modifier.testTag("close_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup Riwayat"
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Toolbar: Search + Refresh
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Cari toko / tanggal / ID...") },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    modifier = Modifier
                        .weight(1f)
                        .pdaScannerEnter { focusManager.clearFocus() }
                        .testTag("search_history_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                FilledTonalButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .minActionHeight()
                        .testTag("refresh_history_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Refresh")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val filtered = remember(riwayatList, searchQuery) {
                val q = searchQuery.trim().lowercase()
                if (q.isEmpty()) riwayatList
                else riwayatList.filter {
                    it.toko.lowercase().contains(q) ||
                    it.tanggal.lowercase().contains(q) ||
                    it.id.lowercase().contains(q) ||
                    it.spvArea.lowercase().contains(q)
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (isLoading && riwayatList.isEmpty()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Memuat data riwayat...", style = MaterialTheme.typography.bodyMedium)
                    }
                } else if (filtered.isEmpty()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Store,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (searchQuery.isNotBlank()) "Tidak ada riwayat yang cocok" else "Belum ada riwayat tersimpan",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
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

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    onNewRecord()
                    onDismissRequest()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("new_record_button"),
                colors = ButtonDefaults.buttonColors(containerColor = HubRoyalBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Buat BA Baru",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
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
fun HistoryItemCard(
    item: StockOpname,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onPrint: () -> Unit,
    onShare: () -> Unit
) {
    val spec = LocalHubViewportSpec.current
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    val context = LocalContext.current
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isPinVisible by remember { mutableStateOf(false) }

    fun checkAndExecuteDelete() {
        val isValid = HistoryAuthUtils.isAuthorizedDeleteCode(pinInput)
        if (isValid) {
            showDeleteConfirm = false
            pinInput = ""
            errorMessage = null
            isPinVisible = false
            Toast.makeText(context, "Menghapus data riwayat...", Toast.LENGTH_SHORT).show()
            onDelete()
        } else {
            errorMessage = "Kode otorisasi salah! Masukkan kode 3257 atau 4692."
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() }
            .testTag("history_item_${item.id}"),
        colors = CardDefaults.cardColors(containerColor = HubSurfaceColor),
        border = BorderStroke(1.dp, HubCardBorder),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spec.cardPadding)
        ) {
            // Top Banner: Penanda Toko Berwarna Unik + Status Sinkronisasi
            StoreNameBanner(
                storeName = item.toko,
                trailingContent = {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (item.isSynced) HubStatusSuccessBg else HubStatusWarningBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (item.isSynced) HubStatusSuccess else HubStatusWarning)
                            )
                            Text(
                                text = if (item.isSynced) "Tersinkron" else "Lokal Draft",
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = if (item.isSynced) HubStatusSuccess else HubStatusWarning
                            )
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Date & Document ID
            Text(
                text = "Tanggal: ${item.tanggal.ifBlank { item.timestamp.ifBlank { "-" } }}",
                fontSize = 11.5.sp,
                color = HubInkMuted
            )
            Text(
                text = "#${item.id}",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = HubAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Badges Row: SPV Status + Selisih Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val spvHadir = item.spvArea.equals("Hadir", ignoreCase = true)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (spvHadir) HubBlueSoft else HubCanvasBg,
                    border = BorderStroke(1.dp, if (spvHadir) HubAccent.copy(alpha = 0.25f) else HubCardBorder)
                ) {
                    Text(
                        text = "SPV: ${item.spvArea}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (spvHadir) HubAccent else HubInkMuted,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                val isMinus = item.selisih < 0
                val selisihText = (if (isMinus) "Selisih: -Rp " else "Selisih: Rp ") + FormatUtils.formatRibuan(Math.abs(item.selisih))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isMinus) HubStatusErrorBg else HubStatusSuccessBg
                ) {
                    Text(
                        text = selisihText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isMinus) HubStatusError else HubStatusSuccess,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (item.keteranganSpv.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Alasan: ${item.keteranganSpv}",
                    fontSize = 11.sp,
                    color = HubStatusError
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4-Action Grid (2x2 on narrow 4" PDA, 4-in-row on >= 361dp)
            @Composable
            fun EditBtn(mod: Modifier) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = HubBlueSoft,
                    modifier = mod
                        .minActionHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onEdit)
                        .testTag("edit_button_${item.id}")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = HubAccent
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Edit",
                            color = HubAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            @Composable
            fun PrintBtn(mod: Modifier) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = HubCanvasBg,
                    border = BorderStroke(1.dp, HubCardBorder),
                    modifier = mod
                        .minActionHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onPrint)
                        .testTag("print_button_${item.id}")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Print,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = HubInkPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Cetak",
                            color = HubInkPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            @Composable
            fun ShareBtn(mod: Modifier) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = HubCanvasBg,
                    border = BorderStroke(1.dp, HubCardBorder),
                    modifier = mod
                        .minActionHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onShare)
                        .testTag("share_button_${item.id}")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Bagikan PDF",
                            modifier = Modifier.size(15.dp),
                            tint = HubInkPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Share",
                            color = HubInkPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            @Composable
            fun DeleteBtn(mod: Modifier) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = HubStatusErrorBg,
                    modifier = mod
                        .minActionHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            pinInput = ""
                            errorMessage = null
                            isPinVisible = false
                            showDeleteConfirm = true
                        }
                        .testTag("delete_button_${item.id}")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus",
                            modifier = Modifier.size(15.dp),
                            tint = HubStatusError
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Hapus",
                            color = HubStatusError,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            if (spec.isNarrowWidth) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        EditBtn(Modifier.weight(1f))
                        PrintBtn(Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ShareBtn(Modifier.weight(1f))
                        DeleteBtn(Modifier.weight(1f))
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EditBtn(Modifier.weight(1.1f))
                    PrintBtn(Modifier.weight(1f))
                    ShareBtn(Modifier.weight(1f))
                    DeleteBtn(Modifier.weight(0.95f))
                }
            }

            if (showDeleteConfirm) {
                AlertDialog(
                    onDismissRequest = {
                        showDeleteConfirm = false
                        pinInput = ""
                        errorMessage = null
                        isPinVisible = false
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier.size(32.dp)
                        )
                    },
                    title = {
                        Text(
                            text = "Otorisasi Hapus Riwayat",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    },
                    text = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Data riwayat hanya dapat dihapus dengan memasukkan kode otorisasi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${item.toko.ifBlank { "Toko" }} - ${item.tanggal}",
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
                                    onDone = { checkAndExecuteDelete() }
                                ),
                                trailingIcon = {
                                    IconButton(onClick = { isPinVisible = !isPinVisible }) {
                                        Icon(
                                            imageVector = if (isPinVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = if (isPinVisible) "Sembunyikan kode" else "Lihat kode"
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("delete_pin_input_${item.id}")
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { checkAndExecuteDelete() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .minActionHeight()
                                .testTag("confirm_delete_button_${item.id}")
                        ) {
                            Text("Hapus Data")
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = {
                                showDeleteConfirm = false
                                pinInput = ""
                                errorMessage = null
                                isPinVisible = false
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .minActionHeight()
                                .testTag("cancel_delete_button_${item.id}")
                        ) {
                            Text("Batal")
                        }
                    }
                )
            }
        }
    }
}
