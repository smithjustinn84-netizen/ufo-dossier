package com.ufo.dossier.feature.start.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.shader.crtScanlineShaderOverlay
import com.ufo.dossier.core.designsystem.shader.supportsRuntimeShaders
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.LocalCrtEffectsEnabled
import kotlin.math.PI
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

internal data class RadarBlipSpec(val angleDeg: Float, val radiusFraction: Float, val isPrimary: Boolean)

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

internal val RadarBlips = listOf(
    RadarBlipSpec(angleDeg = -42f, radiusFraction = 0.68f, isPrimary = true),
    RadarBlipSpec(angleDeg = 138f, radiusFraction = 0.52f, isPrimary = false),
    RadarBlipSpec(angleDeg = 224f, radiusFraction = 0.78f, isPrimary = false),
)

internal val AzimuthTickDegrees = intArrayOf(45, 135, 225, 315)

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
