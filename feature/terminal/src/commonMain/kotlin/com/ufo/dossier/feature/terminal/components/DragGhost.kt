package com.ufo.dossier.feature.terminal.components

import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import kotlin.math.roundToInt

/** Floating, tilted pill that follows the finger while a word chip is dragged onto a blank. */
@Composable
internal fun DragGhost(text: String, offsetInOverlay: () -> Offset, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .testTag(TerminalTestTags.DRAG_GHOST)
            .offset {
                val rel = offsetInOverlay()
                IntOffset(
                    (rel.x - GHOST_FINGER_OFFSET_X).roundToInt().coerceAtLeast(0),
                    (rel.y - GHOST_FINGER_OFFSET_Y).roundToInt().coerceAtLeast(0),
                )
            }
            .graphicsLayer {
                scaleX = 1.08f
                scaleY = 1.08f
                rotationZ = -2.5f
            },
        color = FieldTerminalColors.AmberPhosphor,
        shape = RoundedCornerShape(4.dp),
        shadowElevation = 10.dp,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = FieldTerminalColors.MatteCharcoal,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

// Up and to the left of the finger, so the word stays visible above the blank it's dropped on.
private const val GHOST_FINGER_OFFSET_X = 110f
private const val GHOST_FINGER_OFFSET_Y = 60f
