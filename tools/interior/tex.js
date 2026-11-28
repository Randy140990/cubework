// ---------- pixel textures: 16 pixels to a block, drawn here pixel by pixel ----------
function hx(c) { c = c.replace("#", ""); return [parseInt(c.slice(0, 2), 16), parseInt(c.slice(2, 4), 16), parseInt(c.slice(4, 6), 16)]; }
function mixc(a, b, t) { return [a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t]; }
function shadec(a, k) { return k >= 0 ? mixc(a, [255, 255, 255], Math.min(1, k)) : mixc(a, [0, 0, 0], Math.min(1, -k)); }
function hashStr(s) { let h = 2166136261; for (let i = 0; i < s.length; i++) h = Math.imul(h ^ s.charCodeAt(i), 16777619); return h >>> 0; }
function rng(seed) { let s = (seed >>> 0) || 1; return () => { s ^= s << 13; s >>>= 0; s ^= s >>> 17; s ^= s << 5; s >>>= 0; return (s % 100003) / 100003; }; }

// (0.85) The mod's area textures come packed (zlib: tools/interiorviewer.py), to keep the page small: unpacked here,
// once each, as they're wanted (RFC 1951's inflate, after zlib's two-byte header).
const INFLATE = (() => {
  const LB = [3, 4, 5, 6, 7, 8, 9, 10, 11, 13, 15, 17, 19, 23, 27, 31, 35, 43, 51, 59, 67, 83, 99, 115, 131, 163, 195, 227, 258];
  const LE = [0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 2, 2, 3, 3, 3, 3, 4, 4, 4, 4, 5, 5, 5, 5, 0];
  const DB = [1, 2, 3, 4, 5, 7, 9, 13, 17, 25, 33, 49, 65, 97, 129, 193, 257, 385, 513, 769, 1025, 1537, 2049, 3073, 4097, 6145, 8193, 12289, 16385, 24577];
  const DE = [0, 0, 0, 0, 1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10, 11, 11, 12, 12, 13, 13];
  const ORDER = [16, 17, 18, 0, 8, 7, 9, 6, 10, 5, 11, 4, 12, 3, 13, 2, 14, 1, 15];
  const table = (lens, n) => {
    const count = new Uint16Array(16), offs = new Uint16Array(16), sym = new Uint16Array(n);
    for (let i = 0; i < n; i++) count[lens[i]]++;
    count[0] = 0;
    for (let i = 1; i < 16; i++) offs[i] = offs[i - 1] + count[i - 1];
    for (let i = 0; i < n; i++) if (lens[i]) sym[offs[lens[i]]++] = i;
    return { count, sym };
  };
  return (src, size) => {
    const out = new Uint8Array(size);
    let pos = 2, buf = 0, cnt = 0, o = 0;
    const bits = n => { let v = buf; while (cnt < n) { v |= src[pos++] << cnt; cnt += 8; } buf = v >>> n; cnt -= n; return v & ((1 << n) - 1); };
    const decode = h => {
      let code = 0, first = 0, index = 0;
      for (let len = 1; len < 16; len++) {
        code |= bits(1);
        const c = h.count[len];
        if (code - c < first) return h.sym[index + (code - first)];
        index += c; first += c; first <<= 1; code <<= 1;
      }
      throw new Error("inflate: bad code");
    };
    const codes = (lit, dist) => {
      for (;;) {
        const s = decode(lit);
        if (s < 256) out[o++] = s;
        else if (s === 256) return;
        else {
          const len = LB[s - 257] + bits(LE[s - 257]), ds = decode(dist), d = DB[ds] + bits(DE[ds]);
          for (let k = 0; k < len; k++, o++) out[o] = out[o - d];
        }
      }
    };
    let last;
    do {
      last = bits(1);
      const type = bits(2);
      if (type === 0) {
        buf = 0; cnt = 0;
        const n = src[pos] | (src[pos + 1] << 8); pos += 4;
        for (let k = 0; k < n; k++) out[o++] = src[pos++];
      } else if (type === 1) {
        const l = new Uint8Array(288);
        for (let i = 0; i < 288; i++) l[i] = i < 144 ? 8 : i < 256 ? 9 : i < 280 ? 7 : 8;
        codes(table(l, 288), table(new Uint8Array(30).fill(5), 30));
      } else if (type === 2) {
        const nl = bits(5) + 257, nd = bits(5) + 1, nc = bits(4) + 4, cl = new Uint8Array(19);
        for (let i = 0; i < nc; i++) cl[ORDER[i]] = bits(3);
        const ch = table(cl, 19), L = new Uint8Array(nl + nd);
        for (let i = 0; i < nl + nd;) {
          const s = decode(ch);
          if (s < 16) L[i++] = s;
          else {
            const [v, r] = s === 16 ? [L[i - 1], 3 + bits(2)] : s === 17 ? [0, 3 + bits(3)] : [0, 11 + bits(7)];
            for (let k = 0; k < r; k++) L[i++] = v;
          }
        }
        codes(table(L.subarray(0, nl), nl), table(L.subarray(nl), nd));
      } else throw new Error("inflate: bad block");
    } while (!last);
    return out;
  };
})();
/** An area texture's pixels (RGBA bytes): unpacked the first time. */
function areaBytes(name) {
  const t = AREATEX[name];
  if (!t._px) {
    const b = atob(t.z != null ? t.z : t.d), a = new Uint8Array(b.length);
    for (let i = 0; i < b.length; i++) a[i] = b.charCodeAt(i);
    t._px = t.z != null ? INFLATE(a, t.w * t.h * 4) : a;
  }
  return t._px;
}

// (0.55, John's 13:12: "the styles of the interiors need to feel the same as the exteriors") Every picture crisp, as
// the outside's are: a few solid shades with clean lines. The old speckle (noise) is kept only as a trace.
const RETRO_NOISE = 0.2;
class Pix {
  constructor(w, h) { this.w = w; this.h = h; this.d = new Uint8ClampedArray(w * h * 4); }
  set(x, y, c, a = 1) { x |= 0; y |= 0; if (x < 0 || y < 0 || x >= this.w || y >= this.h) return; const i = (y * this.w + x) * 4; this.d[i] = c[0]; this.d[i + 1] = c[1]; this.d[i + 2] = c[2]; this.d[i + 3] = a * 255; }
  get(x, y) { x = Math.max(0, Math.min(this.w - 1, x | 0)); y = Math.max(0, Math.min(this.h - 1, y | 0)); const i = (y * this.w + x) * 4; return [this.d[i], this.d[i + 1], this.d[i + 2]]; }
  alpha(x, y) { const i = ((y | 0) * this.w + (x | 0)) * 4; return this.d[i + 3] / 255; }
  rect(x, y, w, h, c, a = 1) { for (let j = y; j < y + h; j++) for (let i = x; i < x + w; i++) this.set(i, j, c, a); }
  noise(x, y, w, h, c, n, r) { n *= RETRO_NOISE; for (let j = y; j < y + h; j++) for (let i = x; i < x + w; i++) this.set(i, j, shadec(c, (r() - 0.5) * n)); }
  fill(c, n = 0, r = Math.random) { this.noise(0, 0, this.w, this.h, c, n, r); }
  // A raised panel: lit along the top and left, shaded along the bottom and right (light from the upper left, as everywhere here).
  bevel(x, y, w, h, c, k = 0.16, n = 0, r = Math.random) {
    for (let j = y; j < y + h; j++) for (let i = x; i < x + w; i++) {
      let v = n ? shadec(c, (r() - 0.5) * n * RETRO_NOISE) : c;
      if (j === y || i === x) v = shadec(v, k); else if (j === y + h - 1 || i === x + w - 1) v = shadec(v, -k * 1.3);
      this.set(i, j, v);
    }
  }
  line(x0, y0, x1, y1, c, a = 1) { const n = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)) || 1; for (let i = 0; i <= n; i++) this.set(Math.round(x0 + (x1 - x0) * i / n), Math.round(y0 + (y1 - y0) * i / n), c, a); }
  disc(cx, cy, rad, c, a = 1) { for (let j = Math.floor(cy - rad); j <= cy + rad; j++) for (let i = Math.floor(cx - rad); i <= cx + rad; i++) if ((i - cx) ** 2 + (j - cy) ** 2 <= rad * rad) this.set(i, j, c, a); }
  ring(cx, cy, rad, c, a = 1) { for (let t = 0; t < 64; t++) this.set(Math.round(cx + Math.cos(t / 64 * 6.283) * rad), Math.round(cy + Math.sin(t / 64 * 6.283) * rad), c, a); }
  text(s, x, y, c, a = 1) { let cx = x; for (const ch of s.toUpperCase()) { const g = FONT3[ch]; if (g) for (let j = 0; j < 5; j++) for (let i = 0; i < 3; i++) if (g[j * 3 + i] === "1") this.set(cx + i, y + j, c, a); cx += ch === " " ? 3 : 4; } return cx; }
  // A picture from John's asset pack (PACKTEX), at x, y; f(r, g, b, a) may change each pixel.
  pack(name, x = 0, y = 0, f) {
    this._raw = true;
    const t = PACKTEX[name], d = atob(t.d);
    for (let j = 0; j < t.h; j++) for (let i = 0; i < t.w; i++) {
      const o = (j * t.w + i) * 4; let c = [d.charCodeAt(o), d.charCodeAt(o + 1), d.charCodeAt(o + 2), d.charCodeAt(o + 3)];
      if (f) c = f(c);
      if (c[3]) this.set(x + i, y + j, c, c[3] / 255);
    }
  }
  // One of the mod's own textures for the looks only some places have (AREATEX: tools/lookarea.py), at x, y.
  area(name, f) {
    this._raw = true;
    const t = AREATEX[name], d = areaBytes(name);
    for (let j = 0; j < t.h; j++) for (let i = 0; i < t.w; i++) {
      const o = (j * t.w + i) * 4; let c = [d[o], d[o + 1], d[o + 2], d[o + 3]];
      if (f) c = f(c, i, j);
      if (c[3]) this.set(i, j, c, c[3] / 255);
    }
  }
  canvas() { const cv = document.createElement("canvas"); cv.width = this.w; cv.height = this.h; cv.getContext("2d").putImageData(new ImageData(this.d, this.w, this.h), 0, 0); return cv; }
}
// A pack's leaves cut round: only what's inside a ragged circle is kept (so a leafy face reads as a round tuft, not
// a square); dense, its gaps in the middle filled with the leaves' own deep shade.
function leafBlob(P, name, dense) {
  const Q = new Pix(16, 16); Q.pack(name);
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
    const n = ((x * 37 + y * 91) % 13) / 13, d = Math.hypot(x - 7.5, y - 7.5) / 8;
    if (d > 0.98 - 0.16 * n) continue;
    if (Q.alpha(x, y)) P.set(x, y, Q.get(x, y), 1);
    else if (dense && d < 0.72) P.set(x, y, mixc(hx("#22491F"), hx("#2F6A24"), n), 1);
  }
}
// The pack's big leaf cut to a leaf's shape: its tip at the top, widest two thirds of the way down, narrowing to the
// stalk at the bottom, a paler vein down its middle.
function leafShape() {
  const Q = new Pix(16, 16), L = new Pix(16, 16); Q.pack("big_leaf");
  for (let y = 0; y < 16; y++) {
    const t = (y + 0.5) / 16, half = 7.2 * Math.pow(Math.sin(Math.PI * Math.min(1, t * 1.08)), 0.75) * (t > 0.85 ? (1 - t) / 0.15 * 0.6 + 0.4 : 1);
    for (let x = 0; x < 16; x++) {
      if (Math.abs(x - 7.5) > half) continue;
      const c = Q.alpha(x, y) ? Q.get(x, y) : hx("#4C9330");
      L.set(x, y, x === 7 || x === 8 ? mixc(c, hx("#BCE56C"), 0.2) : c, 1);
    }
  }
  return L;
}
function drawerFronts(P, r, c) {
  for (let i = 0; i < 2; i++) { P.bevel(0, i * 8, 16, 8, c, 0.1, 0.012, r); P.rect(6, i * 8 + 3, 4, 1, shadec(c, -0.45)); P.rect(6, i * 8 + 4, 4, 1, C.goldL); }
}
function textWidth(s) { let n = 0; for (const ch of s) n += ch === " " ? 3 : 4; return n - 1; }
// A 3 by 5 pixel font for signs, boards and screens.
const FONT3 = {};
("A010101111101101 B110101110101110 C011100100100011 D110101101101110 E111100110100111 F111100110100100 G011100101101011 H101101111101101 I111010010010111 " +
 "J001001001101010 K101101110101101 L100100100100111 M101111111101101 N110101101101101 O010101101101010 P110101110100100 Q010101101110011 R110101110101101 " +
 "S011100010001110 T111010010010010 U101101101101111 V101101101101010 W101101111111101 X101101010101101 Y101101010010010 Z111001010100111 0111101101101111 " +
 "1010110010010111 2110001010100111 3110001010001110 4101101111001001 5111100110001110 6011100111101111 7111001010010010 8111101111101111 9111101111001110 " +
 ".000000000000010 !010010010000010 ?110001010000010 -000000111000000 :000010000010000 '010010000000000 /001001010100100 +000010111010000 &010101010101011")
  .split(" ").forEach(t => { FONT3[t[0]] = t.slice(1); });
FONT3[" "] = "000000000000000";

const C = {
  oak: hx("#C99A5E"), oakL: hx("#E2B87D"), oakD: hx("#9F6E3C"), gap: hx("#6A4322"),
  walnut: hx("#7C5134"), walnutL: hx("#9A6A46"), walnutD: hx("#56351F"),
  cream: hx("#F3EAD7"), white: hx("#F6F4EE"), mint: hx("#BFE3D2"), teal: hx("#2F8C7A"), tealD: hx("#1E5F54"),
  cap: hx("#2B2522"), steel: hx("#B9C3C9"), steelD: hx("#7D8990"), black: hx("#23262B"), ink: hx("#26304A"),
  red: hx("#D9524E"), redD: hx("#9E3433"), blue: hx("#4C86C8"), blueD: hx("#2F5D96"), yellow: hx("#F2C744"), green: hx("#5DAE52"), greenD: hx("#3B7D3A"),
  leaf: hx("#4E9A48"), leafL: hx("#7CC466"), leafD: hx("#2F6B34"), sky: hx("#8FD0F2"), skyL: hx("#D9F1FB"), terracotta: hx("#C2693F"),
  skin: hx("#E9B48C"), pink: hx("#F08AA8"), purple: hx("#8E6BC8"), orange: hx("#F08A3C"), gold: hx("#E8B93A"), goldL: hx("#FBE38A")
};
const BOOKS = ["#C2483F", "#3F6FB0", "#E2B13C", "#4E9A55", "#8A5AB8", "#E07A3A", "#2F7F86", "#D9D0BD", "#5A4A3E", "#B8476E"].map(hx);

function planks(P, r, base, lt, dk, gap, rows = 4, run = 16) {
  // (0.55) Crisp boards, as the outside's: each board one solid tone, lit along its top edge, a dark gap at its foot,
  // its end joints clean, a knot here and there.
  const n = P.h / rows, SEAMS = [0.3, 0.78, 0.12, 0.56, 0.92, 0.4, 0.2, 0.66], TONES = [0.03, -0.03, 0.05, -0.01];
  for (let row = 0; row < n; row++) {
    const y0 = row * rows, tone = TONES[row % 4], seam = Math.floor(SEAMS[row % 8] * P.w);
    for (let y = y0; y < y0 + rows; y++) for (let x = 0; x < P.w; x++) {
      let c = shadec(base, tone);
      if (y === y0) c = mixc(c, lt, 0.6);
      else if (y === y0 + rows - 1) c = mixc(c, gap, 0.62);
      else if (rows > 4 && y === y0 + rows - 2) c = mixc(c, dk, 0.22);
      if (rows > 4 && y === y0 + 2 && x === (seam + 11) % P.w) c = mixc(c, dk, 0.55);
      if (x === seam || (run < P.w && x === (seam + run) % P.w)) c = gap;
      P.set(x, y, c);
    }
  }
}
function fabric(P, r, base, k = 0.07) {
  // (0.55) A tidy weave, solid: a soft darker thread every fourth row and column, a lit fleck in each square of it.
  const row = shadec(base, -0.075), col = shadec(base, -0.035), fleck = shadec(base, 0.07);
  for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) {
    let c = base;
    if (y % 4 === 3) c = row; else if (x % 4 === 3) c = col; else if (x % 4 === 1 && y % 4 === 1) c = fleck;
    P.set(x, y, c);
  }
}
function wallpaper(P, r, base, stripe, motif) {
  // (0.55) Crisp: the paper one colour, its stripes clean, its little motif solid.
  P.rect(0, 0, P.w, P.h, base);
  for (let y = 0; y < P.h; y++) for (const sx of [0, 8]) { P.set(sx, y, mixc(base, stripe, 0.8)); P.set(sx + 1, y, mixc(base, stripe, 0.4)); }
  if (motif) for (const [mx, my] of [[4, 3], [12, 11]]) { P.set(mx, my, motif); P.set(mx - 1, my + 1, motif); P.set(mx + 1, my + 1, motif); P.set(mx, my + 2, motif); P.set(mx, my + 1, mixc(motif, base, 0.5)); }
}
// (0.55) A wall as the outside's are: one solid colour, each block's course lit along its top and shaded at its foot;
// a wallpaper's clean stripes if it has them.
function wallCrisp(P, base, o = {}) {
  for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) {
    let c = base;
    if (o.stripes) { if (x % 8 === 0) c = shadec(base, o.stripes); else if (x % 8 === 1) c = shadec(base, o.stripes * 0.45); }
    if (y === 0) c = shadec(c, 0.05); else if (y === P.h - 1) c = shadec(c, -0.06);
    P.set(x, y, c);
  }
}
function leaves(P, r, base, lt, dk, hole = 0.16) {
  for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) {
    const v = r();
    if (v < hole) { P.set(x, y, dk, 0); continue; }
    let c = shadec(base, (r() - 0.5) * 0.18);
    if (v > 0.86) c = lt; else if (v < 0.3) c = dk;
    P.set(x, y, c);
  }
  // A few leaves picked out: a lit edge over a dark one.
  for (let i = 0; i < P.w * P.h / 40; i++) { const x = (r() * P.w) | 0, y = (r() * P.h) | 0; P.set(x, y, shadec(lt, 0.2)); P.set(x + 1, y, lt); P.set(x, y + 1, dk); }
}

// Minecraft-style blocks: 16 pixels to a block, four boards to a plank, soft grain; colours as the world's blocks.
function mcPlanks(P, r, base) {
  const lt = shadec(base, 0.16), dk = shadec(base, -0.2), gap = shadec(base, -0.42);
  for (let row = 0; row < 4; row++) {
    const y0 = row * 4, seam = [3, 11, 7, 14][row], tone = [0.02, -0.04, 0.03, -0.02][row];
    for (let y = y0; y < y0 + 4; y++) for (let x = 0; x < 16; x++) {
      let c = shadec(base, tone + (r() - 0.5) * 0.05);
      if (((x * 7 + row * 5 + y * 3) % 11) === 0 && y !== y0 + 3) c = mixc(c, dk, 0.35);
      if (y === y0) c = mixc(c, lt, 0.35);
      if (y === y0 + 3) c = mixc(c, gap, 0.55);
      if (x === seam) c = mixc(c, gap, 0.7);
      P.set(x, y, c);
    }
  }
}
// Our own floor for the houses: wood in squares, as the newer games' houses have it. Each block is one square tile of four
// boards, the grain turning a quarter between neighbours, with a thin dark seam round each square.
function woodSquares(P, r, base) {
  // (0.55) Crisp, as the outside's paving: each square four boards, each one solid tone, lit along one edge, a dark
  // gap along the other, one clean end joint each; a dark seam round the square.
  const lt = shadec(base, 0.12), dk = shadec(base, -0.13), seam = shadec(base, -0.26), TONES = [0.03, -0.015, 0.045, 0], JOINT = [10, 4, 13, 7];
  for (let ty = 0; ty < 2; ty++) for (let tx = 0; tx < 2; tx++) {
    const across = (tx + ty) % 2 === 0;
    for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
      const u = across ? x : y, v = across ? y : x, board = v >> 2;
      let c = shadec(base, TONES[board]);
      if ((v & 3) === 0) c = mixc(c, lt, 0.5);
      else if ((v & 3) === 3) c = mixc(c, dk, 0.5);
      if (u === JOINT[board]) c = mixc(c, dk, 0.55);
      if (x === 0 || y === 0) c = seam;
      P.set(tx * 16 + x, ty * 16 + y, c);
    }
  }
}
function mcStone(P, r, base, n = 0.07, spots = 0) { P.fill(base, n, r); for (let i = 0; i < spots; i++) { const x = r() * 16, y = r() * 16; P.set(x, y, shadec(base, (r() - 0.5) * 0.08)); } }
function mcWool(P, r, base) {
  // (0.55, 13:12: "very solid"; 13:30: no speckles) One solid colour; a rug's depth is in its blocks' shades (rug()).
  P.rect(0, 0, 16, 16, base);
}
function mcCheck(P, r, a, b) {
  // (0.55) Crisp tiles, as the outside's: each one solid, lit along its top and left, shaded along its foot and right.
  for (let ty = 0; ty < 2; ty++) for (let tx = 0; tx < 2; tx++) {
    const c = (tx + ty) % 2 ? b : a;
    for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
      let v = c;
      if (x === 0 || y === 0) v = shadec(c, 0.09); else if (x === 15 || y === 15) v = shadec(c, -0.1);
      P.set(tx * 16 + x, ty * 16 + y, v);
    }
  }
}
const TEXDEF = {
  sqHoney: [32, 32, (P, r) => woodSquares(P, r, hx("#C9A06A"))], sqLight: [32, 32, (P, r) => woodSquares(P, r, hx("#D9B983"))],
  sqPale: [32, 32, (P, r) => woodSquares(P, r, hx("#E2D0B0"))], sqDark: [32, 32, (P, r) => woodSquares(P, r, hx("#94704A"))],
  mcOak: [16, 16, (P, r) => mcPlanks(P, r, hx("#B8945F"))], mcSpruce: [16, 16, (P, r) => mcPlanks(P, r, hx("#7A5A38"))], mcBirch: [16, 16, (P, r) => mcPlanks(P, r, hx("#D9C48C"))],
  mcPale: [16, 16, (P, r) => mcPlanks(P, r, hx("#E6DAD2"))], mcDarkOak: [16, 16, (P, r) => mcPlanks(P, r, hx("#4E3622"))], mcAcacia: [16, 16, (P, r) => mcPlanks(P, r, hx("#B4623A"))],
  mcCream: [16, 16, P => wallCrisp(P, hx("#F2E4C6"), { stripes: 0.05 })], mcSky: [16, 16, P => wallCrisp(P, hx("#C3DFF1"), { stripes: 0.07 })],
  mcSage: [16, 16, P => wallCrisp(P, hx("#D6E3C6"), { stripes: 0.05 })], mcNavy: [16, 16, P => wallCrisp(P, hx("#35567A"), { stripes: 0.06 })],
  mcQuartzCheck: [32, 32, (P, r) => mcCheck(P, r, hx("#EEEAE2"), hx("#BFD8CC"))], mcBlueCheck: [32, 32, (P, r) => mcCheck(P, r, hx("#EEF2F4"), hx("#9CC4E0"))],
  mcStripped: [16, 16, (P, r) => { for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) P.set(x, y, shadec(hx("#CDA673"), x % 4 === 0 ? -0.1 : x % 4 === 1 ? 0.06 : y === 0 ? 0.08 : 0)); }],
  mcLabTile: [32, 32, (P, r) => mcCheck(P, r, hx("#EEF0EF"), hx("#DCE2E1"))],
  mcLabWall: [16, 16, P => wallCrisp(P, hx("#F3F6F5"))],
  mcCyan: [16, 16, (P, r) => mcStone(P, r, hx("#6FA9B0"), 0.05, 4)],
  labPanel: [16, 16, (P, r) => { P.fill(hx("#D9DEDD"), 0.03, r); P.rect(0, 0, 16, 1, hx("#F4F6F5")); P.rect(0, 15, 16, 1, hx("#A9B2B0")); P.rect(2, 3, 5, 4, hx("#2B3A44")); P.rect(3, 4, 3, 2, hx("#58D3A0"));
    P.rect(9, 3, 2, 2, hx("#E5525C")); P.rect(12, 3, 2, 2, hx("#F2C12E")); P.rect(9, 6, 2, 2, hx("#5AA9E6")); P.rect(12, 6, 2, 2, hx("#58D3A0"));
    for (let i = 0; i < 6; i++) P.rect(2 + i * 2, 10, 1, 3, hx("#7E8886")); P.rect(2, 13, 12, 1, hx("#7E8886")); }],
  vent: [16, 16, (P, r) => { P.fill(hx("#B9C1BF"), 0.03, r); for (let y = 2; y < 16; y += 3) P.rect(1, y, 14, 1, hx("#7E8886")); }],
  mcGlass: [16, 16, (P, r) => { P.fill(hx("#DDEFF5"), 0.02, r); P.rect(0, 0, 16, 1, hx("#FFFFFF")); P.rect(0, 15, 16, 1, hx("#BFD6DD")); P.rect(0, 0, 1, 16, hx("#FFFFFF")); P.rect(15, 0, 1, 16, hx("#BFD6DD")); P.line(3, 6, 6, 3, hx("#FFFFFF")); P.line(3, 9, 9, 3, hx("#FFFFFF")); }],

  // Furniture woods: one smooth colour each (lacquered, no planks).
  oak: [32, 32, (P, r) => P.fill(C.oak, 0.025, r)],
  walnut: [32, 32, (P, r) => P.fill(C.walnut, 0.025, r)],
  honey: [32, 32, (P, r) => P.fill(hx("#DDB37A"), 0.02, r)],
  pale: [32, 32, (P, r) => P.fill(hx("#E6CDA4"), 0.02, r)],
  darkWood: [32, 32, (P, r) => P.fill(hx("#4E3524"), 0.025, r)],
  oakFloor: [32, 32, (P, r) => planks(P, r, hx("#C99A5E"), hx("#E0B57A"), hx("#A5733F"), hx("#7A4E2A"), 8, 32)],
  honeyFloor: [32, 32, (P, r) => planks(P, r, hx("#D9AA68"), hx("#EDC88B"), hx("#B9894F"), hx("#86592F"), 8, 32)],
  paleFloor: [32, 32, (P, r) => planks(P, r, hx("#E2C899"), hx("#F1DDB8"), hx("#C9AB79"), hx("#A08256"), 8, 32)],
  walnutFloor: [32, 32, (P, r) => planks(P, r, hx("#8A5C3B"), hx("#A5734E"), hx("#6A4429"), hx("#4A2E1A"), 8, 32)],
  // The stairs' treads (13:29; 0.57, 15:46: "like the laminate where it's loads of little lines ... a little bit more
  // seamless"): one smooth piece of honey varnished wood each, no grain lines, only a soft gloss and a lighter nosing.
  tread: [16, 16, (P, r) => {
    const base = hx("#B98249");
    for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
      let k = 0;
      if (y >= 5 && y <= 8) k = 0.035;
      if (y >= 14) k = 0.08;
      P.set(x, y, shadec(base, k));
    }
  }],
  checker: [16, 16, (P, r) => {
    for (let ty = 0; ty < 2; ty++) for (let tx = 0; tx < 2; tx++) {
      const c = (tx + ty) % 2 ? C.mint : C.cream;
      P.bevel(tx * 8, ty * 8, 8, 8, c, 0.08, 0.035, r);
      P.rect(tx * 8, ty * 8, 8, 1, hx("#D7CCB4")); P.rect(tx * 8, ty * 8, 1, 8, hx("#D7CCB4"));
      P.set(tx * 8 + 2, ty * 8 + 2, shadec(c, 0.35));
    }
  }],
  tileWhite: [16, 16, (P, r) => {
    for (let ty = 0; ty < 4; ty++) for (let tx = 0; tx < 4; tx++) { P.bevel(tx * 4, ty * 4, 4, 4, hx("#F4F6F4"), 0.06, 0.03, r); P.rect(tx * 4, ty * 4 + 3, 4, 1, hx("#C9D3D1")); P.rect(tx * 4 + 3, ty * 4, 1, 4, hx("#C9D3D1")); }
  }],
  tileBlue: [16, 16, (P, r) => {
    for (let ty = 0; ty < 4; ty++) for (let tx = 0; tx < 4; tx++) { const c = (tx + ty) % 3 === 0 ? hx("#9CC8E6") : hx("#E8F2F8"); P.bevel(tx * 4, ty * 4, 4, 4, c, 0.06, 0.03, r); P.rect(tx * 4, ty * 4 + 3, 4, 1, hx("#B8CAD6")); P.rect(tx * 4 + 3, ty * 4, 1, 4, hx("#B8CAD6")); }
  }],
  // (0.55) Pictures for your room's side walls, our own, crisp: the beach at sunset, the hills under the stars, a
  // snapshot of you and Mom in front of the house.
  picSunset: [32, 24, P => {
    const sky = ["#F6C86A", "#F4A65E", "#EE8A5C", "#D96C6A"];
    for (let y = 0; y < 13; y++) P.rect(0, y, 32, 1, hx(sky[Math.min(3, y >> 2)]));
    P.disc(16, 12, 4.4, hx("#FFE59A")); P.rect(0, 13, 32, 6, hx("#3E7CC4"));
    for (const [x, y, w] of [[6, 14, 6], [18, 15, 8], [10, 17, 5], [22, 17, 4]]) P.rect(x, y, w, 1, hx("#7FB2E6"));
    P.rect(12, 13, 9, 1, hx("#F6C86A")); P.rect(14, 14, 5, 1, hx("#F4A65E"));
    P.rect(0, 19, 32, 5, hx("#F1D79A")); P.rect(0, 19, 32, 1, hx("#FFF1C4"));
    P.rect(25, 9, 1, 4, hx("#5A3A2A")); P.line(26, 9, 29, 11, hx("#FFFFFF")); P.rect(23, 13, 6, 1, hx("#5A3A2A"));
  }],
  picStars: [32, 24, P => {
    P.rect(0, 0, 32, 24, hx("#1E2E5A")); P.rect(0, 0, 32, 6, hx("#18244A"));
    for (const [x, y] of [[3, 2], [9, 5], [14, 1], [20, 4], [27, 2], [6, 9], [24, 8], [17, 7], [30, 6], [11, 10]]) P.set(x, y, hx("#FFFFFF"));
    for (const [x, y] of [[14, 1], [27, 2]]) { P.set(x - 1, y, hx("#BFD3FF")); P.set(x + 1, y, hx("#BFD3FF")); P.set(x, y - 1, hx("#BFD3FF")); P.set(x, y + 1, hx("#BFD3FF")); }
    P.disc(25, 5, 2.4, hx("#FFF4C2")); P.disc(26, 4, 2, hx("#1E2E5A"));
    for (let x = 0; x < 32; x++) { const h = 15 - Math.round(Math.sin(x / 5) * 2 + Math.sin(x / 2.3) * 0.8); P.rect(x, h, 1, 24 - h, hx("#2F5A3A")); P.set(x, h, hx("#4B7E50")); }
    for (let x = 0; x < 32; x++) { const h = 19 - Math.round(Math.sin(x / 4 + 2) * 1.5); P.rect(x, h, 1, 24 - h, hx("#244A2E")); }
    P.rect(7, 17, 3, 2, hx("#E8D9B0")); P.rect(7, 16, 3, 1, hx("#C9433F")); P.set(8, 17, hx("#FFD86A"));
  }],
  picSnap: [24, 20, P => {
    P.rect(0, 0, 24, 20, hx("#FFFFFF")); P.rect(2, 2, 20, 14, hx("#9CD3F2"));
    P.rect(2, 11, 20, 5, hx("#6DBA5C")); P.rect(12, 5, 8, 6, hx("#F2EEE4")); P.rect(11, 3, 10, 2, hx("#C9433F")); P.rect(15, 8, 2, 3, hx("#8A5A3A"));
    P.rect(5, 6, 3, 3, hx("#F1C6A0")); P.rect(5, 5, 3, 1, hx("#6A3E2A")); P.rect(4, 9, 5, 4, hx("#E2484A"));
    P.rect(9, 8, 2, 2, hx("#F1C6A0")); P.rect(9, 7, 2, 1, hx("#C9433F")); P.rect(9, 10, 2, 3, hx("#3F6FB0"));
    P.rect(2, 17, 9, 1, hx("#C9C2B4"));
  }],
  paperMum: [16, 16, (P, r) => wallpaper(P, r, hx("#F3E7CF"), hx("#C9DDB5"), hx("#E3A9A0"))],
  paperRoom: [16, 16, (P, r) => wallpaper(P, r, hx("#DCEBF3"), hx("#B9D3E6"), hx("#F2D17A"))],
  paperRival: [16, 16, (P, r) => wallpaper(P, r, hx("#E6E8DD"), hx("#C6CDB8"), hx("#8DB0C9"))],
  paperRivalRoom: [16, 16, (P, r) => { P.fill(hx("#2D4A66"), 0.04, r); for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) if ((x + y) % 8 === 0) P.set(x, y, hx("#3A5D7E")); P.set(3, 4, hx("#F2D17A")); P.set(11, 12, hx("#F2D17A")); }],
  cap: [16, 16, (P, r) => P.fill(C.cap, 0.06, r)],
  paint: [16, 16, (P, r) => P.fill(C.white, 0.03, r)],
  mintPaint: [16, 16, (P, r) => P.fill(hx("#A9D8C4"), 0.035, r)],
  counter: [16, 16, (P, r) => { P.fill(hx("#ECEAE4"), 0.04, r); for (let i = 0; i < 14; i++) P.set(r() * 16, r() * 16, hx("#BDB7AD")); }],
  darkTop: [16, 16, (P, r) => { P.fill(hx("#3B3F46"), 0.06, r); for (let i = 0; i < 10; i++) P.set(r() * 16, r() * 16, hx("#5E646D")); }],
  steel: [16, 16, (P, r) => { for (let y = 0; y < 16; y++) { const t = (r() - 0.5) * 0.08; for (let x = 0; x < 16; x++) P.set(x, y, shadec(C.steel, t + (r() - 0.5) * 0.04 + (y < 2 ? 0.12 : 0))); } }],
  plastic: [16, 16, (P, r) => P.fill(C.black, 0.05, r)],
  greyPlastic: [16, 16, (P, r) => P.fill(hx("#C9CCD2"), 0.04, r)],
  sofa: [16, 16, (P, r) => fabric(P, r, hx("#3F9C8A"))],
  sofaL: [16, 16, (P, r) => fabric(P, r, hx("#5CB8A3"))],
  redFabric: [16, 16, (P, r) => fabric(P, r, hx("#C9524E"))],
  blueFabric: [16, 16, (P, r) => fabric(P, r, hx("#4C7FC0"))],
  cushion: [16, 16, (P, r) => fabric(P, r, hx("#F1C76A"))],
  linen: [16, 16, (P, r) => fabric(P, r, hx("#F7F4EC"), 0.04)],
  quilt: [16, 16, (P, r) => {
    const cols = [hx("#E9806B"), hx("#F6D58A"), hx("#8CC6B5"), hx("#F4EEE2")];
    for (let ty = 0; ty < 2; ty++) for (let tx = 0; tx < 2; tx++) {
      const c = cols[(tx + ty * 2 + (tx === ty ? 1 : 0)) % 4];
      for (let y = 0; y < 8; y++) for (let x = 0; x < 8; x++) P.set(tx * 8 + x, ty * 8 + y, shadec(c, ((x + y) % 2 ? 0.03 : -0.03) + (x === 0 || y === 0 ? -0.12 : 0)));
      P.set(tx * 8 + 4, ty * 8 + 4, shadec(c, -0.25));
    }
  }],
  quiltBlue: [16, 16, (P, r) => {
    const cols = [hx("#3F5F9E"), hx("#2E3F66"), hx("#C9524E"), hx("#E8E2D2")];
    for (let ty = 0; ty < 2; ty++) for (let tx = 0; tx < 2; tx++) { const c = cols[(tx * 3 + ty) % 4]; for (let y = 0; y < 8; y++) for (let x = 0; x < 8; x++) P.set(tx * 8 + x, ty * 8 + y, shadec(c, x === 0 || y === 0 ? -0.14 : x === 1 || y === 1 ? 0.07 : 0)); }
  }],
  // Leaves from John's asset pack, at the rooms' 16 pixels a block: the azalea's sprigs cut round (so a bush's every
  // side is a round tuft of leaves, never a square), the denser one fuller in the middle. No solid inside anywhere.
  leaf: [16, 16, P => leafBlob(P, "azalea_leaves", false)],
  leafSolid: [16, 16, P => leafBlob(P, "azalea_leaves", true)],
  flowerLeaf: [16, 16, P => leafBlob(P, "flowering_azalea_leaves", false)],
  flowerLeafSolid: [16, 16, P => leafBlob(P, "flowering_azalea_leaves", true)],
  azaleaPlant: [16, 16, P => P.pack("azalea_plant")],
  fern: [16, 16, P => P.pack("fern")],
  fernTall: [16, 16, P => P.pack("large_fern_top")],
  // The big leaf turned four ways (its tip north, east, south, west), so a plant's leaves point out from its middle.
  // (Each cut to a leaf's shape, pointed at the tip and narrowing to its stalk, so none is a green square.)
  bigLeaf0: [16, 16, P => { const Q = leafShape(); for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) if (Q.alpha(x, y)) P.set(x, y, Q.get(x, y), 1); }],
  bigLeaf1: [16, 16, P => { const Q = leafShape(); for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) if (Q.alpha(x, y)) P.set(15 - y, x, Q.get(x, y), 1); }],
  bigLeaf2: [16, 16, P => { const Q = leafShape(); for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) if (Q.alpha(x, y)) P.set(15 - x, 15 - y, Q.get(x, y), 1); }],
  bigLeaf3: [16, 16, P => { const Q = leafShape(); for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) if (Q.alpha(x, y)) P.set(y, 15 - x, Q.get(x, y), 1); }],
  stem: [16, 16, (P, r) => P.fill(hx("#4F8A34"), 0.12, r)],
  treeLeaf: [16, 16, (P, r) => leaves(P, r, hx("#3F8A44"), hx("#6DBA5A"), hx("#255C2D"), 0)],
  // Pots from John's asset pack's flower pot: its smooth terracotta, and the same shading glazed white (a blue band).
  pot: [10, 12, P => P.pack("pot")],
  potWhite: [10, 12, P => { P.pack("pot_white"); for (let x = 0; x < 10; x++) P.set(x, 3, mixc(P.get(x, 3), hx("#6FAED3"), 0.75)); }],
  soil: [16, 16, (P, r) => P.fill(hx("#5A3D27"), 0.2, r)],
  gold: [16, 16, (P, r) => { for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) P.set(x, y, mixc(C.goldL, C.gold, (Math.sin(x * 0.7 + y * 0.3) + 1) / 2 * 0.8 + r() * 0.2)); }],
  silver: [16, 16, (P, r) => { for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) P.set(x, y, mixc(hx("#F2F4F6"), hx("#A9B2BA"), (Math.sin(x * 0.7 + y * 0.3) + 1) / 2 * 0.8 + r() * 0.2)); }],
  curtain: [16, 16, P => { const F = [0.1, 0.06, 0, 0, -0.04, -0.09, -0.12, -0.04]; for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) P.set(x, y, shadec(hx("#E77D6E"), F[x % 8])); }],
  curtainBlue: [16, 16, P => { const F = [0.1, 0.06, 0, 0, -0.04, -0.09, -0.12, -0.04]; for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) P.set(x, y, shadec(hx("#5B8FD0"), F[x % 8])); }],
  leather: [16, 16, (P, r) => { P.fill(hx("#B8433F"), 0.1, r); P.rect(0, 0, 16, 1, hx("#D86A60")); }],
  bark: [16, 16, (P, r) => { for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) P.set(x, y, shadec(hx("#7A5435"), ((x % 4 === 0) ? -0.18 : 0) + (r() - 0.5) * 0.14)); }],
  grass: [16, 16, (P, r) => {
    P.fill(hx("#6DB257"), 0.06, r);
    for (let i = 0; i < 10; i++) { const x = (r() * 16) | 0, y = (r() * 16) | 0; P.set(x, y, hx("#86C66A")); P.set(x, y + 1, hx("#5A9A48")); }
    for (let i = 0; i < 3; i++) P.set(r() * 16, r() * 16, hx("#52913F"));
  }],
  // The mown stripes of a route's battle pitch: the grass a shade deeper (as Retromon Look's moss is).
  grassMown: [16, 16, (P, r) => {
    P.fill(hx("#5C9E48"), 0.06, r);
    for (let i = 0; i < 10; i++) { const x = (r() * 16) | 0, y = (r() * 16) | 0; P.set(x, y, hx("#74B25A")); P.set(x, y + 1, hx("#4C8A3C")); }
  }],
  path: [16, 16, (P, r) => { P.fill(hx("#D6BC84"), 0.07, r); for (let i = 0; i < 9; i++) { const x = r() * 16, y = r() * 16; P.set(x, y, hx("#B89E66")); P.set(x + 1, y, hx("#E8D3A2")); } }],
  stone: [16, 16, (P, r) => { P.fill(hx("#B9B6AE"), 0.08, r); P.rect(0, 7, 16, 1, hx("#8F8C85")); P.rect(7, 0, 1, 7, hx("#8F8C85")); P.rect(12, 8, 1, 8, hx("#8F8C85")); }],
  siding: [16, 16, (P, r) => { for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) P.set(x, y, shadec(hx("#F2E8D2"), (y % 4 === 3 ? -0.14 : y % 4 === 0 ? 0.06 : 0) + (r() - 0.5) * 0.03)); }],
  labWall: [16, 16, (P, r) => { P.fill(hx("#F1F3F2"), 0.03, r); P.rect(0, 15, 16, 1, hx("#C7CFCC")); P.rect(15, 0, 1, 16, hx("#D3DAD7")); }],
  roofRed: [16, 16, (P, r) => {
    for (let y = 0; y < 16; y++) { const row = y >> 2, off = row % 2 ? 4 : 0; for (let x = 0; x < 16; x++) { let c = shadec(hx("#C9493F"), (y % 4 === 0 ? 0.12 : y % 4 === 3 ? -0.22 : 0) + (r() - 0.5) * 0.06); if ((x + off) % 8 === 0) c = shadec(c, -0.25); P.set(x, y, c); } }
  }],
  roofBlue: [16, 16, (P, r) => {
    for (let y = 0; y < 16; y++) { const row = y >> 2, off = row % 2 ? 4 : 0; for (let x = 0; x < 16; x++) { let c = shadec(hx("#3E6FA8"), (y % 4 === 0 ? 0.12 : y % 4 === 3 ? -0.22 : 0) + (r() - 0.5) * 0.06); if ((x + off) % 8 === 0) c = shadec(c, -0.25); P.set(x, y, c); } }
  }],
  roofGrey: [16, 16, (P, r) => { P.fill(hx("#7E8C93"), 0.06, r); for (let y = 0; y < 16; y += 4) P.rect(0, y, 16, 1, hx("#65727A")); }],
  fence: [16, 16, (P, r) => P.fill(hx("#F4F1EA"), 0.05, r)],
  water: [16, 16, (P, r) => { P.fill(hx("#4BA3D9"), 0.06, r); for (let i = 0; i < 6; i++) { const x = r() * 14, y = r() * 16; P.rect(x | 0, y | 0, 3, 1, hx("#BDE6F7")); } }],
  rubber: [16, 16, (P, r) => P.fill(hx("#3A3F47"), 0.08, r)],
  rugMum: [48, 32, (P, r) => {
    P.fill(hx("#C95A4C"), 0.05, r);
    P.rect(2, 2, 44, 28, hx("#F1E2C4")); P.rect(4, 4, 40, 24, hx("#C95A4C"));
    for (let y = 4; y < 28; y++) for (let x = 4; x < 44; x++) { const d = Math.abs(x - 23.5) / 20 + Math.abs(y - 15.5) / 12; if (d < 0.55 && d > 0.42) P.set(x, y, hx("#F1E2C4")); else if (d < 0.25) P.set(x, y, hx("#E9A23B")); }
    for (let x = 6; x < 44; x += 4) { P.set(x, 3, hx("#9C3E34")); P.set(x, 28, hx("#9C3E34")); }
    for (let i = 0; i < P.w * P.h * 0.04; i++) { const x = r() * 48, y = r() * 32; P.set(x, y, shadec(P.get(x, y), -0.12)); }
  }],
  rugRoom: [32, 32, (P, r) => {
    P.fill(hx("#4E7FC4"), 0.05, r); P.rect(2, 2, 28, 28, hx("#E9F0F7")); P.rect(3, 3, 26, 26, hx("#4E7FC4"));
    for (const [sx, sy] of [[9, 9], [22, 11], [12, 22], [24, 23], [16, 16]]) { P.set(sx, sy, C.yellow); P.set(sx - 1, sy, C.goldL); P.set(sx + 1, sy, C.goldL); P.set(sx, sy - 1, C.goldL); P.set(sx, sy + 1, C.goldL); }
  }],
  rugRival: [32, 32, (P, r) => {
    P.fill(hx("#2F3A44"), 0.05, r);
    for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) if ((((x >> 2) + (y >> 2)) % 2) === 0 && x > 2 && y > 2 && x < 29 && y < 29) P.set(x, y, hx("#E8E2D2"));
    P.rect(0, 0, 32, 2, hx("#C9524E")); P.rect(0, 30, 32, 2, hx("#C9524E"));
  }],
  doormat: [32, 16, (P, r) => {
    P.fill(hx("#B48A55"), 0.16, r);
    P.rect(0, 0, 32, 2, hx("#6E4F2C")); P.rect(0, 14, 32, 2, hx("#6E4F2C")); P.rect(0, 0, 2, 16, hx("#6E4F2C")); P.rect(30, 0, 2, 16, hx("#6E4F2C"));
    for (let x = 4; x < 28; x += 3) P.rect(x, 4, 1, 8, hx("#8A6436"));
  }],
  books: [32, 8, (P, r) => {
    let x = 0;
    while (x < 32) {
      const w = 1 + ((r() * 3) | 0), h = 5 + ((r() * 3) | 0), c = BOOKS[(r() * BOOKS.length) | 0];
      if (r() < 0.12) { x += 1; continue; }
      for (let i = 0; i < w && x + i < 32; i++) for (let j = 8 - h; j < 8; j++) P.set(x + i, j, shadec(c, (i === 0 ? 0.14 : i === w - 1 ? -0.16 : 0) + (j === 8 - h ? 0.18 : 0)));
      if (h > 5) P.set(x, 8 - h + 2, shadec(c, 0.45));
      x += w;
    }
  }],
  // The lab's shelves, packed: books shoulder to shoulder, rows of binders, and white storage boxes.
  booksFull: [32, 8, (P, r) => {
    let x = 0;
    while (x < 32) {
      const w = 1 + ((r() * 3) | 0), h = 6 + ((r() * 3) | 0), c = BOOKS[(r() * BOOKS.length) | 0];
      for (let i = 0; i < w && x + i < 32; i++) for (let j = 8 - Math.min(8, h); j < 8; j++) P.set(x + i, j, shadec(c, (i === 0 ? 0.14 : i === w - 1 ? -0.16 : 0) + (j === 8 - h ? 0.18 : 0)));
      if (h > 6) P.set(x, 8 - h + 2, shadec(c, 0.45));
      x += w;
    }
  }],
  binders: [32, 8, (P, r) => {
    const cols = ["#3A6FD0", "#E5525C", "#F2C12E", "#58A64A", "#7A4FB8", "#2FA3B0"];
    for (let b = 0; b < 8; b++) { const c = hx(cols[(b + ((r() * 2) | 0)) % cols.length]);
      for (let i = 0; i < 4; i++) for (let j = 0; j < 8; j++) P.set(b * 4 + i, j, shadec(c, (i === 0 ? 0.14 : i === 3 ? -0.2 : 0)));
      P.rect(b * 4 + 1, 2, 2, 2, hx("#F4F6F5")); P.set(b * 4 + 1, 6, shadec(c, -0.35)); P.set(b * 4 + 2, 6, shadec(c, -0.35)); }
  }],
  storeBoxes: [32, 8, (P, r) => {
    for (let b = 0; b < 4; b++) { const c = hx(b % 2 ? "#E9E4D8" : "#F4F6F5");
      for (let i = 0; i < 8; i++) for (let j = 0; j < 8; j++) P.set(b * 8 + i, j, shadec(c, (i === 0 ? 0.08 : i === 7 ? -0.18 : 0) + (j === 0 ? 0.08 : 0) + (r() - 0.5) * 0.03));
      P.rect(b * 8 + 2, 3, 4, 2, hx(["#9CC4E0", "#F2C12E", "#E99A2E", "#8FD3A8"][b])); P.rect(b * 8 + 3, 6, 2, 1, shadec(c, -0.3)); }
  }],
  shelfWhite: [16, 16, (P, r) => { P.fill(hx("#F4F5F3"), 0.025, r); P.rect(0, 0, 16, 1, hx("#FFFFFF")); P.rect(0, 15, 16, 1, hx("#D9DDDA")); }],
  cupboardTeal: [16, 16, (P, r) => {
    const c = hx("#3FA7A9");
    P.bevel(0, 0, 16, 4, c, 0.14, 0.02, r); P.rect(6, 1, 4, 1, C.steelD); P.rect(6, 2, 4, 1, C.steel);
    P.bevel(0, 4, 16, 12, c, 0.14, 0.02, r); P.bevel(2, 6, 12, 8, shadec(c, -0.05), 0.08, 0, r); P.rect(12, 8, 1, 3, C.steelD); P.rect(11, 8, 1, 3, C.steel);
  }],
  tealPaint: [16, 16, (P, r) => P.fill(hx("#3FA7A9"), 0.03, r)],
  tankGlass: [16, 16, (P, r) => { P.fill(hx("#BFEFF2"), 0.02, r); P.rect(2, 0, 1, 16, hx("#FFFFFF")); P.rect(4, 0, 1, 16, hx("#E6FBFC")); }],
  redPlastic: [16, 16, (P, r) => { P.fill(hx("#E5525C"), 0.03, r); P.rect(0, 0, 16, 2, hx("#F07C84")); }],
  boardLab: [40, 26, (P, r) => {
    P.fill(hx("#F7F8F6")); P.text("NOTES", 2, 2, hx("#3A6FD0"));
    for (let i = 0; i < 3; i++) { P.rect(2, 9 + i * 5, 2, 2, hx("#E5525C")); P.rect(6, 9 + i * 5, 14 - i * 3, 1, hx("#26304A")); P.rect(6, 11 + i * 5, 9, 1, hx("#7E8886")); }
    P.ring(31, 14, 6, hx("#58A64A"));
    P.rect(29, 12, 1, 1, hx("#26304A")); P.rect(33, 12, 1, 1, hx("#26304A")); P.rect(30, 16, 3, 1, hx("#26304A"));
  }],
  boardMap: [48, 28, (P, r) => {
    P.fill(hx("#F7F8F6")); P.rect(0, 0, 48, 1, hx("#DDE1DE"));
    const land = hx("#8FD3A8"), sea = hx("#9CC4E0");
    P.rect(4, 4, 26, 18, sea); P.rect(6, 6, 6, 12, land); P.rect(12, 6, 14, 5, land); P.rect(20, 11, 6, 9, land); P.rect(12, 13, 6, 5, land);
    for (const [x, y] of [[8, 16], [8, 9], [15, 8], [23, 8], [23, 15], [15, 15]]) P.rect(x, y, 2, 2, hx("#E5525C"));
    P.text("KANTO", 5, 23, hx("#26304A"));
    for (let i = 0; i < 4; i++) { P.rect(33, 5 + i * 5, 12, 1, hx("#3A6FD0")); P.rect(33, 7 + i * 5, 8, 1, hx("#7E8886")); }
    P.rect(34, 24, 6, 2, hx("#E5525C"));
  }],
  cupboard: [16, 16, (P, r) => {
    const c = hx("#7CC4AE");
    P.bevel(0, 0, 16, 4, c, 0.14, 0.02, r); P.rect(6, 1, 4, 1, C.steelD); P.rect(6, 2, 4, 1, C.steel);
    P.bevel(0, 4, 16, 12, c, 0.14, 0.02, r); P.bevel(2, 6, 12, 8, shadec(c, -0.04), 0.08, 0, r); P.rect(12, 8, 1, 3, C.steelD); P.rect(11, 8, 1, 3, C.steel);
  }],
  cupboardWhite: [16, 16, (P, r) => {
    const c = hx("#F1F2EF");
    P.bevel(0, 0, 16, 4, c, 0.1, 0.02, r); P.rect(6, 2, 4, 1, C.steelD);
    P.bevel(0, 4, 16, 12, c, 0.1, 0.02, r); P.bevel(2, 6, 12, 8, shadec(c, -0.05), 0.07, 0, r); P.rect(12, 8, 1, 3, C.steelD);
  }],
  wallCupboard: [16, 16, (P, r) => { const c = hx("#7CC4AE"); P.bevel(0, 0, 16, 16, c, 0.14, 0.02, r); P.bevel(2, 2, 12, 12, shadec(c, -0.04), 0.08, 0, r); P.rect(12, 10, 1, 3, C.steelD); }],
  // Drawer fronts in each furniture wood (two to a front, a handle in the middle of each), so a front's the same
  // solid colour as its body: no stripes.
  drawers: [16, 16, (P, r) => drawerFronts(P, r, hx("#C48A52"))],
  drawersHoney: [16, 16, (P, r) => drawerFronts(P, r, hx("#DDB37A"))],
  drawersPale: [16, 16, (P, r) => drawerFronts(P, r, hx("#E6CDA4"))],
  drawersWalnut: [16, 16, (P, r) => drawerFronts(P, r, C.walnut)],
  drawersOak: [16, 16, (P, r) => drawerFronts(P, r, C.oak)],
  drawersDark: [16, 16, (P, r) => drawerFronts(P, r, hx("#4E3524"))],
  fridge: [16, 48, (P, r) => {
    const c = hx("#F4F6F5");
    P.bevel(0, 0, 16, 16, c, 0.06, 0.015, r); P.bevel(0, 16, 16, 32, c, 0.06, 0.015, r);
    P.rect(0, 16, 16, 1, hx("#AEB6B6"));
    P.rect(13, 9, 1, 6, C.steelD); P.rect(12, 9, 1, 6, C.steel); P.rect(13, 18, 1, 10, C.steelD); P.rect(12, 18, 1, 10, C.steel);
    // A child's drawing and some magnets.
    P.rect(3, 22, 6, 7, hx("#FFFFFF")); P.line(4, 27, 6, 24, C.blue); P.line(6, 24, 8, 27, C.blue); P.disc(7, 24, 1, C.yellow);
    P.rect(5, 21, 2, 1, C.red); P.disc(3, 33, 1, C.green); P.disc(9, 35, 1, C.orange); P.rect(4, 4, 3, 2, C.purple);
  }],
  oven: [16, 16, (P, r) => {
    P.bevel(0, 0, 16, 16, hx("#E6E9EA"), 0.08, 0.02, r);
    for (const kx of [3, 6, 10, 13]) { P.disc(kx, 2, 1, C.black); P.set(kx, 1, C.steel); }
    P.rect(2, 5, 12, 1, C.steelD); P.rect(2, 6, 12, 1, C.steel);
    P.bevel(3, 8, 10, 6, hx("#1D1F24"), 0.12, 0, r); P.rect(4, 9, 3, 1, hx("#4A5058"));
  }],
  hob: [16, 16, (P, r) => {
    P.fill(hx("#1E2126"), 0.04, r);
    P.ring(4.5, 4.5, 2.6, hx("#5A616B")); P.ring(11.5, 4.5, 2.6, hx("#5A616B")); P.ring(4.5, 11.5, 2.6, hx("#E9643C")); P.ring(4.5, 11.5, 1.5, hx("#F0A25A")); P.ring(11.5, 11.5, 2.6, hx("#5A616B"));
    P.set(1, 1, hx("#6B737D"));
  }],
  sink: [16, 16, (P, r) => {
    P.fill(hx("#ECEAE4"), 0.04, r);
    P.bevel(2, 3, 12, 10, hx("#A8B3BA"), -0.2, 0.03, r); P.rect(3, 4, 10, 8, hx("#BCC6CC")); P.disc(8, 8, 1, hx("#6E7880"));
  }],
  splash: [16, 16, (P, r) => { for (let ty = 0; ty < 4; ty++) for (let tx = 0; tx < 4; tx++) { const c = (tx + ty) % 2 ? hx("#FFFFFF") : hx("#DDF0E8"); P.bevel(tx * 4, ty * 4, 4, 4, c, 0.06, 0.02, r); P.rect(tx * 4, ty * 4 + 3, 4, 1, hx("#BFD2CB")); } }],
  wardrobe: [32, 48, (P, r) => {
    const c = hx("#E2C392");
    P.bevel(0, 0, 32, 4, shadec(c, -0.08), 0.14, 0.02, r);
    P.bevel(0, 4, 16, 36, c, 0.12, 0.025, r); P.bevel(16, 4, 16, 36, c, 0.12, 0.025, r);
    P.bevel(3, 8, 10, 28, shadec(c, -0.05), 0.07, 0, r); P.bevel(19, 8, 10, 28, shadec(c, -0.05), 0.07, 0, r);
    P.rect(14, 20, 1, 5, hx("#6E4524")); P.rect(17, 20, 1, 5, hx("#6E4524"));
    P.bevel(0, 40, 32, 8, shadec(c, -0.03), 0.12, 0.02, r); P.rect(13, 43, 6, 1, hx("#6E4524"));
  }],
  whiteboard: [96, 48, (P, r) => {
    P.fill(hx("#FBFCFB"), 0.015, r);
    for (let i = 0; i < 30; i++) P.set(r() * 96, r() * 48, hx("#E7ECEB"));
    P.text("TO DO", 6, 5, hx("#2F5D96")); P.line(6, 11, 24, 11, hx("#2F5D96"));
    P.text("1 WAKE UP", 6, 15, hx("#2F5D96")); P.line(6, 17, 40, 17, hx("#D9524E"));
    P.text("2 SEE THE PROF", 6, 23, hx("#2F5D96"));
    P.text("3 BE CHAMPION!", 6, 31, hx("#2F5D96"));
    // A doodle of a little creature, and a ball.
    P.ring(74, 22, 9, hx("#D9524E")); P.line(65, 22, 83, 22, hx("#D9524E")); P.disc(74, 22, 2, hx("#D9524E"));
    P.line(58, 38, 62, 34, hx("#3B7D3A")); P.line(62, 34, 66, 38, hx("#3B7D3A")); P.line(58, 38, 66, 38, hx("#3B7D3A")); P.set(61, 36, hx("#3B7D3A")); P.set(63, 36, hx("#3B7D3A"));
    P.text("GO!", 82, 38, hx("#3B7D3A"));
  }],
  boardRival: [96, 48, (P, r) => {
    P.fill(hx("#FBFCFB"), 0.015, r);
    P.text("BATTLE PLAN", 6, 5, hx("#C9524E")); P.line(6, 11, 50, 11, hx("#C9524E"));
    P.text("WIN", 6, 16, hx("#23262B")); P.text("WIN AGAIN", 6, 24, hx("#23262B")); P.text("BEAT HIM", 6, 32, hx("#23262B"));
    P.line(40, 31, 76, 37, hx("#C9524E")); P.line(40, 37, 76, 31, hx("#C9524E"));
    P.ring(80, 18, 7, hx("#2F5D96")); P.line(73, 18, 87, 18, hx("#2F5D96"));
  }],
  window: [32, 32, (P, r) => {
    for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) P.set(x, y, mixc(hx("#7EC6EC"), hx("#DDF2FB"), y / 31));
    // Distant hills and trees, a cloud, a streak of reflection.
    for (let x = 0; x < 32; x++) { const h = 24 + Math.round(Math.sin(x * 0.35) * 1.5 + Math.sin(x * 0.9) * 0.8); for (let y = h; y < 32; y++) P.set(x, y, y === h ? hx("#7FC07A") : hx("#5FA05E")); }
    for (const [cx, cy] of [[9, 8], [12, 7], [15, 8], [24, 12], [26, 11]]) P.disc(cx, cy, 2.2, hx("#FFFFFF"));
    P.line(20, 3, 28, 11, hx("#FFFFFF"), 0.6); P.line(22, 3, 30, 11, hx("#FFFFFF"), 0.35);
    P.rect(0, 0, 32, 2, hx("#FFFFFF")); P.rect(0, 30, 32, 2, hx("#FFFFFF")); P.rect(0, 0, 2, 32, hx("#FFFFFF")); P.rect(30, 0, 2, 32, hx("#FFFFFF"));
    P.rect(15, 0, 2, 32, hx("#FFFFFF")); P.rect(0, 15, 32, 2, hx("#FFFFFF"));
    P.rect(2, 2, 13, 1, hx("#D3DEE3")); P.rect(17, 2, 13, 1, hx("#D3DEE3")); P.rect(2, 17, 13, 1, hx("#D3DEE3")); P.rect(17, 17, 13, 1, hx("#D3DEE3"));
  }],
  // The same window as the sun goes down (and comes up): a pink and orange sky, the sun on the hills.
  windowDusk: [32, 32, (P, r) => {
    for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) P.set(x, y, y < 16 ? mixc(hx("#5A4C93"), hx("#E7866A"), y / 15) : mixc(hx("#E7866A"), hx("#F7C47A"), Math.min(1, (y - 16) / 8)));
    P.disc(10, 24, 4, hx("#FFE3A0")); P.disc(10, 24, 2.5, hx("#FFF4CF"));
    for (let x = 0; x < 32; x++) { const h = 24 + Math.round(Math.sin(x * 0.35) * 1.5 + Math.sin(x * 0.9) * 0.8); for (let y = h; y < 32; y++) P.set(x, y, y === h ? hx("#6E7A52") : hx("#4F5E45")); }
    for (const [cx, cy] of [[21, 10], [24, 9], [27, 10], [6, 6], [9, 5]]) P.disc(cx, cy, 1.8, hx("#F4A69A"));
    const fr = hx("#FFF1E2"), ln = hx("#E8C9B5");
    P.rect(0, 0, 32, 2, fr); P.rect(0, 30, 32, 2, fr); P.rect(0, 0, 2, 32, fr); P.rect(30, 0, 2, 32, fr);
    P.rect(15, 0, 2, 32, fr); P.rect(0, 15, 32, 2, fr);
    P.rect(2, 2, 13, 1, ln); P.rect(17, 2, 13, 1, ln); P.rect(2, 17, 13, 1, ln); P.rect(17, 17, 13, 1, ln);
  }],
  // And at night: a deep blue sky, stars and the moon, the hills dark with a lit window or two.
  windowNight: [32, 32, (P, r) => {
    for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) P.set(x, y, mixc(hx("#0D1633"), hx("#2A3F73"), y / 31));
    for (const [sx, sy, a] of [[5, 5, 1], [11, 9, 0.8], [20, 4, 0.9], [27, 12, 0.7], [8, 12, 0.6], [22, 13, 0.8], [4, 20, 0.6], [13, 21, 0.7], [28, 20, 0.6], [18, 9, 0.5]]) P.set(sx, sy, hx("#E6EEFF"), a);
    P.disc(24, 7, 4, hx("#F4F1D8"), 0.18); P.disc(24, 7, 2.6, hx("#F4F1D8"));
    for (let x = 0; x < 32; x++) { const h = 24 + Math.round(Math.sin(x * 0.35) * 1.5 + Math.sin(x * 0.9) * 0.8); for (let y = h; y < 32; y++) P.set(x, y, y === h ? hx("#26405A") : hx("#1B2C3E")); }
    P.rect(6, 27, 1, 1, hx("#FFD27A")); P.rect(20, 28, 1, 1, hx("#FFD27A")); P.rect(25, 27, 1, 1, hx("#FFC870"));
    const fr = hx("#D6DCE8"), ln = hx("#7F8CA8");
    P.rect(0, 0, 32, 2, fr); P.rect(0, 30, 32, 2, fr); P.rect(0, 0, 2, 32, fr); P.rect(30, 0, 2, 32, fr);
    P.rect(15, 0, 2, 32, fr); P.rect(0, 15, 32, 2, fr);
    P.rect(2, 2, 13, 1, ln); P.rect(17, 2, 13, 1, ln); P.rect(2, 17, 13, 1, ln); P.rect(17, 17, 13, 1, ln);
  }],
  // An open way out (the League gate's) as the sun goes down, and after dark.
  doorDusk: [16, 32, (P, r) => { for (let y = 0; y < 32; y++) for (let x = 0; x < 16; x++) P.set(x, y, y < 24 ? mixc(hx("#F7B680"), hx("#FFE0A6"), y / 23) : mixc(hx("#8A8A52"), hx("#6E7442"), (y - 24) / 7)); }],
  doorNight: [16, 32, (P, r) => { for (let y = 0; y < 32; y++) for (let x = 0; x < 16; x++) P.set(x, y, y < 24 ? mixc(hx("#101A3A"), hx("#2C4274"), y / 23) : mixc(hx("#1C2C3E"), hx("#142230"), (y - 24) / 7)); for (const [sx, sy] of [[3, 4], [11, 7], [7, 12], [13, 16]]) P.set(sx, sy, hx("#E6EEFF"), 0.8); }],
  windowExt: [16, 16, (P, r) => {
    for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) P.set(x, y, mixc(hx("#5D9CC7"), hx("#B9DDF0"), (x + y) / 30));
    P.line(9, 2, 14, 7, hx("#E6F5FB")); P.line(10, 2, 14, 6, hx("#E6F5FB"));
    P.rect(0, 0, 16, 1, hx("#FFFFFF")); P.rect(0, 15, 16, 1, hx("#FFFFFF")); P.rect(0, 0, 1, 16, hx("#FFFFFF")); P.rect(15, 0, 1, 16, hx("#FFFFFF")); P.rect(7, 0, 2, 16, hx("#FFFFFF")); P.rect(0, 7, 16, 2, hx("#FFFFFF"));
  }],
  doorExt: [16, 32, (P, r) => {
    const c = hx("#8E5B36");
    P.bevel(0, 0, 16, 32, c, 0.14, 0.04, r);
    P.bevel(3, 3, 10, 9, hx("#A9D6EE"), 0.1, 0, r); P.rect(7, 3, 2, 9, c); P.rect(3, 7, 10, 1, c);
    P.bevel(3, 15, 10, 6, shadec(c, -0.06), 0.1, 0, r); P.bevel(3, 23, 10, 6, shadec(c, -0.06), 0.1, 0, r);
    P.disc(12, 19, 1, C.goldL); P.set(12, 18, hx("#FFFFFF"));
  }],
  doorLab: [16, 32, (P, r) => {
    P.bevel(0, 0, 16, 32, hx("#7E8C93"), 0.12, 0.03, r); P.bevel(2, 3, 12, 20, hx("#A9D6EE"), 0.1, 0, r); P.rect(7, 3, 2, 20, hx("#7E8C93")); P.rect(6, 25, 4, 1, hx("#E6E9EA"));
  }],
  painting: [32, 24, (P, r) => {
    for (let y = 0; y < 24; y++) for (let x = 0; x < 32; x++) P.set(x, y, mixc(hx("#F7C58A"), hx("#8CC9EC"), Math.min(1, y / 12)));
    P.disc(22, 9, 3, hx("#FFF1C2"));
    for (let y = 13; y < 24; y++) for (let x = 0; x < 32; x++) P.set(x, y, shadec(hx("#3F86C2"), (y - 13) * -0.03 + ((x + y * 3) % 7 === 0 ? 0.25 : 0)));
    for (let x = 6; x < 13; x++) P.set(x, 13, hx("#FFFFFF")); P.rect(8, 14, 4, 2, hx("#9E3433")); P.line(10, 7, 10, 13, hx("#5A4A3E")); P.rect(10, 8, 3, 4, hx("#FFFFFF"));
  }],
  paintingHills: [32, 24, (P, r) => {
    for (let y = 0; y < 24; y++) for (let x = 0; x < 32; x++) P.set(x, y, mixc(hx("#BFE6F5"), hx("#EAF7FB"), y / 12));
    for (let x = 0; x < 32; x++) { const h = 13 + Math.round(Math.sin(x * 0.25) * 3); for (let y = h; y < 24; y++) P.set(x, y, shadec(hx("#6DB45E"), (y - h) * -0.02 + (y === h ? 0.2 : 0))); }
    for (let x = 0; x < 32; x++) { const h = 18 + Math.round(Math.sin(x * 0.4 + 2) * 2); for (let y = h; y < 24; y++) P.set(x, y, shadec(hx("#4E9A48"), (y - h) * -0.03)); }
    P.rect(20, 14, 5, 4, hx("#F2E8D2")); P.rect(19, 12, 7, 2, hx("#C9493F"));
  }],
  poster: [24, 32, (P, r) => {
    for (let y = 0; y < 32; y++) for (let x = 0; x < 24; x++) P.set(x, y, mixc(hx("#F2C744"), hx("#F08A3C"), y / 31));
    for (let t = 0; t < 12; t++) P.line(12, 13, 12 + Math.cos(t / 12 * 6.283) * 18, 13 + Math.sin(t / 12 * 6.283) * 18, hx("#F6D86A"), 0.6);
    // A trainer mid-throw, in silhouette.
    P.disc(10, 8, 2, C.ink); P.rect(9, 10, 3, 8, C.ink); P.line(11, 11, 16, 7, C.ink); P.line(9, 11, 6, 15, C.ink); P.line(9, 18, 7, 24, C.ink); P.line(11, 18, 14, 24, C.ink);
    P.disc(18, 5, 1.6, hx("#D9524E")); P.set(18, 5, hx("#FFFFFF"));
    P.text("GO!", 7, 26, hx("#FFFFFF"));
  }],
  posterRival: [24, 32, (P, r) => {
    P.fill(hx("#23262B"), 0.04, r);
    P.rect(0, 0, 24, 3, hx("#C9524E")); P.rect(0, 29, 24, 3, hx("#C9524E"));
    P.text("CHAMP", 2, 7, hx("#F2C744")); P.text("OR", 8, 14, hx("#FFFFFF")); P.text("BUST", 4, 21, hx("#F2C744"));
  }],
  posterDragon: [24, 32, (P, r) => {
    for (let y = 0; y < 32; y++) for (let x = 0; x < 24; x++) P.set(x, y, mixc(hx("#2C3E73"), hx("#7C4E9E"), y / 31));
    for (let i = 0; i < 14; i++) P.set(r() * 24, r() * 20, hx("#FFFFFF"));
    P.disc(12, 14, 4, hx("#F08A3C")); P.line(8, 12, 2, 6, hx("#F08A3C")); P.line(16, 12, 22, 6, hx("#F08A3C")); P.line(2, 6, 7, 14, hx("#F08A3C")); P.line(22, 6, 17, 14, hx("#F08A3C"));
    P.line(12, 18, 12, 26, hx("#F08A3C")); P.set(11, 13, hx("#FFFFFF")); P.set(13, 13, hx("#FFFFFF"));
  }],
  // The wall clock's dial: cream, a tick at every hour (longer at 12, 3, 6 and 9); its hands are drawn apart.
  clockDial: [32, 32, (P, r) => {
    for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) { const d = Math.hypot(x - 15.5, y - 15.5); P.set(x, y, d > 15 ? hx("#E9DFC8") : shadec(hx("#FBF6EA"), -d / 15 * 0.06)); }
    for (let t = 0; t < 12; t++) { const a = t / 12 * 6.283, L = t % 3 ? 1 : 2; for (let k = 0; k <= L; k++) P.set(Math.round(15.5 + Math.cos(a) * (13 - k)), Math.round(15.5 + Math.sin(a) * (13 - k)), hx("#5A4A3E")); }
  }],
  clock: [16, 16, (P, r) => {
    P.disc(7.5, 7.5, 7.4, hx("#7C5134")); P.disc(7.5, 7.5, 6, hx("#FBF6EA"));
    for (let t = 0; t < 12; t++) P.set(Math.round(7.5 + Math.cos(t / 12 * 6.283) * 5), Math.round(7.5 + Math.sin(t / 12 * 6.283) * 5), hx("#5A4A3E"));
    P.line(8, 8, 8, 4, C.ink); P.line(8, 8, 11, 8, C.ink); P.set(8, 8, C.red);
  }],
  photos: [16, 16, (P, r) => {
    P.fill(hx("#F4F0E6"), 0.02, r);
    for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) P.set(x, y, mixc(hx("#A8D8F0"), hx("#7FC07A"), y > 9 ? 1 : 0));
    P.disc(6, 8, 2, C.skin); P.rect(5, 10, 3, 4, C.red); P.disc(11, 9, 1.6, C.skin); P.rect(10, 10, 3, 4, C.blue); P.rect(6, 5, 2, 1, hx("#5A3D27"));
  }],
  map: [32, 24, (P, r) => {
    P.fill(hx("#5BA3D9"), 0.04, r);
    for (let y = 0; y < 24; y++) for (let x = 0; x < 32; x++) { const land = Math.sin(x * 0.3) * 3 + Math.sin(y * 0.4 + 1) * 3 + (x < 22 ? 6 : -2) - Math.abs(y - 11) * 0.4; if (land > 1) P.set(x, y, shadec(hx("#6FBE5E"), land > 5 ? -0.12 : 0)); }
    P.line(5, 18, 5, 6, hx("#F4F0E6")); P.line(5, 6, 18, 6, hx("#F4F0E6")); P.line(18, 6, 18, 14, hx("#F4F0E6"));
    for (const [tx, ty] of [[5, 18], [5, 6], [18, 6], [18, 14]]) { P.rect(tx - 1, ty - 1, 3, 3, C.red); P.set(tx, ty, hx("#FFFFFF")); }
    P.rect(0, 0, 32, 1, hx("#E9E1CF")); P.rect(0, 23, 32, 1, hx("#E9E1CF")); P.rect(0, 0, 1, 24, hx("#E9E1CF")); P.rect(31, 0, 1, 24, hx("#E9E1CF"));
  }],
  sign: [24, 12, (P, r) => { P.bevel(0, 0, 24, 12, hx("#B98348"), 0.16, 0.06, r); P.rect(2, 2, 20, 1, hx("#D9A465")); }],
  dartboard: [16, 16, (P, r) => {
    P.disc(7.5, 7.5, 7.5, C.black);
    for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) { const dx = x - 7.5, dy = y - 7.5, d = Math.hypot(dx, dy); if (d > 6.5) continue; const seg = Math.floor((Math.atan2(dy, dx) + Math.PI) / (Math.PI / 6)) % 2; P.set(x, y, d < 1.2 ? C.red : (d > 4 && d < 4.9) || d > 5.8 ? (seg ? C.red : C.green) : (seg ? hx("#F3E7CF") : C.black)); }
  }],
  bag: [16, 16, (P, r) => { P.fill(hx("#C9524E"), 0.08, r); P.rect(0, 4, 16, 1, hx("#F2C744")); P.rect(0, 11, 16, 1, hx("#F2C744")); }],
  ball: [16, 16, (P, r) => { P.rect(0, 0, 16, 8, hx("#E5525C")); P.rect(0, 8, 16, 8, hx("#F4F6F5")); P.rect(0, 7, 16, 2, C.black); P.rect(6, 6, 4, 4, C.black); P.rect(7, 7, 2, 2, hx("#FFFFFF")); P.set(3, 2, hx("#FF9AA0")); }],
  // A ball seen from above: the red top, darker at its rim (its black band shows on the sides), and a shine.
  ballTop: [16, 16, (P, r) => { P.rect(0, 0, 16, 16, hx("#1E1E24")); P.rect(1, 1, 14, 14, hx("#C23E48")); P.rect(2, 2, 12, 12, hx("#E5525C")); P.rect(4, 3, 3, 2, hx("#FF9AA0")); P.set(4, 5, hx("#FF9AA0")); }],
  flower: [16, 16, (P, r) => {
    for (const [cx, cy, c] of [[3, 5, C.red], [11, 3, C.yellow], [7, 9, hx("#F4F6F5")], [13, 10, C.pink]]) {
      P.line(cx, cy + 2, cx + ((cx % 3) - 1), 15, C.greenD); P.set(cx + 1, cy + 5, C.green); P.set(cx - 1, cy + 6, C.green);
      for (const [dx, dy] of [[0, -1], [-1, 0], [1, 0], [0, 1], [-1, -1], [1, -1], [-1, 1], [1, 1]]) P.set(cx + dx, cy + dy, (dx && dy) ? shadec(c, -0.12) : shadec(c, 0.1));
      P.set(cx, cy, C.yellow); P.set(cx - 1, cy - 1, shadec(c, 0.3));
    }
  }],
  flowerTop: [16, 16, (P, r) => {
    P.fill(hx("#5FA24C"), 0.08, r);
    const cols = [C.red, C.yellow, hx("#F4F6F5"), C.pink];
    for (let i = 0; i < 6; i++) { const x = 1 + ((r() * 13) | 0), y = 1 + ((r() * 13) | 0), c = cols[i % 4]; P.set(x, y, c); P.set(x + 1, y, shadec(c, -0.1)); P.set(x, y + 1, shadec(c, -0.15)); P.set(x + 1, y + 1, shadec(c, -0.25)); P.set(x, y - 1 < 0 ? 0 : y - 1, shadec(c, 0.25)); }
    for (let i = 0; i < 8; i++) P.set(r() * 16, r() * 16, hx("#3F7F37"));
  }],
  tallGrass: [16, 16, (P, r) => { for (let x = 0; x < 16; x++) { const h = 6 + ((r() * 9) | 0); for (let y = 16 - h; y < 16; y++) P.set(x, y, shadec(hx("#4E9A48"), (y - 16 + h) * 0.01 + (x % 2 ? 0.06 : -0.04) + (y === 16 - h ? 0.18 : 0))); } }],
  mailbox: [16, 16, (P, r) => { P.bevel(0, 0, 16, 16, hx("#4C86C8"), 0.14, 0.04, r); P.rect(3, 6, 10, 1, hx("#23262B")); P.rect(13, 3, 1, 6, C.red); P.rect(13, 3, 3, 2, C.red); }],
  keyboard: [16, 16, (P, r) => { P.fill(hx("#DADDE2"), 0.03, r); for (let y = 2; y < 14; y += 3) for (let x = 1; x < 15; x += 2) P.set(x, y, hx("#8A9099")); }],
  console: [16, 16, (P, r) => { P.bevel(0, 0, 16, 16, hx("#B8BCC4"), 0.12, 0.02, r); P.rect(2, 3, 12, 3, hx("#7C828C")); P.disc(4, 11, 1.3, C.red); P.disc(8, 11, 1.3, hx("#8E6BC8")); P.rect(11, 10, 3, 1, hx("#7C828C")); }],
  lampShade: [16, 16, (P, r) => { for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) P.set(x, y, shadec(hx("#FCE9B8"), (x % 4 === 0 ? -0.05 : 0) + (r() - 0.5) * 0.03)); }],
  bunting: [32, 8, (P, r) => { const cols = [C.red, C.yellow, C.blue, C.green]; for (let i = 0; i < 8; i++) for (let j = 0; j < 6; j++) for (let k = j >> 1; k < 4 - (j >> 1); k++) P.set(i * 4 + k, j + 1, cols[i % 4]); P.rect(0, 0, 32, 1, hx("#5A4A3E")); }],
  trophyPlate: [16, 8, (P, r) => { P.bevel(0, 0, 16, 8, hx("#3B2A1C"), 0.12, 0.03, r); P.rect(3, 3, 10, 2, C.goldL); }],
  windowReveal: [16, 16, (P, r) => { P.fill(hx("#D9D6CE"), 0.02, r); }],
  glass: [16, 16, (P, r) => { P.fill(hx("#CFE9F2"), 0.02, r); P.line(3, 12, 12, 3, hx("#FFFFFF"), 0.7); }],
  lab: [16, 16, (P, r) => { P.fill(hx("#E9EDEC"), 0.03, r); P.rect(0, 0, 16, 1, hx("#FFFFFF")); }],
  shadowBlob: [32, 32, (P, r) => { for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) { const d = Math.hypot(x - 15.5, y - 15.5) / 16; P.set(x, y, [0, 0, 0], Math.max(0, 0.55 * (1 - d * d)) ); } }],
  // Light through a window on the floor: soft edges, the window's cross a shadow across it (white: the time of day
  // tints it). The door's has no cross.
  // The light through a window on the floor: a soft glow, no edge anywhere (it brightens smoothly from its rim to
  // its middle), drawn a block wider all round than where the window's light falls, so it spills softly past it.
  // A shaft of light from a window to the floor: brightest at the window, fading as it goes, soft at its sides.
  // The shaft in the air: faint, soft across its whole width, coming in from the window and gone by the floor.
  aoN: [4, 16, (P, r) => { for (let y = 0; y < 16; y++) for (let x = 0; x < 4; x++) P.set(x, y, [0, 0, 0], 0.34 * Math.pow(1 - y / 15, 2)); }],
  aoW: [16, 4, (P, r) => { for (let y = 0; y < 4; y++) for (let x = 0; x < 16; x++) P.set(x, y, [0, 0, 0], 0.3 * Math.pow(1 - x / 15, 2)); }],
  aoE: [16, 4, (P, r) => { for (let y = 0; y < 4; y++) for (let x = 0; x < 16; x++) P.set(x, y, [0, 0, 0], 0.3 * Math.pow(x / 15, 2)); }],
  deep: [16, 4, (P, r) => { for (let y = 0; y < 4; y++) for (let x = 0; x < 16; x++) P.set(x, y, [0, 0, 0], 0.92 * Math.pow(1 - x / 15, 1.3)); }],
  exitArrow: [16, 16, (P, r) => { for (let j = 0; j < 6; j++) for (let i = j; i < 11 - j; i++) P.set(i + 2, j + 5, [255, 255, 255], 0.85); }],
};
const texCache = {};
// A cushion's top in a fabric: puffed (lighter in the middle, shading off to its edges) and tufted (creases in to the
// button), stretched over the top; and a fabric a shade darker or lighter (its piping).
function cushionTop(fab) {
  const k = "top_" + fab;
  if (MATDEF[k]) return k;
  const base = TEXDEF[fab] ? (() => { const Q = new Pix(16, 16); TEXDEF[fab][2](Q, rng(1)); return Q.get(5, 5); })() : [200, 200, 200];
  TEXDEF[k] = [32, 32, (P, r) => {
    for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) {
      const dx = (x - 15.5) / 16, dy = (y - 15.5) / 16, e = Math.max(Math.abs(dx), Math.abs(dy)), d = Math.hypot(dx, dy);
      let c = shadec(base, 0.1 - e * e * 0.28 + ((x + y) % 2 ? 0.02 : -0.02) + (r() - 0.5) * 0.03);
      // Creases from the corners in towards the button, and a dimple round it.
      const diag = Math.min(Math.abs(dx - dy), Math.abs(dx + dy));
      if (diag < 0.05 && d > 0.12 && d < 0.95) c = shadec(c, -0.12 * (1 - d));
      if (d < 0.14) c = shadec(c, -0.1);
      P.set(x, y, c);
    }
  }];
  MATDEF[k] = { tex: k, fit: true };
  return k;
}
function shadeMat(fab, s) {
  const k = "shade_" + fab + "_" + s;
  if (MATDEF[k]) return k;
  TEXDEF[k] = [16, 16, (P, r) => { TEXDEF[fab][2](P, r); for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) P.set(x, y, shadec(P.get(x, y), s)); }];
  MATDEF[k] = { tex: k, per: 1 };
  return k;
}
// (0.55.1, John's 13:12 and 13:30) The speckle left in any picture taken out, as the outside's pictures have none:
// each colour that's only a stray pixel or a few, near one of the picture's own colours, becomes that colour. The
// designed shades (any colour with enough pixels), the lines and the specks of another colour stay as they are.
function crisp(P) {
  const n = P.w * P.h, d = P.d, count = new Map();
  for (let i = 0; i < n; i++) { if (!d[i * 4 + 3]) continue; const k = (d[i * 4] << 16) | (d[i * 4 + 1] << 8) | d[i * 4 + 2]; count.set(k, (count.get(k) || 0) + 1); }
  const cols = [...count.entries()].sort((a, b) => b[1] - a[1]), pal = [], map = new Map(), many = Math.max(6, n * 0.02);
  const dist = (a, b) => Math.max(Math.abs((a >> 16) - (b >> 16)), Math.abs(((a >> 8) & 255) - ((b >> 8) & 255)), Math.abs((a & 255) - (b & 255)));
  for (const [k, c] of cols) {
    let best = -1, bd = 1e9;
    for (const q of pal) { const e = dist(k, q); if (e < bd) { bd = e; best = q; } }
    if (best < 0 || bd > 24 || (c >= many && bd > 3)) { pal.push(k); map.set(k, k); } else map.set(k, best);
  }
  for (let i = 0; i < n; i++) {
    if (!d[i * 4 + 3]) continue;
    const m = map.get((d[i * 4] << 16) | (d[i * 4 + 1] << 8) | d[i * 4 + 2]);
    d[i * 4] = m >> 16; d[i * 4 + 1] = (m >> 8) & 255; d[i * 4 + 2] = m & 255;
  }
}
function pixTex(name) {
  if (texCache[name]) return texCache[name];
  const [w, h, draw] = TEXDEF[name];
  const P = new Pix(w, h);
  draw(P, rng(hashStr(name)));
  if (!P._raw) crisp(P);
  const t = new THREE.CanvasTexture(P.canvas());
  t.magFilter = THREE.NearestFilter; t.minFilter = THREE.NearestFilter; t.generateMipmaps = false;
  t.wrapS = t.wrapT = THREE.RepeatWrapping;
  return (texCache[name] = t);
}
// Screens that move: drawn again a few times a second.
function screenTex(w, h, draw) {
  const P = new Pix(w, h), cv = document.createElement("canvas"); cv.width = w; cv.height = h;
  const ctx = cv.getContext("2d"), t = new THREE.CanvasTexture(cv);
  t.magFilter = THREE.NearestFilter; t.minFilter = THREE.NearestFilter; t.generateMipmaps = false;
  let last = -1;
  return { tex: t, tick(now) { const f = Math.floor(now / 125); if (f === last) return; last = f; P.d.fill(0); draw(P, f); ctx.putImageData(new ImageData(P.d, w, h), 0, 0); t.needsUpdate = true; } };
}
// The film on Mum's TV: kids walking off down a railway line.
function drawFilm(P, f) {
  for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) P.set(x, y, mixc(hx("#F6B26B"), hx("#FDE3B0"), y / (P.h * 0.5)));
  const hy = 10;
  for (let y = hy; y < P.h; y++) for (let x = 0; x < P.w; x++) P.set(x, y, shadec(hx("#7DAA55"), (y - hy) * -0.02));
  for (let y = hy; y < P.h; y++) { const k = (y - hy) / (P.h - hy), half = 1 + k * 9, cx = P.w / 2; P.set(cx - half, y, hx("#6B6B6B")); P.set(cx + half, y, hx("#6B6B6B"));
    if (((y * 3 + f) % 4) === 0) for (let x = Math.round(cx - half); x <= cx + half; x++) P.set(x, y, hx("#8A5B36")); }
  for (let i = 0; i < 4; i++) { const x = P.w / 2 - 4 + i * 2.6, bob = (f + i) % 2; P.rect(Math.round(x), hy - 3 - bob, 1, 3, [[217, 82, 78], [76, 134, 200], [242, 199, 68], [93, 174, 82]][i]); P.set(Math.round(x), hy - 4 - bob, hx("#E9B48C")); }
  for (let i = 0; i < P.w; i += 7) P.set((i + f) % P.w, 2, hx("#FFFFFF"), 0.6);
}
// The racing game on the console upstairs.
function drawRace(P, f) {
  for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) P.set(x, y, y < 9 ? mixc(hx("#5FB7F0"), hx("#BFE6FA"), y / 9) : hx("#58A64A"));
  for (let y = 9; y < P.h; y++) { const k = (y - 9) / (P.h - 9), half = 2 + k * 13, cx = P.w / 2 + Math.sin(f * 0.15) * 3 * (1 - k);
    for (let x = Math.round(cx - half); x <= cx + half; x++) P.set(x, y, ((y + f) % 4 < 2) ? hx("#6B6E75") : hx("#5E6168"));
    P.set(cx - half, y, ((y + f) % 2) ? C.red : hx("#FFFFFF")); P.set(cx + half, y, ((y + f) % 2) ? C.red : hx("#FFFFFF")); }
  const cx = Math.round(P.w / 2); P.rect(cx - 3, P.h - 6, 7, 3, C.red); P.rect(cx - 2, P.h - 8, 5, 2, hx("#F4F6F5")); P.rect(cx - 3, P.h - 3, 2, 2, C.black); P.rect(cx + 2, P.h - 3, 2, 2, C.black);
  P.text("LAP 2", 2, 2, hx("#FFFFFF"));
}
// A PC on its desktop: a window open and a cursor blinking.
function drawPC(P, f) {
  P.fill(hx("#2E6DB4"));
  P.rect(3, 3, P.w - 6, P.h - 8, hx("#F4F6F5")); P.rect(3, 3, P.w - 6, 3, hx("#2F8C7A"));
  P.text("ITEMS", 5, 8, hx("#26304A")); P.text("POTION", 5, 14, hx("#26304A"));
  if (f % 8 < 4) P.rect(29, 14, 1, 5, hx("#26304A"));
  P.rect(0, P.h - 4, P.w, 4, hx("#1E4F86")); P.rect(1, P.h - 3, 5, 2, hx("#5DAE52"));
}
// The professor's machine: a heartbeat line running, a creature's outline and its numbers.
function drawLab(P, f) {
  P.fill(hx("#163A3F"));
  for (let x = 0; x < P.w; x++) { const k = (x + f) % 24, y = 6 + (k === 8 ? -4 : k === 9 ? 3 : k === 10 ? -1 : 0); P.set(x, y, hx("#58D3A0")); }
  P.rect(0, 11, P.w, 1, hx("#24575D"));
  P.text("DATA", 2, 14, hx("#BFF5DC")); P.rect(22, 14, 2 + (f % 6) * 2, 4, hx("#F2C12E"));
  if (f % 6 < 3) P.rect(P.w - 4, 2, 2, 2, hx("#E5525C"));
}
function drawLocked(P, f) {
  P.fill(hx("#23262B"));
  P.text("LOCKED", 8, 6, hx("#C9524E"));
  P.rect(8, 14, 24, 7, hx("#3A3F47")); for (let i = 0; i < 4; i++) P.rect(10 + i * 5, 16, 3, 3, hx("#F4F6F5"));
  if (f % 8 < 4) P.rect(30, 15, 1, 5, hx("#F4F6F5"));
}
