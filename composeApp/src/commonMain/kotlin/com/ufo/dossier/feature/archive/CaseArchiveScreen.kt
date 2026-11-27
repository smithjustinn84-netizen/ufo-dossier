package com.ufo.dossier.feature.archive

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.components.TerminalChip
import com.ufo.dossier.core.designsystem.components.TerminalStatusLed
import com.ufo.dossier.core.designsystem.components.soundTooltip
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme
import com.ufo.dossier.core.ui.FormFactorPreviews
import com.ufo.dossier.core.ui.PlatformBackHandler
import com.ufo.dossier.core.ui.TerminalShortcutGroup
import com.ufo.dossier.core.ui.TerminalShortcuts
import com.ufo.dossier.core.ui.keyboardShortcutHost
import com.ufo.dossier.core.ui.matches
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import com.ufo.dossier.feature.archive.components.ArchiveCaseStatus
import com.ufo.dossier.feature.archive.components.CaseArchiveCard
import com.ufo.dossier.feature.archive.components.archiveStatusColor
import com.ufo.dossier.feature.archive.components.archiveStatusOf
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CaseArchiveRoute(
    onSelectCase: (CaseScenario) -> Unit,
    onBackToTitle: (() -> Unit)? = null,
    viewModel: CaseArchiveViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CaseArchiveScreen(
        scenarios = uiState.scenarios,
        savedStates = uiState.savedStates,
        isSoundMuted = uiState.isSoundMuted,
        onSelectCase = { scenario ->
            viewModel.onCaseOpened()
            onSelectCase(scenario)
        },
        onBackToTitle = onBackToTitle,
        onToggleMute = viewModel::toggleSoundMuted,
    )
}

@Composable
fun CaseArchiveScreen(
    scenarios: List<CaseScenario>,
    savedStates: Map<String, CaseState>,
    onSelectCase: (CaseScenario) -> Unit,
    isSoundMuted: Boolean = false,
    onBackToTitle: (() -> Unit)? = null,
    onToggleMute: () -> Unit = {},
) {
    if (onBackToTitle != null) {
        PlatformBackHandler(enabled = true, onBack = onBackToTitle)
    }
    val statuses = remember(scenarios, savedStates) {
        scenarios.associate { it.id to archiveStatusOf(savedStates[it.id]) }
    }
    // Most actionable first: what you were doing, then what you could start, then what is done.
    val sections = listOf(
        ArchiveCaseStatus.IN_PROGRESS to "ACTIVE INVESTIGATIONS",
        ArchiveCaseStatus.NEW to "UNOPENED FILES",
        ArchiveCaseStatus.DECLASSIFIED to "DECLASSIFIED",
    ).mapNotNull { (status, title) ->
        val cases = scenarios.filter { statuses[it.id] == status }
        if (cases.isEmpty()) null else Triple(status, title, cases)
    }
    val primaryStatus = sections.firstOrNull()?.first?.takeIf { it != ArchiveCaseStatus.DECLASSIFIED }
    val isFirstRun = statuses.values.all { it == ArchiveCaseStatus.NEW }
    val gridState = rememberLazyGridState()
    val haptic = LocalHapticFeedback.current

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(FieldTerminalColors.MatteCharcoal)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .keyboardShortcutHost(groups = ArchiveShortcutGroups) { event ->
                if (event.matches(TerminalShortcuts.ToggleSound)) {
                    onToggleMute()
                    true
                } else {
                    false
                }
            },
        containerColor = FieldTerminalColors.MatteCharcoal,
        topBar = {
            val allDeclassified = scenarios.isNotEmpty() &&
                scenarios.all { statuses[it.id] == ArchiveCaseStatus.DECLASSIFIED }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FieldTerminalColors.TerminalPanel),
            ) {
                CrtScanlineOverlay(
                    modifier = Modifier.matchParentSize(),
                    lineAlpha = 0.06f,
                )
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (onBackToTitle != null) {
                            TerminalChip(
                                text = "‹ TITLE",
                                contentColor = FieldTerminalColors.AgedManila,
                                containerColor = FieldTerminalColors.TerminalPanelRaised,
                                borderColor = FieldTerminalColors.TerminalBorder,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    onBackToTitle()
                                },
                                horizontalPadding = 8.dp,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TerminalStatusLed(
                                    color = if (allDeclassified) {
                                        FieldTerminalColors.NominalPhosphor
                                    } else {
                                        FieldTerminalColors.AmberPhosphor
                                    },
                                )
                                Text(
                                    text = "UAP FIELD TERMINAL",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = FieldTerminalColors.AmberPhosphor,
                                )
                            }
                            // Clearance is flavour, not a control, so it is plain text rather than a chip.
                            Text(
                                text = "CASE ARCHIVE • CLEARANCE UMBRAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = FieldTerminalColors.TerminalTextMuted,
                            )
                        }
                        // Same control, colours and position as the in-case top bar.
                        TerminalChip(
                            text = if (isSoundMuted) "SFX OFF" else "SFX ON",
                            contentColor = if (isSoundMuted) {
                                FieldTerminalColors.TerminalTextMuted
                            } else {
                                FieldTerminalColors.AgedManila
                            },
                            containerColor = FieldTerminalColors.MatteCharcoal,
                            borderColor = FieldTerminalColors.TerminalBorder,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                onToggleMute()
                            },
                            horizontalPadding = 8.dp,
                            tooltip = soundTooltip(isSoundMuted),
                        )
                    }
                    ArchiveProgressStrip(
                        statuses = scenarios.map { statuses[it.id] ?: ArchiveCaseStatus.NEW },
                    )
                    HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)
                }
            }
        },
    ) { innerPadding ->
        // Cards reflow into as many columns as fit: one on phones, two or more on tablets,
        // unfolded foldables and desktop windows. Headers always span the full row.
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = ArchiveCardMinWidth),
            state = gridState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 14.dp, top = 14.dp, end = 14.dp, bottom = 26.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (isFirstRun) {
                item(key = "first-run-hint", span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = "Pick any case file to begin. Progress saves automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = FieldTerminalColors.TerminalText,
                    )
                }
            }

            sections.forEachIndexed { index, (status, title, cases) ->
                item(key = "header-${status.name}", span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        if (index > 0) Spacer(modifier = Modifier.height(6.dp))
                        ArchiveSectionHeader(title = title, count = cases.size, status = status)
                    }
                }
                items(items = cases, key = { it.id }) { scenario ->
                    CaseArchiveCard(
                        scenario = scenario,
                        savedState = savedStates[scenario.id],
                        onOpen = { onSelectCase(scenario) },
                        isPrimaryAction = status == primaryStatus,
                    )
                }
            }
        }
    }
}

/** Narrowest a case card can be while its title, stats strip and action stay legible. */
private val ArchiveCardMinWidth = 340.dp

/** One segment per case, so overall standing is readable without scrolling the list. */
@Composable
private fun ArchiveProgressStrip(statuses: List<ArchiveCaseStatus>) {
    val declassified = statuses.count { it == ArchiveCaseStatus.DECLASSIFIED }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 14.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            statuses.forEach { status ->
                val segColor by animateColorAsState(
                    targetValue = archiveStatusColor(status),
                    animationSpec = tween(durationMillis = 320),
                    label = "archiveSegColor",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .background(segColor, RoundedCornerShape(2.dp)),
                )
            }
        }
        Text(
            text = "$declassified/${statuses.size} DECLASSIFIED",
            style = MaterialTheme.typography.labelSmall,
            color = if (declassified == statuses.size && statuses.isNotEmpty()) {
                FieldTerminalColors.NominalPhosphor
            } else {
                FieldTerminalColors.AgedManila
            },
        )
    }
}

@Composable
private fun ArchiveSectionHeader(
    title: String,
    count: Int,
    status: ArchiveCaseStatus,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { heading() },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "$title • $count",
            style = MaterialTheme.typography.labelMedium,
            color = when (status) {
                ArchiveCaseStatus.IN_PROGRESS -> FieldTerminalColors.AmberPhosphor
                ArchiveCaseStatus.NEW -> FieldTerminalColors.AgedManila
                ArchiveCaseStatus.DECLASSIFIED -> FieldTerminalColors.NominalPhosphor
            },
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = FieldTerminalColors.TerminalBorder,
            thickness = 1.dp,
        )
    }
}

@FormFactorPreviews
@Composable
fun CaseArchivePreview() {
    val catalog = remember { CuratedScenarioCatalog() }
    FieldTerminalTheme {
        CaseArchiveScreen(
            scenarios = catalog.all,
            savedStates = emptyMap(),
            onSelectCase = {},
        )
    }
}

private val ArchiveShortcutGroups = listOf(TerminalShortcutGroup("General", listOf(TerminalShortcuts.ToggleSound)))
