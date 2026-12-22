# MotoCare

**MotoCare** is a modern Android application built with Kotlin and Jetpack Compose for motorcycle owners to track maintenance schedules, log service history, monitor expenses, locate nearby repair shops/roadside rescue, and back up data to the cloud.

## Features

- **Multi-Bike Management**
  - Add, edit, and manage multiple motorcycles (scooters / CVT and manual / clutch bikes) with make, model, license plate, year, and current odometer (ODO).
  - Home dashboard summarizing total bikes, overdue maintenance items, and upcoming services.

- **Smart Maintenance Reminders**
  - Built-in recommended service intervals (by mileage in km and/or months) tailored to bike type (e.g., gear oil & drive belt for scooters; chain cleaning & adjustment for manual bikes; plus engine oil, air filter, spark plug, brakes, coolant, tires, and battery).
  - Automatically calculates status (**Overdue**, **Due Soon**, **OK**, **No Data**) and visual progress bars based on the latest service record, current ODO, and date.

- **Service History & Expense Analytics**
  - Log maintenance visits with service type, date, odometer reading, cost, workshop/garage name, and notes.
  - Auto-updates the bike's odometer when a newer mileage is logged.
  - Expense breakdown showing total spent, yearly spending, visit count, average cost per visit, and spending by category.

- **Nearby Repair & Roadside Rescue**
  - Uses device GPS and the OpenStreetMap Overpass API (no API key required) to locate nearby **Repair Shops**, **Gas Stations**, and **Tire Shops** within 2 km, 5 km, or 10 km.
  - One-tap **Directions** via Google Maps and **Call** when a shop phone number is available.
  - **Emergency Roadside SOS**: share current GPS coordinates + Google Maps link via any messaging app, quick-search on Google Maps, and one-tap **Emergency Hotlines**.

- **Cloud Backup & Restore**
  - Export and restore all vehicles and service records as JSON via Android's Storage Access Framework (supports saving directly to Google Drive, OneDrive, or local storage).

## Tech Stack

- **Language:** Kotlin 2.2
- **UI:** Jetpack Compose + Material 3
- **Architecture:** MVVM + Repository pattern + Manual Dependency Injection (`AppContainer`)
- **Local Database:** Room (with KSP)
- **Navigation:** Navigation Compose
- **Location & Maps:** Android `LocationManager` + OpenStreetMap Overpass API + Google Maps Intents
- **Cloud Backup:** JSON serialization + Android Storage Access Framework (SAF)

## Project Structure

```text
app/src/main/java/com/motocare/app/
├── data/
│   ├── AppDatabase.kt          # Room database definition
│   ├── Daos.kt                 # Vehicle & ServiceRecord DAOs
│   ├── Entities.kt             # Room entities
│   ├── MotoRepository.kt       # Data access & transactional updates
│   ├── backup/
│   │   └── CloudBackupManager.kt   # JSON export/import (Google Drive / SAF)
│   └── nearby/
│       └── NearbyRepairService.kt  # GPS + OpenStreetMap Overpass search
├── domain/
│   ├── Reminders.kt            # Reminder calculation & cost statistics
│   └── ServiceType.kt          # Maintenance intervals by bike type
├── ui/
│   ├── components/             # Reusable Material 3 components
│   ├── home/                   # Home dashboard & backup/restore menu
│   ├── navigation/             # Compose NavHost & routes
│   ├── record/                 # Log / edit service record screen
│   ├── rescue/                 # Nearby repair shops & SOS rescue screen
│   ├── theme/                  # Material 3 theme & status colors
│   └── vehicle/                # Vehicle detail (Reminders/History/Costs) & edit screen
└── util/
    └── Format.kt               # Currency, distance, and date formatters
```

## Getting Started

### Prerequisites
- Android Studio (Ladybug / Meerkat or newer)
- JDK 17+ (or Android Studio bundled JBR)
- Android SDK 36 (minimum supported: Android 8.0 / API 26)

### Build from Command Line

```bash
./gradlew assembleDebug
```

On Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

The debug APK will be generated at:
`app/build/outputs/apk/debug/app-debug.apk`

## Permissions

- `INTERNET` — Query nearby repair shops and gas stations via OpenStreetMap Overpass API.
- `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` — Determine current GPS location for nearby search, distance calculation, and SOS location sharing.

## License

This project is open source and available for personal and educational use.
