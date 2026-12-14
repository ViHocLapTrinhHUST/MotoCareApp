package com.example.myapplication.data.repository

import com.example.myapplication.data.local.BikePresets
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
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit

class MotoCareRepository(private val dao: MotoCareDao) {

    fun observeBikes(): Flow<List<MotorcycleEntity>> = dao.observeBikes()

    suspend fun getAllBikesOnce(): List<MotorcycleEntity> = dao.getAllBikesOnce()

    fun observeMaintenanceItems(bikeId: Long): Flow<List<MaintenanceItemEntity>> =
        dao.observeMaintenanceItems(bikeId)

    fun observeServiceRecords(bikeId: Long): Flow<List<ServiceRecordEntity>> =
        dao.observeServiceRecords(bikeId)

    fun observeFuelLogs(bikeId: Long): Flow<List<FuelLogEntity>> =
        dao.observeFuelLogs(bikeId)

    fun observeDocuments(bikeId: Long): Flow<List<BikeDocumentEntity>> =
        dao.observeDocuments(bikeId)

    fun observeParkingSpot(bikeId: Long): Flow<ParkingSpotEntity?> =
        dao.observeParkingSpot(bikeId)

    suspend fun getEnabledMaintenanceItemsOnce(bikeId: Long): List<MaintenanceItemEntity> =
        dao.getEnabledMaintenanceItemsOnce(bikeId)

    suspend fun getDocumentsOnce(bikeId: Long): List<BikeDocumentEntity> =
        dao.getDocumentsOnce(bikeId)

    suspend fun addBikeWithDefaultSchedule(
        name: String,
        brand: String,
        model: String,
        plateNumber: String,
        year: Int,
        vehicleType: VehicleType,
        currentOdoKm: Int,
        photoUri: String? = null,
        hasCoolant: Boolean = vehicleType == VehicleType.SCOOTER || vehicleType == VehicleType.MANUAL
    ): Long {
        val bikeId = dao.insertBike(
            MotorcycleEntity(
                name = name.ifBlank { "$brand $model".trim() },
                brand = brand.trim(),
                model = model.trim(),
                plateNumber = plateNumber.trim().uppercase(),
                year = year,
                vehicleType = vehicleType,
                currentOdoKm = currentOdoKm.coerceAtLeast(0),
                photoUri = photoUri
            )
        )
        val items = BikePresets.defaultMaintenanceItems(
            bikeId = bikeId,
            vehicleType = vehicleType,
            currentOdoKm = currentOdoKm.coerceAtLeast(0),
            hasCoolant = hasCoolant
        )
        dao.insertMaintenanceItems(items)
        return bikeId
    }

    suspend fun updateBike(bike: MotorcycleEntity) {
        dao.updateBike(bike)
    }

    suspend fun deleteBike(bike: MotorcycleEntity) {
        dao.deleteBike(bike)
    }

    suspend fun updateOdoKm(bikeId: Long, newOdoKm: Int) {
        dao.updateOdoKm(bikeId, newOdoKm.coerceAtLeast(0))
    }

    suspend fun bumpOdoKm(bikeId: Long, deltaKm: Int) {
        val current = dao.getBikeById(bikeId) ?: return
        dao.updateOdoKm(bikeId, (current.currentOdoKm + deltaKm).coerceAtLeast(0))
    }

    suspend fun saveMaintenanceItem(item: MaintenanceItemEntity) {
        if (item.id == 0L) {
            dao.insertMaintenanceItem(item)
        } else {
            dao.updateMaintenanceItem(item)
        }
    }

    suspend fun deleteMaintenanceItem(item: MaintenanceItemEntity) {
        dao.deleteMaintenanceItem(item)
    }

    suspend fun logServiceAndResetItems(
        bikeId: Long,
        date: Long,
        odoKm: Int,
        selectedItems: List<MaintenanceItemEntity>,
        customTitle: String,
        category: ExpenseCategory,
        totalCostVnd: Long,
        shopName: String,
        notes: String,
        receiptPhotoUri: String?
    ) {
        val title = customTitle.ifBlank {
            if (selectedItems.isNotEmpty()) {
                selectedItems.joinToString(", ") { it.name }
            } else {
                category.labelVi
            }
        }
        val itemNames = selectedItems.joinToString(" · ") { it.name }

        dao.insertServiceRecord(
            ServiceRecordEntity(
                bikeId = bikeId,
                date = date,
                odoKm = odoKm,
                title = title,
                itemNames = itemNames,
                category = category,
                totalCostVnd = totalCostVnd.coerceAtLeast(0L),
                shopName = shopName.trim(),
                notes = notes.trim(),
                receiptPhotoUri = receiptPhotoUri
            )
        )

        // Update each completed maintenance item's last done ODO and date
        selectedItems.forEach { item ->
            val updatedKm = maxOf(item.lastDoneKm, odoKm)
            val updatedDate = maxOf(item.lastDoneDate, date)
            dao.updateMaintenanceItem(
                item.copy(
                    lastDoneKm = updatedKm,
                    lastDoneDate = updatedDate
                )
            )
        }

        // Advance bike's odometer if service ODO is newer
        val bike = dao.getBikeById(bikeId)
        if (bike != null && odoKm > bike.currentOdoKm) {
            dao.updateOdoKm(bikeId, odoKm)
        }
    }

    suspend fun quickCompleteMaintenanceItem(
        item: MaintenanceItemEntity,
        currentOdoKm: Int,
        costVnd: Long = 0L,
        shopName: String = ""
    ) {
        val now = System.currentTimeMillis()
        dao.updateMaintenanceItem(
            item.copy(
                lastDoneKm = currentOdoKm,
                lastDoneDate = now
            )
        )
        dao.insertServiceRecord(
            ServiceRecordEntity(
                bikeId = item.bikeId,
                date = now,
                odoKm = currentOdoKm,
                title = item.name,
                itemNames = item.name,
                category = ExpenseCategory.MAINTENANCE,
                totalCostVnd = costVnd.coerceAtLeast(0L),
                shopName = shopName.trim(),
                notes = "Đánh dấu hoàn thành nhanh"
            )
        )
    }

    suspend fun deleteServiceRecord(record: ServiceRecordEntity) {
        dao.deleteServiceRecord(record)
    }

    suspend fun addFuelLog(
        bikeId: Long,
        date: Long,
        odoKm: Int,
        liters: Double,
        pricePerLiterVnd: Long,
        totalCostVnd: Long,
        isFullTank: Boolean,
        stationName: String
    ) {
        dao.insertFuelLog(
            FuelLogEntity(
                bikeId = bikeId,
                date = date,
                odoKm = odoKm,
                liters = liters,
                pricePerLiterVnd = pricePerLiterVnd,
                totalCostVnd = totalCostVnd,
                isFullTank = isFullTank,
                stationName = stationName.trim()
            )
        )
        val bike = dao.getBikeById(bikeId)
        if (bike != null && odoKm > bike.currentOdoKm) {
            dao.updateOdoKm(bikeId, odoKm)
        }
    }

    suspend fun deleteFuelLog(log: FuelLogEntity) {
        dao.deleteFuelLog(log)
    }

    suspend fun saveDocument(doc: BikeDocumentEntity) {
        if (doc.id == 0L) {
            dao.insertDocument(doc)
        } else {
            dao.updateDocument(doc)
        }
    }

    suspend fun deleteDocument(doc: BikeDocumentEntity) {
        dao.deleteDocument(doc)
    }

    suspend fun saveParkingSpot(
        bikeId: Long,
        locationNote: String,
        floorOrSlot: String,
        photoUri: String?
    ) {
        dao.clearParkingSpot(bikeId)
        dao.upsertParkingSpot(
            ParkingSpotEntity(
                bikeId = bikeId,
                locationNote = locationNote.trim(),
                floorOrSlot = floorOrSlot.trim(),
                photoUri = photoUri,
                savedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearParkingSpot(bikeId: Long) {
        dao.clearParkingSpot(bikeId)
    }

    suspend fun seedDemoData(): Long {
        val now = System.currentTimeMillis()
        fun daysAgo(d: Long) = now - TimeUnit.DAYS.toMillis(d)
        fun daysFromNow(d: Long) = now + TimeUnit.DAYS.toMillis(d)

        // Bike 1: Honda Air Blade 125 (Scooter)
        val abId = dao.insertBike(
            MotorcycleEntity(
                name = "Air Blade 125 Đen Nhám",
                brand = "Honda",
                model = "Air Blade 125",
                plateNumber = "29-E2 648.19",
                year = 2022,
                vehicleType = VehicleType.SCOOTER,
                currentOdoKm = 24680,
                notes = "Xe đi làm hằng ngày"
            )
        )
        dao.insertMaintenanceItems(
            listOf(
                MaintenanceItemEntity(bikeId = abId, code = "ENGINE_OIL", name = "Nhớt máy", intervalKm = 1500, intervalDays = 90, lastDoneKm = 23310, lastDoneDate = daysAgo(52)),
                MaintenanceItemEntity(bikeId = abId, code = "GEAR_OIL", name = "Nhớt hộp số (Láp)", intervalKm = 4500, intervalDays = 180, lastDoneKm = 20100, lastDoneDate = daysAgo(140)),
                MaintenanceItemEntity(bikeId = abId, code = "CVT_CLEAN", name = "Vệ sinh nồi trước/sau", intervalKm = 7000, intervalDays = 240, lastDoneKm = 18500, lastDoneDate = daysAgo(190)),
                MaintenanceItemEntity(bikeId = abId, code = "AIR_FILTER", name = "Lọc gió động cơ", intervalKm = 10000, intervalDays = 365, lastDoneKm = 16000, lastDoneDate = daysAgo(260)),
                MaintenanceItemEntity(bikeId = abId, code = "BRAKE_PADS", name = "Má phanh trước/sau", intervalKm = 12000, intervalDays = 365, lastDoneKm = 16000, lastDoneDate = daysAgo(260)),
                MaintenanceItemEntity(bikeId = abId, code = "SPARK_PLUG", name = "Bugi", intervalKm = 10000, intervalDays = 365, lastDoneKm = 20100, lastDoneDate = daysAgo(140)),
                MaintenanceItemEntity(bikeId = abId, code = "COOLANT", name = "Nước làm mát", intervalKm = 15000, intervalDays = 365, lastDoneKm = 15000, lastDoneDate = daysAgo(290)),
                MaintenanceItemEntity(bikeId = abId, code = "BELT", name = "Dây curoa", intervalKm = 18000, intervalDays = 730, lastDoneKm = 18500, lastDoneDate = daysAgo(190)),
                MaintenanceItemEntity(bikeId = abId, code = "TIRES", name = "Lốp xe (Vỏ)", intervalKm = 18000, intervalDays = 730, lastDoneKm = 18500, lastDoneDate = daysAgo(190)),
                MaintenanceItemEntity(bikeId = abId, code = "BATTERY", name = "Bình ắc quy", intervalKm = null, intervalDays = 730, lastDoneKm = 12000, lastDoneDate = daysAgo(410))
            )
        )
        dao.insertServiceRecord(
            ServiceRecordEntity(
                bikeId = abId,
                date = daysAgo(11),
                odoKm = 24420,
                title = "Rửa xe & phủ bóng dàn áo",
                itemNames = "Rửa xe chi tiết",
                category = ExpenseCategory.WASH,
                totalCostVnd = 60000,
                shopName = "Rửa xe Bọt Tuyết 88"
            )
        )
        dao.insertServiceRecord(
            ServiceRecordEntity(
                bikeId = abId,
                date = daysAgo(52),
                odoKm = 23310,
                title = "Thay nhớt máy Motul Scooter",
                itemNames = "Nhớt máy",
                category = ExpenseCategory.MAINTENANCE,
                totalCostVnd = 185000,
                shopName = "HEAD Honda Thắng Lợi",
                notes = "Nhớt 10W-30 0.8L, thợ kiểm tra bố thắng còn khoảng 35%"
            )
        )
        dao.insertServiceRecord(
            ServiceRecordEntity(
                bikeId = abId,
                date = daysAgo(95),
                odoKm = 22150,
                title = "Vá nấm lốp sau + bơm nitơ",
                itemNames = "Vá lốp",
                category = ExpenseCategory.REPAIR,
                totalCostVnd = 50000,
                shopName = "Tiệm Hùng Lốp"
            )
        )
        dao.insertServiceRecord(
            ServiceRecordEntity(
                bikeId = abId,
                date = daysAgo(140),
                odoKm = 20100,
                title = "Bảo dưỡng mốc 20.000 km",
                itemNames = "Nhớt máy · Nhớt hộp số (Láp) · Bugi",
                category = ExpenseCategory.MAINTENANCE,
                totalCostVnd = 465000,
                shopName = "HEAD Honda Thắng Lợi",
                notes = "Thay bugi NGK, nhớt láp, kiểm tra nồi"
            )
        )

        // Fuel logs for realistic km/L calculations
        dao.insertFuelLog(FuelLogEntity(bikeId = abId, date = daysAgo(45), odoKm = 23980, liters = 3.8, pricePerLiterVnd = 21300, totalCostVnd = 80940, isFullTank = true, stationName = "Petrolimex Láng Hạ"))
        dao.insertFuelLog(FuelLogEntity(bikeId = abId, date = daysAgo(31), odoKm = 24155, liters = 3.6, pricePerLiterVnd = 21500, totalCostVnd = 77400, isFullTank = true, stationName = "Petrolimex Nguyễn Chí Thanh"))
        dao.insertFuelLog(FuelLogEntity(bikeId = abId, date = daysAgo(17), odoKm = 24335, liters = 3.7, pricePerLiterVnd = 21100, totalCostVnd = 78070, isFullTank = true, stationName = "PVOIL Cầu Giấy"))
        dao.insertFuelLog(FuelLogEntity(bikeId = abId, date = daysAgo(4), odoKm = 24520, liters = 3.9, pricePerLiterVnd = 21200, totalCostVnd = 82680, isFullTank = true, stationName = "Petrolimex Láng Hạ"))

        // Documents
        dao.insertDocument(BikeDocumentEntity(bikeId = abId, docType = DocumentType.INSURANCE, title = "Bảo hiểm TNDS bắt buộc", docNumber = "BH-2026-88412", expiryDate = daysFromNow(5), notes = "Gói 1 năm PVI, nhớ gia hạn trước khi hết"))
        dao.insertDocument(BikeDocumentEntity(bikeId = abId, docType = DocumentType.REGISTRATION, title = "Giấy đăng ký xe (Cà vẹt)", docNumber = "0849123", expiryDate = null, notes = "Bản gốc cất tủ, mang bản photo công chứng"))
        dao.insertDocument(BikeDocumentEntity(bikeId = abId, docType = DocumentType.LICENSE, title = "Bằng lái xe hạng A1", docNumber = "010198004512", expiryDate = null, notes = "Không thời hạn"))

        // Parking spot
        dao.upsertParkingSpot(
            ParkingSpotEntity(
                bikeId = abId,
                locationNote = "Hầm B2 tòa nhà văn phòng, gần cột D4 lối thang máy phía Nam",
                floorOrSlot = "Hầm B2 · Cột D4",
                savedAt = daysAgo(0)
            )
        )

        // Bike 2: Yamaha Exciter 155 (Manual)
        val exId = dao.insertBike(
            MotorcycleEntity(
                name = "Exciter 155 VVA GP",
                brand = "Yamaha",
                model = "Exciter 155",
                plateNumber = "29-X5 901.55",
                year = 2023,
                vehicleType = VehicleType.MANUAL,
                currentOdoKm = 11240,
                notes = "Xe đi tour cuối tuần"
            )
        )
        dao.insertMaintenanceItems(
            BikePresets.defaultMaintenanceItems(exId, VehicleType.MANUAL, 10500, daysAgo(24))
        )
        dao.insertServiceRecord(
            ServiceRecordEntity(
                bikeId = exId,
                date = daysAgo(24),
                odoKm = 10500,
                title = "Thay nhớt tổng hợp & dưỡng sên",
                itemNames = "Nhớt máy · Vệ sinh & dưỡng sên",
                category = ExpenseCategory.MAINTENANCE,
                totalCostVnd = 310000,
                shopName = "Yamaha Town"
            )
        )
        return abId
    }
}
