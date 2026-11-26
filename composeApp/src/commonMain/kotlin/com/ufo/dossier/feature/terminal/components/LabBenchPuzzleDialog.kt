package com.ufo.dossier.feature.terminal.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ufo.dossier.core.audio.TerminalAmbientDuckEffect
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.MiniPuzzleType
import com.ufo.dossier.domain.model.SceneHotspotSpec
import com.ufo.dossier.feature.terminal.components.lab.CipherTumblerPuzzle
import com.ufo.dossier.feature.terminal.components.lab.DifficultyTierBadge
import com.ufo.dossier.feature.terminal.components.lab.FrameScrubberPuzzle
import com.ufo.dossier.feature.terminal.components.lab.OscilloscopeTunerPuzzle
import com.ufo.dossier.feature.terminal.components.lab.RadarTriangulatorPuzzle
import com.ufo.dossier.feature.terminal.components.lab.SignalPatchbayPuzzle
import com.ufo.dossier.feature.terminal.components.lab.SpectrometerPuzzle
import com.ufo.dossier.feature.terminal.components.lab.UvIsotopeScannerPuzzle

/**
 * Integrated Freeze-Frame Lab forensic instrument dialog housing 7 distinct tactile
 * instruments that unlock hidden forensic text & extractable Word Bank tokens for a scene hotspot.
 */
@Composable
internal fun LabBenchPuzzleDialog(
    hotspot: SceneHotspotSpec,
    onCompleted: () -> Unit,
    onDismiss: () -> Unit,
    onTokenTick: () -> Unit,
    onDirectiveTap: () -> Unit,
    onGeigerCue: () -> Unit,
    onErrorCue: () -> Unit = {},
    onLockCue: () -> Unit = onGeigerCue,
) {
    val puzzle = hotspot.benchPuzzle ?: return
    val assetKey = hotspot.artifactAssetKey ?: "artifact_redacted_memo"
    val scrollState = rememberScrollState()

    // Duck ambient underscore slightly while the player focuses on the forensic instrument.
    TerminalAmbientDuckEffect(ducked = true)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 18.dp),
            color = FieldTerminalColors.TerminalPanel,
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(
                1.8.dp,
                if (puzzle.difficulty >= 2) FieldTerminalColors.RedactedCrimson else FieldTerminalColors.AmberPhosphor,
            ),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(scrollState)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "LAB // ${puzzle.type.shortLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = FieldTerminalColors.AmberPhosphor,
                            )
                            DifficultyTierBadge(difficulty = puzzle.difficulty)
                        }
                        Text(
                            text = hotspot.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = FieldTerminalColors.AgedManila,
                        )
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(3.dp),
                        border = BorderStroke(1.dp, FieldTerminalColors.TerminalBorder),
                    ) {
                        Text(
                            text = "CLOSE",
                            style = MaterialTheme.typography.labelSmall,
                            color = FieldTerminalColors.TerminalTextMuted,
                        )
                    }
                }

                Text(
                    text = puzzle.type.instruction,
                    style = MaterialTheme.typography.bodySmall,
                    color = FieldTerminalColors.TerminalTextMuted,
                )

                HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)

                when (puzzle.type) {
                    MiniPuzzleType.OSCILLOSCOPE -> OscilloscopeTunerPuzzle(
                        id = hotspot.id,
                        puzzle = puzzle,
                        onSolved = onCompleted,
                        onTokenTick = onTokenTick,
                        onGeigerCue = onLockCue,
                    )
                    MiniPuzzleType.UV_SCANNER -> UvIsotopeScannerPuzzle(
                        id = hotspot.id,
                        title = hotspot.label,
                        assetKey = assetKey,
                        puzzle = puzzle,
                        onSolved = onCompleted,
                        onTokenTick = onTokenTick,
                        onGeigerCue = onGeigerCue,
                        onErrorCue = onErrorCue,
                    )
                    MiniPuzzleType.CIPHER_TUMBLER -> CipherTumblerPuzzle(
                        id = hotspot.id,
                        puzzle = puzzle,
                        onSolved = onCompleted,
                        onDirectiveTap = onDirectiveTap,
                        onErrorCue = onErrorCue,
                    )
                    MiniPuzzleType.FRAME_SCRUBBER -> FrameScrubberPuzzle(
                        id = hotspot.id,
                        title = hotspot.label,
                        assetKey = assetKey,
                        puzzle = puzzle,
                        onSolved = onCompleted,
                        onTokenTick = onTokenTick,
                    )
                    MiniPuzzleType.SPECTROMETER -> SpectrometerPuzzle(
                        id = hotspot.id,
                        puzzle = puzzle,
                        onSolved = onCompleted,
                        onTokenTick = onTokenTick,
                        onGeigerCue = onLockCue,
                    )
                    MiniPuzzleType.RADAR_TRIANGULATOR -> RadarTriangulatorPuzzle(
                        id = hotspot.id,
                        puzzle = puzzle,
                        onSolved = onCompleted,
                        onTokenTick = onTokenTick,
                        onGeigerCue = onLockCue,
                        onErrorCue = onErrorCue,
                    )
                    MiniPuzzleType.SIGNAL_PATCHBAY -> SignalPatchbayPuzzle(
                        id = hotspot.id,
                        puzzle = puzzle,
                        onSolved = onCompleted,
                        onDirectiveTap = onDirectiveTap,
                        onGeigerCue = onLockCue,
                        onErrorCue = onErrorCue,
                    )
                }
            }
        }
    }
}
