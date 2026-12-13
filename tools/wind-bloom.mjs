// Mono preserves positional attenuation. A filtered breath and two rising glass harmonics.
import { spawnSync } from 'node:child_process'
import { assets, random } from './pixels.mjs'
import { mkdirSync } from 'node:fs'

const rate = 44100
const samples = new Float32Array(10 * rate)
let low = 0, high = 0, peak = 0
for (let i = 0; i < samples.length; i++) {
    const phase = i / samples.length * Math.PI * 2
    low += 0.046 * (random() - 0.5 - low)
    high += 0.016 * (low - high)
    const air = (low - high) * (1 + 0.17 * Math.sin(phase * 3))
    const glass = 0.014 * Math.sin(phase * 4400 - 8 * Math.cos(phase))
        + 0.009 * Math.sin(phase * 6600 - 4 * Math.cos(phase * 2))
    samples[i] = air * Math.min(1, i / 1800, (samples.length - i) / 1800) + glass
    peak = Math.max(peak, Math.abs(samples[i]))
}
for (let i = 0; i < samples.length; i++) samples[i] *= 0.55 / peak
mkdirSync(assets + 'sounds', { recursive: true })
const result = spawnSync(process.argv[2] || 'ffmpeg', ['-hide_banner', '-loglevel', 'error', '-y',
    '-f', 'f32le', '-ar', String(rate), '-ac', '1', '-i', '-', '-c:a', 'libvorbis', '-q:a', '5',
    assets + 'sounds/wind_bloom.ogg'], { input: Buffer.from(samples.buffer) })
if (result.status !== 0) throw result.error || new Error(String(result.stderr))
