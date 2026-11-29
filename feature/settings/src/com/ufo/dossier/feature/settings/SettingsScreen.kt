package com.ufo.dossier.feature.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ufo.dossier.core.designsystem.components.TerminalChip
import com.ufo.dossier.core.designsystem.components.TerminalStatusLed
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme
import com.ufo.dossier.core.preferences.TerminalSettings
import com.ufo.dossier.core.ui.FormFactorPreviews
import com.ufo.dossier.core.ui.PlatformBackHandler
import com.ufo.dossier.core.ui.TerminalShortcutGroup
import com.ufo.dossier.core.ui.TerminalShortcuts
import com.ufo.dossier.core.ui.archiveStatusColor
import com.ufo.dossier.core.ui.keyboardShortcutHost
import com.ufo.dossier.core.ui.matches
import com.ufo.dossier.domain.model.ArchiveCaseStatus
import kotlinx.coroutines.delay
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsRoute(onBack: () -> Unit, viewModel: SettingsViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsScreen(
        uiState = uiState,
        onBack = {
            viewModel.onNavigateBack()
            onBack()
        },
        onSetSoundMuted = viewModel::setSoundMuted,
        onToggleSoundMuted = viewModel::toggleSoundMuted,
        onSetMusicMuted = viewModel::setMusicMuted,
        onSetHapticsEnabled = viewModel::setHapticsEnabled,
        onSetCrtEffectsEnabled = viewModel::setCrtEffectsEnabled,
        onSetShowClueOutlinesByDefault = viewModel::setShowClueOutlinesByDefault,
        onTestAudioPing = viewModel::testAudioPing,
        onResetSettingsToDefaults = viewModel::resetSettingsToDefaults,
        onResetAllCaseProgress = viewModel::resetAllCaseProgress,
    )
}

// The rule reads adjectives like "Muted"/"Enabled" in onSetSoundMuted etc. as past-tense verbs.
@Suppress("ParameterNaming")
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onSetSoundMuted: (Boolean) -> Unit = {},
    onToggleSoundMuted: () -> Unit = {},
    onSetMusicMuted: (Boolean) -> Unit = {},
    onSetHapticsEnabled: (Boolean) -> Unit = {},
    onSetCrtEffectsEnabled: (Boolean) -> Unit = {},
    onSetShowClueOutlinesByDefault: (Boolean) -> Unit = {},
    onTestAudioPing: () -> Unit = {},
    onResetSettingsToDefaults: () -> Unit = {},
    onResetAllCaseProgress: () -> Unit = {},
) {
    PlatformBackHandler(enabled = true, onBack = onBack)

    var showPurgeConfirmDialog by rememberSaveable { mutableStateOf(false) }
    var feedbackBannerText by remember { mutableStateOf<String?>(null) }
    var feedbackBannerEpoch by remember { mutableIntStateOf(0) }
    var pendingHapticConfirm by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val settings = uiState.settings

    LaunchedEffect(settings.isHapticsEnabled, pendingHapticConfirm) {
        if (settings.isHapticsEnabled && pendingHapticConfirm) {
            pendingHapticConfirm = false
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
        }
    }

    LaunchedEffect(feedbackBannerEpoch) {
        if (feedbackBannerEpoch > 0) {
            delay(2_600L)
            feedbackBannerText = null
        }
    }

    fun showFeedback(message: String) {
        feedbackBannerText = message
        feedbackBannerEpoch += 1
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(FieldTerminalColors.MatteCharcoal)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .keyboardShortcutHost(groups = SettingsShortcutGroups) { event ->
                if (event.matches(TerminalShortcuts.ToggleSound)) {
                    onToggleSoundMuted()
                    true
                } else {
                    false
                }
            },
        containerColor = FieldTerminalColors.MatteCharcoal,
        topBar = {
            SettingsTopBar(
                isDefaultSettings = uiState.isDefaultSettings,
                onBack = {
                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                    onBack()
                },
                onRestoreDefaults = {
                    if (!uiState.isDefaultSettings) {
                        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                        onResetSettingsToDefaults()
                        showFeedback("TERMINAL DEFAULTS RESTORED")
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = SettingsContentMaxWidth)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AnimatedVisibility(
                    visible = feedbackBannerText != null,
                    enter = fadeIn(tween(160)),
                    exit = fadeOut(tween(200)),
                ) {
                    feedbackBannerText?.let { message ->
                        Surface(
                            color = FieldTerminalColors.TerminalPanelRaised,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, FieldTerminalColors.NominalPhosphor.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TerminalStatusLed(color = FieldTerminalColors.NominalPhosphor, size = 6.dp)
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = FieldTerminalColors.NominalPhosphor,
                                )
                            }
                        }
                    }
                }

                // 01 // AUDIO DECK
                SettingsSectionHeader(code = "01", title = "AUDIO DECK")
                SettingsPanelCard {
                    SettingsToggleRow(
                        title = "MASTER AUDIO & SFX",
                        description = "Mechanical clicks, Geiger bursts, radar pings & master mute (Ctrl+M).",
                        checked = !settings.isSoundMuted,
                        accentColor = FieldTerminalColors.AmberPhosphor,
                        onCheckedChange = { enabled ->
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onSetSoundMuted(!enabled)
                        },
                    )
                    HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)
                    SettingsToggleRow(
                        title = "AMBIENT SCORE",
                        description = if (settings.isSoundMuted) {
                            "Looping field-terminal synth score — silenced while Master Audio is off."
                        } else {
                            "Looping field-terminal synth soundtrack & bunker room tone."
                        },
                        checked = !settings.isMusicMuted,
                        accentColor = FieldTerminalColors.SkepticalTeal,
                        statusNote = if (settings.isSoundMuted && !settings.isMusicMuted) "SILENCED" else null,
                        dimmed = settings.isSoundMuted,
                        onCheckedChange = { enabled ->
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onSetMusicMuted(!enabled)
                        },
                    )
                    HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "AUDIO DIAGNOSTIC",
                                style = MaterialTheme.typography.labelLarge,
                                color = FieldTerminalColors.AgedManila,
                            )
                            Text(
                                text = if (settings.isSoundMuted) {
                                    "Enable Master Audio to emit a test sonar ping."
                                } else {
                                    "Emit a test radar sonar ping through the audio deck."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = FieldTerminalColors.TerminalTextMuted,
                            )
                        }
                        TerminalChip(
                            text = "TEST PING",
                            contentColor = if (settings.isSoundMuted) {
                                FieldTerminalColors.TerminalTextMuted
                            } else {
                                FieldTerminalColors.SkepticalTeal
                            },
                            containerColor = FieldTerminalColors.MatteCharcoal,
                            borderColor = if (settings.isSoundMuted) {
                                FieldTerminalColors.TerminalBorder
                            } else {
                                FieldTerminalColors.SkepticalTeal.copy(alpha = 0.65f)
                            },
                            onClick = if (settings.isSoundMuted) {
                                null
                            } else {
                                {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onTestAudioPing()
                                }
                            },
                            horizontalPadding = 10.dp,
                        )
                    }
                }

                // 02 // DISPLAY & TACTILE
                SettingsSectionHeader(code = "02", title = "DISPLAY & TACTILE")
                SettingsPanelCard {
                    SettingsToggleRow(
                        title = "CRT SCANLINES & SHADERS",
                        description = "Analog scanline overlays, phosphor glow & oscilloscope vignette.",
                        checked = settings.isCrtEffectsEnabled,
                        accentColor = FieldTerminalColors.NominalPhosphor,
                        onCheckedChange = { enabled ->
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onSetCrtEffectsEnabled(enabled)
                        },
                    )
                    HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)
                    SettingsToggleRow(
                        title = "HAPTIC FEEDBACK",
                        description = "Tactile key clicks, lab calibration locks & declassification pulses.",
                        checked = settings.isHapticsEnabled,
                        accentColor = FieldTerminalColors.AmberPhosphor,
                        onCheckedChange = { enabled ->
                            pendingHapticConfirm = enabled
                            onSetHapticsEnabled(enabled)
                        },
                    )
                }

                // 03 // INVESTIGATION
                SettingsSectionHeader(code = "03", title = "INVESTIGATION")
                SettingsPanelCard {
                    SettingsToggleRow(
                        title = "CLUE OUTLINES BY DEFAULT",
                        description =
                            "Show phosphor clue contours automatically when opening freeze-frame scenes. Can still " +
                                "be toggled anytime in Explore mode.",
                        checked = settings.showClueOutlinesByDefault,
                        accentColor = FieldTerminalColors.SkepticalTeal,
                        onCheckedChange = { enabled ->
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onSetShowClueOutlinesByDefault(enabled)
                        },
                    )
                }

                // 04 // ARCHIVE & SYSTEM
                SettingsSectionHeader(code = "04", title = "ARCHIVE & SYSTEM")
                SettingsPanelCard {
                    // Local archive standing summary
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
                                text = "LOCAL ARCHIVE STORAGE",
                                style = MaterialTheme.typography.labelLarge,
                                color = FieldTerminalColors.AgedManila,
                            )
                            Text(
                                text = "${uiState.declassifiedCount}/${uiState.totalCases} DECLASSIFIED",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uiState.allDeclassified) {
                                    FieldTerminalColors.NominalPhosphor
                                } else {
                                    FieldTerminalColors.AmberPhosphor
                                },
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            val statuses = uiState.caseStatuses.ifEmpty {
                                List(uiState.totalCases.coerceAtLeast(3)) { ArchiveCaseStatus.NEW }
                            }
                            statuses.forEach { status ->
                                val segColor by animateColorAsState(
                                    targetValue = archiveStatusColor(status),
                                    animationSpec = tween(durationMillis = 280),
                                    label = "settingsArchiveSegColor",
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
                            text =
                                "${uiState.activeCount} ACTIVE  •  ${uiState.unopenedCount} UNOPENED  •  AUTO-SAVED " +
                                    "ON DEVICE",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = FieldTerminalColors.TerminalTextMuted,
                        )
                    }

                    HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)

                    // Reset all case progress row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "RESET ALL CASE PROGRESS",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (uiState.hasAnySavedProgress) {
                                    FieldTerminalColors.RedactedCrimson
                                } else {
                                    FieldTerminalColors.TerminalTextMuted
                                },
                            )
                            Text(
                                text = if (uiState.hasAnySavedProgress) {
                                    "Clears collected words, lab scans, solved panels, and turn logs across all cases."
                                } else {
                                    "All case files are currently unopened."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = FieldTerminalColors.TerminalTextMuted,
                            )
                        }
                        TerminalChip(
                            text = "PURGE",
                            contentColor = if (uiState.hasAnySavedProgress) {
                                FieldTerminalColors.RedactedCrimson
                            } else {
                                FieldTerminalColors.TerminalTextMuted
                            },
                            containerColor = if (uiState.hasAnySavedProgress) {
                                FieldTerminalColors.RedactedCrimson.copy(alpha = 0.12f)
                            } else {
                                FieldTerminalColors.MatteCharcoal
                            },
                            borderColor = if (uiState.hasAnySavedProgress) {
                                FieldTerminalColors.RedactedCrimson.copy(alpha = 0.70f)
                            } else {
                                FieldTerminalColors.TerminalBorder
                            },
                            onClick = if (uiState.hasAnySavedProgress) {
                                {
                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    showPurgeConfirmDialog = true
                                }
                            } else {
                                null
                            },
                            horizontalPadding = 12.dp,
                        )
                    }

                    HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)

                    // Restore default settings row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "RESTORE TERMINAL DEFAULTS",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (uiState.isDefaultSettings) {
                                    FieldTerminalColors.TerminalTextMuted
                                } else {
                                    FieldTerminalColors.AgedManila
                                },
                            )
                            Text(
                                text =
                                    "Resets audio, CRT display, haptics, and investigation toggles without touching " +
                                        "saved cases.",
                                style = MaterialTheme.typography.bodySmall,
                                color = FieldTerminalColors.TerminalTextMuted,
                            )
                        }
                        TerminalChip(
                            text = "RESET",
                            contentColor = if (uiState.isDefaultSettings) {
                                FieldTerminalColors.TerminalTextMuted
                            } else {
                                FieldTerminalColors.AmberPhosphor
                            },
                            containerColor = FieldTerminalColors.MatteCharcoal,
                            borderColor = if (uiState.isDefaultSettings) {
                                FieldTerminalColors.TerminalBorder
                            } else {
                                FieldTerminalColors.AmberPhosphor.copy(alpha = 0.65f)
                            },
                            onClick = if (uiState.isDefaultSettings) {
                                null
                            } else {
                                {
                                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                    onResetSettingsToDefaults()
                                    showFeedback("TERMINAL DEFAULTS RESTORED")
                                }
                            },
                            horizontalPadding = 12.dp,
                        )
                    }
                }

                // Footer telemetry readout
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "UFO DOSSIER • UAP FIELD TERMINAL REV 4.0",
                        style = MaterialTheme.typography.labelSmall,
                        color = FieldTerminalColors.AgedManila.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "100% OFFLINE • ZERO TIMERS • CLEARANCE UMBRAL",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = FieldTerminalColors.TerminalTextMuted.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }

    if (showPurgeConfirmDialog) {
        PurgeArchiveConfirmDialog(
            activeCount = uiState.activeCount,
            declassifiedCount = uiState.declassifiedCount,
            onDismiss = { showPurgeConfirmDialog = false },
            onConfirmPurge = {
                showPurgeConfirmDialog = false
                haptic.performHapticFeedback(HapticFeedbackType.Reject)
                onResetAllCaseProgress()
                showFeedback("LOCAL ARCHIVE PURGED — ALL CASES RESET")
            },
        )
    }
}

private val SettingsContentMaxWidth = 680.dp

private val SettingsShortcutGroups = listOf(
    TerminalShortcutGroup("General", listOf(TerminalShortcuts.ToggleSound)),
)

@FormFactorPreviews
@Composable
fun SettingsScreenPreview() {
    FieldTerminalTheme {
        SettingsScreen(
            uiState = SettingsUiState(
                settings = TerminalSettings(
                    isSoundMuted = false,
                    isMusicMuted = false,
                    isHapticsEnabled = true,
                    isCrtEffectsEnabled = true,
                    showClueOutlinesByDefault = true,
                ),
                totalCases = 3,
                declassifiedCount = 1,
                activeCount = 1,
                caseStatuses = listOf(
                    ArchiveCaseStatus.DECLASSIFIED,
                    ArchiveCaseStatus.IN_PROGRESS,
                    ArchiveCaseStatus.NEW,
                ),
            ),
            onBack = {},
        )
    }
}

// Not a screenshot reference: a player who has changed settings, so RESTORE DEFAULTS is live.
@Preview(name = "Settings Non-default", widthDp = 412, heightDp = 892)
@Composable
fun SettingsNonDefaultPreview() {
    FieldTerminalTheme {
        SettingsScreen(
            uiState = SettingsUiState(
                settings = TerminalSettings(
                    isSoundMuted = true,
                    isMusicMuted = true,
                    isHapticsEnabled = false,
                    isCrtEffectsEnabled = false,
                    showClueOutlinesByDefault = false,
                ),
                totalCases = 3,
                declassifiedCount = 1,
                activeCount = 1,
                caseStatuses = listOf(
                    ArchiveCaseStatus.DECLASSIFIED,
                    ArchiveCaseStatus.IN_PROGRESS,
                    ArchiveCaseStatus.NEW,
                ),
            ),
            onBack = {},
        )
    }
}
