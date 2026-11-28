package com.ufo.dossier.domain.model

/**
 * Where a case stands for the player. Drives grouping on the archive and the card's colour:
 * amber = active, green = declassified (same rule as the terminal), neutral = untouched.
 */
enum class ArchiveCaseStatus {
    IN_PROGRESS,
    NEW,
    DECLASSIFIED,
}

fun archiveStatusOf(savedState: CaseState?): ArchiveCaseStatus = when {
    savedState == null -> ArchiveCaseStatus.NEW

    savedState.caseClosed -> ArchiveCaseStatus.DECLASSIFIED

    savedState.collectedWordIds.isNotEmpty() ||
        savedState.inspectedHotspotIds.isNotEmpty() ||
        savedState.solvedPanelIds.isNotEmpty() -> ArchiveCaseStatus.IN_PROGRESS

    else -> ArchiveCaseStatus.NEW
}

/** Position in [recentCaseIds] (0 = played last); cases never saved sort after all saved ones. */
fun recencyRank(caseId: String, recentCaseIds: List<String>): Int =
    recentCaseIds.indexOf(caseId).let { if (it < 0) Int.MAX_VALUE else it }

/** The in-progress case the player touched last: what "resume" means on the title and archive. */
fun mostRecentInProgress(
    scenarios: List<CaseScenario>,
    savedStates: Map<String, CaseState>,
    recentCaseIds: List<String>,
): CaseScenario? = scenarios
    .filter { archiveStatusOf(savedStates[it.id]) == ArchiveCaseStatus.IN_PROGRESS }
    .minByOrNull { recencyRank(it.id, recentCaseIds) }
