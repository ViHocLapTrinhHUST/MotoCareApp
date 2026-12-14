package com.example.myapplication.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.local.BikePresets
import com.example.myapplication.data.local.entity.VehicleType
import com.example.myapplication.ui.components.SectionHeader
import com.example.myapplication.ui.components.WorkshopCard
import com.example.myapplication.ui.theme.MotoTextStyles
import com.example.myapplication.ui.theme.MotoTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onAddFirstBike: (
        name: String,
        brand: String,
        model: String,
        plateNumber: String,
        year: Int,
        vehicleType: VehicleType,
        currentOdoKm: Int,
        hasCoolant: Boolean
    ) -> Unit,
    onLoadDemoData: () -> Unit
) {
    val c = MotoTheme.colors
    var selectedBrand by remember { mutableStateOf("Honda") }
    var selectedModel by remember { mutableStateOf("Vision") }
    var vehicleType by remember { mutableStateOf(VehicleType.SCOOTER) }
    var hasCoolant by remember { mutableStateOf(false) }
    var plateNumber by remember { mutableStateOf("") }
    var odoText by remember { mutableStateOf("5000") }
    var yearText by remember { mutableStateOf("2024") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 18.dp)
    ) {
        // Editorial logbook masthead — crisp & utilitarian
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "SỔ XE · BẢO DƯỠNG",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.redline
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tạo hồ sơ xe đầu tiên",
                    style = MaterialTheme.typography.headlineMedium,
                    color = c.inkPrimary
                )
            }
            Text(
                text = "OFFLINE",
                style = MotoTextStyles.monoSmall,
                color = c.inkMuted,
                modifier = Modifier
                    .border(1.dp, c.border, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = "Chọn dòng xe phổ biến bên dưới để tự tạo lịch bảo dưỡng chuẩn theo km & thời gian, hoặc nhập thủ công.",
            style = MaterialTheme.typography.bodyMedium,
            color = c.inkSecondary
        )

        Spacer(Modifier.height(16.dp))
        SectionHeader(title = "Chọn nhanh dòng xe")
        Spacer(Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            BikePresets.popularVietnamBikes.forEach { preset ->
                val isSelected = selectedBrand == preset.brand && selectedModel == preset.model
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSelected) c.inkPrimary else c.card)
                        .border(
                            1.dp,
                            if (isSelected) c.inkPrimary else c.border,
                            RoundedCornerShape(6.dp)
                        )
                        .clickable {
                            selectedBrand = preset.brand
                            selectedModel = preset.model
                            vehicleType = preset.vehicleType
                            hasCoolant = preset.hasCoolant
                        }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "${preset.brand} ${preset.model}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) c.canvas else c.inkPrimary
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        WorkshopCard {
            SectionHeader(title = "Thông tin xe của bạn")
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = selectedBrand,
                    onValueChange = { selectedBrand = it },
                    label = { Text("Hãng xe") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = selectedModel,
                    onValueChange = { selectedModel = it },
                    label = { Text("Dòng xe") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = "Loại xe (quyết định lịch bảo dưỡng)",
                style = MaterialTheme.typography.bodySmall,
                color = c.inkSecondary
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VehicleType.entries.forEach { type ->
                    val chosen = type == vehicleType
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (chosen) c.redlineTint else c.recessed)
                            .border(
                                1.dp,
                                if (chosen) c.redline else c.border,
                                RoundedCornerShape(5.dp)
                            )
                            .clickable {
                                vehicleType = type
                                hasCoolant = type == VehicleType.MANUAL || type == VehicleType.SCOOTER
                            }
                            .padding(vertical = 8.dp),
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

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = plateNumber,
                    onValueChange = { plateNumber = it },
                    label = { Text("Biển số (vd 29-E2 648.19)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.4f)
                )
                OutlinedTextField(
                    value = yearText,
                    onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                    label = { Text("Năm SX") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(0.75f)
                )
            }

            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = odoText,
                onValueChange = { odoText = it.filter(Char::isDigit).take(7) },
                label = { Text("Số km công-tơ-mét hiện tại") },
                suffix = { Text("km", style = MotoTextStyles.monoSmall) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                val brand = selectedBrand.ifBlank { "Xe máy" }
                val model = selectedModel.ifBlank { "Cá nhân" }
                onAddFirstBike(
                    "$brand $model".trim(),
                    brand,
                    model,
                    plateNumber,
                    yearText.toIntOrNull() ?: 2024,
                    vehicleType,
                    odoText.toIntOrNull() ?: 0,
                    hasCoolant
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(7.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = c.redline,
                contentColor = Color.White
            )
        ) {
            Text("TẠO SỔ XE & LỊCH BẢO DƯỠNG", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = c.border)
        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onLoadDemoData,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(7.dp),
            border = BorderStroke(1.dp, c.borderStrong)
        ) {
            Text(
                text = "Dùng thử dữ liệu mẫu (Air Blade + Exciter)",
                style = MaterialTheme.typography.labelLarge,
                color = c.inkPrimary
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}
