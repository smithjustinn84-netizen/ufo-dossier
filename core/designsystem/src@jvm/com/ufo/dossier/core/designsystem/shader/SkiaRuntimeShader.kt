package com.ufo.dossier.core.designsystem.shader

import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asComposeShader
import org.jetbrains.skia.ImageFilter
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

/**
 * Desktop stand-in for Android's `RuntimeShader`, built on Skia runtime effects. AGSL is SkSL, so
 * [TerminalShaderSources] compile unchanged.
 *
 * A Skia `Shader` is immutable once built, unlike Android's `RuntimeShader`, which takes uniform
 * updates in place. So uniforms go into a [RuntimeShaderBuilder], and [brush] rebuilds the shader
 * only after a uniform has changed.
 */
internal class SkiaRuntimeShader(source: String) {
    private val builder = RuntimeShaderBuilder(RuntimeEffect.makeForShader(source))
    private var cachedBrush: ShaderBrush? = null

    fun setFloatUniform(name: String, value: Float) {
        builder.uniform(name, value)
        cachedBrush = null
    }

    fun setFloatUniform(name: String, x: Float, y: Float) {
        builder.uniform(name, x, y)
        cachedBrush = null
    }

    fun setFloatUniform(name: String, x: Float, y: Float, z: Float, w: Float) {
        builder.uniform(name, x, y, z, w)
        cachedBrush = null
    }

    /** A post-processing effect that feeds the layer's pixels to the shader's `uniform shader [childName]`. */
    fun renderEffect(childName: String = "contents"): RenderEffect =
        ImageFilter.makeRuntimeShader(builder, childName, null).asComposeRenderEffect()

    /** A brush that paints the shader's output directly (for overlays and backgrounds). */
    fun brush(): ShaderBrush = cachedBrush ?: ShaderBrush(
        builder.makeShader().asComposeShader(),
    ).also { cachedBrush = it }
}
