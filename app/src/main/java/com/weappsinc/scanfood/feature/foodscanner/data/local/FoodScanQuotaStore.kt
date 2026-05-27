package com.weappsinc.scanfood.feature.foodscanner.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.time.LocalDate
import kotlinx.coroutines.flow.first

private val Context.quotaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "food_scan_quota",
)

class FoodScanQuotaStore(
    private val context: Context,
) {
    private val dateKey = stringPreferencesKey("local_date")
    private val remainingKey = intPreferencesKey("remaining")
    private val scansTodayKey = intPreferencesKey("scans_today")
    private val dailyLimitKey = intPreferencesKey("daily_limit")

    suspend fun getCachedRemaining(): Int? {
        val today = LocalDate.now().toString()
        val prefs = context.quotaDataStore.data.first()
        if (prefs[dateKey] != today) return null
        return prefs[remainingKey]
    }

    suspend fun saveFromServer(scansToday: Int, remaining: Int, dailyLimit: Int) {
        val today = LocalDate.now().toString()
        context.quotaDataStore.edit { prefs ->
            prefs[dateKey] = today
            prefs[scansTodayKey] = scansToday
            prefs[remainingKey] = remaining
            prefs[dailyLimitKey] = dailyLimit
        }
    }

    suspend fun hasLocalQuota(): Boolean {
        val remaining = getCachedRemaining() ?: return true
        return remaining > 0
    }
}
