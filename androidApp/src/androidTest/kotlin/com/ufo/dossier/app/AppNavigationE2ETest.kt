package com.ufo.dossier.app

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Before
import org.junit.Rule
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end smoke test of the real app (real Koin graph, Room DB and preferences).
 * It only asserts on things that hold whatever saved progress the device already has,
 * so it never needs to wipe player data.
 *
 * The terminal runs endless animations (CRT shaders, radar sweeps), so Compose never reports
 * idle on its own. The test drives the frame clock by hand: auto-advance is off and [waitFor]
 * steps virtual time while real time passes for Room/DataStore I/O.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class AppNavigationE2ETest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun manualClock() {
        compose.mainClock.autoAdvance = false
    }

    private fun exists(matcher: SemanticsMatcher) =
        compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()

    private fun waitUntil(description: String, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + TIMEOUT
        while (!condition()) {
            check(System.currentTimeMillis() < deadline) { "Timed out waiting for $description" }
            compose.mainClock.advanceTimeBy(FRAME_STEP_MS)
            Thread.sleep(10)
        }
    }

    private fun count(matcher: SemanticsMatcher) =
        compose.onAllNodes(matcher).fetchSemanticsNodes().size

    /** The archive is on screen once its "‹ TITLE" back label shows and the title screen is gone. */
    private fun waitForArchive() =
        waitUntil("case archive") {
            exists(hasText("‹ TITLE")) && !exists(hasText("FREEZE-FRAME DEDUCTION ARCHIVE"))
        }

    private fun waitFor(text: String) =
        waitUntil("text '$text'") { exists(hasText(text, substring = true)) }

    @Test
    fun titleToArchiveListsAllThreeCuratedCases() {
        waitFor("CASE ARCHIVE")
        compose.onNodeWithText("CASE ARCHIVE").performClick()

        waitForArchive()
        listOf("INCIDENT 1980: RENDLESHAM CORRIDOR", "INCIDENT 1994: HANGAR 18", "INCIDENT 1991: HIGH PLAINS MESA")
            .forEach { title -> assertEquals(title, 1, count(hasText(title, substring = true))) }
    }

    @Test
    fun settingsOpensFromTitleAndBackReturns() {
        waitFor("CASE ARCHIVE")
        compose.onNodeWithContentDescription("Open Terminal Settings").performClick()

        waitFor("SYSTEM CONFIG")
        waitFor("RESET ALL CASE PROGRESS")

        compose.onNodeWithContentDescription("Back").performClick()
        waitFor("CASE ARCHIVE")
    }

    @Test
    fun openingACaseShowsTheFieldTerminalAndBackReturnsToArchive() {
        waitFor("CASE ARCHIVE")
        compose.onNodeWithText("CASE ARCHIVE").performClick()
        waitForArchive()
        compose.onNodeWithText("INCIDENT 1994: HANGAR 18", substring = true).performScrollTo().performClick()

        // A case that was never opened shows its briefing first.
        waitUntil("case intro or terminal") {
            exists(hasText("BEGIN INVESTIGATION")) || exists(hasContentDescription("Back to Case Archive"))
        }
        if (exists(hasText("BEGIN INVESTIGATION"))) {
            compose.onNodeWithText("BEGIN INVESTIGATION").performClick()
        }

        waitUntil("terminal top bar") { exists(hasContentDescription("Back to Case Archive")) }
        waitFor("EXPLORE")
        waitFor("DEDUCE")

        compose.onNodeWithContentDescription("Back to Case Archive").performClick()
        waitForArchive()
    }

    private companion object {
        const val TIMEOUT = 20_000L
        const val FRAME_STEP_MS = 100L
    }
}
