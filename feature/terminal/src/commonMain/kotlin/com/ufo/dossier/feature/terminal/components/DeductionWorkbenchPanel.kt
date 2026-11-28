package com.ufo.dossier.feature.terminal.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.PanelFeedbackStatus
import com.ufo.dossier.domain.model.WordCategory

/**
 * Golden Idol-inspired Fill-in-the-Blank Deduction Workbench:
 * - 3 Redacted Dossier Panels per case (Identities, Forensic Log, Incident Report)
 * - Supports BOTH Tap-to-Slot (with auto-advance) AND Drag-and-Drop from the Word Bank
 * - Evaluates panels with "Two or Fewer" feedback (Solved / Close <=2 / Rejected 3+)
 *
 * The cursor and UNDO snapshot live in [DeductionSlotCursor], the drag in [WordDragController];
 * this function only wires them to the tab row, the [DossierSheet] and the [WordBankTray].
 */
@Composable
internal fun DeductionWorkbenchPanel(
    scenario: CaseScenario,
    caseState: CaseState,
    onAssignWord: (panelId: String, slotId: String, wordId: String?) -> Unit,
    onSubmitPanel: (panelId: String) -> Unit,
    onJumpToExplore: () -> Unit,
    onOpenNotes: () -> Unit,
    onResetCase: () -> Unit,
    onBackToArchive: () -> Unit,
    activePanelId: String,
    onSelectPanel: (panelId: String) -> Unit,
    modifier: Modifier = Modifier,
    // Held back while the declassification ceremony overlay is up, so its rank stamp slams on review.
    showVictoryCard: Boolean = true,
) {
    val haptic = LocalHapticFeedback.current
    val activePanel = scenario.panelById(activePanelId) ?: scenario.panels.first()
    val isPanelSolved = caseState.isPanelSolved(activePanel.id)
    val placed = caseState.placedWords
    val assign: AssignBlank = { slotId, wordId -> onAssignWord(activePanel.id, slotId, wordId) }

    val locked = caseState.lockedSlotIds
    val cursor = rememberDeductionSlotCursor(activePanel, placed, locked)
    // A submit that confirms the cursor's blank moves the cursor on to one that can still change.
    LaunchedEffect(activePanel.id, locked) {
        if (cursor.selectedSlotId in locked) cursor.reset(activePanel, placed, locked)
    }
    val drag = remember(activePanel.id) { WordDragController() }
    var categoryFilterName by rememberSaveable(scenario.id) { mutableStateOf<String?>(null) }
    var isBankCollapsed by rememberSaveable(scenario.id) { mutableStateOf(false) }

    val panelScroll = rememberScrollState()
    LaunchedEffect(activePanel.id) { panelScroll.scrollTo(0) }
    // The rank card sits at the top of the sheet: make sure the win is actually seen.
    LaunchedEffect(caseState.caseClosed) {
        if (caseState.caseClosed) panelScroll.animateScrollTo(0)
    }
    val nextUnsolvedPanel = scenario.panels
        .let { panels ->
            val idx = panels.indexOf(activePanel).coerceAtLeast(0)
            panels.drop(idx + 1) + panels.take(idx)
        }
        .firstOrNull { !caseState.isPanelSolved(it.id) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { drag.overlayOrigin = it.positionInRoot() },
    ) {
        // Keep the dossier readable on short screens: the docked bank's chip area scales with height.
        val bankChipMaxHeight = (maxHeight * 0.26f).coerceIn(80.dp, 200.dp)
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Pinned Tier-3 Panel Selector Bar (IDENTITIES | FORENSIC LOG | INCIDENT)
            DeductionPanelTabs(
                scenario = scenario,
                caseState = caseState,
                activePanelId = activePanel.id,
                onSelect = { panelId ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectPanel(panelId)
                    // A new panel gets its own cursor; re-tapping this one sends it to the first gap.
                    if (panelId == activePanel.id) cursor.reset(activePanel, placed, locked)
                },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag(TerminalTestTags.DOSSIER_VIEWPORT)
                    // Only blanks actually visible in the dossier viewport can receive a drop.
                    .onGloballyPositioned { drag.registerViewport(it.boundsInRoot()) }
                    .verticalScroll(panelScroll)
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Case Closed Victory Card (when all 3 panels are Declassified!)
                if (caseState.caseClosed && showVictoryCard) {
                    CaseVictoryCard(
                        caseState = caseState,
                        onBackToArchive = onBackToArchive,
                        onResetCase = onResetCase,
                    )
                }

                // 2. Active Redacted Dossier Panel (Fill-in-the-Blank Sheet)
                DossierSheet(
                    scenario = scenario,
                    caseState = caseState,
                    panel = activePanel,
                    nextUnsolvedPanel = nextUnsolvedPanel,
                    selectedSlotId = cursor.selectedSlotId,
                    hoveredSlotId = drag.hoveredSlotId,
                    onRegisterSlotBounds = { slotId, rect -> drag.registerSlot(slotId, rect) },
                    onClickSlot = { slotId ->
                        if (!isPanelSolved && slotId !in locked) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isBankCollapsed = false
                            cursor.clickSlot(placed, slotId, assign, locked)
                        }
                    },
                    clearedSnapshot = cursor.clearedSnapshot,
                    onSelectPanel = onSelectPanel,
                    onOpenNotes = onOpenNotes,
                    onVerify = {
                        cursor.onSubmitted()
                        onSubmitPanel(activePanel.id)
                    },
                    onClear = { cursor.clear(activePanel, placed, assign, locked) },
                    onUndo = { cursor.undo(activePanel, placed, assign) },
                )
            }

            // 3. Docked Collapsible Word Bank tray: always reachable next to the blanks (Tap-to-Slot + Drag-and-Drop)
            if (!isPanelSolved) {
                WordBankTray(
                    scenario = scenario,
                    caseState = caseState,
                    panel = activePanel,
                    selectedSlotId = cursor.selectedSlotId,
                    isCollapsed = isBankCollapsed,
                    onToggleCollapse = { isBankCollapsed = !isBankCollapsed },
                    categoryFilter = WordCategory.entries.firstOrNull { it.name == categoryFilterName },
                    onSelectFilter = { categoryFilterName = it?.name },
                    chipMaxHeight = bankChipMaxHeight,
                    dragController = drag,
                    onTapWord = { word ->
                        if (cursor.assignAtCursor(activePanel, placed, word.id, assign, locked)) {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        }
                    },
                    onDropWord = { slotId, word ->
                        cursor.assign(activePanel, placed, slotId, word.id, assign, locked)
                    },
                    onJumpToExplore = onJumpToExplore,
                )
            }
        }

        // Floating Drag Ghost Pill while dragging a word chip onto a blank
        drag.draggedWord?.let { ghost ->
            DragGhost(text = ghost.text, offsetInOverlay = { drag.fingerRoot - drag.overlayOrigin })
        }
    }
}

@Composable
private fun DeductionPanelTabs(
    scenario: CaseScenario,
    caseState: CaseState,
    activePanelId: String,
    onSelect: (panelId: String) -> Unit,
) {
    TerminalUnderlineTabRow(
        items = scenario.panels.map { panel ->
            val feedback = caseState.feedbackFor(panel.id)
            val filledCount = panel.blanks.count { !caseState.placedWords[it.id].isNullOrBlank() }
            TerminalUnderlineTabItem(
                id = panel.id,
                label = panel.kind.tabLabel,
                statusText = when (feedback) {
                    PanelFeedbackStatus.SOLVED -> "✓ SOLVED"
                    PanelFeedbackStatus.CLOSE_TWO_OR_FEWER -> "CLOSE"
                    PanelFeedbackStatus.WRONG_THREE_PLUS -> "REJECTED"
                    PanelFeedbackStatus.UNCHECKED -> "$filledCount/${panel.blanks.size}"
                },
                statusColor = when (feedback) {
                    PanelFeedbackStatus.SOLVED -> FieldTerminalColors.NominalPhosphor
                    PanelFeedbackStatus.CLOSE_TWO_OR_FEWER -> FieldTerminalColors.AmberPhosphor
                    PanelFeedbackStatus.WRONG_THREE_PLUS -> FieldTerminalColors.RedactedCrimson
                    PanelFeedbackStatus.UNCHECKED -> null
                },
                isSelected = panel.id == activePanelId,
                isComplete = feedback == PanelFeedbackStatus.SOLVED,
            )
        },
        onSelect = onSelect,
    )
}
