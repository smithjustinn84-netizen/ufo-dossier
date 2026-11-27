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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.components.RubberStampBadge
import com.ufo.dossier.core.designsystem.components.TerminalChip
import com.ufo.dossier.core.designsystem.components.TerminalStatusLed
import com.ufo.dossier.core.designsystem.components.rememberBreathingPhase
import com.ufo.dossier.core.designsystem.components.soundTooltip
import com.ufo.dossier.core.designsystem.components.tactilePressScale
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme
import com.ufo.dossier.core.ui.FormFactorPreviews
import com.ufo.dossier.core.ui.TerminalShortcutGroup
import com.ufo.dossier.core.ui.TerminalShortcuts
import com.ufo.dossier.core.ui.keyboardShortcutHost
import com.ufo.dossier.core.ui.matches
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import com.ufo.dossier.feature.archive.components.ArchiveCaseStatus
import com.ufo.dossier.feature.archive.components.archiveStatusColor
import com.ufo.dossier.feature.start.components.UfoRadarStageCanvas
import com.ufo.dossier.feature.start.components.UfoTerminalBackdrop
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun UfoStartRoute(
    onEnterArchive: () -> Unit,
    onResumeCase: (CaseScenario) -> Unit,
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
        onToggleMute = viewModel::toggleSoundMuted,
        onRadarPing = viewModel::onRadarPingTap,
    )
}

@Composable
fun UfoStartScreen(
    uiState: StartScreenUiState,
    onEnterArchive: () -> Unit,
    onResumeCase: (CaseScenario) -> Unit,
    onToggleMute: () -> Unit = {},
    onRadarPing: () -> Unit = {},
    previewSettled: Boolean = false,
) {
    var timeSec by remember { mutableFloatStateOf(if (previewSettled) 4.48f else 0f) }
    var pingCount by remember { mutableIntStateOf(0) }
    var showProtocolDialog by rememberSaveable { mutableStateOf(false) }

    val pingProgress = remember { Animatable(1f) }
    val entranceProgress = remember { Animatable(if (previewSettled) 1f else 0f) }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val breathingState = rememberBreathingPhase(durationMillis = 1600, minValue = 0.55f, maxValue = 1f)
    val isPinging by remember { derivedStateOf { pingProgress.value < 0.95f } }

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
        pingCount += 1
        scope.launch {
            pingProgress.snapTo(0f)
            pingProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing),
            )
        }
    }

    Box(
        modifier = Modifier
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top telemetry bar (matches CaseArchiveScreen & FieldTerminalBars visual language)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TerminalStatusLed(
                        color = if (uiState.allDeclassified) {
                            FieldTerminalColors.NominalPhosphor
                        } else {
                            FieldTerminalColors.AmberPhosphor
                        },
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "UAP FIELD TERMINAL",
                            style = MaterialTheme.typography.titleSmall,
                            color = FieldTerminalColors.AmberPhosphor,
                        )
                        Text(
                            text = "REV 4.0 • CLEARANCE UMBRAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = FieldTerminalColors.TerminalTextMuted,
                        )
                    }
                }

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
                }
            }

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

                    // Top-left & top-right radar telemetry HUD
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "TRACK // UAP-01",
                            style = MaterialTheme.typography.labelSmall,
                            color = FieldTerminalColors.NominalPhosphor.copy(alpha = 0.90f),
                            modifier = Modifier
                                .background(Color(0xAA0E1311), RoundedCornerShape(2.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                        )
                        Text(
                            text = if (isPinging) "PING ECHO..." else "ALT 1,400 FT",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isPinging) {
                                FieldTerminalColors.SkepticalTeal
                            } else {
                                FieldTerminalColors.AmberPhosphor
                            },
                            modifier = Modifier
                                .background(Color(0xAA0E1311), RoundedCornerShape(2.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                        )
                    }

                    // Bottom-left & bottom-right radar HUD hint
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (pingCount == 0) "37.24°N 115.79°W" else "ECHO #$pingCount LOGGED",
                            style = MaterialTheme.typography.labelSmall,
                            color = FieldTerminalColors.TerminalTextMuted,
                            modifier = Modifier
                                .background(Color(0xAA0E1311), RoundedCornerShape(2.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                        )
                        Text(
                            text = "TAP TO PING",
                            style = MaterialTheme.typography.labelSmall,
                            color = FieldTerminalColors.SkepticalTeal.copy(alpha = 0.85f),
                            modifier = Modifier
                                .background(Color(0xAA0E1311), RoundedCornerShape(2.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                        )
                    }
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
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RubberStampBadge(
                    text = if (uiState.allDeclassified) "ARCHIVE DECLASSIFIED" else "TOP SECRET // UMBRAL",
                    tint = if (uiState.allDeclassified) {
                        FieldTerminalColors.NominalPhosphor
                    } else {
                        FieldTerminalColors.RedactedCrimson
                    },
                    containerColor = Color(0xCC121413),
                    rotationDegrees = -2.4f,
                    animateSlam = !previewSettled,
                )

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

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(1.dp)
                            .background(FieldTerminalColors.AmberPhosphorMuted),
                    )
                    Text(
                        text = "FREEZE-FRAME DEDUCTION ARCHIVE",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
                        color = FieldTerminalColors.AmberPhosphor,
                        textAlign = TextAlign.Center,
                    )
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(1.dp)
                            .background(FieldTerminalColors.AmberPhosphorMuted),
                    )
                }

                Text(
                    text = "Inspect staged incident tableaux, run forensic lab scans, and declassify suppressed aerospace reports.",
                    style = MaterialTheme.typography.bodySmall,
                    color = FieldTerminalColors.TerminalText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }

            // Live Archive Standing Panel
            ArchiveStandingCard(
                uiState = uiState,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = entranceProgress.value
                        translationY = (1f - entranceProgress.value) * 18f
                    },
            )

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
                        title = "RESUME CASE ${resumeScenario.caseCode}  ››",
                        subtitle = resumeScenario.title.uppercase(),
                        breathingAlphaProvider = { breathingState.value },
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onResumeCase(resumeScenario)
                        },
                    )
                    StartSecondaryButton(
                        label = "OPEN CASE ARCHIVE (${uiState.totalCases} FILES)  ›",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onEnterArchive()
                        },
                    )
                } else {
                    StartPrimaryButton(
                        title = if (uiState.allDeclassified) {
                            "REVIEW CASE ARCHIVE  ››"
                        } else {
                            "BEGIN INVESTIGATION  ››"
                        },
                        subtitle = if (uiState.allDeclassified) {
                            "ALL ${uiState.totalCases} INCIDENTS DECLASSIFIED"
                        } else {
                            "OPEN ${uiState.totalCases} CLASSIFIED CASE FILES"
                        },
                        breathingAlphaProvider = { breathingState.value },
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onEnterArchive()
                        },
                    )
                    StartSecondaryButton(
                        label = "FIELD PROTOCOL BRIEFING",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            showProtocolDialog = true
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f, fill = false))

            Text(
                text = "100% OFFLINE • ZERO TIMERS • AUTO-SAVED LOCALLY",
                style = MaterialTheme.typography.labelSmall,
                color = FieldTerminalColors.TerminalTextMuted.copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 2.dp, bottom = 6.dp),
            )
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
private fun ArchiveStandingCard(
    uiState: StartScreenUiState,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = FieldTerminalColors.TerminalPanel,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, FieldTerminalColors.TerminalBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "ARCHIVE STANDING",
                    style = MaterialTheme.typography.labelMedium,
                    color = FieldTerminalColors.TerminalTextMuted,
                )
                val summaryText = when {
                    uiState.allDeclassified -> "${uiState.declassifiedCount}/${uiState.totalCases} DECLASSIFIED ✓"
                    uiState.activeCount > 0 -> "${uiState.activeCount} ACTIVE • ${uiState.declassifiedCount}/${uiState.totalCases} DECLASSIFIED"
                    else -> "${uiState.declassifiedCount}/${uiState.totalCases} DECLASSIFIED"
                }
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        uiState.allDeclassified -> FieldTerminalColors.NominalPhosphor
                        uiState.activeCount > 0 -> FieldTerminalColors.AmberPhosphor
                        else -> FieldTerminalColors.AgedManila
                    },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                val statuses = uiState.caseStatuses.ifEmpty {
                    List(3) { ArchiveCaseStatus.NEW }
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
                            .height(5.dp)
                            .background(segColor, RoundedCornerShape(2.dp)),
                    )
                }
            }

            Text(
                text = "HANGAR 18  •  RENDLESHAM  •  HIGH PLAINS",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = FieldTerminalColors.TerminalTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StartPrimaryButton(
    title: String,
    subtitle: String,
    breathingAlphaProvider: () -> Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .tactilePressScale(interactionSource, pressedScale = 0.97f)
            .clip(shape)
            .background(FieldTerminalColors.AmberPhosphor)
            .drawWithContent {
                drawContent()
                val strokeWidth = 1.5.dp.toPx()
                val halfStroke = strokeWidth * 0.5f
                val cornerPx = (4.dp.toPx() - halfStroke).coerceAtLeast(0f)
                drawRoundRect(
                    color = FieldTerminalColors.AgedManilaElevated.copy(
                        alpha = 0.45f * breathingAlphaProvider(),
                    ),
                    topLeft = Offset(halfStroke, halfStroke),
                    size = Size(size.width - strokeWidth, size.height - strokeWidth),
                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                    style = Stroke(width = strokeWidth),
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .heightIn(min = 54.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                ),
                color = FieldTerminalColors.MatteCharcoal,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = FieldTerminalColors.MatteCharcoal.copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StartSecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .tactilePressScale(interactionSource, pressedScale = 0.97f)
            .clip(shape)
            .background(FieldTerminalColors.TerminalPanel)
            .border(1.dp, FieldTerminalColors.AgedManilaBorder.copy(alpha = 0.65f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .heightIn(min = 46.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = FieldTerminalColors.AgedManila,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun FieldProtocolDialog(
    onDismiss: () -> Unit,
    onProceed: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = FieldTerminalColors.TerminalPanel,
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(1.5.dp, FieldTerminalColors.AmberPhosphor),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "FIELD PROTOCOL BRIEFING",
                        style = MaterialTheme.typography.titleSmall,
                        color = FieldTerminalColors.AmberPhosphor,
                    )
                    TerminalChip(
                        text = "CLOSE",
                        contentColor = FieldTerminalColors.TerminalTextMuted,
                        containerColor = FieldTerminalColors.MatteCharcoal,
                        borderColor = FieldTerminalColors.TerminalBorder,
                        onClick = onDismiss,
                        minHeight = 30.dp,
                        horizontalPadding = 8.dp,
                    )
                }

                HorizontalDivider(color = FieldTerminalColors.TerminalBorder)

                ProtocolStepRow(
                    stepCode = "01",
                    title = "EXPLORE FREEZE-FRAMES",
                    tint = FieldTerminalColors.AmberPhosphor,
                    body = "Tap outlined clues across 3 incident scenes to zoom in and extract WHO, ACT, and DATA terms into your Word Bank.",
                )
                ProtocolStepRow(
                    stepCode = "02",
                    title = "SCAN PHYSICAL EXHIBITS",
                    tint = FieldTerminalColors.SkepticalTeal,
                    body = "Calibrate the Oscilloscope, UV Scanner, Cipher Tumbler, and 16mm Scrubber to uncover readings that expose cover stories.",
                )
                ProtocolStepRow(
                    stepCode = "03",
                    title = "DEDUCE & DECLASSIFY",
                    tint = FieldTerminalColors.NominalPhosphor,
                    body = "Fill redacted dossier blanks by tapping or dragging words. No timers or lockouts — verify until all 3 panels are DECLASSIFIED.",
                )

                HorizontalDivider(color = FieldTerminalColors.TerminalBorder)

                StartPrimaryButton(
                    title = "ENTER CASE ARCHIVE  ››",
                    subtitle = "PROGRESS SAVES AUTOMATICALLY",
                    breathingAlphaProvider = { 1f },
                    onClick = onProceed,
                )
            }
        }
    }
}

@Composable
private fun ProtocolStepRow(
    stepCode: String,
    title: String,
    tint: Color,
    body: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = stepCode,
            style = MaterialTheme.typography.labelMedium,
            color = FieldTerminalColors.MatteCharcoal,
            modifier = Modifier
                .background(tint, RoundedCornerShape(2.dp))
                .padding(horizontal = 6.dp, vertical = 3.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = tint,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = FieldTerminalColors.TerminalText,
            )
        }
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
