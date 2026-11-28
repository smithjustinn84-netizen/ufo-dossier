package com.ufo.dossier.feature.terminal.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.TerminalChip
import com.ufo.dossier.core.designsystem.components.TerminalTooltip
import com.ufo.dossier.core.designsystem.components.rememberBreathingPhase
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.DeductionPanelSpec
import com.ufo.dossier.domain.model.PanelFeedbackStatus

/**
 * The verdict under a checked panel: declassified (with a hop to the next open panel), close, or
 * wrong (both pointing at the case notes). Nothing while the panel is unchecked.
 */
@Composable
internal fun ColumnScope.PanelFeedbackCallout(
    feedback: PanelFeedbackStatus,
    activePanel: DeductionPanelSpec,
    nextUnsolvedPanel: DeductionPanelSpec?,
    onSelectPanel: (panelId: String) -> Unit,
    onOpenNotes: () -> Unit,
    hasConfirmedBlanks: Boolean = false,
) {
    val haptic = LocalHapticFeedback.current
    // Partial locks change what "wrong" can mean: only the blanks still open can hold the mistakes.
    val confirmedSuffix = if (hasConfirmedBlanks) " Green ✓ blanks are confirmed; the mistakes are elsewhere." else ""
    when (feedback) {
        PanelFeedbackStatus.SOLVED -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = FieldTerminalColors.SolvedPaper,
                shape = RoundedCornerShape(3.dp),
                border = BorderStroke(1.2.dp, FieldTerminalColors.SolvedInk),
            ) {
                Text(
                    text = "DECLASSIFIED ✓ — ${activePanel.solvedSummary}",
                    style = MaterialTheme.typography.bodySmall,
                    color = FieldTerminalColors.SolvedInk,
                    modifier = Modifier.padding(9.dp),
                )
            }
            // A solved panel has no word bank, so say where to go next.
            nextUnsolvedPanel?.let { next ->
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectPanel(next.id)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FieldTerminalColors.DossierInk,
                        contentColor = FieldTerminalColors.AmberPhosphor,
                    ),
                ) {
                    Text(
                        text = "NEXT PANEL: ${next.kind.tabLabel} ›",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }

        PanelFeedbackStatus.CLOSE_TWO_OR_FEWER -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = FieldTerminalColors.CautionPaper,
                shape = RoundedCornerShape(3.dp),
                border = BorderStroke(1.2.dp, FieldTerminalColors.CautionInk),
            ) {
                Column(
                    modifier = Modifier.padding(9.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Text(
                        text =
                            "SO CLOSE — only 1 or 2 blanks are wrong. Re-read your clues, swap a " +
                                "word and verify again." + confirmedSuffix,
                        style = MaterialTheme.typography.bodySmall,
                        color = FieldTerminalColors.CautionInk,
                    )
                    TerminalChip(
                        text = "OPEN CASE NOTES ›",
                        contentColor = FieldTerminalColors.CautionInk,
                        containerColor = FieldTerminalColors.AgedManilaElevated,
                        borderColor = FieldTerminalColors.CautionInk,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onOpenNotes()
                        },
                        minHeight = 32.dp,
                    )
                }
            }
        }

        PanelFeedbackStatus.WRONG_THREE_PLUS -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = FieldTerminalColors.RejectedPaper,
                shape = RoundedCornerShape(3.dp),
                border = BorderStroke(1.2.dp, FieldTerminalColors.ClassifiedStamp),
            ) {
                Column(
                    modifier = Modifier.padding(9.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Text(
                        text =
                            "NOT YET — 3 or more blanks are wrong. Check witness quotes and lab " +
                                "readouts in your notes." + confirmedSuffix,
                        style = MaterialTheme.typography.bodySmall,
                        color = FieldTerminalColors.ClassifiedStamp,
                    )
                    TerminalChip(
                        text = "OPEN CASE NOTES ›",
                        contentColor = FieldTerminalColors.ClassifiedStamp,
                        containerColor = FieldTerminalColors.AgedManilaElevated,
                        borderColor = FieldTerminalColors.ClassifiedStamp,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onOpenNotes()
                        },
                        minHeight = 32.dp,
                    )
                }
            }
        }

        PanelFeedbackStatus.UNCHECKED -> Unit
    }
}

/**
 * VERIFY (pulsing once every blank is filled) plus CLEAR, or UNDO right after a clear.
 * [clearedSnapshot] is the panel's placements from just before the last CLEAR.
 */
@Composable
internal fun PanelActionRow(
    scenario: CaseScenario,
    panel: DeductionPanelSpec,
    caseState: CaseState,
    clearedSnapshot: Map<String, String>?,
    onVerify: () -> Unit,
    onClear: (filledSlots: Map<String, String>) -> Unit,
    onUndo: (snapshot: Map<String, String>) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val isFilled = scenario.isPanelFilled(panel, caseState)
    // Confirmed blanks are not CLEAR's to empty.
    val filledSlotsInPanel = DeductionSlotCursor.filledSlots(panel, caseState.placedWords, caseState.lockedSlotIds)
    val verifyPulseState = if (isFilled) {
        rememberBreathingPhase(durationMillis = 1200, minValue = 0.55f, maxValue = 1f)
    } else {
        null
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TerminalTooltip(
            text = "Verify panel (Ctrl+Enter)",
            modifier = Modifier.weight(1f),
        ) {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    onVerify()
                },
                enabled = isFilled,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .then(
                        if (verifyPulseState != null) {
                            Modifier.drawWithContent {
                                drawContent()
                                val strokeWidth = 1.8.dp.toPx()
                                val halfStroke = strokeWidth / 2f
                                val cornerRadius = 3.dp.toPx()
                                drawRoundRect(
                                    color = FieldTerminalColors.AmberPhosphor.copy(
                                        alpha = verifyPulseState.value,
                                    ),
                                    topLeft = Offset(halfStroke, halfStroke),
                                    size = Size(
                                        size.width - strokeWidth,
                                        size.height - strokeWidth,
                                    ),
                                    cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                                    style = Stroke(width = strokeWidth),
                                )
                            }
                        } else {
                            Modifier
                        },
                    ),
                shape = RoundedCornerShape(3.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FieldTerminalColors.DossierInk,
                    contentColor = FieldTerminalColors.AmberPhosphor,
                    disabledContainerColor = Color(0xFFC8BCA0),
                    disabledContentColor = FieldTerminalColors.DossierInkMuted,
                ),
            ) {
                val remaining = panel.blanks.count {
                    caseState.placedWords[it.id] == null
                }
                Text(
                    text = if (isFilled) {
                        "VERIFY PANEL ›"
                    } else {
                        "$remaining BLANK${if (remaining == 1) "" else "S"} LEFT TO FILL"
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        if (filledSlotsInPanel.isNotEmpty()) {
            TerminalChip(
                text = "CLEAR",
                contentColor = FieldTerminalColors.ClassifiedStamp,
                containerColor = FieldTerminalColors.AgedManilaElevated,
                borderColor = FieldTerminalColors.ClassifiedStamp.copy(alpha = 0.7f),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClear(filledSlotsInPanel)
                },
                minHeight = 48.dp,
                horizontalPadding = 12.dp,
                style = MaterialTheme.typography.labelMedium,
            )
        } else if (clearedSnapshot != null) {
            TerminalChip(
                text = "UNDO",
                contentColor = FieldTerminalColors.DossierInk,
                containerColor = FieldTerminalColors.AmberPhosphor,
                borderColor = FieldTerminalColors.DossierInk,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                    onUndo(clearedSnapshot)
                },
                minHeight = 48.dp,
                horizontalPadding = 12.dp,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}
