package com.example.myapplication.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.myapplication.data.local.BikePresets
import com.example.myapplication.data.local.CareGuide
import com.example.myapplication.data.local.entity.BikeDocumentEntity
import com.example.myapplication.data.local.entity.DocumentType
import com.example.myapplication.data.local.entity.ExpenseCategory
import com.example.myapplication.data.local.entity.MaintenanceItemEntity
import com.example.myapplication.data.local.entity.MotorcycleEntity
import com.example.myapplication.data.local.entity.ParkingSpotEntity
import com.example.myapplication.data.local.entity.VehicleType
import com.example.myapplication.ui.theme.MotoTextStyles
import com.example.myapplication.ui.theme.MotoTheme
import com.example.myapplication.util.Formatters
import com.example.myapplication.util.ImageStorage
import kotlin.math.roundToLong

@Composable
fun UpdateOdoDialog(
    currentOdoKm: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    val c = MotoTheme.colors
    var odoText by remember { mutableStateOf(currentOdoKm.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.card,
        shape = RoundedCornerShape(10.dp),
        title = {
            Text("Cập nhật số km", style = MaterialTheme.typography.titleLarge, color = c.inkPrimary)
        },
        text = {
            Column {
                Text(
                    text = "Nhập chính xác số hiển thị trên mặt đồng hồ xe.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.inkSecondary
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = odoText,
                    onValueChange = { odoText = it.filter(Char::isDigit).take(7) },
                    label = { Text("Công-tơ-mét (km)") },
                    suffix = { Text("km", style = MotoTextStyles.monoSmall) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = odoText.toIntOrNull() ?: currentOdoKm
                    onSave(value)
                    onDismiss()
                },
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = c.redline, contentColor = Color.White)
            ) { Text("Lưu số km") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy", color = c.inkSecondary) }
        }
    )
}

@Composable
fun QuickCompleteDialog(
    item: MaintenanceItemEntity,
    currentOdoKm: Int,
    onDismiss: () -> Unit,
    onConfirm: (costVnd: Long, shopName: String) -> Unit
) {
    val c = MotoTheme.colors
    var costText by remember { mutableStateOf("") }
    var shopText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.card,
        shape = RoundedCornerShape(10.dp),
        title = {
            Text("Hoàn thành: ${item.name}", style = MaterialTheme.typography.titleLarge, color = c.inkPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Mốc bảo dưỡng sẽ được đặt lại từ ${Formatters.formatKm(currentOdoKm)} hôm nay.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.inkSecondary
                )
                OutlinedTextField(
                    value = costText,
                    onValueChange = { costText = it.filter(Char::isDigit).take(9) },
                    label = { Text("Chi phí (VND, tùy chọn)") },
                    suffix = { Text("đ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = shopText,
                    onValueChange = { shopText = it },
                    label = { Text("Tiệm sửa (tùy chọn)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(costText.toLongOrNull() ?: 0L, shopText)
                    onDismiss()
                },
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = c.sage, contentColor = Color.White)
            ) { Text("Xác nhận đã làm") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy", color = c.inkSecondary) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddServiceRecordDialog(
    currentOdoKm: Int,
    maintenanceItems: List<MaintenanceItemEntity>,
    initialCategory: ExpenseCategory = ExpenseCategory.MAINTENANCE,
    onDismiss: () -> Unit,
    onSave: (
        date: Long,
        odoKm: Int,
        selectedItems: List<MaintenanceItemEntity>,
        customTitle: String,
        category: ExpenseCategory,
        totalCostVnd: Long,
        shopName: String,
        notes: String,
        receiptPhotoUri: String?
    ) -> Unit
) {
    val c = MotoTheme.colors
    val context = LocalContext.current
    val selectedIds = remember { mutableStateListOf<Long>() }
    var category by remember { mutableStateOf(initialCategory) }
    var customTitle by remember { mutableStateOf("") }
    var odoText by remember { mutableStateOf(currentOdoKm.toString()) }
    var costText by remember { mutableStateOf("") }
    var shopName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var photoPath by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            photoPath = ImageStorage.copyUriToInternalStorage(context, uri)
        }
    }

    ModalFormDialog(
        title = if (initialCategory == ExpenseCategory.MAINTENANCE) "Ghi lần bảo dưỡng" else "Ghi khoản chi mới",
        onDismiss = onDismiss,
        confirmText = "Lưu vào sổ",
        onConfirm = {
            val chosen = maintenanceItems.filter { it.id in selectedIds }
            onSave(
                System.currentTimeMillis(),
                odoText.toIntOrNull() ?: currentOdoKm,
                chosen,
                customTitle,
                category,
                costText.toLongOrNull() ?: 0L,
                shopName,
                notes,
                photoPath
            )
            onDismiss()
        }
    ) {
        Text("Loại chi phí", style = MaterialTheme.typography.labelMedium, color = c.inkMuted)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExpenseCategory.entries.forEach { cat ->
                val active = cat == category
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (active) c.inkPrimary else c.recessed)
                        .border(1.dp, if (active) c.inkPrimary else c.border, RoundedCornerShape(5.dp))
                        .clickable { category = cat }
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = cat.labelVi,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) c.canvas else c.inkPrimary
                    )
                }
            }
        }

        if (category == ExpenseCategory.MAINTENANCE && maintenanceItems.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Chọn hạng mục đã làm (tự đặt lại mốc km)",
                style = MaterialTheme.typography.labelMedium,
                color = c.inkMuted
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                maintenanceItems.forEach { item ->
                    val checked = item.id in selectedIds
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (checked) c.redlineTint else c.card)
                            .border(
                                1.dp,
                                if (checked) c.redline else c.border,
                                RoundedCornerShape(5.dp)
                            )
                            .clickable {
                                if (checked) selectedIds.remove(item.id) else selectedIds.add(item.id)
                            }
                            .padding(horizontal = 9.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (checked) c.redline else c.inkPrimary
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = customTitle,
            onValueChange = { customTitle = it },
            label = { Text("Tiêu đề (để trống sẽ tự lấy theo hạng mục)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = odoText,
                onValueChange = { odoText = it.filter(Char::isDigit).take(7) },
                label = { Text("Số km") },
                suffix = { Text("km") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = costText,
                onValueChange = { costText = it.filter(Char::isDigit).take(9) },
                label = { Text("Tổng tiền") },
                suffix = { Text("đ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = shopName,
            onValueChange = { shopName = it },
            label = { Text("Tiệm sửa / HEAD (tùy chọn)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Ghi chú (loại nhớt, tình trạng phụ tùng...)") },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        PhotoPickerRow(
            label = "Ảnh hóa đơn / phụ tùng",
            photoPath = photoPath,
            onPick = {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onClear = { photoPath = null }
        )
    }
}

@Composable
fun AddFuelLogDialog(
    currentOdoKm: Int,
    onDismiss: () -> Unit,
    onSave: (
        date: Long,
        odoKm: Int,
        liters: Double,
        pricePerLiterVnd: Long,
        totalCostVnd: Long,
        isFullTank: Boolean,
        stationName: String
    ) -> Unit
) {
    val c = MotoTheme.colors
    var odoText by remember { mutableStateOf(currentOdoKm.toString()) }
    var totalCostText by remember { mutableStateOf("80000") }
    var priceText by remember { mutableStateOf("21200") }
    var litersText by remember { mutableStateOf("") }
    var isFullTank by remember { mutableStateOf(true) }
    var stationName by remember { mutableStateOf("") }

    val parsedCost = totalCostText.toLongOrNull() ?: 0L
    val parsedPrice = priceText.toLongOrNull() ?: 0L
    val computedLiters = litersText.replace(',', '.').toDoubleOrNull()
        ?: if (parsedCost > 0 && parsedPrice > 0) parsedCost.toDouble() / parsedPrice.toDouble() else 0.0

    ModalFormDialog(
        title = "Ghi lần đổ xăng",
        onDismiss = onDismiss,
        confirmText = "Lưu sổ xăng",
        onConfirm = {
            val finalLiters = computedLiters.coerceAtLeast(0.1)
            val finalCost = if (parsedCost > 0) parsedCost else (finalLiters * parsedPrice).roundToLong()
            val finalPrice = if (parsedPrice > 0) parsedPrice else (finalCost / finalLiters).roundToLong()
            onSave(
                System.currentTimeMillis(),
                odoText.toIntOrNull() ?: currentOdoKm,
                finalLiters,
                finalPrice,
                finalCost,
                isFullTank,
                stationName
            )
            onDismiss()
        }
    ) {
        OutlinedTextField(
            value = odoText,
            onValueChange = { odoText = it.filter(Char::isDigit).take(7) },
            label = { Text("Số km lúc đổ xăng") },
            suffix = { Text("km") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = totalCostText,
                onValueChange = { totalCostText = it.filter(Char::isDigit).take(8) },
                label = { Text("Số tiền đổ") },
                suffix = { Text("đ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it.filter(Char::isDigit).take(6) },
                label = { Text("Giá / lít") },
                suffix = { Text("đ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = litersText,
            onValueChange = { litersText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }.take(6) },
            label = {
                Text(
                    if (computedLiters > 0) "Số lít (tự tính: ${Formatters.formatDecimal2(computedLiters)} L)"
                    else "Số lít (tùy chọn nếu đã nhập tiền & giá)"
                )
            },
            suffix = { Text("L") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = stationName,
            onValueChange = { stationName = it },
            label = { Text("Cây xăng (vd Petrolimex)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { isFullTank = !isFullTank }
        ) {
            Checkbox(checked = isFullTank, onCheckedChange = { isFullTank = it })
            Text(
                text = "Đổ đầy bình (tính km/L chính xác hơn)",
                style = MaterialTheme.typography.bodyMedium,
                color = c.inkPrimary
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddOrEditBikeDialog(
    existingBike: MotorcycleEntity? = null,
    onDismiss: () -> Unit,
    onAddNew: (
        name: String,
        brand: String,
        model: String,
        plateNumber: String,
        year: Int,
        vehicleType: VehicleType,
        currentOdoKm: Int,
        photoUri: String?,
        hasCoolant: Boolean
    ) -> Unit,
    onUpdateExisting: (MotorcycleEntity) -> Unit
) {
    val c = MotoTheme.colors
    val context = LocalContext.current
    var name by remember { mutableStateOf(existingBike?.name ?: "") }
    var brand by remember { mutableStateOf(existingBike?.brand ?: "Honda") }
    var model by remember { mutableStateOf(existingBike?.model ?: "Vision") }
    var plate by remember { mutableStateOf(existingBike?.plateNumber ?: "") }
    var yearText by remember { mutableStateOf((existingBike?.year ?: 2024).toString()) }
    var odoText by remember { mutableStateOf((existingBike?.currentOdoKm ?: 0).toString()) }
    var vehicleType by remember { mutableStateOf(existingBike?.vehicleType ?: VehicleType.SCOOTER) }
    var hasCoolant by remember { mutableStateOf(true) }
    var photoPath by remember { mutableStateOf(existingBike?.photoUri) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            photoPath = ImageStorage.copyUriToInternalStorage(context, uri)
        }
    }

    ModalFormDialog(
        title = if (existingBike == null) "Thêm xe mới" else "Sửa thông tin xe",
        onDismiss = onDismiss,
        confirmText = if (existingBike == null) "Thêm xe" else "Lưu thay đổi",
        onConfirm = {
            val y = yearText.toIntOrNull() ?: 2024
            val odo = odoText.toIntOrNull() ?: 0
            if (existingBike == null) {
                onAddNew(name, brand, model, plate, y, vehicleType, odo, photoPath, hasCoolant)
            } else {
                onUpdateExisting(
                    existingBike.copy(
                        name = name.ifBlank { "$brand $model".trim() },
                        brand = brand.trim(),
                        model = model.trim(),
                        plateNumber = plate.trim().uppercase(),
                        year = y,
                        vehicleType = vehicleType,
                        currentOdoKm = odo,
                        photoUri = photoPath
                    )
                )
            }
            onDismiss()
        }
    ) {
        if (existingBike == null) {
            Text("Gợi ý nhanh", style = MaterialTheme.typography.labelMedium, color = c.inkMuted)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BikePresets.popularVietnamBikes.take(8).forEach { preset ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(c.recessed)
                            .border(1.dp, c.border, RoundedCornerShape(5.dp))
                            .clickable {
                                brand = preset.brand
                                model = preset.model
                                name = "${preset.brand} ${preset.model}"
                                vehicleType = preset.vehicleType
                                hasCoolant = preset.hasCoolant
                            }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${preset.brand} ${preset.model}",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.inkPrimary
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Tên gọi của xe (vd Vision Đỏ)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = brand,
                onValueChange = { brand = it },
                label = { Text("Hãng") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = model,
                onValueChange = { model = it },
                label = { Text("Dòng xe") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            VehicleType.entries.forEach { type ->
                val chosen = type == vehicleType
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (chosen) c.redlineTint else c.recessed)
                        .border(1.dp, if (chosen) c.redline else c.border, RoundedCornerShape(5.dp))
                        .clickable { vehicleType = type }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = type.labelVi.replace("Xe ", ""),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (chosen) c.redline else c.inkSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = plate,
                onValueChange = { plate = it },
                label = { Text("Biển số") },
                singleLine = true,
                modifier = Modifier.weight(1.3f)
            )
            OutlinedTextField(
                value = yearText,
                onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                label = { Text("Năm") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(0.7f)
            )
        }

        OutlinedTextField(
            value = odoText,
            onValueChange = { odoText = it.filter(Char::isDigit).take(7) },
            label = { Text("Công-tơ-mét hiện tại") },
            suffix = { Text("km") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        PhotoPickerRow(
            label = "Ảnh đại diện xe",
            photoPath = photoPath,
            onPick = {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onClear = { photoPath = null }
        )
    }
}

@Composable
fun EditMaintenanceItemDialog(
    bikeId: Long,
    currentOdoKm: Int,
    existing: MaintenanceItemEntity? = null,
    onDismiss: () -> Unit,
    onSave: (MaintenanceItemEntity) -> Unit,
    onDelete: ((MaintenanceItemEntity) -> Unit)? = null
) {
    val c = MotoTheme.colors
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var intervalKmText by remember { mutableStateOf(existing?.intervalKm?.toString() ?: "2000") }
    var intervalDaysText by remember { mutableStateOf(existing?.intervalDays?.toString() ?: "120") }
    var lastDoneKmText by remember { mutableStateOf((existing?.lastDoneKm ?: currentOdoKm).toString()) }

    ModalFormDialog(
        title = if (existing == null) "Thêm hạng mục theo dõi" else "Chỉnh chu kỳ bảo dưỡng",
        onDismiss = onDismiss,
        confirmText = "Lưu hạng mục",
        onConfirm = {
            if (name.isBlank()) return@ModalFormDialog
            val item = (existing ?: MaintenanceItemEntity(
                bikeId = bikeId,
                code = "CUSTOM_${System.currentTimeMillis()}",
                name = name.trim(),
                intervalKm = null,
                intervalDays = null,
                lastDoneKm = currentOdoKm,
                lastDoneDate = System.currentTimeMillis()
            )).copy(
                name = name.trim(),
                intervalKm = intervalKmText.toIntOrNull()?.takeIf { it > 0 },
                intervalDays = intervalDaysText.toIntOrNull()?.takeIf { it > 0 },
                lastDoneKm = lastDoneKmText.toIntOrNull() ?: currentOdoKm
            )
            onSave(item)
            onDismiss()
        }
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Tên hạng mục (vd Nước rửa kim phun)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = intervalKmText,
                onValueChange = { intervalKmText = it.filter(Char::isDigit).take(6) },
                label = { Text("Chu kỳ km") },
                suffix = { Text("km") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = intervalDaysText,
                onValueChange = { intervalDaysText = it.filter(Char::isDigit).take(4) },
                label = { Text("Chu kỳ ngày") },
                suffix = { Text("ngày") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = lastDoneKmText,
            onValueChange = { lastDoneKmText = it.filter(Char::isDigit).take(7) },
            label = { Text("Số km lần làm gần nhất") },
            suffix = { Text("km") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        if (existing != null && onDelete != null) {
            OutlinedButton(
                onClick = {
                    onDelete(existing)
                    onDismiss()
                },
                border = BorderStroke(1.dp, c.redline),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Xóa hạng mục này", color = c.redline)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddOrEditDocumentDialog(
    bikeId: Long,
    existing: BikeDocumentEntity? = null,
    onDismiss: () -> Unit,
    onSave: (BikeDocumentEntity) -> Unit
) {
    val c = MotoTheme.colors
    val context = LocalContext.current
    var docType by remember { mutableStateOf(existing?.docType ?: DocumentType.INSURANCE) }
    var title by remember { mutableStateOf(existing?.title ?: DocumentType.INSURANCE.labelVi) }
    var docNumber by remember { mutableStateOf(existing?.docNumber ?: "") }
    var expiryText by remember {
        mutableStateOf(existing?.expiryDate?.let { Formatters.formatDate(it) } ?: "")
    }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var photoPath by remember { mutableStateOf(existing?.photoUri) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            photoPath = ImageStorage.copyUriToInternalStorage(context, uri)
        }
    }

    ModalFormDialog(
        title = if (existing == null) "Thêm giấy tờ xe" else "Sửa giấy tờ",
        onDismiss = onDismiss,
        confirmText = "Lưu giấy tờ",
        onConfirm = {
            val parsedExpiry = Formatters.parseDateOrNull(expiryText)
            val doc = (existing ?: BikeDocumentEntity(
                bikeId = bikeId,
                docType = docType,
                title = title.ifBlank { docType.labelVi }
            )).copy(
                docType = docType,
                title = title.ifBlank { docType.labelVi },
                docNumber = docNumber.trim(),
                expiryDate = parsedExpiry,
                notes = notes.trim(),
                photoUri = photoPath
            )
            onSave(doc)
            onDismiss()
        }
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DocumentType.entries.forEach { t ->
                val active = t == docType
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (active) c.inkPrimary else c.recessed)
                        .border(1.dp, if (active) c.inkPrimary else c.border, RoundedCornerShape(5.dp))
                        .clickable {
                            docType = t
                            if (existing == null) title = t.labelVi
                        }
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = t.labelVi,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) c.canvas else c.inkPrimary
                    )
                }
            }
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Tên giấy tờ") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = docNumber,
            onValueChange = { docNumber = it },
            label = { Text("Số giấy tờ / seri (tùy chọn)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = expiryText,
            onValueChange = { expiryText = it },
            label = { Text("Ngày hết hạn (dd/MM/yyyy, bỏ trống nếu vĩnh viễn)") },
            placeholder = { Text("vd 25/12/2027") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Ghi chú") },
            maxLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        PhotoPickerRow(
            label = "Ảnh chụp giấy tờ",
            photoPath = photoPath,
            onPick = {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onClear = { photoPath = null }
        )
    }
}

@Composable
fun ParkingSpotDialog(
    existing: ParkingSpotEntity?,
    onDismiss: () -> Unit,
    onSave: (locationNote: String, floorOrSlot: String, photoUri: String?) -> Unit,
    onClearSpot: () -> Unit
) {
    val c = MotoTheme.colors
    val context = LocalContext.current
    var floor by remember { mutableStateOf(existing?.floorOrSlot ?: "") }
    var note by remember { mutableStateOf(existing?.locationNote ?: "") }
    var photoPath by remember { mutableStateOf(existing?.photoUri) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            photoPath = ImageStorage.copyUriToInternalStorage(context, uri)
        }
    }

    ModalFormDialog(
        title = "Lưu vị trí gửi xe",
        onDismiss = onDismiss,
        confirmText = "Lưu vị trí",
        onConfirm = {
            if (floor.isBlank() && note.isBlank() && photoPath == null) return@ModalFormDialog
            onSave(note.ifBlank { floor }, floor, photoPath)
            onDismiss()
        }
    ) {
        OutlinedTextField(
            value = floor,
            onValueChange = { floor = it },
            label = { Text("Tầng / Cột / Khu (vd Hầm B2 · Cột C5)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Mô tả chi tiết (gần thang máy, cổng ra...)") },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        PhotoPickerRow(
            label = "Ảnh chụp cột / bãi xe",
            photoPath = photoPath,
            onPick = {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onClear = { photoPath = null }
        )
        if (existing != null) {
            OutlinedButton(
                onClick = {
                    onClearSpot()
                    onDismiss()
                },
                border = BorderStroke(1.dp, c.borderStrong),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Đã lấy xe — Xóa vị trí này", color = c.inkSecondary)
            }
        }
    }
}

@Composable
fun CareGuideChecklistDialog(
    guide: CareGuide,
    onDismiss: () -> Unit
) {
    val c = MotoTheme.colors
    val checkedIndices = remember { mutableStateListOf<Int>() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(c.card, RoundedCornerShape(10.dp))
                .border(1.dp, c.borderStrong, RoundedCornerShape(10.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CẨM NANG KỸ THUẬT",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.redline
                    )
                    Text(
                        text = guide.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = c.inkPrimary
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Đóng",
                    tint = c.inkSecondary,
                    modifier = Modifier
                        .clickable(onClick = onDismiss)
                        .padding(4.dp)
                )
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = c.border)
            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                guide.items.forEachIndexed { idx, line ->
                    val done = idx in checkedIndices
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (done) c.sageTint else c.recessed.copy(alpha = 0.55f))
                            .clickable {
                                if (done) checkedIndices.remove(idx) else checkedIndices.add(idx)
                            }
                            .padding(10.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (done) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
                            contentDescription = null,
                            tint = if (done) c.sage else c.inkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (done) c.inkSecondary else c.inkPrimary
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = c.inkPrimary, contentColor = c.canvas)
            ) {
                Text("Đóng (${checkedIndices.size}/${guide.items.size} đã kiểm tra)")
            }
        }
    }
}

@Composable
fun SosPhoneDialog(
    currentPhone: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val c = MotoTheme.colors
    var phone by remember { mutableStateOf(currentPhone) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.card,
        shape = RoundedCornerShape(10.dp),
        title = { Text("Số cứu hộ / tiệm ruột", style = MaterialTheme.typography.titleLarge, color = c.inkPrimary) },
        text = {
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Số điện thoại") },
                placeholder = { Text("vd 0912345678") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(phone)
                    onDismiss()
                },
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = c.redline, contentColor = Color.White)
            ) { Text("Lưu số") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy", color = c.inkSecondary) }
        }
    )
}

@Composable
fun PhotoViewerDialog(
    photoPath: String,
    onDismiss: () -> Unit
) {
    val c = MotoTheme.colors
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .background(c.clusterBg, RoundedCornerShape(10.dp))
                .border(1.dp, c.borderStrong, RoundedCornerShape(10.dp))
                .padding(12.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AsyncImage(
                    model = photoPath,
                    contentDescription = "Ảnh đính kèm",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 240.dp, max = 480.dp)
                        .clip(RoundedCornerShape(6.dp))
                )
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = onDismiss) {
                    Text("Đóng ảnh", color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun PhotoPickerRow(
    label: String,
    photoPath: String?,
    onPick: () -> Unit,
    onClear: () -> Unit
) {
    val c = MotoTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(c.recessed)
            .border(1.dp, c.border, RoundedCornerShape(6.dp))
            .clickable(onClick = onPick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (!photoPath.isNullOrBlank()) {
                AsyncImage(
                    model = photoPath,
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(5.dp))
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.AddPhotoAlternate,
                    contentDescription = label,
                    tint = c.inkSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(text = label, style = MaterialTheme.typography.labelLarge, color = c.inkPrimary)
                Text(
                    text = if (photoPath == null) "Chạm để chọn từ thư viện ảnh" else "Đã chọn ảnh · Chạm để đổi",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.inkSecondary
                )
            }
        }
        if (!photoPath.isNullOrBlank()) {
            Text(
                text = "Bỏ",
                style = MaterialTheme.typography.labelLarge,
                color = c.redline,
                modifier = Modifier
                    .clickable(onClick = onClear)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun ModalFormDialog(
    title: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    content: @Composable () -> Unit
) {
    val c = MotoTheme.colors
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .background(c.card, RoundedCornerShape(10.dp))
                .border(1.dp, c.borderStrong, RoundedCornerShape(10.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = title, style = MaterialTheme.typography.titleLarge, color = c.inkPrimary)
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Đóng",
                    tint = c.inkSecondary,
                    modifier = Modifier
                        .clickable(onClick = onDismiss)
                        .padding(4.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = c.border)
            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                content()
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(0.75f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, c.borderStrong)
                ) {
                    Text("Hủy", color = c.inkSecondary)
                }
                Button(
                    onClick = onConfirm,
                    modifier = Modifier.weight(1.25f),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = c.redline, contentColor = Color.White)
                ) {
                    Text(confirmText)
                }
            }
        }
    }
}
