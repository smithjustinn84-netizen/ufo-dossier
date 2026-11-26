package com.ufo.dossier.feature.archive.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.assets.DossierAssetRegistry
import com.ufo.dossier.core.designsystem.components.RubberStampBadge
import com.ufo.dossier.core.designsystem.components.TerminalStatusLed
import com.ufo.dossier.core.designsystem.components.tactilePressScale
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import org.jetbrains.compose.resources.painterResource

/**
 * Where a case stands for the player. Drives grouping on the archive and the card's colour:
 * amber = active, green = declassified (same rule as the terminal), neutral = untouched.
 */
enum class ArchiveCaseStatus {
    IN_PROGRESS,
    NEW,
    DECLASSIFIED,
}

fun archiveStatusOf(savedState: CaseState?): ArchiveCaseStatus = when {
    savedState == null -> ArchiveCaseStatus.NEW
    savedState.caseClosed -> ArchiveCaseStatus.DECLASSIFIED
    savedState.collectedWordIds.isNotEmpty() ||
        savedState.inspectedHotspotIds.isNotEmpty() ||
        savedState.solvedPanelIds.isNotEmpty() -> ArchiveCaseStatus.IN_PROGRESS
    else -> ArchiveCaseStatus.NEW
}

internal fun archiveStatusColor(status: ArchiveCaseStatus): Color = when (status) {
    ArchiveCaseStatus.IN_PROGRESS -> FieldTerminalColors.AmberPhosphor
    ArchiveCaseStatus.NEW -> FieldTerminalColors.TerminalBorder
    ArchiveCaseStatus.DECLASSIFIED -> FieldTerminalColors.NominalPhosphor
}

/**
 * @param isPrimaryAction true for the cases the player most likely wants next; only those get
 * the filled call-to-action so the screen has one clear place to tap.
 */
@Composable
fun CaseArchiveCard(
    scenario: CaseScenario,
    savedState: CaseState?,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimaryAction: Boolean = false,
) {
    val status = archiveStatusOf(savedState)
    val rank = savedState?.finalRank

    val statusLabel = when (status) {
        ArchiveCaseStatus.IN_PROGRESS -> "IN PROGRESS"
        ArchiveCaseStatus.NEW -> "UNOPENED"
        ArchiveCaseStatus.DECLASSIFIED -> "DECLASSIFIED ✓"
    }
    val statusFg = when (status) {
        ArchiveCaseStatus.IN_PROGRESS -> FieldTerminalColors.AmberPhosphor
        ArchiveCaseStatus.NEW -> FieldTerminalColors.AgedManila
        ArchiveCaseStatus.DECLASSIFIED -> FieldTerminalColors.NominalPhosphor
    }
    val borderColor = when (status) {
        ArchiveCaseStatus.IN_PROGRESS -> FieldTerminalColors.AmberPhosphor
        ArchiveCaseStatus.NEW -> FieldTerminalColors.TerminalBorder
        ArchiveCaseStatus.DECLASSIFIED -> FieldTerminalColors.NominalPhosphor.copy(alpha = 0.55f)
    }
    val actionLabel = when (status) {
        ArchiveCaseStatus.IN_PROGRESS -> "RESUME INVESTIGATION"
        ArchiveCaseStatus.NEW -> "OPEN CASE FILE"
        ArchiveCaseStatus.DECLASSIFIED -> "REVIEW FILE"
    }

    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(4.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .tactilePressScale(interactionSource, pressedScale = 0.975f)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClickLabel = actionLabel.lowercase(),
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                onOpen()
            },
        color = FieldTerminalColors.TerminalPanel,
        shape = shape,
        border = BorderStroke(if (status == ArchiveCaseStatus.IN_PROGRESS) 1.5.dp else 1.dp, borderColor),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 128.dp),
            ) {
                Image(
                    painter = painterResource(DossierAssetRegistry.resolveScene(scenario.initialSceneAssetKey)),
                    // Decorative: the title is announced from the text below.
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xB8121413),
                                    Color(0x55121413),
                                    Color(0xEE121413),
                                ),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 128.dp)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Reference data, not state: kept neutral so only the status badge carries colour.
                        Text(
                            text = "CASE ${scenario.caseCode}",
                            style = MaterialTheme.typography.labelSmall,
                            color = FieldTerminalColors.AgedManila,
                            modifier = Modifier
                                .background(Color(0xCC121413), RoundedCornerShape(2.dp))
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                        )
                        when (status) {
                            ArchiveCaseStatus.DECLASSIFIED -> {
                                RubberStampBadge(
                                    text = statusLabel,
                                    tint = statusFg,
                                    containerColor = Color(0xE6121413),
                                    rotationDegrees = -2.5f,
                                    borderWidth = 1.2.dp,
                                    horizontalPadding = 6.dp,
                                    verticalPadding = 3.dp,
                                )
                            }
                            ArchiveCaseStatus.IN_PROGRESS -> {
                                Row(
                                    modifier = Modifier
                                        .background(Color(0xE6121413), RoundedCornerShape(2.dp))
                                        .border(1.dp, statusFg, RoundedCornerShape(2.dp))
                                        .padding(horizontal = 6.dp, vertical = 3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    TerminalStatusLed(color = statusFg, size = 6.dp)
                                    Text(
                                        text = statusLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = statusFg,
                                    )
                                }
                            }
                            ArchiveCaseStatus.NEW -> {
                                Text(
                                    text = statusLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusFg,
                                    modifier = Modifier
                                        .background(Color(0xE6121413), RoundedCornerShape(2.dp))
                                        .border(1.dp, statusFg, RoundedCornerShape(2.dp))
                                        .padding(horizontal = 6.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = scenario.title.uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = FieldTerminalColors.AgedManila,
                        )
                        Text(
                            text = "${scenario.dateLabel} • ${scenario.locationSummary}",
                            style = MaterialTheme.typography.labelSmall,
                            color = FieldTerminalColors.TerminalText,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = scenario.briefingSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = FieldTerminalColors.TerminalText,
                    )
                    Text(
                        text = scenario.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = FieldTerminalColors.TerminalTextMuted,
                    )
                }

                when (status) {
                    ArchiveCaseStatus.IN_PROGRESS -> CaseProgressRow(scenario, savedState ?: scenario.initialState())
                    ArchiveCaseStatus.NEW -> Text(
                        text = "${scenario.scenes.size} SCENES • ${scenario.allHotspots.size} CLUES • " +
                            "${scenario.panels.size} PANELS TO DECLASSIFY",
                        style = MaterialTheme.typography.labelSmall,
                        color = FieldTerminalColors.TerminalTextMuted,
                    )
                    ArchiveCaseStatus.DECLASSIFIED -> Text(
                        text = buildString {
                            append("${rank?.grade ?: "B"}-RANK")
                            rank?.codeName?.let { append(" • $it") }
                            val checks = savedState?.totalSubmissions ?: 0
                            if (checks > 0) append(" • $checks VERIFICATIONS")
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = FieldTerminalColors.NominalPhosphor,
                    )
                }

                CaseActionBar(
                    label = actionLabel,
                    isFilled = isPrimaryAction,
                    tint = if (status == ArchiveCaseStatus.DECLASSIFIED && !isPrimaryAction) {
                        FieldTerminalColors.AgedManila
                    } else {
                        FieldTerminalColors.AmberPhosphor
                    },
                )
            }
        }
    }
}

/** Same three counters the terminal's mode tabs show, so progress reads the same in both places. */
@Composable
private fun CaseProgressRow(scenario: CaseScenario, state: CaseState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ProgressStat(
            label = "CLUES",
            done = scenario.allHotspots.count { scenario.isHotspotComplete(it, state) },
            total = scenario.allHotspots.size,
            modifier = Modifier.weight(1f),
        )
        ProgressStat(
            label = "WORDS",
            done = state.collectedWordIds.size,
            total = scenario.totalExtractableWords,
            modifier = Modifier.weight(1f),
        )
        ProgressStat(
            label = "PANELS",
            done = state.solvedPanelIds.size,
            total = scenario.panels.size,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ProgressStat(
    label: String,
    done: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val isComplete = total > 0 && done >= total
    val tint = if (isComplete) FieldTerminalColors.NominalPhosphor else FieldTerminalColors.AmberPhosphor
    val targetFraction = if (total > 0) (done.toFloat() / total).coerceIn(0f, 1f) else 0f
    val animatedFraction = animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "progressStatFraction",
    )
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = if (isComplete) "$label $done/$total ✓" else "$label $done/$total",
            style = MaterialTheme.typography.labelSmall,
            color = if (done == 0) FieldTerminalColors.TerminalTextMuted else tint,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .drawBehind {
                    val cornerRadius = CornerRadius(2.dp.toPx())
                    drawRoundRect(
                        color = FieldTerminalColors.TerminalBorder,
                        cornerRadius = cornerRadius,
                    )
                    val fraction = animatedFraction.value
                    if (fraction > 0.005f) {
                        drawRoundRect(
                            color = tint,
                            size = Size(width = size.width * fraction, height = size.height),
                            cornerRadius = cornerRadius,
                        )
                    }
                },
        )
    }
}

/**
 * Looks like the button it is: full width and 48dp tall. The whole card handles the tap, so
 * this adds no second click target.
 */
@Composable
private fun CaseActionBar(
    label: String,
    isFilled: Boolean,
    tint: Color,
) {
    val shape = RoundedCornerShape(3.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .background(if (isFilled) tint else Color.Transparent, shape)
            .border(1.dp, if (isFilled) tint else tint.copy(alpha = 0.6f), shape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "$label  ››",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelLarge,
            color = if (isFilled) FieldTerminalColors.MatteCharcoal else tint,
        )
    }
}
