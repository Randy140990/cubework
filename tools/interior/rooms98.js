// ---------- 0.90 (John's 31 Dec 20:04: "All the engagement with the gyms") JOHTO's battle halls ----------
// KANTO's places have had a hall each since 0.63 (rooms67.js); JOHTO's GYMs and the places its story is fought in had
// none, and fell back on the room itself. A hall each now, by the same rules (24 by 24, the south side kept clear for the
// camera; the GYMs' on the TV show's battlefield), built of each place's own materials (rooms80.js to rooms92.js); what's in them is our own.
{
  const add = (k, w, h, draw, m) => { TEXDEF[k] = [w, h, draw]; MATDEF[k] = Object.assign({ tex: k, per: 1 }, m || {}); };
  add("ajCloud", 16, 16, (P, r) => { fitPaint(P, r, hx("#EAF4FC"), { drift: 0.02 }); for (let i = 0; i < 5; i++) P.disc(r() * 16, r() * 16, 2 + r() * 2, hx("#FFFFFF")); });
  add("ajSky", 16, 16, (P, r) => fitPaint(P, r, hx("#8CC4F0"), { drift: 0.02 }));
  add("ajPennant", 8, 16, P => { P.rect(0, 0, 8, 16, hx("#5E9BE6")); P.rect(0, 0, 8, 2, hx("#6A4A2A")); P.rect(3, 5, 2, 7, hx("#F4FAFF")); P.rect(2, 7, 4, 1, hx("#F4FAFF")); P.rect(2, 9, 4, 1, hx("#F4FAFF")); }, { fit: true });
  add("ajWeb", 16, 16, P => { P.rect(0, 0, 16, 16, hx("#5C8A4E")); for (let i = 0; i < 16; i++) { P.set(i, i, hx("#E8F0E4")); P.set(15 - i, i, hx("#E8F0E4")); P.set(i, 8, hx("#D4E2CE")); P.set(8, i, hx("#D4E2CE")); } P.rect(5, 5, 7, 1, hx("#E8F0E4")); P.rect(5, 11, 7, 1, hx("#E8F0E4")); P.rect(5, 5, 1, 7, hx("#E8F0E4")); P.rect(11, 5, 1, 7, hx("#E8F0E4")); }, { fit: true });
  add("ajPod", 16, 16, (P, r) => { fitPaint(P, r, hx("#C9A24E"), { drift: 0.05 }); for (let y = 2; y < 16; y += 4) P.rect(0, y, 16, 1, hx("#A8823A")); });
  add("ajHeart", 16, 16, P => { P.rect(0, 0, 16, 16, hx("#F6C4D4")); P.disc(5, 6, 3, hx("#E86A94")); P.disc(10, 6, 3, hx("#E86A94")); for (let y = 0; y < 6; y++) P.rect(3 + y, 7 + y, Math.max(1, 10 - y * 2), 1, hx("#E86A94")); }, { fit: true });
  add("ajChurn", 16, 16, (P, r) => { fitPaint(P, r, hx("#E6EAEE"), { drift: 0.02 }); P.rect(0, 3, 16, 2, hx("#B8C0C8")); P.rect(0, 12, 16, 2, hx("#B8C0C8")); });
  add("ajCandle", 8, 8, P => { P.rect(0, 0, 8, 8, hx("#C9A8FF")); P.rect(2, 1, 4, 5, hx("#F2E6FF")); }, { glow: 1 });
  add("ajWax", 8, 8, (P, r) => fitPaint(P, r, hx("#EFE8DC"), { drift: 0.02 }));
  add("ajFall", 16, 16, (P, r) => { P.rect(0, 0, 16, 16, hx("#7EC4E4")); for (let x = 0; x < 16; x += 2) P.rect(x, (r() * 6) | 0, 1, 8 + (r() * 6 | 0), hx("#D8F0FA")); }, { glow: 0.15 });
  add("ajFoam", 16, 16, (P, r) => { fitPaint(P, r, hx("#E6F6FC"), { drift: 0.03 }); for (let i = 0; i < 6; i++) P.disc(r() * 16, r() * 16, 1.4, hx("#FFFFFF")); });
  add("ajPlate", 16, 16, (P, r) => { fitPaint(P, r, hx("#9AA6B2"), { drift: 0.02 }); P.rect(0, 0, 16, 1, hx("#C2CCD6")); P.rect(0, 15, 16, 1, hx("#74808C")); for (const [x, y] of [[2, 2], [13, 2], [2, 13], [13, 13]]) P.rect(x, y, 1, 1, hx("#5E6A76")); });
  add("ajPlateDark", 16, 16, (P, r) => { fitPaint(P, r, hx("#66727E"), { drift: 0.02 }); P.rect(0, 0, 16, 1, hx("#8C98A4")); P.rect(7, 0, 2, 16, hx("#5A6672")); });
  add("ajLamp", 8, 8, P => { P.rect(0, 0, 8, 8, hx("#FFE9A8")); P.rect(2, 2, 4, 4, hx("#FFFFFF")); }, { glow: 1 });
  add("ajBeam", 16, 16, (P, r) => { fitPaint(P, r, hx("#4A3428"), { drift: 0.06 }); for (let i = 0; i < 10; i++) P.set((r() * 16) | 0, (r() * 16) | 0, hx("#1E1612")); });
  add("ajAsh", 16, 16, (P, r) => { fitPaint(P, r, hx("#8E8680"), { drift: 0.05 }); });
  add("ajSignal", 16, 16, P => { P.rect(0, 0, 16, 16, hx("#1E2A3A")); for (let x = 1; x < 15; x += 2) { const h = [3, 7, 11, 6, 9, 4, 8][(x - 1) / 2]; P.rect(x, 14 - h, 1, h, hx(h > 8 ? "#F28A6A" : "#6FE0B8")); } }, { fit: true, glow: 0.6 });
  add("ajFan", 16, 16, P => { P.rect(0, 0, 16, 16, hx("#C23A48")); P.disc(8, 14, 9, hx("#F2D27A")); P.disc(8, 15, 4, hx("#C23A48")); for (const x of [2, 5, 8, 11, 14]) P.rect(x, 6, 1, 8, hx("#B8862E")); }, { fit: true });
  add("ajPipeRed", 16, 16, (P, r) => { fitPaint(P, r, hx("#A85A4A"), { drift: 0.03 }); P.rect(0, 0, 16, 3, hx("#C87A68")); P.rect(0, 13, 16, 3, hx("#844234")); });
}

// ----- The eight GYMs: the TV show's battlefield, each in its own theme (John's 09:28, as KANTO's are: rooms69.js) -----
const jcam = id => {
  const make = BUILD[id];
  BUILD[id] = function () { const R = make.apply(this, arguments); if (!R.battleCam) R.battleCam = { pos: { x: 10.8, y: 2.3, z: 21.2 }, look: { x: 12.5, y: 0.9, z: 11.6 } }; return R; };
  BUILD[id].__cam = true;
};
function jGym(key, name, o) {
  const id = "arena_" + key;
  tvGym(key, name, o);
  PLACES.push({ id, name: name + " battle", floor: "Battle arena", group: "Battle arenas", also: key.replace(/_/g, " ") });
  ARENA_SERVES[key] = [key];
  ARENA_HALLS.push(id);
  jcam(id);
}
const jField = {
  // Pale planks, their grain running up the field, a gust of wind drawn lightly across them.
  violet: tvFieldMat("jfViolet", (P, r) => {
    for (let x = 0; x < P.w; x++) { const b = Math.floor(x / 10), t = ((b * 53) % 11) / 11 - 0.5; for (let y = 0; y < P.h; y++) P.set(x, y, shadec(hx("#D8B27C"), x % 10 === 0 || (y + b * 31) % 110 === 0 ? -0.16 : t * 0.1 + (r() - 0.5) * 0.03)); }
    for (let k = 0; k < 9; k++) { const y0 = r() * P.h, x0 = r() * P.w * 0.6, n = 40 + r() * 50; for (let i = 0; i < n; i++) P.set((x0 + i) | 0, (y0 + Math.sin(i / 9) * 3) | 0, hx("#E8CBA0")); }
  }),
  // The floor of a wood: moss, old leaves, a twig here and there.
  azalea: tvFieldMat("jfAzalea", (P, r) => {
    fitPaint(P, r, hx("#6A8E48"), { drift: 0.08 });
    for (let i = 0; i < P.w * P.h / 46; i++) P.disc(r() * P.w, r() * P.h, 0.7 + r() * 1.3, hx(["#7FA656", "#587C3C", "#9A8A4E", "#8A6A3E"][(r() * 4) | 0]));
    for (let i = 0; i < 22; i++) { let x = r() * P.w, y = r() * P.h; for (let k = 0; k < 9; k++) { P.set(x | 0, y | 0, hx("#5A452C")); x += 1; y += r() - 0.5; } }
  }),
  // Rose and cream tiles, two blocks square.
  goldenrod: tvFieldMat("jfGoldenrod", (P, r) => {
    for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) { const u = x % 32, v = y % 32, odd = (Math.floor(x / 32) + Math.floor(y / 32)) % 2; P.set(x, y, shadec(hx(odd ? "#F2C4CE" : "#F8EEE2"), u === 0 || v === 0 ? -0.14 : (u + v < 16 ? 0.03 : 0) + (r() - 0.5) * 0.02)); }
  }, { line: hx("#C2506E") }),
  // Black boards, worn grey where people have felt their way across.
  ecruteak: tvFieldMat("jfEcruteak", (P, r) => {
    for (let x = 0; x < P.w; x++) { const b = Math.floor(x / 8), t = ((b * 37) % 9) / 9 - 0.5; for (let y = 0; y < P.h; y++) P.set(x, y, shadec(hx("#3A3048"), x % 8 === 0 || (y + b * 23) % 96 === 0 ? -0.2 : t * 0.12 + (r() - 0.5) * 0.04)); }
    for (let i = 0; i < 60; i++) P.disc(r() * P.w, r() * P.h, 1 + r() * 2, hx("#463B58"));
  }, { line: hx("#CDB6F6") }),
  // A training floor: broad planks, scuffed and splashed.
  cianwood: tvFieldMat("jfCianwood", (P, r) => {
    for (let y = 0; y < P.h; y++) { const b = Math.floor(y / 12), t = ((b * 29) % 7) / 7 - 0.5; for (let x = 0; x < P.w; x++) P.set(x, y, shadec(hx("#B98A58"), y % 12 === 0 || (x + b * 41) % 88 === 0 ? -0.18 : t * 0.1 + (r() - 0.5) * 0.04)); }
    for (let i = 0; i < 34; i++) P.disc(r() * P.w, r() * P.h, 1.5 + r() * 3, hx("#A87C4E"));
  }),
  // Plate, dark and brushed, bolted at its corners.
  olivine: tvFieldMat("jfOlivine", (P, r) => {
    for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) { const u = x % 48, v = y % 48; P.set(x, y, shadec(hx("#7C8894"), u === 0 || v === 0 ? -0.24 : u === 1 || v === 1 ? 0.12 : Math.sin(y * 1.7) * 0.015 + (r() - 0.5) * 0.03)); }
    for (let y = 5; y < P.h; y += 48) for (let x = 5; x < P.w; x += 48) for (const [a, b] of [[0, 0], [36, 0], [0, 36], [36, 36]]) P.rect(x + a, y + b, 3, 3, hx("#C6D0DA"));
  }, { line: hx("#F2CE6A") }),
  // Ice, clear and dark underneath, cracked across.
  mahogany: tvFieldMat("jfMahogany", (P, r) => {
    fitPaint(P, r, hx("#A6D2E8"), { drift: 0.04 });
    for (let i = 0; i < 26; i++) { let x = r() * P.w, y = r() * P.h, a = r() * 6.28; for (let k = 0; k < 34; k++) { P.set(x | 0, y | 0, hx("#DDF1FA")); a += (r() - 0.5) * 0.7; x += Math.cos(a); y += Math.sin(a); } }
    for (let i = 0; i < 40; i++) P.disc(r() * P.w, r() * P.h, 1 + r() * 2.4, hx("#94C4DE"));
  }, { line: hx("#2F5FA8") }),
  // Slate laid like scales.
  blackthorn: tvFieldMat("jfBlackthorn", (P, r) => {
    for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) { const row = Math.floor(y / 12), u = (x + (row % 2) * 8) % 16 - 8, v = y % 12, edge = Math.abs(Math.hypot(u, v) - 9) < 0.9; P.set(x, y, shadec(hx("#4E6A9A"), edge ? -0.24 : (12 - v) * 0.008 + (r() - 0.5) * 0.03)); }
  }, { line: hx("#F4E2B0") }),
};
jGym("violet_gym", "Violet Gym", {
  about: "pale planks, high up in the wind.",
  floor: "jvgBoards", field: jField.violet, skip: (x, z) => (x === 5 || x === 19) && z >= 3 && z < 20,
  walls: (side, i) => i % 6 === 0 || i === 23 ? [[0, 8, "jvgEdge"]] : [[0, 1, "jvgRail"], [1, 2, "ajCloud"], [2, 8, "ajSky"]], ceil: "jvgWall",
  theme(R, G) {
    // FALKNER's: open sky between the posts, clouds along the rail; a slot down each side with nothing under it but the
    // dark; two great fans in the boards at the back; long blue pennants; beams overhead for the birds.
    for (let z = 3; z < 20; z++) for (const x of [5, 19]) G.box(x, -3, z, x + 1, -2.9, z + 1, { top: "jvgDeep", all: null });
    for (const x of [5, 5.94, 19, 19.94]) G.box(x, 0, 3, x + 0.06, 0.5, 20, "jvgRail");
    for (const x of [8.4, 16.6]) G.box(x - 1.1, 0, 1.2, x + 1.1, 0.3, 3.4, { all: "steel", top: "jvgFan" });
    for (const z of [4, 9, 14, 19]) for (const x of [1.2, 22.8]) G.box(x - 0.1, 2.4, z - 0.5, x + 0.1, 6.6, z + 0.5, "ajPennant");
    for (const x of [4, 12.5, 21]) G.box(x - 0.5, 3.0, 0.95, x + 0.5, 7.0, 1.0, { s: "ajPennant", all: null });
    for (const z of [6, 12]) G.box(1, 7.1, z, 23, 7.6, z + 0.5, "jvgEdge");
  },
});
jGym("azalea_gym", "Azalea Gym", {
  about: "the floor of a wood, moss and old leaves.",
  floor: "jGrassFloor", field: jField.azalea, walls: (side, i) => i % 5 === 0 ? [[0, 8, "bark"]] : [[0, 1.2, "arMoss"], [1.2, 5.2, (i * 3 + (side === "n" ? 1 : 0)) % 4 ? "leafSolid" : "ajWeb"], [5.2, 8, "leafSolid"]], ceil: "arCanopy",
  theme(R, G) {
    // BUGSY's: a glade: a great trunk at the back and two fallen ones, cocoons hanging on threads, webs between the trees,
    // flowers down each side.
    G.box(11, 0, 1, 14, 8, 3, "bark"); G.box(10.4, 0, 1.4, 14.6, 0.9, 3.5, "bark");
    for (const [x0, x1] of [[2, 8], [17, 22]]) G.box(x0, 0, 1.6, x1, 0.9, 2.8, { all: "bark", top: "arMoss" });
    for (const [x, z, h] of [[3, 5.5, 4.4], [4.6, 9, 5.0], [2.6, 13, 4.1], [21, 5.5, 4.9], [19.8, 9.5, 4.2], [21.6, 13.5, 4.8]]) { G.box(x - 0.03, h + 1.1, z - 0.03, x + 0.03, 8, z + 0.03, "ajWax"); G.box(x - 0.3, h, z - 0.3, x + 0.3, h + 1.1, z + 0.3, "ajPod"); }
    for (const z of [7, 11, 16]) { flowers(R, 2, z, 4, z + 2); flowers(R, 20, z, 22, z + 2); }
  },
});
jGym("goldenrod_gym", "Goldenrod Gym", {
  about: "rose and cream tiles, polished every morning.",
  floor: "jPinkTile", field: jField.goldenrod, walls: () => [[0, 1, "potWhite"], [1, 5.4, "jWallPink"], [5.4, 6.4, "ajHeart"], [6.4, 7, "jWallPink"], [7, 8, "potWhite"]], ceil: "potWhite",
  theme(R, G) {
    // WHITNEY's: a dairy show: white churns in rows, hay bales stacked at the back, flower beds, bunting of hearts.
    tvRim(R, "potWhite", 0.25, 0.06);
    for (const [x, y] of [[8.4, 0], [10.6, 0], [12.8, 0], [15.0, 0], [9.5, 0.95], [11.7, 0.95], [13.9, 0.95]]) G.box(x, y, 1.3, x + 2.1, y + 0.95, 2.7, "arSafariSand");
    for (const z of [5, 9, 13, 17]) for (const x of [2.6, 21.4]) { G.box(x - 0.45, 0, z - 0.45, x + 0.45, 1.3, z + 0.45, { all: "ajChurn", top: "steel" }); G.box(x - 0.24, 1.3, z - 0.24, x + 0.24, 1.6, z + 0.24, "steel"); }
    for (const z of [7, 15]) for (const x of [2.6, 21.4]) G.box(x - 0.9, 0, z - 0.7, x + 0.9, 0.55, z + 0.7, { all: "jPlanter", top: "jFlowerBed" });
    for (const [x, z] of [[3, 2], [21, 2]]) plant(R, x, z, 1.2, { pot: "potWhite", kind: "leafy" });
  },
});
jGym("ecruteak_gym", "Ecruteak Gym", {
  about: "black boards, pale violet lines to find your way by.",
  floor: "nbBoards", field: jField.ecruteak, walls: tvBands("nbBeam", "jegWall", "nbBeam"), ceil: "jegVoid", lamps: false,
  theme(R, G) {
    // MORTY's: the lights are out: violet candles down both sides and on a low table at the back are all there is, drapes
    // hanging off into the dark.
    const candle = (x, y, z, h) => { G.box(x - 0.14, y, z - 0.14, x + 0.14, y + h, z + 0.14, "ajWax"); G.box(x - 0.08, y + h, z - 0.08, x + 0.08, y + h + 0.3, z + 0.08, "ajCandle"); };
    for (const z of [3, 6, 9, 12, 15, 18]) for (const s of [-1, 1]) { const x = 12.5 + s * (7.4 + (z % 2) * 0.9); candle(x, 0, z, 0.6 + (z * 7 % 4) * 0.25); candle(x + s * 0.7, 0, z + 0.9, 0.45); }
    G.box(9.6, 0, 1.2, 15.4, 0.7, 2.6, { all: "nbBeam", top: "arDrape" });
    for (const x of [10.4, 11.5, 12.5, 13.5, 14.6]) candle(x, 0.7, 1.9, 0.35 + Math.abs(12.5 - x) * 0.2);
    for (const z of [3, 8, 13, 18]) for (const x of [1.4, 22.6]) G.box(x - 0.4, 0.6, z - 0.9, x + 0.4, 7.4, z + 0.9, "arDrape");
    for (const x of [4, 7, 18, 21]) G.box(x - 0.8, 0.6, 0.95, x + 0.8, 7.4, 1.05, { s: "arDrape", all: null });
  },
});
jGym("cianwood_gym", "Cianwood Gym", {
  about: "broad planks, scuffed by years of feet.",
  floor: "jcgFloor", field: jField.cianwood, walls: (side, i) => i % 6 === 0 ? [[0, 8, "jcgLogTop"]] : [[0, 8, "jcgLog"]], ceil: "gymBoardsDark",
  theme(R, G) {
    // CHUCK's: a waterfall down the back wall into a stone trough, boulders to break, punching bags, weights.
    G.box(10, 0, 0.95, 15, 7.8, 1.5, { all: "jcgStone", s: "ajFall" }); G.box(9.2, 0, 1.5, 15.8, 0.7, 3.4, { all: "jcgStone", top: "ajFoam" });
    for (const [x, z, k] of [[7.6, 2.2, 1.1], [17.6, 2.2, 1.1], [2.8, 3.4, 1.4], [21.4, 3.4, 1.4], [2.6, 17, 1.0], [21.6, 17, 1.0]]) aRock(R, x, z, k, aRockMats("jogRock", "jogRock", "jogRock"));
    for (const [x, z] of [[2.6, 8], [21.4, 8], [2.6, 12.5], [21.4, 12.5]]) punchingBag(R, x, z);
  },
});
jGym("olivine_gym", "Olivine Gym", {
  about: "dark plate, bolted down, gold lines.",
  floor: "ajPlateDark", field: jField.olivine, walls: tvBands("ajPlateDark", "ajPlate", "ajPlateDark"), ceil: "ajPlateDark",
  theme(R, G) {
    // JASMINE's: girders overhead, rough ore down each side, and at the back a lamp behind glass that never goes out.
    tvRim(R, "steel", 0.3, 0.08);
    G.box(11, 0, 1.1, 14, 2.0, 3.0, { all: "ajPlateDark", top: "steel" }); G.box(11.6, 2.0, 1.4, 13.4, 4.2, 2.7, "ajLamp"); G.box(11.2, 4.2, 1.1, 13.8, 4.6, 3.0, "steel");
    for (const x of [8.6, 16.4]) aPillar(R, x, 2.0, 7, "ajPlateDark", "gold", 0.7);
    for (const z of [4, 9, 14, 19]) { G.box(1, 7.1, z, 23, 7.6, z + 0.5, "ajPlateDark"); for (const x of [1.4, 22.6]) aPillar(R, x, z + 0.25, 7.2, "ajPlateDark", "steel", 0.6); }
    for (const [x, z, k] of [[3.4, 6.4, 1.2], [20.8, 6.4, 1.2], [3.0, 11.6, 1.0], [21.2, 11.6, 1.0], [3.6, 16.6, 1.1], [20.6, 16.6, 1.1]]) aRock(R, x, z, k, aRockMats("jogRock", "jogRock", "jogRock"));
  },
});
jGym("mahogany_gym", "Mahogany Gym", {
  about: "ice, cracked across, the banks swept back from it.",
  floor: "jmgSnow", field: jField.mahogany, walls: (side, i) => i % 6 === 0 ? [[0, 7, "jmgPillar"], [7, 8, "arSnow"]] : [[0, 1, "arSnow"], [1, 8, "jmgWall"]], ceil: "jmgWall",
  theme(R, G) {
    // PRYCE's: snow banked up down each side, grey pillars rimed white, icicles along the back, blocks of ice.
    for (const z of [4, 8, 12, 16]) for (const s of [-1, 1]) { const x = 12.5 + s * 8.4; G.box(x - 1.3, 0, z - 1.5, x + 1.3, 0.45, z + 1.5, "arSnow"); G.box(x - 0.8 + s * 0.3, 0.45, z - 1.0, x + 0.8 + s * 0.3, 0.85, z + 1.0, "arSnow"); }
    for (const z of [3, 10, 17]) for (const x of [2.0, 22.4]) aPillar(R, x, z, 5.4, "jmgPillar", "arSnow", 0.9);
    for (let x = 2; x < 23; x += 1.5) G.box(x - 0.1, 8 - 1.0 - (x * 3 % 4) * 0.25, 1.05, x + 0.1, 8, 1.25, "arIcicle");
    for (const [x, h] of [[8.6, 1.6], [10.4, 2.4], [14.6, 2.4], [16.4, 1.6]]) G.box(x - 0.8, 0, 1.2, x + 0.8, h, 2.6, "lgIcePillar");
  },
});
jGym("blackthorn_gym", "Blackthorn Gym", {
  about: "slate laid like a dragon's scales, lava down either side.",
  floor: "jbgFloor", field: jField.blackthorn, skip: (x, z) => (x === 5 || x === 4 || x === 19 || x === 20) && z >= 3 && z < 20,
  walls: tvBands("jbgBlock", "jbgWall", "jbgBlock"), ceil: "jbgWall",
  theme(R, G) {
    // CLAIR's: channels of lava two blocks wide, two great stone wings spread across the back wall, braziers, stone fangs.
    for (let z = 3; z < 20; z++) for (const x of [4, 5, 19, 20]) G.box(x, -0.6, z, x + 1, -0.3, z + 1, { top: "jbgLava", all: "jbgEdge" });
    for (const s of [-1, 1]) for (let i = 0; i < 7; i++) { const x = 12.5 + s * (0.7 + i * 1.0), h = [3.4, 4.4, 5.4, 6.2, 5.6, 4.4, 2.8][i], f = [0.2, 0.7, 1.2, 1.8, 2.2, 2.4, 2.2][i]; G.box(x - 0.42, f, 1.0, x + 0.42, h, 1.35 - i * 0.03, "jbgStone"); }
    G.box(11.7, 0, 1.0, 13.3, 4.6, 1.7, "jbgStone"); G.box(11.9, 4.6, 1.0, 13.1, 5.6, 1.9, "jbgStone");
    for (const x of [12.1, 12.7]) G.box(x, 5.0, 1.9, x + 0.2, 5.2, 1.92, "jbgEye");
    for (const [x, z] of [[8, 2.6], [17, 2.6], [2.2, 9], [22.4, 9], [2.2, 16], [22.4, 16]]) { G.box(x - 0.4, 0, z - 0.4, x + 0.4, 1.1, z + 0.4, "jbgStone"); G.box(x - 0.3, 1.1, z - 0.3, x + 0.3, 1.5, z + 0.3, "arEmber"); }
    for (const [x, z] of [[2, 4], [22.6, 4], [2, 12.5], [22.6, 12.5]]) { G.box(x - 0.5, 0, z - 0.5, x + 0.5, 1.2, z + 0.5, "jbgBlock"); G.box(x - 0.3, 1.2, z - 0.3, x + 0.3, 2.2, z + 0.3, "jbgStone"); }
  },
});

// ----- The places JOHTO's story is fought in: round halls, as KANTO's other places are (rooms67.js) -----
arenaDef("burned_tower", "Burned Tower", ["burned_tower"], R => {
  // The BURNED TOWER's: charred boards, what's left of its walls, great beams fallen across the back, ash in drifts.
  const G = R.geo;
  aFloor(R, "jbtFloor"); aField(R, "arLine", { floor: "jbtFloor" });
  aRing(R, { height: (x, z) => 5 + ((x * 5 + z * 7) % 4), top: "ajBeam", bands: (p, a, x, z, h) => p ? [[0, h, "ajBeam"]] : [[0, h, "jbtWall"]] });
  G.box(4.6, 0, 2.6, 10.4, 0.6, 3.3, "ajBeam"); G.box(13.2, 0, 2.2, 19, 0.6, 2.9, "ajBeam"); G.box(8.6, 0.6, 2.2, 15.4, 1.2, 2.8, "ajBeam");
  for (const [x, z] of aRound(5, 9.4, -165, -15)) { G.box(x - 0.8, 0, z - 0.6, x + 0.8, 0.5, z + 0.6, "jbtRubble"); G.box(x - 0.4, 0.5, z - 0.4, x + 0.5, 0.9, z + 0.3, "jbtRubble"); }
  for (const [x, z] of aRound(4, 7.6, -150, -30)) G.box(x - 0.7, 0, z - 0.5, x + 0.7, 0.14, z + 0.5, "ajAsh");
  for (const x of [4.6, 19.4]) aPillar(R, x, 8.4, 5.5, "ajBeam", null, 0.7);
});
arenaDef("olivine_lighthouse", "Lighthouse", ["olivine_lighthouse"], R => {
  // The LIGHTHOUSE's: its grey stone, tall windows on the sea, a turn of the stair at the back, the lamp's light above.
  const G = R.geo;
  aFloor(R, "jltFloor"); aField(R, "arLineGold", { floor: "jltFloor" });
  aRing(R, { bands: (p, a, x, z) => p ? [[0, 8, "jltWall"]] : [[0, 2, "jltWall"], [2, 6, z < 14 && (x + z) % 5 < 2 ? "jltGlass" : "jltWall"], [6, 8, "jltWall"]] }); aCeil(R, "jltWall");
  for (let i = 0; i < 9; i++) { const t = (-150 + i * 9) * D2R, x = AC + Math.cos(t) * 9.4, z = AC + Math.sin(t) * 9.4; G.box(x - 0.8, 0, z - 0.6, x + 0.8, 0.35 * (i + 1), z + 0.6, { all: "jltWall", top: "jltFloor" }); }
  G.box(11.2, 6.6, 6.2, 12.8, 7.6, 7.8, "ajLamp"); G.box(11.9, 7.6, 6.9, 12.1, 8, 7.1, "steel");
  for (const [x, z] of [[17.6, 3.4], [19.6, 6.2]]) { G.box(x - 0.45, 0, z - 0.45, x + 0.45, 1, z + 0.45, "arCrate"); }
});
arenaDef("radio_tower", "Radio Tower", ["radio_tower"], R => {
  // The RADIO TOWER's: its rose carpet and steel, racks with their meters going, the studio's glass, ON AIR lit.
  const G = R.geo;
  aFloor(R, "jrtCarpet"); aField(R, "arLine", { floor: "jrtCarpet" });
  aRing(R, { bands: (p) => p ? [[0, 8, "steel"]] : [[0, 1, "jrtBand"], [1, 8, "jrtWall"]] }); aCeil(R, "jrtWall");
  for (const [x, z] of aRound(3, 9.2, -165, -125).concat(aRound(3, 9.2, -55, -15))) G.box(x - 0.7, 0, z - 0.45, x + 0.7, 2.3, z + 0.45, { all: "steel", s: "ajSignal", top: "steel" });
  G.box(8.6, 0, 1.2, 15.4, 1.0, 1.8, { all: "jrtBand", s: "jrtBand" }); G.box(8.6, 1.0, 1.4, 15.4, 3.2, 1.5, { all: "jrtGlass" }); G.box(8.4, 3.2, 1.2, 15.6, 3.5, 1.8, "steel");
  G.box(10.6, 3.7, 1.3, 13.4, 4.5, 1.5, { all: "steel", s: "jrtOnAir" });
  for (const [x, z] of [[4.4, 8.6], [19.6, 8.6]]) { G.box(x - 0.9, 0, z - 0.45, x + 0.9, 0.82, z + 0.45, { all: "jrtCounter", s: "jrtDesk", top: "jrtTop" }); }
});
arenaDef("goldenrod_underground", "Goldenrod Underground", ["goldenrod_underground", "goldenrod_dept_store_b1f"], R => {
  // GOLDENROD's UNDERGROUND: checked tiles and concrete, pipes along the ceiling, shut-up stalls, a crate or two.
  const G = R.geo;
  aFloor(R, "jugCheck"); aField(R, "arLine", { floor: "jugCheck" });
  aRing(R, { bands: (p) => p ? [[0, 8, "jugStone"]] : [[0, 8, "jdsB1Wall"]] }); aCeil(R, "jdsB1Wall");
  for (const [z, m] of [[3, "arPipe"], [4, "ajPipeRed"], [10, "arPipe"]]) G.box(1, 6.8, z, 23, 7.2, z + 0.4, m);
  for (const x of [7.4, 12, 16.6]) { G.box(x - 1.3, 0, 1.6, x + 1.3, 1.0, 2.6, { all: "jugStall", top: "jugStall" }); G.box(x - 1.3, 2.4, 1.4, x + 1.3, 2.55, 3.0, "jugStall"); }
  for (const [x, z] of aRound(4, 9.4, -172, -8).filter((_, i) => i === 0 || i === 3)) { G.box(x - 0.5, 0, z - 0.5, x + 0.5, 1, z + 0.5, "jdsCrate"); }
  for (const [x, z] of [[4.6, 6.4], [19.4, 6.4]]) { G.box(x - 0.5, 0, z - 0.5, x + 0.5, 1, z + 0.5, "jdsCrate"); G.box(x - 0.4, 1, z - 0.4, x + 0.4, 1.8, z + 0.4, "jdsCrate"); }
});
arenaDef("dance_theater", "Dance Theater", ["dance_theater"], R => {
  // The DANCE THEATER's: red boards, gold panels, painted fans round the walls, paper lanterns over the stage.
  const G = R.geo;
  aFloor(R, "jBoardsRed"); aField(R, "arLineGold", { floor: "jBoardsRed" });
  aRing(R, { bands: (p) => p ? [[0, 8, "nbBeam"]] : [[0, 1, "nbBeam"], [1, 6.4, "jdtWall"], [6.4, 8, "nbBeam"]] }); aCeil(R, "gymBoardsDark");
  for (const [x, z] of aRound(5, 10.7, -165, -15)) G.box(x - 0.6, 2.4, z - 0.6, x + 0.6, 3.8, z + 0.6, { all: "ajFan" });
  for (const x of [7.6, 10.5, 13.4, 16.3]) G.box(x - 1.3, 0, 2.3 + Math.abs(12 - x) * 0.12, x + 1.3, 2.1, 2.5 + Math.abs(12 - x) * 0.12, { all: "nbBeam", s: "jdtPanel", n: "jdtPanel" });
  for (const [x, z] of [[6, 6], [18, 6], [9.5, 4.4], [14.5, 4.4]]) { G.box(x - 0.03, 6.4, z - 0.03, x + 0.03, 8, z + 0.03, "nbBeam"); G.box(x - 0.36, 5.5, z - 0.36, x + 0.36, 6.4, z + 0.36, "arLantern"); }
});
// (MAHOGANY's depot is fought in the ROCKET HIDEOUT's hall: the same steel, crates and machines.)
ARENA_SERVES.rocket_hideout.push("team_rocket_base");
for (const k of ["burned_tower", "olivine_lighthouse", "radio_tower", "goldenrod_underground", "dance_theater"]) jcam("arena_" + k);
