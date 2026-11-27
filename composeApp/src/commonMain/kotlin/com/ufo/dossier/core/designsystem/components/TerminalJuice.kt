package com.ufo.dossier.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ufo.dossier.core.designsystem.shader.crtScanlineShaderOverlay
import com.ufo.dossier.core.designsystem.shader.supportsRuntimeShaders
import com.ufo.dossier.core.designsystem.theme.LocalCrtEffectsEnabled
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Tactile spring press-down scale for interactive terminal buttons, chips, and cards.
 */
fun Modifier.tactilePressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.96f,
): Modifier = this then TactilePressScaleElement(
    interactionSource = interactionSource,
    pressedScale = pressedScale,
)

private data class TactilePressScaleElement(
    val interactionSource: InteractionSource,
    val pressedScale: Float,
) : ModifierNodeElement<TactilePressScaleNode>() {
    override fun create(): TactilePressScaleNode = TactilePressScaleNode(
        interactionSource = interactionSource,
        pressedScale = pressedScale,
    )

    override fun update(node: TactilePressScaleNode) {
        node.update(
            interactionSource = interactionSource,
            pressedScale = pressedScale,
        )
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "tactilePressScale"
        properties["interactionSource"] = interactionSource
        properties["pressedScale"] = pressedScale
    }
}

private class TactilePressScaleNode(
    private var interactionSource: InteractionSource,
    private var pressedScale: Float,
) : Modifier.Node(), LayoutModifierNode {

    private val scale = Animatable(1f)
    private val pressAnimationSpec = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessHigh,
    )
    private var collectJob: Job? = null
    private var isPressed: Boolean = false

    override fun onAttach() {
        startCollecting()
    }

    override fun onDetach() {
        collectJob?.cancel()
        collectJob = null
        isPressed = false
    }

    fun update(
        interactionSource: InteractionSource,
        pressedScale: Float,
    ) {
        val sourceChanged = this.interactionSource != interactionSource
        val scaleChanged = this.pressedScale != pressedScale
        this.interactionSource = interactionSource
        this.pressedScale = pressedScale

        if (sourceChanged) {
            collectJob?.cancel()
            collectJob = null
            isPressed = false
            if (isAttached) {
                startCollecting()
                coroutineScope.launch {
                    scale.animateTo(1f, pressAnimationSpec)
                }
            }
        } else if (scaleChanged && isPressed && isAttached) {
            coroutineScope.launch {
                scale.animateTo(pressedScale, pressAnimationSpec)
            }
        }
    }

    private fun startCollecting() {
        collectJob?.cancel()
        collectJob = coroutineScope.launch {
            val pressInteractions = mutableListOf<PressInteraction.Press>()
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> pressInteractions.add(interaction)
                    is PressInteraction.Release -> pressInteractions.remove(interaction.press)
                    is PressInteraction.Cancel -> pressInteractions.remove(interaction.press)
                }
                val pressed = pressInteractions.isNotEmpty()
                if (pressed != isPressed) {
                    isPressed = pressed
                    launch {
                        scale.animateTo(
                            targetValue = if (pressed) pressedScale else 1f,
                            animationSpec = pressAnimationSpec,
                        )
                    }
                }
            }
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                val s = scale.value
                scaleX = s
                scaleY = s
            }
        }
    }
}

/**
 * Subtle 1990s CRT horizontal scanline texture for dark terminal bars and optical viewports.
 * Low alpha keeps text legibility crisp while adding analog atmosphere.
 */
@Composable
fun CrtScanlineOverlay(
    modifier: Modifier = Modifier,
    lineAlpha: Float = 0.06f,
    stepDp: Dp = 3.dp,
) {
    if (!LocalCrtEffectsEnabled.current) return
    if (supportsRuntimeShaders()) {
        Box(
            modifier = modifier.crtScanlineShaderOverlay(
                lineAlpha = lineAlpha,
                vignetteAlpha = (lineAlpha * 2.5f).coerceIn(0.08f, 0.22f),
            ),
        )
    } else {
        Box(
            modifier = modifier.drawWithCache {
                val stepPx = stepDp.toPx().coerceAtLeast(2f)
                val lineColor = Color.Black.copy(alpha = lineAlpha)
                onDrawBehind {
                    var y = 0f
                    while (y < size.height) {
                        drawLine(
                            color = lineColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1f,
                        )
                        y += stepPx
                    }
                }
            },
        )
    }
}

/**
 * Analog phosphor status LED indicator with a gentle breathing pulse.
 */
@Composable
fun TerminalStatusLed(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 7.dp,
    pulsing: Boolean = true,
) {
    val alphaState: State<Float>? = if (pulsing) {
        val transition = rememberInfiniteTransition(label = "terminalLed")
        transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "terminalLedAlpha",
        )
    } else {
        null
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { this.alpha = alphaState?.value ?: 1f }
            .background(color, CircleShape),
    )
}

/**
 * Reusable breathing alpha value (0f..1f) for subtle attention signifiers like ready buttons
 * or active blank cursors.
 */
@Composable
fun rememberBreathingPhase(
    durationMillis: Int = 1400,
    minValue: Float = 0.45f,
    maxValue: Float = 1f,
): State<Float> {
    val transition = rememberInfiniteTransition(label = "breathingPhase")
    return transition.animateFloat(
        initialValue = minValue,
        targetValue = maxValue,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breathingValue",
    )
}

/**
 * Reusable expanding radar pulse (0f..1f linear loop) for unexamined scene pins.
 */
@Composable
fun rememberRadarPulse(durationMillis: Int = 1800): State<Float> {
    val transition = rememberInfiniteTransition(label = "radarPulse")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "radarPulseProgress",
    )
}

/**
 * Damped horizontal shake offset (in px) triggered whenever [triggerKey] increments (> 0).
 */
@Composable
fun rememberShakeOffsetPx(
    triggerKey: Int,
    amplitudePx: Float = 14f,
): State<Float> {
    val progress = remember { Animatable(1f) }
    LaunchedEffect(triggerKey) {
        if (triggerKey > 0) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = LinearEasing),
            )
        }
    }
    return remember(progress, amplitudePx) {
        derivedStateOf {
            val t = progress.value
            if (t >= 1f) {
                0f
            } else {
                val decay = exp(-4.5f * t)
                sin(t * 5.0 * 2.0 * PI).toFloat() * amplitudePx * decay
            }
        }
    }
}

/**
 * Spring pop scale (1f -> peakScale -> 1f) whenever [triggerKey] increments (> 0).
 */
@Composable
fun rememberPopScale(
    triggerKey: Int,
    peakScale: Float = 1.12f,
): State<Float> {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(triggerKey) {
        if (triggerKey > 0) {
            scale.snapTo(peakScale)
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
    }
    return scale.asState()
}

/**
 * Tactile rubber ink-stamp badge that slams onto manila dossiers when [animateSlam] is true.
 */
@Composable
fun RubberStampBadge(
    text: String,
    tint: Color,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Transparent,
    rotationDegrees: Float = -3.5f,
    animateSlam: Boolean = false,
    style: TextStyle = MaterialTheme.typography.labelSmall,
    borderWidth: Dp = 1.5.dp,
    horizontalPadding: Dp = 7.dp,
    verticalPadding: Dp = 3.dp,
) {
    val scale = remember(text) { Animatable(if (animateSlam) 2.1f else 1f) }
    val alpha = remember(text) { Animatable(if (animateSlam) 0f else 1f) }

    LaunchedEffect(text, animateSlam) {
        if (animateSlam) {
            scale.snapTo(2.1f)
            alpha.snapTo(0.15f)
            alpha.animateTo(1f, animationSpec = tween(durationMillis = 120))
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        } else {
            scale.snapTo(1f)
            alpha.snapTo(1f)
        }
    }

    Text(
        text = text,
        style = style,
        color = tint,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                rotationZ = rotationDegrees
                this.alpha = alpha.value
            }
            .background(containerColor, RoundedCornerShape(2.dp))
            .border(borderWidth, tint, RoundedCornerShape(2.dp))
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
    )
}
