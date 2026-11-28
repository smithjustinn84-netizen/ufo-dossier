package com.ufo.dossier.data.local

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/**
 * Validates every Room migration against the exported schemas in composeApp/schemas, and that
 * player progress written by v1 builds survives the upgrade.
 */
@RunWith(AndroidJUnit4::class)
class DossierDatabaseMigrationTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val dbFile = instrumentation.targetContext.getDatabasePath(TEST_DB)

    @get:Rule
    val helper = MigrationTestHelper(
        instrumentation = instrumentation,
        file = dbFile,
        driver = BundledSQLiteDriver(),
        databaseClass = DossierDatabase::class,
    )

    /** Each test builds its own v1 file; never reuse one another test already upgraded. */
    @Before
    fun deleteLeftoverDatabase() {
        instrumentation.targetContext.deleteDatabase(TEST_DB)
    }

    @Test
    fun migrate1To2KeepsProgressAndAddsCaseTruth() = runTest {
        helper.createDatabase(1).use { v1 ->
            v1.execSQL(
                "INSERT INTO case_state (caseId, turnNumber, stateJson, updatedAtMillis) " +
                    "VALUES ('incident_1994_hangar_18', 7, '{\"schemaVersion\":4}', 1234)",
            )
            v1.execSQL(
                "INSERT INTO turn_history (caseId, turnNumber, actionId, summary, timestampMillis) " +
                    "VALUES ('incident_1994_hangar_18', 7, 'inspect:hs', 'Inspected', 1234)",
            )
        }

        helper.runMigrationsAndValidate(2, listOf(DossierDatabase.MIGRATION_1_2)).use { v2 ->
            assertEquals(
                7L,
                v2.singleLong("SELECT turnNumber FROM case_state WHERE caseId = 'incident_1994_hangar_18'"),
            )
            assertEquals(1L, v2.singleLong("SELECT COUNT(*) FROM turn_history"))
            assertEquals(0L, v2.singleLong("SELECT COUNT(*) FROM case_truth"))
        }
    }

    /** Opening through the production builder with all migrations must succeed on a v1 file. */
    @Test
    fun productionBuilderOpensAMigratedV1Database() = runTest {
        helper.createDatabase(1).use { v1 ->
            v1.execSQL(
                "INSERT INTO case_state (caseId, turnNumber, stateJson, updatedAtMillis) " +
                    "VALUES ('incident_1994_hangar_18', 3, '{}', 1)",
            )
        }

        val db = Room.databaseBuilder<DossierDatabase>(instrumentation.targetContext, dbFile.absolutePath)
            .setDriver(BundledSQLiteDriver())
            .addMigrations(DossierDatabase.MIGRATION_1_2)
            .build()
        try {
            val dao = db.caseDao()
            assertEquals(3, assertNotNull(dao.getCaseState("incident_1994_hangar_18")).turnNumber)
            dao.insertCaseTruthIfAbsent(CaseTruthEntity("incident_1994_hangar_18", "{}", 1))
            assertNotNull(dao.getCaseTruth("incident_1994_hangar_18"))
        } finally {
            db.close()
        }
    }

    private fun SQLiteConnection.singleLong(sql: String): Long = prepare(sql).use { statement ->
        check(statement.step()) { "No row for: $sql" }
        statement.getLong(0)
    }

    private companion object {
        const val TEST_DB = "migration-test.db"
    }
}
