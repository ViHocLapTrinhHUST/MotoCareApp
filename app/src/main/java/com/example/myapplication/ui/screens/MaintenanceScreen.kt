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
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.myapplication.data.local.entity.MaintenanceItemEntity
import com.example.myapplication.data.local.entity.ServiceRecordEntity
import com.example.myapplication.ui.components.SectionHeader
import com.example.myapplication.ui.components.SegmentedSwitch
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
fun MaintenanceScreen(
    state: MotoCareUiState,
    onAddServiceRecord: () -> Unit,
    onAddMaintenanceItem: () -> Unit,
    onEditMaintenanceItem: (MaintenanceItemEntity) -> Unit,
    onQuickCompleteItem: (MaintenanceItemEntity) -> Unit,
    onDeleteServiceRecord: (ServiceRecordEntity) -> Unit,
    onViewPhoto: (String) -> Unit
) {
    val c = MotoTheme.colors
    val bike = state.selectedBike ?: return
    var subTab by rememberSaveable { mutableIntStateOf(0) }

    val overdueCount = state.maintenanceStates.count { it.status == HealthStatus.OVERDUE }
    val dueSoonCount = state.maintenanceStates.count { it.status == HealthStatus.DUE_SOON }
    val goodCount = state.maintenanceStates.count { it.status == HealthStatus.GOOD }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header + summary counters
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SỔ BẢO DƯỠNG",
                            style = MaterialTheme.typography.labelMedium,
                            color = c.redline
                        )
                        Text(
                            text = "${bike.name} · ${Formatters.formatKm(bike.currentOdoKm)}",
                            style = MaterialTheme.typography.titleLarge,
                            color = c.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 3-column mechanical status strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CounterBox(
                        count = overdueCount,
                        label = "Quá hạn",
                        color = c.redline,
                        modifier = Modifier.weight(1f)
                    )
                    CounterBox(
                        count = dueSoonCount,
                        label = "Sắp đến",
                        color = c.amber,
                        modifier = Modifier.weight(1f)
                    )
                    CounterBox(
                        count = goodCount,
                        label = "Ổn định",
                        color = c.sage,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                SegmentedSwitch(
                    options = listOf(
                        "Lịch hạng mục (${state.maintenanceStates.size})",
                        "Lịch sử (${state.serviceRecords.size})"
                    ),
                    selectedIndex = subTab,
                    onSelect = { subTab = it }
                )
            }

            if (subTab == 0) {
                item {
                    SectionHeader(
                        title = "Chu kỳ theo km & thời gian",
                        actionText = "+ Thêm hạng mục",
                        onActionClick = onAddMaintenanceItem
                    )
                }

                items(state.maintenanceStates, key = { it.item.id }) { computed ->
                    MaintenanceDetailCard(
                        computed = computed,
                        onQuickComplete = { onQuickCompleteItem(computed.item) },
                        onEdit = { onEditMaintenanceItem(computed.item) }
                    )
                }
            } else {
                item {
                    SectionHeader(title = "Nhật ký bảo dưỡng & sửa chữa")
                }

                if (state.serviceRecords.isEmpty()) {
                    item {
                        WorkshopCard {
                            Text(
                                text = "Chưa có lần bảo dưỡng nào được ghi nhận.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.inkSecondary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Bấm nút \"Ghi bảo dưỡng\" ở góc dưới để lưu hạng mục, tiệm sửa, chi phí và ảnh hóa đơn.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.inkMuted
                            )
                        }
                    }
                } else {
                    items(state.serviceRecords, key = { it.id }) { record ->
                        ServiceHistoryCard(
                            record = record,
                            onDelete = { onDeleteServiceRecord(record) },
                            onViewPhoto = onViewPhoto
                        )
                    }
                }
            }
        }

        // Sharp mechanical bottom-right primary button (not bubbly rounded pill)
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(c.redline)
                .border(1.dp, c.inkPrimary.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                .clickable(onClick = onAddServiceRecord)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = "Ghi bảo dưỡng",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Ghi bảo dưỡng",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
        }
    }
}

@Composable
private fun CounterBox(
    count: Int,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val c = MotoTheme.colors
    Column(
        modifier = modifier
            .background(c.card, RoundedCornerShape(7.dp))
            .border(1.dp, c.border, RoundedCornerShape(7.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Text(
            text = count.toString().padStart(2, '0'),
            style = MotoTextStyles.monoLarge,
            color = if (count > 0) color else c.inkMuted
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = c.inkSecondary
        )
    }
}

@Composable
private fun MaintenanceDetailCard(
    computed: MaintenanceComputedState,
    onQuickComplete: () -> Unit,
    onEdit: () -> Unit
) {
    val c = MotoTheme.colors
    val statusText = when {
        computed.remainingKm != null && computed.remainingKm <= 0 -> "Quá ${Formatters.formatKm(-computed.remainingKm)}"
        computed.remainingDays != null && computed.remainingDays <= 0 -> "Quá ${-computed.remainingDays} ngày"
        computed.remainingKm != null -> "Còn ${Formatters.formatKm(computed.remainingKm)}"
        computed.remainingDays != null -> "Còn ${computed.remainingDays} ngày"
        else -> "Ổn"
    }

    WorkshopCard(
        borderColor = when (computed.status) {
            HealthStatus.OVERDUE -> c.redline.copy(alpha = 0.55f)
            HealthStatus.DUE_SOON -> c.amber.copy(alpha = 0.5f)
            HealthStatus.GOOD -> c.border
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = computed.item.name,
                style = MaterialTheme.typography.titleMedium,
                color = c.inkPrimary,
                modifier = Modifier.weight(1f)
            )
            StatusTag(text = statusText, status = computed.status)
        }

        Spacer(Modifier.height(10.dp))
        SegmentedWearGauge(wearRatio = computed.wearRatio, status = computed.status)
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Lần cuối: ${Formatters.formatKm(computed.item.lastDoneKm)} · ${Formatters.formatDate(computed.item.lastDoneDate)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.inkSecondary
                )
                val cycleText = buildList {
                    computed.item.intervalKm?.let { add("Mỗi ${Formatters.formatKm(it)}") }
                    computed.item.intervalDays?.let { add("hoặc $it ngày") }
                }.joinToString(" ")
                val nextTarget = computed.item.intervalKm?.let {
                    "Mốc tới: ${Formatters.formatKm(computed.item.lastDoneKm + it)}"
                } ?: computed.remainingDays?.let { "Còn $it ngày" } ?: ""

                Text(
                    text = listOf(cycleText, nextTarget).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.inkMuted
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = c.border)
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .clickable(onClick = onEdit)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = "Chỉnh chu kỳ",
                    tint = c.inkSecondary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Chỉnh chu kỳ",
                    style = MaterialTheme.typography.labelLarge,
                    color = c.inkSecondary
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(c.recessed)
                    .border(1.dp, c.borderStrong, RoundedCornerShape(5.dp))
                    .clickable(onClick = onQuickComplete)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = "Đánh dấu đã làm",
                    tint = c.sage,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Đánh dấu đã làm",
                    style = MaterialTheme.typography.labelLarge,
                    color = c.inkPrimary
                )
            }
        }
    }
}

@Composable
private fun ServiceHistoryCard(
    record: ServiceRecordEntity,
    onDelete: () -> Unit,
    onViewPhoto: (String) -> Unit
) {
    val c = MotoTheme.colors
    WorkshopCard {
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
                        text = record.category.labelVi.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = c.redline
                    )
                    Text(
                        text = "· ${Formatters.formatDate(record.date)}",
                        style = MotoTextStyles.monoSmall,
                        color = c.inkMuted
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = record.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = c.inkPrimary
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = Formatters.formatVnd(record.totalCostVnd),
                    style = MotoTextStyles.monoMedium,
                    color = c.inkPrimary
                )
                Text(
                    text = Formatters.formatKm(record.odoKm),
                    style = MotoTextStyles.monoSmall,
                    color = c.inkMuted
                )
            }
        }

        if (record.shopName.isNotBlank() || record.notes.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            if (record.shopName.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Storefront,
                        contentDescription = null,
                        tint = c.inkMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = record.shopName,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.inkSecondary
                    )
                }
            }
            if (record.notes.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = record.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.inkMuted
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (!record.receiptPhotoUri.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(c.recessed)
                        .border(1.dp, c.border, RoundedCornerShape(5.dp))
                        .clickable { onViewPhoto(record.receiptPhotoUri) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AsyncImage(
                        model = record.receiptPhotoUri,
                        contentDescription = "Hóa đơn",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                        contentDescription = null,
                        tint = c.inkPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Xem ảnh hóa đơn",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.inkPrimary
                    )
                }
            } else {
                Spacer(Modifier.width(1.dp))
            }

            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = "Xóa bản ghi",
                tint = c.inkMuted,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(onClick = onDelete)
                    .padding(4.dp)
                    .size(18.dp)
            )
        }
    }
}
