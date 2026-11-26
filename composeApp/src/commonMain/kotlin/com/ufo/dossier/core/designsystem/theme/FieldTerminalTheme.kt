package com.ufo.dossier.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun FieldTerminalTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = FieldTerminalColorScheme,
        typography = FieldTerminalTypography,
        content = content,
    )
}
