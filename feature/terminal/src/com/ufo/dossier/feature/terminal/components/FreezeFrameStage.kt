package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.components.rememberBreathingPhase
import com.ufo.dossier.core.designsystem.components.rememberRadarPulse
import com.ufo.dossier.core.designsystem.shader.opticalLoupeEffect
import com.ufo.dossier.core.designsystem.theme.LocalClueOutlinesDefault
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.SceneHotspotSpec
import com.ufo.dossier.domain.model.SceneTableauSpec
import kotlinx.coroutines.delay

/**
 * The full-bleed freeze-frame: scene art under [zoom], clue outlines, loupe word marks, and the
 * floating HUD. Tap a clue to select it, tap the selected one again for the loupe, pinch to zoom.
 */
@Composable
internal fun FreezeFrameStage(
    scenario: CaseScenario,
    caseState: CaseState,
    scene: SceneTableauSpec,
    selectedHotspot: SceneHotspotSpec?,
    zoom: SceneZoomState,
    scenePainter: Painter,
    imageAspect: Float,
    onSelectHotspot: (hotspotId: String) -> Unit,
    onExtractWords: (hotspotId: String, wordIds: List<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val defaultHints = LocalClueOutlinesDefault.current
    var showHints by rememberSaveable(defaultHints) { mutableStateOf(defaultHints) }
    // Previews and screenshot tests start fully revealed, so the rendered frame is deterministic.
    val isInspectionMode = LocalInspectionMode.current
    var sceneRevealed by remember(scene.id) { mutableStateOf(isInspectionMode) }
    LaunchedEffect(scene.id) {
        if (isInspectionMode) return@LaunchedEffect
        sceneRevealed = false
        delay(SCENE_REVEAL_DELAY_MS)
        sceneRevealed = true
    }
    val hintsAlphaState = animateFloatAsState(
        targetValue = if (showHints && sceneRevealed) 1f else 0f,
        animationSpec = tween(durationMillis = if (showHints) 320 else 180),
        label = "freezeFrameHintsAlpha",
    )
    val breathingPhaseState = rememberBreathingPhase(durationMillis = 2000, minValue = 0.62f, maxValue = 1f)
    val shimmerPhaseState = rememberRadarPulse(durationMillis = 3200)

    // Subtle contour trace-lock sweep whenever the selected clue changes.
    val selectionLockAnim = remember(scene.id) { Animatable(1f) }
    LaunchedEffect(scene.id, selectedHotspot?.id) {
        if (selectedHotspot != null) {
            selectionLockAnim.snapTo(0f)
            selectionLockAnim.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
        }
    }
    val flash = rememberClueTapFlash(scene.id)
    val isLoupeOnClue = zoom.isLoupeZoomed && selectedHotspot != null
    val loupeShaderAmountState = animateFloatAsState(
        targetValue = if (isLoupeOnClue) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "freezeFrameLoupeShaderAmount",
    )

    BoxWithConstraints(modifier = modifier.clipToBounds()) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        val tapHitSlopPx = with(LocalDensity.current) { 16.dp.toPx() }
        val transform: () -> ViewportTransform = remember(zoom, widthPx, heightPx, imageAspect) {
            { zoom.transform(widthPx, heightPx, imageAspect) }
        }

        // The stage gesture outlives recompositions, so its tap handler reads these at tap time.
        val currentTransform by rememberUpdatedState(transform)
        val currentHotspots by rememberUpdatedState(scene.hotspots)
        val currentSelectedId by rememberUpdatedState(selectedHotspot?.id)
        val currentShowHints by rememberUpdatedState(showHints)
        val currentOnSelectHotspot by rememberUpdatedState(onSelectHotspot)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag(TerminalTestTags.FREEZE_FRAME_STAGE)
                .sceneStageGestures(zoom, widthPx, heightPx) { tap ->
                    // Clean single tap directly on a clue silhouette (works with outlines ON or OFF).
                    val hit = hitTestHotspot(tap, currentHotspots, currentTransform(), tapHitSlopPx)
                    if (hit != null) {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        if (!currentShowHints) flash.trigger(hit.id)
                        if (zoom.onClueTapped(hit.id, currentSelectedId)) currentOnSelectHotspot(hit.id)
                    }
                },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .opticalLoupeEffect(zoomAmountProvider = { loupeShaderAmountState.value }, enabled = true)
                    .clipToBounds(),
            ) {
                Image(
                    painter = scenePainter,
                    contentDescription = scene.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val scale = zoom.scale
                            transformOrigin = TransformOrigin.Center
                            scaleX = scale
                            scaleY = scale
                            translationX = zoom.translationX(widthPx)
                            translationY = zoom.translationY(heightPx)
                        },
                )
            }

            if (isLoupeOnClue) {
                // Subtle optical CRT scanlines in Loupe mode (kept whisper-light so art stays crisp)
                CrtScanlineOverlay(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = hintsAlphaState.value },
                    lineAlpha = 0.05f,
                )
            }

            HotspotOutlineCanvas(
                scenario = scenario,
                caseState = caseState,
                scene = scene,
                selectedHotspot = selectedHotspot,
                isLoupeZoomed = zoom.isLoupeZoomed,
                phases = OutlinePhases(
                    hintsAlpha = hintsAlphaState,
                    breathing = breathingPhaseState,
                    shimmer = shimmerPhaseState,
                    selectionLock = { selectionLockAnim.value },
                ),
                flash = flash,
                transform = transform,
                modifier = Modifier.fillMaxSize(),
            )

            if (zoom.isLoupeZoomed && selectedHotspot != null) {
                WordMarkOverlay(
                    scenario = scenario,
                    caseState = caseState,
                    hotspot = selectedHotspot,
                    transform = transform,
                    onExtractWord = { wordId -> onExtractWords(selectedHotspot.id, listOf(wordId)) },
                )
            }
        }

        // Minimal floating top-right icon controls (sibling above the gestures so taps never leak into the scene)
        FreezeFrameHudControls(
            isManualZoomActive = zoom.isManualZoomActive,
            showHints = showHints,
            isLoupeZoomed = zoom.isLoupeZoomed,
            showLoupeToggle = selectedHotspot != null && !(zoom.isLoupeZoomed && zoom.isManualZoomActive),
            onResetZoom = { zoom.resetZoom() },
            onToggleHints = {
                showHints = !showHints
                if (showHints) sceneRevealed = true
            },
            onToggleLoupe = { zoom.toggleLoupe() },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
        )
    }
}

private const val SCENE_REVEAL_DELAY_MS = 220L
