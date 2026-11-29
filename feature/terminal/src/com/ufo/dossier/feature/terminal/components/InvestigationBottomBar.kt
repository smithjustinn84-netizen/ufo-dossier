package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.components.TerminalDeduceIcon
import com.ufo.dossier.core.designsystem.components.TerminalExploreIcon
import com.ufo.dossier.core.designsystem.components.TerminalNotesIcon
import com.ufo.dossier.core.designsystem.components.TerminalTooltip
import com.ufo.dossier.core.designsystem.components.rememberBreathingPhase
import com.ufo.dossier.core.designsystem.components.rememberPopScale
import com.ufo.dossier.core.designsystem.components.tactilePressScale
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.feature.terminal.components.InvestigationBottomBar

/**
 * Tier-2 thumb-zone primary navigation dock for compact and medium screens.
 * Separates Level-1 mode switching (`EXPLORE`, `DEDUCE`, `NOTES`) cleanly from Level-2
 * scene/panel sub-tabs at the top, using a sleek top phosphor indicator bar instead of
 * competing solid-fill amber blocks.
 */
@Composable
internal fun InvestigationBottomBar(
    isExploreActive: Boolean,
    scenario: CaseScenario,
    caseState: CaseState,
    onSelectExplore: () -> Unit,
    onSelectDeduce: () -> Unit,
    onOpenNotes: () -> Unit,
) {
    val completeClues = scenario.allHotspots.count { scenario.isHotspotComplete(it, caseState) }
    val totalClues = scenario.allHotspots.size
    val words = caseState.collectedWordIds.size
    val totalWords = scenario.totalExtractableWords
    val solvedPanels = caseState.solvedPanelIds.size
    val totalPanels = scenario.panels.size
    val notesCount = caseState.inspectedHotspotIds.size

    val exploreComplete = completeClues == totalClues && totalClues > 0
    val deduceComplete = solvedPanels == totalPanels && totalPanels > 0
    val readyToDeduce = exploreComplete && !caseState.caseClosed && isExploreActive

    val lastWordCount = remember(scenario.id) { IntArray(1) { words } }
    var wordPopEpoch by remember(scenario.id) { mutableIntStateOf(0) }
    SideEffect {
        if (words > lastWordCount[0]) {
            wordPopEpoch++
        }
        lastWordCount[0] = words
    }
    val wordPopScaleState = rememberPopScale(triggerKey = wordPopEpoch, peakScale = 1.16f)
    val readyPulseState = if (readyToDeduce) {
        rememberBreathingPhase(durationMillis = 1200, minValue = 0.35f, maxValue = 1f)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(FieldTerminalColors.TerminalPanel),
    ) {
        CrtScanlineOverlay(
            modifier = Modifier.matchParentSize(),
            lineAlpha = 0.045f,
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TerminalTooltip(
                    text = "Examine scenes for clues (Ctrl+1)",
                    modifier = Modifier.weight(1f),
                ) {
                    BottomDockTab(
                        label = "EXPLORE",
                        detail = if (exploreComplete) "$completeClues/$totalClues ✓" else "$completeClues/$totalClues",
                        isSelected = isExploreActive,
                        isComplete = exploreComplete,
                        onClick = onSelectExplore,
                        icon = { tint -> TerminalExploreIcon(tint = tint, size = 18.dp) },
                    )
                }

                TerminalTooltip(
                    text = "Fill the redacted dossier (Ctrl+2)",
                    modifier = Modifier.weight(1.15f),
                ) {
                    BottomDockTab(
                        label = "DEDUCE",
                        detail = if (deduceComplete) "$solvedPanels/$totalPanels ✓" else "$solvedPanels/$totalPanels",
                        isSelected = !isExploreActive,
                        isComplete = deduceComplete,
                        isPulsing = readyPulseState != null,
                        pulseAlphaProvider = { readyPulseState?.value ?: 1f },
                        badgeText = "W $words/$totalWords",
                        badgeScaleProvider = { wordPopScaleState.value },
                        onClick = onSelectDeduce,
                        icon = { tint -> TerminalDeduceIcon(tint = tint, size = 18.dp) },
                    )
                }

                TerminalTooltip(
                    text = "Case notes: examined clues and timeline",
                    modifier = Modifier.weight(0.95f),
                ) {
                    BottomDockTab(
                        label = "NOTES",
                        detail = "$notesCount READ",
                        isSelected = false,
                        isComplete = false,
                        role = Role.Button,
                        onClick = onOpenNotes,
                        icon = { tint -> TerminalNotesIcon(tint = tint, size = 18.dp) },
                    )
                }
            }
        }
    }
}

@Composable
internal fun BottomDockTab(
    label: String,
    detail: String,
    isSelected: Boolean,
    isComplete: Boolean,
    onClick: () -> Unit,
    icon: @Composable (tint: Color) -> Unit,
    role: Role = Role.Tab,
    isPulsing: Boolean = false,
    pulseAlphaProvider: () -> Float = { 1f },
    badgeText: String? = null,
    badgeScaleProvider: () -> Float = { 1f },
) {
    val interactionSource = remember { MutableInteractionSource() }
    val activeAccent = if (isComplete) FieldTerminalColors.NominalPhosphor else FieldTerminalColors.AmberPhosphor
    val contentTint by animateColorAsState(
        targetValue = when {
            isSelected -> activeAccent
            isPulsing -> FieldTerminalColors.AmberPhosphor
            isComplete -> FieldTerminalColors.NominalPhosphor.copy(alpha = 0.85f)
            else -> FieldTerminalColors.TerminalTextMuted
        },
        animationSpec = tween(160),
        label = "dockTabTint",
    )
    val bgWash by animateColorAsState(
        targetValue = if (isSelected) activeAccent.copy(alpha = 0.09f) else Color.Transparent,
        animationSpec = tween(160),
        label = "dockTabBg",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .tactilePressScale(interactionSource, pressedScale = 0.96f)
            .background(bgWash)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = role,
                onClick = onClick,
            )
            .semantics {
                if (role == Role.Tab) selected = isSelected
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top phosphor indicator bar. The breathing pulse alpha is read in the draw phase so the
        // infinite animation never recomposes the dock.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .then(
                    when {
                        isSelected -> Modifier.background(activeAccent)

                        isPulsing -> Modifier.drawBehind {
                            drawRect(FieldTerminalColors.AmberPhosphor.copy(alpha = pulseAlphaProvider()))
                        }

                        else -> Modifier
                    },
                ),
        )

        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                icon(contentTint)
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) contentTint else FieldTerminalColors.AgedManila,
                    maxLines = 1,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        isSelected -> contentTint.copy(alpha = 0.9f)
                        isComplete -> FieldTerminalColors.NominalPhosphor
                        isPulsing -> FieldTerminalColors.AmberPhosphor
                        else -> FieldTerminalColors.TerminalTextMuted
                    },
                    maxLines = 1,
                )
                if (badgeText != null) {
                    val badgeAccent = if (isComplete) {
                        FieldTerminalColors.NominalPhosphor
                    } else {
                        FieldTerminalColors.AmberPhosphor
                    }
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeAccent,
                        maxLines = 1,
                        modifier = Modifier
                            .graphicsLayer {
                                val badgeScale = badgeScaleProvider()
                                scaleX = badgeScale
                                scaleY = badgeScale
                            }
                            .background(badgeAccent.copy(alpha = 0.14f), RoundedCornerShape(2.dp))
                            .border(0.8.dp, badgeAccent.copy(alpha = 0.55f), RoundedCornerShape(2.dp))
                            .padding(horizontal = 4.dp, vertical = 0.5.dp),
                    )
                }
            }
        }
    }
}
