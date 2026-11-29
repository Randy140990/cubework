// ---------- 0.87.0 (John's 28 Nov 17:24, batch 8): BLACKTHORN CITY ----------
// CLAIR's GYM: 1F's platforms over lava (CLAIR between two stone dragons at the top), with three gaps in the lava you
// can't cross till a boulder fills them; 2F's grey blocks and STRENGTH boulders, and the three holes they fall through
// into those gaps (in the game Boulders.java's). The house that talks of dragons (its DRATINI), EMY's house (her
// DODRIO for a DRAGONAIR), the MOVE DELETER's. Each step for step on Crystal's (a step a block and a half), from
// Crystal's own steps; the houses Crystal's house layout.
(function () {
  const J = J80, X = window.J80H, U = window.J84, S = 1.5, B = BUILD;
  const reg = (k, w, h, draw, m) => { TEXDEF[k] = [w, h, draw]; MATDEF[k] = Object.assign({ tex: k, per: 1 }, m || {}); };
  const fill = (P, r, c, k) => { for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) P.set(x, y, shadec(hx(c), (r() - 0.5) * k)); };
  const WALK = new Set([".", "X", "u", "p", "P"]);
  // (Drawn only in the Viewer, not built into the room: what the game puts there itself, the boulders.)
  const viewing = () => typeof window.__room !== "function";
  const statues = F => new Set(F.signs.filter(s => /Statue/.test(s.kind)).map(s => s.x + "," + s.z));
  const statueOf = F => (F.signs.find(s => /Statue/.test(s.kind)) || { lines: [] }).lines;
  // 2F's three holes (Crystal's, its warps down) and 1F's gaps under them, the same steps: a boulder pushed into a hole
  // falls into the gap below and fills it.
  const HOLES = [["blackthorn_gym_2f_hole_1", 8, 3], ["blackthorn_gym_2f_hole_2", 2, 5], ["blackthorn_gym_2f_hole_3", 8, 7]];
  const mid = (x, z) => ({ x: (x + 0.5) * S, z: (z + 0.5) * S });

  // ================= Materials =================
  reg("jbgFloor", 32, 32, (P, r) => {
    fill(P, r, "#6E7CD0", 0.02);
    for (let y = 0; y < 32; y += 8) { P.rect(0, y, 32, 1, hx("#A4B0F0")); for (let x = (y / 8) % 2 * 8; x < 32; x += 16) P.rect(x, y + 1, 1, 7, hx("#A4B0F0")); }
    for (let i = 0; i < 18; i++) P.set((i * 11) % 32, (i * 7 + 3) % 32, hx("#5A66B8"));
  }, { per: 2 });
  reg("jbgWall", 16, 16, (P, r) => {
    fill(P, r, "#3E4AA8", 0.02);
    for (let y = 0; y < 16; y += 4) { P.rect(0, y, 16, 1, hx("#2A3478")); for (let x = (y / 4) % 2 * 4; x < 16; x += 8) P.rect(x, y + 1, 1, 3, hx("#2A3478")); }
    P.rect(0, 0, 16, 1, hx("#6A78D8"));
  });
  reg("jbgEdge", 16, 8, (P, r) => {
    fill(P, r, "#2E3888", 0.02); P.rect(0, 0, 16, 2, hx("#5A68C8"));
    for (let x = 0; x < 16; x += 4) P.rect(x, 2, 1, 6, hx("#20286A"));
  }, { fit: true });
  reg("jbgLava", 32, 32, (P, r) => {
    fill(P, r, "#E2502A", 0.04);
    for (let i = 0; i < 26; i++) { const x = (i * 13) % 30, y = (i * 7) % 30; P.rect(x, y, 2, 1, hx("#F8A040")); P.set(x + 1, y + 1, hx("#B8301A")); }
    for (let i = 0; i < 6; i++) P.disc((i * 11) % 28 + 2, (i * 17) % 28 + 2, 1.2, hx("#FFD870"));
  }, { per: 2, glow: 0.55 });
  reg("jbgBlock", 16, 16, (P, r) => {
    fill(P, r, "#A8AEB8", 0.03);
    P.rect(0, 0, 16, 1, hx("#E2E6EC")); P.rect(0, 0, 1, 16, hx("#D2D6DE")); P.rect(15, 0, 1, 16, hx("#6E747E")); P.rect(0, 15, 16, 1, hx("#5E646E"));
    P.rect(3, 3, 10, 10, hx("#9AA0AA")); P.rect(3, 3, 10, 1, hx("#C4C8D0")); P.rect(3, 12, 10, 1, hx("#7A808A"));
  });
  reg("jbgStone", 16, 16, (P, r) => { fill(P, r, "#8E96A8", 0.06); P.rect(0, 0, 16, 1, hx("#C0C6D4")); for (let i = 0; i < 6; i++) P.rect((i * 5) % 13, 3 + (i * 3) % 11, 3, 1, hx("#6A7284")); });
  reg("jbgEye", 4, 4, (P, r) => fill(P, r, "#F2C230", 0.02), { glow: 0.8 });
  reg("jbgBoulder", 16, 16, (P, r) => {
    fill(P, r, "#8A7E6E", 0.08); P.rect(0, 0, 16, 2, hx("#B0A490"));
    for (let i = 0; i < 7; i++) P.rect((i * 5) % 13, 4 + (i * 3) % 10, 3, 1, hx("#5E5446"));
  });

  // ================= The pieces =================
  /** A stone dragon on a plinth, its head up, facing south (the two either side of CLAIR). */
  const dragon = (R, x0, z0, x1, z1) => {
    const G = R.geo, cx = (x0 + x1) / 2, cz = (z0 + z1) / 2;
    G.box(x0 + 0.12, 0, z0 + 0.12, x1 - 0.12, 0.7, z1 - 0.12, "jbgStone");
    // Its body coiled on the plinth, its neck up, its head and jaw out over the front.
    G.box(cx - 0.5, 0.7, cz - 0.45, cx + 0.5, 1.2, cz + 0.3, "jbgStone");
    G.box(cx - 0.24, 1.2, cz - 0.3, cx + 0.24, 2.1, cz + 0.05, "jbgStone");
    G.box(cx - 0.3, 2.0, cz - 0.25, cx + 0.3, 2.45, cz + 0.4, "jbgStone");
    G.box(cx - 0.2, 2.02, cz + 0.4, cx + 0.2, 2.25, cz + 0.72, "jbgStone");
    for (const dx of [-0.26, 0.18]) {
      G.box(cx + dx, 2.45, cz - 0.22, cx + dx + 0.08, 2.85, cz - 0.12, "jbgStone");
      G.box(cx + dx + (dx < 0 ? 0.04 : 0), 2.28, cz + 0.4, cx + dx + (dx < 0 ? 0.12 : 0.08), 2.36, cz + 0.42, "jbgEye");
    }
    // Folded wings either side of the neck.
    for (const s of [-1, 1]) G.box(cx + s * 0.24 - (s < 0 ? 0.3 : 0), 1.2, cz - 0.35, cx + s * 0.24 + (s > 0 ? 0.3 : 0), 1.75, cz - 0.15, "jbgStone");
    R.solid(x0 + 0.12, z0 + 0.12, x1 - 0.12, z1 - 0.12);
    R.act([x0 - 0.2, z0, x1 + 0.2, z1 + 0.6], { label: "Look", lines: ["A stone dragon, its wings folded, looking down at you."] });
  };
  /** One of 2F's boulders, as it is where it starts (in the game Boulders.java's, pushed with STRENGTH). */
  const boulder = (R, x, z) => {
    const G = R.geo, { x: cx, z: cz } = mid(x, z);
    G.box(cx - 0.68, 0, cz - 0.68, cx + 0.68, 0.9, cz + 0.68, "jbgBoulder");
    G.box(cx - 0.5, 0.9, cz - 0.5, cx + 0.5, 1.3, cz + 0.5, "jbgBoulder");
  };

  // ================= CLAIR's GYM, 1F: platforms over lava =================
  B.blackthorn_gym_1f = function () {
    const F = J.blackthorn_gym_1f, stat = statues(F);
    const gap = new Set(HOLES.map(([, x, z]) => x + "," + z));
    const kindOf = (x, z) => {
      if (x < 0 || z < 0 || x >= F.W || z >= F.D) return "out";
      const c = U.cell(F, x, z);
      return z <= 1 ? "wall" : stat.has(x + "," + z) ? "statue" : WALK.has(c.c) || stat.has(x + "," + (z + 1)) ? "floor" : c.b === 0x30 ? "dragon" : "lava";
    };
    const { R } = U.ugRoom("blackthorn_gym_1f", {
      wall: "jbgWall", H: 4.2,
      kind: (c, x, z) => kindOf(x, z),
      floor: (c, x, z) => kindOf(x, z) === "lava" ? null : "jbgFloor",
      draw: (k, R, x0, z0, x1, z1, x, z) => {
        const G = R.geo;
        if (k === "statue") { gymStatue(R, (x0 + x1) / 2, z0 + 0.7, statueOf(F)); return true; }
        if (k === "dragon") { dragon(R, x0, z0, x1, z1); return true; }
        if (k !== "lava") return false;
        // The lava, half a block down; the platforms' edges round it.
        G.box(x0, -0.9, z0, x1, -0.5, z1, { top: "jbgLava", all: null });
        if (kindOf(x, z - 1) !== "lava") G.box(x0, -0.5, z0, x1, 0, z0 + 0.02, { s: "jbgEdge", all: null });
        if (kindOf(x, z + 1) !== "lava") G.box(x0, -0.5, z1 - 0.02, x1, 0, z1, { n: "jbgEdge", all: null });
        if (kindOf(x - 1, z) !== "lava") G.box(x0, -0.5, z0, x0 + 0.02, 0, z1, { e: "jbgEdge", all: null });
        if (kindOf(x + 1, z) !== "lava") G.box(x1 - 0.02, -0.5, z0, x1, 0, z1, { w: "jbgEdge", all: null });
        // (A gap's kept shut in the game by Boulders.java till a boulder's fallen into it: then you walk over it.)
        if (!gap.has(x + "," + z) || viewing()) R.solid(x0, z0, x1, z1);
        return true;
      },
      at: { blackthorn_gym_1f_leader: { name: "Clair" }, blackthorn_gym_1f_blackthorn_gym_guide: { name: "Gym guide" } },
    });
    R._gaps = HOLES.map(([key, x, z]) => Object.assign({ key }, mid(x, z)));
    R.item("The lava", "CLAIR's GYM: blue platforms over lava, CLAIR between two stone dragons at the top. Three gaps in the lava can't be crossed till a boulder from 2F fills them (in the game: push one down a hole up there).");
    return R;
  };

  // ================= CLAIR's GYM, 2F: grey blocks, boulders, holes =================
  B.blackthorn_gym_2f = function () {
    const F = J.blackthorn_gym_2f;
    const { R } = U.ugRoom("blackthorn_gym_2f", {
      wall: "jbgWall", H: 4.2,
      kind: (c, x, z) => z === 0 ? "wall" : WALK.has(c.c) ? "floor" : "block",
      floor: () => "jbgFloor",
      pitFloor: "jbgLava",
      draw: (k, R, x0, z0, x1, z1) => {
        if (k !== "block") return false;
        R.geo.box(x0 + 0.03, 0, z0 + 0.03, x1 - 0.03, 1.5, z1 - 0.03, { all: "jbgBlock", top: "jbgBlock" });
        R.solid(x0 + 0.03, z0 + 0.03, x1 - 0.03, z1 - 0.03);
        return true;
      },
      at: { blackthorn_gym_2f_blackthorn_gym_boulder: { skip: true } },
    });
    R._holes = HOLES.map(([key, x, z]) => Object.assign({ key }, mid(x, z)));
    // The boulders (Crystal's six) where they start: in the game Boulders.java's.
    if (viewing()) for (const [x, z] of [[8, 2], [2, 3], [6, 16], [3, 3], [6, 1], [8, 14]]) boulder(R, x, z);
    R.item("Boulders", "Six STRENGTH boulders where Crystal has them, among grey blocks. Push one into a hole and it falls through to fill the gap in the lava below it.");
    return R;
  };

  // ================= BLACKTHORN's houses =================
  B.blackthorn_dragon_house = () => X.jHouse("blackthorn_dragon_house", {
    paper: "jPlasterSand", wain: "nbCedar", floor: "nbBoards", rug: "nbIndigo", picture: "jPicMountain", pictureLines: ["A picture of a mountain shrine in the mist."],
    window: ["Outside: BLACKTHORN CITY, the mountains behind it."], mirror: true,
    at: { blackthorn_dragon_house_granny: { name: "Granny" } },
  });
  B.blackthorn_emys_house = () => X.jHouse("blackthorn_emys_house", {
    paper: "jPlasterSea", wain: "jWainSea", floor: "jBoardsPine", rug: "nbSage", picture: "jPicFlowers", pictureLines: ["A picture of flowers."],
    window: ["Outside: BLACKTHORN CITY."], books: ["POKéMON magazines... POKéMON PAL, POKéMON HANDBOOK, POKéMON GRAPH..."],
    at: { blackthorn_emys_house_emy: { name: "Emy" } },
  });
  B.move_deleters_house = () => X.jHouse("move_deleters_house", {
    paper: "jPlasterSand", wain: "nbCedar", floor: "nbBoards", rug: "nbSage", picture: "jPicMountain", pictureLines: ["A picture of mountains."],
    window: ["Outside: BLACKTHORN CITY."], books: ["It's full of difficult books."], mirror: true,
    at: { move_deleters_house_move_deleter: { name: "Move Deleter" } },
  });
})();
