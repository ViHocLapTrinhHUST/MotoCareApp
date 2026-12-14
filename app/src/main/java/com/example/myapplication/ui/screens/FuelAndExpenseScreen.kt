package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.local.entity.FuelLogEntity
import com.example.myapplication.data.local.entity.ServiceRecordEntity
import com.example.myapplication.ui.components.MonthlySpendChart
import com.example.myapplication.ui.components.SectionHeader
import com.example.myapplication.ui.components.SegmentedSwitch
import com.example.myapplication.ui.components.WorkshopCard
import com.example.myapplication.ui.theme.MotoTextStyles
import com.example.myapplication.ui.theme.MotoTheme
import com.example.myapplication.ui.viewmodel.FuelLogUiItem
import com.example.myapplication.ui.viewmodel.MotoCareUiState
import com.example.myapplication.util.Formatters

@Composable
fun FuelAndExpenseScreen(
    state: MotoCareUiState,
    onAddFuelClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onDeleteFuelLog: (FuelLogEntity) -> Unit,
    onDeleteServiceRecord: (ServiceRecordEntity) -> Unit
) {
    val c = MotoTheme.colors
    val bike = state.selectedBike ?: return
    var subTab by rememberSaveable { mutableIntStateOf(0) }
    val totalAllTime = state.categoryBreakdown.sumOf { it.amountVnd }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SỔ XĂNG & CHI PHÍ",
                        style = MaterialTheme.typography.labelMedium,
                        color = c.redline
                    )
                    Text(
                        text = bike.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = c.inkPrimary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    SmallActionButton(
                        text = "+ Xăng",
                        primary = true,
                        onClick = onAddFuelClick
                    )
                    SmallActionButton(
                        text = "+ Chi",
                        primary = false,
                        onClick = onAddExpenseClick
                    )
                }
            }
        }

        // Fuel consumption KPI strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricStripCard(
                    label = "TIÊU HAO TB",
                    value = state.averageKmPerLiter?.let { "${Formatters.formatDecimal1(it)} km/L" } ?: "-- km/L",
                    sub = state.averageKmPerLiter?.let {
                        val lPer100 = 100.0 / it
                        "${Formatters.formatDecimal2(lPer100)} L/100km"
                    } ?: "Ghi >=2 lần đổ",
                    valueColor = c.steelBlue,
                    modifier = Modifier.weight(1f)
                )
                MetricStripCard(
                    label = "CHI PHÍ XĂNG",
                    value = state.averageVndPerKm?.let { "${Formatters.formatNumber(it.toInt())}đ/km" } ?: "-- đ/km",
                    sub = "Tháng này: ${Formatters.formatVndCompact(state.currentMonthFuelVnd)}",
                    valueColor = c.inkPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 6-month chart
        item {
            WorkshopCard {
                SectionHeader(title = "Biểu đồ chi phí 6 tháng gần nhất")
                Spacer(Modifier.height(8.dp))
                MonthlySpendChart(points = state.monthlyChartPoints)
            }
        }

        // Category breakdown horizontal bars
        if (state.categoryBreakdown.isNotEmpty()) {
            item {
                WorkshopCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PHÂN BỔ TỔNG CHI",
                            style = MaterialTheme.typography.labelMedium,
                            color = c.inkMuted
                        )
                        Text(
                            text = Formatters.formatVnd(totalAllTime),
                            style = MotoTextStyles.monoMedium,
                            color = c.inkPrimary
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    state.categoryBreakdown.forEach { cat ->
                        val fraction = if (totalAllTime > 0) {
                            (cat.amountVnd.toFloat() / totalAllTime.toFloat()).coerceIn(0.03f, 1f)
                        } else 0f
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.inkSecondary
                                )
                                Text(
                                    text = "${Formatters.formatVnd(cat.amountVnd)} (${(fraction * 100).toInt()}%)",
                                    style = MotoTextStyles.monoSmall,
                                    color = c.inkPrimary
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .background(c.recessed, RoundedCornerShape(2.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction)
                                        .height(6.dp)
                                        .background(
                                            if (cat.isFuel) c.steelBlue else c.redline,
                                            RoundedCornerShape(2.dp)
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Toggle between Fuel logbook & Other expenses
        item {
            SegmentedSwitch(
                options = listOf(
                    "Sổ đổ xăng (${state.fuelLogItems.size})",
                    "Sửa & chi khác (${state.serviceRecords.size})"
                ),
                selectedIndex = subTab,
                onSelect = { subTab = it }
            )
        }

        if (subTab == 0) {
            if (state.fuelLogItems.isEmpty()) {
                item {
                    WorkshopCard(onClick = onAddFuelClick) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocalGasStation,
                                contentDescription = null,
                                tint = c.steelBlue
                            )
                            Column {
                                Text(
                                    text = "Chưa có lần đổ xăng nào",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = c.inkPrimary
                                )
                                Text(
                                    text = "Ghi số lít, số tiền và số km để tự động tính km/L.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.inkSecondary
                                )
                            }
                        }
                    }
                }
            } else {
                items(state.fuelLogItems, key = { it.log.id }) { item ->
                    FuelLogRowCard(
                        item = item,
                        onDelete = { onDeleteFuelLog(item.log) }
                    )
                }
            }
        } else {
            if (state.serviceRecords.isEmpty()) {
                item {
                    WorkshopCard(onClick = onAddExpenseClick) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Receipt,
                                contentDescription = null,
                                tint = c.redline
                            )
                            Column {
                                Text(
                                    text = "Chưa có khoản chi sửa chữa / rửa xe / gửi xe",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = c.inkPrimary
                                )
                                Text(
                                    text = "Bấm \"+ Chi\" để ghi nhanh mọi chi phí vận hành xe.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.inkSecondary
                                )
                            }
                        }
                    }
                }
            } else {
                items(state.serviceRecords, key = { it.id }) { rec ->
                    WorkshopCard(padding = PaddingValues(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${rec.category.labelVi.uppercase()} · ${Formatters.formatDate(rec.date)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.inkMuted
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = rec.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = c.inkPrimary
                                )
                                if (rec.shopName.isNotBlank()) {
                                    Text(
                                        text = rec.shopName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.inkSecondary
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = Formatters.formatVnd(rec.totalCostVnd),
                                    style = MotoTextStyles.monoMedium,
                                    color = c.inkPrimary
                                )
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Xóa",
                                    tint = c.inkMuted,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { onDeleteServiceRecord(rec) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallActionButton(
    text: String,
    primary: Boolean,
    onClick: () -> Unit
) {
    val c = MotoTheme.colors
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (primary) c.redline else c.card)
            .border(1.dp, if (primary) c.redline else c.borderStrong, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (primary) Color.White else c.inkPrimary
        )
    }
}

@Composable
private fun MetricStripCard(
    label: String,
    value: String,
    sub: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val c = MotoTheme.colors
    Column(
        modifier = modifier
            .background(c.card, RoundedCornerShape(8.dp))
            .border(1.dp, c.border, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = c.inkMuted)
        Spacer(Modifier.height(4.dp))
        Text(text = value, style = MotoTextStyles.monoLarge, color = valueColor)
        Spacer(Modifier.height(2.dp))
        Text(text = sub, style = MaterialTheme.typography.bodySmall, color = c.inkSecondary)
    }
}

@Composable
private fun FuelLogRowCard(
    item: FuelLogUiItem,
    onDelete: () -> Unit
) {
    val c = MotoTheme.colors
    val log = item.log
    WorkshopCard(padding = PaddingValues(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = Formatters.formatDate(log.date),
                        style = MotoTextStyles.monoSmall,
                        color = c.inkMuted
                    )
                    Text(
                        text = "· ${Formatters.formatKm(log.odoKm)}",
                        style = MotoTextStyles.monoSmall,
                        color = c.inkPrimary
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${Formatters.formatDecimal2(log.liters)} L × ${Formatters.formatVnd(log.pricePerLiterVnd)}/L",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.inkSecondary
                )
                if (log.stationName.isNotBlank()) {
                    Text(
                        text = log.stationName,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.inkMuted
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = Formatters.formatVnd(log.totalCostVnd),
                    style = MotoTextStyles.monoMedium,
                    color = c.inkPrimary
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item.kmPerLiter?.let { kpl ->
                        Text(
                            text = "${Formatters.formatDecimal1(kpl)} km/L",
                            style = MotoTextStyles.monoSmall,
                            color = c.steelBlue,
                            modifier = Modifier
                                .background(c.recessed, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Xóa lần đổ xăng",
                        tint = c.inkMuted,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable(onClick = onDelete)
                    )
                }
            }
        }
    }
}
