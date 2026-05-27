package com.weappsinc.scanfood.core.device

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.clientIdDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ai_client_id",
)

class AiClientIdProvider(
    private val context: Context,
) {
    private val key = stringPreferencesKey("client_id_hex")

    suspend fun getClientId(): String {
        val stored = context.clientIdDataStore.data.map { prefs ->
            prefs[key]
        }.first()
        if (!stored.isNullOrBlank() && stored.length >= 32) {
            return stored
        }
        val created = UUID.randomUUID().toString().replace("-", "")
        context.clientIdDataStore.edit { prefs ->
            prefs[key] = created
        }
        return created
    }
}
