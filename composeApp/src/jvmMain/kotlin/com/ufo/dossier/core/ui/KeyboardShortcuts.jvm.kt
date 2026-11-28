package com.ufo.dossier.core.ui

import androidx.compose.ui.input.key.KeyEvent
import java.awt.KeyboardFocusManager
import java.util.concurrent.ConcurrentHashMap
import java.awt.event.KeyEvent as AwtKeyEvent

/**
 * AWT key events carry no repeat count: holding a key just sends KEY_PRESSED again, either with
 * no KEY_RELEASED in between (macOS, Windows) or with one (X11). A press counts as a repeat when
 * its key is still down from an earlier press.
 */
actual val KeyEvent.isAutoRepeat: Boolean
    get() {
        val awtEvent = nativeKeyEvent as? AwtKeyEvent ?: return false
        return AwtKeyRepeatTracker.isRepeat(awtEvent)
    }

/**
 * Watches every key event through a [KeyboardFocusManager] dispatcher, which runs before Compose
 * sees the event. Compose code only ever asks about key-downs, so it never sees the releases on
 * its own. The tracker installs itself the first time it's used. The press that triggers that is
 * reported as fresh, which is correct for a first press.
 */
private object AwtKeyRepeatTracker {
    private val heldKeys = ConcurrentHashMap.newKeySet<Int>()
    private val repeatPresses = ConcurrentHashMap.newKeySet<AwtKeyEvent>()

    init {
        val focusManager = KeyboardFocusManager.getCurrentKeyboardFocusManager()
        focusManager.addKeyEventDispatcher { event ->
            when (event.id) {
                AwtKeyEvent.KEY_PRESSED -> {
                    repeatPresses.clear()
                    if (!heldKeys.add(event.keyCode)) repeatPresses += event
                }

                AwtKeyEvent.KEY_RELEASED -> heldKeys.remove(event.keyCode)
            }
            false
        }
        // Keys released while another window had focus never send KEY_RELEASED here.
        focusManager.addPropertyChangeListener("activeWindow") { heldKeys.clear() }
    }

    fun isRepeat(event: AwtKeyEvent): Boolean = event in repeatPresses
}
