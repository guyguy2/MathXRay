package com.happypuppy.mathx_ray.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.happypuppy.mathx_ray.ui.DigitRange
import com.happypuppy.mathx_ray.ui.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

private val THEME_MODE_KEY = intPreferencesKey("theme_mode")
private val DYNAMIC_COLOR_KEY = booleanPreferencesKey("dynamic_color")
private val DIGIT_RANGE_KEY = intPreferencesKey("digit_range")

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.System,
    val dynamicColor: Boolean = true,
    val digitRange: DigitRange = DigitRange.Three,
)

class SettingsRepository(private val context: Context) {

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            themeMode = ThemeMode.entries.getOrNull(prefs[THEME_MODE_KEY] ?: ThemeMode.System.ordinal) ?: ThemeMode.System,
            dynamicColor = prefs[DYNAMIC_COLOR_KEY] ?: true,
            digitRange = DigitRange.entries.getOrNull(prefs[DIGIT_RANGE_KEY] ?: DigitRange.Three.ordinal) ?: DigitRange.Three,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[THEME_MODE_KEY] = mode.ordinal }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.settingsDataStore.edit { it[DYNAMIC_COLOR_KEY] = enabled }
    }

    suspend fun setDigitRange(range: DigitRange) {
        context.settingsDataStore.edit { it[DIGIT_RANGE_KEY] = range.ordinal }
    }

    suspend fun resetAll() {
        context.settingsDataStore.edit { it.clear() }
    }
}
