package com.example.myapplication.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class VehicleType(val labelVi: String) {
    SCOOTER("Xe tay ga"),
    UNDERBONE("Xe số"),
    MANUAL("Xe côn tay"),
    ELECTRIC("Xe máy điện")
}

enum class ExpenseCategory(val labelVi: String) {
    MAINTENANCE("Bảo dưỡng"),
    REPAIR("Sửa chữa"),
    PARTS("Phụ tùng"),
    WASH("Rửa xe"),
    PARKING("Gửi xe"),
    OTHER("Khác")
}

enum class DocumentType(val labelVi: String) {
    REGISTRATION("Đăng ký xe (Cà vẹt)"),
    INSURANCE("Bảo hiểm TNDS"),
    LICENSE("Giấy phép lái xe"),
    OTHER("Giấy tờ khác")
}

@Entity(tableName = "motorcycles")
data class MotorcycleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val brand: String,
    val model: String,
    val plateNumber: String,
    val year: Int,
    val vehicleType: VehicleType,
    val currentOdoKm: Int,
    val photoUri: String? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "maintenance_items",
    foreignKeys = [
        ForeignKey(
            entity = MotorcycleEntity::class,
            parentColumns = ["id"],
            childColumns = ["bikeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("bikeId")]
)
data class MaintenanceItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val bikeId: Long,
    val code: String,
    val name: String,
    val intervalKm: Int?,
    val intervalDays: Int?,
    val lastDoneKm: Int,
    val lastDoneDate: Long,
    val isEnabled: Boolean = true
)

@Entity(
    tableName = "service_records",
    foreignKeys = [
        ForeignKey(
            entity = MotorcycleEntity::class,
            parentColumns = ["id"],
            childColumns = ["bikeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("bikeId")]
)
data class ServiceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val bikeId: Long,
    val date: Long,
    val odoKm: Int,
    val title: String,
    val itemNames: String,
    val category: ExpenseCategory,
    val totalCostVnd: Long,
    val shopName: String = "",
    val notes: String = "",
    val receiptPhotoUri: String? = null
)

@Entity(
    tableName = "fuel_logs",
    foreignKeys = [
        ForeignKey(
            entity = MotorcycleEntity::class,
            parentColumns = ["id"],
            childColumns = ["bikeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("bikeId")]
)
data class FuelLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val bikeId: Long,
    val date: Long,
    val odoKm: Int,
    val liters: Double,
    val pricePerLiterVnd: Long,
    val totalCostVnd: Long,
    val isFullTank: Boolean = true,
    val stationName: String = ""
)

@Entity(
    tableName = "bike_documents",
    foreignKeys = [
        ForeignKey(
            entity = MotorcycleEntity::class,
            parentColumns = ["id"],
            childColumns = ["bikeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("bikeId")]
)
data class BikeDocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val bikeId: Long,
    val docType: DocumentType,
    val title: String,
    val docNumber: String = "",
    val expiryDate: Long? = null,
    val photoUri: String? = null,
    val notes: String = ""
)

@Entity(
    tableName = "parking_spots",
    foreignKeys = [
        ForeignKey(
            entity = MotorcycleEntity::class,
            parentColumns = ["id"],
            childColumns = ["bikeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["bikeId"], unique = true)]
)
data class ParkingSpotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val bikeId: Long,
    val locationNote: String,
    val floorOrSlot: String = "",
    val photoUri: String? = null,
    val savedAt: Long = System.currentTimeMillis()
)
