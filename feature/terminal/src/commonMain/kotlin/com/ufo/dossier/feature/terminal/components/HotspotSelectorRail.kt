package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.components.tactilePressScale
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.SceneTableauSpec

/**
 * One chip per clue in [scene], auto-scrolled to the selected one. A tick replaces the number once
 * a clue has nothing left to give.
 */
@Composable
internal fun HotspotSelectorRail(
    scenario: CaseScenario,
    scene: SceneTableauSpec,
    caseState: CaseState,
    selectedHotspotId: String?,
    onSelectHotspot: (hotspotId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val railState = rememberLazyListState()
    val selectedSpotIndex = scene.hotspots.indexOfFirst { it.id == selectedHotspotId }
    LaunchedEffect(scene.id, selectedSpotIndex) {
        if (selectedSpotIndex >= 0) {
            railState.animateScrollToItem(selectedSpotIndex)
        }
    }
    LazyRow(
        state = railState,
        modifier = modifier
            .fillMaxWidth()
            .background(FieldTerminalColors.TerminalPanel),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        itemsIndexed(
            items = scene.hotspots,
            key = { _, spot -> spot.id },
            contentType = { _, _ -> "hotspot_chip" },
        ) { idx, spot ->
            val isSelected = selectedHotspotId == spot.id
            val pinState = hotspotPinState(scenario, spot, caseState)
            val isComplete = pinState == HotspotPinState.COMPLETE
            val accent = outlineAccentColor(pinState)
            val chipInteraction = remember(spot.id) { MutableInteractionSource() }
            val chipBg by animateColorAsState(
                targetValue = if (isSelected) {
                    FieldTerminalColors.TerminalPanelRaised
                } else {
                    FieldTerminalColors.MatteCharcoal
                },
                animationSpec = tween(160),
                label = "hotspotRailBg",
            )
            val chipBorder by animateColorAsState(
                targetValue = when {
                    isSelected -> accent
                    isComplete -> MutedCompleteGreen.copy(alpha = 0.35f)
                    else -> FieldTerminalColors.TerminalBorder
                },
                animationSpec = tween(160),
                label = "hotspotRailBorder",
            )

            Row(
                modifier = Modifier
                    .tactilePressScale(chipInteraction, pressedScale = 0.95f)
                    .heightIn(min = 32.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(chipBg)
                    .border(
                        width = if (isSelected) 1.4.dp else 1.dp,
                        color = chipBorder,
                        shape = RoundedCornerShape(4.dp),
                    )
                    .clickable(
                        interactionSource = chipInteraction,
                        indication = null,
                        role = Role.Tab,
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectHotspot(spot.id)
                    }
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (isComplete) "✓" else "${idx + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                )
                Text(
                    text = spot.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        isSelected -> FieldTerminalColors.AgedManila
                        isComplete -> MutedCompleteGreen
                        else -> FieldTerminalColors.TerminalTextMuted
                    },
                    maxLines = 1,
                )
            }
        }
    }
}
