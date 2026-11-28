package com.ufo.dossier.feature.terminal.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.SceneHotspotSpec
import com.ufo.dossier.domain.model.TurnLogEntry
import kotlinx.coroutines.delay

private enum class NotesTab { CLUES, TIMELINE }

/**
 * Case notes: every clue the player has examined, re-readable from anywhere (most importantly
 * from DEDUCE, where the answers are needed), plus the investigation timeline and file actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FieldLogBottomSheet(
    scenario: CaseScenario,
    caseState: CaseState,
    turnLogs: List<TurnLogEntry>,
    onDismiss: () -> Unit,
    onOpenClue: (hotspotId: String) -> Unit,
    onResetCase: () -> Unit,
    onBackToArchive: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tabName by rememberSaveable { mutableStateOf(NotesTab.CLUES.name) }
    val tab = NotesTab.entries.firstOrNull { it.name == tabName } ?: NotesTab.CLUES
    val examined = scenario.allHotspots.count { it.id in caseState.inspectedHotspotIds }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = FieldTerminalColors.MatteCharcoal,
        contentColor = FieldTerminalColors.TerminalText,
        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 340.dp, max = 620.dp)
                .padding(horizontal = 14.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "CASE NOTES // ${scenario.caseCode}",
                    style = MaterialTheme.typography.titleSmall,
                    color = FieldTerminalColors.AmberPhosphor,
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = FieldTerminalColors.TerminalPanel,
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, FieldTerminalColors.TerminalBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NotesStatCell(
                            label = "CLUES",
                            value = "$examined/${scenario.allHotspots.size}",
                            accent = if (examined == scenario.allHotspots.size && examined > 0) {
                                FieldTerminalColors.NominalPhosphor
                            } else {
                                FieldTerminalColors.AgedManila
                            },
                            modifier = Modifier.weight(1f),
                        )
                        VerticalDivider(
                            modifier = Modifier.fillMaxHeight(),
                            thickness = 1.dp,
                            color = FieldTerminalColors.TerminalBorder,
                        )
                        NotesStatCell(
                            label = "WORDS",
                            value = "${caseState.collectedWordIds.size}/${scenario.totalExtractableWords}",
                            accent = FieldTerminalColors.AmberPhosphor,
                            modifier = Modifier.weight(1f),
                        )
                        VerticalDivider(
                            modifier = Modifier.fillMaxHeight(),
                            thickness = 1.dp,
                            color = FieldTerminalColors.TerminalBorder,
                        )
                        NotesStatCell(
                            label = "PANELS",
                            value = "${caseState.solvedPanelIds.size}/${scenario.panels.size}",
                            accent = if (caseState.solvedPanelIds.size == scenario.panels.size) {
                                FieldTerminalColors.NominalPhosphor
                            } else {
                                FieldTerminalColors.AgedManila
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            TerminalUnderlineTabRow(
                items = listOf(
                    TerminalUnderlineTabItem(
                        id = NotesTab.CLUES.name,
                        label = "CLUES",
                        statusText = "$examined READ",
                        isSelected = tab == NotesTab.CLUES,
                    ),
                    TerminalUnderlineTabItem(
                        id = NotesTab.TIMELINE.name,
                        label = "TIMELINE",
                        statusText = "${turnLogs.size} EVENTS",
                        isSelected = tab == NotesTab.TIMELINE,
                    ),
                ),
                onSelect = { tabName = it },
                containerColor = FieldTerminalColors.MatteCharcoal,
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 4.dp),
            ) {
                when (tab) {
                    NotesTab.CLUES -> {
                        if (examined == 0) {
                            item(key = "empty:clues", contentType = "empty_note") {
                                EmptyNote(
                                    "No clues read yet. Tap highlighted objects in a scene to examine them — everything you read is kept here.",
                                )
                            }
                        }
                        scenario.scenes.forEach { scene ->
                            val read = scene.hotspots.filter { it.id in caseState.inspectedHotspotIds }
                            val unread = scene.hotspots.size - read.size
                            val sceneDone = scene.hotspots.all { scenario.isHotspotComplete(it, caseState) }
                            if (read.isEmpty() && examined == 0) return@forEach
                            item(key = "scene:${scene.id}", contentType = "scene_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = scene.title.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (sceneDone) {
                                            FieldTerminalColors.NominalPhosphor
                                        } else {
                                            FieldTerminalColors.AgedManila
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    val badgeText = when {
                                        sceneDone -> "${scene.hotspots.size}/${scene.hotspots.size} ✓"
                                        unread > 0 -> "$unread UNEXAMINED"
                                        else -> "${read.size}/${scene.hotspots.size} READ"
                                    }
                                    val badgeColor = when {
                                        sceneDone -> FieldTerminalColors.NominalPhosphor
                                        unread > 0 -> FieldTerminalColors.TerminalTextMuted
                                        else -> FieldTerminalColors.AmberPhosphor
                                    }
                                    Text(
                                        text = badgeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = badgeColor,
                                    )
                                }
                            }
                            items(
                                items = read,
                                key = { "clue:${it.id}" },
                                contentType = { "clue_card" },
                            ) { hotspot ->
                                ClueNoteCard(
                                    scenario = scenario,
                                    caseState = caseState,
                                    hotspot = hotspot,
                                    onOpen = { onOpenClue(hotspot.id) },
                                )
                            }
                        }
                    }

                    NotesTab.TIMELINE -> {
                        if (turnLogs.isEmpty()) {
                            item(key = "empty:timeline", contentType = "empty_note") {
                                EmptyNote(
                                    "Nothing logged yet. Scans, collected words and panel verifications are recorded here.",
                                )
                            }
                        } else {
                            items(
                                items = turnLogs,
                                key = { it.id },
                                contentType = { "timeline_row" },
                            ) { entry ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        text = entry.turnNumber.toString().padStart(2, '0'),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FieldTerminalColors.AmberPhosphor,
                                        modifier = Modifier.padding(top = 2.dp),
                                    )
                                    Text(
                                        text = entry.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = FieldTerminalColors.TerminalText,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)

            // Erasing a case is the one irreversible action in the game, so it takes two taps.
            var confirmReset by remember { mutableStateOf(false) }
            LaunchedEffect(confirmReset) {
                if (confirmReset) {
                    delay(4_000L)
                    confirmReset = false
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!confirmReset) {
                    LogActionButton(
                        label = "CASE ARCHIVE",
                        accent = FieldTerminalColors.AgedManila,
                        onClick = {
                            onDismiss()
                            onBackToArchive()
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                LogActionButton(
                    label = if (confirmReset) "TAP AGAIN TO ERASE ALL PROGRESS" else "RESET CASE FILE",
                    accent = FieldTerminalColors.RedactedCrimson,
                    filled = confirmReset,
                    onClick = {
                        if (confirmReset) {
                            onDismiss()
                            onResetCase()
                        } else {
                            confirmReset = true
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun EmptyNote(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = FieldTerminalColors.TerminalTextMuted,
        modifier = Modifier.padding(vertical = 12.dp),
    )
}

@Composable
private fun NotesStatCell(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = FieldTerminalColors.TerminalTextMuted,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = accent,
        )
    }
}

@Composable
private fun ClueNoteCard(scenario: CaseScenario, caseState: CaseState, hotspot: SceneHotspotSpec, onOpen: () -> Unit) {
    val needsScan = !hotspot.isWordsUnlocked(caseState)
    val tokens = hotspot.extractableWordIds.mapNotNull { scenario.wordById(it) }
    val collected = tokens.filter { it.id in caseState.collectedWordIds }
    val missing = if (needsScan) 0 else tokens.size - collected.size
    val status = when {
        needsScan -> "SCAN REQUIRED ›" to FieldTerminalColors.SkepticalTeal
        missing > 0 -> "$missing LEFT ›" to FieldTerminalColors.AmberPhosphor
        else -> "✓" to FieldTerminalColors.NominalPhosphor
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClickLabel = "open this clue in explore", onClick = onOpen),
        color = FieldTerminalColors.TerminalPanel,
        shape = RoundedCornerShape(4.dp),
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
                    .background(status.second),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${hotspot.kind.shortCode} • ${(
                            hotspot.speakerName?.takeIf {
                                it.isNotBlank()
                            } ?: hotspot.label
                        ).uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = FieldTerminalColors.AgedManila,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = status.first,
                        style = MaterialTheme.typography.labelSmall,
                        color = status.second,
                    )
                }
                val clueAnnotatedText = remember(hotspot.id, caseState.scannedHotspotIds, collected) {
                    buildAnnotatedString {
                        val raw = hotspot.activeClueText(caseState)
                        append(raw)
                        val upper = raw.uppercase()
                        // Only words already in the bank are marked: notes recap, they don't reveal.
                        collected.forEach { token ->
                            val needle = token.text.uppercase()
                            var start = upper.indexOf(needle)
                            while (start >= 0) {
                                addStyle(
                                    SpanStyle(color = wordCategoryColor(token.category), fontWeight = FontWeight.Bold),
                                    start,
                                    start + needle.length,
                                )
                                start = upper.indexOf(needle, start + needle.length)
                            }
                        }
                    }
                }
                Text(
                    text = clueAnnotatedText,
                    style = MaterialTheme.typography.bodySmall,
                    color = FieldTerminalColors.TerminalText,
                )
            }
        }
    }
}

@Composable
private fun LogActionButton(
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 44.dp),
        shape = RoundedCornerShape(3.dp),
        border = BorderStroke(1.dp, accent),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (filled) accent else FieldTerminalColors.TerminalPanel,
            contentColor = if (filled) Color.White else accent,
        ),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}
