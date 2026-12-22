package com.motocare.app.ui.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.motocare.app.MotoCareApp
import com.motocare.app.domain.ReminderStatus
import com.motocare.app.ui.AppViewModelProvider
import com.motocare.app.ui.components.EmptyState
import com.motocare.app.ui.components.IconBubble
import com.motocare.app.ui.components.StatusChip
import com.motocare.app.ui.components.color
import com.motocare.app.ui.vehicle.reminderDetail
import com.motocare.app.util.toKm
import com.motocare.app.util.toMoney
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddVehicle: () -> Unit,
    onOpenVehicle: (Long) -> Unit,
    onOpenRescue: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val backupManager = remember(context) {
        (context.applicationContext as MotoCareApp).container.backupManager
    }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showSyncMenu by remember { mutableStateOf(false) }
    var pendingRestoreUri by remember { mutableStateOf<Uri?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                backupManager.exportToUri(uri)
                    .onSuccess { summary ->
                        snackbarHostState.showSnackbar(
                            "Backed up ${summary.vehicleCount} vehicles & ${summary.recordCount} records."
                        )
                    }
                    .onFailure { err ->
                        snackbarHostState.showSnackbar("Backup failed: ${err.message ?: "error"}")
                    }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            pendingRestoreUri = uri
        }
    }

    if (pendingRestoreUri != null) {
        AlertDialog(
            onDismissRequest = { pendingRestoreUri = null },
            title = { Text("Restore from backup?") },
            text = {
                Text("Your current vehicles and maintenance history on this device will be replaced by the backup file.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val uri = pendingRestoreUri ?: return@TextButton
                        pendingRestoreUri = null
                        scope.launch {
                            backupManager.importFromUri(uri)
                                .onSuccess { summary ->
                                    snackbarHostState.showSnackbar(
                                        "Restored ${summary.vehicleCount} vehicles & ${summary.recordCount} records."
                                    )
                                }
                                .onFailure { err ->
                                    snackbarHostState.showSnackbar("Restore failed: ${err.message ?: "invalid file"}")
                                }
                        }
                    },
                ) { Text("Restore") }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestoreUri = null }) { Text("Cancel") }
            },
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("MotoCare", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
                actions = {
                    IconButton(onClick = onOpenRescue) {
                        Icon(Icons.Filled.CarRepair, contentDescription = "Nearby Repair & Rescue")
                    }
                    Box {
                        IconButton(onClick = { showSyncMenu = true }) {
                            Icon(Icons.Filled.CloudSync, contentDescription = "Cloud Backup / Restore")
                        }
                        DropdownMenu(
                            expanded = showSyncMenu,
                            onDismissRequest = { showSyncMenu = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Backup to Google Drive / File") },
                                leadingIcon = { Icon(Icons.Filled.CloudUpload, contentDescription = null) },
                                onClick = {
                                    showSyncMenu = false
                                    exportLauncher.launch("motocare-backup-${LocalDate.now()}.json")
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Restore from Google Drive / File") },
                                leadingIcon = { Icon(Icons.Filled.CloudDownload, contentDescription = null) },
                                onClick = {
                                    showSyncMenu = false
                                    importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddVehicle,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Add Bike") },
            )
        },
    ) { padding ->
        when {
            !state.loaded -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                CircularProgressIndicator()
            }

            state.items.isEmpty() -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                EmptyState(
                    icon = Icons.Filled.TwoWheeler,
                    title = "No vehicles yet",
                    message = "Add your first motorcycle to track maintenance, or find nearby repair shops and roadside rescue.",
                    action = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(onClick = onAddVehicle) { Text("Add Bike") }
                            OutlinedButton(onClick = onOpenRescue) {
                                Icon(Icons.Filled.CarRepair, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Nearby Repair & Rescue")
                            }
                        }
                    },
                )
            }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { OverviewCard(state) }
                item { RescueBannerCard(onClick = onOpenRescue) }
                items(state.items, key = { it.vehicle.id }) { summary ->
                    VehicleCard(summary, onClick = { onOpenVehicle(summary.vehicle.id) })
                }
            }
        }
    }
}

@Composable
private fun OverviewCard(state: HomeUiState) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceAround) {
            OverviewItem("${state.items.size}", "Bikes")
            OverviewItem("${state.totalOverdue}", "Overdue")
            OverviewItem("${state.totalSoon}", "Due Soon")
        }
    }
}

@Composable
private fun RescueBannerCard(onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Filled.CarRepair,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Nearby Repair & Roadside Rescue",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                    "GPS locator, directions, emergency hotlines & SOS sharing",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
            )
        }
    }
}

@Composable
private fun OverviewItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun VehicleCard(summary: VehicleSummary, onClick: () -> Unit) {
    val v = summary.vehicle
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBubble(Icons.Filled.TwoWheeler)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        v.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        listOf(v.brand, v.plate).filter { it.isNotBlank() }.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(v.currentKm.toKm(), fontWeight = FontWeight.SemiBold)
                    Text(
                        summary.totalCost.toMoney(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(10.dp))

            val next = summary.nextReminder
            if (next == null) {
                StatusChip(ReminderStatus.OK, text = "All maintenance up to date")
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusChip(next.status)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(next.type.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            reminderDetail(next),
                            style = MaterialTheme.typography.bodySmall,
                            color = next.status.color(),
                        )
                    }
                }
                val more = summary.overdue + summary.soon - 1
                if (more > 0) {
                    Text(
                        "+$more more item${if (more > 1) "s" else ""} need attention",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        }
    }
}
