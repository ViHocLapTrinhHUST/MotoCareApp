package com.example.myapplication.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.myapplication.data.local.dao.MotoCareDao
import com.example.myapplication.data.local.entity.BikeDocumentEntity
import com.example.myapplication.data.local.entity.DocumentType
import com.example.myapplication.data.local.entity.ExpenseCategory
import com.example.myapplication.data.local.entity.FuelLogEntity
import com.example.myapplication.data.local.entity.MaintenanceItemEntity
import com.example.myapplication.data.local.entity.MotorcycleEntity
import com.example.myapplication.data.local.entity.ParkingSpotEntity
import com.example.myapplication.data.local.entity.ServiceRecordEntity
import com.example.myapplication.data.local.entity.VehicleType

class MotoConverters {
    @TypeConverter
    fun fromVehicleType(value: VehicleType): String = value.name

    @TypeConverter
    fun toVehicleType(value: String): VehicleType =
        runCatching { VehicleType.valueOf(value) }.getOrDefault(VehicleType.SCOOTER)

    @TypeConverter
    fun fromExpenseCategory(value: ExpenseCategory): String = value.name

    @TypeConverter
    fun toExpenseCategory(value: String): ExpenseCategory =
        runCatching { ExpenseCategory.valueOf(value) }.getOrDefault(ExpenseCategory.MAINTENANCE)

    @TypeConverter
    fun fromDocumentType(value: DocumentType): String = value.name

    @TypeConverter
    fun toDocumentType(value: String): DocumentType =
        runCatching { DocumentType.valueOf(value) }.getOrDefault(DocumentType.OTHER)
}

@Database(
    entities = [
        MotorcycleEntity::class,
        MaintenanceItemEntity::class,
        ServiceRecordEntity::class,
        FuelLogEntity::class,
        BikeDocumentEntity::class,
        ParkingSpotEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(MotoConverters::class)
abstract class MotoCareDatabase : RoomDatabase() {
    abstract fun motoCareDao(): MotoCareDao

    companion object {
        @Volatile
        private var INSTANCE: MotoCareDatabase? = null

        fun getInstance(context: Context): MotoCareDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MotoCareDatabase::class.java,
                    "so_xe_motocare.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
