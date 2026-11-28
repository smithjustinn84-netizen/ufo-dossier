package com.ufo.dossier.core.ui

import androidx.compose.ui.input.key.KeyEvent

actual val KeyEvent.isAutoRepeat: Boolean
    get() = nativeKeyEvent.repeatCount > 0
