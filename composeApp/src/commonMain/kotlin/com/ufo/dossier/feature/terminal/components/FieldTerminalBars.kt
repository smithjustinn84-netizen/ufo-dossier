package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.components.TerminalChip
import com.ufo.dossier.core.designsystem.components.TerminalStatusLed
import com.ufo.dossier.core.designsystem.components.soundTooltip
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.WordCategory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun FieldTerminalTopBar(
    scenario: CaseScenario,
    caseState: CaseState,
    isSoundMuted: Boolean,
    onBackToArchive: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenFieldLog: () -> Unit,
    onOpenManual: () -> Unit = {},
) {
    val notesCount = caseState.inspectedHotspotIds.size
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(FieldTerminalColors.TerminalPanel),
    ) {
        CrtScanlineOverlay(
            modifier = Modifier.matchParentSize(),
            lineAlpha = 0.055f,
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TerminalChip(
                    text = "‹ FILES",
                    contentColor = FieldTerminalColors.AgedManila,
                    containerColor = FieldTerminalColors.TerminalPanelRaised,
                    borderColor = FieldTerminalColors.TerminalBorder,
                    onClick = onBackToArchive,
                    horizontalPadding = 8.dp,
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    val shortTitle = scenario.title.substringAfter(": ", scenario.title).uppercase()
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TerminalStatusLed(
                            color = if (caseState.caseClosed) {
                                FieldTerminalColors.NominalPhosphor
                            } else {
                                FieldTerminalColors.AmberPhosphor
                            },
                            size = 6.dp,
                        )
                        Text(
                            text = shortTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = FieldTerminalColors.AmberPhosphor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = if (caseState.caseClosed) {
                            "${scenario.caseCode} • DECLASSIFIED ${caseState.finalRank?.grade ?: "B"}-RANK"
                        } else {
                            "${scenario.caseCode} • ${scenario.dateLabel}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (caseState.caseClosed) FieldTerminalColors.NominalPhosphor else FieldTerminalColors.TerminalTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                TerminalChip(
                    text = if (isSoundMuted) "SFX OFF" else "SFX ON",
                    contentColor = if (isSoundMuted) FieldTerminalColors.TerminalTextMuted else FieldTerminalColors.AgedManila,
                    containerColor = FieldTerminalColors.MatteCharcoal,
                    borderColor = FieldTerminalColors.TerminalBorder,
                    onClick = onToggleMute,
                    horizontalPadding = 7.dp,
                    tooltip = soundTooltip(isSoundMuted),
                )

                TerminalChip(
                    text = if (notesCount > 0) "NOTES $notesCount" else "NOTES",
                    contentColor = FieldTerminalColors.AgedManila,
                    containerColor = FieldTerminalColors.MatteCharcoal,
                    borderColor = FieldTerminalColors.TerminalBorder,
                    onClick = onOpenFieldLog,
                    horizontalPadding = 7.dp,
                    tooltip = "Case notes: examined clues and timeline",
                )

                TerminalChip(
                    text = "?",
                    contentColor = FieldTerminalColors.AmberPhosphor,
                    containerColor = FieldTerminalColors.MatteCharcoal,
                    borderColor = FieldTerminalColors.TerminalBorder,
                    onClick = onOpenManual,
                    horizontalPadding = 8.dp,
                    modifier = Modifier.widthIn(min = 34.dp),
                    tooltip = "Open field manual",
                    contentDescription = "Open Field Manual",
                )
            }
            HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)
        }
    }
}

@Composable
internal fun FieldDispatchBanner(
    caseState: CaseState,
    onStreamingChunk: (String) -> Unit,
) {
    val targetNote = caseState.lastDispatchNote
    val currentOnStreamingChunk by rememberUpdatedState(onStreamingChunk)

    var streamedNote by remember(caseState.caseId) { mutableStateOf(targetNote) }
    var isStreaming by remember(caseState.caseId) { mutableStateOf(false) }

    val targetAccent = when {
        caseState.caseClosed -> FieldTerminalColors.NominalPhosphor
        targetNote.startsWith("REJECTED") -> FieldTerminalColors.RedactedCrimson
        targetNote.startsWith("CLOSE") -> FieldTerminalColors.AmberPhosphor
        targetNote.startsWith("SCAN") || targetNote.contains("Run ") -> FieldTerminalColors.SkepticalTeal
        targetNote.startsWith("DECLASSIFIED") -> FieldTerminalColors.NominalPhosphor
        else -> FieldTerminalColors.AmberPhosphor
    }
    val accent by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = tween(durationMillis = 220),
        label = "dispatchAccent",
    )
    val flashAlpha = remember(caseState.caseId) { Animatable(0f) }

    LaunchedEffect(caseState.caseId, targetNote) {
        if (targetNote.isNotBlank()) {
            launch {
                flashAlpha.snapTo(0.14f)
                flashAlpha.animateTo(0f, animationSpec = tween(durationMillis = 360))
            }
        }
        if (targetNote.isBlank() || targetNote == streamedNote) {
            streamedNote = targetNote
            isStreaming = false
            return@LaunchedEffect
        }
        isStreaming = true
        streamedNote = ""
        val chunkSize = 5
        var index = 0
        while (index < targetNote.length) {
            val end = (index + chunkSize).coerceAtMost(targetNote.length)
            val chunk = targetNote.substring(index, end)
            streamedNote = targetNote.substring(0, end)
            currentOnStreamingChunk(chunk)
            index = end
            delay(12L)
        }
        isStreaming = false
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(FieldTerminalColors.MatteCharcoal)
            .drawBehind {
                val a = flashAlpha.value
                if (a > 0f) {
                    drawRect(accent.copy(alpha = a))
                }
            }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .heightIn(min = 18.dp)
                .background(accent, RoundedCornerShape(1.dp)),
        )
        Text(
            text = dispatchAnnotated(
                note = if (isStreaming) "${streamedNote}▌" else streamedNote,
                accent = accent,
            ),
            style = MaterialTheme.typography.bodySmall,
            color = FieldTerminalColors.AgedManila,
            minLines = 2,
            modifier = Modifier.weight(1f),
        )
    }
    HorizontalDivider(color = accent.copy(alpha = 0.45f), thickness = 1.dp)
}

/**
 * Dispatch notes are written as "TAG [subject]: body". Colour the tag so the player can read
 * the outcome (REJECTED / CLOSE / DECLASSIFIED / WORD BANK) at a glance before the details.
 */
private fun dispatchAnnotated(note: String, accent: Color) = buildAnnotatedString {
    val splitAt = note.indexOf(": ").takeIf { it in 1..48 }
    if (splitAt == null) {
        append(note)
    } else {
        withStyle(SpanStyle(color = accent, fontWeight = FontWeight.Bold)) {
            append(note.substring(0, splitAt + 1))
        }
        append(note.substring(splitAt + 1))
    }
}

internal fun wordCategoryColor(category: WordCategory): Color = when (category) {
    WordCategory.PERSON -> FieldTerminalColors.CategoryWho
    WordCategory.ACTION -> FieldTerminalColors.CategoryAction
    WordCategory.DETAIL -> FieldTerminalColors.CategoryData
}
