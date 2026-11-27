package com.ufo.dossier.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.ufo.dossier.core.preferences.TerminalSettings

/** Whether analog CRT scanline overlays and phosphor screen shaders should be rendered. */
val LocalCrtEffectsEnabled = compositionLocalOf { true }

/** Whether phosphor clue contours start enabled when entering a freeze-frame scene. */
val LocalClueOutlinesDefault = compositionLocalOf { true }

private object NoOpHapticFeedback : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}

@Composable
fun FieldTerminalTheme(
    settings: TerminalSettings = TerminalSettings.Default,
    content: @Composable () -> Unit,
) {
    val platformHaptic = LocalHapticFeedback.current
    val effectiveHaptic = if (settings.isHapticsEnabled) platformHaptic else NoOpHapticFeedback

    CompositionLocalProvider(
        LocalCrtEffectsEnabled provides settings.isCrtEffectsEnabled,
        LocalClueOutlinesDefault provides settings.showClueOutlinesByDefault,
        LocalHapticFeedback provides effectiveHaptic,
    ) {
        MaterialTheme(
            colorScheme = FieldTerminalColorScheme,
            typography = FieldTerminalTypography,
            content = content,
        )
    }
}
