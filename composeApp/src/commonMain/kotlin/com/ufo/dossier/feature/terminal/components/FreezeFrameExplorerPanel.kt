package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.assets.DossierAssetRegistry
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.components.TerminalChip
import com.ufo.dossier.core.designsystem.components.TerminalIconButton
import com.ufo.dossier.core.designsystem.components.TerminalOutlinesIcon
import com.ufo.dossier.core.designsystem.components.TerminalZoomIcon
import com.ufo.dossier.core.designsystem.components.rememberBreathingPhase
import com.ufo.dossier.core.designsystem.components.rememberPopScale
import com.ufo.dossier.core.designsystem.components.rememberRadarPulse
import com.ufo.dossier.core.designsystem.components.tactilePressScale
import com.ufo.dossier.core.designsystem.shader.opticalLoupeEffect
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.LocalClueOutlinesDefault
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.ClueOutline
import com.ufo.dossier.domain.model.HotspotKind
import com.ufo.dossier.domain.model.SceneHotspotSpec
import com.ufo.dossier.domain.model.SceneTableauSpec
import com.ufo.dossier.domain.model.WordTokenSpec
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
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
                        modifier = Modifier.weight(1f),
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
                    val hudScrim = FieldTerminalColors.MatteCharcoal.copy(alpha = 0.78f)
                    val hudBorder = FieldTerminalColors.TerminalBorder.copy(alpha = 0.85f)
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isManualZoomActive) {
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 32.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(FieldTerminalColors.AmberPhosphor)
                                    .clickable(role = Role.Button) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        manualScale = 1f
                                        manualOffsetXFrac = 0f
                                        manualOffsetYFrac = 0f
                                        isManualZoomActive = false
                                        isLoupeZoomed = false
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "1×",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FieldTerminalColors.MatteCharcoal,
                                )
                            }
                        }

                        TerminalIconButton(
                            contentDescription = if (showHints) "Hide clue outlines" else "Show clue outlines",
                            tooltip = if (showHints) "Hide clue outlines" else "Show clue outlines",
                            minSize = 32.dp,
                            containerColor = hudScrim,
                            borderColor = if (showHints) {
                                FieldTerminalColors.AmberPhosphor.copy(alpha = 0.72f)
                            } else {
                                hudBorder
                            },
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showHints = !showHints
                                if (showHints) sceneRevealed = true
                            },
                        ) {
                            TerminalOutlinesIcon(
                                enabled = showHints,
                                tint = if (showHints) {
                                    FieldTerminalColors.AmberPhosphor
                                } else {
                                    FieldTerminalColors.TerminalTextMuted
                                },
                                size = 16.dp,
                            )
                        }

                        if (selectedHotspot != null && !(isLoupeZoomed && isManualZoomActive)) {
                            TerminalIconButton(
                                contentDescription = if (isLoupeZoomed) "Exit loupe zoom" else "Zoom in on clue",
                                tooltip = if (isLoupeZoomed) "Return to full scene" else "Zoom in on clue",
                                minSize = 32.dp,
                                containerColor = if (isLoupeZoomed) {
                                    FieldTerminalColors.AmberPhosphor
                                } else {
                                    hudScrim
                                },
                                borderColor = if (isLoupeZoomed) {
                                    FieldTerminalColors.AmberPhosphor
                                } else {
                                    FieldTerminalColors.AgedManila.copy(alpha = 0.45f)
                                },
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isManualZoomActive = false
                                    isLoupeZoomed = !isLoupeZoomed
                                },
                            ) {
                                TerminalZoomIcon(
                                    isZoomed = isLoupeZoomed,
                                    tint = if (isLoupeZoomed) {
                                        FieldTerminalColors.MatteCharcoal
                                    } else {
                                        FieldTerminalColors.AgedManila
                                    },
                                    size = 16.dp,
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)

                // 3. Single-Row Auto-Scrolling Hotspot Selector Rail
                val railState = rememberLazyListState()
                val selectedSpotIndex = activeScene.hotspots.indexOfFirst { it.id == selectedHotspot?.id }
                LaunchedEffect(activeScene.id, selectedSpotIndex) {
                    if (selectedSpotIndex >= 0) {
                        railState.animateScrollToItem(selectedSpotIndex)
                    }
                }
                LazyRow(
                    state = railState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(FieldTerminalColors.TerminalPanel),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    itemsIndexed(
                        items = activeScene.hotspots,
                        key = { _, spot -> spot.id },
                        contentType = { _, _ -> "hotspot_chip" },
                    ) { idx, spot ->
                        val isSelected = selectedHotspot?.id == spot.id
                        val pinState = hotspotPinState(scenario, spot, caseState)
                        val isComplete = pinState == HotspotPinState.COMPLETE
                        val accent = outlineAccentColor(pinState)
                        val chipInteraction = remember(spot.id) { MutableInteractionSource() }
                        val chipBg by animateColorAsState(
                            targetValue = if (isSelected) {
                                FieldTerminalColors.TerminalPanelRaised
                            } else {
                                FieldTerminalColors.MatteCharcoal
                            },
                            animationSpec = tween(160),
                            label = "hotspotRailBg",
                        )
                        val chipBorder by animateColorAsState(
                            targetValue = when {
                                isSelected -> accent
                                isComplete -> MutedCompleteGreen.copy(alpha = 0.35f)
                                else -> FieldTerminalColors.TerminalBorder
                            },
                            animationSpec = tween(160),
                            label = "hotspotRailBorder",
                        )

                        Row(
                            modifier = Modifier
                                .tactilePressScale(chipInteraction, pressedScale = 0.95f)
                                .heightIn(min = 32.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(chipBg)
                                .border(
                                    width = if (isSelected) 1.4.dp else 1.dp,
                                    color = chipBorder,
                                    shape = RoundedCornerShape(4.dp),
                                )
                                .clickable(
                                    interactionSource = chipInteraction,
                                    indication = null,
                                    role = Role.Tab,
                                ) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isManualZoomActive = false
                                    onSelectHotspot(spot.id)
                                }
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (isComplete) "✓" else "${idx + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                            )
                            Text(
                                text = spot.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    isSelected -> FieldTerminalColors.AgedManila
                                    isComplete -> MutedCompleteGreen
                                    else -> FieldTerminalColors.TerminalTextMuted
                                },
                                maxLines = 1,
                            )
                        }
                    }
                }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HotspotInspectionCard(
    scenario: CaseScenario,
    sceneResource: DrawableResource,
    hotspot: SceneHotspotSpec,
    caseState: CaseState,
    isLoupeZoomed: Boolean,
    onToggleLoupe: () -> Unit,
    onLaunchLabScan: () -> Unit,
    onExtractWords: (wordIds: List<String>) -> Unit,
    nextStop: Pair<SceneTableauSpec, SceneHotspotSpec>?,
    onGoToNextStop: (SceneTableauSpec, SceneHotspotSpec) -> Unit,
    onJumpToDeduce: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val isWordsUnlocked = hotspot.isWordsUnlocked(caseState)
    val clueText = hotspot.activeClueText(caseState)
    val extractableTokens = hotspot.extractableWordIds.mapNotNull { scenario.wordById(it) }
    val uncollectedIds = extractableTokens.filter { it.id !in caseState.collectedWordIds }.map { it.id }

    val isPaperCard =
        hotspot.kind == HotspotKind.SPEECH || hotspot.kind == HotspotKind.POCKET || hotspot.kind == HotspotKind.NOTE
    val isVisualCard = hotspot.kind == HotspotKind.VISUAL
    val cardBg = if (isPaperCard) FieldTerminalColors.AgedManila else FieldTerminalColors.TerminalPanel
    val primaryInk = if (isPaperCard) FieldTerminalColors.DossierInk else FieldTerminalColors.AgedManila
    val mutedInk = if (isPaperCard) FieldTerminalColors.DossierInkMuted else FieldTerminalColors.TerminalTextMuted
    val solvedInk = if (isPaperCard) FieldTerminalColors.SolvedInk else FieldTerminalColors.NominalPhosphor
    val stripeAccent = when {
        !isWordsUnlocked -> FieldTerminalColors.SkepticalTeal
        uncollectedIds.isEmpty() -> solvedInk
        isPaperCard -> FieldTerminalColors.ClassifiedStamp
        else -> FieldTerminalColors.AmberPhosphor
    }
    val subtleBorder = if (isPaperCard) {
        FieldTerminalColors.AgedManilaBorder
    } else {
        FieldTerminalColors.TerminalBorder
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = cardBg,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, subtleBorder),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    // Left semantic accent stripe without IntrinsicSize.Min so multi-line FlowRows never clip.
                    drawRect(
                        color = stripeAccent,
                        topLeft = Offset.Zero,
                        size = Size(3.5.dp.toPx(), size.height),
                    )
                }
                .padding(start = 15.dp, end = 12.dp, top = 11.dp, bottom = 11.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = hotspot.kind.badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        isPaperCard -> FieldTerminalColors.ClassifiedStamp
                        isVisualCard -> FieldTerminalColors.AmberPhosphor
                        else -> FieldTerminalColors.SkepticalTeal
                    },
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )
                val statusLabel = when {
                    !isWordsUnlocked -> "SCAN REQUIRED"
                    extractableTokens.isEmpty() -> "OBSERVED ✓"
                    uncollectedIds.isEmpty() -> "SAVED ✓"
                    else -> "+${uncollectedIds.size} NEW"
                }
                val statusTint = when {
                    !isWordsUnlocked -> FieldTerminalColors.SkepticalTeal
                    uncollectedIds.isEmpty() -> solvedInk
                    else -> if (isPaperCard) FieldTerminalColors.CautionInk else FieldTerminalColors.AmberPhosphor
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusTint,
                    modifier = Modifier
                        .background(statusTint.copy(alpha = 0.12f), RoundedCornerShape(3.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(11.dp),
                verticalAlignment = Alignment.Top,
            ) {
                val imageRes = when {
                    hotspot.portraitAssetKey != null -> DossierAssetRegistry.resolvePortrait(
                        hotspot.portraitAssetKey,
                    )

                    hotspot.artifactAssetKey != null -> DossierAssetRegistry.resolveArtifact(
                        hotspot.artifactAssetKey,
                    )

                    else -> null
                }
                if (imageRes != null) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .background(
                                if (isPaperCard) Color(0xFFD5C8A8) else FieldTerminalColors.MatteCharcoal,
                                RoundedCornerShape(3.dp),
                            )
                            .border(
                                1.dp,
                                if (isPaperCard) {
                                    FieldTerminalColors.AgedManilaBorder
                                } else {
                                    FieldTerminalColors.TerminalBorder
                                },
                                RoundedCornerShape(3.dp),
                            )
                            .padding(2.dp),
                    ) {
                        Image(
                            painter = painterResource(imageRes),
                            contentDescription = hotspot.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(2.dp)),
                        )
                    }
                } else {
                    // Live cropped optical loupe from the freeze-frame image itself!
                    SceneLoupeThumbnail(
                        sceneResource = sceneResource,
                        focusX = hotspot.xFraction,
                        focusY = hotspot.yFraction,
                        zoomScale = hotspot.zoomScale.coerceAtLeast(2.4f),
                        contentDescription = hotspot.label,
                        isLoupeActive = isLoupeZoomed,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleLoupe()
                        },
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = hotspot.speakerName?.takeIf { it.isNotBlank() } ?: hotspot.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = primaryInk,
                    )
                    if (!hotspot.speakerRole.isNullOrBlank()) {
                        Text(
                            text = hotspot.speakerRole,
                            style = MaterialTheme.typography.labelSmall,
                            color = mutedInk,
                        )
                    }
                    val currentOnExtractWords by rememberUpdatedState(onExtractWords)
                    val highlightedClueText = remember(
                        clueText,
                        isWordsUnlocked,
                        extractableTokens,
                        caseState.collectedWordIds,
                        isPaperCard,
                    ) {
                        buildHighlightedClueText(
                            rawText = clueText,
                            tokens = if (isWordsUnlocked) extractableTokens else emptyList(),
                            collectedIds = caseState.collectedWordIds,
                            isPaperCard = isPaperCard,
                            onTapWord = { wordId ->
                                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                currentOnExtractWords(listOf(wordId))
                            },
                        )
                    }
                    Text(
                        text = highlightedClueText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = primaryInk,
                    )
                }
            }

            if (!isWordsUnlocked && hotspot.benchPuzzle != null) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        onLaunchLabScan()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FieldTerminalColors.SkepticalTeal,
                        contentColor = FieldTerminalColors.MatteCharcoal,
                    ),
                ) {
                    Text(
                        text = "RUN ${hotspot.benchPuzzle.type.toolName} ›",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            } else if (extractableTokens.isNotEmpty()) {
                HorizontalDivider(
                    color = subtleBorder.copy(alpha = 0.7f),
                    thickness = 1.dp,
                )

                val hasUncollectedSceneMark = hotspot.wordMarks.any { it.wordId in uncollectedIds }
                if (uncollectedIds.size > 1 || hasUncollectedSceneMark) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (hasUncollectedSceneMark) {
                                "COLLECT BELOW OR ZOOM & TAP IN SCENE"
                            } else {
                                "WORD BANK PICKUPS"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = mutedInk,
                            modifier = Modifier.weight(1f),
                        )
                        if (uncollectedIds.size > 1) {
                            TerminalChip(
                                text = "COLLECT ALL +${uncollectedIds.size}",
                                contentColor = FieldTerminalColors.MatteCharcoal,
                                containerColor = FieldTerminalColors.AmberPhosphor,
                                borderColor = FieldTerminalColors.AmberPhosphor,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                    onExtractWords(uncollectedIds)
                                },
                                minHeight = 32.dp,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    extractableTokens.forEach { token ->
                        val isCollected = token.id in caseState.collectedWordIds
                        val catAccent = wordCategoryColor(token.category)
                        val collectedInk = if (isPaperCard) {
                            FieldTerminalColors.SolvedInk
                        } else {
                            FieldTerminalColors.NominalPhosphor
                        }
                        val chipInteraction = remember(token.id) { MutableInteractionSource() }
                        val wasCollected = remember(token.id) { BooleanArray(1) { isCollected } }
                        var collectPopEpoch by remember(token.id) { mutableIntStateOf(0) }
                        SideEffect {
                            if (isCollected && !wasCollected[0]) {
                                collectPopEpoch++
                            }
                            wasCollected[0] = isCollected
                        }
                        val popScaleState = rememberPopScale(triggerKey = collectPopEpoch, peakScale = 1.13f)
                        val chipBg by animateColorAsState(
                            targetValue = when {
                                isCollected && isPaperCard -> FieldTerminalColors.SolvedPaper
                                isCollected -> Color(0xFF132A1C)
                                isPaperCard -> FieldTerminalColors.DossierInk
                                else -> FieldTerminalColors.MatteCharcoal
                            },
                            animationSpec = tween(180),
                            label = "wordChipBg",
                        )
                        val chipBorder by animateColorAsState(
                            targetValue = if (isCollected) {
                                collectedInk.copy(alpha = 0.65f)
                            } else {
                                catAccent.copy(alpha = 0.85f)
                            },
                            animationSpec = tween(180),
                            label = "wordChipBorder",
                        )
                        Row(
                            modifier = Modifier
                                .graphicsLayer {
                                    val s = popScaleState.value
                                    scaleX = s
                                    scaleY = s
                                }
                                .tactilePressScale(chipInteraction, pressedScale = 0.93f)
                                .heightIn(min = 36.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(chipBg)
                                .border(1.dp, chipBorder, RoundedCornerShape(3.dp))
                                .clickable(
                                    interactionSource = chipInteraction,
                                    indication = null,
                                    enabled = !isCollected,
                                    role = Role.Button,
                                ) {
                                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                    onExtractWords(listOf(token.id))
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isCollected) collectedInk else catAccent),
                            )
                            Text(
                                text = token.category.shortTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isCollected) collectedInk else catAccent,
                            )
                            Text(
                                text = if (isCollected) "${token.text} ✓" else "+ ${token.text}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isCollected) collectedInk else FieldTerminalColors.AgedManila,
                            )
                        }
                    }
                }
            }

            // Once this clue has nothing left to give, hand the player their next move instead
            // of sending them back up to hunt for an unvisited pin.
            if (isWordsUnlocked && uncollectedIds.isEmpty()) {
                val goesToDeduce = nextStop == null
                val (nextScene, nextSpot) = nextStop ?: (null to null)
                val label = when {
                    nextSpot == null -> "ALL CLUES FOUND — START DEDUCING ›"

                    nextScene?.id != caseState.activeSceneId ->
                        "NEXT SCENE: ${nextScene?.shortTabLabel} ›"

                    else -> "NEXT CLUE: ${nextSpot.label} ›"
                }
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        if (nextScene != null && nextSpot != null) {
                            onGoToNextStop(
                                nextScene,
                                nextSpot,
                            )
                        } else {
                            onJumpToDeduce()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp),
                    shape = RoundedCornerShape(3.dp),
                    colors = if (goesToDeduce) {
                        ButtonDefaults.buttonColors(
                            containerColor = FieldTerminalColors.AmberPhosphor,
                            contentColor = FieldTerminalColors.MatteCharcoal,
                        )
                    } else if (isPaperCard) {
                        ButtonDefaults.buttonColors(
                            containerColor = FieldTerminalColors.DossierInk,
                            contentColor = FieldTerminalColors.AmberPhosphor,
                        )
                    } else {
                        ButtonDefaults.buttonColors(
                            containerColor = FieldTerminalColors.TerminalPanelRaised,
                            contentColor = FieldTerminalColors.AmberPhosphor,
                        )
                    },
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

private fun buildHighlightedClueText(
    rawText: String,
    tokens: List<WordTokenSpec>,
    collectedIds: List<String>,
    isPaperCard: Boolean,
    onTapWord: (wordId: String) -> Unit,
) = buildAnnotatedString {
    append(rawText)
    val upperRaw = rawText.uppercase()
    tokens.forEach { token ->
        val needle = token.text.uppercase()
        var startIdx = upperRaw.indexOf(needle)
        val isCollected = token.id in collectedIds
        val highlightColor = when {
            isCollected && isPaperCard -> FieldTerminalColors.SolvedInk
            isCollected -> FieldTerminalColors.NominalPhosphor
            isPaperCard -> FieldTerminalColors.ClassifiedStamp
            else -> FieldTerminalColors.AmberPhosphor
        }
        val highlightBg = when {
            isCollected && isPaperCard -> Color(0x552E7D32)
            isCollected -> Color(0x334ADE80)
            isPaperCard -> Color(0x38D97706)
            else -> Color(0x33F59E0B)
        }
        val style = SpanStyle(
            color = highlightColor,
            background = highlightBg,
            fontWeight = FontWeight.Bold,
            textDecoration = if (isCollected) TextDecoration.None else TextDecoration.Underline,
        )
        while (startIdx >= 0) {
            val end = startIdx + needle.length
            if (isCollected) {
                addStyle(style = style, start = startIdx, end = end)
            } else {
                // Golden-Idol style: the highlighted word in the quote is itself the pickup.
                addLink(
                    LinkAnnotation.Clickable(
                        tag = token.id,
                        styles = TextLinkStyles(style = style),
                    ) { onTapWord(token.id) },
                    start = startIdx,
                    end = end,
                )
            }
            startIdx = upperRaw.indexOf(needle, end)
        }
    }
}

/** Scene / zoom readout above the stage. Reads [zoomLabel] here so zoom changes recompose only this. */
@Composable
private fun SceneTelemetryLabel(
    loupeHotspotLabel: String?,
    isManualZoomActive: Boolean,
    scene: SceneTableauSpec,
    zoomLabel: () -> Float,
    modifier: Modifier = Modifier,
) {
    Text(
        text = when {
            loupeHotspotLabel != null -> "LOUPE ${zoomLabel()}× · $loupeHotspotLabel"
            isManualZoomActive -> "ZOOM ${zoomLabel()}× · ${scene.shortTabLabel}"
            else -> scene.title.uppercase()
        },
        style = MaterialTheme.typography.labelSmall,
        color = if (loupeHotspotLabel != null || isManualZoomActive) {
            FieldTerminalColors.AmberPhosphor
        } else {
            FieldTerminalColors.TerminalTextMuted
        },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/**
 * Live cropped optical loupe showing the exact region of the freeze-frame scene image
 * centered on ([focusX], [focusY]). Tapping toggles the main tableau's loupe zoom.
 */
@Composable
private fun SceneLoupeThumbnail(
    sceneResource: DrawableResource,
    focusX: Float,
    focusY: Float,
    zoomScale: Float,
    contentDescription: String,
    isLoupeActive: Boolean,
    onClick: () -> Unit,
) {
    val painter = painterResource(sceneResource)
    Box(
        modifier = Modifier
            .size(76.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(FieldTerminalColors.MatteCharcoal)
            .border(
                width = if (isLoupeActive) 1.8.dp else 1.2.dp,
                color = if (isLoupeActive) {
                    FieldTerminalColors.AmberPhosphor
                } else {
                    FieldTerminalColors.AmberPhosphorMuted
                },
                shape = RoundedCornerShape(3.dp),
            )
            .semantics { this.contentDescription = contentDescription }
            .clickable(role = Role.Button, onClick = onClick)
            .clipToBounds(),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Draw the full scene painter directly with translation + scale inside clipRect so
            // edge hotspots (e.g. x=0.86) are never pre-clipped to the square box bounds.
            val intrinsic = painter.intrinsicSize
            val imageAspect = if (intrinsic.isSpecified && intrinsic.width > 0f && intrinsic.height > 0f) {
                intrinsic.width / intrinsic.height
            } else {
                16f / 9f
            }
            val boxAspect = if (size.height > 0f) size.width / size.height else 1f
            val baseW: Float
            val baseH: Float
            if (imageAspect >= boxAspect) {
                baseH = size.height
                baseW = baseH * imageAspect
            } else {
                baseW = size.width
                baseH = baseW / imageAspect
            }
            val effectiveZoom = zoomScale.coerceAtLeast(1f)
            val scaledW = baseW * effectiveZoom
            val scaledH = baseH * effectiveZoom
            val left = (size.width / 2f - focusX * scaledW).coerceIn(size.width - scaledW, 0f)
            val top = (size.height / 2f - focusY * scaledH).coerceIn(size.height - scaledH, 0f)

            clipRect {
                with(painter) {
                    translate(left = left, top = top) {
                        draw(size = Size(scaledW, scaledH))
                    }
                }
            }

            val inset = 5.dp.toPx()
            val leg = 9.dp.toPx()
            val strokeW = 1.4.dp.toPx()
            val amber = FieldTerminalColors.AmberPhosphor.copy(alpha = 0.85f)
            drawLine(amber, Offset(inset, inset), Offset(inset + leg, inset), strokeW)
            drawLine(amber, Offset(inset, inset), Offset(inset, inset + leg), strokeW)
            drawLine(amber, Offset(size.width - inset, inset), Offset(size.width - inset - leg, inset), strokeW)
            drawLine(amber, Offset(size.width - inset, inset), Offset(size.width - inset, inset + leg), strokeW)
            drawLine(amber, Offset(inset, size.height - inset), Offset(inset + leg, size.height - inset), strokeW)
            drawLine(amber, Offset(inset, size.height - inset), Offset(inset, size.height - inset - leg), strokeW)
            drawLine(
                amber,
                Offset(size.width - inset, size.height - inset),
                Offset(size.width - inset - leg, size.height - inset),
                strokeW,
            )
            drawLine(
                amber,
                Offset(size.width - inset, size.height - inset),
                Offset(size.width - inset, size.height - inset - leg),
                strokeW,
            )
        }
    }
}

private fun outlineAccentColor(pinState: HotspotPinState): Color = when (pinState) {
    HotspotPinState.UNINSPECTED -> FieldTerminalColors.AmberPhosphor
    HotspotPinState.PENDING -> FieldTerminalColors.SkepticalTeal
    HotspotPinState.COMPLETE -> MutedCompleteGreen
}

/**
 * Draws a clue's hand-traced phosphor contour(s) with zero opaque interior fill:
 * 1) Dark contrast cushion so bright strokes stay crisp over both light parchment and dark shadows
 * 2) Soft double phosphor bloom for a backlit forensic light-table edge
 * 3) Crisp hairline core stroke (dashed for pending forensic/word clues)
 * 4) Optional traveling specular shimmer (uninspected) and brief selection trace-lock highlight
 */
private fun DrawScope.drawHotspotOutlines(
    spot: SceneHotspotSpec,
    transform: ViewportTransform,
    accent: Color,
    coreAlpha: Float,
    bloomAlpha: Float,
    cushionAlpha: Float,
    coreWidthPx: Float,
    dashEffect: PathEffect?,
    shimmerPhase: Float?,
    lockSweepProgress: Float,
    scratchPath: Path,
    shimmerSegmentPath: Path,
    pathMeasure: PathMeasure,
) {
    if (spot.outlines.isEmpty()) {
        val center = transform.imageToViewport(spot.xFraction, spot.yFraction)
        val radius = 16.dp.toPx()
        drawCircle(
            color = FieldTerminalColors.MatteCharcoal.copy(alpha = cushionAlpha),
            radius = radius,
            center = center,
            style = Stroke(width = coreWidthPx * 2.2f),
        )
        drawCircle(
            color = accent.copy(alpha = bloomAlpha),
            radius = radius,
            center = center,
            style = Stroke(width = coreWidthPx * 3.2f),
        )
        drawCircle(
            color = accent.copy(alpha = coreAlpha),
            radius = radius,
            center = center,
            style = Stroke(width = coreWidthPx, pathEffect = dashEffect),
        )
        return
    }

    val cap = StrokeCap.Round
    val join = StrokeJoin.Round

    spot.outlines.forEach { outline ->
        drawSingleClueOutline(
            outline = outline,
            transform = transform,
            accent = accent,
            coreAlpha = coreAlpha,
            bloomAlpha = bloomAlpha,
            cushionAlpha = cushionAlpha,
            coreWidthPx = coreWidthPx,
            dashEffect = dashEffect,
            shimmerPhase = shimmerPhase,
            lockSweepProgress = lockSweepProgress,
            cap = cap,
            join = join,
            scratchPath = scratchPath,
            shimmerSegmentPath = shimmerSegmentPath,
            pathMeasure = pathMeasure,
        )
    }
}

// Sequential draw passes (cushion, bloom, core, shimmer, lock sweep) for one outline.
@Suppress("LongMethod")
private fun DrawScope.drawSingleClueOutline(
    outline: ClueOutline,
    transform: ViewportTransform,
    accent: Color,
    coreAlpha: Float,
    bloomAlpha: Float,
    cushionAlpha: Float,
    coreWidthPx: Float,
    dashEffect: PathEffect?,
    shimmerPhase: Float?,
    lockSweepProgress: Float,
    cap: StrokeCap,
    join: StrokeJoin,
    scratchPath: Path,
    shimmerSegmentPath: Path,
    pathMeasure: PathMeasure,
) {
    buildOutlinePath(outline = outline, transform = transform, outPath = scratchPath)

    // 1. Subtle dark ink contrast cushion
    if (cushionAlpha > 0.01f) {
        drawPath(
            path = scratchPath,
            color = FieldTerminalColors.MatteCharcoal.copy(alpha = cushionAlpha.coerceIn(0f, 1f)),
            style = Stroke(width = coreWidthPx * 2.2f, cap = cap, join = join),
        )
    }

    // 2. Two-tier soft phosphor outer bloom
    if (bloomAlpha > 0.01f) {
        drawPath(
            path = scratchPath,
            color = accent.copy(alpha = (bloomAlpha * 0.72f).coerceIn(0f, 1f)),
            style = Stroke(width = coreWidthPx * 3.6f, cap = cap, join = join),
        )
        drawPath(
            path = scratchPath,
            color = accent.copy(alpha = (bloomAlpha * 1.45f).coerceIn(0f, 1f)),
            style = Stroke(width = coreWidthPx * 1.9f, cap = cap, join = join),
        )
    }

    // 3. Crisp hairline core contour
    drawPath(
        path = scratchPath,
        color = accent.copy(alpha = coreAlpha.coerceIn(0f, 1f)),
        style = Stroke(
            width = coreWidthPx,
            cap = cap,
            join = join,
            pathEffect = dashEffect,
        ),
    )

    // 4. Delicate traveling specular glint along uninspected silhouettes
    if (shimmerPhase != null && coreAlpha > 0.1f) {
        pathMeasure.setPath(scratchPath, forceClosed = false)
        val totalLen = pathMeasure.length
        if (totalLen > 12f) {
            val segLen = totalLen * 0.14f
            val startDist = (shimmerPhase % 1f) * totalLen
            val endDist = startDist + segLen
            shimmerSegmentPath.reset()
            if (endDist <= totalLen) {
                pathMeasure.getSegment(startDist, endDist, shimmerSegmentPath, startWithMoveTo = true)
            } else {
                pathMeasure.getSegment(startDist, totalLen, shimmerSegmentPath, startWithMoveTo = true)
                if (outline.closed) {
                    pathMeasure.getSegment(0f, endDist - totalLen, shimmerSegmentPath, startWithMoveTo = true)
                }
            }
            drawPath(
                path = shimmerSegmentPath,
                color = FieldTerminalColors.AgedManila.copy(alpha = (0.58f * coreAlpha).coerceIn(0f, 1f)),
                style = Stroke(width = coreWidthPx * 1.15f, cap = cap, join = join),
            )
        }
    }

    // 5. Brief warm rim highlight sweeping around the contour on selection lock-in
    if (lockSweepProgress < 0.99f && coreAlpha > 0.1f) {
        pathMeasure.setPath(scratchPath, forceClosed = false)
        val totalLen = pathMeasure.length
        if (totalLen > 12f) {
            val fadeOut = (1f - lockSweepProgress).coerceIn(0f, 1f)
            val sweepEnd = (lockSweepProgress * totalLen).coerceAtLeast(1f)
            val sweepStart = (sweepEnd - totalLen * 0.35f).coerceAtLeast(0f)
            shimmerSegmentPath.reset()
            pathMeasure.getSegment(sweepStart, sweepEnd, shimmerSegmentPath, startWithMoveTo = true)
            drawPath(
                path = shimmerSegmentPath,
                color = FieldTerminalColors.AgedManila.copy(alpha = (0.85f * fadeOut * coreAlpha).coerceIn(0f, 1f)),
                style = Stroke(width = coreWidthPx * 1.35f, cap = cap, join = join),
            )
        }
    }
}

private enum class HotspotPinState {
    /** Never opened yet — highest-priority attention cue (amber breathing contour). */
    UNINSPECTED,

    /** Opened / scanned, but still has unextracted words or a pending lab scan (teal). */
    PENDING,

    /** 100% word-extracted and any lab scan completed (muted green checkmark). */
    COMPLETE,
}

private fun hotspotPinState(scenario: CaseScenario, spot: SceneHotspotSpec, caseState: CaseState): HotspotPinState =
    when {
        scenario.isHotspotComplete(spot, caseState) -> HotspotPinState.COMPLETE
        spot.id !in caseState.inspectedHotspotIds -> HotspotPinState.UNINSPECTED
        else -> HotspotPinState.PENDING
    }

private val MutedCompleteGreen = Color(0xFF4F9A6A)
