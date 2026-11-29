package com.ufo.dossier.data.local

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.cash.turbine.test
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The real SQL behind [CaseDao], on the device's SQLite via the bundled driver. The host-side
 * InMemoryCaseDao fake (:core:testing) is held to the same contract in InMemoryCaseDaoContractTest,
 * so ViewModel and repository tests that rely on it stay honest.
 */
@RunWith(AndroidJUnit4::class)
class CaseDaoTest {

    private lateinit var db: DossierDatabase
    private lateinit var dao: CaseDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder<DossierDatabase>(InstrumentationRegistry.getInstrumentation().targetContext)
            .setDriver(BundledSQLiteDriver())
            .build()
        dao = db.caseDao()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun upsertReplacesTheRowForTheSameCase() = runTest {
        dao.upsertCaseState(CaseStateEntity("a", 1, "{v1}", 10))
        dao.upsertCaseState(CaseStateEntity("a", 2, "{v2}", 20))

        assertEquals(CaseStateEntity("a", 2, "{v2}", 20), dao.getCaseState("a"))
        assertEquals(1, dao.observeAllCaseStates().first().size)
    }

    @Test
    fun caseTruthInsertIsFirstWriteWins() = runTest {
        dao.insertCaseTruthIfAbsent(CaseTruthEntity("a", "first", 1))
        dao.insertCaseTruthIfAbsent(CaseTruthEntity("a", "second", 2))

        assertEquals("first", dao.getCaseTruth("a")!!.truthJson)
    }

    @Test
    fun turnHistoryAutoIncrementsAndIsObservedNewestFirstPerCase() = runTest {
        dao.insertTurnHistory(
            TurnHistoryEntity(caseId = "a", turnNumber = 1, actionId = "x", summary = "one", timestampMillis = 1),
        )
        dao.insertTurnHistory(
            TurnHistoryEntity(caseId = "b", turnNumber = 1, actionId = "x", summary = "other", timestampMillis = 1),
        )
        dao.insertTurnHistory(
            TurnHistoryEntity(caseId = "a", turnNumber = 2, actionId = "x", summary = "two", timestampMillis = 2),
        )

        val rows = dao.observeTurnHistory("a").first()
        assertEquals(listOf("two", "one"), rows.map { it.summary })
        assertTrue(rows[0].id > rows[1].id)
    }

    @Test
    fun deletesAreScopedToOneCase() = runTest {
        dao.upsertCaseState(CaseStateEntity("a", 1, "{}", 1))
        dao.upsertCaseState(CaseStateEntity("b", 1, "{}", 1))
        dao.insertTurnHistory(
            TurnHistoryEntity(caseId = "a", turnNumber = 1, actionId = "x", summary = "a", timestampMillis = 1),
        )
        dao.insertTurnHistory(
            TurnHistoryEntity(caseId = "b", turnNumber = 1, actionId = "x", summary = "b", timestampMillis = 1),
        )

        dao.deleteCaseState("a")
        dao.deleteTurnHistory("a")

        assertNull(dao.getCaseState("a"))
        assertEquals(1, dao.getCaseState("b")!!.turnNumber)
        assertTrue(dao.observeTurnHistory("a").first().isEmpty())
        assertEquals(1, dao.observeTurnHistory("b").first().size)
    }

    @Test
    fun observeCaseStateEmitsOnEveryWriteAndNullAfterDelete() = runTest {
        dao.observeCaseState("a").test {
            assertNull(awaitItem())
            dao.upsertCaseState(CaseStateEntity("a", 1, "{}", 1))
            assertEquals(1, awaitItem()!!.turnNumber)
            dao.upsertCaseState(CaseStateEntity("a", 2, "{}", 2))
            assertEquals(2, awaitItem()!!.turnNumber)
            dao.deleteCaseState("a")
            assertNull(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
