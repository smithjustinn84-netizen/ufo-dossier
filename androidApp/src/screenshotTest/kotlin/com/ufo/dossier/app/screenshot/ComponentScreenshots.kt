package com.ufo.dossier.app.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.ufo.dossier.core.designsystem.DesignSystemChipsPreview
import com.ufo.dossier.core.designsystem.DesignSystemColorsPreview
import com.ufo.dossier.core.designsystem.DesignSystemIconsPreview
import com.ufo.dossier.core.designsystem.DesignSystemStampsPreview
import com.ufo.dossier.core.designsystem.DesignSystemTypographyPreview
import com.ufo.dossier.feature.archive.CaseArchiveMixedProgressPreview
import com.ufo.dossier.feature.archive.components.CaseArchiveCardDeclassifiedPreview
import com.ufo.dossier.feature.archive.components.CaseArchiveCardInProgressPreview
import com.ufo.dossier.feature.archive.components.CaseArchiveCardNewPreview
import com.ufo.dossier.feature.terminal.TerminalCaseClosedPreview
import com.ufo.dossier.feature.terminal.TerminalDeduceClosePreview
import com.ufo.dossier.feature.terminal.TerminalHighPlainsPreview
import com.ufo.dossier.feature.terminal.TerminalMidInvestigationPreview
import com.ufo.dossier.feature.terminal.TerminalMidInvestigationTabletPreview
import com.ufo.dossier.feature.terminal.TerminalNimitzPreview
import com.ufo.dossier.feature.terminal.TerminalPointPleasantPreview
import com.ufo.dossier.feature.terminal.TerminalReadyToDeducePreview
import com.ufo.dossier.feature.terminal.TerminalRendleshamPreview
import com.ufo.dossier.feature.terminal.components.BarsDeduceOneSolvedPreview
import com.ufo.dossier.feature.terminal.components.BarsExploreMidPreview
import com.ufo.dossier.feature.terminal.components.BarsReadyToDeducePreview
import com.ufo.dossier.feature.terminal.components.DeduceCaseClosedPreview
import com.ufo.dossier.feature.terminal.components.DeduceClosePreview
import com.ufo.dossier.feature.terminal.components.DeduceEmptyPreview
import com.ufo.dossier.feature.terminal.components.DeducePartFilledPreview
import com.ufo.dossier.feature.terminal.components.DeduceSolvedPreview
import com.ufo.dossier.feature.terminal.components.DeduceWrongPreview
import com.ufo.dossier.feature.terminal.components.ExploreFreshPreview
import com.ufo.dossier.feature.terminal.components.ExploreHighPlainsPreview
import com.ufo.dossier.feature.terminal.components.ExploreMidPreview
import com.ufo.dossier.feature.terminal.components.ExploreNimitzPreview
import com.ufo.dossier.feature.terminal.components.ExplorePointPleasantPreview
import com.ufo.dossier.feature.terminal.components.ExploreRendleshamPreview
import com.ufo.dossier.feature.terminal.components.IntroHighPlainsPreview
import com.ufo.dossier.feature.terminal.components.IntroNimitzPreview
import com.ufo.dossier.feature.terminal.components.IntroPointPleasantPreview
import com.ufo.dossier.feature.terminal.components.IntroRendleshamPreview
import com.ufo.dossier.feature.terminal.components.LabCipherTumblerPreview
import com.ufo.dossier.feature.terminal.components.LabFrameScrubberPreview
import com.ufo.dossier.feature.terminal.components.LabOscilloscopePreview
import com.ufo.dossier.feature.terminal.components.LabRadarTriangulatorPreview
import com.ufo.dossier.feature.terminal.components.LabSignalPatchbayPreview
import com.ufo.dossier.feature.terminal.components.LabSpectrometerPreview
import com.ufo.dossier.feature.terminal.components.LabUvScannerPreview
import com.ufo.dossier.feature.terminal.components.NotesMidInvestigationPreview

// Component- and state-level screenshot tests. Each wraps one :composeApp preview (see
// docs/previews.md) at the size that preview declares, once; screen-level form-factor and
// font-scale coverage stays in ScreenScreenshots.kt. Names carry no dots (see docs/testing.md).

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 560)
@Composable
fun DesignSystemColorsScreenshot() = DesignSystemColorsPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 560)
@Composable
fun DesignSystemTypographyScreenshot() = DesignSystemTypographyPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 260)
@Composable
fun DesignSystemChipsScreenshot() = DesignSystemChipsPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 260)
@Composable
fun DesignSystemIconsScreenshot() = DesignSystemIconsPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 200)
@Composable
fun DesignSystemStampsScreenshot() = DesignSystemStampsPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 320)
@Composable
fun CaseArchiveCardNewScreenshot() = CaseArchiveCardNewPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 360)
@Composable
fun CaseArchiveCardInProgressScreenshot() = CaseArchiveCardInProgressPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 360)
@Composable
fun CaseArchiveCardDeclassifiedScreenshot() = CaseArchiveCardDeclassifiedPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun CaseArchiveMixedProgressScreenshot() = CaseArchiveMixedProgressPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 260)
@Composable
fun BarsExploreMidScreenshot() = BarsExploreMidPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 260)
@Composable
fun BarsReadyToDeduceScreenshot() = BarsReadyToDeducePreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 260)
@Composable
fun BarsDeduceOneSolvedScreenshot() = BarsDeduceOneSolvedPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun ExploreFreshScreenshot() = ExploreFreshPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun ExploreMidScreenshot() = ExploreMidPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun ExploreRendleshamScreenshot() = ExploreRendleshamPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun ExploreHighPlainsScreenshot() = ExploreHighPlainsPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun ExplorePointPleasantScreenshot() = ExplorePointPleasantPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun ExploreNimitzScreenshot() = ExploreNimitzPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun DeduceEmptyScreenshot() = DeduceEmptyPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun DeducePartFilledScreenshot() = DeducePartFilledPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun DeduceCloseScreenshot() = DeduceClosePreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun DeduceWrongScreenshot() = DeduceWrongPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun DeduceSolvedScreenshot() = DeduceSolvedPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun DeduceCaseClosedScreenshot() = DeduceCaseClosedPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun LabOscilloscopeScreenshot() = LabOscilloscopePreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun LabUvScannerScreenshot() = LabUvScannerPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun LabCipherTumblerScreenshot() = LabCipherTumblerPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun LabFrameScrubberScreenshot() = LabFrameScrubberPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun LabSpectrometerScreenshot() = LabSpectrometerPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun LabRadarTriangulatorScreenshot() = LabRadarTriangulatorPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun LabSignalPatchbayScreenshot() = LabSignalPatchbayPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun NotesMidInvestigationScreenshot() = NotesMidInvestigationPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun IntroRendleshamScreenshot() = IntroRendleshamPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun IntroHighPlainsScreenshot() = IntroHighPlainsPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun IntroPointPleasantScreenshot() = IntroPointPleasantPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun IntroNimitzScreenshot() = IntroNimitzPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun TerminalMidInvestigationScreenshot() = TerminalMidInvestigationPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun TerminalReadyToDeduceScreenshot() = TerminalReadyToDeducePreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun TerminalDeduceCloseScreenshot() = TerminalDeduceClosePreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun TerminalCaseClosedScreenshot() = TerminalCaseClosedPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
fun TerminalMidInvestigationTabletScreenshot() = TerminalMidInvestigationTabletPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun TerminalRendleshamScreenshot() = TerminalRendleshamPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun TerminalHighPlainsScreenshot() = TerminalHighPlainsPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun TerminalPointPleasantScreenshot() = TerminalPointPleasantPreview()

@PreviewTest
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun TerminalNimitzScreenshot() = TerminalNimitzPreview()
