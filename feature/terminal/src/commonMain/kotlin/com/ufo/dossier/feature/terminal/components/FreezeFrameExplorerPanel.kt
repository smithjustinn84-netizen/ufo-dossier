package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.assets.DossierAssetRegistry
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.components.rememberBreathingPhase
import com.ufo.dossier.core.designsystem.components.rememberRadarPulse
import com.ufo.dossier.core.designsystem.shader.opticalLoupeEffect
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.LocalClueOutlinesDefault
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.SceneHotspotSpec
import com.ufo.dossier.domain.model.SceneTableauSpec
import com.ufo.dossier.feature.terminal.components.FreezeFrameExplorerPanel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Golden Idol-inspired Freeze-Frame Exploration view:
 * 1) Switch between static event scenes
 * 2) Tap reticle pins directly on the scene illustration (speech bubbles, pockets, notes, lab scans)
 * 3) Run integrated Lab forensic tools on technical hotspots
 * 4) Tap glowing words to extract them into the categorized Word Bank
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FreezeFrameExplorerPanel(
    scenario: CaseScenario,
    caseState: CaseState,
    onSelectScene: (sceneId: String) -> Unit,
    onInspectHotspot: (hotspotId: String) -> Unit,
    onLaunchLabScan: (SceneHotspotSpec) -> Unit,
    onExtractWords: (hotspotId: String, wordIds: List<String>) -> Unit,
    selectedHotspotId: String?,
    onSelectHotspot: (hotspotId: String) -> Unit,
    onJumpToDeduce: () -> Unit,
    modifier: Modifier = Modifier,
    scrollToTopEpoch: Int = 0,
) {
    val haptic = LocalHapticFeedback.current
    val activeScene = scenario.sceneById(caseState.activeSceneId) ?: scenario.scenes.first()
    // The selection is owned by the screen so it survives a trip to DEDUCE and back. With no
    // selection in this scene, open on the first clue that still has something to give.
    val selectedHotspot = activeScene.hotspots.firstOrNull { it.id == selectedHotspotId }
        ?: activeScene.hotspots.firstOrNull { !scenario.isHotspotComplete(it, caseState) }
        ?: activeScene.hotspots.firstOrNull()

    // A clue that is on screen has been read. Inspecting whatever card is showing (rather than
    // only on pin taps) keeps the pins, the counters and the dispatch line in step with it,
    // including when a case is resumed or the player returns from DEDUCE.
    val shownHotspotId = selectedHotspot?.id
    // A selection in another scene means a scene change is already on its way: wait for it.
    val sceneChangePending = selectedHotspotId != null &&
        activeScene.hotspots.none { it.id == selectedHotspotId } &&
        scenario.hotspotById(selectedHotspotId) != null
    val lastInspectKey = remember { arrayOf<Triple<String?, Boolean, Boolean>?>(null) }
    SideEffect {
        val key = Triple(shownHotspotId, sceneChangePending, caseState.caseClosed)
        if (key != lastInspectKey[0]) {
            lastInspectKey[0] = key
            if (shownHotspotId != null && !sceneChangePending && !caseState.caseClosed) {
                onInspectHotspot(shownHotspotId)
            }
        }
    }

    // Where the investigation should go next: the rest of this scene first, then later scenes,
    // wrapping round to earlier ones.
    val nextStop: Pair<SceneTableauSpec, SceneHotspotSpec>? = run {
        val sceneIdx = scenario.scenes.indexOf(activeScene).coerceAtLeast(0)
        val spotIdx = activeScene.hotspots.indexOf(selectedHotspot).coerceAtLeast(0)
        val here = activeScene.hotspots.drop(spotIdx + 1) + activeScene.hotspots.take(spotIdx)
        val elsewhere = scenario.scenes.drop(sceneIdx + 1) + scenario.scenes.take(sceneIdx)
        (here.map { activeScene to it } + elsewhere.flatMap { scene -> scene.hotspots.map { scene to it } })
            .firstOrNull { (_, spot) -> !scenario.isHotspotComplete(spot, caseState) }
    }

    val deckScrollState = rememberScrollState()
    val fallbackScrollState = rememberScrollState()
    LaunchedEffect(scrollToTopEpoch, selectedHotspot?.id) {
        deckScrollState.scrollTo(0)
    }
    LaunchedEffect(scrollToTopEpoch) {
        if (scrollToTopEpoch > 0) {
            fallbackScrollState.animateScrollTo(0)
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isShortHeight = maxHeight < 460.dp
        val naturalSceneHeight = maxWidth * (9f / 16f)
        val stageHeight = if (isShortHeight) {
            naturalSceneHeight.coerceAtMost(210.dp)
        } else {
            naturalSceneHeight.coerceAtMost((maxHeight * 0.44f).coerceAtLeast(180.dp))
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Pinned Tier-3 Underline Scene Switcher
            TerminalUnderlineTabRow(
                items = scenario.scenes.map { scene ->
                    val done = scene.hotspots.count { scenario.isHotspotComplete(it, caseState) }
                    val total = scene.hotspots.size
                    val allDone = done == total
                    TerminalUnderlineTabItem(
                        id = scene.id,
                        label = scene.shortTabLabel,
                        statusText = if (allDone) "$done/$total ✓" else "$done/$total",
                        isSelected = scene.id == activeScene.id,
                        isComplete = allDone,
                    )
                },
                onSelect = { sceneId ->
                    if (sceneId != activeScene.id) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectScene(sceneId)
                    }
                },
            )

            // 2. Interactive Freeze-Frame Tableau with Shaped Clue Outlines, Optical Loupe Zoom & Free Pinch/Pan
            var isLoupeZoomed by remember(activeScene.id) { mutableStateOf(false) }
            var isManualZoomActive by remember(activeScene.id) { mutableStateOf(false) }
            var manualScale by remember(activeScene.id) { mutableFloatStateOf(1f) }
            var manualOffsetXFrac by remember(activeScene.id) { mutableFloatStateOf(0f) }
            var manualOffsetYFrac by remember(activeScene.id) { mutableFloatStateOf(0f) }
            val scaleAnim = remember(activeScene.id) { Animatable(1f) }
            val offsetXAnim = remember(activeScene.id) { Animatable(0f) }
            val offsetYAnim = remember(activeScene.id) { Animatable(0f) }

            val defaultHints = LocalClueOutlinesDefault.current
            var showHints by rememberSaveable(defaultHints) { mutableStateOf(defaultHints) }
            // Previews and screenshot tests start fully revealed, so the rendered frame is deterministic.
            val isInspectionMode = LocalInspectionMode.current
            var sceneRevealed by remember(activeScene.id) { mutableStateOf(isInspectionMode) }
            LaunchedEffect(activeScene.id) {
                if (isInspectionMode) return@LaunchedEffect
                sceneRevealed = false
                delay(220L)
                sceneRevealed = true
            }
            val hintsAlphaState = animateFloatAsState(
                targetValue = if (showHints && sceneRevealed) 1f else 0f,
                animationSpec = tween(durationMillis = if (showHints) 320 else 180),
                label = "freezeFrameHintsAlpha",
            )
            val breathingPhaseState = rememberBreathingPhase(
                durationMillis = 2000,
                minValue = 0.62f,
                maxValue = 1f,
            )
            val shimmerPhaseState = rememberRadarPulse(durationMillis = 3200)

            // Subtle contour trace-lock sweep whenever the selected clue changes.
            val selectionLockAnim = remember(activeScene.id) { Animatable(1f) }
            LaunchedEffect(activeScene.id, selectedHotspot?.id) {
                if (selectedHotspot != null) {
                    selectionLockAnim.snapTo(0f)
                    selectionLockAnim.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                    )
                }
            }

            // Brief confirmation silhouette flash when tapping a clue directly while OUTLINES OFF.
            var hiddenTapFlashSpotId by remember(activeScene.id) { mutableStateOf<String?>(null) }
            var hiddenTapFlashEpoch by remember(activeScene.id) { mutableIntStateOf(0) }
            val hiddenTapFlashAlpha = remember(activeScene.id) { Animatable(0f) }
            LaunchedEffect(hiddenTapFlashEpoch) {
                if (hiddenTapFlashEpoch > 0 && hiddenTapFlashSpotId != null) {
                    hiddenTapFlashAlpha.snapTo(0.92f)
                    hiddenTapFlashAlpha.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
                    )
                }
            }

            val targetScale = if (isLoupeZoomed && selectedHotspot != null) {
                selectedHotspot.zoomScale.coerceIn(1.6f, 3.0f)
            } else {
                1f
            }
            val targetFocusX = selectedHotspot?.let { spot ->
                if (spot.wordMarks.isEmpty()) {
                    spot.xFraction
                } else {
                    (spot.xFraction + spot.wordMarks.map { it.x + it.width / 2f }.average().toFloat()) / 2f
                }
            } ?: 0.5f
            val targetFocusY = selectedHotspot?.let { spot ->
                if (spot.wordMarks.isEmpty()) {
                    spot.yFraction
                } else {
                    (spot.yFraction + spot.wordMarks.map { it.y + it.height / 2f }.average().toFloat()) / 2f
                }
            } ?: 0.5f
            val targetMaxOffsetFrac = (targetScale - 1f) / 2f
            val targetOffsetXFrac = if (targetScale > 1f) {
                ((0.5f - targetFocusX) * targetScale).coerceIn(-targetMaxOffsetFrac, targetMaxOffsetFrac)
            } else {
                0f
            }
            val targetOffsetYFrac = if (targetScale > 1f) {
                ((0.5f - targetFocusY) * targetScale).coerceIn(-targetMaxOffsetFrac, targetMaxOffsetFrac)
            } else {
                0f
            }

            LaunchedEffect(
                activeScene.id,
                isManualZoomActive,
                targetScale,
                targetOffsetXFrac,
                targetOffsetYFrac,
            ) {
                if (isManualZoomActive) {
                    snapshotFlow { Triple(manualScale, manualOffsetXFrac, manualOffsetYFrac) }
                        .collect { (s, ox, oy) ->
                            scaleAnim.snapTo(s)
                            offsetXAnim.snapTo(ox)
                            offsetYAnim.snapTo(oy)
                        }
                } else {
                    val spec = spring<Float>(stiffness = Spring.StiffnessMediumLow)
                    launch { scaleAnim.animateTo(targetScale, spec) }
                    launch { offsetXAnim.animateTo(targetOffsetXFrac, spec) }
                    launch { offsetYAnim.animateTo(targetOffsetYFrac, spec) }
                }
            }

            val loupeShaderAmountState = animateFloatAsState(
                targetValue = if (isLoupeZoomed && selectedHotspot != null) 1f else 0f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "freezeFrameLoupeShaderAmount",
            )
            val sceneResource = DossierAssetRegistry.resolveScene(activeScene.sceneAssetKey)
            val scenePainter = painterResource(sceneResource)
            val sceneImageAspect = run {
                val intrinsic = scenePainter.intrinsicSize
                if (intrinsic.isSpecified && intrinsic.width > 0f && intrinsic.height > 0f) {
                    intrinsic.width / intrinsic.height
                } else {
                    16f / 9f
                }
            }

            // Zoom changes every frame while pinching or while the loupe animates. Derive the 0.1x label so
            // only SceneTelemetryLabel recomposes, and only when the shown value changes, not this panel.
            val zoomLabel = remember(activeScene.id) {
                derivedStateOf {
                    val displayScale = if (isManualZoomActive) manualScale else scaleAnim.value
                    (displayScale * 10f).roundToInt() / 10f
                }
            }
            val stageAndDeckModifier = if (isShortHeight) {
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(fallbackScrollState)
            } else {
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
            }

            Column(modifier = stageAndDeckModifier) {
                // Whisper-slim scene location / zoom telemetry strip so no text ever overlaps the art.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(FieldTerminalColors.MatteCharcoal)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SceneTelemetryLabel(
                        loupeHotspotLabel = selectedHotspot?.label?.takeIf { isLoupeZoomed },
                        isManualZoomActive = isManualZoomActive,
                        scene = activeScene,
                        zoomLabel = { zoomLabel.value },
                        modifier = Modifier.weight(1f).testTag(TerminalTestTags.SCENE_TELEMETRY),
                    )
                }

                // 2. Full-Bleed Freeze-Frame Stage with floating minimal top-right icon controls
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(stageHeight)
                        .background(FieldTerminalColors.MatteCharcoal)
                        .clipToBounds(),
                ) {
                    val density = LocalDensity.current
                    val widthPx = constraints.maxWidth.toFloat()
                    val heightPx = constraints.maxHeight.toFloat()
                    val tapHitSlopPx = with(density) { 16.dp.toPx() }

                    val currentHotspots by rememberUpdatedState(activeScene.hotspots)
                    val currentSelectedHotspot by rememberUpdatedState(selectedHotspot)
                    val currentShowHints by rememberUpdatedState(showHints)
                    val currentIsLoupeZoomed by rememberUpdatedState(isLoupeZoomed)
                    val currentOnSelectHotspot by rememberUpdatedState(onSelectHotspot)

                    fun activeScale(): Float = if (isManualZoomActive) manualScale else scaleAnim.value

                    fun activeTx(): Float {
                        val scale = activeScale()
                        val maxTx = widthPx * (scale - 1f) / 2f
                        val raw = (if (isManualZoomActive) manualOffsetXFrac else offsetXAnim.value) * widthPx
                        return raw.coerceIn(-maxTx, maxTx)
                    }

                    fun activeTy(): Float {
                        val scale = activeScale()
                        val maxTy = heightPx * (scale - 1f) / 2f
                        val raw = (if (isManualZoomActive) manualOffsetYFrac else offsetYAnim.value) * heightPx
                        return raw.coerceIn(-maxTy, maxTy)
                    }

                    fun activeTransform(): ViewportTransform = ViewportTransform(
                        viewportWidth = widthPx,
                        viewportHeight = heightPx,
                        imageAspect = sceneImageAspect,
                        scale = activeScale(),
                        translationX = activeTx(),
                        translationY = activeTy(),
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag(TerminalTestTags.FREEZE_FRAME_STAGE)
                            .pointerInput(activeScene.id, widthPx, heightPx, sceneImageAspect) {
                                awaitEachGesture {
                                    var zoomAccum = 1f
                                    var panAccum = Offset.Zero
                                    var pastTouchSlop = false
                                    var hadMultiTouch = false
                                    var childConsumed = false
                                    val touchSlop = viewConfiguration.touchSlop

                                    val firstDown = awaitFirstDown(requireUnconsumed = false)
                                    val downPos = firstDown.position
                                    var lastPos = downPos
                                    if (firstDown.isConsumed) childConsumed = true

                                    do {
                                        val event = awaitPointerEvent()
                                        if (event.changes.any { it.isConsumed }) {
                                            childConsumed = true
                                        }
                                        val pressedCount = event.changes.count { it.pressed }
                                        if (pressedCount > 1) hadMultiTouch = true

                                        event.changes.firstOrNull { it.id == firstDown.id }?.let { tracked ->
                                            lastPos = tracked.position
                                            if ((lastPos - downPos).getDistance() > touchSlop) {
                                                pastTouchSlop = true
                                            }
                                        }

                                        if (!childConsumed) {
                                            val isZoomed = activeScale() > 1.005f
                                            if (pressedCount > 1 || isZoomed) {
                                                val zoomChange = event.calculateZoom()
                                                val panChange = event.calculatePan()

                                                if (!pastTouchSlop) {
                                                    zoomAccum *= zoomChange
                                                    panAccum += panChange
                                                    val centroidSize = event.calculateCentroidSize(useCurrent = false)
                                                    val zoomMotion = abs(1f - zoomAccum) * centroidSize
                                                    val panMotion = panAccum.getDistance()
                                                    if (zoomMotion > touchSlop || panMotion > touchSlop) {
                                                        pastTouchSlop = true
                                                    }
                                                }

                                                if (pastTouchSlop && (zoomChange != 1f || panChange != Offset.Zero)) {
                                                    val centroid = event.calculateCentroid(useCurrent = false)
                                                    if (centroid != Offset.Unspecified) {
                                                        val currentScale = activeScale()
                                                        val newScale = (currentScale * zoomChange).coerceIn(1f, 3f)
                                                        val scaleRatio = if (currentScale >
                                                            0f
                                                        ) {
                                                            newScale / currentScale
                                                        } else {
                                                            1f
                                                        }
                                                        val currentTx = activeTx()
                                                        val currentTy = activeTy()
                                                        val centroidFromCenter = Offset(
                                                            x = centroid.x - widthPx / 2f,
                                                            y = centroid.y - heightPx / 2f,
                                                        )
                                                        val rawTx =
                                                            currentTx * scaleRatio +
                                                                centroidFromCenter.x * (1f - scaleRatio) +
                                                                panChange.x
                                                        val rawTy =
                                                            currentTy * scaleRatio +
                                                                centroidFromCenter.y * (1f - scaleRatio) +
                                                                panChange.y
                                                        val maxTx = widthPx * (newScale - 1f) / 2f
                                                        val maxTy = heightPx * (newScale - 1f) / 2f
                                                        val clampedTx = rawTx.coerceIn(-maxTx, maxTx)
                                                        val clampedTy = rawTy.coerceIn(-maxTy, maxTy)

                                                        if (newScale <= 1.005f) {
                                                            manualScale = 1f
                                                            manualOffsetXFrac = 0f
                                                            manualOffsetYFrac = 0f
                                                            isManualZoomActive = false
                                                            isLoupeZoomed = false
                                                        } else {
                                                            manualScale = newScale
                                                            manualOffsetXFrac =
                                                                if (widthPx > 0f) clampedTx / widthPx else 0f
                                                            manualOffsetYFrac =
                                                                if (heightPx > 0f) clampedTy / heightPx else 0f
                                                            isManualZoomActive = true
                                                        }
                                                    }

                                                    event.changes.forEach { change ->
                                                        if (change.positionChanged()) {
                                                            change.consume()
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } while (event.changes.any { it.pressed })

                                    // Clean single tap directly on a clue silhouette (works with outlines ON or OFF).
                                    if (!childConsumed && !hadMultiTouch && !pastTouchSlop) {
                                        val hit = hitTestHotspot(
                                            tap = lastPos,
                                            hotspots = currentHotspots,
                                            transform = activeTransform(),
                                            touchSlopPx = tapHitSlopPx,
                                        )
                                        if (hit != null) {
                                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                            if (!currentShowHints) {
                                                hiddenTapFlashSpotId = hit.id
                                                hiddenTapFlashEpoch++
                                            }
                                            if (hit.id == currentSelectedHotspot?.id && !currentIsLoupeZoomed) {
                                                isManualZoomActive = false
                                                isLoupeZoomed = true
                                            } else {
                                                if (currentIsLoupeZoomed) isManualZoomActive = false
                                                currentOnSelectHotspot(hit.id)
                                            }
                                        }
                                    }
                                }
                            },
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .opticalLoupeEffect(
                                    zoomAmountProvider = { loupeShaderAmountState.value },
                                    enabled = true,
                                )
                                .clipToBounds(),
                        ) {
                            Image(
                                painter = scenePainter,
                                contentDescription = activeScene.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        val scale = activeScale()
                                        transformOrigin = TransformOrigin.Center
                                        scaleX = scale
                                        scaleY = scale
                                        translationX = activeTx()
                                        translationY = activeTy()
                                    },
                            )
                        }

                        if (isLoupeZoomed && selectedHotspot != null) {
                            // Subtle optical CRT scanlines in Loupe mode (kept whisper-light so art stays crisp)
                            CrtScanlineOverlay(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { alpha = hintsAlphaState.value },
                                lineAlpha = 0.05f,
                            )
                        }

                        // Shape-accurate phosphor contour outlines tracing the actual illustrated clues.
                        // Zero opaque fills or floating pills so the picture stays completely unobstructed.
                        val scratchPath = remember { Path() }
                        val shimmerSegmentPath = remember { Path() }
                        val pathMeasure = remember { PathMeasure() }
                        // Allocated once per density, not on every frame of the breathing/shimmer redraw.
                        val outlineDensity = LocalDensity.current
                        val dashedEffect = remember(outlineDensity) {
                            with(outlineDensity) {
                                PathEffect.dashPathEffect(
                                    intervals = floatArrayOf(7.dp.toPx(), 4.dp.toPx()),
                                    phase = 0f,
                                )
                            }
                        }
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val hintsAlpha = hintsAlphaState.value
                            val flashAlpha = hiddenTapFlashAlpha.value
                            if (hintsAlpha <= 0.01f && flashAlpha <= 0.01f) return@Canvas

                            val transform = activeTransform()
                            val breathing = breathingPhaseState.value
                            val shimmerPhase = shimmerPhaseState.value
                            val lockProgress = selectionLockAnim.value

                            if (isLoupeZoomed && selectedHotspot != null) {
                                // In Loupe zoom, trace only the active clue's own contour gently around the subject.
                                val loupeAlpha = hintsAlpha * 0.72f
                                if (loupeAlpha > 0.01f) {
                                    val pinState = hotspotPinState(scenario, selectedHotspot, caseState)
                                    val accent = outlineAccentColor(pinState)
                                    drawHotspotOutlines(
                                        spot = selectedHotspot,
                                        transform = transform,
                                        accent = accent,
                                        coreAlpha = 0.80f * loupeAlpha,
                                        bloomAlpha = 0.16f * loupeAlpha,
                                        cushionAlpha = 0.28f * loupeAlpha,
                                        coreWidthPx = 1.25.dp.toPx(),
                                        dashEffect = if (pinState == HotspotPinState.PENDING) dashedEffect else null,
                                        shimmerPhase = null,
                                        lockSweepProgress = lockProgress,
                                        scratchPath = scratchPath,
                                        shimmerSegmentPath = shimmerSegmentPath,
                                        pathMeasure = pathMeasure,
                                    )
                                }
                            } else if (hintsAlpha > 0.01f) {
                                // Painter's order: complete -> pending -> uninspected -> selected on top.
                                val selectedId = selectedHotspot?.id
                                val orderedSpots = activeScene.hotspots.sortedBy { spot ->
                                    when {
                                        spot.id == selectedId -> 3
                                        hotspotPinState(scenario, spot, caseState) == HotspotPinState.COMPLETE -> 0
                                        hotspotPinState(scenario, spot, caseState) == HotspotPinState.PENDING -> 1
                                        else -> 2
                                    }
                                }
                                orderedSpots.forEach { spot ->
                                    val isSelected = spot.id == selectedId
                                    val pinState = hotspotPinState(scenario, spot, caseState)
                                    val accent = outlineAccentColor(pinState)
                                    when {
                                        isSelected -> drawHotspotOutlines(
                                            spot = spot,
                                            transform = transform,
                                            accent = accent,
                                            coreAlpha = 0.96f * hintsAlpha,
                                            bloomAlpha = 0.22f * hintsAlpha,
                                            cushionAlpha = 0.38f * hintsAlpha,
                                            coreWidthPx = 1.7.dp.toPx(),
                                            dashEffect = null,
                                            shimmerPhase = if (pinState ==
                                                HotspotPinState.UNINSPECTED
                                            ) {
                                                shimmerPhase
                                            } else {
                                                null
                                            },
                                            lockSweepProgress = lockProgress,
                                            scratchPath = scratchPath,
                                            shimmerSegmentPath = shimmerSegmentPath,
                                            pathMeasure = pathMeasure,
                                        )

                                        pinState == HotspotPinState.UNINSPECTED -> drawHotspotOutlines(
                                            spot = spot,
                                            transform = transform,
                                            accent = accent,
                                            coreAlpha = (0.58f + 0.30f * breathing) * hintsAlpha,
                                            bloomAlpha = (0.11f + 0.08f * breathing) * hintsAlpha,
                                            cushionAlpha = 0.30f * hintsAlpha,
                                            coreWidthPx = 1.3.dp.toPx(),
                                            dashEffect = null,
                                            shimmerPhase = shimmerPhase,
                                            lockSweepProgress = 1f,
                                            scratchPath = scratchPath,
                                            shimmerSegmentPath = shimmerSegmentPath,
                                            pathMeasure = pathMeasure,
                                        )

                                        pinState == HotspotPinState.PENDING -> drawHotspotOutlines(
                                            spot = spot,
                                            transform = transform,
                                            accent = accent,
                                            coreAlpha = 0.78f * hintsAlpha,
                                            bloomAlpha = 0.14f * hintsAlpha,
                                            cushionAlpha = 0.28f * hintsAlpha,
                                            coreWidthPx = 1.25.dp.toPx(),
                                            dashEffect = dashedEffect,
                                            shimmerPhase = null,
                                            lockSweepProgress = 1f,
                                            scratchPath = scratchPath,
                                            shimmerSegmentPath = shimmerSegmentPath,
                                            pathMeasure = pathMeasure,
                                        )

                                        else -> drawHotspotOutlines(
                                            spot = spot,
                                            transform = transform,
                                            accent = accent,
                                            coreAlpha = 0.36f * hintsAlpha,
                                            bloomAlpha = 0.08f * hintsAlpha,
                                            cushionAlpha = 0.18f * hintsAlpha,
                                            coreWidthPx = 1.0.dp.toPx(),
                                            dashEffect = null,
                                            shimmerPhase = null,
                                            lockSweepProgress = 1f,
                                            scratchPath = scratchPath,
                                            shimmerSegmentPath = shimmerSegmentPath,
                                            pathMeasure = pathMeasure,
                                        )
                                    }
                                }
                            } else if (flashAlpha > 0.01f && hiddenTapFlashSpotId != null) {
                                // Purist OUTLINES OFF tap feedback: subtle transient edge flash on the tapped object.
                                val flashedSpot = activeScene.hotspots.firstOrNull { it.id == hiddenTapFlashSpotId }
                                if (flashedSpot != null) {
                                    val pinState = hotspotPinState(scenario, flashedSpot, caseState)
                                    drawHotspotOutlines(
                                        spot = flashedSpot,
                                        transform = transform,
                                        accent = outlineAccentColor(pinState),
                                        coreAlpha = 0.90f * flashAlpha,
                                        bloomAlpha = 0.20f * flashAlpha,
                                        cushionAlpha = 0.32f * flashAlpha,
                                        coreWidthPx = 1.6.dp.toPx(),
                                        dashEffect = null,
                                        shimmerPhase = null,
                                        lockSweepProgress = 1f,
                                        scratchPath = scratchPath,
                                        shimmerSegmentPath = shimmerSegmentPath,
                                        pathMeasure = pathMeasure,
                                    )
                                }
                            }
                        }

                        // Words lettered in the art itself: tap cleanly framed text directly in Loupe mode.
                        if (isLoupeZoomed && selectedHotspot != null) {
                            val marksLive = selectedHotspot.isWordsUnlocked(caseState) && !caseState.caseClosed
                            selectedHotspot.wordMarks.forEach { mark ->
                                val isCollected = mark.wordId in caseState.collectedWordIds
                                val tint = if (isCollected) {
                                    FieldTerminalColors.NominalPhosphor
                                } else {
                                    FieldTerminalColors.AmberPhosphor
                                }
                                val padPx = with(density) { 4.dp.toPx() }
                                Box(
                                    modifier = Modifier
                                        .testTag(TerminalTestTags.wordMark(mark.wordId))
                                        .layout { measurable, _ ->
                                            val transform = activeTransform()
                                            val topLeft = transform.imageToViewport(mark.x, mark.y)
                                            val bottomRight = transform.imageToViewport(
                                                mark.x + mark.width,
                                                mark.y + mark.height,
                                            )
                                            val left = topLeft.x - padPx
                                            val top = topLeft.y - padPx
                                            val markW =
                                                (bottomRight.x - topLeft.x + padPx * 2).roundToInt().coerceAtLeast(
                                                    0,
                                                )
                                            val markH =
                                                (bottomRight.y - topLeft.y + padPx * 2).roundToInt().coerceAtLeast(
                                                    0,
                                                )
                                            val placeable = measurable.measure(Constraints.fixed(markW, markH))
                                            layout(markW, markH) {
                                                placeable.place(left.roundToInt(), top.roundToInt())
                                            }
                                        }
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(tint.copy(alpha = if (isCollected) 0.05f else 0.09f))
                                        .border(
                                            width = if (isCollected) 1.dp else 1.4.dp,
                                            color = tint.copy(alpha = if (isCollected) 0.65f else 0.92f),
                                            shape = RoundedCornerShape(3.dp),
                                        )
                                        .clickable(
                                            enabled = marksLive && !isCollected,
                                            role = Role.Button,
                                            onClickLabel = scenario.wordById(mark.wordId)?.text,
                                        ) {
                                            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                            onExtractWords(selectedHotspot.id, listOf(mark.wordId))
                                        },
                                )
                            }
                        }
                    }

                    // Minimal floating top-right icon controls (sibling above pointerInput so taps never leak into the scene)
                    FreezeFrameHudControls(
                        isManualZoomActive = isManualZoomActive,
                        showHints = showHints,
                        isLoupeZoomed = isLoupeZoomed,
                        showLoupeToggle = selectedHotspot != null && !(isLoupeZoomed && isManualZoomActive),
                        onResetZoom = {
                            manualScale = 1f
                            manualOffsetXFrac = 0f
                            manualOffsetYFrac = 0f
                            isManualZoomActive = false
                            isLoupeZoomed = false
                        },
                        onToggleHints = {
                            showHints = !showHints
                            if (showHints) sceneRevealed = true
                        },
                        onToggleLoupe = {
                            isManualZoomActive = false
                            isLoupeZoomed = !isLoupeZoomed
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                    )
                }

                HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)

                // 3. Single-Row Auto-Scrolling Hotspot Selector Rail
                HotspotSelectorRail(
                    scenario = scenario,
                    scene = activeScene,
                    caseState = caseState,
                    selectedHotspotId = selectedHotspot?.id,
                    onSelectHotspot = { hotspotId ->
                        isManualZoomActive = false
                        onSelectHotspot(hotspotId)
                    },
                )
                HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)

                // 4. Docked, Independently-Scrollable Clue Inspection Deck
                val deckContainerModifier = if (isShortHeight) {
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                } else {
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(deckScrollState)
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                }
                Column(modifier = deckContainerModifier) {
                    AnimatedContent(
                        targetState = selectedHotspot,
                        contentKey = { it?.id },
                        transitionSpec = {
                            (fadeIn(tween(180)) + slideInVertically(tween(200)) { it / 18 })
                                .togetherWith(fadeOut(tween(120)))
                        },
                        label = "hotspotCardTransition",
                    ) { hotspot ->
                        hotspot?.let {
                            HotspotInspectionCard(
                                scenario = scenario,
                                sceneResource = sceneResource,
                                hotspot = it,
                                caseState = caseState,
                                isLoupeZoomed = isLoupeZoomed,
                                onToggleLoupe = {
                                    isManualZoomActive = false
                                    isLoupeZoomed = !isLoupeZoomed
                                },
                                onLaunchLabScan = { onLaunchLabScan(it) },
                                onExtractWords = { wordIds -> onExtractWords(it.id, wordIds) },
                                nextStop = nextStop,
                                onGoToNextStop = { scene, spot ->
                                    isManualZoomActive = false
                                    // Scene first: changing scene clears the selection, then we set the new one.
                                    if (scene.id != activeScene.id) onSelectScene(scene.id)
                                    onSelectHotspot(spot.id)
                                },
                                onJumpToDeduce = onJumpToDeduce,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}
