package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.SceneHotspotSpec
import com.ufo.dossier.domain.model.SceneTableauSpec

/** Brief silhouette flash confirming a direct tap on a clue while OUTLINES are OFF. */
@Stable
internal class ClueTapFlash {
    var spotId: String? by mutableStateOf(null)
        private set
    var epoch: Int by mutableIntStateOf(0)
        private set
    val alpha = Animatable(0f)

    fun trigger(hotspotId: String) {
        spotId = hotspotId
        epoch++
    }

    /** Run from a `LaunchedEffect(epoch)`. */
    suspend fun play() {
        if (epoch == 0 || spotId == null) return
        alpha.snapTo(FLASH_PEAK_ALPHA)
        alpha.animateTo(0f, tween(durationMillis = FLASH_MILLIS, easing = FastOutSlowInEasing))
    }

    private companion object {
        const val FLASH_PEAK_ALPHA = 0.92f
        const val FLASH_MILLIS = 680
    }
}

@Composable
internal fun rememberClueTapFlash(sceneId: String): ClueTapFlash {
    val flash = remember(sceneId) { ClueTapFlash() }
    LaunchedEffect(flash, flash.epoch) { flash.play() }
    return flash
}

/** Phase values the outline canvas animates with, read only while drawing. */
internal class OutlinePhases(
    val hintsAlpha: State<Float>,
    val breathing: State<Float>,
    val shimmer: State<Float>,
    val selectionLock: () -> Float,
)

/**
 * Shape-accurate phosphor contour outlines tracing the illustrated clues, with no opaque fills, so
 * the picture stays unobstructed. In loupe mode only the selected clue is traced; with outlines off,
 * only the [flash] of a directly tapped clue shows.
 */
@Composable
internal fun HotspotOutlineCanvas(
    scenario: CaseScenario,
    caseState: CaseState,
    scene: SceneTableauSpec,
    selectedHotspot: SceneHotspotSpec?,
    isLoupeZoomed: Boolean,
    phases: OutlinePhases,
    flash: ClueTapFlash,
    transform: () -> ViewportTransform,
    modifier: Modifier = Modifier,
) {
    val scratchPath = remember { Path() }
    val shimmerSegmentPath = remember { Path() }
    val pathMeasure = remember { PathMeasure() }
    // Allocated once per density, not on every frame of the breathing/shimmer redraw.
    val density = LocalDensity.current
    val dashedEffect = remember(density) {
        with(density) { PathEffect.dashPathEffect(intervals = floatArrayOf(7.dp.toPx(), 4.dp.toPx()), phase = 0f) }
    }
    Canvas(modifier = modifier) {
        val hintsAlpha = phases.hintsAlpha.value
        val flashAlpha = flash.alpha.value
        if (hintsAlpha <= VISIBLE_ALPHA && flashAlpha <= VISIBLE_ALPHA) return@Canvas

        val viewport = transform()
        val lockProgress = phases.selectionLock()
        fun draw(spot: SceneHotspotSpec, style: OutlineStyle, alpha: Float, pinState: HotspotPinState) =
            drawHotspotOutlines(
                spot = spot,
                transform = viewport,
                accent = outlineAccentColor(pinState),
                coreAlpha = style.coreAlpha * alpha,
                bloomAlpha = style.bloomAlpha * alpha,
                cushionAlpha = style.cushionAlpha * alpha,
                coreWidthPx = style.coreWidthDp.dp.toPx(),
                dashEffect = if (style.dashed) dashedEffect else null,
                shimmerPhase = if (style.shimmer) phases.shimmer.value else null,
                lockSweepProgress = if (style.lockSweep) lockProgress else 1f,
                scratchPath = scratchPath,
                shimmerSegmentPath = shimmerSegmentPath,
                pathMeasure = pathMeasure,
            )

        when {
            isLoupeZoomed && selectedHotspot != null -> {
                // In Loupe zoom, trace only the active clue's own contour gently around the subject.
                val loupeAlpha = hintsAlpha * LOUPE_ALPHA
                if (loupeAlpha > VISIBLE_ALPHA) {
                    val pinState = hotspotPinState(scenario, selectedHotspot, caseState)
                    draw(selectedHotspot, OutlineStyle.loupe(pinState), loupeAlpha, pinState)
                }
            }

            hintsAlpha > VISIBLE_ALPHA -> {
                val selectedId = selectedHotspot?.id
                val breathing = phases.breathing.value
                scene.hotspots
                    .map { it to hotspotPinState(scenario, it, caseState) }
                    // Painter's order: complete -> pending -> uninspected -> selected on top.
                    .sortedBy { (spot, pinState) -> if (spot.id == selectedId) PAINT_LAST else pinState.paintOrder }
                    .forEach { (spot, pinState) ->
                        val style = OutlineStyle.of(pinState, isSelected = spot.id == selectedId, breathing = breathing)
                        draw(spot, style, hintsAlpha, pinState)
                    }
            }

            flashAlpha > VISIBLE_ALPHA -> {
                // Purist OUTLINES OFF tap feedback: subtle transient edge flash on the tapped object.
                scene.hotspots.firstOrNull { it.id == flash.spotId }?.let { spot ->
                    draw(spot, OutlineStyle.TapFlash, flashAlpha, hotspotPinState(scenario, spot, caseState))
                }
            }
        }
    }
}

private val HotspotPinState.paintOrder: Int
    get() = when (this) {
        HotspotPinState.COMPLETE -> 0
        HotspotPinState.PENDING -> 1
        HotspotPinState.UNINSPECTED -> 2
    }

/** Stroke recipe for one outline, before the overall fade is applied to its alphas. */
@Immutable
internal data class OutlineStyle(
    val coreAlpha: Float,
    val bloomAlpha: Float,
    val cushionAlpha: Float,
    val coreWidthDp: Float,
    val dashed: Boolean = false,
    val shimmer: Boolean = false,
    val lockSweep: Boolean = false,
) {
    companion object {
        val TapFlash = OutlineStyle(coreAlpha = 0.90f, bloomAlpha = 0.20f, cushionAlpha = 0.32f, coreWidthDp = 1.6f)

        fun loupe(pinState: HotspotPinState) = OutlineStyle(
            coreAlpha = 0.80f,
            bloomAlpha = 0.16f,
            cushionAlpha = 0.28f,
            coreWidthDp = 1.25f,
            dashed = pinState == HotspotPinState.PENDING,
            lockSweep = true,
        )

        /** Full-scene style: the selection is brightest, unread clues breathe and shimmer. */
        fun of(pinState: HotspotPinState, isSelected: Boolean, breathing: Float): OutlineStyle = when {
            isSelected -> OutlineStyle(
                coreAlpha = 0.96f,
                bloomAlpha = 0.22f,
                cushionAlpha = 0.38f,
                coreWidthDp = 1.7f,
                shimmer = pinState == HotspotPinState.UNINSPECTED,
                lockSweep = true,
            )

            pinState == HotspotPinState.UNINSPECTED -> OutlineStyle(
                coreAlpha = 0.58f + 0.30f * breathing,
                bloomAlpha = 0.11f + 0.08f * breathing,
                cushionAlpha = 0.30f,
                coreWidthDp = 1.3f,
                shimmer = true,
            )

            pinState == HotspotPinState.PENDING -> OutlineStyle(
                coreAlpha = 0.78f,
                bloomAlpha = 0.14f,
                cushionAlpha = 0.28f,
                coreWidthDp = 1.25f,
                dashed = true,
            )

            else -> OutlineStyle(coreAlpha = 0.36f, bloomAlpha = 0.08f, cushionAlpha = 0.18f, coreWidthDp = 1.0f)
        }
    }
}

private const val VISIBLE_ALPHA = 0.01f
private const val LOUPE_ALPHA = 0.72f
private const val PAINT_LAST = 3
