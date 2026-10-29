package com.example.modules.stockopname.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.stockopname.util.FormatUtils

@Composable
fun SectionOneInventoryReport(
    stokSistemText: String,
    stokHitungText: String,
    selisih: Long,
    onStokSistemChanged: (String) -> Unit,
    onStokHitungChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "1. Report Hasil Physical Inventory",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Hasil Physical Inventory Pada Hari ini telah kami catat bahwa hasil Physical Inventori sebagai berikut",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF444444)
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Stok Sistem
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Stok sistem Toko",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Black,
                modifier = Modifier.width(170.dp)
            )
            Text(text = "Rp ", fontWeight = FontWeight.Bold, color = Color.Black)
            OutlinedTextField(
                value = stokSistemText,
                onValueChange = onStokSistemChanged,
                placeholder = { Text("0") },
                modifier = Modifier
                    .width(160.dp)
                    .testTag("input_stok_sistem"),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                )
            )
        }

        // Stok Hitung
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "dan stok hasil perhitungan PI",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Black,
                modifier = Modifier.width(170.dp)
            )
            Text(text = "Rp ", fontWeight = FontWeight.Bold, color = Color.Black)
            OutlinedTextField(
                value = stokHitungText,
                onValueChange = onStokHitungChanged,
                placeholder = { Text("0") },
                modifier = Modifier
                    .width(160.dp)
                    .testTag("input_stok_hitung"),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                )
            )
        }

        // Selisih
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Selisih hasil Physical Inventory",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.Black,
                modifier = Modifier.width(170.dp)
            )
            Text(text = "Rp ", fontWeight = FontWeight.Bold, color = Color.Black)
            val isMinus = selisih < 0
            val formattedSelisih = (if (isMinus) "-" else "") + FormatUtils.formatRibuan(Math.abs(selisih))
            Box(
                modifier = Modifier
                    .width(160.dp)
                    .background(if (isMinus) Color(0xFFFFEBEE) else Color(0xFFF1F8E9), RoundedCornerShape(8.dp))
                    .border(1.dp, if (isMinus) Color(0xFFEF9A9A) else Color(0xFFA5D6A7), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("display_selisih")
            ) {
                Text(
                    text = formattedSelisih,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline
                    ),
                    color = if (isMinus) Color(0xFFC62828) else Color(0xFF2E7D32)
                )
            }
        }
    }
}
