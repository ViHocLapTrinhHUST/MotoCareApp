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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.LocalParking
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.myapplication.data.local.entity.MaintenanceItemEntity
import com.example.myapplication.ui.components.LicensePlateBadge
import com.example.myapplication.ui.components.OdometerCluster
import com.example.myapplication.ui.components.SectionHeader
import com.example.myapplication.ui.components.SegmentedWearGauge
import com.example.myapplication.ui.components.StatusTag
import com.example.myapplication.ui.components.WorkshopCard
import com.example.myapplication.ui.theme.MotoTextStyles
import com.example.myapplication.ui.theme.MotoTheme
import com.example.myapplication.ui.viewmodel.MotoCareUiState
import com.example.myapplication.util.Formatters
import com.example.myapplication.util.HealthStatus
import com.example.myapplication.util.MaintenanceComputedState

@Composable
fun GarageScreen(
    state: MotoCareUiState,
    onSelectBike: (Long) -> Unit,
    onAddBikeClick: () -> Unit,
    onQuickAddKm: (Int) -> Unit,
    onEditOdoClick: () -> Unit,
    onLogServiceClick: () -> Unit,
    onLogFuelClick: () -> Unit,
    onParkingSpotClick: () -> Unit,
    onOpenAllMaintenance: () -> Unit,
    onOpenCosts: () -> Unit,
    onOpenDocs: () -> Unit,
    onQuickCompleteItem: (MaintenanceItemEntity) -> Unit
) {
    val c = MotoTheme.colors
    val bike = state.selectedBike ?: return

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Compact multi-bike switcher strip (zero "Hello!" fluff)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    items(state.bikes, key = { it.id }) { item ->
                        val active = item.id == bike.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) c.inkPrimary else c.card)
                                .border(
                                    1.dp,
                                    if (active) c.inkPrimary else c.border,
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { onSelectBike(item.id) }
                                .padding(horizontal = 11.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) c.canvas else c.inkSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(c.card)
                        .border(1.dp, c.borderStrong, RoundedCornerShape(6.dp))
                        .clickable(onClick = onAddBikeClick)
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Thêm xe",
                            tint = c.inkPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Xe",
                            style = MaterialTheme.typography.labelLarge,
                            color = c.inkPrimary
                        )
                    }
                }
            }
        }

        // Bike identity plate + technical spec card
        item {
            WorkshopCard(padding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(c.recessed)
                            .border(1.dp, c.border, RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!bike.photoUri.isNullOrBlank()) {
                            AsyncImage(
                                model = bike.photoUri,
                                contentDescription = bike.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.TwoWheeler,
                                contentDescription = null,
                                tint = c.inkSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bike.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = c.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "${bike.brand} ${bike.model} · ${bike.year} · ${bike.vehicleType.labelVi}",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(7.dp))
                        LicensePlateBadge(plateNumber = bike.plateNumber)
                    }
                }

                Spacer(Modifier.height(12.dp))
                OdometerCluster(
                    currentOdoKm = bike.currentOdoKm,
                    onQuickAddKm = onQuickAddKm,
                    onEditOdoClick = onEditOdoClick
                )
            }
        }

        // 3 tactile action keys (big touch targets for outdoor/gloved taps)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionKey(
                    label = "Ghi bảo dưỡng",
                    icon = Icons.Outlined.Build,
                    accent = true,
                    onClick = onLogServiceClick,
                    modifier = Modifier.weight(1f)
                )
                QuickActionKey(
                    label = "Đổ xăng",
                    icon = Icons.Outlined.LocalGasStation,
                    accent = false,
                    onClick = onLogFuelClick,
                    modifier = Modifier.weight(1f)
                )
                QuickActionKey(
                    label = "Vị trí gửi",
                    icon = Icons.Outlined.LocalParking,
                    accent = false,
                    onClick = onParkingSpotClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Expiring document alert bar (only shown if any doc expires soon or is expired)
        val urgentDocs = state.documents.filter { it.status != HealthStatus.GOOD }
        if (urgentDocs.isNotEmpty()) {
            item {
                val firstDoc = urgentDocs.first()
                val isOverdue = firstDoc.status == HealthStatus.OVERDUE
                WorkshopCard(
                    backgroundColor = if (isOverdue) c.redlineTint else c.amberTint,
                    borderColor = if (isOverdue) c.redline.copy(alpha = 0.5f) else c.amber.copy(alpha = 0.5f),
                    padding = PaddingValues(12.dp),
                    onClick = onOpenDocs
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = if (isOverdue) c.redline else c.amber,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = firstDoc.doc.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = c.inkPrimary
                            )
                            val daysText = when {
                                (firstDoc.daysLeft ?: 0) < 0 -> "Đã hết hạn ${-(firstDoc.daysLeft ?: 0)} ngày"
                                firstDoc.daysLeft == 0 -> "Hết hạn hôm nay"
                                else -> "Còn ${firstDoc.daysLeft} ngày hết hạn (${firstDoc.doc.expiryDate?.let { Formatters.formatDate(it) } ?: ""})"
                            }
                            Text(
                                text = daysText,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isOverdue) c.redline else c.amber
                            )
                        }
                        Text(
                            text = "Xem",
                            style = MaterialTheme.typography.labelLarge,
                            color = c.inkPrimary
                        )
                    }
                }
            }
        }

        // Maintenance wear gauges (top 4 most urgent items)
        item {
            SectionHeader(
                title = "Mức hao mòn cần theo dõi",
                actionText = "Tất cả (${state.maintenanceStates.size})",
                onActionClick = onOpenAllMaintenance
            )
        }

        val topItems = state.maintenanceStates.take(4)
        if (topItems.isEmpty()) {
            item {
                WorkshopCard {
                    Text(
                        text = "Chưa có hạng mục bảo dưỡng nào đang bật.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.inkSecondary
                    )
                }
            }
        } else {
            items(topItems, key = { it.item.id }) { itemState ->
                MaintenanceGaugeCompactCard(
                    state = itemState,
                    onQuickComplete = { onQuickCompleteItem(itemState.item) }
                )
            }
        }

        // Monthly spend + fuel efficiency strip
        item {
            SectionHeader(
                title = "Tháng này & tiêu hao",
                actionText = "Chi tiết",
                onActionClick = onOpenCosts
            )
        }
        item {
            WorkshopCard(onClick = onOpenCosts) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TỔNG CHI THÁNG NÀY",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.inkMuted
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = Formatters.formatVnd(state.currentMonthTotalVnd),
                            style = MotoTextStyles.monoLarge,
                            color = c.inkPrimary
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Xăng ${Formatters.formatVndCompact(state.currentMonthFuelVnd)} · Sửa ${Formatters.formatVndCompact(state.currentMonthServiceVnd)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.inkSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(52.dp)
                            .background(c.border)
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(0.75f)) {
                        Text(
                            text = "MỨC HAO XĂNG",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.inkMuted
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = state.averageKmPerLiter?.let { "${Formatters.formatDecimal1(it)} km/L" } ?: "-- km/L",
                            style = MotoTextStyles.monoLarge,
                            color = c.steelBlue
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = state.averageVndPerKm?.let { "~${Formatters.formatNumber(it.toInt())}đ/km" } ?: "Cần >=2 lần đổ",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.inkSecondary
                        )
                    }
                }
            }
        }

        // Saved parking spot card if present
        state.parkingSpot?.let { spot ->
            item {
                SectionHeader(
                    title = "Vị trí gửi xe đã lưu",
                    actionText = "Đổi vị trí",
                    onActionClick = onParkingSpotClick
                )
            }
            item {
                WorkshopCard(onClick = onParkingSpotClick) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocalParking,
                            contentDescription = null,
                            tint = c.steelBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            if (spot.floorOrSlot.isNotBlank()) {
                                Text(
                                    text = spot.floorOrSlot,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = c.inkPrimary
                                )
                            }
                            Text(
                                text = spot.locationNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.inkSecondary
                            )
                            Text(
                                text = "Lưu lúc ${Formatters.formatDateTime(spot.savedAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.inkMuted
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun QuickActionKey(
    label: String,
    icon: ImageVector,
    accent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MotoTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (accent) c.redline else c.card)
            .border(
                1.dp,
                if (accent) c.redline else c.border,
                RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (accent) androidx.compose.ui.graphics.Color.White else c.inkPrimary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (accent) androidx.compose.ui.graphics.Color.White else c.inkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MaintenanceGaugeCompactCard(
    state: MaintenanceComputedState,
    onQuickComplete: () -> Unit
) {
    val c = MotoTheme.colors
    val statusText = when {
        state.remainingKm != null && state.remainingKm <= 0 -> "Quá ${Formatters.formatKm(-state.remainingKm)}"
        state.remainingDays != null && state.remainingDays <= 0 -> "Quá ${-state.remainingDays} ngày"
        state.remainingKm != null -> "Còn ${Formatters.formatKm(state.remainingKm)}"
        state.remainingDays != null -> "Còn ${state.remainingDays} ngày"
        else -> "Đang theo dõi"
    }

    WorkshopCard(
        borderColor = when (state.status) {
            HealthStatus.OVERDUE -> c.redline.copy(alpha = 0.55f)
            HealthStatus.DUE_SOON -> c.amber.copy(alpha = 0.5f)
            HealthStatus.GOOD -> c.border
        },
        padding = PaddingValues(13.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = state.item.name,
                style = MaterialTheme.typography.titleMedium,
                color = c.inkPrimary,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.width(8.dp))
            StatusTag(text = statusText, status = state.status)
        }

        Spacer(Modifier.height(9.dp))
        SegmentedWearGauge(wearRatio = state.wearRatio, status = state.status)
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val subText = buildString {
                append("Lần cuối: ${Formatters.formatKm(state.item.lastDoneKm)}")
                state.item.intervalKm?.let { append(" · Chu kỳ ${Formatters.formatKm(it)}") }
            }
            Text(
                text = subText,
                style = MaterialTheme.typography.bodySmall,
                color = c.inkMuted,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (state.status != HealthStatus.GOOD) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(c.recessed)
                        .border(1.dp, c.borderStrong, RoundedCornerShape(4.dp))
                        .clickable(onClick = onQuickComplete)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = "Đã làm",
                        tint = c.sage,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Đã làm",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.inkPrimary
                    )
                }
            }
        }
    }
}
