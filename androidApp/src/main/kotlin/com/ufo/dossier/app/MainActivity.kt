package com.ufo.dossier.app

import android.os.Bundle
import android.view.KeyEvent
import android.view.KeyboardShortcutGroup
import android.view.KeyboardShortcutInfo
import android.view.Menu
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.core.graphics.toColorInt
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ufo.dossier.core.ui.PublishedKeyboardShortcuts

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark("#121413".toColorInt()),
            navigationBarStyle = SystemBarStyle.dark("#121413".toColorInt()),
        )
        setContent {
            FieldTerminalApp()
        }
    }

    // Lists the visible screen's shortcuts in the system Keyboard Shortcut Helper (Meta+/).
    override fun onProvideKeyboardShortcuts(data: MutableList<KeyboardShortcutGroup>, menu: Menu?, deviceId: Int) {
        super.onProvideKeyboardShortcuts(data, menu, deviceId)
        PublishedKeyboardShortcuts.groups.forEach { group ->
            data += KeyboardShortcutGroup(
                group.title,
                group.shortcuts.map { shortcut ->
                    var modifiers = 0
                    if (shortcut.ctrl) modifiers = modifiers or KeyEvent.META_CTRL_ON
                    if (shortcut.shift) modifiers = modifiers or KeyEvent.META_SHIFT_ON
                    KeyboardShortcutInfo(shortcut.label, shortcut.key.nativeKeyCode, modifiers)
                },
            )
        }
    }
}
