package com.motocare.app.ui.record

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motocare.app.data.MotoRepository
import com.motocare.app.data.ServiceRecord
import com.motocare.app.domain.ServiceType
import kotlinx.coroutines.launch
import java.time.LocalDate

data class RecordForm(
    val type: ServiceType = ServiceType.ENGINE_OIL,
    val dateEpochDay: Long = LocalDate.now().toEpochDay(),
    val km: String = "",
    val cost: String = "",
    val garage: String = "",
    val note: String = "",
    val showErrors: Boolean = false,
) {
    val kmError get() = km.toIntOrNull() == null
    val isValid get() = !kmError
}

class RecordEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: MotoRepository,
) : ViewModel() {

    private val vehicleId: Long = savedStateHandle.get<Long>("vehicleId") ?: -1L
    private val recordId: Long = savedStateHandle.get<Long>("recordId") ?: -1L
    private val presetType: String? = savedStateHandle.get<String>("type")

    val isNew: Boolean = recordId <= 0L

    private var original: ServiceRecord? = null

    var form by mutableStateOf(RecordForm())
        private set

    var availableTypes by mutableStateOf(ServiceType.entries.toList())
        private set

    var currentKm by mutableStateOf<Int?>(null)
        private set

    var loading by mutableStateOf(true)
        private set

    init {
        viewModelScope.launch {
            val vehicle = repository.getVehicle(vehicleId)
            if (vehicle != null) {
                availableTypes = ServiceType.forVehicle(vehicle.isScooter)
                currentKm = vehicle.currentKm
            }
            form = if (isNew) {
                RecordForm(
                    type = presetType?.let { ServiceType.fromName(it) } ?: ServiceType.ENGINE_OIL,
                    km = vehicle?.currentKm?.toString().orEmpty(),
                )
            } else {
                val r = repository.getRecord(recordId)
                original = r
                if (r == null) RecordForm() else RecordForm(
                    type = ServiceType.fromName(r.type),
                    dateEpochDay = r.dateEpochDay,
                    km = r.km.toString(),
                    cost = if (r.cost == 0L) "" else r.cost.toString(),
                    garage = r.garage,
                    note = r.note,
                )
            }
            loading = false
        }
    }

    fun update(transform: RecordForm.() -> RecordForm) {
        form = form.transform()
    }

    fun save(onDone: () -> Unit) {
        if (!form.isValid) {
            form = form.copy(showErrors = true)
            return
        }
        viewModelScope.launch {
            repository.saveRecord(
                ServiceRecord(
                    id = original?.id ?: 0L,
                    vehicleId = original?.vehicleId ?: vehicleId,
                    type = form.type.name,
                    dateEpochDay = form.dateEpochDay,
                    km = form.km.toInt(),
                    cost = form.cost.toLongOrNull() ?: 0L,
                    garage = form.garage.trim(),
                    note = form.note.trim(),
                )
            )
            onDone()
        }
    }

    fun delete(onDone: () -> Unit) {
        val r = original ?: return
        viewModelScope.launch {
            repository.deleteRecord(r)
            onDone()
        }
    }
}
