package com.example.myapplication.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MotoTextStyles
import com.example.myapplication.ui.theme.MotoTheme
import com.example.myapplication.util.Formatters
import com.example.myapplication.util.HealthStatus
import kotlin.math.roundToInt

enum class AppTab(val label: String, val icon: ImageVector) {
    GARAGE("XƯỞNG", Icons.Outlined.TwoWheeler),
    MAINTENANCE("BẢO DƯỠNG", Icons.Outlined.Build),
    FUEL_COST("XĂNG & CHI", Icons.Outlined.LocalGasStation),
    DOCS_TOOLS("GIẤY TỜ", Icons.Outlined.Description)
}

@Composable
fun WorkshopCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(14.dp),
    borderColor: Color = MotoTheme.colors.border,
    backgroundColor: Color = MotoTheme.colors.card,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(8.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MotoTheme.colors.inkMuted
        )
        if (actionText != null && onActionClick != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge,
                color = MotoTheme.colors.redline,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun LicensePlateBadge(
    plateNumber: String,
    modifier: Modifier = Modifier
) {
    val c = MotoTheme.colors
    val cleaned = plateNumber.ifBlank { "CHƯA CÓ BIỂN" }.uppercase()
    Box(
        modifier = modifier
            .background(c.plateBg, RoundedCornerShape(4.dp))
            .border(1.5.dp, c.plateInk, RoundedCornerShape(4.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = cleaned,
            style = MotoTextStyles.plate,
            color = c.plateInk,
            maxLines = 1
        )
    }
}

@Composable
fun StatusTag(
    text: String,
    status: HealthStatus,
    modifier: Modifier = Modifier
) {
    val c = MotoTheme.colors
    val (bg, fg) = when (status) {
        HealthStatus.GOOD -> c.sageTint to c.sage
        HealthStatus.DUE_SOON -> c.amberTint to c.amber
        HealthStatus.OVERDUE -> c.redlineTint to c.redline
    }
    Box(
        modifier = modifier
            .background(bg, RoundedCornerShape(4.dp))
            .border(1.dp, fg.copy(alpha = 0.35f), RoundedCornerShape(4.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1
        )
    }
}

/**
 * Recessed mechanical motorcycle LCD odometer cluster with quick trip bump keys.
 */
@Composable
fun OdometerCluster(
    currentOdoKm: Int,
    onQuickAddKm: (Int) -> Unit,
    onEditOdoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MotoTheme.colors
    val padded = currentOdoKm.coerceAtLeast(0).toString().padStart(6, '0')
    val grouped = padded.reversed().chunked(3).joinToString(" ").reversed()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(c.clusterBg, RoundedCornerShape(8.dp))
            .border(1.dp, c.borderStrong.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "CÔNG-TƠ-MÉT (ODO)",
                style = MaterialTheme.typography.labelSmall,
                color = c.clusterMuted
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(c.clusterSurface)
                    .border(1.dp, c.clusterMuted.copy(alpha = 0.35f), RoundedCornerShape(4.dp))
                    .clickable(onClick = onEditOdoClick)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Nhập số km",
                    tint = c.clusterText,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Nhập số km",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.clusterText
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Recessed LCD readout
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.clusterSurface, RoundedCornerShape(6.dp))
                .clickable(onClick = onEditOdoClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = grouped,
                style = MotoTextStyles.odometerDigits,
                color = c.clusterText,
                maxLines = 1
            )
            Text(
                text = "KM",
                style = MotoTextStyles.monoMedium,
                color = c.clusterAccent,
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }

        Spacer(Modifier.height(10.dp))

        // Tactile quick-increment keys for fast outdoor update
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(10, 50, 100).forEach { step ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(5.dp))
                        .background(c.clusterSurface)
                        .border(1.dp, c.clusterMuted.copy(alpha = 0.3f), RoundedCornerShape(5.dp))
                        .clickable { onQuickAddKm(step) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+$step km",
                        style = MotoTextStyles.monoSmall,
                        color = c.clusterText
                    )
                }
            }
        }
    }
}

/**
 * 14-segment mechanical tick bar inspired by motorcycle LCD instrument gauges.
 * [wearRatio] = 0f (fresh) -> 1f (due) -> >1f (overdue).
 */
@Composable
fun SegmentedWearGauge(
    wearRatio: Float,
    status: HealthStatus,
    modifier: Modifier = Modifier,
    segments: Int = 14,
    barHeight: Dp = 8.dp
) {
    val c = MotoTheme.colors
    val activeColor = when (status) {
        HealthStatus.GOOD -> c.sage
        HealthStatus.DUE_SOON -> c.amber
        HealthStatus.OVERDUE -> c.redline
    }
    val emptyColor = c.recessed
    val filledSegments = (wearRatio.coerceIn(0f, 1f) * segments).roundToInt().coerceIn(
        if (wearRatio > 0.02f) 1 else 0,
        segments
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
    ) {
        val gap = 3.dp.toPx()
        val segWidth = (size.width - gap * (segments - 1)) / segments
        for (i in 0 until segments) {
            val left = i * (segWidth + gap)
            drawRoundRect(
                color = if (i < filledSegments) activeColor else emptyColor,
                topLeft = Offset(left, 0f),
                size = Size(segWidth, size.height),
                cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
            )
        }
    }
}

@Composable
fun SegmentedSwitch(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MotoTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(c.recessed, RoundedCornerShape(7.dp))
            .border(1.dp, c.border, RoundedCornerShape(7.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(5.dp))
                    .background(if (selected) c.card else Color.Transparent)
                    .then(
                        if (selected) Modifier.border(1.dp, c.border, RoundedCornerShape(5.dp))
                        else Modifier
                    )
                    .clickable { onSelect(index) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) c.inkPrimary else c.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

data class MonthlyChartPoint(
    val label: String,
    val fuelVnd: Long,
    val serviceVnd: Long
) {
    val total: Long get() = fuelVnd + serviceVnd
}

@Composable
fun MonthlySpendChart(
    points: List<MonthlyChartPoint>,
    modifier: Modifier = Modifier
) {
    val c = MotoTheme.colors
    val maxVal = (points.maxOfOrNull { it.total } ?: 0L).coerceAtLeast(100_000L)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(color = c.redline, label = "Bảo dưỡng & sửa")
            LegendDot(color = c.steelBlue, label = "Đổ xăng")
        }
        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(bottom = 22.dp, top = 16.dp)
            ) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                // Top and mid reference gridlines
                listOf(0f, 0.5f, 1f).forEach { frac ->
                    val y = size.height * frac
                    drawLine(
                        color = c.border,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = if (frac < 1f) dash else null
                    )
                }

                if (points.isNotEmpty()) {
                    val slotWidth = size.width / points.size
                    val barWidth = (slotWidth * 0.46f).coerceAtMost(28.dp.toPx())
                    points.forEachIndexed { idx, pt ->
                        val centerX = idx * slotWidth + slotWidth / 2f
                        val left = centerX - barWidth / 2f

                        val fuelH = (pt.fuelVnd.toFloat() / maxVal.toFloat()) * size.height
                        val serviceH = (pt.serviceVnd.toFloat() / maxVal.toFloat()) * size.height

                        if (pt.fuelVnd > 0) {
                            drawRoundRect(
                                color = c.steelBlue,
                                topLeft = Offset(left, size.height - fuelH),
                                size = Size(barWidth, fuelH),
                                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                            )
                        }
                        if (pt.serviceVnd > 0) {
                            val topY = (size.height - fuelH - serviceH).coerceAtLeast(0f)
                            drawRoundRect(
                                color = c.redline,
                                topLeft = Offset(left, topY),
                                size = Size(barWidth, serviceH),
                                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                            )
                        }
                    }
                }
            }

            // Labels above & below bars
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                points.forEach { pt ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (pt.total > 0) Formatters.formatVndCompact(pt.total) else "0",
                            style = MotoTextStyles.monoSmall.copy(fontSize = 10.sp),
                            color = if (pt.total > 0) c.inkSecondary else c.inkMuted,
                            maxLines = 1
                        )
                        Text(
                            text = pt.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = c.inkMuted,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, RoundedCornerShape(2.dp))
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MotoTheme.colors.inkSecondary
        )
    }
}

@Composable
fun MotoBottomBar(
    currentTab: AppTab,
    urgentCount: Int,
    onSelectTab: (AppTab) -> Unit
) {
    val c = MotoTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.card)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 1.dp, color = c.border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.entries.forEach { tab ->
                val selected = tab == currentTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onSelectTab(tab) },
                    contentAlignment = Alignment.Center
                ) {
                    // Sharp 2.5dp top redline indicator instead of bubbly pill
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth(0.55f)
                                .height(2.5.dp)
                                .background(c.redline)
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (selected) c.inkPrimary else c.inkMuted,
                                modifier = Modifier.size(21.dp)
                            )
                            if (tab == AppTab.MAINTENANCE && urgentCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(7.dp)
                                        .background(c.redline, RoundedCornerShape(4.dp))
                                )
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 9.5.sp
                            ),
                            color = if (selected) c.inkPrimary else c.inkMuted,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
