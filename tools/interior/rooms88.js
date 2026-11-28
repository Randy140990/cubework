// ---------- 0.85.0 (John's 28 Nov 17:24, batch 6): OLIVINE CITY and CIANWOOD CITY ----------
// OLIVINE: the CAFé (its counter and its SAILORs), its three houses (the GOOD ROD, the KRABBY trade, the talk of the
// islands), the GLITTER LIGHTHOUSE's six floors (stone, its windows, the holes you drop through, JASMINE and AMPHY at the
// top), JASMINE's GYM (its rocks and its gold carpet). CIANWOOD: CHUCK's GYM (log walls, its STRENGTH boulders: in the
// game they're Boulders.java's), the PHARMACY, KIRK's house, CAMERON's house, the old man's by the sea. Each step for
// step on Crystal's (a step a block and a half), from Crystal's own steps; the houses Crystal's house layout.
(function () {
  const J = J80, X = window.J80H, U = window.J84, S = 1.5, B = BUILD;
  const reg = (k, w, h, draw, m) => { TEXDEF[k] = [w, h, draw]; MATDEF[k] = Object.assign({ tex: k, per: 1 }, m || {}); };
  const fill = (P, r, c, k) => { for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) P.set(x, y, shadec(hx(c), (r() - 0.5) * k)); };
  const WALK = new Set([".", "X", "u", "p", "P"]);
  // (Drawn only in the Viewer, not built into the room: what the game puts there itself, CHUCK's boulders.)
  const viewing = () => typeof window.__room !== "function";

  // ================= Materials =================
  reg("jltWall", 16, 16, (P, r) => {
    fill(P, r, "#A2A6AC", 0.04);
    for (const y of [0, 8]) P.rect(0, y, 16, 1, hx("#6E737A"));
    for (const [x, y] of [[0, 1], [8, 9]]) P.rect(x, y, 1, 7, hx("#6E737A"));
    P.rect(1, 1, 7, 1, hx("#C4C8CE")); P.rect(9, 9, 7, 1, hx("#C4C8CE"));
  });
  reg("jltFloor", 32, 32, (P, r) => {
    fill(P, r, "#9A9EA4", 0.05);
    for (const y of [0, 16]) P.rect(0, y, 32, 1, hx("#7A7E84"));
    for (const [x, y] of [[0, 1], [16, 1], [8, 17], [24, 17]]) P.rect(x, y, 1, 15, hx("#7A7E84"));
    for (let i = 0; i < 14; i++) P.set((i * 11) % 32, (i * 7) % 32, hx("#B4B8BE"));
  }, { per: 2 });
  reg("jltGlass", 16, 16, (P, r) => { fill(P, r, "#8EB8E8", 0.02); P.rect(7, 0, 2, 16, hx("#E8EEF4")); P.rect(0, 7, 16, 2, hx("#E8EEF4")); P.line(2, 5, 5, 2, hx("#D8ECFF")); P.line(10, 13, 13, 10, hx("#D8ECFF")); }, { glow: 0.25 });
  reg("jltCheck", 32, 32, (P, r) => { for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) P.set(x, y, shadec(hx(((x >> 3) + (y >> 3)) % 2 ? "#F0B8C4" : "#F6ECDC"), (r() - 0.5) * 0.02)); }, { per: 2 });
  reg("jltBlanket", 16, 16, (P, r) => { fill(P, r, "#5A7ED8", 0.02); P.rect(0, 0, 16, 1, hx("#E8EEF4")); P.disc(7.5, 8.5, 4, hx("#F2C230")); P.ring(7.5, 8.5, 4, hx("#B88A1A")); P.disc(7.5, 8.5, 1.5, hx("#FFF4C8")); });
  reg("jogDirt", 32, 32, (P, r) => { fill(P, r, "#B89A62", 0.05); for (let i = 0; i < 40; i++) P.set((i * 13) % 32, (i * 7) % 32, hx(i % 2 ? "#9A7E4A" : "#CCB07A")); }, { per: 2 });
  reg("jogRock", 16, 16, (P, r) => {
    fill(P, r, "#8E7448", 0.08); P.rect(0, 0, 16, 2, hx("#B09466"));
    for (let i = 0; i < 7; i++) P.rect((i * 5) % 13, 4 + (i * 3) % 10, 3, 1, hx("#5E4A2A"));
  });
  reg("jogCarpet", 16, 16, (P, r) => { for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) P.set(x, y, hx(((x >> 2) + (y >> 2)) % 2 ? "#F2C230" : "#FBF0D2")); for (const [x, y] of [[2, 2], [10, 6], [6, 10], [14, 14]]) P.set(x, y, hx("#E2483A")); });
  reg("jogPillar", 16, 16, (P, r) => { fill(P, r, "#F2B4B8", 0.02); for (const x of [2, 6, 10, 14]) P.rect(x, 0, 1, 16, hx("#E2484A")); P.rect(0, 0, 16, 1, hx("#FBE4E4")); });
  reg("jogDais", 32, 32, (P, r) => { fill(P, r, "#D8C08A", 0.04); for (let i = 0; i < 30; i++) P.set((i * 11) % 32, (i * 17) % 32, hx("#B89E66")); }, { per: 2 });
  reg("jcgFloor", 32, 32, (P, r) => planks(P, r, hx("#C8A060"), hx("#D4AE6E"), hx("#B08848"), hx("#7A5A2A"), 8, 32), { per: 2 });
  reg("jcgLog", 16, 16, (P, r) => {
    fill(P, r, "#8A6A3A", 0.03);
    for (const x of [0, 4, 8, 12]) { P.rect(x, 0, 1, 16, hx("#5A4220")); P.rect(x + 1, 0, 1, 16, hx("#A8864E")); }
    P.rect(0, 0, 16, 1, hx("#C8A468"));
  });
  reg("jcgLogTop", 16, 16, (P, r) => { fill(P, r, "#A8864E", 0.03); for (const x of [0, 4, 8, 12]) { P.ring(x + 2, 8, 1.6, hx("#6A4E24")); P.set(x + 2, 8, hx("#5A4220")); } });
  reg("jcgStone", 16, 16, (P, r) => { fill(P, r, "#9A9A96", 0.05); P.rect(0, 0, 16, 1, hx("#C4C4BE")); P.rect(0, 15, 16, 1, hx("#6A6A66")); });
  reg("jcfTile", 32, 32, (P, r) => {
    for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) P.set(x, y, shadec(hx("#F4ECDC"), (r() - 0.5) * 0.015));
    for (const [x, y] of [[8, 8], [24, 24]]) P.rect(x, y, 8, 8, hx("#C8C4BC"));
    P.rect(0, 0, 32, 1, hx("#DCD4C4")); P.rect(0, 0, 1, 32, hx("#DCD4C4")); P.rect(0, 16, 32, 1, hx("#DCD4C4")); P.rect(16, 0, 1, 32, hx("#DCD4C4"));
  }, { per: 2 });
  reg("jcfCounter", 16, 16, (P, r) => { fill(P, r, "#6E9A4E", 0.02); P.rect(0, 0, 16, 2, hx("#9AC270")); P.rect(0, 14, 16, 2, hx("#4E7034")); for (const x of [3, 8, 13]) P.rect(x, 4, 1, 8, hx("#5A8240")); });
  reg("jcfPink", 16, 16, (P, r) => { fill(P, r, "#F4A6B8", 0.015); P.rect(0, 0, 16, 1, hx("#F8C8D4")); });
  reg("jcfMenu", 32, 16, (P, r) => {
    fill(P, r, "#2E4A36", 0.03); P.rect(0, 0, 32, 1, hx("#8A6A3A")); P.rect(0, 15, 32, 1, hx("#8A6A3A"));
    P.text("MENU", 8, 2, hx("#F4F4EC"));
    for (let i = 0; i < 3; i++) { P.rect(4, 9 + i * 2, 14 + (i * 5) % 7, 1, hx("#D8D8CC")); P.rect(24, 9 + i * 2, 4, 1, hx("#F2C230")); }
  }, { fit: true });
  reg("jcfStove", 16, 16, (P, r) => { fill(P, r, "#D8DCE0", 0.01); P.rect(2, 3, 12, 8, hx("#3A3E44")); P.rect(4, 5, 8, 4, hx("#5A5E66")); P.rect(2, 13, 12, 1, hx("#9AA0A6")); });

  // ================= The pieces =================
  /** A rough rock a step across (JASMINE's GYM's), h high. */
  const rock = (R, x0, z0, x1, z1, x, z, h) => {
    const G = R.geo, j = ((x * 7 + z * 3) % 3) * 0.08;
    G.box(x0 + 0.05, 0, z0 + 0.05, x1 - 0.05, h * 0.68 + j, z1 - 0.05, "jogRock");
    G.box(x0 + 0.22, h * 0.68 + j, z0 + 0.2, x1 - 0.22, h + j, z1 - 0.22, "jogRock");
    R.solid(x0 + 0.05, z0 + 0.05, x1 - 0.05, z1 - 0.05);
  };
  const statueOf = F => (F.signs.find(s => /Statue/.test(s.kind)) || { lines: [] }).lines;
  const statues = F => new Set(F.signs.filter(s => /Statue/.test(s.kind)).map(s => s.x + "," + s.z));

  // ================= The OLIVINE CAFé (Crystal's: its counter on the right, a table, the stools) =================
  B.olivine_cafe = function () {
    const { R } = U.ugRoom("olivine_cafe", {
      wall: "jPlasterSand", H: 3.4,
      kind: (c, x, z) => z === 0 ? "wall" : c.c === "k" ? "counter" : c.b === 0x15 ? "table" : c.c === "w" && x === 0 ? "plant" : c.c === "w" ? "wall" : "floor",
      floor: () => "jcfTile",
      draw: (k, R, x0, z0, x1, z1, x, z) => {
        if (k === "counter") { R.geo.box(x0, 0, z0, x1, 1.0, z1, { all: "jcfCounter", top: "jdsTop" }); R.solid(x0, z0, x1, z1); return true; }
        if (k === "table") {
          if (x === 2 && z === 2) table(R, x0 + 0.25, z0 + 0.25, x0 + 2 * S - 0.25, z0 + 2 * S - 0.25, { top: "jcfPink", side: "nbBeam", leg: "steel", h: 0.8, name: "Table", note: "A pink-topped table for the SAILORs." });
          return true;
        }
        if (k === "plant") { plant(R, x0 + S / 2, z0 + S / 2, 1.1, { pot: "potWhite", kind: "bush", lines: ["A shrub in a white pot."] }); return true; }
        return false;
      },
      at: {
        olivine_cafe_strength_sailor: { x: 4.5 * S, z: 3.5 * S, seated: true, face: "w", name: "Sailor" },
        olivine_cafe_sailor: { x: 6.5 * S, z: 6.5 * S, seated: true, face: "n", name: "Sailor" },
        olivine_cafe_fishing_guru: { name: "Cook", face: "w" },
      },
    });
    // The stools (Crystal's): by the table, and at the counter's end.
    for (const [x, z] of [[4, 2], [4, 3], [2, 4], [3, 4], [6, 6], [7, 6]]) stool(R, (x + 0.5) * S, (z + 0.5) * S);
    // The kitchen behind the counter: a stove against the right wall; the menu on the back wall.
    R.geo.box(R.W - 1.1, 0, S + 0.05, R.W, 1.0, 2 * S - 0.05, { all: "steel", w: "jcfStove", top: "hob" }); R.solid(R.W - 1.1, S, R.W, 2 * S);
    R.act([R.W - 1.6, S, R.W, 2 * S + 0.3], { label: "Look", lines: ["A stove, a pan of something hearty on it."] });
    R.geo.box(2.6 * S, 1.3, S, 4.4 * S, 2.4, S + 0.04, { s: "jcfMenu", all: "nbBeam" });
    R.act([2.6 * S, S, 4.4 * S, S + 1.0], { label: "Read", lines: ["The CAFé's menu, chalked up on a board."] });
    R.item("The CAFé", "Crystal's OLIVINE CAFé: its green counter down the right, the kitchen behind it, a table and stools.");
    return R;
  };

  // ================= OLIVINE's houses =================
  B.olivine_good_rod_house = () => X.jHouse("olivine_good_rod_house", {
    paper: "jPlasterSea", wain: "jWainSea", floor: "jBoardsPine", rug: "nbIndigo", picture: "jPicSea", pictureLines: ["A picture of a fisherman landing a big one."],
    window: ["Outside: OLIVINE CITY's harbour, and the sea."], kitchen: ["A bucket of bait by the sink. It smells of the sea."],
    at: { olivine_good_rod_house_good_rod_guru: { name: "Fisherman" } },
    extra: (R) => {
      // His rods, propped in the corner by the door.
      for (const [i, dx] of [0.3, 0.55, 0.8].entries()) R.geo.box(11.2 - dx, 0, 8.6 + i * 0.12, 11.26 - dx, 2.2 - i * 0.15, 8.66 + i * 0.12, "nbBeam");
      R.act([10.0, 8.2, 12, 9.4], { label: "Look", lines: ["Fishing rods, propped in the corner."] });
      R.item("Fishing rods", "Three rods propped in the corner by the door.");
    },
  });
  B.olivine_tims_house = () => X.jHouse("olivine_tims_house", {
    paper: "jPlasterSky", wain: "jWainSea", floor: "jBoardsPine", rug: "nbSage", picture: "jPicSea", window: ["Outside: OLIVINE CITY, and the LIGHTHOUSE."],
    books: ["POKéMON magazines... POKéMON PAL, POKéMON HANDBOOK, POKéMON GRAPH..."], mirror: true,
    at: { olivine_tims_house_tim: { name: "Man" } },
  });
  B.olivine_punishment_house = () => X.jHouse("olivine_punishment_house", {
    paper: "jPlasterRose", wain: "jWainRose", floor: "jBoardsRed", rug: "nbSage", picture: "jPicSea", pictureLines: ["A picture of four little islands out at sea."],
    window: ["Outside: OLIVINE CITY's rooftops, and the sea."],
    at: { olivine_punishment_house_dad: { name: "Dad" }, olivine_punishment_house_daughter: { name: "Daughter" } },
  });

  // ================= The GLITTER LIGHTHOUSE (Crystal's six floors: stone, its windows, the holes between floors) =================
  function lighthouse(id) {
    const F = J[id], top = id === "olivine_lighthouse_6f";
    const CHECK = new Set([0x0b, 0x06, 0x08, 0x36, 0x2d]);
    const { R } = U.ugRoom(id, {
      wall: "jltWall", H: 3.6,
      kind: (c, x, z) => {
        if (WALK.has(c.c)) return "floor";
        if (top && (c.b === 0x06 || c.b === 0x2d) && x >= 6 && x <= 7) return "bed";
        if (top && c.b === 0x36) return "cot";
        // (A window: in a wall with the floor in front of it. Crystal's on the outer walls face out to sea.)
        if (c.c === "W" && z + 1 < F.D && WALK.has(F.rows[z + 1][x])) return "window";
        return "wall";
      },
      floor: (c) => top && CHECK.has(c.b) ? "jltCheck" : "jltFloor",
      draw: (k, R, x0, z0, x1, z1, x, z) => {
        const G = R.geo;
        if (k === "window") {
          G.box(x0, 0, z0, x1, 3.6, z1, { all: "jltWall", top: "cap", bottom: null }); R.solid(x0, z0, x1, z1);
          G.box(x0 + 0.15, 1.0, z1, x1 - 0.15, 2.6, z1 + 0.03, { s: "jltGlass", all: "steel" });
          R.act([x0, z1, x1, z1 + 0.9], { label: "Look", lines: [top ? "Outside: the open sea, and OLIVINE CITY far below." : "Outside: the sea, and OLIVINE CITY's harbour."] });
          return true;
        }
        if (k === "bed") {
          // (6F) AMPHY's bed (Crystal's): a low frame, a blue blanket with a gold sun on it.
          if (z === 9 && x === 6) {
            G.box(x0 + 0.1, 0, z0 + 0.1, x0 + 2 * S - 0.1, 0.4, z0 + 3 * S - 0.1, "nbBeam");
            G.box(x0 + 0.15, 0.4, z0 + 0.15, x0 + 2 * S - 0.15, 0.6, z0 + 3 * S - 0.15, { all: "linen", top: "jltBlanket" });
            G.box(x0 + 0.5, 0.6, z0 + 0.25, x0 + 2 * S - 0.5, 0.78, z0 + 0.85, "linen");
            R.solid(x0 + 0.1, z0 + 0.1, x0 + 2 * S - 0.1, z0 + 3 * S - 0.1);
            R.act([x0, z0, x0 + 2 * S, z0 + 3 * S], { label: "Look", lines: ["A low bed, its blanket blue with a gold sun on it."] });
            R.item("Bed", "A low bed at the top of the LIGHTHOUSE, a blue blanket with a gold sun.");
          }
          return true;
        }
        if (k === "cot") {
          if (z === 6) {
            G.box(x0 + 0.15, 0, z0 + 0.05, x1 - 0.15, 0.45, z0 + 2 * S - 0.05, { all: "gold", top: "linen" });
            G.box(x0 + 0.3, 0.45, z0 + 0.15, x1 - 0.3, 0.62, z0 + 0.7, "linen");
            R.solid(x0 + 0.15, z0 + 0.05, x1 - 0.15, z0 + 2 * S - 0.05);
            R.act([x0 - 0.5, z0, x1, z0 + 2 * S], { label: "Look", lines: ["A narrow bed, made up with a white sheet."] });
          }
          return true;
        }
        return false;
      },
      at: { olivine_lighthouse_6f_olivine_lighthouse_jasmine: { name: "Jasmine" }, olivine_lighthouse_1f_pokefan_f: { name: "Woman" } },
    });
    // AMPHY: its weak cry (in the game: well again once JASMINE has the SECRETPOTION).
    for (const a of R.acts) if (a.lines && /paloo/.test(a.lines[0])) { a.use = "amphy"; a.label = "Look"; }
    R.item("The LIGHTHOUSE", "The GLITTER LIGHTHOUSE: grey stone, windows on the sea, stairs up and down, holes in the floor that drop you to the floor below.");
    return R;
  }
  for (let f = 1; f <= 6; f++) B["olivine_lighthouse_" + f + "f"] = () => lighthouse("olivine_lighthouse_" + f + "f");

  // ================= JASMINE's GYM (Crystal's: its rocks, the dais at the top, its gold carpet) =================
  B.olivine_gym = function () {
    const F = J.olivine_gym, stat = statues(F);
    const { R } = U.ugRoom("olivine_gym", {
      wall: "jogPillar", H: 4.2,
      kind: (c, x, z) => stat.has(x + "," + z) ? "statue" : x === 0 || x === F.W - 1 ? "wall" : WALK.has(c.c) ? "floor" : "rock",
      floor: (c, x, z) => (x === 4 || x === 5) && z >= 5 ? "jogCarpet" : z >= 3 && z <= 4 && x >= 3 && x <= 6 ? "jogDais" : "jogDirt",
      draw: (k, R, x0, z0, x1, z1, x, z) => {
        if (k === "statue") { gymStatue(R, (x0 + x1) / 2, z0 + 0.7, statueOf(F)); return true; }
        if (k === "rock") { rock(R, x0, z0, x1, z1, x, z, z <= 2 ? 2.6 : 1.3); return true; }
        return false;
      },
      at: { olivine_gym_leader: { name: "Jasmine" }, olivine_gym_guide: { name: "Gym guide" } },
    });
    R.item("Rocks", "Rough rocks all round, the dais at the top where JASMINE stands, a gold carpet up to it. (In the game she's here once AMPHY's well.)");
    return R;
  };

  // ================= CHUCK's GYM (Crystal's: log walls, plank floors, its boulders) =================
  B.cianwood_gym = function () {
    const F = J.cianwood_gym, stat = statues(F);
    const { R } = U.ugRoom("cianwood_gym", {
      wall: "jcgLog", H: 4.0,
      // (Its outer walls full height; the log barriers inside, Crystal's, waist high.)
      kind: (c, x, z) => stat.has(x + "," + z) ? "statue" : z === 1 && (x === 3 || x === 6) ? "figure" : z === F.D - 1 && (x < 2 || x > 7) ? "wall"
        : WALK.has(c.c) ? "floor" : x === 0 || z === 0 || x === F.W - 1 || z === F.D - 1 ? "wall" : "logs",
      floor: () => "jcgFloor",
      draw: (k, R, x0, z0, x1, z1) => {
        const G = R.geo;
        if (k === "statue") { gymStatue(R, (x0 + x1) / 2, z0 + 0.7, statueOf(F)); return true; }
        if (k === "logs") { G.box(x0, 0, z0, x1, 1.3, z1, { all: "jcgLog", top: "jcgLogTop" }); R.solid(x0, z0, x1, z1); return true; }
        if (k === "figure") {
          // The stone figures either side of CHUCK: a fighter's, on a plinth.
          G.box(x0 + 0.15, 0, z0 + 0.15, x1 - 0.15, 1.0, z1 - 0.15, "jcgStone");
          G.box(x0 + 0.4, 1.0, z0 + 0.45, x1 - 0.4, 2.1, z1 - 0.45, "jcgStone");
          G.box(x0 + 0.5, 2.1, z0 + 0.55, x1 - 0.5, 2.5, z1 - 0.55, "jcgStone");
          for (const dx of [-0.48, 0.38]) G.box((x0 + x1) / 2 + dx, 1.6, z0 + 0.6, (x0 + x1) / 2 + dx + 0.1, 2.0, z1 - 0.6, "jcgStone");
          R.solid(x0 + 0.15, z0 + 0.15, x1 - 0.15, z1 - 0.15);
          R.act([x0, z0, x1, z1 + 0.6], { label: "Look", lines: ["A stone statue of a fighter, fists up."] });
          return true;
        }
        return false;
      },
      at: { cianwood_gym_boulder: { skip: true }, cianwood_gym_leader: { name: "Chuck" } },
    });
    // The boulders (Crystal's four): in the game Boulders.java's, pushed with STRENGTH; CHUCK smashes the one beside him.
    if (viewing()) for (const [x, z] of [[5, 1], [3, 7], [4, 7], [5, 7]]) {
      const cx = (x + 0.5) * S, cz = (z + 0.5) * S, G = R.geo;
      G.box(cx - 0.68, 0, cz - 0.68, cx + 0.68, 0.9, cz + 0.68, "jogRock");
      G.box(cx - 0.5, 0.9, cz - 0.5, cx + 0.5, 1.3, cz + 0.5, "jogRock");
    }
    R.item("Boulders", "Four STRENGTH boulders where Crystal has them: three across the way to CHUCK, and one beside him he smashes before you battle him.");
    return R;
  };

  // ================= CIANWOOD's houses =================
  B.cianwood_pharmacy = () => X.jHouse("cianwood_pharmacy", {
    paper: "jPlasterSand", wain: "nbCedar", floor: "nbBoards", rug: "nbSage", picture: "jPicFlowers", pictureLines: ["A chart of medicinal herbs."],
    window: ["Outside: CIANWOOD CITY's shore."], kitchen: ["Jars of herbs and bottles of medicine, all labelled."], books: ["It's full of difficult books."],
    at: { cianwood_pharmacy_cianwood_pharmacist: { name: "Pharmacist" } },
  });
  B.manias_house = () => X.jHouse("manias_house", {
    paper: "jPlasterSea", wain: "jWainSea", floor: "jBoardsGrey", rug: "nbIndigo", picture: "jPicSea", pictureLines: ["A picture of a SHUCKLE in its shell."],
    window: ["Outside: CIANWOOD CITY, and the sea."], mirror: true,
    at: { manias_house_mania: { name: "Kirk" } },
  });
  B.cianwood_photo_studio = () => X.jHouse("cianwood_photo_studio", {
    paper: "jPlasterSky", wain: "jWainSage", floor: "jBoardsPine", rug: "nbSage", picture: "jPicSea", pictureLines: ["A photo of a trainer and their POKéMON on the beach."],
    window: ["Outside: CIANWOOD CITY's beach."],
    at: { cianwood_photo_studio_fishing_guru: { name: "Cameron" } },
    extra: (R) => {
      // His camera on its tripod, in the front corner.
      const cx = 10.2, cz = 7.6, G = R.geo;
      for (const [dx, dz] of [[-0.3, -0.2], [0.3, -0.2], [0, 0.32]]) G.box(cx + dx - 0.03, 0, cz + dz - 0.03, cx + dx + 0.03, 1.25, cz + dz + 0.03, "steel");
      G.box(cx - 0.25, 1.25, cz - 0.2, cx + 0.25, 1.6, cz + 0.2, "rubber"); G.box(cx - 0.09, 1.32, cz - 0.38, cx + 0.09, 1.5, cz - 0.2, "steel");
      R.solid(cx - 0.35, cz - 0.3, cx + 0.35, cz + 0.38);
      R.act([cx - 0.7, cz - 0.7, cx + 0.7, cz + 0.7], { label: "Look", lines: ["A camera on a tripod."] });
      R.item("Camera", "A camera on its tripod in the corner.");
    },
  });
  B.cianwood_north_house = () => X.jHouse("cianwood_north_house", {
    paper: "jPlasterSand", wain: "nbCedar", floor: "jBoardsPine", rug: "nbIndigo", picture: "jPicSea", pictureLines: ["A picture of the sea in a storm."],
    window: ["Outside: the beach, the waves and the wind."],
  });
})();
