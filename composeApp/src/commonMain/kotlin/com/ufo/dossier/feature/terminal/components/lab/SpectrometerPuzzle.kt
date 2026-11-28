package com.ufo.dossier.feature.terminal.components.lab

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.ui.IntListSaver
import com.ufo.dossier.domain.model.BenchPuzzleSpec
import com.ufo.dossier.domain.model.SpectrometerSpec
import com.ufo.dossier.domain.puzzle.LabPuzzleLogic

private val FALLBACK_SPECTROMETER = SpectrometerSpec(
    channelLabels = listOf("CH-1", "CH-2", "CH-3", "CH-4", "CH-5"),
    targetLevels = listOf(3, 3, 5, 5, 3),
    coilEffects = listOf(
        listOf(1, 1, 0, 0, 0),
        listOf(0, 1, 1, 0, 0),
        listOf(0, 0, 1, 1, 0),
        listOf(0, 0, 0, 1, 1),
        listOf(1, 0, 1, 0, 1),
    ),
    solutionCoils = listOf(2, 1, 3, 2, 1),
    maxCoilStep = 3,
)

@Composable
internal fun SpectrometerPuzzle(
    id: String,
    puzzle: BenchPuzzleSpec,
    onSolve: () -> Unit,
    onTokenTick: () -> Unit,
    onGeigerCue: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val spec = puzzle.spectrometer ?: FALLBACK_SPECTROMETER
    val coilCount = spec.coilEffects.size

    var coilSteps by rememberSaveable(id, stateSaver = IntListSaver) { mutableStateOf(List(coilCount) { 0 }) }
    var activeCoilIdx by rememberSaveable(id) { mutableIntStateOf(0) }

    val eval = LabPuzzleLogic.evaluateSpectrometer(coilSteps, spec)

    val solveFlash = remember(id) { Animatable(0f) }
    val currentOnGeigerCue by rememberUpdatedState(onGeigerCue)
    LaunchedEffect(eval.isSolved) {
        if (eval.isSolved) {
            currentOnGeigerCue()
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
            solveFlash.snapTo(0.28f)
            solveFlash.animateTo(0f, animationSpec = tween(420))
        }
    }

    val highlightedEffects = spec.coilEffects.getOrNull(activeCoilIdx).orEmpty()

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        // Status strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (eval.isSolved) {
                    "ISOTOPE SPECTRUM LOCKED ✓"
                } else {
                    "RESIDUAL DELTA: ΣΔ = ${eval.totalResidualError}"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (eval.isSolved) FieldTerminalColors.NominalPhosphor else FieldTerminalColors.AmberPhosphor,
            )
            OutlinedButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                    onTokenTick()
                    coilSteps = List(coilCount) { 0 }
                },
                shape = RoundedCornerShape(3.dp),
                border = BorderStroke(1.dp, FieldTerminalColors.TerminalBorder),
                modifier = Modifier.height(28.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            ) {
                Text(
                    text = "ZERO COILS",
                    style = MaterialTheme.typography.labelSmall,
                    color = FieldTerminalColors.TerminalTextMuted,
                )
            }
        }

        // 5-Channel CRT Mass Spectrum Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF0A110D))
                .border(
                    1.5.dp,
                    if (eval.isSolved) FieldTerminalColors.NominalPhosphor else FieldTerminalColors.AmberPhosphorMuted,
                    RoundedCornerShape(4.dp),
                )
                .drawWithContent {
                    drawContent()
                    val alpha = solveFlash.value
                    if (alpha > 0.005f) {
                        drawRect(FieldTerminalColors.NominalPhosphor.copy(alpha = alpha))
                    }
                },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 4f))
                        onDrawBehind {
                            val w = size.width
                            val h = size.height
                            val topPad = 14.dp.toPx()
                            val bottomPad = 12.dp.toPx()
                            val chartH = (h - topPad - bottomPad).coerceAtLeast(10f)
                            val maxLevel = 9f
                            val chCount = spec.targetLevels.size.coerceAtLeast(1)
                            val colW = w / chCount

                            // Horizontal level grid lines (0..9)
                            for (lv in 0..9) {
                                val y = topPad + chartH * (1f - lv / maxLevel)
                                drawLine(
                                    color = if (lv % 3 == 0) Color(0xFF233B2D) else Color(0xFF14241B),
                                    start = Offset(0f, y),
                                    end = Offset(w, y),
                                    strokeWidth = if (lv % 3 == 0) 1.2f else 0.8f,
                                )
                            }

                            // Draw spectrum columns & target calibration gates
                            for (c in 0 until chCount) {
                                val colLeft = c * colW
                                val barPad = colW * 0.22f
                                val barW = (colW - barPad * 2f).coerceAtLeast(8f)
                                val barX = colLeft + barPad
                                val level = eval.channelLevels.getOrElse(c) { 0 }
                                val target = spec.targetLevels[c]
                                val delta = level - target
                                val couplingWeight = highlightedEffects.getOrElse(c) { 0 }

                                // Subtle vertical lane highlight for channels affected by active coil
                                if (couplingWeight != 0 && !eval.isSolved) {
                                    val laneTint = if (couplingWeight > 0) {
                                        FieldTerminalColors.SkepticalTeal.copy(alpha = 0.08f)
                                    } else {
                                        FieldTerminalColors.RedactedCrimson.copy(alpha = 0.10f)
                                    }
                                    drawRect(laneTint, Offset(colLeft + 2f, topPad), Size(colW - 4f, chartH))
                                }

                                // Live measured column
                                val barH = chartH * (level / maxLevel)
                                val barTop = topPad + chartH - barH
                                val barColor = when {
                                    delta == 0 -> FieldTerminalColors.NominalPhosphor
                                    delta > 0 -> FieldTerminalColors.RedactedCrimson
                                    else -> FieldTerminalColors.SkepticalTeal
                                }
                                if (barH > 1f) {
                                    drawRect(
                                        color = barColor.copy(alpha = 0.22f),
                                        topLeft = Offset(barX - 3f, barTop - 2f),
                                        size = Size(barW + 6f, barH + 2f),
                                    )
                                    drawRect(
                                        color = barColor,
                                        topLeft = Offset(barX, barTop),
                                        size = Size(barW, barH),
                                    )
                                }

                                // Amber target calibration gate line
                                val targetY = topPad + chartH * (1f - target / maxLevel)
                                val gateColor = if (delta ==
                                    0
                                ) {
                                    FieldTerminalColors.NominalPhosphor
                                } else {
                                    FieldTerminalColors.AmberPhosphor
                                }
                                drawLine(
                                    color = gateColor,
                                    start = Offset(barX - 6f, targetY),
                                    end = Offset(barX + barW + 6f, targetY),
                                    strokeWidth = 2.6.dp.toPx(),
                                    pathEffect = if (delta == 0) null else dashEffect,
                                )
                                // Gate end caps
                                drawLine(
                                    gateColor,
                                    Offset(barX - 6f, targetY - 4f),
                                    Offset(barX - 6f, targetY + 4f),
                                    2.dp.toPx(),
                                )
                                drawLine(
                                    gateColor,
                                    Offset(barX + barW + 6f, targetY - 4f),
                                    Offset(barX + barW + 6f, targetY + 4f),
                                    2.dp.toPx(),
                                )
                            }
                        }
                    },
            )
            CrtScanlineOverlay(modifier = Modifier.fillMaxSize(), lineAlpha = 0.09f)
        }

        // Per-channel numeric readouts aligned directly beneath the 5 bars
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            spec.channelLabels.forEachIndexed { idx, chLabel ->
                val cur = eval.channelLevels.getOrElse(idx) { 0 }
                val tgt = spec.targetLevels.getOrElse(idx) { 0 }
                val matched = cur == tgt
                val over = cur > tgt
                val coupling = highlightedEffects.getOrElse(idx) { 0 }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(3.dp))
                        .background(FieldTerminalColors.MatteCharcoal)
                        .border(
                            1.dp,
                            when {
                                matched -> FieldTerminalColors.NominalPhosphor.copy(alpha = 0.7f)
                                coupling != 0 -> FieldTerminalColors.AmberPhosphor.copy(alpha = 0.6f)
                                else -> FieldTerminalColors.TerminalBorder
                            },
                            RoundedCornerShape(3.dp),
                        )
                        .padding(vertical = 3.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = chLabel,
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        color = FieldTerminalColors.AgedManila,
                    )
                    Text(
                        text = "$cur / $tgt",
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        color = when {
                            matched -> FieldTerminalColors.NominalPhosphor
                            over -> FieldTerminalColors.RedactedCrimson
                            else -> FieldTerminalColors.SkepticalTeal
                        },
                    )
                }
            }
        }

        // Coupled Emitter Coils Control Rack
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            spec.coilEffects.forEachIndexed { coilIdx, effects ->
                val step = coilSteps[coilIdx]
                val coilName = spec.coilLabels.getOrElse(coilIdx) { "${coilIdx + 1}" }
                val isSelected = activeCoilIdx == coilIdx
                val hasNegative = effects.any { it < 0 }
                val accent = if (hasNegative) FieldTerminalColors.RedactedCrimson else FieldTerminalColors.AmberPhosphor
                val effectDesc = effects.mapIndexedNotNull { chIdx, w ->
                    if (w == 0) {
                        null
                    } else {
                        val sign = if (w > 0) "+$w" else "$w"
                        val tag = spec.channelLabels.getOrElse(chIdx) { "C${chIdx + 1}" }
                        "$tag($sign)"
                    }
                }.joinToString(" ")

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { activeCoilIdx = coilIdx },
                    color = if (isSelected) {
                        FieldTerminalColors.TerminalPanelRaised
                    } else {
                        FieldTerminalColors.MatteCharcoal
                    },
                    shape = RoundedCornerShape(3.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) accent.copy(alpha = 0.75f) else FieldTerminalColors.TerminalBorder,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (hasNegative) "COIL $coilName · PHASE INVERTER" else "COIL $coilName",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                            )
                            Text(
                                text = effectDesc,
                                style = MaterialTheme.typography.labelSmall,
                                color = FieldTerminalColors.TerminalTextMuted,
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MicroStepButton(
                                symbol = "−",
                                accentColor = accent,
                                enabled = step > 0,
                                onClick = {
                                    activeCoilIdx = coilIdx
                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    onTokenTick()
                                    coilSteps = coilSteps.toMutableList().also {
                                        it[coilIdx] = (step - 1).coerceAtLeast(
                                            0,
                                        )
                                    }
                                },
                            )
                            Text(
                                text = "$step/${spec.maxCoilStep}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (step >
                                    0
                                ) {
                                    FieldTerminalColors.AgedManila
                                } else {
                                    FieldTerminalColors.TerminalTextMuted
                                },
                            )
                            MicroStepButton(
                                symbol = "+",
                                accentColor = accent,
                                enabled = step < spec.maxCoilStep,
                                onClick = {
                                    activeCoilIdx = coilIdx
                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    onTokenTick()
                                    coilSteps = coilSteps.toMutableList().also {
                                        it[coilIdx] = (step + 1).coerceAtMost(spec.maxCoilStep)
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }

        LabUnlockButton(
            enabled = eval.isSolved,
            activeText = "LOCK SPECTRUM & EXTRACT ASSAY",
            lockedText = "MATCH ALL 5 ISOTOPE GATES (Δ = ${eval.totalResidualError})",
            onClick = onSolve,
        )
    }
}
