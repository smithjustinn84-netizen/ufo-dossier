package com.ufo.dossier.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.components.RubberStampBadge
import com.ufo.dossier.core.designsystem.components.TerminalChip
import com.ufo.dossier.core.designsystem.components.TerminalStatusLed
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme

@Composable
internal fun PurgeArchiveConfirmDialog(
    activeCount: Int,
    declassifiedCount: Int,
    onDismiss: () -> Unit,
    onConfirmPurge: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            color = FieldTerminalColors.TerminalPanel,
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(1.5.dp, FieldTerminalColors.RedactedCrimson),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                CrtScanlineOverlay(
                    modifier = Modifier.matchParentSize(),
                    lineAlpha = 0.055f,
                )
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
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TerminalStatusLed(color = FieldTerminalColors.RedactedCrimson, size = 7.dp)
                            Text(
                                text = "PURGE LOCAL ARCHIVE?",
                                style = MaterialTheme.typography.titleSmall,
                                color = FieldTerminalColors.RedactedCrimson,
                            )
                        }
                        RubberStampBadge(
                            text = "IRREVERSIBLE",
                            tint = FieldTerminalColors.RedactedCrimson,
                            rotationDegrees = -2f,
                        )
                    }

                    HorizontalDivider(color = FieldTerminalColors.TerminalBorder)

                    Text(
                        text =
                            "This permanently wipes all investigation progress stored on this device, " +
                                "including $declassifiedCount declassified and $activeCount active case file(s), " +
                                "collected Word Bank terms, completed lab scans, and field logs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = FieldTerminalColors.TerminalText,
                    )

                    Text(
                        text = "Your audio, display, and haptic settings will not be affected.",
                        style = MaterialTheme.typography.bodySmall,
                        color = FieldTerminalColors.TerminalTextMuted,
                    )

                    HorizontalDivider(color = FieldTerminalColors.TerminalBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TerminalChip(
                            text = "CANCEL",
                            contentColor = FieldTerminalColors.AgedManila,
                            containerColor = FieldTerminalColors.MatteCharcoal,
                            borderColor = FieldTerminalColors.TerminalBorder,
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            minHeight = 42.dp,
                        )
                        TerminalChip(
                            text = "PURGE ALL FILES",
                            contentColor = FieldTerminalColors.MatteCharcoal,
                            containerColor = FieldTerminalColors.RedactedCrimson,
                            borderColor = FieldTerminalColors.RedactedCrimson,
                            onClick = onConfirmPurge,
                            modifier = Modifier.weight(1.2f),
                            minHeight = 42.dp,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 760)
@Composable
private fun PurgeArchiveConfirmDialogPreview() {
    FieldTerminalTheme {
        PurgeArchiveConfirmDialog(activeCount = 1, declassifiedCount = 1, onDismiss = {}, onConfirmPurge = {})
    }
}
