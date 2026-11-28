package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.WordCategory
import com.ufo.dossier.feature.terminal.components.FieldDispatchToast
import kotlinx.coroutines.delay

/**
 * Tier-4 floating transient event toast replacing the permanent 2-line dispatch banner.
 * Takes 0dp of permanent layout height, filters out routine in-place navigation updates
 * (scene switches, clue inspection, blank placement), and surfaces meaningful milestones
 * (`WORD BANK +N`, `SCAN COMPLETE`, `CLOSE`, `REJECTED`, `DECLASSIFIED`) cleanly over the viewport.
 */
@Composable
internal fun FieldDispatchToast(
    caseState: CaseState,
    onStreamingChunk: (String) -> Unit,
    modifier: Modifier = Modifier,
    introOpen: Boolean = false,
) {
    val targetNote = caseState.lastDispatchNote
    val currentOnStreamingChunk by rememberUpdatedState(onStreamingChunk)

    // Seed with the note present on screen entry so opening a saved case never flashes a stale toast.
    var lastSeenNote by remember(caseState.caseId) { mutableStateOf(targetNote) }
    var activeNote by remember(caseState.caseId) { mutableStateOf("") }
    var streamedNote by remember(caseState.caseId) { mutableStateOf("") }
    var isStreaming by remember(caseState.caseId) { mutableStateOf(false) }
    var visible by remember(caseState.caseId) { mutableStateOf(false) }
    var toastEpoch by remember(caseState.caseId) { mutableIntStateOf(0) }

    SideEffect {
        if (targetNote != lastSeenNote) {
            lastSeenNote = targetNote
            if (shouldShowDispatchToast(targetNote)) {
                activeNote = targetNote
                toastEpoch++
            }
        }
    }

    // Nothing streams behind the case intro. When the intro closes, the case's opening note
    // (the how-to-explore hint) plays once, so a new player actually gets to read it.
    var introWasOpen by remember(caseState.caseId) { mutableStateOf(introOpen) }
    LaunchedEffect(introOpen) {
        if (introOpen) {
            introWasOpen = true
        } else if (introWasOpen) {
            introWasOpen = false
            if (targetNote.isNotBlank()) {
                activeNote = targetNote
                toastEpoch++
            }
        }
    }

    LaunchedEffect(caseState.caseId, toastEpoch, introOpen) {
        if (introOpen) {
            visible = false
            return@LaunchedEffect
        }
        if (toastEpoch == 0 || activeNote.isBlank()) return@LaunchedEffect
        val note = activeNote
        visible = true
        isStreaming = true
        streamedNote = ""
        val chunkSize = 6
        var index = 0
        while (index < note.length) {
            val end = (index + chunkSize).coerceAtMost(note.length)
            val chunk = note.substring(index, end)
            streamedNote = note.substring(0, end)
            currentOnStreamingChunk(chunk)
            index = end
            delay(10L)
        }
        isStreaming = false
        val holdMillis = when {
            note.startsWith("REJECTED") ||
                note.startsWith("CLOSE") ||
                note.startsWith("DECLASSIFIED") ||
                note.startsWith("CASE DECLASSIFIED") -> 3_600L

            else -> 2_500L
        }
        delay(holdMillis)
        visible = false
    }

    val accent = when {
        activeNote.startsWith("REJECTED") -> FieldTerminalColors.RedactedCrimson

        activeNote.startsWith("CLOSE") -> FieldTerminalColors.AmberPhosphor

        activeNote.startsWith("SCAN") -> FieldTerminalColors.SkepticalTeal

        activeNote.startsWith("DECLASSIFIED") || activeNote.startsWith("CASE DECLASSIFIED") ->
            FieldTerminalColors.NominalPhosphor

        else -> FieldTerminalColors.AmberPhosphor
    }

    AnimatedVisibility(
        visible = visible && activeNote.isNotBlank(),
        enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { -it / 2 },
        exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { -it / 2 },
        modifier = modifier
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .widthIn(max = 520.dp),
    ) {
        Surface(
            color = FieldTerminalColors.MatteCharcoal.copy(alpha = 0.95f),
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button) { visible = false },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .fillMaxHeight()
                        .heightIn(min = 16.dp)
                        .background(accent, RoundedCornerShape(1.dp)),
                )
                Text(
                    text = dispatchAnnotated(
                        note = if (isStreaming) "$streamedNote▌" else streamedNote,
                        accent = accent,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = FieldTerminalColors.AgedManila,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

internal fun shouldShowDispatchToast(note: String): Boolean {
    if (note.isBlank()) return false
    return !note.startsWith("SCENE //") &&
        !note.startsWith("INSPECTING [") &&
        !note.startsWith("PLACED [") &&
        !note.startsWith("Cleared blank")
}

/**
 * Dispatch notes are written as "TAG [subject]: body". Colour the tag so the player can read
 * the outcome (REJECTED / CLOSE / DECLASSIFIED / WORD BANK) at a glance before the details.
 */
internal fun dispatchAnnotated(note: String, accent: Color) = buildAnnotatedString {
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
