package com.motocare.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "vehicles")
data class Vehicle(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val brand: String,
    val plate: String,
    val year: Int?,
    val currentKm: Int,
    /** true = xe tay ga, false = xe số / côn tay */
    val isScooter: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "service_records",
    foreignKeys = [
        ForeignKey(
            entity = Vehicle::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("vehicleId")],
)
data class ServiceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    /** Tên enum của [com.motocare.app.domain.ServiceType] */
    val type: String,
    /** Ngày bảo dưỡng, lưu dạng epochDay (LocalDate.toEpochDay) */
    val dateEpochDay: Long,
    val km: Int,
    /** Chi phí (VNĐ) */
    val cost: Long,
    val garage: String = "",
    val note: String = "",
)
