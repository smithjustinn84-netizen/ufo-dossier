package com.ufo.dossier.feature.start

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ufo.dossier.core.designsystem.components.TerminalChip
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme

@Composable
internal fun FieldProtocolDialog(onDismiss: () -> Unit, onProceed: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = FieldTerminalColors.TerminalPanel,
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(1.5.dp, FieldTerminalColors.AmberPhosphor),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "FIELD PROTOCOL BRIEFING",
                        style = MaterialTheme.typography.titleSmall,
                        color = FieldTerminalColors.AmberPhosphor,
                    )
                    TerminalChip(
                        text = "CLOSE",
                        contentColor = FieldTerminalColors.TerminalTextMuted,
                        containerColor = FieldTerminalColors.MatteCharcoal,
                        borderColor = FieldTerminalColors.TerminalBorder,
                        onClick = onDismiss,
                        minHeight = 30.dp,
                        horizontalPadding = 8.dp,
                    )
                }

                HorizontalDivider(color = FieldTerminalColors.TerminalBorder)

                ProtocolStepRow(
                    stepCode = "01",
                    title = "EXPLORE FREEZE-FRAMES",
                    tint = FieldTerminalColors.AmberPhosphor,
                    body =
                        "Tap outlined clues across 3 incident scenes to zoom in and extract WHO, ACT, and DATA terms " +
                            "into your Word Bank.",
                )
                ProtocolStepRow(
                    stepCode = "02",
                    title = "SCAN PHYSICAL EXHIBITS",
                    tint = FieldTerminalColors.SkepticalTeal,
                    body =
                        "Calibrate the Oscilloscope, UV Scanner, Cipher Tumbler, and 16mm Scrubber to uncover " +
                            "readings that expose cover stories.",
                )
                ProtocolStepRow(
                    stepCode = "03",
                    title = "DEDUCE & DECLASSIFY",
                    tint = FieldTerminalColors.NominalPhosphor,
                    body =
                        "Fill redacted dossier blanks by tapping or dragging words. No timers or lockouts — verify " +
                            "until all 3 panels are DECLASSIFIED.",
                )

                HorizontalDivider(color = FieldTerminalColors.TerminalBorder)

                StartPrimaryButton(
                    title = "ENTER CASE ARCHIVE",
                    subtitle = "PROGRESS SAVES AUTOMATICALLY",
                    breathingAlphaProvider = { 1f },
                    onClick = onProceed,
                )
            }
        }
    }
}

@Composable
internal fun ProtocolStepRow(stepCode: String, title: String, tint: Color, body: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = stepCode,
            style = MaterialTheme.typography.labelMedium,
            color = FieldTerminalColors.MatteCharcoal,
            modifier = Modifier
                .background(tint, RoundedCornerShape(2.dp))
                .padding(horizontal = 6.dp, vertical = 3.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = tint,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = FieldTerminalColors.TerminalText,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun FieldProtocolDialogPreview() {
    FieldTerminalTheme {
        FieldProtocolDialog(onDismiss = {}, onProceed = {})
    }
}
