package com.motocare.app.ui.vehicle

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motocare.app.data.MotoRepository
import com.motocare.app.data.Vehicle
import kotlinx.coroutines.launch
import java.time.LocalDate

data class VehicleForm(
    val name: String = "",
    val brand: String = "",
    val plate: String = "",
    val year: String = "",
    val currentKm: String = "",
    val isScooter: Boolean = true,
    val showErrors: Boolean = false,
) {
    val nameError get() = name.isBlank()
    val kmError get() = currentKm.toIntOrNull() == null
    val yearError get() = year.isNotBlank() && year.toIntOrNull()?.let { it !in 1950..LocalDate.now().year + 1 } != false
    val isValid get() = !nameError && !kmError && !yearError
}

class VehicleEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: MotoRepository,
) : ViewModel() {

    private val vehicleId: Long = savedStateHandle.get<Long>("vehicleId") ?: -1L
    val isNew: Boolean = vehicleId <= 0L

    private var original: Vehicle? = null

    var form by mutableStateOf(VehicleForm())
        private set

    var loading by mutableStateOf(!isNew)
        private set

    init {
        if (!isNew) {
            viewModelScope.launch {
                repository.getVehicle(vehicleId)?.let { v ->
                    original = v
                    form = VehicleForm(
                        name = v.name,
                        brand = v.brand,
                        plate = v.plate,
                        year = v.year?.toString().orEmpty(),
                        currentKm = v.currentKm.toString(),
                        isScooter = v.isScooter,
                    )
                }
                loading = false
            }
        }
    }

    fun update(transform: VehicleForm.() -> VehicleForm) {
        form = form.transform()
    }

    fun save(onSaved: (id: Long, isNew: Boolean) -> Unit) {
        if (!form.isValid) {
            form = form.copy(showErrors = true)
            return
        }
        viewModelScope.launch {
            val base = original
            val vehicle = Vehicle(
                id = base?.id ?: 0L,
                name = form.name.trim(),
                brand = form.brand.trim(),
                plate = form.plate.trim().uppercase(),
                year = form.year.toIntOrNull(),
                currentKm = form.currentKm.toInt(),
                isScooter = form.isScooter,
                createdAt = base?.createdAt ?: System.currentTimeMillis(),
            )
            val id = repository.saveVehicle(vehicle)
            onSaved(id, isNew)
        }
    }
}
