package com.ufo.dossier.core.testing

import com.ufo.dossier.data.local.CaseStateEntity
import com.ufo.dossier.data.local.CaseTruthEntity
import com.ufo.dossier.data.local.TurnHistoryEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Holds the [InMemoryCaseDao] fake to the same contract that CaseDaoTest (androidDeviceTest)
 * checks against real Room/SQLite. Keep the two in step when CaseDao changes.
 */
class InMemoryCaseDaoContractTest {

    private val dao = InMemoryCaseDao()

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
}
