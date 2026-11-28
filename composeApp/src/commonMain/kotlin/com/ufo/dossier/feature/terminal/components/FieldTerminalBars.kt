package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.components.TerminalBackIcon
import com.ufo.dossier.core.designsystem.components.TerminalDeduceIcon
import com.ufo.dossier.core.designsystem.components.TerminalExploreIcon
import com.ufo.dossier.core.designsystem.components.TerminalIconButton
import com.ufo.dossier.core.designsystem.components.TerminalManualIcon
import com.ufo.dossier.core.designsystem.components.TerminalNotesIcon
import com.ufo.dossier.core.designsystem.components.TerminalSettingsIcon
import com.ufo.dossier.core.designsystem.components.TerminalSoundIcon
import com.ufo.dossier.core.designsystem.components.TerminalStatusLed
import com.ufo.dossier.core.designsystem.components.TerminalTooltip
import com.ufo.dossier.core.designsystem.components.rememberBreathingPhase
import com.ufo.dossier.core.designsystem.components.rememberPopScale
import com.ufo.dossier.core.designsystem.components.soundTooltip
import com.ufo.dossier.core.designsystem.components.tactilePressScale
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.WordCategory
import kotlinx.coroutines.delay

/**
 * Tier-4 slim investigation top bar: compact ghost back button, untruncated case title +
 * code/date, and lightweight vector utility controls (Sound, Field Manual, plus Notes on
 * expanded two-pane layouts where the bottom command dock is not shown).
 */
@Composable
internal fun FieldTerminalTopBar(
    scenario: CaseScenario,
    caseState: CaseState,
    isSoundMuted: Boolean,
    onBackToArchive: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenFieldLog: () -> Unit,
    onOpenManual: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    showNotesAction: Boolean = false,
) {
    val notesCount = caseState.inspectedHotspotIds.size
    val backInteraction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(FieldTerminalColors.TerminalPanel),
    ) {
        CrtScanlineOverlay(
            modifier = Modifier.matchParentSize(),
            lineAlpha = 0.045f,
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 46.dp)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TerminalTooltip(text = "Back to Case Archive") {
                    Row(
                        modifier = Modifier
                            .tactilePressScale(backInteraction, pressedScale = 0.94f)
                            .heightIn(min = 36.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .clickable(
                                interactionSource = backInteraction,
                                indication = null,
                                role = Role.Button,
                                onClick = onBackToArchive,
                            )
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .semantics { contentDescription = "Back to Case Archive" },
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TerminalBackIcon(
                            tint = FieldTerminalColors.AgedManila,
                            size = 14.dp,
                        )
                        Text(
                            text = "FILES",
                            style = MaterialTheme.typography.labelMedium,
                            color = FieldTerminalColors.AgedManila,
                            maxLines = 1,
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp),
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
                        color = if (caseState.caseClosed) {
                            FieldTerminalColors.NominalPhosphor
                        } else {
                            FieldTerminalColors.TerminalTextMuted
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (showNotesAction) {
                    val notesInteraction = remember { MutableInteractionSource() }
                    TerminalTooltip(text = "Case notes: examined clues and timeline") {
                        Row(
                            modifier = Modifier
                                .tactilePressScale(notesInteraction, pressedScale = 0.94f)
                                .heightIn(min = 36.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(FieldTerminalColors.MatteCharcoal)
                                .border(1.dp, FieldTerminalColors.TerminalBorder, RoundedCornerShape(4.dp))
                                .clickable(
                                    interactionSource = notesInteraction,
                                    indication = null,
                                    role = Role.Button,
                                    onClick = onOpenFieldLog,
                                )
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TerminalNotesIcon(
                                tint = FieldTerminalColors.AgedManila,
                                size = 15.dp,
                            )
                            Text(
                                text = if (notesCount > 0) "NOTES $notesCount" else "NOTES",
                                style = MaterialTheme.typography.labelSmall,
                                color = FieldTerminalColors.AgedManila,
                                maxLines = 1,
                            )
                        }
                    }
                }

                TerminalIconButton(
                    contentDescription = if (isSoundMuted) "Unmute sound effects" else "Mute sound effects",
                    onClick = onToggleMute,
                    tooltip = soundTooltip(isSoundMuted),
                ) {
                    TerminalSoundIcon(
                        isMuted = isSoundMuted,
                        tint = if (isSoundMuted) {
                            FieldTerminalColors.TerminalTextMuted
                        } else {
                            FieldTerminalColors.AgedManila
                        },
                        size = 18.dp,
                    )
                }

                TerminalIconButton(
                    contentDescription = "Open Field Manual",
                    onClick = onOpenManual,
                    tooltip = "Open field manual",
                ) {
                    TerminalManualIcon(
                        tint = FieldTerminalColors.AmberPhosphor,
                        size = 18.dp,
                    )
                }

                TerminalIconButton(
                    contentDescription = "Open Terminal Settings",
                    onClick = onOpenSettings,
                    tooltip = "Terminal settings",
                ) {
                    TerminalSettingsIcon(
                        tint = FieldTerminalColors.AgedManila,
                        size = 18.dp,
                    )
                }
            }
            HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)
        }
    }
}

/**
 * Tier-2 thumb-zone primary navigation dock for compact and medium screens.
 * Separates Level-1 mode switching (`EXPLORE`, `DEDUCE`, `NOTES`) cleanly from Level-2
 * scene/panel sub-tabs at the top, using a sleek top phosphor indicator bar instead of
 * competing solid-fill amber blocks.
 */
@Composable
internal fun InvestigationBottomBar(
    isExploreActive: Boolean,
    scenario: CaseScenario,
    caseState: CaseState,
    onSelectExplore: () -> Unit,
    onSelectDeduce: () -> Unit,
    onOpenNotes: () -> Unit,
) {
    val completeClues = scenario.allHotspots.count { scenario.isHotspotComplete(it, caseState) }
    val totalClues = scenario.allHotspots.size
    val words = caseState.collectedWordIds.size
    val totalWords = scenario.totalExtractableWords
    val solvedPanels = caseState.solvedPanelIds.size
    val totalPanels = scenario.panels.size
    val notesCount = caseState.inspectedHotspotIds.size

    val exploreComplete = completeClues == totalClues && totalClues > 0
    val deduceComplete = solvedPanels == totalPanels && totalPanels > 0
    val readyToDeduce = exploreComplete && !caseState.caseClosed && isExploreActive

    val lastWordCount = remember(scenario.id) { IntArray(1) { words } }
    var wordPopEpoch by remember(scenario.id) { mutableIntStateOf(0) }
    SideEffect {
        if (words > lastWordCount[0]) {
            wordPopEpoch++
        }
        lastWordCount[0] = words
    }
    val wordPopScaleState = rememberPopScale(triggerKey = wordPopEpoch, peakScale = 1.16f)
    val readyPulseState = if (readyToDeduce) {
        rememberBreathingPhase(durationMillis = 1200, minValue = 0.35f, maxValue = 1f)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(FieldTerminalColors.TerminalPanel),
    ) {
        CrtScanlineOverlay(
            modifier = Modifier.matchParentSize(),
            lineAlpha = 0.045f,
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TerminalTooltip(
                    text = "Examine scenes for clues (Ctrl+1)",
                    modifier = Modifier.weight(1f),
                ) {
                    BottomDockTab(
                        label = "EXPLORE",
                        detail = if (exploreComplete) "$completeClues/$totalClues ✓" else "$completeClues/$totalClues",
                        isSelected = isExploreActive,
                        isComplete = exploreComplete,
                        onClick = onSelectExplore,
                        icon = { tint -> TerminalExploreIcon(tint = tint, size = 18.dp) },
                    )
                }

                TerminalTooltip(
                    text = "Fill the redacted dossier (Ctrl+2)",
                    modifier = Modifier.weight(1.15f),
                ) {
                    BottomDockTab(
                        label = "DEDUCE",
                        detail = if (deduceComplete) "$solvedPanels/$totalPanels ✓" else "$solvedPanels/$totalPanels",
                        isSelected = !isExploreActive,
                        isComplete = deduceComplete,
                        isPulsing = readyPulseState != null,
                        pulseAlphaProvider = { readyPulseState?.value ?: 1f },
                        badgeText = "W $words/$totalWords",
                        badgeScaleProvider = { wordPopScaleState.value },
                        onClick = onSelectDeduce,
                        icon = { tint -> TerminalDeduceIcon(tint = tint, size = 18.dp) },
                    )
                }

                TerminalTooltip(
                    text = "Case notes: examined clues and timeline",
                    modifier = Modifier.weight(0.95f),
                ) {
                    BottomDockTab(
                        label = "NOTES",
                        detail = "$notesCount READ",
                        isSelected = false,
                        isComplete = false,
                        role = Role.Button,
                        onClick = onOpenNotes,
                        icon = { tint -> TerminalNotesIcon(tint = tint, size = 18.dp) },
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomDockTab(
    label: String,
    detail: String,
    isSelected: Boolean,
    isComplete: Boolean,
    onClick: () -> Unit,
    icon: @Composable (tint: Color) -> Unit,
    role: Role = Role.Tab,
    isPulsing: Boolean = false,
    pulseAlphaProvider: () -> Float = { 1f },
    badgeText: String? = null,
    badgeScaleProvider: () -> Float = { 1f },
) {
    val interactionSource = remember { MutableInteractionSource() }
    val activeAccent = if (isComplete) FieldTerminalColors.NominalPhosphor else FieldTerminalColors.AmberPhosphor
    val contentTint by animateColorAsState(
        targetValue = when {
            isSelected -> activeAccent
            isPulsing -> FieldTerminalColors.AmberPhosphor
            isComplete -> FieldTerminalColors.NominalPhosphor.copy(alpha = 0.85f)
            else -> FieldTerminalColors.TerminalTextMuted
        },
        animationSpec = tween(160),
        label = "dockTabTint",
    )
    val bgWash by animateColorAsState(
        targetValue = if (isSelected) activeAccent.copy(alpha = 0.09f) else Color.Transparent,
        animationSpec = tween(160),
        label = "dockTabBg",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .tactilePressScale(interactionSource, pressedScale = 0.96f)
            .background(bgWash)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = role,
                onClick = onClick,
            )
            .semantics {
                if (role == Role.Tab) selected = isSelected
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top phosphor indicator bar. The breathing pulse alpha is read in the draw phase so the
        // infinite animation never recomposes the dock.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .then(
                    when {
                        isSelected -> Modifier.background(activeAccent)

                        isPulsing -> Modifier.drawBehind {
                            drawRect(FieldTerminalColors.AmberPhosphor.copy(alpha = pulseAlphaProvider()))
                        }

                        else -> Modifier
                    },
                ),
        )

        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                icon(contentTint)
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) contentTint else FieldTerminalColors.AgedManila,
                    maxLines = 1,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        isSelected -> contentTint.copy(alpha = 0.9f)
                        isComplete -> FieldTerminalColors.NominalPhosphor
                        isPulsing -> FieldTerminalColors.AmberPhosphor
                        else -> FieldTerminalColors.TerminalTextMuted
                    },
                    maxLines = 1,
                )
                if (badgeText != null) {
                    val badgeAccent = if (isComplete) {
                        FieldTerminalColors.NominalPhosphor
                    } else {
                        FieldTerminalColors.AmberPhosphor
                    }
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeAccent,
                        maxLines = 1,
                        modifier = Modifier
                            .graphicsLayer {
                                val badgeScale = badgeScaleProvider()
                                scaleX = badgeScale
                                scaleY = badgeScale
                            }
                            .background(badgeAccent.copy(alpha = 0.14f), RoundedCornerShape(2.dp))
                            .border(0.8.dp, badgeAccent.copy(alpha = 0.55f), RoundedCornerShape(2.dp))
                            .padding(horizontal = 4.dp, vertical = 0.5.dp),
                    )
                }
            }
        }
    }
}

/**
 * Tier-3 sub-navigation tab data for Explore Scene Tabs, Deduce Panel Tabs, and Case Notes Tabs.
 */
internal data class TerminalUnderlineTabItem(
    val id: String,
    val label: String,
    val statusText: String? = null,
    val statusColor: Color? = null,
    val isSelected: Boolean,
    val isComplete: Boolean = false,
)

/**
 * Shared Tier-3 underline sub-tab bar: quiet `TerminalPanel` background with a crisp 2dp bottom
 * accent bar under the active tab so sub-navigation never visually fights the primary stage.
 */
@Composable
internal fun TerminalUnderlineTabRow(
    items: List<TerminalUnderlineTabItem>,
    onSelect: (id: String) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = FieldTerminalColors.TerminalPanel,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(containerColor),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                val interactionSource = remember(item.id) { MutableInteractionSource() }
                val activeAccent = when {
                    item.isSelected && item.isComplete -> FieldTerminalColors.NominalPhosphor
                    item.isSelected -> FieldTerminalColors.AmberPhosphor
                    else -> Color.Transparent
                }
                val labelColor by animateColorAsState(
                    targetValue = when {
                        item.isSelected && item.isComplete -> FieldTerminalColors.NominalPhosphor
                        item.isSelected -> FieldTerminalColors.AmberPhosphor
                        item.isComplete -> FieldTerminalColors.AgedManila
                        else -> FieldTerminalColors.TerminalTextMuted
                    },
                    animationSpec = tween(150),
                    label = "underlineTabLabel",
                )
                val bgTint by animateColorAsState(
                    targetValue = if (item.isSelected) {
                        activeAccent.copy(alpha = 0.08f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = tween(150),
                    label = "underlineTabBg",
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .tactilePressScale(interactionSource, pressedScale = 0.97f)
                        .heightIn(min = 40.dp)
                        .background(bgTint)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Tab,
                        ) { onSelect(item.id) }
                        .semantics { selected = item.isSelected },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = labelColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!item.statusText.isNullOrBlank()) {
                            Text(
                                text = item.statusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = item.statusColor ?: when {
                                    item.isComplete -> FieldTerminalColors.NominalPhosphor
                                    item.isSelected -> FieldTerminalColors.AgedManila.copy(alpha = 0.85f)
                                    else -> FieldTerminalColors.TerminalTextMuted.copy(alpha = 0.8f)
                                },
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(activeAccent),
                    )
                }
            }
        }
        HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)
    }
}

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
