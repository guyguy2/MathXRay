package com.happypuppy.mathx_ray.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.happypuppy.mathx_ray.domain.ColorPalette
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.SoundPack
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
internal val COLOR_PALETTE_KEY = stringPreferencesKey("color_palette")
internal val SOUND_PACK_KEY = stringPreferencesKey("sound_pack")
internal val QUIZ_MODE_KEY = booleanPreferencesKey("quiz_mode")
internal val SOLVED_COUNT_KEY = intPreferencesKey("solved_count")
internal val QUIZ_SOLVED_COUNT_KEY = intPreferencesKey("quiz_solved_count")
internal val UNLOCKED_STICKERS_KEY = stringSetPreferencesKey("unlocked_stickers")

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.System,
    val dynamicColor: Boolean = false,
    val digitRange: DigitRange = DigitRange.Three,
    val soundEffects: Boolean = true,
    val colorPalette: ColorPalette = ColorPalette.Playroom,
    val soundPack: SoundPack = SoundPack.Marimba,
    val quizMode: Boolean = false,
    val solvedCount: Int = 0,
    val quizSolvedCount: Int = 0,
    val unlockedStickers: Set<String> = emptySet(),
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
                dynamicColor = prefs[DYNAMIC_COLOR_KEY] ?: false,
                digitRange = DigitRange.fromToken(prefs[DIGIT_RANGE_KEY]),
                soundEffects = prefs[SOUND_EFFECTS_KEY] ?: true,
                colorPalette = ColorPalette.fromToken(prefs[COLOR_PALETTE_KEY]),
                soundPack = SoundPack.fromToken(prefs[SOUND_PACK_KEY]),
                quizMode = prefs[QUIZ_MODE_KEY] ?: false,
                solvedCount = (prefs[SOLVED_COUNT_KEY] ?: 0).coerceAtLeast(0),
                quizSolvedCount = (prefs[QUIZ_SOLVED_COUNT_KEY] ?: 0).coerceAtLeast(0),
                unlockedStickers = prefs[UNLOCKED_STICKERS_KEY] ?: emptySet(),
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

    suspend fun setColorPalette(palette: ColorPalette) {
        dataStore.edit { it[COLOR_PALETTE_KEY] = palette.token }
    }

    suspend fun setSoundPack(pack: SoundPack) {
        dataStore.edit { it[SOUND_PACK_KEY] = pack.token }
    }

    suspend fun setQuizMode(enabled: Boolean) {
        dataStore.edit { it[QUIZ_MODE_KEY] = enabled }
    }

    suspend fun recordSolvedProblem(wasQuiz: Boolean, newStickers: Set<String>) {
        dataStore.edit { prefs ->
            val currentSolved = (prefs[SOLVED_COUNT_KEY] ?: 0).coerceAtLeast(0)
            prefs[SOLVED_COUNT_KEY] = currentSolved + 1
            if (wasQuiz) {
                val currentQuizSolved = (prefs[QUIZ_SOLVED_COUNT_KEY] ?: 0).coerceAtLeast(0)
                prefs[QUIZ_SOLVED_COUNT_KEY] = currentQuizSolved + 1
            }
            if (newStickers.isNotEmpty()) {
                val existing = prefs[UNLOCKED_STICKERS_KEY] ?: emptySet()
                prefs[UNLOCKED_STICKERS_KEY] = existing + newStickers
            }
        }
    }

    suspend fun resetAll() {
        dataStore.edit { it.clear() }
    }
}
