package com.example.myapplication.data.local

import com.example.myapplication.data.local.entity.MaintenanceItemEntity
import com.example.myapplication.data.local.entity.VehicleType

data class BikePreset(
    val brand: String,
    val model: String,
    val vehicleType: VehicleType,
    val hasCoolant: Boolean = false
)

data class CareGuide(
    val id: String,
    val title: String,
    val subtitle: String,
    val items: List<String>
)

object BikePresets {
    val popularVietnamBikes = listOf(
        BikePreset("Honda", "Vision", VehicleType.SCOOTER, hasCoolant = false),
        BikePreset("Honda", "Air Blade", VehicleType.SCOOTER, hasCoolant = true),
        BikePreset("Honda", "SH 125i/160i", VehicleType.SCOOTER, hasCoolant = true),
        BikePreset("Honda", "Lead", VehicleType.SCOOTER, hasCoolant = true),
        BikePreset("Honda", "Wave Alpha", VehicleType.UNDERBONE, hasCoolant = false),
        BikePreset("Honda", "Future 125", VehicleType.UNDERBONE, hasCoolant = false),
        BikePreset("Honda", "Winner X", VehicleType.MANUAL, hasCoolant = true),
        BikePreset("Yamaha", "Exciter 155", VehicleType.MANUAL, hasCoolant = true),
        BikePreset("Yamaha", "Grande", VehicleType.SCOOTER, hasCoolant = false),
        BikePreset("Yamaha", "NVX 155", VehicleType.SCOOTER, hasCoolant = true),
        BikePreset("Yamaha", "Sirius", VehicleType.UNDERBONE, hasCoolant = false),
        BikePreset("VinFast", "Evo200", VehicleType.ELECTRIC, hasCoolant = false),
        BikePreset("VinFast", "Klara S", VehicleType.ELECTRIC, hasCoolant = false),
        BikePreset("Suzuki", "Raider R150", VehicleType.MANUAL, hasCoolant = true)
    )

    fun defaultMaintenanceItems(
        bikeId: Long,
        vehicleType: VehicleType,
        currentOdoKm: Int,
        nowMillis: Long = System.currentTimeMillis(),
        hasCoolant: Boolean = vehicleType == VehicleType.SCOOTER || vehicleType == VehicleType.MANUAL
    ): List<MaintenanceItemEntity> {
        return when (vehicleType) {
            VehicleType.SCOOTER -> buildList {
                add(MaintenanceItemEntity(bikeId = bikeId, code = "ENGINE_OIL", name = "Nhớt máy", intervalKm = 1500, intervalDays = 90, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis))
                add(MaintenanceItemEntity(bikeId = bikeId, code = "GEAR_OIL", name = "Nhớt hộp số (Láp)", intervalKm = 4500, intervalDays = 180, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis))
                add(MaintenanceItemEntity(bikeId = bikeId, code = "AIR_FILTER", name = "Lọc gió động cơ", intervalKm = 10000, intervalDays = 365, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis))
                add(MaintenanceItemEntity(bikeId = bikeId, code = "CVT_CLEAN", name = "Vệ sinh nồi trước/sau", intervalKm = 7000, intervalDays = 240, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis))
                add(MaintenanceItemEntity(bikeId = bikeId, code = "BELT", name = "Dây curoa", intervalKm = 18000, intervalDays = 730, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis))
                add(MaintenanceItemEntity(bikeId = bikeId, code = "BRAKE_PADS", name = "Má phanh trước/sau", intervalKm = 12000, intervalDays = 365, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis))
                add(MaintenanceItemEntity(bikeId = bikeId, code = "SPARK_PLUG", name = "Bugi", intervalKm = 10000, intervalDays = 365, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis))
                if (hasCoolant) {
                    add(MaintenanceItemEntity(bikeId = bikeId, code = "COOLANT", name = "Nước làm mát", intervalKm = 15000, intervalDays = 365, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis))
                }
                add(MaintenanceItemEntity(bikeId = bikeId, code = "TIRES", name = "Lốp xe (Vỏ)", intervalKm = 18000, intervalDays = 730, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis))
                add(MaintenanceItemEntity(bikeId = bikeId, code = "BATTERY", name = "Bình ắc quy", intervalKm = null, intervalDays = 730, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis))
            }

            VehicleType.UNDERBONE -> listOf(
                MaintenanceItemEntity(bikeId = bikeId, code = "ENGINE_OIL", name = "Nhớt máy", intervalKm = 1500, intervalDays = 90, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "CHAIN_LUBE", name = "Tăng & tra dầu sên", intervalKm = 1000, intervalDays = 45, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "CHAIN_SPROCKET", name = "Nhông sên dĩa", intervalKm = 15000, intervalDays = 540, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "AIR_FILTER", name = "Lọc gió", intervalKm = 10000, intervalDays = 365, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "SPARK_PLUG", name = "Bugi", intervalKm = 10000, intervalDays = 365, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "BRAKE_PADS", name = "Má phanh", intervalKm = 12000, intervalDays = 365, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "TIRES", name = "Lốp xe", intervalKm = 18000, intervalDays = 730, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "BATTERY", name = "Bình ắc quy", intervalKm = null, intervalDays = 730, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis)
            )

            VehicleType.MANUAL -> listOf(
                MaintenanceItemEntity(bikeId = bikeId, code = "ENGINE_OIL", name = "Nhớt máy", intervalKm = 1500, intervalDays = 90, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "OIL_FILTER", name = "Lọc nhớt", intervalKm = 4500, intervalDays = 180, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "CHAIN_LUBE", name = "Vệ sinh & dưỡng sên", intervalKm = 700, intervalDays = 30, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "CHAIN_SPROCKET", name = "Nhông sên dĩa", intervalKm = 15000, intervalDays = 540, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "COOLANT", name = "Nước làm mát", intervalKm = 15000, intervalDays = 365, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "AIR_FILTER", name = "Lọc gió", intervalKm = 10000, intervalDays = 365, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "BRAKE_PADS", name = "Bố thắng đĩa", intervalKm = 10000, intervalDays = 365, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "SPARK_PLUG", name = "Bugi", intervalKm = 10000, intervalDays = 365, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "TIRES", name = "Lốp không săm", intervalKm = 15000, intervalDays = 730, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis)
            )

            VehicleType.ELECTRIC -> listOf(
                MaintenanceItemEntity(bikeId = bikeId, code = "BRAKE_PADS", name = "Má phanh trước/sau", intervalKm = 10000, intervalDays = 365, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "BRAKE_FLUID", name = "Dầu phanh thủy lực", intervalKm = 15000, intervalDays = 365, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "TIRES", name = "Lốp xe", intervalKm = 15000, intervalDays = 730, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "BATTERY_CHECK", name = "Kiểm tra pin & cổng sạc", intervalKm = 5000, intervalDays = 180, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis),
                MaintenanceItemEntity(bikeId = bikeId, code = "BEARINGS", name = "Bạc đạn cổ & bánh xe", intervalKm = 10000, intervalDays = 365, lastDoneKm = currentOdoKm, lastDoneDate = nowMillis)
            )
        }
    }

    val careGuides = listOf(
        CareGuide(
            id = "pretrip",
            title = "Kiểm tra trước chuyến đi xa (>100 km)",
            subtitle = "Checklist 8 điểm kỹ thuật trước khi xuất phát",
            items = listOf(
                "Đo áp suất lốp trước/sau, kiểm tra đinh và độ mòn gai lốp",
                "Kiểm tra mức nhớt máy, không để quá hạn khi đi đường dài",
                "Thử độ ăn phanh trước & sau, kiểm tra dầu phanh đĩa",
                "Kiểm tra độ chùng sên (xe số/côn) và tra dầu dưỡng sên",
                "Kiểm tra đèn pha/cos, đèn hậu, đèn phanh, xi-nhan và còi",
                "Kiểm tra mực nước làm mát ở bình phụ (nếu có)",
                "Mang theo áo mưa, bộ vá lụi/bơm mini, giấy tờ & bảo hiểm TNDS",
                "Kiểm tra dây ga, dây côn hoạt động mượt không bị sờn"
            )
        ),
        CareGuide(
            id = "flood",
            title = "Xử lý khi xe bị ngập nước",
            subtitle = "Tránh thủy kích và gỉ sét sau mưa lớn",
            items = listOf(
                "Nếu xe chết máy giữa vùng ngập: TUYỆT ĐỐI không cố đề nổ lại",
                "Dắt xe lên chỗ cao, nghiêng xe cho nước thoát khỏi ống xả",
                "Tháo bugi lau khô, kiểm tra bầu lọc gió xem có thấm nước không",
                "Kiểm tra que thăm nhớt: nếu nhớt có màu cà phê sữa, phải thay ngay",
                "Với xe tay ga: kiểm tra và xả luôn nhớt láp (hộp số) nếu ngập qua trục bánh",
                "Rửa sạch bùn đất ở gầm, phanh và xịt khô giắc điện, ổ khóa",
                "Tra lại dầu sên ngay sau khi đi mưa ngập để tránh rỉ cứng mắt sên"
            )
        ),
        CareGuide(
            id = "fuel_saving",
            title = "Đi xe tiết kiệm xăng trong phố",
            subtitle = "Giảm 10–15% hao nhiên liệu thực tế",
            items = listOf(
                "Giữ áp suất lốp đúng chuẩn mỗi 2 tuần (lốp non làm hao xăng rõ rệt)",
                "Lên ga đều tay, tránh thốc ga đột ngột khi đèn xanh",
                "Vệ sinh/thay lọc gió đúng hạn vì lọc bẩn làm hỗn hợp dư xăng",
                "Vệ sinh kim phun & buồng đốt định kỳ mỗi 10.000–12.000 km",
                "Tắt máy khi dừng đèn đỏ lâu hơn 30 giây"
            )
        )
    )
}
