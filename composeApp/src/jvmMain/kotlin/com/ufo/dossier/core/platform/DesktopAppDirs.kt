package com.ufo.dossier.core.platform

import java.io.File

/** Per-user directory for the desktop build's save database and preferences. */
object DesktopAppDirs {
    private const val APP_DIR_NAME = "UFO Dossier"

    val dataDir: File by lazy {
        val home = System.getProperty("user.home")
        val os = System.getProperty("os.name").orEmpty().lowercase()
        val dir = when {
            os.contains("mac") -> File(home, "Library/Application Support/$APP_DIR_NAME")
            os.contains("win") -> File(System.getenv("APPDATA") ?: File(home, "AppData/Roaming").path, APP_DIR_NAME)
            else -> File(System.getenv("XDG_DATA_HOME") ?: File(home, ".local/share").path, "ufo-dossier")
        }
        dir.apply { mkdirs() }
    }
}
