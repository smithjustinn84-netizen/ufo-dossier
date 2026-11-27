package com.ufo.dossier.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.RubberStampBadge
import com.ufo.dossier.core.designsystem.components.TerminalBackIcon
import com.ufo.dossier.core.designsystem.components.TerminalChevronIcon
import com.ufo.dossier.core.designsystem.components.TerminalChip
import com.ufo.dossier.core.designsystem.components.TerminalDeduceIcon
import com.ufo.dossier.core.designsystem.components.TerminalExploreIcon
import com.ufo.dossier.core.designsystem.components.TerminalIconButton
import com.ufo.dossier.core.designsystem.components.TerminalManualIcon
import com.ufo.dossier.core.designsystem.components.TerminalNotesIcon
import com.ufo.dossier.core.designsystem.components.TerminalOutlinesIcon
import com.ufo.dossier.core.designsystem.components.TerminalSettingsIcon
import com.ufo.dossier.core.designsystem.components.TerminalSoundIcon
import com.ufo.dossier.core.designsystem.components.TerminalStatusLed
import com.ufo.dossier.core.designsystem.components.TerminalZoomIcon
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme

// Design-system gallery: every shared token and control on one canvas each, so a change to a
// colour, type style or control can be checked at a glance (and by an agent rendering previews).

@Composable
private fun GallerySurface(content: @Composable () -> Unit) {
    FieldTerminalTheme {
        Box(
            modifier = Modifier
                .background(FieldTerminalColors.MatteCharcoal)
                .padding(16.dp),
        ) { content() }
    }
}

@Composable
private fun GalleryLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = FieldTerminalColors.TerminalTextMuted,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Preview(name = "Colors", widthDp = 412, heightDp = 560)
@Composable
fun DesignSystemColorsPreview() {
    val swatches = listOf(
        "MatteCharcoal" to FieldTerminalColors.MatteCharcoal,
        "TerminalPanel" to FieldTerminalColors.TerminalPanel,
        "TerminalPanelRaised" to FieldTerminalColors.TerminalPanelRaised,
        "TerminalBorder" to FieldTerminalColors.TerminalBorder,
        "TerminalText" to FieldTerminalColors.TerminalText,
        "TerminalTextMuted" to FieldTerminalColors.TerminalTextMuted,
        "AmberPhosphor" to FieldTerminalColors.AmberPhosphor,
        "AmberPhosphorMuted" to FieldTerminalColors.AmberPhosphorMuted,
        "NominalPhosphor" to FieldTerminalColors.NominalPhosphor,
        "SkepticalTeal" to FieldTerminalColors.SkepticalTeal,
        "RedactedCrimson" to FieldTerminalColors.RedactedCrimson,
        "ClassifiedStamp" to FieldTerminalColors.ClassifiedStamp,
        "AgedManila" to FieldTerminalColors.AgedManila,
        "AgedManilaBorder" to FieldTerminalColors.AgedManilaBorder,
        "DossierInk" to FieldTerminalColors.DossierInk,
        "CategoryWho" to FieldTerminalColors.CategoryWho,
        "CategoryAction" to FieldTerminalColors.CategoryAction,
        "CategoryData" to FieldTerminalColors.CategoryData,
        "SolvedPaper" to FieldTerminalColors.SolvedPaper,
        "CautionPaper" to FieldTerminalColors.CautionPaper,
        "RejectedPaper" to FieldTerminalColors.RejectedPaper,
        "BlankPaper" to FieldTerminalColors.BlankPaper,
    )
    GallerySurface {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            swatches.forEach { (name, color) ->
                Column(modifier = Modifier.width(120.dp)) {
                    Box(
                        modifier = Modifier
                            .size(120.dp, 40.dp)
                            .background(color)
                            .border(1.dp, FieldTerminalColors.TerminalBorder),
                    )
                    GalleryLabel(name)
                }
            }
        }
    }
}

@Preview(name = "Typography", widthDp = 412, heightDp = 560)
@Composable
fun DesignSystemTypographyPreview() {
    GallerySurface {
        val type = MaterialTheme.typography
        val styles: List<Pair<String, TextStyle>> = listOf(
            "displaySmall" to type.displaySmall,
            "headlineSmall" to type.headlineSmall,
            "titleMedium" to type.titleMedium,
            "titleSmall" to type.titleSmall,
            "bodyLarge" to type.bodyLarge,
            "bodyMedium" to type.bodyMedium,
            "bodySmall" to type.bodySmall,
            "labelLarge" to type.labelLarge,
            "labelMedium" to type.labelMedium,
            "labelSmall" to type.labelSmall,
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            styles.forEach { (name, style) ->
                GalleryLabel(name)
                Text("CASE FILE 18-B", style = style, color = FieldTerminalColors.TerminalText)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Preview(name = "Chips", widthDp = 412, heightDp = 260)
@Composable
fun DesignSystemChipsPreview() {
    GallerySurface {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            GalleryLabel("TerminalChip: idle / active / complete / danger / disabled-look")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TerminalChip(
                    text = "SFX ON",
                    contentColor = FieldTerminalColors.TerminalText,
                    containerColor = FieldTerminalColors.TerminalPanelRaised,
                    borderColor = FieldTerminalColors.TerminalBorder,
                    onClick = {},
                )
                TerminalChip(
                    text = "EXPLORE",
                    contentColor = FieldTerminalColors.MatteCharcoal,
                    containerColor = FieldTerminalColors.AmberPhosphor,
                    borderColor = FieldTerminalColors.AmberPhosphor,
                    onClick = {},
                )
                TerminalChip(
                    text = "SOLVED",
                    contentColor = FieldTerminalColors.NominalPhosphor,
                    containerColor = Color.Transparent,
                    borderColor = FieldTerminalColors.NominalPhosphor,
                )
                TerminalChip(
                    text = "RESET",
                    contentColor = FieldTerminalColors.RedactedCrimson,
                    containerColor = Color.Transparent,
                    borderColor = FieldTerminalColors.RedactedCrimson,
                    onClick = {},
                )
                TerminalChip(
                    text = "LOCKED",
                    contentColor = FieldTerminalColors.TerminalTextMuted,
                    containerColor = FieldTerminalColors.TerminalPanel,
                    borderColor = FieldTerminalColors.TerminalBorder,
                )
                TerminalChip(
                    text = "?",
                    contentColor = FieldTerminalColors.AmberPhosphor,
                    containerColor = FieldTerminalColors.TerminalPanel,
                    borderColor = FieldTerminalColors.AmberPhosphorMuted,
                    onClick = {},
                    contentDescription = "Field manual",
                )
            }
            GalleryLabel("Status LEDs (static in previews)")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                TerminalStatusLed(color = FieldTerminalColors.NominalPhosphor, pulsing = false)
                TerminalStatusLed(color = FieldTerminalColors.AmberPhosphor, pulsing = false)
                TerminalStatusLed(color = FieldTerminalColors.RedactedCrimson, pulsing = false)
                TerminalStatusLed(color = FieldTerminalColors.SkepticalTeal, pulsing = false, size = 10.dp)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Preview(name = "Icons", widthDp = 412, heightDp = 260)
@Composable
fun DesignSystemIconsPreview() {
    val tint = FieldTerminalColors.AmberPhosphor
    val icons: List<Pair<String, @Composable () -> Unit>> = listOf(
        "Back" to { TerminalBackIcon(tint = tint) },
        "Sound" to { TerminalSoundIcon(isMuted = false, tint = tint) },
        "Muted" to { TerminalSoundIcon(isMuted = true, tint = tint) },
        "Manual" to { TerminalManualIcon(tint = tint) },
        "Explore" to { TerminalExploreIcon(tint = tint) },
        "Deduce" to { TerminalDeduceIcon(tint = tint) },
        "Notes" to { TerminalNotesIcon(tint = tint) },
        "Outline" to { TerminalOutlinesIcon(enabled = true, tint = tint) },
        "No outl" to { TerminalOutlinesIcon(enabled = false, tint = tint) },
        "Zoom" to { TerminalZoomIcon(isZoomed = false, tint = tint) },
        "Zoomed" to { TerminalZoomIcon(isZoomed = true, tint = tint) },
        "Chev" to { TerminalChevronIcon(expanded = false, tint = tint) },
        "Chev dn" to { TerminalChevronIcon(expanded = true, tint = tint) },
        "Gear" to { TerminalSettingsIcon(tint = tint) },
    )
    GallerySurface {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            icons.forEach { (name, icon) ->
                Column(
                    modifier = Modifier.width(68.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    TerminalIconButton(
                        contentDescription = name,
                        onClick = {},
                        borderColor = FieldTerminalColors.TerminalBorder,
                    ) { icon() }
                    GalleryLabel(name)
                }
            }
        }
    }
}

@Preview(name = "Stamps", widthDp = 412, heightDp = 200)
@Composable
fun DesignSystemStampsPreview() {
    GallerySurface {
        Box(
            modifier = Modifier
                .background(FieldTerminalColors.AgedManila)
                .padding(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                RubberStampBadge(text = "DECLASSIFIED", tint = FieldTerminalColors.SolvedInk)
                RubberStampBadge(text = "CLASSIFIED", tint = FieldTerminalColors.ClassifiedStamp)
                RubberStampBadge(
                    text = "RANK S",
                    tint = FieldTerminalColors.ClassifiedStamp,
                    rotationDegrees = 4f,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}
