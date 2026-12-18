"""Render the standalone listening master of Still Here from the project root."""
from functools import lru_cache
from pathlib import Path
from urllib.parse import quote
from urllib.request import urlopen

import numpy as np
from scipy import signal
import soundfile as sf
from score import CELLO, SPARK, HARP, HORIZON

RATE = 44100
LENGTH = 122
CACHE = Path("build/spark")
OUT = Path("build/still_here_ii.wav")
RNG = np.random.default_rng(180612)
TAU = np.pi * 2

# The octave labels in VSCO (excluding harp) and VCSL count middle C as C3.
STRINGS = "VSCO-2-CE/440300901dfe9275fd84e0b7763af1f8443ae62e/Strings/"
KEYS = "VCSL/c1ea7bcc3c7309650ab0da9d15c9cd1fbc4a4c7e/Chordophones/Zithers/"
BANKS = {
    "bass": (STRINGS + "Solo Contrabass/SusVib/BKCtbss_SusVib_{}_v1_rr1.wav",
             "F#0 G0 A#0 C1 D1 E1 F#1 G#1 A1 C#2 E2 G#2 B2"),
    "cello": (STRINGS + "Cello Section/susvib/susvib_{}_v1_1.wav",
              "C1 E1 G1 B1 D2 F2 A2 C3 E3 G3"),
    "keys": (KEYS + "Harpsichord, French/Sustains/Harpsi2_Normal_{}_rr1_Main.wav",
             "C3 D3 E3 F#3 G#3 A#3 C4 D4 E4 F#4 G#4 A#4"),
    "harp": (STRINGS + "Harp/KSHarp_{}_mf.wav", "F2 A2 C3 E3 G3 B3 D4 F4 A4 C5 E5 G5 B5"),
}


def midi(note):
    return 12 * (1 + int(note[-1])) + "C D EF G A B".index(note[0]) + note.count("#") - note.count("b")


def samples(sec):
    return round(RATE * sec)


def clock(sec):
    return np.arange(samples(sec)) / RATE


def rms(x):
    return np.sqrt(np.mean(x ** 2))


def smooth(x):
    u = np.clip(x, 0, 1)
    return u * u * (3 - 2 * u)


def band(x, lo, hi):
    return signal.sosfilt(signal.butter(2, (lo, hi), btype="bandpass", fs=RATE, output="sos"), x, axis=0)


@lru_cache(None)
def recording(path):
    dest = CACHE / Path(path).name
    if not dest.exists():
        print("CC0 / Versilian Studios:", dest.name, flush=True)
        with urlopen("https://raw.githubusercontent.com/sgossner/" + quote(path), timeout=40) as response:
            data = response.read()
        if data[:4] != b"RIFF":
            raise ValueError(path)
        dest.write_bytes(data)
    source, rate = sf.read(dest, dtype="float32", always_2d=True)
    return source.mean(axis=1), rate


def play(voice, key, time, offset=0, bend=0, strong=False):
    pattern, names = BANKS[voice]
    if strong:
        pattern = pattern.replace("_v1_1", "_v3_1")
    shift = 0 if voice == "harp" else 12
    name = min(names.split(), key=lambda n: abs(midi(n) + shift - key))
    x, rate = recording(pattern.format(name))
    # Correct the harp's slightly flat tuning while preserving beating between strings.
    tune = {"harp": .084, "keys": .022}.get(voice, 0)
    ratio = 2 ** ((key - midi(name) - shift + tune) / 12)
    if voice == "harp":
        offset = max(0, np.argmax(abs(x) > .095 * abs(x).max()) / rate - .004)
    pos = (offset + ratio * (time + bend)) * rate
    return np.interp(pos, np.arange(len(x)), x, right=0)


def events(part):
    tokens = [token.split("/") for token in part.split()]
    for token, following in zip(tokens, tokens[1:] + [[LENGTH]]):
        start, pitch, *params = token
        if pitch == "-":
            continue
        level, *expression = map(float, params)
        length = float(following[0]) - float(start)
        assert length > 0, token
        yield float(start), midi(pitch), level / 100, length, *expression


def track():
    return np.zeros((samples(LENGTH), 2), dtype="float32")


def put(bus, when, x, pan=0):
    first = samples(when)
    assert 0 <= first <= len(bus) - len(x)
    bus[first:first + len(x)] += x[:, None] * np.sqrt([1 - pan, 1 + pan])


def bow(bus, start, key, level, length, pressure=0, approach=0, *, bass=False):
    # Cross the bow slightly ahead of each pitch change. Use different stretches
    # of the live vibrato and let some of the stronger bow through at the crest.
    lead, release = (.63, .93) if bass else (.11, min(.24, length * .33))
    t = clock(length + lead + release)
    attack = 1.45 if bass else min(.32, length * .40)
    envelope = smooth(t / attack) * smooth((t[-1] - t) / (release + lead * .52))
    envelope *= .74 + .26 * np.sin(np.pi * (t / t[-1]) ** 1.35)
    bend = -.0016 * (1 - np.exp(-t / .155)) + .00017 * np.sin(5.1 * t)
    if bass:
        x = play("bass", key, t, .19, bend)
        x = band(x, 32, 490)
        x /= rms(x)
        # A soft octave shadow gives the deepest notes weight on small speakers.
        x += .27 * np.sin(TAU * 55 * 2 ** ((key + 12 - 33) / 12) * t)
    else:
        # Crescendo into a held vowel, or let the bow give out gradually.
        progress = smooth((t / t[-1] - .07) / .86)
        envelope *= 1 + .01 * pressure * (progress - (.75 if pressure > 0 else .12))
        if approach:
            # Portamento starts during the previous note and settles in the first
            # quarter second. Integrate the pitch curve into the playback clock.
            glide = approach * (1 - smooth(t / .34))
            bend = np.cumsum(2 ** (glide / 1200) - 1) / RATE
        x = play("cello", key, t, RNG.uniform(.63, 2.26), bend)
        y = play("cello", key, t, RNG.uniform(.38, 2.4), bend * .62, strong=True)
        x = band(x, 65, 3600)
        y = band(y, 65, 4200)
        weight = .10 + .52 * level ** 3 * envelope
        x = x / rms(x) + weight * y / rms(y)
        # Keep the quieter turns close to the microphone.
        x = band(x, 53, 1150 + 3000 * level ** 2)
        x /= rms(x)
        if key < 42:
            envelope *= .86
    put(bus, start - lead, x * level * envelope, .025 if bass else -.105)


def pluck(bus, start, key, level, length, melody):
    t = clock(min(3.9, length + 1.85) if melody else 3.75)
    x = band(play("harp", key, t), 100, 5200)
    x = x / rms(x[:samples(.32)]) * smooth(t / .003)
    if melody:
        y = band(play("keys", key, t), 170, 2200 + 3700 * level)
        y = y / rms(y[:samples(.32)]) * smooth(t / .002)
        close = smooth((start - 94) / 4)
        damp = smooth((length + .32 - t) / .34)
        # Choose the polarity that avoids cancelling the initial vibration.
        if np.dot(x[:6000], y[:6000]) < 0:
            y = -y
        x = x * (.69 - .20 * close) + y * (.59 + .25 * close) * damp
        x /= rms(x[:samples(.32)])
        # Let the short unstressed syllables fall away.
        x *= .84 + .16 * smooth((length - .23) / .62)
        x *= (.94 - .20 * close) * smooth((t[-1] - t) / 1.1)
        if key in (70, 74, 77):
            x *= .92
        if start < 31:
            x *= .83
    else:
        x *= .87 * smooth((t[-1] - t) / 1.7)
    put(bus, start, x * level, .15 if melody else -.24)


def voices(bus):
    for row in HORIZON.strip().splitlines():
        onset, span, root, *tones, strength = row.split()
        start, duration = float(onset), float(span)
        note, power = root.split("/")
        if note != ".":
            bow(bus, start, midi(note), int(power) / 100, duration, bass=True)
        for i, tone in enumerate(tones):
            f = 440 * 2 ** ((midi(tone) - 69) / 12)
            t = clock(duration + RNG.uniform(2.4, 4))
            env = np.maximum(0, np.sin(np.pi * t / t[-1])) ** 1.65
            pan = [-.52, .47, -.16, .6][i]
            for side in (-1, 1):
                # Independent drift and slowly opening vowel formants.
                phase = (TAU * f * t * (1 + side * RNG.uniform(.0009, .004))
                         + .89 * np.sin(t * RNG.uniform(1, 3)) + RNG.uniform(0, TAU))
                breath = band(RNG.normal(size=len(t)), 890, 2350)
                x = (np.sin(phase) + (.17 + env * .23) * np.sin(2 * phase)
                     + .21 * np.sin(3 * phase) + .09 * np.sin(4 * phase) + breath * .14)
                put(bus, start - RNG.uniform(.75, 1.6), x * env * float(strength) / 100,
                    pan + side * .28)

    # In the distance the resonance arrives before the string is touched.
    for end, note, duration, gain, pan in [
        (4.26, "A4", 4.2, .12, .43), (14.78, "E5", 5.1, .16, -.64),
        (27.84, "D5", 6.7, .19, .62), (36.49, "F5", 3.8, .13, -.42),
        (50.83, "A5", 4.9, .17, .54), (67.7, "D5", 6.7, .17, -.5),
        (72.15, "A4", 5.3, .19, .52), (86.1, "A5", 6.9, .24, -.64),
        (88.54, "D5", 4.7, .17, .61), (113.55, "D5", 6.2, .085, .54),
    ]:
        t = clock(duration)
        rev = play("harp", midi(note), t * .5)[::-1]
        rev = band(rev, 180, 2800) * smooth(t / 1.8) * smooth((duration - t) / .86)
        put(bus, end - duration, rev * gain / rms(rev), pan)

    # High, slowly beating partials drift across the pauses between phrases.
    for onset, duration, note, gain, direction in [
        (.05, 8, "E5", .065, -1), (7.4, 8.6, "A5", .091, 1),
        (17, 15, "A5", .115, -1), (21, 10.6, "D5", .154, 1),
        (43, 13, "D5", .082, 1), (54.5, 9.5, "E5", .113, -1),
        (62.3, 10, "A5", .139, 1), (64, 11.6, "E5", .166, -1),
        (66, 7.5, "D6", .081, 1), (76, 11, "C5", .088, -1),
        (81, 13, "D5", .159, 1), (86, 9, "A5", .128, -1),
        (109.9, 10, "E5", .047, -1), (112.7, 8, "A5", .04, 1),
    ]:
        t = clock(duration)
        envelope = gain * np.sin(np.pi * t / duration) ** 2
        f = 440 * 2 ** ((midi(note) - 69) / 12)
        for side in (-1, 1):
            p = TAU * f * t + side * (.93 * t + 2.4 * np.sin(t * .93))
            tone = np.sin(p) + .25 * np.sin(2.003 * p) + .1 * np.sin(3.008 * p)
            drift = .58 + side * direction * .41 * np.cos(np.pi * t / duration)
            put(bus, onset, tone * drift * envelope, side * .82)


def space(bus, decay, predelay):
    # A short diffusion stage and a long, darker tail with decorrelated reflections.
    t = clock(decay)
    mono = band(bus.mean(axis=1), 115, 6800).astype("float32")
    wet = track()
    for channel in range(2):
        noise = RNG.normal(size=len(t))
        ir = (noise * np.exp(-13 * t / decay)
              + band(noise, 140, 3200) * 2 * np.exp(-6.9 * t / decay))
        ir *= smooth(t / .073)
        ir /= np.linalg.norm(ir)
        for k, gain in enumerate((.21, -.19, .14, .12, -.10)):
            ir[samples(.019 + k * .023 + RNG.uniform(0, .018))] += gain
        delay = samples(predelay)
        wet[delay:, channel] = signal.oaconvolve(mono, ir.astype("float32"))[:len(wet) - delay]
    return wet


def render():
    CACHE.mkdir(parents=True, exist_ok=True)
    strings, spark, harp, sky = (track() for _ in range(4))
    for note in events(CELLO):
        bow(strings, *note)
    for note in events(SPARK):
        pluck(spark, *note, True)
    for note in events(HARP):
        pluck(harp, *note, False)
    voices(sky)
    # Less hall as the last unaccompanied phrase comes forward.
    t = clock(LENGTH)
    send = (1 - .63 * smooth((t - 95) / 3) + .46 * smooth((t - 110) / 4))[:, None]
    near = strings + spark + harp
    far = sky * .60
    room = space(.89 * strings + spark + harp, 3.7, .022)
    void = space((.48 * near + far) * send, 9.6, .124)
    mix = near + far + .32 * room + .39 * void
    mix *= (1 - .18 * smooth((t - 95) / 3))[:, None]
    mix *= (smooth(t / 1.35) * smooth((LENGTH - t) / 5.2))[:, None]
    mix = band(mix, 30, 14800)
    # Gentle peak rounding preserves the quiet dynamics of the final solo.
    assert np.isfinite(mix).all()
    mix = np.tanh(.111 * mix)
    # Match the first recording's listening level for comparison.
    mix *= min(10 ** (1.5 / 20), .86 / np.max(abs(mix)))
    sf.write(OUT, mix, RATE, subtype="PCM_24")
    print("Written", OUT, len(mix) / RATE, "seconds")


if __name__ == "__main__":
    render()
