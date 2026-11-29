package com.ufo.dossier.data.local

import android.content.Context
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

object AndroidDatabaseFactory {
    fun create(context: Context): DossierDatabase {
        val appContext = context.applicationContext
        val dbFile = appContext.getDatabasePath(DossierDatabase.DB_NAME)
        return Room.databaseBuilder<DossierDatabase>(
            context = appContext,
            name = dbFile.absolutePath,
        )
            .setDriver(BundledSQLiteDriver())
            .addMigrations(DossierDatabase.MIGRATION_1_2)
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }
}
