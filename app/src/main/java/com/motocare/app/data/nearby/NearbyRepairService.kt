package com.motocare.app.data.nearby

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.coroutines.resume
import kotlin.math.*

enum class PlaceCategory(val label: String) {
    REPAIR("Repair Shop"),
    FUEL("Gas Station"),
    TYRES("Tire Shop"),
}

data class NearbyPlace(
    val id: Long,
    val name: String,
    val category: PlaceCategory,
    val lat: Double,
    val lon: Double,
    val distanceMeters: Double,
    val address: String,
    val phone: String?,
    val openingHours: String?,
)

data class UserCoordinates(
    val lat: Double,
    val lon: Double,
)

data class RescueHotline(
    val name: String,
    val number: String,
    val note: String,
)

object RescueHotlines {
    val defaultList = listOf(
        RescueHotline("ZuttoRide Roadside Rescue", "1900969612", "24/7 Motorcycle Rescue"),
        RescueHotline("Police / Traffic Emergency", "113", "Emergency police & accident assistance"),
        RescueHotline("Medical Ambulance", "115", "Emergency medical assistance"),
    )
}

class NearbyRepairService(private val context: Context) {

    private val overpassEndpoints = listOf(
        "https://overpass.openstreetmap.fr/api/interpreter",
        "https://overpass-api.de/api/interpreter",
        "https://overpass.kumi.systems/api/interpreter",
    )

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): UserCoordinates? = withContext(Dispatchers.Main) {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return@withContext null

        val enabledProviders = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
        ).filter { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }

        if (enabledProviders.isEmpty()) return@withContext null

        // Try fresh location first (timeout 8s), then fall back to best lastKnownLocation.
        val fresh = withTimeoutOrNull(8_000L) {
            requestSingleLocation(manager, enabledProviders.first())
        }
        val location = fresh ?: enabledProviders
            .mapNotNull { runCatching { manager.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.time }

        location?.let { UserCoordinates(it.latitude, it.longitude) }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleLocation(
        manager: LocationManager,
        provider: String,
    ): Location? = suspendCancellableCoroutine { cont ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }
            runCatching {
                manager.getCurrentLocation(
                    provider,
                    signal,
                    context.mainExecutor,
                ) { loc ->
                    if (cont.isActive) cont.resume(loc)
                }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    manager.removeUpdates(this)
                    if (cont.isActive) cont.resume(location)
                }
            }
            cont.invokeOnCancellation { manager.removeUpdates(listener) }
            runCatching {
                @Suppress("DEPRECATION")
                manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    suspend fun searchNearby(
        coords: UserCoordinates,
        radiusMeters: Int = 5000,
    ): Result<List<NearbyPlace>> = withContext(Dispatchers.IO) {
        val query = buildString {
            append("[out:json][timeout:12];(")
            append("nwr[\"shop\"=\"motorcycle_repair\"](around:$radiusMeters,${coords.lat},${coords.lon});")
            append("nwr[\"shop\"=\"motorcycle\"](around:$radiusMeters,${coords.lat},${coords.lon});")
            append("nwr[\"craft\"=\"motorcycle_repair\"](around:$radiusMeters,${coords.lat},${coords.lon});")
            append("nwr[\"shop\"=\"tyres\"](around:$radiusMeters,${coords.lat},${coords.lon});")
            append("nwr[\"amenity\"=\"fuel\"](around:$radiusMeters,${coords.lat},${coords.lon});")
            append(");out center 80;")
        }

        var lastError: Throwable? = null
        for (endpoint in overpassEndpoints) {
            try {
                val jsonText = postOverpass(endpoint, query)
                val places = parsePlaces(jsonText, coords)
                return@withContext Result.success(places)
            } catch (t: Throwable) {
                lastError = t
            }
        }

        // Fallback to OpenStreetMap Nominatim bounding-box search if all Overpass mirrors fail
        try {
            val fallbackPlaces = searchViaNominatim(coords, radiusMeters)
            return@withContext Result.success(fallbackPlaces)
        } catch (t: Throwable) {
            lastError = t
        }

        Result.failure(lastError ?: IllegalStateException("Unable to connect to map server"))
    }

    private fun postOverpass(endpoint: String, query: String): String {
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 8_000
            readTimeout = 12_000
            doOutput = true
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "MotoCare-Android/1.0")
        }
        return try {
            val body = "data=" + URLEncoder.encode(query, "UTF-8")
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code from map server")
            }
            val text = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }.trim()
            if (!text.startsWith("{")) {
                throw IllegalStateException("Map server returned non-JSON response")
            }
            text
        } finally {
            conn.disconnect()
        }
    }

    private fun searchViaNominatim(
        origin: UserCoordinates,
        radiusMeters: Int,
    ): List<NearbyPlace> {
        val latDelta = radiusMeters / 111_000.0
        val lonDelta = radiusMeters / (111_000.0 * cos(Math.toRadians(origin.lat)).coerceAtLeast(0.1))
        val left = origin.lon - lonDelta
        val right = origin.lon + lonDelta
        val top = origin.lat + latDelta
        val bottom = origin.lat - latDelta
        val viewbox = "$left,$top,$right,$bottom"

        val queries = listOf(
            "[amenity=fuel]" to PlaceCategory.FUEL,
            "[shop=motorcycle]" to PlaceCategory.REPAIR,
            "[shop=motorcycle_repair]" to PlaceCategory.REPAIR,
            "[shop=tyres]" to PlaceCategory.TYRES,
        )

        val seen = HashSet<Long>()
        val results = ArrayList<NearbyPlace>()

        for ((tagQuery, category) in queries) {
            val encoded = URLEncoder.encode(tagQuery, "UTF-8")
            val url = "https://nominatim.openstreetmap.org/search?format=jsonv2&q=$encoded&viewbox=$viewbox&bounded=1&limit=15&addressdetails=1"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "MotoCare-Android/1.0")
            }
            try {
                if (conn.responseCode !in 200..299) continue
                val text = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }.trim()
                if (!text.startsWith("[")) continue
                val array = org.json.JSONArray(text)
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optLong("osm_id", obj.optLong("place_id", 0L))
                    if (id == 0L || !seen.add(id)) continue
                    val lat = obj.optString("lat").toDoubleOrNull() ?: continue
                    val lon = obj.optString("lon").toDoubleOrNull() ?: continue
                    val dist = haversineMeters(origin.lat, origin.lon, lat, lon)
                    if (dist > radiusMeters * 1.15) continue

                    val name = obj.optString("name").ifBlank { category.label }
                    val display = obj.optString("display_name")
                    val address = display.split(",").drop(1).take(3).joinToString(",") { it.trim() }

                    results.add(
                        NearbyPlace(
                            id = id,
                            name = name,
                            category = category,
                            lat = lat,
                            lon = lon,
                            distanceMeters = dist,
                            address = address,
                            phone = null,
                            openingHours = null,
                        )
                    )
                }
            } finally {
                conn.disconnect()
            }
        }
        return results.sortedBy { it.distanceMeters }
    }

    private fun parsePlaces(jsonText: String, origin: UserCoordinates): List<NearbyPlace> {
        val root = JSONObject(jsonText)
        val elements = root.optJSONArray("elements") ?: return emptyList()
        val seen = HashSet<Long>()
        val result = ArrayList<NearbyPlace>(elements.length())

        for (i in 0 until elements.length()) {
            val el = elements.optJSONObject(i) ?: continue
            val id = el.optLong("id", 0L)
            if (id == 0L || !seen.add(id)) continue

            val center = el.optJSONObject("center")
            val lat = if (el.has("lat")) el.optDouble("lat") else center?.optDouble("lat") ?: continue
            val lon = if (el.has("lon")) el.optDouble("lon") else center?.optDouble("lon") ?: continue
            if (lat.isNaN() || lon.isNaN()) continue

            val tags = el.optJSONObject("tags") ?: JSONObject()
            val category = detectCategory(tags)
            val rawName = tags.optString("name").ifBlank {
                tags.optString("brand").ifBlank { category.label }
            }
            val address = listOf(
                tags.optString("addr:housenumber"),
                tags.optString("addr:street"),
                tags.optString("addr:subdistrict"),
                tags.optString("addr:district"),
            ).filter { it.isNotBlank() }.joinToString(", ")

            val phone = tags.optString("phone")
                .ifBlank { tags.optString("contact:phone") }
                .ifBlank { tags.optString("mobile") }
                .ifBlank { null }

            val hours = tags.optString("opening_hours").ifBlank { null }
            val distance = haversineMeters(origin.lat, origin.lon, lat, lon)

            result.add(
                NearbyPlace(
                    id = id,
                    name = rawName,
                    category = category,
                    lat = lat,
                    lon = lon,
                    distanceMeters = distance,
                    address = address,
                    phone = phone,
                    openingHours = hours,
                )
            )
        }

        return result.sortedBy { it.distanceMeters }
    }

    private fun detectCategory(tags: JSONObject): PlaceCategory = when {
        tags.optString("amenity") == "fuel" -> PlaceCategory.FUEL
        tags.optString("shop") == "tyres" -> PlaceCategory.TYRES
        else -> PlaceCategory.REPAIR
    }

    private fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6_371_000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return 2 * r * atan2(sqrt(a), sqrt(1 - a))
    }
}
