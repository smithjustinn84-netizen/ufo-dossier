package com.ufo.dossier.core.designsystem.shader

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.invalidateLayer
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints

actual fun supportsRuntimeShaders(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

actual fun Modifier.uvIsotopeLensEffect(
    lensNormProvider: () -> Offset,
    beamRadiusNorm: Float,
    lockProgressProvider: () -> Float,
    timeSecProvider: () -> Float,
    enabled: Boolean,
): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return this
    return uvIsotopeLensEffectApi33(
        lensNormProvider = lensNormProvider,
        beamRadiusNorm = beamRadiusNorm,
        lockProgressProvider = lockProgressProvider,
        timeSecProvider = timeSecProvider,
        enabled = enabled,
    )
}

actual fun Modifier.filmGateDefocusEffect(
    clarityProvider: () -> Float,
    contrastProvider: () -> Float,
    frameIndex: Int,
    timeSecProvider: () -> Float,
    enabled: Boolean,
): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return this
    return filmGateDefocusEffectApi33(
        clarityProvider = clarityProvider,
        contrastProvider = contrastProvider,
        frameIndex = frameIndex,
        timeSecProvider = timeSecProvider,
        enabled = enabled,
    )
}

actual fun Modifier.crtOscilloscopeEffect(
    lockScoreProvider: () -> Float,
    isLocked: Boolean,
    timeSecProvider: () -> Float,
    enabled: Boolean,
): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return this
    return crtOscilloscopeEffectApi33(
        lockScoreProvider = lockScoreProvider,
        isLocked = isLocked,
        timeSecProvider = timeSecProvider,
        enabled = enabled,
    )
}

actual fun Modifier.opticalLoupeEffect(
    zoomAmountProvider: () -> Float,
    enabled: Boolean,
): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return this
    return opticalLoupeEffectApi33(
        zoomAmountProvider = zoomAmountProvider,
        enabled = enabled,
    )
}

actual fun Modifier.crtScanlineShaderOverlay(
    lineAlpha: Float,
    vignetteAlpha: Float,
    timeSecProvider: (() -> Float)?,
): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return this
    return crtScanlineShaderOverlayApi33(
        lineAlpha = lineAlpha,
        vignetteAlpha = vignetteAlpha,
        timeSecProvider = timeSecProvider,
    )
}

actual fun Modifier.manilaPaperGrainBackground(
    baseColor: Color,
    grainStrength: Float,
    edgeWearStrength: Float,
): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return this.background(baseColor)
    }
    return manilaPaperGrainBackgroundApi33(
        baseColor = baseColor,
        grainStrength = grainStrength,
        edgeWearStrength = edgeWearStrength,
    )
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun Modifier.uvIsotopeLensEffectApi33(
    lensNormProvider: () -> Offset,
    beamRadiusNorm: Float,
    lockProgressProvider: () -> Float,
    timeSecProvider: () -> Float,
    enabled: Boolean,
): Modifier = this then UvIsotopeLensEffectElement(
    lensNormProvider = lensNormProvider,
    beamRadiusNorm = beamRadiusNorm,
    lockProgressProvider = lockProgressProvider,
    timeSecProvider = timeSecProvider,
    enabled = enabled,
)

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private data class UvIsotopeLensEffectElement(
    val lensNormProvider: () -> Offset,
    val beamRadiusNorm: Float,
    val lockProgressProvider: () -> Float,
    val timeSecProvider: () -> Float,
    val enabled: Boolean,
) : ModifierNodeElement<UvIsotopeLensEffectNode>() {
    override fun create(): UvIsotopeLensEffectNode = UvIsotopeLensEffectNode(
        lensNormProvider = lensNormProvider,
        beamRadiusNorm = beamRadiusNorm,
        lockProgressProvider = lockProgressProvider,
        timeSecProvider = timeSecProvider,
        enabled = enabled,
    )

    override fun update(node: UvIsotopeLensEffectNode) {
        node.update(
            lensNormProvider = lensNormProvider,
            beamRadiusNorm = beamRadiusNorm,
            lockProgressProvider = lockProgressProvider,
            timeSecProvider = timeSecProvider,
            enabled = enabled,
        )
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "uvIsotopeLensEffect"
        properties["beamRadiusNorm"] = beamRadiusNorm
        properties["enabled"] = enabled
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class UvIsotopeLensEffectNode(
    private var lensNormProvider: () -> Offset,
    private var beamRadiusNorm: Float,
    private var lockProgressProvider: () -> Float,
    private var timeSecProvider: () -> Float,
    private var enabled: Boolean,
) : Modifier.Node(), LayoutModifierNode {

    private val shader = RuntimeShader(TerminalShaderSources.UV_ISOTOPE_LENS)
    private var clampedRadius: Float = TerminalShaderMath.clampBeamRadius(beamRadiusNorm)

    private val layerBlock: GraphicsLayerScope.() -> Unit = {
        if (!enabled) {
            renderEffect = null
        } else {
            val (w, h) = TerminalShaderMath.safeResolution(size.width, size.height)
            val lens = TerminalShaderMath.clampOffsetUnit(lensNormProvider())
            val lockProgress = TerminalShaderMath.clampUnit(lockProgressProvider())
            val timeSec = TerminalShaderMath.wrapTimeSec(timeSecProvider())

            shader.setFloatUniform("resolution", w, h)
            shader.setFloatUniform("lensNorm", lens.x, lens.y)
            shader.setFloatUniform("beamRadius", clampedRadius)
            shader.setFloatUniform("lockProgress", lockProgress)
            shader.setFloatUniform("time", timeSec)

            renderEffect = RenderEffect
                .createRuntimeShaderEffect(shader, "contents")
                .asComposeRenderEffect()
        }
    }

    fun update(
        lensNormProvider: () -> Offset,
        beamRadiusNorm: Float,
        lockProgressProvider: () -> Float,
        timeSecProvider: () -> Float,
        enabled: Boolean,
    ) {
        val changed = this.lensNormProvider != lensNormProvider ||
            this.beamRadiusNorm != beamRadiusNorm ||
            this.lockProgressProvider != lockProgressProvider ||
            this.timeSecProvider != timeSecProvider ||
            this.enabled != enabled
        this.lensNormProvider = lensNormProvider
        this.beamRadiusNorm = beamRadiusNorm
        this.clampedRadius = TerminalShaderMath.clampBeamRadius(beamRadiusNorm)
        this.lockProgressProvider = lockProgressProvider
        this.timeSecProvider = timeSecProvider
        this.enabled = enabled
        if (changed && isAttached) {
            invalidateLayer()
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0, layerBlock = layerBlock)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun Modifier.filmGateDefocusEffectApi33(
    clarityProvider: () -> Float,
    contrastProvider: () -> Float,
    frameIndex: Int,
    timeSecProvider: () -> Float,
    enabled: Boolean,
): Modifier = this then FilmGateDefocusEffectElement(
    clarityProvider = clarityProvider,
    contrastProvider = contrastProvider,
    frameIndex = frameIndex,
    timeSecProvider = timeSecProvider,
    enabled = enabled,
)

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private data class FilmGateDefocusEffectElement(
    val clarityProvider: () -> Float,
    val contrastProvider: () -> Float,
    val frameIndex: Int,
    val timeSecProvider: () -> Float,
    val enabled: Boolean,
) : ModifierNodeElement<FilmGateDefocusEffectNode>() {
    override fun create(): FilmGateDefocusEffectNode = FilmGateDefocusEffectNode(
        clarityProvider = clarityProvider,
        contrastProvider = contrastProvider,
        frameIndex = frameIndex,
        timeSecProvider = timeSecProvider,
        enabled = enabled,
    )

    override fun update(node: FilmGateDefocusEffectNode) {
        node.update(
            clarityProvider = clarityProvider,
            contrastProvider = contrastProvider,
            frameIndex = frameIndex,
            timeSecProvider = timeSecProvider,
            enabled = enabled,
        )
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "filmGateDefocusEffect"
        properties["frameIndex"] = frameIndex
        properties["enabled"] = enabled
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class FilmGateDefocusEffectNode(
    private var clarityProvider: () -> Float,
    private var contrastProvider: () -> Float,
    private var frameIndex: Int,
    private var timeSecProvider: () -> Float,
    private var enabled: Boolean,
) : Modifier.Node(), LayoutModifierNode {

    private val shader = RuntimeShader(TerminalShaderSources.FILM_GATE_DEFOCUS)

    private val layerBlock: GraphicsLayerScope.() -> Unit = {
        if (!enabled) {
            renderEffect = null
        } else {
            val (w, h) = TerminalShaderMath.safeResolution(size.width, size.height)
            val clarity = TerminalShaderMath.clampUnit(clarityProvider())
            val contrast = TerminalShaderMath.clampContrast(contrastProvider())
            val timeSec = TerminalShaderMath.wrapTimeSec(timeSecProvider())

            shader.setFloatUniform("resolution", w, h)
            shader.setFloatUniform("clarity", clarity)
            shader.setFloatUniform("contrast", contrast)
            shader.setFloatUniform("frameSeed", frameIndex.toFloat())
            shader.setFloatUniform("time", timeSec)

            renderEffect = RenderEffect
                .createRuntimeShaderEffect(shader, "contents")
                .asComposeRenderEffect()
        }
    }

    fun update(
        clarityProvider: () -> Float,
        contrastProvider: () -> Float,
        frameIndex: Int,
        timeSecProvider: () -> Float,
        enabled: Boolean,
    ) {
        val changed = this.clarityProvider != clarityProvider ||
            this.contrastProvider != contrastProvider ||
            this.frameIndex != frameIndex ||
            this.timeSecProvider != timeSecProvider ||
            this.enabled != enabled
        this.clarityProvider = clarityProvider
        this.contrastProvider = contrastProvider
        this.frameIndex = frameIndex
        this.timeSecProvider = timeSecProvider
        this.enabled = enabled
        if (changed && isAttached) {
            invalidateLayer()
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0, layerBlock = layerBlock)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun Modifier.crtOscilloscopeEffectApi33(
    lockScoreProvider: () -> Float,
    isLocked: Boolean,
    timeSecProvider: () -> Float,
    enabled: Boolean,
): Modifier = this then CrtOscilloscopeEffectElement(
    lockScoreProvider = lockScoreProvider,
    isLocked = isLocked,
    timeSecProvider = timeSecProvider,
    enabled = enabled,
)

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private data class CrtOscilloscopeEffectElement(
    val lockScoreProvider: () -> Float,
    val isLocked: Boolean,
    val timeSecProvider: () -> Float,
    val enabled: Boolean,
) : ModifierNodeElement<CrtOscilloscopeEffectNode>() {
    override fun create(): CrtOscilloscopeEffectNode = CrtOscilloscopeEffectNode(
        lockScoreProvider = lockScoreProvider,
        isLocked = isLocked,
        timeSecProvider = timeSecProvider,
        enabled = enabled,
    )

    override fun update(node: CrtOscilloscopeEffectNode) {
        node.update(
            lockScoreProvider = lockScoreProvider,
            isLocked = isLocked,
            timeSecProvider = timeSecProvider,
            enabled = enabled,
        )
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "crtOscilloscopeEffect"
        properties["isLocked"] = isLocked
        properties["enabled"] = enabled
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class CrtOscilloscopeEffectNode(
    private var lockScoreProvider: () -> Float,
    private var isLocked: Boolean,
    private var timeSecProvider: () -> Float,
    private var enabled: Boolean,
) : Modifier.Node(), LayoutModifierNode {

    private val shader = RuntimeShader(TerminalShaderSources.CRT_OSCILLOSCOPE)

    private val layerBlock: GraphicsLayerScope.() -> Unit = {
        if (!enabled) {
            renderEffect = null
        } else {
            val (w, h) = TerminalShaderMath.safeResolution(size.width, size.height)
            val lockScore = TerminalShaderMath.clampUnit(lockScoreProvider())
            val timeSec = TerminalShaderMath.wrapTimeSec(timeSecProvider())

            shader.setFloatUniform("resolution", w, h)
            shader.setFloatUniform("lockScore", lockScore)
            shader.setFloatUniform("locked", if (isLocked) 1f else 0f)
            shader.setFloatUniform("time", timeSec)

            renderEffect = RenderEffect
                .createRuntimeShaderEffect(shader, "contents")
                .asComposeRenderEffect()
        }
    }

    fun update(
        lockScoreProvider: () -> Float,
        isLocked: Boolean,
        timeSecProvider: () -> Float,
        enabled: Boolean,
    ) {
        val changed = this.lockScoreProvider != lockScoreProvider ||
            this.isLocked != isLocked ||
            this.timeSecProvider != timeSecProvider ||
            this.enabled != enabled
        this.lockScoreProvider = lockScoreProvider
        this.isLocked = isLocked
        this.timeSecProvider = timeSecProvider
        this.enabled = enabled
        if (changed && isAttached) {
            invalidateLayer()
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0, layerBlock = layerBlock)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun Modifier.opticalLoupeEffectApi33(
    zoomAmountProvider: () -> Float,
    enabled: Boolean,
): Modifier = this then OpticalLoupeEffectElement(
    zoomAmountProvider = zoomAmountProvider,
    enabled = enabled,
)

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private data class OpticalLoupeEffectElement(
    val zoomAmountProvider: () -> Float,
    val enabled: Boolean,
) : ModifierNodeElement<OpticalLoupeEffectNode>() {
    override fun create(): OpticalLoupeEffectNode = OpticalLoupeEffectNode(
        zoomAmountProvider = zoomAmountProvider,
        enabled = enabled,
    )

    override fun update(node: OpticalLoupeEffectNode) {
        node.update(
            zoomAmountProvider = zoomAmountProvider,
            enabled = enabled,
        )
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "opticalLoupeEffect"
        properties["enabled"] = enabled
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class OpticalLoupeEffectNode(
    private var zoomAmountProvider: () -> Float,
    private var enabled: Boolean,
) : Modifier.Node(), LayoutModifierNode {

    private val shader = RuntimeShader(TerminalShaderSources.OPTICAL_LOUPE)

    private val layerBlock: GraphicsLayerScope.() -> Unit = {
        val zoom = TerminalShaderMath.clampUnit(zoomAmountProvider())
        if (!TerminalShaderMath.shouldApplyOpticalLoupe(zoom, enabled)) {
            renderEffect = null
        } else {
            val (w, h) = TerminalShaderMath.safeResolution(size.width, size.height)

            shader.setFloatUniform("resolution", w, h)
            shader.setFloatUniform("zoomAmount", zoom)

            renderEffect = RenderEffect
                .createRuntimeShaderEffect(shader, "contents")
                .asComposeRenderEffect()
        }
    }

    fun update(
        zoomAmountProvider: () -> Float,
        enabled: Boolean,
    ) {
        val changed = this.zoomAmountProvider != zoomAmountProvider ||
            this.enabled != enabled
        this.zoomAmountProvider = zoomAmountProvider
        this.enabled = enabled
        if (changed && isAttached) {
            invalidateLayer()
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0, layerBlock = layerBlock)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun Modifier.crtScanlineShaderOverlayApi33(
    lineAlpha: Float,
    vignetteAlpha: Float,
    timeSecProvider: (() -> Float)?,
): Modifier = this then CrtScanlineShaderOverlayElement(
    lineAlpha = lineAlpha,
    vignetteAlpha = vignetteAlpha,
    timeSecProvider = timeSecProvider,
)

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private data class CrtScanlineShaderOverlayElement(
    val lineAlpha: Float,
    val vignetteAlpha: Float,
    val timeSecProvider: (() -> Float)?,
) : ModifierNodeElement<CrtScanlineShaderOverlayNode>() {
    override fun create(): CrtScanlineShaderOverlayNode = CrtScanlineShaderOverlayNode(
        lineAlpha = lineAlpha,
        vignetteAlpha = vignetteAlpha,
        timeSecProvider = timeSecProvider,
    )

    override fun update(node: CrtScanlineShaderOverlayNode) {
        node.update(
            lineAlpha = lineAlpha,
            vignetteAlpha = vignetteAlpha,
            timeSecProvider = timeSecProvider,
        )
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "crtScanlineShaderOverlay"
        properties["lineAlpha"] = lineAlpha
        properties["vignetteAlpha"] = vignetteAlpha
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class CrtScanlineShaderOverlayNode(
    private var lineAlpha: Float,
    private var vignetteAlpha: Float,
    private var timeSecProvider: (() -> Float)?,
) : Modifier.Node(), DrawModifierNode {

    private val shader = RuntimeShader(TerminalShaderSources.CRT_SCANLINE_OVERLAY)
    private val brush = ShaderBrush(shader)
    private var lastWidth: Float = Float.NaN
    private var lastHeight: Float = Float.NaN

    override fun onAttach() {
        syncStaticUniforms()
    }

    fun update(
        lineAlpha: Float,
        vignetteAlpha: Float,
        timeSecProvider: (() -> Float)?,
    ) {
        val changed = this.lineAlpha != lineAlpha ||
            this.vignetteAlpha != vignetteAlpha ||
            this.timeSecProvider != timeSecProvider
        this.lineAlpha = lineAlpha
        this.vignetteAlpha = vignetteAlpha
        this.timeSecProvider = timeSecProvider
        if (changed) {
            syncStaticUniforms()
            if (isAttached) {
                invalidateDraw()
            }
        }
    }

    private fun syncStaticUniforms() {
        shader.setFloatUniform("lineAlpha", TerminalShaderMath.clampStrength(lineAlpha, max = 0.5f))
        shader.setFloatUniform("vignetteAlpha", TerminalShaderMath.clampStrength(vignetteAlpha, max = 0.8f))
        if (timeSecProvider == null) {
            shader.setFloatUniform("time", -1f)
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (size.width != lastWidth || size.height != lastHeight) {
            lastWidth = size.width
            lastHeight = size.height
            val (w, h) = TerminalShaderMath.safeResolution(size.width, size.height)
            shader.setFloatUniform("resolution", w, h)
        }
        timeSecProvider?.let { provider ->
            shader.setFloatUniform("time", TerminalShaderMath.wrapTimeSec(provider()))
        }
        drawRect(brush = brush)
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun Modifier.manilaPaperGrainBackgroundApi33(
    baseColor: Color,
    grainStrength: Float,
    edgeWearStrength: Float,
): Modifier = this then ManilaPaperGrainBackgroundElement(
    baseColor = baseColor,
    grainStrength = grainStrength,
    edgeWearStrength = edgeWearStrength,
)

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private data class ManilaPaperGrainBackgroundElement(
    val baseColor: Color,
    val grainStrength: Float,
    val edgeWearStrength: Float,
) : ModifierNodeElement<ManilaPaperGrainBackgroundNode>() {
    override fun create(): ManilaPaperGrainBackgroundNode = ManilaPaperGrainBackgroundNode(
        baseColor = baseColor,
        grainStrength = grainStrength,
        edgeWearStrength = edgeWearStrength,
    )

    override fun update(node: ManilaPaperGrainBackgroundNode) {
        node.update(
            baseColor = baseColor,
            grainStrength = grainStrength,
            edgeWearStrength = edgeWearStrength,
        )
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "manilaPaperGrainBackground"
        properties["baseColor"] = baseColor
        properties["grainStrength"] = grainStrength
        properties["edgeWearStrength"] = edgeWearStrength
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class ManilaPaperGrainBackgroundNode(
    private var baseColor: Color,
    private var grainStrength: Float,
    private var edgeWearStrength: Float,
) : Modifier.Node(), DrawModifierNode {

    private val shader = RuntimeShader(TerminalShaderSources.MANILA_PAPER_GRAIN)
    private val brush = ShaderBrush(shader)
    private var lastWidth: Float = Float.NaN
    private var lastHeight: Float = Float.NaN

    override fun onAttach() {
        syncStaticUniforms()
    }

    fun update(
        baseColor: Color,
        grainStrength: Float,
        edgeWearStrength: Float,
    ) {
        val changed = this.baseColor != baseColor ||
            this.grainStrength != grainStrength ||
            this.edgeWearStrength != edgeWearStrength
        this.baseColor = baseColor
        this.grainStrength = grainStrength
        this.edgeWearStrength = edgeWearStrength
        if (changed) {
            syncStaticUniforms()
            if (isAttached) {
                invalidateDraw()
            }
        }
    }

    private fun syncStaticUniforms() {
        shader.setFloatUniform(
            "baseColor",
            baseColor.red,
            baseColor.green,
            baseColor.blue,
            baseColor.alpha,
        )
        shader.setFloatUniform("grainStrength", TerminalShaderMath.clampStrength(grainStrength, max = 0.25f))
        shader.setFloatUniform("edgeWearStrength", TerminalShaderMath.clampStrength(edgeWearStrength, max = 0.5f))
    }

    override fun ContentDrawScope.draw() {
        if (size.width != lastWidth || size.height != lastHeight) {
            lastWidth = size.width
            lastHeight = size.height
            val (w, h) = TerminalShaderMath.safeResolution(size.width, size.height)
            shader.setFloatUniform("resolution", w, h)
        }
        drawRect(brush = brush)
        drawContent()
    }
}
