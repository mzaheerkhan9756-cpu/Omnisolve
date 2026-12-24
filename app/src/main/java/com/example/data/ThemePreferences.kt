package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.omniDataStore by preferencesDataStore(name = "omnisolve_prefs")

class ThemePreferences(private val context: Context) {
    private val keyIsLightMode = booleanPreferencesKey("is_light_mode")

    val isLightMode: Flow<Boolean> = context.omniDataStore.data.map { prefs ->
        prefs[keyIsLightMode] ?: false // Default to Dark/Indigo theme matching visual design
    }

    suspend fun setLightMode(enabled: Boolean) {
        context.omniDataStore.edit { prefs ->
            prefs[keyIsLightMode] = enabled
        }
    }
}
