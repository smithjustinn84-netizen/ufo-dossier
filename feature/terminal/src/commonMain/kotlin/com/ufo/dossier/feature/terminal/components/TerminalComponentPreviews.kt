package com.ufo.dossier.feature.terminal.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme
import com.ufo.dossier.core.ui.preview.PreviewFixtures
import com.ufo.dossier.domain.model.CaseRank
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.MiniPuzzleType

// Previews of the investigation building blocks, each fed a reachable game state from
// core/ui/preview/PreviewFixtures.kt. Names are stable so they can be rendered one at a time:
//   android preview render "?:androidApp" --fqn=com.ufo.dossier.feature.terminal.components.TerminalComponentPreviewsKt.<Name>

@Composable
private fun PreviewFrame(content: @Composable () -> Unit) {
    FieldTerminalTheme {
        Box(modifier = Modifier.fillMaxSize().background(FieldTerminalColors.MatteCharcoal)) { content() }
    }
}

// ---- Bars ----------------------------------------------------------------------------------

@Preview(name = "Bars Explore mid", widthDp = 412, heightDp = 260)
@Composable
fun BarsExploreMidPreview() = BarsPreview(PreviewFixtures.midInvestigation(), isExploreActive = true)

@Preview(name = "Bars Ready to deduce", widthDp = 412, heightDp = 260)
@Composable
fun BarsReadyToDeducePreview() = BarsPreview(PreviewFixtures.readyToDeduce(), isExploreActive = true)

@Preview(name = "Bars Deduce one solved", widthDp = 412, heightDp = 260)
@Composable
fun BarsDeduceOneSolvedPreview() = BarsPreview(PreviewFixtures.firstPanelChecked(), isExploreActive = false)

@Composable
private fun BarsPreview(state: CaseState, isExploreActive: Boolean, scenario: CaseScenario = PreviewFixtures.hangar18) {
    PreviewFrame {
        Column {
            FieldTerminalTopBar(
                scenario = scenario,
                caseState = state,
                isSoundMuted = false,
                onBackToArchive = {},
                onToggleMute = {},
                onOpenFieldLog = {},
            )
            Box(modifier = Modifier.weight(1f))
            InvestigationBottomBar(
                isExploreActive = isExploreActive,
                scenario = scenario,
                caseState = state,
                onSelectExplore = {},
                onSelectDeduce = {},
                onOpenNotes = {},
            )
        }
    }
}

// ---- EXPLORE: freeze-frame panel -----------------------------------------------------------

@Preview(name = "Explore Fresh", widthDp = 412, heightDp = 892)
@Composable
fun ExploreFreshPreview() = ExplorePreview(PreviewFixtures.fresh())

@Preview(name = "Explore Mid investigation", widthDp = 412, heightDp = 892)
@Composable
fun ExploreMidPreview() = ExplorePreview(PreviewFixtures.midInvestigation())

// A finished clue: words saved, SAVED badge, next-clue button. (Mid investigation already shows a scan-locked card.)
@Preview(name = "Explore Clue complete", widthDp = 412, heightDp = 892)
@Composable
fun ExploreClueCompletePreview() {
    val (hotspot, state) = PreviewFixtures.inspectedHotspot { !it.requiresScan && it.extractableWordIds.isNotEmpty() }
    ExplorePreview(state, selectedHotspotId = hotspot.id)
}

@Preview(name = "Explore Rendlesham", widthDp = 412, heightDp = 892)
@Composable
fun ExploreRendleshamPreview() =
    ExplorePreview(PreviewFixtures.fresh(PreviewFixtures.rendlesham), PreviewFixtures.rendlesham)

@Preview(name = "Explore High Plains", widthDp = 412, heightDp = 892)
@Composable
fun ExploreHighPlainsPreview() =
    ExplorePreview(PreviewFixtures.fresh(PreviewFixtures.highPlains), PreviewFixtures.highPlains)

@Preview(name = "Explore Point Pleasant", widthDp = 412, heightDp = 892)
@Composable
fun ExplorePointPleasantPreview() =
    ExplorePreview(PreviewFixtures.fresh(PreviewFixtures.pointPleasant), PreviewFixtures.pointPleasant)

@Preview(name = "Explore Nimitz", widthDp = 412, heightDp = 892)
@Composable
fun ExploreNimitzPreview() = ExplorePreview(PreviewFixtures.fresh(PreviewFixtures.nimitz), PreviewFixtures.nimitz)

@Composable
private fun ExplorePreview(
    state: CaseState,
    scenario: CaseScenario = PreviewFixtures.hangar18,
    selectedHotspotId: String? = null,
) {
    PreviewFrame {
        FreezeFrameExplorerPanel(
            scenario = scenario,
            caseState = state,
            onSelectScene = {},
            onInspectHotspot = {},
            onLaunchLabScan = {},
            onExtractWords = { _, _ -> },
            selectedHotspotId = selectedHotspotId,
            onSelectHotspot = {},
            onJumpToDeduce = {},
        )
    }
}

// ---- DEDUCE: workbench panel ---------------------------------------------------------------

@Preview(name = "Deduce Empty", widthDp = 412, heightDp = 892)
@Composable
fun DeduceEmptyPreview() = DeducePreview(PreviewFixtures.readyToDeduce())

@Preview(name = "Deduce Part filled", widthDp = 412, heightDp = 892)
@Composable
fun DeducePartFilledPreview() = DeducePreview(PreviewFixtures.firstPanelPartFilled())

@Preview(name = "Deduce Close", widthDp = 412, heightDp = 892)
@Composable
fun DeduceClosePreview() = DeducePreview(PreviewFixtures.firstPanelChecked(mistakes = 1))

@Preview(name = "Deduce Partly confirmed", widthDp = 412, heightDp = 892)
@Composable
fun DeducePartlyConfirmedPreview() = PreviewFixtures.hangar18.let { scenario ->
    DeducePreview(
        PreviewFixtures.panelPartlyConfirmed(scenario),
        activePanelId = scenario.panels.first { it.proseLines.size >= 3 }.id,
    )
}

@Preview(name = "Deduce Wrong", widthDp = 412, heightDp = 892)
@Composable
fun DeduceWrongPreview() = DeducePreview(PreviewFixtures.firstPanelChecked(mistakes = 3))

@Preview(name = "Deduce Solved", widthDp = 412, heightDp = 892)
@Composable
fun DeduceSolvedPreview() = DeducePreview(PreviewFixtures.firstPanelChecked(mistakes = 0))

@Preview(name = "Deduce Case closed", widthDp = 412, heightDp = 892)
@Composable
fun DeduceCaseClosedPreview() = DeducePreview(PreviewFixtures.closed(rank = CaseRank.A))

@Composable
private fun DeducePreview(
    state: CaseState,
    scenario: CaseScenario = PreviewFixtures.hangar18,
    activePanelId: String = scenario.panels.first().id,
) {
    PreviewFrame {
        DeductionWorkbenchPanel(
            scenario = scenario,
            caseState = state,
            onAssignWord = { _, _, _ -> },
            onSubmitPanel = {},
            onJumpToExplore = {},
            onOpenNotes = {},
            onResetCase = {},
            onBackToArchive = {},
            activePanelId = activePanelId,
            onSelectPanel = {},
        )
    }
}

// ---- Lab bench: one preview per instrument -------------------------------------------------

@Preview(name = "Lab Oscilloscope", widthDp = 412, heightDp = 892)
@Composable
fun LabOscilloscopePreview() = LabBenchPreview(MiniPuzzleType.OSCILLOSCOPE)

@Preview(name = "Lab UV scanner", widthDp = 412, heightDp = 892)
@Composable
fun LabUvScannerPreview() = LabBenchPreview(MiniPuzzleType.UV_SCANNER)

@Preview(name = "Lab Cipher tumbler", widthDp = 412, heightDp = 892)
@Composable
fun LabCipherTumblerPreview() = LabBenchPreview(MiniPuzzleType.CIPHER_TUMBLER)

@Preview(name = "Lab Frame scrubber", widthDp = 412, heightDp = 892)
@Composable
fun LabFrameScrubberPreview() = LabBenchPreview(MiniPuzzleType.FRAME_SCRUBBER)

@Preview(name = "Lab Spectrometer", widthDp = 412, heightDp = 892)
@Composable
fun LabSpectrometerPreview() = LabBenchPreview(MiniPuzzleType.SPECTROMETER)

@Preview(name = "Lab Radar triangulator", widthDp = 412, heightDp = 892)
@Composable
fun LabRadarTriangulatorPreview() = LabBenchPreview(MiniPuzzleType.RADAR_TRIANGULATOR)

@Preview(name = "Lab Signal patchbay", widthDp = 412, heightDp = 892)
@Composable
fun LabSignalPatchbayPreview() = LabBenchPreview(MiniPuzzleType.SIGNAL_PATCHBAY)

@Composable
private fun LabBenchPreview(type: MiniPuzzleType) {
    PreviewFrame {
        LabBenchPuzzleDialog(
            hotspot = PreviewFixtures.hotspotWithPuzzle(type),
            onComplete = {},
            onDismiss = {},
            onTokenTick = {},
            onDirectiveTap = {},
            onGeigerCue = {},
        )
    }
}

// ---- Notes sheet ---------------------------------------------------------------------------

@Preview(name = "Notes Mid investigation", widthDp = 412, heightDp = 892)
@Composable
fun NotesMidInvestigationPreview() {
    PreviewFrame {
        FieldLogBottomSheet(
            scenario = PreviewFixtures.hangar18,
            caseState = PreviewFixtures.midInvestigation(),
            turnLogs = PreviewFixtures.turnLogs(),
            onDismiss = {},
            onOpenClue = {},
            onResetCase = {},
            onBackToArchive = {},
        )
    }
}

// ---- Intro dialog for the other cases ------------------------------------------------------

@Preview(name = "Intro Rendlesham", widthDp = 412, heightDp = 892)
@Composable
fun IntroRendleshamPreview() = PreviewFrame {
    CaseIntroDialog(scenario = PreviewFixtures.rendlesham, onBegin = {}, skipTyping = true)
}

@Preview(name = "Intro High Plains", widthDp = 412, heightDp = 892)
@Composable
fun IntroHighPlainsPreview() = PreviewFrame {
    CaseIntroDialog(scenario = PreviewFixtures.highPlains, onBegin = {}, skipTyping = true)
}

@Preview(name = "Intro Point Pleasant", widthDp = 412, heightDp = 892)
@Composable
fun IntroPointPleasantPreview() = PreviewFrame {
    CaseIntroDialog(scenario = PreviewFixtures.pointPleasant, onBegin = {}, skipTyping = true)
}

@Preview(name = "Intro Nimitz", widthDp = 412, heightDp = 892)
@Composable
fun IntroNimitzPreview() = PreviewFrame {
    CaseIntroDialog(scenario = PreviewFixtures.nimitz, onBegin = {}, skipTyping = true)
}
