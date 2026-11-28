package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.rememberBreathingPhase
import com.ufo.dossier.core.designsystem.components.rememberPopScale
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.DeductionPanelSpec
import com.ufo.dossier.domain.model.PanelSegment

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SegmentFlowLine(
    segments: List<PanelSegment>,
    scenario: CaseScenario,
    caseState: CaseState,
    panel: DeductionPanelSpec,
    isPanelSolved: Boolean,
    selectedSlotId: String?,
    hoveredSlotId: String?,
    onRegisterSlotBounds: (slotId: String, rect: Rect) -> Unit,
    onClickSlot: (slotId: String) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        segments.forEach { seg ->
            when (seg) {
                is PanelSegment.Text -> {
                    seg.value.trim().split(" ").filter { it.isNotBlank() }.forEach { word ->
                        Text(
                            text = word,
                            style = MaterialTheme.typography.bodyMedium,
                            color = FieldTerminalColors.DossierInk,
                            modifier = Modifier.align(Alignment.CenterVertically),
                        )
                    }
                }

                is PanelSegment.Blank -> {
                    val slotSpec = panel.blanks.firstOrNull { it.id == seg.slotId }
                    val placedWordId = caseState.placedWords[seg.slotId]
                    val placedToken = placedWordId?.let { scenario.wordById(it) }
                    // A partial lock confirms single blanks before the whole panel is solved.
                    val isConfirmed = !isPanelSolved && caseState.isSlotLocked(seg.slotId)
                    val isFixed = isPanelSolved || isConfirmed
                    val isSelected = selectedSlotId == seg.slotId && !isFixed
                    val isHovered = hoveredSlotId == seg.slotId && !isFixed

                    // Four clearly different states: empty (light, recessed), filled (solid ink),
                    // cursor (amber), drag-hover (teal). Solved panels and confirmed blanks lock to green.
                    val targetBg = when {
                        isFixed -> FieldTerminalColors.SolvedInk
                        isHovered -> FieldTerminalColors.SkepticalTeal
                        isSelected -> FieldTerminalColors.AmberPhosphor
                        placedToken != null -> FieldTerminalColors.DossierInk
                        else -> FieldTerminalColors.BlankPaper
                    }
                    val bg by animateColorAsState(
                        targetValue = targetBg,
                        animationSpec = tween(150),
                        label = "blankBg",
                    )
                    val fg = when {
                        isFixed -> Color.White
                        isHovered || isSelected -> FieldTerminalColors.DossierInk
                        placedToken != null -> FieldTerminalColors.AgedManila
                        else -> FieldTerminalColors.DossierInkMuted
                    }
                    val borderTint = when {
                        isFixed -> FieldTerminalColors.SolvedInk
                        isHovered -> FieldTerminalColors.SkepticalTeal
                        isSelected -> FieldTerminalColors.DossierInk
                        placedToken != null -> FieldTerminalColors.DossierInk
                        else -> FieldTerminalColors.AgedManilaBorder
                    }

                    // Brief 1.08f -> 1.0f ink-settle spring pop whenever a word lands in this blank + lift on drag-hover.
                    val lastPlacedId = remember(seg.slotId) { arrayOf(placedWordId) }
                    var snapPopEpoch by remember(seg.slotId) { mutableIntStateOf(0) }
                    SideEffect {
                        if (placedWordId != null && placedWordId != lastPlacedId[0]) {
                            snapPopEpoch++
                        }
                        lastPlacedId[0] = placedWordId
                    }
                    val snapPopScaleState = rememberPopScale(triggerKey = snapPopEpoch, peakScale = 1.08f)
                    val hoverScaleState = animateFloatAsState(
                        targetValue = if (isHovered) 1.07f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        label = "blankHoverScale",
                    )

                    val selectedPulseState = if (isSelected) {
                        rememberBreathingPhase(durationMillis = 900, minValue = 0.25f, maxValue = 1f)
                    } else {
                        null
                    }

                    val hintTag = slotSpec?.hintCategory?.shortTag ?: "?"
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .testTag(TerminalTestTags.slot(seg.slotId))
                            .graphicsLayer {
                                val combined = snapPopScaleState.value * hoverScaleState.value
                                scaleX = combined
                                scaleY = combined
                            }
                            .onGloballyPositioned { coords ->
                                onRegisterSlotBounds(seg.slotId, coords.boundsInRoot())
                            }
                            .heightIn(min = 34.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(bg)
                            .border(if (isSelected || isHovered) 2.dp else 1.dp, borderTint, RoundedCornerShape(3.dp))
                            .then(
                                if (selectedPulseState != null) {
                                    Modifier.drawWithContent {
                                        drawContent()
                                        val underlineHeight = 2.dp.toPx()
                                        val insetX = 5.dp.toPx()
                                        val lineWidth = (size.width - insetX * 2f).coerceAtLeast(0f)
                                        drawRect(
                                            color = FieldTerminalColors.DossierInk.copy(
                                                alpha = selectedPulseState.value,
                                            ),
                                            topLeft = Offset(insetX, size.height - underlineHeight - 2.dp.toPx()),
                                            size = Size(lineWidth, underlineHeight),
                                        )
                                    }
                                } else {
                                    Modifier
                                },
                            )
                            .clickable(enabled = !isFixed, role = Role.Button) {
                                onClickSlot(seg.slotId)
                            }
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                    ) {
                        if (placedToken == null && isSelected) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = "▸ $hintTag",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = fg,
                                )
                                Box(
                                    modifier = Modifier
                                        .size(width = 2.dp, height = 12.dp)
                                        .graphicsLayer { alpha = selectedPulseState?.value ?: 1f }
                                        .background(fg, RoundedCornerShape(1.dp)),
                                )
                                Text(
                                    text = "◂",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = fg,
                                )
                            }
                        } else {
                            Text(
                                text = when {
                                    // The cursor on a filled blank shows the tap-again-to-clear control.
                                    placedToken != null && isSelected -> "${placedToken.text}  ✕"

                                    placedToken != null && isConfirmed -> "${placedToken.text} ✓"

                                    placedToken != null -> placedToken.text

                                    else -> "_ $hintTag _"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = fg,
                            )
                        }
                    }
                }
            }
        }
    }
}
