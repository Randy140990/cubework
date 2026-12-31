#!/usr/bin/env python3
"""(0.90) The ships' horn: our own, made here from plain tones (a deep one and a fifth over it, a little rough), with
the harbour's echo. Writes sounds/sfx/sfx_horn.ogg (needs ffmpeg) and its line in sounds.json."""
import json, os, subprocess, tempfile, wave
import numpy as np

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'retromon')
SR = 44100
rng = np.random.default_rng(90)


def blast(secs):
    t = np.arange(int(SR * secs)) / SR
    out = np.zeros_like(t)
    wob = 1 + 0.0016 * np.sin(2 * np.pi * 5.1 * t)
    for base, amp in ((92.5, 1.0), (138.6, 0.72), (93.4, 0.5)):
        ph = np.cumsum(2 * np.pi * base * wob / SR)
        for h in range(1, 13):
            out += amp * np.sin(h * ph + h * 0.7) / h ** 1.15
    # A breath of steam under it.
    n = rng.standard_normal(len(t))
    k = np.ones(24) / 24
    out += 0.55 * np.convolve(n, k, 'same')
    env = np.minimum(1, t / 0.16) * np.minimum(1, np.maximum(0, (secs - t) / 0.34))
    return out * env


one = np.concatenate([blast(1.55), np.zeros(int(SR * 1.5))])
for d, g in ((0.33, 0.28), (0.71, 0.16), (1.18, 0.08)):
    s = int(SR * d)
    e = np.zeros_like(one)
    e[s:] = one[:-s] * g
    # (Each echo duller than the last.)
    e = np.convolve(e, np.ones(30) / 30, 'same')
    one = one + e
one = np.tanh(one / np.max(np.abs(one)) * 1.4)
one = one / np.max(np.abs(one)) * 0.82
with tempfile.TemporaryDirectory() as td:
    w = os.path.join(td, 'h.wav')
    with wave.open(w, 'wb') as f:
        f.setnchannels(1)
        f.setsampwidth(2)
        f.setframerate(SR)
        f.writeframes((one * 32767).astype('<i2').tobytes())
    subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', w, '-c:a', 'libvorbis', '-q:a', '3', os.path.join(ROOT, 'sounds', 'sfx', 'sfx_horn.ogg')], check=True)
p = os.path.join(ROOT, 'sounds.json')
s = json.load(open(p, encoding='utf-8'))
if 'sfx.horn' not in s:
    s['sfx.horn'] = {'sounds': [{'name': 'retromon:sfx/sfx_horn', 'volume': 0.8}]}
    json.dump(s, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=1)
print('horn', len(one) / SR, 's')
