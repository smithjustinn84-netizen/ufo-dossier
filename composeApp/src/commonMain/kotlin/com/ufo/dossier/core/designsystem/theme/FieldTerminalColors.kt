package com.ufo.dossier.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

/**
 * 1990s Declassified UAP Field Terminal color tokens.
 */
object FieldTerminalColors {
    val MatteCharcoal = Color(0xFF121413)
    val TerminalPanel = Color(0xFF1B1F1D)
    val TerminalPanelRaised = Color(0xFF232825)
    val TerminalBorder = Color(0xFF353D39)

    val AgedManila = Color(0xFFE8DFCA)
    val AgedManilaElevated = Color(0xFFF0E8D6)
    val AgedManilaBorder = Color(0xFFB8AA88)
    val DossierInk = Color(0xFF1A1916)
    val DossierInkMuted = Color(0xFF4F483B)

    val AmberPhosphor = Color(0xFFFFB300)
    val AmberPhosphorMuted = Color(0xFF8C6408)
    val AmberPhosphorSoft = Color(0x29FFB300)

    val NominalPhosphor = Color(0xFF4ADE80)
    val RedactedCrimson = Color(0xFFD9463E)
    val ClassifiedStamp = Color(0xFFB71C1C)
    val SkepticalTeal = Color(0xFF5EEAD4)

    // Word-bank categories. Deliberately distinct from the state colours
    // (amber = selected, green = solved, teal = forensic scan, crimson = rejected).
    val CategoryWho = Color(0xFFD8B4FE)
    val CategoryAction = Color(0xFF7DD3FC)
    val CategoryData = Color(0xFFE8DFCA)

    // Ink variants that stay legible on manila paper surfaces.
    val SolvedInk = Color(0xFF1B5E20)
    val SolvedPaper = Color(0xFFD2E4CB)
    val CautionInk = Color(0xFF7A4F00)
    val CautionPaper = Color(0xFFFAF0D1)
    val RejectedPaper = Color(0xFFF6DFDF)
    val BlankPaper = Color(0xFFF7F1E3)

    val CensorBarBlack = Color(0xFF0A0A0A)
    val TerminalText = Color(0xFFE2E6DF)
    val TerminalTextMuted = Color(0xFF939E97)
}

internal val FieldTerminalColorScheme = darkColorScheme(
    primary = FieldTerminalColors.AmberPhosphor,
    onPrimary = FieldTerminalColors.MatteCharcoal,
    primaryContainer = FieldTerminalColors.TerminalPanelRaised,
    onPrimaryContainer = FieldTerminalColors.AmberPhosphor,
    secondary = FieldTerminalColors.SkepticalTeal,
    onSecondary = FieldTerminalColors.MatteCharcoal,
    tertiary = FieldTerminalColors.NominalPhosphor,
    onTertiary = FieldTerminalColors.MatteCharcoal,
    background = FieldTerminalColors.MatteCharcoal,
    onBackground = FieldTerminalColors.TerminalText,
    surface = FieldTerminalColors.TerminalPanel,
    onSurface = FieldTerminalColors.TerminalText,
    surfaceVariant = FieldTerminalColors.TerminalPanelRaised,
    onSurfaceVariant = FieldTerminalColors.TerminalTextMuted,
    outline = FieldTerminalColors.TerminalBorder,
    outlineVariant = Color(0xFF2A302D),
    secondaryContainer = Color(0xFF2C3330),
    onSecondaryContainer = FieldTerminalColors.SkepticalTeal,
    tertiaryContainer = Color(0xFF0D2A19),
    onTertiaryContainer = FieldTerminalColors.NominalPhosphor,
    surfaceDim = FieldTerminalColors.MatteCharcoal,
    surfaceBright = FieldTerminalColors.TerminalPanelRaised,
    surfaceContainerLowest = Color(0xFF0D0F0E),
    surfaceContainerLow = FieldTerminalColors.MatteCharcoal,
    surfaceContainer = FieldTerminalColors.TerminalPanel,
    surfaceContainerHigh = FieldTerminalColors.TerminalPanelRaised,
    surfaceContainerHighest = Color(0xFF2C3330),
    surfaceTint = FieldTerminalColors.AmberPhosphor,
    inverseSurface = FieldTerminalColors.AgedManila,
    inverseOnSurface = FieldTerminalColors.DossierInk,
    inversePrimary = FieldTerminalColors.AmberPhosphorMuted,
    scrim = Color(0xFF000000),
    error = FieldTerminalColors.RedactedCrimson,
    onError = Color.White,
    errorContainer = Color(0xFF3A1514),
    onErrorContainer = Color(0xFFFFB4AE),
)
