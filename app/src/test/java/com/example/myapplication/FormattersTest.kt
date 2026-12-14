package com.example.myapplication

import com.example.myapplication.data.local.entity.MaintenanceItemEntity
import com.example.myapplication.util.Formatters
import com.example.myapplication.util.HealthStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.concurrent.TimeUnit

class FormattersTest {

    @Test
    fun computeMaintenanceState_detectsGoodDueSoonAndOverdueByKm() {
        val now = 1_750_000_000_000L
        val item = MaintenanceItemEntity(
            id = 1,
            bikeId = 1,
            code = "ENGINE_OIL",
            name = "Nhớt máy",
            intervalKm = 1500,
            intervalDays = 90,
            lastDoneKm = 10_000,
            lastDoneDate = now - TimeUnit.DAYS.toMillis(10)
        )

        val good = Formatters.computeMaintenanceState(item, currentOdoKm = 10_500, nowMillis = now)
        assertEquals(HealthStatus.GOOD, good.status)
        assertEquals(1000, good.remainingKm)

        val dueSoon = Formatters.computeMaintenanceState(item, currentOdoKm = 11_350, nowMillis = now)
        assertEquals(HealthStatus.DUE_SOON, dueSoon.status)
        assertEquals(150, dueSoon.remainingKm)

        val overdue = Formatters.computeMaintenanceState(item, currentOdoKm = 11_620, nowMillis = now)
        assertEquals(HealthStatus.OVERDUE, overdue.status)
        assertEquals(-120, overdue.remainingKm)
    }

    @Test
    fun computeMaintenanceState_triggersByDaysWhenTimeComesFirst() {
        val now = 1_750_000_000_000L
        val item = MaintenanceItemEntity(
            id = 2,
            bikeId = 1,
            code = "BATTERY",
            name = "Bình ắc quy",
            intervalKm = null,
            intervalDays = 365,
            lastDoneKm = 10_000,
            lastDoneDate = now - TimeUnit.DAYS.toMillis(360)
        )

        val dueSoon = Formatters.computeMaintenanceState(item, currentOdoKm = 10_100, notifyBeforeDays = 7, nowMillis = now)
        assertEquals(HealthStatus.DUE_SOON, dueSoon.status)
        assertEquals(5, dueSoon.remainingDays)
    }

    @Test
    fun parseDateOrNull_handlesValidAndInvalidDates() {
        assertNotNull(Formatters.parseDateOrNull("25/12/2027"))
        assertNull(Formatters.parseDateOrNull("32/13/2027"))
        assertNull(Formatters.parseDateOrNull(""))
    }
}
