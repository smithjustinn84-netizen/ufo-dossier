#!/usr/bin/env python3
# /// script
# requires-python = ">=3.10"
# dependencies = [
#   "numpy>=1.26",
#   "scipy>=1.12",
# ]
# ///
"""Procedurally synthesize retro 1990s intelligence field-terminal SFX.

Outputs 12 16-bit PCM stereo 44.1 kHz WAV files into composeApp/src/androidMain/res/raw/,
normalized to -3 dBFS with pop-free envelopes. Each effect is synthesized dry in mono and
then placed in a small synthetic stereo room (`spatialize`) so the deck sounds like one
physical space instead of a set of unrelated bleeps.

Run with `uv run scripts/synthesize_sfx.py` (dependencies are declared inline above).
The looping score lives in the companion `scripts/synthesize_music.py`.
"""

from __future__ import annotations

import math
import wave
from pathlib import Path

import numpy as np
from scipy import signal

SAMPLE_RATE = 44_100
TARGET_PEAK_DB = -3.0
TARGET_PEAK_LINEAR = 10.0 ** (TARGET_PEAK_DB / 20.0)  # ~0.70794578

REPO_ROOT = Path(__file__).resolve().parent.parent
OUTPUT_DIR = REPO_ROOT / "composeApp" / "src" / "androidMain" / "res" / "raw"


def make_time(duration_ms: float) -> np.ndarray:
    n_samples = int(round(SAMPLE_RATE * duration_ms / 1000.0))
    return np.arange(n_samples, dtype=np.float64) / SAMPLE_RATE


def butter_filter(
    audio: np.ndarray,
    cutoff_hz: float | tuple[float, float],
    btype: str,
    order: int = 4,
) -> np.ndarray:
    nyq = SAMPLE_RATE / 2.0
    if isinstance(cutoff_hz, tuple):
        wn = (cutoff_hz[0] / nyq, cutoff_hz[1] / nyq)
    else:
        wn = cutoff_hz / nyq
    sos = signal.butter(order, wn, btype=btype, output="sos")
    return signal.sosfilt(sos, audio)


def apply_fade(audio: np.ndarray, fade_in_ms: float, fade_out_ms: float) -> np.ndarray:
    out = audio.copy()
    n = len(out)
    n_in = min(int(round(SAMPLE_RATE * fade_in_ms / 1000.0)), n // 2)
    n_out = min(int(round(SAMPLE_RATE * fade_out_ms / 1000.0)), n // 2)
    if n_in > 0:
        # Raised-cosine fade-in for zero slope discontinuity
        ramp_in = 0.5 * (1.0 - np.cos(np.linspace(0.0, np.pi, n_in)))
        out[:n_in] *= ramp_in
    if n_out > 0:
        ramp_out = 0.5 * (1.0 + np.cos(np.linspace(0.0, np.pi, n_out)))
        out[-n_out:] *= ramp_out
    # Enforce exact zero endpoints
    if n > 0:
        out[0] = 0.0
        out[-1] = 0.0
    return out


def remove_dc(audio: np.ndarray) -> np.ndarray:
    return audio - np.mean(audio)


def normalize_dbfs(audio: np.ndarray, target_db: float = TARGET_PEAK_DB) -> np.ndarray:
    peak = float(np.max(np.abs(audio)))
    if peak < 1e-12:
        return audio
    target_linear = 10.0 ** (target_db / 20.0)
    return audio * (target_linear / peak)


def spatialize(
    mono: np.ndarray,
    rng: np.random.Generator,
    *,
    decay_ms: float,
    wet: float,
    tail_ms: float,
    predelay_ms: float = 6.0,
    tone_hz: float = 5200.0,
) -> np.ndarray:
    """Places a dry mono effect in a synthetic stereo room and returns a (2, n) array.

    The room is an exponentially decaying, band-limited noise impulse response, generated
    independently per channel so the tail is wide while the dry signal stays dead centre.
    """
    n_tail = int(round(SAMPLE_RATE * tail_ms / 1000.0))
    dry = np.concatenate([mono, np.zeros(n_tail)])
    n_ir = max(int(round(SAMPLE_RATE * decay_ms * 5.0 / 1000.0)), 64)
    t_ir = np.arange(n_ir, dtype=np.float64) / SAMPLE_RATE

    channels = []
    for ch in range(2):
        ir = rng.standard_normal(n_ir) * np.exp(-t_ir / (decay_ms / 1000.0))
        ir = butter_filter(ir, (260.0, tone_hz), "bandpass", order=2)
        ir /= math.sqrt(float(np.sum(ir ** 2))) + 1e-12
        n_pre = int(round(SAMPLE_RATE * (predelay_ms + 2.5 * ch) / 1000.0))
        ir = np.concatenate([np.zeros(n_pre), ir])
        wet_sig = signal.fftconvolve(dry, ir)[: len(dry)]
        channels.append(dry + wet * wet_sig)

    stereo = np.stack(channels)
    n_fade = min(int(round(SAMPLE_RATE * 0.030)), stereo.shape[1] // 2)
    stereo[:, -n_fade:] *= 0.5 * (1.0 + np.cos(np.linspace(0.0, np.pi, n_fade)))
    stereo[:, 0] = 0.0
    stereo[:, -1] = 0.0
    stereo -= np.mean(stereo, axis=1, keepdims=True)
    return normalize_dbfs(stereo, TARGET_PEAK_DB)


def save_wav_16bit(
    path: Path,
    audio: np.ndarray,
    sample_rate: int = SAMPLE_RATE,
) -> dict[str, float | int]:
    """Writes a mono (n,) or stereo (2, n) float array as 16-bit PCM."""
    n_channels = 1 if audio.ndim == 1 else audio.shape[0]
    frames = audio if audio.ndim == 1 else audio.T
    pcm = np.clip(np.round(frames * 32767.0), -32768, 32767).astype("<i2")
    with wave.open(str(path), "wb") as wf:
        wf.setnchannels(n_channels)
        wf.setsampwidth(2)
        wf.setframerate(sample_rate)
        wf.writeframes(pcm.tobytes())

    peak_linear = float(np.max(np.abs(pcm)) / 32767.0)
    rms_linear = float(np.sqrt(np.mean((pcm.astype(np.float64) / 32767.0) ** 2)))
    peak_db = 20.0 * math.log10(max(peak_linear, 1e-12))
    rms_db = 20.0 * math.log10(max(rms_linear, 1e-12))
    duration_ms = 1000.0 * pcm.shape[0] / sample_rate
    return {
        "samples": pcm.shape[0],
        "sample_rate": sample_rate,
        "duration_ms": duration_ms,
        "peak_db": peak_db,
        "rms_db": rms_db,
        "bytes": path.stat().st_size,
    }


def synth_directive_tap(rng: np.random.Generator) -> np.ndarray:
    """80ms tactile mechanical microswitch click + subtle low-mid military key thud."""
    t = make_time(80.0)

    # 1. Primary microswitch snap (sharp transient + metallic resonance)
    noise_snap = butter_filter(rng.standard_normal(len(t)), (2100.0, 6800.0), "bandpass", order=3)
    env_snap = np.exp(-t / 0.0024)
    metallic_click = (
        0.55 * np.sin(2 * np.pi * 3150.0 * t) * np.exp(-t / 0.0020)
        + 0.35 * np.sin(2 * np.pi * 4950.0 * t) * np.exp(-t / 0.0014)
    )
    primary_click = (0.75 * noise_snap * env_snap) + metallic_click

    # 2. Secondary micro-bounce at 13ms (characteristic of heavy leaf-spring switch)
    t2 = np.maximum(t - 0.013, 0.0)
    mask2 = (t >= 0.013).astype(np.float64)
    bounce_noise = butter_filter(rng.standard_normal(len(t)), (2600.0, 5800.0), "bandpass", order=2)
    bounce = mask2 * 0.28 * (
        0.6 * bounce_noise * np.exp(-t2 / 0.0018)
        + 0.4 * np.sin(2 * np.pi * 3600.0 * t2) * np.exp(-t2 / 0.0016)
    )

    # 3. Subtle low-mid key-bottoming chassis thud
    t_thud = np.maximum(t - 0.002, 0.0)
    thud_mask = (t >= 0.002).astype(np.float64)
    f_thud = 78.0 + (195.0 - 78.0) * np.exp(-t_thud / 0.011)
    phase_thud = 2 * np.pi * np.cumsum(f_thud) / SAMPLE_RATE
    thud = thud_mask * (
        0.72 * np.sin(phase_thud) * np.exp(-t_thud / 0.016)
        + 0.22 * np.sin(2.0 * phase_thud) * np.exp(-t_thud / 0.009)
    )
    thud = butter_filter(thud, 460.0, "lowpass", order=2)

    mix = 0.85 * primary_click + bounce + 0.65 * thud
    mix = remove_dc(mix)
    mix = apply_fade(mix, fade_in_ms=0.8, fade_out_ms=9.0)
    return normalize_dbfs(mix, TARGET_PEAK_DB)


def synth_token_tick(rng: np.random.Generator) -> np.ndarray:
    """25ms ultra-subtle, soft high-frequency CRT teletype/relay tick."""
    t = make_time(25.0)

    # Very gentle, damped high-mid tick without harsh upper-treble sibilance
    raw_noise = rng.standard_normal(len(t))
    soft_band = butter_filter(raw_noise, (2200.0, 4400.0), "bandpass", order=3)

    # Smooth soft attack (~1.5ms) and quick decay (~2.8ms) so RMS remains very low
    attack = 1.0 - np.exp(-t / 0.0012)
    decay = np.exp(-t / 0.0028)
    env = attack * decay

    relay_ping = (
        0.48 * np.sin(2 * np.pi * 3100.0 * t) * np.exp(-t / 0.0024)
        + 0.24 * np.sin(2 * np.pi * 1350.0 * t) * np.exp(-t / 0.0020)
    ) * attack

    mix = 0.65 * soft_band * env + 0.55 * relay_ping
    mix = butter_filter(mix, 5200.0, "lowpass", order=3)
    mix = remove_dc(mix)
    mix = apply_fade(mix, fade_in_ms=1.5, fade_out_ms=6.5)
    return normalize_dbfs(mix, TARGET_PEAK_DB)


def synth_redaction_unblack(rng: np.random.Generator) -> np.ndarray:
    """350ms heavy magnetic tape clunk followed by ascending dual-tone phosphor sweep."""
    t = make_time(350.0)

    # Phase 1 (0..105ms): Heavy magnetic tape deck solenoid clunk
    f_clunk = 48.0 + (158.0 - 48.0) * np.exp(-t / 0.016)
    phase_clunk = 2 * np.pi * np.cumsum(f_clunk) / SAMPLE_RATE
    clunk_body = np.sin(phase_clunk) * np.exp(-t / 0.025)
    clunk_noise = butter_filter(rng.standard_normal(len(t)), (320.0, 1750.0), "bandpass", order=3)
    clunk_mech = clunk_noise * np.exp(-t / 0.012)

    # Secondary latch engage at 32ms
    t_latch = np.maximum(t - 0.032, 0.0)
    latch_mask = (t >= 0.032).astype(np.float64)
    latch = latch_mask * (
        0.45 * np.sin(2 * np.pi * 920.0 * t_latch) * np.exp(-t_latch / 0.008)
        + 0.35 * butter_filter(rng.standard_normal(len(t)), (1400.0, 3800.0), "bandpass", order=2)
        * np.exp(-t_latch / 0.006)
    )
    tape_clunk = 0.95 * clunk_body + 0.55 * clunk_mech + 0.45 * latch

    # Phase 2 (70..350ms): Ascending dual-tone CRT phosphor sweep
    sweep_start = 0.070
    sweep_dur = 0.280
    ts = np.maximum(t - sweep_start, 0.0)
    u = np.clip(ts / sweep_dur, 0.0, 1.0)
    sweep_mask = (t >= sweep_start).astype(np.float64)

    # Exponential pitch glide: base voice 360->860 Hz, harmonic fifth voice 540->1290 Hz
    f1 = 360.0 * ((860.0 / 360.0) ** (u ** 0.85))
    f2 = 540.0 * ((1290.0 / 540.0) ** (u ** 0.85))
    p1 = 2 * np.pi * np.cumsum(f1) / SAMPLE_RATE
    p2 = 2 * np.pi * np.cumsum(f2) / SAMPLE_RATE

    # Warm analog waveshape (soft-clipped sine+triangle blend)
    v1 = np.tanh(1.5 * (0.75 * np.sin(p1) + 0.25 * signal.sawtooth(p1, 0.5)))
    v2 = np.tanh(1.3 * (0.80 * np.sin(p2) + 0.20 * signal.sawtooth(p2, 0.5)))
    sweep_env = sweep_mask * (1.0 - np.exp(-ts / 0.018)) * np.exp(-np.maximum(ts - 0.14, 0.0) / 0.075)
    phosphor_sweep = butter_filter((0.62 * v1 + 0.42 * v2) * sweep_env, 3400.0, "lowpass", order=3)

    mix = 0.95 * tape_clunk + 0.72 * phosphor_sweep
    mix = remove_dc(mix)
    mix = apply_fade(mix, fade_in_ms=1.5, fade_out_ms=26.0)
    return normalize_dbfs(mix, TARGET_PEAK_DB)


def synth_artifact_inspect(rng: np.random.Generator) -> np.ndarray:
    """220ms crisp manila folder paper slide mixed with short metallic latch click."""
    t = make_time(220.0)

    # 1. Manila folder cardstock slide (0..185ms): two textured friction bands
    white = rng.standard_normal(len(t))
    # Fibrous body band + crisp paper edge band
    paper_body = butter_filter(white, (850.0, 3400.0), "bandpass", order=3)
    paper_edge = butter_filter(rng.standard_normal(len(t)), (4200.0, 7600.0), "bandpass", order=3)

    # Natural sliding friction envelope with subtle texture modulation
    u_slide = np.clip(t / 0.175, 0.0, 1.0)
    slide_env = np.sin(np.pi * u_slide) ** 1.35 * np.exp(-t / 0.12)
    micro_grain = 0.85 + 0.15 * np.sin(2 * np.pi * 68.0 * t + 0.4 * np.sin(2 * np.pi * 23.0 * t))
    paper_slide = (0.78 * paper_body + 0.34 * paper_edge) * slide_env * micro_grain

    # 2. Short metallic folder/binder latch click around 118ms
    t_click = np.maximum(t - 0.118, 0.0)
    click_mask = (t >= 0.118).astype(np.float64)
    latch_noise = butter_filter(rng.standard_normal(len(t)), (2400.0, 7800.0), "bandpass", order=3)
    latch_metal = (
        0.55 * np.sin(2 * np.pi * 2950.0 * t_click) * np.exp(-t_click / 0.0055)
        + 0.35 * np.sin(2 * np.pi * 5350.0 * t_click) * np.exp(-t_click / 0.0038)
        + 0.25 * np.sin(2 * np.pi * 240.0 * t_click) * np.exp(-t_click / 0.008)
    )
    latch = click_mask * (0.45 * latch_noise * np.exp(-t_click / 0.0030) + 0.72 * latch_metal)

    mix = 1.15 * paper_slide + np.tanh(0.85 * latch)
    mix = remove_dc(mix)
    mix = apply_fade(mix, fade_in_ms=4.0, fade_out_ms=22.0)
    return normalize_dbfs(mix, TARGET_PEAK_DB)


def synth_credibility_drop(rng: np.random.Generator) -> np.ndarray:
    """400ms tense low-frequency analog pulse drop (two descending saw/square steps through LPF)."""
    t = make_time(400.0)

    def analog_step(t_arr: np.ndarray, start_s: float, dur_s: float, f_start: float, f_end: float) -> np.ndarray:
        local_t = np.maximum(t_arr - start_s, 0.0)
        active = ((t_arr >= start_s) & (t_arr < start_s + dur_s)).astype(np.float64)
        # Smooth pitch sag across the step
        freq = f_end + (f_start - f_end) * np.exp(-local_t / (dur_s * 0.45))
        phase = 2 * np.pi * np.cumsum(freq) / SAMPLE_RATE

        # Blend square (35% pulse) + sawtooth + sub-sine weight
        pulse = np.where((phase % (2 * np.pi)) < (2 * np.pi * 0.35), 1.0, -1.0)
        saw = signal.sawtooth(phase)
        sub = np.sin(0.5 * phase)
        osc = 0.50 * pulse + 0.38 * saw + 0.25 * sub

        # Envelope with crisp 6ms attack and natural release tail
        env_attack = 1.0 - np.exp(-local_t / 0.006)
        env_decay = np.exp(-local_t / (dur_s * 0.72))
        release_start = start_s + dur_s - 0.025
        env_rel = np.where(t_arr > release_start, np.clip((start_s + dur_s - t_arr) / 0.025, 0.0, 1.0), 1.0)
        return osc * active * env_attack * env_decay * env_rel

    # Step 1 (F3 ~ 174.6 Hz sagging slightly) -> Step 2 (B2 ~ 123.5 Hz, ominous tritone drop)
    step1 = analog_step(t, start_s=0.005, dur_s=0.175, f_start=176.0, f_end=171.0)
    step2 = analog_step(t, start_s=0.175, dur_s=0.220, f_start=124.5, f_end=116.0)

    raw = step1 + 1.08 * step2
    # Warm 4th-order Butterworth low-pass filter to remove harsh digital aliasing
    filtered = butter_filter(raw, 620.0, "lowpass", order=4)
    # Gentle analog saturation
    filtered = np.tanh(1.25 * filtered)
    # Very subtle tape floor grit during tone
    grit = butter_filter(rng.standard_normal(len(t)), (180.0, 900.0), "bandpass", order=2) * 0.015

    mix = remove_dc(filtered + grit)
    mix = apply_fade(mix, fade_in_ms=4.0, fade_out_ms=34.0)
    return normalize_dbfs(mix, TARGET_PEAK_DB)


def synth_anomaly_alert(rng: np.random.Generator) -> np.ndarray:
    """650ms classic 1990s radar/sonar double-ping with subtle analog tape warble."""
    t = make_time(650.0)

    # Analog tape wow (5.2 Hz) + flutter (18.5 Hz) pitch modulation
    warble = 1.0 + 0.0065 * np.sin(2 * np.pi * 5.2 * t) + 0.0018 * np.sin(2 * np.pi * 18.5 * t + 0.7)

    def sonar_ping(start_s: float, base_hz: float, decay_s: float, amp: float) -> np.ndarray:
        lt = np.maximum(t - start_s, 0.0)
        mask = (t >= start_s).astype(np.float64)
        f_inst = base_hz * warble
        phase = 2 * np.pi * np.cumsum(f_inst) / SAMPLE_RATE

        # Pure resonant sonar core + subtle 2nd/3rd harmonics
        tone = (
            1.00 * np.sin(phase)
            + 0.18 * np.sin(2.0 * phase) * np.exp(-lt / (decay_s * 0.6))
            + 0.06 * np.sin(3.0 * phase) * np.exp(-lt / (decay_s * 0.4))
        )
        # Soft CRT/radar glass-ping transient at onset
        onset = (1.0 - np.exp(-lt / 0.0035)) * np.exp(-lt / decay_s)
        return amp * mask * tone * onset

    # Double ping: 1220 Hz at 10ms, 1340 Hz at 245ms (classic surveillance radar alert interval)
    ping1 = sonar_ping(start_s=0.010, base_hz=1220.0, decay_s=0.105, amp=0.90)
    ping2 = sonar_ping(start_s=0.245, base_hz=1340.0, decay_s=0.145, amp=1.00)

    # Subtle analog tape hiss bed under the signal
    hiss = butter_filter(rng.standard_normal(len(t)), (1200.0, 4800.0), "bandpass", order=2)
    hiss_env = np.clip(np.abs(ping1) + np.abs(ping2), 0.05, 1.0)
    tape_bed = 0.018 * hiss * hiss_env

    mix = np.tanh(1.1 * (ping1 + ping2)) + tape_bed
    mix = remove_dc(mix)
    mix = apply_fade(mix, fade_in_ms=3.0, fade_out_ms=36.0)
    return normalize_dbfs(mix, TARGET_PEAK_DB)


def synth_geiger_burst(rng: np.random.Generator) -> np.ndarray:
    """500ms randomized cluster of 7 sharp Geiger-Muller static clicks."""
    t = make_time(500.0)
    out = np.zeros_like(t)

    # Deterministic-random burst of 7 irregular clicks (6-8 range) with authentic Poisson clustering
    click_times_ms = np.array([18.0, 62.0, 88.0, 174.0, 232.0, 348.0, 412.0])
    # Add small deterministic jitter (±5ms) for natural feel
    click_times_s = (click_times_ms + rng.uniform(-5.0, 5.0, size=len(click_times_ms))) / 1000.0
    click_amps = rng.uniform(0.62, 1.0, size=len(click_times_s))
    click_amps[2] = 1.0  # Ensure clear full-scale reference click

    for start_s, amp in zip(click_times_s, click_amps):
        idx = int(round(start_s * SAMPLE_RATE))
        click_len = int(round(0.0055 * SAMPLE_RATE))  # 5.5ms per tube discharge
        if idx + click_len >= len(out):
            continue
        tc = np.arange(click_len, dtype=np.float64) / SAMPLE_RATE

        # Sharp ionizing tube discharge impulse + high-frequency electrostatic snap
        burst_noise = rng.standard_normal(click_len)
        hi_center = float(rng.uniform(2200.0, 3600.0))
        hi_top = float(rng.uniform(7500.0, 10500.0))
        click_sig = butter_filter(burst_noise, (hi_center, hi_top), "bandpass", order=2)

        # Add bipolar DC-free needle spike at t=0..0.4ms
        spike = np.sin(2 * np.pi * 4200.0 * tc) * np.exp(-tc / 0.00045)
        env = (1.0 - np.exp(-tc / 0.00018)) * np.exp(-tc / 0.00085)

        grain = amp * (0.75 * click_sig * env + 0.55 * spike)
        grain -= np.mean(grain)
        out[idx : idx + click_len] += grain

    mix = remove_dc(out)
    mix = apply_fade(mix, fade_in_ms=2.0, fade_out_ms=16.0)
    return normalize_dbfs(mix, TARGET_PEAK_DB)


def synth_case_closed(rng: np.random.Generator) -> np.ndarray:
    """2.2s ink-stamp thud, swelling D-minor synth chord that lifts to D major, and a bell arpeggio."""
    t = make_time(2200.0)

    # Phase 1 (0..160ms): Heavy rubber-on-manila ink-stamp thud ("CLASSIFIED / FILED")
    f_stamp = 40.0 + (150.0 - 40.0) * np.exp(-t / 0.018)
    phase_stamp = 2 * np.pi * np.cumsum(f_stamp) / SAMPLE_RATE
    stamp_sub = np.sin(phase_stamp) * np.exp(-t / 0.034)

    slap_noise = butter_filter(rng.standard_normal(len(t)), (260.0, 2200.0), "bandpass", order=3)
    stamp_slap = slap_noise * np.exp(-t / 0.011)

    # Mechanical self-inking frame rebound click at 88ms
    t_reb = np.maximum(t - 0.088, 0.0)
    reb_mask = (t >= 0.088).astype(np.float64)
    rebound = reb_mask * 0.24 * (
        butter_filter(rng.standard_normal(len(t)), (1600.0, 4800.0), "bandpass", order=2) * np.exp(-t_reb / 0.005)
        + 0.4 * np.sin(2 * np.pi * 1850.0 * t_reb) * np.exp(-t_reb / 0.004)
    )
    stamp = 1.05 * stamp_sub + 0.65 * stamp_slap + rebound

    # Phase 2: detuned analog chord. D3-A3-F4 (minor) whose third lifts to F#4 at 0.95s: case resolved.
    lift_s = 0.95
    chord_notes = [
        (0.135, 73.42, 73.42, 0.34),    # D2 foundation
        (0.135, 146.83, 146.83, 0.40),  # D3
        (0.170, 220.00, 220.00, 0.34),  # A3
        (0.205, 349.23, 369.99, 0.32),  # F4 -> F#4
    ]
    synth_sum = np.zeros_like(t)
    for onset_s, f_from, f_to, voice_amp in chord_notes:
        lt = np.maximum(t - onset_s, 0.0)
        mask = (t >= onset_s).astype(np.float64)
        glide = 1.0 / (1.0 + np.exp(-(t - lift_s) / 0.035))
        freq = f_from + (f_to - f_from) * glide
        voice = np.zeros_like(t)
        for cents in (-6.0, 0.0, 6.0):
            phase = 2 * np.pi * np.cumsum(freq * 2.0 ** (cents / 1200.0)) / SAMPLE_RATE
            voice += 0.55 * signal.sawtooth(phase) + 0.45 * signal.sawtooth(phase, 0.5)
        env = (1.0 - np.exp(-lt / 0.045)) * np.exp(-lt / 0.95)
        synth_sum += voice_amp * mask * (voice / 3.0) * env

    # Filter opens on the lift, then closes into the tail
    bright = butter_filter(synth_sum, 2400.0, "lowpass", order=3)
    dark = butter_filter(synth_sum, 620.0, "lowpass", order=4)
    open_amt = 0.35 * np.exp(-np.maximum(t - 0.135, 0.0) / 0.30) + 0.65 * np.exp(-((t - lift_s - 0.12) / 0.34) ** 2)
    synth_chord = np.tanh(1.5 * (open_amt * bright + (1.0 - open_amt) * dark))

    # Phase 3: FM bell arpeggio answering the lift (A4 - D5 - F#5 - A5)
    bells = np.zeros_like(t)
    for onset_s, freq_hz, amp in [(0.98, 440.0, 0.50), (1.10, 587.33, 0.55), (1.22, 739.99, 0.60), (1.36, 880.0, 0.70)]:
        lt = np.maximum(t - onset_s, 0.0)
        mask = (t >= onset_s).astype(np.float64)
        index = 2.4 * np.exp(-lt / 0.16)
        tone = np.sin(2 * np.pi * freq_hz * lt + index * np.sin(2 * np.pi * freq_hz * 3.5 * lt))
        bells += amp * mask * tone * (1.0 - np.exp(-lt / 0.003)) * np.exp(-lt / 0.42)

    mix = 0.85 * np.tanh(1.2 * stamp) + 0.90 * synth_chord + 0.34 * bells
    mix = remove_dc(mix)
    mix = apply_fade(mix, fade_in_ms=2.0, fade_out_ms=260.0)
    return normalize_dbfs(mix, TARGET_PEAK_DB)


def synth_radar_ping(rng: np.random.Generator) -> np.ndarray:
    """900ms single deep-scope sonar ping with two receding echoes."""
    t = make_time(900.0)

    def ping(start_s: float, amp: float, cutoff_hz: float) -> np.ndarray:
        lt = np.maximum(t - start_s, 0.0)
        mask = (t >= start_s).astype(np.float64)
        freq = 985.0 * (1.0 - 0.012 * (1.0 - np.exp(-lt / 0.12)))  # slight Doppler sag
        phase = 2 * np.pi * np.cumsum(freq) / SAMPLE_RATE
        tone = np.sin(phase) + 0.20 * np.sin(2.0 * phase) * np.exp(-lt / 0.06) + 0.05 * np.sin(3.01 * phase)
        body = mask * tone * (1.0 - np.exp(-lt / 0.002)) * np.exp(-lt / 0.19)
        return amp * butter_filter(body, cutoff_hz, "lowpass", order=2)

    transmit_click = butter_filter(rng.standard_normal(len(t)), (1800.0, 5200.0), "bandpass", order=2)
    transmit_click *= 0.22 * np.exp(-t / 0.0022)

    mix = ping(0.006, 1.0, 6000.0) + ping(0.236, 0.30, 2600.0) + ping(0.466, 0.11, 1500.0) + transmit_click
    mix = remove_dc(mix)
    mix = apply_fade(mix, fade_in_ms=1.0, fade_out_ms=90.0)
    return normalize_dbfs(mix, TARGET_PEAK_DB)


def synth_near_miss(rng: np.random.Generator) -> np.ndarray:
    """480ms unresolved two-note query (up a fourth, settling a semitone short): close, not verified."""
    t = make_time(480.0)
    warble = 1.0 + 0.004 * np.sin(2 * np.pi * 5.6 * t)

    def blip(start_s: float, dur_s: float, freq_hz: float, amp: float) -> np.ndarray:
        lt = np.maximum(t - start_s, 0.0)
        mask = (t >= start_s).astype(np.float64)
        phase = 2 * np.pi * np.cumsum(freq_hz * warble) / SAMPLE_RATE
        tone = 0.70 * signal.sawtooth(phase, 0.5) + 0.30 * np.sin(2.0 * phase)
        env = (1.0 - np.exp(-lt / 0.004)) * np.exp(-np.maximum(lt - dur_s * 0.35, 0.0) / (dur_s * 0.45))
        return amp * mask * tone * env

    # E5 -> A5 would resolve; landing on G#5 leaves the question hanging.
    mix = blip(0.004, 0.11, 659.25, 0.85) + blip(0.135, 0.11, 880.00, 0.95) + blip(0.270, 0.19, 830.61, 1.0)
    mix = butter_filter(mix, 3200.0, "lowpass", order=3)
    mix += 0.012 * butter_filter(rng.standard_normal(len(t)), (1200.0, 4200.0), "bandpass", order=2)
    mix = remove_dc(mix)
    mix = apply_fade(mix, fade_in_ms=2.0, fade_out_ms=40.0)
    return normalize_dbfs(mix, TARGET_PEAK_DB)


def synth_word_extract(rng: np.random.Generator) -> np.ndarray:
    """150ms paper nick + quick rising phosphor chirp as a keyword is lifted into the word bank."""
    t = make_time(150.0)

    nick = butter_filter(rng.standard_normal(len(t)), (2400.0, 7200.0), "bandpass", order=3)
    nick *= np.exp(-t / 0.004) + 0.35 * np.exp(-((t - 0.022) / 0.012) ** 2)

    u = np.clip((t - 0.018) / 0.075, 0.0, 1.0)
    freq = 620.0 * (1480.0 / 620.0) ** (u ** 0.7)
    phase = 2 * np.pi * np.cumsum(freq) / SAMPLE_RATE
    lt = np.maximum(t - 0.018, 0.0)
    chirp = (t >= 0.018) * (np.sin(phase) + 0.25 * np.sin(2.0 * phase))
    chirp = chirp * (1.0 - np.exp(-lt / 0.006)) * np.exp(-np.maximum(lt - 0.05, 0.0) / 0.026)

    mix = 0.55 * nick + 0.80 * chirp
    mix = butter_filter(mix, 6200.0, "lowpass", order=3)
    mix = remove_dc(mix)
    mix = apply_fade(mix, fade_in_ms=1.0, fade_out_ms=22.0)
    return normalize_dbfs(mix, TARGET_PEAK_DB)


def synth_instrument_lock(rng: np.random.Generator) -> np.ndarray:
    """720ms relay clack, then two tones whose beating slows to a standstill as the signal locks."""
    t = make_time(720.0)

    # Relay / solenoid clack
    f_clack = 70.0 + 120.0 * np.exp(-t / 0.010)
    clack = np.sin(2 * np.pi * np.cumsum(f_clack) / SAMPLE_RATE) * np.exp(-t / 0.020)
    clack += 0.6 * butter_filter(rng.standard_normal(len(t)), (900.0, 4200.0), "bandpass", order=2) * np.exp(-t / 0.006)

    # Reference tone (A5) plus a hunting oscillator that converges onto it: the beat rate
    # falls from ~28 Hz to zero, which reads unmistakably as "tuned / locked".
    start_s = 0.045
    lt = np.maximum(t - start_s, 0.0)
    mask = (t >= start_s).astype(np.float64)
    offset_hz = 28.0 * np.exp(-lt / 0.085)
    ref_phase = 2 * np.pi * 880.0 * lt
    hunt_phase = 2 * np.pi * np.cumsum(880.0 + offset_hz * mask) / SAMPLE_RATE
    fifth = np.sin(2 * np.pi * 1320.0 * lt) * (1.0 / (1.0 + np.exp(-(lt - 0.26) / 0.02)))
    tone = 0.5 * np.sin(ref_phase) + 0.5 * np.sin(hunt_phase) + 0.10 * np.sin(2.0 * ref_phase) + 0.42 * fifth
    env = (1.0 - np.exp(-lt / 0.006)) * np.exp(-np.maximum(lt - 0.36, 0.0) / 0.10)
    lock_tone = mask * tone * env

    mix = 0.75 * np.tanh(1.2 * clack) + 0.85 * lock_tone
    mix = butter_filter(mix, 5200.0, "lowpass", order=3)
    mix = remove_dc(mix)
    mix = apply_fade(mix, fade_in_ms=1.5, fade_out_ms=60.0)
    return normalize_dbfs(mix, TARGET_PEAK_DB)


# (filename, synth, room decay ms, wet amount, tail ms). Short UI ticks stay nearly dry so
# rapid repeats don't smear; long narrative cues get a deeper bunker tail.
SFX_DECK = [
    ("sfx_directive_tap.wav", synth_directive_tap, 45.0, 0.16, 120.0),
    ("sfx_token_tick.wav", synth_token_tick, 30.0, 0.10, 60.0),
    ("sfx_word_extract.wav", synth_word_extract, 70.0, 0.20, 200.0),
    ("sfx_artifact_inspect.wav", synth_artifact_inspect, 90.0, 0.22, 280.0),
    ("sfx_geiger_burst.wav", synth_geiger_burst, 60.0, 0.16, 200.0),
    ("sfx_radar_ping.wav", synth_radar_ping, 320.0, 0.55, 900.0),
    ("sfx_instrument_lock.wav", synth_instrument_lock, 190.0, 0.34, 600.0),
    ("sfx_near_miss.wav", synth_near_miss, 170.0, 0.32, 520.0),
    ("sfx_anomaly_alert.wav", synth_anomaly_alert, 240.0, 0.42, 700.0),
    ("sfx_credibility_drop.wav", synth_credibility_drop, 200.0, 0.34, 600.0),
    ("sfx_redaction_unblack.wav", synth_redaction_unblack, 210.0, 0.36, 650.0),
    ("sfx_case_closed.wav", synth_case_closed, 380.0, 0.46, 900.0),
]


def main() -> None:
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
    rng = np.random.default_rng(19940719)

    print(f"Synthesizing {len(SFX_DECK)} 1990s field-terminal SFX into {OUTPUT_DIR}:\n")
    for filename, fn, decay_ms, wet, tail_ms in SFX_DECK:
        audio = spatialize(fn(rng), rng, decay_ms=decay_ms, wet=wet, tail_ms=tail_ms)
        out_path = OUTPUT_DIR / filename
        stats = save_wav_16bit(out_path, audio)
        print(
            f"  {filename:<28} "
            f"{stats['sample_rate']:5d} Hz | "
            f"{stats['duration_ms']:6.1f} ms | "
            f"peak {stats['peak_db']:6.2f} dBFS | "
            f"rms {stats['rms_db']:6.2f} dBFS | "
            f"{stats['bytes']:6d} bytes"
        )


if __name__ == "__main__":
    main()
