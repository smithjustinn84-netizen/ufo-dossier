package com.ufo.dossier.feature.terminal.components

/** Stable test tags for the gesture targets that have no unique text or semantics of their own. */
internal object TerminalTestTags {
    const val FREEZE_FRAME_STAGE = "freezeFrameStage"
    const val SCENE_TELEMETRY = "sceneTelemetry"
    const val DOSSIER_VIEWPORT = "dossierViewport"
    const val TERMS_FOUND = "termsFound"
    const val DRAG_GHOST = "dragGhost"

    fun slot(slotId: String): String = "slot:$slotId"

    fun wordChip(wordId: String): String = "wordChip:$wordId"

    fun wordMark(wordId: String): String = "wordMark:$wordId"
}
