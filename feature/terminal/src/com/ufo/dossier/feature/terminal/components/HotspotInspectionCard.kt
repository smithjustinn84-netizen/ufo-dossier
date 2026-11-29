package com.ufo.dossier.feature.terminal.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.assets.DossierAssetRegistry
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.HotspotKind
import com.ufo.dossier.domain.model.SceneHotspotSpec
import com.ufo.dossier.domain.model.WordTokenSpec
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HotspotInspectionCard(
    scenario: CaseScenario,
    sceneResource: DrawableResource,
    hotspot: SceneHotspotSpec,
    caseState: CaseState,
    isLoupeZoomed: Boolean,
    onToggleLoupe: () -> Unit,
    onLaunchLabScan: () -> Unit,
    onExtractWords: (wordIds: List<String>) -> Unit,
    allCluesFound: Boolean,
    onJumpToDeduce: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val isWordsUnlocked = hotspot.isWordsUnlocked(caseState)
    val clueText = hotspot.activeClueText(caseState)
    val extractableTokens = hotspot.extractableWordIds.mapNotNull { scenario.wordById(it) }
    val uncollectedIds = extractableTokens.filter { it.id !in caseState.collectedWordIds }.map { it.id }

    val isPaperCard =
        hotspot.kind == HotspotKind.SPEECH || hotspot.kind == HotspotKind.POCKET || hotspot.kind == HotspotKind.NOTE
    val isVisualCard = hotspot.kind == HotspotKind.VISUAL
    val cardBg = if (isPaperCard) FieldTerminalColors.AgedManila else FieldTerminalColors.TerminalPanel
    val primaryInk = if (isPaperCard) FieldTerminalColors.DossierInk else FieldTerminalColors.AgedManila
    val mutedInk = if (isPaperCard) FieldTerminalColors.DossierInkMuted else FieldTerminalColors.TerminalTextMuted
    val solvedInk = if (isPaperCard) FieldTerminalColors.SolvedInk else FieldTerminalColors.NominalPhosphor
    val stripeAccent = when {
        !isWordsUnlocked -> FieldTerminalColors.SkepticalTeal
        uncollectedIds.isEmpty() -> solvedInk
        isPaperCard -> FieldTerminalColors.ClassifiedStamp
        else -> FieldTerminalColors.AmberPhosphor
    }
    val subtleBorder = if (isPaperCard) {
        FieldTerminalColors.AgedManilaBorder
    } else {
        FieldTerminalColors.TerminalBorder
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = cardBg,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, subtleBorder),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    // Left semantic accent stripe without IntrinsicSize.Min so multi-line FlowRows never clip.
                    drawRect(
                        color = stripeAccent,
                        topLeft = Offset.Zero,
                        size = Size(3.5.dp.toPx(), size.height),
                    )
                }
                .padding(start = 15.dp, end = 12.dp, top = 11.dp, bottom = 11.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = hotspot.kind.badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        isPaperCard -> FieldTerminalColors.ClassifiedStamp
                        isVisualCard -> FieldTerminalColors.AmberPhosphor
                        else -> FieldTerminalColors.SkepticalTeal
                    },
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )
                val statusLabel = when {
                    !isWordsUnlocked -> "SCAN REQUIRED"
                    extractableTokens.isEmpty() -> "OBSERVED ✓"
                    uncollectedIds.isEmpty() -> "SAVED ✓"
                    else -> "+${uncollectedIds.size} NEW"
                }
                val statusTint = when {
                    !isWordsUnlocked -> FieldTerminalColors.SkepticalTeal
                    uncollectedIds.isEmpty() -> solvedInk
                    else -> if (isPaperCard) FieldTerminalColors.CautionInk else FieldTerminalColors.AmberPhosphor
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusTint,
                    modifier = Modifier
                        .background(statusTint.copy(alpha = 0.12f), RoundedCornerShape(3.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(11.dp),
                verticalAlignment = Alignment.Top,
            ) {
                val imageRes = when {
                    hotspot.portraitAssetKey != null -> DossierAssetRegistry.resolvePortrait(
                        hotspot.portraitAssetKey,
                    )

                    hotspot.artifactAssetKey != null -> DossierAssetRegistry.resolveArtifact(
                        hotspot.artifactAssetKey,
                    )

                    else -> null
                }
                if (imageRes != null) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .background(
                                if (isPaperCard) Color(0xFFD5C8A8) else FieldTerminalColors.MatteCharcoal,
                                RoundedCornerShape(3.dp),
                            )
                            .border(
                                1.dp,
                                if (isPaperCard) {
                                    FieldTerminalColors.AgedManilaBorder
                                } else {
                                    FieldTerminalColors.TerminalBorder
                                },
                                RoundedCornerShape(3.dp),
                            )
                            .padding(2.dp),
                    ) {
                        Image(
                            painter = painterResource(imageRes),
                            contentDescription = hotspot.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(2.dp)),
                        )
                    }
                } else {
                    // Live cropped optical loupe from the freeze-frame image itself!
                    SceneLoupeThumbnail(
                        sceneResource = sceneResource,
                        focusX = hotspot.xFraction,
                        focusY = hotspot.yFraction,
                        zoomScale = hotspot.zoomScale.coerceAtLeast(2.4f),
                        contentDescription = hotspot.label,
                        isLoupeActive = isLoupeZoomed,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleLoupe()
                        },
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = hotspot.speakerName?.takeIf { it.isNotBlank() } ?: hotspot.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = primaryInk,
                    )
                    val speakerRole = hotspot.speakerRole
                    if (!speakerRole.isNullOrBlank()) {
                        Text(
                            text = speakerRole,
                            style = MaterialTheme.typography.labelSmall,
                            color = mutedInk,
                        )
                    }
                    val currentOnExtractWords by rememberUpdatedState(onExtractWords)
                    val highlightedClueText = remember(
                        clueText,
                        isWordsUnlocked,
                        extractableTokens,
                        caseState.collectedWordIds,
                        isPaperCard,
                    ) {
                        buildHighlightedClueText(
                            rawText = clueText,
                            tokens = if (isWordsUnlocked) extractableTokens else emptyList(),
                            collectedIds = caseState.collectedWordIds,
                            isPaperCard = isPaperCard,
                            onTapWord = { wordId ->
                                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                currentOnExtractWords(listOf(wordId))
                            },
                        )
                    }
                    Text(
                        text = highlightedClueText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = primaryInk,
                    )
                }
            }

            val benchPuzzle = hotspot.benchPuzzle
            if (!isWordsUnlocked && benchPuzzle != null) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        onLaunchLabScan()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FieldTerminalColors.SkepticalTeal,
                        contentColor = FieldTerminalColors.MatteCharcoal,
                    ),
                ) {
                    Text(
                        text = "RUN ${benchPuzzle.type.toolName} ›",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            } else if (extractableTokens.isNotEmpty()) {
                HorizontalDivider(
                    color = subtleBorder.copy(alpha = 0.7f),
                    thickness = 1.dp,
                )
                // Words are found, not handed over: the tally says how many terms this clue holds
                // and whether any are lettered in the scene art, without listing them.
                val found = extractableTokens.size - uncollectedIds.size
                val hiddenInScene = hotspot.wordMarks.count { it.wordId in uncollectedIds }
                Text(
                    text = buildString {
                        append("TERMS FOUND $found/${extractableTokens.size}")
                        when {
                            uncollectedIds.isEmpty() -> append(" ✓")
                            hiddenInScene > 0 -> append(" · $hiddenInScene LETTERED IN SCENE — ZOOM & TAP")
                            else -> append(" · TAP UNDERLINED TERMS")
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (uncollectedIds.isEmpty()) solvedInk else mutedInk,
                    modifier = Modifier.testTag(TerminalTestTags.TERMS_FOUND),
                )
            }

            // Only a finished investigation points onward; finding the next clue is the player's job
            // (the NOTES checklist lists what is left).
            if (allCluesFound) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        onJumpToDeduce()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FieldTerminalColors.AmberPhosphor,
                        contentColor = FieldTerminalColors.MatteCharcoal,
                    ),
                ) {
                    Text(
                        text = "ALL CLUES FOUND — START DEDUCING ›",
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

internal fun buildHighlightedClueText(
    rawText: String,
    tokens: List<WordTokenSpec>,
    collectedIds: List<String>,
    isPaperCard: Boolean,
    onTapWord: (wordId: String) -> Unit,
) = buildAnnotatedString {
    append(rawText)
    val upperRaw = rawText.uppercase()
    tokens.forEach { token ->
        val needle = token.text.uppercase()
        var startIdx = upperRaw.indexOf(needle)
        val isCollected = token.id in collectedIds
        val highlightColor = when {
            isCollected && isPaperCard -> FieldTerminalColors.SolvedInk
            isCollected -> FieldTerminalColors.NominalPhosphor
            isPaperCard -> FieldTerminalColors.ClassifiedStamp
            else -> FieldTerminalColors.AmberPhosphor
        }
        val highlightBg = when {
            isCollected && isPaperCard -> Color(0x552E7D32)
            isCollected -> Color(0x334ADE80)
            isPaperCard -> Color(0x38D97706)
            else -> Color(0x33F59E0B)
        }
        val style = SpanStyle(
            color = highlightColor,
            background = highlightBg,
            fontWeight = FontWeight.Bold,
            textDecoration = if (isCollected) TextDecoration.None else TextDecoration.Underline,
        )
        while (startIdx >= 0) {
            val end = startIdx + needle.length
            if (isCollected) {
                addStyle(style = style, start = startIdx, end = end)
            } else {
                // Golden-Idol style: the highlighted word in the quote is itself the pickup.
                addLink(
                    LinkAnnotation.Clickable(
                        tag = token.id,
                        styles = TextLinkStyles(style = style),
                    ) { onTapWord(token.id) },
                    start = startIdx,
                    end = end,
                )
            }
            startIdx = upperRaw.indexOf(needle, end)
        }
    }
}
