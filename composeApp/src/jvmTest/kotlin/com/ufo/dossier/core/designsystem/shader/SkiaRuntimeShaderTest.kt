package com.ufo.dossier.core.designsystem.shader

import org.jetbrains.skia.Color
import org.jetbrains.skia.ImageFilter
import org.jetbrains.skia.Paint
import org.jetbrains.skia.Rect
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder
import org.jetbrains.skia.Surface
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Every AGSL source in [TerminalShaderSources] must compile as Skia SkSL on desktop, take the
 * uniforms its desktop node sets (names and float widths copied from TerminalShaders.jvm.kt),
 * and render. A failure here would otherwise surface as a crash when a lab instrument opens.
 */
class SkiaRuntimeShaderTest {
    @Test
    fun uvIsotopeLensCompilesAndRenders() = assertFilterRenders(TerminalShaderSources.UV_ISOTOPE_LENS) {
        uniform("resolution", SIZE, SIZE)
        uniform("lensNorm", 0.5f, 0.5f)
        uniform("beamRadius", 0.3f)
        uniform("lockProgress", 0.5f)
        uniform("time", 1f)
    }

    @Test
    fun filmGateDefocusCompilesAndRenders() = assertFilterRenders(TerminalShaderSources.FILM_GATE_DEFOCUS) {
        uniform("resolution", SIZE, SIZE)
        uniform("clarity", 0.3f)
        uniform("contrast", 1f)
        uniform("frameSeed", 2f)
        uniform("time", 1f)
    }

    @Test
    fun crtOscilloscopeCompilesAndRenders() = assertFilterRenders(TerminalShaderSources.CRT_OSCILLOSCOPE) {
        uniform("resolution", SIZE, SIZE)
        uniform("lockScore", 0.4f)
        uniform("locked", 0f)
        uniform("time", 1f)
    }

    @Test
    fun opticalLoupeCompilesAndRenders() = assertFilterRenders(TerminalShaderSources.OPTICAL_LOUPE) {
        uniform("resolution", SIZE, SIZE)
        uniform("zoomAmount", 0.8f)
    }

    @Test
    fun crtScanlineOverlayCompilesAndRenders() = assertShaderRenders(TerminalShaderSources.CRT_SCANLINE_OVERLAY) {
        uniform("lineAlpha", 0.07f)
        uniform("vignetteAlpha", 0.22f)
        uniform("time", 1f)
        uniform("resolution", SIZE, SIZE)
    }

    @Test
    fun manilaPaperGrainCompilesAndRenders() = assertShaderRenders(TerminalShaderSources.MANILA_PAPER_GRAIN) {
        uniform("baseColor", 0.9f, 0.85f, 0.7f, 1f)
        uniform("grainStrength", 0.045f)
        uniform("edgeWearStrength", 0.14f)
        uniform("resolution", SIZE, SIZE)
    }

    /** Post-processing effects: run the shader as an image filter over an opaque source. */
    private fun assertFilterRenders(source: String, uniforms: RuntimeShaderBuilder.() -> Unit) {
        val builder = RuntimeShaderBuilder(RuntimeEffect.makeForShader(source)).apply(uniforms)
        val paint = Paint().apply {
            color = Color.makeRGB(200, 180, 120)
            imageFilter = ImageFilter.makeRuntimeShader(builder, "contents", null)
        }
        assertDrewSomething { drawRect(Rect.makeWH(SIZE, SIZE), paint) }
    }

    /** Overlays and backgrounds: paint the shader's own output. */
    private fun assertShaderRenders(source: String, uniforms: RuntimeShaderBuilder.() -> Unit) {
        val builder = RuntimeShaderBuilder(RuntimeEffect.makeForShader(source)).apply(uniforms)
        val paint = Paint().apply { shader = builder.makeShader() }
        assertDrewSomething { drawPaint(paint) }
    }

    private fun assertDrewSomething(draw: org.jetbrains.skia.Canvas.() -> Unit) {
        val surface = Surface.makeRasterN32Premul(SIZE.toInt(), SIZE.toInt())
        surface.canvas.draw()
        val pixels = surface.makeImageSnapshot().peekPixels() ?: error("No pixels")
        val bytes = requireNotNull(pixels.buffer.bytes)
        assertTrue(bytes.any { it.toInt() != 0 }, "Shader rendered a fully transparent frame")
    }

    private companion object {
        const val SIZE = 64f
    }
}
