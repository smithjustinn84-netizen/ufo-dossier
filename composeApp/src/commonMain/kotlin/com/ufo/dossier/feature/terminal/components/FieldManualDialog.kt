package com.ufo.dossier.feature.terminal.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.components.TerminalChip
import com.ufo.dossier.core.designsystem.components.TerminalStatusLed
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme

/**
 * 1-page terminal-styled quick-reference Field Manual covering the three core investigation
 * mechanics: Explore & Loupe, Red Herrings, and the Two-or-Fewer deduction verification rule.
 */
@Composable
internal fun FieldManualDialog(onDismiss: () -> Unit) {
    val scrollState = rememberScrollState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 18.dp),
            color = FieldTerminalColors.TerminalPanel,
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(1.5.dp, FieldTerminalColors.AmberPhosphor),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                CrtScanlineOverlay(
                    modifier = Modifier.matchParentSize(),
                    lineAlpha = 0.055f,
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TerminalStatusLed(
                                    color = FieldTerminalColors.AmberPhosphor,
                                    size = 6.dp,
                                )
                                Text(
                                    text = "DOC // SOP-01",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FieldTerminalColors.AmberPhosphor,
                                )
                            }
                            Text(
                                text = "FIELD MANUAL — QUICK REFERENCE",
                                style = MaterialTheme.typography.titleSmall,
                                color = FieldTerminalColors.AgedManila,
                            )
                        }
                        TerminalChip(
                            text = "CLOSE",
                            contentColor = FieldTerminalColors.TerminalTextMuted,
                            containerColor = FieldTerminalColors.MatteCharcoal,
                            borderColor = FieldTerminalColors.TerminalBorder,
                            onClick = onDismiss,
                            horizontalPadding = 10.dp,
                        )
                    }

                    HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)

                    ManualSectionCard(
                        index = "01",
                        title = "EXPLORE & LOUPE",
                        accent = FieldTerminalColors.AmberPhosphor,
                    ) {
                        ManualBullet(
                            lead = "Inspect Pins:",
                            body = "Tap numbered scene pins to examine witnesses, artifacts, and field reports.",
                            accent = FieldTerminalColors.AmberPhosphor,
                        )
                        ManualBullet(
                            lead = "Scene Labels:",
                            body =
                                "Tap highlighted in-scene labels (badges, stamps, timestamps, signs) and clue " +
                                    "keywords to collect them into your Word Bank.",
                            accent = FieldTerminalColors.AmberPhosphor,
                        )
                        ManualBullet(
                            lead = "Lab Scans:",
                            body =
                                "Run forensic Lab Scans on locked or obscured evidence to reveal hidden readings and " +
                                    "extra words.",
                            accent = FieldTerminalColors.SkepticalTeal,
                        )
                    }

                    ManualSectionCard(
                        index = "02",
                        title = "RED HERRINGS",
                        accent = FieldTerminalColors.SkepticalTeal,
                    ) {
                        ManualBullet(
                            lead = "Verify Testimony:",
                            body =
                                "Hostile or panicked witnesses lie and deflect. Never trust a statement at face value.",
                            accent = FieldTerminalColors.RedactedCrimson,
                        )
                        ManualBullet(
                            lead = "Cross-Check:",
                            body =
                                "Compare witness claims against physical artifacts and Lab Scan readouts—some banked " +
                                    "words are decoys.",
                            accent = FieldTerminalColors.SkepticalTeal,
                        )
                    }

                    ManualSectionCard(
                        index = "03",
                        title = "TWO OR FEWER",
                        accent = FieldTerminalColors.NominalPhosphor,
                    ) {
                        ManualBullet(
                            lead = "Verify Sheets:",
                            body = "Place collected words into deduction blanks and tap VERIFY to test your theory.",
                            accent = FieldTerminalColors.AgedManila,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            VerificationBadge(
                                label = "REJECTED",
                                detail = "3+ WRONG",
                                accent = FieldTerminalColors.RedactedCrimson,
                                modifier = Modifier.weight(1f),
                            )
                            VerificationBadge(
                                label = "CLOSE",
                                detail = "1–2 WRONG",
                                accent = FieldTerminalColors.AmberPhosphor,
                                modifier = Modifier.weight(1f),
                            )
                            VerificationBadge(
                                label = "DECLASSIFIED",
                                detail = "0 MISTAKES",
                                accent = FieldTerminalColors.NominalPhosphor,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)

                    TerminalChip(
                        text = "ACKNOWLEDGE // RETURN TO TERMINAL",
                        contentColor = FieldTerminalColors.MatteCharcoal,
                        containerColor = FieldTerminalColors.AmberPhosphor,
                        borderColor = FieldTerminalColors.AmberPhosphor,
                        onClick = onDismiss,
                        minHeight = 42.dp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun ManualSectionCard(index: String, title: String, accent: Color, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = FieldTerminalColors.MatteCharcoal,
        shape = RoundedCornerShape(3.dp),
        border = BorderStroke(1.dp, FieldTerminalColors.TerminalBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .heightIn(min = 24.dp)
                    .background(accent),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "$index · $title",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                )
                content()
            }
        }
    }
}

@Composable
private fun ManualBullet(lead: String, body: String, accent: Color) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = accent, fontWeight = FontWeight.Bold)) {
                append("$lead ")
            }
            append(body)
        },
        style = MaterialTheme.typography.bodySmall,
        color = FieldTerminalColors.TerminalText,
    )
}

@Composable
private fun VerificationBadge(label: String, detail: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = FieldTerminalColors.TerminalPanel,
        shape = RoundedCornerShape(3.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.labelSmall,
                color = FieldTerminalColors.TerminalTextMuted,
                maxLines = 1,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 760)
@Composable
private fun FieldManualDialogPreview() {
    FieldTerminalTheme {
        FieldManualDialog(onDismiss = {})
    }
}
