package com.ufo.dossier.feature.terminal.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import com.ufo.dossier.domain.model.ClueOutline
import com.ufo.dossier.domain.model.NormalizedPoint
import com.ufo.dossier.domain.model.SceneHotspotSpec
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Exact coordinate transform between normalized image coordinates (`[0, 1] x [0, 1]`) and the
 * `ContentScale.Crop` + centered zoom/pan freeze-frame viewport in pixels.
 */
internal data class ViewportTransform(
    val viewportWidth: Float,
    val viewportHeight: Float,
    val imageAspect: Float,
    val scale: Float,
    val translationX: Float,
    val translationY: Float,
) {
    private val safeImageAspect: Float = if (imageAspect > 0.01f) imageAspect else 16f / 9f
    private val viewportAspect: Float = if (viewportHeight > 0f) viewportWidth / viewportHeight else 16f / 9f

    val baseDrawWidth: Float = if (safeImageAspect >= viewportAspect) {
        viewportHeight * safeImageAspect
    } else {
        viewportWidth
    }

    val baseDrawHeight: Float = if (safeImageAspect >= viewportAspect) {
        viewportHeight
    } else {
        viewportWidth / safeImageAspect
    }

    fun imageToViewport(nx: Float, ny: Float): Offset {
        val baseOffsetX = (nx - 0.5f) * baseDrawWidth
        val baseOffsetY = (ny - 0.5f) * baseDrawHeight
        return Offset(
            x = viewportWidth * 0.5f + baseOffsetX * scale + translationX,
            y = viewportHeight * 0.5f + baseOffsetY * scale + translationY,
        )
    }

    fun imageToViewport(point: NormalizedPoint): Offset = imageToViewport(point.x, point.y)

    fun viewportToImage(px: Float, py: Float): NormalizedPoint {
        val safeScale = if (scale > 0.001f) scale else 1f
        val safeW = if (baseDrawWidth > 0.001f) baseDrawWidth else 1f
        val safeH = if (baseDrawHeight > 0.001f) baseDrawHeight else 1f
        val baseOffsetX = (px - viewportWidth * 0.5f - translationX) / safeScale
        val baseOffsetY = (py - viewportHeight * 0.5f - translationY) / safeScale
        return NormalizedPoint(
            x = 0.5f + baseOffsetX / safeW,
            y = 0.5f + baseOffsetY / safeH,
        )
    }
}

/**
 * Builds a Compose [Path] in viewport pixel space for [outline].
 * Smooth contours use a C1 quadratic midpoint spline that hugs hand-traced silhouettes cleanly
 * without overshoot; sharp contours connect vertices directly for boards, memos, and hardware.
 */
internal fun buildOutlinePath(
    outline: ClueOutline,
    transform: ViewportTransform,
    outPath: Path = Path(),
): Path {
    outPath.reset()
    val pts = outline.points
    if (pts.size < 2) return outPath

    val mapped = Array(pts.size) { i -> transform.imageToViewport(pts[i]) }

    if (!outline.smooth || mapped.size < 3) {
        outPath.moveTo(mapped[0].x, mapped[0].y)
        for (i in 1 until mapped.size) {
            outPath.lineTo(mapped[i].x, mapped[i].y)
        }
        if (outline.closed) outPath.close()
        return outPath
    }

    if (outline.closed) {
        val last = mapped[mapped.size - 1]
        val first = mapped[0]
        outPath.moveTo((last.x + first.x) * 0.5f, (last.y + first.y) * 0.5f)
        for (i in mapped.indices) {
            val current = mapped[i]
            val next = mapped[(i + 1) % mapped.size]
            outPath.quadraticTo(
                current.x,
                current.y,
                (current.x + next.x) * 0.5f,
                (current.y + next.y) * 0.5f,
            )
        }
        outPath.close()
    } else {
        outPath.moveTo(mapped[0].x, mapped[0].y)
        for (i in 1 until mapped.size - 1) {
            val current = mapped[i]
            val next = mapped[i + 1]
            outPath.quadraticTo(
                current.x,
                current.y,
                (current.x + next.x) * 0.5f,
                (current.y + next.y) * 0.5f,
            )
        }
        val end = mapped[mapped.size - 1]
        outPath.lineTo(end.x, end.y)
    }
    return outPath
}

/**
 * Unsigned area of a normalized polygon via the shoelace formula (used to prioritize nested clues).
 */
internal fun polygonAreaNormalized(points: List<NormalizedPoint>): Float {
    if (points.size < 3) return 0f
    var sum = 0f
    for (i in points.indices) {
        val a = points[i]
        val b = points[(i + 1) % points.size]
        sum += a.x * b.y - b.x * a.y
    }
    return abs(sum) * 0.5f
}

/**
 * Ray-casting point-in-polygon check in normalized image coordinates.
 */
internal fun isPointInPolygon(
    x: Float,
    y: Float,
    points: List<NormalizedPoint>,
): Boolean {
    if (points.size < 3) return false
    var inside = false
    var j = points.size - 1
    for (i in points.indices) {
        val xi = points[i].x
        val yi = points[i].y
        val xj = points[j].x
        val yj = points[j].y
        val intersects = ((yi > y) != (yj > y)) &&
            (x < (xj - xi) * (y - yi) / ((yj - yi).takeIf { abs(it) > 1e-7f } ?: 1e-7f) + xi)
        if (intersects) inside = !inside
        j = i
    }
    return inside
}

/**
 * Minimum Euclidean distance in viewport pixels from [tap] to any segment of [outline].
 */
internal fun distanceToOutlinePx(
    tap: Offset,
    outline: ClueOutline,
    transform: ViewportTransform,
): Float {
    val pts = outline.points
    if (pts.isEmpty()) return Float.POSITIVE_INFINITY
    if (pts.size == 1) {
        val p = transform.imageToViewport(pts[0])
        return hypot(tap.x - p.x, tap.y - p.y)
    }
    var best = Float.POSITIVE_INFINITY
    val segCount = if (outline.closed) pts.size else pts.size - 1
    for (i in 0 until segCount) {
        val a = transform.imageToViewport(pts[i])
        val b = transform.imageToViewport(pts[(i + 1) % pts.size])
        val d = distancePointToSegment(tap, a, b)
        if (d < best) best = d
    }
    return best
}

private fun distancePointToSegment(p: Offset, a: Offset, b: Offset): Float {
    val dx = b.x - a.x
    val dy = b.y - a.y
    val lenSq = dx * dx + dy * dy
    if (lenSq < 1e-6f) return hypot(p.x - a.x, p.y - a.y)
    val t = (((p.x - a.x) * dx + (p.y - a.y) * dy) / lenSq).coerceIn(0f, 1f)
    val projX = a.x + t * dx
    val projY = a.y + t * dy
    return hypot(p.x - projX, p.y - projY)
}

/**
 * Resolves a viewport tap against all [hotspots] in a scene:
 * 1. Exact interior hit on any closed clue outline (preferring the smallest-area clue when nested).
 * 2. Nearest clue outline edge within [touchSlopPx] (or fallback centroid within [touchSlopPx] if
 *    a hotspot has no outlines).
 */
internal fun hitTestHotspot(
    tap: Offset,
    hotspots: List<SceneHotspotSpec>,
    transform: ViewportTransform,
    touchSlopPx: Float,
): SceneHotspotSpec? {
    val tapImg = transform.viewportToImage(tap.x, tap.y)

    var bestInterior: SceneHotspotSpec? = null
    var bestInteriorArea = Float.POSITIVE_INFINITY

    for (spot in hotspots) {
        for (outline in spot.outlines) {
            if (outline.closed && isPointInPolygon(tapImg.x, tapImg.y, outline.points)) {
                val area = polygonAreaNormalized(outline.points)
                if (area < bestInteriorArea) {
                    bestInteriorArea = area
                    bestInterior = spot
                }
            }
        }
    }
    if (bestInterior != null) return bestInterior

    var bestNear: SceneHotspotSpec? = null
    var bestDist = touchSlopPx
    for (spot in hotspots) {
        val dist = if (spot.outlines.isNotEmpty()) {
            spot.outlines.minOf { distanceToOutlinePx(tap, it, transform) }
        } else {
            val center = transform.imageToViewport(spot.xFraction, spot.yFraction)
            hypot(tap.x - center.x, tap.y - center.y)
        }
        if (dist <= bestDist) {
            bestDist = dist
            bestNear = spot
        }
    }
    return bestNear
}
