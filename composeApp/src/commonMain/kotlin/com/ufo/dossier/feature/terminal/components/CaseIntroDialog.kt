package com.ufo.dossier.feature.terminal.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ufo.dossier.core.assets.DossierAssetRegistry
import com.ufo.dossier.core.designsystem.components.CrtScanlineOverlay
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource

private const val CHARS_PER_STEP = 3
private const val STEP_DELAY_MS = 24L

/** Play a typing tick on every Nth step, so the teletype sound stays a texture, not a buzz. */
private const val STEPS_PER_TICK = 6

/**
 * Opening transmission for a case, shown once before the first freeze-frame: the case's lead
 * scene, its title, and a few in-world paragraphs typed out teletype-style.
 *
 * Tapping the text finishes the typing; the button works from the first frame, so the player is
 * never made to wait. Back or an outside tap also starts the case.
 */
@Composable
internal fun CaseIntroDialog(
    scenario: CaseScenario,
    onBegin: () -> Unit,
    onTypeChunk: (String) -> Unit = {},
    skipTyping: Boolean = false,
) {
    val fullText = remember(scenario.id) { scenario.introduction.joinToString("\n\n") }
    var revealed by rememberSaveable(scenario.id) {
        mutableIntStateOf(if (skipTyping) fullText.length else 0)
    }

    val currentOnTypeChunk by rememberUpdatedState(onTypeChunk)
    LaunchedEffect(scenario.id) {
        var step = 0
        while (revealed < fullText.length) {
            delay(STEP_DELAY_MS)
            val next = (revealed + CHARS_PER_STEP).coerceAtMost(fullText.length)
            if (step % STEPS_PER_TICK == 0) currentOnTypeChunk(fullText.substring(revealed, next))
            revealed = next
            step++
        }
    }

    // The whole text is laid out from the start and the unrevealed tail is transparent, so the
    // dialog never grows or reflows while it types.
    val typedText = remember(fullText, revealed) {
        buildAnnotatedString {
            append(fullText.substring(0, revealed))
            withStyle(SpanStyle(color = Color.Transparent)) {
                append(fullText.substring(revealed))
            }
        }
    }

    Dialog(
        onDismissRequest = onBegin,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .padding(horizontal = 14.dp, vertical = 18.dp),
            color = FieldTerminalColors.TerminalPanel,
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(1.5.dp, FieldTerminalColors.AmberPhosphor),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                IntroHeader(scenario)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = revealed < fullText.length,
                            onClickLabel = "Show full text",
                        ) { revealed = fullText.length }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = typedText,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = FieldTerminalColors.TerminalText,
                        // Screen readers get the whole transmission at once, not a moving target.
                        modifier = Modifier.semantics { contentDescription = fullText },
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                        .heightIn(min = 52.dp)
                        .background(FieldTerminalColors.AmberPhosphor, RoundedCornerShape(4.dp))
                        .clickable(role = Role.Button, onClick = onBegin),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "BEGIN INVESTIGATION",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp,
                        ),
                        color = FieldTerminalColors.MatteCharcoal,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/** Same lead image and title treatment as the case's archive card, so the two read as one file. */
@Composable
private fun IntroHeader(scenario: CaseScenario) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp),
    ) {
        Image(
            painter = painterResource(DossierAssetRegistry.resolveScene(scenario.initialSceneAssetKey)),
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
                            Color(0x33121413),
                            Color(0x55121413),
                            FieldTerminalColors.TerminalPanel,
                        ),
                    ),
                ),
        )
        CrtScanlineOverlay(modifier = Modifier.matchParentSize(), lineAlpha = 0.06f)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 16.dp, vertical = 10.dp),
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
                color = FieldTerminalColors.TerminalTextMuted,
            )
        }
    }
}

@Preview
@Composable
private fun CaseIntroDialogPreview() {
    val catalog = remember { CuratedScenarioCatalog() }
    FieldTerminalTheme {
        CaseIntroDialog(scenario = catalog.all.first(), onBegin = {}, skipTyping = true)
    }
}
