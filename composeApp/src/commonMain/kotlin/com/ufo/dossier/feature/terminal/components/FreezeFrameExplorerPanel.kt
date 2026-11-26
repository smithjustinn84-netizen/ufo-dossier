package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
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
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.assets.DossierAssetRegistry
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.components.TerminalChip
import com.ufo.dossier.core.designsystem.components.rememberPopScale
import com.ufo.dossier.core.designsystem.components.rememberRadarPulse
import com.ufo.dossier.core.designsystem.components.tactilePressScale
import com.ufo.dossier.core.designsystem.shader.opticalLoupeEffect
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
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

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // 1. Scene Switcher Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            scenario.scenes.forEach { scene ->
                val isSelected = scene.id == activeScene.id
                val done = scene.hotspots.count { scenario.isHotspotComplete(it, caseState) }
                val total = scene.hotspots.size
                val allDone = done == total
                val tabInteraction = remember(scene.id) { MutableInteractionSource() }
                val tabBg by animateColorAsState(
                    targetValue = if (isSelected) FieldTerminalColors.AmberPhosphor else FieldTerminalColors.TerminalPanel,
                    animationSpec = tween(160),
                    label = "sceneTabBg",
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .tactilePressScale(tabInteraction, pressedScale = 0.96f)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(tabBg)
                        .border(
                            1.dp,
                            when {
                                isSelected -> FieldTerminalColors.AmberPhosphor
                                allDone -> FieldTerminalColors.NominalPhosphor.copy(alpha = 0.6f)
                                else -> FieldTerminalColors.TerminalBorder
                            },
                            RoundedCornerShape(3.dp),
                        )
                        .clickable(
                            interactionSource = tabInteraction,
                            indication = null,
                            role = Role.Tab,
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectScene(scene.id)
                        }
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = scene.shortTabLabel,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) FieldTerminalColors.MatteCharcoal else FieldTerminalColors.AgedManila,
                    )
                    Text(
                        text = if (allDone) "$done/$total ✓" else "$done/$total CLUES",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            isSelected -> FieldTerminalColors.MatteCharcoal.copy(alpha = 0.75f)
                            allDone -> FieldTerminalColors.NominalPhosphor
                            else -> FieldTerminalColors.TerminalTextMuted
                        },
                    )
                }
            }
        }

        // 2. Interactive Freeze-Frame Tableau with Reticle Pins, Optical Loupe Zoom & Free Pinch/Pan
        var isLoupeZoomed by remember(activeScene.id) { mutableStateOf(false) }
        var isManualZoomActive by remember(activeScene.id) { mutableStateOf(false) }
        var manualScale by remember(activeScene.id) { mutableFloatStateOf(1f) }
        var manualOffsetXFrac by remember(activeScene.id) { mutableFloatStateOf(0f) }
        var manualOffsetYFrac by remember(activeScene.id) { mutableFloatStateOf(0f) }
        val scaleAnim = remember(activeScene.id) { Animatable(1f) }
        val offsetXAnim = remember(activeScene.id) { Animatable(0f) }
        val offsetYAnim = remember(activeScene.id) { Animatable(0f) }

        var showHints by rememberSaveable { mutableStateOf(true) }
        var sceneRevealed by remember(activeScene.id) { mutableStateOf(false) }
        LaunchedEffect(activeScene.id) {
            sceneRevealed = false
            delay(260L)
            sceneRevealed = true
        }
        val hintsAlphaState = animateFloatAsState(
            targetValue = if (showHints && sceneRevealed) 1f else 0f,
            animationSpec = tween(durationMillis = if (showHints) 340 else 200),
            label = "freezeFrameHintsAlpha",
        )
        val hintsInteractive by remember(showHints) {
            derivedStateOf { showHints && hintsAlphaState.value > 0.25f }
        }
        val radarPulseState = rememberRadarPulse(durationMillis = 1900)

        val targetScale = if (isLoupeZoomed && selectedHotspot != null) {
            selectedHotspot.zoomScale.coerceIn(1.6f, 3.0f)
        } else {
            1f
        }
        val targetFocusX = selectedHotspot?.let { spot ->
            if (spot.wordMarks.isEmpty()) spot.xFraction
            else (spot.xFraction + spot.wordMarks.map { it.x + it.width / 2f }.average().toFloat()) / 2f
        } ?: 0.5f
        val targetFocusY = selectedHotspot?.let { spot ->
            if (spot.wordMarks.isEmpty()) spot.yFraction
            else (spot.yFraction + spot.wordMarks.map { it.y + it.height / 2f }.average().toFloat()) / 2f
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

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = FieldTerminalColors.TerminalPanel,
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(1.4.dp, FieldTerminalColors.AmberPhosphorMuted),
        ) {
            Column {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        .clipToBounds(),
                ) {
                    val density = LocalDensity.current
                    val widthPx = constraints.maxWidth.toFloat()
                    val heightPx = constraints.maxHeight.toFloat()
                    val edgePx = with(density) { 6.dp.toPx() }
                    val captionHeightPx = remember(activeScene.id) {
                        mutableIntStateOf(with(density) { 54.dp.roundToPx() })
                    }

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

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(activeScene.id, widthPx, heightPx) {
                                awaitEachGesture {
                                    var zoomAccum = 1f
                                    var panAccum = Offset.Zero
                                    var pastTouchSlop = false
                                    val touchSlop = viewConfiguration.touchSlop

                                    awaitFirstDown(requireUnconsumed = false)
                                    do {
                                        val event = awaitPointerEvent()
                                        val canceled = event.changes.any { it.isConsumed }
                                        if (!canceled) {
                                            val pressedCount = event.changes.count { it.pressed }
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
                                                        val scaleRatio = if (currentScale > 0f) newScale / currentScale else 1f
                                                        val currentTx = activeTx()
                                                        val currentTy = activeTy()
                                                        val centroidFromCenter = Offset(
                                                            x = centroid.x - widthPx / 2f,
                                                            y = centroid.y - heightPx / 2f,
                                                        )
                                                        val rawTx = currentTx * scaleRatio + centroidFromCenter.x * (1f - scaleRatio) + panChange.x
                                                        val rawTy = currentTy * scaleRatio + centroidFromCenter.y * (1f - scaleRatio) + panChange.y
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
                                                            manualOffsetXFrac = if (widthPx > 0f) clampedTx / widthPx else 0f
                                                            manualOffsetYFrac = if (heightPx > 0f) clampedTy / heightPx else 0f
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
                                    } while (!canceled && event.changes.any { it.pressed })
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
                                painter = painterResource(sceneResource),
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
                        // Light vignette only when hints/caption are visible so the raw illustration stays crisp.
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { alpha = hintsAlphaState.value }
                                .background(
                                    Brush.verticalGradient(
                                        0f to Color(0x800D100E),
                                        0.14f to Color.Transparent,
                                        0.65f to Color.Transparent,
                                        1f to Color(0xE60D100E),
                                    ),
                                ),
                        )

                        if (isLoupeZoomed && selectedHotspot != null) {
                            // Subtle optical CRT scanlines in Loupe mode
                            CrtScanlineOverlay(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { alpha = hintsAlphaState.value },
                                lineAlpha = 0.08f,
                            )

                            // Optical targeting reticle with lock-in bracket animation
                            val bracketSpread = remember(selectedHotspot.id, isLoupeZoomed) { Animatable(1.65f) }
                            LaunchedEffect(selectedHotspot.id, isLoupeZoomed) {
                                bracketSpread.snapTo(1.65f)
                                bracketSpread.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                )
                            }
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { alpha = hintsAlphaState.value },
                            ) {
                                val scale = activeScale()
                                val tx = activeTx()
                                val ty = activeTy()
                                val reticleX = 0.5f * widthPx + (selectedHotspot.xFraction - 0.5f) * widthPx * scale + tx
                                val reticleY = 0.5f * heightPx + (selectedHotspot.yFraction - 0.5f) * heightPx * scale + ty
                                val halfBox = 34.dp.toPx() * bracketSpread.value
                                val bracket = 11.dp.toPx()
                                val strokeW = 2.dp.toPx()
                                val amber = FieldTerminalColors.AmberPhosphor
                                val left = reticleX - halfBox
                                val right = reticleX + halfBox
                                val top = reticleY - halfBox
                                val bottom = reticleY + halfBox

                                // Corner L-brackets
                                drawLine(amber, Offset(left, top), Offset(left + bracket, top), strokeW)
                                drawLine(amber, Offset(left, top), Offset(left, top + bracket), strokeW)
                                drawLine(amber, Offset(right, top), Offset(right - bracket, top), strokeW)
                                drawLine(amber, Offset(right, top), Offset(right, top + bracket), strokeW)
                                drawLine(amber, Offset(left, bottom), Offset(left + bracket, bottom), strokeW)
                                drawLine(amber, Offset(left, bottom), Offset(left, bottom - bracket), strokeW)
                                drawLine(amber, Offset(right, bottom), Offset(right - bracket, bottom), strokeW)
                                drawLine(amber, Offset(right, bottom), Offset(right, bottom - bracket), strokeW)

                                // Subtle center dot & outer ring
                                drawCircle(
                                    color = amber.copy(alpha = 0.35f),
                                    radius = 6.dp.toPx(),
                                    center = Offset(reticleX, reticleY),
                                    style = Stroke(width = 1.2.dp.toPx()),
                                )
                                drawCircle(
                                    color = amber,
                                    radius = 2.dp.toPx(),
                                    center = Offset(reticleX, reticleY),
                                )
                            }

                            // Words lettered in the art itself: collect them by tapping the picture.
                            val marksLive = selectedHotspot.isWordsUnlocked(caseState) && !caseState.caseClosed
                            selectedHotspot.wordMarks.forEach { mark ->
                                val isCollected = mark.wordId in caseState.collectedWordIds
                                val tint = if (isCollected) FieldTerminalColors.NominalPhosphor else FieldTerminalColors.AmberPhosphor
                                val padPx = with(density) { 5.dp.toPx() }
                                Box(
                                    modifier = Modifier
                                        .layout { measurable, _ ->
                                            val scale = activeScale()
                                            val tx = activeTx()
                                            val ty = activeTy()
                                            val left = 0.5f * widthPx + (mark.x - 0.5f) * widthPx * scale + tx - padPx
                                            val top = 0.5f * heightPx + (mark.y - 0.5f) * heightPx * scale + ty - padPx
                                            val markW = (mark.width * widthPx * scale + padPx * 2).roundToInt().coerceAtLeast(0)
                                            val markH = (mark.height * heightPx * scale + padPx * 2).roundToInt().coerceAtLeast(0)
                                            val placeable = measurable.measure(Constraints.fixed(markW, markH))
                                            layout(markW, markH) {
                                                placeable.place(left.roundToInt(), top.roundToInt())
                                            }
                                        }
                                        .graphicsLayer { alpha = hintsAlphaState.value }
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(tint.copy(alpha = if (isCollected) 0.12f else 0.22f))
                                        .border(1.6.dp, tint, RoundedCornerShape(3.dp))
                                        .clickable(
                                            enabled = hintsInteractive && marksLive && !isCollected,
                                            role = Role.Button,
                                            onClickLabel = scenario.wordById(mark.wordId)?.text,
                                        ) {
                                            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                            onExtractWords(selectedHotspot.id, listOf(mark.wordId))
                                        },
                                )
                            }

                            // Top-left Loupe telemetry badge
                            ZoomTelemetryBadge(
                                prefix = "LOUPE",
                                suffix = " · ${selectedHotspot.label}",
                                scaleProvider = { activeScale() },
                                alphaProvider = { hintsAlphaState.value },
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp),
                            )
                        } else {
                            // High-priority amber radar pulse rings exclusively behind uninspected pins.
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { alpha = hintsAlphaState.value },
                            ) {
                                val radarPulse = radarPulseState.value
                                val captionReservePx = captionHeightPx.intValue.toFloat()
                                val scale = activeScale()
                                val tx = activeTx()
                                val ty = activeTy()
                                val isZoomed = scale > 1.01f
                                activeScene.hotspots.forEach { spot ->
                                    val pinState = hotspotPinState(scenario, spot, caseState)
                                    if (pinState == HotspotPinState.UNINSPECTED) {
                                        val rawX = 0.5f * widthPx + (spot.xFraction - 0.5f) * widthPx * scale + tx
                                        val rawY = 0.5f * heightPx + (spot.yFraction - 0.5f) * heightPx * scale + ty
                                        val cx = if (isZoomed) {
                                            rawX
                                        } else {
                                            rawX.coerceIn(edgePx + 20f, (widthPx - edgePx - 20f).coerceAtLeast(edgePx + 20f))
                                        }
                                        val cy = if (isZoomed) {
                                            rawY
                                        } else {
                                            rawY.coerceIn(edgePx + 16f, (heightPx - captionReservePx - 16f).coerceAtLeast(edgePx + 16f))
                                        }
                                        val outerRadius = 14.dp.toPx() + radarPulse * 24.dp.toPx()
                                        val outerAlpha = ((1f - radarPulse) * 0.65f).coerceIn(0f, 1f)
                                        drawCircle(
                                            color = FieldTerminalColors.AmberPhosphor.copy(alpha = outerAlpha),
                                            radius = outerRadius,
                                            center = Offset(cx, cy),
                                            style = Stroke(width = 2.dp.toPx()),
                                        )
                                        val innerPhase = (radarPulse + 0.5f) % 1f
                                        val innerRadius = 12.dp.toPx() + innerPhase * 18.dp.toPx()
                                        val innerAlpha = ((1f - innerPhase) * 0.35f).coerceIn(0f, 1f)
                                        drawCircle(
                                            color = FieldTerminalColors.AmberPhosphor.copy(alpha = innerAlpha),
                                            radius = innerRadius,
                                            center = Offset(cx, cy),
                                            style = Stroke(width = 1.2.dp.toPx()),
                                        )
                                    }
                                }
                            }

                            // Full-frame reticle pins centred on their hotspot coordinates (density-correct, clamped
                            // at 1x so they never collide with the frame edge or caption, and tracking artwork when zoomed).
                            activeScene.hotspots.forEachIndexed { idx, spot ->
                                val isSelected = selectedHotspot?.id == spot.id
                                val pinState = hotspotPinState(scenario, spot, caseState)
                                val isComplete = pinState == HotspotPinState.COMPLETE
                                val visual = pinVisual(
                                    isSelected = isSelected,
                                    pinState = pinState,
                                )
                                var pinSize by remember(spot.id) { mutableStateOf(IntSize.Zero) }
                                val pinInteraction = remember(spot.id) { MutableInteractionSource() }
                                val selectedScaleState = animateFloatAsState(
                                    targetValue = if (isSelected) 1.07f else 1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                    label = "pinSelectedScale",
                                )

                                Row(
                                    modifier = Modifier
                                        .offset {
                                            val scale = activeScale()
                                            val tx = activeTx()
                                            val ty = activeTy()
                                            val rawX = 0.5f * widthPx + (spot.xFraction - 0.5f) * widthPx * scale + tx - pinSize.width / 2f
                                            val rawY = 0.5f * heightPx + (spot.yFraction - 0.5f) * heightPx * scale + ty - pinSize.height / 2f
                                            if (scale > 1.01f) {
                                                IntOffset(rawX.roundToInt(), rawY.roundToInt())
                                            } else {
                                                val maxX = (widthPx - pinSize.width - edgePx).coerceAtLeast(edgePx)
                                                val maxY = (heightPx - pinSize.height - captionHeightPx.intValue.toFloat()).coerceAtLeast(edgePx)
                                                IntOffset(
                                                    rawX.coerceIn(edgePx, maxX).roundToInt(),
                                                    rawY.coerceIn(edgePx, maxY).roundToInt(),
                                                )
                                            }
                                        }
                                        .onSizeChanged { pinSize = it }
                                        .graphicsLayer {
                                            alpha = hintsAlphaState.value * if (isComplete && !isSelected) 0.82f else 1f
                                            val s = selectedScaleState.value
                                            scaleX = s
                                            scaleY = s
                                        }
                                        .tactilePressScale(pinInteraction, pressedScale = 0.92f)
                                        .shadow(if (isSelected) 6.dp else 2.dp, RoundedCornerShape(14.dp))
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(visual.container)
                                        .border(
                                            when {
                                                isSelected -> 2.dp
                                                isComplete -> 1.dp
                                                else -> 1.5.dp
                                            },
                                            when {
                                                isSelected -> FieldTerminalColors.AgedManila
                                                isComplete -> visual.accent.copy(alpha = 0.55f)
                                                else -> visual.accent
                                            },
                                            RoundedCornerShape(14.dp),
                                        )
                                        .clickable(
                                            interactionSource = pinInteraction,
                                            indication = null,
                                            enabled = hintsInteractive,
                                            role = Role.Button,
                                        ) {
                                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                            if (isSelected) {
                                                isManualZoomActive = false
                                                isLoupeZoomed = true
                                            } else {
                                                onSelectHotspot(spot.id)
                                            }
                                        }
                                        .heightIn(min = 32.dp)
                                        .padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .background(visual.badgeContainer, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = if (isComplete) "✓" else "${idx + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = visual.badgeInk,
                                        )
                                    }
                                    Text(
                                        text = spot.kind.shortCode,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = visual.label,
                                    )
                                }
                            }

                            if (isManualZoomActive) {
                                ZoomTelemetryBadge(
                                    prefix = "ZOOM",
                                    suffix = "",
                                    scaleProvider = { activeScale() },
                                    alphaProvider = { hintsAlphaState.value },
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(8.dp),
                                )
                            }
                        }

                        // Top-right HUD controls: RESET VIEW when manually zoomed/panned, hints toggle, plus Loupe zoom.
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (isManualZoomActive) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(FieldTerminalColors.AmberPhosphor)
                                        .border(1.dp, FieldTerminalColors.AmberPhosphor, RoundedCornerShape(3.dp))
                                        .clickable(role = Role.Button) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            manualScale = 1f
                                            manualOffsetXFrac = 0f
                                            manualOffsetYFrac = 0f
                                            isManualZoomActive = false
                                            isLoupeZoomed = false
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        text = "RESET VIEW",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FieldTerminalColors.MatteCharcoal,
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (showHints) Color(0xCC0D100E) else Color(0x990D100E))
                                    .border(
                                        1.dp,
                                        if (showHints) FieldTerminalColors.AgedManila.copy(alpha = 0.7f) else FieldTerminalColors.AmberPhosphor.copy(alpha = 0.75f),
                                        RoundedCornerShape(3.dp),
                                    )
                                    .clickable(role = Role.Button) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        showHints = !showHints
                                        if (showHints) sceneRevealed = true
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = if (showHints) "HINTS ON" else "HINTS OFF",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (showHints) FieldTerminalColors.AgedManila else FieldTerminalColors.AmberPhosphor,
                                )
                            }
                            if (selectedHotspot != null && !(isLoupeZoomed && isManualZoomActive)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(if (isLoupeZoomed) FieldTerminalColors.AmberPhosphor else Color(0xCC0D100E))
                                        .border(
                                            1.dp,
                                            if (isLoupeZoomed) FieldTerminalColors.AmberPhosphor else FieldTerminalColors.AgedManila.copy(alpha = 0.7f),
                                            RoundedCornerShape(3.dp),
                                        )
                                        .clickable(role = Role.Button) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            isManualZoomActive = false
                                            isLoupeZoomed = !isLoupeZoomed
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        text = if (isLoupeZoomed) "FULL FRAME" else "ZOOM CLUE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isLoupeZoomed) FieldTerminalColors.MatteCharcoal else FieldTerminalColors.AgedManila,
                                    )
                                }
                            }
                        }

                        // Scene caption: one place for title + subtitle (the tab already names the scene).
                        // Its measured height keeps pins from sitting on top of the wrapped caption.
                        // Hidden under loupe or free zoom and faded with hints so the artwork stays unobstructed.
                        if (!isLoupeZoomed && !isManualZoomActive) Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .onSizeChanged { captionHeightPx.intValue = it.height }
                                .graphicsLayer { alpha = hintsAlphaState.value }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Text(
                                text = activeScene.title.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = FieldTerminalColors.AmberPhosphor,
                            )
                            Text(
                                text = activeScene.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = FieldTerminalColors.AgedManila,
                            )
                        }
                    }
                }

                // Quick-select hotspot strip below image for effortless thumb navigation
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    activeScene.hotspots.forEachIndexed { idx, spot ->
                        val isSelected = selectedHotspot?.id == spot.id
                        val pinState = hotspotPinState(scenario, spot, caseState)
                        val isComplete = pinState == HotspotPinState.COMPLETE
                        val visual = pinVisual(
                            isSelected = isSelected,
                            pinState = pinState,
                        )
                        TerminalChip(
                            text = "${if (isComplete) "✓" else "${idx + 1}."} ${spot.label}",
                            contentColor = if (isSelected) visual.label else visual.accentOnDark,
                            containerColor = if (isSelected) visual.container else FieldTerminalColors.MatteCharcoal,
                            borderColor = if (isSelected) {
                                FieldTerminalColors.AgedManila
                            } else {
                                visual.accentOnDark.copy(alpha = if (isComplete) 0.4f else 0.6f)
                            },
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isManualZoomActive = false
                                onSelectHotspot(spot.id)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            horizontalPadding = 9.dp,
                        )
                    }
                }
            }
        }

        // 3. Active Hotspot Inspection & Word Extraction Card
        AnimatedContent(
            targetState = selectedHotspot,
            contentKey = { it?.id },
            transitionSpec = {
                (fadeIn(tween(180)) + slideInVertically(tween(200)) { it / 16 })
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

    val isPaperCard = hotspot.kind == HotspotKind.SPEECH || hotspot.kind == HotspotKind.POCKET || hotspot.kind == HotspotKind.NOTE
    val isVisualCard = hotspot.kind == HotspotKind.VISUAL
    val cardBg = if (isPaperCard) FieldTerminalColors.AgedManila else FieldTerminalColors.TerminalPanel
    val primaryInk = if (isPaperCard) FieldTerminalColors.DossierInk else FieldTerminalColors.AgedManila
    val mutedInk = if (isPaperCard) FieldTerminalColors.DossierInkMuted else FieldTerminalColors.TerminalTextMuted
    val borderTint = when {
        !isWordsUnlocked -> FieldTerminalColors.SkepticalTeal
        uncollectedIds.isEmpty() -> FieldTerminalColors.NominalPhosphor
        isPaperCard -> FieldTerminalColors.AgedManilaBorder
        else -> FieldTerminalColors.AmberPhosphor
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = cardBg,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.5.dp, borderTint),
        shadowElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = hotspot.kind.badge,
                    style = MaterialTheme.typography.labelMedium,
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
                    uncollectedIds.isEmpty() -> "ALL SAVED ✓"
                    else -> "${uncollectedIds.size} NEW WORD${if (uncollectedIds.size == 1) "" else "S"}"
                }
                val statusTint = when {
                    !isWordsUnlocked -> FieldTerminalColors.SkepticalTeal
                    uncollectedIds.isEmpty() -> if (isPaperCard) FieldTerminalColors.SolvedInk else FieldTerminalColors.NominalPhosphor
                    else -> if (isPaperCard) FieldTerminalColors.CautionInk else FieldTerminalColors.AmberPhosphor
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusTint,
                    modifier = Modifier
                        .border(1.dp, statusTint, RoundedCornerShape(2.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(11.dp),
                verticalAlignment = Alignment.Top,
            ) {
                val imageRes = when {
                    hotspot.portraitAssetKey != null -> DossierAssetRegistry.resolvePortrait(hotspot.portraitAssetKey)
                    hotspot.artifactAssetKey != null -> DossierAssetRegistry.resolveArtifact(hotspot.artifactAssetKey)
                    else -> null
                }
                if (imageRes != null) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(if (isPaperCard) Color(0xFFD5C8A8) else FieldTerminalColors.MatteCharcoal, RoundedCornerShape(3.dp))
                            .border(1.2.dp, if (isPaperCard) FieldTerminalColors.DossierInk else FieldTerminalColors.AmberPhosphorMuted, RoundedCornerShape(3.dp))
                            .padding(3.dp),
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
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FieldTerminalColors.SkepticalTeal,
                        contentColor = FieldTerminalColors.MatteCharcoal,
                    ),
                ) {
                    Text(
                        text = "RUN ${hotspot.benchPuzzle.type.toolName} TO REVEAL CLUES",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            } else if (extractableTokens.isNotEmpty()) {
                HorizontalDivider(
                    color = if (isPaperCard) FieldTerminalColors.AgedManilaBorder else FieldTerminalColors.TerminalBorder,
                    thickness = 1.dp,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = when {
                            uncollectedIds.isEmpty() -> "IN YOUR WORD BANK"
                            hotspot.wordMarks.any { it.wordId in uncollectedIds } -> "TAP A WORD — OR ZOOM IN AND TAP IT IN THE SCENE"
                            else -> "TAP A WORD TO COLLECT IT"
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
                            minHeight = 34.dp,
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    extractableTokens.forEach { token ->
                        val isCollected = token.id in caseState.collectedWordIds
                        val catAccent = wordCategoryColor(token.category)
                        val collectedInk = if (isPaperCard) FieldTerminalColors.SolvedInk else FieldTerminalColors.NominalPhosphor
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
                            targetValue = if (isCollected) collectedInk else catAccent,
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
                                .border(
                                    1.2.dp,
                                    chipBorder,
                                    RoundedCornerShape(3.dp),
                                )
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
                            Text(
                                text = token.category.shortTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isCollected) collectedInk else catAccent,
                            )
                            Text(
                                text = if (isCollected) "${token.text} ✓" else "+ ${token.text}",
                                style = MaterialTheme.typography.labelMedium,
                                color = when {
                                    isCollected -> collectedInk
                                    else -> FieldTerminalColors.AgedManila
                                },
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
                        if (nextScene != null && nextSpot != null) onGoToNextStop(nextScene, nextSpot) else onJumpToDeduce()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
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
                color = if (isLoupeActive) FieldTerminalColors.AmberPhosphor else FieldTerminalColors.AmberPhosphorMuted,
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
            drawLine(amber, Offset(size.width - inset, size.height - inset), Offset(size.width - inset - leg, size.height - inset), strokeW)
            drawLine(amber, Offset(size.width - inset, size.height - inset), Offset(size.width - inset, size.height - inset - leg), strokeW)
        }
    }
}

@Composable
private fun ZoomTelemetryBadge(
    prefix: String,
    suffix: String,
    scaleProvider: () -> Float,
    alphaProvider: () -> Float,
    modifier: Modifier = Modifier,
) {
    val zoomLabel = ((scaleProvider() * 10f).roundToInt() / 10f)
    Text(
        text = "$prefix ${zoomLabel}×$suffix",
        style = MaterialTheme.typography.labelSmall,
        color = FieldTerminalColors.AmberPhosphor,
        modifier = modifier
            .graphicsLayer { alpha = alphaProvider() }
            .clip(RoundedCornerShape(3.dp))
            .background(Color(0xCC0D100E))
            .border(1.dp, FieldTerminalColors.AmberPhosphor.copy(alpha = 0.7f), RoundedCornerShape(3.dp))
            .padding(horizontal = 7.dp, vertical = 4.dp),
    )
}

private enum class HotspotPinState {
    /** Never opened yet — highest-priority attention cue (amber radar pulse). */
    UNINSPECTED,

    /** Opened / scanned, but still has unextracted words or a pending lab scan (teal). */
    PENDING,

    /** 100% word-extracted and any lab scan completed (muted green checkmark). */
    COMPLETE,
}

private fun hotspotPinState(
    scenario: CaseScenario,
    spot: SceneHotspotSpec,
    caseState: CaseState,
): HotspotPinState = when {
    scenario.isHotspotComplete(spot, caseState) -> HotspotPinState.COMPLETE
    spot.id !in caseState.inspectedHotspotIds -> HotspotPinState.UNINSPECTED
    else -> HotspotPinState.PENDING
}

private val MutedCompleteGreen = Color(0xFF4F9A6A)
private val MutedCompleteGreenContainer = Color(0xCC111F17)
private val MutedCompleteGreenSelected = Color(0xFF3E7D55)

private data class PinVisual(
    val accent: Color,
    val accentOnDark: Color,
    val container: Color,
    val label: Color,
    val badgeContainer: Color,
    val badgeInk: Color,
)

/**
 * 3-tier pin & chip colour hierarchy:
 * - [HotspotPinState.UNINSPECTED]: amber (high-priority attention cue, paired with amber radar pulse)
 * - [HotspotPinState.PENDING]: teal (inspected / pending scan or unextracted words remaining)
 * - [HotspotPinState.COMPLETE]: muted green checkmark (100% word-extracted & any scan completed)
 */
private fun pinVisual(
    isSelected: Boolean,
    pinState: HotspotPinState,
): PinVisual = when (pinState) {
    HotspotPinState.UNINSPECTED -> if (isSelected) {
        PinVisual(
            accent = FieldTerminalColors.AmberPhosphor,
            accentOnDark = FieldTerminalColors.AmberPhosphor,
            container = FieldTerminalColors.AmberPhosphor,
            label = FieldTerminalColors.MatteCharcoal,
            badgeContainer = FieldTerminalColors.MatteCharcoal,
            badgeInk = FieldTerminalColors.AmberPhosphor,
        )
    } else {
        PinVisual(
            accent = FieldTerminalColors.AmberPhosphor,
            accentOnDark = FieldTerminalColors.AmberPhosphor,
            container = Color(0xE6221A0C),
            label = FieldTerminalColors.AmberPhosphor,
            badgeContainer = FieldTerminalColors.AmberPhosphor,
            badgeInk = FieldTerminalColors.MatteCharcoal,
        )
    }

    HotspotPinState.PENDING -> if (isSelected) {
        PinVisual(
            accent = FieldTerminalColors.SkepticalTeal,
            accentOnDark = FieldTerminalColors.SkepticalTeal,
            container = FieldTerminalColors.SkepticalTeal,
            label = FieldTerminalColors.MatteCharcoal,
            badgeContainer = FieldTerminalColors.MatteCharcoal,
            badgeInk = FieldTerminalColors.SkepticalTeal,
        )
    } else {
        PinVisual(
            accent = FieldTerminalColors.SkepticalTeal,
            accentOnDark = FieldTerminalColors.SkepticalTeal,
            container = Color(0xE60C2224),
            label = FieldTerminalColors.SkepticalTeal,
            badgeContainer = FieldTerminalColors.SkepticalTeal,
            badgeInk = FieldTerminalColors.MatteCharcoal,
        )
    }

    HotspotPinState.COMPLETE -> if (isSelected) {
        PinVisual(
            accent = MutedCompleteGreen,
            accentOnDark = MutedCompleteGreen,
            container = MutedCompleteGreenSelected,
            label = FieldTerminalColors.AgedManila,
            badgeContainer = FieldTerminalColors.MatteCharcoal,
            badgeInk = FieldTerminalColors.NominalPhosphor,
        )
    } else {
        PinVisual(
            accent = MutedCompleteGreen,
            accentOnDark = MutedCompleteGreen,
            container = MutedCompleteGreenContainer,
            label = MutedCompleteGreen,
            badgeContainer = MutedCompleteGreen.copy(alpha = 0.85f),
            badgeInk = FieldTerminalColors.MatteCharcoal,
        )
    }
}
