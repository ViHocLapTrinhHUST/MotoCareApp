package com.motocare.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VehicleDao {
    @Query("SELECT * FROM vehicles ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<Vehicle>>

    @Query("SELECT * FROM vehicles WHERE id = :id")
    fun observe(id: Long): Flow<Vehicle?>

    @Query("SELECT * FROM vehicles WHERE id = :id")
    suspend fun get(id: Long): Vehicle?

    @Insert
    suspend fun insert(vehicle: Vehicle): Long

    @Update
    suspend fun update(vehicle: Vehicle)

    @Delete
    suspend fun delete(vehicle: Vehicle)

    @Query("SELECT * FROM vehicles ORDER BY createdAt ASC")
    suspend fun getAll(): List<Vehicle>

    @Query("DELETE FROM vehicles")
    suspend fun deleteAll()

    @Query("UPDATE vehicles SET currentKm = :km WHERE id = :id")
    suspend fun updateKm(id: Long, km: Int)
}

@Dao
interface ServiceRecordDao {
    @Query("SELECT * FROM service_records ORDER BY dateEpochDay DESC, km DESC")
    fun observeAll(): Flow<List<ServiceRecord>>

    @Query("SELECT * FROM service_records WHERE vehicleId = :vehicleId ORDER BY dateEpochDay DESC, km DESC")
    fun observeForVehicle(vehicleId: Long): Flow<List<ServiceRecord>>

    @Query("SELECT * FROM service_records WHERE id = :id")
    suspend fun get(id: Long): ServiceRecord?

    @Insert
    suspend fun insert(record: ServiceRecord): Long

    @Update
    suspend fun update(record: ServiceRecord)

    @Query("SELECT * FROM service_records ORDER BY dateEpochDay DESC, km DESC")
    suspend fun getAll(): List<ServiceRecord>

    @Query("DELETE FROM service_records")
    suspend fun deleteAll()

    @Delete
    suspend fun delete(record: ServiceRecord)
}
