package com.happypuppy.mathx_ray.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private const val TAG = "SettingsRepository"

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

internal val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
internal val DYNAMIC_COLOR_KEY = booleanPreferencesKey("dynamic_color")
internal val DIGIT_RANGE_KEY = stringPreferencesKey("digit_range")
internal val SOUND_EFFECTS_KEY = booleanPreferencesKey("sound_effects")

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.System,
    val dynamicColor: Boolean = true,
    val digitRange: DigitRange = DigitRange.Three,
    val soundEffects: Boolean = true,
)

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    constructor(context: Context) : this(context.applicationContext.settingsDataStore)

    val settings: Flow<AppSettings> = dataStore.data
        .catch { e ->
            if (e is IOException) {
                Log.w(TAG, "Failed to read settings, falling back to defaults", e)
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { prefs ->
            AppSettings(
                themeMode = ThemeMode.fromToken(prefs[THEME_MODE_KEY]),
                dynamicColor = prefs[DYNAMIC_COLOR_KEY] ?: true,
                digitRange = DigitRange.fromToken(prefs[DIGIT_RANGE_KEY]),
                soundEffects = prefs[SOUND_EFFECTS_KEY] ?: true,
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[THEME_MODE_KEY] = mode.token }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        dataStore.edit { it[DYNAMIC_COLOR_KEY] = enabled }
    }

    suspend fun setDigitRange(range: DigitRange) {
        dataStore.edit { it[DIGIT_RANGE_KEY] = range.token }
    }

    suspend fun setSoundEffects(enabled: Boolean) {
        dataStore.edit { it[SOUND_EFFECTS_KEY] = enabled }
    }

    suspend fun resetAll() {
        dataStore.edit { it.clear() }
    }
}
