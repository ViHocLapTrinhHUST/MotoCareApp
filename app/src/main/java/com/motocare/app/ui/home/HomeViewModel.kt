package com.motocare.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motocare.app.data.MotoRepository
import com.motocare.app.data.Vehicle
import com.motocare.app.domain.Reminder
import com.motocare.app.domain.ReminderCalculator
import com.motocare.app.domain.ReminderStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class VehicleSummary(
    val vehicle: Vehicle,
    val overdue: Int,
    val soon: Int,
    val nextReminder: Reminder?,
    val totalCost: Long,
)

data class HomeUiState(
    val items: List<VehicleSummary> = emptyList(),
    val loaded: Boolean = false,
) {
    val totalOverdue get() = items.sumOf { it.overdue }
    val totalSoon get() = items.sumOf { it.soon }
}

class HomeViewModel(repository: MotoRepository) : ViewModel() {

    val uiState: StateFlow<HomeUiState> =
        combine(repository.vehicles(), repository.allRecords()) { vehicles, records ->
            val byVehicle = records.groupBy { it.vehicleId }
            HomeUiState(
                items = vehicles.map { v ->
                    val vehicleRecords = byVehicle[v.id].orEmpty()
                    val reminders = ReminderCalculator.compute(v, vehicleRecords)
                    VehicleSummary(
                        vehicle = v,
                        overdue = reminders.count { it.status == ReminderStatus.OVERDUE },
                        soon = reminders.count { it.status == ReminderStatus.SOON },
                        nextReminder = reminders.firstOrNull {
                            it.status == ReminderStatus.OVERDUE || it.status == ReminderStatus.SOON
                        },
                        totalCost = vehicleRecords.sumOf { it.cost },
                    )
                },
                loaded = true,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}
