package com.example.myapplication.util

import com.example.myapplication.data.local.entity.MaintenanceItemEntity
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.min

enum class HealthStatus {
    GOOD,
    DUE_SOON,
    OVERDUE
}

data class MaintenanceComputedState(
    val item: MaintenanceItemEntity,
    val remainingKm: Int?,
    val remainingDays: Int?,
    val wearRatio: Float, // 0f = freshly done, 1f = due now, >1f = overdue
    val status: HealthStatus
)

object Formatters {
    private val vnSymbols = DecimalFormatSymbols(Locale("vi", "VN")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    private val integerFmt = DecimalFormat("#,###", vnSymbols)
    private val decimal1Fmt = DecimalFormat("#,##0.0", vnSymbols)
    private val decimal2Fmt = DecimalFormat("#,##0.00", vnSymbols)

    fun formatVnd(amount: Long): String = "${integerFmt.format(amount)}đ"

    fun formatVndCompact(amount: Long): String {
        return when {
            amount >= 1_000_000L -> "${decimal1Fmt.format(amount / 1_000_000.0)}tr"
            amount >= 1_000L -> "${integerFmt.format(amount / 1_000L)}k"
            else -> "${amount}đ"
        }
    }

    fun formatKm(km: Int): String = "${integerFmt.format(km)} km"

    fun formatNumber(num: Int): String = integerFmt.format(num)

    fun formatDecimal1(value: Double): String = decimal1Fmt.format(value)

    fun formatDecimal2(value: Double): String = decimal2Fmt.format(value)

    fun formatDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("vi", "VN"))
        return sdf.format(Date(millis))
    }

    fun formatDateTime(millis: Long): String {
        val sdf = SimpleDateFormat("HH:mm · dd/MM", Locale("vi", "VN"))
        return sdf.format(Date(millis))
    }

    fun formatMonthShort(year: Int, monthZeroBased: Int): String {
        return "T${monthZeroBased + 1}"
    }

    fun daysUntil(targetMillis: Long, nowMillis: Long = System.currentTimeMillis()): Int {
        val diff = targetMillis - nowMillis
        return TimeUnit.MILLISECONDS.toDays(diff).toInt()
    }

    fun computeMaintenanceState(
        item: MaintenanceItemEntity,
        currentOdoKm: Int,
        notifyBeforeKm: Int = 200,
        notifyBeforeDays: Int = 7,
        nowMillis: Long = System.currentTimeMillis()
    ): MaintenanceComputedState {
        val kmRatio: Float?
        val remainingKm: Int?
        if (item.intervalKm != null && item.intervalKm > 0) {
            val driven = max(0, currentOdoKm - item.lastDoneKm)
            remainingKm = item.intervalKm - driven
            kmRatio = driven.toFloat() / item.intervalKm.toFloat()
        } else {
            remainingKm = null
            kmRatio = null
        }

        val dayRatio: Float?
        val remainingDays: Int?
        if (item.intervalDays != null && item.intervalDays > 0) {
            val elapsedDays = max(0L, TimeUnit.MILLISECONDS.toDays(nowMillis - item.lastDoneDate)).toInt()
            remainingDays = item.intervalDays - elapsedDays
            dayRatio = elapsedDays.toFloat() / item.intervalDays.toFloat()
        } else {
            remainingDays = null
            dayRatio = null
        }

        val wearRatio = max(kmRatio ?: 0f, dayRatio ?: 0f)

        val isOverdue = (remainingKm != null && remainingKm <= 0) ||
            (remainingDays != null && remainingDays <= 0)

        val isDueSoon = !isOverdue && (
            (remainingKm != null && remainingKm <= notifyBeforeKm) ||
                (remainingDays != null && remainingDays <= notifyBeforeDays) ||
                wearRatio >= 0.85f
            )

        val status = when {
            isOverdue -> HealthStatus.OVERDUE
            isDueSoon -> HealthStatus.DUE_SOON
            else -> HealthStatus.GOOD
        }

        return MaintenanceComputedState(
            item = item,
            remainingKm = remainingKm,
            remainingDays = remainingDays,
            wearRatio = min(wearRatio, 1.5f),
            status = status
        )
    }

    fun startOfCurrentMonthMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun parseDateOrNull(text: String): Long? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null
        return runCatching {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("vi", "VN"))
            sdf.isLenient = false
            sdf.parse(trimmed)?.time
        }.getOrNull()
    }
}
