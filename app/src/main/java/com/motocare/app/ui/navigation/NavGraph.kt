package com.motocare.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.motocare.app.ui.home.HomeScreen
import com.motocare.app.ui.record.RecordEditScreen
import com.motocare.app.ui.rescue.RescueScreen
import com.motocare.app.ui.vehicle.VehicleDetailScreen
import com.motocare.app.ui.vehicle.VehicleEditScreen

object Routes {
    const val HOME = "home"
    const val RESCUE = "rescue"
    const val VEHICLE_EDIT = "vehicle_edit?vehicleId={vehicleId}"
    const val VEHICLE_DETAIL = "vehicle/{vehicleId}"
    const val RECORD_EDIT = "record_edit?vehicleId={vehicleId}&recordId={recordId}&type={type}"

    fun vehicleEdit(vehicleId: Long? = null) =
        if (vehicleId == null) "vehicle_edit" else "vehicle_edit?vehicleId=$vehicleId"

    fun vehicleDetail(vehicleId: Long) = "vehicle/$vehicleId"

    fun recordEdit(vehicleId: Long, recordId: Long? = null, type: String? = null): String {
        val params = buildList {
            add("vehicleId=$vehicleId")
            recordId?.let { add("recordId=$it") }
            type?.let { add("type=$it") }
        }
        return "record_edit?" + params.joinToString("&")
    }
}

@Composable
fun MotoCareNavHost() {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                onAddVehicle = { nav.navigate(Routes.vehicleEdit()) },
                onOpenVehicle = { nav.navigate(Routes.vehicleDetail(it)) },
                onOpenRescue = { nav.navigate(Routes.RESCUE) },
            )
        }

        composable(Routes.RESCUE) {
            RescueScreen(onBack = { nav.popBackStack() })
        }

        composable(
            Routes.VEHICLE_EDIT,
            arguments = listOf(navArgument("vehicleId") {
                type = NavType.LongType; defaultValue = -1L
            }),
        ) {
            VehicleEditScreen(
                onBack = { nav.popBackStack() },
                onSaved = { id, isNew ->
                    if (isNew) {
                        nav.navigate(Routes.vehicleDetail(id)) { popUpTo(Routes.HOME) }
                    } else {
                        nav.popBackStack()
                    }
                },
            )
        }

        composable(
            Routes.VEHICLE_DETAIL,
            arguments = listOf(navArgument("vehicleId") { type = NavType.LongType }),
        ) {
            VehicleDetailScreen(
                onBack = { nav.popBackStack() },
                onEdit = { nav.navigate(Routes.vehicleEdit(it)) },
                onAddRecord = { vehicleId, type -> nav.navigate(Routes.recordEdit(vehicleId, type = type)) },
                onEditRecord = { vehicleId, recordId -> nav.navigate(Routes.recordEdit(vehicleId, recordId)) },
                onDeleted = { nav.popBackStack(Routes.HOME, inclusive = false) },
            )
        }

        composable(
            Routes.RECORD_EDIT,
            arguments = listOf(
                navArgument("vehicleId") { type = NavType.LongType; defaultValue = -1L },
                navArgument("recordId") { type = NavType.LongType; defaultValue = -1L },
                navArgument("type") { type = NavType.StringType; nullable = true; defaultValue = null },
            ),
        ) {
            RecordEditScreen(onDone = { nav.popBackStack() })
        }
    }
}
