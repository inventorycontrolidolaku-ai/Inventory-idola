package com.example.modules.baretur.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.modules.baretur.data.model.MasterItem
import com.example.modules.baretur.util.FormatUtil
import com.example.modules.baretur.util.VisualMatchResult
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubResponsivePair
import com.example.ui.theme.HubStatusSuccess
import com.example.ui.theme.HubStatusSuccessBg
import com.example.ui.theme.HubSubtleBg
import com.example.ui.theme.HubSurfaceColor
import com.example.ui.theme.LocalHubDarkTheme
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.minActionHeight

@Composable
fun SideBySideDialog(
    userBitmap: Bitmap,
    matchResult: VisualMatchResult,
    onDismiss: () -> Unit,
    onSelectProduct: (MasterItem) -> Unit
) {
    val context = LocalContext.current
    val item = matchResult.item

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "$label disalin: $text", Toast.LENGTH_SHORT).show()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val isDark = LocalHubDarkTheme.current
        val spec = LocalHubViewportSpec.current
        val tealAccent = if (isDark) Color(0xFF2DD4BF) else Color(0xFF0F766E)
        val imageSizePx = if (spec.isLowRamDevice) 360 else 560
        Surface(
            modifier = Modifier
                .fillMaxWidth(if (spec.isNarrowWidth) 0.98f else 0.95f)
                .fillMaxHeight(if (spec.isShortHeight) 0.97f else 0.92f)
                .testTag("dialog_side_by_side_comparison"),
            shape = RoundedCornerShape(if (spec.isCompactPda) 14.dp else 20.dp),
            color = HubSurfaceColor,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF0F766E), Color(0xFF134E4A))
                            )
                        )
                        .padding(
                            horizontal = if (spec.isCompactPda) 10.dp else 16.dp,
                            vertical = if (spec.isCompactPda) 8.dp else 12.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Compare, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Bandingkan Foto Berdampingan",
                            fontWeight = FontWeight.Bold,
                            fontSize = if (spec.isCompactPda) 13.5.sp else 15.sp,
                            color = Color.White
                        )
                        if (!spec.isNarrowWidth) {
                            Text(
                                text = "Verifikasi fisik barang vs foto resmi katalog",
                                fontSize = 11.sp,
                                color = Color(0xFFCCFBF1)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color.White)
                    }
                }

                Column(modifier = Modifier.padding(spec.cardPadding)) {
                    // Match score banner
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = HubStatusSuccessBg,
                        border = BorderStroke(1.dp, tealAccent.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Tingkat Kemiripan Visual", fontSize = 11.sp, color = tealAccent, fontWeight = FontWeight.Medium)
                                Text("${matchResult.similarityScore}% Kecocokan", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = tealAccent)
                            }
                            if (matchResult.matchReasons.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFF0D9488)
                                ) {
                                    Text(
                                        text = matchResult.matchReasons.first(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // 2 Column Side-by-side view (collapses to 1 column on <= 360dp PDA)
                    HubResponsivePair(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalSpacing = 10.dp,
                        verticalSpacing = 8.dp,
                        first = { cardMod ->
                            Card(
                                modifier = cardMod,
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = HubSubtleBg),
                                border = BorderStroke(1.dp, HubCardBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFF1E293B),
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    ) {
                                        Text(
                                            "Foto Anda (Fisik)",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(HubSurfaceColor)
                                    ) {
                                        Image(
                                            bitmap = userBitmap.asImageBitmap(),
                                            contentDescription = "Foto Anda",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                        },
                        second = { cardMod ->
                            Card(
                                modifier = cardMod,
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = HubSubtleBg),
                                border = BorderStroke(1.dp, tealAccent.copy(alpha = 0.45f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFF0D9488),
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    ) {
                                        Text(
                                            "Katalog Resmi",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(HubSurfaceColor)
                                    ) {
                                        SubcomposeAsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(item.effectiveImageUrl)
                                                .size(imageSizePx)
                                                .crossfade(!spec.isLowRamDevice)
                                                .build(),
                                            contentDescription = item.nama,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Fit,
                                            loading = {
                                                Box(contentAlignment = Alignment.Center) {
                                                    CircularProgressIndicator(color = Color(0xFF0D9488), modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                                }
                                            },
                                            error = {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                                    Icon(Icons.Default.ImageNotSupported, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(28.dp))
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    )

                    Spacer(Modifier.height(14.dp))

                    // Product Specification Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = HubSubtleBg),
                        border = BorderStroke(1.dp, HubCardBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = item.nama,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = HubInkPrimary
                            )

                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider(color = HubCardBorder, thickness = 1.dp)
                            Spacer(Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("SKU:", fontSize = 12.sp, color = HubInkMuted)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(item.sku, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = HubInkPrimary)
                                    Spacer(Modifier.width(6.dp))
                                    IconButton(
                                        onClick = { copyToClipboard("SKU", item.sku) },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Salin SKU", tint = tealAccent, modifier = Modifier.size(15.dp))
                                    }
                                }
                            }

                            if (item.barcode.isNotBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Barcode:", fontSize = 12.sp, color = HubInkMuted)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(item.barcode, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = HubInkPrimary)
                                        Spacer(Modifier.width(4.dp))
                                        IconButton(
                                            onClick = { copyToClipboard("Barcode", item.barcode) },
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = "Salin Barcode", tint = tealAccent, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Kategori:", fontSize = 12.sp, color = HubInkMuted)
                                Text(item.effectiveCategory, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = HubInkPrimary)
                            }

                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Harga Retail:", fontSize = 12.sp, color = HubInkMuted)
                                Text(FormatUtil.formatRupiah(item.harga), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HubStatusSuccess)
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Action buttons
                    HubResponsivePair(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalSpacing = 8.dp,
                        verticalSpacing = 8.dp,
                        firstWeight = 1f,
                        secondWeight = 1.4f,
                        first = { mod ->
                            OutlinedButton(
                                onClick = onDismiss,
                                modifier = mod.minActionHeight(42.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Tutup", fontSize = 12.sp)
                            }
                        },
                        second = { mod ->
                            Button(
                                onClick = {
                                    onSelectProduct(item)
                                    onDismiss()
                                },
                                modifier = mod.minActionHeight(42.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488))
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Pilih Produk Ini", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }
            }
        }
    }
}
