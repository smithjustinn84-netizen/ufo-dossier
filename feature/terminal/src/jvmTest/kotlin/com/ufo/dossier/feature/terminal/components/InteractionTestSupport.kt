@file:Suppress("MatchingDeclarationName")

package com.ufo.dossier.feature.terminal.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import com.ufo.dossier.domain.engine.CaseEvent
import com.ufo.dossier.domain.engine.CaseReducer
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState

/** Real reducer behind the panel callbacks, so assertions follow the game state the app would reach. */
internal class GameHarness(val scenario: CaseScenario, initial: CaseState) {
    private val reducer = CaseReducer()
    var state by mutableStateOf(initial)
        private set

    fun dispatch(event: CaseEvent) {
        state = reducer.reduce(scenario, state, event).newState
    }
}

/** The app runs endless animations, so the clock is stepped by hand (see AppNavigationE2ETest). */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.settle(millis: Long = 600) {
    mainClock.advanceTimeBy(millis)
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.rootCenterOf(tag: String): Offset =
    onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.center

/**
 * Long-press [source], then drag the finger to [targetRoot] (root coordinates) in small steps.
 * [beforeRelease] runs while the finger is still down, e.g. to check the drag ghost.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.longPressDrag(
    source: SemanticsNodeInteraction,
    targetRoot: Offset,
    beforeRelease: () -> Unit = {},
) {
    val origin = source.fetchSemanticsNode().boundsInRoot.topLeft
    var start = Offset.Zero
    source.performTouchInput {
        start = center
        down(center)
    }
    settle(LONG_PRESS_WAIT_MS)
    source.performTouchInput {
        val target = targetRoot - origin
        for (step in 1..DRAG_STEPS) {
            moveTo(lerp(start, target, step / DRAG_STEPS.toFloat()))
        }
    }
    settle(100)
    beforeRelease()
    source.performTouchInput { up() }
    settle()
}

private const val LONG_PRESS_WAIT_MS = 800L
private const val DRAG_STEPS = 12
