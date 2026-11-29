package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.components.RubberStampBadge
import com.ufo.dossier.core.designsystem.components.TerminalChip
import com.ufo.dossier.core.designsystem.components.TerminalStatusLed
import com.ufo.dossier.core.designsystem.shader.manilaPaperGrainBackground
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme
import com.ufo.dossier.domain.model.CaseRank
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import kotlinx.coroutines.delay

// Ceremony beats: folder lands -> stamp slams -> rank reveals -> stats print.
private const val STAGE_FOLDER = 0
private const val STAGE_STAMP = 1
private const val STAGE_RANK = 2
private const val STAGE_STATS = 3

/**
 * Full-screen payoff shown once when the case flips to closed: a manila folder on CRT glass gets
 * a DECLASSIFIED stamp slam, then the rank badge and investigation stats reveal in sequence.
 * The CTAs are live from the first frame so the player is never held hostage by the animation.
 */
@Composable
internal fun CaseClosedCeremonyDialog(
    scenario: CaseScenario,
    caseState: CaseState,
    onReviewTruthReport: () -> Unit,
    onReturnToArchive: () -> Unit,
    startStage: Int = STAGE_FOLDER,
) {
    val rank = caseState.finalRank ?: CaseRank.B
    val rankTint = when (rank) {
        CaseRank.S -> FieldTerminalColors.NominalPhosphor
        CaseRank.A -> FieldTerminalColors.AmberPhosphor
        CaseRank.B -> FieldTerminalColors.SkepticalTeal
    }
    val haptic = LocalHapticFeedback.current
    var stage by rememberSaveable { mutableIntStateOf(startStage) }

    LaunchedEffect(Unit) {
        if (stage >= STAGE_STATS) return@LaunchedEffect
        delay(350)
        stage = STAGE_STAMP
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        delay(750)
        stage = STAGE_RANK
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        delay(550)
        stage = STAGE_STATS
    }

    val scanHotspotCount = scenario.allHotspots.count { it.requiresScan }

    Dialog(
        // Back / outside tap lands the player on the solved panels, same as the primary CTA.
        onDismissRequest = onReviewTruthReport,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .padding(horizontal = 14.dp, vertical = 18.dp),
            color = FieldTerminalColors.TerminalPanel,
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(1.5.dp, rankTint),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                CrtScanlineOverlay(
                    modifier = Modifier.matchParentSize(),
                    lineAlpha = 0.07f,
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TerminalStatusLed(color = rankTint, size = 6.dp)
                        Text(
                            text = "TRANSMISSION // CASE CLOSED",
                            style = MaterialTheme.typography.labelSmall,
                            color = rankTint,
                        )
                    }

                    ManilaFolder(
                        scenario = scenario,
                        showStamp = stage >= STAGE_STAMP,
                    )

                    RankReveal(
                        rank = rank,
                        tint = rankTint,
                        visible = stage >= STAGE_RANK,
                    )

                    val statsAlpha by animateFloatAsState(
                        targetValue = if (stage >= STAGE_STATS) 1f else 0f,
                        animationSpec = tween(durationMillis = 320),
                        label = "ceremonyStatsAlpha",
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { alpha = statsAlpha },
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CeremonyStat(
                            label = "SUBMISSIONS",
                            value = caseState.totalSubmissions.toString(),
                            tint = rankTint,
                            modifier = Modifier.weight(1f),
                        )
                        CeremonyStat(
                            label = "CLUES",
                            value = "${caseState.inspectedHotspotIds.size}/${scenario.allHotspots.size}",
                            tint = FieldTerminalColors.AmberPhosphor,
                            modifier = Modifier.weight(1f),
                        )
                        CeremonyStat(
                            label = "LAB SCANS",
                            value = "${caseState.scannedHotspotIds.size}/$scanHotspotCount",
                            tint = FieldTerminalColors.SkepticalTeal,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TerminalChip(
                            text = "REVIEW TRUTH REPORT",
                            contentColor = FieldTerminalColors.MatteCharcoal,
                            containerColor = rankTint,
                            borderColor = rankTint,
                            onClick = onReviewTruthReport,
                            minHeight = 44.dp,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        TerminalChip(
                            text = "RETURN TO ARCHIVE",
                            contentColor = FieldTerminalColors.TerminalText,
                            containerColor = FieldTerminalColors.MatteCharcoal,
                            borderColor = FieldTerminalColors.TerminalBorder,
                            onClick = onReturnToArchive,
                            minHeight = 44.dp,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ManilaFolder(scenario: CaseScenario, showStamp: Boolean) {
    // Folder drops onto the glass: starts oversized and settles with a slight tilt.
    val landing = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        landing.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }
    val folderShape = RoundedCornerShape(topEnd = 4.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val t = landing.value
                alpha = t.coerceIn(0f, 1f)
                scaleX = 1.12f - 0.12f * t
                scaleY = 1.12f - 0.12f * t
                rotationZ = -1.2f * t
            },
    ) {
        // Folder tab
        Surface(
            color = FieldTerminalColors.AgedManilaElevated,
            contentColor = FieldTerminalColors.DossierInk,
            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp),
            border = BorderStroke(1.dp, FieldTerminalColors.AgedManilaBorder),
        ) {
            Text(
                text = scenario.caseCode,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = FieldTerminalColors.AgedManila,
            contentColor = FieldTerminalColors.DossierInk,
            shape = folderShape,
            border = BorderStroke(1.5.dp, FieldTerminalColors.AgedManilaBorder),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(folderShape)
                    .manilaPaperGrainBackground(baseColor = FieldTerminalColors.AgedManila)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = scenario.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = FieldTerminalColors.DossierInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${scenario.dateLabel} · ${scenario.locationSummary}",
                    style = MaterialTheme.typography.labelSmall,
                    color = FieldTerminalColors.DossierInkMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                // Fixed-height well so the slam never shifts the layout beneath it.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .background(
                                FieldTerminalColors.CensorBarBlack.copy(alpha = if (showStamp) 0.12f else 0.85f),
                            ),
                    )
                    if (showStamp) {
                        RubberStampBadge(
                            text = "DECLASSIFIED",
                            tint = FieldTerminalColors.SolvedInk,
                            containerColor = FieldTerminalColors.SolvedPaper.copy(alpha = 0.85f),
                            rotationDegrees = -7f,
                            animateSlam = true,
                            style = MaterialTheme.typography.headlineSmall,
                            borderWidth = 2.5.dp,
                            horizontalPadding = 14.dp,
                            verticalPadding = 5.dp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RankReveal(rank: CaseRank, tint: Color, visible: Boolean) {
    val reveal by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "ceremonyRankReveal",
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = reveal.coerceIn(0f, 1f)
                scaleX = 0.82f + 0.18f * reveal
                scaleY = 0.82f + 0.18f * reveal
            },
        color = FieldTerminalColors.MatteCharcoal,
        shape = RoundedCornerShape(3.dp),
        border = BorderStroke(1.5.dp, tint),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "FINAL RATING",
                style = MaterialTheme.typography.labelSmall,
                color = FieldTerminalColors.TerminalTextMuted,
            )
            Text(
                text = "${rank.grade}-RANK",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = tint,
            )
            Text(
                text = rank.codeName,
                style = MaterialTheme.typography.titleSmall,
                color = FieldTerminalColors.TerminalText,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CeremonyStat(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.heightIn(min = 52.dp),
        color = FieldTerminalColors.MatteCharcoal,
        shape = RoundedCornerShape(3.dp),
        border = BorderStroke(1.dp, FieldTerminalColors.TerminalBorder),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = tint,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = FieldTerminalColors.TerminalTextMuted,
                maxLines = 1,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 760)
@Composable
private fun CaseClosedCeremonyDialogPreview() {
    val scenario = remember { CuratedScenarioCatalog().all.first() }
    FieldTerminalTheme {
        CaseClosedCeremonyDialog(
            scenario = scenario,
            caseState = scenario.initialState().copy(
                caseClosed = true,
                finalRank = CaseRank.S,
                totalSubmissions = 3,
                inspectedHotspotIds = scenario.allHotspots.map { it.id }.toSet(),
                scannedHotspotIds = scenario.allHotspots.filter { it.requiresScan }.map { it.id }.toSet(),
            ),
            onReviewTruthReport = {},
            onReturnToArchive = {},
            startStage = STAGE_STATS,
        )
    }
}
