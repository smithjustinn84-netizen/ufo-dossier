package com.ufo.dossier.core.designsystem.shader

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

/**
 * Returns true when the current runtime supports Android AGSL [android.graphics.RuntimeShader]
 * effects (Android 13 / API 33+). Callers can use this to cleanly gate CPU Canvas fallbacks.
 */
expect fun supportsRuntimeShaders(): Boolean

/**
 * Post-processing UV isotope lens effect for the UV scanner artifact image.
 *
 * Inside the circular UV beam around [lensNormProvider], applies subtle convex glass refraction,
 * UV-violet/cyan fluorescence shift, animated phosphor speckle, and glowing residue bloom scaled
 * by [lockProgressProvider]. Outside the beam, darkens the ambient plate so sweeping the UV beam
 * reveals evidence details.
 *
 * When [enabled] is false or on API < 33, acts as a zero-overhead no-op.
 */
expect fun Modifier.uvIsotopeLensEffect(
    lensNormProvider: () -> Offset,
    beamRadiusNorm: Float,
    lockProgressProvider: () -> Float,
    timeSecProvider: () -> Float,
    enabled: Boolean = true,
): Modifier

/**
 * Post-processing 35mm surveillance film gate and optical defocus effect.
 *
 * Low [clarityProvider] values produce multi-tap optical defocus, subtle R/B chromatic aberration,
 * and animated film grain/gate flicker; high clarity snaps into crisp focus with fine archival
 * grain and a subtle optical lock sheen.
 *
 * When [enabled] is false or on API < 33, acts as a zero-overhead no-op.
 */
expect fun Modifier.filmGateDefocusEffect(
    clarityProvider: () -> Float,
    contrastProvider: () -> Float,
    frameIndex: Int,
    timeSecProvider: () -> Float,
    enabled: Boolean = true,
): Modifier

/**
 * Post-processing CRT oscilloscope phosphor bloom, horizontal scanlines, glass vignette, and
 * animated RF static noise proportional to `(1f - lockScore)` that clears into crisp nominal-green
 * phosphor bloom when [isLocked] is true.
 *
 * When [enabled] is false or on API < 33, acts as a zero-overhead no-op.
 */
expect fun Modifier.crtOscilloscopeEffect(
    lockScoreProvider: () -> Float,
    isLocked: Boolean,
    timeSecProvider: () -> Float,
    enabled: Boolean = true,
): Modifier

/**
 * Peripheral-only optical loupe glass refraction, micro-chromatic rim fringe, and warm amber
 * vignette for the 16:9 freeze-frame image during Loupe Zoom (`zoomAmount` in `0f..1f`).
 *
 * The center 60% of the frame remains 100% razor-sharp for text and wordMark legibility.
 * When `zoomAmount <= 0.01f` or [enabled] is false, clears the render effect so idle state pays
 * zero offscreen pass cost.
 */
expect fun Modifier.opticalLoupeEffect(
    zoomAmountProvider: () -> Float,
    enabled: Boolean = true,
): Modifier

/**
 * Single-pass GPU CRT scanline, faint phosphor vignette, and optional slow roll-bar overlay.
 *
 * On API < 33, returns the unmodified [Modifier] so callers can keep a lightweight Canvas fallback
 * when `!supportsRuntimeShaders()`.
 */
expect fun Modifier.crtScanlineShaderOverlay(
    lineAlpha: Float = 0.07f,
    vignetteAlpha: Float = 0.22f,
    timeSecProvider: (() -> Float)? = null,
): Modifier

/**
 * Lightweight procedural warm manila paper fiber grain and subtle aged edge darkening drawn behind
 * dossier cards without sacrificing dark ink contrast.
 *
 * On API < 33, falls back to a clean solid [baseColor] background.
 */
expect fun Modifier.manilaPaperGrainBackground(
    baseColor: Color,
    grainStrength: Float = 0.045f,
    edgeWearStrength: Float = 0.14f,
): Modifier

internal object TerminalShaderMath {
    const val OPTICAL_LOUPE_ACTIVE_THRESHOLD: Float = 0.01f
    const val TIME_WRAP_SECONDS: Float = 3600f
    const val MIN_BEAM_RADIUS_NORM: Float = 0.05f
    const val MAX_BEAM_RADIUS_NORM: Float = 0.85f
    const val MIN_CONTRAST: Float = 0.5f
    const val MAX_CONTRAST: Float = 2.0f

    fun clampUnit(value: Float): Float =
        if (value.isFinite()) value.coerceIn(0f, 1f) else 0f

    fun clampStrength(value: Float, max: Float = 1f): Float =
        if (value.isFinite()) value.coerceIn(0f, max) else 0f

    fun clampBeamRadius(radiusNorm: Float): Float =
        if (radiusNorm.isFinite()) {
            radiusNorm.coerceIn(MIN_BEAM_RADIUS_NORM, MAX_BEAM_RADIUS_NORM)
        } else {
            0.25f
        }

    fun clampContrast(contrast: Float): Float =
        if (contrast.isFinite()) contrast.coerceIn(MIN_CONTRAST, MAX_CONTRAST) else 1f

    fun clampOffsetUnit(offset: Offset): Offset = Offset(
        x = clampUnit(offset.x),
        y = clampUnit(offset.y),
    )

    fun safeResolution(width: Float, height: Float): Pair<Float, Float> {
        val safeW = if (width.isFinite()) width.coerceAtLeast(1f) else 1f
        val safeH = if (height.isFinite()) height.coerceAtLeast(1f) else 1f
        return safeW to safeH
    }

    fun wrapTimeSec(timeSec: Float): Float {
        if (!timeSec.isFinite()) return 0f
        val wrapped = timeSec % TIME_WRAP_SECONDS
        return if (wrapped < 0f) wrapped + TIME_WRAP_SECONDS else wrapped
    }

    fun shouldApplyOpticalLoupe(zoomAmount: Float, enabled: Boolean): Boolean =
        enabled && clampUnit(zoomAmount) > OPTICAL_LOUPE_ACTIVE_THRESHOLD
}

internal object TerminalShaderSources {
    const val UV_ISOTOPE_LENS: String = """
        uniform shader contents;
        uniform float2 resolution;
        uniform float2 lensNorm;
        uniform float beamRadius;
        uniform float lockProgress;
        uniform float time;

        float hash21(float2 p) {
            p = fract(p * float2(123.34, 456.21));
            p += dot(p, p + 45.32);
            return fract(p.x * p.y);
        }

        float3 safeUnpremul(half4 c) {
            return c.a > 0.0001 ? float3(c.rgb) / float(c.a) : float3(0.0);
        }

        half4 main(float2 fragCoord) {
            float2 res = max(resolution, float2(1.0));
            float2 maxCoord = max(res - float2(1.0), float2(0.0));
            float2 center = lensNorm * res;
            float minDim = min(res.x, res.y);
            float radiusPx = max(beamRadius * minDim, 1.0);

            float2 delta = fragCoord - center;
            float dist = length(delta);
            float normDist = dist / radiusPx;

            float beamMask = 1.0 - smoothstep(0.78, 1.12, normDist);
            float innerLens = 1.0 - smoothstep(0.0, 1.0, normDist);

            // Subtle convex optical refraction inside the UV glass lens
            float refractFactor = beamMask * (1.0 - normDist * normDist) * 0.065;
            float2 sampleCoord = clamp(fragCoord - delta * refractFactor, float2(0.0), maxCoord);

            // Micro R/B optical dispersion near the lens rim
            float2 radialDir = dist > 0.001 ? (delta / dist) : float2(0.0);
            float rimMask = smoothstep(0.45, 0.98, normDist) * beamMask;
            float chromaPx = rimMask * 1.8;

            half4 centerSample = contents.eval(sampleCoord);
            float3 baseRgb = safeUnpremul(centerSample);
            float alpha = float(centerSample.a);

            float3 rSample = safeUnpremul(contents.eval(clamp(sampleCoord + radialDir * chromaPx, float2(0.0), maxCoord)));
            float3 bSample = safeUnpremul(contents.eval(clamp(sampleCoord - radialDir * chromaPx, float2(0.0), maxCoord)));
            float3 refractedRgb = float3(rSample.r, baseRgb.g, bSample.b);

            float luma = dot(refractedRgb, float3(0.299, 0.587, 0.114));

            // Darkened cool-slate ambient plate outside the UV beam
            float3 ambientRgb = mix(float3(luma), refractedRgb, 0.55) * float3(0.32, 0.35, 0.42);

            // UV-violet to isotope-cyan fluorescence shift inside the beam
            float3 uvViolet = float3(0.49, 0.23, 0.93);
            float3 isotopeCyan = float3(0.13, 0.86, 0.94);
            float3 lockGreen = float3(0.29, 0.87, 0.50);

            float fluorWeight = smoothstep(0.18, 0.90, luma);
            float3 uvTinted = refractedRgb * float3(0.84, 0.96, 1.24)
                + uvViolet * (0.14 * innerLens)
                + mix(isotopeCyan, lockGreen, lockProgress * 0.55) * (fluorWeight * (0.28 + 0.34 * lockProgress));

            // Faint animated phosphor speckle inside the beam
            float2 grainCell = floor(fragCoord * 0.5) + floor(time * 18.0) * 17.0;
            float speckle = (hash21(grainCell) - 0.5) * 0.075 * beamMask;

            // Soft multi-tap isotope residue bloom scaled by lockProgress
            float bloomRadius = 2.5 + 2.5 * lockProgress;
            float3 tap1 = safeUnpremul(contents.eval(clamp(sampleCoord + float2(bloomRadius, 0.0), float2(0.0), maxCoord)));
            float3 tap2 = safeUnpremul(contents.eval(clamp(sampleCoord - float2(bloomRadius, 0.0), float2(0.0), maxCoord)));
            float3 tap3 = safeUnpremul(contents.eval(clamp(sampleCoord + float2(0.0, bloomRadius), float2(0.0), maxCoord)));
            float3 tap4 = safeUnpremul(contents.eval(clamp(sampleCoord - float2(0.0, bloomRadius), float2(0.0), maxCoord)));
            float avgLuma = dot((tap1 + tap2 + tap3 + tap4) * 0.25, float3(0.299, 0.587, 0.114));
            float bloomIntensity = smoothstep(0.35, 0.92, avgLuma) * (0.16 + 0.42 * lockProgress) * beamMask;
            float3 bloomGlow = mix(isotopeCyan, lockGreen, lockProgress * 0.6) * bloomIntensity;

            // Subtle bright optical ring at the UV beam boundary
            float ringDelta = (normDist - 0.94) / 0.07;
            float ring = exp(-(ringDelta * ringDelta)) * (0.18 + 0.14 * lockProgress);
            float3 ringTint = mix(uvViolet, isotopeCyan, 0.65) * ring;

            float3 finalRgb = mix(ambientRgb, uvTinted + speckle, beamMask) + bloomGlow + ringTint;
            finalRgb = clamp(finalRgb, 0.0, 1.0);
            return half4(half3(finalRgb * alpha), half(alpha));
        }
    """

    const val FILM_GATE_DEFOCUS: String = """
        uniform shader contents;
        uniform float2 resolution;
        uniform float clarity;
        uniform float contrast;
        uniform float frameSeed;
        uniform float time;

        float hash21(float2 p) {
            p = fract(p * float2(234.34, 435.345));
            p += dot(p, p + 34.23);
            return fract(p.x * p.y);
        }

        float3 safeUnpremul(half4 c) {
            return c.a > 0.0001 ? float3(c.rgb) / float(c.a) : float3(0.0);
        }

        half4 main(float2 fragCoord) {
            float2 res = max(resolution, float2(1.0));
            float2 maxCoord = max(res - float2(1.0), float2(0.0));
            float2 uv = fragCoord / res;

            float clampedClarity = clamp(clarity, 0.0, 1.0);
            float defocus = 1.0 - clampedClarity;
            float blurRadius = defocus * defocus * 7.5;

            half4 centerTap = contents.eval(clamp(fragCoord, float2(0.0), maxCoord));
            float alpha = float(centerTap.a);
            float3 rgb = safeUnpremul(centerTap);

            if (blurRadius > 0.15) {
                float3 acc = rgb * 0.24;
                float r1 = blurRadius;
                float r2 = blurRadius * 0.7071;

                acc += safeUnpremul(contents.eval(clamp(fragCoord + float2(r1, 0.0), float2(0.0), maxCoord))) * 0.10;
                acc += safeUnpremul(contents.eval(clamp(fragCoord - float2(r1, 0.0), float2(0.0), maxCoord))) * 0.10;
                acc += safeUnpremul(contents.eval(clamp(fragCoord + float2(0.0, r1), float2(0.0), maxCoord))) * 0.10;
                acc += safeUnpremul(contents.eval(clamp(fragCoord - float2(0.0, r1), float2(0.0), maxCoord))) * 0.10;
                acc += safeUnpremul(contents.eval(clamp(fragCoord + float2(r2, r2), float2(0.0), maxCoord))) * 0.09;
                acc += safeUnpremul(contents.eval(clamp(fragCoord + float2(-r2, r2), float2(0.0), maxCoord))) * 0.09;
                acc += safeUnpremul(contents.eval(clamp(fragCoord + float2(r2, -r2), float2(0.0), maxCoord))) * 0.09;
                acc += safeUnpremul(contents.eval(clamp(fragCoord + float2(-r2, -r2), float2(0.0), maxCoord))) * 0.09;
                rgb = acc;
            }

            // Subtle R/B chromatic aberration when out of focus
            float chromaPx = defocus * 3.8;
            if (chromaPx > 0.08) {
                float2 shift = float2(chromaPx, chromaPx * 0.25);
                float rChan = safeUnpremul(contents.eval(clamp(fragCoord + shift, float2(0.0), maxCoord))).r;
                float bChan = safeUnpremul(contents.eval(clamp(fragCoord - shift, float2(0.0), maxCoord))).b;
                rgb.r = mix(rgb.r, rChan, 0.55);
                rgb.b = mix(rgb.b, bChan, 0.55);
            }

            // Film contrast response
            rgb = clamp((rgb - 0.5) * contrast + 0.5, 0.0, 1.0);

            // Animated 35mm film grain & subtle projector gate flicker
            float gateTick = floor(time * 16.0) + frameSeed * 13.0;
            float grain = (hash21(floor(fragCoord * 0.75) + gateTick * 7.13) - 0.5);
            float grainStrength = mix(0.032, 0.11, defocus);
            float flicker = (hash21(float2(gateTick, frameSeed + 1.7)) - 0.5) * mix(0.015, 0.055, defocus);
            rgb += grain * grainStrength + flicker;

            // Crisp warm/cyan archival lock sheen as clarity approaches 1.0
            float lockSheen = smoothstep(0.84, 1.0, clampedClarity);
            float sheenBand = smoothstep(0.0, 1.0, 1.0 - abs((uv.x + uv.y * 0.35) - 0.65));
            rgb += mix(float3(0.04, 0.06, 0.07), float3(0.06, 0.05, 0.02), uv.x) * (lockSheen * sheenBand * 0.45);

            // Subtle 35mm gate edge vignette
            float2 centered = (uv - 0.5) * 2.0;
            float vig = 1.0 - smoothstep(0.75, 1.48, length(centered)) * 0.24;
            rgb = clamp(rgb * vig, 0.0, 1.0);

            return half4(half3(rgb * alpha), half(alpha));
        }
    """

    const val CRT_OSCILLOSCOPE: String = """
        uniform shader contents;
        uniform float2 resolution;
        uniform float lockScore;
        uniform float locked;
        uniform float time;

        float hash21(float2 p) {
            p = fract(p * float2(127.1, 311.7));
            p += dot(p, p + 19.19);
            return fract(p.x * p.y);
        }

        float3 safeUnpremul(half4 c) {
            return c.a > 0.0001 ? float3(c.rgb) / float(c.a) : float3(0.0);
        }

        half4 main(float2 fragCoord) {
            float2 res = max(resolution, float2(1.0));
            float2 maxCoord = max(res - float2(1.0), float2(0.0));
            float2 uv = fragCoord / res;

            float staticLevel = (1.0 - clamp(lockScore, 0.0, 1.0)) * (1.0 - clamp(locked, 0.0, 1.0) * 0.90);

            // Subtle horizontal RF line jitter when signal is unlocked
            float lineNoise = hash21(float2(floor(fragCoord.y * 0.5), floor(time * 24.0))) - 0.5;
            float jitterX = lineNoise * staticLevel * 4.0;
            float2 sampleCoord = clamp(fragCoord + float2(jitterX, 0.0), float2(0.0), maxCoord);

            half4 centerTap = contents.eval(sampleCoord);
            float alpha = float(centerTap.a);
            float3 rgb = safeUnpremul(centerTap);

            // Phosphor bloom on bright waveform pixels
            float r = 2.6;
            float3 n1 = safeUnpremul(contents.eval(clamp(sampleCoord + float2(r, 0.0), float2(0.0), maxCoord)));
            float3 n2 = safeUnpremul(contents.eval(clamp(sampleCoord - float2(r, 0.0), float2(0.0), maxCoord)));
            float3 n3 = safeUnpremul(contents.eval(clamp(sampleCoord + float2(0.0, r), float2(0.0), maxCoord)));
            float3 n4 = safeUnpremul(contents.eval(clamp(sampleCoord - float2(0.0, r), float2(0.0), maxCoord)));
            float3 bloomAvg = (n1 + n2 + n3 + n4) * 0.25;
            float bloomLuma = dot(bloomAvg, float3(0.299, 0.587, 0.114));
            float bloomMask = smoothstep(0.28, 0.92, bloomLuma);

            float3 nominalGreen = float3(0.29, 0.87, 0.50);
            float3 phosphorTint = mix(bloomAvg, nominalGreen, 0.28 + 0.35 * clamp(locked, 0.0, 1.0));
            rgb += phosphorTint * (bloomMask * (0.32 + 0.22 * clamp(locked, 0.0, 1.0)));

            // Fine horizontal CRT scanlines
            float scanline = 0.92 + 0.08 * sin(fragCoord.y * 2.0943951);
            rgb *= scanline;

            // Animated RF static snow proportional to unlock amount
            float rfStatic = (hash21(floor(fragCoord * 0.8) + floor(time * 30.0) * 11.3) - 0.5) * 0.22 * staticLevel;
            rgb += float3(rfStatic * 0.85, rfStatic, rfStatic * 0.90);

            // Subtle CRT glass edge vignette
            float2 centered = (uv - 0.5) * 2.0;
            float vig = 1.0 - smoothstep(0.72, 1.45, length(centered)) * 0.28;
            rgb = clamp(rgb * vig, 0.0, 1.0);

            return half4(half3(rgb * alpha), half(alpha));
        }
    """

    const val OPTICAL_LOUPE: String = """
        uniform shader contents;
        uniform float2 resolution;
        uniform float zoomAmount;

        float3 safeUnpremul(half4 c) {
            return c.a > 0.0001 ? float3(c.rgb) / float(c.a) : float3(0.0);
        }

        half4 main(float2 fragCoord) {
            float2 res = max(resolution, float2(1.0));
            float2 maxCoord = max(res - float2(1.0), float2(0.0));
            float2 uv = fragCoord / res;

            float2 centered = (uv - 0.5) * 2.0;
            float dist = length(centered);

            // Center 60% (dist <= 0.60) remains 100% untouched and razor-sharp
            float zoom = clamp(zoomAmount, 0.0, 1.0);
            float edgeMask = smoothstep(0.60, 1.20, dist) * zoom;

            float2 radialDir = dist > 0.001 ? (centered / dist) : float2(0.0);
            float2 refractOffset = radialDir * (edgeMask * 0.022) * res;
            float2 baseCoord = clamp(fragCoord - refractOffset, float2(0.0), maxCoord);

            half4 centerTap = contents.eval(baseCoord);
            float alpha = float(centerTap.a);
            float3 rgb = safeUnpremul(centerTap);

            // Micro-chromatic rim fringe strictly in the periphery
            if (edgeMask > 0.001) {
                float2 chromaShift = radialDir * (edgeMask * 2.8);
                float rChan = safeUnpremul(contents.eval(clamp(baseCoord + chromaShift, float2(0.0), maxCoord))).r;
                float bChan = safeUnpremul(contents.eval(clamp(baseCoord - chromaShift, float2(0.0), maxCoord))).b;
                rgb = float3(rChan, rgb.g, bChan);
            }

            // Warm amber optical glass bevel & peripheral vignette
            float vigMask = smoothstep(0.64, 1.38, dist) * zoom;
            float3 warmAmber = float3(0.96, 0.65, 0.14);
            float rimDelta = (dist - 0.98) / 0.14;
            float rimGlow = exp(-(rimDelta * rimDelta)) * zoom * 0.09;
            rgb = rgb * (1.0 - vigMask * 0.34) + warmAmber * rimGlow;
            rgb = clamp(rgb, 0.0, 1.0);

            return half4(half3(rgb * alpha), half(alpha));
        }
    """

    const val CRT_SCANLINE_OVERLAY: String = """
        uniform float2 resolution;
        uniform float lineAlpha;
        uniform float vignetteAlpha;
        uniform float time;

        half4 main(float2 fragCoord) {
            float2 res = max(resolution, float2(1.0));
            float2 uv = fragCoord / res;

            // Crisp GPU horizontal scanlines (~3px pitch)
            float wave = 0.5 + 0.5 * sin(fragCoord.y * 2.0943951);
            float scanDark = smoothstep(0.35, 0.95, wave) * clamp(lineAlpha, 0.0, 0.5);

            // Faint phosphor corner vignette (center stays completely clear)
            float2 centered = (uv - 0.5) * 2.0;
            float vig = smoothstep(0.68, 1.44, length(centered)) * clamp(vignetteAlpha, 0.0, 0.8);

            // Optional slow phosphor roll-bar when time >= 0.0
            float rollGlow = 0.0;
            if (time >= 0.0) {
                float rollPos = fract(uv.y - time * 0.09);
                float rollDelta = (rollPos - 0.5) / 0.055;
                rollGlow = exp(-(rollDelta * rollDelta)) * 0.028;
            }

            float darkAlpha = clamp(scanDark + vig, 0.0, 0.85);
            float outAlpha = clamp(darkAlpha + rollGlow, 0.0, 0.90);
            float3 phosphorMint = float3(0.37, 0.92, 0.83);
            float3 premulRgb = phosphorMint * rollGlow;

            return half4(half3(premulRgb), half(outAlpha));
        }
    """

    const val MANILA_PAPER_GRAIN: String = """
        uniform float2 resolution;
        uniform float4 baseColor;
        uniform float grainStrength;
        uniform float edgeWearStrength;

        float hash21(float2 p) {
            p = fract(p * float2(127.1, 311.7));
            p += dot(p, p + 41.23);
            return fract(p.x * p.y);
        }

        float valueNoise(float2 p) {
            float2 i = floor(p);
            float2 f = fract(p);
            float2 u = f * f * (3.0 - 2.0 * f);
            float a = hash21(i);
            float b = hash21(i + float2(1.0, 0.0));
            float c = hash21(i + float2(0.0, 1.0));
            float d = hash21(i + float2(1.0, 1.0));
            return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
        }

        half4 main(float2 fragCoord) {
            float2 res = max(resolution, float2(1.0));
            float2 uv = fragCoord / res;

            // Fine isotropic speckle + subtle elongated paper fibers
            float fineGrain = hash21(floor(fragCoord * 0.85)) - 0.5;
            float hFiber = valueNoise(fragCoord * float2(0.045, 0.28)) - 0.5;
            float vFiber = valueNoise(fragCoord * float2(0.26, 0.05) + 19.3) - 0.5;
            float fiberPattern = fineGrain * 0.55 + hFiber * 0.28 + vFiber * 0.17;

            float gStrength = clamp(grainStrength, 0.0, 0.25);
            float eStrength = clamp(edgeWearStrength, 0.0, 0.50);

            // Gentle aged edge darkening around card perimeter, preserving interior ink contrast
            float2 edgeDist = abs(uv - 0.5) * 2.0;
            float edgeFactor = smoothstep(0.62, 1.08, max(edgeDist.x, edgeDist.y)) * 0.65
                + smoothstep(0.75, 1.38, length(edgeDist)) * 0.35;
            float3 agedUmber = float3(0.74, 0.65, 0.50);

            float3 paperRgb = baseColor.rgb + float3(fiberPattern * gStrength);
            paperRgb = mix(paperRgb, paperRgb * agedUmber, edgeFactor * eStrength);
            paperRgb = clamp(paperRgb, 0.0, 1.0);

            float alpha = clamp(baseColor.a, 0.0, 1.0);
            return half4(half3(paperRgb * alpha), half(alpha));
        }
    """
}
