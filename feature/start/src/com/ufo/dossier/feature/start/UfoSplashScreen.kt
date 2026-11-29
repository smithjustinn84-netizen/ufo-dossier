package com.ufo.dossier.feature.start

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ufo.dossier.core.audio.TerminalAudioRouter
import com.ufo.dossier.core.designsystem.components.RubberStampBadge
import com.ufo.dossier.core.designsystem.components.TerminalStatusLed
import com.ufo.dossier.core.designsystem.theme.FieldTerminalColors
import com.ufo.dossier.core.designsystem.theme.FieldTerminalTheme
import com.ufo.dossier.feature.start.components.UfoRadarStageCanvas
import com.ufo.dossier.feature.start.components.UfoTerminalBackdrop
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private val BootDiagnostics = listOf(
    "OPTICS",
    "ARCHIVE",
    "LOCK",
)

@Composable
fun UfoSplashRoute(onSplashFinish: () -> Unit, audioRouter: TerminalAudioRouter = koinInject()) {
    UfoSplashScreen(
        onSplashFinish = onSplashFinish,
        onBootTick = audioRouter::onTokenTick,
        onRadarPing = audioRouter::onRadarPing,
        onSkipTap = audioRouter::onDirectiveTap,
    )
}

@Composable
fun UfoSplashScreen(
    onSplashFinish: () -> Unit,
    modifier: Modifier = Modifier,
    onBootTick: () -> Unit = {},
    onRadarPing: () -> Unit = {},
    onSkipTap: () -> Unit = {},
    previewSettled: Boolean = false,
) {
    var timeSec by remember { mutableFloatStateOf(if (previewSettled) 4.48f else 0f) }
    var hasCompleted by remember { mutableStateOf(false) }
    var bootLinesVisible by remember { mutableIntStateOf(if (previewSettled) BootDiagnostics.size else 0) }
    var showStamp by remember { mutableStateOf(previewSettled) }

    val crtReveal = remember { Animatable(if (previewSettled) 1f else 0f) }
    val ufoEntry = remember { Animatable(if (previewSettled) 1f else 0f) }
    val beamStrength = remember { Animatable(if (previewSettled) 1f else 0f) }
    val lockStrength = remember { Animatable(if (previewSettled) 1f else 0f) }
    val pingProgress = remember { Animatable(1f) }
    val titleReveal = remember { Animatable(if (previewSettled) 1f else 0f) }
    val bootProgress = remember { Animatable(if (previewSettled) 1f else 0f) }

    val currentOnBootTick by rememberUpdatedState(onBootTick)
    val currentOnRadarPing by rememberUpdatedState(onRadarPing)
    val currentOnSplashFinished by rememberUpdatedState(onSplashFinish)
    val currentOnSkipTap by rememberUpdatedState(onSkipTap)

    val isLocked by remember { derivedStateOf { lockStrength.value > 0.7f } }

    fun finishOnce(skipped: Boolean) {
        if (!hasCompleted) {
            hasCompleted = true
            if (skipped) currentOnSkipTap()
            currentOnSplashFinished()
        }
    }

    if (!previewSettled) {
        LaunchedEffect(Unit) {
            // Continuous frame clock for radar sweep, twinkling stars, and craft hover
            launch {
                var startNanos = -1L
                while (true) {
                    withFrameNanos { frameNanos ->
                        if (startNanos < 0L) startNanos = frameNanos
                        timeSec = (frameNanos - startNanos) / 1_000_000_000f
                    }
                }
            }

            // Smooth overall boot progress bar
            launch {
                bootProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 2400, easing = LinearEasing),
                )
            }

            // 1. CRT phosphor warm-up & grid calibration
            currentOnBootTick()
            crtReveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
            )

            // 2. UFO approach glide into center radar scope
            launch {
                ufoEntry.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 920, easing = FastOutSlowInEasing),
                )
            }
            delay(320L)
            bootLinesVisible = 1
            currentOnBootTick()

            // 3. Target lock & volumetric tractor beam activation
            delay(560L)
            currentOnRadarPing()
            launch {
                pingProgress.snapTo(0f)
                pingProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing),
                )
            }
            launch {
                lockStrength.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
            launch {
                beamStrength.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing),
                )
            }
            bootLinesVisible = 2

            // 4. Title & clearance stamp reveal
            delay(320L)
            launch {
                titleReveal.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing),
                )
            }
            delay(220L)
            bootLinesVisible = 3
            showStamp = true
            currentOnBootTick()

            // Hold settled emblem briefly, then advance cleanly to Start Screen
            delay(760L)
            finishOnce(skipped = false)
        }
    }

    val skipInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(FieldTerminalColors.MatteCharcoal)
            .clickable(
                interactionSource = skipInteraction,
                indication = null,
                onClickLabel = "Skip intro",
            ) {
                finishOnce(skipped = true)
            },
    ) {
        UfoTerminalBackdrop(timeSecProvider = { timeSec }, gridAlpha = 0.36f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top terminal telemetry strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = crtReveal.value },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TerminalStatusLed(
                        color = if (isLocked) {
                            FieldTerminalColors.NominalPhosphor
                        } else {
                            FieldTerminalColors.AmberPhosphor
                        },
                        size = 7.dp,
                    )
                    Text(
                        text = "UAP-TERM // BIOS 4.0",
                        style = MaterialTheme.typography.labelSmall,
                        color = FieldTerminalColors.TerminalTextMuted,
                    )
                }
                Text(
                    text = if (isLocked) "LOCK: ACQUIRED" else "SCANNING...",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isLocked) {
                        FieldTerminalColors.NominalPhosphor
                    } else {
                        FieldTerminalColors.AmberPhosphor
                    },
                )
            }

            // Centerpiece animated UFO radar + title lockup
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(276.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    UfoRadarStageCanvas(
                        timeSecProvider = { timeSec },
                        modifier = Modifier.fillMaxSize(),
                        crtRevealProgressProvider = { crtReveal.value },
                        ufoEntryProgressProvider = { ufoEntry.value },
                        beamStrengthProvider = { beamStrength.value },
                        lockStrengthProvider = { lockStrength.value },
                        pingProgressProvider = { pingProgress.value },
                        showHorizon = false,
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = titleReveal.value
                            translationY = (1f - titleReveal.value) * 18f
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (showStamp) {
                        RubberStampBadge(
                            text = "CLEARANCE UMBRAL",
                            tint = FieldTerminalColors.RedactedCrimson,
                            containerColor = Color(0xCC121413),
                            rotationDegrees = -2.2f,
                            animateSlam = !previewSettled,
                        )
                    } else {
                        Spacer(modifier = Modifier.height(22.dp))
                    }

                    Text(
                        text = "UFO DOSSIER",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 32.sp,
                            lineHeight = 36.sp,
                            letterSpacing = 4.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = FieldTerminalColors.AgedManila,
                        textAlign = TextAlign.Center,
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height(1.dp)
                                .background(FieldTerminalColors.AmberPhosphorMuted),
                        )
                        Text(
                            text = "UAP FIELD TERMINAL",
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.4.sp),
                            color = FieldTerminalColors.AmberPhosphor,
                        )
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height(1.dp)
                                .background(FieldTerminalColors.AmberPhosphorMuted),
                        )
                    }
                }
            }

            // Bottom boot diagnostics & progress bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = crtReveal.value },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    BootDiagnostics.forEachIndexed { index, label ->
                        val ready = index < bootLinesVisible
                        Text(
                            text = if (ready) "[OK] $label" else "[..] $label",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = if (ready) {
                                FieldTerminalColors.NominalPhosphor
                            } else {
                                FieldTerminalColors.TerminalTextMuted.copy(alpha = 0.55f)
                            },
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .background(FieldTerminalColors.TerminalPanel, RoundedCornerShape(2.dp))
                        .border(1.dp, FieldTerminalColors.TerminalBorder, RoundedCornerShape(2.dp)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawBehind {
                                val fraction = bootProgress.value.coerceIn(0.02f, 1f)
                                val cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                drawRoundRect(
                                    color = FieldTerminalColors.AmberPhosphor,
                                    size = Size(size.width * fraction, size.height),
                                    cornerRadius = cornerRadius,
                                )
                            },
                    )
                }

                Text(
                    text = "SECTOR 37.24°N 115.79°W  •  TAP TO SKIP ›",
                    style = MaterialTheme.typography.labelSmall,
                    color = FieldTerminalColors.TerminalTextMuted.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
fun UfoSplashPreview() {
    FieldTerminalTheme {
        UfoSplashScreen(
            onSplashFinish = {},
            previewSettled = true,
        )
    }
}
