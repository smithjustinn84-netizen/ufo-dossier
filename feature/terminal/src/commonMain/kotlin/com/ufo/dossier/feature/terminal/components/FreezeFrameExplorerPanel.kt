package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.assets.DossierAssetRegistry
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.SceneHotspotSpec
import com.ufo.dossier.domain.model.SceneTableauSpec
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToInt

/**
 * Golden Idol-inspired Freeze-Frame Exploration view:
 * 1) Switch between static event scenes
 * 2) Tap reticle pins directly on the scene illustration (speech bubbles, pockets, notes, lab scans)
 * 3) Run integrated Lab forensic tools on technical hotspots
 * 4) Tap glowing words to extract them into the categorized Word Bank
 *
 * Zoom and loupe state live in [SceneZoomState]; the stage itself is [FreezeFrameStage]. This
 * function owns the selection effects, the scene tabs, the hotspot rail and the clue deck.
 */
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
            val zoom = remember(activeScene.id) { SceneZoomState() }
            val framing = StageFraming.loupe(selectedHotspot, zoom.isLoupeZoomed)
            LaunchedEffect(zoom, zoom.isManualZoomActive, framing) { zoom.follow(framing) }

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
            val zoomLabel = remember(zoom) { derivedStateOf { (zoom.scale * 10f).roundToInt() / 10f } }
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
                        loupeHotspotLabel = selectedHotspot?.label?.takeIf { zoom.isLoupeZoomed },
                        isManualZoomActive = zoom.isManualZoomActive,
                        scene = activeScene,
                        zoomLabel = { zoomLabel.value },
                        modifier = Modifier.weight(1f).testTag(TerminalTestTags.SCENE_TELEMETRY),
                    )
                }

                // 2. Full-Bleed Freeze-Frame Stage with floating minimal top-right icon controls
                FreezeFrameStage(
                    scenario = scenario,
                    caseState = caseState,
                    scene = activeScene,
                    selectedHotspot = selectedHotspot,
                    zoom = zoom,
                    scenePainter = scenePainter,
                    imageAspect = sceneImageAspect,
                    onSelectHotspot = onSelectHotspot,
                    onExtractWords = onExtractWords,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(stageHeight)
                        .background(FieldTerminalColors.MatteCharcoal),
                )

                HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)

                // 3. Single-Row Auto-Scrolling Hotspot Selector Rail
                HotspotSelectorRail(
                    scenario = scenario,
                    scene = activeScene,
                    caseState = caseState,
                    selectedHotspotId = selectedHotspot?.id,
                    onSelectHotspot = { hotspotId ->
                        zoom.releaseManualZoom()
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
                                isLoupeZoomed = zoom.isLoupeZoomed,
                                onToggleLoupe = { zoom.toggleLoupe() },
                                onLaunchLabScan = { onLaunchLabScan(it) },
                                onExtractWords = { wordIds -> onExtractWords(it.id, wordIds) },
                                nextStop = nextStop,
                                onGoToNextStop = { scene, spot ->
                                    zoom.releaseManualZoom()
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
