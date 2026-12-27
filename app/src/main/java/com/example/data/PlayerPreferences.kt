package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.playerPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cineflow_preferences",
)

data class PlayerSettings(
    val defaultSpeed: Float = 1.0f,
    val autoPlayNext: Boolean = true,
    val captionsEnabled: Boolean = true,
    val loopEnabled: Boolean = false,
)

class PlayerPreferences(private val context: Context) {
    private val keySpeed = floatPreferencesKey("default_speed")
    private val keyAutoPlay = booleanPreferencesKey("auto_play_next")
    private val keyCaptions = booleanPreferencesKey("captions_enabled")
    private val keyLoop = booleanPreferencesKey("loop_enabled")

    val settingsFlow: Flow<PlayerSettings> = context.playerPrefsDataStore.data.map { prefs ->
        PlayerSettings(
            defaultSpeed = prefs[keySpeed] ?: 1.0f,
            autoPlayNext = prefs[keyAutoPlay] ?: true,
            captionsEnabled = prefs[keyCaptions] ?: true,
            loopEnabled = prefs[keyLoop] ?: false,
        )
    }

    suspend fun setDefaultSpeed(speed: Float) {
        context.playerPrefsDataStore.edit { it[keySpeed] = speed }
    }

    suspend fun setAutoPlayNext(enabled: Boolean) {
        context.playerPrefsDataStore.edit { it[keyAutoPlay] = enabled }
    }

    suspend fun setCaptionsEnabled(enabled: Boolean) {
        context.playerPrefsDataStore.edit { it[keyCaptions] = enabled }
    }

    suspend fun setLoopEnabled(enabled: Boolean) {
        context.playerPrefsDataStore.edit { it[keyLoop] = enabled }
    }
}
