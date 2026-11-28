package com.ufo.dossier.feature.terminal.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.rememberPopScale
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.SceneHotspotSpec
import com.ufo.dossier.feature.terminal.components.DeductionWorkbenchPanel
import com.ufo.dossier.feature.terminal.components.FreezeFrameExplorerPanel

@Composable
internal fun ExplorePaneContent(
    scenario: CaseScenario,
    caseState: CaseState,
    scrollToTopEpoch: Int,
    selectedHotspotId: String?,
    onSelectScene: (sceneId: String) -> Unit,
    onSelectHotspot: (hotspotId: String) -> Unit,
    onJumpToDeduce: () -> Unit,
    onInspectHotspot: (hotspotId: String) -> Unit,
    onLaunchLabScan: (SceneHotspotSpec) -> Unit,
    onExtractWords: (hotspotId: String, wordIds: List<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    FreezeFrameExplorerPanel(
        scenario = scenario,
        caseState = caseState,
        onSelectScene = onSelectScene,
        selectedHotspotId = selectedHotspotId,
        onSelectHotspot = onSelectHotspot,
        onJumpToDeduce = onJumpToDeduce,
        onInspectHotspot = onInspectHotspot,
        onLaunchLabScan = onLaunchLabScan,
        onExtractWords = onExtractWords,
        scrollToTopEpoch = scrollToTopEpoch,
        modifier = modifier,
    )
}

@Composable
internal fun DeducePaneContent(
    scenario: CaseScenario,
    caseState: CaseState,
    showVictoryCard: Boolean,
    activePanelId: String,
    onAssignWord: (panelId: String, slotId: String, wordId: String?) -> Unit,
    onSubmitPanel: (panelId: String) -> Unit,
    onJumpToExplore: () -> Unit,
    onOpenNotes: () -> Unit,
    onResetCase: () -> Unit,
    onBackToArchive: () -> Unit,
    onSelectPanel: (panelId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    DeductionWorkbenchPanel(
        scenario = scenario,
        caseState = caseState,
        onAssignWord = onAssignWord,
        onSubmitPanel = onSubmitPanel,
        onJumpToExplore = onJumpToExplore,
        onOpenNotes = onOpenNotes,
        onResetCase = onResetCase,
        onBackToArchive = onBackToArchive,
        activePanelId = activePanelId,
        onSelectPanel = onSelectPanel,
        modifier = modifier,
        showVictoryCard = showVictoryCard,
    )
}

@Composable
internal fun ExpandedPaneHeaderBar(scenario: CaseScenario, caseState: CaseState) {
    val completeClues = scenario.allHotspots.count { scenario.isHotspotComplete(it, caseState) }
    val totalClues = scenario.allHotspots.size
    val words = caseState.collectedWordIds.size
    val totalWords = scenario.totalExtractableWords
    val solvedPanels = caseState.solvedPanelIds.size
    val totalPanels = scenario.panels.size

    val exploreComplete = completeClues == totalClues && totalClues > 0
    val deduceComplete = solvedPanels == totalPanels && totalPanels > 0

    val lastWordCount = remember(scenario.id) { IntArray(1) { words } }
    var wordPopEpoch by remember(scenario.id) { mutableIntStateOf(0) }
    SideEffect {
        if (words > lastWordCount[0]) {
            wordPopEpoch++
        }
        lastWordCount[0] = words
    }
    val wordPopScaleState = rememberPopScale(triggerKey = wordPopEpoch, peakScale = 1.12f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FieldTerminalColors.TerminalPanel),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(0.52f)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (exploreComplete) "1 · EXPLORE ✓" else "1 · EXPLORE",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (exploreComplete) {
                        FieldTerminalColors.NominalPhosphor
                    } else {
                        FieldTerminalColors.AmberPhosphor
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "CLUES $completeClues/$totalClues",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (exploreComplete) {
                        FieldTerminalColors.NominalPhosphor
                    } else {
                        FieldTerminalColors.TerminalTextMuted
                    },
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            VerticalDivider(
                modifier = Modifier.height(18.dp),
                thickness = 1.dp,
                color = FieldTerminalColors.TerminalBorder,
            )
            Row(
                modifier = Modifier
                    .weight(0.48f)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (deduceComplete) "2 · DEDUCE ✓" else "2 · DEDUCE",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (deduceComplete) {
                        FieldTerminalColors.NominalPhosphor
                    } else {
                        FieldTerminalColors.AmberPhosphor
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "WORDS $words/$totalWords",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (words > 0) FieldTerminalColors.AmberPhosphor else FieldTerminalColors.TerminalTextMuted,
                    maxLines = 1,
                    modifier = Modifier
                        .graphicsLayer {
                            val s = wordPopScaleState.value
                            scaleX = s
                            scaleY = s
                        }
                        .border(
                            width = 1.dp,
                            color = if (words > 0) {
                                FieldTerminalColors.AmberPhosphor.copy(alpha = 0.55f)
                            } else {
                                FieldTerminalColors.TerminalBorder
                            },
                            shape = RoundedCornerShape(2.dp),
                        )
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                )
                Text(
                    text = "PANELS $solvedPanels/$totalPanels",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (deduceComplete) {
                        FieldTerminalColors.NominalPhosphor
                    } else {
                        FieldTerminalColors.TerminalTextMuted
                    },
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)
    }
}
