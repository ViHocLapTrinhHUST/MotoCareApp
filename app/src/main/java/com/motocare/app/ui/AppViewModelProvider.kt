package com.motocare.app.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.motocare.app.MotoCareApp
import com.motocare.app.ui.home.HomeViewModel
import com.motocare.app.ui.record.RecordEditViewModel
import com.motocare.app.ui.rescue.RescueViewModel
import com.motocare.app.ui.vehicle.VehicleDetailViewModel
import com.motocare.app.ui.vehicle.VehicleEditViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { HomeViewModel(repository()) }
        initializer { VehicleDetailViewModel(createSavedStateHandle(), repository()) }
        initializer { VehicleEditViewModel(createSavedStateHandle(), repository()) }
        initializer { RecordEditViewModel(createSavedStateHandle(), repository()) }
        initializer { RescueViewModel(app().container.nearbyService) }
    }
}

private fun CreationExtras.app() =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MotoCareApp

private fun CreationExtras.repository() = app().container.repository
