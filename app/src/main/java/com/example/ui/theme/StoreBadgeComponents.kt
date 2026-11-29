package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class StoreVisualBadge(
    val accent: Color,
    val softBg: Color,
    val border: Color,
    val codeTag: String,
    val displayName: String
)

private data class StorePaletteSwatch(
    val accent: Color,
    val softBg: Color,
    val border: Color
)

private val StorePaletteSwatches = listOf(
    // 0: Royal Blue
    StorePaletteSwatch(
        accent = Color(0xFF1546B5),
        softBg = Color(0xFFEAF1FF),
        border = Color(0xFFC5D8FF)
    ),
    // 1: Emerald Teal
    StorePaletteSwatch(
        accent = Color(0xFF0F766E),
        softBg = Color(0xFFE6FAF7),
        border = Color(0xFF99E6DC)
    ),
    // 2: Deep Violet
    StorePaletteSwatch(
        accent = Color(0xFF6D28D9),
        softBg = Color(0xFFF3EEFF),
        border = Color(0xFFD8C7FF)
    ),
    // 3: Warm Amber
    StorePaletteSwatch(
        accent = Color(0xFFB45309),
        softBg = Color(0xFFFEF4E2),
        border = Color(0xFFFCD99B)
    ),
    // 4: Crimson Rose
    StorePaletteSwatch(
        accent = Color(0xFFBE123C),
        softBg = Color(0xFFFFEBF0),
        border = Color(0xFFFECDD6)
    ),
    // 5: Ocean Sky
    StorePaletteSwatch(
        accent = Color(0xFF0369A1),
        softBg = Color(0xFFE6F4FE),
        border = Color(0xFFBAE0FC)
    ),
    // 6: Forest Green
    StorePaletteSwatch(
        accent = Color(0xFF15803D),
        softBg = Color(0xFFE8FAEE),
        border = Color(0xFFBBF0CD)
    ),
    // 7: Berry Plum
    StorePaletteSwatch(
        accent = Color(0xFFA21CAF),
        softBg = Color(0xFFFCEBFF),
        border = Color(0xFFF0C2FA)
    ),
    // 8: Burnt Orange
    StorePaletteSwatch(
        accent = Color(0xFFC2410C),
        softBg = Color(0xFFFFF0E5),
        border = Color(0xFFFCD3B5)
    ),
    // 9: Indigo Slate
    StorePaletteSwatch(
        accent = Color(0xFF3730A3),
        softBg = Color(0xFFECEEFE),
        border = Color(0xFFC7CCF9)
    )
)

/**
 * Menghasilkan warna penanda toko secara konsisten (deterministik) berdasarkan kode/nama toko.
 * Toko yang sama akan selalu mendapat warna identik di seluruh halaman Riwayat aplikasi.
 */
fun resolveStoreVisualBadge(rawStoreName: String?): StoreVisualBadge {
    val trimmed = rawStoreName?.trim().orEmpty()
    if (trimmed.isBlank()) {
        val fallback = StorePaletteSwatches[0]
        return StoreVisualBadge(
            accent = fallback.accent,
            softBg = fallback.softBg,
            border = fallback.border,
            codeTag = "TOKO",
            displayName = "Toko Belum Diisi"
        )
    }

    val upper = trimmed.uppercase()

    // Ekstrak kode toko di depan (contoh: "BOS86-CILEDUG CIREBON" -> code="BOS86", name="CILEDUG CIREBON")
    val splitRegex = Regex("""^([A-Z0-9]{2,8})\s*[-–—:/|]\s*(.+)$""")
    val match = splitRegex.find(upper)

    val codeTag: String
    val displayName: String
    val hashKey: String

    if (match != null) {
        val extractedCode = match.groupValues[1].trim()
        val extractedRest = match.groupValues[2].trim()
        codeTag = extractedCode
        displayName = trimmed.substring(trimmed.indexOfFirst { it == '-' || it == '–' || it == ':' || it == '/' || it == '|' } + 1).trim()
            .ifBlank { extractedRest }
        hashKey = extractedCode
    } else {
        // Fallback jika tidak ada tanda pemisah: ambil 3 huruf pertama atau kata pertama maks 6 char
        val words = upper.split(Regex("""\s+""")).filter { it.isNotBlank() }
        codeTag = when {
            words.size >= 2 && words[0].length <= 6 && words[0].any { it.isDigit() } -> words[0]
            words.size >= 2 -> "${words[0].take(1)}${words[1].take(2)}".take(3)
            else -> upper.take(3)
        }
        displayName = trimmed
        hashKey = upper
    }

    // Hash stabil & tersebar merata agar toko dengan nomor berdekatan (BOS86, BOS87, BOS96) mendapat warna berbeda
    var hash = 17
    for (ch in hashKey) {
        hash = hash * 37 + ch.code
    }
    // Mix bits agar angka berurutan tidak terlalu mirip
    hash = hash xor (hash ushr 16)
    val index = (hash and 0x7FFFFFFF) % StorePaletteSwatches.size
    val swatch = StorePaletteSwatches[index]

    return StoreVisualBadge(
        accent = swatch.accent,
        softBg = swatch.softBg,
        border = swatch.border,
        codeTag = codeTag,
        displayName = displayName
    )
}

/**
 * Penanda Nama Toko berwarna konsisten per toko untuk semua daftar Riwayat.
 * Dilengkapi garis aksen kiri, badge kode toko berwarna solid, dan latar lembut agar langsung terbaca saat scroll.
 */
@Composable
fun StoreNameBanner(
    storeName: String?,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val badge = remember(storeName) { resolveStoreVisualBadge(storeName) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(if (compact) 10.dp else 12.dp),
        color = badge.softBg,
        border = BorderStroke(1.dp, badge.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (compact) 8.dp else 10.dp,
                    vertical = if (compact) 6.dp else 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Vertical color accent bar
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(if (compact) 20.dp else 24.dp)
                        .clip(RoundedCornerShape(50))
                        .background(badge.accent)
                )
                Spacer(Modifier.width(8.dp))

                // Solid store code pill (misal: BOS86)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badge.accent
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = if (compact) 5.dp else 7.dp,
                            vertical = if (compact) 2.dp else 3.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Store,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(if (compact) 11.dp else 12.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = badge.codeTag,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (compact) 10.sp else 11.sp,
                            maxLines = 1
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                // Highlighted Store Name
                Text(
                    text = badge.displayName,
                    color = badge.accent,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (compact) 12.5.sp else 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            if (trailingContent != null) {
                Spacer(Modifier.width(8.dp))
                trailingContent()
            }
        }
    }
}
