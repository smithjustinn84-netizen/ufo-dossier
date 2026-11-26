package com.ufo.dossier.core.preferences

import android.content.Context

object AndroidTerminalPreferencesFactory {
    fun create(context: Context): DataStoreTerminalPreferences {
        val appContext = context.applicationContext
        val dataStore = createTerminalPreferencesDataStore(
            producePath = {
                appContext.filesDir.resolve(TERMINAL_PREFERENCES_FILE_NAME).absolutePath
            },
        )
        return DataStoreTerminalPreferences(dataStore)
    }
}
