// ---------- 0.86.0 (John's 28 Nov 17:24, batch 7): MAHOGANY TOWN and the LAKE OF RAGE ----------
// MAHOGANY: the souvenir shop (the old couple's, as it is once the ROCKETs have gone: its shelves, its counter, the stairs
// behind the shelves uncovered), TEAM ROCKET's hideout under it (B1F's crates and PERSIAN statues, B2F's transmitter,
// B3F's offices: empty of ROCKETs, its doors open, its items), the east house, PRYCE's GYM (its ice: in the game you
// slide on it, Interiors.java). The LAKE OF RAGE: the HIDDEN POWER house, the MAGIKARP records' house. Each step for step
// on Crystal's (a step a block and a half), from Crystal's own steps; the houses Crystal's house layout.
(function () {
  const J = J80, X = window.J80H, U = window.J84, S = 1.5, B = BUILD;
  const reg = (k, w, h, draw, m) => { TEXDEF[k] = [w, h, draw]; MATDEF[k] = Object.assign({ tex: k, per: 1 }, m || {}); };
  const fill = (P, r, c, k) => { for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) P.set(x, y, shadec(hx(c), (r() - 0.5) * k)); };
  const check = (P, r, a, b, n) => { for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) P.set(x, y, shadec(hx(((x / n | 0) + (y / n | 0)) % 2 ? a : b), (r() - 0.5) * 0.02)); };
  const WALK = new Set([".", "X", "u", "p", "P"]);

  // ================= Materials =================
  reg("jmhShelf", 16, 16, (P, r) => {
    fill(P, r, "#7A5230", 0.02); for (const y of [0, 7, 15]) P.rect(0, y, 16, 1, hx("#4A3018"));
    const C = ["#E2483A", "#F2C230", "#4A9AD8", "#5AAA4E", "#F4F4F2", "#B86AD8"];
    for (let i = 0; i < 8; i++) { const x = 1 + (i % 4) * 4, y = i < 4 ? 2 : 9; P.rect(x, y + (i % 2), 3, 5 - (i % 2), hx(C[(i * 5) % 6])); }
  });
  reg("jtrWall1", 16, 16, (P, r) => { fill(P, r, "#3E424C", 0.02); P.rect(0, 9, 16, 4, hx("#4A5AE0")); P.rect(0, 9, 16, 1, hx("#8A9AF4")); P.rect(0, 0, 16, 1, hx("#5A5E68")); });
  reg("jtrFloor1", 32, 32, (P, r) => check(P, r, "#BDB8AE", "#F2EADC", 4), { per: 2 });
  reg("jtrFloorDark", 32, 32, (P, r) => check(P, r, "#8E8A82", "#A8A49C", 4), { per: 2 });
  reg("jtrWall2", 16, 16, (P, r) => { fill(P, r, "#B0904A", 0.02); P.rect(0, 0, 16, 2, hx("#CCAE66")); P.rect(0, 14, 16, 2, hx("#6E5A2A")); for (let x = 1; x < 16; x += 2) P.set(x, 14, hx("#4A3A18")); });
  reg("jtrFloor2", 32, 32, (P, r) => check(P, r, "#8E9AE8", "#F2EADC", 4), { per: 2 });
  reg("jtrRed", 16, 16, (P, r) => { fill(P, r, "#D84A4A", 0.02); for (let y = 1; y < 16; y += 3) for (let x = (y % 2) * 2; x < 16; x += 4) P.rect(x, y, 2, 1, hx("#F4A0A0")); });
  reg("jtrMachine", 16, 24, (P, r) => {
    fill(P, r, "#8E929A", 0.02); P.rect(0, 0, 16, 1, hx("#C4C8CE")); P.rect(1, 3, 14, 6, hx("#2E3238"));
    for (const x of [3, 8, 13]) { P.disc(x, 6, 1.4, hx("#5AD86A")); }
    for (let y = 12; y < 22; y += 3) P.rect(2, y, 12, 1, hx("#6E727A"));
  }, { fit: true, glow: 0.15 });
  reg("jtrScreen", 16, 12, (P, r) => { fill(P, r, "#1E2A3A", 0); P.rect(1, 1, 14, 10, hx("#3A6AB8")); for (let y = 3; y < 10; y += 2) P.rect(3, y, 6 + (y % 3) * 2, 1, hx("#A8D8F4")); }, { fit: true, glow: 0.6 });
  reg("jtrStatue", 16, 16, (P, r) => { fill(P, r, "#B8A070", 0.05); P.rect(0, 0, 16, 1, hx("#D8C08A")); });
  reg("jmgIce", 32, 32, (P, r) => {
    fill(P, r, "#B8D8F4", 0.01);
    for (let i = 0; i < 32; i++) { P.set(i, (31 - i) % 32, hx("#F4FAFF")); P.set(i, (34 - i) % 32, hx("#F4FAFF")); P.set(i, (46 - i) % 32, hx("#9ABCE0")); }
    P.rect(0, 0, 32, 1, hx("#8EB0D8")); P.rect(0, 0, 1, 32, hx("#8EB0D8"));
  }, { per: 2 });
  reg("jmgSnow", 32, 32, (P, r) => { fill(P, r, "#A8ACB4", 0.06); for (let i = 0; i < 40; i++) P.rect((i * 13) % 31, (i * 7) % 31, 2, 1, hx(i % 2 ? "#7E828A" : "#D8DCE2")); }, { per: 2 });
  reg("jmgBrick", 32, 32, (P, r) => {
    fill(P, r, "#7E96D8", 0.02);
    for (let y = 0; y < 32; y += 8) { P.rect(0, y, 32, 1, hx("#B8C8F4")); for (let x = (y / 8) % 2 * 8; x < 32; x += 16) P.rect(x, y + 1, 1, 7, hx("#B8C8F4")); }
  }, { per: 2 });
  reg("jmgWall", 16, 16, (P, r) => { fill(P, r, "#5A6ED8", 0.02); for (let y = 0; y < 16; y += 4) P.rect(0, y, 16, 1, hx("#8EA2F0")); for (let x = 0; x < 16; x += 4) P.line(x, 0, x + 3, 3, hx("#D8E4FF")); });
  reg("jmgPillar", 16, 16, (P, r) => { fill(P, r, "#9A9EA8", 0.03); P.rect(0, 0, 16, 1, hx("#D8DCE4")); P.rect(0, 15, 16, 1, hx("#5E626A")); P.rect(0, 0, 1, 16, hx("#C8CCD4")); P.rect(15, 0, 1, 16, hx("#6E727A")); });

  // ================= The pieces =================
  /** A shelf of things, a step deep (the shop's souvenirs, the hideout's files). */
  const shelf = (R, x0, z0, x1, z1, face, mat, h) => {
    R.geo.box(x0 + 0.05, 0, z0 + 0.05, x1 - 0.05, h, z1 - 0.05, { all: "nbBeam", [face]: mat, top: "honey" });
    R.solid(x0 + 0.05, z0 + 0.05, x1 - 0.05, z1 - 0.05);
  };
  /** A desk with a PC on it (the hideout's), facing the way it's used from. */
  const desk = (R, x0, z0, x1, z1, top) => {
    const G = R.geo;
    G.box(x0 + 0.08, 0, z0 + 0.15, x1 - 0.08, 0.85, z1 - 0.1, { all: "steel", top: top || "greyPlastic" });
    G.box((x0 + x1) / 2 - 0.35, 0.85, z0 + 0.25, (x0 + x1) / 2 + 0.35, 1.45, z0 + 0.4, { all: "greyPlastic", s: "jtrScreen" });
    R.solid(x0 + 0.08, z0 + 0.15, x1 - 0.08, z1 - 0.1);
  };
  /** A tall machine (the transmitter, the computers), its face to the south. */
  const machine = (R, x0, z0, x1, z1) => { R.geo.box(x0 + 0.03, 0, z0 + 0.03, x1 - 0.03, 2.6, z1 - 0.03, { all: "steel", s: "jtrMachine", top: "greyPlastic" }); R.solid(x0, z0, x1, z1); };
  /** A statue on a plinth (the hideout's: a cat's head, its eyes two shiny stones). */
  const catStatue = (R, x0, z0, x1, z1) => {
    const G = R.geo, cx = (x0 + x1) / 2, cz = (z0 + z1) / 2;
    G.box(x0 + 0.2, 0, z0 + 0.2, x1 - 0.2, 0.8, z1 - 0.2, "jtrStatue");
    G.box(cx - 0.42, 0.8, cz - 0.35, cx + 0.42, 1.55, cz + 0.35, "jtrStatue");
    for (const dx of [-0.36, 0.22]) G.box(cx + dx, 1.55, cz - 0.15, cx + dx + 0.14, 1.8, cz + 0.1, "jtrStatue");
    for (const dx of [-0.24, 0.12]) G.box(cx + dx, 1.25, cz + 0.35, cx + dx + 0.12, 1.37, cz + 0.37, { s: "gold", all: "gold" });
    R.solid(x0 + 0.2, z0 + 0.2, x1 - 0.2, z1 - 0.2);
  };

  // ================= The souvenir shop (the old couple's: its shelves, the counter, the stairs behind) =================
  B.mahogany_mart_1f = function () {
    const { R } = U.ugRoom("mahogany_mart_1f", {
      wall: "nbPlaster", H: 3.4,
      kind: (c, x, z) => WALK.has(c.c) ? "floor" : c.b === 0x02 ? "shelf" : c.c === "k" ? "counter" : c.c === "h" ? "books" : c.c === "R" ? "radio" : c.c === "I" ? "incense" : "wall",
      floor: (c, x, z) => z >= 6 ? "nbGenkan" : "nbBoards",
      clerks: ["mahogany_mart_1f_granny"],
      draw: (k, R, x0, z0, x1, z1, x, z) => {
        const G = R.geo;
        if (k === "shelf") { if (z === 4) shelf(R, x0, z0, x1, z0 + 2 * S, "s", "jmhShelf", 1.9); return true; }
        if (k === "counter") { if (z === 2) { G.box(x0 + 0.1, 0, z0, x1 - 0.1, 1.0, z0 + 2 * S, { all: "nbCedar", top: "honey" }); R.solid(x0 + 0.1, z0, x1 - 0.1, z0 + 2 * S); till(R, (x0 + x1) / 2, z0 + 1.2, 1.0, "w"); } return true; }
        if (k === "books") { bookshelf(R, x0, z0, "s", S, 2.3, { wood: "nbBeam", lines: ["Lots of POKéMON merchandise!"] }); return true; }
        if (k === "radio") { G.box(x0 + 0.2, 0, z0 + 0.2, x1 - 0.2, 0.9, z1 - 0.3, { all: "nbBeam", top: "honey" }); G.box(x0 + 0.35, 0.9, z0 + 0.35, x1 - 0.35, 1.3, z1 - 0.5, { all: "greyPlastic", s: "drawersDark" }); R.solid(x0 + 0.2, z0 + 0.2, x1 - 0.2, z1 - 0.3); R.act([x0, z0, x1, z1 + 0.6], { label: "Listen", lines: ["It's the radio. POKéMON TALK is on."] }); return true; }
        if (k === "incense") { G.box(x0 + 0.35, 0, z0 + 0.35, x1 - 0.35, 0.5, z1 - 0.45, { all: "nbBeam", top: "honey" }); G.box(x0 + 0.5, 0.5, z0 + 0.5, x1 - 0.5, 0.8, z1 - 0.6, "gold"); R.solid(x0 + 0.35, z0 + 0.35, x1 - 0.35, z1 - 0.45); R.act([x0, z0, x1, z1 + 0.6], { label: "Look", lines: ["What is this? Oh, it's an incense burner!"] }); return true; }
        return false;
      },
      at: { mahogany_mart_1f_granny: { name: "Shopkeeper", lines: ["Welcome!", "What would you like?"] } },
    });
    R.act([0, 4 * S, 4 * S, 6 * S + 0.4], { label: "Look", lines: ["Lots of POKéMON merchandise!"] });
    R.act([6 * S, 4 * S, 8 * S, 6 * S + 0.4], { label: "Look", lines: ["Lots of POKéMON merchandise!"] });
    R.item("The shop", "MAHOGANY's souvenir shop as the old couple keep it: shelves of souvenirs across it, the counter, and behind the shelves the ROCKETs' stairs down, uncovered.");
    return R;
  };

  // ================= TEAM ROCKET's hideout (as it is once they've gone) =================
  const HIDEOUT = {
    team_rocket_base_b1f: { wall: "jtrWall1", floor: c => c.b === 0x05 ? "jtrFloorDark" : "jtrFloor1",
      kind: (c, x, z, F, stat) => stat.has(x + "," + z) ? "statue" : WALK.has(c.c) ? "floor" : c.b === 0x0b ? "crate" : c.b === 0x2b ? "desk" : c.c === "h" ? "files"
        : c.b === 0x29 || c.b === 0x2a ? "plant" : "wall" },
    team_rocket_base_b2f: { wall: "jtrWall2", floor: (c, x, z) => (z === 5 || z === 7 || z === 9) && [0x18, 0x03, 0x39].includes(c.b) ? "jtrRed" : "jtrFloor2",
      kind: (c, x, z) => WALK.has(c.c) ? "floor" : [0x12, 0x13, 0x16, 0x02].includes(c.b) ? "machine" : c.b === 0x08 ? "desk" : "wall" },
    team_rocket_base_b3f: { wall: "jtrWall2", floor: () => "jtrFloor2",
      kind: (c, x, z) => WALK.has(c.c) ? "floor" : c.b === 0x02 ? "machine" : c.b === 0x08 || c.b === 0x29 ? "desk" : [0x10, 0x11, 0x14, 0x15].includes(c.b) ? "table"
        : c.b === 0x0d || c.b === 0x0e ? "plant" : c.c === "h" ? "files" : "wall" },
  };
  function hideout(id) {
    const F = J[id], H = HIDEOUT[id];
    const stat = new Set(F.signs.filter(s => /SecurityCamera/.test(s.kind)).map(s => s.x + "," + s.z));
    const { R } = U.ugRoom(id, {
      wall: H.wall, H: 3.4,
      kind: (c, x, z) => H.kind(c, x, z, F, stat),
      floor: H.floor,
      draw: (k, R, x0, z0, x1, z1, x, z) => {
        const G = R.geo;
        if (k === "statue") { catStatue(R, x0, z0, x1, z1); return true; }
        if (k === "crate") { G.box(x0 + 0.06, 0, z0 + 0.06, x1 - 0.06, 1.4, z1 - 0.06, "jdsCrate"); R.solid(x0 + 0.06, z0 + 0.06, x1 - 0.06, z1 - 0.06); return true; }
        if (k === "desk") { desk(R, x0, z0, x1, z1); return true; }
        if (k === "machine") { machine(R, x0, z0, x1, z1); return true; }
        if (k === "files") { shelf(R, x0, z0, x1, z1, "s", "jrtRecords", 2.4); return true; }
        if (k === "plant") { plant(R, (x0 + x1) / 2, (z0 + z1) / 2, 1.1, { pot: "potWhite", kind: "leafy", lines: ["A potted plant."] }); return true; }
        if (k === "table") {
          // (One table over its steps, from its top left one: Crystal's meeting tables.)
          const T = (a, b) => a >= 0 && b >= 0 && a < F.W && b < F.D && H.kind(U.cell(F, a, b), a, b, F, stat) === "table";
          if (!T(x - 1, z) && !T(x, z - 1)) {
            let xb = x, zb = z;
            while (T(xb + 1, z)) xb++;
            while (T(x, zb + 1)) zb++;
            table(R, x * S + 0.15, z * S + 0.15, (xb + 1) * S - 0.15, (zb + 1) * S - 0.15, { top: "nbBeam", side: "steel", leg: "steel", h: 0.85, name: "Table", note: "A long table in the ROCKETs' offices." });
          }
          return true;
        }
        return false;
      },
    });
    // Crystal's signs here: the PERSIAN statues (their cameras), B1F's secret switch, B2F's transmitter, B3F's oath.
    for (const s of F.signs) {
      const x0 = s.x * S, z0 = s.z * S, rect = [x0 - 0.3, z0 - 0.3, x0 + S + 0.3, z0 + S + 0.9];
      if (/SecretSwitch/.test(s.kind)) R.act(rect, { label: "Look", lines: ["The switch is turned off."] });
      if (/Transmitter/.test(s.kind) && !R.acts.some(a => a._tx)) { const a = { label: "Look", lines: ["The radio transmitter has finally stopped its evil broadcast."] }; R.act([12 * S - 0.6, 4 * S - 0.6, 18 * S + 0.6, 10 * S + 0.6], a); a._tx = true; }
    }
    R.item("The hideout", "TEAM ROCKET's hideout under MAHOGANY, as it is once they've gone: no ROCKETs, its doors open, its items still about.");
    return R;
  }
  for (const f of [1, 2, 3]) B["team_rocket_base_b" + f + "f"] = () => hideout("team_rocket_base_b" + f + "f");

  // ================= MAHOGANY's east house =================
  B.mahogany_gyarados_house = () => X.jHouse("mahogany_gyarados_house", {
    paper: "jPlasterSand", wain: "nbCedar", floor: "nbBoards", rug: "nbSage", picture: "jPicMountain", pictureLines: ["A picture of the LAKE OF RAGE, the mountains round it."],
    window: ["Outside: MAHOGANY TOWN's rooftops, and the mountains."], mirror: true,
    at: { mahogany_gyarados_house_black_belt: { name: "Black Belt" }, mahogany_gyarados_house_teacher: { name: "Woman" } },
  });

  // ================= PRYCE's GYM (Crystal's: ice, its pillars, the snowy patches you stop on) =================
  B.mahogany_gym = function () {
    const F = J.mahogany_gym, stat = new Set(F.signs.filter(s => /Statue/.test(s.kind)).map(s => s.x + "," + s.z));
    const { R } = U.ugRoom("mahogany_gym", {
      wall: "jmgWall", H: 4.2,
      kind: (c, x, z) => stat.has(x + "," + z) ? "statue" : WALK.has(c.c) || c.c === "i" ? "floor" : z <= 1 ? "wall" : "pillar",
      floor: (c, x, z) => c.c === "i" ? "jmgIce" : z >= 14 && x >= 2 && x <= 7 ? "jmgBrick" : "jmgSnow",
      draw: (k, R, x0, z0, x1, z1) => {
        if (k === "statue") { gymStatue(R, (x0 + x1) / 2, z0 + 0.7, (F.signs.find(s => /Statue/.test(s.kind)) || { lines: [] }).lines); return true; }
        if (k === "pillar") { R.geo.box(x0 + 0.04, 0, z0 + 0.04, x1 - 0.04, 2.4, z1 - 0.04, { all: "jmgPillar", top: "jmgPillar" }); R.solid(x0 + 0.04, z0 + 0.04, x1 - 0.04, z1 - 0.04); return true; }
        return false;
      },
      at: { mahogany_gym_leader: { name: "Pryce" }, mahogany_gym_guide: { name: "Gym guide" } },
    });
    // The ice's steps, for the game: step onto one and you slide the way you're going till something stops you, or you're
    // onto a step that isn't ice.
    R._icesteps = [];
    for (let z = 0; z < F.D; z++) for (let x = 0; x < F.W; x++) if (F.rows[z][x] === "i") R._icesteps.push([x, z]);
    R.item("The ice", "PRYCE's GYM: an ice floor, grey pillars and snowy patches. In the game you slide on the ice till something stops you or you're off it.");
    return R;
  };

  // ================= The LAKE OF RAGE's houses =================
  B.lake_hidden_power_house = () => X.jHouse("lake_hidden_power_house", {
    paper: "jPlasterSand", wain: "nbCedar", floor: "nbBoards", rug: "nbIndigo", picture: "jPicMountain", pictureLines: ["A picture of mountains in the mist."],
    window: ["Outside: the LAKE OF RAGE, still and grey."], books: ["It's full of difficult books."],
    at: { lake_hidden_power_house_hidden_power_guy: { name: "Man" } },
  });
  B.lake_magikarp_house = () => X.jHouse("lake_magikarp_house", {
    paper: "jPlasterSea", wain: "jWainSea", floor: "jBoardsPine", rug: "nbSage", picture: "jPicSea", pictureLines: ["A picture of a fisherman holding up a huge fish."],
    window: ["Outside: the LAKE OF RAGE."], books: ["It's full of difficult books."], mirror: true,
    at: { lake_magikarp_house_magikarp_length_rater: { name: "Fishing Guru" } },
  });
})();
