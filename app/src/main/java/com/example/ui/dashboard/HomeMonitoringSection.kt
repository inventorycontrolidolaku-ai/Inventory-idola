package com.example.ui.dashboard

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.HubModule
import com.example.ui.theme.HubBlueContainer
import com.example.ui.theme.HubBlueSoft
import com.example.ui.theme.HubCardBorder
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubRoyalBlue
import com.example.ui.theme.HubRoyalBlueDark
import com.example.ui.theme.HubStatusError
import com.example.ui.theme.HubStatusErrorBg
import com.example.ui.theme.HubStatusSuccess
import com.example.ui.theme.HubStatusSuccessBg
import com.example.ui.theme.HubStatusWarning
import com.example.ui.theme.HubStatusWarningBg
import com.example.ui.theme.HubResponsivePair
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.StoreNameBanner
import com.example.ui.theme.hubAdaptivePalette
import com.example.ui.theme.minActionHeight

@Composable
fun HomeMonitoringDashboardSection(
    state: DashboardMonitoringState,
    onSelectPeriod: (MonitoringPeriod) -> Unit,
    onShiftPeriod: (Int) -> Unit,
    onJumpTodayOrMonth: () -> Unit,
    onSelectBarKey: (String) -> Unit,
    onToggleModuleFilter: (ActivityModuleKey) -> Unit,
    onOpenModule: (HubModule) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Hero Summary & Period Selector Card (Unified Idolmart Royal Blue)
        MonitoringHeroCard(
            state = state,
            onSelectPeriod = onSelectPeriod,
            onShiftPeriod = onShiftPeriod,
            onJumpTodayOrMonth = onJumpTodayOrMonth,
            onRefresh = onRefresh
        )

        // 2. Interactive Trend Bar Chart (7 Hari Terakhir / 6 Bulan Terakhir)
        TrendBarChartCard(
            period = state.period,
            points = state.chartPoints,
            onSelectBarKey = onSelectBarKey
        )

        // 3. Per-Module Input Breakdown Card (Unified Royal Blue icons & progress)
        ModuleBreakdownCard(
            period = state.period,
            periodTitle = state.periodTitle,
            breakdown = state.moduleBreakdown,
            selectedFilter = state.selectedModuleFilter,
            onToggleFilter = onToggleModuleFilter,
            onOpenModule = onOpenModule
        )

        // 4. Unified Recent Activity Feed for Selected Period
        RecentActivitiesCard(
            state = state,
            onClearFilter = { state.selectedModuleFilter?.let(onToggleModuleFilter) },
            onOpenModule = onOpenModule,
            onRefresh = onRefresh
        )
    }
}

@Composable
private fun MonitoringHeroCard(
    state: DashboardMonitoringState,
    onSelectPeriod: (MonitoringPeriod) -> Unit,
    onShiftPeriod: (Int) -> Unit,
    onJumpTodayOrMonth: () -> Unit,
    onRefresh: () -> Unit
) {
    val spec = LocalHubViewportSpec.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_monitoring_hero"),
        shape = RoundedCornerShape(if (spec.isCompactPda) 16.dp else 20.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = HubRoyalBlue)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(HubRoyalBlue, Color(0xFF143FA6), HubRoyalBlueDark)
                    )
                )
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF60A5FA).copy(alpha = 0.25f), Color.Transparent),
                            center = Offset(size.width * 0.9f, size.height * 0.14f),
                            radius = size.width * 0.55f
                        ),
                        radius = size.width * 0.55f,
                        center = Offset(size.width * 0.9f, size.height * 0.14f)
                    )
                }
                .padding(spec.cardPadding)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spec.itemSpacing)) {
                // Top Row: Title + Live Sync Status Pill + Refresh Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.BarChart,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Monitoring Kegiatan Input",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF34D399))
                                )
                                Text(
                                    text = state.lastSyncText,
                                    fontSize = 11.sp,
                                    color = Color(0xFFDBEAFE),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        IconButton(
                            onClick = onRefresh,
                            enabled = !state.isRefreshing,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("btn_refresh_monitoring")
                        ) {
                            if (state.isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Sinkronkan Data Monitoring",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Period Toggle: Harian vs Bulanan (Crisp White Active Pill)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0D2E7E).copy(alpha = 0.65f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MonitoringPeriod.values().forEach { period ->
                        val selected = state.period == period
                        val bgColor by animateColorAsState(
                            targetValue = if (selected) Color.White else Color.Transparent,
                            label = "period_tab_bg"
                        )
                        val textColor by animateColorAsState(
                            targetValue = if (selected) HubRoyalBlue else Color.White.copy(alpha = 0.88f),
                            label = "period_tab_text"
                        )
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .minActionHeight()
                                .clip(RoundedCornerShape(9.dp))
                                .background(bgColor)
                                .clickable { onSelectPeriod(period) }
                                .testTag("tab_monitoring_${period.name.lowercase()}"),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (period == MonitoringPeriod.HARIAN) Icons.Default.Today else Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = textColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = period.label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                        }
                    }
                }

                // Period Date/Month Navigator
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0D2E7E).copy(alpha = 0.45f))
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onShiftPeriod(-1) },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("btn_prev_period")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Periode Sebelumnya",
                            tint = Color.White
                        )
                    }

                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = Color(0xFFBFDBFE),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = state.periodTitle,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!state.isCurrentPeriod) {
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier.clickable { onJumpTodayOrMonth() }
                            ) {
                                Text(
                                    text = if (state.period == MonitoringPeriod.HARIAN) "Hari Ini" else "Bulan Ini",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = { onShiftPeriod(1) },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("btn_next_period")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Periode Berikutnya",
                            tint = Color.White
                        )
                    }
                }

                // KPI Summary Tiles (1 col on <=360dp narrow PDA, 2-col grid on >=361dp)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HubResponsivePair(
                        horizontalSpacing = 8.dp,
                        verticalSpacing = 8.dp,
                        first = { mod ->
                            HeroKpiTile(
                                title = "Total Input",
                                value = state.totalInputs.toString(),
                                subtitle = formatDeltaText(state.deltaVsPrevious, state.period),
                                accentColor = if (state.deltaVsPrevious >= 0) Color(0xFF6EE7B7) else Color(0xFFFCA5A5),
                                showTrendIcon = state.deltaVsPrevious != 0,
                                isTrendUp = state.deltaVsPrevious > 0,
                                modifier = mod
                            )
                        },
                        second = { mod ->
                            HeroKpiTile(
                                title = "Toko Aktif",
                                value = state.uniqueStoresCount.toString(),
                                subtitle = "Toko terinput",
                                accentColor = Color(0xFFBFDBFE),
                                modifier = mod
                            )
                        }
                    )

                    HeroKpiTile(
                        title = if (state.period == MonitoringPeriod.HARIAN) "Bulan Ini" else "Hari Ini",
                        value = if (state.period == MonitoringPeriod.HARIAN) {
                            state.thisMonthTotalInputs.toString()
                        } else {
                            state.todayTotalInputs.toString()
                        },
                        subtitle = "Total seluruh waktu: ${state.allTimeTotalInputs}",
                        accentColor = Color(0xFFDBEAFE),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Offline Pending Sync Banner (shown only if unsynced local drafts exist)
                if (state.pendingSyncTotal > 0) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF59E0B).copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, Color(0xFFFDE68A).copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudOff,
                                contentDescription = null,
                                tint = Color(0xFFFEF3C7),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${state.pendingSyncTotal} draft lokal belum tersinkron ke Sheets (otomatis sinkron saat online).",
                                fontSize = 11.sp,
                                color = Color(0xFFFEF3C7),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroKpiTile(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    showTrendIcon: Boolean = false,
    isTrendUp: Boolean = true,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                fontSize = 10.5.sp,
                color = Color(0xFFDBEAFE),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontSize = 23.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showTrendIcon) {
                    Icon(
                        imageVector = if (isTrendUp) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                }
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = accentColor,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TrendBarChartCard(
    period: MonitoringPeriod,
    points: List<ChartBarPoint>,
    onSelectBarKey: (String) -> Unit
) {
    val palette = hubAdaptivePalette()
    val spec = LocalHubViewportSpec.current
    val maxVal = (points.maxOfOrNull { it.count } ?: 0).coerceAtLeast(1)
    val totalWindow = points.sumOf { it.count }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_monitoring_chart"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(spec.cardPadding)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (period == MonitoringPeriod.HARIAN) "Tren Input 7 Hari Terakhir" else "Tren Input 6 Bulan Terakhir",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.inkPrimary
                    )
                    Text(
                        text = "Ketuk batang grafik untuk filter periode",
                        fontSize = 11.sp,
                        color = palette.inkMuted
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.accentSoftBg
                ) {
                    Text(
                        text = "$totalWindow Dok",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                points.forEach { bar ->
                    val targetFraction = if (bar.count == 0) 0.06f else (bar.count.toFloat() / maxVal.toFloat()).coerceIn(0.16f, 1f)
                    val animatedFraction by animateFloatAsState(
                        targetValue = targetFraction,
                        animationSpec = tween(durationMillis = 280),
                        label = "bar_height_${bar.key}"
                    )
                    val barColor = when {
                        bar.isSelected -> palette.accentButton
                        bar.count > 0 -> palette.barActiveLight
                        else -> palette.barEmpty
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (bar.isSelected) palette.accentSoftBg else Color.Transparent)
                            .clickable { onSelectBarKey(bar.key) }
                            .padding(vertical = 4.dp, horizontal = 2.dp)
                            .testTag("chart_bar_${bar.key}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = bar.count.toString(),
                            fontSize = 11.sp,
                            fontWeight = if (bar.isSelected || bar.count > 0) FontWeight.Bold else FontWeight.Normal,
                            color = if (bar.isSelected) palette.accent else palette.inkMuted
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(if (period == MonitoringPeriod.HARIAN) 24.dp else 28.dp)
                                    .fillMaxHeight(animatedFraction)
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                    .background(barColor)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = bar.label,
                            fontSize = 11.sp,
                            fontWeight = if (bar.isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (bar.isSelected) palette.accent else palette.inkPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = bar.subLabel,
                            fontSize = 9.5.sp,
                            color = if (bar.isSelected) palette.accent else palette.inkMuted,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleBreakdownCard(
    period: MonitoringPeriod,
    periodTitle: String,
    breakdown: List<ModuleSummaryStat>,
    selectedFilter: ActivityModuleKey?,
    onToggleFilter: (ActivityModuleKey) -> Unit,
    onOpenModule: (HubModule) -> Unit
) {
    val palette = hubAdaptivePalette()
    val spec = LocalHubViewportSpec.current
    val visibleBreakdown = breakdown.filter { it.module != ActivityModuleKey.MONITORING_PI }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_monitoring_breakdown"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(spec.cardPadding)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Rekap Per Menu",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.inkPrimary
                    )
                    Text(
                        text = "${visibleBreakdown.size} Modul Operasional • $periodTitle",
                        fontSize = 11.sp,
                        color = palette.inkMuted
                    )
                }
                if (selectedFilter != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.statusErrorBg,
                        modifier = Modifier.clickable { onToggleFilter(selectedFilter) }
                    ) {
                        Text(
                            text = "Reset Filter",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.statusErrorText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                visibleBreakdown.forEach { stat ->
                    val isSelected = selectedFilter == stat.module
                    val animatedProgress by animateFloatAsState(
                        targetValue = stat.shareRatio.coerceIn(0f, 1f),
                        animationSpec = tween(durationMillis = 280),
                        label = "progress_${stat.module.name}"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) palette.accentSoftBg else palette.surfaceSubtle)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) palette.accent else palette.border,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onToggleFilter(stat.module) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("breakdown_row_${stat.module.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Uniform Royal Blue Icon Container (Cohesive Stitch Style)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) palette.accentButton else palette.accentContainer,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = stat.module.hubModule.selectedIcon,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else palette.accent,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stat.module.title,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${stat.count} Dok / ${stat.uniqueStores} Toko",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (stat.count > 0) palette.accent else palette.inkMuted
                                )
                            }

                            Spacer(Modifier.height(6.dp))

                            // Clean Unified Royal Blue Progress Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(palette.accentContainer)
                            ) {
                                if (stat.count > 0) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(animatedProgress.coerceAtLeast(0.08f))
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(palette.accentButton)
                                    )
                                }
                            }

                            if (stat.pendingCount > 0) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${stat.pendingCount} draft lokal menunggu sinkron",
                                    fontSize = 10.sp,
                                    color = palette.statusWarningText,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(Modifier.width(4.dp))

                        IconButton(
                            onClick = { onOpenModule(stat.module.hubModule) },
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("btn_open_${stat.module.name.lowercase()}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Buka ${stat.module.title}",
                                tint = palette.accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentActivitiesCard(
    state: DashboardMonitoringState,
    onClearFilter: () -> Unit,
    onOpenModule: (HubModule) -> Unit,
    onRefresh: () -> Unit
) {
    val palette = hubAdaptivePalette()
    val spec = LocalHubViewportSpec.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_monitoring_recent"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(spec.cardPadding)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Column {
                        Text(
                            text = if (state.selectedModuleFilter != null) {
                                "Aktivitas ${state.selectedModuleFilter.title}"
                            } else {
                                "Aktivitas Terbaru"
                            },
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.inkPrimary
                        )
                        Text(
                            text = state.periodTitle,
                            fontSize = 11.sp,
                            color = palette.inkMuted
                        )
                    }
                }

                if (state.selectedModuleFilter != null) {
                    TextButton(onClick = onClearFilter) {
                        Text("Semua", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            if (state.recentActivities.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.surfaceSubtle)
                        .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                        .padding(vertical = 22.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Store,
                        contentDescription = null,
                        tint = palette.inkMuted,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Belum ada aktivitas input pada periode ini",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.inkPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Ketuk batang tanggal/bulan lain di grafik atau muat ulang dari Google Sheets.",
                        fontSize = 11.sp,
                        color = palette.inkMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    TextButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.accent)
                        Spacer(Modifier.width(4.dp))
                        Text("Muat Ulang Sheets", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.recentActivities.forEach { item ->
                        val isMinus = item.summaryMetric.contains("-Rp") || item.summaryMetric.contains(" -")
                        val isPlus = item.summaryMetric.contains("+Rp") || item.summaryMetric.contains(" +")
                        val metricBg = when {
                            isMinus -> palette.statusErrorBg
                            isPlus -> palette.statusSuccessBg
                            else -> palette.accentSoftBg
                        }
                        val metricColor = when {
                            isMinus -> palette.statusErrorText
                            isPlus -> palette.statusSuccessText
                            else -> palette.accent
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenModule(item.module.hubModule) },
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surfaceSubtle,
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Top row: Penanda Toko Berwarna + Sync status pill
                                StoreNameBanner(
                                    storeName = item.storeName,
                                    compact = true,
                                    trailingContent = {
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = if (item.isPendingSync) palette.statusWarningBg else palette.statusSuccessBg
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(if (item.isPendingSync) palette.statusWarningText else palette.statusSuccessText)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = if (item.isPendingSync) "Lokal Draft" else "Tersinkron",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (item.isPendingSync) palette.statusWarningText else palette.statusSuccessText
                                                )
                                            }
                                        }
                                    }
                                )

                                // Bottom row: Module + Date on left, Metric pill on right
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.module.title,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.inkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.displayDate,
                                            fontSize = 10.5.sp,
                                            color = palette.inkMuted
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = metricBg
                                    ) {
                                        Text(
                                            text = item.summaryMetric,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = metricColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
}

private fun formatDeltaText(delta: Int, period: MonitoringPeriod): String {
    val ref = if (period == MonitoringPeriod.HARIAN) "kemarin" else "bln lalu"
    return when {
        delta > 0 -> "+$delta vs $ref"
        delta < 0 -> "$delta vs $ref"
        else -> "Sama dgn $ref"
    }
}
