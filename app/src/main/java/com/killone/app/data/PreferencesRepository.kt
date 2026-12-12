package com.killone.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "killone_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val WHITELIST = stringSetPreferencesKey("whitelist_packages")
        val INCLUDE_SYSTEM = booleanPreferencesKey("include_system_apps")
        val AUTO_RETURN = booleanPreferencesKey("auto_return_to_app")
        val LAST_KILLED_COUNT = intPreferencesKey("last_killed_count")
        val LAST_FREED_RAM_MB = longPreferencesKey("last_freed_ram_mb")
        val LAST_KILL_TIMESTAMP = longPreferencesKey("last_kill_timestamp")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            whitelist = prefs[Keys.WHITELIST] ?: emptySet(),
            includeSystemApps = prefs[Keys.INCLUDE_SYSTEM] ?: false,
            autoReturnToApp = prefs[Keys.AUTO_RETURN] ?: true,
            lastKilledCount = prefs[Keys.LAST_KILLED_COUNT] ?: 0,
            lastFreedRamMb = prefs[Keys.LAST_FREED_RAM_MB] ?: 0L,
            lastKillTimestamp = prefs[Keys.LAST_KILL_TIMESTAMP] ?: 0L
        )
    }

    suspend fun getSettingsSnapshot(): UserSettings = settingsFlow.first()

    suspend fun toggleWhitelist(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.WHITELIST]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            prefs[Keys.WHITELIST] = current
        }
    }

    suspend fun setIncludeSystemApps(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.INCLUDE_SYSTEM] = enabled
        }
    }

    suspend fun setAutoReturnToApp(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTO_RETURN] = enabled
        }
    }

    suspend fun saveLastKillResult(killedCount: Int, freedRamMb: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_KILLED_COUNT] = killedCount
            prefs[Keys.LAST_FREED_RAM_MB] = freedRamMb.coerceAtLeast(0L)
            prefs[Keys.LAST_KILL_TIMESTAMP] = System.currentTimeMillis()
        }
    }
}
