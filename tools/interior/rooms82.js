// ---------- 0.82.0 (John's 28 Nov 17:24, batch 3): GOLDENROD's DEPT. STORE (its six floors, its elevator, B1F's
// stockroom), the RADIO TOWER (five floors), and the northeast house that talks about PP ----------
// Each step for step on Crystal's (tools/johto80.py reads them, a step a block and a half): the back wall's face where
// Crystal's wall row ends (its windows, its signs, the stairs set into it, the elevator's doors), and what's on each
// floor where Crystal has it, worked out from Crystal's own blocks (its counters, its shelves of POKé BALLS, its
// glass cases, the RADIO TOWER's studios behind their glass). In GOLDENROD's own looks: the DEPT. STORE cream and
// gold, the RADIO TOWER rose and steel.
(function () {
  const J = J80, X = window.J80H, S = 1.5;
  const reg = (k, w, h, draw, m) => { TEXDEF[k] = [w, h, draw]; MATDEF[k] = Object.assign({ tex: k, per: 1 }, m || {}); };
  const fill = (P, r, c, k) => { for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) P.set(x, y, shadec(hx(c), (r() - 0.5) * k)); };

  // ================= Materials =================
  // The DEPT. STORE: cream tiles, a gold diamond where four meet (GOLDENROD's gold); apricot walls, big windows; the
  // counters cream with a gold stripe and honey tops.
  reg("jdsFloor", 32, 32, (P, r) => {
    for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) P.set(x, y, shadec(hx(x % 16 === 0 || y % 16 === 0 ? "#D9C69A" : "#F4E8C8"), (r() - 0.5) * 0.02));
    for (const cx of [0, 16, 32]) for (const cy of [0, 16, 32]) for (let d = -2; d <= 2; d++) for (let e = -(2 - Math.abs(d)); e <= 2 - Math.abs(d); e++) P.set(cx + d, cy + e, hx("#E0B040"));
  }, { per: 2 });
  reg("jdsWall", 16, 16, (P, r) => { fill(P, r, "#F4DCB8", 0.012); P.rect(0, 15, 16, 1, hx("#E6C89C")); });
  reg("jdsRail", 16, 16, (P, r) => { fill(P, r, "#D4A640", 0.02); P.rect(0, 0, 16, 2, hx("#EAC560")); P.rect(0, 14, 16, 2, hx("#A87E28")); });
  reg("jdsWin", 16, 16, (P, r) => {
    for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) P.set(x, y, mixc(hx("#D6ECFA"), hx("#9CCAEA"), y / 16));
    for (let i = 0; i < 6; i++) P.set(3 + i, 9 - i, hx("#F4FAFF")), P.set(4 + i, 9 - i, hx("#F4FAFF"));
  }, { glow: 0.3 });
  reg("jdsCounter", 16, 16, (P, r) => { fill(P, r, "#F2E8D6", 0.01); P.rect(0, 3, 16, 2, hx("#D4A640")); P.rect(0, 13, 16, 3, hx("#8A6A3A")); });
  reg("jdsTop", 16, 16, (P, r) => fill(P, r, "#D9A86A", 0.02));
  reg("jdsSide", 16, 16, (P, r) => { fill(P, r, "#F2EEE6", 0.01); P.rect(0, 14, 16, 2, hx("#D4A640")); });
  // The 2F's POKé BALLs on show; the 4F's glass cases of bottles (the vitamins); the 5F's TMs under glass; the tall
  // blue shelving of the TRAINER'S MARKET and the BATTLE COLLECTION.
  reg("jdsBalls", 16, 16, (P, r) => {
    fill(P, r, "#F2EEE6", 0.01); P.rect(0, 7, 16, 1, hx("#C8BCA8")); P.rect(0, 14, 16, 2, hx("#D4A640"));
    for (const y of [2, 9]) for (const x of [1, 6, 11]) { P.rect(x, y, 4, 2, hx("#E2484A")); P.rect(x, y + 2, 4, 2, hx("#F8F8F8")); P.set(x + 1, y + 1, hx("#2A2A2A")); P.set(x + 2, y + 2, hx("#2A2A2A")); }
  });
  reg("jdsVit", 16, 16, (P, r) => {
    fill(P, r, "#BFD8E8", 0.01); P.rect(0, 0, 16, 1, hx("#8A93A0")); P.rect(0, 7, 16, 1, hx("#8A93A0")); P.rect(0, 15, 16, 1, hx("#8A93A0"));
    for (const y of [2, 9]) for (let x = 1; x < 15; x += 3) { P.rect(x, y, 2, 5, hx(["#E2484A", "#3F6FD0", "#F2C230", "#5DBB63", "#9C6ADE"][(x + y) % 5])); P.set(x, y, hx("#F8F8F8")); }
  });
  reg("jdsTms", 16, 16, (P, r) => {
    fill(P, r, "#C8DCE8", 0.01); P.rect(0, 0, 16, 1, hx("#8A93A0")); P.rect(0, 15, 16, 1, hx("#8A93A0"));
    for (const y of [2, 8]) for (const x of [1, 6, 11]) { P.disc(x + 2, y + 2.5, 2.2, hx(["#F2C230", "#E2484A", "#5AA0E0"][(x + y) % 3])); P.set(x + 2, y + 2, hx("#FFFFFF")); }
  });
  reg("jdsTall", 16, 16, (P, r) => {
    fill(P, r, "#4E74B4", 0.015); for (const y of [0, 5, 10, 15]) P.rect(0, y, 16, 1, hx("#7EA2DC"));
    for (const y0 of [1, 6, 11]) for (let x = 1; x < 15; x += 3) P.rect(x, y0, 2, 4, hx(["#F2EEE6", "#F2C230", "#E2484A", "#5DBB63"][(x + y0) % 4]));
  });
  reg("jdsBench", 16, 16, (P, r) => { fill(P, r, "#E89AAE", 0.02); P.rect(0, 7, 16, 1, hx("#C87890")); P.rect(7, 0, 1, 16, hx("#C87890")); });
  reg("jdsRunner", 16, 16, (P, r) => { fill(P, r, "#C8443A", 0.02); P.rect(0, 0, 1, 16, hx("#E0B040")); P.rect(15, 0, 1, 16, hx("#E0B040")); });
  // The elevator: brushed-gold doors, the arrows lit over them, the buttons by them.
  reg("jdsLift", 16, 32, (P, r) => {
    for (let y = 0; y < 32; y++) for (let x = 0; x < 16; x++) P.set(x, y, shadec(hx("#D8C08A"), ((x * 7 + y) % 5 ? 0 : 0.05) + (r() - 0.5) * 0.02));
    P.rect(7, 0, 2, 32, hx("#8A7440")); P.rect(0, 0, 16, 1, hx("#8A7440"));
  }, { fit: true });
  reg("jdsFrame", 16, 16, (P, r) => fill(P, r, "#A88A4A", 0.02));
  reg("jdsLamp", 16, 8, (P, r) => { fill(P, r, "#2A2A2A", 0); for (let i = 0; i < 3; i++) { P.rect(4 - i, 2 + i, 1 + 2 * i, 1, hx("#F2C230")); P.rect(12 - i, 5 - i, 1 + 2 * i, 1, hx("#F2C230")); } }, { fit: true, glow: 0.8 });
  reg("jdsButtons", 8, 16, (P, r) => { fill(P, r, "#B8BCC4", 0); for (let y = 2; y < 15; y += 3) P.rect(3, y, 2, 2, hx(y === 8 ? "#F2C230" : "#5A6070")); }, { fit: true });
  reg("jdsBoard", 32, 24, (P, r) => {
    fill(P, r, "#2E3A5A", 0); P.rect(0, 0, 32, 1, hx("#D4A640")); P.rect(0, 23, 32, 1, hx("#D4A640"));
    for (let i = 0; i < 6; i++) { P.text((6 - i) + "F", 2, 2 + i * 3.5 | 0, hx("#F2C230")); P.rect(11, 4 + (i * 3.5 | 0), 18, 1, hx("#C8D0E0")); }
  }, { fit: true, glow: 0.3 });
  reg("jdsStep", 16, 16, (P, r) => { fill(P, r, "#D9A86A", 0.02); P.rect(0, 0, 16, 2, hx("#EAC08A")); });
  reg("jdsRiser", 16, 16, (P, r) => fill(P, r, "#F2E8D6", 0.01));
  reg("jdsWell", 16, 16, (P, r) => fill(P, r, "#2A2420", 0.03));
  // The 6F's vending machines (FRESH WATER, SODA POP, LEMONADE).
  reg("jdsVend", 16, 32, (P, r) => {
    fill(P, r, "#D2504A", 0.01); P.rect(2, 3, 12, 14, hx("#E8F0F4"));
    for (const [x, c] of [[3, "#5AA0E0"], [7, "#5DBB63"], [11, "#F2C230"]]) { P.rect(x, 5, 2, 9, hx(c)); P.set(x, 5, hx("#FFFFFF")); }
    for (let x = 3; x < 13; x += 4) P.rect(x, 19, 2, 2, hx("#F2C230")); P.rect(3, 25, 10, 3, hx("#2A2A2A"));
  }, { fit: true, glow: 0.2 });
  // B1F: the stockroom: a grey and cream checked floor, concrete walls with a blue line, wooden crates.
  reg("jdsB1Floor", 32, 32, (P, r) => { for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) P.set(x, y, shadec(hx(((x >> 3) + (y >> 3)) % 2 ? "#C8C4BA" : "#ECE6D8"), (r() - 0.5) * 0.02)); }, { per: 2 });
  reg("jdsB1Wall", 16, 16, (P, r) => { fill(P, r, "#A9ADB4", 0.03); P.rect(0, 3, 16, 2, hx("#5A78C8")); });
  reg("jdsCrate", 16, 16, (P, r) => {
    fill(P, r, "#B08850", 0.03); P.rect(0, 0, 16, 2, hx("#7A5A30")); P.rect(0, 14, 16, 2, hx("#7A5A30")); P.rect(0, 0, 2, 16, hx("#7A5A30")); P.rect(14, 0, 2, 16, hx("#7A5A30"));
    P.line(2, 2, 13, 13, hx("#7A5A30")); P.line(2, 13, 13, 2, hx("#7A5A30"));
  });

  // The RADIO TOWER: a rose carpet with cream dots, pale steel-blue walls, big windows, white partitions; the studios'
  // wooden floors behind glass; shelves of records and tapes; the reception's steel counter.
  reg("jrtCarpet", 16, 16, (P, r) => { fill(P, r, "#E6C2CA", 0.012); for (const [x, y] of [[3, 3], [11, 3], [7, 7], [3, 11], [11, 11], [15, 7], [7, 15]]) { P.set(x, y, hx("#FAF0F2")); P.set(x + 1, y, hx("#FAF0F2")); } });
  reg("jrtWall", 16, 16, (P, r) => { fill(P, r, "#DCE3EC", 0.012); P.rect(0, 15, 16, 1, hx("#C2CCD8")); });
  reg("jrtBand", 16, 16, (P, r) => { fill(P, r, "#5E86C8", 0.015); P.rect(0, 0, 16, 2, hx("#7EA2DC")); });
  reg("jrtGlass", 16, 16, (P, r) => {
    for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) P.set(x, y, mixc(hx("#CFE6F8"), hx("#8EC0E8"), y / 16));
    P.rect(0, 0, 1, 16, hx("#8A93A0")); P.rect(15, 0, 1, 16, hx("#8A93A0"));
    for (let i = 0; i < 5; i++) P.set(4 + i, 10 - i, hx("#F4FAFF"));
  }, { glow: 0.3 });
  reg("jrtBoard", 32, 24, (P, r) => {
    fill(P, r, "#F4F6F8", 0); P.rect(0, 0, 32, 2, hx("#5E86C8")); P.rect(0, 22, 32, 2, hx("#5E86C8"));
    for (let i = 0; i < 5; i++) P.rect(3, 5 + i * 3.4 | 0, 26 - (i % 2) * 6, 1, hx("#4A5468"));
  }, { fit: true });
  reg("jrtPoster", 24, 32, (P, r) => {
    fill(P, r, "#2E3A5A", 0); P.rect(0, 0, 24, 1, hx("#F2C230")); P.rect(0, 31, 24, 1, hx("#F2C230"));
    for (const rad of [3, 6, 9]) P.ring(12, 13, rad, hx("#F2C230")); P.disc(12, 13, 1.5, hx("#E2484A"));
    for (let i = 0; i < 3; i++) P.rect(4, 25 + i * 2, 16 - i * 4, 1, hx("#F4F6F8"));
  }, { fit: true });
  reg("jrtCounter", 16, 16, (P, r) => { fill(P, r, "#B8BEC8", 0.015); P.rect(0, 2, 16, 2, hx("#5E86C8")); P.rect(0, 14, 16, 2, hx("#7A808A")); });
  reg("jrtTop", 16, 16, (P, r) => fill(P, r, "#D8DCE2", 0.015));
  reg("jrtPart", 16, 16, (P, r) => { fill(P, r, "#F4F4F2", 0.01); P.rect(0, 0, 1, 16, hx("#D8D8D4")); P.rect(0, 14, 16, 2, hx("#C8CCD4")); });
  reg("jrtRecords", 16, 16, (P, r) => {
    fill(P, r, "#4A4E58", 0.02); for (const y of [0, 7, 15]) P.rect(0, y, 16, 1, hx("#2E3038"));
    for (const y0 of [1, 8]) for (let x = 0; x < 16; x++) P.rect(x, y0, 1, 6, x % 4 === 3 ? hx("#2A2A2A") : hx(["#E2484A", "#F2C230", "#5AA0E0", "#5DBB63", "#F4F4F4"][(x * 3 + y0) % 5]));
  }, { glow: 0.15 });
  reg("jrtTapes", 16, 16, (P, r) => {
    fill(P, r, "#F4F4F2", 0.01); for (const y of [0, 5, 10, 15]) P.rect(0, y, 16, 1, hx("#C8CCD4"));
    for (const y0 of [1, 6, 11]) for (let x = 1; x < 15; x += 2) P.rect(x, y0, 1, 4, hx(["#F2A6B8", "#F7E06A", "#9ACBEA", "#B8E0A0"][(x + y0) % 4]));
  });
  reg("jrtDesk", 16, 16, (P, r) => { fill(P, r, "#C8CCD4", 0.01); P.rect(1, 2, 14, 5, hx("#B0B6C0")); P.rect(7, 4, 2, 1, hx("#7A808A")); P.rect(1, 9, 14, 5, hx("#B0B6C0")); P.rect(7, 11, 2, 1, hx("#7A808A")); });
  reg("jrtStudio", 32, 32, (P, r) => planks(P, r, hx("#C89A62"), hx("#DAAE76"), hx("#A87C48"), hx("#7A5630"), 8, 32), { per: 2 });
  reg("jrtConsole", 16, 16, (P, r) => {
    fill(P, r, "#3A3E48", 0.02); for (let x = 1; x < 15; x += 2) { P.rect(x, 3, 1, 8, hx("#5A606C")); P.rect(x, 4 + (x * 5) % 6, 1, 2, hx("#F2F2F2")); }
    for (let x = 2; x < 15; x += 3) P.set(x, 13, hx(["#E2484A", "#5DBB63", "#F2C230"][x % 3]));
  });
  reg("jrtOnAir", 28, 8, (P, r) => { fill(P, r, "#8E2A2A", 0); P.rect(1, 1, 26, 6, hx("#E2484A")); P.text("ON AIR", 3, 2, hx("#FFF4C8")); }, { fit: true, glow: 0.9 });

  // ================= The pieces =================
  const cell = (F, x, z) => { const i = F.ids[z][x]; return { b: i >> 2, q: i & 3, c: F.rows[z][x] }; };
  const fno = f => { const m = /^(B?)(\d+)F/.exec(f || ""); return !m ? 0 : m[1] ? -+m[2] : +m[2]; };
  /** The cells of each kind, run together where they touch (4 ways): each run's cells and its box, in steps. */
  function runs(F, kinds, kind) {
    const seen = new Set(), out = [];
    for (let z = 0; z < F.D; z++) for (let x = 0; x < F.W; x++) {
      if (kinds[z][x] !== kind || seen.has(x + "," + z)) continue;
      const cells = [], q = [[x, z]]; seen.add(x + "," + z);
      while (q.length) {
        const [a, b] = q.pop(); cells.push([a, b]);
        for (const [da, db] of [[1, 0], [-1, 0], [0, 1], [0, -1]]) {
          const na = a + da, nb = b + db, k = na + "," + nb;
          if (na < 0 || nb < 0 || na >= F.W || nb >= F.D || seen.has(k) || kinds[nb][na] !== kind) continue;
          seen.add(k); q.push([na, nb]);
        }
      }
      const xs = cells.map(c => c[0]), zs = cells.map(c => c[1]);
      out.push({ cells, x0: Math.min(...xs), z0: Math.min(...zs), x1: Math.max(...xs) + 1, z1: Math.max(...zs) + 1 });
    }
    return out;
  }
  /** The side of a run with the most floor you can stand on beside it: the side it's seen from (s first). */
  function frontOf(F, walk, r) {
    const n = { s: 0, n: 0, e: 0, w: 0 };
    for (let x = r.x0; x < r.x1; x++) { if (walk(x, r.z1)) n.s++; if (walk(x, r.z0 - 1)) n.n++; }
    for (let z = r.z0; z < r.z1; z++) { if (walk(r.x1, z)) n.e++; if (walk(r.x0 - 1, z)) n.w++; }
    return ["s", "n", "e", "w"].reduce((a, b) => n[b] > n[a] ? b : a, "s");
  }
  /** A box over a run's steps, its front (f) one material, its other sides another. */
  function unit(R, r, h, front, f, side, top, inset = 0.06) {
    const m = { all: side, top: top || side, bottom: null }; m[f] = front;
    R.geo.box(r.x0 * S + inset, 0, r.z0 * S + inset, r.x1 * S - inset, h, r.z1 * S - inset, m);
    R.solid(r.x0 * S + inset, r.z0 * S + inset, r.x1 * S - inset, r.z1 * S - inset);
  }
  /** Where to look at a run from (its front, a step out). */
  function lookRect(r, f) {
    const a = [r.x0 * S, r.z0 * S, r.x1 * S, r.z1 * S];
    if (f === "s") a[3] += 1.0; else if (f === "n") a[1] -= 1.0; else if (f === "e") a[2] += 1.0; else a[0] -= 1.0;
    return a;
  }

  /** The room, a step a block and a half, with its floor and side walls (the front's left open, as every room here). */
  function gridRoom(id, o) {
    const F = J[id], W = F.W * S, D = F.D * S, Hh = o.H || 4;
    const R = new Room(id, { name: F.name, floor: F.floor, paper: o.wall, W, D, H: Hh });
    R.balls = []; R._boxes = []; R._floors = [[0, 0, W, D]];
    const G = R.geo;
    G.box(0, -0.35, o.z0 == null ? S : o.z0, W, 0, D, { top: o.floor, all: "cap", bottom: null });
    G.box(-0.3, 0, 0, 0, Hh, D, { e: o.wall, all: null }); G.box(W, 0, 0, W + 0.3, Hh, D, { w: o.wall, all: null });
    R.solid(-5, -5, W + 5, 0); R.solid(-5, -5, 0, D + 5); R.solid(W, -5, W + 5, D + 5); R.solid(-5, D, W + 5, D + 5);
    return { F, R, G, W, D, Hh, id };
  }

  // The lift: which floor you'll get out on (the Viewer's; the game keeps its own).
  window.J82_LIFT = window.J82_LIFT || { from: null, to: null };
  const LIFT = "goldenrod_dept_store_elevator";
  const LIFT_FLOORS = ["goldenrod_dept_store_6f", "goldenrod_dept_store_5f", "goldenrod_dept_store_4f", "goldenrod_dept_store_3f", "goldenrod_dept_store_2f",
    "goldenrod_dept_store_1f", "goldenrod_dept_store_b1f"];
  /** The elevator's doors in a wall whose face is at fz, over steps xa to xb: walk into them and you're in the lift. */
  function liftDoor(C, xa, xb, fz) {
    const { R, G, id } = C, x0 = xa * S, x1 = xb * S;
    G.box(x0 + 0.12, 0, fz - 0.1, x1 - 0.12, 2.3, fz - 0.06, { s: "jdsLift", all: null });
    G.box(x0, 0, fz - 0.1, x0 + 0.14, 2.45, fz + 0.04, "jdsFrame"); G.box(x1 - 0.14, 0, fz - 0.1, x1, 2.45, fz + 0.04, "jdsFrame");
    G.box(x0, 2.3, fz - 0.1, x1, 2.45, fz + 0.04, "jdsFrame");
    G.box((x0 + x1) / 2 - 0.3, 2.55, fz - 0.1, (x0 + x1) / 2 + 0.3, 2.85, fz - 0.06, { s: "jdsLamp", all: null });
    G.box(x0 - 0.3, 0, fz, x1 + 0.3, 0.03, fz + 1.2, { top: "jdsRunner", all: "cap", bottom: null });
    R.solid(x0, fz - 1.6, x1, fz - 0.06);
    const spawn = { x: 3.0, z: 3.4, yaw: FACE.n };
    R._boxes.push({ x0: x0 + 0.15, z0: fz - 0.5, x1: x1 - 0.15, z1: fz + 0.3, to: LIFT, spawn });
    R.warps.push({ test: p => p.x > x0 + 0.15 && p.x < x1 - 0.15 && p.z < fz + 0.3 && p.z > fz - 0.6 && (window.J82_LIFT.from = id), to: LIFT, spawn, fx: "fade" });
    R.item("Elevator", "Brushed-gold doors, the arrows lit over them, a red mat in front. Walk in and pick a floor.");
  }
  /** Stairs set into the back wall at step x, up or down to the room they go to: you come out by that room's stairs. */
  function stairsIn(C, x, w, o) {
    const { F, R, G, Hh } = C, x0 = x * S, x1 = x0 + S, T = J[w.to], tw = T.warps[w.n - 1], up = fno(T.floor) > fno(F.floor);
    G.box(x0, up ? 0 : -2.2, -0.3, x1, Hh, 0, { s: "jdsWell", all: null });
    for (let i = 0; i < 4; i++) {
      const za = S - (i + 1) * S / 4, zb = S - i * S / 4;
      if (up) G.box(x0, 0, za, x1, (i + 1) * 0.3, zb, { top: o.step, s: o.riser, all: o.riser, bottom: null });
      else G.box(x0, -2.2, za, x1, -(i + 1) * 0.3, zb, { top: o.step, s: o.riser, all: "jdsWell", bottom: null });
    }
    G.box(x0, up ? 3.0 : 2.5, 0, x1, Hh, S, { s: o.wall, bottom: o.wall, top: "cap", all: null });
    const spawn = { x: (tw.x + 0.5) * S, z: S + 1.0, yaw: FACE.s };
    const bx = { x0: x0 + 0.2, z0: 0, x1: x1 - 0.2, z1: 1.2, to: w.to, spawn };
    if (o.needs && o.needs[x]) bx.needs = o.needs[x];
    R._boxes.push(bx);
    R.warps.push({ test: p => p.x > x0 + 0.2 && p.x < x1 - 0.2 && p.z < 1.2, to: w.to, spawn, fx: "fade" });
    R.item(up ? "Stairs up" : "Stairs down", "Set into the back wall, as Crystal's: walk onto them to go " + (up ? "up." : "down."));
    return spawn;
  }
  /** The back wall (Crystal's wall row): its face at a step's depth; windows, the signs, the stairs, the elevator. */
  function backWall(C, o) {
    const { F, R, G, Hh } = C;
    const at = {}; for (const w of F.warps) if (w.z === 0 && w.to && J[w.to]) at[w.x] = w;
    let run = null, spawn = null;
    const flush = x => {
      if (run == null) return;
      G.box(run * S, 0, -0.3, x * S, Hh, S, { s: o.wall, e: o.wall, w: o.wall, top: "cap", all: null });
      R.solid(run * S, -5, x * S, S); run = null;
    };
    for (let x = 0; x < F.W; x++) {
      const w = at[x];
      if (!w) { if (run == null) run = x; continue; }
      flush(x);
      if (w.to === LIFT) {
        G.box(x * S, 0, -0.3, x * S + S, Hh, S - 0.1, { s: o.wall, top: "cap", all: null });
        liftDoor(C, x, x + 1, S);
      } else { const sp = stairsIn(C, x, w, o); spawn = spawn || sp; }
    }
    flush(F.W);
    if (o.rail) G.box(0, 0.95, S, F.W * S, 1.1, S + 0.03, { s: o.rail, all: null });
    // On it: the signs (a directory, a show's poster, the elevator's button) and the windows.
    for (let x = 0; x < F.W; x++) {
      if (at[x]) continue;
      const x0 = x * S, x1 = x0 + S, s = F.signs.find(s => s.z === 0 && s.x === x);
      if (s && /Elevator/.test(s.kind)) { G.box(x0 + 0.2, 1.05, S, x0 + 0.5, 1.65, S + 0.05, { s: "jdsButtons", all: "steel" }); continue; }
      if (s) {
        const mat = (o.board || (() => "jdsBoard"))(s);
        G.box(x0 + 0.12, 1.2, S, x1 - 0.12, 2.4, S + 0.04, { s: mat, all: o.boardFrame || "jdsFrame" });
        R.act([x0 - 0.2, S, x1 + 0.2, S + 1.0], { label: "Read", lines: s.lines });
        continue;
      }
      if (o.window(x)) {
        G.box(x0 + 0.1, 1.25, S, x1 - 0.1, 2.85, S + 0.03, { s: o.win, all: null });
        G.box(x0 + 0.05, 1.18, S, x1 - 0.05, 1.25, S + 0.1, { all: o.sill || "jdsFrame" });
      }
    }
    return spawn;
  }
  /** Crystal's people where Crystal has them; clerks sell (marts.tsv by their key); on a stool's step, sat on it. */
  function folk(C, o = {}) {
    const { F, R } = C;
    X.people(R, F, (x, z) => [(x + 0.5) * S, (z + 0.5) * S], { at: o.at || {} });
    for (const n of R.npcs) if ((o.clerks || []).includes(n.key)) n.role = "clerk";
  }
  /** Crystal's signs that aren't on the back wall (a bookshelf, the radio): looked at there. */
  function looks(C) {
    for (const s of C.F.signs) if (s.z > 0 && s.lines.length) C.R.act([s.x * S - 0.2, s.z * S - 0.2, s.x * S + S + 0.2, s.z * S + S + 0.6], { label: "Look", lines: s.lines });
  }

  // ================= GOLDENROD DEPT. STORE =================
  function storeKind(F, x, z) {
    const { b, q, c } = cell(F, x, z);
    if (z === 0) return "wall";
    if (c === "k") return "counter";
    if (b === 0x13) return "balls";
    if (b === 0x12 && q & 1 || b === 0x2c && q === 3 || b === 0x2d && q === 1) return "tall";
    if (b === 0x14) return "vit";
    if (b === 0x15) return "goods";
    if (b === 0x1c || b === 0x1d) return "tms";
    if (b === 0x21) return "vend";
    if (b === 0x0b && !(q & 1)) return "plant";
    if ((b === 0x07 || b === 0x32) && !(q & 1) || b === 0x20 && q & 1) return "bench";
    if ((b === 0x1e || b === 0x1f) && c === "X") return "runner";
    if (c === "w") return "solid";
    return "floor";
  }
  const STORE_WIN = new Set([0x03, 0x09, 0x08, 0x17, 0x2f, 0x18, 0x01]);
  // What each floor's shelves hold (Crystal's stock), as you look at them.
  const STORE_LOOK = {
    goldenrod_dept_store_2f: { balls: ["POKé BALLS and GREAT BALLS on show, row on row."], tall: ["Shelves of POTIONS, REPELS, ESCAPE ROPES and FULL HEALS."] },
    goldenrod_dept_store_3f: { balls: ["X ATTACK, X DEFEND, X SPEED... everything to win a battle."], tall: ["Shelves of battle items: X SPECIAL, DIRE HIT, GUARD SPEC."] },
    goldenrod_dept_store_4f: { vit: ["Bottles of PROTEIN, IRON, CARBOS, CALCIUM and HP UP, under glass."], goods: ["Shelves of medicine for POKéMON."], balls: ["Boxes of vitamins for POKéMON."] },
    goldenrod_dept_store_5f: { tms: ["TMs under glass: THUNDERPUNCH, FIRE PUNCH, ICE PUNCH."] },
  };
  function store(id, o = {}) {
    const C = gridRoom(id, { floor: "jdsFloor", wall: "jdsWall", H: 4 }), { F, R, G } = C;
    const kinds = []; for (let z = 0; z < F.D; z++) { kinds.push([]); for (let x = 0; x < F.W; x++) kinds[z].push(storeKind(F, x, z)); }
    const walk = (x, z) => x >= 0 && z >= 1 && x < F.W && z < F.D && ["floor", "runner"].includes(kinds[z][x]);
    const spawn = backWall(C, { wall: "jdsWall", win: "jdsWin", step: "jdsStep", riser: "jdsRiser", rail: "jdsRail", window: x => STORE_WIN.has(cell(F, x, 0).b) });
    const look = STORE_LOOK[id] || {};
    // The counters (a step each), the till where Crystal has one.
    for (let z = 1; z < F.D; z++) for (let x = 0; x < F.W; x++) {
      if (kinds[z][x] !== "counter") continue;
      G.box(x * S, 0, z * S, x * S + S, 1.0, z * S + S, { all: "jdsCounter", top: "jdsTop" }); R.solid(x * S, z * S, x * S + S, z * S + S);
      if (cell(F, x, z).b === 0x0a) till(R, (x + 0.5) * S, (z + 0.5) * S, 1.0, "s");
    }
    R.item("Counters", "Cream counters with a gold stripe and honey tops: the clerks are behind them.");
    for (const r of runs(F, kinds, "balls")) { const f = frontOf(F, walk, r); unit(R, r, 1.35, "jdsBalls", f, "jdsSide", "jdsTop"); R.act(lookRect(r, f), { label: "Look", lines: look.balls || ["POKé BALLS on show."] }); }
    for (const r of runs(F, kinds, "vit")) { const f = frontOf(F, walk, r); unit(R, r, 2.1, "jdsVit", f, "jdsSide", "jdsTop"); R.act(lookRect(r, f), { label: "Look", lines: look.vit || ["Bottles on glass shelves."] }); }
    for (const r of runs(F, kinds, "goods")) { const f = frontOf(F, walk, r); unit(R, r, 2.1, "goodsB", f, "jdsSide", "jdsTop"); R.act(lookRect(r, f), { label: "Look", lines: look.goods || ["Shelves of goods."] }); }
    for (const r of runs(F, kinds, "tms")) { const f = frontOf(F, walk, r); unit(R, r, 1.3, "jdsTms", f, "jdsSide", "glass"); R.act(lookRect(r, f), { label: "Look", lines: look.tms || ["TMs under glass."] }); }
    for (const r of runs(F, kinds, "tall")) {
      R.geo.box(r.x0 * S + 0.08, 0, r.z0 * S + 0.05, r.x1 * S - 0.08, 2.4, r.z1 * S - 0.05, { all: "jdsTall", top: "jdsTop", bottom: null });
      R.solid(r.x0 * S + 0.08, r.z0 * S + 0.05, r.x1 * S - 0.08, r.z1 * S - 0.05);
      R.act([r.x0 * S - 1.0, r.z0 * S, r.x1 * S + 1.0, r.z1 * S], { label: "Look", lines: look.tall || ["Tall shelves, packed with goods."] });
    }
    if (runs(F, kinds, "tall").length) R.item("Shelving", "Tall blue shelving, packed from top to bottom: Crystal's.");
    for (const r of runs(F, kinds, "vend")) for (const [x, z] of r.cells) {
      const x0 = x * S, z0 = z * S;
      G.box(x0 + 0.1, 0, z0 + 0.15, x0 + S - 0.1, 2.3, z0 + S - 0.25, { s: "jdsVend", all: "bikeRed", top: "greyPlastic" }); R.solid(x0 + 0.1, z0 + 0.15, x0 + S - 0.1, z0 + S - 0.25);
      R.act([x0, z0 + S - 0.4, x0 + S, z0 + S + 0.9], { label: "Use", lines: ["A vending machine!"], use: "vending", run: async say => {
        const pick = await say([{ text: "A vending machine! What does it have?", ask: ["FRESH WATER ¥200", "SODA POP ¥300", "LEMONADE ¥350", "CANCEL"] }]);
        if (pick != null && pick < 3) await say([{ text: "A can of " + ["FRESH WATER", "SODA POP", "LEMONADE"][pick] + " popped out!" }]);
      } });
    }
    if (runs(F, kinds, "vend").length) R.item("Vending machines", "TRANQUIL SQUARE's: FRESH WATER, SODA POP and LEMONADE.");
    for (const r of runs(F, kinds, "plant")) plant(R, (r.x0 + r.x1) / 2 * S, (r.z0 + r.z1) / 2 * S, 1.3, { pot: "potWhite", kind: "leafy", lines: ["A big leafy plant in a white pot."] });
    for (const r of runs(F, kinds, "bench")) {
      const x0 = r.x0 * S + 0.25, x1 = r.x1 * S - 0.25, z0 = r.z0 * S + 0.15, z1 = r.z1 * S - 0.15;
      G.box(x0, 0, z0, x1, 0.3, z1, { all: "steel", top: "steel" }); G.box(x0 - 0.05, 0.3, z0, x1 + 0.05, 0.5, z1, { all: "jdsBench", top: "jdsBench" });
      R.solid(x0, z0, x1, z1);
      R.act([x0 - 0.8, z0, x1 + 0.8, z1], { label: "Look", lines: ["A soft pink bench for tired shoppers."] });
      R.item("Benches", "Long pink benches on steel feet, for a rest from shopping.");
    }
    for (const r of runs(F, kinds, "runner")) G.box(r.x0 * S, 0, r.z0 * S, r.x1 * S, 0.03, r.z1 * S, { top: "jdsRunner", all: "cap", bottom: null });
    for (const r of runs(F, kinds, "solid")) unit(R, r, 1.2, "jdsSide", "s", "jdsSide", "jdsTop");
    folk(C, { clerks: o.clerks, at: o.at });
    looks(C);
    const ex = F.warps.filter(w => w.side === "s" && !w.to).map(w => w.x);
    if (ex.length) {
      doormat(R, Math.min(...ex) * S, (Math.max(...ex) + 1) * S, { to: "town", mat: "matGate" });
      R.spawn = { x: (Math.min(...ex) + Math.max(...ex) + 1) / 2 * S, z: C.D - 1.4, yaw: FACE.n };
    } else R.spawn = spawn || { x: C.W / 2, z: C.D / 2, yaw: FACE.n };
    R.item(F.name + " " + F.floor, "Crystal's DEPT. STORE, a step a block and a half, in GOLDENROD's cream and gold.");
    return R;
  }
  const B = BUILD;
  B.goldenrod_dept_store_1f = () => store("goldenrod_dept_store_1f", { at: { goldenrod_dept_store_1f_receptionist: { name: "Receptionist" } } });
  B.goldenrod_dept_store_2f = () => store("goldenrod_dept_store_2f", { clerks: ["goldenrod_dept_store_2f_clerk1", "goldenrod_dept_store_2f_clerk2"] });
  B.goldenrod_dept_store_3f = () => store("goldenrod_dept_store_3f", { clerks: ["goldenrod_dept_store_3f_clerk"] });
  B.goldenrod_dept_store_4f = () => store("goldenrod_dept_store_4f", { clerks: ["goldenrod_dept_store_4f_clerk"] });
  B.goldenrod_dept_store_5f = () => store("goldenrod_dept_store_5f", { clerks: ["goldenrod_dept_store_5f_clerk"], at: {
    goldenrod_dept_store_5f_receptionist: { name: "Receptionist", lines: ["Hello. Oh, your POKéMON..."] },
    goldenrod_dept_store_5f_mike: { name: "Mike", lines: ["I collect POKéMON. Do you have a DROWZEE? Want to trade it for my MACHOP?"] },
    goldenrod_dept_store_5f_carrie: { name: "Carrie" } } });
  B.goldenrod_dept_store_6f = () => store("goldenrod_dept_store_6f");

  // The elevator: a small car, gold doors at the front, a window at the back, its buttons.
  B.goldenrod_dept_store_elevator = function () {
    const id = LIFT, F = J[id], W = 6, D = 6, Hh = 3.2;
    const R = new Room(id, { name: F.name, floor: F.floor, paper: "jdsWall", W, D, H: Hh });
    const G = R.geo;
    R.balls = []; R._boxes = []; R._floors = [[0, 0, W, D]];
    G.box(0, -0.35, 1.0, W, 0, D, { top: "jdsFloor", all: "cap", bottom: null });
    G.box(1.2, 0, D - 1.4, 4.8, 0.03, D, { top: "jdsRunner", all: "cap", bottom: null });
    G.box(0, 0, -0.3, W, Hh, 1.0, { s: "jdsWall", top: "cap", all: null }); R.solid(-5, -5, W + 5, 1.0);
    G.box(-0.3, 0, 0, 0, Hh, D, { e: "jdsWall", all: null }); G.box(W, 0, 0, W + 0.3, Hh, D, { w: "jdsWall", all: null });
    R.solid(-5, -5, 0, D + 5); R.solid(W, -5, W + 5, D + 5); R.solid(-5, D, W + 5, D + 5);
    G.box(0, 0.95, 1.0, W, 1.1, 1.06, { s: "jdsRail", all: null });
    G.box(0.4, 1.4, 1.0, 3.6, 2.7, 1.03, { s: "jdsWin", all: null });
    G.box(4.4, 1.0, 1.0, 5.0, 1.9, 1.06, { s: "jdsButtons", all: "steel" });
    R.act([3.8, 1.0, 5.8, 2.6], { label: "Use", lines: ["The elevator's floor buttons. Which floor?"], use: "lift", run: async say => {
      const pick = await say([{ text: "Which floor?", ask: LIFT_FLOORS.map(f => J[f].floor).concat(["CANCEL"]) }]);
      if (pick != null && pick < LIFT_FLOORS.length) { window.J82_LIFT.to = LIFT_FLOORS[pick]; await say([{ text: "The elevator hums... It's stopped at " + J[LIFT_FLOORS[pick]].floor + "." }]); }
    } });
    G.box(1.5, 0, D - 0.1, 4.5, 2.3, D, { n: "jdsLift", all: null });
    G.box(1.35, 0, D - 0.2, 1.5, 2.45, D, "jdsFrame"); G.box(4.5, 0, D - 0.2, 4.65, 2.45, D, "jdsFrame"); G.box(1.35, 2.3, D - 0.2, 4.65, 2.45, D, "jdsFrame");
    R._boxes.push({ x0: 1.5, z0: D - 0.8, x1: 4.5, z1: D + 0.5, lift: true });
    const lw = { test: (p, input) => input.down && p.z > D - 0.8 && p.x > 1.5 && p.x < 4.5, fx: "fade" };
    Object.defineProperty(lw, "to", { get: () => window.J82_LIFT.to || window.J82_LIFT.from || "goldenrod_dept_store_1f" });
    Object.defineProperty(lw, "spawn", { get: () => {
      const f = window.J82_LIFT.to || window.J82_LIFT.from || "goldenrod_dept_store_1f", fr = getRoom(f), box = fr && fr._boxes && fr._boxes.find(b => b.to === LIFT);
      window.J82_LIFT.from = f; window.J82_LIFT.to = null;
      return box ? { x: (box.x0 + box.x1) / 2, z: box.z1 + 0.65, yaw: FACE.s } : { x: 3, z: 3, yaw: FACE.s };
    } });
    R.warps.push(lw);
    R.spawn = { x: 3.0, z: 3.4, yaw: FACE.n };
    R.item("Elevator", "The DEPT. STORE's elevator: a red floor, a window at the back. Press the buttons for a floor, then walk out.");
    return R;
  };

  // B1F: the stockroom, Crystal's: its walls, the crates the BLACK BELTs' MACHOKE shift, the way up from the
  // UNDERGROUND's warehouse (shut off by crates till then, as Crystal's).
  B.goldenrod_dept_store_b1f = function () {
    const id = "goldenrod_dept_store_b1f", C = gridRoom(id, { floor: "jdsB1Floor", wall: "jdsB1Wall", H: 3.6, z0: 0 }), { F, R, G, Hh } = C;
    const kinds = [];
    for (let z = 0; z < F.D; z++) { kinds.push([]); for (let x = 0; x < F.W; x++) { const { b, c } = cell(F, x, z); kinds[z].push(c === "." ? "floor" : c === "u" ? "hatch" : c === "X" ? "lift" : b === 0x0b ? "crate" : "wall"); } }
    // The walls, a row's run at a time; the crates, stacked.
    for (let z = 0; z < F.D; z++) {
      let a = null;
      for (let x = 0; x <= F.W; x++) {
        const k = x < F.W ? kinds[z][x] : null;
        if (k === "wall" && a == null) a = x;
        if (k !== "wall" && a != null) { G.box(a * S, 0, z * S, x * S, Hh, z * S + S, { all: "jdsB1Wall", top: "cap", bottom: null }); R.solid(a * S, z * S, x * S, z * S + S); a = null; }
      }
    }
    for (const r of runs(F, kinds, "crate")) {
      G.box(r.x0 * S + 0.08, 0, r.z0 * S + 0.08, r.x1 * S - 0.08, 1.4, r.z1 * S - 0.08, "jdsCrate");
      G.box(r.x0 * S + 0.4, 1.4, r.z0 * S + 0.35, r.x1 * S - 0.5, 2.5, r.z1 * S - 0.45, "jdsCrate");
      R.solid(r.x0 * S + 0.08, r.z0 * S + 0.08, r.x1 * S - 0.08, r.z1 * S - 0.08);
      R.act([r.x0 * S - 0.6, r.z0 * S - 0.6, r.x1 * S + 0.6, r.z1 * S + 0.6], { label: "Look", lines: ["Crates of stock, stacked high."] });
    }
    R.item("Crates", "Wooden crates of stock, stacked two high, where Crystal's stockroom has them.");
    for (const r of runs(F, kinds, "hatch")) {
      const x0 = r.x0 * S, z0 = r.z0 * S;
      G.box(x0 + 0.1, -0.02, z0 + 0.1, x0 + S - 0.1, 0.02, z0 + S - 0.1, { top: "jdsWell", all: "steel" });
      for (const zz of [0.35, 0.75, 1.15]) G.box(x0 + 0.3, 0.02, z0 + zz, x0 + S - 0.3, 0.06, z0 + zz + 0.08, "steel");
      R.act([x0 - 0.3, z0 - 0.3, x0 + S + 0.3, z0 + S + 0.3], { label: "Look", lines: ["A hatch, a ladder going down into the dark."] });
    }
    // The elevator's doors, in the wall across the middle (Crystal's (9..10, 4)).
    const lx = []; for (let x = 0; x < F.W; x++) if (kinds[4][x] === "lift") lx.push(x);
    G.box(Math.min(...lx) * S, 0, 4 * S, (Math.max(...lx) + 1) * S, Hh, 5 * S - 0.1, { s: "jdsB1Wall", top: "cap", all: null });
    liftDoor(C, Math.min(...lx), Math.max(...lx) + 1, 5 * S);
    // ((0.90) Three of its four items lay among the stacks, where nobody could get to them: out on the floor beside them.)
    folk(C, { at: { goldenrod_dept_store_b1f_ether: { x: 8.25, z: 18.75 }, goldenrod_dept_store_b1f_burn_heal: { x: 16.6, z: 8.7 }, goldenrod_dept_store_b1f_ultra_ball: { x: 24.75, z: 16.6 } } });
    R.spawn = { x: (Math.min(...lx) + Math.max(...lx) + 1) / 2 * S, z: 5 * S + 1.0, yaw: FACE.s };
    R.item(F.name + " B1F", "Crystal's stockroom under the DEPT. STORE, a step a block and a half.");
    return R;
  };

  // ================= The RADIO TOWER =================
  function towerKind(F, x, z) {
    const { b, q, c } = cell(F, x, z);
    if (z === 0) return "wall";
    if (b === 0x23) return "void";
    if (c === "m") return "pc";
    if (c === "h") return "records";
    if ((b === 0x15 || b === 0x36) && c === "w" || (b === 0x19 || b === 0x33) && q < 2) return "glass";
    if (b === 0x20 && q & 1 || b === 0x3d && q === 3 || b === 0x3e && q & 1 || b === 0x2a && c === "w" || (b === 0x28 || b === 0x29) && c === "w") return "part";
    if (b === 0x31 && q === 3 || b === 0x0b || (b === 0x30 || b === 0x1f || b === 0x3c) && !(q & 1) || b === 0x37 && q & 1 || b === 0x2f) return "plant";
    if (b === 0x3b) return "tapes";
    if (b === 0x39 && q === 1) return "table";
    if (b === 0x1c && q & 1) return "terminal";
    if (b === 0x32 && q === 1 || b === 0x34 && q === 0 || b === 0x33 && q === 2 || b === 0x19 && q === 3) return "studio";
    if (c === "k" || b === 0x05 && q === 2) return [0x0e, 0x0f, 0x08, 0x22].includes(b) ? "desk" : "counter";
    if (c === "w") return "solid";
    if ([0x35, 0x32, 0x34, 0x19, 0x33, 0x36].includes(b) || b === 0x3e && !(q & 1)) return "wood";
    return "floor";
  }
  // The stools (Crystal's: on a floor block, where its picture has one), by block and step.
  const TOWER_STOOL = { 0x27: 1, 0x14: 0, 0x2d: 0, 0x3a: 0, 0x39: 0, 0x08: 2, 0x2c: 0 };
  const TOWER_WIN = new Set([0x04, 0x03, 0x0c, 0x0d, 0x1d, 0x12, 0x02, 0x31, 0x0b, 0x11, 0x24, 0x0a]);
  function tower(id, o = {}) {
    const C = gridRoom(id, { floor: "jrtCarpet", wall: "jrtWall", H: 4 }), { F, R, G, Hh } = C;
    const kinds = []; for (let z = 0; z < F.D; z++) { kinds.push([]); for (let x = 0; x < F.W; x++) kinds[z].push(towerKind(F, x, z)); }
    const walk = (x, z) => x >= 0 && z >= 1 && x < F.W && z < F.D && ["floor", "wood"].includes(kinds[z][x]);
    const spawn = backWall(C, { wall: "jrtWall", win: "jrtGlass", step: "jrtTop", riser: "jrtPart", rail: "jrtBand", sill: "steel", boardFrame: "steel",
      board: s => /Bookshelf/.test(s.kind) ? "jrtRecords" : /Directory|Sign/.test(s.kind) && !/Studio|Talk|Music|Radio|Lucky/.test(s.kind) ? "jrtBoard" : "jrtPoster",
      window: x => TOWER_WIN.has(cell(F, x, 0).b), needs: o.needs });
    // The studios' wooden floors.
    for (const r of runs(F, kinds, "wood")) G.box(r.x0 * S, 0, r.z0 * S, r.x1 * S, 0.02, r.z1 * S, { top: "jrtStudio", all: "cap", bottom: null });
    for (const k of ["studio", "glass"]) for (const r of runs(F, kinds, k)) G.box(r.x0 * S, 0, r.z0 * S, r.x1 * S, 0.02, r.z1 * S, { top: "jrtStudio", all: "cap", bottom: null });
    // The structure (Crystal's black: the tower's shaft and walls), the white partitions, the glass of the studios.
    for (const r of runs(F, kinds, "void")) { G.box(r.x0 * S, 0, r.z0 * S, r.x1 * S, Hh, r.z1 * S, { all: "jrtWall", top: "cap", bottom: null }); R.solid(r.x0 * S, r.z0 * S, r.x1 * S, r.z1 * S); }
    for (const r of runs(F, kinds, "part")) for (const [x, z] of r.cells) {
      const sidePart = [x - 1, x + 1].some(a => a >= 0 && a < F.W && kinds[z][a] === "part");
      const x0 = sidePart ? x * S : x * S + 0.45, x1 = sidePart ? x * S + S : x * S + S - 0.45;
      G.box(x0, 0, z * S, x1, Hh - 0.6, z * S + S, { all: "jrtPart", top: "steel", bottom: null }); R.solid(x0, z * S, x1, z * S + S);
    }
    for (const r of runs(F, kinds, "glass")) {
      const x0 = r.x0 * S, x1 = r.x1 * S, z0 = r.z0 * S, z1 = r.z1 * S, zm = (z0 + z1) / 2;
      G.box(x0, 0, z0 + 0.2, x1, 0.95, z1 - 0.2, { all: "jrtCounter", top: "jrtTop", bottom: null });
      G.box(x0, 0.95, zm - 0.03, x1, 2.9, zm + 0.03, { all: "caseGlass" });
      for (let x = x0; x <= x1 + 1e-6; x += S) G.box(Math.min(x, x1 - 0.08), 0.95, zm - 0.06, Math.min(x, x1 - 0.08) + 0.08, 2.95, zm + 0.06, "steel");
      G.box(x0, 2.9, zm - 0.08, x1, 3.0, zm + 0.08, "steel");
      G.box((x0 + x1) / 2 - 0.72, 3.05, zm - 0.04, (x0 + x1) / 2 + 0.72, 3.5, zm + 0.04, { s: "jrtOnAir", n: "jrtOnAir", all: "steel" });
      R.solid(x0, z0 + 0.2, x1, z1 - 0.2);
      R.act([x0, z0 - 0.8, x1, z1 + 0.8], { label: "Look", lines: ["A studio, behind glass. The ON AIR sign's lit."] });
      R.item("Studio", "Behind a wall of glass: a wooden floor, the desk with its microphone and mixing desk, the ON AIR sign over it.");
    }
    // The studio desk (its microphone, its mixing desk).
    for (const r of runs(F, kinds, "studio")) {
      const x0 = r.x0 * S + 0.15, x1 = r.x1 * S - 0.15, z0 = r.z0 * S + 0.15, z1 = r.z1 * S - 0.15;
      G.box(x0, 0.8, z0, x1, 0.9, z1, { all: "greyPlastic", top: "jrtTop" });
      for (const [lx, lz] of [[x0 + 0.1, z0 + 0.1], [x1 - 0.2, z0 + 0.1], [x0 + 0.1, z1 - 0.2], [x1 - 0.2, z1 - 0.2]]) G.box(lx, 0, lz, lx + 0.1, 0.8, lz + 0.1, "steel");
      G.box(x0 + 0.3, 0.9, z0 + 0.3, x0 + 1.5, 0.98, z0 + 1.1, { top: "jrtConsole", all: "greyPlastic" });
      const mx = (x0 + x1) / 2 + 0.4, mz = (z0 + z1) / 2 + 0.3;
      G.box(mx - 0.12, 0.9, mz - 0.12, mx + 0.12, 0.94, mz + 0.12, "steel"); G.box(mx - 0.02, 0.94, mz - 0.02, mx + 0.02, 1.35, mz + 0.02, "steel");
      G.box(mx - 0.07, 1.35, mz - 0.07, mx + 0.07, 1.55, mz + 0.07, "rubber");
      G.box(x1 - 0.9, 0.9, z1 - 0.7, x1 - 0.3, 0.92, z1 - 0.3, "linen");
      R.solid(x0, z0, x1, z1);
      R.act([x0 - 0.6, z0 - 0.6, x1 + 0.6, z1 + 0.6], { label: "Look", lines: ["The studio desk: a microphone, the mixing desk, the running order for the show."] });
    }
    for (let z = 1; z < F.D; z++) for (let x = 0; x < F.W; x++) {
      const k = kinds[z][x], x0 = x * S, z0 = z * S;
      if (k === "counter") { G.box(x0, 0, z0, x0 + S, 1.0, z0 + S, { all: "jrtCounter", top: "jrtTop" }); R.solid(x0, z0, x0 + S, z0 + S); }
      if (k === "plant") plant(R, x0 + S / 2, z0 + S / 2, 1.1, { pot: "potWhite", kind: "bush", lines: ["A potted plant, its flowers bright orange."] });
      if (k === "pc" || k === "terminal") {
        G.box(x0 + 0.15, 0, z0 + 0.15, x0 + S - 0.15, k === "pc" ? 0.9 : 1.9, z0 + S - 0.2, { all: "greyPlastic", s: "jrtDesk" });
        const sk = R.screen("pc" + id + x + z, 32, 24, drawPC, 0.9), y = k === "pc" ? 0.9 : 1.0;
        G.box(x0 + 0.3, y, z0 + 0.35, x0 + S - 0.3, y + 0.7, z0 + 0.8, { all: "greyPlastic", s: sk });
        R.solid(x0 + 0.15, z0 + 0.15, x0 + S - 0.15, z0 + S - 0.2);
        R.act([x0, z0, x0 + S, z0 + S + 0.9], { label: "Look", lines: ["A computer, running the station's programmes."] });
      }
      if (k === "table") table(R, x0 + 0.25, z0 + 0.25, x0 + S - 0.25, z0 + S - 0.25, { top: "potWhite", leg: "steel", side: "potWhite", h: 0.75, name: "Tables", note: "Little white round-cornered tables, for a cup of tea between shows." });
      if (k === "solid") { G.box(x0 + 0.05, 0, z0 + 0.05, x0 + S - 0.05, 1.2, z0 + S - 0.05, { all: "jrtPart", top: "steel" }); R.solid(x0 + 0.05, z0 + 0.05, x0 + S - 0.05, z0 + S - 0.05); }
    }
    R.item("Reception", "A long steel counter with a blue line, its top pale grey.");
    for (const r of runs(F, kinds, "records")) { unit(R, r, 2.4, "jrtRecords", "s", "steel", "steel"); }
    R.item("Records", "Shelves of records, their sleeves every colour.");
    for (const r of runs(F, kinds, "tapes")) {
      unit(R, r, 1.8, "jrtTapes", "s", "jrtTapes", "steel");
      R.act([r.x0 * S - 0.8, r.z0 * S - 0.8, r.x1 * S + 0.8, r.z1 * S + 0.8], { label: "Look", lines: ["Racks of tapes: every show that's gone out."] });
    }
    for (const r of runs(F, kinds, "desk")) {
      const x0 = r.x0 * S + 0.1, x1 = r.x1 * S - 0.1, z0 = r.z0 * S + 0.1, z1 = r.z1 * S - 0.1;
      G.box(x0, 0, z0, x1, 0.82, z1, { all: "jrtCounter", s: "jrtDesk", top: "jrtTop" }); R.solid(x0, z0, x1, z1);
      const sk = R.screen("pc" + id + r.x0 + r.z0, 32, 24, drawPC, 0.9);
      G.box(x0 + 0.2, 0.82, z0 + 0.15, x0 + 1.0, 1.42, z0 + 0.4, { all: "greyPlastic", s: sk });
      deskLamp(R, x1 - 0.35, z0 + 0.4, 0.82);
      R.act([x0, z1 - 0.2, x1, z1 + 0.9], { label: "Look", lines: ["A desk, a computer and a lamp on it, papers in neat piles."] });
    }
    if (runs(F, kinds, "desk").length) R.item("Desks", "Pale grey desks, a computer and a lamp on each.");
    // The stools: where Crystal's picture has one; someone on that step sits on it.
    const seatAt = {};
    for (let bz = 2; bz < F.D; bz += 2) for (let bx = 0; bx < F.W; bx += 2) {
      const q = TOWER_STOOL[cell(F, bx, bz).b];
      if (q == null) continue;
      const sx = bx + (q & 1), sz = bz + (q >> 1);
      if (walk(sx, sz)) seatAt[sx + "," + sz] = true;
    }
    const at = Object.assign({}, o.at || {});
    for (const p of F.objs) if (p.kind === "person" && seatAt[p.x + "," + p.z] && !(at[p.key] || {}).skip) { at[p.key] = Object.assign({ x: (p.x + 0.5) * S, z: (p.z + 0.5) * S, seated: true }, at[p.key] || {}); }
    for (const k of Object.keys(seatAt)) { const [x, z] = k.split(",").map(Number); stool(R, (x + 0.5) * S, (z + 0.5) * S); }
    folk(C, { at });
    looks(C);
    const ex = F.warps.filter(w => w.side === "s" && !w.to).map(w => w.x);
    if (ex.length) {
      doormat(R, Math.min(...ex) * S, (Math.max(...ex) + 1) * S, { to: "town", mat: "matGate" });
      R.spawn = { x: (Math.min(...ex) + Math.max(...ex) + 1) / 2 * S, z: C.D - 1.4, yaw: FACE.n };
    } else R.spawn = spawn || { x: C.W / 2, z: C.D / 2, yaw: FACE.n };
    R.item(F.name + " " + F.floor, "Crystal's RADIO TOWER, a step a block and a half, in rose and steel.");
    return R;
  }
  B.radio_tower_1f = () => tower("radio_tower_1f", { at: { radio_tower_1f_receptionist: { name: "Receptionist" }, radio_tower_1f_lucky_number_man: { name: "Gentleman" },
    radio_tower_1f_radio_card_woman: { name: "Woman" } } });
  // (2F: the BLACK BELT by the stairs up; the way up's shut till the GLACIERBADGE, when Crystal's ROCKETs would
  // have come and gone: Game.meets("radio_tower_open").)
  B.radio_tower_2f = () => tower("radio_tower_2f", { needs: { 0: "radio_tower_open" }, at: { radio_tower_2f_black_belt1: { x: 1.5 * S, z: 1.6 * S, face: "s", name: "Black Belt" },
    radio_tower_2f_buena: { name: "Buena" }, radio_tower_2f_radio_tower_buena_prize_receptionist: { name: "Receptionist" } } });
  B.radio_tower_3f = () => tower("radio_tower_3f", { at: { radio_tower_3f_cooltrainer_f: { skip: true } } });
  B.radio_tower_4f = () => tower("radio_tower_4f", { at: { radio_tower_4f_d_j_mary: { name: "DJ Mary" } } });
  B.radio_tower_5f = () => tower("radio_tower_5f", { at: { radio_tower_5f_director: { name: "Director" }, radio_tower_5f_ben: { name: "DJ Ben" } } });

  // ================= The northeast house (Crystal's: the house that talks about PP) =================
  B.goldenrod_pp_speech_house = () => X.jHouse("goldenrod_pp_speech_house", {
    paper: "jPlasterSky", wain: "jWainSea", floor: "jBoardsPine", rug: "nbIndigo", picture: "jPicSea", pictureLines: ["The sea off OLIVINE, painted on a calm day."],
    window: ["Outside: GOLDENROD CITY, busy as ever."], books: ["POKéMON magazines... POKéMON PAL, POKéMON HANDBOOK, POKéMON GRAPH...", "It's full of difficult books."],
    extra: (R, mx) => {
      // The radio on the kitchen counter (Crystal's, at the back on the right).
      R.geo.box(mx(10.0, 0.6), 1.0, 0.2, mx(10.0, 0.6) + 0.6, 1.32, 0.55, { all: "greyPlastic", s: "drawersDark" });
      R.act([mx(9.6, 1.4), 0, mx(9.6, 1.4) + 1.4, 1.4], { label: "Listen", lines: ["It's the radio. POKéMON TALK is on."] });
    },
  });
})();
