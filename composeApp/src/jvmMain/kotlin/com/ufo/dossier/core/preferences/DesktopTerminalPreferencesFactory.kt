package com.ufo.dossier.core.preferences

import com.ufo.dossier.core.platform.DesktopAppDirs
import kotlinx.coroutines.Dispatchers
import java.io.File

object DesktopTerminalPreferencesFactory {
    fun create(dataDir: File = DesktopAppDirs.dataDir): DataStoreTerminalPreferences {
        val dataStore = createTerminalPreferencesDataStore(
            producePath = { File(dataDir, TERMINAL_PREFERENCES_FILE_NAME).absolutePath },
        )
        return DataStoreTerminalPreferences(
            dataStore = dataStore,
            ioDispatcher = Dispatchers.IO,
        )
    }
}
