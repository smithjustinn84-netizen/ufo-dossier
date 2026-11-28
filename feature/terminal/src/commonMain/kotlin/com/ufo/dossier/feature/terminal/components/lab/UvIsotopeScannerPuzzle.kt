package com.ufo.dossier.feature.terminal.components.lab

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.assets.DossierAssetRegistry
import com.ufo.dossier.core.designsystem.components.rememberShakeOffsetPx
import com.ufo.dossier.core.designsystem.shader.supportsRuntimeShaders
import com.ufo.dossier.core.designsystem.shader.uvIsotopeLensEffect
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.ui.IntSetSaver
import com.ufo.dossier.domain.model.BenchPuzzleSpec
import com.ufo.dossier.domain.model.UvMarkerSpec
import com.ufo.dossier.domain.puzzle.LabPuzzleLogic
import org.jetbrains.compose.resources.painterResource
import kotlin.math.hypot

@Composable
internal fun UvIsotopeScannerPuzzle(
    id: String,
    title: String,
    assetKey: String,
    puzzle: BenchPuzzleSpec,
    onSolve: () -> Unit,
    onTokenTick: () -> Unit,
    onGeigerCue: () -> Unit,
    onErrorCue: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val useRuntimeShaders = remember { supportsRuntimeShaders() }
    val shaderTimeSec = rememberShaderTimeState(key = id, enabled = useRuntimeShaders)

    val bands = remember(id, puzzle.uvBands) {
        puzzle.uvBands.ifEmpty { listOf("254nm", "365nm") }
    }
    val markers = remember(id, puzzle.uvMarkers, puzzle.hotspots) {
        if (puzzle.uvMarkers.isNotEmpty()) {
            puzzle.uvMarkers
        } else {
            puzzle.hotspots.mapIndexed { idx, (x, y) ->
                UvMarkerSpec(x = x, y = y, bandIndex = idx % bands.size, isDecoy = false)
            }
        }
    }
    val genuineIndices = remember(markers) {
        markers.withIndex().filter { !it.value.isDecoy }.map { it.index }.toSet()
    }
    val beamRadiusNorm = if (puzzle.difficulty >= 2) 0.165f else 0.205f
    val maxContaminations = 3

    var activeBand by rememberSaveable(id) { mutableIntStateOf(0) }
    var lensNorm by remember(id) { mutableStateOf(Offset(0.5f, 0.5f)) }
    var captured by rememberSaveable(id, stateSaver = IntSetSaver) { mutableStateOf<Set<Int>>(emptySet()) }
    var flaggedDecoys by rememberSaveable(id, stateSaver = IntSetSaver) { mutableStateOf<Set<Int>>(emptySet()) }
    var contaminations by rememberSaveable(id) { mutableIntStateOf(0) }
    var statusMessage by remember(id) {
        mutableStateOf("Sweep UV bands. Capture only high-SNR (>70%) isotope peaks.")
    }
    var lastFoundPos by remember(id) { mutableStateOf<Offset?>(null) }
    var errorShakeEpoch by remember(id) { mutableIntStateOf(0) }
    val shakePx = rememberShakeOffsetPx(triggerKey = errorShakeEpoch, amplitudePx = 12f)

    val foundPing = remember(id) { Animatable(1f) }
    LaunchedEffect(captured.size) {
        if (captured.isNotEmpty()) {
            foundPing.snapTo(0f)
            foundPing.animateTo(1f, animationSpec = tween(420))
        }
    }
    val errorFlash = remember(id) { Animatable(0f) }
    LaunchedEffect(errorShakeEpoch) {
        if (errorShakeEpoch > 0) {
            errorFlash.snapTo(0.35f)
            errorFlash.animateTo(0f, animationSpec = tween(360))
        }
    }

    val eval = LabPuzzleLogic.evaluateUvScan(
        lensX = lensNorm.x,
        lensY = lensNorm.y,
        activeBand = activeBand,
        markers = markers,
        capturedIndices = captured,
        difficulty = puzzle.difficulty,
    )

    val allFound = captured.containsAll(genuineIndices) && genuineIndices.isNotEmpty()
    val discoveryRatio = if (genuineIndices.isEmpty()) 1f else captured.size.toFloat() / genuineIndices.size.toFloat()
    val lockProgress = maxOf(discoveryRatio, eval.nearestGenuineProximity * 0.85f).coerceIn(0f, 1f)

    Column(
        modifier = Modifier.graphicsLayer { translationX = shakePx.value },
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        // Telemetry strip: Markers captured, SNR meter, and Contamination limit
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "ISOTOPES: ${captured.size}/${genuineIndices.size}",
                style = MaterialTheme.typography.labelSmall,
                color = if (allFound) FieldTerminalColors.NominalPhosphor else FieldTerminalColors.AmberPhosphor,
            )
            Text(
                text = "SNR: ${eval.snrPercent}%",
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    eval.snrPercent >= 70 -> FieldTerminalColors.NominalPhosphor
                    eval.snrPercent >= 35 -> FieldTerminalColors.AmberPhosphor
                    else -> FieldTerminalColors.TerminalTextMuted
                },
            )
            Text(
                text = "FALSE HITS: $contaminations/$maxContaminations",
                style = MaterialTheme.typography.labelSmall,
                color = if (contaminations >
                    0
                ) {
                    FieldTerminalColors.RedactedCrimson
                } else {
                    FieldTerminalColors.TerminalTextMuted
                },
            )
        }

        // Wavelength Band Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            bands.forEachIndexed { bandIdx, bandLabel ->
                val isSelected = activeBand == bandIdx
                val bandGenuineTotal = markers.count { !it.isDecoy && it.bandIndex == bandIdx }
                val bandGenuineFound = markers.withIndex().count { (idx, m) ->
                    !m.isDecoy && m.bandIndex == bandIdx && idx in captured
                }
                val bandDone = bandGenuineTotal > 0 && bandGenuineFound >= bandGenuineTotal
                val tint = when {
                    isSelected -> FieldTerminalColors.SkepticalTeal
                    bandDone -> FieldTerminalColors.NominalPhosphor
                    else -> FieldTerminalColors.TerminalBorder
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            if (isSelected) {
                                FieldTerminalColors.SkepticalTeal.copy(alpha = 0.22f)
                            } else {
                                FieldTerminalColors.MatteCharcoal
                            },
                        )
                        .border(1.2.dp, tint, RoundedCornerShape(3.dp))
                        .clickable(role = Role.Tab) {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onTokenTick()
                            activeBand = bandIdx
                        }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (bandDone) "$bandLabel ✓" else "$bandLabel ($bandGenuineFound/$bandGenuineTotal)",
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        color = when {
                            isSelected -> FieldTerminalColors.SkepticalTeal
                            bandDone -> FieldTerminalColors.NominalPhosphor
                            else -> FieldTerminalColors.AgedManila
                        },
                    )
                }
            }
        }

        // Specimen Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(204.dp)
                .clip(RoundedCornerShape(4.dp))
                .border(
                    1.5.dp,
                    when {
                        allFound -> FieldTerminalColors.NominalPhosphor
                        eval.capturableMarkerIndex != null -> FieldTerminalColors.AmberPhosphor
                        else -> FieldTerminalColors.SkepticalTeal
                    },
                    RoundedCornerShape(4.dp),
                )
                .drawWithContent {
                    drawContent()
                    val alpha = errorFlash.value
                    if (alpha > 0.005f) {
                        drawRect(FieldTerminalColors.RedactedCrimson.copy(alpha = alpha))
                    }
                }
                .pointerInput(id) {
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            lensNorm = Offset(
                                (startOffset.x / size.width).coerceIn(0f, 1f),
                                (startOffset.y / size.height).coerceIn(0f, 1f),
                            )
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            lensNorm = Offset(
                                (change.position.x / size.width).coerceIn(0f, 1f),
                                (change.position.y / size.height).coerceIn(0f, 1f),
                            )
                        },
                    )
                }
                .pointerInput(id) {
                    detectTapGestures { tapOffset ->
                        lensNorm = Offset(
                            (tapOffset.x / size.width).coerceIn(0f, 1f),
                            (tapOffset.y / size.height).coerceIn(0f, 1f),
                        )
                    }
                },
        ) {
            Image(
                painter = painterResource(DossierAssetRegistry.resolveArtifact(assetKey)),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .uvIsotopeLensEffect(
                        lensNormProvider = { lensNorm },
                        beamRadiusNorm = beamRadiusNorm,
                        lockProgressProvider = { lockProgress },
                        timeSecProvider = { shaderTimeSec.floatValue },
                        enabled = useRuntimeShaders,
                    ),
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(lensNorm.x * size.width, lensNorm.y * size.height)
                val radius = size.minDimension * beamRadiusNorm

                if (!useRuntimeShaders) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0x2867E8F9),
                                Color(0x70163042),
                                Color(0xE0080D11),
                            ),
                            center = center,
                            radius = radius * 1.4f,
                        ),
                    )
                }

                markers.forEachIndexed { idx, marker ->
                    val pos = Offset(marker.x * size.width, marker.y * size.height)
                    val dist = hypot((lensNorm.x - marker.x).toDouble(), (lensNorm.y - marker.y).toDouble()).toFloat()

                    if (idx in captured) {
                        drawCircle(
                            color = FieldTerminalColors.NominalPhosphor,
                            radius = 14.dp.toPx(),
                            center = pos,
                            style = Stroke(width = 2.4.dp.toPx()),
                        )
                        drawCircle(
                            color = FieldTerminalColors.NominalPhosphor.copy(alpha = 0.25f),
                            radius = 10.dp.toPx(),
                            center = pos,
                        )
                    } else if (idx in flaggedDecoys && marker.bandIndex == activeBand) {
                        // Already tripped decoy marked with crimson X
                        val r = 7.dp.toPx()
                        val col = FieldTerminalColors.RedactedCrimson.copy(alpha = 0.85f)
                        drawLine(col, Offset(pos.x - r, pos.y - r), Offset(pos.x + r, pos.y + r), 2.dp.toPx())
                        drawLine(col, Offset(pos.x + r, pos.y - r), Offset(pos.x - r, pos.y + r), 2.dp.toPx())
                    } else if (marker.bandIndex == activeBand && dist < eval.visibilityRadius) {
                        val proximity = ((eval.visibilityRadius - dist) / eval.visibilityRadius).coerceIn(0.15f, 1f)
                        if (marker.isDecoy) {
                            // Decoys show erratic amber-crimson dashed/diamond signature
                            val col = Color(0xFFE07A5F).copy(alpha = proximity * 0.85f)
                            drawCircle(
                                color = col,
                                radius = 11.dp.toPx(),
                                center = pos,
                                style = Stroke(width = 1.6.dp.toPx()),
                            )
                            drawCircle(
                                color = col.copy(alpha = proximity * 0.35f),
                                radius = 4.dp.toPx(),
                                center = pos,
                            )
                        } else {
                            // Genuine isotopes emit crisp cyan-amber double concentric resonance ring
                            val ringColor = if (dist <= eval.captureRadius) {
                                FieldTerminalColors.NominalPhosphor
                            } else {
                                FieldTerminalColors.SkepticalTeal.copy(alpha = proximity)
                            }
                            drawCircle(
                                color = ringColor,
                                radius = 13.dp.toPx(),
                                center = pos,
                                style = Stroke(width = 2.2.dp.toPx()),
                            )
                            drawCircle(
                                color = FieldTerminalColors.AmberPhosphor.copy(alpha = proximity * 0.7f),
                                radius = 5.dp.toPx(),
                                center = pos,
                                style = Stroke(width = 1.4.dp.toPx()),
                            )
                        }
                    }
                }

                // UV Beam ring & tight capture reticle
                drawCircle(
                    color = FieldTerminalColors.SkepticalTeal,
                    radius = radius,
                    center = center,
                    style = Stroke(width = 2.dp.toPx()),
                )
                val capturePx = eval.captureRadius * size.minDimension
                drawCircle(
                    color = if (eval.capturableMarkerIndex != null) {
                        FieldTerminalColors.AmberPhosphor.copy(alpha = 0.85f)
                    } else {
                        FieldTerminalColors.SkepticalTeal.copy(alpha = 0.35f)
                    },
                    radius = capturePx,
                    center = center,
                    style = Stroke(width = 1.2.dp.toPx()),
                )

                val crossLen = 8.dp.toPx()
                val crossColor = FieldTerminalColors.SkepticalTeal.copy(alpha = 0.75f)
                drawLine(
                    crossColor,
                    Offset(center.x - crossLen, center.y),
                    Offset(center.x + crossLen, center.y),
                    1.2.dp.toPx(),
                )
                drawLine(
                    crossColor,
                    Offset(center.x, center.y - crossLen),
                    Offset(center.x, center.y + crossLen),
                    1.2.dp.toPx(),
                )

                lastFoundPos?.let { normPos ->
                    if (foundPing.value < 1f) {
                        val pingCenter = Offset(normPos.x * size.width, normPos.y * size.height)
                        val pingRadius = 12.dp.toPx() + foundPing.value * 36.dp.toPx()
                        drawCircle(
                            color = FieldTerminalColors.NominalPhosphor.copy(alpha = (1f - foundPing.value) * 0.85f),
                            radius = pingRadius,
                            center = pingCenter,
                            style = Stroke(width = 2.5.dp.toPx()),
                        )
                    }
                }
            }
        }

        Text(
            text = statusMessage,
            style = MaterialTheme.typography.labelSmall,
            color = if (contaminations > 0 && statusMessage.startsWith("DECOY")) {
                FieldTerminalColors.RedactedCrimson
            } else {
                FieldTerminalColors.TerminalTextMuted
            },
        )

        // Capture action vs Final Unlock action
        if (!allFound) {
            val targetIdx = eval.capturableMarkerIndex
            Button(
                onClick = {
                    if (targetIdx == null) return@Button
                    val marker = markers[targetIdx]
                    if (marker.isDecoy) {
                        val nextContam = contaminations + 1
                        flaggedDecoys = flaggedDecoys + targetIdx
                        errorShakeEpoch++
                        onErrorCue()
                        haptic.performHapticFeedback(HapticFeedbackType.Reject)
                        if (nextContam >= maxContaminations) {
                            // Sensor overload: purge captured progress so player must rescan carefully
                            captured = emptySet()
                            flaggedDecoys = emptySet()
                            contaminations = 0
                            statusMessage = "DECOY OVERLOAD (3/3) — SENSOR PURGED! Re-assay genuine high-SNR peaks."
                        } else {
                            contaminations = nextContam
                            val label = marker.label.ifBlank { "CONTAMINANT" }
                            statusMessage = "DECOY REJECTED [$label]: Low SNR (${eval.snrPercent}%). Avoid false hits!"
                        }
                    } else {
                        captured = captured + targetIdx
                        lastFoundPos = Offset(marker.x, marker.y)
                        onGeigerCue()
                        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                        val label = marker.label.ifBlank { "ISOTOPE #${captured.size}" }
                        statusMessage = "CAPTURED [$label] at ${bands[activeBand]} (SNR ${eval.snrPercent}%)."
                    }
                },
                enabled = targetIdx != null,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(3.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FieldTerminalColors.AmberPhosphor,
                    contentColor = FieldTerminalColors.MatteCharcoal,
                    disabledContainerColor = FieldTerminalColors.TerminalPanelRaised,
                    disabledContentColor = FieldTerminalColors.TerminalTextMuted,
                ),
            ) {
                Text(
                    text = if (targetIdx != null) {
                        "ASSAY SIGNATURE UNDER RETICLE [SNR ${eval.snrPercent}%]"
                    } else {
                        "CENTER RETICLE ON A FLUORESCING PEAK"
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        } else {
            LabUnlockButton(
                enabled = true,
                activeText = "REVEAL UV ASSAY READOUT",
                lockedText = "CAPTURE ALL ISOTOPE SIGNATURES",
                onClick = onSolve,
            )
        }
    }
}
