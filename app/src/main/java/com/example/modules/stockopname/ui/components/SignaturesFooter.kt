package com.example.modules.stockopname.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.modules.stockopname.util.FormatUtils
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubResponsivePair
import com.example.ui.theme.LocalHubViewportSpec

@Composable
fun SignaturesFooter(
    tanggal: String,
    modifier: Modifier = Modifier
) {
    val spec = LocalHubViewportSpec.current
    val formattedDate = FormatUtils.formatDateIndonesian(tanggal)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = if (spec.isCompactPda) 12.dp else 20.dp)
    ) {
        HubResponsivePair(
            modifier = Modifier.fillMaxWidth(),
            horizontalSpacing = 12.dp,
            verticalSpacing = 16.dp,
            first = { colMod ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = colMod
                ) {
                    Text(
                        text = "Disetujui",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = HubInkPrimary
                    )
                    Spacer(modifier = Modifier.height(if (spec.isCompactPda) 32.dp else 68.dp))
                    Text(
                        text = "( Pejabat Toko )",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = HubInkPrimary
                    )
                }
            },
            second = { colMod ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = colMod
                ) {
                    Text(
                        text = "Bekasi, $formattedDate",
                        style = MaterialTheme.typography.bodySmall,
                        color = HubInkPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Dibuat",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = HubInkPrimary
                    )
                    Spacer(modifier = Modifier.height(if (spec.isCompactPda) 24.dp else 40.dp))
                    Text(
                        text = "( Inventory Control )",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = HubInkPrimary
                    )
                }
            }
        )
    }
}
