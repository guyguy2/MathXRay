package com.happypuppy.mathx_ray.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.cinterop.ExperimentalForeignApi
import okio.Path.Companion.toPath
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

private const val SETTINGS_FILE_NAME = "settings.preferences_pb"

private var cachedDataStore: DataStore<Preferences>? = null

@OptIn(ExperimentalForeignApi::class)
internal fun iosSettingsDataStore(): DataStore<Preferences> {
    cachedDataStore?.let { return it }
    val documentsUrl = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    val basePath = requireNotNull(documentsUrl?.path) {
        "Unable to resolve iOS NSDocumentDirectory for settings DataStore"
    }
    val store = PreferenceDataStoreFactory.createWithPath(
        produceFile = { "$basePath/$SETTINGS_FILE_NAME".toPath() },
    )
    cachedDataStore = store
    return store
}
