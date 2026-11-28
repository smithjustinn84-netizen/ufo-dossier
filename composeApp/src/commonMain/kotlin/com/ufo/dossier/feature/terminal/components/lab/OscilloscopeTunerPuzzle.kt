package com.ufo.dossier.feature.terminal.components.lab

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.shader.crtOscilloscopeEffect
import com.ufo.dossier.core.designsystem.shader.supportsRuntimeShaders
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.LocalCrtEffectsEnabled
import com.ufo.dossier.domain.model.BenchPuzzleSpec
import com.ufo.dossier.domain.puzzle.LabPuzzleLogic
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
internal fun OscilloscopeTunerPuzzle(
    id: String,
    puzzle: BenchPuzzleSpec,
    onSolve: () -> Unit,
    onTokenTick: () -> Unit,
    onGeigerCue: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val useRuntimeShaders = remember { supportsRuntimeShaders() } && LocalCrtEffectsEnabled.current
    val shaderTimeSec = rememberShaderTimeState(key = id, enabled = useRuntimeShaders)

    val targetFreq = puzzle.targetPrimary
    val targetGain = puzzle.targetSecondary
    val targetPhase = puzzle.targetTertiary
    val harmonicOrder = puzzle.harmonicOrder.coerceIn(2, 3)
    val driftRate = puzzle.driftRate
    val holdSec = puzzle.lockHoldSeconds.coerceAtLeast(1.0f)

    var freq by rememberSaveable(id) { mutableFloatStateOf(0.20f) }
    var gain by rememberSaveable(id) { mutableFloatStateOf(0.22f) }
    var phase by rememberSaveable(id) { mutableFloatStateOf(0.15f) }
    var phaseAnim by remember(id) { mutableFloatStateOf(0f) }
    var driftClock by remember(id) { mutableFloatStateOf(0f) }
    var lockCharge by remember(id) { mutableFloatStateOf(0f) }
    var lockLatched by rememberSaveable(id) { mutableStateOf(false) }

    val eval = LabPuzzleLogic.evaluateOscilloscope(
        freq = freq,
        gain = gain,
        phase = phase,
        targetFreq = targetFreq,
        targetGain = targetGain,
        targetPhase = targetPhase,
        difficulty = puzzle.difficulty,
    )

    val currentOnTokenTick by rememberUpdatedState(onTokenTick)

    // Continuous waveform animation, RF interference drift, and Lock-Hold capacitor integration
    LaunchedEffect(id, lockLatched) {
        if (lockLatched) return@LaunchedEffect
        val stepMs = 40L
        val dt = stepMs / 1000f
        var tickAccumulator = 0f
        while (true) {
            delay(stepMs)
            phaseAnim += 0.13f
            driftClock += dt

            // Active RF interference gently nudges carrier frequency & phase so player must track lock
            if (driftRate > 0f && !lockLatched) {
                val freqNudge = sin(driftClock * 1.35).toFloat() * driftRate * dt
                val phaseNudge = sin(driftClock * 0.92 + 1.4).toFloat() * (driftRate * 0.85f) * dt
                freq = (freq + freqNudge).coerceIn(0.02f, 0.98f)
                phase = (phase + phaseNudge).coerceIn(0.02f, 0.98f)
            }

            val liveEval = LabPuzzleLogic.evaluateOscilloscope(
                freq = freq,
                gain = gain,
                phase = phase,
                targetFreq = targetFreq,
                targetGain = targetGain,
                targetPhase = targetPhase,
                difficulty = puzzle.difficulty,
            )

            if (liveEval.allLocked) {
                val nextCharge = (lockCharge + dt / holdSec).coerceIn(0f, 1f)
                lockCharge = nextCharge
                tickAccumulator += dt
                if (tickAccumulator >= 0.24f) {
                    tickAccumulator = 0f
                    currentOnTokenTick()
                }
                if (nextCharge >= 1f) {
                    lockLatched = true
                    break
                }
            } else if (lockCharge > 0f) {
                lockCharge = (lockCharge - dt * 0.85f).coerceAtLeast(0f)
                tickAccumulator = 0f
            }
        }
    }

    val lockFlash = remember(id) { Animatable(0f) }
    val currentOnGeigerCue by rememberUpdatedState(onGeigerCue)
    LaunchedEffect(lockLatched) {
        if (lockLatched) {
            currentOnGeigerCue()
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
            lockFlash.snapTo(0.32f)
            lockFlash.animateTo(0f, animationSpec = tween(460))
        }
    }

    val effectiveLocked = lockLatched || eval.allLocked
    val refPath = remember { Path() }
    val livePath = remember { Path() }

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(168.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF0A110D))
                .border(
                    1.5.dp,
                    when {
                        lockLatched -> FieldTerminalColors.NominalPhosphor
                        eval.allLocked -> FieldTerminalColors.SkepticalTeal
                        else -> FieldTerminalColors.AmberPhosphorMuted
                    },
                    RoundedCornerShape(4.dp),
                )
                .drawWithContent {
                    drawContent()
                    val alpha = lockFlash.value
                    if (alpha > 0.005f) {
                        drawRect(FieldTerminalColors.NominalPhosphor.copy(alpha = alpha))
                    }
                },
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .crtOscilloscopeEffect(
                        lockScoreProvider = { if (lockLatched) 1f else eval.lockScore },
                        isLocked = effectiveLocked,
                        timeSecProvider = { shaderTimeSec.floatValue },
                        enabled = useRuntimeShaders,
                    )
                    .background(Color(0xFF0A110D)),
            ) {
                val w = size.width
                val h = size.height
                val midY = h / 2f
                val ampScale = h * 0.44f

                val gridColor = Color(0xFF1A2D22)
                for (i in 1..7) {
                    val x = w * (i / 8f)
                    drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                }
                for (j in 1..3) {
                    val y = h * (j / 4f)
                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                }
                // Center axis line
                drawLine(Color(0xFF284635), Offset(0f, midY), Offset(w, midY), strokeWidth = 1.4f)

                // Reference harmonic wave (amber)
                refPath.rewind()
                for (px in 0..w.toInt() step 4) {
                    val t = px / w
                    val sample = LabPuzzleLogic.sampleHarmonicWave(
                        t = t,
                        freq = targetFreq,
                        gain = targetGain,
                        phase = targetPhase,
                        harmonicOrder = harmonicOrder,
                        animPhase = phaseAnim,
                    )
                    val y = midY + sample * ampScale
                    if (px == 0) refPath.moveTo(px.toFloat(), y) else refPath.lineTo(px.toFloat(), y)
                }
                drawPath(
                    path = refPath,
                    color = FieldTerminalColors.AmberPhosphor.copy(alpha = 0.50f),
                    style = Stroke(width = 3.2f, cap = StrokeCap.Round),
                )

                // Live player harmonic wave
                livePath.rewind()
                val noise = if (lockLatched) 0f else (1f - eval.lockScore) * 10f
                for (px in 0..w.toInt() step 3) {
                    val t = px / w
                    val sample = LabPuzzleLogic.sampleHarmonicWave(
                        t = t,
                        freq = freq,
                        gain = gain,
                        phase = phase,
                        harmonicOrder = harmonicOrder,
                        animPhase = phaseAnim,
                    )
                    val jitter = sin((px * 0.85f + phaseAnim * 4.5f).toDouble()).toFloat() * noise
                    val y = midY + sample * ampScale + jitter
                    if (px == 0) livePath.moveTo(px.toFloat(), y) else livePath.lineTo(px.toFloat(), y)
                }
                val liveColor = when {
                    lockLatched -> FieldTerminalColors.NominalPhosphor
                    eval.allLocked -> FieldTerminalColors.NominalPhosphor.copy(alpha = 0.9f)
                    else -> FieldTerminalColors.SkepticalTeal
                }
                drawPath(
                    path = livePath,
                    color = liveColor.copy(alpha = 0.24f),
                    style = Stroke(width = 10f, cap = StrokeCap.Round),
                )
                drawPath(
                    path = livePath,
                    color = liveColor,
                    style = Stroke(width = 3.5f, cap = StrokeCap.Round),
                )
            }
            if (!useRuntimeShaders) {
                CrtScanlineOverlay(
                    modifier = Modifier.fillMaxSize(),
                    lineAlpha = 0.10f,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = when {
                        lockLatched -> "CARRIER LOCKED ✓"
                        eval.allLocked -> "HOLDING LOCK..."
                        else -> "MATCH ${(eval.lockScore * 100).roundToInt()}%"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        lockLatched || eval.allLocked -> FieldTerminalColors.NominalPhosphor
                        else -> FieldTerminalColors.AmberPhosphor
                    },
                    modifier = Modifier
                        .background(Color(0xBB000000), RoundedCornerShape(2.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                )
                Text(
                    text = if (driftRate > 0f) "RF DRIFT ACTIVE · H$harmonicOrder" else "HARMONIC H$harmonicOrder",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (driftRate >
                        0.02f
                    ) {
                        FieldTerminalColors.RedactedCrimson
                    } else {
                        FieldTerminalColors.TerminalTextMuted
                    },
                    modifier = Modifier
                        .background(Color(0xBB000000), RoundedCornerShape(2.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                )
            }
        }

        LockHoldProgressBar(
            label = if (lockLatched) "SIGNAL CAPACITOR CHARGED" else "HOLD ALL 3 AXES IN BAND (${holdSec}s)",
            progressProvider = { if (lockLatched) 1f else lockCharge },
            isComplete = lockLatched,
            activeColor = if (eval.allLocked) {
                FieldTerminalColors.NominalPhosphor
            } else {
                FieldTerminalColors.SkepticalTeal
            },
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            PrecisionSliderRow(
                label = "CARRIER FREQ",
                valueText = "${(100 + freq * 420).roundToInt()} kHz",
                value = freq,
                onValueChange = { if (!lockLatched) freq = it },
                accentColor = FieldTerminalColors.AmberPhosphor,
                stepDelta = 0.014f,
                isLocked = lockLatched || eval.freqLocked,
                onStepTap = onTokenTick,
            )
            PrecisionSliderRow(
                label = "SIGNAL GAIN",
                valueText = "${(gain * 100).roundToInt()}%",
                value = gain,
                onValueChange = { if (!lockLatched) gain = it },
                accentColor = FieldTerminalColors.SkepticalTeal,
                stepDelta = 0.015f,
                isLocked = lockLatched || eval.gainLocked,
                onStepTap = onTokenTick,
            )
            PrecisionSliderRow(
                label = "HARMONIC PHASE",
                valueText = "${(phase * 360).roundToInt()}°",
                value = phase,
                onValueChange = { if (!lockLatched) phase = it },
                accentColor = FieldTerminalColors.CategoryWho,
                stepDelta = 0.016f,
                isLocked = lockLatched || eval.phaseLocked,
                onStepTap = onTokenTick,
            )
        }

        LabUnlockButton(
            enabled = lockLatched,
            activeText = "REVEAL TELEMETRY READOUT",
            lockedText = "HOLD ALL 3 HARMONIC AXES TO LOCK",
            onClick = onSolve,
        )
    }
}
