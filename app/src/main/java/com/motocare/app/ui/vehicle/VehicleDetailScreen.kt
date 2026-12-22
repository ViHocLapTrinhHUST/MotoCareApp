package com.motocare.app.ui.vehicle

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.motocare.app.data.ServiceRecord
import com.motocare.app.data.Vehicle
import com.motocare.app.domain.CostStats
import com.motocare.app.domain.Reminder
import com.motocare.app.domain.ReminderStatus
import com.motocare.app.domain.ServiceType
import com.motocare.app.ui.AppViewModelProvider
import com.motocare.app.ui.components.*
import com.motocare.app.util.*

/** Mô tả ngắn cho 1 nhắc nhở, dùng chung với màn Home. */
fun reminderDetail(r: Reminder): String {
    if (r.status == ReminderStatus.NO_DATA) return "Interval: ${r.type.intervalText} · no records yet"
    val parts = mutableListOf<String>()
    r.remainingKm?.let {
        parts += if (it <= 0) "${(-it).toKm()} overdue" else "${it.toKm()} left"
    }
    r.daysLeft?.let {
        parts += when {
            it < 0 -> "${-it}d overdue"
            it == 0L -> "due today"
            else -> "${it}d left"
        }
    }
    return parts.joinToString(" · ").replaceFirstChar { it.uppercase() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onAddRecord: (vehicleId: Long, type: String?) -> Unit,
    onEditRecord: (vehicleId: Long, recordId: Long) -> Unit,
    onDeleted: () -> Unit,
    viewModel: VehicleDetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showKmDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val vehicle = state.vehicle

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(vehicle?.name ?: "", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (vehicle != null) {
                        IconButton(onClick = { onEdit(vehicle.id) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit bike")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete bike")
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            if (vehicle != null) {
                ExtendedFloatingActionButton(
                    onClick = { onAddRecord(vehicle.id, null) },
                    icon = { Icon(Icons.Filled.Build, contentDescription = null) },
                    text = { Text("Log Service") },
                )
            }
        },
    ) { padding ->
        if (vehicle == null) {
            Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                if (!state.loaded) CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(Modifier.fillMaxSize().padding(padding)) {
            VehicleHeader(vehicle, onUpdateKm = { showKmDialog = true })

            TabRow(selectedTabIndex = tab) {
                listOf("Reminders", "History", "Costs").forEachIndexed { i, title ->
                    Tab(selected = tab == i, onClick = { tab = i }, text = { Text(title) })
                }
            }

            when (tab) {
                0 -> RemindersTab(state.reminders) { type -> onAddRecord(vehicle.id, type.name) }
                1 -> HistoryTab(state.records) { onEditRecord(vehicle.id, it.id) }
                else -> CostTab(state.stats)
            }
        }
    }

    if (showKmDialog && vehicle != null) {
        UpdateKmDialog(
            currentKm = vehicle.currentKm,
            onConfirm = { viewModel.updateKm(it); showKmDialog = false },
            onDismiss = { showKmDialog = false },
        )
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            title = "Delete vehicle?",
            message = "All maintenance history for this vehicle will also be deleted. This action cannot be undone.",
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteVehicle(onDeleted)
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
}

@Composable
private fun VehicleHeader(vehicle: Vehicle, onUpdateKm: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    listOfNotNull(
                        vehicle.brand.ifBlank { null },
                        vehicle.year?.toString(),
                        if (vehicle.isScooter) "Scooter" else "Manual / Clutch",
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                )
                if (vehicle.plate.isNotBlank()) {
                    Text(vehicle.plate, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Speed, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        vehicle.currentKm.toKm(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            FilledTonalButton(onClick = onUpdateKm) { Text("Update ODO") }
        }
    }
}

@Composable
private fun RemindersTab(reminders: List<Reminder>, onRecord: (ServiceType) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(reminders, key = { it.type.name }) { r ->
            OutlinedCard(onClick = { onRecord(r.type) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            r.type.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        StatusChip(r.status)
                    }
                    Spacer(Modifier.height(8.dp))
                    if (r.status != ReminderStatus.NO_DATA) {
                        LinearProgressIndicator(
                            progress = { r.progress },
                            color = r.status.color(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    Text(reminderDetail(r), style = MaterialTheme.typography.bodySmall, color = r.status.color())
                    val due = listOfNotNull(
                        r.dueKm?.let { "at ${it.toKm()}" },
                        r.dueDate?.let { "by ${it.toDisplay()}" },
                    ).joinToString(" · ")
                    r.lastRecord?.let { last ->
                        Text(
                            "Last: ${last.dateEpochDay.epochDayToDisplay()} at ${last.km.toKm()}" +
                                if (due.isNotEmpty()) "\nNext due: $due" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        item {
            Text(
                "Tap any item to quickly log a service. Intervals are general guidelines — check your owner's manual.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun HistoryTab(records: List<ServiceRecord>, onClick: (ServiceRecord) -> Unit) {
    if (records.isEmpty()) {
        EmptyState(
            icon = Icons.Filled.History,
            title = "No service history",
            message = "Tap \"Log Service\" to record your first oil change or repair.",
        )
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(records, key = { it.id }) { r ->
            val type = ServiceType.fromName(r.type)
            ListItem(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onClick(r) },
                leadingContent = { IconBubble(Icons.Filled.Build, size = 40) },
                headlineContent = { Text(type.label, fontWeight = FontWeight.Medium) },
                supportingContent = {
                    Text(
                        buildString {
                            append(r.dateEpochDay.epochDayToDisplay())
                            append(" · ")
                            append(r.km.toKm())
                            if (r.garage.isNotBlank()) append(" · ${r.garage}")
                            if (r.note.isNotBlank()) append("\n${r.note}")
                        },
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                trailingContent = {
                    Text(r.cost.toMoney(), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                },
                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            )
        }
        item {
            Text(
                "Tap a record to edit or delete.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CostTab(stats: CostStats) {
    if (stats.count == 0) {
        EmptyState(
            icon = Icons.Filled.Payments,
            title = "No expenses yet",
            message = "Cost analytics will appear once you log maintenance records.",
        )
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Total Spent", stats.total.toMoney(), Modifier.weight(1f))
                StatCard("This Year", stats.thisYear.toMoney(), Modifier.weight(1f))
            }
        }
        item {
            StatCard(
                "Service Count",
                "${stats.count} visits · Avg ${(stats.total / stats.count).toMoney()}/visit",
                Modifier.fillMaxWidth(),
            )
        }
        item { Text("By Category", style = MaterialTheme.typography.titleSmall) }
        val max = stats.byType.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
        items(stats.byType, key = { it.first.name }) { (type, cost) ->
            Column {
                Row {
                    Text(type.label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Text(cost.toMoney(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { cost.toFloat() / max },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                )
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun UpdateKmDialog(currentKm: Int, onConfirm: (Int) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(currentKm.toString()) }
    val km = text.toIntOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Speed, contentDescription = null) },
        title = { Text("Update Odometer (ODO)") },
        text = {
            NumberField(
                value = text,
                onValueChange = { text = it.take(7) },
                label = "Current mileage",
                suffix = "km",
                supportingText = if (km != null && km < currentKm) "Lower than current reading (${currentKm.toKm()})" else null,
            )
        },
        confirmButton = {
            TextButton(enabled = km != null, onClick = { km?.let(onConfirm) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
