package com.ufo.dossier.feature.terminal.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.SceneTableauSpec
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** Scene / zoom readout above the stage. Reads [zoomLabel] here so zoom changes recompose only this. */
@Composable
internal fun SceneTelemetryLabel(
    loupeHotspotLabel: String?,
    isManualZoomActive: Boolean,
    scene: SceneTableauSpec,
    zoomLabel: () -> Float,
    modifier: Modifier = Modifier,
) {
    Text(
        text = when {
            loupeHotspotLabel != null -> "LOUPE ${zoomLabel()}× · $loupeHotspotLabel"
            isManualZoomActive -> "ZOOM ${zoomLabel()}× · ${scene.shortTabLabel}"
            else -> scene.title.uppercase()
        },
        style = MaterialTheme.typography.labelSmall,
        color = if (loupeHotspotLabel != null || isManualZoomActive) {
            FieldTerminalColors.AmberPhosphor
        } else {
            FieldTerminalColors.TerminalTextMuted
        },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/**
 * Live cropped optical loupe showing the exact region of the freeze-frame scene image
 * centered on ([focusX], [focusY]). Tapping toggles the main tableau's loupe zoom.
 */
@Composable
internal fun SceneLoupeThumbnail(
    sceneResource: DrawableResource,
    focusX: Float,
    focusY: Float,
    zoomScale: Float,
    contentDescription: String,
    isLoupeActive: Boolean,
    onClick: () -> Unit,
) {
    val painter = painterResource(sceneResource)
    Box(
        modifier = Modifier
            .size(76.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(FieldTerminalColors.MatteCharcoal)
            .border(
                width = if (isLoupeActive) 1.8.dp else 1.2.dp,
                color = if (isLoupeActive) {
                    FieldTerminalColors.AmberPhosphor
                } else {
                    FieldTerminalColors.AmberPhosphorMuted
                },
                shape = RoundedCornerShape(3.dp),
            )
            .semantics { this.contentDescription = contentDescription }
            .clickable(role = Role.Button, onClick = onClick)
            .clipToBounds(),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Draw the full scene painter directly with translation + scale inside clipRect so
            // edge hotspots (e.g. x=0.86) are never pre-clipped to the square box bounds.
            val intrinsic = painter.intrinsicSize
            val imageAspect = if (intrinsic.isSpecified && intrinsic.width > 0f && intrinsic.height > 0f) {
                intrinsic.width / intrinsic.height
            } else {
                16f / 9f
            }
            val boxAspect = if (size.height > 0f) size.width / size.height else 1f
            val baseW: Float
            val baseH: Float
            if (imageAspect >= boxAspect) {
                baseH = size.height
                baseW = baseH * imageAspect
            } else {
                baseW = size.width
                baseH = baseW / imageAspect
            }
            val effectiveZoom = zoomScale.coerceAtLeast(1f)
            val scaledW = baseW * effectiveZoom
            val scaledH = baseH * effectiveZoom
            val left = (size.width / 2f - focusX * scaledW).coerceIn(size.width - scaledW, 0f)
            val top = (size.height / 2f - focusY * scaledH).coerceIn(size.height - scaledH, 0f)

            clipRect {
                with(painter) {
                    translate(left = left, top = top) {
                        draw(size = Size(scaledW, scaledH))
                    }
                }
            }

            val inset = 5.dp.toPx()
            val leg = 9.dp.toPx()
            val strokeW = 1.4.dp.toPx()
            val amber = FieldTerminalColors.AmberPhosphor.copy(alpha = 0.85f)
            drawLine(amber, Offset(inset, inset), Offset(inset + leg, inset), strokeW)
            drawLine(amber, Offset(inset, inset), Offset(inset, inset + leg), strokeW)
            drawLine(amber, Offset(size.width - inset, inset), Offset(size.width - inset - leg, inset), strokeW)
            drawLine(amber, Offset(size.width - inset, inset), Offset(size.width - inset, inset + leg), strokeW)
            drawLine(amber, Offset(inset, size.height - inset), Offset(inset + leg, size.height - inset), strokeW)
            drawLine(amber, Offset(inset, size.height - inset), Offset(inset, size.height - inset - leg), strokeW)
            drawLine(
                amber,
                Offset(size.width - inset, size.height - inset),
                Offset(size.width - inset - leg, size.height - inset),
                strokeW,
            )
            drawLine(
                amber,
                Offset(size.width - inset, size.height - inset),
                Offset(size.width - inset, size.height - inset - leg),
                strokeW,
            )
        }
    }
}
