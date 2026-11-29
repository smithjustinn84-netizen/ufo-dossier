package com.ufo.dossier.feature.terminal.components.lab

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.ui.FloatListSaver
import com.ufo.dossier.domain.model.BenchPuzzleSpec
import com.ufo.dossier.domain.model.RadarBlipSpec
import com.ufo.dossier.domain.model.RadarStationSpec
import com.ufo.dossier.domain.model.RadarTriangulationSpec
import com.ufo.dossier.domain.puzzle.LabPuzzleLogic
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val FALLBACK_RADAR = RadarTriangulationSpec(
    stations = listOf(
        RadarStationSpec("STN-A", 0.16f, 0.24f),
        RadarStationSpec("STN-B", 0.84f, 0.28f),
        RadarStationSpec("STN-C", 0.50f, 0.88f),
    ),
    blips = listOf(
        RadarBlipSpec(0.62f, 0.44f, isTarget = true, stage = 0, label = "BOGEY-1"),
        RadarBlipSpec(0.34f, 0.50f, isTarget = false, stage = -1, label = "CIV-AIR"),
        RadarBlipSpec(0.54f, 0.68f, isTarget = false, stage = -1, label = "CHAFF"),
    ),
    stages = 1,
    bearingToleranceDeg = 8.5f,
)

@Composable
internal fun RadarTriangulatorPuzzle(
    id: String,
    puzzle: BenchPuzzleSpec,
    onSolve: () -> Unit,
    onTokenTick: () -> Unit,
    onGeigerCue: () -> Unit,
    onErrorCue: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val spec = puzzle.radar ?: FALLBACK_RADAR
    val totalStages = spec.stages.coerceAtLeast(1)
    val holdSec = puzzle.lockHoldSeconds.coerceAtLeast(1.1f)

    var activeStage by rememberSaveable(id) { mutableIntStateOf(0) }
    var bearings by rememberSaveable(id, stateSaver = FloatListSaver) {
        mutableStateOf(
            List(spec.stations.size) { idx ->
                when (idx) {
                    0 -> 125f
                    1 -> 235f
                    else -> 25f
                }
            },
        )
    }
    var sweepDeg by remember(id) { mutableFloatStateOf(0f) }
    var lockCharge by remember(id) { mutableFloatStateOf(0f) }
    var allStagesComplete by rememberSaveable(id) { mutableStateOf(false) }
    val lastFalseDecoyRef = remember(id) { arrayOfNulls<String>(1) }
    val currentOnTokenTick by rememberUpdatedState(onTokenTick)

    val eval = LabPuzzleLogic.evaluateRadarTriangulation(
        bearingsDeg = bearings,
        spec = spec,
        activeStage = activeStage,
    )

    // Notify on decoy false lock
    SideEffect {
        val decoy = eval.falseLockDecoyLabel
        if (decoy != lastFalseDecoyRef[0]) {
            if (decoy != null) {
                onErrorCue()
                haptic.performHapticFeedback(HapticFeedbackType.Reject)
            }
            lastFalseDecoyRef[0] = decoy
        }
    }

    val stageFlash = remember(id) { Animatable(0f) }
    val currentOnGeigerCue by rememberUpdatedState(onGeigerCue)
    LaunchedEffect(activeStage, allStagesComplete) {
        if (activeStage > 0 || allStagesComplete) {
            currentOnGeigerCue()
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
            stageFlash.snapTo(0.30f)
            stageFlash.animateTo(0f, animationSpec = tween(420))
        }
    }

    // Continuous PPI radar sweep rotation and triangulation lock integration. Previews and
    // screenshot tests capture one frame, so the sweep stays parked at 0° there.
    val isInspectionMode = LocalInspectionMode.current
    LaunchedEffect(id, activeStage, allStagesComplete) {
        if (allStagesComplete || isInspectionMode) return@LaunchedEffect
        val stepMs = 40L
        val dt = stepMs / 1000f
        val degPerSec = 360f / spec.sweepPeriodSec.coerceAtLeast(2.2f)
        var tickAccum = 0f
        while (true) {
            delay(stepMs)
            sweepDeg = (sweepDeg + degPerSec * dt) % 360f

            val live = LabPuzzleLogic.evaluateRadarTriangulation(
                bearingsDeg = bearings,
                spec = spec,
                activeStage = activeStage,
            )
            if (live.isTargetLocked) {
                val next = (lockCharge + dt / holdSec).coerceIn(0f, 1f)
                lockCharge = next
                tickAccum += dt
                if (tickAccum >= 0.24f) {
                    tickAccum = 0f
                    currentOnTokenTick()
                }
                if (next >= 1f) {
                    if (activeStage + 1 < totalStages) {
                        activeStage += 1
                        lockCharge = 0f
                    } else {
                        allStagesComplete = true
                        break
                    }
                }
            } else if (lockCharge > 0f) {
                lockCharge = (lockCharge - dt * 0.9f).coerceAtLeast(0f)
                tickAccum = 0f
            }
        }
    }

    val stationColors = listOf(
        FieldTerminalColors.AmberPhosphor,
        FieldTerminalColors.SkepticalTeal,
        FieldTerminalColors.CategoryWho,
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Station Target Range Telemetry Strip
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = FieldTerminalColors.MatteCharcoal,
            shape = RoundedCornerShape(3.dp),
            border = BorderStroke(1.dp, FieldTerminalColors.TerminalBorder),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (totalStages > 1) "VECTOR ${activeStage + 1}/$totalStages RANGES:" else "TARGET RANGES:",
                    style = MaterialTheme.typography.labelSmall,
                    color = FieldTerminalColors.TerminalTextMuted,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    spec.stations.forEachIndexed { idx, st ->
                        val km = eval.targetRangesKm.getOrElse(idx) { 0 }
                        Text(
                            text = "${st.label} ${km}km",
                            style = MaterialTheme.typography.labelSmall,
                            color = stationColors.getOrElse(idx) { FieldTerminalColors.AmberPhosphor },
                        )
                    }
                }
            }
        }

        // Circular CRT PPI Radar Scope Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(206.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF07110B))
                .border(
                    1.5.dp,
                    when {
                        allStagesComplete -> FieldTerminalColors.NominalPhosphor
                        eval.falseLockDecoyLabel != null -> FieldTerminalColors.RedactedCrimson
                        eval.isTargetLocked -> FieldTerminalColors.SkepticalTeal
                        else -> FieldTerminalColors.AmberPhosphorMuted
                    },
                    RoundedCornerShape(4.dp),
                )
                .drawWithContent {
                    drawContent()
                    val alpha = stageFlash.value
                    if (alpha > 0.005f) {
                        drawRect(FieldTerminalColors.NominalPhosphor.copy(alpha = alpha))
                    }
                },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val scopeSize = size.minDimension * 0.92f
                        val scopeLeft = (size.width - scopeSize) / 2f
                        val scopeTop = (size.height - scopeSize) / 2f
                        val scopeCenter = Offset(size.width / 2f, size.height / 2f)
                        val scopeRadius = scopeSize / 2f
                        val sweepBrush = Brush.radialGradient(
                            colors = listOf(
                                FieldTerminalColors.NominalPhosphor.copy(alpha = 0.24f),
                                FieldTerminalColors.NominalPhosphor.copy(alpha = 0.04f),
                            ),
                            center = scopeCenter,
                            radius = scopeRadius.coerceAtLeast(1f),
                        )
                        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))

                        onDrawBehind {
                            fun toPx(nx: Float, ny: Float): Offset = Offset(
                                x = scopeLeft + nx * scopeSize,
                                y = scopeTop + ny * scopeSize,
                            )

                            // Concentric PPI range rings & crosshairs
                            val gridCol = Color(0xFF1A3A27)
                            drawCircle(
                                gridCol,
                                radius = scopeRadius,
                                center = scopeCenter,
                                style = Stroke(width = 1.6f),
                            )
                            drawCircle(
                                gridCol,
                                radius = scopeRadius * 0.66f,
                                center = scopeCenter,
                                style = Stroke(width = 1f),
                            )
                            drawCircle(
                                gridCol,
                                radius = scopeRadius * 0.33f,
                                center = scopeCenter,
                                style = Stroke(width = 1f),
                            )
                            drawLine(
                                gridCol,
                                Offset(scopeCenter.x - scopeRadius, scopeCenter.y),
                                Offset(scopeCenter.x + scopeRadius, scopeCenter.y),
                                1f,
                            )
                            drawLine(
                                gridCol,
                                Offset(scopeCenter.x, scopeCenter.y - scopeRadius),
                                Offset(scopeCenter.x, scopeCenter.y + scopeRadius),
                                1f,
                            )

                            // Rotating radar phosphor sweep beam & trail wedge
                            val sweepStartCanvasDeg = sweepDeg - 90f // Canvas 0° is East, compass 0° is North
                            drawArc(
                                brush = sweepBrush,
                                startAngle = sweepStartCanvasDeg - 38f,
                                sweepAngle = 38f,
                                useCenter = true,
                                topLeft = Offset(scopeCenter.x - scopeRadius, scopeCenter.y - scopeRadius),
                                size = Size(scopeRadius * 2f, scopeRadius * 2f),
                            )
                            val sweepRad = (sweepDeg * PI / 180.0)
                            val sweepTip = Offset(
                                x = scopeCenter.x + (sin(sweepRad) * scopeRadius).toFloat(),
                                y = scopeCenter.y - (cos(sweepRad) * scopeRadius).toFloat(),
                            )
                            drawLine(
                                color = FieldTerminalColors.NominalPhosphor.copy(alpha = 0.72f),
                                start = scopeCenter,
                                end = sweepTip,
                                strokeWidth = 2.dp.toPx(),
                            )

                            // If Stage 2 is active, draw a faint dashed 90° jump vector from Stage 1's locked target
                            if (activeStage > 0) {
                                val prevTarget = spec.blips.firstOrNull { it.isTarget && it.stage == activeStage - 1 }
                                val curTarget = spec.blips.firstOrNull { it.isTarget && it.stage == activeStage }
                                if (prevTarget != null && curTarget != null) {
                                    val p1 = toPx(prevTarget.x, prevTarget.y)
                                    drawCircle(
                                        color = FieldTerminalColors.NominalPhosphor.copy(alpha = 0.55f),
                                        radius = 6.dp.toPx(),
                                        center = p1,
                                        style = Stroke(width = 1.5.dp.toPx()),
                                    )
                                }
                            }

                            // Draw active blips with realistic sweep afterglow fade
                            val visibleBlips = spec.blips.filter { blip ->
                                blip.stage < 0 || blip.stage == activeStage
                            }
                            visibleBlips.forEach { blip ->
                                val pos = toPx(blip.x, blip.y)
                                val blipAngleFromCenter = LabPuzzleLogic.bearingDegrees(0.5f, 0.5f, blip.x, blip.y)
                                val ageDeg = ((sweepDeg - blipAngleFromCenter) % 360f + 360f) % 360f
                                val afterglow = if (allStagesComplete && blip.isTarget) {
                                    1f
                                } else {
                                    (1f - (ageDeg / 210f)).coerceIn(0.14f, 1f)
                                }

                                val blipColor = when {
                                    allStagesComplete && blip.isTarget -> FieldTerminalColors.NominalPhosphor
                                    eval.isTargetLocked && blip.isTarget -> FieldTerminalColors.NominalPhosphor
                                    else -> FieldTerminalColors.AmberPhosphor
                                }
                                // Outer phosphor halo
                                drawCircle(
                                    color = blipColor.copy(alpha = afterglow * 0.30f),
                                    radius = (9.dp.toPx() + afterglow * 5.dp.toPx()),
                                    center = pos,
                                )
                                drawCircle(
                                    color = blipColor.copy(alpha = afterglow),
                                    radius = 4.5.dp.toPx(),
                                    center = pos,
                                )
                            }

                            // Draw the 3 Perimeter Stations, their Bearing Rays, and calibrated Target Range Ticks along each ray
                            spec.stations.forEachIndexed { idx, st ->
                                val stPos = toPx(st.x, st.y)
                                val deg = bearings.getOrElse(idx) { 0f }
                                val rad = deg * PI / 180.0
                                val dirX = sin(rad).toFloat()
                                val dirY = -cos(rad).toFloat()
                                val rayLen = scopeSize * 1.05f
                                val rayEnd = Offset(stPos.x + dirX * rayLen, stPos.y + dirY * rayLen)

                                val baseColor = stationColors.getOrElse(idx) { FieldTerminalColors.AmberPhosphor }
                                val rayColor = if (allStagesComplete) FieldTerminalColors.NominalPhosphor else baseColor

                                // Dotted bearing ray
                                drawLine(
                                    color = rayColor.copy(alpha = 0.72f),
                                    start = stPos,
                                    end = rayEnd,
                                    strokeWidth = 1.8.dp.toPx(),
                                    pathEffect = dashEffect,
                                )

                                // Target Range Tick perpendicularly crossing this ray at exact targetRangeKm!
                                val targetRangeNorm = eval.targetRangesKm.getOrElse(idx) { 0 } / 120f
                                val tickDistPx = targetRangeNorm * scopeSize
                                val tickCenter = Offset(stPos.x + dirX * tickDistPx, stPos.y + dirY * tickDistPx)
                                val perpX = -dirY
                                val perpY = dirX
                                val tickHalf = 7.dp.toPx()
                                drawLine(
                                    color = rayColor,
                                    start = Offset(tickCenter.x - perpX * tickHalf, tickCenter.y - perpY * tickHalf),
                                    end = Offset(tickCenter.x + perpX * tickHalf, tickCenter.y + perpY * tickHalf),
                                    strokeWidth = 2.4.dp.toPx(),
                                )
                                drawCircle(
                                    color = rayColor.copy(alpha = 0.85f),
                                    radius = 3.dp.toPx(),
                                    center = tickCenter,
                                )

                                // Station transmitter node
                                drawCircle(
                                    color = Color(0xFF07110B),
                                    radius = 6.dp.toPx(),
                                    center = stPos,
                                )
                                drawCircle(
                                    color = rayColor,
                                    radius = 6.dp.toPx(),
                                    center = stPos,
                                    style = Stroke(width = 2.dp.toPx()),
                                )
                            }
                        }
                    },
            )
            CrtScanlineOverlay(modifier = Modifier.fillMaxSize(), lineAlpha = 0.08f)

            // Corner status overlay
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = when {
                        allStagesComplete -> "VECTOR TRIANGULATED ✓"
                        eval.falseLockDecoyLabel != null -> "FALSE LOCK: ${eval.falseLockDecoyLabel}!"
                        eval.isTargetLocked -> "CONVERGENCE LOCKED..."
                        else -> "CONVERGENCE ${(eval.convergenceScore * 100).roundToInt()}%"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        allStagesComplete || eval.isTargetLocked -> FieldTerminalColors.NominalPhosphor
                        eval.falseLockDecoyLabel != null -> FieldTerminalColors.RedactedCrimson
                        else -> FieldTerminalColors.AmberPhosphor
                    },
                    modifier = Modifier
                        .background(Color(0xCC000000), RoundedCornerShape(2.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                )
                Text(
                    text = "TICK = RANGE MATCH",
                    style = MaterialTheme.typography.labelSmall,
                    color = FieldTerminalColors.TerminalTextMuted,
                    modifier = Modifier
                        .background(Color(0xCC000000), RoundedCornerShape(2.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                )
            }
        }

        LockHoldProgressBar(
            label = when {
                allStagesComplete -> "ALL RADAR VECTORS LOCKED"
                totalStages > 1 -> "STAGE ${activeStage + 1}/$totalStages — ALIGN ALL 3 RANGE TICKS ON UAP BLIP"
                else -> "ALIGN ALL 3 RANGE TICKS ON THE ANOMALOUS BLIP"
            },
            progressProvider = { if (allStagesComplete) 1f else lockCharge },
            isComplete = allStagesComplete,
            activeColor = if (eval.isTargetLocked) {
                FieldTerminalColors.NominalPhosphor
            } else {
                FieldTerminalColors.SkepticalTeal
            },
        )

        // 3 Station Azimuth Bearing Controls
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            spec.stations.forEachIndexed { idx, st ->
                val deg = bearings.getOrElse(idx) { 0f }
                val color = stationColors.getOrElse(idx) { FieldTerminalColors.AmberPhosphor }
                PrecisionSliderRow(
                    label = "${st.label} AZIMUTH",
                    valueText = "${deg.roundToInt().toString().padStart(3, '0')}°",
                    value = deg,
                    onValueChange = { nextDeg ->
                        if (!allStagesComplete) {
                            bearings = bearings.toMutableList().also { it[idx] = nextDeg.coerceIn(0f, 359f) }
                        }
                    },
                    valueRange = 0f..359f,
                    stepDelta = 2f,
                    accentColor = color,
                    onStepTap = onTokenTick,
                )
            }
        }

        LabUnlockButton(
            enabled = allStagesComplete,
            activeText = "DECLASSIFY RADAR TELEMETRY",
            lockedText = if (totalStages > 1) {
                "LOCK VECTOR ${activeStage + 1}/$totalStages TO DECLASSIFY"
            } else {
                "CONVERGE ALL 3 STATION RAYS ON TARGET"
            },
            onClick = onSolve,
        )
    }
}
