package com.ufo.dossier.data.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

@Database(
    entities = [
        CaseStateEntity::class,
        CaseTruthEntity::class,
        TurnHistoryEntity::class,
    ],
    version = DossierDatabase.DATABASE_VERSION,
    exportSchema = true,
)
@ConstructedBy(DossierDatabaseConstructor::class)
abstract class DossierDatabase : RoomDatabase() {
    abstract fun caseDao(): CaseDao

    companion object {
        const val DB_NAME = "ufo_field_terminal.db"
        const val DATABASE_VERSION = 2

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `case_truth` (
                        `caseId` TEXT NOT NULL,
                        `truthJson` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`caseId`)
                    )
                    """.trimIndent(),
                )
            }
        }
    }
}

@Suppress("NO_ACTUAL_FOR_EXPECT", "KotlinNoActualForExpect")
expect object DossierDatabaseConstructor : RoomDatabaseConstructor<DossierDatabase> {
    override fun initialize(): DossierDatabase
}
