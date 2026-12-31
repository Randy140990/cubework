// ---------- 0.90.0: John's 31 Dec 20:04 overhaul ("making sure all interiors are correct, orientation, etc.") ----------
// The rooms whose floor just stopped at the sides, over the black (the department stores, the labs, the schools, some of
// the gyms, the theatre, the cafe, the barn): the walls they were missing, in their own back wall's paper, and the low
// ledge along the front that every other room has, open at the mat. Nothing in them has moved.
(function () {
  const T = 0.4, LH = 0.55, LT = 0.3;
  /** Side walls and a front ledge for a room without them. o.wall: their paper; o.H: how high; o.z0: where they start. */
  function closeIn(R, o) {
    // (A room whose mats stand out in a row of their own past its floor: the walls and the ledge at the floor's end.)
    const G = R.geo, W = R.W, D = R.D - (o.nook ? 1 : 0), H = o.H || R.H, wall = o.wall || R.paper, z0 = o.z0 || 0, ledge = o.ledge || wall;
    const round = G.round; G.round = 0;
    const sides = o.sides || "we";
    if (sides.includes("w")) G.box(-T, 0, z0 - (z0 ? 0 : T), 0, H, D, { e: wall, s: "cap", top: "cap", n: null, w: null, bottom: null });
    if (sides.includes("e")) G.box(W, 0, z0 - (z0 ? 0 : T), W + T, H, D, { w: wall, s: "cap", top: "cap", n: null, e: null, bottom: null });
    // A skirting along each, as the other rooms have.
    const sk = o.skirt || "paint";
    if (sides.includes("w")) G.box(0, 0, z0 || 0.02, 0.06, 0.22, D - 0.02, { all: sk, w: null, bottom: null });
    if (sides.includes("e")) G.box(W - 0.06, 0, z0 || 0.02, W, 0.22, D - 0.02, { all: sk, e: null, bottom: null });
    // The ledge along the front, just past the floor, open where the mats are.
    if (o.front !== false) {
      const gaps = (R._mats || []).map(m => [m.x0, m.x1]).concat(o.gaps || []).sort((a, b) => a[0] - b[0]);
      let x = -T; const runs = [];
      for (const [a, b] of gaps) { if (a - x > 0.05) runs.push([x, a]); x = Math.max(x, b); }
      if (W + T - x > 0.05) runs.push([x, W + T]);
      for (const [a, b] of runs) G.box(a, 0, D, b, LH, D + LT, { all: ledge, top: "cap", n: null, bottom: null });
    }
    G.round = round;
    R.item("Walls", "Its side walls, in the same paper as the back one.");
  }
  // (The mats are noted as they're put down, for the gap in the ledge.)
  const mat = window.doormat;
  window.doormat = function (room, x0, x1, o = {}) { (room._mats96 || (room._mats96 = [])).push([x0, x1]); return mat(room, x0, x1, o); };
  const ROOMS = {
    goldenrod_underground_north: {}, goldenrod_underground_south: {}, goldenrod_underground_basement: {}, dance_theater: { skirt: "nbBeam" },
    route39_barn: { skirt: "honey" }, olivine_cafe: {}, mahogany_mart_1f: { skirt: "nbBeam" }, mahogany_gym: { skirt: "steel" },
    blackthorn_gym_1f: { skirt: "steel" }, blackthorn_gym_2f: { skirt: "steel" },
    celadon_mart_1f: { wall: "dsWall", H: 2.6, nook: true }, celadon_mart_2f: { wall: "dsWall", H: 2.6 }, celadon_mart_3f: { wall: "dsWall", H: 2.6 },
    celadon_mart_4f: { wall: "dsWall", H: 2.6 }, celadon_mart_5f: { wall: "dsWall", H: 2.6 }, game_corner_prize_room: { wall: "gcWall", H: 2.6, nook: true },
    cinnabar_lab_trade_room: { wall: "labWall", H: 2.6, nook: true }, cinnabar_lab_metronome_room: { wall: "labWall", H: 2.6, nook: true }, cinnabar_lab_fossil_room: { wall: "labWall", H: 2.6, nook: true },
    earls_pokemon_academy: { wall: "labWall", H: 2.6 },
  };
  for (const [id, o] of Object.entries(ROOMS)) {
    const was = BUILD[id];
    if (!was) continue;
    BUILD[id] = function () {
      const R = was(), wall = o.wall || R.paper;
      if (!MATDEF[wall]) { console.log("no wall paper", id, wall); return R; }
      closeIn(R, Object.assign({}, o, { wall, gaps: R._mats96 || [] }));
      return R;
    };
  }
})();

// ---------- 0.90.0: the ferry's lounge (John's 31 Dec 20:04: "being able to get the ship and then, you know, traverse to where you need to go to") ----------
// One lounge for both ships while they're at sea, our own: white enamel panels over a navy band, teak underfoot, four
// portholes with the sea going by, a bar, armchairs, a corner of bunks to rest in, the helm of an older ship on the wall.
(function () {
  const reg = (k, w, h, draw, m) => { TEXDEF[k] = [w, h, draw]; MATDEF[k] = Object.assign({ tex: k, per: 1 }, m || {}); };
  const noise = (P, r, c, a) => { const b = hx(c); for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) P.rect(x, y, 1, 1, shadec(b, (r() - 0.5) * 2 * a)); };
  reg("flPanel", 16, 16, (P, r) => {
    noise(P, r, "#F3F5F4", 0.006); P.rect(0, 0, 1, 16, hx("#DDE3E4")); P.rect(15, 0, 1, 16, hx("#FBFCFC"));
    for (const y of [2, 13]) for (const x of [2, 13]) P.rect(x, y, 1, 1, hx("#C6CFD2"));
  });
  reg("flNavy", 16, 16, (P, r) => { noise(P, r, "#22406F", 0.012); P.rect(0, 0, 16, 1, hx("#D9B25A")); P.rect(0, 15, 16, 1, hx("#18305A")); });
  reg("flTeak", 16, 16, (P, r) => {
    noise(P, r, "#B98350", 0.03); for (const x of [0, 4, 8, 12]) P.rect(x, 0, 1, 16, hx("#7E5532"));
    for (const [x, y] of [[1, 5], [5, 12], [9, 3], [13, 9]]) P.rect(x, y, 3, 1, hx("#8F6239"));
  });
  reg("flBrass", 8, 8, (P, r) => { noise(P, r, "#D9B25A", 0.03); P.rect(0, 0, 8, 1, hx("#F2D88C")); P.rect(0, 7, 8, 1, hx("#A67F34")); });
  reg("flRug", 16, 16, (P, r) => {
    noise(P, r, "#2F5A92", 0.012); P.rect(0, 0, 16, 1, hx("#EDE3C8")); P.rect(0, 15, 16, 1, hx("#EDE3C8")); P.rect(0, 0, 1, 16, hx("#EDE3C8")); P.rect(15, 0, 1, 16, hx("#EDE3C8"));
    P.rect(2, 2, 12, 1, hx("#4A78B4")); P.rect(2, 13, 12, 1, hx("#4A78B4")); P.rect(2, 2, 1, 12, hx("#4A78B4")); P.rect(13, 2, 1, 12, hx("#4A78B4"));
  }, { fit: true });
  reg("flRing", 32, 32, P => {
    for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) {
      const d = Math.hypot(x - 15.5, y - 15.5), a = Math.atan2(y - 15.5, x - 15.5);
      if (d < 14.5 && d > 7.5) P.rect(x, y, 1, 1, hx(Math.abs(Math.sin(a * 2)) > 0.72 ? "#D8433C" : d > 13.4 || d < 8.6 ? "#D8DDDE" : "#F6F7F6"));
    }
  }, { fit: true, cut: true });
  reg("flHelm", 32, 32, P => {
    for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) {
      const dx = x - 15.5, dy = y - 15.5, d = Math.hypot(dx, dy), a = Math.atan2(dy, dx), k = Math.abs(((a / (Math.PI / 4)) % 1 + 1) % 1 - 0.5);
      const spoke = d < 15.5 && Math.min(Math.abs(dx), Math.abs(dy), Math.abs(dx - dy) / 1.41, Math.abs(dx + dy) / 1.41) < 1.0;
      if (d < 3.4) P.rect(x, y, 1, 1, hx("#D9B25A")); else if (d > 8.6 && d < 11.6) P.rect(x, y, 1, 1, hx(d > 10.8 ? "#6E4524" : "#94623A"));
      else if (spoke) P.rect(x, y, 1, 1, hx(d > 11.6 ? "#B07A48" : "#7E5230"));
    }
  }, { fit: true, cut: true });
  reg("flChart", 48, 32, (P, r) => {
    noise(P, r, "#EFE6CC", 0.01); P.rect(0, 0, 48, 1, hx("#8A6A3E")); P.rect(0, 31, 48, 1, hx("#8A6A3E")); P.rect(0, 0, 1, 32, hx("#8A6A3E")); P.rect(47, 0, 1, 32, hx("#8A6A3E"));
    P.rect(2, 2, 44, 28, hx("#CFE2E6"));
    const land = (x, y, w, h) => { P.rect(x, y, w, h, hx("#C9B98A")); P.rect(x + 1, y + 1, Math.max(1, w - 2), Math.max(1, h - 2), hx("#B7CB93")); };
    land(4, 5, 9, 12); land(8, 14, 7, 6); land(3, 21, 4, 4); land(33, 4, 11, 14); land(36, 16, 6, 5); land(31, 24, 5, 3);
    for (let i = 0; i < 11; i++) P.rect(15 + i * 2, 17 + Math.round(Math.sin(i / 10 * Math.PI) * 4), 1, 1, hx("#D8433C"));
    P.rect(14, 16, 2, 2, hx("#22406F")); P.rect(36, 17, 2, 2, hx("#22406F"));
  }, { fit: true });
  /** A porthole's glass: sky, a gull now and then, the sea rising and falling. */
  function drawSea(P, f) {
    const w = P.w || 24, h = P.h || 24, lift = Math.round(Math.sin(f / 16 * Math.PI * 2) * 2);
    P.rect(0, 0, w, h, hx("#A9DAF2")); P.rect(0, 0, w, 5, hx("#8CCBEE"));
    P.rect((f * 2) % (w + 8) - 8, 4, 7, 2, hx("#FFFFFF")); P.rect((f * 2 + 14) % (w + 8) - 8, 8, 5, 1, hx("#F0FAFF"));
    const y0 = Math.round(h * 0.55) + lift;
    P.rect(0, y0, w, h - y0, hx("#3F86C9")); P.rect(0, y0, w, 1, hx("#CFEBFA")); P.rect(0, y0 + 4, w, h - y0 - 4, hx("#2F6FB2"));
    for (let i = 0; i < 5; i++) P.rect((i * 7 + f * 3) % (w + 5) - 5, y0 + 2 + (i * 5) % Math.max(1, h - y0 - 2), 4, 1, hx("#8FC6EC"));
  }
  window.drawSea = drawSea;
  PLACES.push({ id: "ferry_lounge", name: "The ferry's lounge", floor: "At sea", group: "Ships" });
  BUILD.ferry_lounge = function () {
    const W = 20, D = 15;
    const R = new Room("ferry_lounge", { name: "Ferry lounge", floor: "At sea", paper: "flPanel", W, D, H: 4, outsideSize: "on board" });
    const G = R.geo;
    shell(R, { paper: "flPanel", floor: "flTeak", door: [9, 11], entry: true, skirt: "flNavy", ledge: "flNavy", ledgeTop: "flBrass" });
    const Dm = R.Dm;
    band(R, 1.0, "flBrass", 0.08);
    G.box(0, 0.24, 0, W, 1.0, 0.04, { s: "flNavy", all: null }); G.box(0, 0.24, 0, 0.04, 1.0, Dm, { e: "flNavy", all: null }); G.box(W - 0.04, 0.24, 0, W, 1.0, Dm, { w: "flNavy", all: null });
    // The portholes, brass rims, the sea going by.
    const sea = R.screen("flSea", 24, 24, drawSea, 0.7);
    for (const x of [2.2, 6.0, 12.6, 16.4]) {
      G.box(x - 0.1, 1.45, 0, x + 1.7, 3.25, 0.1, { all: "flBrass", n: null }); G.box(x + 0.1, 1.65, 0.1, x + 1.5, 3.05, 0.12, { s: sea, all: null });
      R.act([x - 0.2, 0, x + 1.8, 1.1], { label: "Look", lines: ["The sea, going by. Far off, something big and blue dives."] });
    }
    R.item("Portholes", "Brass-rimmed, the sea rising and falling past them.");
    // Between them: the helm of an older ship, a life ring, the chart of the crossing.
    framed(R, 9.0, 1.4, 2.0, 2.0, "flHelm", "n", { bare: true, act: { label: "Look", lines: ["The helm of the first ship on this crossing. She was all sail."] } });
    G.box(W - 0.06, 1.6, 9.2, W - 0.02, 2.9, 10.5, { w: "flRing", all: null }); R.act([W - 1.1, 9.0, W, 10.7], { label: "Look", lines: ["A life ring. It has never been needed."] });
    framed(R, 3.2, 1.5, 3.4, 2.2, "flChart", "w", { act: { label: "Read", lines: ["The crossing, KANTO on the right and JOHTO on the left.", "The calls: VERMILION, CINNABAR, OLIVINE and CIANWOOD."] } });
    R.item("The chart", "The crossing between KANTO and JOHTO, its four calls marked.");
    // The bar, on the right: a teak counter with a brass rail, shelves of bottles behind, three stools.
    G.box(14.2, 0, 3.4, 18.4, 1.05, 4.2, { all: "flTeak", top: "flNavy" }); G.box(14.1, 1.05, 3.3, 18.5, 1.12, 4.3, { all: "flBrass", top: "flNavy" }); R.solid(14.2, 3.4, 18.4, 4.2);
    G.box(14.4, 0.0, 0.1, 18.2, 0.95, 0.8, { all: "flTeak", n: null }); R.solid(14.4, 0, 18.2, 0.8);
    for (let i = 0; i < 9; i++) G.box(14.6 + i * 0.4, 0.95, 0.3, 14.8 + i * 0.4, 1.35 + (i % 3) * 0.1, 0.5, { all: ["greenFabric", "flNavy", "redFabric"][i % 3] });
    for (const x of [15.0, 16.3, 17.6]) { G.box(x - 0.05, 0, 4.85, x + 0.05, 0.6, 4.95, "flBrass"); G.box(x - 0.28, 0.6, 4.62, x + 0.28, 0.72, 5.18, { all: "flNavy" }); R.solid(x - 0.28, 4.62, x + 0.28, 5.18); }
    R.act([14.0, 3.2, 18.6, 5.4], { label: "Look", lines: ["Today's special: ORAN BERRY juice, with a paper umbrella."] });
    R.item("The bar", "A teak counter with a brass rail, berry juices behind it.");
    // The sitting room in the middle: a navy rug, a sofa and armchairs round a low table.
    G.box(5.4, 0, 5.2, 12.6, 0.03, 10.2, { top: "flRug", all: "cap", bottom: null });
    sofa(R, 7.4, 5.5, "s", 3, { fabric: "ceruleanTrim", cushion: "sofaL", lines: ["A deep sofa. It sways a little, or the ship does."] });
    armchair(R, 6.2, 8.0, "e", "redFabric"); armchair(R, 11.8, 8.0, "w", "redFabric");
    table(R, 8.0, 7.6, 10.0, 8.8, { top: "flTeak", leg: "flBrass", h: 0.5, name: "Low table", note: "A pack of cards, a game half played." });
    // The bunks, on the left by the front: two made beds behind a half wall, where you can rest.
    for (const [z, m] of [[8.6, "sofaL"], [10.9, "sofaL"]]) {
      G.box(0.2, 0, z, 2.9, 0.42, z + 1.5, { all: "flTeak" }); G.box(0.25, 0.42, z + 0.05, 2.85, 0.68, z + 1.45, { all: "linen", top: "ceruleanTrim" });
      G.box(0.25, 0.68, z + 0.15, 0.85, 0.8, z + 1.35, { all: "linen" }); R.solid(0.2, z, 2.9, z + 1.5);
      R.act([0.1, z - 0.4, 3.6, z + 1.9], { label: "Rest", lines: ["A bunk, freshly made."], use: "ferry_bunk" });
    }
    G.box(3.5, 0, 10.6, 3.7, 1.1, Dm - 0.3, { all: "flPanel", top: "flBrass" }); R.solid(3.5, 10.6, 3.7, Dm);
    R.item("Bunks", "Two bunks for the crossing. Rest in one, and your team's as good as new.");
    for (const [x, z] of [[0.8, 6.6], [19.2, 6.2], [19.2, 12.2], [5.0, 12.2]]) plant(R, x, z, 0.95, { pot: "potWhite", lines: ["A palm that has crossed the sea more often than most sailors."] });
    const N = (key, name, skin, x, z, f, lines, role) => R.npcs.push(Object.assign({ name, key, x, z, yaw: FACE[f], look: { skin }, talk: () => lines.map(t => ({ text: t })) }, role ? { role } : {}));
    N("ferry_steward", "Steward", "sailor", 12.4, 11.9, "w", ["We're well under way.", "Have a rest in a bunk if you like. I'll call you when we dock."]);
    N("ferry_barista", "Barista", "cook_f", 16.3, 2.2, "s", ["ORAN BERRY juice? It settles the stomach, and the POKéMON love it."]);
    N("ferry_p1", "Twin", "little_girl", 13.0, 7.2, "w", ["Mummy says JOHTO's POKéMON are different from ours.", "I want to see a MAREEP and sit on it!"]);
    N("ferry_p2", "Old sailor", "fisher", 2.0, 4.4, "e", ["I've crossed this sea six hundred times.", "On still nights there's a song from under the WHIRL ISLANDS. You'd never call it a whale."]);
    N("ferry_sailor_bram", "Sailor Bram", "sailor", 6.4, 12.0, "n", ["Off watch! Fancy a battle while we rock about?"], "trainer");
    N("ferry_beauty_ines", "Beauty Ines", "beauty", 17.2, 9.0, "w", ["A sea breeze, a warm lounge... and a rival. Perfect."], "trainer");
    doormat(R, 9, 11, { to: "town", mat: "matGate" });
    R.spawn = { x: 10.0, z: D - 1.5, yaw: FACE.n };
    R.item("At sea", "The lounge both ferries share on the crossing: teak, navy and brass.");
    return R;
  };
})();
