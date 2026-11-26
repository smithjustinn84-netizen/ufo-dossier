package com.ufo.dossier.domain.repository

import com.ufo.dossier.domain.model.CaseScenario

interface ScenarioCatalog {
    val all: List<CaseScenario>
    fun byId(caseId: String): CaseScenario
    fun findById(caseId: String): CaseScenario?
}
