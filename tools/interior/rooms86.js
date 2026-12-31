// ---------- 0.84.0 (John's 28 Nov 17:24, batch 5): ECRUTEAK CITY and ROUTE 39's MOOMOO FARM ----------
// The BURNED TOWER (its charred floor and rubble, the hole down to B1F's cellar), the DANCE THEATER (its stage and
// its KIMONO GIRLS), the GYM (MORTY's dark hall and its hidden walkway: off it, you fall back to the door), the two
// old houses, the TIN TOWER's nine floors (their ladders and warp panels), the farm's house and barn. Each step for
// step on Crystal's (a step a block and a half), from Crystal's own steps.
(function () {
  const J = J80, X = window.J80H, U = window.J84, S = 1.5, B = BUILD;
  const reg = (k, w, h, draw, m) => { TEXDEF[k] = [w, h, draw]; MATDEF[k] = Object.assign({ tex: k, per: 1 }, m || {}); };
  const fill = (P, r, c, k) => { for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) P.set(x, y, shadec(hx(c), (r() - 0.5) * k)); };
  const WALK = new Set([".", "X", "u", "p", "P"]);

  // ================= Materials =================
  reg("jbtFloor", 32, 32, (P, r) => {
    planks(P, r, hx("#7A5A3A"), hx("#8A6A46"), hx("#5E4228"), hx("#3A2818"), 8, 32);
    for (let i = 0; i < 26; i++) { const x = (i * 13) % 32, y = (i * 7) % 32; P.rect(x, y, 3, 2, hx("#2A2018")); }
  }, { per: 2 });
  reg("jbtWall", 16, 16, (P, r) => { fill(P, r, "#4A3A2C", 0.04); for (const x of [0, 8]) P.rect(x, 0, 1, 16, hx("#2E241A")); for (let i = 0; i < 6; i++) P.set((i * 5) % 16, (i * 3) % 16, hx("#1E1812")); });
  reg("jbtRubble", 16, 16, (P, r) => { fill(P, r, "#5A4A3A", 0.08); for (let i = 0; i < 12; i++) P.rect((i * 7) % 15, (i * 5) % 15, 2, 2, hx(i % 3 ? "#3A2E24" : "#8A7A66")); });
  reg("jbtDirt", 32, 32, (P, r) => { fill(P, r, "#B89A6A", 0.05); for (let i = 0; i < 30; i++) P.set((i * 11) % 32, (i * 17) % 32, hx("#9A7E52")); }, { per: 2 });
  reg("jbtRock", 16, 16, (P, r) => { fill(P, r, "#8A7452", 0.06); P.rect(0, 0, 16, 2, hx("#A8906A")); for (let i = 0; i < 6; i++) P.rect((i * 5) % 14, 4 + (i * 3) % 10, 3, 1, hx("#6A563A")); });
  reg("jdtWall", 16, 16, (P, r) => { fill(P, r, "#F2E6D2", 0.01); P.rect(0, 15, 16, 1, hx("#E2D2B8")); });
  reg("jdtBand", 16, 16, (P, r) => { fill(P, r, "#B83A34", 0.02); P.rect(0, 0, 16, 2, hx("#D4A640")); });
  reg("jdtPanel", 16, 24, (P, r) => {
    fill(P, r, "#E8C860", 0.02); P.rect(0, 0, 16, 1, hx("#6A3A20")); P.rect(0, 23, 16, 1, hx("#6A3A20")); P.rect(7, 0, 2, 24, hx("#6A3A20"));
    for (let i = 0; i < 10; i++) P.disc(2 + (i * 5) % 12, 4 + (i * 7) % 16, 1.2, hx(["#E2484A", "#F2A6B8", "#F4F4F4"][i % 3]));
  }, { fit: true });
  reg("jegWall", 16, 16, (P, r) => { fill(P, r, "#3E3450", 0.03); P.rect(0, 0, 16, 1, hx("#5A4E70")); for (const x of [0, 8]) P.rect(x, 0, 1, 16, hx("#2A2238")); });
  reg("jegVoid", 16, 16, (P, r) => { fill(P, r, "#141020", 0.04); for (let i = 0; i < 3; i++) P.set((i * 7) % 16, (i * 5) % 16, hx("#2A2240")); });
  reg("jttFloor", 32, 32, (P, r) => planks(P, r, hx("#B07A3A"), hx("#C48C48"), hx("#8E5E28"), hx("#5E3C18"), 8, 32), { per: 2 });
  reg("jttWall", 16, 16, (P, r) => { fill(P, r, "#A8342E", 0.02); P.rect(0, 0, 16, 2, hx("#D4A640")); P.rect(0, 14, 16, 2, hx("#6A2018")); for (const x of [0, 8]) P.rect(x, 2, 1, 12, hx("#8A2620")); });
  reg("jttRail", 16, 16, (P, r) => { fill(P, r, "#8A2620", 0.02); P.rect(0, 0, 16, 2, hx("#D4A640")); for (let x = 1; x < 16; x += 4) P.rect(x, 2, 2, 14, hx("#C4402E")); });
  reg("jttPad", 16, 16, (P, r) => { fill(P, r, "#2E3A5A", 0); P.ring(7.5, 7.5, 6, hx("#F2C230")); P.ring(7.5, 7.5, 3.5, hx("#F2C230")); P.disc(7.5, 7.5, 1.5, hx("#FFF4C8")); }, { glow: 0.5 });
  reg("jbnHay", 32, 32, (P, r) => { fill(P, r, "#D8BC70", 0.05); for (let i = 0; i < 60; i++) { const x = (i * 13) % 32, y = (i * 7) % 32; P.line(x, y, x + 3, y + 1, hx(i % 2 ? "#B89A50" : "#EAD48A")); } }, { per: 2 });
  reg("jbnWall", 16, 16, (P, r) => planks(P, r, hx("#A05A3A"), hx("#B46A46"), hx("#84462C"), hx("#5A2E1A"), 4, 16));
  reg("jbnFence", 16, 16, (P, r) => { fill(P, r, "#C8A06A", 0.03); P.rect(0, 2, 16, 2, hx("#9A7448")); P.rect(0, 10, 16, 2, hx("#9A7448")); });

  // ================= The BURNED TOWER =================
  const rubble = (R, x0, z0, x1, z1, x, z) => {
    const G = R.geo, h = 0.6 + ((x * 7 + z * 3) % 4) * 0.12;
    G.box(x0 + 0.08, 0, z0 + 0.08, x1 - 0.08, h, z1 - 0.08, "jbtRubble");
    G.box(x0 + 0.35, h, z0 + 0.3, x1 - 0.3, h + 0.35, z1 - 0.35, "jbtRubble");
    if ((x + z) % 3 === 0) G.box(x0 + 0.1, h - 0.1, z0 + 0.6, x1 + 0.4, h + 0.05, z0 + 0.85, "jbtWall");
    R.solid(x0 + 0.08, z0 + 0.08, x1 - 0.08, z1 - 0.08);
    return true;
  };
  B.burned_tower_1f = function () {
    const { R } = U.ugRoom("burned_tower_1f", {
      wall: "jbtWall", H: 3.6, pitDepth: 2.4,
      kind: (c, x, z) => WALK.has(c.c) ? "floor" : x <= 1 || x >= 18 || z === 0 || z >= 15 ? "wall" : "rubble",
      floor: () => "jbtFloor",
      draw: (k, R, x0, z0, x1, z1, x, z) => k === "rubble" && rubble(R, x0, z0, x1, z1, x, z),
      at: { burned_tower_1f_rock: { skip: true } },
    });
    R.item("Rubble", "Charred beams and rubble where the tower burned, three hundred years ago.");
    R.act([10 * S - 0.4, 9 * S - 0.4, 11 * S + 0.4, 10 * S + 0.4], { label: "Look", lines: ["The floor's burned through here. It's a long way down..."] });
    return R;
  };
  B.burned_tower_b1f = function () {
    const F = J.burned_tower_b1f;
    // (The cellar's floor you can reach, from where you land and its ladder: the rest is rock.)
    const reach = new Set(), q = F.warps.map(w => [w.x, w.z]).concat(F.objs.map(o => [o.x, o.z]));
    for (const [x, z] of q) reach.add(x + "," + z);
    while (q.length) {
      const [x, z] = q.pop();
      for (const [dx, dz] of [[1, 0], [-1, 0], [0, 1], [0, -1]]) {
        const a = x + dx, b = z + dz, k = a + "," + b;
        if (a < 0 || b < 0 || a >= F.W || b >= F.D || reach.has(k) || !WALK.has(F.rows[b][a])) continue;
        reach.add(k); q.push([a, b]);
      }
    }
    const { R } = U.ugRoom("burned_tower_b1f", {
      wall: "jbtRock", H: 3.0,
      kind: (c, x, z) => WALK.has(c.c) && reach.has(x + "," + z) ? "floor" : "wall",
      floor: () => "jbtDirt",
      at: { burned_tower_b1f_boulder: { skip: true } },
    });
    R.item("The cellar", "Under the BURNED TOWER: packed earth and rock, a ladder up.");
    return R;
  };

  // ================= The DANCE THEATER =================
  B.dance_theater = function () {
    const { R } = U.ugRoom("dance_theater", {
      wall: "jdtWall", H: 4,
      kind: (c, x, z) => z === 0 ? "wall" : z === 4 && c.c === "w" ? "stageFront" : c.c === "w" ? "panel" : "floor",
      floor: (c, x, z) => z <= 3 ? "jBoardsRed" : "nbBoards",
      draw: (k, R, x0, z0, x1, z1) => {
        if (k === "stageFront") { R.geo.box(x0, 0, z0, x1, 0.6, z1, { all: "nbBeam", top: "honey" }); R.solid(x0, z0, x1, z1); return true; }
        if (k === "panel") {
          R.geo.box(x0 + 0.1, 0, z0 + 0.55, x1 - 0.1, 1.9, z0 + 0.75, { all: "nbBeam", s: "jdtPanel", n: "jdtPanel" }); R.solid(x0 + 0.1, z0 + 0.5, x1 - 0.1, z0 + 0.8);
          return true;
        }
        return false;
      },
      at: { dance_theater_surf_guy: { name: "Gentleman" } },
    });
    R.geo.box(0, 0, S, R.W, 1.0, S + 0.03, { s: "jdtBand", all: null });
    R.item("Stage", "The DANCE THEATER's stage, red boards, where the KIMONO GIRLS dance; the audience's floor below it.");
    R.item("Fancy panels", "Gold folding panels, painted with flowers.");
    return R;
  };

  // ================= The ECRUTEAK GYM (MORTY's: the hidden walkway over the dark) =================
  const inDark = (x, z) => x >= 1 && x <= 8 && z >= 4 && z <= 13;
  B.ecruteak_gym = function () {
    const F = J.ecruteak_gym, stat = new Set(F.signs.filter(s => /Statue/.test(s.kind)).map(s => s.x + "," + s.z));
    const { R } = U.ugRoom("ecruteak_gym", {
      wall: "jegWall", H: 4.2, pitDepth: 0.06, pitFloor: "jegVoid",
      kind: (c, x, z) => stat.has(x + "," + z) ? "statue" : WALK.has(c.c) ? "floor" : "wall",
      floor: (c, x, z) => inDark(x, z) ? "jegVoid" : "nbBoards",
      draw: (k, R, x0, z0, x1, z1) => {
        if (k !== "statue") return false;
        gymStatue(R, (x0 + x1) / 2, z0 + 0.7, (F.signs.find(s => /Statue/.test(s.kind)) || { lines: [] }).lines);
        return true;
      },
    });
    R.item("The dark", "MORTY's GYM: a hall gone dark, a walkway you can't see over it. Step off it and you're back at the door.");
    return R;
  };

  // ================= Ecruteak's old houses =================
  B.ecruteak_lugia_house = () => X.jTrad("ecruteak_lugia_house", {
    scroll: ["A hanging scroll: a great silver bird over the sea, in ink."], window: ["Outside: ECRUTEAK CITY's old roofs, and the TIN TOWER over them."],
  });
  B.ecruteak_itemfinder_house = () => X.jTrad("ecruteak_itemfinder_house", {
    scroll: ["A hanging scroll: two towers, one of them in flames."], window: ["Outside: ECRUTEAK CITY's old roofs, and the BURNED TOWER."],
    at: { ecruteak_itemfinder_house_ecruteak_itemfinder_guy: { name: "Man" } },
    extra: R => {
      // The book open on the low table: ECRUTEAK's history.
      const book = J.ecruteak_itemfinder_house.objs.find(o => o.kind === "thing");
      R.geo.box(6.2, 0.42, 3.8, 6.9, 0.46, 4.3, { all: "linen", top: "bookOpen" });
      R.act([5.6, 3.2, 7.4, 4.9], { label: "Read", lines: book ? book.lines : ["A history of ECRUTEAK."] });
      R.item("History book", "An old book open on the table: the story of ECRUTEAK's two towers.");
    },
  });

  // ================= The TIN TOWER =================
  /** Whether a wall step is one of the TIN TOWER's rails: a step beside it hops over it. */
  function over(id, x, z) {
    const r = J[id].rows, at = (a, b) => (r[b] || "")[a] || "w";
    return at(x + 1, z) === "<" || at(x - 1, z) === ">" || at(x, z - 1) === "v" || at(x, z + 1) === "^";
  }
  function tin(id) {
    const { R } = U.ugRoom(id, {
      wall: "jttWall", H: 4.2,
      // (0.90) The tower's low rails are crossed from the step beside them (you hop over), so from 3F up its floors are one
      // after another across them; with walls there, 3F was as far as you got. Each is a gap in the wall with a gold sill.
      kind: (c, x, z) => WALK.has(c.c) || "<>v^".includes(c.c) ? "floor" : over(id, x, z) ? "sill" : "wall",
      floor: () => "jttFloor",
      draw: (k, R, x0, z0, x1, z1, x, z) => {
        if (k !== "sill") return false;
        const F = J[id], ew = "<".includes((F.rows[z] || "")[x + 1] || "w") || ">".includes((F.rows[z] || "")[x - 1] || "w");
        if (ew) for (const a of [x0 + 0.05, x1 - 0.17]) R.geo.box(a, 0, z0, a + 0.12, 0.1, z1, { all: "jttRail", top: "gold" });
        else for (const a of [z0 + 0.05, z1 - 0.17]) R.geo.box(x0, 0, a, x1, 0.1, a + 0.12, { all: "jttRail", top: "gold" });
        return true;
      },
      at: { tin_tower_1f_sage1: { name: "Sage" } },
    });
    R.item("The tower", "The TIN TOWER: red lacquered walls and gold, its floors of old boards, its ladders between them.");
    if (id === "tin_tower_9f") {
      // The way up to the roof, where HO-OH comes down: outdoors, so not a room of its own.
      const F = J[id], w = F.warps.find(w => !w.to && F.rows[w.z][w.x] === "u");
      if (w) {
        const x0 = w.x * S, z0 = w.z * S, z1 = z0 + S;
        for (let i = 0; i < 4; i++) R.geo.box(x0, 0, z1 - (i + 1) * S / 4, x0 + S, (i + 1) * 0.28, z1 - i * S / 4, { top: "jdsStep", s: "jdsRiser", all: "jdsRiser", bottom: null });
        R.act([x0 - 0.3, z0 - 0.3, x0 + S + 0.3, z1 + 0.3], { label: "Look", lines: ["Stairs up to the roof, open to the sky."] });
      }
    }
    return R;
  }
  for (let f = 1; f <= 9; f++) B["tin_tower_" + f + "f"] = () => tin("tin_tower_" + f + "f");

  // ================= MOOMOO FARM =================
  B.route39_farmhouse = () => X.jHouse("route39_farmhouse", {
    paper: "jPlasterSand", wain: "nbCedar", floor: "nbBoards", rug: "nbSage", picture: "jPicFlowers", pictureLines: ["The farm's MILTANK in a field of flowers."],
    window: ["Outside: ROUTE 39's pastures, the MILTANK grazing."], kitchen: ["Bottles of MOOMOO MILK, lined up by the sink."], mirror: true,
    at: { route39_farmhouse_pokefan_m__dairy_farmer: { name: "Farmer" }, route39_farmhouse_pokefan_f__snore_farmer: { name: "Farmer's wife" } },
  });
  B.route39_barn = function () {
    const { R } = U.ugRoom("route39_barn", {
      wall: "jbnWall", H: 3.6,
      kind: (c, x, z) => z === 0 ? "wall" : c.c === "w" ? "fence" : "floor",
      floor: () => "jbnHay",
      draw: (k, R, x0, z0, x1, z1) => {
        if (k !== "fence") return false;
        R.geo.box(x0, 0, z0 + 0.6, x1, 1.1, z0 + 0.9, { all: "jbnFence", top: "jbnFence" });
        for (const px of [x0 + 0.05, x1 - 0.2]) R.geo.box(px, 0, z0 + 0.55, px + 0.15, 1.2, z0 + 0.95, "honey");
        R.solid(x0, z0 + 0.55, x1, z0 + 0.95);
        return true;
      },
      at: { route39_barn_twin1: { name: "Twin", lines: ["MOOMOO is sick...", "She needs lots of BERRIES."] }, route39_barn_twin2: { name: "Twin", lines: ["MOOMOO is sick...", "She needs lots of BERRIES."] } },
    });
    // MOOMOO: feed her BERRIES (in the game).
    for (const a of R.acts) if (a.lines && /cry is weak/.test(a.lines[0])) { a.label = "Feed"; a.use = "moomoo"; a.lines = ["...Moo...", "Its cry is weak...", "Give a BERRY to MILTANK?"]; }
    R.item("Barn", "Straw underfoot, wooden walls, a fence across the barn: MOOMOO, the sick MILTANK, in her stall.");
    return R;
  };
})();
