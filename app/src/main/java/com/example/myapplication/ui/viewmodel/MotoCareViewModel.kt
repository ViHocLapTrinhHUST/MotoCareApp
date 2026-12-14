package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.AppPreferences
import com.example.myapplication.data.local.ThemeMode
import com.example.myapplication.data.local.UserPreferencesRepository
import com.example.myapplication.data.local.entity.BikeDocumentEntity
import com.example.myapplication.data.local.entity.ExpenseCategory
import com.example.myapplication.data.local.entity.FuelLogEntity
import com.example.myapplication.data.local.entity.MaintenanceItemEntity
import com.example.myapplication.data.local.entity.MotorcycleEntity
import com.example.myapplication.data.local.entity.ParkingSpotEntity
import com.example.myapplication.data.local.entity.ServiceRecordEntity
import com.example.myapplication.data.local.entity.VehicleType
import com.example.myapplication.data.repository.MotoCareRepository
import com.example.myapplication.ui.components.MonthlyChartPoint
import com.example.myapplication.util.Formatters
import com.example.myapplication.util.HealthStatus
import com.example.myapplication.util.MaintenanceComputedState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class FuelLogUiItem(
    val log: FuelLogEntity,
    val distanceKm: Int?,
    val kmPerLiter: Double?,
    val vndPerKm: Double?
)

data class DocumentComputedState(
    val doc: BikeDocumentEntity,
    val daysLeft: Int?,
    val status: HealthStatus
)

data class CategorySpendItem(
    val label: String,
    val amountVnd: Long,
    val isFuel: Boolean = false
)

data class MotoCareUiState(
    val isLoaded: Boolean = false,
    val bikes: List<MotorcycleEntity> = emptyList(),
    val selectedBike: MotorcycleEntity? = null,
    val maintenanceStates: List<MaintenanceComputedState> = emptyList(),
    val urgentCount: Int = 0,
    val serviceRecords: List<ServiceRecordEntity> = emptyList(),
    val fuelLogItems: List<FuelLogUiItem> = emptyList(),
    val averageKmPerLiter: Double? = null,
    val averageVndPerKm: Double? = null,
    val currentMonthTotalVnd: Long = 0L,
    val currentMonthFuelVnd: Long = 0L,
    val currentMonthServiceVnd: Long = 0L,
    val monthlyChartPoints: List<MonthlyChartPoint> = emptyList(),
    val categoryBreakdown: List<CategorySpendItem> = emptyList(),
    val documents: List<DocumentComputedState> = emptyList(),
    val parkingSpot: ParkingSpotEntity? = null,
    val preferences: AppPreferences = AppPreferences()
)

private data class BikeDetailBundle(
    val maintenance: List<MaintenanceItemEntity> = emptyList(),
    val services: List<ServiceRecordEntity> = emptyList(),
    val fuel: List<FuelLogEntity> = emptyList(),
    val docs: List<BikeDocumentEntity> = emptyList(),
    val parking: ParkingSpotEntity? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class MotoCareViewModel(
    private val repository: MotoCareRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val bikesAndPrefsFlow = combine(
        repository.observeBikes(),
        preferencesRepository.preferencesFlow
    ) { bikes, prefs -> bikes to prefs }

    private val activeBikeIdFlow: Flow<Long?> = bikesAndPrefsFlow.combine(flowOf(Unit)) { (bikes, prefs), _ ->
        val saved = prefs.selectedBikeId
        when {
            bikes.isEmpty() -> null
            saved != null && bikes.any { it.id == saved } -> saved
            else -> bikes.first().id
        }
    }

    private val bikeDetailFlow: Flow<BikeDetailBundle> = activeBikeIdFlow.flatMapLatest { bikeId ->
        if (bikeId == null) {
            flowOf(BikeDetailBundle())
        } else {
            combine(
                repository.observeMaintenanceItems(bikeId),
                repository.observeServiceRecords(bikeId),
                repository.observeFuelLogs(bikeId),
                repository.observeDocuments(bikeId),
                repository.observeParkingSpot(bikeId)
            ) { maintenance, services, fuel, docs, parking ->
                BikeDetailBundle(maintenance, services, fuel, docs, parking)
            }
        }
    }

    val uiState: StateFlow<MotoCareUiState> = combine(
        bikesAndPrefsFlow,
        bikeDetailFlow
    ) { (bikes, prefs), detail ->
        val selectedBike = bikes.firstOrNull { it.id == prefs.selectedBikeId } ?: bikes.firstOrNull()
        val now = System.currentTimeMillis()

        val computedMaintenance = if (selectedBike != null) {
            detail.maintenance
                .filter { it.isEnabled }
                .map { item ->
                    Formatters.computeMaintenanceState(
                        item = item,
                        currentOdoKm = selectedBike.currentOdoKm,
                        notifyBeforeKm = prefs.notifyBeforeKm,
                        notifyBeforeDays = prefs.notifyBeforeDays,
                        nowMillis = now
                    )
                }
                .sortedWith(
                    compareByDescending<MaintenanceComputedState> {
                        when (it.status) {
                            HealthStatus.OVERDUE -> 2
                            HealthStatus.DUE_SOON -> 1
                            HealthStatus.GOOD -> 0
                        }
                    }.thenByDescending { it.wearRatio }
                )
        } else {
            emptyList()
        }

        val urgentCount = computedMaintenance.count { it.status != HealthStatus.GOOD }

        // Fuel efficiency computation (sorted descending by ODO)
        val sortedFuelDesc = detail.fuel.sortedWith(compareByDescending<FuelLogEntity> { it.odoKm }.thenByDescending { it.date })
        val fuelUiItems = sortedFuelDesc.mapIndexed { idx, log ->
            val prev = sortedFuelDesc.getOrNull(idx + 1)
            val dist = if (prev != null && log.odoKm > prev.odoKm) log.odoKm - prev.odoKm else null
            val kmPerL = if (dist != null && log.liters > 0.05) dist.toDouble() / log.liters else null
            val vndPerKm = if (dist != null && dist > 0) log.totalCostVnd.toDouble() / dist.toDouble() else null
            FuelLogUiItem(log = log, distanceKm = dist, kmPerLiter = kmPerL, vndPerKm = vndPerKm)
        }

        val validEfficiency = fuelUiItems.mapNotNull { it.kmPerLiter }.filter { it in 10.0..120.0 }
        val avgKmPerLiter = if (validEfficiency.isNotEmpty()) validEfficiency.average() else null
        val validVndPerKm = fuelUiItems.mapNotNull { it.vndPerKm }.filter { it in 100.0..5000.0 }
        val avgVndPerKm = if (validVndPerKm.isNotEmpty()) validVndPerKm.average() else null

        // Current month spending
        val monthStart = Formatters.startOfCurrentMonthMillis(now)
        val monthFuel = detail.fuel.filter { it.date >= monthStart }.sumOf { it.totalCostVnd }
        val monthService = detail.services.filter { it.date >= monthStart }.sumOf { it.totalCostVnd }

        // 6-month chart
        val monthlyPoints = buildLastSixMonthsChart(detail.fuel, detail.services, now)

        // Category breakdown (all-time for selected bike)
        val totalFuelAll = detail.fuel.sumOf { it.totalCostVnd }
        val catMap = detail.services.groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.totalCostVnd } }
        val breakdown = buildList {
            if (totalFuelAll > 0L) add(CategorySpendItem("Đổ xăng", totalFuelAll, isFuel = true))
            catMap.forEach { (cat, sum) ->
                if (sum > 0L) add(CategorySpendItem(cat.labelVi, sum, isFuel = false))
            }
        }.sortedByDescending { it.amountVnd }

        // Documents status
        val computedDocs = detail.docs.map { doc ->
            val expiry = doc.expiryDate
            if (expiry == null) {
                DocumentComputedState(doc, null, HealthStatus.GOOD)
            } else {
                val daysLeft = Formatters.daysUntil(expiry, now)
                val status = when {
                    daysLeft < 0 -> HealthStatus.OVERDUE
                    daysLeft <= prefs.notifyBeforeDays -> HealthStatus.DUE_SOON
                    else -> HealthStatus.GOOD
                }
                DocumentComputedState(doc, daysLeft, status)
            }
        }

        MotoCareUiState(
            isLoaded = true,
            bikes = bikes,
            selectedBike = selectedBike,
            maintenanceStates = computedMaintenance,
            urgentCount = urgentCount,
            serviceRecords = detail.services,
            fuelLogItems = fuelUiItems,
            averageKmPerLiter = avgKmPerLiter,
            averageVndPerKm = avgVndPerKm,
            currentMonthTotalVnd = monthFuel + monthService,
            currentMonthFuelVnd = monthFuel,
            currentMonthServiceVnd = monthService,
            monthlyChartPoints = monthlyPoints,
            categoryBreakdown = breakdown,
            documents = computedDocs,
            parkingSpot = detail.parking,
            preferences = prefs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MotoCareUiState(isLoaded = false)
    )

    private fun buildLastSixMonthsChart(
        fuel: List<FuelLogEntity>,
        services: List<ServiceRecordEntity>,
        nowMillis: Long
    ): List<MonthlyChartPoint> {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val buckets = (5 downTo 0).map { offset ->
            val c = (cal.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, -offset)
            }
            c.get(Calendar.YEAR) to c.get(Calendar.MONTH)
        }
        return buckets.map { (year, month) ->
            val fSum = fuel.filter { sameYearMonth(it.date, year, month) }.sumOf { it.totalCostVnd }
            val sSum = services.filter { sameYearMonth(it.date, year, month) }.sumOf { it.totalCostVnd }
            MonthlyChartPoint(
                label = Formatters.formatMonthShort(year, month),
                fuelVnd = fSum,
                serviceVnd = sSum
            )
        }
    }

    private fun sameYearMonth(millis: Long, year: Int, monthZeroBased: Int): Boolean {
        val c = Calendar.getInstance().apply { timeInMillis = millis }
        return c.get(Calendar.YEAR) == year && c.get(Calendar.MONTH) == monthZeroBased
    }

    // ---- Actions ----

    fun selectBike(bikeId: Long) {
        viewModelScope.launch { preferencesRepository.setSelectedBikeId(bikeId) }
    }

    fun addBike(
        name: String,
        brand: String,
        model: String,
        plateNumber: String,
        year: Int,
        vehicleType: VehicleType,
        currentOdoKm: Int,
        photoUri: String?,
        hasCoolant: Boolean
    ) {
        viewModelScope.launch {
            val id = repository.addBikeWithDefaultSchedule(
                name = name,
                brand = brand,
                model = model,
                plateNumber = plateNumber,
                year = year,
                vehicleType = vehicleType,
                currentOdoKm = currentOdoKm,
                photoUri = photoUri,
                hasCoolant = hasCoolant
            )
            preferencesRepository.setSelectedBikeId(id)
        }
    }

    fun updateBike(bike: MotorcycleEntity) {
        viewModelScope.launch { repository.updateBike(bike) }
    }

    fun deleteBike(bike: MotorcycleEntity) {
        viewModelScope.launch { repository.deleteBike(bike) }
    }

    fun updateOdoKm(newOdoKm: Int) {
        val bikeId = uiState.value.selectedBike?.id ?: return
        viewModelScope.launch { repository.updateOdoKm(bikeId, newOdoKm) }
    }

    fun bumpOdoKm(deltaKm: Int) {
        val bikeId = uiState.value.selectedBike?.id ?: return
        viewModelScope.launch { repository.bumpOdoKm(bikeId, deltaKm) }
    }

    fun quickCompleteMaintenance(item: MaintenanceItemEntity, costVnd: Long, shopName: String) {
        val odo = uiState.value.selectedBike?.currentOdoKm ?: item.lastDoneKm
        viewModelScope.launch {
            repository.quickCompleteMaintenanceItem(item, odo, costVnd, shopName)
        }
    }

    fun saveMaintenanceItem(item: MaintenanceItemEntity) {
        viewModelScope.launch { repository.saveMaintenanceItem(item) }
    }

    fun deleteMaintenanceItem(item: MaintenanceItemEntity) {
        viewModelScope.launch { repository.deleteMaintenanceItem(item) }
    }

    fun logService(
        date: Long,
        odoKm: Int,
        selectedItems: List<MaintenanceItemEntity>,
        customTitle: String,
        category: ExpenseCategory,
        totalCostVnd: Long,
        shopName: String,
        notes: String,
        receiptPhotoUri: String?
    ) {
        val bikeId = uiState.value.selectedBike?.id ?: return
        viewModelScope.launch {
            repository.logServiceAndResetItems(
                bikeId = bikeId,
                date = date,
                odoKm = odoKm,
                selectedItems = selectedItems,
                customTitle = customTitle,
                category = category,
                totalCostVnd = totalCostVnd,
                shopName = shopName,
                notes = notes,
                receiptPhotoUri = receiptPhotoUri
            )
        }
    }

    fun deleteServiceRecord(record: ServiceRecordEntity) {
        viewModelScope.launch { repository.deleteServiceRecord(record) }
    }

    fun addFuelLog(
        date: Long,
        odoKm: Int,
        liters: Double,
        pricePerLiterVnd: Long,
        totalCostVnd: Long,
        isFullTank: Boolean,
        stationName: String
    ) {
        val bikeId = uiState.value.selectedBike?.id ?: return
        viewModelScope.launch {
            repository.addFuelLog(
                bikeId = bikeId,
                date = date,
                odoKm = odoKm,
                liters = liters,
                pricePerLiterVnd = pricePerLiterVnd,
                totalCostVnd = totalCostVnd,
                isFullTank = isFullTank,
                stationName = stationName
            )
        }
    }

    fun deleteFuelLog(log: FuelLogEntity) {
        viewModelScope.launch { repository.deleteFuelLog(log) }
    }

    fun saveDocument(doc: BikeDocumentEntity) {
        viewModelScope.launch { repository.saveDocument(doc) }
    }

    fun deleteDocument(doc: BikeDocumentEntity) {
        viewModelScope.launch { repository.deleteDocument(doc) }
    }

    fun saveParkingSpot(locationNote: String, floorOrSlot: String, photoUri: String?) {
        val bikeId = uiState.value.selectedBike?.id ?: return
        viewModelScope.launch {
            repository.saveParkingSpot(bikeId, locationNote, floorOrSlot, photoUri)
        }
    }

    fun clearParkingSpot() {
        val bikeId = uiState.value.selectedBike?.id ?: return
        viewModelScope.launch { repository.clearParkingSpot(bikeId) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun updateReminderSettings(beforeKm: Int, beforeDays: Int, enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setReminderThresholds(beforeKm, beforeDays, enabled)
        }
    }

    fun setSosPhoneNumber(phone: String) {
        viewModelScope.launch { preferencesRepository.setSosPhoneNumber(phone) }
    }

    fun seedDemoData() {
        viewModelScope.launch {
            val firstId = repository.seedDemoData()
            preferencesRepository.setSelectedBikeId(firstId)
        }
    }

    class Factory(
        private val repository: MotoCareRepository,
        private val preferencesRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MotoCareViewModel(repository, preferencesRepository) as T
        }
    }
}
