package com.ufo.dossier.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Shared compact terminal control: a bordered label with a guaranteed minimum touch height,
 * tactile press-down spring feedback, and vertically centred text. Used for top-bar buttons,
 * filter pills and hotspot chips so every tappable label in the game shares one shape, size
 * and state language.
 */
@Composable
fun TerminalChip(
    text: String,
    contentColor: Color,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    role: Role = Role.Button,
    minHeight: Dp = 36.dp,
    horizontalPadding: Dp = 10.dp,
    borderWidth: Dp = 1.dp,
    style: TextStyle = MaterialTheme.typography.labelMedium,
    /** Hover/focus/long-press hint for labels that are terse or hide a keyboard shortcut. */
    tooltip: String? = null,
    /** Spoken label when the visible text alone is not descriptive (e.g. "?"). */
    contentDescription: String? = null,
) {
    if (tooltip != null) {
        // Layout modifiers (weight, widthIn) go on the tooltip wrapper so the parent still sees them.
        TerminalTooltip(text = tooltip, modifier = modifier) {
            TerminalChipContent(
                text, contentColor, containerColor, borderColor, onClick, role,
                minHeight, horizontalPadding, borderWidth, style, contentDescription,
            )
        }
    } else {
        TerminalChipContent(
            text, contentColor, containerColor, borderColor, onClick, role,
            minHeight, horizontalPadding, borderWidth, style, contentDescription,
            modifier = modifier,
        )
    }
}

@Composable
private fun TerminalChipContent(
    text: String,
    contentColor: Color,
    containerColor: Color,
    borderColor: Color,
    onClick: (() -> Unit)?,
    role: Role,
    minHeight: Dp,
    horizontalPadding: Dp,
    borderWidth: Dp,
    style: TextStyle,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(3.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val animatedContainer by animateColorAsState(
        targetValue = containerColor,
        animationSpec = tween(durationMillis = 160),
        label = "chipContainer",
    )
    val animatedBorder by animateColorAsState(
        targetValue = borderColor,
        animationSpec = tween(durationMillis = 160),
        label = "chipBorder",
    )
    val animatedContent by animateColorAsState(
        targetValue = contentColor,
        animationSpec = tween(durationMillis = 160),
        label = "chipContent",
    )
    Box(
        modifier = modifier
            .then(
                if (onClick != null) Modifier.tactilePressScale(interactionSource, pressedScale = 0.94f) else Modifier,
            )
            .heightIn(min = minHeight)
            .clip(shape)
            .background(animatedContainer)
            .border(borderWidth, animatedBorder, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = role,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            )
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            )
            .padding(horizontal = horizontalPadding, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = style,
            color = animatedContent,
        )
    }
}
