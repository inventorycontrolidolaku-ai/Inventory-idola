package com.example.modules.piglobal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.piglobal.data.model.IdentifikasiRecord
import com.example.modules.piglobal.ui.PiGlobalViewModel
import com.example.modules.piglobal.ui.components.KriteriaBadge
import com.example.modules.piglobal.ui.components.SectionHeader
import com.example.modules.piglobal.ui.components.StatCard
import com.example.modules.piglobal.ui.theme.*
import com.example.modules.piglobal.util.PiConstants
import com.example.ui.theme.HubResponsivePair
import com.example.ui.theme.HubResponsiveThree
import com.example.ui.theme.LocalHubViewportSpec
import kotlin.math.abs

@Composable
fun RekapScreen(viewModel: PiGlobalViewModel) {
    val records by viewModel.allIdentifikasi.collectAsState()

    // Periods
    val availablePeriods = remember(records) {
        val set = mutableSetOf<String>()
        records.forEach {
            if (it.timestamp.length >= 7) {
                set.add(it.timestamp.substring(0, 7))
            }
        }
        listOf("Semua") + set.sortedDescending()
    }

    var selectedPeriod by remember { mutableStateOf("Semua") }

    val filteredRecords = remember(records, selectedPeriod) {
        if (selectedPeriod == "Semua") records
        else records.filter { it.timestamp.startsWith(selectedPeriod) }
    }

    // Stats calculations
    val totalCount = filteredRecords.size
    val distinctStores = filteredRecords.map { it.toko }.filter { it.isNotBlank() }.distinct().size
    val distinctTims = filteredRecords.map { it.tim }.filter { it.isNotBlank() }.distinct().size

    var totalPlus = 0L
    var totalMinus = 0L
    var totalAbsQty = 0L
    var totalAbsRp = 0L

    filteredRecords.forEach { r ->
        if (r.selisih > 0) totalPlus += r.selisih
        if (r.selisih < 0) totalMinus += r.selisih
        totalAbsQty += abs(r.selisih)
        totalAbsRp += abs(r.selisihRp)
    }

    // Grouping by Kriteria
    val groupKriteria = remember(filteredRecords) {
        filteredRecords.groupBy { it.kriteria }
            .map { (k, list) ->
                val count = list.size
                val absQty = list.sumOf { abs(it.selisih) }
                val absRp = list.sumOf { abs(it.selisihRp) }
                KriteriaRekapItem(k, count, absQty, absRp)
            }
            .sortedByDescending { it.count }
    }

    // Grouping by TIM
    val groupTim = remember(filteredRecords) {
        filteredRecords.groupBy { if (it.tim.isBlank()) "(kosong)" else it.tim }
            .map { (tim, list) ->
                val count = list.size
                val absQty = list.sumOf { abs(it.selisih) }
                val absRp = list.sumOf { abs(it.selisihRp) }
                TimRekapItem(tim, count, absQty, absRp)
            }
            .sortedByDescending { it.count }
    }

    // Grouping by Toko
    val groupToko = remember(filteredRecords) {
        filteredRecords.groupBy { if (it.toko.isBlank()) "(kosong)" else it.toko }
            .map { (toko, list) ->
                val count = list.size
                val plus = list.filter { it.selisih > 0 }.sumOf { it.selisih }
                val minus = list.filter { it.selisih < 0 }.sumOf { it.selisih }
                val absQty = list.sumOf { abs(it.selisih) }
                val absRp = list.sumOf { abs(it.selisihRp) }
                TokoRekapItem(toko, count, plus, minus, absQty, absRp)
            }
            .sortedByDescending { it.count }
    }

    val spec = LocalHubViewportSpec.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(spec.screenPadding),
        verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)
    ) {
        // Period filter header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCardBg),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(spec.cardPadding)) {
                    SectionHeader(
                        title = "Rekapitulasi Analitik",
                        subtitle = if (selectedPeriod == "Semua") "Semua Periode" else "Periode $selectedPeriod"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    var periodExp by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedPeriod,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Pilih Periode") },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    modifier = Modifier.clickable { periodExp = true }
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { periodExp = true },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandBlue,
                                unfocusedBorderColor = Slate200
                            )
                        )
                        DropdownMenu(
                            expanded = periodExp,
                            onDismissRequest = { periodExp = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            availablePeriods.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text(p, fontSize = 13.sp) },
                                    onClick = {
                                        selectedPeriod = p
                                        periodExp = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Summary Statistics Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HubResponsiveThree(
                    spacing = 10.dp,
                    first = { m -> StatCard("Total Temuan", PiConstants.formatNumber(totalCount.toLong()), BrandBlueAccent, m) },
                    second = { m -> StatCard("Toko Terlibat", "$distinctStores", Slate900, m) },
                    third = { m -> StatCard("Tim PI", "$distinctTims", Slate900, m) }
                )

                HubResponsivePair(
                    horizontalSpacing = 10.dp,
                    verticalSpacing = 8.dp,
                    first = { m -> StatCard("Item Plus", PiConstants.formatSigned(totalPlus), StatusGreen, m) },
                    second = { m -> StatCard("Item Minus", PiConstants.formatSigned(totalMinus), StatusRed, m) }
                )

                HubResponsivePair(
                    horizontalSpacing = 10.dp,
                    verticalSpacing = 8.dp,
                    first = { m -> StatCard("∑ |Selisih Qty|", PiConstants.formatNumber(totalAbsQty), Slate900, m) },
                    second = { m -> StatCard("∑ |Selisih Rp|", PiConstants.formatRupiah(totalAbsRp), StatusRed, m) }
                )
            }
        }

        // Table 1: Rekap Per Kriteria
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCardBg),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(spec.cardPadding)) {
                    SectionHeader(title = "Rekap Per Kriteria Temuan")
                    Spacer(modifier = Modifier.height(8.dp))

                    if (groupKriteria.isEmpty()) {
                        Text("Belum ada data.", color = Slate400, fontSize = 12.sp, modifier = Modifier.padding(vertical = 12.dp))
                    } else {
                        groupKriteria.forEachIndexed { i, itm ->
                            val pct = if (totalCount > 0) (itm.count * 100.0 / totalCount) else 0.0
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("${i + 1}.", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Slate500)
                                        KriteriaBadge(kriteria = itm.kriteria)
                                    }
                                    Text(
                                        "${itm.count} item (${String.format("%.1f", pct)}%)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("∑ |Qty|: ${PiConstants.formatNumber(itm.absQty)}", fontSize = 11.5.sp, color = Slate500)
                                    Text("∑ |Rp|: ${PiConstants.formatRupiah(itm.absRp)}", fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = StatusRed)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                HorizontalDivider(color = Slate200)
                            }
                        }
                    }
                }
            }
        }

        // Table 2: Rekap Per TIM PI
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCardBg),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(spec.cardPadding)) {
                    SectionHeader(title = "Rekap Per TIM PI")
                    Spacer(modifier = Modifier.height(8.dp))

                    if (groupTim.isEmpty()) {
                        Text("Belum ada data.", color = Slate400, fontSize = 12.sp, modifier = Modifier.padding(vertical = 12.dp))
                    } else {
                        groupTim.forEachIndexed { i, itm ->
                            val pct = if (totalCount > 0) (itm.count * 100.0 / totalCount) else 0.0
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${i + 1}. ${itm.tim}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("${itm.count} temuan (${String.format("%.1f", pct)}%)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("∑ |Qty|: ${PiConstants.formatNumber(itm.absQty)}", fontSize = 11.5.sp, color = Slate500)
                                    Text("∑ |Rp|: ${PiConstants.formatRupiah(itm.absRp)}", fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = StatusRed)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                HorizontalDivider(color = Slate200)
                            }
                        }
                    }
                }
            }
        }

        // Table 3: Rekap Per Toko
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCardBg),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(spec.cardPadding)) {
                    SectionHeader(title = "Rekap Per Toko")
                    Spacer(modifier = Modifier.height(8.dp))

                    if (groupToko.isEmpty()) {
                        Text("Belum ada data.", color = Slate400, fontSize = 12.sp, modifier = Modifier.padding(vertical = 12.dp))
                    } else {
                        groupToko.forEachIndexed { i, itm ->
                            val pct = if (totalCount > 0) (itm.count * 100.0 / totalCount) else 0.0
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${i + 1}. ${itm.toko}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("${itm.count} temuan (${String.format("%.1f", pct)}%)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Minus: ${PiConstants.formatSigned(itm.minus)} | Plus: ${PiConstants.formatSigned(itm.plus)}", fontSize = 11.sp, color = Slate500)
                                    Text("∑ |Rp|: ${PiConstants.formatRupiah(itm.absRp)}", fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = StatusRed)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                HorizontalDivider(color = Slate200)
                            }
                        }
                    }
                }
            }
        }
    }
}

data class KriteriaRekapItem(val kriteria: String, val count: Int, val absQty: Long, val absRp: Long)
data class TimRekapItem(val tim: String, val count: Int, val absQty: Long, val absRp: Long)
data class TokoRekapItem(val toko: String, val count: Int, val plus: Long, val minus: Long, val absQty: Long, val absRp: Long)
