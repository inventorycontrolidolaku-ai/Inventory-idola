package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.modules.pi.data.model.DefaultData
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubRoyalBlue
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.hubAdaptiveDialogWidth
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaScannerEnter

data class PickerStoreItem(
    val namaToko: String,
    val kodeToko: String? = null,
    val subtitle: String = "",
    val id: String = ""
)

@Composable
fun SharedStorePickerDialog(
    title: String = "Pilih Toko",
    stores: List<PickerStoreItem>,
    currentStore: String,
    isLoading: Boolean = false,
    allowAllOption: Boolean = false,
    allowCustomInput: Boolean = true,
    onRefresh: (() -> Unit)? = null,
    onSelect: (PickerStoreItem) -> Unit,
    onDismiss: () -> Unit,
    dialogTestTag: String = "dialog_shared_store_picker"
) {
    var searchQuery by remember { mutableStateOf("") }

    val normalizedStores = remember(stores) {
        val byKey = linkedMapOf<String, PickerStoreItem>()

        fun score(item: PickerStoreItem): Int {
            var s = item.namaToko.length
            if (!item.kodeToko.isNullOrBlank()) s += 50
            if (item.subtitle.isNotBlank()) s += 10
            return s
        }

        stores.forEach { raw ->
            val info = DefaultData.formatCompleteStoreInfo(raw.namaToko, raw.kodeToko) ?: return@forEach
            val resolvedCode = info.kodeToko?.uppercase()?.trim().orEmpty()
            val branchKey = info.namaToko.uppercase()
                .replace(Regex("^[A-Z]{2,5}\\d{2,4}[A-Z]?\\s*[-–:]?\\s*"), "")
                .replace(Regex("[^A-Z0-9]"), "")
            val key = when {
                resolvedCode.isNotBlank() -> "CODE:$resolvedCode"
                branchKey.isNotBlank() -> "NAME:$branchKey"
                else -> "RAW:${info.namaToko.uppercase()}"
            }
            val cleanId = raw.id
                .takeUnless {
                    it.startsWith("STORE-", ignoreCase = true) ||
                        it.startsWith("TKO-", ignoreCase = true)
                }
                .orEmpty()
            val candidate = raw.copy(
                namaToko = info.namaToko,
                kodeToko = resolvedCode.ifBlank { null },
                id = resolvedCode.ifBlank { cleanId.ifBlank { info.namaToko } }
            )
            val existing = byKey[key]
            if (existing == null || score(candidate) > score(existing)) {
                byKey[key] = candidate.copy(
                    subtitle = candidate.subtitle.ifBlank { existing?.subtitle.orEmpty() }
                )
            }
        }

        val codeEntries = byKey.filterKeys { it.startsWith("CODE:") }.values.toList()
        val deduped = mutableListOf<PickerStoreItem>()
        byKey.forEach { (k, v) ->
            if (k.startsWith("NAME:")) {
                val branchNorm = k.removePrefix("NAME:")
                val covered = codeEntries.any { ce ->
                    val ceBranch = ce.namaToko.uppercase()
                        .replace(Regex("^[A-Z]{2,5}\\d{2,4}[A-Z]?\\s*[-–:]?\\s*"), "")
                        .replace(Regex("[^A-Z0-9]"), "")
                    ceBranch.isNotBlank() && (ceBranch == branchNorm || ceBranch.contains(branchNorm) || branchNorm.contains(ceBranch))
                }
                if (!covered) deduped.add(v)
            } else {
                deduped.add(v)
            }
        }
        deduped.sortedBy { it.namaToko.uppercase() }
    }

    val filteredStores = remember(normalizedStores, searchQuery) {
        val q = searchQuery.trim()
        if (q.isBlank()) {
            normalizedStores
        } else {
            normalizedStores.filter {
                it.namaToko.contains(q, ignoreCase = true) ||
                    (it.kodeToko?.contains(q, ignoreCase = true) == true) ||
                    it.subtitle.contains(q, ignoreCase = true)
            }
        }
    }

    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current

    fun handleSearchEnter() {
        val exact = filteredStores.firstOrNull {
            it.kodeToko.equals(searchQuery.trim(), ignoreCase = true) ||
                it.namaToko.equals(searchQuery.trim(), ignoreCase = true)
        }
        when {
            exact != null -> onSelect(exact)
            filteredStores.size == 1 -> onSelect(filteredStores.first())
            filteredStores.isEmpty() && allowCustomInput && searchQuery.isNotBlank() ->
                onSelect(PickerStoreItem(namaToko = searchQuery.trim().uppercase()))
            else -> focusManager.moveFocus(FocusDirection.Down)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .hubAdaptiveDialogWidth()
                .fillMaxHeight(if (spec.isCompactPda) 0.92f else 0.84f)
                .testTag(dialogTestTag),
            shape = RoundedCornerShape(if (spec.isCompactPda) 14.dp else 18.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = HubRoyalBlue,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (spec.isCompactPda) {
                                    Modifier.height(44.dp).padding(horizontal = 10.dp)
                                } else {
                                    Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                }
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (spec.isCompactPda) 13.5.sp else 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!spec.isCompactPda) {
                                Text(
                                    text = "Total ${normalizedStores.size} toko aktif • Menampilkan ${filteredStores.size}",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                        if (onRefresh != null) {
                            IconButton(
                                onClick = onRefresh,
                                enabled = !isLoading
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Refresh,
                                        contentDescription = "Muat ulang toko",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Tutup",
                                tint = Color.White
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (spec.isNarrowWidth) "Cari kode / nama toko..." else "Cari kode atau nama toko (misal: BOS114, UJUNG ASPAL)...",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Bersihkan pencarian")
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { handleSearchEnter() }),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (spec.isCompactPda) 10.dp else 14.dp, vertical = if (spec.isCompactPda) 8.dp else 12.dp)
                        .pdaScannerEnter { handleSearchEnter() }
                        .testTag("input_search_store_dialog")
                )

                HorizontalDivider()

                if (filteredStores.isEmpty() && !allowAllOption) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Toko tidak ditemukan untuk \"$searchQuery\"",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                            if (allowCustomInput && searchQuery.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        onSelect(PickerStoreItem(namaToko = searchQuery.trim().uppercase()))
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = HubRoyalBlue),
                                    modifier = Modifier.minActionHeight()
                                ) {
                                    Text("Gunakan \"${searchQuery.trim().uppercase()}\"")
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (allowAllOption) {
                            item(key = "all_stores_option") {
                                val allSelected = currentStore.isBlank()
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minActionHeight()
                                        .clickable {
                                            onSelect(PickerStoreItem(namaToko = ""))
                                        },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (allSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (allSelected) HubAccent else MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Semua Toko (${normalizedStores.size})",
                                            fontSize = 13.5.sp,
                                            fontWeight = if (allSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (allSelected) {
                                            Icon(
                                                Icons.Default.CheckCircle,
                                                contentDescription = "Terpilih",
                                                tint = HubAccent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        items(
                            items = filteredStores,
                            key = { "${it.id}_${it.kodeToko}_${it.namaToko}" }
                        ) { store ->
                            val isSelected = currentStore.isNotBlank() &&
                                (currentStore.equals(store.namaToko, ignoreCase = true) ||
                                    (!store.kodeToko.isNullOrBlank() && currentStore.equals(store.kodeToko, ignoreCase = true)))
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minActionHeight()
                                    .clickable { onSelect(store) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) HubAccent else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (!store.kodeToko.isNullOrBlank()) {
                                        Surface(
                                            color = if (isSelected) HubRoyalBlue else MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = store.kodeToko,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = store.namaToko,
                                            fontSize = 13.5.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (store.subtitle.isNotBlank()) {
                                            Text(
                                                text = store.subtitle,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.outline,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (isSelected) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = "Terpilih",
                                            tint = HubAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.minActionHeight()
                    ) {
                        Text("Tutup")
                    }
                }
            }
        }
    }
}
