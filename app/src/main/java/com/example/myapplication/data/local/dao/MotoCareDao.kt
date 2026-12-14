package com.example.myapplication.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.myapplication.data.local.entity.BikeDocumentEntity
import com.example.myapplication.data.local.entity.FuelLogEntity
import com.example.myapplication.data.local.entity.MaintenanceItemEntity
import com.example.myapplication.data.local.entity.MotorcycleEntity
import com.example.myapplication.data.local.entity.ParkingSpotEntity
import com.example.myapplication.data.local.entity.ServiceRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MotoCareDao {

    // Motorcycles
    @Query("SELECT * FROM motorcycles ORDER BY createdAt ASC")
    fun observeBikes(): Flow<List<MotorcycleEntity>>

    @Query("SELECT * FROM motorcycles ORDER BY createdAt ASC")
    suspend fun getAllBikesOnce(): List<MotorcycleEntity>

    @Query("SELECT * FROM motorcycles WHERE id = :bikeId")
    suspend fun getBikeById(bikeId: Long): MotorcycleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBike(bike: MotorcycleEntity): Long

    @Update
    suspend fun updateBike(bike: MotorcycleEntity)

    @Delete
    suspend fun deleteBike(bike: MotorcycleEntity)

    @Query("UPDATE motorcycles SET currentOdoKm = :odoKm WHERE id = :bikeId")
    suspend fun updateOdoKm(bikeId: Long, odoKm: Int)

    // Maintenance items
    @Query("SELECT * FROM maintenance_items WHERE bikeId = :bikeId ORDER BY id ASC")
    fun observeMaintenanceItems(bikeId: Long): Flow<List<MaintenanceItemEntity>>

    @Query("SELECT * FROM maintenance_items WHERE bikeId = :bikeId AND isEnabled = 1")
    suspend fun getEnabledMaintenanceItemsOnce(bikeId: Long): List<MaintenanceItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaintenanceItem(item: MaintenanceItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaintenanceItems(items: List<MaintenanceItemEntity>)

    @Update
    suspend fun updateMaintenanceItem(item: MaintenanceItemEntity)

    @Delete
    suspend fun deleteMaintenanceItem(item: MaintenanceItemEntity)

    // Service records
    @Query("SELECT * FROM service_records WHERE bikeId = :bikeId ORDER BY date DESC, id DESC")
    fun observeServiceRecords(bikeId: Long): Flow<List<ServiceRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServiceRecord(record: ServiceRecordEntity): Long

    @Delete
    suspend fun deleteServiceRecord(record: ServiceRecordEntity)

    // Fuel logs
    @Query("SELECT * FROM fuel_logs WHERE bikeId = :bikeId ORDER BY odoKm DESC, date DESC")
    fun observeFuelLogs(bikeId: Long): Flow<List<FuelLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFuelLog(log: FuelLogEntity): Long

    @Delete
    suspend fun deleteFuelLog(log: FuelLogEntity)

    // Documents
    @Query("SELECT * FROM bike_documents WHERE bikeId = :bikeId ORDER BY expiryDate IS NULL, expiryDate ASC")
    fun observeDocuments(bikeId: Long): Flow<List<BikeDocumentEntity>>

    @Query("SELECT * FROM bike_documents WHERE bikeId = :bikeId")
    suspend fun getDocumentsOnce(bikeId: Long): List<BikeDocumentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: BikeDocumentEntity): Long

    @Update
    suspend fun updateDocument(doc: BikeDocumentEntity)

    @Delete
    suspend fun deleteDocument(doc: BikeDocumentEntity)

    // Parking spot
    @Query("SELECT * FROM parking_spots WHERE bikeId = :bikeId LIMIT 1")
    fun observeParkingSpot(bikeId: Long): Flow<ParkingSpotEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertParkingSpot(spot: ParkingSpotEntity): Long

    @Query("DELETE FROM parking_spots WHERE bikeId = :bikeId")
    suspend fun clearParkingSpot(bikeId: Long)
}
