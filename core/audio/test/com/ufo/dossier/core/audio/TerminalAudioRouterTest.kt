package com.ufo.dossier.core.audio

import app.cash.turbine.test
import com.ufo.dossier.domain.engine.CaseEvent
import com.ufo.dossier.domain.engine.CaseReducer
import com.ufo.dossier.domain.scenario.CaseIds
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class RecordingSoundEngine : TerminalSoundEngine {
    val events = mutableListOf<String>()
    private var muted = false

    private fun record(name: String) {
        if (!muted) events += name
    }

    override fun playDirectiveTap() = record("directive_tap")
    override fun playTokenTick() = record("token_tick")
    override fun playRelayClick() = record("relay_click")
    override fun playRedactionReveal() = record("redaction_reveal")
    override fun playArtifactInspect() = record("artifact_inspect")
    override fun playCredibilityDrop() = record("credibility_drop")
    override fun playAnomalyAlert() = record("anomaly_alert")
    override fun playGeigerBurst() = record("geiger_burst")
    override fun playCaseClosed() = record("case_closed")
    override fun playRadarPing() = record("radar_ping")
    override fun playNearMiss() = record("near_miss")
    override fun playWordExtract() = record("word_extract")
    override fun playInstrumentLock() = record("instrument_lock")
    override fun setMuted(muted: Boolean) {
        this.muted = muted
    }

    override fun isMuted(): Boolean = muted
}

class TerminalAudioRouterTest {

    private val catalog = CuratedScenarioCatalog()
    private val reducer = CaseReducer()

    @Test
    fun panelFeedbackStatesTriggerDistinctAudioAndHapticCues() {
        val engine = RecordingSoundEngine()
        val router = TerminalAudioRouter(engine)
        val scenario = catalog.byId(CaseIds.HANGAR_18)
        var state = scenario.initialState()

        // Extract words from all hotspots
        scenario.allHotspots.forEach { hs ->
            if (hs.requiresScan) {
                state = reducer.reduce(scenario, state, CaseEvent.HotspotScanCompleted(hs.id)).newState
            }
            state = reducer.reduce(scenario, state, CaseEvent.WordsExtracted(hs.id, hs.extractableWordIds)).newState
        }

        val panel = scenario.panels.first()

        // 1) Wrong (3+ mistakes) -> credibility_drop + WARNING_ALERT
        panel.blanks.forEach { blank ->
            state = reducer.reduce(
                scenario,
                state,
                CaseEvent.BlankWordAssigned(panel.id, blank.id, "w_h18_weather_balloon"),
            ).newState
        }
        val wrong = reducer.reduce(scenario, state, CaseEvent.PanelSubmitted(panel.id))
        val wrongCue = router.onDataModelUpdate(scenario, state, wrong.newState, wrong.actionId)
        assertTrue(wrongCue.panelWrong)
        assertEquals(TerminalHapticCue.WARNING_ALERT, wrongCue.primaryHapticCue)
        assertEquals(listOf("credibility_drop"), engine.events)

        // 2) Close (<= 2 mistakes) -> near_miss + SPECIMEN_INSPECT; the two correct identity
        //    cards lock in, which adds the instrument_lock confirmation after the verdict.
        engine.events.clear()
        state = wrong.newState
        panel.blanks.dropLast(1).forEach { blank ->
            state = reducer.reduce(
                scenario,
                state,
                CaseEvent.BlankWordAssigned(panel.id, blank.id, blank.expectedWordIds.first()),
            ).newState
        }
        val close = reducer.reduce(scenario, state, CaseEvent.PanelSubmitted(panel.id))
        val closeCue = router.onDataModelUpdate(scenario, state, close.newState, close.actionId)
        assertTrue(closeCue.panelClose)
        assertEquals(TerminalHapticCue.SPECIMEN_INSPECT, closeCue.primaryHapticCue)
        assertTrue(closeCue.slotsConfirmed)
        assertEquals(listOf("near_miss", "instrument_lock"), engine.events)

        // 3) Solved (0 mistakes) -> redaction_reveal + CONFIRM_DECLASSIFIED
        engine.events.clear()
        state = close.newState
        val lastBlank = panel.blanks.last()
        state = reducer.reduce(
            scenario,
            state,
            CaseEvent.BlankWordAssigned(panel.id, lastBlank.id, lastBlank.expectedWordIds.first()),
        ).newState
        val solved = reducer.reduce(scenario, state, CaseEvent.PanelSubmitted(panel.id))
        val solvedCue = router.onDataModelUpdate(scenario, state, solved.newState, solved.actionId)
        assertTrue(solvedCue.panelSolved)
        assertEquals(TerminalHapticCue.CONFIRM_DECLASSIFIED, solvedCue.primaryHapticCue)
        assertEquals(listOf("redaction_reveal"), engine.events)
    }

    @Test
    fun scanningGeigerHotspotTriggersGeigerBurst() {
        val engine = RecordingSoundEngine()
        val router = TerminalAudioRouter(engine)
        val scenario = catalog.byId(CaseIds.RENDLESHAM_CORRIDOR)
        val initial = scenario.initialState()

        val scanned = reducer.reduce(scenario, initial, CaseEvent.HotspotScanCompleted("hs_rc_geiger_scan"))
        val cue = router.onDataModelUpdate(scenario, initial, scanned.newState, scanned.actionId)
        assertTrue(cue.geigerTriggered)
        assertEquals(listOf("geiger_burst"), engine.events)
    }

    @Test
    fun streamingChunksAndReactiveMuteStateSynchronizeAcrossCallers() {
        val engine = RecordingSoundEngine()
        val router = TerminalAudioRouter(engine)

        router.onStreamingChunk("   ")
        assertTrue(engine.events.isEmpty())

        router.onStreamingChunk("DECLASSIFIED")
        assertEquals(listOf("token_tick"), engine.events)

        router.toggleMuted()
        assertTrue(router.isMuted.value)
        assertTrue(engine.isMuted())

        router.onDirectiveTap()
        router.onStreamingChunk("CHUNK")
        assertEquals(1, engine.events.size)

        router.toggleMuted()
        assertFalse(router.isMuted.value)
        assertFalse(engine.isMuted())
        assertEquals(listOf("token_tick", "directive_tap"), engine.events)

        router.onRadarPing()
        router.onSplashUnlock()
        router.onInstrumentLock()
        router.onRelayClick()
        assertEquals(
            listOf("token_tick", "directive_tap", "radar_ping", "redaction_reveal", "instrument_lock", "relay_click"),
            engine.events,
        )
    }

    @Test
    fun isMutedStateFlowEmitsReactiveTransitionsAcrossToggleAndSetMuted() = runTest {
        val engine = RecordingSoundEngine()
        val router = TerminalAudioRouter(engine)

        router.isMuted.test {
            assertFalse(awaitItem())

            router.toggleMuted()
            assertTrue(awaitItem())
            assertTrue(engine.isMuted())

            // Re-applying the active mute state does not emit a duplicate item on StateFlow
            router.setMuted(true)
            expectNoEvents()

            router.setMuted(false)
            assertFalse(awaitItem())
            assertFalse(engine.isMuted())

            router.setMuted(true)
            assertTrue(awaitItem())

            router.toggleMuted()
            assertFalse(awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }
}
