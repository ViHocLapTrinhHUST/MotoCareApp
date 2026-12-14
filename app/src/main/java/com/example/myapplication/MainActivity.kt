package com.example.myapplication

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.local.CareGuide
import com.example.myapplication.data.local.ThemeMode
import com.example.myapplication.data.local.entity.BikeDocumentEntity
import com.example.myapplication.data.local.entity.ExpenseCategory
import com.example.myapplication.data.local.entity.MaintenanceItemEntity
import com.example.myapplication.data.local.entity.MotorcycleEntity
import com.example.myapplication.data.local.entity.ParkingSpotEntity
import com.example.myapplication.data.local.entity.VehicleType
import com.example.myapplication.ui.components.AppTab
import com.example.myapplication.ui.components.MotoBottomBar
import com.example.myapplication.ui.screens.AddFuelLogDialog
import com.example.myapplication.ui.screens.AddOrEditBikeDialog
import com.example.myapplication.ui.screens.AddOrEditDocumentDialog
import com.example.myapplication.ui.screens.AddServiceRecordDialog
import com.example.myapplication.ui.screens.CareGuideChecklistDialog
import com.example.myapplication.ui.screens.DocsAndToolsScreen
import com.example.myapplication.ui.screens.EditMaintenanceItemDialog
import com.example.myapplication.ui.screens.FuelAndExpenseScreen
import com.example.myapplication.ui.screens.GarageScreen
import com.example.myapplication.ui.screens.MaintenanceScreen
import com.example.myapplication.ui.screens.OnboardingScreen
import com.example.myapplication.ui.screens.ParkingSpotDialog
import com.example.myapplication.ui.screens.PhotoViewerDialog
import com.example.myapplication.ui.screens.QuickCompleteDialog
import com.example.myapplication.ui.screens.SosPhoneDialog
import com.example.myapplication.ui.screens.UpdateOdoDialog
import com.example.myapplication.ui.theme.MotoTheme
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.viewmodel.MotoCareUiState
import com.example.myapplication.ui.viewmodel.MotoCareViewModel
import com.example.myapplication.util.Formatters

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permission handled gracefully by worker */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val container = (application as MotoCareApplication).container

        setContent {
            val viewModel: MotoCareViewModel = viewModel(
                factory = MotoCareViewModel.Factory(
                    repository = container.repository,
                    preferencesRepository = container.preferences
                )
            )
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            val darkTheme = when (state.preferences.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.Transparent.toArgb())
                    } else {
                        SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                    },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.Transparent.toArgb())
                    } else {
                        SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                    }
                )
            }

            MyApplicationTheme(darkTheme = darkTheme) {
                MotoCareRoot(state = state, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun MotoCareRoot(
    state: MotoCareUiState,
    viewModel: MotoCareViewModel
) {
    val c = MotoTheme.colors
    if (!state.isLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(c.canvas)
        )
        return
    }

    if (state.bikes.isEmpty() || state.selectedBike == null) {
        OnboardingScreen(
            onAddFirstBike = { name, brand, model, plate, year, type, odo, hasCoolant ->
                viewModel.addBike(name, brand, model, plate, year, type, odo, null, hasCoolant)
            },
            onLoadDemoData = { viewModel.seedDemoData() }
        )
        return
    }

    val bike = state.selectedBike
    var currentTab by rememberSaveable { mutableStateOf(AppTab.GARAGE) }

    // Modal states
    var showUpdateOdo by remember { mutableStateOf(false) }
    var showAddBike by remember { mutableStateOf(false) }
    var editingBike by remember { mutableStateOf<MotorcycleEntity?>(null) }
    var serviceDialogCategory by remember { mutableStateOf<ExpenseCategory?>(null) }
    var showAddFuel by remember { mutableStateOf(false) }
    var showAddMaintenanceItem by remember { mutableStateOf(false) }
    var editingMaintenanceItem by remember { mutableStateOf<MaintenanceItemEntity?>(null) }
    var quickCompletingItem by remember { mutableStateOf<MaintenanceItemEntity?>(null) }
    var showAddDocument by remember { mutableStateOf(false) }
    var editingDocument by remember { mutableStateOf<BikeDocumentEntity?>(null) }
    var showParkingDialog by remember { mutableStateOf(false) }
    var activeGuide by remember { mutableStateOf<CareGuide?>(null) }
    var showSosDialog by remember { mutableStateOf(false) }
    var viewingPhotoPath by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = c.canvas,
        bottomBar = {
            MotoBottomBar(
                currentTab = currentTab,
                urgentCount = state.urgentCount,
                onSelectTab = { currentTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(c.canvas)
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (currentTab) {
                AppTab.GARAGE -> GarageScreen(
                    state = state,
                    onSelectBike = viewModel::selectBike,
                    onAddBikeClick = { showAddBike = true },
                    onQuickAddKm = viewModel::bumpOdoKm,
                    onEditOdoClick = { showUpdateOdo = true },
                    onLogServiceClick = { serviceDialogCategory = ExpenseCategory.MAINTENANCE },
                    onLogFuelClick = { showAddFuel = true },
                    onParkingSpotClick = { showParkingDialog = true },
                    onOpenAllMaintenance = { currentTab = AppTab.MAINTENANCE },
                    onOpenCosts = { currentTab = AppTab.FUEL_COST },
                    onOpenDocs = { currentTab = AppTab.DOCS_TOOLS },
                    onQuickCompleteItem = { quickCompletingItem = it }
                )

                AppTab.MAINTENANCE -> MaintenanceScreen(
                    state = state,
                    onAddServiceRecord = { serviceDialogCategory = ExpenseCategory.MAINTENANCE },
                    onAddMaintenanceItem = { showAddMaintenanceItem = true },
                    onEditMaintenanceItem = { editingMaintenanceItem = it },
                    onQuickCompleteItem = { quickCompletingItem = it },
                    onDeleteServiceRecord = viewModel::deleteServiceRecord,
                    onViewPhoto = { viewingPhotoPath = it }
                )

                AppTab.FUEL_COST -> FuelAndExpenseScreen(
                    state = state,
                    onAddFuelClick = { showAddFuel = true },
                    onAddExpenseClick = { serviceDialogCategory = ExpenseCategory.REPAIR },
                    onDeleteFuelLog = viewModel::deleteFuelLog,
                    onDeleteServiceRecord = viewModel::deleteServiceRecord
                )

                AppTab.DOCS_TOOLS -> DocsAndToolsScreen(
                    state = state,
                    onAddDocument = { showAddDocument = true },
                    onEditDocument = { editingDocument = it },
                    onDeleteDocument = viewModel::deleteDocument,
                    onViewPhoto = { viewingPhotoPath = it },
                    onOpenParkingSpot = { showParkingDialog = true },
                    onOpenGuide = { activeGuide = it },
                    onSelectBike = viewModel::selectBike,
                    onAddBike = { showAddBike = true },
                    onEditBike = { editingBike = it },
                    onDeleteBike = viewModel::deleteBike,
                    onSetThemeMode = viewModel::setThemeMode,
                    onToggleNotifications = { enabled ->
                        viewModel.updateReminderSettings(
                            state.preferences.notifyBeforeKm,
                            state.preferences.notifyBeforeDays,
                            enabled
                        )
                    },
                    onEditSosPhone = { showSosDialog = true }
                )
            }
        }
    }

    // ---- Modals & Dialogs ----

    if (showUpdateOdo) {
        UpdateOdoDialog(
            currentOdoKm = bike.currentOdoKm,
            onDismiss = { showUpdateOdo = false },
            onSave = viewModel::updateOdoKm
        )
    }

    quickCompletingItem?.let { item ->
        QuickCompleteDialog(
            item = item,
            currentOdoKm = bike.currentOdoKm,
            onDismiss = { quickCompletingItem = null },
            onConfirm = { cost, shop -> viewModel.quickCompleteMaintenance(item, cost, shop) }
        )
    }

    serviceDialogCategory?.let { initCategory ->
        AddServiceRecordDialog(
            currentOdoKm = bike.currentOdoKm,
            maintenanceItems = state.maintenanceStates.map { it.item },
            initialCategory = initCategory,
            onDismiss = { serviceDialogCategory = null },
            onSave = { date, odo, selected, title, cat, cost, shop, notes, photo ->
                viewModel.logService(date, odo, selected, title, cat, cost, shop, notes, photo)
            }
        )
    }

    if (showAddFuel) {
        AddFuelLogDialog(
            currentOdoKm = bike.currentOdoKm,
            onDismiss = { showAddFuel = false },
            onSave = { date, odo, liters, price, total, full, station ->
                viewModel.addFuelLog(date, odo, liters, price, total, full, station)
            }
        )
    }

    if (showAddBike || editingBike != null) {
        AddOrEditBikeDialog(
            existingBike = editingBike,
            onDismiss = {
                showAddBike = false
                editingBike = null
            },
            onAddNew = { name, brand, model, plate, year, type, odo, photo, coolant ->
                viewModel.addBike(name, brand, model, plate, year, type, odo, photo, coolant)
            },
            onUpdateExisting = viewModel::updateBike
        )
    }

    if (showAddMaintenanceItem || editingMaintenanceItem != null) {
        EditMaintenanceItemDialog(
            bikeId = bike.id,
            currentOdoKm = bike.currentOdoKm,
            existing = editingMaintenanceItem,
            onDismiss = {
                showAddMaintenanceItem = false
                editingMaintenanceItem = null
            },
            onSave = viewModel::saveMaintenanceItem,
            onDelete = { viewModel.deleteMaintenanceItem(it) }
        )
    }

    if (showAddDocument || editingDocument != null) {
        AddOrEditDocumentDialog(
            bikeId = bike.id,
            existing = editingDocument,
            onDismiss = {
                showAddDocument = false
                editingDocument = null
            },
            onSave = viewModel::saveDocument
        )
    }

    if (showParkingDialog) {
        ParkingSpotDialog(
            existing = state.parkingSpot,
            onDismiss = { showParkingDialog = false },
            onSave = viewModel::saveParkingSpot,
            onClearSpot = viewModel::clearParkingSpot
        )
    }

    activeGuide?.let { guide ->
        CareGuideChecklistDialog(
            guide = guide,
            onDismiss = { activeGuide = null }
        )
    }

    if (showSosDialog) {
        SosPhoneDialog(
            currentPhone = state.preferences.sosPhoneNumber,
            onDismiss = { showSosDialog = false },
            onSave = viewModel::setSosPhoneNumber
        )
    }

    viewingPhotoPath?.let { path ->
        PhotoViewerDialog(
            photoPath = path,
            onDismiss = { viewingPhotoPath = null }
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 820)
@Composable
fun GarageScreenPreview() {
    val sampleBike = MotorcycleEntity(
        id = 1L,
        name = "Air Blade 125 Đen Nhám",
        brand = "Honda",
        model = "Air Blade 125",
        plateNumber = "29-E2 648.19",
        year = 2022,
        vehicleType = VehicleType.SCOOTER,
        currentOdoKm = 24680
    )
    val now = System.currentTimeMillis()
    val items = listOf(
        MaintenanceItemEntity(1, 1, "ENGINE_OIL", "Nhớt máy", 1500, 90, 23310, now - 40L * 86400000L),
        MaintenanceItemEntity(2, 1, "GEAR_OIL", "Nhớt hộp số (Láp)", 4500, 180, 20050, now - 150L * 86400000L),
        MaintenanceItemEntity(3, 1, "AIR_FILTER", "Lọc gió động cơ", 10000, 365, 16000, now - 220L * 86400000L)
    ).map { Formatters.computeMaintenanceState(it, 24680) }

    val previewState = MotoCareUiState(
        isLoaded = true,
        bikes = listOf(sampleBike, sampleBike.copy(id = 2L, name = "Exciter 155 GP")),
        selectedBike = sampleBike,
        maintenanceStates = items,
        urgentCount = 2,
        averageKmPerLiter = 47.4,
        averageVndPerKm = 447.0,
        currentMonthTotalVnd = 325000,
        currentMonthFuelVnd = 140000,
        currentMonthServiceVnd = 185000,
        parkingSpot = ParkingSpotEntity(1, 1, "Gần cột D4 thang máy Nam", "Hầm B2 · Cột D4", null, now)
    )

    MyApplicationTheme(darkTheme = false) {
        Scaffold(
            bottomBar = { MotoBottomBar(AppTab.GARAGE, urgentCount = 2, onSelectTab = {}) }
        ) { pad ->
            Box(Modifier.padding(pad)) {
                GarageScreen(
                    state = previewState,
                    onSelectBike = {},
                    onAddBikeClick = {},
                    onQuickAddKm = {},
                    onEditOdoClick = {},
                    onLogServiceClick = {},
                    onLogFuelClick = {},
                    onParkingSpotClick = {},
                    onOpenAllMaintenance = {},
                    onOpenCosts = {},
                    onOpenDocs = {},
                    onQuickCompleteItem = {}
                )
            }
        }
    }
}
