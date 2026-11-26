#!/usr/bin/env python3
# /// script
# requires-python = ">=3.10"
# dependencies = [
#   "numpy>=1.26",
# ]
# ///
"""Procedurally compose the UFO Dossier score: two seamless-looping stereo tracks.

- mus_title_theme.ogg   64s, 60 BPM, D minor. Title / case-archive theme: detuned analog pads,
                        an FM bell motif with ping-pong echo, a muted sequencer arpeggio.
- mus_investigation.ogg 96s. In-case underscore: a slow D drone that drifts through
                        Bb/D, Gm/D and Eb/D, sparse bells, a faint evidence-room clock.

Both tracks carry the CRT/bunker room tone (60 Hz hum + air) that used to be a separate loop.

Everything is rendered on a circular timeline: notes that ring past the end of the loop wrap
back to the start, and echo/reverb are circular (FFT) convolutions, so sample N-1 flows into
sample 0 with no click, dip, or cut-off tail.

Run with `uv run scripts/synthesize_music.py`. Needs `ffmpeg` with libopus on PATH to encode
the Ogg/Opus files Android plays; pass `--keep-wav` to also keep the lossless masters.
"""

from __future__ import annotations

import math
import shutil
import subprocess
import sys
import tempfile
import wave
from pathlib import Path

import numpy as np

SR = 48_000
TARGET_PEAK_DB = -4.0
OPUS_BITRATE = "96k"

REPO_ROOT = Path(__file__).resolve().parent.parent
OUTPUT_DIR = REPO_ROOT / "composeApp" / "src" / "androidMain" / "res" / "raw"


def midi_hz(note: float) -> float:
    return 440.0 * 2.0 ** ((note - 69.0) / 12.0)


def pan_gains(pan: float) -> tuple[float, float]:
    """Equal-power pan, -1 (left) .. +1 (right)."""
    angle = (pan + 1.0) * math.pi / 4.0
    return math.cos(angle), math.sin(angle)


class Loop:
    """A stereo buffer with circular (wrap-around) writes."""

    def __init__(self, seconds: float) -> None:
        self.n = int(round(SR * seconds))
        self.seconds = seconds
        self.buf = np.zeros((2, self.n))

    def add(self, sig: np.ndarray, start_s: float, pan: float = 0.0, gain: float = 1.0) -> None:
        """Mixes a mono (m,) or stereo (2, m) signal in at start_s, wrapping past the loop end."""
        if sig.ndim == 1:
            left, right = pan_gains(pan)
            sig = np.stack([sig * left, sig * right])
        start = int(round(start_s * SR)) % self.n
        pos = 0
        m = sig.shape[1]
        while pos < m:
            chunk = min(m - pos, self.n - start)
            self.buf[:, start : start + chunk] += gain * sig[:, pos : pos + chunk]
            pos += chunk
            start = 0

    def time(self) -> np.ndarray:
        return np.arange(self.n) / SR


# --------------------------------------------------------------------------------------
# Voices
# --------------------------------------------------------------------------------------

def pad_note(
    freq: float,
    dur_s: float,
    *,
    attack_s: float = 1.6,
    release_s: float = 2.6,
    cutoff_hz: float = 900.0,
    detune_cents: tuple[float, ...] = (-9.0, 0.0, 8.0),
) -> np.ndarray:
    """Detuned band-limited saw stack (additive, so alias-free) with a slow swell. Returns stereo."""
    n = int(round((dur_s + release_s) * SR))
    t = np.arange(n) / SR
    env = np.minimum(t / attack_s, 1.0) ** 1.5
    rel = np.clip((dur_s + release_s - t) / release_s, 0.0, 1.0) ** 2
    env = env * rel
    out = np.zeros((2, n))
    pans = np.linspace(-0.8, 0.8, len(detune_cents))
    for cents, pan in zip(detune_cents, pans):
        f = freq * 2.0 ** (cents / 1200.0)
        voice = np.zeros(n)
        k = 1
        while k * f < min(cutoff_hz * 5.0, 9000.0):
            amp = (1.0 / k) / (1.0 + (k * f / cutoff_hz) ** 2)
            voice += amp * np.sin(2 * np.pi * k * f * t + 1.7 * k * (cents + 10.0))
            k += 1
        left, right = pan_gains(pan)
        out[0] += left * voice
        out[1] += right * voice
    return out * env / len(detune_cents)


def bell(freq: float, *, decay_s: float = 1.7, bright: float = 2.2) -> np.ndarray:
    """Glassy two-operator FM bell / electric-piano tine."""
    n = int(round(decay_s * 5.0 * SR))
    t = np.arange(n) / SR
    index = bright * np.exp(-t / 0.35)
    tone = np.sin(2 * np.pi * freq * t + index * np.sin(2 * np.pi * freq * 2.0 * t))
    tone += 0.18 * np.sin(2 * np.pi * freq * 4.16 * t) * np.exp(-t / 0.25)  # inharmonic chime partial
    return tone * (1.0 - np.exp(-t / 0.004)) * np.exp(-t / decay_s)


def pluck(freq: float, *, decay_s: float = 0.16) -> np.ndarray:
    """Muted sequencer pluck: a few soft harmonics with a fast decay."""
    n = int(round(decay_s * 6.0 * SR))
    t = np.arange(n) / SR
    tone = sum((1.0 / k ** 1.6) * np.sin(2 * np.pi * k * freq * t) * np.exp(-t * k / (decay_s * 4.0)) for k in range(1, 7))
    return tone * (1.0 - np.exp(-t / 0.003)) * np.exp(-t / decay_s)


def sub_note(freq: float, dur_s: float, *, attack_s: float = 0.5, release_s: float = 1.5) -> np.ndarray:
    """Sine sub with enough 2nd/3rd harmonic to stay audible on phone speakers."""
    n = int(round((dur_s + release_s) * SR))
    t = np.arange(n) / SR
    tone = np.sin(2 * np.pi * freq * t) + 0.32 * np.sin(2 * np.pi * 2 * freq * t) + 0.12 * np.sin(2 * np.pi * 3 * freq * t)
    env = np.minimum(t / attack_s, 1.0) * np.clip((dur_s + release_s - t) / release_s, 0.0, 1.0) ** 1.5
    return tone * env


def heartbeat() -> np.ndarray:
    """Soft low thump."""
    n = int(0.6 * SR)
    t = np.arange(n) / SR
    freq = 44.0 + 40.0 * np.exp(-t / 0.03)
    return np.sin(2 * np.pi * np.cumsum(freq) / SR) * (1.0 - np.exp(-t / 0.004)) * np.exp(-t / 0.13)


def sonar_blip(freq: float = 1180.0) -> np.ndarray:
    n = int(1.2 * SR)
    t = np.arange(n) / SR
    return np.sin(2 * np.pi * freq * t) * (1.0 - np.exp(-t / 0.003)) * np.exp(-t / 0.2)


def clock_tick(rng: np.random.Generator, pitch_hz: float) -> np.ndarray:
    n = int(0.08 * SR)
    t = np.arange(n) / SR
    click = rng.standard_normal(n) * np.exp(-t / 0.0015) * 0.5
    return click + np.sin(2 * np.pi * pitch_hz * t) * np.exp(-t / 0.009)


# --------------------------------------------------------------------------------------
# Circular (loop-safe) processing
# --------------------------------------------------------------------------------------

def shaped_noise(rng: np.random.Generator, n: int, shape) -> np.ndarray:
    """Periodic noise with an arbitrary magnitude response `shape(freqs)`; unit RMS."""
    spec = np.fft.rfft(rng.standard_normal(n))
    freqs = np.fft.rfftfreq(n, 1.0 / SR)
    out = np.fft.irfft(spec * shape(freqs), n=n)
    return out / (np.sqrt(np.mean(out ** 2)) + 1e-12)


def spectral_filter(x: np.ndarray, shape) -> np.ndarray:
    """Zero-phase circular filter applied per channel."""
    freqs = np.fft.rfftfreq(x.shape[-1], 1.0 / SR)
    return np.fft.irfft(np.fft.rfft(x, axis=-1) * shape(freqs), n=x.shape[-1], axis=-1)


def lowpass(cutoff_hz: float, order: int = 2):
    return lambda f: 1.0 / np.sqrt(1.0 + (f / cutoff_hz) ** (2 * order))


def highpass(cutoff_hz: float, order: int = 2):
    return lambda f: 1.0 - 1.0 / np.sqrt(1.0 + (f / cutoff_hz) ** (2 * order)) if cutoff_hz > 0 else 1.0


def ping_pong(x: np.ndarray, delay_s: float, feedback: float, taps: int = 6, damp_hz: float = 2600.0) -> np.ndarray:
    """Circular ping-pong echo (wet only): each repeat swaps sides and loses treble."""
    out = np.zeros_like(x)
    cur = x
    shift = int(round(delay_s * SR))
    for _ in range(taps):
        cur = spectral_filter(np.roll(cur[::-1], shift, axis=1), lowpass(damp_hz, 1)) * feedback
        out += cur
    return out


def reverb(x: np.ndarray, rng: np.random.Generator, *, decay_s: float, predelay_s: float = 0.03) -> np.ndarray:
    """Circular convolution with a decorrelated stereo noise hall (wet only)."""
    n = x.shape[1]
    n_ir = min(int(decay_s * 6.0 * SR), n)
    t = np.arange(n_ir) / SR
    freqs = np.fft.rfftfreq(n, 1.0 / SR)
    tone = lowpass(4200.0, 1)(freqs) * highpass(220.0, 1)(freqs)
    out = np.zeros_like(x)
    for ch in range(2):
        ir = np.zeros(n)
        ir[:n_ir] = rng.standard_normal(n_ir) * np.exp(-t / decay_s) * (1.0 - np.exp(-t / 0.02))
        ir = np.roll(ir, int((predelay_s + 0.004 * ch) * SR))
        ir /= np.sqrt(np.sum(ir ** 2))
        out[ch] = np.fft.irfft(np.fft.rfft(x[ch]) * np.fft.rfft(ir) * tone, n=n)
    return out


def room_tone(loop: Loop, rng: np.random.Generator, level: float) -> np.ndarray:
    """CRT mains hum + pink bunker air + tape whisper, stereo and exactly periodic."""
    t = loop.time()
    breath = 1.0 + 0.08 * np.sin(2 * np.pi * t / loop.seconds * 3.0)
    hum = (0.50 * np.sin(2 * np.pi * 60 * t) + 0.26 * np.sin(2 * np.pi * 120 * t + 0.35) + 0.08 * np.sin(2 * np.pi * 180 * t + 0.8)) * breath
    out = np.stack([hum, hum]) * 0.30
    for ch in range(2):
        air = shaped_noise(rng, loop.n, lambda f: np.where(f > 30.0, 1.0 / np.sqrt(np.maximum(f, 30.0)), 0.0) * lowpass(700.0)(f))
        tape = shaped_noise(rng, loop.n, lambda f: np.exp(-0.5 * ((f - 2400.0) / 1100.0) ** 2))
        out[ch] += 0.42 * air + 0.05 * tape
    return out * level


def master(mix: np.ndarray) -> np.ndarray:
    mix = spectral_filter(mix, highpass(32.0, 2))
    mix = mix - np.mean(mix, axis=1, keepdims=True)
    mix = mix / np.max(np.abs(mix))
    mix = np.tanh(1.35 * mix) / math.tanh(1.35)  # gentle tape-style glue
    return mix * (10.0 ** (TARGET_PEAK_DB / 20.0))


# --------------------------------------------------------------------------------------
# Track 1: title / archive theme
# --------------------------------------------------------------------------------------

def compose_title_theme(rng: np.random.Generator) -> np.ndarray:
    beat = 1.0  # 60 BPM
    loop_s = 64.0
    pads, bells, arps, dry = Loop(loop_s), Loop(loop_s), Loop(loop_s), Loop(loop_s)

    # (start beat, length in beats, sub MIDI, pad voicing MIDI)
    chords = [
        (0, 8, 38, (50, 57, 64, 65)),   # Dm(add9)
        (8, 8, 34, (53, 57, 58, 62)),   # Bbmaj7
        (16, 8, 43, (55, 58, 62, 69)),  # Gm(add9)
        (24, 4, 33, (52, 57, 62, 64)),  # Asus4
        (28, 4, 33, (52, 57, 61, 64)),  # A
        (32, 8, 38, (50, 57, 62, 65)),  # Dm
        (40, 8, 36, (48, 53, 57, 64)),  # Fmaj7/C
        (48, 8, 34, (53, 58, 62, 64)),  # Bb(#11)
        (56, 4, 33, (52, 55, 57, 62)),  # A7sus4
        (60, 4, 33, (52, 55, 57, 61)),  # A7
    ]
    for start, length, sub, voicing in chords:
        for i, note in enumerate(voicing):
            cutoff = 780.0 + 260.0 * math.sin(2 * math.pi * (start / 64.0) + i)
            pads.add(pad_note(midi_hz(note), length * beat, cutoff_hz=cutoff), start * beat - 0.6, gain=0.9 if i else 1.1)
        dry.add(sub_note(midi_hz(sub), length * beat), start * beat, gain=0.50)

    # Bell motif: (beat, MIDI, velocity)
    motif = [
        (1, 69, 0.7), (2, 74, 0.8), (3, 76, 0.75), (4.5, 77, 1.0),
        (9, 74, 0.7), (10, 72, 0.7), (11, 69, 0.95),
        (17, 70, 0.7), (18, 74, 0.8), (19, 79, 0.85), (20.5, 77, 1.0),
        (25, 76, 0.75), (27, 74, 0.7), (28, 73, 0.95),
        (33, 69, 0.7), (34, 74, 0.8), (35, 77, 0.85), (36.5, 81, 1.0),
        (41, 79, 0.8), (42, 76, 0.75), (43, 72, 0.95),
        (49, 74, 0.7), (50, 76, 0.75), (51, 77, 0.85), (52.5, 76, 1.0),
        (57, 73, 0.8), (59, 69, 0.9), (62, 64, 0.5),
    ]
    for i, (at, note, vel) in enumerate(motif):
        bells.add(bell(midi_hz(note), bright=1.4 + 1.2 * vel), at * beat, pan=0.25 * (-1) ** i, gain=vel)

    # Muted 8th-note arpeggio an octave above the pad voicing; swells in and out once per loop.
    order = (0, 2, 1, 3, 2, 1, 3, 2)
    for start, length, _, voicing in chords:
        for step in range(int(length * 2)):
            at = start + step * 0.5
            swell = 0.5 - 0.5 * math.cos(2 * math.pi * (at - 8.0) / 64.0)  # silent around beat 8, full at 40
            accent = 1.0 if step % 4 == 0 else 0.62
            note = voicing[order[step % 8]] + 12
            arps.add(pluck(midi_hz(note)), at * beat, pan=0.5 * math.sin(at * 1.3), gain=accent * (0.15 + 0.85 * swell))

    # Slow pulse under each bar and two distant scope blips
    for bar in range(16):
        dry.add(heartbeat(), bar * 4 * beat, gain=0.50)
        dry.add(heartbeat(), (bar * 4 + 2.5) * beat, gain=0.22)
    bells.add(sonar_blip(), 14.0, pan=-0.6, gain=0.10)
    bells.add(sonar_blip(1318.5), 46.0, pan=0.6, gain=0.08)

    pad_bus = pads.buf * 0.40
    bell_bus = bells.buf * 0.27
    bell_bus = bell_bus + ping_pong(bell_bus, 0.75 * beat, 0.46)
    arp_bus = spectral_filter(arps.buf, lowpass(2200.0)) * 0.15
    arp_bus = arp_bus + ping_pong(arp_bus, 0.75 * beat, 0.38, taps=4)

    wet = reverb(0.55 * pad_bus + 0.9 * bell_bus + 0.5 * arp_bus, rng, decay_s=1.5)
    mix = pad_bus + bell_bus + arp_bus + dry.buf * 0.30 + 0.9 * wet + room_tone(dry, rng, 0.022)
    return master(mix)


# --------------------------------------------------------------------------------------
# Track 2: investigation underscore
# --------------------------------------------------------------------------------------

def compose_investigation(rng: np.random.Generator) -> np.ndarray:
    loop_s = 96.0
    pads, bells, ticks, dry = Loop(loop_s), Loop(loop_s), Loop(loop_s), Loop(loop_s)
    t = dry.time()

    # Low D pedal that never leaves: two long overlapping stacks so it has no audible re-attack.
    for start in (0.0, 48.0):
        for note, gain in ((38, 0.6), (45, 0.6), (50, 0.55)):
            pads.add(pad_note(midi_hz(note), 50.0, attack_s=6.0, release_s=8.0, cutoff_hz=420.0, detune_cents=(-7.0, 0.0, 6.0)), start - 4.0, gain=gain)

    # Upper voices drift over the pedal: (start s, length s, voicing, scale used for the bells)
    d_minor = (62, 65, 69, 72, 74, 77)
    sections = [
        (0, 24, (57, 62, 65), d_minor),                     # Dm
        (24, 16, (58, 62, 65), (62, 65, 70, 72, 74, 77)),   # Bb/D
        (40, 16, (55, 58, 62), (62, 67, 70, 74, 79)),       # Gm/D
        (56, 16, (57, 62, 65), d_minor),                    # Dm
        (72, 16, (55, 58, 63), (63, 67, 70, 75, 79)),       # Eb/D: the unease
        (88, 8, (57, 62, 67), (62, 67, 69, 74)),            # Dsus4, turns the loop around
    ]
    for start, length, voicing, scale in sections:
        for i, note in enumerate(voicing):
            pads.add(pad_note(midi_hz(note), length, attack_s=4.0, release_s=6.0, cutoff_hz=640.0 + 90.0 * i), start - 2.5, gain=0.62)
        # Sparse bells: one every 5-9s, never on a grid, drawn from the section's scale.
        at = start + rng.uniform(1.5, 4.0)
        while at < start + length - 1.0:
            note = int(rng.choice(scale))
            vel = rng.uniform(0.5, 1.0)
            bells.add(bell(midi_hz(note), decay_s=2.2, bright=1.0 + vel), at, pan=rng.uniform(-0.6, 0.6), gain=vel)
            if rng.random() < 0.4:  # occasional answering note a step or two away
                bells.add(bell(midi_hz(int(rng.choice(scale))), decay_s=2.0, bright=1.2), at + rng.choice([1.0, 1.5, 2.0]), pan=rng.uniform(-0.6, 0.6), gain=0.6 * vel)
            at += rng.uniform(5.0, 9.0)

    # Evidence-room clock: tick-tock every second, audible only through the middle of the loop.
    for second in range(int(loop_s)):
        presence = max(0.0, math.sin(math.pi * (second - 20.0) / 60.0)) ** 2 if 20 <= second <= 80 else 0.0
        if presence > 0.01:
            ticks.add(clock_tick(rng, 2100.0 if second % 2 == 0 else 1650.0), float(second), pan=0.35, gain=presence)

    # Sub swells every 12s and a deeper one under the Eb/D section
    for start in np.arange(0.0, loop_s, 12.0):
        dry.add(sub_note(midi_hz(38), 5.0, attack_s=3.0, release_s=4.0), start, gain=0.45)
    dry.add(sub_note(midi_hz(39), 10.0, attack_s=4.0, release_s=5.0), 72.0, gain=0.40)

    # Shortwave chatter: gated band-passed noise, far left then far right
    for start, pan in ((33.0, -0.8), (79.0, 0.8)):
        n = int(3.0 * SR)
        gate = np.repeat(rng.random(n // 2880 + 1) < 0.45, 2880)[:n].astype(float)  # 60ms dits
        gate = np.convolve(gate, np.hanning(480) / 240.0, mode="same")
        carrier = np.sin(2 * np.pi * 1740.0 * np.arange(n) / SR)
        fade = np.sin(np.pi * np.arange(n) / n) ** 2
        dry.add(carrier * gate * fade, start, pan=pan, gain=0.035)

    # Slow air swell that breathes twice per loop
    swell = (0.5 - 0.5 * np.cos(2 * np.pi * 2.0 * t / loop_s)) ** 2
    wind = np.stack([shaped_noise(rng, dry.n, lambda f: np.exp(-0.5 * ((f - 520.0) / 260.0) ** 2)) for _ in range(2)]) * swell

    pad_bus = pads.buf * 0.40
    bell_bus = bells.buf * 0.21
    bell_bus = bell_bus + ping_pong(bell_bus, 0.9, 0.5, taps=7, damp_hz=2000.0)
    tick_bus = spectral_filter(ticks.buf, lowpass(3200.0)) * 0.035

    wet = reverb(0.5 * pad_bus + 1.0 * bell_bus + 0.8 * tick_bus + 0.6 * dry.buf * 0.3, rng, decay_s=2.4, predelay_s=0.05)
    mix = pad_bus + bell_bus + tick_bus + dry.buf * 0.30 + 1.0 * wet + 0.035 * wind + room_tone(dry, rng, 0.030)
    return master(mix)


# --------------------------------------------------------------------------------------
# Output
# --------------------------------------------------------------------------------------

def write_wav(path: Path, audio: np.ndarray) -> None:
    pcm = np.clip(np.round(audio.T * 32767.0), -32768, 32767).astype("<i2")
    with wave.open(str(path), "wb") as wf:
        wf.setnchannels(2)
        wf.setsampwidth(2)
        wf.setframerate(SR)
        wf.writeframes(pcm.tobytes())


def describe(audio: np.ndarray) -> str:
    peak = 20 * math.log10(float(np.max(np.abs(audio))))
    rms = 20 * math.log10(float(np.sqrt(np.mean(audio ** 2))))
    # Loop seam: the jump from the last sample back to the first should look like any other step.
    seam = float(np.max(np.abs(audio[:, 0] - audio[:, -1])))
    typical = float(np.percentile(np.abs(np.diff(audio, axis=1)), 99.9))
    return f"peak {peak:6.2f} dBFS | rms {rms:6.2f} dBFS | seam step {seam:.5f} (p99.9 step {typical:.5f})"


def main() -> None:
    keep_wav = "--keep-wav" in sys.argv
    ffmpeg = shutil.which("ffmpeg")
    if ffmpeg is None:
        sys.exit("ffmpeg (with libopus) is required to encode the score.")
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)

    tracks = [
        ("mus_title_theme", compose_title_theme, 19_470_702),
        ("mus_investigation", compose_investigation, 19_801_226),
    ]
    print(f"Composing {len(tracks)} looping score tracks into {OUTPUT_DIR}:\n")
    for name, compose, seed in tracks:
        audio = compose(np.random.default_rng(seed))
        wav_dir = REPO_ROOT / "scripts" if keep_wav else Path(tempfile.gettempdir())
        wav_path = wav_dir / f"{name}.master.wav"
        write_wav(wav_path, audio)
        ogg_path = OUTPUT_DIR / f"{name}.ogg"
        subprocess.run(
            [ffmpeg, "-loglevel", "error", "-y", "-i", str(wav_path), "-c:a", "libopus", "-b:a", OPUS_BITRATE,
             "-vbr", "on", "-application", "audio", str(ogg_path)],
            check=True,
        )
        if not keep_wav:
            wav_path.unlink()
        print(f"  {ogg_path.name:<24} {audio.shape[1] / SR:5.1f} s | {describe(audio)} | {ogg_path.stat().st_size:7d} bytes")


if __name__ == "__main__":
    main()
