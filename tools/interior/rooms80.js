// ---------- 0.80.0 (John's 28 Nov 17:24): "Understanding Johto from a HeartGold's perspective ... do all the
// interiors ... purely building interiors, aligning to the gym structures, aligning to interior builds" ----------
// Johto's building interiors, from Crystal's maps (the layouts HeartGold's rooms are built on: tools/johto80.py reads
// them, their people, trainers and words into johto80_data.js), in JOHTO's own looks (New Bark's, rooms74.js):
//   jHouse  a JOHTO house as Crystal's houses are laid out (two bookcases and the TV along the back, a window, the
//           kitchen corner, the table and four stools in the middle, a plant in each front corner), as big as
//           Kanto's houses (12 by 11: Crystal's step a block and a half), each in its own colours and with its own
//           things (a celebrity's posters, a berry farmer's baskets), its people where Crystal has them;
//   jTrad   a JOHTO old house (Violet's, Ecruteak's): tatami, a low table with cushions, a chest of drawers, the
//           incense burner, a beaten-earth step at the door;
//   jGym    a GYM step for step on Crystal's (a step a block and a half), its walkways, its leader and trainers.
// Their people and words are HeartGold's where it has the same line, else Crystal's.
(function () {
  const J = J80, H74 = window.J74;
  const reg = (k, w, h, draw, m) => { TEXDEF[k] = [w, h, draw]; MATDEF[k] = Object.assign({ tex: k, per: 1 }, m || {}); };
  const fill = (P, r, c, k) => { for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) P.set(x, y, shadec(hx(c), (r() - 0.5) * k)); };
  for (const [id, F] of Object.entries(J)) PLACES.push({ id, name: F.name, floor: F.floor, group: F.group });
  window.J80_IDS = Object.keys(J);

  // ----- Materials: the rooms' own -----
  reg("jPlasterSea", 16, 16, (P, r) => fill(P, r, "#E2ECEF", 0.012));
  reg("jPlasterSand", 16, 16, (P, r) => fill(P, r, "#F1E2C6", 0.012));
  reg("jPlasterRose", 16, 16, (P, r) => fill(P, r, "#F2DADA", 0.012));
  reg("jPlasterSky", 16, 16, (P, r) => fill(P, r, "#DCE8F4", 0.012));
  reg("jWainSea", 16, 16, (P, r) => { fill(P, r, "#4F7F9C", 0.02); for (let x = 0; x < 16; x += 4) P.rect(x, 0, 1, 16, hx("#3C6680")); P.rect(0, 0, 16, 1, hx("#6E9AB4")); });
  reg("jWainSage", 16, 16, (P, r) => { fill(P, r, "#7C9A6A", 0.02); for (let x = 0; x < 16; x += 4) P.rect(x, 0, 1, 16, hx("#647F54")); P.rect(0, 0, 16, 1, hx("#97B485")); });
  reg("jWainRose", 16, 16, (P, r) => { fill(P, r, "#B9706E", 0.02); for (let x = 0; x < 16; x += 4) P.rect(x, 0, 1, 16, hx("#9C5856")); P.rect(0, 0, 16, 1, hx("#D08A88")); });
  reg("jBoardsPine", 32, 32, (P, r) => planks(P, r, hx("#D9B98A"), hx("#E8CDA4"), hx("#BD9C6C"), hx("#957650"), 8, 32), { per: 2 });
  reg("jBoardsRed", 32, 32, (P, r) => planks(P, r, hx("#A35D45"), hx("#B9725A"), hx("#874832"), hx("#5E3020"), 8, 32), { per: 2 });
  reg("jBoardsGrey", 32, 32, (P, r) => planks(P, r, hx("#A8A29A"), hx("#BDB7AE"), hx("#8D877F"), hx("#6A655E"), 8, 32), { per: 2 });
  // Pictures on the walls: the sea off CHERRYGROVE, the mountain (MT. SILVER), the falls, a flower field.
  const sky = (P, a, b) => { for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) P.set(x, y, mixc(hx(a), hx(b), y / P.h)); };
  reg("jPicSea", 32, 20, (P, r) => {
    sky(P, "#BFE3F7", "#8CC6EA");
    for (let x = 0; x < 32; x++) for (let y = 11; y < 20; y++) P.set(x, y, shadec(hx("#3E86C2"), ((x + y * 3) % 7 === 0 ? 0.12 : 0) - (y - 11) * 0.02));
    for (let x = 20; x < 32; x++) for (let y = 13 - Math.round((x - 20) / 4); y < 20; y++) P.set(x, y, hx("#E6D3A0"));
    P.rect(6, 8, 4, 3, hx("#F4F4F4")); P.rect(7, 6, 1, 2, hx("#8A5A3A")); P.rect(8, 6, 3, 1, hx("#F4F4F4"));
  }, { fit: true });
  reg("jPicMountain", 32, 20, (P, r) => {
    sky(P, "#D6E8F4", "#A9CDE6");
    for (let x = 0; x < 32; x++) { const h = 18 - Math.round(14 * Math.max(0, 1 - Math.abs(x - 15) / 13)); for (let y = h; y < 20; y++) P.set(x, y, y < h + 3 && h < 9 ? hx("#F4F8FA") : shadec(hx("#6E7F8E"), -(y - h) * 0.01)); }
    for (let x = 0; x < 32; x++) for (let y = 17; y < 20; y++) P.set(x, y, hx("#5E9A4E"));
  }, { fit: true });
  reg("jPicFalls", 20, 32, (P, r) => {
    fill(P, r, "#6E8F5E", 0.06);
    for (let y = 0; y < 32; y++) for (let x = 7; x < 13; x++) P.set(x, y, (x + y * 2) % 5 ? hx("#DDF0FA") : hx("#A9D6EE"));
    for (let x = 0; x < 20; x++) for (let y = 27; y < 32; y++) P.set(x, y, hx("#4F94C8"));
  }, { fit: true });
  reg("jPicFlowers", 32, 20, (P, r) => {
    sky(P, "#CFE8F6", "#B6DCF0");
    for (let x = 0; x < 32; x++) for (let y = 10; y < 20; y++) P.set(x, y, shadec(hx("#7DBF5A"), -(y - 10) * 0.02));
    for (let i = 0; i < 40; i++) { const x = (i * 13) % 32, y = 11 + (i * 7) % 9; P.set(x, y, hx(["#F2A6B8", "#F7E06A", "#F4F4F4", "#E86A6A"][i % 4])); }
  }, { fit: true });
  // A celebrity's posters (her name in lights), her gold record.
  reg("jPoster", 16, 24, (P, r) => {
    fill(P, r, "#2E2A4E", 0.02); for (let i = 0; i < 18; i++) P.set((i * 5) % 16, (i * 7) % 24, hx("#F7E06A"));
    P.rect(4, 6, 8, 10, hx("#F2A6B8")); P.rect(5, 4, 6, 3, hx("#5A3A2A")); P.rect(3, 18, 10, 2, hx("#F7E06A"));
  }, { fit: true });
  reg("jRecord", 16, 16, (P, r) => {
    fill(P, r, "#2A2A2A", 0); for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) { const d = Math.hypot(x - 7.5, y - 7.5); if (d < 7.5) P.set(x, y, d < 2 ? hx("#C8A020") : d < 3 ? hx("#F2D060") : shadec(hx("#E8C040"), Math.sin(d * 3) * 0.08)); }
  }, { fit: true });
  // Baskets of APRICORNs and of BERRIES; a calendar; a guide's map of JOHTO.
  reg("jApricorns", 16, 16, (P, r) => { fill(P, r, "#8A6440", 0.05); for (let i = 0; i < 9; i++) { const x = 1 + (i % 3) * 5, y = 1 + ((i / 3) | 0) * 5; P.rect(x, y, 4, 4, hx(["#E2484A", "#F2C230", "#5DBB63", "#4C8FD6", "#F4F4F4", "#3A3A3A", "#F2A6B8", "#E2484A", "#F2C230"][i])); P.set(x, y, hx("#FFFFFF")); } });
  reg("jBerries", 16, 16, (P, r) => { fill(P, r, "#8A6440", 0.05); for (let i = 0; i < 12; i++) { const x = 1 + (i % 4) * 4, y = 2 + ((i / 4) | 0) * 4; P.rect(x, y, 3, 3, hx(["#3F6FD0", "#D2504A", "#E86AA8"][i % 3])); P.set(x + 1, y - 1, hx("#4E8A35")); } });
  reg("jCalendar", 16, 20, (P, r) => {
    fill(P, r, "#F6F4EE", 0.01); P.rect(0, 0, 16, 5, hx("#D2504A")); for (let i = 0; i < 7; i++) P.set(1 + i * 2, 2, hx("#FFFFFF"));
    for (let y = 7; y < 19; y += 3) for (let x = 1; x < 15; x += 2) P.set(x, y, hx(x === 13 ? "#D2504A" : "#5A5A5A"));
  }, { fit: true });
  reg("jJohtoMap", 32, 20, (P, r) => {
    fill(P, r, "#BFE3F7", 0.01);
    for (const [x0, y0, w, h] of [[3, 3, 26, 14], [1, 8, 4, 6]]) P.rect(x0, y0, w, h, hx("#8CC67A"));
    for (const [x, y] of [[26, 13], [21, 13], [16, 9], [12, 14], [10, 9], [7, 11], [16, 5], [22, 6], [27, 7]]) P.rect(x, y, 2, 2, hx("#D2504A"));
    for (let x = 8; x < 27; x++) P.set(x, 13, hx("#E8D8A0"));
    P.rect(0, 0, 32, 1, hx("#6A4A30")); P.rect(0, 19, 32, 1, hx("#6A4A30"));
  }, { fit: true });
  // MR. POKéMON's: the blue and cream checked floor, his big broken computer, the red rug of strange coins.
  reg("jCheckBlue", 32, 32, (P, r) => { for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) P.set(x, y, shadec(hx(((x >> 3) + (y >> 3)) % 2 ? "#A9C4EE" : "#F2EAD6"), (r() - 0.5) * 0.02)); }, { per: 2 });
  reg("jBigPC", 16, 32, (P, r) => {
    fill(P, r, "#8A93A0", 0.02); P.rect(1, 2, 14, 9, hx("#2A3440")); P.rect(2, 3, 12, 7, hx("#3E4C5A"));
    for (let x = 2; x < 14; x += 3) P.line(x, 3, x + 2, 9, hx("#5A6C7E"));
    for (let y = 14; y < 30; y += 4) for (let x = 2; x < 14; x += 3) P.rect(x, y, 2, 2, hx(((x + y) >> 2) % 3 ? "#5A6470" : "#D2504A"));
  }, { fit: true });
  reg("jCoins", 16, 16, (P, r) => { fill(P, r, "#8E2A2A", 0.03); for (let i = 0; i < 14; i++) { const x = (i * 7) % 14, y = (i * 5) % 14; P.rect(x, y, 3, 2, hx(i % 3 ? "#E8C040" : "#C8C8D0")); P.set(x, y, hx("#FFF4C8")); } });
  reg("jMagazines", 16, 16, (P, r) => {
    fill(P, r, "#6E4A30", 0.02); for (const y of [0, 7, 15]) P.rect(0, y, 16, 1, hx("#4A2E1C"));
    for (const y0 of [1, 8]) for (let x = 1; x < 15; x += 3) P.rect(x, y0, 2, 6, hx(["#3F6FD0", "#E2484A", "#F2C230", "#5DBB63", "#9C6ADE"][(x + y0) % 5]));
  });
  // The VIOLET GYM: HeartGold's high timber hall: honey boards on the walkways, the drop below them dark, blue
  // panels round the walls, the fans.
  reg("jvgBoards", 32, 32, (P, r) => planks(P, r, hx("#C99A5E"), hx("#DDB276"), hx("#A87C44"), hx("#7A5630"), 8, 32), { per: 2 });
  reg("jvgEdge", 16, 16, (P, r) => { fill(P, r, "#7A5630", 0.03); P.rect(0, 0, 16, 2, hx("#A87C44")); P.rect(0, 14, 16, 2, hx("#5A3E22")); });
  reg("jvgDeep", 16, 16, (P, r) => { fill(P, r, "#1E2A3A", 0.04); for (let i = 0; i < 4; i++) P.set((i * 5) % 16, (i * 7) % 16, hx("#2E3E52")); });
  reg("jvgWall", 16, 16, (P, r) => { fill(P, r, "#5E86C8", 0.015); P.rect(0, 0, 16, 1, hx("#7EA2DC")); P.rect(0, 15, 16, 1, hx("#45689E")); for (const x of [0, 8]) P.rect(x, 0, 1, 16, hx("#4E74B4")); });
  reg("jvgSky", 16, 16, (P, r) => { fill(P, r, "#BFE0F6", 0.01); for (const x of [3, 11]) P.rect(x, 4, 3, 1, hx("#F4FAFF")); }, { glow: 0.3 });
  reg("jvgFan", 16, 16, (P, r) => {
    fill(P, r, "#9AA3AE", 0.02); for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) { const d = Math.hypot(x - 7.5, y - 7.5); if (d < 6.5) P.set(x, y, ((Math.atan2(y - 7.5, x - 7.5) * 3 / Math.PI + 6) | 0) % 2 ? hx("#5E6672") : hx("#C8D0DA")); if (d < 1.5) P.set(x, y, hx("#2A3038")); }
  });
  reg("jvgRail", 16, 16, (P, r) => fill(P, r, "#8A5E34", 0.03));

  // ----- Where Crystal's step is in these rooms -----
  /** A house's: Crystal's 8 by 8 steps onto our 12 by 11 (the back wall at z 0, the door row the nook's front). */
  const HX = x => (x + 0.5) * 1.5, HZ = z => 0.5 + (z - 1) * 1.25;
  /** The people of a room (Crystal's), each where Crystal has them, moved off anything they'd be standing in. */
  function people(R, F, map, o = {}) {
    const free = (x, z) => x > 0.45 && z > 0.45 && x < R.W - 0.45 && z < R.D - 0.45 && !R.solids.some(s => x > s[0] - 0.32 && x < s[2] + 0.32 && z > s[1] - 0.32 && z < s[3] + 0.32);
    const spot = (x, z) => {
      if (free(x, z)) return [x, z];
      for (let rr = 0.25; rr < 3; rr += 0.25) for (let a = 0; a < 16; a++) { const px = x + Math.cos(a * Math.PI / 8) * rr, pz = z + Math.sin(a * Math.PI / 8) * rr; if (free(px, pz)) return [px, pz]; }
      return [x, z];
    };
    for (const p of F.objs) {
      const over = (o.at || {})[p.key || p.sid || p.sprite] || {};
      if (over.skip) continue;
      let [x, z] = over.x != null ? [over.x, over.z] : map(p.x, p.z);
      const yaw = FACE[over.face || p.face || "s"];
      if (p.kind === "item") { R.balls.push({ key: p.key, x, z, y: 0 }); roundBall(R.geo, x, 0, z, 0.42); R.act([x - 0.6, z - 0.6, x + 0.6, z + 0.6], { label: "Look", lines: ["An item ball!"] }); continue; }
      if (p.kind === "thing") continue;
      if (p.kind === "mon") {
        if (!over.x) [x, z] = spot(x, z);
        (R._mons || (R._mons = [])).push({ key: "pet:" + R.id + "_" + p.sid, species: p.sid, x, z, yaw });
        R.act([x - 0.8, z - 0.8, x + 0.8, z + 0.8], { label: "Look", lines: over.lines || p.lines });
        continue;
      }
      if (!over.seated && over.x == null) [x, z] = spot(x, z);
      const n = { name: over.name || p.name, key: p.key, x, z, yaw, look: { skin: over.skin || p.skin }, seated: !!over.seated, talk: () => (over.lines || p.lines || ["..."]).map(text => ({ text })) };
      if (p.kind === "trainer") n.role = "trainer";
      if (p.kind === "leader") n.role = "leader";
      R.npcs.push(n);
    }
  }
  /** What's written on a sign of Crystal's in the room (a bookcase, the radio): looked at there. */
  function signs(R, F, map) {
    for (const s of F.signs) {
      if (!s.lines.length) continue;
      const [x, z] = map(s.x, s.z);
      R.act([x - 0.9, Math.max(0, z - 0.9), x + 0.9, z + 0.9], { label: /Statue/.test(s.kind) ? "Read" : "Look", lines: s.lines });
    }
  }

  // ================= A JOHTO house (Crystal's house layout) =================
  const HOUSE_DOOR = [3, 5];
  function jHouse(id, o) {
    const F = J[id], W = 12, D = 11;
    const R = new Room(id, { name: F.name, floor: F.floor, paper: o.paper, W, D, outsideSize: "8 by 8 steps" });
    const G = R.geo;
    R.balls = [];
    // (Mirrored for some, so not every house is the same way round: everything but the door.)
    const mx = o.mirror ? (x, w = 0) => W - x - w : (x) => x;
    const fx = o.mirror ? { e: "w", w: "e" } : {};
    shell(R, { paper: o.paper, floor: o.floor, door: HOUSE_DOOR, entry: true, entryFloor: "nbGenkan", skirt: "nbBeam", ledge: "nbBeam", rail: false });
    H74.wainscot(R, o.wain, "nbBeam");
    H74.posts(R, { n: [0.09, 6.0, 11.91], w: [5.0], e: [5.0] }, "nbBeam");
    // Along the back: the two bookcases (Crystal's), the TV, a picture, the window, the kitchen corner.
    bookshelf(R, mx(0.15, 2.9), 0, "s", 2.9, 2.3, { wood: o.wood || "honey", name: "Bookcases", note: "Two bookcases side by side, as Crystal's houses have.",
      lines: o.books || ["Lots of POKéMON picture books!"] });
    tvSet(R, mx(3.25, 1.9), 0, "s", R.screen("tv" + id, 40, 24, drawFilm, 0.9), { w: 1.9, tw: 1.45, th: 0.9, lines: o.tv || ["There's a movie on TV: Stars dot the sky as two boys ride on a train..."] });
    framed(R, mx(5.45, 1.6), 1.45, 1.6, 1.0, o.picture || "jPicSea", "n", { frameMat: "nbBeam", act: { label: "Look", lines: o.pictureLines || ["A picture of the sea."] } });
    windowN(R, mx(7.35, 1.5), 1.45, 1.5, 1.3, { curtains: o.curtains, curtainIn: 0.2, lines: o.window || ["Outside: blue sky, and the road."] });
    const kx = mx(9.25, 2.75), F2 = R.F(kx, 0, "s");
    if (o.mirror) { counterUnit(R, F2, 0, 1, "nbCab", { all: "nbTop", top: "nbTop" }, "honey"); counterUnit(R, F2, 1, 1, "oven", { all: "nbTop", top: "hob" }, "honey"); }
    else { counterUnit(R, F2, 0, 1, "nbCab", { all: "nbTop", top: "sink" }, "honey"); counterUnit(R, F2, 1, 1, "oven", { all: "nbTop", top: "hob" }, "honey"); }
    F2.box(0, 1.0, 0, 2, 1.75, 0.03, { front: o.splash || "nbSplash", all: null });
    F2.box(1.2, 1.0, 0.3, 1.75, 1.08, 0.8, { all: "darkTop" });
    F2.box(2.0, 0, 0, 2.75, 2.2, 0.85, { front: o.fridge || "nbFridge", all: "paint", back: null, bottom: null }); F2.solid(2.0, 0, 2.75, 0.85);
    F2.box(0.1, 2.0, 0, 1.9, 2.6, 0.45, { front: o.cab2 || "nbCab", all: "honey", back: null });
    R.act(F2.rect(0, 0.6, 2.75, 1.5), { label: "Look", lines: o.kitchen || ["The kitchen's spotless."] });
    R.item("Kitchen corner", "A sink and a hob in the back corner, tiles behind them, a cupboard over them, a fridge.");
    // The table and its four stools, on a rug (Crystal's: in the middle, the stools either side).
    rug(R, mx(3.0, 6), 2.0, mx(3.0, 6) + 6, 6.4, o.rug || "nbIndigo");
    table(R, mx(4.6, 2.8), 2.6, mx(4.6, 2.8) + 2.8, 4.7, { top: o.tableTop || "honey", side: "nbBeam", leg: "nbBeam", h: 0.82, name: "Table", note: "A wooden table for four." });
    const sx = [mx(3.75), mx(8.25)];
    for (const x of sx) for (const z of [3.0, 4.25]) chair(R, x, z, x < 6 ? "e" : "w", { wood: "nbBeam", seat: o.seat || "nbZabuton" });
    if (o.onTable) o.onTable(R, mx(4.6, 2.8) + 1.4, 3.65);
    // A plant in each front corner.
    plant(R, mx(0.85), 7.4, 1.0, { pot: "potPink", kind: "leafy", lines: ["A plant in a pink pot. Its leaves are glossy."] });
    plant(R, mx(11.15), 7.4, 1.0, { pot: "potPink", kind: "fern", lines: ["A plant in a pink pot. Its leaves are glossy."] });
    if (o.extra) o.extra(R, mx, fx);
    doormat(R, HOUSE_DOOR[0], HOUSE_DOOR[1], { to: "town", mat: "matHome" });
    // Crystal's people where they are in its house: on a stool, sat there; a stool's spot by the table's side.
    const at = {};
    for (const p of F.objs) {
      const stoolX = p.x === 2 ? sx[o.mirror ? 1 : 0] : p.x === 5 ? sx[o.mirror ? 0 : 1] : null;
      if (stoolX != null && (p.z === 3 || p.z === 4) && p.kind === "person")
        at[p.key] = Object.assign({ x: stoolX, z: p.z === 3 ? 3.0 : 4.25, seated: true, face: stoolX < 6 ? "e" : "w" }, (o.at || {})[p.key] || {});
    }
    people(R, F, (x, z) => [mx(HX(x)), HZ(z)], { at: Object.assign({}, o.at || {}, at) });
    signs(R, F, (x, z) => [mx(HX(x)), HZ(z) + 0.6]);
    R.spawn = { x: (HOUSE_DOOR[0] + HOUSE_DOOR[1]) / 2, z: D - 1.5, yaw: FACE.n };
    R.item(F.name, "Crystal's house laid out a step a block and a half, in JOHTO's looks.");
    return R;
  }

  // ================= A JOHTO old house (Violet's: Crystal's traditional house) =================
  const TRAD_DOOR = [4, 6];
  function jTrad(id, o) {
    const F = J[id], W = 12, D = 11;
    const R = new Room(id, { name: F.name, floor: F.floor, paper: "nbPlaster", W, D });
    const G = R.geo;
    R.balls = [];
    shell(R, { paper: o.paper || "nbPlaster", floor: "nbTatami", door: TRAD_DOOR, entry: true, entryFloor: "nbGenkan", skirt: "nbBeam", ledge: "nbBeam", rail: false });
    H74.wainscot(R, "nbCedar", "nbBeam");
    H74.posts(R, { n: [0.09, 3.0, 6.0, 9.0, 11.91], w: [3.0, 6.0], e: [3.0, 6.0] }, "nbBeam");
    // The tatami, edged in dark cloth (mats two blocks by three); a beaten-earth step in at the door, a step up.
    for (let i = 0; i < 6; i++) for (let j = 0; j < 2; j++) {
      const a = i * 2, b = a + 2, c = 1.1 + j * 3, d = c + 3;
      for (const e of [a, b - 0.08]) G.box(e, 0, c, e + 0.08, 0.012, d, { top: "nbTatamiEdge", all: null });
    }
    G.box(0, -0.001, 7.4, W, 0.006, 9.0, { top: "nbGenkan", all: null });
    G.box(0, 0, 7.25, W, 0.14, 7.45, { all: "nbBeam", top: "honey" });
    R.item("Tatami", "Rice-straw mats edged in dark cloth; a stone step in at the door.");
    // Along the back: the incense burner, a chest of drawers, the radio on its shelf; a hanging scroll; a low cabinet.
    const G2 = R.F(0, 0, "s");
    G2.box(0.25, 0, 0.15, 1.15, 0.5, 0.95, { all: "nbBeam", top: "honey" });
    G2.box(0.45, 0.5, 0.35, 0.95, 0.85, 0.75, { all: "gold" }); G2.box(0.55, 0.85, 0.45, 0.85, 0.95, 0.65, "gold");
    R.solid(0.25, 0.15, 1.15, 0.95);
    R.act([0, 0, 1.6, 1.6], { label: "Look", lines: ["What is this? Oh, it's an incense burner!"] });
    R.item("Incense burner", "A brass incense burner on a low stand: a thread of smoke goes up from it.");
    R.steam = { x: 0.7, y: 0.95, z: 0.55 };
    G.box(1.35, 0, 0, 2.95, 1.6, 0.75, { all: "nbTansu", top: "nbBeam", n: null }); R.solid(1.35, 0, 2.95, 0.75);
    R.act([1.2, 0, 3.1, 1.3], { label: "Look", lines: o.chest || ["A chest of drawers, its iron handles polished."] });
    R.item("Chest of drawers", "A dark tansu chest, black iron at its corners and handles.");
    G.box(3.15, 0, 0, 4.4, 1.0, 0.7, { all: "nbBeam", s: "nbCab", top: "honey", n: null }); R.solid(3.15, 0, 4.4, 0.7);
    G.box(3.35, 1.0, 0.15, 4.2, 1.42, 0.55, { all: "greyPlastic", s: "drawersDark" }); G.box(4.05, 1.42, 0.25, 4.1, 1.85, 0.3, "steel");
    R.act([3.0, 0, 4.6, 1.2], { label: "Listen", lines: o.radio || ["It's the radio. POKéMON TALK is on."] });
    framed(R, 5.2, 1.0, 1.0, 2.0, "nbScroll", "n", { frameMat: "nbBeam", act: { label: "Look", lines: o.scroll || ["A hanging scroll: the wind turbines? No, a BELLSPROUT, in ink."] } });
    G.box(6.6, 0, 0, 8.4, 0.9, 0.6, { all: "nbCedar", s: "nbCab", top: "honey", n: null }); R.solid(6.6, 0, 8.4, 0.6);
    G.box(7.0, 0.9, 0.15, 7.4, 1.25, 0.45, "potWhite"); G.box(6.9, 1.25, 0.1, 7.5, 1.7, 0.5, "flower");
    R.act([6.4, 0, 8.6, 1.1], { label: "Look", lines: ["A vase of flowers on a low cabinet."] });
    crossWindow(R, "e", 2.2, 1.4, 2.0, 1.3, o.window || ["Outside: VIOLET CITY's old roofs, and the SPROUT TOWER over them."]);
    G.box(9.2, 0, 0, 11.85, 2.2, 0.7, { all: "nbBeam", s: "nbCab", top: "honey", n: null }); R.solid(9.2, 0, 11.85, 0.7);
    R.act([9.0, 0, 12, 1.2], { label: "Look", lines: o.cupboard || ["A tall cupboard. Neatly folded futons inside."] });
    // The low table and its cushions (Crystal's: in the middle, a cushion either side).
    table(R, 4.3, 3.4, 7.3, 5.5, { top: "honey", side: "nbBeam", leg: "nbBeam", h: 0.42, name: "Low table", note: "A low table, a pot of tea and two cups on it." });
    G.box(5.5, 0.42, 4.2, 5.9, 0.7, 4.6, { all: "potWhite", top: "greyPlastic" });
    for (const [x, z] of [[5.0, 4.0], [6.6, 4.9]]) G.box(x - 0.12, 0.42, z - 0.12, x + 0.12, 0.54, z + 0.12, "potWhite");
    for (const [x, z, m] of [[3.4, 4.45, "nbZabuton"], [8.2, 4.45, "nbZabutonRed"], [5.8, 6.2, "nbZabuton"]]) pouf(R, x, z, 0.78, 0, 0.16, m);
    R.item("Floor cushions", "Flat square cushions round the low table.");
    if (o.extra) o.extra(R);
    doormat(R, TRAD_DOOR[0], TRAD_DOOR[1], { to: "town", mat: "matHome" });
    const at = {};
    for (const p of F.objs) {
      // (Crystal's cushions are at (2, 3) and (5, 4): someone there sits on one.)
      if (p.kind === "person" && p.x === 2 && p.z === 3) at[p.key] = { x: 3.4, z: 4.45, seated: true, face: "e" };
      if (p.kind === "person" && p.x === 5 && p.z === 4) at[p.key] = { x: 8.2, z: 4.45, seated: true, face: "w" };
    }
    people(R, F, (x, z) => [HX(x), 1.0 + (z - 1) * 1.15], { at: Object.assign({}, o.at || {}, at) });
    R.spawn = { x: (TRAD_DOOR[0] + TRAD_DOOR[1]) / 2, z: D - 1.5, yaw: FACE.n };
    R.item(F.name, "Crystal's old house laid out a step a block and a half, in JOHTO's looks.");
    return R;
  }

  // ================= The rooms =================
  const B = BUILD;
  B.route28_steel_wing_house = () => jHouse("route28_steel_wing_house", {
    paper: "jPlasterRose", wain: "jWainRose", floor: "jBoardsPine", rug: "nbSage", picture: "jPicMountain", pictureLines: ["MT. SILVER, under snow. Signed in gold pen."],
    window: ["Outside: ROUTE 28, quiet, and MT. SILVER beyond it."], tv: ["A music show. The singer looks very like the woman here..."],
    books: ["POKéMON magazines... and three with the woman here on the cover."],
    extra: (R, mx) => {
      // Her posters and her gold record, along the left wall.
      framed(R, 2.4, 1.2, 0.9, 1.35, "jPoster", "w", { frameMat: "gold", act: { label: "Look", lines: ["A poster of a pop star in sequins. It's her!"] } });
      framed(R, 3.7, 1.2, 0.9, 1.35, "jPoster", "w", { frameMat: "gold", act: { label: "Look", lines: ["Another poster. Her world tour, it says."] } });
      framed(R, 5.6, 1.45, 0.9, 0.9, "jRecord", "w", { frameMat: "walnut", act: { label: "Look", lines: ["A gold record, framed."] } });
      R.item("Posters", "Two posters of a pop star and a gold record on the left wall: the celebrity's own.");
    },
  });
  B.route26_heal_house = () => jHouse("route26_heal_house", {
    paper: "nbPlasterPeach", wain: "nbCedar", floor: "nbBoards", rug: "nbIndigo", picture: "jPicFlowers", pictureLines: ["A field of flowers in the sun."],
    window: ["Outside: ROUTE 26, and the long road north to VICTORY ROAD."], mirror: true,
    kitchen: ["A pot of tea on the hob, and a tin of biscuits for passing trainers."],
    extra: (R, mx) => {
      // A bed made up for tired trainers along the side wall.
      bed(R, mx(0, 0) === 0 ? 0 : R.W, 4.2, mx(0, 0) === 0 ? "e" : "w", { w: 1.6, l: 2.6, wood: "honey", quilt: "nbQuiltMustard" });
      R.acts[R.acts.length - 1].lines = ["A bed, made up for tired trainers on their way to the LEAGUE."];
    },
  });
  B.route26_siblings_house = () => jHouse("route26_siblings_house", {
    paper: "jPlasterSand", wain: "nbCedar", floor: "nbBoardsLight", rug: "nbSage", picture: "jPicFlowers", pictureLines: ["Seven flowers in a row, one for every day of the week."],
    window: ["Outside: ROUTE 26's grass, and the sea past it."],
    onTable: (R, x, z) => {
      // The note on the table (Crystal's book: the siblings' letter).
      const F = J.route26_siblings_house, note = F.objs.find(o => o.kind === "thing");
      R.geo.box(x - 0.35, 0.82, z - 0.25, x + 0.35, 0.86, z + 0.25, { all: "linen", top: "bookOpen" });
      R.act([x - 0.8, z - 0.8, x + 0.8, z + 0.8], { label: "Read", lines: note ? note.lines : ["A note."] });
      R.item("The note", "An open book on the table: the Day-of-Week Siblings' letter to each other.");
    },
    extra: (R, mx) => framed(R, 6.4, 1.55, 0.9, 1.1, "jCalendar", "w", { frameMat: "nbBeam", act: { label: "Look", lines: ["A calendar. Each day has a name written on it: MONICA, TUSCANY, WESLEY, ARTHUR, FRIEDA, SANTOS, SUNNY."] } }),
  });
  B.route27_sandstorm_house = () => jHouse("route27_sandstorm_house", {
    paper: "jPlasterSand", wain: "nbCedar", floor: "jBoardsRed", rug: "nbIndigo", picture: "jPicFalls", pictureLines: ["TOHJO FALLS, painted from the beach."],
    window: ["Outside: ROUTE 27's beach, and the sea."], mirror: true,
    books: ["POKéMON magazines... POKéMON PAL, POKéMON HANDBOOK, POKéMON GRAPH..."],
  });
  B.new_bark_neighbors_house = () => jHouse("new_bark_neighbors_house", {
    paper: "nbPlaster", wain: "nbCedar", floor: "nbBoards", rug: "nbIndigo", picture: "nbPicTurbines", pictureLines: ["NEW BARK TOWN's wind turbines on the hill."],
    window: ["Outside: NEW BARK TOWN, and the sea wind turning the turbines."],
    books: ["POKéMON magazines... and a stack of PROF. ELM's papers, read and re-read."],
    extra: (R, mx) => {
      // The radio on the kitchen counter (Crystal's, by the back wall on the right).
      R.geo.box(mx(10.0, 0.6), 1.0, 0.2, mx(10.0, 0.6) + 0.6, 1.32, 0.55, { all: "greyPlastic", s: "drawersDark" });
      R.act([mx(9.6, 1.4), 0, mx(9.6, 1.4) + 1.4, 1.4], { label: "Listen", lines: ["It's the radio. POKéMON TALK is on."] });
    },
  });
  B.guide_gents_house = () => jHouse("guide_gents_house", {
    paper: "jPlasterSea", wain: "jWainSea", floor: "jBoardsGrey", rug: "nbIndigo", picture: "jJohtoMap", pictureLines: ["A map of JOHTO, every town on it circled in red."],
    window: ["Outside: CHERRYGROVE CITY's beach and the sea."], seat: "blueFabric",
    books: ["Old guidebooks to JOHTO, their spines cracked from use."],
    extra: (R, mx) => {
      R.geo.box(mx(10.6, 1.2), 0, 8.2, mx(10.6, 1.2) + 1.2, 0.9, 8.9, { all: "nbBeam", top: "honey" }); R.solid(mx(10.6, 1.2), 8.2, mx(10.6, 1.2) + 1.2, 8.9);
      R.geo.box(mx(10.8, 0.8), 0.9, 8.35, mx(10.8, 0.8) + 0.8, 0.95, 8.75, { all: "linen", top: "map" });
      R.act([mx(10.4, 1.6), 7.8, mx(10.4, 1.6) + 1.6, 9.2], { label: "Look", lines: ["Folded maps, ready for the next trainer who needs showing round."] });
    },
  });
  B.cherrygrove_gym_speech_house = () => jHouse("cherrygrove_gym_speech_house", {
    paper: "jPlasterSea", wain: "jWainSea", floor: "jBoardsPine", rug: "nbSage", picture: "jPicSea", pictureLines: ["The sea off CHERRYGROVE CITY, a little boat on it."],
    window: ["Outside: CHERRYGROVE CITY, and the sea."], seat: "blueFabric",
  });
  B.cherrygrove_evolution_house = () => jHouse("cherrygrove_evolution_house", {
    paper: "jPlasterSky", wain: "jWainSea", floor: "nbBoardsLight", rug: "nbIndigo", picture: "jPicFlowers", pictureLines: ["Flowers by the sea."],
    window: ["Outside: CHERRYGROVE CITY's flowers, and the sea."], mirror: true,
    books: ["POKéMON magazines... one is open at a page on evolution."],
  });
  B.route30_berry_house = () => jHouse("route30_berry_house", {
    paper: "nbPlasterSage", wain: "jWainSage", floor: "nbBoards", rug: "nbSage", picture: "jPicFlowers", pictureLines: ["An orchard in blossom."],
    window: ["Outside: ROUTE 30's trees, heavy with fruit."], splash: "nbSplashSage", fridge: "nbFridgeMint", cab2: "nbCabTeal",
    extra: (R, mx) => {
      for (const [x, k, l] of [[6.8, "jBerries", "A basket of BERRIES, fresh off the trees."], [8.4, "jApricorns", "A basket of APRICORNS: red, yellow, green, blue..."]]) {
        R.geo.box(mx(x, 1.0), 0, 7.2, mx(x, 1.0) + 1.0, 0.45, 8.0, { all: "nbCedar", top: k }); R.solid(mx(x, 1.0), 7.2, mx(x, 1.0) + 1.0, 8.0);
        R.act([mx(x - 0.3, 1.6), 6.8, mx(x - 0.3, 1.6) + 1.6, 8.4], { label: "Look", lines: [l] });
      }
      R.item("Baskets", "Two baskets on the floor, one of BERRIES and one of APRICORNS.");
    },
  });
  B.violet_nickname_house = () => jTrad("violet_nickname_house", {
    scroll: ["A hanging scroll: a PIDGEY on a branch, in ink."], chest: ["A chest of drawers. A packet of seed for PIDGEY on top."],
  });
  B.violet_kyles_house = () => jTrad("violet_kyles_house", {
    scroll: ["A hanging scroll: an ONIX coiled round a mountain."],
    at: { violet_kyles_house_kyle: { lines: ["...", "I want a BELLSPROUT. Will you trade one for my ONIX?"] } },
  });

  // ================= MR. POKéMON's house (Crystal's: his odd things, his big broken computer) =================
  B.mr_pokemons_house = function () {
    const id = "mr_pokemons_house", F = J[id], W = 12, D = 11;
    const R = new Room(id, { name: F.name, floor: F.floor, paper: "jPlasterSky", W, D });
    const G = R.geo;
    R.balls = [];
    shell(R, { paper: "jPlasterSky", floor: "jCheckBlue", door: HOUSE_DOOR, entry: true, entryFloor: "nbGenkan", skirt: "nbBeam", ledge: "nbBeam", rail: false });
    H74.wainscot(R, "jWainSea", "nbBeam");
    // His bookcases of foreign magazines (Crystal's two, top left), the sofa, the big broken computer (top right).
    G.box(0.15, 0, 0, 2.95, 2.3, 0.75, { all: "walnut", s: "jMagazines", top: "walnut", n: null }); R.solid(0.15, 0, 2.95, 0.75);
    R.act([0, 0, 3.1, 1.4], { label: "Look", lines: ["It's packed with foreign magazines.", "Can't even read their titles..."] });
    R.item("Magazines", "Two bookcases packed with foreign magazines.");
    sofa(R, 4.0, 0.2, "s", 2.6, { fabric: "blueFabric", cushion: "blueFabric" });
    G.box(9.1, 0, 0, 11.9, 2.4, 1.0, { all: "steel", s: "jBigPC", top: "greyPlastic", n: null }); R.solid(9.1, 0, 11.9, 1.0);
    R.act([8.9, 0, 12, 1.6], { label: "Look", lines: ["It's a big computer. Hmm. It's broken."] });
    R.item("Big computer", "A great grey computer filling the corner, its lights dead.");
    // The pile of strange coins on a red rug (Crystal's (6..7, 2..3)).
    G.box(9.2, 0, 1.6, 11.8, 0.05, 4.3, { top: "jCoins", all: "cap", bottom: null });
    for (const [x, z, h] of [[9.8, 2.2, 0.25], [10.6, 2.9, 0.4], [11.2, 2.1, 0.2], [10.1, 3.6, 0.3], [11.1, 3.7, 0.22]]) G.box(x - 0.3, 0.05, z - 0.3, x + 0.3, 0.05 + h, z + 0.3, { all: "gold", top: "jCoins" });
    R.solid(9.3, 1.7, 11.7, 4.2);
    R.act([9.0, 1.4, 12, 4.6], { label: "Look", lines: ["A whole pile of strange coins!", "Maybe they're from another country..."] });
    R.item("Strange coins", "A red rug heaped with coins from abroad.");
    // His desk with its papers and the egg's box; a stool each side; his plant.
    table(R, 5.6, 5.4, 9.0, 6.9, { top: "honey", side: "walnut", leg: "walnut", h: 0.82, name: "Desk", note: "MR. POKéMON's desk, papers all over it." });
    G.box(6.0, 0.82, 5.7, 6.9, 0.85, 6.4, { top: "paperSchool", all: null }); G.box(7.8, 0.82, 5.8, 8.6, 1.1, 6.5, { all: "nbCedar", top: "linen" });
    R.act([5.4, 5.0, 9.2, 7.4], { label: "Look", lines: ["Letters from all over the world, and an empty box lined with straw."] });
    stool(R, 4.95, 6.15); stool(R, 9.65, 6.15);
    plant(R, 0.85, 8.2, 1.0, { pot: "potPink", kind: "leafy", lines: ["A potted plant from somewhere far away."] });
    doormat(R, HOUSE_DOOR[0], HOUSE_DOOR[1], { to: "town", mat: "matHome" });
    people(R, F, (x, z) => [HX(x), HZ(z)], { at: { mr_pokemons_house_object_event: { skip: true }, mr_pokemons_house_mr_pokemon: { x: 4.6, z: 7.3, face: "e" } } });
    R.spawn = { x: 4.0, z: D - 1.5, yaw: FACE.n };
    R.item(F.name, "Crystal's MR. POKéMON's house, a step a block and a half.");
    return R;
  };

  // ================= The VIOLET GYM (Crystal's, a step a block and a half) =================
  B.violet_gym = function () {
    const id = "violet_gym", F = J[id], S = 1.5, W = F.W * S, D = F.D * S;
    const R = new Room(id, { name: F.name, floor: F.floor, paper: "jvgWall", W, D, H: 6 });
    const G = R.geo;
    R.balls = [];
    R._floors = [[0, 0, W, D]];
    const at = (x, z) => x < 0 || z < 0 || x >= F.W || z >= F.D ? "w" : F.rows[z][x];
    // FALKNER's GYM: a high timber hall, its walkways out over a deep drop (the dark of Crystal's), fans in the floor
    // at the top and in the corners at the bottom blowing up the drop, two statues at the front.
    const FAN = new Set(["2,2", "3,2", "6,2", "7,2", "0,12", "1,12", "8,12", "9,12", "0,14", "1,14", "8,14", "9,14"]);
    const STAT = new Set(["3,12", "3,13", "6,12", "6,13"]);
    const walk = (x, z) => ".X".includes(at(x, z)) || STAT.has(x + "," + z);
    // The back wall (Crystal's row 0), panelled, sky through high windows.
    G.box(0, 0, -0.3, W, 6, 0, { s: "jvgWall", all: null });
    for (let x = 1.5; x < W - 1; x += 3) G.box(x, 3.6, -0.02, x + 1.6, 5.2, 0, { s: "jvgSky", all: null });
    R.solid(-5, -5, W + 5, S);
    G.box(0, -0.35, S - 0.02, W, 0, S, { all: "jvgEdge" });
    for (let z = 1; z < F.D; z++) for (let x = 0; x < F.W; x++) {
      const k = x + "," + z, x0 = x * S, z0 = z * S, x1 = x0 + S, z1 = z0 + S;
      if (FAN.has(k)) {
        // A fan set in the floor, its grille level with the boards.
        G.box(x0, -0.35, z0, x1, 0, z1, { top: "jvgFan", all: "steel", bottom: null });
        R.solid(x0, z0, x1, z1);
        continue;
      }
      if (walk(x, z)) { G.box(x0, -0.35, z0, x1, 0, z1, { top: "jvgBoards", all: "jvgEdge", bottom: null }); continue; }
      // The drop: deep and dark below, the walkways' edges down into it.
      G.box(x0, -4.0, z0, x1, -3.9, z1, { top: "jvgDeep", all: null });
      R.solid(x0, z0, x1, z1);
      for (const [dx, dz, side] of [[0, -1, "n"], [0, 1, "s"], [-1, 0, "w"], [1, 0, "e"]]) {
        if (!walk(x + dx, z + dz) && !FAN.has((x + dx) + "," + (z + dz))) continue;
        // The walkway's side, down into the drop, and a rail along its edge.
        if (side === "n") { G.box(x0, -3.9, z0, x1, -0.35, z0 + 0.12, { all: "jvgEdge" }); G.box(x0, 0, z0 + 0.02, x1, 0.95, z0 + 0.1, { all: "jvgRail", top: "jvgRail" }); }
        if (side === "s") { G.box(x0, -3.9, z1 - 0.12, x1, -0.35, z1, { all: "jvgEdge" }); G.box(x0, 0, z1 - 0.1, x1, 0.95, z1 - 0.02, { all: "jvgRail" }); }
        if (side === "w") { G.box(x0, -3.9, z0, x0 + 0.12, -0.35, z1, { all: "jvgEdge" }); G.box(x0 + 0.02, 0, z0, x0 + 0.1, 0.95, z1, { all: "jvgRail" }); }
        if (side === "e") { G.box(x1 - 0.12, -3.9, z0, x1, -0.35, z1, { all: "jvgEdge" }); G.box(x1 - 0.1, 0, z0, x1 - 0.02, 0.95, z1, { all: "jvgRail" }); }
      }
    }
    // The side walls, panelled, all the way down.
    G.box(-0.3, -4, 0, 0, 6, D, { e: "jvgWall", all: null }); G.box(W, -4, 0, W + 0.3, 6, D, { w: "jvgWall", all: null });
    R.solid(-5, -5, 0, D + 5); R.solid(W, -5, W + 5, D + 5);
    R.item("Walkways", "Honey boards out over a deep drop, rails along their edges: Crystal's VIOLET GYM, a step a block and a half.");
    R.item("Fans", "Grilles in the floor at the top and in the corners: the wind up the drop that FALKNER's birds ride.");
    // The statues (Crystal's two, at the front).
    const lines = F.signs.find(s => /Statue/.test(s.kind)).lines;
    for (const x of [3, 6]) gymStatue(R, (x + 0.5) * S, 13 * S, lines);
    // The way out: Crystal's mats at the front (its x 4 and 5).
    doormat(R, 4 * S, 6 * S, { to: "town", mat: "matHome" });
    R.solid(-5, D, W + 5, D + 5);
    people(R, F, (x, z) => [(x + 0.5) * S, (z + 0.5) * S], { at: { violet_gym_leader: { x: 5.0 * S + 0.75, z: 1.6 * S, face: "s" } } });
    R.spawn = { x: 5 * S, z: D - 1.4, yaw: FACE.n };
    R.item(F.name, "Crystal's VIOLET GYM, in HeartGold's timber and sky.");
    return R;
  };

  // ================= Batch 2 (0.81): the RUINS' RESEARCH CENTER, AZALEA, the DAY-CARE, GOLDENROD =================
  reg("jGrassFloor", 16, 16, (P, r) => { fill(P, r, "#7FBF55", 0.05); for (let i = 0; i < 10; i++) P.set((i * 7) % 16, (i * 5) % 16, hx("#9AD46E")); });
  // ((0.90) Its flowers were on two slanting lines, so a row of planters read as green stripes: leaves and blossoms scattered now.)
  reg("jFlowerBed", 32, 32, (P, r) => {
    fill(P, r, "#4E8F3A", 0.07);
    for (let i = 0; i < 70; i++) P.rect((r() * 32) | 0, (r() * 32) | 0, 1 + (r() * 2 | 0), 1, hx(r() < 0.5 ? "#3E7A2E" : "#6CB04E"));
    const cols = ["#E2484A", "#F7E06A", "#F4F4F4", "#E86AA8", "#B78AF0"];
    for (let gz = 0; gz < 4; gz++) for (let gx = 0; gx < 4; gx++) {
      if (r() < 0.12) continue;
      const x = gx * 8 + 2 + (r() * 4 | 0), y = gz * 8 + 2 + (r() * 4 | 0), c = hx(cols[(r() * cols.length) | 0]);
      P.rect(x - 1, y, 3, 1, c); P.rect(x, y - 1, 1, 3, c); P.set(x, y, hx(c[0] > 240 && c[2] < 140 ? "#D88A2A" : "#F7D44A"));
    }
  }, { per: 2 });
  reg("jPlanter", 16, 16, (P, r) => { fill(P, r, "#8A5A34", 0.03); P.rect(0, 0, 16, 2, hx("#B07A48")); P.rect(0, 14, 16, 2, hx("#5E3A20")); for (const x of [0, 8]) P.rect(x, 2, 1, 12, hx("#6E4628")); });
  reg("jPinkTile", 32, 32, (P, r) => { for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) { const d = (Math.abs((x % 16) - 8) + Math.abs((y % 16) - 8)) < 6; P.set(x, y, shadec(hx(d ? "#F6C6D2" : "#FBE3EA"), (r() - 0.5) * 0.02)); } }, { per: 2 });
  reg("jWallGreen", 16, 16, (P, r) => { fill(P, r, "#CFE6B6", 0.012); P.rect(0, 15, 16, 1, hx("#A9C98E")); });
  reg("jWallPink", 16, 16, (P, r) => { fill(P, r, "#F6DCE4", 0.012); P.rect(0, 15, 16, 1, hx("#E2B6C4")); });
  reg("jBand", 16, 16, (P, r) => { fill(P, r, "#6E4A30", 0.02); P.rect(0, 0, 16, 2, hx("#8E6A48")); });
  reg("jGcFloor", 32, 32, (P, r) => { for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) P.set(x, y, shadec(hx(((x >> 3) + (y >> 3)) % 2 ? "#E8E0D0" : "#C9BEAC"), (r() - 0.5) * 0.02)); }, { per: 2 });
  reg("jGcWall", 16, 16, (P, r) => { fill(P, r, "#3E2E5A", 0.02); for (let i = 0; i < 10; i++) P.set((i * 5) % 16, (i * 3) % 16, hx("#F7E06A")); });
  reg("jSlots", 16, 32, (P, r) => {
    fill(P, r, "#E2484A", 0.02); P.rect(0, 0, 16, 3, hx("#F7E06A"));
    P.rect(2, 5, 12, 8, hx("#F4F4F4")); for (const x of [3, 7, 11]) { P.rect(x, 6, 3, 6, hx("#FFFFFF")); P.rect(x, 8, 3, 2, hx(["#E2484A", "#3F6FD0", "#F7E06A"][(x / 4) | 0])); }
    P.rect(2, 16, 12, 3, hx("#2A2A2A")); for (const x of [4, 8, 12]) P.rect(x - 1, 17, 2, 1, hx("#F7E06A")); P.rect(0, 22, 16, 10, hx("#B83234"));
  }, { fit: true, glow: 0.4 });
  reg("jCardFlip", 16, 32, (P, r) => {
    fill(P, r, "#3F6FD0", 0.02); P.rect(0, 0, 16, 3, hx("#F7E06A"));
    P.rect(2, 5, 12, 9, hx("#1E3A70")); for (const [x, y] of [[3, 6], [8, 6], [3, 10], [8, 10]]) P.rect(x, y, 4, 3, hx("#F4F4F4"));
    P.rect(0, 22, 16, 10, hx("#2E5AB0"));
  }, { fit: true, glow: 0.35 });
  reg("jGcCabinet", 16, 32, (P, r) => { fill(P, r, "#F2A6C8", 0.02); P.rect(2, 4, 12, 9, hx("#2A2A40")); P.rect(3, 5, 10, 7, hx("#6FD0F0")); P.rect(0, 20, 16, 12, hx("#D27AA0")); }, { fit: true, glow: 0.3 });
  reg("jLabFloor", 32, 32, (P, r) => { for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) P.set(x, y, shadec(hx(((x >> 3) + (y >> 3)) % 2 ? "#BFD6F2" : "#F2EAD6"), (r() - 0.5) * 0.02)); }, { per: 2 });
  reg("jMachine", 16, 32, (P, r) => {
    fill(P, r, "#6E7884", 0.02); P.rect(1, 2, 14, 10, hx("#1E2A38")); P.rect(2, 3, 12, 8, hx("#3E9C7A"));
    for (let y = 4; y < 10; y += 2) P.rect(3, y, 2 + ((y * 3) % 7), 1, hx("#9AF2C8"));
    for (let y = 15; y < 30; y += 3) for (let x = 2; x < 14; x += 4) P.rect(x, y, 2, 1, hx(((x + y) % 3) ? "#4A525E" : "#F2C230"));
  }, { fit: true, glow: 0.3 });
  reg("jUnownPrint", 32, 16, (P, r) => { fill(P, r, "#F6F4EE", 0.01); for (let i = 0; i < 8; i++) { const x = 2 + i * 4; P.rect(x, 5, 2, 6, hx("#2A2A2A")); P.set(x + 1, 4, hx("#2A2A2A")); P.set(x + 2, 7 + (i % 3), hx("#2A2A2A")); } }, { fit: true });
  reg("jBikeFloor", 32, 32, (P, r) => { for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) P.set(x, y, shadec(hx(((x >> 3) + (y >> 3)) % 2 ? "#B8B8BC" : "#A0A0A6"), (r() - 0.5) * 0.02)); }, { per: 2 });
  reg("jBikeWall", 16, 16, (P, r) => { fill(P, r, "#EDEFF2", 0.01); P.rect(0, 11, 16, 2, hx("#5AA0E0")); });
  reg("jCharcoal", 16, 16, (P, r) => { fill(P, r, "#3A3430", 0.06); for (let i = 0; i < 10; i++) P.set((i * 7) % 16, (i * 3) % 16, hx("#5A524C")); P.rect(0, 0, 16, 2, hx("#C8A878")); });
  reg("jSacks", 16, 16, (P, r) => { fill(P, r, "#C8A878", 0.04); P.rect(0, 0, 16, 3, hx("#3A3430")); P.rect(7, 0, 2, 16, hx("#A88A5C")); });
  reg("jApricornParts", 16, 16, (P, r) => { fill(P, r, "#B98552", 0.03); for (const [x, y, c] of [[2, 3, "#E2484A"], [8, 2, "#F2C230"], [12, 7, "#5DBB63"], [4, 10, "#4C8FD6"], [10, 12, "#F4F4F4"]]) { P.rect(x, y, 3, 3, hx(c)); P.set(x, y + 1, hx("#2A2A2A")); } P.rect(0, 0, 16, 1, hx("#D9A86A")); });
  reg("jCelebi", 16, 16, (P, r) => fill(P, r, "#9AB880", 0.04));

  /** A GYM step for step on Crystal's (a step a block and a half): walls of planters and flower beds where Crystal has
   *  them, low enough to see over; its statues; its leader and trainers. o: floor, wall (the hall's), tree (cells). */
  function planterGym(id, o) {
    const F = J[id], S = 1.5, W = F.W * S, D = F.D * S;
    const R = new Room(id, { name: F.name, floor: F.floor, paper: o.wall, W, D, H: 5 });
    const G = R.geo;
    R.balls = [];
    R._floors = [[0, 0, W, D]];
    const at = (x, z) => x < 0 || z < 0 || x >= F.W || z >= F.D ? "w" : F.rows[z][x];
    const STAT = new Set();
    for (const s of F.signs) if (/Statue/.test(s.kind)) { STAT.add(s.x + "," + s.z); if (at(s.x, s.z - 1) === "w") STAT.add(s.x + "," + (s.z - 1)); }
    const TREE = new Set(o.tree || []);
    G.box(0, 0, -0.3, W, 5, 0, { s: o.wall, all: null }); band(R, 1.1, "jBand", 0.12);
    G.box(-0.3, 0, 0, 0, 5, D, { e: o.wall, all: null }); G.box(W, 0, 0, W + 0.3, 5, D, { w: o.wall, all: null });
    R.solid(-5, -5, W + 5, 0); R.solid(-5, -5, 0, D + 5); R.solid(W, -5, W + 5, D + 5); R.solid(-5, D, W + 5, D + 5);
    for (let z = 0; z < F.D; z++) for (let x = 0; x < F.W; x++) {
      const x0 = x * S, z0 = z * S, x1 = x0 + S, z1 = z0 + S, k = x + "," + z;
      G.box(x0, -0.35, z0, x1, 0, z1, { top: o.floor, all: "cap", bottom: null });
      if (".X".includes(at(x, z)) || STAT.has(k)) continue;
      if (TREE.has(k)) continue;
      // A planter: a wooden box, flowers in it.
      G.box(x0 + 0.04, 0, z0 + 0.04, x1 - 0.04, 0.8, z1 - 0.04, { all: "jPlanter", top: "jFlowerBed" });
      R.solid(x0, z0, x1, z1);
    }
    if (TREE.size) {
      // The tree in the middle (Azalea's): a great trunk, its leaves spread over the planters round it.
      const cs = [...TREE].map(k => k.split(",").map(Number)), xs = cs.map(c => c[0]), zs = cs.map(c => c[1]);
      const cx = (Math.min(...xs) + Math.max(...xs) + 1) / 2 * S, cz = (Math.min(...zs) + Math.max(...zs) + 1) / 2 * S;
      G.box(cx - 0.45, 0, cz - 0.45, cx + 0.45, 2.6, cz + 0.45, "bark");
      leafyBall(G, cx, 2.4, cz, 2.0, 1.6, "leaf", "leafSolid");
      R.solid(cx - 1.4, cz - 0.8, cx + 1.4, cz + 0.8);
      R.act([cx - 1.8, cz - 1.2, cx + 1.8, cz + 1.2], { label: "Look", lines: ["A big old tree, right in the middle of the GYM. Bug POKéMON love it."] });
      R.item("The tree", "A big tree in the middle of the GYM, its leaves over the planters.");
    }
    R.item("Planters", "Wooden planters full of flowers where Crystal's GYM has its walls: low enough to see over.");
    const lines = (F.signs.find(s => /Statue/.test(s.kind)) || { lines: [] }).lines;
    const sx = [...new Set(F.signs.filter(s => /Statue/.test(s.kind)).map(s => s.x + "," + s.z))].map(k => k.split(",").map(Number));
    for (const [x, z] of sx) gymStatue(R, (x + 0.5) * S, z * S + 0.2, lines);
    const ex = F.warps.filter(w => w.side === "s").map(w => w.x);
    doormat(R, Math.min(...ex) * S, (Math.max(...ex) + 1) * S, { to: "town", mat: "matHome" });
    people(R, F, (x, z) => [(x + 0.5) * S, (z + 0.5) * S], { at: o.at || {} });
    R.spawn = { x: (Math.min(...ex) + Math.max(...ex) + 1) / 2 * S, z: D - 1.4, yaw: FACE.n };
    R.item(F.name, "Crystal's " + F.name.toUpperCase() + ", a step a block and a half.");
    return R;
  }
  B.azalea_gym = () => planterGym("azalea_gym", { floor: "jGrassFloor", wall: "jWallGreen", tree: ["4,6", "5,6"] });
  B.goldenrod_gym = () => planterGym("goldenrod_gym", { floor: "jPinkTile", wall: "jWallPink" });

  // ----- The houses of these places, as Crystal's houses -----
  B.charcoal_kiln = () => jHouse("charcoal_kiln", {
    paper: "nbPlaster", wain: "nbCedar", floor: "jBoardsGrey", rug: "nbIndigo", picture: "jPicMountain", pictureLines: ["ILEX FOREST in the rain."],
    window: ["Outside: AZALEA TOWN, and the smoke from the kiln."], books: ["POKéMON magazines... and a ledger of CHARCOAL sold."], mirror: true,
    kitchen: ["The hob's cold. Everything's cooked in the kiln out back."],
    at: { charcoal_kiln_boss: { name: "Charcoal Man" }, charcoal_kiln_apprentice: { name: "Apprentice" } },
    extra: (R, mx) => {
      for (const [x, z] of [[1.0, 7.6], [1.0, 6.4], [2.2, 7.6]]) { R.geo.box(mx(x - 0.45, 0.9), 0, z - 0.45, mx(x - 0.45, 0.9) + 0.9, 0.8, z + 0.45, { all: "jSacks", top: "jCharcoal" }); R.solid(mx(x - 0.45, 0.9), z - 0.45, mx(x - 0.45, 0.9) + 0.9, z + 0.45); }
      R.act([mx(0.2, 2.8), 5.6, mx(0.2, 2.8) + 2.8, 8.4], { label: "Look", lines: ["Sacks of CHARCOAL, ready for market."] });
      R.item("Charcoal sacks", "Sacks of the kiln's CHARCOAL by the wall.");
    },
  });
  B.route34_day_care = () => jHouse("route34_day_care", {
    paper: "jPlasterSand", wain: "jWainSage", floor: "nbBoards", rug: "nbSage", picture: "jPicFlowers", pictureLines: ["POKéMON playing in a field."],
    window: ["Outside: the DAY-CARE's yard, POKéMON running about in it."], books: ["Books on raising POKéMON. One is about EGGS."],
    at: { route34_day_care_man__inside: { name: "Day-Care Man", lines: ["I'm the DAY-CARE MAN. Want me to raise one of your POKéMON?"] }, route34_day_care_lady: { name: "Day-Care Lady" } },
  });
  B.goldenrod_name_rater = () => jHouse("goldenrod_name_rater", {
    paper: "jPlasterSky", wain: "jWainSea", floor: "jBoardsPine", rug: "nbIndigo", picture: "jPicFlowers", pictureLines: ["A certificate: 'For Services to Naming'."],
    window: ["Outside: GOLDENROD CITY's busy streets."], books: ["Dictionaries of names. Hundreds of them."],
    at: { goldenrod_name_rater_p0: { name: "Name Rater", skin: "name_rater", lines: ["Hello, hello! I'm the NAME RATER.", "I rate the names of POKéMON. Would you like me to rate names?"] } },
  });
  B.goldenrod_happiness_rater = () => jHouse("goldenrod_happiness_rater", {
    paper: "jPlasterRose", wain: "jWainRose", floor: "nbBoardsLight", rug: "nbSage", picture: "jPicFlowers", pictureLines: ["A POKéMON and its trainer, smiling."],
    window: ["Outside: GOLDENROD CITY, and the RADIO TOWER over the roofs."], mirror: true,
  });
  B.bills_familys_house = () => jHouse("bills_familys_house", {
    paper: "nbPlasterPeach", wain: "nbCedar", floor: "nbBoards", rug: "nbIndigo", picture: "jPicSea", pictureLines: ["The SEA COTTAGE in KANTO, where BILL lived before."],
    window: ["Outside: GOLDENROD CITY."], books: ["Books on PC storage systems. BILL's name is on the spine of one."],
    at: { bills_familys_house_bill: { lines: ["Hi, {player}! Do us a favor and take this EEVEE.", "It came over when I was adjusting the TIME CAPSULE.", "Someone has to take care of it, but I don't like being outside.", "Can I count on you to play with it, {player}?"] } },
  });

  // ================= The RUINS' RESEARCH CENTER (Crystal's: its machines, its printer, the desk) =================
  B.ruins_research_center = function () {
    const id = "ruins_research_center", F = J[id], W = 12, D = 11;
    const R = new Room(id, { name: F.name, floor: F.floor, paper: "jPlasterSky", W, D });
    const G = R.geo;
    R.balls = [];
    shell(R, { paper: "jPlasterSky", floor: "jLabFloor", door: HOUSE_DOOR, entry: true, entryFloor: "nbGenkan", skirt: "steel", ledge: "steel", rail: false });
    band(R, 1.0, "steel", 0.1);
    // Along the back: four machines (Crystal's (0..3, 1)), the printer with its UNOWN print-out (its (7, 1)).
    for (let i = 0; i < 4; i++) G.box(0.15 + i * 1.45, 0, 0, 1.5 + i * 1.45, 2.2, 0.9, { all: "steel", s: "jMachine", top: "greyPlastic", n: null });
    R.solid(0.15, 0, 5.95, 0.9);
    R.act([0, 0, 6.1, 1.6], { label: "Look", lines: ["Machines reading the patterns from the ruins' walls. Their screens scroll with strange letters."] });
    R.item("Machines", "Four machines along the back wall, screens scrolling.");
    G.box(10.2, 0, 0.1, 11.8, 1.0, 1.0, { all: "greyPlastic", top: "lab" }); G.box(10.4, 1.0, 0.3, 11.6, 1.35, 0.9, { all: "greyPlastic", s: "drawersDark" });
    G.box(10.5, 1.35, 0.4, 11.5, 1.37, 0.85, { top: "jUnownPrint", all: null }); R.solid(10.2, 0.1, 11.8, 1.0);
    const pr = F.signs.find(s => s.kind === "Printer");
    R.act([9.8, 0, 12, 1.6], { label: "Look", lines: pr ? pr.lines : ["The printer."] });
    framed(R, 7.0, 1.4, 2.4, 1.2, "jUnownPrint", "n", { frameMat: "steel", act: { label: "Look", lines: ["A print-out of the UNOWN, pinned to the wall."] } });
    // The long desk across the middle with its computer (Crystal's (2..7, 4)), the bookshelves at the right (its (6..7, 5)).
    table(R, 3.2, 4.2, 11.8, 5.4, { top: "lab", side: "steel", leg: "steel", h: 0.85, name: "Desk", note: "A long desk across the room." });
    G.box(4.6, 0.85, 4.4, 5.6, 1.45, 4.6, { all: "greyPlastic", s: "labPC" }); G.box(4.75, 0.85, 4.7, 5.45, 0.88, 5.1, "greyPlastic");
    R.act([3.8, 3.6, 6.4, 6.0], { label: "Look", lines: ["The computer: \"Mystery of the RUINS OF ALPH. Notes on the UNOWN.\""] });
    for (const [x, z] of [[7.6, 4.8], [9.4, 4.8]]) G.box(x - 0.3, 0.85, z - 0.25, x + 0.3, 0.95, z + 0.25, { all: "linen", top: "bookOpen" });
    bookshelf(R, W, 6.4, "w", 2.0, 2.2, { wood: "steel", name: "Bookshelves", note: "Academic books on the ruins.", lines: ["There are many academic books.", "Ancient Ruins... Mysteries of the Ancients..."] });
    plant(R, 0.85, 8.2, 1.0, { pot: "potWhite", kind: "leafy", lines: ["A plant by the door."] });
    doormat(R, HOUSE_DOOR[0], HOUSE_DOOR[1], { to: "ruins_of_alph", spawn: { x: 77.0, z: 96.1, yaw: FACE.s }, mat: "matHome" });
    people(R, F, (x, z) => [HX(x), HZ(z)], {});
    R.spawn = { x: 4.0, z: D - 1.5, yaw: FACE.n };
    R.item(F.name, "Crystal's RESEARCH CENTER, a step a block and a half; in and out through the RUINS OF ALPH.");
    return R;
  };

  // ================= KURT's house (Crystal's, sixteen steps wide: his workbench, the CELEBI statue) =================
  B.kurts_house = function () {
    const id = "kurts_house", F = J[id], W = 24, D = 11;
    const R = new Room(id, { name: F.name, floor: F.floor, paper: "nbPlaster", W, D });
    const G = R.geo;
    R.balls = [];
    const DOOR = [5, 7];
    shell(R, { paper: "nbPlaster", floor: "nbTatami", door: DOOR, entry: true, entryFloor: "nbGenkan", skirt: "nbBeam", ledge: "nbBeam", rail: false });
    H74.wainscot(R, "nbCedar", "nbBeam");
    H74.posts(R, { n: [0.09, 6.0, 12.0, 18.0, 23.91], w: [3.0, 6.0], e: [3.0, 6.0] }, "nbBeam");
    for (let i = 0; i < 12; i++) for (const e of [i * 2, i * 2 + 1.92]) G.box(e, 0, 1.6, e + 0.08, 0.012, 7.2, { top: "nbTatamiEdge", all: null });
    G.box(0, -0.001, 7.4, W, 0.006, 9.0, { top: "nbGenkan", all: null }); G.box(0, 0, 7.25, W, 0.14, 7.45, { all: "nbBeam", top: "honey" });
    // The counter in the corner on the left (Crystal's L at its (0..1, 1..2)), APRICORNS waiting on it.
    G.box(0, 0, 0, 3.0, 0.95, 1.2, { all: "nbCedar", s: "nbCab", top: "jApricornParts", n: null }); G.box(0, 0, 1.2, 1.3, 0.95, 3.4, { all: "nbCedar", e: "nbCab", top: "jApricornParts", w: null });
    R.solid(0, 0, 3.0, 1.2); R.solid(0, 1.2, 1.3, 3.4);
    R.act([0, 0, 3.4, 3.8], { label: "Look", lines: ["APRICORNS waiting to be made into BALLS: red, blue, yellow, green..."] });
    // Along the back: bookshelves, the CELEBI statue, the radio; KURT's photo of a young PROF. OAK.
    bookshelf(R, 3.15, 0, "s", 2.8, 2.2, { wood: "nbBeam", name: "Bookshelves", note: "Old books on BALL-making.", lines: ["It's full of difficult books."] });
    const cx = 6.75;
    G.box(cx - 0.55, 0, 0.1, cx + 0.55, 0.6, 1.0, { all: "nbBeam", top: "honey" });
    G.box(cx - 0.3, 0.6, 0.35, cx + 0.3, 1.4, 0.8, "jCelebi"); G.box(cx - 0.42, 1.0, 0.45, cx - 0.3, 1.3, 0.7, "jCelebi"); G.box(cx + 0.3, 1.0, 0.45, cx + 0.42, 1.3, 0.7, "jCelebi");
    G.box(cx - 0.22, 1.4, 0.42, cx + 0.22, 1.7, 0.75, "jCelebi");
    R.solid(cx - 0.55, 0.1, cx + 0.55, 1.0);
    R.act([cx - 0.9, 0, cx + 0.9, 1.6], { label: "Look", lines: ["It's a statue of the forest's protector."] });
    R.item("The statue", "A small green statue of the forest's protector, on a stand.");
    bookshelf(R, 7.6, 0, "s", 1.4, 2.2, { wood: "nbBeam", lines: ["It's full of difficult books."] });
    G.box(9.15, 0, 0, 10.4, 1.0, 0.7, { all: "nbBeam", s: "nbCab", top: "honey", n: null }); R.solid(9.15, 0, 10.4, 0.7);
    G.box(9.35, 1.0, 0.15, 10.2, 1.42, 0.55, { all: "greyPlastic", s: "drawersDark" });
    R.act([9.0, 0, 10.6, 1.2], { label: "Listen", lines: ["It's the radio. POKéMON TALK is on."] });
    framed(R, 12.4, 1.5, 1.8, 1.1, "photos", "n", { frameMat: "nbBeam", act: { label: "Look", lines: ["...A young PROF. OAK?"] } });
    // KURT's workbench along the right (Crystal's (10..15, 1..2) and its arm down at (12, 3..4)): the tools, BALLS half made.
    G.box(15.0, 0, 0, W, 0.95, 1.4, { all: "nbCedar", s: "nbCab", top: "jApricornParts", n: null }); R.solid(15.0, 0, W, 1.4);
    G.box(18.0, 0, 1.4, 19.3, 0.95, 6.0, { all: "nbCedar", e: "nbCab", w: "nbCab", top: "jApricornParts" }); R.solid(18.0, 1.4, 19.3, 6.0);
    for (const [x, z] of [[16.0, 0.6], [17.2, 0.5], [21.0, 0.6], [18.6, 3.0], [18.6, 4.6]]) roundBall(G, x, 0.95, z, 0.28);
    G.box(22.2, 0.95, 0.3, 23.4, 1.1, 1.0, "steel"); G.box(22.5, 1.1, 0.5, 22.7, 1.6, 0.7, "steel");
    R.act([14.8, 0, W, 2.0], { label: "Look", lines: ["KURT's workbench: his tools, and BALLS half made from APRICORNS."] });
    R.act([17.6, 1.2, 19.7, 6.4], { label: "Look", lines: ["Half-made BALLS, in every colour of APRICORN."] });
    R.item("Workbench", "KURT's workbench, along the right and down its arm: tools, APRICORNS and half-made BALLS.");
    // The low table in the middle (Crystal's (7..8, 3..4)) and the cushions round it.
    table(R, 10.4, 3.6, 13.6, 5.6, { top: "honey", side: "nbBeam", leg: "nbBeam", h: 0.42, name: "Low table", note: "A low table, a pot of tea on it." });
    G.box(11.8, 0.42, 4.4, 12.2, 0.7, 4.8, { all: "potWhite", top: "greyPlastic" });
    for (const [x, z, m] of [[9.4, 4.6, "nbZabuton"], [14.6, 4.6, "nbZabutonRed"], [6.4, 3.4, "nbZabuton"], [7.9, 4.6, "nbZabutonRed"]]) pouf(R, x, z, 0.78, 0, 0.16, m);
    doormat(R, DOOR[0], DOOR[1], { to: "town", mat: "matHome" });
    people(R, F, (x, z) => [HX(x), 1.0 + (z - 1) * 1.15], { at: { kurts_house_kurts_granddaughter1: { name: "Granddaughter" }, kurts_house_kurt1: { name: "Kurt", skin: "kurt", lines: ["Hm? Who are you?", "{player}, eh? You want me to make some BALLS?", "Bring me APRICORNS and I'll make them into BALLS for you."] } } });
    R.spawn = { x: 6.0, z: D - 1.5, yaw: FACE.n };
    R.item(F.name, "Crystal's KURT's house, sixteen steps wide, a step a block and a half.");
    return R;
  };

  // ================= GOLDENROD's FLOWER SHOP (Crystal's: flower beds round the walls) =================
  B.goldenrod_flower_shop = function () {
    const id = "goldenrod_flower_shop", F = J[id], W = 12, D = 11;
    const R = new Room(id, { name: F.name, floor: F.floor, paper: "jPlasterSand", W, D });
    const G = R.geo;
    R.balls = [];
    shell(R, { paper: "jPlasterSand", floor: "nbBoardsLight", door: HOUSE_DOOR, entry: true, entryFloor: "nbGenkan", skirt: "jWainSage", ledge: "nbBeam", rail: false });
    H74.wainscot(R, "jWainSage", "nbBeam");
    // The flower beds (Crystal's): along the back, down the left, and in the right-hand corner.
    const bed = (x0, z0, x1, z1) => { G.box(x0, 0, z0, x1, 0.75, z1, { all: "jPlanter", top: "jFlowerBed" }); R.solid(x0, z0, x1, z1); };
    bed(3.0, 0, 6.0, 1.1); bed(9.0, 0, 12.0, 1.1); bed(0, 2.5, 1.2, 7.0); bed(1.2, 5.0, 3.0, 7.0); bed(10.8, 1.1, 12.0, 4.0);
    R.act([0, 0, 12, 1.6], { label: "Look", lines: ["Flowers everywhere: roses, lilies, tulips. It smells lovely in here."] });
    R.act([0, 2.2, 3.4, 7.4], { label: "Look", lines: ["Beds of flowers, freshly watered."] });
    R.item("Flower beds", "Planters of flowers along the back and down the left, as Crystal's FLOWER SHOP has.");
    windowN(R, 6.6, 1.45, 1.8, 1.3, { lines: ["Outside: GOLDENROD CITY's flower beds."] });
    // The counter and its table (Crystal's (4..5, 4)), buckets of cut flowers.
    table(R, 5.4, 4.6, 9.0, 6.0, { top: "honey", side: "nbBeam", leg: "nbBeam", h: 0.9, name: "Counter", note: "The shop's counter, a vase of flowers on it." });
    G.box(6.8, 0.9, 5.0, 7.2, 1.3, 5.4, "potWhite"); G.box(6.6, 1.3, 4.8, 7.4, 1.8, 5.6, "flower");
    for (const x of [9.8, 10.8]) { G.box(x - 0.35, 0, 8.0, x + 0.35, 0.5, 8.7, "steel"); G.box(x - 0.4, 0.5, 7.95, x + 0.4, 0.95, 8.75, "flower"); }
    R.solid(9.4, 7.9, 11.2, 8.8);
    R.act([9.0, 7.4, 11.6, 9.2], { label: "Look", lines: ["Buckets of cut flowers for sale."] });
    plant(R, 11.1, 6.0, 1.0, { pot: "potPink", kind: "fern" });
    doormat(R, HOUSE_DOOR[0], HOUSE_DOOR[1], { to: "town", mat: "matHome" });
    people(R, F, (x, z) => [HX(x), HZ(z)], { at: { goldenrod_flower_shop_flower_shop_teacher: { x: 4.6, z: 5.3, face: "e", name: "Florist",
      lines: ["Have you seen that wiggly tree that's growing on ROUTE 36?", "My little sister got all excited and went to see it...", "I'm worried... Isn't it dangerous?"] },
      goldenrod_flower_shop_flower_shop_floria: { name: "Girl" } } });
    R.spawn = { x: 4.0, z: D - 1.5, yaw: FACE.n };
    R.item(F.name, "Crystal's FLOWER SHOP, a step a block and a half.");
    return R;
  };

  // ================= GOLDENROD's BIKE SHOP (Crystal's: the bikes on the left, the counter on the right) =================
  B.goldenrod_bike_shop = function () {
    const id = "goldenrod_bike_shop", F = J[id], W = 12, D = 11;
    const R = new Room(id, { name: F.name, floor: F.floor, paper: "jBikeWall", W, D });
    const G = R.geo;
    R.balls = [];
    shell(R, { paper: "jBikeWall", floor: "jBikeFloor", door: HOUSE_DOOR, entry: true, skirt: "steel", ledge: "steel", rail: false });
    band(R, 1.0, "steel", 0.1);
    const bike = window.BIKE47;
    for (const [i, z] of [2.4, 4.2, 6.0, 7.8].entries()) bike(R, 1.4, z, ["bikeRed", "ceruleanTrim", "steel", "bikeRed"][i]);
    for (const [i, z] of [3.3, 5.1, 6.9].entries()) bike(R, 3.4, z, ["ceruleanTrim", "bikeRed", "steel"][i]);
    R.act([0.4, 1.6, 4.4, 8.6], { label: "Look", lines: ["It's a shiny new BICYCLE!"] });
    R.item("Bikes", "Seven new BICYCLEs on show along the left.");
    // The counter (Crystal's (6, 1..4) and its foot (6..7, 4)), the till on it.
    G.box(8.4, 0, 1.2, 9.4, 1.0, 5.6, { all: "bikeRed", top: "ugTop" }); G.box(9.4, 0, 4.6, W, 1.0, 5.6, { all: "bikeRed", top: "ugTop" });
    R.solid(8.4, 1.2, 9.4, 5.6); R.solid(9.4, 4.6, W, 5.6);
    till(R, 8.9, 2.6, 1.0, "w");
    framed(R, 4.6, 1.8, 3.2, 1.5, "cyclingPoster", "n", { act: { label: "Read", lines: ["Ride a BICYCLE from GOLDENROD! It's twice as fast as walking."] } });
    plant(R, 0.85, 9.6, 0.9, { pot: "potWhite" }); plant(R, 11.15, 9.6, 0.9, { pot: "potWhite" });
    doormat(R, HOUSE_DOOR[0], HOUSE_DOOR[1], { to: "town", mat: "matGate" });
    people(R, F, (x, z) => [HX(x), HZ(z)], { at: { goldenrod_bike_shop_clerk: { x: 10.4, z: 2.8, face: "w", name: "Clerk", skin: "bike_shop_clerk" } } });
    R.spawn = { x: 4.0, z: D - 1.5, yaw: FACE.n };
    R.item(F.name, "Crystal's BIKE SHOP, a step a block and a half.");
    return R;
  };

  // ================= GOLDENROD's GAME CORNER (Crystal's: rows of slots and card flip, the counters at the top) =================
  B.goldenrod_game_corner = function () {
    const id = "goldenrod_game_corner", F = J[id], S = 1.5, W = F.W * S, D = F.D * S;
    const R = new Room(id, { name: F.name, floor: F.floor, paper: "jGcWall", W, D, H: 4 });
    const G = R.geo;
    R.balls = [];
    R._floors = [[0, 0, W, D]];
    const at = (x, z) => x < 0 || z < 0 || x >= F.W || z >= F.D ? "w" : F.rows[z][x];
    G.box(0, -0.35, 0, W, 0, D, { top: "jGcFloor", all: "cap", bottom: null });
    G.box(0, 0, -0.3, W, 4, 0, { s: "jGcWall", all: null }); G.box(-0.3, 0, 0, 0, 4, D, { e: "jGcWall", all: null }); G.box(W, 0, 0, W + 0.3, 4, D, { w: "jGcWall", all: null });
    R.solid(-5, -5, W + 5, 0); R.solid(-5, -5, 0, D + 5); R.solid(W, -5, W + 5, D + 5); R.solid(-5, D, W + 5, D + 5);
    const MACH = {};
    for (const s of F.signs) if (/Slots|CardFlip/.test(s.kind)) MACH[s.x + "," + s.z] = /CardFlip/.test(s.kind) ? "flip" : "slots";
    for (let z = 0; z < F.D; z++) for (let x = 0; x < F.W; x++) {
      const c = at(x, z), x0 = x * S, z0 = z * S, x1 = x0 + S, z1 = z0 + S, k = x + "," + z;
      if (".X".includes(c)) continue;
      if (z === 0) { R.solid(x0, z0, x1, z1); continue; }
      const m = MACH[k];
      if (m || (c !== "." && x >= 6 && z >= 5 && z <= 11)) {
        // A machine, facing the aisle it's played from (the left of a pair west, the right east).
        const face = (x === 6 || x === 12 || x === 18) ? "w" : "e";
        const mat = m === "flip" ? "jCardFlip" : m === "slots" ? "jSlots" : "jGcCabinet";
        G.box(x0 + 0.1, 0, z0 + 0.08, x1 - 0.1, 2.0, z1 - 0.08, { all: "steel", [face]: mat, top: "greyPlastic" });
        R.solid(x0 + 0.1, z0 + 0.08, x1 - 0.1, z1 - 0.08);
        if (m) {
          const ax = face === "w" ? [x0 - 1.0, x0 + 0.3] : [x1 - 0.3, x1 + 1.0];
          if (m === "slots") R.act([ax[0], z0, ax[1], z1], { label: "Play", use: "slots", lines: ["A slot machine! Want to play?"] });
          else R.act([ax[0], z0, ax[1], z1], { label: "Look", lines: ["A card flip machine.", "A sign on it says it's out of order."] });
        }
        continue;
      }
      if (c === "k") {
        // The counters (the COIN vendor's on the left, the prizes on the right).
        G.box(x0, 0, z0 + 0.3, x1, 1.0, z1 - 0.1, { all: "jGcCabinet", top: "lab" }); R.solid(x0, z0 + 0.3, x1, z1 - 0.1);
        continue;
      }
      if (x === 0 && z >= 6) { plant(R, x0 + 0.75, z0 + 0.75, 1.0, { pot: "potWhite", kind: "leafy" }); continue; }
      // At the back: game cabinets and the prize displays.
      G.box(x0 + 0.08, 0, z0 + 0.05, x1 - 0.08, 2.2, z1 - 0.1, { all: "steel", s: "jGcCabinet", top: "greyPlastic" }); R.solid(x0, z0, x1, z1);
    }
    R.act([0, 3.0, 12, 6.0], { label: "Look", lines: ["The COIN counter. You need a COIN CASE to buy COINS."] });
    R.act([21, 3.0, W, 6.0], { label: "Look", lines: ["The prize counter: TMs and POKéMON, for COINS."] });
    R.item("Machines", "Rows of slot machines and card flip machines, Crystal's: play the slots (with a COIN CASE).");
    const ex = F.warps.filter(w => w.side === "s").map(w => w.x);
    doormat(R, Math.min(...ex) * S, (Math.max(...ex) + 1) * S, { to: "town", mat: "matGate" });
    people(R, F, (x, z) => [(x + 0.5) * S, (z + 0.5) * S], { at: {
      goldenrod_game_corner_coin_vendor: { name: "Clerk", skin: "game_corner_clerk", lines: ["Welcome to the GAME CORNER!", "Do you need game COINS? You need a COIN CASE to hold them."] },
      goldenrod_game_corner_t_m_vendor: { name: "Clerk", skin: "game_corner_clerk" }, goldenrod_game_corner_prize_mon_vendor: { name: "Clerk", skin: "game_corner_clerk" },
      goldenrod_game_corner_move_tutor_inside: { skip: true } } });
    R.spawn = { x: (Math.min(...ex) + Math.max(...ex) + 1) / 2 * S, z: D - 1.4, yaw: FACE.n };
    R.item(F.name, "Crystal's GAME CORNER, a step a block and a half.");
    return R;
  };
  // (0.82: for the next batches' rooms, rooms82.js.)
  window.J80H = { people, signs, jHouse, jTrad, HX, HZ, HOUSE_DOOR };
})();
