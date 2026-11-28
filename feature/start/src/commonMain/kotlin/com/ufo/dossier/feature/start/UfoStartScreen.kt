package com.ufo.dossier.feature.start

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.components.TerminalChip
import com.ufo.dossier.core.designsystem.components.TerminalIconButton
import com.ufo.dossier.core.designsystem.components.TerminalSettingsIcon
import com.ufo.dossier.core.designsystem.components.rememberBreathingPhase
import com.ufo.dossier.core.designsystem.components.soundTooltip
import com.ufo.dossier.core.designsystem.components.tactilePressScale
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme
import com.ufo.dossier.core.ui.FormFactorPreviews
import com.ufo.dossier.core.ui.TerminalShortcutGroup
import com.ufo.dossier.core.ui.TerminalShortcuts
import com.ufo.dossier.core.ui.archiveStatusColor
import com.ufo.dossier.core.ui.keyboardShortcutHost
import com.ufo.dossier.core.ui.matches
import com.ufo.dossier.domain.model.ArchiveCaseStatus
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import com.ufo.dossier.feature.start.components.UfoRadarStageCanvas
import com.ufo.dossier.feature.start.components.UfoTerminalBackdrop
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun UfoStartRoute(
    onEnterArchive: () -> Unit,
    onResumeCase: (CaseScenario) -> Unit,
    onOpenSettings: () -> Unit = {},
    viewModel: StartScreenViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    UfoStartScreen(
        uiState = uiState,
        onEnterArchive = {
            viewModel.onStartArchiveTap()
            onEnterArchive()
        },
        onResumeCase = { scenario ->
            viewModel.onResumeCaseTap()
            onResumeCase(scenario)
        },
        onOpenSettings = {
            viewModel.onStartArchiveTap()
            onOpenSettings()
        },
        onToggleMute = viewModel::toggleSoundMuted,
        onRadarPing = viewModel::onRadarPingTap,
    )
}

@Composable
fun UfoStartScreen(
    uiState: StartScreenUiState,
    onEnterArchive: () -> Unit,
    onResumeCase: (CaseScenario) -> Unit,
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit = {},
    onToggleMute: () -> Unit = {},
    onRadarPing: () -> Unit = {},
    previewSettled: Boolean = false,
) {
    var timeSec by remember { mutableFloatStateOf(if (previewSettled) 4.48f else 0f) }
    var showProtocolDialog by rememberSaveable { mutableStateOf(false) }

    val pingProgress = remember { Animatable(1f) }
    val entranceProgress = remember { Animatable(if (previewSettled) 1f else 0f) }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val breathingState = rememberBreathingPhase(durationMillis = 1600, minValue = 0.55f, maxValue = 1f)

    if (!previewSettled) {
        LaunchedEffect(Unit) {
            launch {
                entranceProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
                )
            }
            var startNanos = -1L
            while (true) {
                withFrameNanos { frameNanos ->
                    if (startNanos < 0L) startNanos = frameNanos
                    timeSec = (frameNanos - startNanos) / 1_000_000_000f
                }
            }
        }
    }

    fun triggerRadarPing() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onRadarPing()
        scope.launch {
            pingProgress.snapTo(0f)
            pingProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing),
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(FieldTerminalColors.MatteCharcoal)
            .keyboardShortcutHost(groups = StartShortcutGroups) { event ->
                if (event.matches(TerminalShortcuts.ToggleSound)) {
                    onToggleMute()
                    true
                } else {
                    false
                }
            },
    ) {
        UfoTerminalBackdrop(timeSecProvider = { timeSec }, gridAlpha = 0.30f)

        Column(
            modifier = Modifier
                // Keep the console a readable width on tablets, unfolded foldables and desktop
                // windows; the animated backdrop still fills the whole window behind it.
                .align(Alignment.TopCenter)
                .widthIn(max = StartContentMaxWidth)
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Utility chips only — the title lockup below carries the branding.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (uiState.resumeScenario != null) {
                        TerminalChip(
                            text = "BRIEF",
                            contentColor = FieldTerminalColors.AgedManila,
                            containerColor = FieldTerminalColors.TerminalPanel,
                            borderColor = FieldTerminalColors.TerminalBorder,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                showProtocolDialog = true
                            },
                            horizontalPadding = 8.dp,
                            tooltip = "Field protocol briefing",
                        )
                    }
                    TerminalChip(
                        text = if (uiState.isSoundMuted) "SFX OFF" else "SFX ON",
                        contentColor = if (uiState.isSoundMuted) {
                            FieldTerminalColors.TerminalTextMuted
                        } else {
                            FieldTerminalColors.AgedManila
                        },
                        containerColor = FieldTerminalColors.TerminalPanel,
                        borderColor = FieldTerminalColors.TerminalBorder,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onToggleMute()
                        },
                        horizontalPadding = 8.dp,
                        tooltip = soundTooltip(uiState.isSoundMuted),
                    )
                    TerminalIconButton(
                        contentDescription = "Open Terminal Settings",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onOpenSettings()
                        },
                        containerColor = FieldTerminalColors.TerminalPanel,
                        borderColor = FieldTerminalColors.TerminalBorder,
                        tooltip = "Terminal settings",
                    ) {
                        TerminalSettingsIcon(
                            tint = FieldTerminalColors.AgedManila,
                            size = 18.dp,
                        )
                    }
                }
            }

            // Hero content: centred in the space below the chips, scrolls on short windows.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            ) {
                // Interactive animated UFO radar viewport
                val radarInteraction = remember { MutableInteractionSource() }
                val radarShape = RoundedCornerShape(4.dp)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(256.dp)
                        .tactilePressScale(radarInteraction, pressedScale = 0.985f)
                        .clip(radarShape)
                        .clickable(
                            interactionSource = radarInteraction,
                            indication = null,
                            role = Role.Button,
                            onClickLabel = "Ping radar scope",
                        ) {
                            triggerRadarPing()
                        },
                    shape = radarShape,
                    color = Color(0xFF0E1311),
                    border = BorderStroke(1.dp, FieldTerminalColors.TerminalBorder),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        UfoRadarStageCanvas(
                            timeSecProvider = { timeSec },
                            modifier = Modifier.fillMaxSize(),
                            crtRevealProgressProvider = { 1f },
                            ufoEntryProgressProvider = { 1f },
                            beamStrengthProvider = { 0.95f },
                            lockStrengthProvider = { 1f },
                            pingProgressProvider = { pingProgress.value },
                            showHorizon = true,
                        )

                        CrtScanlineOverlay(
                            modifier = Modifier.matchParentSize(),
                            lineAlpha = 0.05f,
                        )
                    }
                }

                // Iconic Title Lockup
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = entranceProgress.value
                            translationY = (1f - entranceProgress.value) * 14f
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "UFO DOSSIER",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 34.sp,
                            lineHeight = 38.sp,
                            letterSpacing = 4.2.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = FieldTerminalColors.AgedManila,
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        text = "FREEZE-FRAME DEDUCTION ARCHIVE",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
                        color = FieldTerminalColors.TerminalTextMuted,
                        textAlign = TextAlign.Center,
                    )
                }

                // Progress strip: only once the player has started a case.
                if (uiState.declassifiedCount > 0 || uiState.activeCount > 0) {
                    ArchiveProgressStrip(
                        uiState = uiState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = entranceProgress.value
                                translationY = (1f - entranceProgress.value) * 18f
                            },
                    )
                }

                // Primary & Secondary Action Dock
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = entranceProgress.value
                            translationY = (1f - entranceProgress.value) * 22f
                        },
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val resumeScenario = uiState.resumeScenario
                    if (resumeScenario != null) {
                        StartPrimaryButton(
                            title = "RESUME CASE ${resumeScenario.caseCode}",
                            subtitle = resumeScenario.title.uppercase(),
                            breathingAlphaProvider = { breathingState.value },
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                onResumeCase(resumeScenario)
                            },
                        )
                        StartSecondaryButton(
                            label = "CASE ARCHIVE",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                onEnterArchive()
                            },
                        )
                    } else {
                        StartPrimaryButton(
                            title = if (uiState.allDeclassified) "REVIEW ARCHIVE" else "BEGIN INVESTIGATION",
                            subtitle = null,
                            breathingAlphaProvider = { breathingState.value },
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                onEnterArchive()
                            },
                        )
                        StartSecondaryButton(
                            label = "HOW TO PLAY",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                showProtocolDialog = true
                            },
                        )
                    }
                }
            }
        }
    }

    if (showProtocolDialog) {
        FieldProtocolDialog(
            onDismiss = { showProtocolDialog = false },
            onProceed = {
                showProtocolDialog = false
                onEnterArchive()
            },
        )
    }
}

@Composable
private fun ArchiveProgressStrip(uiState: StartScreenUiState, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            val statuses = uiState.caseStatuses.ifEmpty {
                List(uiState.totalCases.coerceAtLeast(1)) { ArchiveCaseStatus.NEW }
            }
            statuses.forEach { status ->
                val segColor by animateColorAsState(
                    targetValue = archiveStatusColor(status),
                    animationSpec = tween(durationMillis = 320),
                    label = "startStandingSegColor",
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
            text = "${uiState.declassifiedCount} / ${uiState.totalCases} DECLASSIFIED",
            style = MaterialTheme.typography.labelSmall,
            color = if (uiState.allDeclassified) {
                FieldTerminalColors.NominalPhosphor
            } else {
                FieldTerminalColors.TerminalTextMuted
            },
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun UfoStartScreenFirstRunPreview() {
    FieldTerminalTheme {
        UfoStartScreen(
            uiState = StartScreenUiState(
                totalCases = 3,
                declassifiedCount = 0,
                activeCount = 0,
                caseStatuses = listOf(
                    ArchiveCaseStatus.NEW,
                    ArchiveCaseStatus.NEW,
                    ArchiveCaseStatus.NEW,
                ),
            ),
            onEnterArchive = {},
            onResumeCase = {},
            previewSettled = true,
        )
    }
}

@FormFactorPreviews
@Composable
fun UfoStartScreenResumePreview() {
    val catalog = remember { CuratedScenarioCatalog() }
    FieldTerminalTheme {
        UfoStartScreen(
            uiState = StartScreenUiState(
                totalCases = 3,
                declassifiedCount = 1,
                activeCount = 1,
                caseStatuses = listOf(
                    ArchiveCaseStatus.IN_PROGRESS,
                    ArchiveCaseStatus.DECLASSIFIED,
                    ArchiveCaseStatus.NEW,
                ),
                resumeScenario = catalog.all.first(),
            ),
            onEnterArchive = {},
            onResumeCase = {},
            previewSettled = true,
        )
    }
}

private val StartContentMaxWidth = 640.dp

private val StartShortcutGroups = listOf(TerminalShortcutGroup("General", listOf(TerminalShortcuts.ToggleSound)))
