"""Hívás — a separate, unaccompanied melodic study for Inverted Peaks."""
import numpy as np
import soundfile as sf
from render import CACHE, RATE, band, bow, clock, events, pluck, smooth, space

# The leading voice changes in mid-phrase. Leave the low E unanswered.
BOW = """
1.12/E2/58/24 2.92/C3/85/-16/-66 4.38/B2/69/-47/22 6.78/-
7.27/G2/64/20 7.94/F3/89/29/-69 10.77/E3/74/-15/31 11.92/B2/55 12.35/C3/68
13.12/B2/57/-46 14.33/-
18.05/E2/53/20 20.48/-
22.18/B2/48 22.75/G3/86/16/-56 24.44/A3/77 24.98/B3/93/-34/-24
27.49/F3/65/19 29.09/E3/56/-39/29 30.75/-
34.54/E2/46/-52 37.63/-
"""

KEYS = """
5.17/B4/34 6.05/-
13.99/B4/46 14.43/C5/64 15.58/B4/51 16.03/G4/47 16.62/A4/58 17.73/E5/81
19.29/F5/61 19.65/E5/50 20.66/B4/41 21.39/-
26.30/B4/39 26.83/C5/56 27.93/B4/43 28.36/G4/37 28.94/A4/51
30.59/E5/65 32.60/B4/38 33.25/C5/34 33.71/B4/28 34.67/E4/49 37.51/-
"""


def record():
    CACHE.mkdir(parents=True, exist_ok=True)
    t = clock(42)
    cello = np.zeros((len(t), 2), dtype="float32")
    keys = np.zeros_like(cello)
    for note in events(BOW):
        bow(cello, *note)
    for note in events(KEYS):
        pluck(keys, *note, True)
    close = .88 * cello + 1.07 * keys
    # Sparse, long reflections beyond the dry foreground.
    hall = space(close, 6.8, .075)
    mix = close + .26 * hall
    mix *= (smooth(t / 1.36) * smooth((42 - t) / 4.2))[:, None]
    sf.write("build/hivas.wav", np.tanh(.193 * band(mix, 41, 12600)), RATE, subtype="PCM_24")


if __name__ == "__main__":
    record()
