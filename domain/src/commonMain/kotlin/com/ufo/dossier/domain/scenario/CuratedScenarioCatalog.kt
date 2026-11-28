package com.ufo.dossier.domain.scenario

import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.repository.ScenarioCatalog
import com.ufo.dossier.domain.scenario.cases.hangar18Scenario
import com.ufo.dossier.domain.scenario.cases.highPlainsMesaScenario
import com.ufo.dossier.domain.scenario.cases.nimitzStrikeGroupScenario
import com.ufo.dossier.domain.scenario.cases.pointPleasantScenario
import com.ufo.dossier.domain.scenario.cases.rendleshamCorridorScenario

object CaseIds {
    const val HANGAR_18 = CaseState.DEFAULT_CASE_ID
    const val RENDLESHAM_CORRIDOR = "incident_1980_rendlesham_corridor"
    const val HIGH_PLAINS_MESA = "incident_1991_high_plains_mesa"
    const val POINT_PLEASANT = "incident_1967_point_pleasant"
    const val NIMITZ_STRIKE_GROUP = "incident_2004_nimitz_strike_group"
}

/**
 * Registry of hand-crafted, offline curated UAP and cryptid investigation scenarios utilizing
 * all bundled portraits, forensic artifacts, and sector scenes in
 * [com.ufo.dossier.core.assets.DossierAssetRegistry].
 */
class CuratedScenarioCatalog : ScenarioCatalog {
    override val all: List<CaseScenario> = listOf(
        hangar18Scenario(),
        rendleshamCorridorScenario(),
        highPlainsMesaScenario(),
        pointPleasantScenario(),
        nimitzStrikeGroupScenario(),
    )

    private val byIdMap: Map<String, CaseScenario> = all.associateBy { it.id }

    override fun byId(caseId: String): CaseScenario = byIdMap[caseId] ?: all.first()

    override fun findById(caseId: String): CaseScenario? = byIdMap[caseId]
}
