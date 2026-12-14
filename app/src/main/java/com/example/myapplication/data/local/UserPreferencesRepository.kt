package com.example.myapplication.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "so_xe_prefs")

enum class ThemeMode(val labelVi: String) {
    SYSTEM("Theo hệ thống"),
    LIGHT("Sáng (Giấy sổ)"),
    DARK("Tối (Đồng hồ đêm)")
}

data class AppPreferences(
    val selectedBikeId: Long? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val notifyBeforeKm: Int = 200,
    val notifyBeforeDays: Int = 7,
    val notificationsEnabled: Boolean = true,
    val sosPhoneNumber: String = ""
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_BIKE_ID = longPreferencesKey("selected_bike_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val NOTIFY_BEFORE_KM = intPreferencesKey("notify_before_km")
        val NOTIFY_BEFORE_DAYS = intPreferencesKey("notify_before_days")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val SOS_PHONE = stringPreferencesKey("sos_phone")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        AppPreferences(
            selectedBikeId = prefs[Keys.SELECTED_BIKE_ID],
            themeMode = prefs[Keys.THEME_MODE]?.let {
                runCatching { ThemeMode.valueOf(it) }.getOrDefault(ThemeMode.SYSTEM)
            } ?: ThemeMode.SYSTEM,
            notifyBeforeKm = prefs[Keys.NOTIFY_BEFORE_KM] ?: 200,
            notifyBeforeDays = prefs[Keys.NOTIFY_BEFORE_DAYS] ?: 7,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            sosPhoneNumber = prefs[Keys.SOS_PHONE] ?: ""
        )
    }

    suspend fun getPreferencesOnce(): AppPreferences = preferencesFlow.first()

    suspend fun setSelectedBikeId(bikeId: Long) {
        context.dataStore.edit { it[Keys.SELECTED_BIKE_ID] = bikeId }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setReminderThresholds(beforeKm: Int, beforeDays: Int, enabled: Boolean) {
        context.dataStore.edit {
            it[Keys.NOTIFY_BEFORE_KM] = beforeKm.coerceIn(50, 1000)
            it[Keys.NOTIFY_BEFORE_DAYS] = beforeDays.coerceIn(1, 30)
            it[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setSosPhoneNumber(phone: String) {
        context.dataStore.edit { it[Keys.SOS_PHONE] = phone.trim() }
    }
}
