package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.assets.DossierAssetRegistry
import com.ufo.dossier.core.designsystem.components.RubberStampBadge
import com.ufo.dossier.core.designsystem.components.rememberShakeOffsetPx
import com.ufo.dossier.core.designsystem.shader.manilaPaperGrainBackground
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.DeductionPanelKind
import com.ufo.dossier.domain.model.DeductionPanelSpec
import com.ufo.dossier.domain.model.IdentityCardSpec
import com.ufo.dossier.domain.model.PanelFeedbackStatus
import com.ufo.dossier.domain.model.PanelSegment
import org.jetbrains.compose.resources.painterResource

/**
 * The active redacted dossier sheet: title and stamp, identity cards or prose with blanks, the
 * "Two or Fewer" feedback callout and VERIFY / CLEAR / UNDO. Shakes on a rejected submit and
 * slams its DECLASSIFIED stamp on a fresh solve.
 */
@Composable
internal fun DossierSheet(
    scenario: CaseScenario,
    caseState: CaseState,
    panel: DeductionPanelSpec,
    nextUnsolvedPanel: DeductionPanelSpec?,
    selectedSlotId: String?,
    hoveredSlotId: String?,
    onRegisterSlotBounds: (slotId: String, rect: Rect) -> Unit,
    onClickSlot: (slotId: String) -> Unit,
    clearedSnapshot: Map<String, String>?,
    onSelectPanel: (panelId: String) -> Unit,
    onOpenNotes: () -> Unit,
    onVerify: () -> Unit,
    onClear: () -> Unit,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPanelSolved = caseState.isPanelSolved(panel.id)
    val panelFeedback = caseState.feedbackFor(panel.id)
    val lastSubmissions = remember(panel.id) { IntArray(1) { caseState.totalSubmissions } }
    var rejectShakeEpoch by remember(panel.id) { mutableIntStateOf(0) }
    var justSolved by remember(panel.id) { mutableStateOf(false) }
    SideEffect {
        if (caseState.totalSubmissions > lastSubmissions[0]) {
            when (panelFeedback) {
                PanelFeedbackStatus.WRONG_THREE_PLUS -> rejectShakeEpoch++
                PanelFeedbackStatus.SOLVED -> justSolved = true
                else -> Unit
            }
        }
        lastSubmissions[0] = caseState.totalSubmissions
    }
    val shakeOffsetPxState = rememberShakeOffsetPx(triggerKey = rejectShakeEpoch, amplitudePx = 14f)
    val panelBorder by animateColorAsState(
        targetValue = when (panelFeedback) {
            PanelFeedbackStatus.SOLVED -> FieldTerminalColors.NominalPhosphor
            PanelFeedbackStatus.CLOSE_TWO_OR_FEWER -> FieldTerminalColors.AmberPhosphor
            PanelFeedbackStatus.WRONG_THREE_PLUS -> FieldTerminalColors.RedactedCrimson
            PanelFeedbackStatus.UNCHECKED -> FieldTerminalColors.AgedManilaBorder
        },
        animationSpec = tween(220),
        label = "panelBorderColor",
    )

    val dossierShape = RoundedCornerShape(4.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { translationX = shakeOffsetPxState.value },
        color = FieldTerminalColors.AgedManila,
        contentColor = FieldTerminalColors.DossierInk,
        shape = dossierShape,
        border = BorderStroke(1.8.dp, panelBorder),
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(dossierShape)
                .manilaPaperGrainBackground(baseColor = FieldTerminalColors.AgedManila)
                .padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DossierTitleRow(title = panel.title, feedback = panelFeedback, animateSlam = justSolved)

            Text(
                text = panel.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = FieldTerminalColors.DossierInkMuted,
            )

            HorizontalDivider(color = FieldTerminalColors.AgedManilaBorder, thickness = 1.dp)

            val line: @Composable (segments: List<PanelSegment>) -> Unit = { segments ->
                SegmentFlowLine(
                    segments = segments,
                    scenario = scenario,
                    caseState = caseState,
                    panel = panel,
                    isPanelSolved = isPanelSolved,
                    selectedSlotId = selectedSlotId,
                    hoveredSlotId = hoveredSlotId,
                    onRegisterSlotBounds = onRegisterSlotBounds,
                    onClickSlot = onClickSlot,
                )
            }
            if (panel.kind == DeductionPanelKind.IDENTITIES) {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    panel.identityCards.forEach { card -> IdentityCard(card = card) { line(card.segments) } }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    panel.proseLines.forEach { line(it) }
                }
            }

            // "Two or Fewer" Feedback Callout
            PanelFeedbackCallout(
                feedback = panelFeedback,
                activePanel = panel,
                nextUnsolvedPanel = nextUnsolvedPanel,
                hasConfirmedBlanks = panel.blanks.any { caseState.isSlotLocked(it.id) },
                onSelectPanel = onSelectPanel,
                onOpenNotes = onOpenNotes,
            )

            if (!isPanelSolved) {
                PanelActionRow(
                    scenario = scenario,
                    panel = panel,
                    caseState = caseState,
                    clearedSnapshot = clearedSnapshot,
                    onVerify = onVerify,
                    onClear = { onClear() },
                    onUndo = { onUndo() },
                )
            }
        }
    }
}

@Composable
private fun DossierTitleRow(title: String, feedback: PanelFeedbackStatus, animateSlam: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = FieldTerminalColors.DossierInk,
            modifier = Modifier.weight(1f),
        )
        val (stampText, stampTint) = when (feedback) {
            PanelFeedbackStatus.SOLVED -> "DECLASSIFIED ✓" to FieldTerminalColors.SolvedInk
            PanelFeedbackStatus.CLOSE_TWO_OR_FEWER -> "CLOSE" to FieldTerminalColors.CautionInk
            PanelFeedbackStatus.WRONG_THREE_PLUS -> "REJECTED" to FieldTerminalColors.ClassifiedStamp
            PanelFeedbackStatus.UNCHECKED -> "REDACTED" to FieldTerminalColors.DossierInkMuted
        }
        if (feedback == PanelFeedbackStatus.SOLVED) {
            RubberStampBadge(
                text = stampText,
                tint = stampTint,
                containerColor = FieldTerminalColors.SolvedPaper.copy(alpha = 0.7f),
                rotationDegrees = -3f,
                animateSlam = animateSlam,
                borderWidth = 1.4.dp,
                horizontalPadding = 7.dp,
                verticalPadding = 2.dp,
            )
        } else {
            Text(
                text = stampText,
                style = MaterialTheme.typography.labelSmall,
                color = stampTint,
                modifier = Modifier
                    .border(1.dp, stampTint, RoundedCornerShape(2.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
    }
}

/** Mugshot card on the IDENTITIES panel: portrait, caption, then its line of blanks. */
@Composable
private fun IdentityCard(card: IdentityCardSpec, segments: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFFF3EBDA),
        shape = RoundedCornerShape(3.dp),
        border = BorderStroke(1.dp, FieldTerminalColors.AgedManilaBorder),
    ) {
        Row(
            modifier = Modifier.padding(9.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .background(Color(0xFFD5C8A8), RoundedCornerShape(2.dp))
                    .border(1.2.dp, FieldTerminalColors.DossierInk, RoundedCornerShape(2.dp))
                    .padding(2.dp),
            ) {
                Image(
                    painter = painterResource(DossierAssetRegistry.resolvePortrait(card.portraitAssetKey)),
                    contentDescription = card.caption,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = card.caption,
                    style = MaterialTheme.typography.labelSmall,
                    color = FieldTerminalColors.DossierInkMuted,
                )
                segments()
            }
        }
    }
}
