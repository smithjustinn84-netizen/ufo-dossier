package com.ufo.dossier.feature.start.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.shader.crtScanlineShaderOverlay
import com.ufo.dossier.core.designsystem.shader.supportsRuntimeShaders
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.LocalCrtEffectsEnabled
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private data class StarSpec(
    val xNorm: Float,
    val yNorm: Float,
    val radiusDp: Float,
    val phaseOffset: Float,
    val isWarm: Boolean = false,
)

private data class RadarBlipSpec(val angleDeg: Float, val radiusFraction: Float, val isPrimary: Boolean)

private val AmbientStars = listOf(
    StarSpec(0.08f, 0.12f, 1.1f, 0.2f),
    StarSpec(0.16f, 0.26f, 1.4f, 1.4f, isWarm = true),
    StarSpec(0.24f, 0.09f, 0.9f, 2.5f),
    StarSpec(0.35f, 0.18f, 1.2f, 0.9f),
    StarSpec(0.46f, 0.07f, 1.0f, 3.1f),
    StarSpec(0.62f, 0.11f, 1.3f, 1.9f, isWarm = true),
    StarSpec(0.74f, 0.17f, 1.1f, 0.6f),
    StarSpec(0.86f, 0.10f, 1.4f, 2.2f),
    StarSpec(0.92f, 0.24f, 1.0f, 3.8f),
    StarSpec(0.12f, 0.42f, 0.9f, 2.9f),
    StarSpec(0.89f, 0.40f, 1.2f, 1.1f),
    StarSpec(0.21f, 0.56f, 1.0f, 0.4f),
    StarSpec(0.79f, 0.54f, 1.1f, 2.7f, isWarm = true),
    StarSpec(0.06f, 0.63f, 0.9f, 1.7f),
    StarSpec(0.94f, 0.61f, 1.0f, 0.8f),
)

private val RadarBlips = listOf(
    RadarBlipSpec(angleDeg = -42f, radiusFraction = 0.68f, isPrimary = true),
    RadarBlipSpec(angleDeg = 138f, radiusFraction = 0.52f, isPrimary = false),
    RadarBlipSpec(angleDeg = 224f, radiusFraction = 0.78f, isPrimary = false),
)

private val AzimuthTickDegrees = intArrayOf(45, 135, 225, 315)

/**
 * Full-screen 1990s CRT phosphor sky & coordinate grid backdrop shared by the splash
 * and start screens, with GPU scanline roll-bar on Android 13+ and lightweight Canvas fallback.
 */
@Composable
fun UfoTerminalBackdrop(timeSecProvider: () -> Float, modifier: Modifier = Modifier, gridAlpha: Float = 0.34f) {
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val center = Offset(size.width * 0.5f, size.height * 0.32f)
                    val glowRadius = size.maxDimension * 0.82f
                    val backdropBrush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF1D2722),
                            Color(0xFF141816),
                            FieldTerminalColors.MatteCharcoal,
                            Color(0xFF0A0C0B),
                        ),
                        center = center,
                        radius = glowRadius,
                    )
                    val gridStep = 36.dp.toPx().coerceAtLeast(24f)
                    val gridColor = Color(0xFF24352C).copy(alpha = gridAlpha)

                    onDrawBehind {
                        val timeSec = timeSecProvider()
                        drawRect(brush = backdropBrush)

                        // Subtle tactical coordinate grid matching the launcher icon background
                        var x = gridStep * 0.5f
                        while (x < size.width) {
                            drawLine(
                                color = gridColor,
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = 1f,
                            )
                            x += gridStep
                        }
                        var y = gridStep * 0.5f
                        while (y < size.height) {
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1f,
                            )
                            y += gridStep
                        }

                        // Twinkling upper-sky stars
                        AmbientStars.forEach { star ->
                            val twinkle = 0.25f + 0.75f * (0.5f + 0.5f * sin(timeSec * 1.9f + star.phaseOffset))
                            val tint = if (star.isWarm) {
                                FieldTerminalColors.AgedManila
                            } else {
                                FieldTerminalColors.SkepticalTeal
                            }
                            drawCircle(
                                color = tint.copy(alpha = 0.45f * twinkle),
                                radius = star.radiusDp.dp.toPx(),
                                center = Offset(size.width * star.xNorm, size.height * star.yNorm),
                            )
                        }
                    }
                },
        )

        if (LocalCrtEffectsEnabled.current) {
            if (supportsRuntimeShaders()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .crtScanlineShaderOverlay(
                            lineAlpha = 0.065f,
                            vignetteAlpha = 0.26f,
                            timeSecProvider = timeSecProvider,
                        ),
                )
            } else {
                CrtScanlineOverlay(
                    modifier = Modifier.fillMaxSize(),
                    lineAlpha = 0.055f,
                )
            }
        }
    }
}

/**
 * Animated lenticular UFO craft inside a live 1990s UAP tactical radar scope.
 *
 * Supports both the splash screen fly-in choreography ([ufoEntryProgressProvider] 0 -> 1,
 * [crtRevealProgressProvider] 0 -> 1) and the living idle/interactive start screen hero
 * ([pingProgressProvider] 0..1 expanding sonar ring + tractor beam surge).
 */
@Composable
fun UfoRadarStageCanvas(
    timeSecProvider: () -> Float,
    modifier: Modifier = Modifier,
    crtRevealProgressProvider: () -> Float = { 1f },
    ufoEntryProgressProvider: () -> Float = { 1f },
    beamStrengthProvider: () -> Float = { 1f },
    lockStrengthProvider: () -> Float = { 1f },
    pingProgressProvider: () -> Float = { 1f },
    showHorizon: Boolean = true,
) {
    Box(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val scopeCenter = Offset(w * 0.5f, h * 0.46f)
            val radarRadius = min(w, h) * 0.40f

            val scopeAmbientBrush = Brush.radialGradient(
                colors = listOf(
                    FieldTerminalColors.NominalPhosphor.copy(alpha = 0.08f),
                    Color(0xFF15201B).copy(alpha = 0.38f),
                    Color.Transparent,
                ),
                center = scopeCenter,
                radius = radarRadius * 1.18f,
            )

            val dashedRingStroke = Stroke(
                width = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
            )

            val baseY = h * 0.86f
            val ridgePath = if (showHorizon) {
                Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, baseY + h * 0.02f)
                    lineTo(w * 0.12f, baseY - h * 0.03f)
                    lineTo(w * 0.24f, baseY - h * 0.03f)
                    lineTo(w * 0.31f, baseY + h * 0.015f)
                    lineTo(w * 0.48f, baseY + h * 0.025f)
                    lineTo(w * 0.64f, baseY + h * 0.01f)
                    lineTo(w * 0.72f, baseY - h * 0.045f)
                    lineTo(w * 0.86f, baseY - h * 0.045f)
                    lineTo(w * 0.93f, baseY + h * 0.005f)
                    lineTo(w, baseY + h * 0.015f)
                    lineTo(w, h)
                    close()
                }
            } else {
                null
            }
            val rimPath = if (showHorizon) {
                Path().apply {
                    moveTo(0f, baseY + h * 0.02f)
                    lineTo(w * 0.12f, baseY - h * 0.03f)
                    lineTo(w * 0.24f, baseY - h * 0.03f)
                    lineTo(w * 0.31f, baseY + h * 0.015f)
                    lineTo(w * 0.48f, baseY + h * 0.025f)
                    lineTo(w * 0.64f, baseY + h * 0.01f)
                    lineTo(w * 0.72f, baseY - h * 0.045f)
                    lineTo(w * 0.86f, baseY - h * 0.045f)
                    lineTo(w * 0.93f, baseY + h * 0.005f)
                    lineTo(w, baseY + h * 0.015f)
                }
            } else {
                null
            }

            // Reusable dynamic paths (rewound each frame instead of allocating per frame)
            val conePath = Path()
            val innerConePath = Path()
            val domePath = Path()

            onDrawBehind {
                val reveal = crtRevealProgressProvider().coerceIn(0f, 1f)
                if (reveal <= 0.001f) return@onDrawBehind

                val timeSec = timeSecProvider()
                val ufoEntryProgress = ufoEntryProgressProvider()
                val beamStrength = beamStrengthProvider()
                val lockStrength = lockStrengthProvider()
                val pingProgress = pingProgressProvider()

                // CRT horizontal power-on flash line during initial warm-up
                if (reveal < 0.99f) {
                    val bandHalfHeight = (h * 0.5f) * reveal
                    val flashAlpha = (1f - reveal).coerceIn(0f, 1f)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                FieldTerminalColors.SkepticalTeal.copy(alpha = 0.22f * flashAlpha),
                                FieldTerminalColors.AmberPhosphor.copy(alpha = 0.55f * flashAlpha),
                                FieldTerminalColors.SkepticalTeal.copy(alpha = 0.22f * flashAlpha),
                                Color.Transparent,
                            ),
                            startY = (scopeCenter.y - bandHalfHeight - 16.dp.toPx()).coerceAtLeast(0f),
                            endY = (scopeCenter.y + bandHalfHeight + 16.dp.toPx()).coerceAtMost(h),
                        ),
                    )
                }

                // Distant mesa & surveillance outpost horizon along the lower edge
                if (showHorizon && ridgePath != null && rimPath != null) {
                    drawDesertHorizon(
                        ridgePath = ridgePath,
                        rimPath = rimPath,
                        alpha = reveal * 0.92f,
                    )
                }

                // Radar scope concentric rings, sweep wedge, and anomaly blips
                val sweepAngleDeg = (timeSec * 72f) % 360f
                drawRadarScope(
                    center = scopeCenter,
                    radius = radarRadius,
                    scopeAmbientBrush = scopeAmbientBrush,
                    dashedRingStroke = dashedRingStroke,
                    sweepAngleDeg = sweepAngleDeg,
                    revealAlpha = reveal,
                    timeSec = timeSec,
                    pingProgress = pingProgress,
                )

                // Compute UFO position, scale, and tilt from entry trajectory + living hover
                val entry = ufoEntryProgress.coerceIn(0f, 1f)
                val invEntry = 1f - entry
                val hoverX = sin(timeSec * 1.15f) * radarRadius * 0.085f * entry
                val hoverY = sin(timeSec * 2.15f + 0.5f) * radarRadius * 0.052f * entry
                val pingLift = if (pingProgress < 1f) {
                    -sin(pingProgress * PI.toFloat()) * radarRadius * 0.075f
                } else {
                    0f
                }

                val startOffset = Offset(
                    x = -w * 0.34f,
                    y = -h * 0.28f,
                )
                val arcDrop = sin(entry * PI.toFloat()) * radarRadius * 0.14f

                val ufoCenter = Offset(
                    x = scopeCenter.x + startOffset.x * (invEntry * invEntry) + hoverX,
                    y = scopeCenter.y - radarRadius * 0.04f + startOffset.y * invEntry + arcDrop + hoverY + pingLift,
                )

                val ufoScale = 0.38f + 0.62f * entry
                val pingBank = if (pingProgress < 1f) sin(pingProgress * PI.toFloat() * 2f) * 6.5f else 0f
                val hoverTilt = -5.5f + cos(timeSec * 1.15f) * 3.8f
                val entryBank = -19f * invEntry
                val tiltDegrees = hoverTilt + entryBank + pingBank

                // Faint ionized trajectory streak while flying in during splash
                if (entry in 0.02f..0.96f) {
                    drawApproachTrail(
                        start = Offset(scopeCenter.x + startOffset.x, scopeCenter.y + startOffset.y),
                        current = ufoCenter,
                        alpha = (1f - entry) * 0.65f * reveal,
                    )
                }

                // Volumetric tractor beam & rising scan particles
                val beamBoost = if (pingProgress < 1f) 0.35f * sin(pingProgress * PI.toFloat()) else 0f
                val effectiveBeam = (beamStrength * reveal + beamBoost).coerceIn(0f, 1.35f)
                if (effectiveBeam > 0.02f) {
                    drawTractorBeam(
                        origin = Offset(ufoCenter.x, ufoCenter.y + radarRadius * 0.11f * ufoScale),
                        topWidth = radarRadius * 0.24f * ufoScale,
                        bottomWidth = radarRadius * 0.92f * ufoScale,
                        beamHeight = (h - ufoCenter.y).coerceAtLeast(radarRadius * 0.85f),
                        strength = effectiveBeam,
                        timeSec = timeSec,
                        conePath = conePath,
                        innerConePath = innerConePath,
                    )
                }

                // Main lenticular UFO silhouette with glowing cupola & chasing ventral telemetry lights
                drawUfoCraft(
                    center = ufoCenter,
                    hullHalfWidth = radarRadius * 0.44f * ufoScale,
                    tiltDegrees = tiltDegrees,
                    timeSec = timeSec,
                    alpha = (reveal * (0.25f + 0.75f * entry)).coerceIn(0f, 1f),
                    beamBoost = beamBoost,
                    domePath = domePath,
                )

                // Target-lock reticle corner brackets that snap onto the craft
                val effectiveLock = (lockStrength * reveal).coerceIn(0f, 1f)
                if (effectiveLock > 0.02f) {
                    drawTargetLockBrackets(
                        center = ufoCenter,
                        halfWidth = radarRadius * (0.58f + 0.18f * (1f - effectiveLock)),
                        halfHeight = radarRadius * (0.34f + 0.12f * (1f - effectiveLock)),
                        alpha = effectiveLock,
                        pulse = 0.65f + 0.35f * sin(timeSec * 3.2f),
                    )
                }
            }
        },
    )
}

private fun DrawScope.drawDesertHorizon(ridgePath: Path, rimPath: Path, alpha: Float) {
    val w = size.width
    val h = size.height
    val baseY = h * 0.86f

    // Distant mesa plateau & ridgeline
    drawPath(
        path = ridgePath,
        color = Color(0xFF0D110F).copy(alpha = alpha),
    )

    // Faint phosphor rim highlight along the mesa silhouette
    drawPath(
        path = rimPath,
        color = FieldTerminalColors.TerminalBorder.copy(alpha = 0.55f * alpha),
        style = Stroke(width = 1.dp.toPx()),
    )

    // Tiny outpost radio mast on the right mesa (subtle nod to Hangar 18 / Bentwaters)
    val mastX = w * 0.80f
    val mastBaseY = baseY - h * 0.045f
    val mastTopY = mastBaseY - 12.dp.toPx()
    drawLine(
        color = FieldTerminalColors.TerminalBorder.copy(alpha = 0.75f * alpha),
        start = Offset(mastX, mastBaseY),
        end = Offset(mastX, mastTopY),
        strokeWidth = 1.2.dp.toPx(),
    )
    drawCircle(
        color = FieldTerminalColors.RedactedCrimson.copy(alpha = 0.85f * alpha),
        radius = 1.8.dp.toPx(),
        center = Offset(mastX, mastTopY),
    )
}

// Sequential draw calls for one layered illustration; splitting it scatters the layer order.
@Suppress("LongMethod")
private fun DrawScope.drawRadarScope(
    center: Offset,
    radius: Float,
    scopeAmbientBrush: Brush,
    dashedRingStroke: Stroke,
    sweepAngleDeg: Float,
    revealAlpha: Float,
    timeSec: Float,
    pingProgress: Float,
) {
    // Inner scope ambient phosphor fill
    drawCircle(
        brush = scopeAmbientBrush,
        radius = radius * 1.18f,
        center = center,
        alpha = revealAlpha,
    )

    // Rotating Nominal Phosphor sweep sector (trail behind leading beam)
    val trailSegments = 10
    val trailSpanDeg = 52f
    for (i in 0 until trailSegments) {
        val t = i.toFloat() / trailSegments
        val segSpan = trailSpanDeg / trailSegments
        val segStart = sweepAngleDeg - (i + 1) * segSpan
        val segAlpha = (1f - t) * (1f - t) * 0.24f * revealAlpha
        drawArc(
            color = FieldTerminalColors.NominalPhosphor.copy(alpha = segAlpha),
            startAngle = segStart,
            sweepAngle = segSpan + 0.4f,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
        )
    }

    // Leading radar sweep beam
    val sweepRad = sweepAngleDeg * (PI / 180.0)
    val beamEnd = Offset(
        x = center.x + (cos(sweepRad) * radius).toFloat(),
        y = center.y + (sin(sweepRad) * radius).toFloat(),
    )
    drawLine(
        color = FieldTerminalColors.NominalPhosphor.copy(alpha = 0.88f * revealAlpha),
        start = center,
        end = beamEnd,
        strokeWidth = 1.8.dp.toPx(),
        cap = StrokeCap.Round,
    )

    // Inner range rings
    drawCircle(
        color = FieldTerminalColors.AmberPhosphorMuted.copy(alpha = 0.62f * revealAlpha),
        radius = radius * 0.62f,
        center = center,
        style = Stroke(width = 1.dp.toPx()),
    )
    drawCircle(
        color = FieldTerminalColors.TerminalBorder.copy(alpha = 0.55f * revealAlpha),
        radius = radius * 0.32f,
        center = center,
        style = dashedRingStroke,
    )

    // Reticle crosshairs
    val crosshairColor = FieldTerminalColors.AmberPhosphorMuted.copy(alpha = 0.65f * revealAlpha)
    val gap = radius * 0.22f
    drawLine(crosshairColor, Offset(center.x, center.y - radius), Offset(center.x, center.y - gap), 1.dp.toPx())
    drawLine(crosshairColor, Offset(center.x, center.y + gap), Offset(center.x, center.y + radius), 1.dp.toPx())
    drawLine(crosshairColor, Offset(center.x - radius, center.y), Offset(center.x - gap, center.y), 1.dp.toPx())
    drawLine(crosshairColor, Offset(center.x + gap, center.y), Offset(center.x + radius, center.y), 1.dp.toPx())

    // Outer Amber Phosphor reticle ring
    drawCircle(
        color = FieldTerminalColors.AmberPhosphor.copy(alpha = 0.90f * revealAlpha),
        radius = radius,
        center = center,
        style = Stroke(width = 2.dp.toPx()),
    )

    // Cardinal reticle notches (N / S / E / W)
    val notchLen = 7.dp.toPx()
    val notchColor = FieldTerminalColors.AmberPhosphor.copy(alpha = 0.95f * revealAlpha)
    val notchStroke = 2.2.dp.toPx()
    drawLine(
        notchColor,
        Offset(center.x, center.y - radius - notchLen * 0.5f),
        Offset(center.x, center.y - radius + notchLen * 0.5f),
        notchStroke,
    )
    drawLine(
        notchColor,
        Offset(center.x, center.y + radius - notchLen * 0.5f),
        Offset(center.x, center.y + radius + notchLen * 0.5f),
        notchStroke,
    )
    drawLine(
        notchColor,
        Offset(center.x - radius - notchLen * 0.5f, center.y),
        Offset(center.x - radius + notchLen * 0.5f, center.y),
        notchStroke,
    )
    drawLine(
        notchColor,
        Offset(center.x + radius - notchLen * 0.5f, center.y),
        Offset(center.x + radius + notchLen * 0.5f, center.y),
        notchStroke,
    )

    // Diagonal Aged Manila azimuth ticks (every 45 degrees)
    val tickColor = FieldTerminalColors.AgedManilaBorder.copy(alpha = 0.78f * revealAlpha)
    for (deg in AzimuthTickDegrees) {
        val rad = deg * (PI / 180.0)
        val cosA = cos(rad).toFloat()
        val sinA = sin(rad).toFloat()
        drawLine(
            color = tickColor,
            start = Offset(center.x + cosA * (radius - 2.dp.toPx()), center.y + sinA * (radius - 2.dp.toPx())),
            end = Offset(center.x + cosA * (radius + 5.dp.toPx()), center.y + sinA * (radius + 5.dp.toPx())),
            strokeWidth = 1.5.dp.toPx(),
        )
    }

    // Anomaly blips that flare brightly right after the radar beam sweeps across them
    RadarBlips.forEach { blip ->
        val rad = blip.angleDeg * (PI / 180.0)
        val pos = Offset(
            x = center.x + (cos(rad) * radius * blip.radiusFraction).toFloat(),
            y = center.y + (sin(rad) * radius * blip.radiusFraction).toFloat(),
        )
        val deltaDeg = ((sweepAngleDeg - blip.angleDeg) % 360f + 360f) % 360f
        val afterglow = (1f - (deltaDeg / 210f)).coerceIn(0f, 1f)
        val baseGlow = if (blip.isPrimary) 0.45f else 0.18f
        val blipAlpha = (baseGlow + afterglow * 0.55f) * revealAlpha
        val blipTint = if (blip.isPrimary) FieldTerminalColors.RedactedCrimson else FieldTerminalColors.NominalPhosphor

        val ringScale = 1f + (1f - afterglow) * 1.4f
        if (afterglow > 0.15f) {
            drawCircle(
                color = blipTint.copy(alpha = afterglow * 0.55f * revealAlpha),
                radius = 4.dp.toPx() * ringScale,
                center = pos,
                style = Stroke(width = 1.dp.toPx()),
            )
        }
        drawCircle(
            color = blipTint.copy(alpha = blipAlpha),
            radius = if (blip.isPrimary) 3.dp.toPx() else 2.2.dp.toPx(),
            center = pos,
        )
    }

    // Interactive expanding sonar ping wave when user taps the radar viewport
    if (pingProgress in 0.001f..0.999f) {
        val waveRadius = radius * (0.18f + 1.08f * pingProgress)
        val waveAlpha = (1f - pingProgress) * (1f - pingProgress) * 0.85f
        drawCircle(
            color = FieldTerminalColors.SkepticalTeal.copy(alpha = waveAlpha),
            radius = waveRadius,
            center = center,
            style = Stroke(width = 2.dp.toPx()),
        )
        if (pingProgress > 0.12f) {
            val echoProgress = ((pingProgress - 0.12f) / 0.88f).coerceIn(0f, 1f)
            drawCircle(
                color = FieldTerminalColors.AmberPhosphor.copy(alpha = (1f - echoProgress) * 0.45f),
                radius = radius * (0.15f + 0.95f * echoProgress),
                center = center,
                style = Stroke(width = 1.2.dp.toPx()),
            )
        }
    }

    // Subtle breathing outer halo
    val pulse = 0.5f + 0.5f * sin(timeSec * 1.6f)
    drawCircle(
        color = FieldTerminalColors.AmberPhosphor.copy(alpha = (0.08f + 0.07f * pulse) * revealAlpha),
        radius = radius + 6.dp.toPx(),
        center = center,
        style = Stroke(width = 1.dp.toPx()),
    )
}

private fun DrawScope.drawApproachTrail(start: Offset, current: Offset, alpha: Float) {
    drawLine(
        brush = Brush.linearGradient(
            colors = listOf(
                Color.Transparent,
                FieldTerminalColors.SkepticalTeal.copy(alpha = alpha * 0.55f),
                FieldTerminalColors.AmberPhosphor.copy(alpha = alpha * 0.85f),
            ),
            start = start,
            end = current,
        ),
        start = start,
        end = current,
        strokeWidth = 2.4.dp.toPx(),
        cap = StrokeCap.Round,
    )
}

// Sequential draw calls for one layered illustration; splitting it scatters the layer order.
@Suppress("LongMethod")
private fun DrawScope.drawTractorBeam(
    origin: Offset,
    topWidth: Float,
    bottomWidth: Float,
    beamHeight: Float,
    strength: Float,
    timeSec: Float,
    conePath: Path,
    innerConePath: Path,
) {
    val clamped = strength.coerceIn(0f, 1.35f)
    val shimmer = 0.86f + 0.14f * sin(timeSec * 5.2f)
    val coneAlpha = (0.30f * clamped * shimmer).coerceAtMost(0.46f)

    val topHalf = topWidth * 0.5f
    val bottomHalf = bottomWidth * 0.5f
    val bottomY = origin.y + beamHeight

    conePath.rewind()
    conePath.moveTo(origin.x - topHalf, origin.y)
    conePath.lineTo(origin.x + topHalf, origin.y)
    conePath.lineTo(origin.x + bottomHalf, bottomY)
    conePath.lineTo(origin.x - bottomHalf, bottomY)
    conePath.close()

    drawPath(
        path = conePath,
        brush = Brush.verticalGradient(
            colors = listOf(
                FieldTerminalColors.SkepticalTeal.copy(alpha = coneAlpha),
                FieldTerminalColors.SkepticalTeal.copy(alpha = coneAlpha * 0.42f),
                FieldTerminalColors.NominalPhosphor.copy(alpha = coneAlpha * 0.14f),
                Color.Transparent,
            ),
            startY = origin.y,
            endY = bottomY,
        ),
    )

    // Bright inner core beam
    innerConePath.rewind()
    innerConePath.moveTo(origin.x - topHalf * 0.45f, origin.y)
    innerConePath.lineTo(origin.x + topHalf * 0.45f, origin.y)
    innerConePath.lineTo(origin.x + bottomHalf * 0.36f, bottomY)
    innerConePath.lineTo(origin.x - bottomHalf * 0.36f, bottomY)
    innerConePath.close()
    drawPath(
        path = innerConePath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = (0.24f * clamped).coerceAtMost(0.32f)),
                FieldTerminalColors.SkepticalTeal.copy(alpha = coneAlpha * 0.55f),
                Color.Transparent,
            ),
            startY = origin.y,
            endY = bottomY,
        ),
    )

    // Rising harmonic scan ellipses inside the tractor beam
    for (i in 0 until 3) {
        val cycle = ((timeSec * 0.48f + i / 3f) % 1f)
        val invCycle = 1f - cycle // travels upward toward the UFO
        val ringY = origin.y + beamHeight * (0.10f + 0.72f * invCycle)
        val halfSpan = topHalf + (bottomHalf - topHalf) * (0.10f + 0.72f * invCycle)
        val edgeFade = sin(cycle * PI.toFloat()).coerceIn(0f, 1f)
        drawOval(
            color = FieldTerminalColors.SkepticalTeal.copy(alpha = 0.40f * edgeFade * clamped.coerceAtMost(1f)),
            topLeft = Offset(origin.x - halfSpan * 0.72f, ringY - 3.dp.toPx()),
            size = Size(halfSpan * 1.44f, 6.dp.toPx()),
            style = Stroke(width = 1.2.dp.toPx()),
        )
    }

    // Floating light motes ascending inside the cone
    for (i in 0 until 7) {
        val speed = 0.32f + (i % 3) * 0.11f
        val progress = (timeSec * speed + i * 0.17f) % 1f
        val inv = 1f - progress
        val y = origin.y + beamHeight * (0.06f + 0.80f * inv)
        val lane = (((i * 37) % 100) / 100f - 0.5f) * 1.15f
        val halfSpan = topHalf + (bottomHalf - topHalf) * (0.06f + 0.80f * inv)
        val wobble = sin(timeSec * 3.0f + i) * 3.dp.toPx()
        val x = origin.x + lane * halfSpan * 0.65f + wobble
        val fade = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
        val moteTint = if (i % 3 == 0) FieldTerminalColors.AmberPhosphor else FieldTerminalColors.SkepticalTeal
        drawCircle(
            color = moteTint.copy(alpha = 0.68f * fade * clamped.coerceAtMost(1f)),
            radius = (1.3f + (i % 2) * 0.7f).dp.toPx(),
            center = Offset(x, y),
        )
    }
}

// Sequential draw calls for one layered illustration; splitting it scatters the layer order.
@Suppress("LongMethod")
private fun DrawScope.drawUfoCraft(
    center: Offset,
    hullHalfWidth: Float,
    tiltDegrees: Float,
    timeSec: Float,
    alpha: Float,
    beamBoost: Float,
    domePath: Path,
) {
    if (alpha <= 0.01f || hullHalfWidth <= 1f) return

    val hullHeight = hullHalfWidth * 0.34f
    val domeHalfWidth = hullHalfWidth * 0.44f
    val domeHeight = hullHalfWidth * 0.27f

    withTransform({
        rotate(degrees = tiltDegrees, pivot = center)
    }) {
        // Subtle under-hull plasma glow
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    FieldTerminalColors.SkepticalTeal.copy(alpha = (0.34f + beamBoost * 0.25f) * alpha),
                    Color.Transparent,
                ),
                center = Offset(center.x, center.y + hullHeight * 0.65f),
                radius = hullHalfWidth * 0.78f,
            ),
            topLeft = Offset(center.x - hullHalfWidth * 0.78f, center.y - hullHeight * 0.25f),
            size = Size(hullHalfWidth * 1.56f, hullHeight * 1.85f),
        )

        // Dark charcoal separation halo (keeps silhouette razor-sharp over radar lines)
        val haloPad = 3.dp.toPx()
        drawOval(
            color = FieldTerminalColors.MatteCharcoal.copy(alpha = 0.92f * alpha),
            topLeft = Offset(
                center.x - hullHalfWidth - haloPad,
                center.y - hullHeight * 0.55f - haloPad,
            ),
            size = Size(
                (hullHalfWidth + haloPad) * 2f,
                hullHeight * 1.25f + haloPad * 2f,
            ),
        )

        // Upper cupola dome with warm metallic sheen + subtle cyan core
        val domeRect = Rect(
            left = center.x - domeHalfWidth,
            top = center.y - hullHeight * 0.32f - domeHeight,
            right = center.x + domeHalfWidth,
            bottom = center.y + hullHeight * 0.20f,
        )
        domePath.rewind()
        domePath.arcTo(
            rect = domeRect,
            startAngleDegrees = 180f,
            sweepAngleDegrees = 180f,
            forceMoveTo = false,
        )
        domePath.close()
        drawPath(
            path = domePath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    FieldTerminalColors.AgedManilaElevated.copy(alpha = alpha),
                    Color(0xFFC5CEBE).copy(alpha = alpha),
                    FieldTerminalColors.AgedManilaBorder.copy(alpha = alpha),
                ),
                startY = domeRect.top,
                endY = domeRect.bottom,
            ),
        )
        // Specular highlight arc on upper-left cupola
        drawArc(
            color = Color.White.copy(alpha = 0.55f * alpha),
            startAngle = 205f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = Offset(domeRect.left + 4.dp.toPx(), domeRect.top + 3.dp.toPx()),
            size = Size(domeRect.width - 8.dp.toPx(), domeRect.height - 6.dp.toPx()),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
        )

        // Main lenticular saucer hull (Aged Manila metallic gradient)
        val hullTop = center.y - hullHeight * 0.50f
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(
                    FieldTerminalColors.AgedManilaElevated.copy(alpha = alpha),
                    FieldTerminalColors.AgedManila.copy(alpha = alpha),
                    FieldTerminalColors.AgedManilaBorder.copy(alpha = alpha),
                ),
                startY = hullTop,
                endY = hullTop + hullHeight,
            ),
            topLeft = Offset(center.x - hullHalfWidth, hullTop),
            size = Size(hullHalfWidth * 2f, hullHeight),
        )

        // Equatorial metallic ridge line
        drawLine(
            color = FieldTerminalColors.DossierInkMuted.copy(alpha = 0.45f * alpha),
            start = Offset(center.x - hullHalfWidth * 0.94f, center.y),
            end = Offset(center.x + hullHalfWidth * 0.94f, center.y),
            strokeWidth = 1.dp.toPx(),
        )

        // Ventral propulsion emitter core
        drawRoundRect(
            color = FieldTerminalColors.SkepticalTeal.copy(alpha = (0.72f + beamBoost * 0.25f) * alpha),
            topLeft = Offset(center.x - hullHalfWidth * 0.24f, center.y + hullHeight * 0.32f),
            size = Size(hullHalfWidth * 0.48f, hullHeight * 0.22f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        )

        // 5 chasing ventral telemetry lights across the saucer equator
        val lightCount = 5
        val activeIndex = (timeSec * 4.5f) % lightCount
        for (i in 0 until lightCount) {
            val t = i.toFloat() / (lightCount - 1) // 0..1
            val xFrac = (t - 0.5f) * 1.48f // -0.74..+0.74
            val yCurve = (1f - abs(t - 0.5f) * 2f) * hullHeight * 0.14f
            val lx = center.x + xFrac * hullHalfWidth
            val ly = center.y + hullHeight * 0.04f + yCurve

            val dist = min(abs(activeIndex - i), lightCount - abs(activeIndex - i))
            val chaseGlow = (1f - dist).coerceIn(0f, 1f)
            val isCenter = i == 2
            val baseTint = if (isCenter) FieldTerminalColors.SkepticalTeal else FieldTerminalColors.AmberPhosphor
            val bulbRadius = (if (isCenter) 3.1f else 2.5f).dp.toPx()

            // Outer phosphor bloom
            drawCircle(
                color = baseTint.copy(alpha = (0.22f + 0.55f * chaseGlow) * alpha),
                radius = bulbRadius * (1.7f + 0.6f * chaseGlow),
                center = Offset(lx, ly),
            )
            // Crisp diode core
            drawCircle(
                color = if (chaseGlow > 0.65f) {
                    Color.White.copy(
                        alpha = 0.95f * alpha,
                    )
                } else {
                    baseTint.copy(alpha = 0.95f * alpha)
                },
                radius = bulbRadius,
                center = Offset(lx, ly),
            )
        }
    }
}

private fun DrawScope.drawTargetLockBrackets(
    center: Offset,
    halfWidth: Float,
    halfHeight: Float,
    alpha: Float,
    pulse: Float,
) {
    val bracketLen = 11.dp.toPx()
    val stroke = 1.6.dp.toPx()
    val tint = FieldTerminalColors.AmberPhosphor.copy(alpha = (0.55f + 0.35f * pulse) * alpha)

    val left = center.x - halfWidth
    val right = center.x + halfWidth
    val top = center.y - halfHeight
    val bottom = center.y + halfHeight

    // Top-left
    drawLine(tint, Offset(left, top), Offset(left + bracketLen, top), stroke)
    drawLine(tint, Offset(left, top), Offset(left, top + bracketLen), stroke)
    // Top-right
    drawLine(tint, Offset(right, top), Offset(right - bracketLen, top), stroke)
    drawLine(tint, Offset(right, top), Offset(right, top + bracketLen), stroke)
    // Bottom-left
    drawLine(tint, Offset(left, bottom), Offset(left + bracketLen, bottom), stroke)
    drawLine(tint, Offset(left, bottom), Offset(left, bottom - bracketLen), stroke)
    // Bottom-right
    drawLine(tint, Offset(right, bottom), Offset(right - bracketLen, bottom), stroke)
    drawLine(tint, Offset(right, bottom), Offset(right, bottom - bracketLen), stroke)
}
