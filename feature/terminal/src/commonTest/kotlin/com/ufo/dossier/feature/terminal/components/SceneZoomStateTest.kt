package com.ufo.dossier.feature.terminal.components

import androidx.compose.ui.geometry.Offset
import com.ufo.dossier.domain.model.HotspotKind
import com.ufo.dossier.domain.model.SceneHotspotSpec
import com.ufo.dossier.domain.model.SceneWordMark
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SceneZoomStateTest {
    private val w = 400f
    private val h = 225f

    private fun assertClose(expected: Float, actual: Float, message: String? = null) {
        assertTrue(abs(expected - actual) < 0.01f, "${message ?: ""} expected $expected but was $actual")
    }

    /** The image point (in unscaled stage pixels from centre) shown under stage point [p]. */
    private fun imagePointUnder(p: Offset, zoom: StageZoom) = Offset(
        (p.x - w / 2f - zoom.translation.x) / zoom.scale,
        (p.y - h / 2f - zoom.translation.y) / zoom.scale,
    )

    @Test
    fun zoomingKeepsTheImagePointUnderTheFingersFixed() {
        val start = StageZoom(1.5f, Offset(10f, -5f))
        val centroid = Offset(w / 2f + 40f, h / 2f + 15f)

        val next = zoomAboutCentroid(start.scale, start.translation, 1.4f, Offset.Zero, centroid, w, h)

        assertClose(2.1f, next.scale)
        val before = imagePointUnder(centroid, start)
        val after = imagePointUnder(centroid, next)
        assertClose(before.x, after.x, "x")
        assertClose(before.y, after.y, "y")
    }

    @Test
    fun scaleStaysBetweenOneAndThree() {
        val centre = Offset(w / 2f, h / 2f)
        assertEquals(3f, zoomAboutCentroid(2.5f, Offset.Zero, 2f, Offset.Zero, centre, w, h).scale)
        assertEquals(1f, zoomAboutCentroid(1.2f, Offset.Zero, 0.5f, Offset.Zero, centre, w, h).scale)
    }

    @Test
    fun panStopsAtTheImageEdge() {
        val next = zoomAboutCentroid(2f, Offset.Zero, 1f, Offset(1_000f, -1_000f), Offset(w / 2f, h / 2f), w, h)
        assertEquals(Offset(w / 2f, -h / 2f), next.translation, "at 2x the image can move half a viewport")

        val full = zoomAboutCentroid(1f, Offset.Zero, 1f, Offset(50f, 50f), Offset(w / 2f, h / 2f), w, h)
        assertEquals(Offset.Zero, full.translation, "no pan at full scene")
    }

    @Test
    fun pinchingZoomsManuallyAndPinchingBackLeavesZoomAndLoupe() {
        val zoom = SceneZoomState()
        zoom.toggleLoupe()
        assertTrue(zoom.isLoupeZoomed)

        zoom.applyGesture(2f, Offset.Zero, Offset(w / 2f, h / 2f), w, h)
        assertTrue(zoom.isManualZoomActive)
        assertEquals(2f, zoom.scale)
        assertTrue(zoom.isZoomed)

        zoom.applyGesture(0.4f, Offset.Zero, Offset(w / 2f, h / 2f), w, h)
        assertFalse(zoom.isManualZoomActive)
        assertFalse(zoom.isLoupeZoomed)
        assertFalse(zoom.isZoomed)
    }

    @Test
    fun manualTranslationIsKeptAsAFractionAndReadBackClamped() {
        val zoom = SceneZoomState()
        zoom.applyGesture(2f, Offset(30f, 10f), Offset(w / 2f, h / 2f), w, h)
        assertClose(30f, zoom.translationX(w))
        assertClose(10f, zoom.translationY(h))
        // A resize keeps the same relative framing.
        assertClose(60f, zoom.translationX(w * 2f))
    }

    @Test
    fun resetReturnsToTheFullScene() {
        val zoom = SceneZoomState()
        zoom.toggleLoupe()
        zoom.applyGesture(2f, Offset(30f, 10f), Offset(w / 2f, h / 2f), w, h)

        zoom.resetZoom()

        assertFalse(zoom.isManualZoomActive)
        assertFalse(zoom.isLoupeZoomed)
        assertEquals(1f, zoom.scale)
        assertEquals(0f, zoom.translationX(w))
    }

    @Test
    fun tappingTheSelectedClueOpensTheLoupeAndAnotherClueSelects() {
        val zoom = SceneZoomState()

        assertTrue(zoom.onClueTapped("b", selectedId = "a"), "another clue becomes the selection")
        assertFalse(zoom.isLoupeZoomed)

        assertFalse(zoom.onClueTapped("a", selectedId = "a"), "the selected clue opens the loupe")
        assertTrue(zoom.isLoupeZoomed)

        zoom.applyGesture(1.5f, Offset.Zero, Offset(w / 2f, h / 2f), w, h)
        assertTrue(zoom.onClueTapped("b", selectedId = "a"))
        assertFalse(zoom.isManualZoomActive, "jumping clues in the loupe hands framing back to it")
        assertTrue(zoom.isLoupeZoomed)
    }

    @Test
    fun loupeFramingIsFullSceneWithoutALoupeOrClue() {
        assertEquals(StageFraming.FullScene, StageFraming.loupe(spot(0.2f, 0.2f), isLoupeZoomed = false))
        assertEquals(StageFraming.FullScene, StageFraming.loupe(null, isLoupeZoomed = true))
    }

    @Test
    fun loupeFramingClampsTheClueZoom() {
        assertEquals(1.6f, StageFraming.loupe(spot(0.5f, 0.5f, zoom = 1.1f), true).scale)
        assertEquals(3f, StageFraming.loupe(spot(0.5f, 0.5f, zoom = 5f), true).scale)
    }

    @Test
    fun loupeFramingCentresOnThePinOrBetweenPinAndWords() {
        val plain = StageFraming.loupe(spot(0.4f, 0.45f, zoom = 2f), true)
        assertClose(0.2f, plain.offsetXFrac)
        assertClose(0.1f, plain.offsetYFrac)

        // Pin at 0.4, word centred at 0.6: focus 0.5, so no pan.
        val withWord = StageFraming.loupe(
            spot(
                0.4f,
                0.5f,
                zoom = 2f,
                marks = listOf(SceneWordMark("w", x = 0.55f, y = 0.45f, width = 0.1f, height = 0.1f)),
            ),
            true,
        )
        assertClose(0f, withWord.offsetXFrac)
        assertClose(0f, withWord.offsetYFrac)
    }

    @Test
    fun loupeFramingNeverPansPastTheEdge() {
        val corner = StageFraming.loupe(spot(0f, 1f, zoom = 2f), true)
        assertEquals(0.5f, corner.offsetXFrac)
        assertEquals(-0.5f, corner.offsetYFrac)
    }

    private fun spot(x: Float, y: Float, zoom: Float = 2.2f, marks: List<SceneWordMark> = emptyList()) =
        SceneHotspotSpec(
            id = "spot",
            label = "SPOT",
            kind = HotspotKind.VISUAL,
            xFraction = x,
            yFraction = y,
            zoomScale = zoom,
            wordMarks = marks,
            summaryText = "Test clue",
        )
}
