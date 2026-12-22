package com.motocare.app.ui.record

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
import com.motocare.app.ui.components.ConfirmDialog
import com.motocare.app.ui.components.NumberField
import com.motocare.app.util.MILLIS_PER_DAY
import com.motocare.app.util.epochDayToDisplay
import com.motocare.app.util.toKm
import com.motocare.app.util.toMoney

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordEditScreen(
    onDone: () -> Unit,
    viewModel: RecordEditViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val form = viewModel.form
    var showDatePicker by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var typeMenuOpen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isNew) "Log Service" else "Edit Service Record") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (!viewModel.isNew) {
                        IconButton(onClick = { showDelete = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete")
                        }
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
            // Service Type
            ExposedDropdownMenuBox(expanded = typeMenuOpen, onExpandedChange = { typeMenuOpen = it }) {
                OutlinedTextField(
                    value = form.type.label,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Service Type") },
                    supportingText = { Text("Recommended interval: ${form.type.intervalText}") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeMenuOpen) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = typeMenuOpen, onDismissRequest = { typeMenuOpen = false }) {
                    viewModel.availableTypes.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type.label) },
                            onClick = {
                                viewModel.update { copy(type = type) }
                                typeMenuOpen = false
                            },
                        )
                    }
                }
            }

            // Date
            OutlinedCard(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Service Date", style = MaterialTheme.typography.bodySmall)
                        Text(form.dateEpochDay.epochDayToDisplay(), style = MaterialTheme.typography.titleMedium)
                    }
                    Text("Change", color = MaterialTheme.colorScheme.primary)
                }
            }

            NumberField(
                value = form.km,
                onValueChange = { v -> viewModel.update { copy(km = v.take(7)) } },
                label = "Odometer at Service *",
                suffix = "km",
                isError = form.showErrors && form.kmError,
                supportingText = viewModel.currentKm?.let { "Current ODO: ${it.toKm()}" },
            )

            NumberField(
                value = form.cost,
                onValueChange = { v -> viewModel.update { copy(cost = v.take(10)) } },
                label = "Cost",
                suffix = "$",
                supportingText = form.cost.toLongOrNull()?.toMoney(),
            )

            OutlinedTextField(
                value = form.garage,
                onValueChange = { v -> viewModel.update { copy(garage = v) } },
                label = { Text("Workshop / Garage") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = form.note,
                onValueChange = { v -> viewModel.update { copy(note = v) } },
                label = { Text("Notes") },
                placeholder = { Text("e.g., Motul 10W40 oil, replaced oil filter") },
                minLines = 3,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = { viewModel.save(onDone) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Icon(Icons.Filled.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Save")
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = form.dateEpochDay * MILLIS_PER_DAY,
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        viewModel.update { copy(dateEpochDay = Math.floorDiv(millis, MILLIS_PER_DAY)) }
                    }
                    showDatePicker = false
                }) { Text("Select") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } },
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showDelete) {
        ConfirmDialog(
            title = "Delete service record?",
            message = "This record will be permanently deleted.",
            onConfirm = {
                showDelete = false
                viewModel.delete(onDone)
            },
            onDismiss = { showDelete = false },
        )
    }
}
