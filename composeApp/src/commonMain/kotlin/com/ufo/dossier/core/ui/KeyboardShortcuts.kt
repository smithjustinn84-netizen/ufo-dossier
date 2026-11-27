package com.ufo.dossier.core.ui

import androidx.compose.foundation.focusable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type

/**
 * One keyboard shortcut. The same instance drives both the key handler and the entry shown in
 * the system Keyboard Shortcut Helper, so the two can never disagree.
 */
data class TerminalShortcut(
    val label: String,
    val key: Key,
    val ctrl: Boolean = false,
    val shift: Boolean = false,
    /** Extra keys that trigger the same action (e.g. the numpad Enter); not listed in the helper. */
    val alternateKeys: Set<Key> = emptySet(),
)

data class TerminalShortcutGroup(
    val title: String,
    val shortcuts: List<TerminalShortcut>,
)

object TerminalShortcuts {
    val ToggleSound = TerminalShortcut("Toggle sound effects", Key.M, ctrl = true)
    val ExploreMode = TerminalShortcut("Explore mode", Key.One, ctrl = true, alternateKeys = setOf(Key.NumPad1))
    val DeduceMode = TerminalShortcut("Deduce mode", Key.Two, ctrl = true, alternateKeys = setOf(Key.NumPad2))
    val NextTab = TerminalShortcut("Next scene or panel", Key.Tab, ctrl = true)
    val PreviousTab = TerminalShortcut("Previous scene or panel", Key.Tab, ctrl = true, shift = true)
    val VerifyPanel = TerminalShortcut("Verify panel", Key.Enter, ctrl = true, alternateKeys = setOf(Key.NumPadEnter))
}

/** The current screen's shortcuts, read by the Activity when the user opens the shortcut helper. */
object PublishedKeyboardShortcuts {
    @kotlin.concurrent.Volatile
    var groups: List<TerminalShortcutGroup> = emptyList()
        private set

    internal fun publish(owner: Any, value: List<TerminalShortcutGroup>) {
        currentOwner = owner
        groups = value
    }

    internal fun withdraw(owner: Any) {
        if (currentOwner === owner) {
            currentOwner = null
            groups = emptyList()
        }
    }

    private var currentOwner: Any? = null
}

fun KeyEvent.matches(shortcut: TerminalShortcut): Boolean =
    (key == shortcut.key || key in shortcut.alternateKeys) &&
        isCtrlPressed == shortcut.ctrl &&
        isShiftPressed == shortcut.shift &&
        !isAltPressed &&
        !isMetaPressed

/** True while a key is held down and the platform is sending auto-repeat events. */
expect val KeyEvent.isAutoRepeat: Boolean

/**
 * Makes this screen container the owner of its keyboard shortcuts: it takes initial focus so key
 * events reach it with no child focused, keeps receiving them while any child is focused, and
 * publishes [groups] to the system Keyboard Shortcut Helper while the screen is shown.
 *
 * [onShortcut] sees each fresh key press once (no key-ups, no auto-repeat) and returns true only
 * when it acted, so unhandled keys still reach focused children and focus traversal.
 */
@Composable
fun Modifier.keyboardShortcutHost(
    groups: List<TerminalShortcutGroup>,
    onShortcut: (KeyEvent) -> Boolean,
): Modifier {
    val focusRequester = remember { FocusRequester() }
    val currentOnShortcut by rememberUpdatedState(onShortcut)
    val owner = remember { Any() }

    DisposableEffect(groups) {
        PublishedKeyboardShortcuts.publish(owner, groups)
        onDispose { PublishedKeyboardShortcuts.withdraw(owner) }
    }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    return this
        .onPreviewKeyEvent { event ->
            if (event.type != KeyEventType.KeyDown || event.isAutoRepeat) {
                false
            } else {
                currentOnShortcut(event)
            }
        }
        .focusRequester(focusRequester)
        .focusable()
}
