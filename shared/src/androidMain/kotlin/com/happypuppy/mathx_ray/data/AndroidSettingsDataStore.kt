package com.happypuppy.mathx_ray.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

internal val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

fun SettingsRepository(context: Context): SettingsRepository =
    SettingsRepository(context.applicationContext.settingsDataStore)
