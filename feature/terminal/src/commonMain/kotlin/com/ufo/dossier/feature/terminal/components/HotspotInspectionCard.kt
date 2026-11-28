package com.ufo.dossier.feature.terminal.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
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
import com.ufo.dossier.core.designsystem.components.TerminalChip
import com.ufo.dossier.core.designsystem.components.rememberPopScale
import com.ufo.dossier.core.designsystem.components.tactilePressScale
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.HotspotKind
import com.ufo.dossier.domain.model.SceneHotspotSpec
import com.ufo.dossier.domain.model.SceneTableauSpec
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
    nextStop: Pair<SceneTableauSpec, SceneHotspotSpec>?,
    onGoToNextStop: (SceneTableauSpec, SceneHotspotSpec) -> Unit,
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

                val hasUncollectedSceneMark = hotspot.wordMarks.any { it.wordId in uncollectedIds }
                if (uncollectedIds.size > 1 || hasUncollectedSceneMark) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (hasUncollectedSceneMark) {
                                "COLLECT BELOW OR ZOOM & TAP IN SCENE"
                            } else {
                                "WORD BANK PICKUPS"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = mutedInk,
                            modifier = Modifier.weight(1f),
                        )
                        if (uncollectedIds.size > 1) {
                            TerminalChip(
                                text = "COLLECT ALL +${uncollectedIds.size}",
                                contentColor = FieldTerminalColors.MatteCharcoal,
                                containerColor = FieldTerminalColors.AmberPhosphor,
                                borderColor = FieldTerminalColors.AmberPhosphor,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                    onExtractWords(uncollectedIds)
                                },
                                minHeight = 32.dp,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    extractableTokens.forEach { token ->
                        val isCollected = token.id in caseState.collectedWordIds
                        val catAccent = wordCategoryColor(token.category)
                        val collectedInk = if (isPaperCard) {
                            FieldTerminalColors.SolvedInk
                        } else {
                            FieldTerminalColors.NominalPhosphor
                        }
                        val chipInteraction = remember(token.id) { MutableInteractionSource() }
                        val wasCollected = remember(token.id) { BooleanArray(1) { isCollected } }
                        var collectPopEpoch by remember(token.id) { mutableIntStateOf(0) }
                        SideEffect {
                            if (isCollected && !wasCollected[0]) {
                                collectPopEpoch++
                            }
                            wasCollected[0] = isCollected
                        }
                        val popScaleState = rememberPopScale(triggerKey = collectPopEpoch, peakScale = 1.13f)
                        val chipBg by animateColorAsState(
                            targetValue = when {
                                isCollected && isPaperCard -> FieldTerminalColors.SolvedPaper
                                isCollected -> Color(0xFF132A1C)
                                isPaperCard -> FieldTerminalColors.DossierInk
                                else -> FieldTerminalColors.MatteCharcoal
                            },
                            animationSpec = tween(180),
                            label = "wordChipBg",
                        )
                        val chipBorder by animateColorAsState(
                            targetValue = if (isCollected) {
                                collectedInk.copy(alpha = 0.65f)
                            } else {
                                catAccent.copy(alpha = 0.85f)
                            },
                            animationSpec = tween(180),
                            label = "wordChipBorder",
                        )
                        Row(
                            modifier = Modifier
                                .graphicsLayer {
                                    val s = popScaleState.value
                                    scaleX = s
                                    scaleY = s
                                }
                                .tactilePressScale(chipInteraction, pressedScale = 0.93f)
                                .heightIn(min = 36.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(chipBg)
                                .border(1.dp, chipBorder, RoundedCornerShape(3.dp))
                                .clickable(
                                    interactionSource = chipInteraction,
                                    indication = null,
                                    enabled = !isCollected,
                                    role = Role.Button,
                                ) {
                                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                    onExtractWords(listOf(token.id))
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isCollected) collectedInk else catAccent),
                            )
                            Text(
                                text = token.category.shortTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isCollected) collectedInk else catAccent,
                            )
                            Text(
                                text = if (isCollected) "${token.text} ✓" else "+ ${token.text}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isCollected) collectedInk else FieldTerminalColors.AgedManila,
                            )
                        }
                    }
                }
            }

            // Once this clue has nothing left to give, hand the player their next move instead
            // of sending them back up to hunt for an unvisited pin.
            if (isWordsUnlocked && uncollectedIds.isEmpty()) {
                val goesToDeduce = nextStop == null
                val (nextScene, nextSpot) = nextStop ?: (null to null)
                val label = when {
                    nextSpot == null -> "ALL CLUES FOUND — START DEDUCING ›"

                    nextScene?.id != caseState.activeSceneId ->
                        "NEXT SCENE: ${nextScene?.shortTabLabel} ›"

                    else -> "NEXT CLUE: ${nextSpot.label} ›"
                }
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        if (nextScene != null && nextSpot != null) {
                            onGoToNextStop(
                                nextScene,
                                nextSpot,
                            )
                        } else {
                            onJumpToDeduce()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp),
                    shape = RoundedCornerShape(3.dp),
                    colors = if (goesToDeduce) {
                        ButtonDefaults.buttonColors(
                            containerColor = FieldTerminalColors.AmberPhosphor,
                            contentColor = FieldTerminalColors.MatteCharcoal,
                        )
                    } else if (isPaperCard) {
                        ButtonDefaults.buttonColors(
                            containerColor = FieldTerminalColors.DossierInk,
                            contentColor = FieldTerminalColors.AmberPhosphor,
                        )
                    } else {
                        ButtonDefaults.buttonColors(
                            containerColor = FieldTerminalColors.TerminalPanelRaised,
                            contentColor = FieldTerminalColors.AmberPhosphor,
                        )
                    },
                ) {
                    Text(
                        text = label,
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
