package com.ufo.dossier.feature.terminal.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.test.swipe
import com.ufo.dossier.core.assets.DossierAssetRegistry
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme
import com.ufo.dossier.core.ui.preview.PreviewFixtures
import com.ufo.dossier.domain.engine.CaseEvent
import com.ufo.dossier.domain.model.SceneHotspotSpec
import org.jetbrains.compose.resources.painterResource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Behaviour of the EXPLORE freeze-frame stage under tap, pinch and pan. Written against the panel
 * before its zoom state was lifted into a holder, so they pin down what the refactor must keep.
 */
@OptIn(ExperimentalTestApi::class)
class FreezeFrameExplorerInteractionTest {
    private val scenario = PreviewFixtures.hangar18

    private inner class Stage(val test: ComposeUiTest, val game: GameHarness) {
        var selectedHotspotId by mutableStateOf<String?>(null)
        var imageAspect by mutableFloatStateOf(16f / 9f)

        val scene get() = scenario.sceneById(game.state.activeSceneId) ?: scenario.scenes.first()

        /** A point inside [spot]'s outline, in stage coordinates, that the panel's hit test resolves to it. */
        fun tapPointFor(spot: SceneHotspotSpec): Offset? {
            val size = test.onNodeWithTag(TerminalTestTags.FREEZE_FRAME_STAGE).fetchSemanticsNode().size
            val w = size.width.toFloat()
            val h = size.height.toFloat()
            val transform = ViewportTransform(w, h, imageAspect, 1f, 0f, 0f)
            val slop = 16f * test.density.density
            return spot.outlines.filter { it.closed }.asSequence()
                .map { outline ->
                    transform.imageToViewport(
                        outline.points.map { it.x }.average().toFloat(),
                        outline.points.map { it.y }.average().toFloat(),
                    )
                }
                .firstOrNull { p ->
                    val inStage = p.x in 8f..(w - 8f) && p.y in 8f..(h - 8f)
                    val underHud = p.y < HUD_HEIGHT && p.x > w - HUD_WIDTH
                    inStage && !underHud && hitTestHotspot(p, scene.hotspots, transform, slop)?.id == spot.id
                }
        }

        fun tappableSpots(): List<Pair<SceneHotspotSpec, Offset>> =
            scene.hotspots.mapNotNull { spot -> tapPointFor(spot)?.let { spot to it } }

        fun tapStage(point: Offset) {
            test.onNodeWithTag(TerminalTestTags.FREEZE_FRAME_STAGE).performTouchInput { click(point) }
            test.settle(1_000)
        }

        fun pinch(from: Float, to: Float) {
            test.onNodeWithTag(TerminalTestTags.FREEZE_FRAME_STAGE).performTouchInput {
                pinch(
                    start0 = center - Offset(from, 0f),
                    end0 = center - Offset(to, 0f),
                    start1 = center + Offset(from, 0f),
                    end1 = center + Offset(to, 0f),
                    durationMillis = 400,
                )
            }
            test.settle(1_000)
        }

        fun telemetry() = test.onNodeWithTag(TerminalTestTags.SCENE_TELEMETRY)
    }

    private fun explorer(sceneIndex: Int = 0, block: Stage.() -> Unit) =
        runDesktopComposeUiTest(width = WIDTH, height = HEIGHT) {
            mainClock.autoAdvance = false
            val game = GameHarness(scenario, PreviewFixtures.fresh())
            if (sceneIndex > 0) game.dispatch(CaseEvent.SceneSelected(scenario.scenes[sceneIndex].id))
            val stage = Stage(this, game)
            setContent {
                val active = scenario.sceneById(game.state.activeSceneId) ?: scenario.scenes.first()
                val intrinsic = painterResource(DossierAssetRegistry.resolveScene(active.sceneAssetKey)).intrinsicSize
                if (intrinsic.isSpecified && intrinsic.height > 0f) {
                    stage.imageAspect = intrinsic.width / intrinsic.height
                }
                FieldTerminalTheme {
                    FreezeFrameExplorerPanel(
                        scenario = scenario,
                        caseState = game.state,
                        onSelectScene = { sceneId ->
                            stage.selectedHotspotId = null
                            game.dispatch(CaseEvent.SceneSelected(sceneId))
                        },
                        onInspectHotspot = { game.dispatch(CaseEvent.HotspotInspected(it)) },
                        onLaunchLabScan = {},
                        onExtractWords = { hotspotId, wordIds ->
                            game.dispatch(CaseEvent.WordsExtracted(hotspotId, wordIds))
                        },
                        selectedHotspotId = stage.selectedHotspotId,
                        onSelectHotspot = { stage.selectedHotspotId = it },
                        onJumpToDeduce = {},
                    )
                }
            }
            settle(1_000)
            stage.block()
        }

    @Test
    fun tappingAClueSelectsIt() = explorer {
        val spots = tappableSpots()
        assertTrue(spots.size >= 2, "need two tappable clues, found ${spots.map { it.first.id }}")
        val (target, point) = spots[1]

        tapStage(point)

        assertEquals(target.id, selectedHotspotId)
        assertTrue(target.id in game.state.inspectedHotspotIds)
        telemetry().assertTextEquals(scene.title.uppercase())
    }

    @Test
    fun tappingTheSelectedClueOpensTheLoupe() = explorer {
        val (target, point) = tappableSpots().first()
        selectedHotspotId = target.id
        test.settle()

        tapStage(point)

        assertEquals(target.id, selectedHotspotId)
        telemetry().assertTextContains("LOUPE", substring = true)
        telemetry().assertTextContains(target.label, substring = true)
    }

    @Test
    fun tappingALetteredWordInTheLoupeCollectsIt() {
        val (sceneIndex, spot) = scenario.scenes.withIndex().firstNotNullOf { (i, scene) ->
            scene.hotspots.firstOrNull { it.wordMarks.isNotEmpty() && !it.requiresScan }?.let { i to it }
        }
        explorer(sceneIndex) {
            val point = assertNotNull(tapPointFor(spot), "no tap point for ${spot.id}")
            selectedHotspotId = spot.id
            test.settle()
            tapStage(point)
            telemetry().assertTextContains("LOUPE", substring = true)

            val mark = spot.wordMarks.first()
            test.onNodeWithTag(TerminalTestTags.wordMark(mark.wordId)).performClick()
            test.settle()

            assertTrue(mark.wordId in game.state.collectedWordIds)
        }
    }

    @Test
    fun pinchOutZoomsAndTheResetButtonReturnsToFullScene() = explorer {
        val before = selectedHotspotId
        pinch(from = 20f, to = 120f)

        telemetry().assertTextContains("ZOOM", substring = true)
        assertEquals(before, selectedHotspotId, "a pinch never selects a clue")
        test.onNodeWithText("1×").performClick()
        test.settle(1_000)

        telemetry().assertTextEquals(scene.title.uppercase())
        test.onNodeWithText("1×").assertDoesNotExist()
    }

    @Test
    fun pinchingBackToFullSizeLeavesZoomAndLoupe() = explorer {
        val (target, point) = tappableSpots().first()
        selectedHotspotId = target.id
        test.settle()
        tapStage(point)
        telemetry().assertTextContains("LOUPE", substring = true)

        pinch(from = 20f, to = 120f)
        test.onNodeWithText("1×").assertExists()
        pinch(from = 150f, to = 5f)
        pinch(from = 150f, to = 5f)

        telemetry().assertTextEquals(scene.title.uppercase())
        test.onNodeWithText("1×").assertDoesNotExist()
    }

    @Test
    fun draggingWhileZoomedPansWithoutSelecting() = explorer {
        val spots = tappableSpots()
        // Stay well under the 3x cap so a change of zoom during the pan would show.
        pinch(from = 40f, to = 70f)
        val selected = selectedHotspotId
        val zoomText = telemetry().fetchSemanticsNode().config.toString()

        test.onNodeWithTag(TerminalTestTags.FREEZE_FRAME_STAGE).performTouchInput {
            swipe(start = spots.last().second, end = spots.last().second + Offset(-90f, -40f), durationMillis = 300)
        }
        test.settle(1_000)

        assertEquals(selected, selectedHotspotId)
        telemetry().assertTextContains("ZOOM", substring = true)
        assertEquals(zoomText, telemetry().fetchSemanticsNode().config.toString(), "panning keeps the zoom level")
    }

    @Test
    fun hudControlsDoNotReachTheScene() = explorer {
        val selected = selectedHotspotId

        test.onNodeWithContentDescription("Hide clue outlines").performClick()
        test.settle()

        test.onNodeWithContentDescription("Show clue outlines").assertExists()
        assertEquals(selected, selectedHotspotId)
        telemetry().assertTextEquals(scene.title.uppercase())
    }

    private companion object {
        const val WIDTH = 480
        const val HEIGHT = 1000
        const val HUD_WIDTH = 160f
        const val HUD_HEIGHT = 56f
    }
}
