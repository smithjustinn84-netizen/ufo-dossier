package com.ufo.dossier.data.repository

import com.ufo.dossier.core.testing.InMemoryCaseDao
import com.ufo.dossier.core.time.ClockProvider
import com.ufo.dossier.data.local.CaseStateEntity
import com.ufo.dossier.domain.model.CaseRank
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.PanelFeedbackStatus
import com.ufo.dossier.domain.model.TurnLogEntry
import com.ufo.dossier.domain.scenario.CaseIds
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.coroutines.CoroutineContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class FakeClock(var now: Long = 1_000L) : ClockProvider {
    override fun nowMillis(): Long = now
}

/**
 * Persistence-boundary behaviour of [RoomCaseRepository]: JSON round-trips, legacy/corrupt save
 * fallback, ordering, and reset scoping. Uses the shared [InMemoryCaseDao] fake; the real SQL is
 * covered by the device tests in androidDeviceTest.
 */
class RoomCaseRepositoryTest {

    private val catalog = CuratedScenarioCatalog()
    private val hangar = catalog.byId(CaseIds.HANGAR_18)
    private val dao = InMemoryCaseDao()
    private val clock = FakeClock()
    private val repository = RoomCaseRepository(dao, catalog, clockProvider = clock)

    private suspend fun putRaw(caseId: String, json: String, updatedAt: Long = 0L) =
        dao.upsertCaseState(CaseStateEntity(caseId, turnNumber = 0, stateJson = json, updatedAtMillis = updatedAt))

    @Test
    fun richStateSurvivesASaveLoadRoundTrip() = runTest {
        val state = hangar.initialState().copy(
            turnNumber = 9,
            inspectedHotspotIds = setOf("hs_h18_vance_speech", "hs_h18_floppy_scan"),
            scannedHotspotIds = setOf("hs_h18_floppy_scan"),
            collectedWordIds = listOf("b", "a", "c"), // order matters for the word bank
            placedWords = mapOf("slot_1" to "a"),
            panelFeedback = mapOf("panel_h18_identities" to PanelFeedbackStatus.CLOSE_TWO_OR_FEWER),
            solvedPanelIds = setOf("panel_h18_forensics"),
            totalSubmissions = 5,
            introAcknowledged = true,
            caseClosed = true,
            finalRank = CaseRank.A,
            finalScore = 3,
            verdictSummary = "A-RANK // SENIOR ANALYST\nline two",
        )
        repository.saveCaseState(state)

        assertEquals(state, repository.getOrInitializeCase(hangar))
        assertEquals(state, repository.observeCaseState(hangar).first())
        assertEquals(clock.now, dao.getCaseState(hangar.id)!!.updatedAtMillis)
        assertEquals(9, dao.getCaseState(hangar.id)!!.turnNumber)
    }

    @Test
    fun unknownJsonKeysFromNewerBuildsAreIgnored() = runTest {
        val encoded = Json { encodeDefaults = true }.encodeToString(
            CaseState.serializer(),
            hangar.initialState().copy(turnNumber = 3),
        )
        putRaw(hangar.id, encoded.dropLast(1) + ""","futureField":{"x":1}}""")

        assertEquals(3, repository.getOrInitializeCase(hangar).turnNumber)
    }

    @Test
    fun missingSaveInitializesAndPersistsTheFirstScene() = runTest {
        assertEquals(hangar.initialState(), repository.observeCaseState(hangar).first())
        assertNull(dao.getCaseState(hangar.id))

        val state = repository.getOrInitializeCase(hangar)
        assertEquals(hangar.initialState(), state)
        assertNotNull(dao.getCaseState(hangar.id), "Initial state is written through")
    }

    @Test
    fun unusableSavesFallBackToAFreshCaseAndAreRewritten() = runTest {
        val unusable = mapOf(
            "corrupt json" to "{not json",
            "legacy save without schemaVersion" to
                """{"caseId":"${hangar.id}","turnNumber":12,"activeSceneId":"scene_h18_tarmac"}""",
            "older schema" to
                """{"schemaVersion":3,"caseId":"${hangar.id}","turnNumber":12,"activeSceneId":"scene_h18_tarmac"}""",
            "blank active scene" to
                """{"schemaVersion":${CaseState.CURRENT_SCHEMA_VERSION},"caseId":"${hangar.id}","turnNumber":12,"activeSceneId":""}""",
        )
        unusable.forEach { (label, json) ->
            putRaw(hangar.id, json)

            // Observing is read-only: the bad row is untouched until the case is initialized.
            assertEquals(hangar.initialState(), repository.observeCaseState(hangar).first(), label)
            assertEquals(json, dao.getCaseState(hangar.id)!!.stateJson, label)

            assertEquals(hangar.initialState(), repository.getOrInitializeCase(hangar), label)

            val rewritten = dao.getCaseState(hangar.id)!!
            assertEquals(
                hangar.initialState(),
                Json { ignoreUnknownKeys = true }.decodeFromString(CaseState.serializer(), rewritten.stateJson),
                "$label: unusable save must be overwritten with the fresh state",
            )
        }
    }

    @Test
    fun observeAllDropsUnknownCasesAndOrdersByMostRecentlySaved() = runTest {
        val ids = catalog.all.map { it.id }
        clock.now = 100
        repository.saveCaseState(catalog.byId(ids[0]).initialState())
        clock.now = 300
        repository.saveCaseState(catalog.byId(ids[1]).initialState())
        clock.now = 200
        repository.saveCaseState(catalog.byId(ids[2]).initialState())
        putRaw("case_from_a_removed_dlc", "{}", updatedAt = 999)

        val all = repository.observeAllCaseStates().first()
        assertEquals(listOf(ids[1], ids[2], ids[0]), all.keys.toList())
    }

    @Test
    fun turnLogsMapBackNewestFirst() = runTest {
        repeat(3) { i ->
            repository.appendTurnLog(
                TurnLogEntry(
                    caseId = hangar.id,
                    turnNumber = i,
                    actionId = "a$i",
                    summary = "s$i",
                    timestampMillis = i * 10L,
                ),
            )
        }
        val logs = repository.observeTurnLogs(hangar.id).first()
        assertEquals(listOf(2, 1, 0), logs.map { it.turnNumber })
        assertEquals("s2", logs.first().summary)
        assertEquals(20L, logs.first().timestampMillis)
    }

    @Test
    fun resetCaseClearsOnlyThatCasesProgressAndHistory() = runTest {
        val other = catalog.all.first { it.id != hangar.id }
        repository.saveCaseState(hangar.initialState().copy(turnNumber = 7))
        repository.saveCaseState(other.initialState().copy(turnNumber = 4))
        repository.appendTurnLog(
            TurnLogEntry(caseId = hangar.id, turnNumber = 7, actionId = "x", summary = "x", timestampMillis = 0),
        )
        repository.appendTurnLog(
            TurnLogEntry(caseId = other.id, turnNumber = 4, actionId = "y", summary = "y", timestampMillis = 0),
        )

        val fresh = repository.resetCase(hangar)

        assertEquals(hangar.initialState(), fresh)
        assertEquals(fresh, repository.getOrInitializeCase(hangar))
        assertTrue(repository.observeTurnLogs(hangar.id).first().isEmpty())
        assertEquals(4, repository.getOrInitializeCase(other).turnNumber)
        assertEquals(1, repository.observeTurnLogs(other.id).first().size)
    }

    @Test
    fun resetAllCasesPurgesEveryCatalogCase() = runTest {
        catalog.all.forEach { scenario ->
            repository.saveCaseState(scenario.initialState().copy(turnNumber = 5))
            repository.appendTurnLog(
                TurnLogEntry(caseId = scenario.id, turnNumber = 5, actionId = "x", summary = "x", timestampMillis = 0),
            )
        }

        repository.resetAllCases()

        assertTrue(repository.observeAllCaseStates().first().isEmpty())
        catalog.all.forEach { scenario ->
            assertNull(dao.getCaseState(scenario.id))
            assertTrue(repository.observeTurnLogs(scenario.id).first().isEmpty())
        }
    }

    @Test
    fun daoProviderIsDeferredAndDispatchedOffCallerThread() = runTest {
        var resolvedCount = 0
        var dispatchCount = 0
        val trackingDispatcher = object : CoroutineDispatcher() {
            override fun dispatch(context: CoroutineContext, block: Runnable) {
                dispatchCount++
                block.run()
            }
        }
        val lazyRepo = RoomCaseRepository(
            caseDaoProvider = {
                resolvedCount++
                dao
            },
            scenarioCatalog = catalog,
            clockProvider = clock,
            workDispatcher = trackingDispatcher,
        )

        assertEquals(0, resolvedCount, "Constructing repository must not eagerly open Room database")
        assertEquals(0, dispatchCount)

        val state = lazyRepo.getOrInitializeCase(hangar)
        assertEquals(hangar.initialState(), state)
        assertEquals(1, resolvedCount, "DAO provider should be resolved lazily once on first operation")
        assertTrue(dispatchCount > 0, "Persistence work should execute on configured workDispatcher")

        val observed = lazyRepo.observeCaseState(hangar).first()
        assertEquals(state, observed)
        assertEquals(1, resolvedCount, "Cached DAO should be reused without re-invoking provider")
        assertFalse(lazyRepo.observeAllCaseStates().first().isEmpty())
    }
}
