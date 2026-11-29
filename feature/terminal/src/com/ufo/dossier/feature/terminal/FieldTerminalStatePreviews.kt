package com.ufo.dossier.feature.terminal

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme
import com.ufo.dossier.core.ui.preview.PreviewFixtures
import com.ufo.dossier.domain.model.CaseRank
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState

// Whole-screen previews across the game's progression and all curated cases. The screenshot
// tests wrap Incident1994Turn0Preview (FieldTerminalScreen.kt); these are for development.

@Preview(name = "Terminal Mid investigation", showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun TerminalMidInvestigationPreview() = TerminalPreview(PreviewFixtures.midInvestigation())

@Preview(name = "Terminal Ready to deduce", showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun TerminalReadyToDeducePreview() = TerminalPreview(PreviewFixtures.readyToDeduce())

@Preview(name = "Terminal Deduce close", showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun TerminalDeduceClosePreview() = TerminalPreview(PreviewFixtures.firstPanelChecked(mistakes = 2), deduce = true)

@Preview(name = "Terminal Case closed", showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun TerminalCaseClosedPreview() = TerminalPreview(PreviewFixtures.closed(rank = CaseRank.S), deduce = true)

@Preview(name = "Terminal Mid investigation tablet", showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
fun TerminalMidInvestigationTabletPreview() = TerminalPreview(PreviewFixtures.firstPanelPartFilled())

@Preview(name = "Terminal Rendlesham", showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun TerminalRendleshamPreview() =
    TerminalPreview(PreviewFixtures.fresh(PreviewFixtures.rendlesham), PreviewFixtures.rendlesham)

@Preview(name = "Terminal High Plains", showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun TerminalHighPlainsPreview() =
    TerminalPreview(PreviewFixtures.fresh(PreviewFixtures.highPlains), PreviewFixtures.highPlains)

@Preview(name = "Terminal Point Pleasant", showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun TerminalPointPleasantPreview() =
    TerminalPreview(PreviewFixtures.fresh(PreviewFixtures.pointPleasant), PreviewFixtures.pointPleasant)

@Preview(name = "Terminal Nimitz", showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun TerminalNimitzPreview() = TerminalPreview(PreviewFixtures.fresh(PreviewFixtures.nimitz), PreviewFixtures.nimitz)

@Composable
private fun TerminalPreview(
    state: CaseState,
    scenario: CaseScenario = PreviewFixtures.hangar18,
    deduce: Boolean = false,
) {
    FieldTerminalTheme {
        FieldTerminalScreen(
            scenario = scenario,
            caseState = state,
            turnLogs = PreviewFixtures.turnLogs(scenario),
            scrollToTopEpoch = 0,
            onEvent = {},
            onResetCase = {},
            onBackToArchive = {},
            initialModeDeduce = deduce,
        )
    }
}
