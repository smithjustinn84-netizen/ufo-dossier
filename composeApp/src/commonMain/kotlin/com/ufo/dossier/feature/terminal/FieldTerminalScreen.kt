package com.ufo.dossier.feature.terminal

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import com.ufo.dossier.core.audio.TerminalHapticCue
import com.ufo.dossier.core.designsystem.components.rememberPopScale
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
import com.ufo.dossier.feature.terminal.components.CaseIntroDialog
import com.ufo.dossier.feature.terminal.components.DeductionWorkbenchPanel
import com.ufo.dossier.feature.terminal.components.FieldDispatchToast
import com.ufo.dossier.feature.terminal.components.FieldLogBottomSheet
import com.ufo.dossier.feature.terminal.components.FieldManualDialog
import com.ufo.dossier.feature.terminal.components.FieldTerminalTopBar
import com.ufo.dossier.feature.terminal.components.FreezeFrameExplorerPanel
import com.ufo.dossier.feature.terminal.components.InvestigationBottomBar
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
    onOpenSettings: () -> Unit = {},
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
        showIntro = uiState.showIntro,
        onDismissIntro = viewModel::acknowledgeIntro,
        onEvent = viewModel::onEvent,
        onResetCase = viewModel::resetActiveCase,
        onBackToArchive = {
            viewModel.onNavigateBack()
            onBackToArchive()
        },
        onOpenSettings = {
            viewModel.playDirectiveTap()
            onOpenSettings()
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
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit = {},
    isSoundMuted: Boolean = false,
    onToggleMute: () -> Unit = {},
    onStreamingChunk: (String) -> Unit = {},
    onTerminalControlTap: () -> Unit = {},
    onRelayClick: () -> Unit = onTerminalControlTap,
    onTokenTick: () -> Unit = {},
    onGeigerCue: () -> Unit = {},
    onInstrumentLock: () -> Unit = onGeigerCue,
    onAnomalyAlert: () -> Unit = {},
    initialModeDeduce: Boolean = false,
    showIntro: Boolean = false,
    onDismissIntro: () -> Unit = {},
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
    var activeModeName by rememberSaveable(scenario.id) {
        mutableStateOf(
            if (initialModeDeduce) InvestigationMode.DEDUCE.name else InvestigationMode.EXPLORE.name,
        )
    }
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

    Scaffold(
        modifier = modifier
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
                    showNotesAction = isExpandedLayout,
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
                    onOpenSettings = {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        onOpenSettings()
                    },
                )
                if (isExpandedLayout) {
                    ExpandedPaneHeaderBar(
                        scenario = scenario,
                        caseState = caseState,
                    )
                }
            }
        },
        bottomBar = {
            if (!isExpandedLayout) {
                InvestigationBottomBar(
                    isExploreActive = activeMode == InvestigationMode.EXPLORE,
                    scenario = scenario,
                    caseState = caseState,
                    onSelectExplore = {
                        if (activeMode != InvestigationMode.EXPLORE) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRelayClick()
                            activeModeName = InvestigationMode.EXPLORE.name
                        }
                    },
                    onSelectDeduce = {
                        if (activeMode != InvestigationMode.DEDUCE) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRelayClick()
                            activeModeName = InvestigationMode.DEDUCE.name
                        }
                    },
                    onOpenNotes = {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        onRelayClick()
                        showLogDrawer = true
                    },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (isExpandedLayout) {
                Row(modifier = Modifier.fillMaxSize()) {
                    ExplorePaneContent(
                        scenario = scenario,
                        caseState = caseState,
                        scrollToTopEpoch = scrollToTopEpoch,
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
                    modifier = Modifier.fillMaxSize(),
                ) { mode ->
                    when (mode) {
                        InvestigationMode.EXPLORE -> {
                            ExplorePaneContent(
                                scenario = scenario,
                                caseState = caseState,
                                scrollToTopEpoch = scrollToTopEpoch,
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
                                modifier = Modifier.fillMaxSize(),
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
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }

            // Tier-4 floating transient event toast overlaid cleanly with 0dp permanent layout cost.
            FieldDispatchToast(
                caseState = caseState,
                onStreamingChunk = onStreamingChunk,
                modifier = Modifier.align(Alignment.TopCenter),
                introOpen = showIntro,
            )
        }
    }

    activeScanHotspot?.let { hotspot ->
        LabBenchPuzzleDialog(
            hotspot = hotspot,
            onComplete = {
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

    if (showIntro) {
        CaseIntroDialog(
            scenario = scenario,
            onBegin = onDismissIntro,
            onTypeChunk = onStreamingChunk,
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
    scrollToTopEpoch: Int,
    selectedHotspotId: String?,
    onSelectScene: (sceneId: String) -> Unit,
    onSelectHotspot: (hotspotId: String) -> Unit,
    onJumpToDeduce: () -> Unit,
    onInspectHotspot: (hotspotId: String) -> Unit,
    onLaunchLabScan: (SceneHotspotSpec) -> Unit,
    onExtractWords: (hotspotId: String, wordIds: List<String>) -> Unit,
    modifier: Modifier = Modifier,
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
        scrollToTopEpoch = scrollToTopEpoch,
        modifier = modifier,
    )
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
private fun ExpandedPaneHeaderBar(scenario: CaseScenario, caseState: CaseState) {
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
                    color = if (exploreComplete) {
                        FieldTerminalColors.NominalPhosphor
                    } else {
                        FieldTerminalColors.AmberPhosphor
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "CLUES $completeClues/$totalClues",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (exploreComplete) {
                        FieldTerminalColors.NominalPhosphor
                    } else {
                        FieldTerminalColors.TerminalTextMuted
                    },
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
                    color = if (deduceComplete) {
                        FieldTerminalColors.NominalPhosphor
                    } else {
                        FieldTerminalColors.AmberPhosphor
                    },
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
                    color = if (deduceComplete) {
                        FieldTerminalColors.NominalPhosphor
                    } else {
                        FieldTerminalColors.TerminalTextMuted
                    },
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

@Preview(name = "Phone Deduce", showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun Incident1994DeducePreview() {
    val scenario = remember { CuratedScenarioCatalog().all.first() }
    val midState = remember(scenario) {
        val base = scenario.initialState()
        base.copy(
            collectedWordIds = scenario.wordPool.take(7).map { it.id },
            inspectedHotspotIds = scenario.allHotspots.take(6).map { it.id }.toSet(),
        )
    }
    FieldTerminalTheme {
        FieldTerminalScreen(
            scenario = scenario,
            caseState = midState,
            turnLogs = emptyList(),
            scrollToTopEpoch = 0,
            onEvent = {},
            onResetCase = {},
            onBackToArchive = {},
            initialModeDeduce = true,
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
