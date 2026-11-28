package com.ufo.dossier.feature.terminal.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.ufo.dossier.core.ui.preview.PreviewFixtures
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WordDragControllerTest {
    private val word = PreviewFixtures.hangar18.wordPool.first()
    private val drag = WordDragController()

    @BeforeTest
    fun layOut() {
        drag.registerViewport(Rect(0f, 100f, 400f, 500f))
        drag.registerSlot("inside", Rect(50f, 200f, 150f, 240f))
        drag.registerSlot("scrolledAway", Rect(50f, 520f, 150f, 560f))
    }

    @Test
    fun slotAtHitsBlanksWithADropSlop() {
        assertEquals("inside", drag.slotAt(Offset(100f, 220f)))
        assertEquals("inside", drag.slotAt(Offset(165f, 220f)), "18px of slop around a blank")
        assertNull(drag.slotAt(Offset(175f, 220f)))
    }

    @Test
    fun blanksOutsideTheViewportCannotTakeADrop() {
        assertNull(drag.slotAt(Offset(100f, 540f)))
    }

    @Test
    fun dragTracksTheFingerAndReportsTheDropBlank() {
        drag.start(word, Offset(100f, 400f))
        assertEquals(word, drag.draggedWord)
        assertNull(drag.hoveredSlotId)

        drag.moveBy(Offset(0f, -180f))
        assertEquals(Offset(100f, 220f), drag.fingerRoot)
        assertEquals("inside", drag.hoveredSlotId)

        assertEquals("inside", drag.end())
        assertNull(drag.draggedWord)
        assertNull(drag.hoveredSlotId)
    }

    @Test
    fun endingAwayFromEveryBlankDropsNothing() {
        drag.start(word, Offset(100f, 400f))
        drag.moveBy(Offset(10f, 0f))
        assertNull(drag.end())
    }

    @Test
    fun cancelForgetsTheHover() {
        drag.start(word, Offset(100f, 220f))
        drag.cancel()
        assertNull(drag.draggedWord)
        assertNull(drag.end(), "nothing to drop after a cancel")
    }

    @Test
    fun movingABlankReplacesItsBounds() {
        drag.registerSlot("inside", Rect(250f, 300f, 350f, 340f))
        assertNull(drag.slotAt(Offset(100f, 220f)))
        assertEquals("inside", drag.slotAt(Offset(300f, 320f)))
    }
}
