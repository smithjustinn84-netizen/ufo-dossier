package com.ufo.dossier.feature.terminal.components

import androidx.compose.ui.geometry.Offset
import com.ufo.dossier.domain.model.ClueOutline
import com.ufo.dossier.domain.model.HotspotKind
import com.ufo.dossier.domain.model.NormalizedPoint
import com.ufo.dossier.domain.model.SceneHotspotSpec
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ClueOutlineGeometryTest {

    @Test
    fun viewportTransformRoundTripsAtFullFrameAndZoomedPan() {
        val transforms = listOf(
            // Exact 16:9 (1024x576) at 1x
            ViewportTransform(
                viewportWidth = 800f,
                viewportHeight = 450f,
                imageAspect = 1024f / 576f,
                scale = 1f,
                translationX = 0f,
                translationY = 0f,
            ),
            // Slightly wider 1376x768 image cropped to 16:9 under Loupe zoom + pan
            ViewportTransform(
                viewportWidth = 800f,
                viewportHeight = 450f,
                imageAspect = 1376f / 768f,
                scale = 2.4f,
                translationX = -140f,
                translationY = 85f,
            ),
        )

        val samples = listOf(
            NormalizedPoint(0.15f, 0.25f),
            NormalizedPoint(0.50f, 0.50f),
            NormalizedPoint(0.88f, 0.72f),
        )

        transforms.forEach { t ->
            samples.forEach { pt ->
                val px = t.imageToViewport(pt)
                val back = t.viewportToImage(px.x, px.y)
                assertTrue(abs(back.x - pt.x) < 1e-4f, "X round-trip mismatch: expected ${pt.x}, got ${back.x}")
                assertTrue(abs(back.y - pt.y) < 1e-4f, "Y round-trip mismatch: expected ${pt.y}, got ${back.y}")
            }
        }
    }

    @Test
    fun viewportTransformAccountsForContentScaleCropOnWiderArt() {
        val transform = ViewportTransform(
            viewportWidth = 800f,
            viewportHeight = 450f,
            imageAspect = 1376f / 768f,
            scale = 1f,
            translationX = 0f,
            translationY = 0f,
        )
        // Center stays exact; left edge x=0 extends slightly left of viewport x=0 because imageAspect > 16/9.
        val center = transform.imageToViewport(0.5f, 0.5f)
        assertEquals(400f, center.x, 1e-3f)
        assertEquals(225f, center.y, 1e-3f)
        assertTrue(transform.imageToViewport(0f, 0.5f).x < 0f)
        assertTrue(transform.imageToViewport(1f, 0.5f).x > 800f)
    }

    @Test
    fun pointInPolygonHandlesConcaveLShape() {
        val lShape = listOf(
            NormalizedPoint(0.1f, 0.1f),
            NormalizedPoint(0.3f, 0.1f),
            NormalizedPoint(0.3f, 0.5f),
            NormalizedPoint(0.6f, 0.5f),
            NormalizedPoint(0.6f, 0.7f),
            NormalizedPoint(0.1f, 0.7f),
        )
        assertTrue(isPointInPolygon(0.2f, 0.3f, lShape))
        assertTrue(isPointInPolygon(0.5f, 0.6f, lShape))
        assertFalse(isPointInPolygon(0.5f, 0.3f, lShape)) // concave notch outside L
        assertFalse(isPointInPolygon(0.8f, 0.8f, lShape))
    }

    @Test
    fun hitTestPrefersNestedSmallerClueAndSupportsTouchSlopFallback() {
        val transform = ViewportTransform(
            viewportWidth = 1000f,
            viewportHeight = 562.5f,
            imageAspect = 16f / 9f,
            scale = 1f,
            translationX = 0f,
            translationY = 0f,
        )

        val largePerson = testHotspot(
            id = "person",
            x = 0.25f,
            y = 0.50f,
            outlines = listOf(
                ClueOutline.sharp(
                    0.10f,
                    0.20f,
                    0.40f,
                    0.20f,
                    0.40f,
                    0.85f,
                    0.10f,
                    0.85f,
                ),
            ),
        )
        val nestedBadge = testHotspot(
            id = "badge",
            x = 0.30f,
            y = 0.60f,
            outlines = listOf(
                ClueOutline.sharp(
                    0.26f,
                    0.54f,
                    0.34f,
                    0.54f,
                    0.34f,
                    0.66f,
                    0.26f,
                    0.66f,
                ),
            ),
        )
        val tinyShard = testHotspot(
            id = "shard",
            x = 0.60f,
            y = 0.75f,
            outlines = listOf(
                ClueOutline.sharp(
                    0.59f,
                    0.74f,
                    0.61f,
                    0.74f,
                    0.60f,
                    0.76f,
                ),
            ),
        )
        val hotspots = listOf(largePerson, nestedBadge, tinyShard)

        // Tap inside both person and nested badge -> picks smaller nested badge
        val badgeHit = hitTestHotspot(
            tap = transform.imageToViewport(0.30f, 0.60f),
            hotspots = hotspots,
            transform = transform,
            touchSlopPx = 20f,
        )
        assertNotNull(badgeHit)
        assertEquals("badge", badgeHit.id)

        // Tap inside person outside badge -> picks person
        val personHit = hitTestHotspot(
            tap = transform.imageToViewport(0.18f, 0.35f),
            hotspots = hotspots,
            transform = transform,
            touchSlopPx = 20f,
        )
        assertNotNull(personHit)
        assertEquals("person", personHit.id)

        // Tap 12px outside the tiny shard edge -> still hits shard via touch-slop proximity
        val shardEdge = transform.imageToViewport(0.61f, 0.74f)
        val shardHit = hitTestHotspot(
            tap = Offset(shardEdge.x + 12f, shardEdge.y),
            hotspots = hotspots,
            transform = transform,
            touchSlopPx = 20f,
        )
        assertNotNull(shardHit)
        assertEquals("shard", shardHit.id)

        // Tap in empty sky far from every clue -> returns null
        val miss = hitTestHotspot(
            tap = transform.imageToViewport(0.90f, 0.10f),
            hotspots = hotspots,
            transform = transform,
            touchSlopPx = 20f,
        )
        assertNull(miss)
    }

    private fun testHotspot(id: String, x: Float, y: Float, outlines: List<ClueOutline>): SceneHotspotSpec =
        SceneHotspotSpec(
            id = id,
            label = id.uppercase(),
            kind = HotspotKind.VISUAL,
            xFraction = x,
            yFraction = y,
            outlines = outlines,
            summaryText = "Test clue $id",
        )
}
