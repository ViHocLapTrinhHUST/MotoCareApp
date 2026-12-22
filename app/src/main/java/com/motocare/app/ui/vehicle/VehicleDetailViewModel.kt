package com.motocare.app.ui.vehicle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motocare.app.data.MotoRepository
import com.motocare.app.data.ServiceRecord
import com.motocare.app.data.Vehicle
import com.motocare.app.domain.CostStats
import com.motocare.app.domain.Reminder
import com.motocare.app.domain.ReminderCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailUiState(
    val vehicle: Vehicle? = null,
    val records: List<ServiceRecord> = emptyList(),
    val reminders: List<Reminder> = emptyList(),
    val stats: CostStats = CostStats(),
    val loaded: Boolean = false,
)

class VehicleDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: MotoRepository,
) : ViewModel() {

    val vehicleId: Long = checkNotNull(savedStateHandle.get<Long>("vehicleId"))

    val uiState: StateFlow<DetailUiState> =
        combine(repository.vehicle(vehicleId), repository.records(vehicleId)) { vehicle, records ->
            DetailUiState(
                vehicle = vehicle,
                records = records,
                reminders = vehicle?.let { ReminderCalculator.compute(it, records) }.orEmpty(),
                stats = CostStats.from(records),
                loaded = true,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState())

    fun updateKm(km: Int) {
        viewModelScope.launch { repository.updateKm(vehicleId, km) }
    }

    fun deleteVehicle(onDone: () -> Unit) {
        val vehicle = uiState.value.vehicle ?: return
        viewModelScope.launch {
            repository.deleteVehicle(vehicle)
            onDone()
        }
    }
}
