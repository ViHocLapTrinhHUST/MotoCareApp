package com.motocare.app.domain

import com.motocare.app.data.ServiceRecord
import com.motocare.app.data.Vehicle
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class ReminderStatus { OVERDUE, SOON, OK, NO_DATA }

data class Reminder(
    val type: ServiceType,
    val status: ReminderStatus,
    val lastRecord: ServiceRecord?,
    val dueKm: Int?,
    val remainingKm: Int?,
    val dueDate: LocalDate?,
    val daysLeft: Long?,
    /** Mức "đã dùng" của chu kỳ, 0f..1f */
    val progress: Float,
)

object ReminderCalculator {

    private const val SOON_DAYS = 14L

    fun compute(
        vehicle: Vehicle,
        records: List<ServiceRecord>,
        today: LocalDate = LocalDate.now(),
    ): List<Reminder> {
        val latestByType = records
            .filter { it.vehicleId == vehicle.id }
            .groupBy { ServiceType.fromName(it.type) }
            .mapValues { (_, list) ->
                list.maxWith(compareBy<ServiceRecord>({ it.dateEpochDay }, { it.km }))
            }

        return ServiceType.forVehicle(vehicle.isScooter)
            .filter { it.hasInterval }
            .map { type -> build(type, latestByType[type], vehicle.currentKm, today) }
            .sortedWith(
                compareBy<Reminder>({ it.status.ordinal }, { -it.progress })
            )
    }

    private fun build(
        type: ServiceType,
        last: ServiceRecord?,
        currentKm: Int,
        today: LocalDate,
    ): Reminder {
        if (last == null) {
            return Reminder(type, ReminderStatus.NO_DATA, null, null, null, null, null, 0f)
        }

        val lastDate = LocalDate.ofEpochDay(last.dateEpochDay)

        val dueKm = type.intervalKm?.let { last.km + it }
        val remainingKm = dueKm?.let { it - currentKm }
        val kmProgress = type.intervalKm?.let { (currentKm - last.km).toFloat() / it } ?: 0f

        val dueDate = type.intervalMonths?.let { lastDate.plusMonths(it.toLong()) }
        val daysLeft = dueDate?.let { ChronoUnit.DAYS.between(today, it) }
        val timeProgress = dueDate?.let {
            val total = ChronoUnit.DAYS.between(lastDate, it).coerceAtLeast(1)
            ChronoUnit.DAYS.between(lastDate, today).toFloat() / total
        } ?: 0f

        val soonKmThreshold = type.intervalKm?.let { (it / 10).coerceAtLeast(150) } ?: 0

        val status = when {
            (remainingKm != null && remainingKm <= 0) || (daysLeft != null && daysLeft <= 0) ->
                ReminderStatus.OVERDUE
            (remainingKm != null && remainingKm <= soonKmThreshold) ||
                (daysLeft != null && daysLeft <= SOON_DAYS) ->
                ReminderStatus.SOON
            else -> ReminderStatus.OK
        }

        return Reminder(
            type = type,
            status = status,
            lastRecord = last,
            dueKm = dueKm,
            remainingKm = remainingKm,
            dueDate = dueDate,
            daysLeft = daysLeft,
            progress = maxOf(kmProgress, timeProgress).coerceIn(0f, 1f),
        )
    }
}

data class CostStats(
    val total: Long = 0,
    val thisYear: Long = 0,
    val count: Int = 0,
    val byType: List<Pair<ServiceType, Long>> = emptyList(),
) {
    companion object {
        fun from(records: List<ServiceRecord>, today: LocalDate = LocalDate.now()): CostStats {
            val year = today.year
            return CostStats(
                total = records.sumOf { it.cost },
                thisYear = records
                    .filter { LocalDate.ofEpochDay(it.dateEpochDay).year == year }
                    .sumOf { it.cost },
                count = records.size,
                byType = records
                    .groupBy { ServiceType.fromName(it.type) }
                    .map { (type, list) -> type to list.sumOf { it.cost } }
                    .sortedByDescending { it.second },
            )
        }
    }
}
