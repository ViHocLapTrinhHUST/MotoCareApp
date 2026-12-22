package com.motocare.app.data.backup

import android.content.Context
import android.net.Uri
import com.motocare.app.data.MotoRepository
import com.motocare.app.data.ServiceRecord
import com.motocare.app.data.Vehicle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class BackupSummary(
    val vehicleCount: Int,
    val recordCount: Int,
)

/**
 * Sao lưu / khôi phục toàn bộ dữ liệu xe & lịch sử bảo dưỡng sang định dạng JSON.
 * Dùng Storage Access Framework (SAF) nên người dùng có thể chọn lưu trực tiếp lên
 * Google Drive / OneDrive hoặc bộ nhớ máy mà không cần cấu hình server riêng.
 */
class CloudBackupManager(
    private val context: Context,
    private val repository: MotoRepository,
) {
    suspend fun exportToUri(uri: Uri): Result<BackupSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val (vehicles, records) = repository.getSnapshot()
            val root = JSONObject().apply {
                put("schemaVersion", 1)
                put("exportedAt", System.currentTimeMillis())
                put("vehicles", JSONArray().apply {
                    vehicles.forEach { v ->
                        put(JSONObject().apply {
                            put("id", v.id)
                            put("name", v.name)
                            put("brand", v.brand)
                            put("plate", v.plate)
                            put("year", v.year ?: JSONObject.NULL)
                            put("currentKm", v.currentKm)
                            put("isScooter", v.isScooter)
                            put("createdAt", v.createdAt)
                        })
                    }
                })
                put("records", JSONArray().apply {
                    records.forEach { r ->
                        put(JSONObject().apply {
                            put("id", r.id)
                            put("vehicleId", r.vehicleId)
                            put("type", r.type)
                            put("dateEpochDay", r.dateEpochDay)
                            put("km", r.km)
                            put("cost", r.cost)
                            put("garage", r.garage)
                            put("note", r.note)
                        })
                    }
                })
            }

            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(root.toString(2).toByteArray(Charsets.UTF_8))
            } ?: error("Unable to open file for writing")

            BackupSummary(vehicles.size, records.size)
        }
    }

    suspend fun importFromUri(uri: Uri): Result<BackupSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val text = context.contentResolver.openInputStream(uri)?.use { input ->
                input.bufferedReader(Charsets.UTF_8).readText()
            } ?: error("Unable to read backup file")

            val root = JSONObject(text)
            val vArr = root.optJSONArray("vehicles") ?: error("Invalid backup file (missing vehicles)")
            val rArr = root.optJSONArray("records") ?: JSONArray()

            val vehicles = buildList {
                for (i in 0 until vArr.length()) {
                    val o = vArr.getJSONObject(i)
                    add(
                        Vehicle(
                            id = o.optLong("id", (i + 1).toLong()),
                            name = o.getString("name"),
                            brand = o.optString("brand", ""),
                            plate = o.optString("plate", ""),
                            year = if (o.isNull("year")) null else o.optInt("year"),
                            currentKm = o.optInt("currentKm", 0),
                            isScooter = o.optBoolean("isScooter", true),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                        )
                    )
                }
            }

            val records = buildList {
                for (i in 0 until rArr.length()) {
                    val o = rArr.getJSONObject(i)
                    add(
                        ServiceRecord(
                            id = o.optLong("id", 0L),
                            vehicleId = o.getLong("vehicleId"),
                            type = o.getString("type"),
                            dateEpochDay = o.getLong("dateEpochDay"),
                            km = o.optInt("km", 0),
                            cost = o.optLong("cost", 0L),
                            garage = o.optString("garage", ""),
                            note = o.optString("note", ""),
                        )
                    )
                }
            }

            repository.replaceAll(vehicles, records)
            BackupSummary(vehicles.size, records.size)
        }
    }
}
