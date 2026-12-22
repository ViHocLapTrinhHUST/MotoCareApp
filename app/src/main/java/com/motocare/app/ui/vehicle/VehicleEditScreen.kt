package com.motocare.app.ui.vehicle

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.motocare.app.ui.AppViewModelProvider
import com.motocare.app.ui.components.NumberField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleEditScreen(
    onBack: () -> Unit,
    onSaved: (id: Long, isNew: Boolean) -> Unit,
    viewModel: VehicleEditViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val form = viewModel.form

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isNew) "Add Vehicle" else "Edit Vehicle") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        if (viewModel.loading) {
            Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = form.name,
                onValueChange = { v -> viewModel.update { copy(name = v) } },
                label = { Text("Vehicle Name *") },
                placeholder = { Text("e.g., My Honda Vision") },
                isError = form.showErrors && form.nameError,
                supportingText = if (form.showErrors && form.nameError) {
                    { Text("Please enter a vehicle name") }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = form.brand,
                onValueChange = { v -> viewModel.update { copy(brand = v) } },
                label = { Text("Make / Model") },
                placeholder = { Text("e.g., Honda Vision 2023") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = form.plate,
                onValueChange = { v -> viewModel.update { copy(plate = v) } },
                label = { Text("License Plate") },
                placeholder = { Text("e.g., 59X1-123.45") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val maxYear = remember { java.time.LocalDate.now().year + 1 }
                NumberField(
                    value = form.year,
                    onValueChange = { v -> viewModel.update { copy(year = v.take(4)) } },
                    label = "Year",
                    isError = form.showErrors && form.yearError,
                    supportingText = if (form.showErrors && form.yearError) "Enter 1950–$maxYear" else null,
                    modifier = Modifier.weight(1f),
                )
                NumberField(
                    value = form.currentKm,
                    onValueChange = { v -> viewModel.update { copy(currentKm = v.take(7)) } },
                    label = "Current ODO *",
                    suffix = "km",
                    isError = form.showErrors && form.kmError,
                    supportingText = if (form.showErrors && form.kmError) "Please enter current km" else null,
                    modifier = Modifier.weight(1.4f),
                )
            }

            Text("Transmission Type", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = form.isScooter,
                    onClick = { viewModel.update { copy(isScooter = true) } },
                    label = { Text("Scooter (CVT)") },
                    leadingIcon = if (form.isScooter) {
                        { Icon(Icons.Filled.Check, null, Modifier.size(18.dp)) }
                    } else null,
                )
                FilterChip(
                    selected = !form.isScooter,
                    onClick = { viewModel.update { copy(isScooter = false) } },
                    label = { Text("Manual / Clutch") },
                    leadingIcon = if (!form.isScooter) {
                        { Icon(Icons.Filled.Check, null, Modifier.size(18.dp)) }
                    } else null,
                )
            }
            Text(
                "Bike type determines applicable reminders (e.g., drive belt & gear oil for scooters; chain for manual bikes).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { viewModel.save(onSaved) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Icon(Icons.Filled.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Save")
            }
        }
    }
}
