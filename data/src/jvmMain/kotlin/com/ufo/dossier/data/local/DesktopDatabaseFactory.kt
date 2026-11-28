package com.ufo.dossier.data.local

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.ufo.dossier.core.platform.DesktopAppDirs
import kotlinx.coroutines.Dispatchers
import java.io.File

object DesktopDatabaseFactory {
    fun create(dataDir: File = DesktopAppDirs.dataDir): DossierDatabase = Room.databaseBuilder<DossierDatabase>(
        name = File(dataDir, DossierDatabase.DB_NAME).absolutePath,
    )
        .setDriver(BundledSQLiteDriver())
        .addMigrations(DossierDatabase.MIGRATION_1_2)
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
