# Sổ Xe — Ứng dụng Chăm Sóc & Bảo Dưỡng Xe Máy (Android / Jetpack Compose)

Ứng dụng Android quản lý bảo dưỡng, sổ xăng, chi phí và giấy tờ xe máy chạy **100% offline-first**, xây dựng bằng **Kotlin + Jetpack Compose + Room + DataStore + WorkManager**.

---

## 1. Công nghệ sử dụng

| Thành phần | Thư viện / Công nghệ | Vai trò |
|---|---|---|
| Giao diện | Jetpack Compose + Material 3 + Canvas | UI khai báo, đồng hồ ODO, thanh hao mòn 14 vạch, biểu đồ 6 tháng |
| Kiến trúc | MVVM + UDF (`StateFlow`) | 1 luồng dữ liệu duy nhất từ DB lên UI |
| Lưu dữ liệu | Room (`2.8.5`) + KSP | Cơ sở dữ liệu SQLite cục bộ gồm 6 bảng |
| Cài đặt | DataStore Preferences | Lưu xe đang chọn, theme sáng/tối, ngưỡng nhắc lịch, số cứu hộ |
| Nhắc lịch nền | WorkManager | Quét định kỳ 24h/lần và đẩy Notification |
| Ảnh cục bộ | Android Photo Picker + Coil | Chọn và hiển thị ảnh xe, hóa đơn, giấy tờ, bãi gửi xe |
| DI | Manual DI (`AppContainer`) | Gọn nhẹ, dễ đọc, khởi tạo tập trung trong `MotoCareApplication` |

---

## 2. Kiến trúc & Luồng dữ liệu (UDF)

App tuân theo **Unidirectional Data Flow (Luồng dữ liệu 1 chiều)** — UI không bao giờ tự sửa DB, và không cần gọi hàm "reload" thủ công:

```text
┌───────────────────────────────────────────────────────────────────┐
│  Room SQLite (Flow)  +  DataStore Preferences (Flow)              │
└───────────────────────────────┬───────────────────────────────────┘
                                │ observe...()
                                ▼
                     ┌─────────────────────┐
                     │  MotoCareRepository │  (Xử lý nghiệp vụ gộp)
                     └──────────┬──────────┘
                                │ combine + flatMapLatest
                                ▼
                     ┌─────────────────────┐
                     │  MotoCareViewModel  │  (Tính % mòn, km/L, biểu đồ)
                     └──────────┬──────────┘
                                │ StateFlow<MotoCareUiState>
                                ▼
                     ┌─────────────────────┐
                     │   Compose Screens   │  (Chỉ vẽ UI từ state)
                     └──────────┬──────────┘
                                │ User bấm nút (callback)
                                └──────────────────────────────► ViewModel -> Repository -> Room
```

**Vì sao cách này dễ hiểu và ít bug?**
Khi bạn bấm **+50 km** hay **Ghi bảo dưỡng**, Room chỉ cập nhật bảng trong SQLite -> Room tự phát sự kiện qua `Flow` -> `MotoCareViewModel` tự tính lại độ hao mòn/biểu đồ -> giao diện Compose tự vẽ lại đúng chỗ cần thay đổi.

---

## 3. Bản đồ toàn bộ thư mục code

Tất cả mã nguồn nằm trong `app/src/main/java/com/example/myapplication/`:

### A. Điểm khởi chạy & Điều phối
- `MotoCareApplication.kt` — Tạo `AppContainer` (chứa Database, Repository, Preferences) và đăng ký lịch WorkManager chạy hằng ngày khi mở app.
- `MainActivity.kt` — Xin quyền `POST_NOTIFICATIONS` (Android 13+), áp dụng theme Sáng/Tối, điều hướng giữa `OnboardingScreen` và 4 tab chính, quản lý đóng/mở toàn bộ dialog/form.

### B. Tầng dữ liệu (`data/`)
- `data/local/entity/Entities.kt` — Định nghĩa 6 bảng Room và các enum (`VehicleType`, `ExpenseCategory`, `DocumentType`).
- `data/local/dao/MotoCareDao.kt` — Toàn bộ câu lệnh SQL (`@Query`, `@Insert`, `@Update`, `@Delete`).
- `data/local/MotoCareDatabase.kt` — Khởi tạo singleton Room Database (`so_xe_motocare.db`) và `TypeConverter` cho enum.
- `data/local/UserPreferencesRepository.kt` — Lưu cài đặt nhẹ bằng DataStore (`selectedBikeId`, `themeMode`, `notifyBeforeKm`, `notifyBeforeDays`, `sosPhoneNumber`).
- `data/local/BikePresets.kt` — Dữ liệu tĩnh: 14 dòng xe phổ biến ở VN, bộ lịch bảo dưỡng chuẩn cho từng loại xe (tay ga / xe số / côn tay / xe điện) và 3 bộ cẩm nang checklist kỹ thuật.
- `data/repository/MotoCareRepository.kt` — Gom nhiều thao tác DB thành 1 hành động nghiệp vụ (ví dụ: ghi bảo dưỡng -> tự reset mốc km hạng mục -> tự nâng công-tơ-mét xe), kèm hàm `seedDemoData()` tạo dữ liệu mẫu.

### C. Nhắc lịch nền (`worker/`)
- `worker/MaintenanceReminderWorker.kt` — `CoroutineWorker` chạy định kỳ mỗi 24 giờ, duyệt toàn bộ xe -> tìm hạng mục sắp đến/quá hạn và giấy tờ sắp hết hạn -> gom thành 1 thông báo `InboxStyle`.

### D. Tiện ích tính toán & ảnh (`util/`)
- `util/Formatters.kt` — Định dạng tiền `VND`, `km`, ngày `dd/MM/yyyy` và **thuật toán tính mức độ hao mòn** `computeMaintenanceState(...)`.
- `util/ImageStorage.kt` — Copy ảnh người dùng chọn từ Photo Picker vào `filesDir/moto_photos/` để ảnh luôn đọc được sau khi khởi động lại máy (không bị mất quyền URI tạm).

### E. Giao diện (`ui/`)
- `ui/theme/Color.kt`, `Type.kt`, `Theme.kt` — Bảng màu giấy sổ sáng (`LightMotoPalette`) & đồng hồ đêm (`DarkMotoPalette`), font số bảng biểu `FontFamily.Monospace` (`tnum`), cung cấp qua `MotoTheme.colors`.
- `ui/components/MotoUiComponents.kt` — Các component tái sử dụng:
  - `WorkshopCard`: thẻ phẳng viền `1dp`, không đổ bóng mờ.
  - `LicensePlateBadge`: biển số xe máy viền đen.
  - `OdometerCluster`: mặt đồng hồ ODO nền tối + nút cộng nhanh `+10/+50/+100 km`.
  - `SegmentedWearGauge`: thanh hao mòn 14 vạch vẽ bằng `Canvas`.
  - `MonthlySpendChart`: biểu đồ cột chồng 6 tháng (xăng + bảo dưỡng) vẽ bằng `Canvas`.
  - `MotoBottomBar`: thanh điều hướng 4 tab có vạch đỏ phía trên.
- `ui/viewmodel/MotoCareViewModel.kt` — Biến dữ liệu thô từ Room thành `MotoCareUiState` sẵn sàng hiển thị.
- `ui/screens/`:
  - `OnboardingScreen.kt` — Màn hình tạo xe đầu tiên (hoặc nạp dữ liệu mẫu).
  - `GarageScreen.kt` — Tab 1 (**XƯỞNG**): chọn xe, ODO, 3 phím nhanh, cảnh báo giấy tờ, top hạng mục hao mòn, tổng chi tháng, vị trí gửi xe.
  - `MaintenanceScreen.kt` — Tab 2 (**BẢO DƯỠNG**): lịch hạng mục + lịch sử sửa chữa + nút `Ghi bảo dưỡng`.
  - `FuelAndExpenseScreen.kt` — Tab 3 (**XĂNG & CHI**): `km/L`, `đ/km`, biểu đồ 6 tháng, phân bổ chi phí, sổ xăng & chi khác.
  - `DocsAndToolsScreen.kt` — Tab 4 (**GIẤY TỜ**): kho giấy tờ, mở Google Maps tìm tiệm/cây xăng, tra phạt nguội `csgt.vn`, gọi cứu hộ, cẩm nang checklist, quản lý danh sách xe và cài đặt.
  - `DialogsAndSheets.kt` — Tập trung toàn bộ form nhập liệu (Cập nhật km, Ghi bảo dưỡng, Đổ xăng, Thêm/sửa xe, Chỉnh chu kỳ, Giấy tờ, Vị trí gửi xe, Checklist, Xem ảnh phóng to).

### F. Kiểm thử (`app/src/test/`)
- `FormattersTest.kt` — Unit test kiểm tra logic phân loại `GOOD / DUE_SOON / OVERDUE` theo km, theo ngày và kiểm tra parse ngày tháng.

---

## 4. Cấu trúc Cơ sở dữ liệu (Room — 6 bảng)

Tất cả 5 bảng con đều gắn `ForeignKey(onDelete = CASCADE)` vào `motorcycles.id` (xóa 1 xe là tự dọn sạch dữ liệu liên quan, không để rác):

```text
motorcycles (id, name, brand, model, plateNumber, year, vehicleType, currentOdoKm, photoUri)
 ├── 1..N ──► maintenance_items (code, name, intervalKm, intervalDays, lastDoneKm, lastDoneDate)
 ├── 1..N ──► service_records   (date, odoKm, title, itemNames, category, totalCostVnd, shopName, receiptPhotoUri)
 ├── 1..N ──► fuel_logs         (date, odoKm, liters, pricePerLiterVnd, totalCostVnd, isFullTank, stationName)
 ├── 1..N ──► bike_documents    (docType, title, docNumber, expiryDate, photoUri, notes)
 └── 1..1 ──► parking_spots     (locationNote, floorOrSlot, photoUri, savedAt)
```

---

## 5. 5 đoạn logic cốt lõi bạn nên đọc kỹ

1. **Tính trạng thái bảo dưỡng (`Formatters.computeMaintenanceState` trong `Formatters.kt`):**
   - Mỗi hạng mục có thể có `intervalKm` (ví dụ 1.500 km), `intervalDays` (90 ngày), hoặc cả hai.
   - Tính tỉ lệ đã đi theo km (`kmRatio`) và theo ngày (`dayRatio`), lấy giá trị lớn hơn (`wearRatio = max(kmRatio, dayRatio)`).
   - Nếu `remainingKm <= 0` hoặc `remainingDays <= 0` -> `OVERDUE` (đỏ).
   - Nếu còn dưới ngưỡng nhắc (`notifyBeforeKm = 200 km` hoặc `notifyBeforeDays = 7 ngày`) hoặc đã mòn `>= 85%` -> `DUE_SOON` (vàng).
   - Ngược lại -> `GOOD` (xanh).

2. **Tính mức hao xăng `km/L` và `đ/km` (trong `MotoCareViewModel.kt`):**
   - Sắp xếp `fuel_logs` giảm dần theo `odoKm`.
   - Với mỗi lần đổ xăng `i`, lấy `quãng đường = log[i].odoKm - log[i + 1].odoKm`.
   - `km/L = quãng đường / log[i].liters`, `đ/km = log[i].totalCostVnd / quãng đường`.
   - Trung bình lọc trong khoảng hợp lệ `10..120 km/L` để tránh số liệu nhập nhầm làm méo thống kê.

3. **Ghi bảo dưỡng tự động đồng bộ (`MotoCareRepository.logServiceAndResetItems`):**
   - Chèn 1 dòng vào `service_records`.
   - Với mỗi hạng mục người dùng tick chọn (ví dụ Nhớt máy + Lọc gió), tự cập nhật `lastDoneKm` và `lastDoneDate`.
   - Nếu số km lúc bảo dưỡng lớn hơn `currentOdoKm` của xe, tự nâng `currentOdoKm` theo.

4. **Vẽ biểu đồ & vạch đo bằng Canvas (`MotoUiComponents.kt`):**
   - Không dùng thư viện chart nặng ngoài — `SegmentedWearGauge` chia chiều rộng thành 14 ô chữ nhật đều nhau; `MonthlySpendChart` tự quy đổi số tiền VND sang chiều cao cột theo `maxVal` của 6 tháng gần nhất.

5. **Lưu ảnh không mất quyền (`ImageStorage.kt`):**
   - URI trả về từ `PickVisualMedia` chỉ có quyền đọc tạm thời; app copy luồng byte vào `context.filesDir/moto_photos/img_<uuid>.jpg` và lưu đường dẫn file vào Room.

---

## 6. Lộ trình đọc code trong 15 phút

Nếu muốn nắm gọn toàn bộ dự án mà không bị ngợp, hãy đọc theo đúng thứ tự 6 file này:

1. `data/local/entity/Entities.kt` (2 phút) — Biết app lưu những dữ liệu gì.
2. `util/Formatters.kt` (2 phút) — Hiểu công thức tính độ hao mòn bảo dưỡng.
3. `data/repository/MotoCareRepository.kt` (3 phút) — Hiểu các hành động nghiệp vụ chính.
4. `ui/viewmodel/MotoCareViewModel.kt` (3 phút) — Hiểu cách dữ liệu được gom thành `MotoCareUiState`.
5. `ui/components/MotoUiComponents.kt` (3 phút) — Hiểu cách xây giao diện không giống template AI.
6. `MainActivity.kt` (2 phút) — Xem cách nối 4 màn hình, 10 dialog và ViewModel lại với nhau.

---

## 7. Build & Chạy kiểm thử

Chạy trong Terminal của Android Studio (PowerShell):

```powershell
# Build bản Debug APK
.\gradlew.bat :app:assembleDebug

# Chạy toàn bộ Unit Test
.\gradlew.bat :app:testDebugUnitTest

# Build bản Release (có R8 tối ưu dung lượng)
.\gradlew.bat :app:assembleRelease
```

> **Lưu ý về Emulator:** Máy ảo `Medium Phone API 37.0` đã được chuyển sang `F:\AndroidAVD\Medium_Phone.avd` (cấu hình tại `C:\Users\User\.android\avd\Medium_Phone_API_37.0.ini`) để không chiếm dung lượng ổ `C:`.
