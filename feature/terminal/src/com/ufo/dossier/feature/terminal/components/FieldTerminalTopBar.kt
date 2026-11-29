package com.ufo.dossier.feature.terminal.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.components.TerminalBackIcon
import com.ufo.dossier.core.designsystem.components.TerminalIconButton
import com.ufo.dossier.core.designsystem.components.TerminalManualIcon
import com.ufo.dossier.core.designsystem.components.TerminalNotesIcon
import com.ufo.dossier.core.designsystem.components.TerminalSettingsIcon
import com.ufo.dossier.core.designsystem.components.TerminalSoundIcon
import com.ufo.dossier.core.designsystem.components.TerminalStatusLed
import com.ufo.dossier.core.designsystem.components.TerminalTooltip
import com.ufo.dossier.core.designsystem.components.soundTooltip
import com.ufo.dossier.core.designsystem.components.tactilePressScale
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.feature.terminal.components.FieldTerminalTopBar

/**
 * Tier-4 slim investigation top bar: compact ghost back button, untruncated case title +
 * code/date, and lightweight vector utility controls (Sound, Field Manual, plus Notes on
 * expanded two-pane layouts where the bottom command dock is not shown).
 */
@Composable
internal fun FieldTerminalTopBar(
    scenario: CaseScenario,
    caseState: CaseState,
    isSoundMuted: Boolean,
    onBackToArchive: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenFieldLog: () -> Unit,
    onOpenManual: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    showNotesAction: Boolean = false,
) {
    val notesCount = caseState.inspectedHotspotIds.size
    val backInteraction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(FieldTerminalColors.TerminalPanel),
    ) {
        CrtScanlineOverlay(
            modifier = Modifier.matchParentSize(),
            lineAlpha = 0.045f,
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 46.dp)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TerminalTooltip(text = "Back to Case Archive") {
                    Row(
                        modifier = Modifier
                            .tactilePressScale(backInteraction, pressedScale = 0.94f)
                            .heightIn(min = 36.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .clickable(
                                interactionSource = backInteraction,
                                indication = null,
                                role = Role.Button,
                                onClick = onBackToArchive,
                            )
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .semantics { contentDescription = "Back to Case Archive" },
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TerminalBackIcon(
                            tint = FieldTerminalColors.AgedManila,
                            size = 14.dp,
                        )
                        Text(
                            text = "FILES",
                            style = MaterialTheme.typography.labelMedium,
                            color = FieldTerminalColors.AgedManila,
                            maxLines = 1,
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    val shortTitle = scenario.title.substringAfter(": ", scenario.title).uppercase()
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TerminalStatusLed(
                            color = if (caseState.caseClosed) {
                                FieldTerminalColors.NominalPhosphor
                            } else {
                                FieldTerminalColors.AmberPhosphor
                            },
                            size = 6.dp,
                        )
                        Text(
                            text = shortTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = FieldTerminalColors.AmberPhosphor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = if (caseState.caseClosed) {
                            "${scenario.caseCode} • DECLASSIFIED ${caseState.finalRank?.grade ?: "B"}-RANK"
                        } else {
                            "${scenario.caseCode} • ${scenario.dateLabel}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (caseState.caseClosed) {
                            FieldTerminalColors.NominalPhosphor
                        } else {
                            FieldTerminalColors.TerminalTextMuted
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (showNotesAction) {
                    val notesInteraction = remember { MutableInteractionSource() }
                    TerminalTooltip(text = "Case notes: examined clues and timeline") {
                        Row(
                            modifier = Modifier
                                .tactilePressScale(notesInteraction, pressedScale = 0.94f)
                                .heightIn(min = 36.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(FieldTerminalColors.MatteCharcoal)
                                .border(1.dp, FieldTerminalColors.TerminalBorder, RoundedCornerShape(4.dp))
                                .clickable(
                                    interactionSource = notesInteraction,
                                    indication = null,
                                    role = Role.Button,
                                    onClick = onOpenFieldLog,
                                )
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TerminalNotesIcon(
                                tint = FieldTerminalColors.AgedManila,
                                size = 15.dp,
                            )
                            Text(
                                text = if (notesCount > 0) "NOTES $notesCount" else "NOTES",
                                style = MaterialTheme.typography.labelSmall,
                                color = FieldTerminalColors.AgedManila,
                                maxLines = 1,
                            )
                        }
                    }
                }

                TerminalIconButton(
                    contentDescription = if (isSoundMuted) "Unmute sound effects" else "Mute sound effects",
                    onClick = onToggleMute,
                    tooltip = soundTooltip(isSoundMuted),
                ) {
                    TerminalSoundIcon(
                        isMuted = isSoundMuted,
                        tint = if (isSoundMuted) {
                            FieldTerminalColors.TerminalTextMuted
                        } else {
                            FieldTerminalColors.AgedManila
                        },
                        size = 18.dp,
                    )
                }

                TerminalIconButton(
                    contentDescription = "Open Field Manual",
                    onClick = onOpenManual,
                    tooltip = "Open field manual",
                ) {
                    TerminalManualIcon(
                        tint = FieldTerminalColors.AmberPhosphor,
                        size = 18.dp,
                    )
                }

                TerminalIconButton(
                    contentDescription = "Open Terminal Settings",
                    onClick = onOpenSettings,
                    tooltip = "Terminal settings",
                ) {
                    TerminalSettingsIcon(
                        tint = FieldTerminalColors.AgedManila,
                        size = 18.dp,
                    )
                }
            }
            HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)
        }
    }
}
