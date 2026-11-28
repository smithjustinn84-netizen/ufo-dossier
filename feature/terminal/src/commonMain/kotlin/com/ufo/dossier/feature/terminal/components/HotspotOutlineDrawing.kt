package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.ClueOutline
import com.ufo.dossier.domain.model.SceneHotspotSpec

internal fun outlineAccentColor(pinState: HotspotPinState): Color = when (pinState) {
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
internal fun DrawScope.drawHotspotOutlines(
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
internal fun DrawScope.drawSingleClueOutline(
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

internal enum class HotspotPinState {
    /** Never opened yet — highest-priority attention cue (amber breathing contour). */
    UNINSPECTED,

    /** Opened / scanned, but still has unextracted words or a pending lab scan (teal). */
    PENDING,

    /** 100% word-extracted and any lab scan completed (muted green checkmark). */
    COMPLETE,
}

internal fun hotspotPinState(scenario: CaseScenario, spot: SceneHotspotSpec, caseState: CaseState): HotspotPinState =
    when {
        scenario.isHotspotComplete(spot, caseState) -> HotspotPinState.COMPLETE
        spot.id !in caseState.inspectedHotspotIds -> HotspotPinState.UNINSPECTED
        else -> HotspotPinState.PENDING
    }
internal val MutedCompleteGreen = Color(0xFF4F9A6A)
