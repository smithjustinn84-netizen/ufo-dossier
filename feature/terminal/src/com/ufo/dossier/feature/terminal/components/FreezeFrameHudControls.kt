package com.ufo.dossier.feature.terminal.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.TerminalIconButton
import com.ufo.dossier.core.designsystem.components.TerminalOutlinesIcon
import com.ufo.dossier.core.designsystem.components.TerminalZoomIcon
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors

/** Floating top-right controls over the freeze-frame: reset manual zoom, clue outlines, loupe. */
@Composable
internal fun FreezeFrameHudControls(
    isManualZoomActive: Boolean,
    showHints: Boolean,
    isLoupeZoomed: Boolean,
    showLoupeToggle: Boolean,
    onResetZoom: () -> Unit,
    onToggleHints: () -> Unit,
    onToggleLoupe: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val hudScrim = FieldTerminalColors.MatteCharcoal.copy(alpha = 0.78f)
    val hudBorder = FieldTerminalColors.TerminalBorder.copy(alpha = 0.85f)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isManualZoomActive) {
            Box(
                modifier = Modifier
                    .heightIn(min = 32.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(FieldTerminalColors.AmberPhosphor)
                    .clickable(role = Role.Button) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onResetZoom()
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "1×",
                    style = MaterialTheme.typography.labelSmall,
                    color = FieldTerminalColors.MatteCharcoal,
                )
            }
        }

        TerminalIconButton(
            contentDescription = if (showHints) "Hide clue outlines" else "Show clue outlines",
            tooltip = if (showHints) "Hide clue outlines" else "Show clue outlines",
            minSize = 32.dp,
            containerColor = hudScrim,
            borderColor = if (showHints) {
                FieldTerminalColors.AmberPhosphor.copy(alpha = 0.72f)
            } else {
                hudBorder
            },
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggleHints()
            },
        ) {
            TerminalOutlinesIcon(
                enabled = showHints,
                tint = if (showHints) {
                    FieldTerminalColors.AmberPhosphor
                } else {
                    FieldTerminalColors.TerminalTextMuted
                },
                size = 16.dp,
            )
        }

        if (showLoupeToggle) {
            TerminalIconButton(
                contentDescription = if (isLoupeZoomed) "Exit loupe zoom" else "Zoom in on clue",
                tooltip = if (isLoupeZoomed) "Return to full scene" else "Zoom in on clue",
                minSize = 32.dp,
                containerColor = if (isLoupeZoomed) {
                    FieldTerminalColors.AmberPhosphor
                } else {
                    hudScrim
                },
                borderColor = if (isLoupeZoomed) {
                    FieldTerminalColors.AmberPhosphor
                } else {
                    FieldTerminalColors.AgedManila.copy(alpha = 0.45f)
                },
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleLoupe()
                },
            ) {
                TerminalZoomIcon(
                    isZoomed = isLoupeZoomed,
                    tint = if (isLoupeZoomed) {
                        FieldTerminalColors.MatteCharcoal
                    } else {
                        FieldTerminalColors.AgedManila
                    },
                    size = 16.dp,
                )
            }
        }
    }
}
