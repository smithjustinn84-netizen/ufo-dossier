package com.ufo.dossier.feature.terminal.components.lab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import kotlin.math.roundToInt

@Composable
internal fun rememberShaderTimeState(key: Any, enabled: Boolean): FloatState {
    val timeSec = remember(key) { mutableFloatStateOf(0f) }
    LaunchedEffect(key, enabled) {
        if (!enabled) return@LaunchedEffect
        var startNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (startNanos == 0L) startNanos = frameNanos
                timeSec.floatValue = (frameNanos - startNanos) / 1_000_000_000f
            }
        }
    }
    return timeSec
}

@Composable
internal fun DifficultyTierBadge(difficulty: Int) {
    val isHard = difficulty >= 2
    val tint = if (isHard) FieldTerminalColors.RedactedCrimson else FieldTerminalColors.AmberPhosphor
    val label = if (isHard) "TIER II · CLASSIFIED" else "TIER I · FIELD LAB"
    Surface(
        color = tint.copy(alpha = 0.14f),
        shape = RoundedCornerShape(3.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.7f)),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Composable
internal fun LockHoldProgressBar(
    label: String,
    progressProvider: () -> Float,
    isComplete: Boolean,
    activeColor: Color = FieldTerminalColors.NominalPhosphor,
) {
    // The lock charge ticks at ~25 Hz. Reading it here (not in the puzzle body) keeps that
    // recomposition scoped to this bar, and the fill itself is read in the draw phase.
    val fillColor = if (isComplete) FieldTerminalColors.NominalPhosphor else activeColor
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isComplete) FieldTerminalColors.NominalPhosphor else FieldTerminalColors.TerminalTextMuted,
            )
            Text(
                text = if (isComplete) "LOCKED ✓" else "${(progressProvider().coerceIn(0f, 1f) * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = if (isComplete) FieldTerminalColors.NominalPhosphor else activeColor,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(FieldTerminalColors.MatteCharcoal)
                .drawBehind {
                    val clamped = progressProvider().coerceIn(0f, 1f)
                    if (clamped > 0.005f) {
                        val fillWidth = size.width * clamped
                        val left = if (layoutDirection == LayoutDirection.Rtl) size.width - fillWidth else 0f
                        drawRect(
                            color = fillColor,
                            topLeft = Offset(left, 0f),
                            size = Size(fillWidth, size.height),
                        )
                    }
                }
                .border(1.dp, FieldTerminalColors.TerminalBorder, RoundedCornerShape(2.dp)),
        )
    }
}

@Composable
internal fun PrecisionSliderRow(
    label: String,
    valueText: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    accentColor: Color,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    stepDelta: Float = 0.015f,
    steps: Int = 0,
    isLocked: Boolean? = null,
    onStepTap: () -> Unit = {},
) {
    val haptic = LocalHapticFeedback.current
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isLocked != null) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(
                                if (isLocked) {
                                    FieldTerminalColors.NominalPhosphor
                                } else {
                                    FieldTerminalColors.AmberPhosphorMuted
                                },
                            ),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isLocked ==
                        true
                    ) {
                        FieldTerminalColors.NominalPhosphor
                    } else {
                        FieldTerminalColors.AgedManila
                    },
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelSmall,
                color = if (isLocked == true) FieldTerminalColors.NominalPhosphor else accentColor,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MicroStepButton(
                symbol = "−",
                accentColor = accentColor,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                    onStepTap()
                    onValueChange((value - stepDelta).coerceIn(valueRange.start, valueRange.endInclusive))
                },
            )
            Slider(
                value = value.coerceIn(valueRange.start, valueRange.endInclusive),
                onValueChange = onValueChange,
                valueRange = valueRange,
                steps = steps,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = if (isLocked == true) FieldTerminalColors.NominalPhosphor else accentColor,
                    activeTrackColor = if (isLocked == true) FieldTerminalColors.NominalPhosphor else accentColor,
                    inactiveTrackColor = FieldTerminalColors.TerminalPanelRaised,
                ),
            )
            MicroStepButton(
                symbol = "+",
                accentColor = accentColor,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                    onStepTap()
                    onValueChange((value + stepDelta).coerceIn(valueRange.start, valueRange.endInclusive))
                },
            )
        }
    }
}

@Composable
internal fun MicroStepButton(symbol: String, accentColor: Color, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(FieldTerminalColors.MatteCharcoal)
            .border(
                1.dp,
                if (enabled) accentColor.copy(alpha = 0.65f) else FieldTerminalColors.TerminalBorder,
                RoundedCornerShape(3.dp),
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            color = if (enabled) accentColor else FieldTerminalColors.TerminalTextMuted,
        )
    }
}

@Composable
internal fun LabUnlockButton(enabled: Boolean, activeText: String, lockedText: String, onClick: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    Button(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
            onClick()
        },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(3.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = FieldTerminalColors.NominalPhosphor,
            contentColor = FieldTerminalColors.MatteCharcoal,
            disabledContainerColor = FieldTerminalColors.TerminalPanelRaised,
            disabledContentColor = FieldTerminalColors.TerminalTextMuted,
        ),
    ) {
        Text(
            text = if (enabled) activeText else lockedText,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}
