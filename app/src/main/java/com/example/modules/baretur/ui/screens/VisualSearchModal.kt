package com.example.modules.baretur.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.modules.baretur.data.model.MasterItem
import com.example.modules.baretur.util.FormatUtil
import com.example.modules.baretur.util.VisualMatchResult
import com.example.modules.baretur.util.VisualSearchAnalysis
import com.example.modules.baretur.util.VisualSearchEngine
import com.example.modules.baretur.util.VisualSearchParameters
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisualSearchModal(
    masterBarang: List<MasterItem>,
    onDismiss: () -> Unit,
    onSelectProduct: (MasterItem) -> Unit,
    onCompareSideBySide: (Bitmap, VisualMatchResult) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var userBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var analysisStatus by remember { mutableStateOf("Menyiapkan pemindaian visual...") }
    var analysisResult by remember { mutableStateOf<VisualSearchAnalysis?>(null) }

    // Adjustable Parameters State
    var thresholdPercent by remember { mutableIntStateOf(30) } // Default 30% (Fleksibel & Cerdas)
    var selectedCategory by remember { mutableStateOf("Semua") }
    var activeKeywords by remember { mutableStateOf<List<String>>(emptyList()) }
    var manualFilterText by remember { mutableStateOf("") }
    var showAddKeywordDialog by remember { mutableStateOf(false) }
    var newKeywordInput by remember { mutableStateOf("") }
    var isParamsExpanded by remember { mutableStateOf(false) }

    // Ranked Results
    var matchResults by remember { mutableStateOf<List<VisualMatchResult>>(emptyList()) }

    // Trigger recalculation whenever parameters change (debounced and async on background thread)
    LaunchedEffect(thresholdPercent, selectedCategory, activeKeywords, manualFilterText, analysisResult) {
        val analysis = analysisResult ?: return@LaunchedEffect
        if (manualFilterText.isNotBlank()) {
            kotlinx.coroutines.delay(200)
        }
        val params = VisualSearchParameters(
            thresholdPercent = thresholdPercent,
            selectedCategory = selectedCategory,
            activeKeywords = activeKeywords,
            customManualQuery = manualFilterText
        )
        val results = VisualSearchEngine.rankVisualMatchesWithParams(analysis, masterBarang, params)
        matchResults = results
    }

    // Coroutine to process image through ML Kit OCR + Barcode + AI + Retail Synonyms
    val runVisualSearch: (Bitmap) -> Unit = { rawBitmap ->
        val scaled = VisualSearchEngine.scaleBitmapIfNeeded(rawBitmap, 1024)
        userBitmap = scaled
        isAnalyzing = true
        analysisResult = null
        matchResults = emptyList()
        manualFilterText = ""

        coroutineScope.launch {
            try {
                // Step 1: Detect Barcode using on-device ML Kit
                analysisStatus = "1/4 Memindai barcode fisik pada kemasan..."
                val detectedBarcode = VisualSearchEngine.detectBarcodeOnBitmap(scaled)

                // Step 2: OCR on-device (Reading text on image/box, e.g. 1911, CAL.45, OPS-M.R.P, 0012)
                analysisStatus = "2/4 Membaca teks, merk & nomor seri pada kemasan..."
                val ocrTexts = VisualSearchEngine.detectTextWithOcr(scaled)

                // Step 3: Dominant physical colors
                analysisStatus = "3/4 Menganalisis warna fisik objek..."
                val dominantColors = VisualSearchEngine.extractDominantColors(scaled)

                // Step 4: Multimodal AI Inference (Gemini 3.8 Flash)
                analysisStatus = "4/4 AI mengidentifikasi jenis barang & sinonim retail..."
                val aiAnalysis = VisualSearchEngine.analyzeImageWithAi(scaled, ocrTexts)

                val baseKw = mutableListOf<String>()
                if (aiAnalysis != null) {
                    baseKw.addAll(aiAnalysis.detectedKeywords)
                }
                baseKw.addAll(ocrTexts)
                baseKw.addAll(dominantColors)

                // Expand bilingual synonyms (e.g. "water gun" <-> "pistol air" <-> "glock")
                val expandedKw = VisualSearchEngine.expandRetailSynonyms(baseKw).toList()

                val extractedCodes = VisualSearchEngine.extractModelAndProductCodes(
                    ocrTexts + listOfNotNull(aiAnalysis?.detectedProductName, aiAnalysis?.detectedBrandOrModel)
                )

                val combinedAnalysis = VisualSearchAnalysis(
                    detectedBarcode = detectedBarcode,
                    detectedProductName = aiAnalysis?.detectedProductName ?: ocrTexts.firstOrNull(),
                    detectedCategory = aiAnalysis?.detectedCategory ?: "MAINAN",
                    detectedKeywords = expandedKw,
                    detectedColors = (aiAnalysis?.detectedColors.orEmpty() + dominantColors).distinct(),
                    detectedOcrTexts = ocrTexts,
                    detectedModelCodes = extractedCodes,
                    detectedBrandOrModel = aiAnalysis?.detectedBrandOrModel ?: ocrTexts.firstOrNull(),
                    isAiAnalyzed = aiAnalysis?.isAiAnalyzed == true
                )
                analysisResult = combinedAnalysis
                activeKeywords = (extractedCodes + expandedKw).distinct()

                val params = VisualSearchParameters(
                    thresholdPercent = thresholdPercent,
                    selectedCategory = selectedCategory,
                    activeKeywords = expandedKw,
                    customManualQuery = ""
                )
                matchResults = VisualSearchEngine.rankVisualMatchesWithParams(combinedAnalysis, masterBarang, params)
            } catch (e: Exception) {
                Toast.makeText(context, "Pencarian visual: ${e.localizedMessage ?: "Gagal memproses gambar"}", Toast.LENGTH_SHORT).show()
            } finally {
                isAnalyzing = false
            }
        }
    }

    // Camera capture launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            runVisualSearch(bitmap)
        }
    }

    // Camera permission launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(null)
        } else {
            Toast.makeText(context, "Izin kamera diperlukan untuk mengambil foto barang", Toast.LENGTH_LONG).show()
        }
    }

    // Photo picker launcher (Gallery)
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val loadedBitmap = VisualSearchEngine.loadAndScaleBitmap(context, uri, 1024)
                if (loadedBitmap != null) {
                    runVisualSearch(loadedBitmap)
                } else {
                    Toast.makeText(context, "Gagal memuat gambar dari galeri", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val requestCamera = {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            cameraLauncher.launch(null)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.94f)
                .testTag("modal_visual_search"),
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Modal Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF0D9488), Color(0xFF0F766E))
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pencarian Kemiripan Foto (AI)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                        Text(
                            text = "OCR Teks + Sinonim Retail + Filter Parameter",
                            fontSize = 11.sp,
                            color = Color(0xFFCCFBF1)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color.White)
                    }
                }

                // Modal Content Body
                if (userBitmap == null) {
                    VisualSearchCapturePrompt(
                        onOpenCamera = requestCamera,
                        onOpenGallery = {
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFF8FAFC))
                    ) {
                        // User Captured Photo Summary Bar
                        CapturedPhotoHeader(
                            bitmap = userBitmap!!,
                            analysis = analysisResult,
                            isAnalyzing = isAnalyzing,
                            onRetakePhoto = requestCamera,
                            onPickFromGallery = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        )

                        if (isAnalyzing) {
                            ScanningAnimationCard(
                                bitmap = userBitmap!!,
                                status = analysisStatus
                            )
                        } else {
                            // Parameter Adjustment Section
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(1.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { isParamsExpanded = !isParamsExpanded },
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Tune, contentDescription = null, tint = Color(0xFF0D9488), modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                "Sesuaikan Parameter Pencarian",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp,
                                                color = Color(0xFF0F766E)
                                            )
                                        }
                                        Text(
                                            if (isParamsExpanded) "Sembunyikan ▲" else "Ubah Parameter ▼",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF0D9488)
                                        )
                                    }

                                    AnimatedVisibility(visible = isParamsExpanded) {
                                        Column(modifier = Modifier.padding(top = 10.dp)) {
                                            HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
                                            Spacer(Modifier.height(8.dp))

                                            // 1. Sensitivity Threshold Selector
                                            Text("Tingkat Sensitivitas Kemiripan:", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF334155))
                                            Spacer(Modifier.height(4.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                FilterChip(
                                                    selected = thresholdPercent == 20,
                                                    onClick = { thresholdPercent = 20 },
                                                    label = { Text("Fleksibel (20%)", fontSize = 11.sp) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                                FilterChip(
                                                    selected = thresholdPercent == 30,
                                                    onClick = { thresholdPercent = 30 },
                                                    label = { Text("Standar (30%)", fontSize = 11.sp) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                                FilterChip(
                                                    selected = thresholdPercent == 65,
                                                    onClick = { thresholdPercent = 65 },
                                                    label = { Text("Ketat (65%)", fontSize = 11.sp) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }

                                            Spacer(Modifier.height(8.dp))

                                            // 2. Fast Keyword Filter input
                                            OutlinedTextField(
                                                value = manualFilterText,
                                                onValueChange = { manualFilterText = it },
                                                placeholder = { Text("Filter cepat nama / model (misal: Glock, Water Gun, 0012)...", fontSize = 11.5.sp) },
                                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF0D9488)) },
                                                trailingIcon = {
                                                    if (manualFilterText.isNotBlank()) {
                                                        IconButton(onClick = { manualFilterText = "" }) {
                                                            Icon(Icons.Default.Clear, contentDescription = "Hapus", modifier = Modifier.size(16.dp))
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                shape = RoundedCornerShape(8.dp)
                                            )

                                            Spacer(Modifier.height(8.dp))

                                            // 3. Active Keywords Chips
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Kata Kunci Aktif (${activeKeywords.size}):", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF334155))
                                                TextButton(
                                                    onClick = { showAddKeywordDialog = true },
                                                    contentPadding = PaddingValues(0.dp)
                                                ) {
                                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF0D9488))
                                                    Spacer(Modifier.width(2.dp))
                                                    Text("Tambah Kata", fontSize = 11.sp, color = Color(0xFF0D9488), fontWeight = FontWeight.Bold)
                                                }
                                            }

                                            FlowRow(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                activeKeywords.forEach { kw ->
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = Color(0xFFF0FDFA),
                                                        border = BorderStroke(1.dp, Color(0xFF99F6E4))
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(kw, fontSize = 10.5.sp, color = Color(0xFF0F766E), fontWeight = FontWeight.Medium)
                                                            Spacer(Modifier.width(4.dp))
                                                            Icon(
                                                                Icons.Default.Close,
                                                                contentDescription = "Hapus $kw",
                                                                modifier = Modifier
                                                                    .size(12.dp)
                                                                    .clickable {
                                                                        activeKeywords = activeKeywords.filter { it != kw }
                                                                    },
                                                                tint = Color(0xFF0D9488)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Match count banner
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Ditemukan ${matchResults.size} Produk Serupa",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    "Ambang: $thresholdPercent%",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }

                            if (matchResults.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        elevation = CardDefaults.cardElevation(2.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(20.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF0D9488), modifier = Modifier.size(44.dp))
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                "Tidak Ada Barang dengan Ambang $thresholdPercent%",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = Color(0xFF1E293B)
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                "Coba turunkan ambang kemiripan ke 'Fleksibel (20%)' atau tambahkan kata kunci manual seperti 'Glock', 'Water Gun', atau 'Pistol'.",
                                                fontSize = 11.5.sp,
                                                color = Color.Gray,
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                            )
                                            Spacer(Modifier.height(12.dp))
                                            Button(
                                                onClick = { thresholdPercent = 20 },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("Ubah ke Mode Fleksibel (20%)", fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    contentPadding = PaddingValues(top = 2.dp, bottom = 16.dp)
                                ) {
                                    items(matchResults, key = { it.item.sku }) { result ->
                                        VisualMatchCard(
                                            userBitmap = userBitmap!!,
                                            result = result,
                                            onSelectProduct = onSelectProduct,
                                            onCompareSideBySide = { onCompareSideBySide(userBitmap!!, result) }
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

    // Dialog Tambah Kata Kunci Manual
    if (showAddKeywordDialog) {
        AlertDialog(
            onDismissRequest = { showAddKeywordDialog = false },
            title = { Text("Tambah Kata Kunci Pencarian", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                Column {
                    Text(
                        "Masukkan kata kunci model/nama produk untuk menyesuaikan pencarian visual (contoh: Glock, 1911, Water Gun, Tembakan):",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newKeywordInput,
                        onValueChange = { newKeywordInput = it },
                        placeholder = { Text("Contoh: Glock", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clean = newKeywordInput.trim().lowercase()
                        if (clean.isNotBlank()) {
                            activeKeywords = (activeKeywords + clean).distinct()
                            newKeywordInput = ""
                            showAddKeywordDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488))
                ) {
                    Text("Tambahkan", fontSize = 12.sp)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showAddKeywordDialog = false }) {
                    Text("Batal", fontSize = 12.sp)
                }
            }
        )
    }
}

@Composable
private fun VisualSearchCapturePrompt(
    onOpenCamera: () -> Unit,
    onOpenGallery: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xFFF0FDFA),
            border = BorderStroke(2.dp, Color(0xFF99F6E4)),
            modifier = Modifier.size(76.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.CameraAlt,
                    contentDescription = null,
                    tint = Color(0xFF0D9488),
                    modifier = Modifier.size(40.dp)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = "Cari Barang dari Foto Fisik",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Tidak tahu SKU atau nama resminya? Ambil foto barang atau upload dari galeri. Sistem akan mencocokkan kemiripan teks OCR, sinonim retail (Inggris/Indonesia), serta bentuk objek secara otomatis.",
            fontSize = 12.sp,
            color = Color(0xFF64748B),
            lineHeight = 17.sp,
            modifier = Modifier.padding(horizontal = 8.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))

        Card(
            onClick = onOpenCamera,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("btn_capture_camera"),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0D9488)),
            elevation = CardDefaults.cardElevation(3.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Buka Kamera & Foto Produk", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    Text("Jepret langsung barang fisik di rak/toko", fontSize = 11.sp, color = Color(0xFFCCFBF1))
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        OutlinedButton(
            onClick = onOpenGallery,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("btn_pick_gallery"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.2.dp, Color(0xFF0D9488))
        ) {
            Icon(Icons.Default.Collections, contentDescription = null, tint = Color(0xFF0D9488), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Pilih Foto dari Galeri Ponsel", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0D9488))
        }

        Spacer(Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Panduan Pencarian Efektif:", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color(0xFF1E293B))
                    Spacer(Modifier.height(2.dp))
                    Text("• Teks/tulisan pada kemasan (misal '1911', 'Glock', 'Water Gun') otomatis dibaca sistem via OCR.", fontSize = 10.5.sp, color = Color(0xFF475569))
                    Text("• Jika ada barcode pada kotak, sertakan dalam foto untuk pencocokan 100%.", fontSize = 10.5.sp, color = Color(0xFF475569))
                }
            }
        }
    }
}

@Composable
private fun CapturedPhotoHeader(
    bitmap: Bitmap,
    analysis: VisualSearchAnalysis?,
    isAnalyzing: Boolean,
    onRetakePhoto: () -> Unit,
    onPickFromGallery: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFE2E8F0))
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Foto Anda",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier.align(Alignment.BottomEnd)
                ) {
                    Text(
                        "Foto Anda",
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                if (isAnalyzing) {
                    Text("Sedang Memindai...", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF0D9488))
                    Text("OCR Teks + AI Visual + Sinonim Retail...", fontSize = 10.5.sp, color = Color.Gray)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Analisis Visual & OCR", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF1E293B))
                        Spacer(Modifier.width(4.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFFCCFBF1)
                        ) {
                            Text("OCR + AI", color = Color(0xFF0F766E), fontSize = 8.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                        }
                    }

                    Spacer(Modifier.height(2.dp))

                    if (!analysis?.detectedBarcode.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("Barcode: ${analysis!!.detectedBarcode}", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF059669), fontFamily = FontFamily.Monospace)
                        }
                    } else if (analysis?.detectedOcrTexts?.isNotEmpty() == true) {
                        Text("Teks Kemasan: ${analysis.detectedOcrTexts.take(3).joinToString(", ")}", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0F766E), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    } else if (!analysis?.detectedProductName.isNullOrBlank()) {
                        Text("Objek: ${analysis!!.detectedProductName}", fontSize = 10.5.sp, color = Color.DarkGray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            Row {
                IconButton(onClick = onRetakePhoto, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = "Foto Ulang", tint = Color(0xFF0D9488), modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onPickFromGallery, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Collections, contentDescription = "Galeri", tint = Color(0xFF64748B), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun ScanningAnimationCard(
    bitmap: Bitmap,
    status: String
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanning_line")
    val scanOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_offset"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .size(180.dp)
                .clip(RoundedCornerShape(14.dp)),
            elevation = CardDefaults.cardElevation(3.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.25f))
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .align(Alignment.TopCenter)
                        .padding(top = (180 * scanOffset).dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, Color(0xFF14B8A6), Color(0xFF5EEAD4), Color(0xFF14B8A6), Color.Transparent)
                            )
                        )
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        CircularProgressIndicator(
            color = Color(0xFF0D9488),
            modifier = Modifier.size(26.dp),
            strokeWidth = 3.dp
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Mencocokkan Gambar dengan 23.000+ Master Barang...",
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            color = Color(0xFF0F172A)
        )

        Spacer(Modifier.height(3.dp))

        Text(
            text = status,
            fontSize = 11.sp,
            color = Color(0xFF0D9488),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun VisualMatchCard(
    userBitmap: Bitmap,
    result: VisualMatchResult,
    onSelectProduct: (MasterItem) -> Unit,
    onCompareSideBySide: () -> Unit
) {
    val context = LocalContext.current
    val item = result.item

    val (badgeBg, badgeText, badgeLabel) = when {
        result.similarityScore >= 85 -> Triple(Color(0xFFDCFCE7), Color(0xFF166534), "Sangat Mirip")
        result.similarityScore >= 60 -> Triple(Color(0xFFCCFBF1), Color(0xFF0F766E), "Mirip")
        else -> Triple(Color(0xFFFEF3C7), Color(0xFF92400E), "Kemiripan Model")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("match_card_${item.sku}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF1F5F9))
                ) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(item.effectiveImageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = item.nama,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        loading = {
                            Box(contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Color(0xFF0D9488), modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            }
                        },
                        error = {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(Icons.Default.ImageNotSupported, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(24.dp))
                            }
                        }
                    )
                }

                Spacer(Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = badgeBg
                        ) {
                            Text(
                                text = "${result.similarityScore}% $badgeLabel",
                                color = badgeText,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Spacer(Modifier.width(6.dp))

                        Text(
                            text = item.effectiveCategory,
                            fontSize = 10.sp,
                            color = Color.Gray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(Modifier.height(3.dp))

                    Text(
                        text = item.nama,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF1E293B),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(2.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SKU: ${item.sku}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF475569)
                        )
                        Text(
                            text = FormatUtil.formatRupiah(item.harga),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF059669)
                        )
                    }
                }
            }

            if (result.matchReasons.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    result.matchReasons.take(3).forEach { reason ->
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFFF1F5F9)
                        ) {
                            Text(
                                text = reason,
                                fontSize = 9.sp,
                                color = Color(0xFF334155),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCompareSideBySide,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, Color(0xFF0D9488))
                ) {
                    Icon(Icons.Default.CompareArrows, contentDescription = null, tint = Color(0xFF0D9488), modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Bandingkan", fontSize = 11.sp, color = Color(0xFF0D9488))
                }

                Button(
                    onClick = { onSelectProduct(item) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Pilih Produk", fontSize = 11.sp, color = Color.White)
                }
            }
        }
    }
}
