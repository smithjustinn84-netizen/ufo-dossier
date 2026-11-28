package com.ufo.dossier.feature.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.components.TerminalBackIcon
import com.ufo.dossier.core.designsystem.components.TerminalChip
import com.ufo.dossier.core.designsystem.components.TerminalStatusLed
import com.ufo.dossier.core.designsystem.components.TerminalTooltip
import com.ufo.dossier.core.designsystem.components.tactilePressScale
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors

@Composable
internal fun SettingsTopBar(isDefaultSettings: Boolean, onBack: () -> Unit, onRestoreDefaults: () -> Unit) {
    val backInteraction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(FieldTerminalColors.TerminalPanel),
    ) {
        CrtScanlineOverlay(
            modifier = Modifier.matchParentSize(),
            lineAlpha = 0.05f,
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TerminalTooltip(text = "Back") {
                    Row(
                        modifier = Modifier
                            .tactilePressScale(backInteraction, pressedScale = 0.94f)
                            .heightIn(min = 36.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(FieldTerminalColors.TerminalPanelRaised)
                            .border(1.dp, FieldTerminalColors.TerminalBorder, RoundedCornerShape(4.dp))
                            .clickable(
                                interactionSource = backInteraction,
                                indication = null,
                                role = Role.Button,
                                onClick = onBack,
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .semantics { contentDescription = "Back" },
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TerminalBackIcon(
                            tint = FieldTerminalColors.AgedManila,
                            size = 14.dp,
                        )
                        Text(
                            text = "BACK",
                            style = MaterialTheme.typography.labelMedium,
                            color = FieldTerminalColors.AgedManila,
                            maxLines = 1,
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TerminalStatusLed(
                            color = FieldTerminalColors.AmberPhosphor,
                            size = 6.dp,
                        )
                        Text(
                            text = "SYSTEM CONFIG",
                            style = MaterialTheme.typography.titleSmall,
                            color = FieldTerminalColors.AmberPhosphor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = "UAP FIELD TERMINAL • PREFERENCES",
                        style = MaterialTheme.typography.labelSmall,
                        color = FieldTerminalColors.TerminalTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                TerminalChip(
                    text = "DEFAULTS",
                    contentColor = if (isDefaultSettings) {
                        FieldTerminalColors.TerminalTextMuted
                    } else {
                        FieldTerminalColors.AgedManila
                    },
                    containerColor = FieldTerminalColors.MatteCharcoal,
                    borderColor = if (isDefaultSettings) {
                        FieldTerminalColors.TerminalBorder
                    } else {
                        FieldTerminalColors.AmberPhosphor.copy(alpha = 0.60f)
                    },
                    onClick = if (isDefaultSettings) null else onRestoreDefaults,
                    horizontalPadding = 8.dp,
                    tooltip = if (isDefaultSettings) "All settings are at defaults" else "Restore default settings",
                )
            }
            HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)
        }
    }
}

@Composable
internal fun SettingsSectionHeader(code: String, title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { heading() },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "$code // $title",
            style = MaterialTheme.typography.labelMedium,
            color = FieldTerminalColors.AmberPhosphor,
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = FieldTerminalColors.TerminalBorder,
            thickness = 1.dp,
        )
    }
}

@Composable
internal fun SettingsPanelCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = FieldTerminalColors.TerminalPanel,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, FieldTerminalColors.TerminalBorder),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
internal fun SettingsToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    accentColor: Color,
    onCheckedChange: (Boolean) -> Unit,
    statusNote: String? = null,
    dimmed: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 66.dp)
            .toggleable(
                value = checked,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .alpha(if (dimmed) 0.62f else 1f)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = FieldTerminalColors.AgedManila,
                )
                if (statusNote != null) {
                    Text(
                        text = statusNote,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = FieldTerminalColors.TerminalTextMuted,
                        modifier = Modifier
                            .background(FieldTerminalColors.MatteCharcoal, RoundedCornerShape(2.dp))
                            .border(0.8.dp, FieldTerminalColors.TerminalBorder, RoundedCornerShape(2.dp))
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = FieldTerminalColors.TerminalTextMuted,
            )
        }

        TerminalToggleSwitch(
            checked = checked,
            accentColor = accentColor,
        )
    }
}

@Composable
internal fun TerminalToggleSwitch(checked: Boolean, accentColor: Color) {
    val trackWidth = 60.dp
    val trackHeight = 30.dp
    val thumbSize = 22.dp
    val shape = RoundedCornerShape(3.dp)

    val trackBg by animateColorAsState(
        targetValue = if (checked) accentColor.copy(alpha = 0.18f) else FieldTerminalColors.MatteCharcoal,
        animationSpec = tween(160),
        label = "toggleTrackBg",
    )
    val trackBorder by animateColorAsState(
        targetValue = if (checked) accentColor.copy(alpha = 0.85f) else FieldTerminalColors.TerminalBorder,
        animationSpec = tween(160),
        label = "toggleTrackBorder",
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) accentColor else FieldTerminalColors.TerminalTextMuted.copy(alpha = 0.55f),
        animationSpec = tween(160),
        label = "toggleThumbColor",
    )
    val thumbOffsetState = animateDpAsState(
        targetValue = if (checked) trackWidth - thumbSize - 4.dp else 4.dp,
        animationSpec = tween(160),
        label = "toggleThumbOffset",
    )

    Box(
        modifier = Modifier
            .width(trackWidth)
            .height(trackHeight)
            .clip(shape)
            .background(trackBg)
            .border(1.dp, trackBorder, shape),
    ) {
        Text(
            text = if (checked) "ON" else "OFF",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = if (checked) accentColor else FieldTerminalColors.TerminalTextMuted,
            modifier = Modifier
                .align(if (checked) Alignment.CenterStart else Alignment.CenterEnd)
                .padding(horizontal = 7.dp),
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                // Read in the layout phase so the slide animation does not recompose the toggle.
                .offset { IntOffset(thumbOffsetState.value.roundToPx(), 0) }
                .size(thumbSize)
                .background(thumbColor, RoundedCornerShape(2.dp)),
        )
    }
}
