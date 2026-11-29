package com.ufo.dossier.feature.terminal.components

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runDesktopComposeUiTest
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme
import com.ufo.dossier.core.ui.preview.PreviewFixtures
import com.ufo.dossier.domain.engine.CaseEvent
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.WordCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Behaviour of the DEDUCE workbench under tap and long-press drag. Written against the panel before
 * its state was lifted into holders, so they pin down what the refactor must keep.
 */
@OptIn(ExperimentalTestApi::class)
class DeductionWorkbenchInteractionTest {
    private val scenario = PreviewFixtures.hangar18
    private val panel = scenario.panels.first()
    private val blank0 = panel.blanks[0].id
    private val blank1 = panel.blanks[1].id
    private val blank2 = panel.blanks[2].id

    private fun workbench(
        initial: CaseState = PreviewFixtures.readyToDeduce(),
        block: ComposeUiTest.(GameHarness) -> Unit,
    ) = runDesktopComposeUiTest(width = WIDTH, height = HEIGHT) {
        mainClock.autoAdvance = false
        val game = GameHarness(scenario, initial)
        val activePanelId = mutableStateOf(panel.id)
        setContent {
            FieldTerminalTheme {
                DeductionWorkbenchPanel(
                    scenario = scenario,
                    caseState = game.state,
                    onAssignWord = { panelId, slotId, wordId ->
                        game.dispatch(CaseEvent.BlankWordAssigned(panelId, slotId, wordId))
                    },
                    onSubmitPanel = { game.dispatch(CaseEvent.PanelSubmitted(it)) },
                    onJumpToExplore = {},
                    onOpenNotes = {},
                    onResetCase = {},
                    onBackToArchive = {},
                    activePanelId = activePanelId.value,
                    onSelectPanel = { activePanelId.value = it },
                )
            }
        }
        settle()
        block(game)
    }

    private fun ComposeUiTest.words(game: GameHarness) = scenario.collectedWords(game.state)

    private fun ComposeUiTest.assertCursorOn(slotId: String) {
        onNodeWithTag(TerminalTestTags.slot(slotId)).assertTextContains("▸", substring = true)
    }

    private fun ComposeUiTest.tapChip(wordId: String) {
        onNodeWithTag(TerminalTestTags.wordChip(wordId)).performClick()
        settle()
    }

    private fun ComposeUiTest.tapSlot(slotId: String) {
        onNodeWithTag(TerminalTestTags.slot(slotId)).performClick()
        settle()
    }

    @Test
    fun tappingAChipFillsTheCursorBlankAndAdvances() = workbench { game ->
        val word = words(game)[0]
        assertCursorOn(blank0)

        tapChip(word.id)

        assertEquals(word.id, game.state.placedWords[blank0])
        assertCursorOn(blank1)
    }

    @Test
    fun autoAdvanceSkipsBlanksThatAreAlreadyFilled() = workbench { game ->
        val (first, second, third) = words(game)
        tapSlot(blank1)
        tapChip(first.id)
        assertEquals(first.id, game.state.placedWords[blank1])
        // blank0 is still empty and comes first.
        assertCursorOn(blank0)

        tapChip(second.id)
        assertEquals(second.id, game.state.placedWords[blank0])
        assertCursorOn(blank2)

        tapChip(third.id)
        assertEquals(third.id, game.state.placedWords[blank2])
    }

    @Test
    fun tappingAFilledSlotSelectsItThenASecondTapClearsIt() = workbench { game ->
        val word = words(game)[0]
        tapChip(word.id)
        assertCursorOn(blank1)

        tapSlot(blank0)
        assertEquals(word.id, game.state.placedWords[blank0], "first tap only moves the cursor")
        onNodeWithTag(TerminalTestTags.slot(blank0)).assertTextContains("✕", substring = true)

        tapSlot(blank0)
        assertNull(game.state.placedWords[blank0])
        assertCursorOn(blank0)
    }

    @Test
    fun longPressDragOntoABlankPlacesTheWord() = workbench { game ->
        val word = words(game)[0]
        val chip = onNodeWithTag(TerminalTestTags.wordChip(word.id))

        longPressDrag(chip, rootCenterOf(TerminalTestTags.slot(blank1))) {
            onNode(
                hasAnyAncestor(hasTestTag(TerminalTestTags.DRAG_GHOST)) and hasText(word.text),
                useUnmergedTree = true,
            )
                .assertExists()
        }

        assertEquals(word.id, game.state.placedWords[blank1])
        assertNull(game.state.placedWords[blank0], "a drop goes where it lands, not to the cursor")
        onNodeWithTag(TerminalTestTags.DRAG_GHOST).assertDoesNotExist()
    }

    @Test
    fun dropAutoAdvancesPastBlanksFilledSinceTheFirstFrame() = workbench { game ->
        val (first, second) = words(game)
        tapChip(first.id) // fills blank0, cursor to blank1

        longPressDrag(onNodeWithTag(TerminalTestTags.wordChip(second.id)), rootCenterOf(TerminalTestTags.slot(blank1)))

        assertEquals(second.id, game.state.placedWords[blank1])
        // A stale handler would still see blank0 as empty and jump back to it.
        assertCursorOn(blank2)
    }

    @Test
    fun dropAwayFromEveryBlankPlacesNothing() = workbench { game ->
        val word = words(game)[0]
        val chip = onNodeWithTag(TerminalTestTags.wordChip(word.id))
        val chipCenter = chip.fetchSemanticsNode().boundsInRoot.center

        longPressDrag(chip, chipCenter + Offset(40f, 0f)) {
            onNodeWithTag(TerminalTestTags.DRAG_GHOST).assertExists()
        }

        assertTrue(game.state.placedWords.isEmpty())
        onNodeWithTag(TerminalTestTags.DRAG_GHOST).assertDoesNotExist()
    }

    @Test
    fun dragStillDropsAfterSwitchingPanels() = workbench { game ->
        val second = scenario.panels[1]
        val word = words(game)[0]
        onNodeWithText(second.kind.tabLabel, substring = true).performClick()
        settle()
        assertCursorOn(second.blanks[0].id)

        longPressDrag(
            onNodeWithTag(TerminalTestTags.wordChip(word.id)),
            rootCenterOf(TerminalTestTags.slot(second.blanks[1].id)),
        )

        assertEquals(word.id, game.state.placedWords[second.blanks[1].id])
    }

    @Test
    fun clearThenUndoRestoresThePanel() = workbench { game ->
        val (first, second) = words(game)
        tapChip(first.id)
        tapChip(second.id)

        onNodeWithText("CLEAR").performClick()
        settle()
        assertTrue(panel.blanks.none { game.state.placedWords[it.id] != null })
        assertCursorOn(blank0)

        onNodeWithText("UNDO").performClick()
        settle()
        assertEquals(first.id, game.state.placedWords[blank0])
        assertEquals(second.id, game.state.placedWords[blank1])
        assertCursorOn(blank2)
    }

    @Test
    fun placingAWordAfterClearDropsTheUndo() = workbench { game ->
        val (first, second) = words(game)
        tapChip(first.id)
        onNodeWithText("CLEAR").performClick()
        settle()
        onNodeWithText("UNDO").assertExists()

        tapChip(second.id)

        onNodeWithText("UNDO").assertDoesNotExist()
        assertEquals(second.id, game.state.placedWords[blank0])
    }

    @Test
    fun categoryFilterShowsOnlyThatCategory() = workbench { game ->
        val people = words(game).filter { it.category == WordCategory.PERSON }
        val others = words(game).filter { it.category != WordCategory.PERSON }
        assertTrue(people.isNotEmpty() && others.isNotEmpty())

        onNodeWithText("WHO ${people.size}").performClick()
        settle()

        onNodeWithTag(TerminalTestTags.wordChip(people.first().id)).assertExists()
        others.forEach { onNodeWithTag(TerminalTestTags.wordChip(it.id)).assertDoesNotExist() }
    }

    @Test
    fun tappingABlankReopensACollapsedWordBank() = workbench { game ->
        val word = words(game)[0]
        onNodeWithText("WORD BANK", substring = true).performClick()
        settle()
        onNodeWithText("TAP TO EXPAND").assertExists()
        onNodeWithTag(TerminalTestTags.wordChip(word.id)).assertDoesNotExist()

        tapSlot(blank1)

        onNodeWithText("TAP TO EXPAND").assertDoesNotExist()
        onNodeWithTag(TerminalTestTags.wordChip(word.id)).assertExists()
        assertCursorOn(blank1)
    }

    private companion object {
        const val WIDTH = 480
        const val HEIGHT = 1400
    }
}
