package com.ufo.dossier.feature.terminal.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.SceneHotspotSpec
import kotlin.math.roundToInt

/**
 * Words lettered in the art itself, framed in Loupe mode so they can be tapped straight off the
 * picture. Each frame tracks the live zoom through [transform] at layout time, not composition.
 */
@Composable
internal fun WordMarkOverlay(
    scenario: CaseScenario,
    caseState: CaseState,
    hotspot: SceneHotspotSpec,
    transform: () -> ViewportTransform,
    onExtractWord: (wordId: String) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val padPx = with(LocalDensity.current) { 4.dp.toPx() }
    val marksLive = hotspot.isWordsUnlocked(caseState) && !caseState.caseClosed
    hotspot.wordMarks.forEach { mark ->
        val isCollected = mark.wordId in caseState.collectedWordIds
        val tint = if (isCollected) FieldTerminalColors.NominalPhosphor else FieldTerminalColors.AmberPhosphor
        Box(
            modifier = Modifier
                .testTag(TerminalTestTags.wordMark(mark.wordId))
                .layout { measurable, _ ->
                    val viewport = transform()
                    val topLeft = viewport.imageToViewport(mark.x, mark.y)
                    val bottomRight = viewport.imageToViewport(mark.x + mark.width, mark.y + mark.height)
                    val markW = (bottomRight.x - topLeft.x + padPx * 2).roundToInt().coerceAtLeast(0)
                    val markH = (bottomRight.y - topLeft.y + padPx * 2).roundToInt().coerceAtLeast(0)
                    val placeable = measurable.measure(Constraints.fixed(markW, markH))
                    layout(markW, markH) {
                        placeable.place((topLeft.x - padPx).roundToInt(), (topLeft.y - padPx).roundToInt())
                    }
                }
                .clip(RoundedCornerShape(3.dp))
                .background(tint.copy(alpha = if (isCollected) 0.05f else 0.09f))
                .border(
                    width = if (isCollected) 1.dp else 1.4.dp,
                    color = tint.copy(alpha = if (isCollected) 0.65f else 0.92f),
                    shape = RoundedCornerShape(3.dp),
                )
                .clickable(
                    enabled = marksLive && !isCollected,
                    role = Role.Button,
                    onClickLabel = scenario.wordById(mark.wordId)?.text,
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    onExtractWord(mark.wordId)
                },
        )
    }
}
