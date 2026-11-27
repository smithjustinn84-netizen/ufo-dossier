package com.ufo.dossier.feature.terminal.components.lab

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.assets.DossierAssetRegistry
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.shader.filmGateDefocusEffect
import com.ufo.dossier.core.designsystem.shader.supportsRuntimeShaders
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.BenchPuzzleSpec
import com.ufo.dossier.domain.puzzle.LabPuzzleLogic
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
internal fun FrameScrubberPuzzle(
    id: String,
    title: String,
    assetKey: String,
    puzzle: BenchPuzzleSpec,
    onSolved: () -> Unit,
    onTokenTick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val useRuntimeShaders = remember { supportsRuntimeShaders() }
    val shaderTimeSec = rememberShaderTimeState(key = id, enabled = useRuntimeShaders)

    val targetFrame = puzzle.targetFrame
    val totalFrames = puzzle.totalFrames.coerceAtLeast(16)
    val targetContrast = puzzle.targetSecondary
    val targetFocus = puzzle.targetTertiary
    val phantomFrames = puzzle.phantomFrames
    val driftRate = puzzle.driftRate
    val holdSec = puzzle.lockHoldSeconds.coerceAtLeast(1.0f)

    var frame by rememberSaveable(id) { mutableIntStateOf(1) }
    var focus by rememberSaveable(id) { mutableFloatStateOf(0.24f) }
    var contrast by rememberSaveable(id) { mutableFloatStateOf(0.28f) }
    var driftClock by remember(id) { mutableFloatStateOf(0f) }
    var lockCharge by remember(id) { mutableFloatStateOf(0f) }
    var lockLatched by rememberSaveable(id) { mutableStateOf(false) }

    val eval = LabPuzzleLogic.evaluateFrameScrubber(
        frame = frame,
        focus = focus,
        contrast = contrast,
        targetFrame = targetFrame,
        targetFocus = targetFocus,
        targetContrast = targetContrast,
        phantomFrames = phantomFrames,
        difficulty = puzzle.difficulty,
    )

    val currentOnTokenTick by rememberUpdatedState(onTokenTick)

    LaunchedEffect(id, lockLatched) {
        if (lockLatched) return@LaunchedEffect
        val stepMs = 40L
        val dt = stepMs / 1000f
        var tickAccum = 0f
        while (true) {
            delay(stepMs)
            driftClock += dt
            if (driftRate > 0f && !lockLatched) {
                val focusDrift = sin(driftClock * 1.15).toFloat() * driftRate * dt
                focus = (focus + focusDrift).coerceIn(0.02f, 0.98f)
            }
            val live = LabPuzzleLogic.evaluateFrameScrubber(
                frame = frame,
                focus = focus,
                contrast = contrast,
                targetFrame = targetFrame,
                targetFocus = targetFocus,
                targetContrast = targetContrast,
                phantomFrames = phantomFrames,
                difficulty = puzzle.difficulty,
            )
            if (live.isLocked) {
                val next = (lockCharge + dt / holdSec).coerceIn(0f, 1f)
                lockCharge = next
                tickAccum += dt
                if (tickAccum >= 0.25f) {
                    tickAccum = 0f
                    currentOnTokenTick()
                }
                if (next >= 1f) {
                    lockLatched = true
                    break
                }
            } else if (lockCharge > 0f) {
                lockCharge = (lockCharge - dt * 0.9f).coerceAtLeast(0f)
                tickAccum = 0f
            }
        }
    }

    val focusFlash = remember(id) { Animatable(0f) }
    LaunchedEffect(lockLatched) {
        if (lockLatched) {
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
            focusFlash.snapTo(0.30f)
            focusFlash.animateTo(0f, animationSpec = tween(420))
        }
    }

    val effectiveClarity = if (lockLatched) 1f else eval.clarity
    val legacyColorFilter = remember(contrast, effectiveClarity, useRuntimeShaders) {
        if (useRuntimeShaders) {
            null
        } else {
            val scale = 0.65f + effectiveClarity * 0.7f
            val matrix = ColorMatrix(
                floatArrayOf(
                    scale, 0f, 0f, 0f, (contrast - 0.5f) * 55f,
                    0f, scale, 0f, 0f, (contrast - 0.5f) * 55f,
                    0f, 0f, scale, 0f, (contrast - 0.5f) * 55f,
                    0f, 0f, 0f, 1f, 0f,
                ),
            )
            ColorFilter.colorMatrix(matrix)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Black)
                .border(
                    1.5.dp,
                    when {
                        lockLatched -> FieldTerminalColors.NominalPhosphor
                        eval.isLocked -> FieldTerminalColors.SkepticalTeal
                        else -> FieldTerminalColors.AmberPhosphorMuted
                    },
                    RoundedCornerShape(4.dp),
                )
                .drawWithContent {
                    drawContent()
                    val alpha = focusFlash.value
                    if (alpha > 0.005f) {
                        drawRect(FieldTerminalColors.NominalPhosphor.copy(alpha = alpha))
                    }
                },
        ) {
            Image(
                painter = painterResource(DossierAssetRegistry.resolveArtifact(assetKey)),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                colorFilter = legacyColorFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .filmGateDefocusEffect(
                        clarityProvider = { effectiveClarity },
                        contrastProvider = { 0.55f + contrast * 1.25f },
                        frameIndex = frame,
                        timeSecProvider = { shaderTimeSec.floatValue },
                        enabled = useRuntimeShaders,
                    ),
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val sprocketColor = Color(0xCC0D100F)
                drawRect(sprocketColor, Offset.Zero, size.copy(width = 18.dp.toPx()))
                drawRect(sprocketColor, Offset(size.width - 18.dp.toPx(), 0f), size.copy(width = 18.dp.toPx()))
                for (i in 0..5) {
                    val y = 10.dp.toPx() + i * 28.dp.toPx()
                    drawRect(Color(0xFF2B312E), Offset(4.dp.toPx(), y), Size(10.dp.toPx(), 13.dp.toPx()))
                    drawRect(Color(0xFF2B312E), Offset(size.width - 14.dp.toPx(), y), Size(10.dp.toPx(), 13.dp.toPx()))
                }

                // Optical focus reticle
                val reticleRadius = (56.dp.toPx() - effectiveClarity * 30.dp.toPx()).coerceAtLeast(22.dp.toPx())
                val reticleColor = when {
                    lockLatched || eval.isLocked -> FieldTerminalColors.NominalPhosphor
                    eval.isOnPhantomPeak -> FieldTerminalColors.RedactedCrimson
                    else -> FieldTerminalColors.AmberPhosphor
                }
                drawCircle(
                    color = reticleColor,
                    radius = reticleRadius,
                    center = center,
                    style = Stroke(width = 2.dp.toPx()),
                )

                // Bottom micro edge-sharpness peaking histogram (16 bars across gate)
                val barCount = 16
                val usableW = size.width - 52.dp.toPx()
                val startX = 26.dp.toPx()
                val baseY = size.height - 8.dp.toPx()
                val barGap = usableW / barCount
                for (b in 0 until barCount) {
                    val wave = 0.55f + 0.45f * sin((b * 0.72f + frame * 0.6f).toDouble()).toFloat()
                    val hPx = (effectiveClarity * effectiveClarity * 22.dp.toPx() * wave).coerceAtLeast(3.dp.toPx())
                    val x = startX + b * barGap
                    drawRect(
                        color = reticleColor.copy(alpha = 0.78f),
                        topLeft = Offset(x, baseY - hPx),
                        size = Size((barGap * 0.58f).coerceAtLeast(2f), hPx),
                    )
                }
            }
            CrtScanlineOverlay(
                modifier = Modifier.fillMaxSize(),
                lineAlpha = 0.09f,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Frame badge deliberately stays amber until full optical lock (no single-axis spoiler!)
                Text(
                    text = "FRAME ${frame.toString().padStart(2, '0')}/$totalFrames",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (lockLatched) FieldTerminalColors.NominalPhosphor else FieldTerminalColors.AmberPhosphor,
                    modifier = Modifier
                        .background(Color(0xCC000000), RoundedCornerShape(2.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                )
                Text(
                    text = when {
                        lockLatched -> "OPTICAL LOCK ✓"
                        eval.isLocked -> "BURNING FRAME..."
                        eval.isOnPhantomPeak -> "GHOST PEAK (${(effectiveClarity * 100).roundToInt()}%)"
                        else -> "SHARPNESS ${(effectiveClarity * 100).roundToInt()}%"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        lockLatched || eval.isLocked -> FieldTerminalColors.NominalPhosphor
                        eval.isOnPhantomPeak -> FieldTerminalColors.RedactedCrimson
                        else -> FieldTerminalColors.AgedManila
                    },
                    modifier = Modifier
                        .background(Color(0xCC000000), RoundedCornerShape(2.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                )
            }
        }

        LockHoldProgressBar(
            label = if (lockLatched) {
                "FRAME ISOLATED & ARCHIVED"
            } else if (driftRate > 0f) {
                "HOLD >92% OPTICAL LOCK (THERMAL DRIFT ACTIVE)"
            } else {
                "HOLD >92% OPTICAL LOCK TO BURN PRINT"
            },
            progressProvider = { if (lockLatched) 1f else lockCharge },
            isComplete = lockLatched,
            activeColor = if (eval.isLocked) FieldTerminalColors.NominalPhosphor else FieldTerminalColors.AmberPhosphor,
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            PrecisionSliderRow(
                label = "FILM REEL FRAME",
                valueText = "${frame.toString().padStart(2, '0')} / $totalFrames",
                value = frame.toFloat(),
                onValueChange = {
                    if (!lockLatched) {
                        val next = it.roundToInt().coerceIn(1, totalFrames)
                        if (next != frame) {
                            frame = next
                            onTokenTick()
                        }
                    }
                },
                valueRange = 1f..totalFrames.toFloat(),
                stepDelta = 1f,
                steps = (totalFrames - 2).coerceAtLeast(0),
                accentColor = FieldTerminalColors.AmberPhosphor,
                onStepTap = {},
            )
            PrecisionSliderRow(
                label = "FOCAL PLANE",
                valueText = "${(focus * 100).roundToInt()}%",
                value = focus,
                onValueChange = { if (!lockLatched) focus = it },
                accentColor = FieldTerminalColors.SkepticalTeal,
                stepDelta = 0.015f,
                onStepTap = onTokenTick,
            )
            PrecisionSliderRow(
                label = "EXPOSURE / CONTRAST",
                valueText = "${(contrast * 100).roundToInt()}%",
                value = contrast,
                onValueChange = { if (!lockLatched) contrast = it },
                accentColor = FieldTerminalColors.CategoryWho,
                stepDelta = 0.015f,
                onStepTap = onTokenTick,
            )
        }

        LabUnlockButton(
            enabled = lockLatched,
            activeText = "ISOLATE FRAME & UNLOCK CLUES",
            lockedText = "FIND TRUE PEAK (>92%) & HOLD OPTICAL LOCK",
            onClick = onSolved,
        )
    }
}
