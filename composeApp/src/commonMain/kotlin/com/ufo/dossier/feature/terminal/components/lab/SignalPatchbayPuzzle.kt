package com.ufo.dossier.feature.terminal.components.lab

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.components.rememberShakeOffsetPx
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.ui.IntListSaver
import com.ufo.dossier.domain.model.BenchPuzzleSpec
import com.ufo.dossier.domain.model.PatchCellSpec
import com.ufo.dossier.domain.model.PatchPortSpec
import com.ufo.dossier.domain.model.PatchTileKind
import com.ufo.dossier.domain.model.SignalPatchbaySpec
import com.ufo.dossier.domain.puzzle.LabPuzzleLogic
import kotlinx.coroutines.delay
import kotlin.math.sin

// Tile kinds the player can't rotate.
private val FixedPatchTileKinds = setOf(PatchTileKind.JAMMED, PatchTileKind.BRIDGE, PatchTileKind.EMPTY)

private val FALLBACK_PATCHBAY = SignalPatchbaySpec(
    rows = 4,
    cols = 4,
    cells = listOf(
        PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 1, solvedRotation = 0),
        PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 0, solvedRotation = 2),
        PatchCellSpec(PatchTileKind.JAMMED, locked = true),
        PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 3, solvedRotation = 1),
        PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 0, solvedRotation = 1),
        PatchCellSpec(PatchTileKind.BRIDGE, locked = true),
        PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 1, solvedRotation = 0, isCheckpoint = true),
        PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 1, solvedRotation = 3),
        PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 0, solvedRotation = 1),
        PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 0, solvedRotation = 1),
        PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 2, solvedRotation = 0),
        PatchCellSpec(PatchTileKind.JAMMED, locked = true),
        PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 1, solvedRotation = 3),
        PatchCellSpec(PatchTileKind.ELBOW, initialRotation = 2, solvedRotation = 0),
        PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 1, solvedRotation = 0, isCheckpoint = true),
        PatchCellSpec(PatchTileKind.STRAIGHT, initialRotation = 1, solvedRotation = 0),
    ),
    inputs = listOf(
        PatchPortSpec(row = 0, col = 0, side = 3, channel = 0),
        PatchPortSpec(row = 3, col = 0, side = 3, channel = 1),
    ),
    outputs = listOf(
        PatchPortSpec(row = 3, col = 3, side = 1, channel = 0),
        PatchPortSpec(row = 0, col = 3, side = 1, channel = 1),
    ),
)

@Composable
internal fun SignalPatchbayPuzzle(
    id: String,
    puzzle: BenchPuzzleSpec,
    onSolve: () -> Unit,
    onDirectiveTap: () -> Unit,
    onGeigerCue: () -> Unit,
    onErrorCue: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val spec = puzzle.patchbay ?: FALLBACK_PATCHBAY

    var rotations by rememberSaveable(id, stateSaver = IntListSaver) {
        mutableStateOf(spec.cells.map { it.initialRotation })
    }
    var pulsePhase by remember(id) { mutableFloatStateOf(0f) }
    var shortShakeEpoch by remember(id) { mutableIntStateOf(0) }
    val shakePx = rememberShakeOffsetPx(triggerKey = shortShakeEpoch, amplitudePx = 10f)

    LaunchedEffect(id) {
        while (true) {
            delay(50L)
            pulsePhase += 0.16f
        }
    }

    val eval = LabPuzzleLogic.evaluateSignalPatchbay(rotations, spec)
    val hasShort = eval.shortCircuitCells.isNotEmpty()
    val lastShortCellsRef = remember(id) { arrayOf<Set<Int>>(emptySet()) }

    SideEffect {
        val currentShorts = eval.shortCircuitCells
        if (currentShorts != lastShortCellsRef[0]) {
            lastShortCellsRef[0] = currentShorts
            if (currentShorts.isNotEmpty()) {
                shortShakeEpoch++
                onErrorCue()
                haptic.performHapticFeedback(HapticFeedbackType.Reject)
            }
        }
    }

    val solveFlash = remember(id) { Animatable(0f) }
    val currentOnGeigerCue by rememberUpdatedState(onGeigerCue)
    LaunchedEffect(eval.isSolved) {
        if (eval.isSolved) {
            currentOnGeigerCue()
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
            solveFlash.snapTo(0.30f)
            solveFlash.animateTo(0f, animationSpec = tween(420))
        }
    }

    val diamondPath = remember { Path() }

    Column(
        modifier = Modifier.graphicsLayer { translationX = shakePx.value },
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        // Telemetry strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "RELAYS: ${eval.energizedCheckpoints.size}/${eval.totalCheckpoints}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (eval.energizedCheckpoints.size == eval.totalCheckpoints) {
                        FieldTerminalColors.NominalPhosphor
                    } else {
                        FieldTerminalColors.AmberPhosphor
                    },
                )
                Text(
                    text = if (hasShort) {
                        "BUS SHORT!"
                    } else {
                        "OUTPUTS: ${eval.satisfiedOutputs.size}/${spec.outputs.size}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        hasShort -> FieldTerminalColors.RedactedCrimson
                        eval.satisfiedOutputs.size == spec.outputs.size -> FieldTerminalColors.NominalPhosphor
                        else -> FieldTerminalColors.SkepticalTeal
                    },
                )
            }
            OutlinedButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                    onDirectiveTap()
                    rotations = spec.cells.map { it.initialRotation }
                },
                shape = RoundedCornerShape(3.dp),
                border = BorderStroke(1.dp, FieldTerminalColors.TerminalBorder),
                modifier = Modifier.height(28.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            ) {
                Text(
                    text = "RESET",
                    style = MaterialTheme.typography.labelSmall,
                    color = FieldTerminalColors.TerminalTextMuted,
                )
            }
        }

        // Interactive PCB Patchbay Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (spec.rows >= 5) 268.dp else 236.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF0A110E))
                .border(
                    1.5.dp,
                    when {
                        eval.isSolved -> FieldTerminalColors.NominalPhosphor
                        hasShort -> FieldTerminalColors.RedactedCrimson
                        else -> FieldTerminalColors.AmberPhosphorMuted
                    },
                    RoundedCornerShape(4.dp),
                )
                .drawWithContent {
                    drawContent()
                    val alpha = solveFlash.value
                    if (alpha > 0.005f) {
                        drawRect(FieldTerminalColors.NominalPhosphor.copy(alpha = alpha))
                    }
                }
                .pointerInput(id, spec) {
                    detectTapGestures { tap ->
                        val portMargin = 26.dp.toPx()
                        val boardW = (size.width - portMargin * 2f).coerceAtLeast(1f)
                        val boardH = (size.height - 16.dp.toPx()).coerceAtLeast(1f)
                        val cellPx = minOf(boardW / spec.cols, boardH / spec.rows)
                        val gridW = cellPx * spec.cols
                        val gridH = cellPx * spec.rows
                        val originX = (size.width - gridW) / 2f
                        val originY = (size.height - gridH) / 2f

                        val c = ((tap.x - originX) / cellPx).toInt()
                        val r = ((tap.y - originY) / cellPx).toInt()
                        if (r in 0 until spec.rows && c in 0 until spec.cols) {
                            val idx = r * spec.cols + c
                            val cell = spec.cells.getOrNull(idx) ?: return@detectTapGestures
                            val isRotatable = !cell.locked && cell.kind !in FixedPatchTileKinds
                            if (isRotatable) {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                onDirectiveTap()
                                rotations = rotations.toMutableList().also { list ->
                                    list[idx] = (list[idx] + 1) % 4
                                }
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.Reject)
                            }
                        }
                    }
                },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val portMargin = 26.dp.toPx()
                val boardW = (size.width - portMargin * 2f).coerceAtLeast(1f)
                val boardH = (size.height - 16.dp.toPx()).coerceAtLeast(1f)
                val cellPx = minOf(boardW / spec.cols, boardH / spec.rows)
                val gridW = cellPx * spec.cols
                val gridH = cellPx * spec.rows
                val originX = (size.width - gridW) / 2f
                val originY = (size.height - gridH) / 2f
                val pulseGlow = 0.78f + 0.22f * sin(pulsePhase.toDouble()).toFloat()

                fun channelColor(ch: Int): Color =
                    if (ch == 0) FieldTerminalColors.AmberPhosphor else FieldTerminalColors.SkepticalTeal

                fun sideMidpoint(r: Int, c: Int, side: Int): Offset {
                    val left = originX + c * cellPx
                    val top = originY + r * cellPx
                    val half = cellPx / 2f
                    return when (side) {
                        0 -> Offset(left + half, top)
                        1 -> Offset(left + cellPx, top + half)
                        2 -> Offset(left + half, top + cellPx)
                        else -> Offset(left, top + half)
                    }
                }

                // Draw External Input & Output Port Tabs
                spec.inputs.forEach { port ->
                    val edge = sideMidpoint(port.row, port.col, port.side)
                    val col = channelColor(port.channel)
                    val tabW = 18.dp.toPx()
                    val tabH = 14.dp.toPx()
                    val topLeft = when (port.side) {
                        3 -> Offset(edge.x - tabW - 2.dp.toPx(), edge.y - tabH / 2f)
                        1 -> Offset(edge.x + 2.dp.toPx(), edge.y - tabH / 2f)
                        0 -> Offset(edge.x - tabH / 2f, edge.y - tabW - 2.dp.toPx())
                        else -> Offset(edge.x - tabH / 2f, edge.y + 2.dp.toPx())
                    }
                    drawRoundRect(
                        color = col.copy(alpha = 0.28f),
                        topLeft = topLeft,
                        size = Size(tabW, tabH),
                        cornerRadius = CornerRadius(3.dp.toPx()),
                    )
                    drawRoundRect(
                        color = col,
                        topLeft = topLeft,
                        size = Size(tabW, tabH),
                        cornerRadius = CornerRadius(3.dp.toPx()),
                        style = Stroke(width = 1.6.dp.toPx()),
                    )
                    drawLine(col, Offset(topLeft.x + tabW, edge.y), edge, strokeWidth = 4.dp.toPx())
                }

                spec.outputs.forEachIndexed { outIdx, port ->
                    val edge = sideMidpoint(port.row, port.col, port.side)
                    val satisfied = outIdx in eval.satisfiedOutputs
                    val col = if (satisfied) FieldTerminalColors.NominalPhosphor else channelColor(port.channel)
                    val tabW = 18.dp.toPx()
                    val tabH = 14.dp.toPx()
                    val topLeft = Offset(edge.x + 2.dp.toPx(), edge.y - tabH / 2f)
                    drawRoundRect(
                        color = col.copy(alpha = if (satisfied) 0.45f else 0.14f),
                        topLeft = topLeft,
                        size = Size(tabW, tabH),
                        cornerRadius = CornerRadius(3.dp.toPx()),
                    )
                    drawRoundRect(
                        color = col,
                        topLeft = topLeft,
                        size = Size(tabW, tabH),
                        cornerRadius = CornerRadius(3.dp.toPx()),
                        style = Stroke(width = if (satisfied) 2.2.dp.toPx() else 1.5.dp.toPx()),
                    )
                    drawLine(
                        col.copy(alpha = if (satisfied) 1f else 0.45f),
                        edge,
                        Offset(topLeft.x, edge.y),
                        strokeWidth = 4.dp.toPx(),
                    )
                }

                // Draw each PCB tile
                for (r in 0 until spec.rows) {
                    for (c in 0 until spec.cols) {
                        val idx = r * spec.cols + c
                        val cell = spec.cells[idx]
                        val rot = rotations[idx]
                        val left = originX + c * cellPx
                        val top = originY + r * cellPx
                        val pad = 2.5.dp.toPx()
                        val tileLeft = left + pad
                        val tileTop = top + pad
                        val tileSize = (cellPx - pad * 2f).coerceAtLeast(4f)
                        val center = Offset(left + cellPx / 2f, top + cellPx / 2f)
                        val isShorted = idx in eval.shortCircuitCells
                        val amberSides = eval.amberSidesByCell[idx].orEmpty()
                        val tealSides = eval.tealSidesByCell[idx].orEmpty()

                        // Tile chassis
                        val bg = when {
                            isShorted -> FieldTerminalColors.RedactedCrimson.copy(alpha = 0.28f)
                            cell.kind == PatchTileKind.JAMMED -> Color(0xFF1A1112)
                            cell.kind == PatchTileKind.BRIDGE -> Color(0xFF15201C)
                            else -> Color(0xFF111916)
                        }
                        val border = when {
                            isShorted -> FieldTerminalColors.RedactedCrimson

                            cell.isCheckpoint && idx in eval.energizedCheckpoints -> FieldTerminalColors.NominalPhosphor

                            cell.isCheckpoint -> FieldTerminalColors.AmberPhosphor.copy(alpha = 0.7f)

                            cell.kind == PatchTileKind.BRIDGE -> FieldTerminalColors.TerminalTextMuted.copy(
                                alpha = 0.6f,
                            )

                            cell.kind == PatchTileKind.JAMMED -> FieldTerminalColors.RedactedCrimson.copy(alpha = 0.45f)

                            else -> Color(0xFF26362E)
                        }
                        drawRoundRect(
                            color = bg,
                            topLeft = Offset(tileLeft, tileTop),
                            size = Size(tileSize, tileSize),
                            cornerRadius = CornerRadius(4.dp.toPx()),
                        )
                        drawRoundRect(
                            color = border,
                            topLeft = Offset(tileLeft, tileTop),
                            size = Size(tileSize, tileSize),
                            cornerRadius = CornerRadius(4.dp.toPx()),
                            style = Stroke(width = if (cell.isCheckpoint || isShorted) 1.6.dp.toPx() else 1.dp.toPx()),
                        )

                        if (cell.kind == PatchTileKind.JAMMED) {
                            val d = tileSize * 0.26f
                            val jamCol = FieldTerminalColors.RedactedCrimson.copy(alpha = 0.78f)
                            drawLine(
                                jamCol,
                                Offset(center.x - d, center.y - d),
                                Offset(center.x + d, center.y + d),
                                2.5.dp.toPx(),
                                StrokeCap.Round,
                            )
                            drawLine(
                                jamCol,
                                Offset(center.x + d, center.y - d),
                                Offset(center.x - d, center.y + d),
                                2.5.dp.toPx(),
                                StrokeCap.Round,
                            )
                            continue
                        }

                        val idleTrace = Color(0xFF3A4B42)
                        val traceW = (cellPx * 0.14f).coerceIn(4.dp.toPx(), 7.dp.toPx())

                        if (cell.kind == PatchTileKind.BRIDGE) {
                            // Horizontal under-pass (W-E)
                            val weColor = when {
                                isShorted -> FieldTerminalColors.RedactedCrimson

                                1 in amberSides || 3 in amberSides -> FieldTerminalColors.AmberPhosphor.copy(
                                    alpha = pulseGlow,
                                )

                                1 in tealSides || 3 in tealSides -> FieldTerminalColors.SkepticalTeal.copy(
                                    alpha = pulseGlow,
                                )

                                else -> idleTrace
                            }
                            drawLine(
                                color = weColor,
                                start = sideMidpoint(r, c, 3),
                                end = sideMidpoint(r, c, 1),
                                strokeWidth = traceW,
                                cap = StrokeCap.Butt,
                            )
                            // Dark insulator collar separating vertical overpass
                            drawCircle(
                                color = Color(0xFF0A110E),
                                radius = traceW * 1.35f,
                                center = center,
                            )
                            // Vertical over-pass (N-S)
                            val nsColor = when {
                                isShorted -> FieldTerminalColors.RedactedCrimson

                                0 in amberSides || 2 in amberSides -> FieldTerminalColors.AmberPhosphor.copy(
                                    alpha = pulseGlow,
                                )

                                0 in tealSides || 2 in tealSides -> FieldTerminalColors.SkepticalTeal.copy(
                                    alpha = pulseGlow,
                                )

                                else -> idleTrace
                            }
                            drawLine(
                                color = nsColor,
                                start = sideMidpoint(r, c, 0),
                                end = sideMidpoint(r, c, 2),
                                strokeWidth = traceW,
                                cap = StrokeCap.Butt,
                            )
                            // Overpass bracket indicator
                            drawCircle(
                                color = FieldTerminalColors.AgedManila.copy(alpha = 0.55f),
                                radius = traceW * 1.15f,
                                center = center,
                                style = Stroke(width = 1.2.dp.toPx()),
                            )
                        } else {
                            val renderSides = LabPuzzleLogic.tileRenderSides(cell.kind, rot)
                            val traceColor = when {
                                isShorted -> FieldTerminalColors.RedactedCrimson
                                amberSides.isNotEmpty() -> FieldTerminalColors.AmberPhosphor.copy(alpha = pulseGlow)
                                tealSides.isNotEmpty() -> FieldTerminalColors.SkepticalTeal.copy(alpha = pulseGlow)
                                else -> idleTrace
                            }
                            if (amberSides.isNotEmpty() || tealSides.isNotEmpty() || isShorted) {
                                renderSides.forEach { side ->
                                    drawLine(
                                        color = traceColor.copy(alpha = 0.25f),
                                        start = center,
                                        end = sideMidpoint(r, c, side),
                                        strokeWidth = traceW * 2.1f,
                                        cap = StrokeCap.Round,
                                    )
                                }
                            }
                            renderSides.forEach { side ->
                                drawLine(
                                    color = traceColor,
                                    start = center,
                                    end = sideMidpoint(r, c, side),
                                    strokeWidth = traceW,
                                    cap = StrokeCap.Round,
                                )
                            }
                            if (renderSides.isNotEmpty()) {
                                drawCircle(
                                    color = traceColor,
                                    radius = traceW * 0.55f,
                                    center = center,
                                )
                            }
                        }

                        // Mandatory Checkpoint Relay Diamond Overlay
                        if (cell.isCheckpoint) {
                            val energized = idx in eval.energizedCheckpoints
                            val d = cellPx * 0.19f
                            diamondPath.rewind()
                            diamondPath.moveTo(center.x, center.y - d)
                            diamondPath.lineTo(center.x + d, center.y)
                            diamondPath.lineTo(center.x, center.y + d)
                            diamondPath.lineTo(center.x - d, center.y)
                            diamondPath.close()
                            drawPath(
                                path = diamondPath,
                                color = if (energized) FieldTerminalColors.NominalPhosphor else Color(0xFF0A110E),
                            )
                            drawPath(
                                path = diamondPath,
                                color = if (energized) {
                                    FieldTerminalColors.AgedManila
                                } else {
                                    FieldTerminalColors.AmberPhosphor
                                },
                                style = Stroke(width = 1.8.dp.toPx()),
                            )
                        }
                    }
                }
            }
            CrtScanlineOverlay(modifier = Modifier.fillMaxSize(), lineAlpha = 0.08f)
        }

        Text(
            text = when {
                eval.isSolved -> "BOTH BUSES ISOLATED & ALL CHECKPOINTS ENERGIZED ✓"

                hasShort -> "BUS SHORT DETECTED! Amber and Teal channels can only cross on insulated Bridges (⊕)."

                else ->
                    "Tap tiles to rotate 90°. Route AMBER (left) → AMBER (right) and TEAL → TEAL " +
                        "through every diamond relay."
            },
            style = MaterialTheme.typography.labelSmall,
            color = when {
                eval.isSolved -> FieldTerminalColors.NominalPhosphor
                hasShort -> FieldTerminalColors.RedactedCrimson
                else -> FieldTerminalColors.TerminalTextMuted
            },
        )

        LabUnlockButton(
            enabled = eval.isSolved,
            activeText = "ENGAGE RELAY BUS & DECODE RECORD",
            lockedText =
                "COMPLETE DUAL-BUS ROUTING (${eval.satisfiedOutputs.size}/${spec.outputs.size} OUT · " +
                    "${eval.energizedCheckpoints.size}/${eval.totalCheckpoints} RELAYS)",
            onClick = onSolve,
        )
    }
}
