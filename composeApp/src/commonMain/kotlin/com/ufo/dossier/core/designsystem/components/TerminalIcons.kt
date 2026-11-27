package com.ufo.dossier.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Compact ghost or translucent terminal icon button with a guaranteed touch target,
 * tactile press-down feedback, optional hover/long-press tooltip, and accessibility label.
 */
@Composable
fun TerminalIconButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Transparent,
    borderColor: Color = Color.Transparent,
    minSize: Dp = 36.dp,
    cornerRadius: Dp = 4.dp,
    tooltip: String? = null,
    content: @Composable () -> Unit,
) {
    if (tooltip != null) {
        TerminalTooltip(text = tooltip, modifier = modifier) {
            TerminalIconButtonContent(
                contentDescription = contentDescription,
                onClick = onClick,
                containerColor = containerColor,
                borderColor = borderColor,
                minSize = minSize,
                cornerRadius = cornerRadius,
                content = content,
            )
        }
    } else {
        TerminalIconButtonContent(
            contentDescription = contentDescription,
            onClick = onClick,
            modifier = modifier,
            containerColor = containerColor,
            borderColor = borderColor,
            minSize = minSize,
            cornerRadius = cornerRadius,
            content = content,
        )
    }
}

@Composable
private fun TerminalIconButtonContent(
    contentDescription: String,
    onClick: () -> Unit,
    containerColor: Color,
    borderColor: Color,
    minSize: Dp,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val animatedContainer by animateColorAsState(
        targetValue = containerColor,
        animationSpec = tween(durationMillis = 160),
        label = "iconBtnBg",
    )
    val animatedBorder by animateColorAsState(
        targetValue = borderColor,
        animationSpec = tween(durationMillis = 160),
        label = "iconBtnBorder",
    )
    Box(
        modifier = modifier
            .tactilePressScale(interactionSource, pressedScale = 0.92f)
            .sizeIn(minWidth = minSize, minHeight = minSize)
            .clip(shape)
            .background(animatedContainer)
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(1.dp, animatedBorder, shape)
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/** Crisp angular back chevron (`‹`). */
@Composable
fun TerminalBackIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 1.8.dp.toPx()
        val path = Path().apply {
            moveTo(this@Canvas.size.width * 0.65f, this@Canvas.size.height * 0.18f)
            lineTo(this@Canvas.size.width * 0.30f, this@Canvas.size.height * 0.50f)
            lineTo(this@Canvas.size.width * 0.65f, this@Canvas.size.height * 0.82f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

/** Speaker glyph with broadcast waves (unmuted) or diagonal slash (muted). */
@Composable
fun TerminalSoundIcon(
    isMuted: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = 1.6.dp.toPx()
        val speaker = Path().apply {
            moveTo(w * 0.14f, h * 0.38f)
            lineTo(w * 0.32f, h * 0.38f)
            lineTo(w * 0.54f, h * 0.20f)
            lineTo(w * 0.54f, h * 0.80f)
            lineTo(w * 0.32f, h * 0.62f)
            lineTo(w * 0.14f, h * 0.62f)
            close()
        }
        drawPath(
            path = speaker,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        if (isMuted) {
            drawLine(
                color = tint,
                start = Offset(w * 0.66f, h * 0.34f),
                end = Offset(w * 0.88f, h * 0.66f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = tint,
                start = Offset(w * 0.88f, h * 0.34f),
                end = Offset(w * 0.66f, h * 0.66f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        } else {
            drawArc(
                color = tint,
                startAngle = -42f,
                sweepAngle = 84f,
                useCenter = false,
                topLeft = Offset(w * 0.50f, h * 0.30f),
                size = Size(w * 0.24f, h * 0.40f),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = tint,
                startAngle = -48f,
                sweepAngle = 96f,
                useCenter = false,
                topLeft = Offset(w * 0.54f, h * 0.18f),
                size = Size(w * 0.36f, h * 0.64f),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
    }
}

/** Field manual help glyph: crisp question mark inside subtle corner brackets. */
@Composable
fun TerminalManualIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = 1.6.dp.toPx()
        // Minimal rounded frame
        drawRoundRect(
            color = tint.copy(alpha = 0.45f),
            topLeft = Offset(w * 0.10f, h * 0.10f),
            size = Size(w * 0.80f, h * 0.80f),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = 1.2.dp.toPx()),
        )
        // Question mark arc + stem
        drawArc(
            color = tint,
            startAngle = 195f,
            sweepAngle = 225f,
            useCenter = false,
            topLeft = Offset(w * 0.34f, h * 0.25f),
            size = Size(w * 0.32f, h * 0.26f),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.50f, h * 0.51f),
            end = Offset(w * 0.50f, h * 0.61f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = tint,
            radius = 1.15.dp.toPx(),
            center = Offset(w * 0.50f, h * 0.74f),
        )
    }
}

/** Explore mode glyph: tactical optical reticle crosshair. */
@Composable
fun TerminalExploreIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = w * 0.30f
        val stroke = 1.6.dp.toPx()
        drawCircle(
            color = tint,
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = stroke),
        )
        drawCircle(
            color = tint,
            radius = 1.3.dp.toPx(),
            center = Offset(cx, cy),
        )
        // 4 cardinal ticks
        drawLine(tint, Offset(cx, h * 0.08f), Offset(cx, h * 0.24f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(cx, h * 0.76f), Offset(cx, h * 0.92f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.08f, cy), Offset(w * 0.24f, cy), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.76f, cy), Offset(w * 0.92f, cy), stroke, StrokeCap.Round)
    }
}

/** Deduce mode glyph: redacted intelligence dossier sheet. */
@Composable
fun TerminalDeduceIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = 1.55.dp.toPx()
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.18f, h * 0.12f),
            size = Size(w * 0.64f, h * 0.76f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = Stroke(width = stroke),
        )
        // Redacted blank bars inside dossier
        drawLine(tint, Offset(w * 0.30f, h * 0.34f), Offset(w * 0.70f, h * 0.34f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.30f, h * 0.52f), Offset(w * 0.56f, h * 0.52f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.30f, h * 0.70f), Offset(w * 0.66f, h * 0.70f), stroke, StrokeCap.Round)
    }
}

/** Case Notes glyph: field log clipboard with bulleted entries. */
@Composable
fun TerminalNotesIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = 1.55.dp.toPx()
        // Clip tab at top
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.34f, h * 0.08f),
            size = Size(w * 0.32f, h * 0.16f),
            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
            style = Stroke(width = stroke),
        )
        // Clipboard body
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.18f, h * 0.20f),
            size = Size(w * 0.64f, h * 0.70f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = Stroke(width = stroke),
        )
        drawLine(tint, Offset(w * 0.32f, h * 0.44f), Offset(w * 0.68f, h * 0.44f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.32f, h * 0.62f), Offset(w * 0.68f, h * 0.62f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.32f, h * 0.76f), Offset(w * 0.54f, h * 0.76f), stroke, StrokeCap.Round)
    }
}

/** Clue outlines toggle glyph: glowing diamond contour (solid when ON, dashed/crossed when OFF). */
@Composable
fun TerminalOutlinesIcon(
    enabled: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = 1.55.dp.toPx()
        val diamond = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.88f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.88f)
            lineTo(w * 0.12f, h * 0.50f)
            close()
        }
        drawPath(
            path = diamond,
            color = tint,
            style = Stroke(
                width = stroke,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
                pathEffect = if (enabled) null else PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 2.5.dp.toPx())),
            ),
        )
        if (enabled) {
            drawCircle(color = tint, radius = 1.8.dp.toPx(), center = Offset(w * 0.50f, h * 0.50f))
        } else {
            drawLine(
                color = tint,
                start = Offset(w * 0.20f, h * 0.80f),
                end = Offset(w * 0.80f, h * 0.20f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
    }
}

/** Optical loupe zoom glyph: magnifying glass with `+` (zoom in) or `-` (zoom out). */
@Composable
fun TerminalZoomIcon(
    isZoomed: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = 1.6.dp.toPx()
        val cx = w * 0.43f
        val cy = h * 0.43f
        val r = w * 0.28f
        drawCircle(
            color = tint,
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = stroke),
        )
        drawLine(
            color = tint,
            start = Offset(cx + r * 0.72f, cy + r * 0.72f),
            end = Offset(w * 0.86f, h * 0.86f),
            strokeWidth = stroke * 1.15f,
            cap = StrokeCap.Round,
        )
        val arm = r * 0.48f
        drawLine(tint, Offset(cx - arm, cy), Offset(cx + arm, cy), 1.4.dp.toPx(), StrokeCap.Round)
        if (!isZoomed) {
            drawLine(tint, Offset(cx, cy - arm), Offset(cx, cy + arm), 1.4.dp.toPx(), StrokeCap.Round)
        }
    }
}

/** Compact up/down chevron for collapsing/expanding docked panels. */
@Composable
fun TerminalChevronIcon(
    expanded: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = 1.6.dp.toPx()
        val path = Path().apply {
            if (expanded) {
                moveTo(w * 0.20f, h * 0.36f)
                lineTo(w * 0.50f, h * 0.66f)
                lineTo(w * 0.80f, h * 0.36f)
            } else {
                moveTo(w * 0.20f, h * 0.64f)
                lineTo(w * 0.50f, h * 0.34f)
                lineTo(w * 0.80f, h * 0.64f)
            }
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

/** Mechanical calibration gear glyph for Terminal Settings. */
@Composable
fun TerminalSettingsIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val outerR = w * 0.31f
        val innerR = w * 0.14f
        val toothTipR = w * 0.43f
        val stroke = 1.55.dp.toPx()

        drawCircle(
            color = tint,
            radius = outerR,
            center = Offset(cx, cy),
            style = Stroke(width = stroke),
        )
        drawCircle(
            color = tint,
            radius = innerR,
            center = Offset(cx, cy),
            style = Stroke(width = 1.35.dp.toPx()),
        )
        for (i in 0 until 8) {
            val rad = (i * 45.0) * (PI / 180.0)
            val cosA = cos(rad).toFloat()
            val sinA = sin(rad).toFloat()
            drawLine(
                color = tint,
                start = Offset(cx + cosA * outerR, cy + sinA * outerR),
                end = Offset(cx + cosA * toothTipR, cy + sinA * toothTipR),
                strokeWidth = 1.85.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}
