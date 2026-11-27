package com.ufo.dossier.feature.archive

import com.ufo.dossier.domain.engine.CaseReducer
import com.ufo.dossier.domain.engine.CaseEvent
import com.ufo.dossier.domain.scenario.CaseIds
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import com.ufo.dossier.feature.archive.components.mostRecentInProgress
import com.ufo.dossier.feature.archive.components.recencyRank
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ArchiveRecencyTest {
    private val catalog = CuratedScenarioCatalog()
    private val reducer = CaseReducer()

    private val hangar = catalog.byId(CaseIds.HANGAR_18).let { scenario ->
        reducer.reduce(
            scenario = scenario,
            current = scenario.initialState(),
            event = CaseEvent.WordsExtracted(
                hotspotId = "hs_h18_morales_speech",
                wordIds = listOf("w_h18_morales"),
            ),
        ).newState
    }
    private val rendlesham = catalog.byId(CaseIds.RENDLESHAM_CORRIDOR).let { scenario ->
        reducer.reduce(
            scenario = scenario,
            current = scenario.initialState(),
            event = CaseEvent.HotspotScanCompleted("hs_rc_geiger_scan"),
        ).newState
    }
    private val savedStates = mapOf(hangar.caseId to hangar, rendlesham.caseId to rendlesham)

    @Test
    fun picksTheInProgressCasePlayedLast() {
        val recent = listOf(CaseIds.RENDLESHAM_CORRIDOR, CaseIds.HANGAR_18)
        assertEquals(CaseIds.RENDLESHAM_CORRIDOR, mostRecentInProgress(catalog.all, savedStates, recent)?.id)
    }

    @Test
    fun noInProgressCaseMeansNoPick() {
        assertNull(mostRecentInProgress(catalog.all, emptyMap(), emptyList()))
    }

    @Test
    fun unsavedCasesRankAfterSavedOnes() {
        val recent = listOf(CaseIds.HANGAR_18)
        assertEquals(0, recencyRank(CaseIds.HANGAR_18, recent))
        assertEquals(Int.MAX_VALUE, recencyRank(CaseIds.RENDLESHAM_CORRIDOR, recent))
    }
}
