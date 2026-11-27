package com.ufo.dossier.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors

/**
 * Short plain tooltip in the terminal's phosphor style. Shows on mouse hover, keyboard focus and
 * long-press, so it explains cryptic labels and surfaces shortcuts on desktops, Chromebooks and
 * tablets with a keyboard. Never the only place a label lives: the wrapped control keeps its own
 * text and accessibility description.
 *
 * Wraps exactly one control; layout modifiers such as `weight` belong on [modifier].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerminalTooltip(
    text: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(3.dp)
    // TooltipBox does not put its modifier on the node the parent measures, so parent-data
    // modifiers like Row's weight would be lost. This Box is that node, and it passes the
    // weighted width down as a minimum.
    Box(modifier = modifier, propagateMinConstraints = true) {
        TerminalTooltipBox(text = text, shape = shape, content = content)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TerminalTooltipBox(
    text: String,
    shape: RoundedCornerShape,
    content: @Composable () -> Unit,
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = {
            PlainTooltip(
                modifier = Modifier.border(BorderStroke(1.dp, FieldTerminalColors.TerminalBorder), shape),
                shape = shape,
                containerColor = FieldTerminalColors.TerminalPanelRaised,
                contentColor = FieldTerminalColors.AgedManila,
            ) {
                Text(text = text, style = MaterialTheme.typography.labelSmall)
            }
        },
        state = rememberTooltipState(),
        content = content,
    )
}

/** Tooltip for the SFX ON/OFF chip, which names the state rather than the action. */
fun soundTooltip(isSoundMuted: Boolean): String =
    if (isSoundMuted) "Turn sound effects on (Ctrl+M)" else "Mute sound effects (Ctrl+M)"
