package com.ufo.dossier.core.designsystem.shader

import androidx.compose.ui.geometry.Offset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TerminalShadersTest {

    private val renderEffectShaders = listOf(
        "UV_ISOTOPE_LENS" to TerminalShaderSources.UV_ISOTOPE_LENS,
        "FILM_GATE_DEFOCUS" to TerminalShaderSources.FILM_GATE_DEFOCUS,
        "CRT_OSCILLOSCOPE" to TerminalShaderSources.CRT_OSCILLOSCOPE,
        "OPTICAL_LOUPE" to TerminalShaderSources.OPTICAL_LOUPE,
    )

    private val brushShaders = listOf(
        "CRT_SCANLINE_OVERLAY" to TerminalShaderSources.CRT_SCANLINE_OVERLAY,
        "MANILA_PAPER_GRAIN" to TerminalShaderSources.MANILA_PAPER_GRAIN,
    )

    private val allShaders = renderEffectShaders + brushShaders

    private val forbiddenGlslTokens = listOf(
        "texture2D",
        "sampler2D",
        "gl_FragCoord",
        "gl_FragColor",
        "vec2(",
        "vec3(",
        "vec4(",
        "varying ",
        "attribute ",
    )

    @Test
    fun allShadersDeclareValidAgslEntryPointAndSafeResolutionGuard() {
        for ((name, source) in allShaders) {
            assertTrue(
                source.contains("half4 main(float2 fragCoord)"),
                "$name must declare half4 main(float2 fragCoord)",
            )
            assertTrue(
                source.contains("uniform float2 resolution;"),
                "$name must declare uniform float2 resolution;",
            )
            assertTrue(
                source.contains("max(resolution, float2(1.0))"),
                "$name must guard resolution against zero",
            )
        }
    }

    @Test
    fun allShadersAvoidForbiddenGlslTokensAndHaveBalancedDelimiters() {
        for ((name, source) in allShaders) {
            for (token in forbiddenGlslTokens) {
                assertFalse(
                    source.contains(token),
                    "$name contains forbidden GLSL token: $token",
                )
            }
            assertEquals(
                source.count { it == '{' },
                source.count { it == '}' },
                "$name has unbalanced curly braces",
            )
            assertEquals(
                source.count { it == '(' },
                source.count { it == ')' },
                "$name has unbalanced parentheses",
            )
        }
    }

    @Test
    fun allShadersAvoidUndefinedPowAndInvertedSmoothstepEdges() {
        val smoothstepRegex = Regex("""smoothstep\(\s*(-?\d+(?:\.\d+)?)\s*,\s*(-?\d+(?:\.\d+)?)\s*,""")
        for ((name, source) in allShaders) {
            assertFalse(
                source.contains("pow("),
                "$name should avoid pow() (use explicit multiplication to prevent negative-base NaNs on mobile GPUs)",
            )
            for (match in smoothstepRegex.findAll(source)) {
                val edge0 = match.groupValues[1].toDouble()
                val edge1 = match.groupValues[2].toDouble()
                assertTrue(
                    edge0 < edge1,
                    "$name has inverted smoothstep($edge0, $edge1, ...) where edge0 >= edge1",
                )
            }
        }
    }

    @Test
    fun renderEffectShadersSampleContentsAndHandlePremultipliedAlpha() {
        for ((name, source) in renderEffectShaders) {
            assertTrue(
                source.contains("uniform shader contents;"),
                "$name must declare uniform shader contents;",
            )
            assertTrue(
                source.contains("contents.eval("),
                "$name must sample contents via contents.eval(...)",
            )
            assertTrue(
                source.contains("safeUnpremul("),
                "$name must unpremultiply alpha before RGB math",
            )
            assertTrue(
                source.contains("half(alpha)"),
                "$name must re-premultiply and preserve alpha on return",
            )
        }
    }

    @Test
    fun brushShadersDoNotDeclareChildContentsShader() {
        for ((name, source) in brushShaders) {
            assertFalse(
                source.contains("uniform shader contents;"),
                "$name is a ShaderBrush shader and must not require uniform shader contents;",
            )
        }
    }

    @Test
    fun eachShaderDeclaresItsExpectedUniforms() {
        assertUniforms(
            "UV_ISOTOPE_LENS",
            TerminalShaderSources.UV_ISOTOPE_LENS,
            "uniform shader contents;",
            "uniform float2 resolution;",
            "uniform float2 lensNorm;",
            "uniform float beamRadius;",
            "uniform float lockProgress;",
            "uniform float time;",
        )
        assertUniforms(
            "FILM_GATE_DEFOCUS",
            TerminalShaderSources.FILM_GATE_DEFOCUS,
            "uniform shader contents;",
            "uniform float2 resolution;",
            "uniform float clarity;",
            "uniform float contrast;",
            "uniform float frameSeed;",
            "uniform float time;",
        )
        assertUniforms(
            "CRT_OSCILLOSCOPE",
            TerminalShaderSources.CRT_OSCILLOSCOPE,
            "uniform shader contents;",
            "uniform float2 resolution;",
            "uniform float lockScore;",
            "uniform float locked;",
            "uniform float time;",
        )
        assertUniforms(
            "OPTICAL_LOUPE",
            TerminalShaderSources.OPTICAL_LOUPE,
            "uniform shader contents;",
            "uniform float2 resolution;",
            "uniform float zoomAmount;",
        )
        assertUniforms(
            "CRT_SCANLINE_OVERLAY",
            TerminalShaderSources.CRT_SCANLINE_OVERLAY,
            "uniform float2 resolution;",
            "uniform float lineAlpha;",
            "uniform float vignetteAlpha;",
            "uniform float time;",
        )
        assertUniforms(
            "MANILA_PAPER_GRAIN",
            TerminalShaderSources.MANILA_PAPER_GRAIN,
            "uniform float2 resolution;",
            "uniform float4 baseColor;",
            "uniform float grainStrength;",
            "uniform float edgeWearStrength;",
        )
    }

    @Test
    fun clampHelpersHandleBoundsAndNonFiniteValues() {
        assertEquals(0f, TerminalShaderMath.clampUnit(-0.5f))
        assertEquals(0.42f, TerminalShaderMath.clampUnit(0.42f))
        assertEquals(1f, TerminalShaderMath.clampUnit(2.5f))
        assertEquals(0f, TerminalShaderMath.clampUnit(Float.NaN))
        assertEquals(0f, TerminalShaderMath.clampUnit(Float.POSITIVE_INFINITY))

        assertEquals(0.25f, TerminalShaderMath.clampStrength(0.9f, max = 0.25f))
        assertEquals(0f, TerminalShaderMath.clampStrength(-0.1f, max = 0.25f))
        assertEquals(0f, TerminalShaderMath.clampStrength(Float.NaN, max = 0.25f))

        assertEquals(TerminalShaderMath.MIN_BEAM_RADIUS_NORM, TerminalShaderMath.clampBeamRadius(0.001f))
        assertEquals(TerminalShaderMath.MAX_BEAM_RADIUS_NORM, TerminalShaderMath.clampBeamRadius(2.0f))
        assertEquals(0.3f, TerminalShaderMath.clampBeamRadius(0.3f))
        assertEquals(0.25f, TerminalShaderMath.clampBeamRadius(Float.NaN))

        assertEquals(TerminalShaderMath.MIN_CONTRAST, TerminalShaderMath.clampContrast(0.1f))
        assertEquals(TerminalShaderMath.MAX_CONTRAST, TerminalShaderMath.clampContrast(5.0f))
        assertEquals(1.25f, TerminalShaderMath.clampContrast(1.25f))
        assertEquals(1f, TerminalShaderMath.clampContrast(Float.NaN))

        assertEquals(Offset(0f, 1f), TerminalShaderMath.clampOffsetUnit(Offset(-0.2f, 1.4f)))
        assertEquals(Offset(0f, 0f), TerminalShaderMath.clampOffsetUnit(Offset(Float.NaN, Float.NEGATIVE_INFINITY)))
    }

    @Test
    fun safeResolutionPreventsZeroAndNonFiniteDimensions() {
        assertEquals(1f to 1f, TerminalShaderMath.safeResolution(0f, 0f))
        assertEquals(1f to 1f, TerminalShaderMath.safeResolution(-120f, Float.NaN))
        assertEquals(1080f to 608f, TerminalShaderMath.safeResolution(1080f, 608f))
    }

    @Test
    fun wrapTimeSecKeepsTimeBoundedAndFinite() {
        assertEquals(0f, TerminalShaderMath.wrapTimeSec(0f))
        assertEquals(12.5f, TerminalShaderMath.wrapTimeSec(12.5f))
        assertEquals(5f, TerminalShaderMath.wrapTimeSec(3605f))
        assertEquals(3599f, TerminalShaderMath.wrapTimeSec(-1f))
        assertEquals(0f, TerminalShaderMath.wrapTimeSec(Float.NaN))
        assertEquals(0f, TerminalShaderMath.wrapTimeSec(Float.POSITIVE_INFINITY))
    }

    @Test
    fun shouldApplyOpticalLoupeDisablesIdleOrDisabledState() {
        assertFalse(TerminalShaderMath.shouldApplyOpticalLoupe(zoomAmount = 0f, enabled = true))
        assertFalse(TerminalShaderMath.shouldApplyOpticalLoupe(zoomAmount = 0.01f, enabled = true))
        assertFalse(TerminalShaderMath.shouldApplyOpticalLoupe(zoomAmount = 0.8f, enabled = false))
        assertFalse(TerminalShaderMath.shouldApplyOpticalLoupe(zoomAmount = Float.NaN, enabled = true))
        assertTrue(TerminalShaderMath.shouldApplyOpticalLoupe(zoomAmount = 0.02f, enabled = true))
        assertTrue(TerminalShaderMath.shouldApplyOpticalLoupe(zoomAmount = 1f, enabled = true))
    }

    private fun assertUniforms(name: String, source: String, vararg uniforms: String) {
        for (uniform in uniforms) {
            assertTrue(
                source.contains(uniform),
                "$name is missing expected uniform declaration: $uniform",
            )
        }
    }
}
