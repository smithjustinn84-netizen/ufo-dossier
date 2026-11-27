package com.ufo.dossier.feature.terminal

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import com.ufo.dossier.core.audio.TerminalHapticCue
import com.ufo.dossier.core.designsystem.components.TerminalTooltip
import com.ufo.dossier.core.designsystem.components.rememberBreathingPhase
import com.ufo.dossier.core.designsystem.components.rememberPopScale
import com.ufo.dossier.core.designsystem.components.tactilePressScale
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme
import com.ufo.dossier.core.ui.FormFactorPreviews
import com.ufo.dossier.core.ui.PlatformBackHandler
import com.ufo.dossier.core.ui.TerminalShortcutGroup
import com.ufo.dossier.core.ui.TerminalShortcuts
import com.ufo.dossier.core.ui.keyboardShortcutHost
import com.ufo.dossier.core.ui.matches
import com.ufo.dossier.domain.engine.CaseEvent
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.SceneHotspotSpec
import com.ufo.dossier.domain.model.TurnLogEntry
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import com.ufo.dossier.feature.terminal.components.CaseClosedCeremonyDialog
import com.ufo.dossier.feature.terminal.components.DeductionWorkbenchPanel
import com.ufo.dossier.feature.terminal.components.FieldDispatchBanner
import com.ufo.dossier.feature.terminal.components.FieldLogBottomSheet
import com.ufo.dossier.feature.terminal.components.FieldManualDialog
import com.ufo.dossier.feature.terminal.components.FieldTerminalTopBar
import com.ufo.dossier.feature.terminal.components.FreezeFrameExplorerPanel
import com.ufo.dossier.feature.terminal.components.LabBenchPuzzleDialog
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private enum class InvestigationMode {
    EXPLORE,
    DEDUCE,
}

@Composable
fun FieldTerminalRoute(
    caseId: String,
    onBackToArchive: () -> Unit,
    viewModel: FieldTerminalViewModel = koinViewModel(
        key = caseId,
        parameters = { parametersOf(caseId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    PlatformBackHandler {
        viewModel.onNavigateBack()
        onBackToArchive()
    }

    LaunchedEffect(viewModel, haptic) {
        viewModel.hapticCues.collect { cue ->
            val feedbackType = when (cue) {
                TerminalHapticCue.DIRECTIVE_TAP -> HapticFeedbackType.VirtualKey
                TerminalHapticCue.SPECIMEN_INSPECT -> HapticFeedbackType.TextHandleMove
                TerminalHapticCue.CONFIRM_DECLASSIFIED -> HapticFeedbackType.Confirm
                TerminalHapticCue.WARNING_ALERT -> HapticFeedbackType.Reject
            }
            haptic.performHapticFeedback(feedbackType)
        }
    }

    FieldTerminalScreen(
        scenario = uiState.scenario,
        caseState = uiState.caseState,
        turnLogs = uiState.turnLogs,
        scrollToTopEpoch = uiState.scrollToTopEpoch,
        isSoundMuted = uiState.isSoundMuted,
        onEvent = viewModel::onEvent,
        onResetCase = viewModel::resetActiveCase,
        onBackToArchive = {
            viewModel.onNavigateBack()
            onBackToArchive()
        },
        onToggleMute = viewModel::toggleSoundMuted,
        onStreamingChunk = viewModel::onStreamingChunk,
        onTerminalControlTap = viewModel::playDirectiveTap,
        onRelayClick = viewModel::playRelayClick,
        onTokenTick = viewModel::playTokenTick,
        onGeigerCue = viewModel::playGeigerCue,
        onInstrumentLock = viewModel::playInstrumentLock,
        onAnomalyAlert = viewModel::playAnomalyAlert,
    )
}

@Composable
fun FieldTerminalScreen(
    scenario: CaseScenario,
    caseState: CaseState,
    turnLogs: List<TurnLogEntry>,
    scrollToTopEpoch: Int,
    onEvent: (CaseEvent) -> Unit,
    onResetCase: () -> Unit,
    onBackToArchive: () -> Unit,
    isSoundMuted: Boolean = false,
    onToggleMute: () -> Unit = {},
    onStreamingChunk: (String) -> Unit = {},
    onTerminalControlTap: () -> Unit = {},
    onRelayClick: () -> Unit = onTerminalControlTap,
    onTokenTick: () -> Unit = {},
    onGeigerCue: () -> Unit = {},
    onInstrumentLock: () -> Unit = onGeigerCue,
    onAnomalyAlert: () -> Unit = {},
) {
    var showLogDrawer by rememberSaveable { mutableStateOf(false) }
    var showFieldManual by rememberSaveable { mutableStateOf(false) }
    // Ceremony fires only on the live false -> true flip, never when reopening an already-closed case.
    // Seeded true for a case that was already closed on entry; cleared again whenever the case reopens.
    var ceremonyAcknowledged by rememberSaveable(scenario.id) { mutableStateOf(caseState.caseClosed) }
    // Derived during composition so the overlay (and the hidden victory card) are in sync on the
    // very frame the case closes, with no flash of the inline card first.
    val showCaseClosedCeremony = caseState.caseClosed && !ceremonyAcknowledged
    LaunchedEffect(scenario.id, caseState.caseClosed) {
        if (caseState.caseClosed) {
            if (!ceremonyAcknowledged) showLogDrawer = false
        } else {
            ceremonyAcknowledged = false
        }
    }
    var activeModeName by rememberSaveable(scenario.id) { mutableStateOf(InvestigationMode.EXPLORE.name) }
    val activeMode = InvestigationMode.entries.firstOrNull { it.name == activeModeName } ?: InvestigationMode.EXPLORE
    // Saved by id so an open lab puzzle survives rotation, folding and window resizes.
    var activeScanHotspotId by rememberSaveable(scenario.id) { mutableStateOf<String?>(null) }
    val activeScanHotspot = activeScanHotspotId?.let { scenario.hotspotById(it)?.second }
    // Explore <-> Deduce is the core loop, so flipping modes must never lose the player's place.
    var selectedHotspotId by rememberSaveable(scenario.id) { mutableStateOf<String?>(null) }
    var activePanelId by rememberSaveable(scenario.id) { mutableStateOf(scenario.panels.first().id) }

    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    val isExpandedLayout = windowSizeClass.isWidthAtLeastBreakpoint(
        WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND,
    )

    val scrollState = rememberScrollState()
    val haptic = LocalHapticFeedback.current
    val resetCase = {
        selectedHotspotId = null
        activePanelId = scenario.panels.first().id
        activeModeName = InvestigationMode.EXPLORE.name
        onResetCase()
    }

    val shortcutGroups = remember(isExpandedLayout) { investigationShortcutGroups(isExpandedLayout) }
    val handleShortcut: (KeyEvent) -> Boolean = handler@{ event ->
        // Deduce content is on screen in the two-pane layout, or when Deduce is the active mode.
        val deduceVisible = isExpandedLayout || activeMode == InvestigationMode.DEDUCE
        when {
            event.matches(TerminalShortcuts.ToggleSound) -> {
                onToggleMute()
                true
            }
            !isExpandedLayout && event.matches(TerminalShortcuts.ExploreMode) -> {
                if (activeMode != InvestigationMode.EXPLORE) {
                    onRelayClick()
                    activeModeName = InvestigationMode.EXPLORE.name
                }
                true
            }
            !isExpandedLayout && event.matches(TerminalShortcuts.DeduceMode) -> {
                if (activeMode != InvestigationMode.DEDUCE) {
                    onRelayClick()
                    activeModeName = InvestigationMode.DEDUCE.name
                }
                true
            }
            event.matches(TerminalShortcuts.NextTab) || event.matches(TerminalShortcuts.PreviousTab) -> {
                val step = if (event.matches(TerminalShortcuts.NextTab)) 1 else -1
                // Panels cycle only when Deduce is the single visible mode; otherwise scenes do.
                if (!isExpandedLayout && activeMode == InvestigationMode.DEDUCE) {
                    val ids = scenario.panels.map { it.id }
                    val next = ids[(ids.indexOf(activePanelId).coerceAtLeast(0) + step).mod(ids.size)]
                    if (next != activePanelId) {
                        onRelayClick()
                        activePanelId = next
                    }
                } else {
                    val ids = scenario.scenes.map { it.id }
                    val next = ids[(ids.indexOf(caseState.activeSceneId).coerceAtLeast(0) + step).mod(ids.size)]
                    if (next != caseState.activeSceneId) {
                        selectedHotspotId = null
                        onEvent(CaseEvent.SceneSelected(next))
                    }
                }
                true
            }
            event.matches(TerminalShortcuts.VerifyPanel) -> {
                val panel = scenario.panelById(activePanelId) ?: return@handler false
                val canVerify = deduceVisible &&
                    !caseState.isPanelSolved(panel.id) &&
                    scenario.isPanelFilled(panel, caseState)
                if (canVerify) {
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    onEvent(CaseEvent.PanelSubmitted(panel.id))
                }
                canVerify
            }
            else -> false
        }
    }

    LaunchedEffect(scrollToTopEpoch, activeMode, isExpandedLayout) {
        if (scrollToTopEpoch > 0) {
            scrollState.animateScrollTo(0)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(FieldTerminalColors.MatteCharcoal)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .keyboardShortcutHost(groups = shortcutGroups, onShortcut = handleShortcut),
        containerColor = FieldTerminalColors.MatteCharcoal,
        topBar = {
            Column {
                FieldTerminalTopBar(
                    scenario = scenario,
                    caseState = caseState,
                    isSoundMuted = isSoundMuted,
                    onBackToArchive = {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        onBackToArchive()
                    },
                    onToggleMute = {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        onToggleMute()
                    },
                    onOpenFieldLog = {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        onRelayClick()
                        showLogDrawer = true
                    },
                    onOpenManual = {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        onRelayClick()
                        showFieldManual = true
                    },
                )
                if (isExpandedLayout) {
                    ExpandedPaneHeaderBar(
                        scenario = scenario,
                        caseState = caseState,
                    )
                } else {
                    ModeSwitcherBar(
                        activeMode = activeMode,
                        scenario = scenario,
                        caseState = caseState,
                        onSelectMode = { mode ->
                            if (mode != activeMode) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onRelayClick()
                                activeModeName = mode.name
                            }
                        },
                    )
                }
                FieldDispatchBanner(
                    caseState = caseState,
                    onStreamingChunk = onStreamingChunk,
                )
            }
        },
    ) { innerPadding ->
        if (isExpandedLayout) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                ExplorePaneContent(
                    scenario = scenario,
                    caseState = caseState,
                    scrollState = scrollState,
                    selectedHotspotId = selectedHotspotId,
                    onSelectScene = { sceneId ->
                        selectedHotspotId = null
                        onEvent(CaseEvent.SceneSelected(sceneId))
                    },
                    onSelectHotspot = { selectedHotspotId = it },
                    onJumpToDeduce = {
                        onRelayClick()
                        activeModeName = InvestigationMode.DEDUCE.name
                    },
                    onInspectHotspot = { hotspotId ->
                        onEvent(CaseEvent.HotspotInspected(hotspotId))
                    },
                    onLaunchLabScan = { hotspot ->
                        activeScanHotspotId = hotspot.id
                    },
                    onExtractWords = { hotspotId, wordIds ->
                        onEvent(CaseEvent.WordsExtracted(hotspotId, wordIds))
                    },
                    modifier = Modifier
                        .weight(0.52f)
                        .fillMaxHeight(),
                )
                VerticalDivider(
                    modifier = Modifier.fillMaxHeight(),
                    thickness = 1.dp,
                    color = FieldTerminalColors.TerminalBorder,
                )
                DeducePaneContent(
                    scenario = scenario,
                    caseState = caseState,
                    showVictoryCard = !showCaseClosedCeremony,
                    activePanelId = activePanelId,
                    onAssignWord = { panelId, slotId, wordId ->
                        onEvent(CaseEvent.BlankWordAssigned(panelId, slotId, wordId))
                    },
                    onSubmitPanel = { panelId ->
                        onEvent(CaseEvent.PanelSubmitted(panelId))
                    },
                    onJumpToExplore = {
                        onRelayClick()
                        activeModeName = InvestigationMode.EXPLORE.name
                    },
                    onOpenNotes = {
                        onRelayClick()
                        showLogDrawer = true
                    },
                    onResetCase = resetCase,
                    onBackToArchive = onBackToArchive,
                    onSelectPanel = { panelId ->
                        if (panelId != activePanelId) {
                            onRelayClick()
                            activePanelId = panelId
                        }
                    },
                    modifier = Modifier
                        .weight(0.48f)
                        .fillMaxHeight(),
                )
            }
        } else {
            AnimatedContent(
                targetState = activeMode,
                transitionSpec = {
                    val toDeduce = targetState == InvestigationMode.DEDUCE
                    if (toDeduce) {
                        (slideInHorizontally(tween(220)) { it / 8 } + fadeIn(tween(180)))
                            .togetherWith(slideOutHorizontally(tween(180)) { -it / 10 } + fadeOut(tween(140)))
                    } else {
                        (slideInHorizontally(tween(220)) { -it / 8 } + fadeIn(tween(180)))
                            .togetherWith(slideOutHorizontally(tween(180)) { it / 10 } + fadeOut(tween(140)))
                    }
                },
                label = "exploreDeduceModeTransition",
            ) { mode ->
                when (mode) {
                    InvestigationMode.EXPLORE -> {
                        ExplorePaneContent(
                            scenario = scenario,
                            caseState = caseState,
                            scrollState = scrollState,
                            selectedHotspotId = selectedHotspotId,
                            onSelectScene = { sceneId ->
                                selectedHotspotId = null
                                onEvent(CaseEvent.SceneSelected(sceneId))
                            },
                            onSelectHotspot = { selectedHotspotId = it },
                            onJumpToDeduce = {
                                onRelayClick()
                                activeModeName = InvestigationMode.DEDUCE.name
                            },
                            onInspectHotspot = { hotspotId ->
                                onEvent(CaseEvent.HotspotInspected(hotspotId))
                            },
                            onLaunchLabScan = { hotspot ->
                                activeScanHotspotId = hotspot.id
                            },
                            onExtractWords = { hotspotId, wordIds ->
                                onEvent(CaseEvent.WordsExtracted(hotspotId, wordIds))
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        )
                    }

                    InvestigationMode.DEDUCE -> {
                        // Deduce manages its own scrolling so the Word Bank can stay docked on screen.
                        DeducePaneContent(
                            scenario = scenario,
                            caseState = caseState,
                            showVictoryCard = !showCaseClosedCeremony,
                            activePanelId = activePanelId,
                            onAssignWord = { panelId, slotId, wordId ->
                                onEvent(CaseEvent.BlankWordAssigned(panelId, slotId, wordId))
                            },
                            onSubmitPanel = { panelId ->
                                onEvent(CaseEvent.PanelSubmitted(panelId))
                            },
                            onJumpToExplore = {
                                onRelayClick()
                                activeModeName = InvestigationMode.EXPLORE.name
                            },
                            onOpenNotes = {
                                onRelayClick()
                                showLogDrawer = true
                            },
                            onResetCase = resetCase,
                            onBackToArchive = onBackToArchive,
                            onSelectPanel = { panelId ->
                                if (panelId != activePanelId) {
                                    onRelayClick()
                                    activePanelId = panelId
                                }
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        )
                    }
                }
            }
        }
    }

    activeScanHotspot?.let { hotspot ->
        LabBenchPuzzleDialog(
            hotspot = hotspot,
            onCompleted = {
                activeScanHotspotId = null
                onEvent(CaseEvent.HotspotScanCompleted(hotspot.id))
            },
            onDismiss = { activeScanHotspotId = null },
            onTokenTick = onTokenTick,
            onDirectiveTap = onTerminalControlTap,
            onGeigerCue = onGeigerCue,
            onErrorCue = onAnomalyAlert,
            onLockCue = onInstrumentLock,
        )
    }

    if (showLogDrawer) {
        FieldLogBottomSheet(
            scenario = scenario,
            caseState = caseState,
            turnLogs = turnLogs,
            onDismiss = { showLogDrawer = false },
            onOpenClue = { hotspotId ->
                showLogDrawer = false
                activeModeName = InvestigationMode.EXPLORE.name
                val sceneId = scenario.hotspotById(hotspotId)?.first?.id
                if (sceneId != null && sceneId != caseState.activeSceneId) {
                    onEvent(CaseEvent.SceneSelected(sceneId))
                }
                selectedHotspotId = hotspotId
            },
            onResetCase = resetCase,
            onBackToArchive = onBackToArchive,
        )
    }

    if (showFieldManual) {
        FieldManualDialog(
            onDismiss = {
                onTerminalControlTap()
                showFieldManual = false
            },
        )
    }

    if (showCaseClosedCeremony) {
        CaseClosedCeremonyDialog(
            scenario = scenario,
            caseState = caseState,
            onReviewTruthReport = {
                onTerminalControlTap()
                ceremonyAcknowledged = true
                // The solved panels live in Deduce; make sure compact layouts land there.
                activeModeName = InvestigationMode.DEDUCE.name
            },
            onReturnToArchive = {
                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                ceremonyAcknowledged = true
                onBackToArchive()
            },
        )
    }
}

@Composable
private fun ExplorePaneContent(
    scenario: CaseScenario,
    caseState: CaseState,
    scrollState: ScrollState,
    selectedHotspotId: String?,
    onSelectScene: (sceneId: String) -> Unit,
    onSelectHotspot: (hotspotId: String) -> Unit,
    onJumpToDeduce: () -> Unit,
    onInspectHotspot: (hotspotId: String) -> Unit,
    onLaunchLabScan: (SceneHotspotSpec) -> Unit,
    onExtractWords: (hotspotId: String, wordIds: List<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FreezeFrameExplorerPanel(
            scenario = scenario,
            caseState = caseState,
            onSelectScene = onSelectScene,
            selectedHotspotId = selectedHotspotId,
            onSelectHotspot = onSelectHotspot,
            onJumpToDeduce = onJumpToDeduce,
            onInspectHotspot = onInspectHotspot,
            onLaunchLabScan = onLaunchLabScan,
            onExtractWords = onExtractWords,
        )
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun DeducePaneContent(
    scenario: CaseScenario,
    caseState: CaseState,
    showVictoryCard: Boolean,
    activePanelId: String,
    onAssignWord: (panelId: String, slotId: String, wordId: String?) -> Unit,
    onSubmitPanel: (panelId: String) -> Unit,
    onJumpToExplore: () -> Unit,
    onOpenNotes: () -> Unit,
    onResetCase: () -> Unit,
    onBackToArchive: () -> Unit,
    onSelectPanel: (panelId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    DeductionWorkbenchPanel(
        scenario = scenario,
        caseState = caseState,
        onAssignWord = onAssignWord,
        onSubmitPanel = onSubmitPanel,
        onJumpToExplore = onJumpToExplore,
        onOpenNotes = onOpenNotes,
        onResetCase = onResetCase,
        onBackToArchive = onBackToArchive,
        activePanelId = activePanelId,
        onSelectPanel = onSelectPanel,
        modifier = modifier,
        showVictoryCard = showVictoryCard,
    )
}

@Composable
private fun ExpandedPaneHeaderBar(
    scenario: CaseScenario,
    caseState: CaseState,
) {
    val completeClues = scenario.allHotspots.count { scenario.isHotspotComplete(it, caseState) }
    val totalClues = scenario.allHotspots.size
    val words = caseState.collectedWordIds.size
    val totalWords = scenario.totalExtractableWords
    val solvedPanels = caseState.solvedPanelIds.size
    val totalPanels = scenario.panels.size

    val exploreComplete = completeClues == totalClues && totalClues > 0
    val deduceComplete = solvedPanels == totalPanels && totalPanels > 0

    val lastWordCount = remember(scenario.id) { IntArray(1) { words } }
    var wordPopEpoch by remember(scenario.id) { mutableIntStateOf(0) }
    SideEffect {
        if (words > lastWordCount[0]) {
            wordPopEpoch++
        }
        lastWordCount[0] = words
    }
    val wordPopScaleState = rememberPopScale(triggerKey = wordPopEpoch, peakScale = 1.12f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FieldTerminalColors.TerminalPanel),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(0.52f)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (exploreComplete) "1 · EXPLORE ✓" else "1 · EXPLORE",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (exploreComplete) FieldTerminalColors.NominalPhosphor else FieldTerminalColors.AmberPhosphor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "CLUES $completeClues/$totalClues",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (exploreComplete) FieldTerminalColors.NominalPhosphor else FieldTerminalColors.TerminalTextMuted,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            VerticalDivider(
                modifier = Modifier.height(18.dp),
                thickness = 1.dp,
                color = FieldTerminalColors.TerminalBorder,
            )
            Row(
                modifier = Modifier
                    .weight(0.48f)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (deduceComplete) "2 · DEDUCE ✓" else "2 · DEDUCE",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (deduceComplete) FieldTerminalColors.NominalPhosphor else FieldTerminalColors.AmberPhosphor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "WORDS $words/$totalWords",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (words > 0) FieldTerminalColors.AmberPhosphor else FieldTerminalColors.TerminalTextMuted,
                    maxLines = 1,
                    modifier = Modifier
                        .graphicsLayer {
                            val s = wordPopScaleState.value
                            scaleX = s
                            scaleY = s
                        }
                        .border(
                            width = 1.dp,
                            color = if (words > 0) {
                                FieldTerminalColors.AmberPhosphor.copy(alpha = 0.55f)
                            } else {
                                FieldTerminalColors.TerminalBorder
                            },
                            shape = RoundedCornerShape(2.dp),
                        )
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                )
                Text(
                    text = "PANELS $solvedPanels/$totalPanels",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (deduceComplete) FieldTerminalColors.NominalPhosphor else FieldTerminalColors.TerminalTextMuted,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)
    }
}

@Composable
private fun ModeSwitcherBar(
    activeMode: InvestigationMode,
    scenario: CaseScenario,
    caseState: CaseState,
    onSelectMode: (InvestigationMode) -> Unit,
) {
    val completeClues = scenario.allHotspots.count { scenario.isHotspotComplete(it, caseState) }
    val totalClues = scenario.allHotspots.size
    val words = caseState.collectedWordIds.size
    val totalWords = scenario.totalExtractableWords
    val solvedPanels = caseState.solvedPanelIds.size
    val totalPanels = scenario.panels.size

    // Pop the 2 · DEDUCE word count badge whenever a new term lands in the Word Bank,
    // and gently pulse DEDUCE once all clues are explored.
    val lastWordCount = remember(scenario.id) { IntArray(1) { words } }
    var wordPopEpoch by remember(scenario.id) { mutableIntStateOf(0) }
    SideEffect {
        if (words > lastWordCount[0]) {
            wordPopEpoch++
        }
        lastWordCount[0] = words
    }
    val readyToDeduce = completeClues == totalClues && totalClues > 0 &&
        !caseState.caseClosed && activeMode == InvestigationMode.EXPLORE

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FieldTerminalColors.TerminalPanel),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TerminalTooltip(text = "Examine scenes for clues (Ctrl+1)", modifier = Modifier.weight(1f)) {
                ModeTab(
                    title = "1 · EXPLORE",
                    detail = "CLUES $completeClues/$totalClues",
                    isSelected = activeMode == InvestigationMode.EXPLORE,
                    isComplete = completeClues == totalClues && totalClues > 0,
                    onClick = { onSelectMode(InvestigationMode.EXPLORE) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            TerminalTooltip(text = "Fill the redacted dossier (Ctrl+2)", modifier = Modifier.weight(1f)) {
                ModeTab(
                    title = "2 · DEDUCE",
                    detail = "PANELS $solvedPanels/$totalPanels",
                    badgeText = "WORDS $words/$totalWords",
                    badgePopTrigger = wordPopEpoch,
                    isSelected = activeMode == InvestigationMode.DEDUCE,
                    isComplete = solvedPanels == totalPanels && totalPanels > 0,
                    highlightPulse = readyToDeduce,
                    onClick = { onSelectMode(InvestigationMode.DEDUCE) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)
    }
}

/**
 * Selected = amber fill (same rule as scene and panel tabs). Green is reserved for "complete".
 */
@Composable
private fun ModeTab(
    title: String,
    detail: String,
    isSelected: Boolean,
    isComplete: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    badgePopTrigger: Int = 0,
    highlightPulse: Boolean = false,
) {
    val shape = RoundedCornerShape(4.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val badgePopScaleState = rememberPopScale(triggerKey = badgePopTrigger, peakScale = 1.15f)
    val pulseAlphaState = if (highlightPulse && !isSelected) {
        rememberBreathingPhase(durationMillis = 1200, minValue = 0.4f, maxValue = 1f)
    } else {
        null
    }
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) FieldTerminalColors.AmberPhosphor else FieldTerminalColors.MatteCharcoal,
        animationSpec = tween(160),
        label = "modeTabBg",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected -> FieldTerminalColors.AmberPhosphor
            isComplete -> FieldTerminalColors.NominalPhosphor.copy(alpha = 0.6f)
            else -> FieldTerminalColors.TerminalBorder
        },
        animationSpec = tween(160),
        label = "modeTabBorder",
    )
    Column(
        modifier = modifier
            .tactilePressScale(interactionSource, pressedScale = 0.96f)
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(containerColor)
            .then(
                if (pulseAlphaState != null) {
                    Modifier.drawWithContent {
                        drawContent()
                        val strokeWidth = 1.5.dp.toPx()
                        val halfStroke = strokeWidth / 2f
                        val cornerRadius = 4.dp.toPx()
                        drawRoundRect(
                            color = FieldTerminalColors.AmberPhosphor.copy(alpha = pulseAlphaState.value),
                            topLeft = Offset(halfStroke, halfStroke),
                            size = Size(size.width - strokeWidth, size.height - strokeWidth),
                            cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                            style = Stroke(width = strokeWidth),
                        )
                    }
                } else {
                    Modifier.border(1.dp, borderColor, shape)
                },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = if (isComplete) "$title ✓" else title,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelLarge,
            color = if (isSelected) FieldTerminalColors.MatteCharcoal else FieldTerminalColors.AgedManila,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = detail,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = when {
                    isSelected -> FieldTerminalColors.MatteCharcoal.copy(alpha = 0.75f)
                    isComplete -> FieldTerminalColors.NominalPhosphor
                    highlightPulse -> FieldTerminalColors.AmberPhosphor
                    else -> FieldTerminalColors.TerminalTextMuted
                },
            )
            if (badgeText != null) {
                val badgeInk = when {
                    isSelected -> FieldTerminalColors.MatteCharcoal
                    isComplete -> FieldTerminalColors.NominalPhosphor
                    else -> FieldTerminalColors.AmberPhosphor
                }
                val badgeBorder = when {
                    isSelected -> FieldTerminalColors.MatteCharcoal.copy(alpha = 0.45f)
                    isComplete -> FieldTerminalColors.NominalPhosphor.copy(alpha = 0.6f)
                    else -> FieldTerminalColors.AmberPhosphor.copy(alpha = 0.55f)
                }
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeInk,
                    maxLines = 1,
                    modifier = Modifier
                        .graphicsLayer {
                            val s = badgePopScaleState.value
                            scaleX = s
                            scaleY = s
                        }
                        .border(1.dp, badgeBorder, RoundedCornerShape(2.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                )
            }
        }
    }
}

@FormFactorPreviews
@Composable
fun Incident1994Turn0Preview() {
    val scenario = remember { CuratedScenarioCatalog().all.first() }
    val initialState = remember(scenario) { scenario.initialState() }
    FieldTerminalTheme {
        FieldTerminalScreen(
            scenario = scenario,
            caseState = initialState,
            turnLogs = emptyList(),
            scrollToTopEpoch = 0,
            onEvent = {},
            onResetCase = {},
            onBackToArchive = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 1024, heightDp = 720)
@Composable
fun Incident1994ExpandedPreview() {
    val scenario = remember { CuratedScenarioCatalog().all.first() }
    val initialState = remember(scenario) { scenario.initialState() }
    FieldTerminalTheme {
        FieldTerminalScreen(
            scenario = scenario,
            caseState = initialState,
            turnLogs = emptyList(),
            scrollToTopEpoch = 0,
            onEvent = {},
            onResetCase = {},
            onBackToArchive = {},
        )
    }
}

private fun investigationShortcutGroups(isExpandedLayout: Boolean): List<TerminalShortcutGroup> = listOf(
    TerminalShortcutGroup(
        title = "Investigation",
        shortcuts = buildList {
            // Both modes are on screen at once in the two-pane layout, so there is nothing to switch.
            if (!isExpandedLayout) {
                add(TerminalShortcuts.ExploreMode)
                add(TerminalShortcuts.DeduceMode)
            }
            add(TerminalShortcuts.NextTab)
            add(TerminalShortcuts.PreviousTab)
            add(TerminalShortcuts.VerifyPanel)
        },
    ),
    TerminalShortcutGroup("General", listOf(TerminalShortcuts.ToggleSound)),
)
