package com.real1editor.enough.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "enough_settings",
)

class SettingsDataStore(context: Context) {
    private val store = context.applicationContext.dataStore

    val monitoringEnabled: Flow<Boolean> = store.data.map { prefs ->
        prefs[MONITORING_ENABLED] ?: true
    }

    val cooldownSeconds: Flow<Int> = store.data.map { prefs ->
        prefs[COOLDOWN_SECONDS] ?: DEFAULT_COOLDOWN_SECONDS
    }

    suspend fun setMonitoringEnabled(enabled: Boolean) {
        store.edit { it[MONITORING_ENABLED] = enabled }
    }

    suspend fun setCooldownSeconds(seconds: Int) {
        store.edit { it[COOLDOWN_SECONDS] = seconds.coerceIn(0, 300) }
    }

    companion object {
        private val MONITORING_ENABLED = booleanPreferencesKey("monitoring_enabled")
        private val COOLDOWN_SECONDS = intPreferencesKey("cooldown_seconds")
        const val DEFAULT_COOLDOWN_SECONDS = 20
    }
}
