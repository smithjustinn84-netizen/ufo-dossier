@file:Suppress("MatchingDeclarationName")

package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.tactilePressScale
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors

/**
 * Tier-3 sub-navigation tab data for Explore Scene Tabs, Deduce Panel Tabs, and Case Notes Tabs.
 */
internal data class TerminalUnderlineTabItem(
    val id: String,
    val label: String,
    val statusText: String? = null,
    val statusColor: Color? = null,
    val isSelected: Boolean,
    val isComplete: Boolean = false,
)

/**
 * Shared Tier-3 underline sub-tab bar: quiet `TerminalPanel` background with a crisp 2dp bottom
 * accent bar under the active tab so sub-navigation never visually fights the primary stage.
 */
@Composable
internal fun TerminalUnderlineTabRow(
    items: List<TerminalUnderlineTabItem>,
    onSelect: (id: String) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = FieldTerminalColors.TerminalPanel,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(containerColor),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                val interactionSource = remember(item.id) { MutableInteractionSource() }
                val activeAccent = when {
                    item.isSelected && item.isComplete -> FieldTerminalColors.NominalPhosphor
                    item.isSelected -> FieldTerminalColors.AmberPhosphor
                    else -> Color.Transparent
                }
                val labelColor by animateColorAsState(
                    targetValue = when {
                        item.isSelected && item.isComplete -> FieldTerminalColors.NominalPhosphor
                        item.isSelected -> FieldTerminalColors.AmberPhosphor
                        item.isComplete -> FieldTerminalColors.AgedManila
                        else -> FieldTerminalColors.TerminalTextMuted
                    },
                    animationSpec = tween(150),
                    label = "underlineTabLabel",
                )
                val bgTint by animateColorAsState(
                    targetValue = if (item.isSelected) {
                        activeAccent.copy(alpha = 0.08f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = tween(150),
                    label = "underlineTabBg",
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .tactilePressScale(interactionSource, pressedScale = 0.97f)
                        .heightIn(min = 40.dp)
                        .background(bgTint)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Tab,
                        ) { onSelect(item.id) }
                        .semantics { selected = item.isSelected },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = labelColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!item.statusText.isNullOrBlank()) {
                            Text(
                                text = item.statusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = item.statusColor ?: when {
                                    item.isComplete -> FieldTerminalColors.NominalPhosphor
                                    item.isSelected -> FieldTerminalColors.AgedManila.copy(alpha = 0.85f)
                                    else -> FieldTerminalColors.TerminalTextMuted.copy(alpha = 0.8f)
                                },
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(activeAccent),
                    )
                }
            }
        }
        HorizontalDivider(color = FieldTerminalColors.TerminalBorder, thickness = 1.dp)
    }
}
