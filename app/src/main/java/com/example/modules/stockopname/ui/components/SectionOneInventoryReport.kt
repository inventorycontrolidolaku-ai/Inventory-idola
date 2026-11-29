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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.piglobal.util.NumericOutlinedTextField
import com.example.modules.stockopname.util.FormatUtils
import com.example.ui.theme.HubAccent
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubStatusError
import com.example.ui.theme.HubStatusErrorBg
import com.example.ui.theme.HubStatusSuccess
import com.example.ui.theme.HubStatusSuccessBg
import com.example.ui.theme.LocalHubViewportSpec

@Composable
fun SectionOneInventoryReport(
    stokSistemText: String,
    stokHitungText: String,
    selisih: Long,
    onStokSistemChanged: (String) -> Unit,
    onStokHitungChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalHubViewportSpec.current

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "1. Report Hasil Physical Inventory",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
            color = HubInkPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Hasil Physical Inventory Pada Hari ini telah kami catat bahwa hasil Physical Inventori sebagai berikut",
            style = MaterialTheme.typography.bodySmall,
            color = HubInkMuted
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Stok Sistem
        if (spec.isNarrowWidth) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = "Stok sistem Toko",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HubInkPrimary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Rp ", fontWeight = FontWeight.Bold, color = HubInkPrimary)
                    NumericOutlinedTextField(
                        value = stokSistemText,
                        onValueChange = onStokSistemChanged,
                        separator = '.',
                        imeAction = ImeAction.Next,
                        placeholder = { Text("0") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_stok_sistem"),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = HubInkPrimary,
                            unfocusedTextColor = HubInkPrimary,
                            focusedBorderColor = HubAccent,
                            unfocusedBorderColor = HubCardBorder
                        )
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Stok sistem Toko",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HubInkPrimary,
                    modifier = Modifier.width(155.dp)
                )
                Text(text = "Rp ", fontWeight = FontWeight.Bold, color = HubInkPrimary)
                NumericOutlinedTextField(
                    value = stokSistemText,
                    onValueChange = onStokSistemChanged,
                    separator = '.',
                    imeAction = ImeAction.Next,
                    placeholder = { Text("0") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_stok_sistem"),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = HubInkPrimary,
                        unfocusedTextColor = HubInkPrimary,
                        focusedBorderColor = HubAccent,
                        unfocusedBorderColor = HubCardBorder
                    )
                )
            }
        }

        // Stok Hitung
        if (spec.isNarrowWidth) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = "dan stok hasil perhitungan PI",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HubInkPrimary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Rp ", fontWeight = FontWeight.Bold, color = HubInkPrimary)
                    NumericOutlinedTextField(
                        value = stokHitungText,
                        onValueChange = onStokHitungChanged,
                        separator = '.',
                        imeAction = ImeAction.Done,
                        placeholder = { Text("0") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_stok_hitung"),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = HubInkPrimary,
                            unfocusedTextColor = HubInkPrimary,
                            focusedBorderColor = HubAccent,
                            unfocusedBorderColor = HubCardBorder
                        )
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "dan stok hasil perhitungan PI",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HubInkPrimary,
                    modifier = Modifier.width(155.dp)
                )
                Text(text = "Rp ", fontWeight = FontWeight.Bold, color = HubInkPrimary)
                NumericOutlinedTextField(
                    value = stokHitungText,
                    onValueChange = onStokHitungChanged,
                    separator = '.',
                    imeAction = ImeAction.Done,
                    placeholder = { Text("0") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_stok_hitung"),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = HubInkPrimary,
                        unfocusedTextColor = HubInkPrimary,
                        focusedBorderColor = HubAccent,
                        unfocusedBorderColor = HubCardBorder
                    )
                )
            }
        }

        // Selisih
        val isMinus = selisih < 0
        val formattedSelisih = (if (isMinus) "-" else "") + FormatUtils.formatRibuan(Math.abs(selisih))
        if (spec.isNarrowWidth) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                Text(
                    text = "Selisih hasil Physical Inventory",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = HubInkPrimary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Rp ", fontWeight = FontWeight.Bold, color = HubInkPrimary)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (isMinus) HubStatusErrorBg else HubStatusSuccessBg, RoundedCornerShape(8.dp))
                            .border(1.dp, if (isMinus) HubStatusError.copy(alpha = 0.5f) else HubStatusSuccess.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("display_selisih")
                    ) {
                        Text(
                            text = formattedSelisih,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                textDecoration = TextDecoration.Underline
                            ),
                            color = if (isMinus) HubStatusError else HubStatusSuccess
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Selisih hasil Physical Inventory",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = HubInkPrimary,
                    modifier = Modifier.width(155.dp)
                )
                Text(text = "Rp ", fontWeight = FontWeight.Bold, color = HubInkPrimary)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (isMinus) HubStatusErrorBg else HubStatusSuccessBg, RoundedCornerShape(8.dp))
                        .border(1.dp, if (isMinus) HubStatusError.copy(alpha = 0.5f) else HubStatusSuccess.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("display_selisih")
                ) {
                    Text(
                        text = formattedSelisih,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline
                        ),
                        color = if (isMinus) HubStatusError else HubStatusSuccess
                    )
                }
            }
        }
    }
}
