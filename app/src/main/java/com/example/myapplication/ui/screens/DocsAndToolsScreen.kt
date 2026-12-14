package com.example.myapplication.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.LocalParking
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PhoneInTalk
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.myapplication.data.local.BikePresets
import com.example.myapplication.data.local.CareGuide
import com.example.myapplication.data.local.ThemeMode
import com.example.myapplication.data.local.entity.BikeDocumentEntity
import com.example.myapplication.data.local.entity.MotorcycleEntity
import com.example.myapplication.ui.components.LicensePlateBadge
import com.example.myapplication.ui.components.SectionHeader
import com.example.myapplication.ui.components.StatusTag
import com.example.myapplication.ui.components.WorkshopCard
import com.example.myapplication.ui.theme.MotoTextStyles
import com.example.myapplication.ui.theme.MotoTheme
import com.example.myapplication.ui.viewmodel.DocumentComputedState
import com.example.myapplication.ui.viewmodel.MotoCareUiState
import com.example.myapplication.util.Formatters
import com.example.myapplication.worker.MaintenanceReminderWorker

@Composable
fun DocsAndToolsScreen(
    state: MotoCareUiState,
    onAddDocument: () -> Unit,
    onEditDocument: (BikeDocumentEntity) -> Unit,
    onDeleteDocument: (BikeDocumentEntity) -> Unit,
    onViewPhoto: (String) -> Unit,
    onOpenParkingSpot: () -> Unit,
    onOpenGuide: (CareGuide) -> Unit,
    onSelectBike: (Long) -> Unit,
    onAddBike: () -> Unit,
    onEditBike: (MotorcycleEntity) -> Unit,
    onDeleteBike: (MotorcycleEntity) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onEditSosPhone: () -> Unit
) {
    val c = MotoTheme.colors
    val context = LocalContext.current
    val bike = state.selectedBike ?: return

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "GIẤY TỜ & TIỆN ÍCH",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.redline
                )
                Text(
                    text = "Kho hồ sơ & hỗ trợ đi đường",
                    style = MaterialTheme.typography.titleLarge,
                    color = c.inkPrimary
                )
            }
        }

        // 1. Documents Vault
        item {
            SectionHeader(
                title = "Giấy tờ xe (${bike.name})",
                actionText = "+ Thêm giấy tờ",
                onActionClick = onAddDocument
            )
        }

        if (state.documents.isEmpty()) {
            item {
                WorkshopCard(onClick = onAddDocument) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Badge,
                            contentDescription = null,
                            tint = c.inkSecondary
                        )
                        Column {
                            Text(
                                text = "Lưu cà vẹt, bảo hiểm TNDS, bằng lái",
                                style = MaterialTheme.typography.titleMedium,
                                color = c.inkPrimary
                            )
                            Text(
                                text = "Chụp ảnh lưu máy & nhận nhắc khi bảo hiểm sắp hết hạn.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.inkSecondary
                            )
                        }
                    }
                }
            }
        } else {
            items(state.documents, key = { it.doc.id }) { docState ->
                DocumentVaultCard(
                    docState = docState,
                    onEdit = { onEditDocument(docState.doc) },
                    onDelete = { onDeleteDocument(docState.doc) },
                    onViewPhoto = onViewPhoto
                )
            }
        }

        // 2. Road Utilities (Maps, Fine lookup, Parking, Rescue)
        item {
            SectionHeader(title = "Tiện ích đi đường")
        }
        item {
            WorkshopCard(padding = PaddingValues(0.dp)) {
                UtilityActionRow(
                    icon = Icons.Outlined.Build,
                    title = "Tìm tiệm sửa xe gần nhất",
                    subtitle = "Mở Google Maps định vị tiệm quanh đây",
                    onClick = { openMapSearch(context, "tiệm sửa xe máy gần đây") }
                )
                HorizontalDivider(color = c.border)
                UtilityActionRow(
                    icon = Icons.Outlined.LocalGasStation,
                    title = "Tìm cây xăng gần nhất",
                    subtitle = "Mở bản đồ các trạm xăng quanh bạn",
                    onClick = { openMapSearch(context, "cây xăng gần đây") }
                )
                HorizontalDivider(color = c.border)
                UtilityActionRow(
                    icon = Icons.Outlined.LocalParking,
                    title = "Vị trí gửi xe hiện tại",
                    subtitle = state.parkingSpot?.let {
                        listOf(it.floorOrSlot, it.locationNote).filter { s -> s.isNotBlank() }.joinToString(" · ")
                    } ?: "Chưa lưu vị trí gửi xe",
                    onClick = onOpenParkingSpot
                )
                HorizontalDivider(color = c.border)
                UtilityActionRow(
                    icon = Icons.Outlined.Gavel,
                    title = "Tra cứu phạt nguội CSGT",
                    subtitle = "Mở cổng tra cứu chính thức csgt.vn",
                    onClick = { openUrl(context, "https://www.csgt.vn/tra-cuu-phuong-tien-vi-pham.html") }
                )
                HorizontalDivider(color = c.border)
                val sosNumber = state.preferences.sosPhoneNumber
                UtilityActionRow(
                    icon = Icons.Outlined.PhoneInTalk,
                    title = if (sosNumber.isBlank()) "Lưu số cứu hộ / thợ quen" else "Gọi cứu hộ: $sosNumber",
                    subtitle = if (sosNumber.isBlank()) "Chạm để lưu số tiệm ruột phòng khi thủng lốp" else "Chạm để gọi ngay · Chạm giữ hoặc vào Cài đặt để đổi số",
                    onClick = {
                        if (sosNumber.isBlank()) {
                            onEditSosPhone()
                        } else {
                            openDialer(context, sosNumber)
                        }
                    }
                )
            }
        }

        // 3. Care Guides & Checklists
        item {
            SectionHeader(title = "Cẩm nang & checklist kỹ thuật")
        }
        item {
            WorkshopCard(padding = PaddingValues(0.dp)) {
                BikePresets.careGuides.forEachIndexed { idx, guide ->
                    UtilityActionRow(
                        icon = Icons.AutoMirrored.Outlined.MenuBook,
                        title = guide.title,
                        subtitle = guide.subtitle,
                        onClick = { onOpenGuide(guide) }
                    )
                    if (idx < BikePresets.careGuides.lastIndex) {
                        HorizontalDivider(color = c.border)
                    }
                }
            }
        }

        // 4. Garage / My Vehicles Management
        item {
            SectionHeader(
                title = "Danh sách xe của tôi (${state.bikes.size})",
                actionText = "+ Thêm xe",
                onActionClick = onAddBike
            )
        }
        items(state.bikes, key = { it.id }) { item ->
            val isSelected = item.id == bike.id
            WorkshopCard(
                borderColor = if (isSelected) c.inkPrimary else c.border,
                padding = PaddingValues(12.dp),
                onClick = { onSelectBike(item.id) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = c.inkPrimary
                            )
                            if (isSelected) {
                                Text(
                                    text = "ĐANG CHỌN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.redline
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LicensePlateBadge(plateNumber = item.plateNumber)
                            Text(
                                text = Formatters.formatKm(item.currentOdoKm),
                                style = MotoTextStyles.monoSmall,
                                color = c.inkSecondary
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Sửa xe",
                            tint = c.inkSecondary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { onEditBike(item) }
                                .padding(6.dp)
                                .size(19.dp)
                        )
                        if (state.bikes.size > 1) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Xóa xe",
                                tint = c.inkMuted,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable { onDeleteBike(item) }
                                    .padding(6.dp)
                                    .size(19.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5. App Settings (Theme & Notifications)
        item {
            SectionHeader(title = "Giao diện & nhắc lịch")
        }
        item {
            WorkshopCard {
                Text(
                    text = "Chế độ hiển thị",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.inkPrimary
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val active = state.preferences.themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(5.dp))
                                .background(if (active) c.inkPrimary else c.recessed)
                                .border(1.dp, if (active) c.inkPrimary else c.border, RoundedCornerShape(5.dp))
                                .clickable { onSetThemeMode(mode) }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (mode) {
                                    ThemeMode.SYSTEM -> "Hệ thống"
                                    ThemeMode.LIGHT -> "Giấy sáng"
                                    ThemeMode.DARK -> "Gara tối"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) c.canvas else c.inkSecondary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = c.border)
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Nhắc lịch bảo dưỡng hằng ngày",
                            style = MaterialTheme.typography.titleMedium,
                            color = c.inkPrimary
                        )
                        Text(
                            text = "Báo trước ${state.preferences.notifyBeforeKm} km hoặc ${state.preferences.notifyBeforeDays} ngày",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.inkSecondary
                        )
                    }
                    Switch(
                        checked = state.preferences.notificationsEnabled,
                        onCheckedChange = onToggleNotifications
                    )
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(c.recessed)
                            .border(1.dp, c.border, RoundedCornerShape(6.dp))
                            .clickable {
                                MaintenanceReminderWorker.triggerImmediateCheck(context)
                                Toast.makeText(
                                    context,
                                    "Đã chạy kiểm tra nhắc lịch ngay",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsActive,
                            contentDescription = null,
                            tint = c.inkPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Kiểm tra thông báo",
                            style = MaterialTheme.typography.labelLarge,
                            color = c.inkPrimary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(c.recessed)
                            .border(1.dp, c.border, RoundedCornerShape(6.dp))
                            .clickable(onClick = onEditSosPhone)
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Đổi số cứu hộ",
                            style = MaterialTheme.typography.labelLarge,
                            color = c.inkPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentVaultCard(
    docState: DocumentComputedState,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onViewPhoto: (String) -> Unit
) {
    val c = MotoTheme.colors
    val doc = docState.doc
    val badgeText = when {
        doc.expiryDate == null -> "Không thời hạn"
        (docState.daysLeft ?: 0) < 0 -> "Hết hạn ${-(docState.daysLeft ?: 0)} ngày"
        docState.daysLeft == 0 -> "Hết hạn hôm nay"
        else -> "Còn ${docState.daysLeft} ngày"
    }

    WorkshopCard(padding = PaddingValues(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = doc.docType.labelVi.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = c.inkMuted
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = doc.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = c.inkPrimary
                )
                if (doc.docNumber.isNotBlank()) {
                    Text(
                        text = "Số: ${doc.docNumber}",
                        style = MotoTextStyles.monoSmall,
                        color = c.inkSecondary
                    )
                }
                doc.expiryDate?.let {
                    Text(
                        text = "Hết hạn: ${Formatters.formatDate(it)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.inkMuted
                    )
                }
                if (doc.notes.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = doc.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.inkMuted
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            StatusTag(text = badgeText, status = docState.status)
        }

        Spacer(Modifier.height(9.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (!doc.photoUri.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(c.recessed)
                        .border(1.dp, c.border, RoundedCornerShape(5.dp))
                        .clickable { onViewPhoto(doc.photoUri) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AsyncImage(
                        model = doc.photoUri,
                        contentDescription = doc.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        tint = c.inkPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Mở ảnh giấy tờ",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.inkPrimary
                    )
                }
            } else {
                Spacer(Modifier.width(1.dp))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Sửa",
                    style = MaterialTheme.typography.labelLarge,
                    color = c.inkSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(onClick = onEdit)
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                )
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Xóa giấy tờ",
                    tint = c.inkMuted,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable(onClick = onDelete)
                )
            }
        }
    }
}

@Composable
private fun UtilityActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val c = MotoTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = c.inkPrimary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = c.inkPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = c.inkSecondary
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = c.inkMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

private fun openMapSearch(context: Context, query: String) {
    val geoUri = Uri.parse("geo:0,0?q=${Uri.encode(query)}")
    val intent = Intent(Intent.ACTION_VIEW, geoUri)
    runCatching {
        context.startActivity(intent)
    }.onFailure {
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(query)}")
        )
        runCatching { context.startActivity(webIntent) }
    }
}

private fun openUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

private fun openDialer(context: Context, phone: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(phone)}")))
    }
}
