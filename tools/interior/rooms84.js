// ---------- 0.83.0 (John's 28 Nov 17:24, batch 4): the GOLDENROD UNDERGROUND ----------
// Its two ways in from the city (the little rooms of Crystal's switch room map, their stairs down), the tunnel and its
// shops (the BARGAIN SHOP, the HERB SHOP, the HAIRCUT BROTHERS' SALON) and its trainers, the room behind its basement
// door, TEAM ROCKET's switch room (its shutters the game's to shut and open, as its switches are set:
// JohtoRooms.java), and the warehouse, up to the DEPT. STORE's stockroom. Each step for step on Crystal's (a step a
// block and a half), from Crystal's own blocks: its stone walls and blue brick floors, its planters, the tunnel's
// green stalls.
(function () {
  const J = J80, X = window.J80H, S = 1.5, B = BUILD;
  const reg = (k, w, h, draw, m) => { TEXDEF[k] = [w, h, draw]; MATDEF[k] = Object.assign({ tex: k, per: 1 }, m || {}); };
  const fill = (P, r, c, k) => { for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) P.set(x, y, shadec(hx(c), (r() - 0.5) * k)); };

  // ================= Materials =================
  reg("jugPink", 16, 16, (P, r) => { fill(P, r, "#F6DCE2", 0.01); for (let i = 0; i < 16; i++) { P.set(i, (i + 4) % 16, hx("#E8B4C2")); P.set(i, (i + 5) % 16, hx("#E8B4C2")); } });
  reg("jugBlue", 16, 16, (P, r) => {
    fill(P, r, "#8EA6E8", 0.015);
    for (const y of [0, 8]) P.rect(0, y, 16, 1, hx("#B8C8F4"));
    for (const [x, y] of [[0, 1], [8, 1], [4, 9], [12, 9]]) P.rect(x, y, 1, 7, hx("#B8C8F4"));
  });
  reg("jugStone", 16, 16, (P, r) => {
    fill(P, r, "#A4A8B0", 0.02); P.rect(0, 0, 16, 1, hx("#C8CCD4")); P.rect(0, 15, 16, 1, hx("#6E727A")); P.rect(0, 0, 1, 16, hx("#C8CCD4")); P.rect(15, 0, 1, 16, hx("#6E727A"));
    for (const [x, y] of [[2, 2], [13, 2], [2, 13], [13, 13]]) P.set(x, y, hx("#5A5E66"));
  });
  reg("jugCheck", 32, 32, (P, r) => { for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) P.set(x, y, shadec(hx(((x >> 3) + (y >> 3)) % 2 ? "#C8C4BA" : "#F0EADC"), (r() - 0.5) * 0.02)); }, { per: 2 });
  reg("jugSwitch", 8, 12, (P, r) => { fill(P, r, "#3E5EB8", 0); P.rect(1, 1, 6, 10, hx("#5A7AD4")); P.rect(3, 2, 2, 5, hx("#E8E8EC")); P.rect(2, 8, 4, 2, hx("#F2C230")); }, { fit: true, glow: 0.2 });
  reg("jugDoor", 32, 32, (P, r) => {
    fill(P, r, "#3E5EB8", 0); P.rect(15, 0, 2, 32, hx("#2A3E80"));
    for (const cx of [8, 24]) { P.disc(cx, 14, 6, hx("#7E9AE0")); P.ring(cx, 14, 6, hx("#C8D4F4")); }
  }, { fit: true });
  reg("jugRail", 16, 16, (P, r) => { fill(P, r, "#4A4E58", 0.02); for (let x = 1; x < 16; x += 3) P.rect(x, 6, 1, 4, hx("#2A2E36")); });
  reg("jugStall", 16, 16, (P, r) => { fill(P, r, "#6E9A4E", 0.03); P.rect(0, 0, 16, 2, hx("#8EBA66")); P.rect(0, 13, 16, 3, hx("#4E7034")); });
  reg("jugSign", 32, 16, (P, r) => { fill(P, r, "#F4F4F2", 0); P.rect(0, 0, 32, 1, hx("#D2504A")); P.rect(0, 15, 32, 1, hx("#D2504A")); P.text("NO ENTRY", 1, 5, hx("#D2504A")); }, { fit: true });

  // ================= The pieces =================
  const cell = (F, x, z) => { const i = F.ids[z][x]; return { b: i >> 2, q: i & 3, c: F.rows[z][x] }; };
  // How far down each part is (the way up or down between them).
  const LEVEL = { goldenrod_underground_north: 0, goldenrod_underground_south: 0, goldenrod_underground: -1, goldenrod_underground_basement: -1,
    goldenrod_underground_switch_room: -2, goldenrod_underground_warehouse: -2, goldenrod_dept_store_b1f: -1 };
  const WALK = new Set([".", "X", "u", "P"]);
  // ((0.84) A tower's floors: how high each is, by its floor's name.)
  const fno = f => { const m = /^(B?)(\d+)F/.exec(f || ""); return !m ? 0 : m[1] ? -+m[2] : +m[2]; };
  const levelOf = id => id in LEVEL ? LEVEL[id] : J[id] ? fno(J[id].floor) : 0;
  /** Where you come out by a way in another room (its step tx, tz): on it, if it's just floor (where you land, falling
   *  through a hole); else the floor beside it, facing away. */
  function outBy(to, tx, tz) {
    const T = J[to];
    const free = (x, z) => x >= 0 && z >= 0 && x < T.W && z < T.D && T.rows[z][x] === ".";
    if (free(tx, tz)) return { x: (tx + 0.5) * S, z: (tz + 0.5) * S, yaw: FACE.n };
    for (const [dx, dz, f] of [[0, 1, "s"], [0, -1, "n"], [1, 0, "e"], [-1, 0, "w"]]) if (free(tx + dx, tz + dz)) return { x: (tx + dx + 0.5) * S, z: (tz + dz + 0.5) * S, yaw: FACE[f] };
    return { x: (tx + 0.5) * S, z: (tz + 0.5) * S, yaw: FACE.s };
  }
  /** A way to another room on a step: stairs (up or down), a door in a wall, a mat at the bottom edge. */
  function wayTo(C, ws, o) {
    const { F, R, G, D, id } = C, w = ws[0], xs = ws.map(v => v.x), xa = Math.min(...xs), xb = Math.max(...xs) + 1, z = w.z;
    const x0 = xa * S, x1 = xb * S, z0 = z * S, z1 = z0 + S;
    const spawn = w.tx != null ? outBy(w.to, w.tx + (ws.length > 1 ? 0 : 0), w.tz) : (J[w.to] ? { x: J[w.to].W * S / 2, z: J[w.to].D * S / 2, yaw: FACE.s } : null);
    if (!spawn) return;
    let box;
    const c = F.rows[z][xa];
    if (c === "p") {
      // ((0.84) A hole: you drop through it, or (the GYM's) fall back to the start.)
      const dep = o.pitDepth == null ? 1.6 : o.pitDepth;
      G.box(x0, -dep - 0.1, z0, x1, -dep, z1, { top: o.pitFloor || "jdsWell", all: "jdsWell", bottom: null });
      if (dep > 0.6) { G.box(x0, -dep, z0 - 0.02, x1, 0, z0, { s: "jdsWell", all: null }); G.box(x0, -dep, z1, x1, 0, z1 + 0.02, { n: "jdsWell", all: null });
        G.box(x0 - 0.02, -dep, z0, x0, 0, z1, { e: "jdsWell", all: null }); G.box(x1, -dep, z0, x1 + 0.02, 0, z1, { w: "jdsWell", all: null }); }
      box = { x0: x0 + 0.2, z0: z0 + 0.2, x1: x1 - 0.2, z1: z1 - 0.2 };
    } else if (c === "P") {
      // ((0.84) A warp panel (the TIN TOWER's): step on it and you're on its partner.)
      G.box(x0 + 0.1, 0, z0 + 0.1, x1 - 0.1, 0.06, z1 - 0.1, { top: o.padMat || "jttPad", all: "steel", bottom: null });
      box = { x0: x0 + 0.3, z0: z0 + 0.3, x1: x1 - 0.3, z1: z1 - 0.3 };
      R.item("Warp panels", "Panels in the floor: step on one and you're on its partner.");
    } else if (c === "u") {
      const up = levelOf(w.to) > levelOf(id);
      if (up) {
        for (let i = 0; i < 4; i++) G.box(x0, 0, z1 - (i + 1) * S / 4, x1, (i + 1) * 0.28, z1 - i * S / 4, { top: "jdsStep", s: "jdsRiser", all: "jdsRiser", bottom: null });
        G.box(x0 - 0.08, 0, z0 - 0.12, x1 + 0.08, 2.9, z0, { s: "jdsWell", all: o.wall });
        G.box(x0 - 0.12, 2.7, z0 - 0.12, x1 + 0.12, 2.95, z0 + 0.1, o.wall);
        R.item("Stairs up", "A flight of steps up, into the dark: walk onto them to go up.");
      } else {
        for (let i = 0; i < 4; i++) G.box(x0, -2.2, z1 - (i + 1) * S / 4, x1, -(i + 1) * 0.3, z1 - i * S / 4, { top: "jdsStep", s: "jdsRiser", all: "jdsWell", bottom: null });
        G.box(x0, -2.2, z0 - 0.05, x1, 0, z0, { s: "jdsWell", all: null }); G.box(x0 - 0.05, -2.2, z0, x0, 0, z1, { e: "jdsWell", all: null }); G.box(x1, -2.2, z0, x1 + 0.05, 0, z1, { w: "jdsWell", all: null });
        G.box(x0 - 0.1, 0, z0 - 0.1, x1 + 0.1, 0.9, z0, "steel"); G.box(x0 - 0.1, 0, z0, x0, 0.9, z1 - 0.4, "steel"); G.box(x1, 0, z0, x1 + 0.1, 0.9, z1 - 0.4, "steel");
        R.item("Stairs down", "Steps down through a hole in the floor, a steel rail round it: walk onto them to go down.");
      }
      box = { x0: x0 + 0.2, z0: z0 + 0.15, x1: x1 - 0.2, z1: z1 - 0.15 };
    } else if (z === F.D - 1) {
      // A mat at the bottom edge: walk off it, south, to the room it goes to.
      G.box(x0, 0, z0, x1, 0.03, D, { top: "jdsRunner", all: "cap", bottom: null });
      box = { x0, z0: z0 + 0.6, x1, z1: D + 0.6 };
      R.warps.push({ test: (p, input) => input.down && p.x > x0 && p.x < x1 && p.z > z0 + 0.6, to: w.to, spawn, fx: "fade" });
      R._boxes.push(Object.assign({ to: w.to, spawn }, box));
      return;
    } else {
      // A door in a wall, opening onto the floor beside it.
      const south = z + 1 < F.D && WALK.has(F.rows[z + 1][xa]) && F.rows[z + 1][xa] !== "X";
      G.box(x0, 0, z0, x1, C.Hh, z1, { all: o.wall, top: "cap", bottom: null }); R.solid(x0, z0, x1, z1);
      const pz = south ? z1 : z0;
      G.box(x0 + 0.1, 0, south ? pz : pz - 0.03, x1 - 0.1, 2.3, south ? pz + 0.03 : pz, { [south ? "s" : "n"]: o.door || "jugDoor", all: "steel" });
      G.box(x0 + 0.02, 2.3, south ? pz : pz - 0.08, x1 - 0.02, 2.45, south ? pz + 0.08 : pz, "steel");
      box = south ? { x0: x0 + 0.15, z0: z1 - 0.3, x1: x1 - 0.15, z1: z1 + 0.5 } : { x0: x0 + 0.15, z0: z0 - 0.5, x1: x1 - 0.15, z1: z0 + 0.3 };
      R.item("Doors", "A pair of steel doors in the wall: walk into them to go through.");
    }
    const bx = Object.assign({ to: w.to, spawn }, box);
    if (o.needs && o.needs[w.to]) bx.needs = o.needs[w.to];
    R._boxes.push(bx);
    if (bx.needs) R.act([box.x0 - 0.3, box.z0 - 0.3, box.x1 + 0.3, box.z1 + 0.3], { label: "Look", lines: o.locked || ["The door's locked..."] });
    else R.warps.push({ test: p => p.x > box.x0 && p.x < box.x1 && p.z > box.z0 && p.z < box.z1, to: w.to, spawn, fx: "fade" });
  }

  /** A room of the UNDERGROUND, step for step: o.kind(cell) says what each step is; o.floor(cell) its floor. */
  function ugRoom(id, o) {
    const F = J[id], W = F.W * S, D = F.D * S, Hh = o.H || 3.4;
    const R = new Room(id, { name: F.name, floor: F.floor, paper: o.wall, W, D, H: Hh });
    const G = R.geo;
    R.balls = []; R._boxes = []; R._floors = [[0, 0, W, D]];
    const C = { F, R, G, W, D, Hh, id };
    const kinds = []; for (let z = 0; z < F.D; z++) { kinds.push([]); for (let x = 0; x < F.W; x++) kinds[z].push(o.kind(cell(F, x, z), x, z)); }
    C.kinds = kinds;
    R.solid(-5, -5, W + 5, 0); R.solid(-5, -5, 0, D + 5); R.solid(W, -5, W + 5, D + 5); R.solid(-5, D, W + 5, D + 5);
    // The floor, a row's run of one material at a time (none under stairs down).
    const downAt = new Set(F.warps.filter(w => w.to && (F.rows[w.z][w.x] === "u" && levelOf(w.to) < levelOf(id) || F.rows[w.z][w.x] === "p")).map(w => w.x + "," + w.z));
    for (let z = 0; z < F.D; z++) {
      let a = 0, m = null;
      for (let x = 0; x <= F.W; x++) {
        const k = x < F.W && !downAt.has(x + "," + z) ? o.floor(cell(F, x, z), x, z) : null;
        if (k !== m) { if (m) G.box(a * S, -0.35, z * S, x * S, 0, z * S + S, { top: m, all: "cap", bottom: null }); a = x; m = k; }
      }
    }
    // The walls (full height), a row's run at a time; the rest, each its own.
    for (let z = 0; z < F.D; z++) {
      let a = null;
      for (let x = 0; x <= F.W; x++) {
        const k = x < F.W ? kinds[z][x] : null;
        if (k === "wall" && a == null) a = x;
        if (k !== "wall" && a != null) { G.box(a * S, 0, z * S, x * S, Hh, z * S + S, { all: o.wall, top: "cap", bottom: null }); R.solid(a * S, z * S, x * S, z * S + S); a = null; }
      }
    }
    for (let z = 0; z < F.D; z++) for (let x = 0; x < F.W; x++) {
      const k = kinds[z][x], x0 = x * S, z0 = z * S, x1 = x0 + S, z1 = z0 + S;
      if (k === "planter" || k === "flowers") {
        G.box(x0 + 0.08, 0, z0 + 0.08, x1 - 0.08, 0.75, z1 - 0.08, { all: "jPlanter", top: k === "flowers" ? "jFlowerBed" : "leafSolid" });
        if (k === "planter") leafyBall(G, x0 + S / 2, 0.75, z0 + S / 2, 0.62, 0.55, "leaf", "leafSolid");
        R.solid(x0 + 0.08, z0 + 0.08, x1 - 0.08, z1 - 0.08);
      } else if (k === "hedge") {
        G.box(x0 + 0.1, 0, z0 + 0.1, x1 - 0.1, 0.6, z1 - 0.1, { all: "jPlanter", top: "leafSolid" });
        G.box(x0 + 0.15, 0.6, z0 + 0.15, x1 - 0.15, 1.6, z1 - 0.15, { all: "leafSolid", top: "leafSolid" });
        R.solid(x0 + 0.1, z0 + 0.1, x1 - 0.1, z1 - 0.1);
      } else if (k === "stall") {
        G.box(x0, 0, z0, x1, o.stallH || 1.05, z1, { all: "jugStall", top: o.stallTop || "jdsTop" }); R.solid(x0, z0, x1, z1);
      } else if (k === "pillar") {
        G.box(x0 + 0.12, 0, z0 + 0.12, x1 - 0.12, 1.25, z1 - 0.12, { all: "jugStone", top: "jugStone" }); R.solid(x0 + 0.12, z0 + 0.12, x1 - 0.12, z1 - 0.12);
      } else if (o.draw && o.draw(k, R, x0, z0, x1, z1, x, z)) {
        // (the room's own)
      } else if (k === "crate") {
        G.box(x0 + 0.06, 0, z0 + 0.06, x1 - 0.06, 1.4, z1 - 0.06, "jdsCrate"); R.solid(x0 + 0.06, z0 + 0.06, x1 - 0.06, z1 - 0.06);
      }
    }
    if (kinds.some(r => r.includes("planter") || r.includes("flowers"))) R.item("Planters", "Wooden planters of shrubs and flowers, where Crystal's are.");
    if (kinds.some(r => r.includes("hedge"))) R.item("Hedges", "Clipped green hedges in wooden planters along the tunnel's walls.");
    if (kinds.some(r => r.includes("stall"))) R.item("Stalls", "The shops' green stalls, the shopkeepers behind them.");
    if (kinds.some(r => r.includes("crate"))) {
      R.item("Crates", "Wooden crates of stock, where Crystal's warehouse has them.");
      for (let z = 0; z < F.D; z++) for (let x = 0; x < F.W; x++) if (kinds[z][x] === "crate" && (x === 0 || kinds[z][x - 1] !== "crate") && (z === 0 || kinds[z - 1][x] !== "crate"))
        R.act([x * S - 0.5, z * S - 0.5, x * S + S + 0.5, z * S + S + 0.5], { label: "Look", lines: ["Crates, stacked high. They're full of stock."] });
    }
    // The ways out and through.
    const groups = {};
    // ((0.84) Only a way you can walk onto: stairs, a ladder, a hole, a door, a panel, a mat at the edge. Crystal's other
    // warps are only where you land.)
    for (const w of F.warps) {
      if (!w.to) continue;
      const c = F.rows[w.z][w.x];
      if (!"uXpSP".includes(c) && w.z !== F.D - 1) continue;
      const k = w.to + ":" + w.z + ":" + (c === "P" ? w.x : "");
      (groups[k] = groups[k] || []).push(w);
    }
    // (Each run of steps side by side, one way: a row of holes with floor between them is that many holes.)
    for (const ws of Object.values(groups)) {
      ws.sort((a, b) => a.x - b.x);
      let run = [ws[0]];
      for (const w of ws.slice(1)) { if (w.x === run[run.length - 1].x + 1) run.push(w); else { wayTo(C, run, o); run = [w]; } }
      wayTo(C, run, o);
    }
    const ex = F.warps.filter(w => !w.to && w.side === "s").map(w => w.x);
    if (ex.length) doormat(R, Math.min(...ex) * S, (Math.max(...ex) + 1) * S, { to: "town", mat: "matGate" });
    // Crystal's signs: a hidden item (look there), a switch, a sign on a wall.
    for (const s of F.signs) {
      const x0 = s.x * S, z0 = s.z * S, rect = [x0 - 0.3, z0 - 0.3, x0 + S + 0.3, z0 + S + 0.9];
      if (s.hidden) { R.act(rect, { label: "Look", lines: ["There's something here!"], use: "hidden:" + s.hidden + ":" + s.key }); continue; }
      const sw = /^(?:Switch(\d)|(Emergency)Switch)Script$/.exec(s.kind);
      if (sw) {
        const n = sw[1] || "E", label = sw[1] ? "SWITCH " + sw[1] : "EMERGENCY";
        const fz = z0 + S;
        G.box(x0 + 0.45, 1.0, fz, x0 + S - 0.45, 1.9, fz + 0.06, { s: "jugSwitch", all: "steel" });
        R.act([x0 - 0.3, fz - 0.2, x0 + S + 0.3, fz + 1.2], { label: "Use", lines: ["It's labeled " + label + "."], use: "ugswitch:" + n, run: async say => {
          const on = window.J84_SW[n];
          const pick = await say([{ text: "It's labeled " + label + "." }, { text: on ? "It's ON. Turn it OFF?" : "It's OFF. Turn it ON?", ask: ["YES", "NO"] }]);
          if (pick === 0) window.J84_SW[n] = !on;
        } });
        R.item("Switches", "TEAM ROCKET's switches, on the walls: they work the shutters between the passages.");
        continue;
      }
      if (s.lines.length) {
        if (/NoEntry/.test(s.kind)) G.box(x0 + 0.1, 1.3, z0 + S, x0 + S - 0.1, 2.0, z0 + S + 0.04, { s: "jugSign", all: "steel" });
        R.act(rect, { label: "Read", lines: s.lines });
      }
    }
    X.people(R, F, (x, z) => [(x + 0.5) * S, (z + 0.5) * S], { at: o.at || {} });
    for (const n of R.npcs) if ((o.clerks || []).includes(n.key)) n.role = "clerk";
    const st = F.warps.find(w => !w.to && w.side === "s") || F.warps.find(w => w.to);
    R.spawn = o.spawn || (st && !st.to ? { x: (st.x + 0.5) * S, z: D - 1.4, yaw: FACE.n } : st ? outBy(id, st.x, st.z) : { x: W / 2, z: D / 2, yaw: FACE.n });
    R.item(F.name + ": " + F.floor, "Crystal's, a step a block and a half.");
    return { R, C };
  }
  window.J84_SW = window.J84_SW || {};
  window.J84 = { ugRoom, outBy, cell };

  // ----- The ways in: pink tiles, a blue floor round the stairs down, planters (and the north one's stone pillars) -----
  const ENTRANCE = {
    wall: "jugStone",
    kind: (c, x, z) => WALK.has(c.c) ? "floor" : z === 0 ? "wall" : [0x10, 0x1a].includes(c.b) ? "pillar" : [0x0d, 0x0a, 0x08].includes(c.b) ? "flowers"
      : [0x0f, 0x13, 0x0b, 0x11, 0x02].includes(c.b) ? "planter" : "wall",
    floor: (c) => [0x2d, 0x29, 0x28, 0x10, 0x1a, 0x1c, 0x3c].includes(c.b) ? "jugBlue" : "jugPink",
  };
  B.goldenrod_underground_north = () => ugRoom("goldenrod_underground_north", ENTRANCE).R;
  B.goldenrod_underground_south = () => ugRoom("goldenrod_underground_south", ENTRANCE).R;

  // ----- The tunnel: checked tiles, concrete walls, hedges, the shops' green stalls -----
  B.goldenrod_underground = () => ugRoom("goldenrod_underground", {
    wall: "jdsB1Wall", H: 3.4,
    kind: (c) => WALK.has(c.c) ? "floor" : c.c === "k" ? "stall" : [0x3a, 0x38, 0x33].includes(c.b) ? "hedge" : "wall",
    floor: () => "jugCheck",
    // (Its basement door: open once TEAM ROCKET would have come and gone (the GLACIERBADGE), Crystal's BASEMENT KEY
    // being theirs: Game.meets("basement_open").)
    needs: { goldenrod_underground_basement: "basement_open" },
    clerks: ["goldenrod_underground_bitter_merchant"],
    at: {
      goldenrod_underground_bargain_merchant: { name: "Merchant", lines: ["Hiya! Care to see some bargains?", "I sell rare items that nobody else carries--but only one of each item."] },
      goldenrod_underground_bitter_merchant: { name: "Herb seller", lines: ["Hello, dear.", "I sell inexpensive herbal medicine.", "They're good, but a trifle bitter."] },
      goldenrod_underground_older_haircut_brother: { name: "Older brother" }, goldenrod_underground_younger_haircut_brother: { name: "Younger brother" },
    },
  }).R;
  B.goldenrod_underground_basement = () => ugRoom("goldenrod_underground_basement", {
    wall: "jdsB1Wall", H: 3.4, stallTop: "leafSolid", stallH: 1.6,
    kind: (c) => WALK.has(c.c) ? "floor" : c.c === "k" ? "stall" : "wall",
    floor: () => "jugCheck",
  }).R;

  // ----- The switch room: stone walls, blue brick passages, the shutters' rails in the floor, the switches -----
  // Crystal's eleven shutters (the steps each closes): 1 to 6 a block across a wall, 7 to 11 a step's gap in one.
  const UG_DOORS = [[16, 6, 2, 2], [10, 6, 2, 2], [2, 6, 2, 2], [2, 10, 2, 2], [10, 10, 2, 2], [16, 10, 2, 2], [12, 8, 1, 2], [6, 8, 1, 2], [12, 12, 1, 2], [6, 12, 1, 2], [18, 12, 1, 2]];
  window.J84_DOORS = UG_DOORS;
  B.goldenrod_underground_switch_room = function () {
    const { R, C } = ugRoom("goldenrod_underground_switch_room", {
      wall: "jugStone", H: 3.4,
      kind: (c) => WALK.has(c.c) ? "floor" : c.b === 0x17 ? "wall" : "wall",
      floor: () => "jugBlue",
      door: "jugDoor",
    });
    for (const [x, z, w, d] of UG_DOORS) {
      // The shutter's rails: a steel track in the floor at both edges of its gap.
      const x0 = x * S, z0 = z * S, x1 = (x + w) * S, z1 = (z + d) * S;
      if (w === 2) { R.geo.box(x0, 0, z0, x1, 0.03, z0 + 0.2, { top: "jugRail", all: "steel", bottom: null }); R.geo.box(x0, 0, z1 - 0.2, x1, 0.03, z1, { top: "jugRail", all: "steel", bottom: null }); }
      else { R.geo.box(x0, 0, z0, x0 + 0.2, 0.03, z1, { top: "jugRail", all: "steel", bottom: null }); R.geo.box(x1 - 0.2, 0, z0, x1, 0.03, z1, { top: "jugRail", all: "steel", bottom: null }); }
    }
    R.item("Shutters", "Steel shutters in the gaps between the passages, rising out of the floor as the switches are set (in the game).");
    return R;
  };
  B.goldenrod_underground_warehouse = () => ugRoom("goldenrod_underground_warehouse", {
    wall: "jdsB1Wall", H: 3.6,
    kind: (c) => WALK.has(c.c) ? "floor" : c.b === 0x0b ? "crate" : "wall",
    floor: () => "jdsB1Floor",
  }).R;

  // The DEPT. STORE's stockroom: its hatch now goes down to the warehouse.
  const b1f = B.goldenrod_dept_store_b1f;
  B.goldenrod_dept_store_b1f = function () {
    const R = b1f(), F = J.goldenrod_dept_store_b1f, w = F.warps.find(w => w.to === "goldenrod_underground_warehouse");
    if (w) {
      const x0 = w.x * S, z0 = w.z * S, spawn = outBy(w.to, w.tx, w.tz);
      R.acts = R.acts.filter(a => !(a.lines && /hatch/.test(a.lines[0])));
      R._boxes.push({ x0: x0 + 0.25, z0: z0 + 0.25, x1: x0 + S - 0.25, z1: z0 + S - 0.25, to: w.to, spawn });
      R.warps.push({ test: p => p.x > x0 + 0.25 && p.x < x0 + S - 0.25 && p.z > z0 + 0.25 && p.z < z0 + S - 0.25, to: w.to, spawn, fx: "fade" });
      R.item("Hatch", "A hatch in the floor, a ladder down to the UNDERGROUND's warehouse.");
    }
    return R;
  };
})();
