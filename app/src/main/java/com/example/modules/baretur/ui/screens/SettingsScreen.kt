package com.example.modules.baretur.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.baretur.data.remote.GasApiService
import com.example.modules.baretur.ui.BaViewModel
import com.example.modules.baretur.ui.components.GreenDarkRetur
import com.example.modules.baretur.ui.components.GreenPrimaryRetur
import com.example.modules.baretur.util.ExcelHelper

@Composable
fun SettingsScreen(
    viewModel: BaViewModel
) {
    val context = LocalContext.current
    val currentUrl = viewModel.getGasUrl()
    var urlInput by remember { mutableStateOf(currentUrl) }
    val isLoading by viewModel.isLoading.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // --- Template Excel Card ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.TableChart, contentDescription = null, tint = GreenPrimaryRetur)
                    Spacer(Modifier.width(8.dp))
                    Text("Template Excel Impor Retur", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Unduh atau bagikan template resmi file Excel (.xlsx / .csv) untuk pengisian data barang retur sebelum diimpor ke sistem:",
                    fontSize = 11.5.sp,
                    color = Color.DarkGray
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { ExcelHelper.shareTemplateFile(context, asXlsx = true) },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimaryRetur),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Unduh .XLSX", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { ExcelHelper.shareTemplateFile(context, asXlsx = false) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Unduh .CSV", fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // --- Spreadsheet Integration Card ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Link, contentDescription = null, tint = GreenPrimaryRetur)
                    Spacer(Modifier.width(8.dp))
                    Text("Integrasi Google Spreadsheet", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "URL Web App Google Apps Script terhubung ke Spreadsheet database Berita Acara, Master Barang, dan Master Toko.",
                    fontSize = 11.5.sp,
                    color = Color.DarkGray
                )
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = Color(0xFFD1E7DD),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "URL Web App resmi sudah tertanam langsung di aplikasi. Pengguna tidak perlu memasukkan URL secara manual. Fitur di bawah disediakan sebagai opsi lanjutan jika di masa mendatang Anda ingin mengganti ke URL Spreadsheet baru.",
                        color = GreenDarkRetur,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("URL Google Apps Script (exec)") },
                    placeholder = { Text("https://script.google.com/macros/s/.../exec") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.setGasUrl(urlInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimaryRetur),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Simpan URL", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            urlInput = GasApiService.DEFAULT_URL
                            viewModel.setGasUrl(GasApiService.DEFAULT_URL)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset Default", fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { viewModel.refreshAllFromServer() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(6.dp))
                        Text("Menguji Koneksi...", fontSize = 12.sp)
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Uji Koneksi & Sinkronkan Sekarang", fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Tentang BA Retur Barang", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(Modifier.height(8.dp))
                Text("PT. IDOLA CAHAYA SEMESTA (INVENTORY HUB)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = GreenDarkRetur)
                Text("Divisi: Inventory Control & Logistics", fontSize = 11.5.sp, color = Color.DarkGray)
                Text("Email Admin: inventorycontrolidolaku@gmail.com", fontSize = 11.5.sp, color = Color.DarkGray)
                Text("Lokasi: Jati Bening, Pondok Gede, Bekasi 17412", fontSize = 11.5.sp, color = Color.DarkGray)
                Divider(modifier = Modifier.padding(vertical = 10.dp))
                Text("Fitur BA Retur:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                listOf(
                    "- Impor file Excel (.xlsx / .csv) & unduh template resmi",
                    "- Scan Barcode kamera langsung & input PDA scanner",
                    "- Auto-fill nama barang & harga dari Master Data",
                    "- Auto-detect kode toko dari Master Toko",
                    "- Sinkronisasi online & offline draft penyimpanan lokal",
                    "- Update realisasi, bukti retur, & status penyelesaian",
                    "- Kirim rekap Berita Acara ke Email via Google Apps Script",
                    "- Ekspor & cetak dokumen resmi PDF A4 standar perusahaan"
                ).forEach {
                    Text(it, fontSize = 11.sp, color = Color.DarkGray, modifier = Modifier.padding(vertical = 1.dp))
                }
            }
        }
    }
}
