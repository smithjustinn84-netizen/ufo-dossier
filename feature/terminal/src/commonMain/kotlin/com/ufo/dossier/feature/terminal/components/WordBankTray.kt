package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.TerminalChevronIcon
import com.ufo.dossier.core.designsystem.components.TerminalTooltip
import com.ufo.dossier.core.designsystem.components.tactilePressScale
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.DeductionPanelSpec
import com.ufo.dossier.domain.model.WordCategory
import com.ufo.dossier.domain.model.WordTokenSpec

/**
 * Docked, collapsible word bank under the dossier: category filter, then the collected words as
 * chips. Tap a chip to fill the cursor blank, or long-press and drag it onto any visible blank.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WordBankTray(
    scenario: CaseScenario,
    caseState: CaseState,
    panel: DeductionPanelSpec,
    selectedSlotId: String?,
    isCollapsed: Boolean,
    onToggleCollapse: () -> Unit,
    categoryFilter: WordCategory?,
    onSelectFilter: (WordCategory?) -> Unit,
    chipMaxHeight: Dp,
    dragController: WordDragController,
    onTapWord: (WordTokenSpec) -> Unit,
    onDropWord: (slotId: String, word: WordTokenSpec) -> Unit,
    onJumpToExplore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val collectedWords = scenario.collectedWords(caseState)
    val filteredWords = if (categoryFilter == null) {
        collectedWords
    } else {
        collectedWords.filter { it.category == categoryFilter }
    }
    val selectedSlotCategory = panel.blanks.firstOrNull { it.id == selectedSlotId }?.hintCategory

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = FieldTerminalColors.TerminalPanel,
        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
        border = BorderStroke(1.dp, FieldTerminalColors.TerminalBorder),
        shadowElevation = 10.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            WordBankHeader(
                collectedCount = collectedWords.size,
                totalCount = scenario.totalExtractableWords,
                hint = when {
                    isCollapsed -> "TAP TO EXPAND"
                    selectedSlotId == null -> "PICK A BLANK"
                    selectedSlotCategory != null -> "[ ${selectedSlotCategory.shortTag} ] BLANK"
                    else -> "TAP · HOLD TO DRAG"
                },
                isCollapsed = isCollapsed,
                onToggleCollapse = onToggleCollapse,
            )

            AnimatedVisibility(
                visible = !isCollapsed,
                enter = expandVertically(tween(180)) + fadeIn(tween(140)),
                exit = shrinkVertically(tween(160)) + fadeOut(tween(120)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    WordCategoryFilterRow(
                        collectedWords = collectedWords,
                        selected = categoryFilter,
                        onSelect = onSelectFilter,
                    )

                    when {
                        collectedWords.isEmpty() -> EmptyWordBank(onJumpToExplore = onJumpToExplore)

                        filteredWords.isEmpty() -> Text(
                            text = "No words collected in this category yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = FieldTerminalColors.TerminalTextMuted,
                        )

                        else -> WordChipGrid(
                            scenario = scenario,
                            caseState = caseState,
                            panel = panel,
                            words = filteredWords,
                            selectedSlotCategory = selectedSlotCategory,
                            maxHeight = chipMaxHeight,
                            dragController = dragController,
                            onTapWord = onTapWord,
                            onDropWord = onDropWord,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WordBankHeader(
    collectedCount: Int,
    totalCount: Int,
    hint: String,
    isCollapsed: Boolean,
    onToggleCollapse: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val headerInteraction = remember { MutableInteractionSource() }
    TerminalTooltip(
        text = if (isCollapsed) "Expand word bank" else "Collapse word bank to read dossier",
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = headerInteraction,
                    indication = null,
                    role = Role.Button,
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleCollapse()
                }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "WORD BANK $collectedCount/$totalCount",
                style = MaterialTheme.typography.labelMedium,
                color = FieldTerminalColors.AmberPhosphor,
            )
            Text(
                text = hint,
                style = MaterialTheme.typography.labelSmall,
                color = FieldTerminalColors.TerminalTextMuted,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
            )
            TerminalChevronIcon(
                expanded = !isCollapsed,
                tint = FieldTerminalColors.AmberPhosphor,
                size = 14.dp,
            )
        }
    }
}

/** Sleek underline category filter: ALL / WHO / ACT / DATA, each with its count. */
@Composable
private fun WordCategoryFilterRow(
    collectedWords: List<WordTokenSpec>,
    selected: WordCategory?,
    onSelect: (WordCategory?) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val filters: List<Pair<WordCategory?, String>> = listOf(
                null to "ALL ${collectedWords.size}",
                WordCategory.PERSON to "WHO ${collectedWords.count { it.category == WordCategory.PERSON }}",
                WordCategory.ACTION to "ACT ${collectedWords.count { it.category == WordCategory.ACTION }}",
                WordCategory.DETAIL to "DATA ${collectedWords.count { it.category == WordCategory.DETAIL }}",
            )
            filters.forEach { (cat, label) ->
                val isSelected = selected == cat
                val accent = cat?.let(::wordCategoryColor) ?: FieldTerminalColors.AmberPhosphor
                val filterTooltip = when (cat) {
                    null -> "Show all collected words"
                    WordCategory.PERSON -> "Show only people"
                    WordCategory.ACTION -> "Show only actions"
                    WordCategory.DETAIL -> "Show only details"
                }
                val filterInteraction = remember(cat) { MutableInteractionSource() }
                TerminalTooltip(text = filterTooltip, modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .tactilePressScale(filterInteraction, pressedScale = 0.96f)
                            .heightIn(min = 30.dp)
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(if (isSelected) accent.copy(alpha = 0.12f) else Color.Transparent)
                            .clickable(
                                interactionSource = filterInteraction,
                                indication = null,
                                role = Role.Tab,
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(cat)
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) accent else FieldTerminalColors.TerminalTextMuted,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(if (isSelected) accent else Color.Transparent),
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)
    }
}

@Composable
private fun EmptyWordBank(onJumpToExplore: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Your Word Bank is empty. Explore the Freeze-Frame scenes and tap " +
                "highlighted words to collect them!",
            style = MaterialTheme.typography.bodySmall,
            color = FieldTerminalColors.TerminalTextMuted,
        )
        OutlinedButton(
            onClick = onJumpToExplore,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(3.dp),
            border = BorderStroke(1.dp, FieldTerminalColors.AmberPhosphor),
        ) {
            Text(
                text = "GO TO EXPLORE SCENES >>",
                style = MaterialTheme.typography.labelSmall,
                color = FieldTerminalColors.AmberPhosphor,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordChipGrid(
    scenario: CaseScenario,
    caseState: CaseState,
    panel: DeductionPanelSpec,
    words: List<WordTokenSpec>,
    selectedSlotCategory: WordCategory?,
    maxHeight: Dp,
    dragController: WordDragController,
    onTapWord: (WordTokenSpec) -> Unit,
    onDropWord: (slotId: String, word: WordTokenSpec) -> Unit,
) {
    val panelUsage = panel.blanks
        .mapNotNull { caseState.placedWords[it.id] }
        .groupingBy { it }
        .eachCount()
    val totalUsage = scenario.panels
        .flatMap { it.blanks }
        .mapNotNull { caseState.placedWords[it.id] }
        .groupingBy { it }
        .eachCount()
    val bankScroll = rememberScrollState()
    Box(modifier = Modifier.fillMaxWidth()) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                .verticalScroll(bankScroll),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            words.forEach { token ->
                WordBankChip(
                    word = token,
                    usesInPanel = panelUsage[token.id] ?: 0,
                    usesInCase = totalUsage[token.id] ?: 0,
                    // De-emphasise words that can't fit the selected blank's category hint.
                    isOffHint = selectedSlotCategory != null && token.category != selectedSlotCategory,
                    dragController = dragController,
                    panelId = panel.id,
                    onTap = { onTapWord(token) },
                    onDrop = { slotId -> onDropWord(slotId, token) },
                )
            }
        }
        // Scroll affordance: words hidden below the fold must never look "uncollected".
        if (bankScroll.canScrollForward) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(30.dp)
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, FieldTerminalColors.TerminalPanel)),
                    ),
            )
            Text(
                text = "▼ SCROLL FOR MORE",
                style = MaterialTheme.typography.labelSmall,
                color = FieldTerminalColors.AmberPhosphor,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .background(FieldTerminalColors.MatteCharcoal, RoundedCornerShape(3.dp))
                    .border(1.dp, FieldTerminalColors.AmberPhosphorMuted, RoundedCornerShape(3.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun WordBankChip(
    word: WordTokenSpec,
    usesInPanel: Int,
    usesInCase: Int,
    isOffHint: Boolean,
    dragController: WordDragController,
    panelId: String,
    onTap: () -> Unit,
    onDrop: (slotId: String) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val isUsedInPanel = usesInPanel > 0
    val isUsedElsewhere = !isUsedInPanel && usesInCase > 0
    val accent = wordCategoryColor(word.category)
    val chipAlphaState = animateFloatAsState(
        targetValue = if (isOffHint) 0.4f else 1f,
        animationSpec = tween(160),
        label = "wordBankHintAlpha",
    )
    val chipInteraction = remember(word.id) { MutableInteractionSource() }
    val chipOrigin = remember(word.id) { arrayOf(Offset.Zero) }
    // The drag gesture outlives recompositions (keyed on word + panel), so it reads the latest drop.
    val latestOnDrop by rememberUpdatedState(onDrop)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .testTag(TerminalTestTags.wordChip(word.id))
            .graphicsLayer { alpha = chipAlphaState.value }
            .tactilePressScale(chipInteraction, pressedScale = 0.93f)
            .onGloballyPositioned { chipOrigin[0] = it.positionInRoot() }
            .heightIn(min = 36.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(if (isUsedInPanel) Color(0xFF1A1F1D) else FieldTerminalColors.MatteCharcoal)
            .border(
                1.1.dp,
                when {
                    isUsedInPanel -> FieldTerminalColors.TerminalBorder
                    isUsedElsewhere -> accent.copy(alpha = 0.65f)
                    else -> accent
                },
                RoundedCornerShape(3.dp),
            )
            .clickable(
                interactionSource = chipInteraction,
                indication = null,
                role = Role.Button,
                onClick = onTap,
            )
            .pointerInput(word.id, panelId, dragController) {
                // Long-press to drag so a plain swipe scrolls the bank.
                detectDragGesturesAfterLongPress(
                    onDragStart = { local ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        dragController.start(word, chipOrigin[0] + local)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragController.moveBy(dragAmount)
                    },
                    onDragEnd = {
                        dragController.end()?.let { slotId ->
                            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                            latestOnDrop(slotId)
                        }
                    },
                    onDragCancel = dragController::cancel,
                )
            }
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = word.text,
                style = MaterialTheme.typography.labelMedium,
                color = if (isUsedInPanel) FieldTerminalColors.TerminalTextMuted else FieldTerminalColors.AgedManila,
                textDecoration = if (isUsedInPanel) TextDecoration.LineThrough else null,
            )
            WordUsageMarker(usesInCase = usesInCase, isUsedInPanel = isUsedInPanel)
        }
    }
}

/** ×N badge for a word used more than once in the case, a dot for exactly once. */
@Composable
private fun WordUsageMarker(usesInCase: Int, isUsedInPanel: Boolean) {
    if (usesInCase > 1) {
        Text(
            text = "×$usesInCase",
            style = MaterialTheme.typography.labelSmall,
            color = if (isUsedInPanel) FieldTerminalColors.AmberPhosphor else FieldTerminalColors.NominalPhosphor,
            modifier = Modifier
                .clip(RoundedCornerShape(2.dp))
                .background(if (isUsedInPanel) FieldTerminalColors.AmberPhosphorSoft else Color(0xFF14281D))
                .padding(horizontal = 4.dp, vertical = 1.dp),
        )
    } else if (usesInCase == 1) {
        val dotColor = if (isUsedInPanel) {
            FieldTerminalColors.AmberPhosphor
        } else {
            FieldTerminalColors.NominalPhosphor.copy(alpha = 0.75f)
        }
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
    }
}
