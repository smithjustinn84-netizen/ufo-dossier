package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.assets.DossierAssetRegistry
import com.ufo.dossier.core.designsystem.components.RubberStampBadge
import com.ufo.dossier.core.designsystem.components.TerminalChevronIcon
import com.ufo.dossier.core.designsystem.components.TerminalChip
import com.ufo.dossier.core.designsystem.components.TerminalTooltip
import com.ufo.dossier.core.designsystem.components.rememberBreathingPhase
import com.ufo.dossier.core.designsystem.components.rememberPopScale
import com.ufo.dossier.core.designsystem.components.rememberShakeOffsetPx
import com.ufo.dossier.core.designsystem.components.tactilePressScale
import com.ufo.dossier.core.designsystem.shader.manilaPaperGrainBackground
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseRank
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.DeductionPanelKind
import com.ufo.dossier.domain.model.DeductionPanelSpec
import com.ufo.dossier.domain.model.PanelFeedbackStatus
import com.ufo.dossier.domain.model.PanelSegment
import com.ufo.dossier.domain.model.WordCategory
import com.ufo.dossier.domain.model.WordTokenSpec
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToInt

private class OffsetHolder(var value: Offset = Offset.Zero)
private class RectHolder(var value: Rect = Rect.Zero)

/**
 * Golden Idol-inspired Fill-in-the-Blank Deduction Workbench:
 * - 3 Redacted Dossier Panels per case (Identities, Forensic Log, Incident Report)
 * - Supports BOTH Tap-to-Slot (with auto-advance) AND Drag-and-Drop from the Word Bank
 * - Evaluates panels with "Two or Fewer" feedback (Solved / Close <=2 / Rejected 3+)
 */
@OptIn(ExperimentalLayoutApi::class)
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

    var selectedSlotId by rememberSaveable(activePanel.id) {
        mutableStateOf(
            activePanel.blanks.firstOrNull { caseState.placedWords[it.id] == null }?.id
                ?: activePanel.blanks.firstOrNull()?.id,
        )
    }
    var activeCategoryFilterName by rememberSaveable(scenario.id) { mutableStateOf<String?>(null) }
    val activeCategoryFilter = WordCategory.entries.firstOrNull { it.name == activeCategoryFilterName }
    var isBankCollapsed by rememberSaveable(scenario.id) { mutableStateOf(false) }
    var clearedSnapshot by remember(scenario.id, activePanel.id) { mutableStateOf<Map<String, String>?>(null) }

    // Drag-and-drop coordinate registry (root window space -> relative overlay offset)
    val slotBounds = remember(activePanel.id) { mutableMapOf<String, Rect>() }
    val rootOrigin = remember { OffsetHolder() }
    var draggedWord by remember { mutableStateOf<WordTokenSpec?>(null) }
    var dragFingerRoot by remember { mutableStateOf(Offset.Zero) }
    var hoveredSlotId by remember { mutableStateOf<String?>(null) }

    val collectedWords = scenario.collectedWords(caseState)
    val filteredWords = if (activeCategoryFilter == null) {
        collectedWords
    } else {
        collectedWords.filter { it.category == activeCategoryFilter }
    }

    fun assignAndAdvance(slotId: String, wordId: String?) {
        clearedSnapshot = null
        onAssignWord(activePanel.id, slotId, wordId)
        if (wordId != null) {
            // Auto-advance cursor to next empty blank for ultra-smooth mobile tapping
            val nextEmpty = activePanel.blanks.firstOrNull { blank ->
                blank.id != slotId && caseState.placedWords[blank.id] == null
            }
            if (nextEmpty != null) {
                selectedSlotId = nextEmpty.id
            }
        }
    }

    fun handleSlotClick(slotId: String) {
        if (!isPanelSolved) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            if (isBankCollapsed) {
                isBankCollapsed = false
            }
            // Tap a filled non-selected slot to select it first; tap again while selected to clear.
            if (selectedSlotId == slotId && caseState.placedWords[slotId] != null) {
                clearedSnapshot = null
                onAssignWord(activePanel.id, slotId, null)
            } else {
                selectedSlotId = slotId
            }
        }
    }

    val panelScroll = rememberScrollState()
    val viewportRoot = remember { RectHolder() }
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

    // Only slots that are actually visible in the dossier viewport can receive a drop.
    // The word-chip drag gesture outlives recompositions (keyed on token + panel only), so it must
    // call the latest assignAndAdvance: an old one would auto-advance using stale placedWords.
    val latestAssignAndAdvance by rememberUpdatedState(::assignAndAdvance)

    fun slotAt(point: Offset): String? = if (!viewportRoot.value.contains(point)) {
        null
    } else {
        slotBounds.entries.firstOrNull { (_, rect) -> rect.inflate(18f).contains(point) }?.key
    }

    val selectedSlotCategory = activePanel.blanks.firstOrNull { it.id == selectedSlotId }?.hintCategory

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { rootOrigin.value = it.positionInRoot() },
    ) {
        // Keep the dossier readable on short screens: the docked bank's chip area scales with height.
        val bankChipMaxHeight = (maxHeight * 0.26f).coerceIn(80.dp, 200.dp)
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Pinned Tier-3 Panel Selector Bar (IDENTITIES | FORENSIC LOG | INCIDENT)
            TerminalUnderlineTabRow(
                items = scenario.panels.map { panel ->
                    val feedback = caseState.feedbackFor(panel.id)
                    val filledCount = panel.blanks.count { !caseState.placedWords[it.id].isNullOrBlank() }
                    val statusSuffix = when (feedback) {
                        PanelFeedbackStatus.SOLVED -> "✓ SOLVED"
                        PanelFeedbackStatus.CLOSE_TWO_OR_FEWER -> "CLOSE"
                        PanelFeedbackStatus.WRONG_THREE_PLUS -> "REJECTED"
                        PanelFeedbackStatus.UNCHECKED -> "$filledCount/${panel.blanks.size}"
                    }
                    val statusTint = when (feedback) {
                        PanelFeedbackStatus.SOLVED -> FieldTerminalColors.NominalPhosphor
                        PanelFeedbackStatus.CLOSE_TWO_OR_FEWER -> FieldTerminalColors.AmberPhosphor
                        PanelFeedbackStatus.WRONG_THREE_PLUS -> FieldTerminalColors.RedactedCrimson
                        PanelFeedbackStatus.UNCHECKED -> null
                    }
                    TerminalUnderlineTabItem(
                        id = panel.id,
                        label = panel.kind.tabLabel,
                        statusText = statusSuffix,
                        statusColor = statusTint,
                        isSelected = panel.id == activePanel.id,
                        isComplete = feedback == PanelFeedbackStatus.SOLVED,
                    )
                },
                onSelect = { panelId ->
                    val targetPanel = scenario.panelById(panelId)
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectPanel(panelId)
                    if (targetPanel != null) {
                        selectedSlotId = targetPanel.blanks.firstOrNull { caseState.placedWords[it.id] == null }?.id
                            ?: targetPanel.blanks.firstOrNull()?.id
                    }
                },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .onGloballyPositioned { viewportRoot.value = it.boundsInRoot() }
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
                val panelFeedback = caseState.feedbackFor(activePanel.id)
                val lastSubmissions = remember(activePanel.id) { IntArray(1) { caseState.totalSubmissions } }
                var rejectShakeEpoch by remember(activePanel.id) { mutableIntStateOf(0) }
                var justSolved by remember(activePanel.id) { mutableStateOf(false) }
                SideEffect {
                    if (caseState.totalSubmissions > lastSubmissions[0]) {
                        when (panelFeedback) {
                            PanelFeedbackStatus.WRONG_THREE_PLUS -> rejectShakeEpoch++
                            PanelFeedbackStatus.SOLVED -> justSolved = true
                            else -> Unit
                        }
                    }
                    lastSubmissions[0] = caseState.totalSubmissions
                }
                val shakeOffsetPxState = rememberShakeOffsetPx(triggerKey = rejectShakeEpoch, amplitudePx = 14f)
                val panelBorder by animateColorAsState(
                    targetValue = when (panelFeedback) {
                        PanelFeedbackStatus.SOLVED -> FieldTerminalColors.NominalPhosphor
                        PanelFeedbackStatus.CLOSE_TWO_OR_FEWER -> FieldTerminalColors.AmberPhosphor
                        PanelFeedbackStatus.WRONG_THREE_PLUS -> FieldTerminalColors.RedactedCrimson
                        PanelFeedbackStatus.UNCHECKED -> FieldTerminalColors.AgedManilaBorder
                    },
                    animationSpec = tween(220),
                    label = "panelBorderColor",
                )

                val dossierShape = RoundedCornerShape(4.dp)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { translationX = shakeOffsetPxState.value },
                    color = FieldTerminalColors.AgedManila,
                    contentColor = FieldTerminalColors.DossierInk,
                    shape = dossierShape,
                    border = BorderStroke(1.8.dp, panelBorder),
                    shadowElevation = 4.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(dossierShape)
                            .manilaPaperGrainBackground(baseColor = FieldTerminalColors.AgedManila)
                            .padding(13.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = activePanel.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = FieldTerminalColors.DossierInk,
                                modifier = Modifier.weight(1f),
                            )
                            val stamp = when (panelFeedback) {
                                PanelFeedbackStatus.SOLVED -> "DECLASSIFIED ✓" to FieldTerminalColors.SolvedInk

                                PanelFeedbackStatus.CLOSE_TWO_OR_FEWER -> "CLOSE" to FieldTerminalColors.CautionInk

                                PanelFeedbackStatus.WRONG_THREE_PLUS ->
                                    "REJECTED" to
                                        FieldTerminalColors.ClassifiedStamp

                                PanelFeedbackStatus.UNCHECKED -> "REDACTED" to FieldTerminalColors.DossierInkMuted
                            }
                            if (panelFeedback == PanelFeedbackStatus.SOLVED) {
                                RubberStampBadge(
                                    text = stamp.first,
                                    tint = stamp.second,
                                    containerColor = FieldTerminalColors.SolvedPaper.copy(alpha = 0.7f),
                                    rotationDegrees = -3f,
                                    animateSlam = justSolved,
                                    borderWidth = 1.4.dp,
                                    horizontalPadding = 7.dp,
                                    verticalPadding = 2.dp,
                                )
                            } else {
                                Text(
                                    text = stamp.first,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = stamp.second,
                                    modifier = Modifier
                                        .border(1.dp, stamp.second, RoundedCornerShape(2.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }

                        Text(
                            text = activePanel.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = FieldTerminalColors.DossierInkMuted,
                        )

                        HorizontalDivider(color = FieldTerminalColors.AgedManilaBorder, thickness = 1.dp)

                        if (activePanel.kind == DeductionPanelKind.IDENTITIES) {
                            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                activePanel.identityCards.forEach { card ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        color = Color(0xFFF3EBDA),
                                        shape = RoundedCornerShape(3.dp),
                                        border = BorderStroke(1.dp, FieldTerminalColors.AgedManilaBorder),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(9.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.Top,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(58.dp)
                                                    .background(Color(0xFFD5C8A8), RoundedCornerShape(2.dp))
                                                    .border(
                                                        1.2.dp,
                                                        FieldTerminalColors.DossierInk,
                                                        RoundedCornerShape(2.dp),
                                                    )
                                                    .padding(2.dp),
                                            ) {
                                                Image(
                                                    painter = painterResource(
                                                        DossierAssetRegistry.resolvePortrait(card.portraitAssetKey),
                                                    ),
                                                    contentDescription = card.caption,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.matchParentSize(),
                                                )
                                            }
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                            ) {
                                                Text(
                                                    text = card.caption,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = FieldTerminalColors.DossierInkMuted,
                                                )
                                                SegmentFlowLine(
                                                    segments = card.segments,
                                                    scenario = scenario,
                                                    caseState = caseState,
                                                    panel = activePanel,
                                                    isPanelSolved = isPanelSolved,
                                                    selectedSlotId = selectedSlotId,
                                                    hoveredSlotId = hoveredSlotId,
                                                    onRegisterSlotBounds = { id, rect -> slotBounds[id] = rect },
                                                    onClickSlot = ::handleSlotClick,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                activePanel.proseLines.forEach { line ->
                                    SegmentFlowLine(
                                        segments = line,
                                        scenario = scenario,
                                        caseState = caseState,
                                        panel = activePanel,
                                        isPanelSolved = isPanelSolved,
                                        selectedSlotId = selectedSlotId,
                                        hoveredSlotId = hoveredSlotId,
                                        onRegisterSlotBounds = { id, rect -> slotBounds[id] = rect },
                                        onClickSlot = ::handleSlotClick,
                                    )
                                }
                            }
                        }

                        // "Two or Fewer" Feedback Callout
                        when (panelFeedback) {
                            PanelFeedbackStatus.SOLVED -> {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = FieldTerminalColors.SolvedPaper,
                                    shape = RoundedCornerShape(3.dp),
                                    border = BorderStroke(1.2.dp, FieldTerminalColors.SolvedInk),
                                ) {
                                    Text(
                                        text = "DECLASSIFIED ✓ — ${activePanel.solvedSummary}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = FieldTerminalColors.SolvedInk,
                                        modifier = Modifier.padding(9.dp),
                                    )
                                }
                                // A solved panel has no word bank, so say where to go next.
                                nextUnsolvedPanel?.let { next ->
                                    Button(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelectPanel(next.id)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp),
                                        shape = RoundedCornerShape(3.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = FieldTerminalColors.DossierInk,
                                            contentColor = FieldTerminalColors.AmberPhosphor,
                                        ),
                                    ) {
                                        Text(
                                            text = "NEXT PANEL: ${next.kind.tabLabel} ›",
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    }
                                }
                            }

                            PanelFeedbackStatus.CLOSE_TWO_OR_FEWER -> {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = FieldTerminalColors.CautionPaper,
                                    shape = RoundedCornerShape(3.dp),
                                    border = BorderStroke(1.2.dp, FieldTerminalColors.CautionInk),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(9.dp),
                                        verticalArrangement = Arrangement.spacedBy(7.dp),
                                    ) {
                                        Text(
                                            text =
                                                "SO CLOSE — only 1 or 2 blanks are wrong. Re-read your clues, swap a " +
                                                    "word and verify again.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = FieldTerminalColors.CautionInk,
                                        )
                                        TerminalChip(
                                            text = "OPEN CASE NOTES ›",
                                            contentColor = FieldTerminalColors.CautionInk,
                                            containerColor = FieldTerminalColors.AgedManilaElevated,
                                            borderColor = FieldTerminalColors.CautionInk,
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                                onOpenNotes()
                                            },
                                            minHeight = 32.dp,
                                        )
                                    }
                                }
                            }

                            PanelFeedbackStatus.WRONG_THREE_PLUS -> {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = FieldTerminalColors.RejectedPaper,
                                    shape = RoundedCornerShape(3.dp),
                                    border = BorderStroke(1.2.dp, FieldTerminalColors.ClassifiedStamp),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(9.dp),
                                        verticalArrangement = Arrangement.spacedBy(7.dp),
                                    ) {
                                        Text(
                                            text =
                                                "NOT YET — 3 or more blanks are wrong. Check witness quotes and lab " +
                                                    "readouts in your notes.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = FieldTerminalColors.ClassifiedStamp,
                                        )
                                        TerminalChip(
                                            text = "OPEN CASE NOTES ›",
                                            contentColor = FieldTerminalColors.ClassifiedStamp,
                                            containerColor = FieldTerminalColors.AgedManilaElevated,
                                            borderColor = FieldTerminalColors.ClassifiedStamp,
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                                onOpenNotes()
                                            },
                                            minHeight = 32.dp,
                                        )
                                    }
                                }
                            }

                            PanelFeedbackStatus.UNCHECKED -> Unit
                        }

                        if (!isPanelSolved) {
                            val isFilled = scenario.isPanelFilled(activePanel, caseState)
                            val filledSlotsInPanel = activePanel.blanks
                                .mapNotNull { blank ->
                                    caseState.placedWords[blank.id]?.let { wordId -> blank.id to wordId }
                                }
                                .toMap()
                            val verifyPulseState = if (isFilled) {
                                rememberBreathingPhase(durationMillis = 1200, minValue = 0.55f, maxValue = 1f)
                            } else {
                                null
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TerminalTooltip(
                                    text = "Verify panel (Ctrl+Enter)",
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Button(
                                        onClick = {
                                            clearedSnapshot = null
                                            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                            onSubmitPanel(activePanel.id)
                                        },
                                        enabled = isFilled,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .then(
                                                if (verifyPulseState != null) {
                                                    Modifier.drawWithContent {
                                                        drawContent()
                                                        val strokeWidth = 1.8.dp.toPx()
                                                        val halfStroke = strokeWidth / 2f
                                                        val cornerRadius = 3.dp.toPx()
                                                        drawRoundRect(
                                                            color = FieldTerminalColors.AmberPhosphor.copy(
                                                                alpha = verifyPulseState.value,
                                                            ),
                                                            topLeft = Offset(halfStroke, halfStroke),
                                                            size = Size(
                                                                size.width - strokeWidth,
                                                                size.height - strokeWidth,
                                                            ),
                                                            cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                                                            style = Stroke(width = strokeWidth),
                                                        )
                                                    }
                                                } else {
                                                    Modifier
                                                },
                                            ),
                                        shape = RoundedCornerShape(3.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = FieldTerminalColors.DossierInk,
                                            contentColor = FieldTerminalColors.AmberPhosphor,
                                            disabledContainerColor = Color(0xFFC8BCA0),
                                            disabledContentColor = FieldTerminalColors.DossierInkMuted,
                                        ),
                                    ) {
                                        val remaining = activePanel.blanks.count {
                                            caseState.placedWords[it.id] == null
                                        }
                                        Text(
                                            text = if (isFilled) {
                                                "VERIFY PANEL ›"
                                            } else {
                                                "$remaining BLANK${if (remaining == 1) "" else "S"} LEFT TO FILL"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    }
                                }

                                if (filledSlotsInPanel.isNotEmpty()) {
                                    TerminalChip(
                                        text = "CLEAR",
                                        contentColor = FieldTerminalColors.ClassifiedStamp,
                                        containerColor = FieldTerminalColors.AgedManilaElevated,
                                        borderColor = FieldTerminalColors.ClassifiedStamp.copy(alpha = 0.7f),
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            clearedSnapshot = filledSlotsInPanel
                                            filledSlotsInPanel.keys.forEach { slotId ->
                                                onAssignWord(activePanel.id, slotId, null)
                                            }
                                            selectedSlotId = activePanel.blanks.firstOrNull()?.id
                                        },
                                        minHeight = 48.dp,
                                        horizontalPadding = 12.dp,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                } else if (clearedSnapshot != null) {
                                    val snapshot = clearedSnapshot!!
                                    TerminalChip(
                                        text = "UNDO",
                                        contentColor = FieldTerminalColors.DossierInk,
                                        containerColor = FieldTerminalColors.AmberPhosphor,
                                        borderColor = FieldTerminalColors.DossierInk,
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                            clearedSnapshot = null
                                            snapshot.forEach { (slotId, wordId) ->
                                                onAssignWord(activePanel.id, slotId, wordId)
                                            }
                                            selectedSlotId = activePanel.blanks
                                                .firstOrNull {
                                                    it.id !in snapshot &&
                                                        caseState.placedWords[it.id] == null
                                                }
                                                ?.id ?: activePanel.blanks.firstOrNull()?.id
                                        },
                                        minHeight = 48.dp,
                                        horizontalPadding = 12.dp,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Docked Collapsible Word Bank tray: always reachable next to the blanks (Tap-to-Slot + Drag-and-Drop)
            if (!isPanelSolved) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = FieldTerminalColors.TerminalPanel,
                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                    border = BorderStroke(1.dp, FieldTerminalColors.TerminalBorder),
                    shadowElevation = 10.dp,
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        val headerInteraction = remember { MutableInteractionSource() }
                        TerminalTooltip(
                            text = if (isBankCollapsed) "Expand word bank" else "Collapse word bank to read dossier",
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
                                        isBankCollapsed = !isBankCollapsed
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "WORD BANK ${collectedWords.size}/${scenario.totalExtractableWords}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = FieldTerminalColors.AmberPhosphor,
                                )
                                Text(
                                    text = when {
                                        isBankCollapsed -> "TAP TO EXPAND"
                                        selectedSlotId == null -> "PICK A BLANK"
                                        selectedSlotCategory != null -> "[ ${selectedSlotCategory.shortTag} ] BLANK"
                                        else -> "TAP · HOLD TO DRAG"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FieldTerminalColors.TerminalTextMuted,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(1f),
                                )
                                TerminalChevronIcon(
                                    expanded = !isBankCollapsed,
                                    tint = FieldTerminalColors.AmberPhosphor,
                                    size = 14.dp,
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = !isBankCollapsed,
                            enter = expandVertically(tween(180)) + fadeIn(tween(140)),
                            exit = shrinkVertically(tween(160)) + fadeOut(tween(120)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                // Sleek Underline Category Filter Row
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        val filters: List<Pair<WordCategory?, String>> = listOf(
                                            null to "ALL ${collectedWords.size}",
                                            WordCategory.PERSON to
                                                "WHO ${collectedWords.count { it.category == WordCategory.PERSON }}",
                                            WordCategory.ACTION to
                                                "ACT ${collectedWords.count { it.category == WordCategory.ACTION }}",
                                            WordCategory.DETAIL to
                                                "DATA ${collectedWords.count { it.category == WordCategory.DETAIL }}",
                                        )
                                        filters.forEach { (cat, label) ->
                                            val selected = activeCategoryFilter == cat
                                            val accent = cat?.let(
                                                ::wordCategoryColor,
                                            ) ?: FieldTerminalColors.AmberPhosphor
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
                                                        .background(
                                                            if (selected) {
                                                                accent.copy(
                                                                    alpha = 0.12f,
                                                                )
                                                            } else {
                                                                Color.Transparent
                                                            },
                                                        )
                                                        .clickable(
                                                            interactionSource = filterInteraction,
                                                            indication = null,
                                                            role = Role.Tab,
                                                        ) {
                                                            haptic.performHapticFeedback(
                                                                HapticFeedbackType.TextHandleMove,
                                                            )
                                                            activeCategoryFilterName = cat?.name
                                                        },
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.SpaceBetween,
                                                ) {
                                                    Text(
                                                        text = label,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (selected) {
                                                            accent
                                                        } else {
                                                            FieldTerminalColors.TerminalTextMuted
                                                        },
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp),
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(2.dp)
                                                            .background(if (selected) accent else Color.Transparent),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)
                                }

                                if (collectedWords.isEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text =
                                                "Your Word Bank is empty. Explore the Freeze-Frame scenes and tap " +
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
                                } else if (filteredWords.isEmpty()) {
                                    Text(
                                        text = "No words collected in this category yet.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = FieldTerminalColors.TerminalTextMuted,
                                    )
                                } else {
                                    val activePanelUsageCounts = activePanel.blanks
                                        .mapNotNull { caseState.placedWords[it.id] }
                                        .groupingBy { it }
                                        .eachCount()
                                    val totalUsageCounts = scenario.panels
                                        .flatMap { it.blanks }
                                        .mapNotNull { caseState.placedWords[it.id] }
                                        .groupingBy { it }
                                        .eachCount()
                                    val bankScroll = rememberScrollState()
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        FlowRow(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(max = bankChipMaxHeight)
                                                .verticalScroll(bankScroll),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            filteredWords.forEach { token ->
                                                val inPanelCount = activePanelUsageCounts[token.id] ?: 0
                                                val totalCount = totalUsageCounts[token.id] ?: 0
                                                val isUsedInPanel = inPanelCount > 0
                                                val isUsedElsewhere = !isUsedInPanel && totalCount > 0
                                                val accent = wordCategoryColor(token.category)
                                                // De-emphasise words that can't fit the selected blank's category hint.
                                                val isOffHint =
                                                    selectedSlotCategory != null &&
                                                        token.category != selectedSlotCategory
                                                val chipAlphaState = animateFloatAsState(
                                                    targetValue = if (isOffHint) 0.4f else 1f,
                                                    animationSpec = tween(160),
                                                    label = "wordBankHintAlpha",
                                                )
                                                val chipInteraction = remember(token.id) { MutableInteractionSource() }
                                                val chipRootOrigin = remember(token.id) { OffsetHolder() }

                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .graphicsLayer { alpha = chipAlphaState.value }
                                                        .tactilePressScale(chipInteraction, pressedScale = 0.93f)
                                                        .onGloballyPositioned {
                                                            chipRootOrigin.value =
                                                                it.positionInRoot()
                                                        }
                                                        .heightIn(min = 36.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                        .background(
                                                            if (isUsedInPanel) {
                                                                Color(
                                                                    0xFF1A1F1D,
                                                                )
                                                            } else {
                                                                FieldTerminalColors.MatteCharcoal
                                                            },
                                                        )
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
                                                        ) {
                                                            val targetSlot =
                                                                selectedSlotId ?: activePanel.blanks.firstOrNull()?.id
                                                            if (targetSlot != null) {
                                                                haptic.performHapticFeedback(
                                                                    HapticFeedbackType.VirtualKey,
                                                                )
                                                                assignAndAdvance(targetSlot, token.id)
                                                            }
                                                        }
                                                        .pointerInput(token.id, activePanel.id) {
                                                            // Long-press to drag so a plain swipe scrolls the bank.
                                                            detectDragGesturesAfterLongPress(
                                                                onDragStart = { localOffset ->
                                                                    haptic.performHapticFeedback(
                                                                        HapticFeedbackType.TextHandleMove,
                                                                    )
                                                                    draggedWord = token
                                                                    dragFingerRoot = chipRootOrigin.value + localOffset
                                                                    hoveredSlotId = slotAt(dragFingerRoot)
                                                                },
                                                                onDrag = { change, dragAmount ->
                                                                    change.consume()
                                                                    dragFingerRoot += dragAmount
                                                                    hoveredSlotId = slotAt(dragFingerRoot)
                                                                },
                                                                onDragEnd = {
                                                                    val dropSlot = hoveredSlotId
                                                                    if (dropSlot != null) {
                                                                        haptic.performHapticFeedback(
                                                                            HapticFeedbackType.Confirm,
                                                                        )
                                                                        latestAssignAndAdvance(dropSlot, token.id)
                                                                    }
                                                                    draggedWord = null
                                                                    hoveredSlotId = null
                                                                },
                                                                onDragCancel = {
                                                                    draggedWord = null
                                                                    hoveredSlotId = null
                                                                },
                                                            )
                                                        }
                                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                    ) {
                                                        Text(
                                                            text = token.text,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = if (isUsedInPanel) {
                                                                FieldTerminalColors.TerminalTextMuted
                                                            } else {
                                                                FieldTerminalColors.AgedManila
                                                            },
                                                            textDecoration = if (isUsedInPanel) {
                                                                TextDecoration.LineThrough
                                                            } else {
                                                                null
                                                            },
                                                        )
                                                        if (totalCount > 1) {
                                                            val badgeTint = if (isUsedInPanel) {
                                                                FieldTerminalColors.AmberPhosphor
                                                            } else {
                                                                FieldTerminalColors.NominalPhosphor
                                                            }
                                                            val badgeBg = if (isUsedInPanel) {
                                                                FieldTerminalColors.AmberPhosphorSoft
                                                            } else {
                                                                Color(0xFF14281D)
                                                            }
                                                            Text(
                                                                text = "×$totalCount",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = badgeTint,
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(2.dp))
                                                                    .background(badgeBg)
                                                                    .padding(horizontal = 4.dp, vertical = 1.dp),
                                                            )
                                                        } else if (totalCount == 1) {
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
                                                }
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
                                                        Brush.verticalGradient(
                                                            listOf(
                                                                Color.Transparent,
                                                                FieldTerminalColors.TerminalPanel,
                                                            ),
                                                        ),
                                                    ),
                                            )
                                            Text(
                                                text = "▼ SCROLL FOR MORE",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = FieldTerminalColors.AmberPhosphor,
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .background(
                                                        FieldTerminalColors.MatteCharcoal,
                                                        RoundedCornerShape(3.dp),
                                                    )
                                                    .border(
                                                        1.dp,
                                                        FieldTerminalColors.AmberPhosphorMuted,
                                                        RoundedCornerShape(3.dp),
                                                    )
                                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Drag Ghost Pill while dragging a word chip onto a blank
        draggedWord?.let { ghost ->
            Surface(
                modifier = Modifier
                    .offset {
                        val rel = dragFingerRoot - rootOrigin.value
                        IntOffset(
                            (rel.x - 110f).roundToInt().coerceAtLeast(0),
                            (rel.y - 60f).roundToInt().coerceAtLeast(0),
                        )
                    }
                    .graphicsLayer {
                        scaleX = 1.08f
                        scaleY = 1.08f
                        rotationZ = -2.5f
                    },
                color = FieldTerminalColors.AmberPhosphor,
                shape = RoundedCornerShape(4.dp),
                shadowElevation = 10.dp,
            ) {
                Text(
                    text = ghost.text,
                    style = MaterialTheme.typography.labelMedium,
                    color = FieldTerminalColors.MatteCharcoal,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SegmentFlowLine(
    segments: List<PanelSegment>,
    scenario: CaseScenario,
    caseState: CaseState,
    panel: DeductionPanelSpec,
    isPanelSolved: Boolean,
    selectedSlotId: String?,
    hoveredSlotId: String?,
    onRegisterSlotBounds: (slotId: String, rect: Rect) -> Unit,
    onClickSlot: (slotId: String) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        segments.forEach { seg ->
            when (seg) {
                is PanelSegment.Text -> {
                    seg.value.trim().split(" ").filter { it.isNotBlank() }.forEach { word ->
                        Text(
                            text = word,
                            style = MaterialTheme.typography.bodyMedium,
                            color = FieldTerminalColors.DossierInk,
                            modifier = Modifier.align(Alignment.CenterVertically),
                        )
                    }
                }

                is PanelSegment.Blank -> {
                    val slotSpec = panel.blanks.firstOrNull { it.id == seg.slotId }
                    val placedWordId = caseState.placedWords[seg.slotId]
                    val placedToken = placedWordId?.let { scenario.wordById(it) }
                    val isSelected = selectedSlotId == seg.slotId && !isPanelSolved
                    val isHovered = hoveredSlotId == seg.slotId && !isPanelSolved

                    // Four clearly different states: empty (light, recessed), filled (solid ink),
                    // cursor (amber), drag-hover (teal). Solved panels lock to green.
                    val targetBg = when {
                        isPanelSolved -> FieldTerminalColors.SolvedInk
                        isHovered -> FieldTerminalColors.SkepticalTeal
                        isSelected -> FieldTerminalColors.AmberPhosphor
                        placedToken != null -> FieldTerminalColors.DossierInk
                        else -> FieldTerminalColors.BlankPaper
                    }
                    val bg by animateColorAsState(
                        targetValue = targetBg,
                        animationSpec = tween(150),
                        label = "blankBg",
                    )
                    val fg = when {
                        isPanelSolved -> Color.White
                        isHovered || isSelected -> FieldTerminalColors.DossierInk
                        placedToken != null -> FieldTerminalColors.AgedManila
                        else -> FieldTerminalColors.DossierInkMuted
                    }
                    val borderTint = when {
                        isPanelSolved -> FieldTerminalColors.SolvedInk
                        isHovered -> FieldTerminalColors.SkepticalTeal
                        isSelected -> FieldTerminalColors.DossierInk
                        placedToken != null -> FieldTerminalColors.DossierInk
                        else -> FieldTerminalColors.AgedManilaBorder
                    }

                    // Brief 1.08f -> 1.0f ink-settle spring pop whenever a word lands in this blank + lift on drag-hover.
                    val lastPlacedId = remember(seg.slotId) { arrayOf(placedWordId) }
                    var snapPopEpoch by remember(seg.slotId) { mutableIntStateOf(0) }
                    SideEffect {
                        if (placedWordId != null && placedWordId != lastPlacedId[0]) {
                            snapPopEpoch++
                        }
                        lastPlacedId[0] = placedWordId
                    }
                    val snapPopScaleState = rememberPopScale(triggerKey = snapPopEpoch, peakScale = 1.08f)
                    val hoverScaleState = animateFloatAsState(
                        targetValue = if (isHovered) 1.07f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        label = "blankHoverScale",
                    )

                    val selectedPulseState = if (isSelected) {
                        rememberBreathingPhase(durationMillis = 900, minValue = 0.25f, maxValue = 1f)
                    } else {
                        null
                    }

                    val hintTag = slotSpec?.hintCategory?.shortTag ?: "?"
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .graphicsLayer {
                                val combined = snapPopScaleState.value * hoverScaleState.value
                                scaleX = combined
                                scaleY = combined
                            }
                            .onGloballyPositioned { coords ->
                                onRegisterSlotBounds(seg.slotId, coords.boundsInRoot())
                            }
                            .heightIn(min = 34.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(bg)
                            .border(if (isSelected || isHovered) 2.dp else 1.dp, borderTint, RoundedCornerShape(3.dp))
                            .then(
                                if (selectedPulseState != null) {
                                    Modifier.drawWithContent {
                                        drawContent()
                                        val underlineHeight = 2.dp.toPx()
                                        val insetX = 5.dp.toPx()
                                        val lineWidth = (size.width - insetX * 2f).coerceAtLeast(0f)
                                        drawRect(
                                            color = FieldTerminalColors.DossierInk.copy(
                                                alpha = selectedPulseState.value,
                                            ),
                                            topLeft = Offset(insetX, size.height - underlineHeight - 2.dp.toPx()),
                                            size = Size(lineWidth, underlineHeight),
                                        )
                                    }
                                } else {
                                    Modifier
                                },
                            )
                            .clickable(enabled = !isPanelSolved, role = Role.Button) {
                                onClickSlot(seg.slotId)
                            }
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                    ) {
                        if (placedToken == null && isSelected) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = "▸ $hintTag",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = fg,
                                )
                                Box(
                                    modifier = Modifier
                                        .size(width = 2.dp, height = 12.dp)
                                        .graphicsLayer { alpha = selectedPulseState?.value ?: 1f }
                                        .background(fg, RoundedCornerShape(1.dp)),
                                )
                                Text(
                                    text = "◂",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = fg,
                                )
                            }
                        } else {
                            Text(
                                text = when {
                                    // The cursor on a filled blank shows the tap-again-to-clear control.
                                    placedToken != null && isSelected -> "${placedToken.text}  ✕"

                                    placedToken != null -> placedToken.text

                                    else -> "_ $hintTag _"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = fg,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CaseVictoryCard(caseState: CaseState, onBackToArchive: () -> Unit, onResetCase: () -> Unit) {
    val rank = caseState.finalRank ?: CaseRank.B
    val stampColor = when (rank) {
        CaseRank.S -> FieldTerminalColors.NominalPhosphor
        CaseRank.A -> FieldTerminalColors.AmberPhosphor
        CaseRank.B -> FieldTerminalColors.SkepticalTeal
    }
    val victoryCardShape = RoundedCornerShape(4.dp)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = FieldTerminalColors.AgedManila,
        contentColor = FieldTerminalColors.DossierInk,
        shape = victoryCardShape,
        border = BorderStroke(2.dp, FieldTerminalColors.DossierInk),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(victoryCardShape)
                .manilaPaperGrainBackground(baseColor = FieldTerminalColors.AgedManila)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DOSSIER FULLY DECLASSIFIED",
                        style = MaterialTheme.typography.labelSmall,
                        color = FieldTerminalColors.DossierInkMuted,
                    )
                    Text(
                        text = rank.codeName,
                        style = MaterialTheme.typography.titleSmall,
                        color = FieldTerminalColors.DossierInk,
                    )
                }
                RubberStampBadge(
                    text = "${rank.grade}-RANK",
                    tint = stampColor,
                    containerColor = FieldTerminalColors.MatteCharcoal,
                    rotationDegrees = -4f,
                    animateSlam = true,
                    style = MaterialTheme.typography.headlineSmall,
                    borderWidth = 2.dp,
                    horizontalPadding = 10.dp,
                    verticalPadding = 4.dp,
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = FieldTerminalColors.MatteCharcoal,
                shape = RoundedCornerShape(3.dp),
                border = BorderStroke(1.2.dp, stampColor),
            ) {
                Text(
                    text = caseState.verdictSummary.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = FieldTerminalColors.TerminalText,
                    modifier = Modifier.padding(11.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onBackToArchive,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FieldTerminalColors.DossierInk,
                        contentColor = FieldTerminalColors.AmberPhosphor,
                    ),
                ) {
                    Text(text = "CASE ARCHIVE", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onResetCase,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(3.dp),
                    border = BorderStroke(1.5.dp, FieldTerminalColors.DossierInk),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color(0xFFDCD2B7),
                        contentColor = FieldTerminalColors.DossierInk,
                    ),
                ) {
                    Text(text = "REPLAY CASE", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
