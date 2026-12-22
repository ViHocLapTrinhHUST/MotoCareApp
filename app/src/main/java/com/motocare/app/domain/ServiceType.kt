package com.motocare.app.domain

enum class Applicability { ALL, SCOOTER, MANUAL }

/**
 * Các hạng mục bảo dưỡng với chu kỳ khuyến nghị (km / tháng).
 * Con số mang tính tham khảo cho xe máy phổ thông ở VN — chỉnh tuỳ theo sổ bảo dưỡng xe của bạn.
 */
enum class ServiceType(
    val label: String,
    val intervalKm: Int?,
    val intervalMonths: Int?,
    val applicability: Applicability = Applicability.ALL,
) {
    ENGINE_OIL("Engine Oil Change", 1500, 3),
    GEAR_OIL("Gear Oil Change", 6000, 12, Applicability.SCOOTER),
    GENERAL("Periodic Maintenance", 4000, 6),
    CHAIN("Chain Cleaning & Adjustment", 1000, null, Applicability.MANUAL),
    AIR_FILTER("Air Filter Replacement", 8000, 12),
    SPARK_PLUG("Spark Plug Replacement", 8000, 12),
    BRAKE("Brake Pads / Fluid", 10000, 12),
    DRIVE_BELT("Drive Belt Replacement", 20000, 24, Applicability.SCOOTER),
    COOLANT("Coolant Flush", 20000, 24),
    TIRES("Tire Replacement", 20000, 36),
    BATTERY("Battery Check", null, 12),
    OTHER("Other", null, null);

    val hasInterval: Boolean get() = intervalKm != null || intervalMonths != null

    fun appliesTo(isScooter: Boolean): Boolean = when (applicability) {
        Applicability.ALL -> true
        Applicability.SCOOTER -> isScooter
        Applicability.MANUAL -> !isScooter
    }

    val intervalText: String
        get() = listOfNotNull(
            intervalKm?.let { "%,d km".format(it) },
            intervalMonths?.let { if (it == 1) "1 month" else "$it months" },
        ).joinToString(" or ").ifEmpty { "As needed" }

    companion object {
        fun fromName(name: String?): ServiceType =
            entries.firstOrNull { it.name == name } ?: OTHER

        fun forVehicle(isScooter: Boolean): List<ServiceType> =
            entries.filter { it.appliesTo(isScooter) }
    }
}
