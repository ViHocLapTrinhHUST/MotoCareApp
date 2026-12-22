package com.motocare.app.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

class MotoRepository(private val db: AppDatabase) {
    private val vehicleDao = db.vehicleDao()
    private val recordDao = db.recordDao()

    fun vehicles(): Flow<List<Vehicle>> = vehicleDao.observeAll()
    fun vehicle(id: Long): Flow<Vehicle?> = vehicleDao.observe(id)
    fun allRecords(): Flow<List<ServiceRecord>> = recordDao.observeAll()
    fun records(vehicleId: Long): Flow<List<ServiceRecord>> = recordDao.observeForVehicle(vehicleId)

    suspend fun getVehicle(id: Long): Vehicle? = vehicleDao.get(id)

    /** Trả về id của xe vừa lưu. */
    suspend fun saveVehicle(vehicle: Vehicle): Long =
        if (vehicle.id == 0L) {
            vehicleDao.insert(vehicle)
        } else {
            vehicleDao.update(vehicle)
            vehicle.id
        }

    suspend fun deleteVehicle(vehicle: Vehicle) = vehicleDao.delete(vehicle)

    suspend fun updateKm(vehicleId: Long, km: Int) = vehicleDao.updateKm(vehicleId, km)

    suspend fun getRecord(id: Long): ServiceRecord? = recordDao.get(id)

    /** Lưu lần bảo dưỡng; nếu số km lớn hơn odo hiện tại thì cập nhật odo của xe. */
    suspend fun saveRecord(record: ServiceRecord) = db.withTransaction {
        if (record.id == 0L) recordDao.insert(record) else recordDao.update(record)
        val vehicle = vehicleDao.get(record.vehicleId)
        if (vehicle != null && record.km > vehicle.currentKm) {
            vehicleDao.updateKm(vehicle.id, record.km)
        }
    }

    suspend fun deleteRecord(record: ServiceRecord) = recordDao.delete(record)

    suspend fun getSnapshot(): Pair<List<Vehicle>, List<ServiceRecord>> =
        vehicleDao.getAll() to recordDao.getAll()

    /**
     * Khôi phục toàn bộ dữ liệu từ bản sao lưu (ghi đè dữ liệu hiện tại trong một transaction).
     * Map lại vehicleId mới để tránh xung đột khoá ngoại.
     */
    suspend fun replaceAll(vehicles: List<Vehicle>, records: List<ServiceRecord>) = db.withTransaction {
        recordDao.deleteAll()
        vehicleDao.deleteAll()

        val idMap = HashMap<Long, Long>(vehicles.size)
        for (v in vehicles) {
            val newId = vehicleDao.insert(v.copy(id = 0))
            idMap[v.id] = newId
        }
        for (r in records) {
            val mappedVehicleId = idMap[r.vehicleId] ?: continue
            recordDao.insert(r.copy(id = 0, vehicleId = mappedVehicleId))
        }
    }
}
