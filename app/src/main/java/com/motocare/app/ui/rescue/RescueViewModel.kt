package com.motocare.app.ui.rescue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motocare.app.data.nearby.NearbyPlace
import com.motocare.app.data.nearby.NearbyRepairService
import com.motocare.app.data.nearby.PlaceCategory
import com.motocare.app.data.nearby.UserCoordinates
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RescueUiState(
    val loading: Boolean = false,
    val coordinates: UserCoordinates? = null,
    val radiusMeters: Int = 5000,
    val selectedCategory: PlaceCategory? = null,
    val allPlaces: List<NearbyPlace> = emptyList(),
    val error: String? = null,
    val hasSearched: Boolean = false,
) {
    val filteredPlaces: List<NearbyPlace>
        get() = if (selectedCategory == null) {
            allPlaces
        } else {
            allPlaces.filter { it.category == selectedCategory }
        }
}

class RescueViewModel(
    private val service: NearbyRepairService,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RescueUiState())
    val uiState: StateFlow<RescueUiState> = _uiState.asStateFlow()

    fun loadNearby(radiusMeters: Int = _uiState.value.radiusMeters) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    loading = true,
                    radiusMeters = radiusMeters,
                    error = null,
                )
            }

            val coords = service.getCurrentLocation()
            if (coords == null) {
                _uiState.update {
                    it.copy(
                        loading = false,
                        hasSearched = true,
                        error = "Unable to get GPS location. Please enable Location services and try again, or tap \"Google Maps\" above.",
                    )
                }
                return@launch
            }

            _uiState.update { it.copy(coordinates = coords) }

            service.searchNearby(coords, radiusMeters)
                .onSuccess { places ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            allPlaces = places,
                            hasSearched = true,
                            error = null,
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            hasSearched = true,
                            error = "Could not load nearby shops (${err.message ?: "network error"}). You can still open Google Maps or call roadside assistance.",
                        )
                    }
                }
        }
    }

    fun selectCategory(category: PlaceCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }
}
