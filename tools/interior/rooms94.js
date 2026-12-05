// ---------- 0.88.0 (John's 5 Dec 12:14): the SAFARI ZONE GATE, at the end of ROUTE 48 ----------
// "we've got the building on the end, which I've just taken the same building from the Elite 4 building, but I've put
// the sign on ... So over to you to basically just restructure those final areas for us."
// HeartGold's SAFARI ZONE GATE (pret/pokeheartgold's D47R0101), a step a block and a half as Johto's rooms are: in at
// the bottom left (HeartGold's (4, 15)); the SAFARI GAME's counter at the top left by the way into the SAFARI ZONE
// (its (5, 2)), the SAFARI ZONE LINK's two counters at the top right by the other way in (its (19, 2)); the AREA
// CUSTOMIZER in the middle at the top, its attendant beside it; the attendant who explains the SAFARI ZONE at the
// left wall by the door, the LINK's at the right wall; WARDEN BAOBA in the middle near the door. Their words are
// HeartGold's (msg_0135_D47R0101, and BAOBA's welcome from outside, msg_0133_D47). The SAFARI ZONE itself isn't on
// John's map yet, so its two ways in are shut, and its counters say so in HeartGold's own words.
(function () {
  const G_ = "Safari Zone Gate";
  PLACES.push({ id: "johto_safari_gate", name: "Safari Zone Gate", floor: "Route 48", group: G_ });
  const reg = (k, w, h, draw, m) => { TEXDEF[k] = [w, h, draw]; MATDEF[k] = Object.assign({ tex: k, per: 1 }, m || {}); };
  const fill = (P, r, c, k) => { for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) P.set(x, y, shadec(hx(c), (r() - 0.5) * k)); };
  const S = 1.5;
  // A HeartGold step's middle, in blocks (its x from the room's west wall, its z from the back wall: step 1 and step 2
  // are the first in from the walls).
  const tx = x => (x - 0.5) * S, tz = z => (z - 1.5) * S;

  // ================= Materials =================
  // The floor: warm sandstone flags, a darker one every so often; the runner and the waiting area's rug, green.
  reg("szFlag", 32, 32, (P, r) => {
    for (let ty = 0; ty < 2; ty++) for (let tx_ = 0; tx_ < 2; tx_++) {
      const base = hx((tx_ + ty) % 2 ? "#E2CDA2" : "#D8C094");
      for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
        let c = shadec(base, (r() - 0.5) * 0.05);
        if (x === 0 || y === 0) c = hx("#B39A6E"); else if (x === 1 || y === 1) c = shadec(base, 0.1);
        P.set(tx_ * 16 + x, ty * 16 + y, c);
      }
    }
  }, { per: 2 });
  // The walls: cream plaster over a dark green wainscot of boards, a teak rail between.
  reg("szPlaster", 16, 16, (P, r) => fill(P, r, "#F1E6CC", 0.012));
  reg("szWain", 16, 16, (P, r) => { fill(P, r, "#3E6B48", 0.025); for (let x = 0; x < 16; x += 4) P.rect(x, 0, 1, 16, hx("#2F5539")); P.rect(0, 0, 16, 1, hx("#5A8A62")); });
  reg("szTeak", 32, 32, (P, r) => planks(P, r, hx("#9A6234"), hx("#B47A48"), hx("#7A4A24"), hx("#4E2E14"), 8, 32), { per: 2 });
  reg("szTeakEdge", 16, 16, (P, r) => { fill(P, r, "#8A5630", 0.03); P.rect(0, 0, 16, 1, hx("#B47A48")); P.rect(0, 15, 16, 1, hx("#5E3A1C")); });
  // The SAFARI GAME's counter: khaki panels framed in teak, a green top. The LINK's: the same in teal.
  const panel = (P, r, body, lit, dark) => {
    fill(P, r, body, 0.02);
    P.rect(0, 0, 16, 1, hx(lit)); P.rect(0, 15, 16, 1, hx(dark)); P.rect(0, 0, 1, 16, hx(dark)); P.rect(15, 0, 1, 16, hx(dark));
    P.rect(3, 3, 10, 10, shadec(hx(body), 0.07)); P.rect(3, 3, 10, 1, hx(lit)); P.rect(3, 12, 10, 1, hx(dark));
  };
  reg("szKhaki", 16, 16, (P, r) => panel(P, r, "#C7B07A", "#DCC894", "#8E7A4C"));
  reg("szTealPanel", 16, 16, (P, r) => panel(P, r, "#4E9AA0", "#70B9BE", "#2F6C72"));
  reg("szGreenTop", 16, 16, (P, r) => { fill(P, r, "#2F5F3E", 0.03); P.rect(0, 0, 16, 1, hx("#4C8058")); });
  reg("szTealTop", 16, 16, (P, r) => { fill(P, r, "#E9F2F2", 0.01); P.rect(0, 0, 16, 1, hx("#FFFFFF")); });
  // The ways into the SAFARI ZONE: glass doors, the green of the park beyond them.
  reg("szZoneDoor", 32, 48, (P, r) => {
    for (let y = 0; y < 48; y++) for (let x = 0; x < 32; x++) P.set(x, y, mixc(hx("#BFE6F2"), hx("#8CCB8A"), Math.min(1, y / 30)));
    for (let i = 0; i < 9; i++) { const cx = (i * 7 + 3) % 32, cy = 22 + (i * 5) % 8; P.disc(cx, cy, 4 + (i % 3), shadec(hx("#3F8A45"), ((i * 37) % 10 - 5) / 60)); }
    for (let y = 34; y < 48; y++) for (let x = 0; x < 32; x++) P.set(x, y, shadec(hx("#5FA65A"), (r() - 0.5) * 0.12));
    P.rect(0, 0, 32, 2, hx("#5E3A1C")); P.rect(0, 0, 2, 48, hx("#5E3A1C")); P.rect(30, 0, 2, 48, hx("#5E3A1C")); P.rect(15, 0, 2, 48, hx("#5E3A1C"));
    P.rect(12, 24, 2, 6, hx("#D9B451")); P.rect(18, 24, 2, 6, hx("#D9B451"));
    for (let k = 0; k < 6; k++) { P.set(5 + k, 6 + k, hx("#F4FBFD")); P.set(21 + k, 6 + k, hx("#F4FBFD")); }
  }, { fit: true, glow: 0.35 });
  textBoard("szSignZone", "SAFARI ZONE", 56, "#FFF4D8", "#3E6B48");
  textBoard("szSignLink", "SAFARI ZONE LINK", 72, "#FFF4D8", "#2F6C72");
  // The six Areas as the AREA CUSTOMIZER shows them (HeartGold's: PLAINS, MEADOW and SAVANNAH; PEAK, ROCKY BEACH and
  // WETLAND), framed on the back wall.
  const AREAS = [["#9CCB5E", "plains"], ["#7FBF6A", "meadow"], ["#D8C46A", "savannah"], ["#A39C92", "peak"], ["#C9B790", "beach"], ["#6FA6A0", "wetland"]];
  const area = (P, x0, y0, w, h, [c, kind], seed) => {
    const rr = rng(seed);
    for (let y = y0; y < y0 + h; y++) for (let x = x0; x < x0 + w; x++) P.set(x, y, shadec(hx(c), (rr() - 0.5) * 0.12));
    if (kind === "meadow") for (let i = 0; i < 7; i++) P.set(x0 + 1 + Math.floor(rr() * (w - 2)), y0 + 1 + Math.floor(rr() * (h - 2)), hx(i % 2 ? "#F2E35A" : "#F28AB4"));
    if (kind === "plains" || kind === "savannah") for (let i = 0; i < 3; i++) { const px = x0 + 2 + Math.floor(rr() * (w - 4)), py = y0 + 2 + Math.floor(rr() * (h - 4)); P.disc(px, py, 1.4, hx(kind === "plains" ? "#4E8A3A" : "#8A9A3A")); }
    if (kind === "peak") { for (let j = 0; j < h - 2; j++) P.rect(x0 + w / 2 - j / 2, y0 + 1 + j, j + 1, 1, shadec(hx("#7A736A"), j / 40)); P.rect(x0 + w / 2 - 1, y0 + 1, 2, 2, hx("#F4F4F4")); }
    if (kind === "beach") { P.rect(x0, y0 + h - 4, w, 4, hx("#5E9FD6")); for (let i = 0; i < 3; i++) P.disc(x0 + 3 + i * 4, y0 + 4 + (i % 2), 1.3, hx("#8A8378")); }
    if (kind === "wetland") for (let i = 0; i < 3; i++) P.disc(x0 + 3 + i * 4, y0 + 3 + (i % 2) * 4, 2, hx("#4E8FC4"));
  };
  reg("szAreaMap", 52, 34, (P, r) => {
    fill(P, r, "#F4ECD4", 0.01);
    for (let i = 0; i < 6; i++) area(P, 2 + (i % 3) * 16, 2 + Math.floor(i / 3) * 15, 15, 14, AREAS[i], 11 + i * 7);
    P.rect(0, 0, 52, 1, hx("#B39A6E")); P.rect(0, 33, 52, 1, hx("#B39A6E"));
  }, { fit: true });
  // The AREA CUSTOMIZER: white and grey with an orange band, its screen the six Areas, one of them picked out and
  // blinking as if someone were choosing.
  reg("szMachine", 16, 16, (P, r) => { fill(P, r, "#E9ECEE", 0.01); P.rect(0, 15, 16, 1, hx("#B7BEC4")); P.rect(0, 0, 16, 1, hx("#FFFFFF")); });
  reg("szMachineDark", 16, 16, (P, r) => { fill(P, r, "#4A5560", 0.03); P.rect(0, 0, 16, 1, hx("#66737E")); });
  reg("szMachineBand", 16, 16, (P, r) => { fill(P, r, "#E8823A", 0.02); P.rect(0, 0, 16, 1, hx("#F2A266")); P.rect(0, 15, 16, 1, hx("#B85E22")); }, { glow: 0.15 });
  reg("szKeys", 16, 16, (P, r) => {
    fill(P, r, "#5A6670", 0.02);
    for (let y = 2; y < 14; y += 4) for (let x = 1; x < 15; x += 3) P.rect(x, y, 2, 2, hx((x + y) % 5 === 0 ? "#F2C744" : "#D7DEE3"));
  }, { glow: 0.2 });
  function drawCustomizer(P, f) {
    for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) P.set(x, y, mixc(hx("#1E3A2A"), hx("#0F2318"), y / P.h));
    for (let i = 0; i < 6; i++) area(P, 3 + (i % 3) * 13, 3 + Math.floor(i / 3) * 11, 12, 10, AREAS[i], 11 + i * 7);
    const pick = Math.floor(f / 6) % 6, on = f % 6 < 4;
    if (on) {
      const x0 = 2 + (pick % 3) * 13, y0 = 2 + Math.floor(pick / 3) * 11;
      P.rect(x0, y0, 14, 1, hx("#F2C744")); P.rect(x0, y0 + 11, 14, 1, hx("#F2C744")); P.rect(x0, y0, 1, 12, hx("#F2C744")); P.rect(x0 + 13, y0, 1, 12, hx("#F2C744"));
    }
  }
  // (A screen's drawing is looked up by its name when the rooms go to the game: tools/interior/export/export.js.)
  window.drawCustomizer = drawCustomizer;
  // The pictures on the walls: the park's PLAINS under a big sky, its PEAK, its WETLAND.
  const scene = (P, sky, ground, extra) => {
    for (let y = 0; y < P.h; y++) for (let x = 0; x < P.w; x++) P.set(x, y, mixc(hx(sky[0]), hx(sky[1]), y / P.h));
    for (let x = 0; x < P.w; x++) { const h = Math.round(P.h * 0.62 + 2 * Math.sin(x / 5)); for (let y = h; y < P.h; y++) P.set(x, y, shadec(hx(ground), -(y - h) * 0.02)); }
    extra(P);
  };
  reg("szPicPlains", 32, 22, P => scene(P, ["#BFE4F6", "#8FC9EC"], "#8CC35C", P => { P.disc(6, 13, 3, hx("#4E8A3A")); P.rect(6, 14, 1, 4, hx("#6E4A2A")); P.disc(25, 12, 2.5, hx("#4E8A3A")); P.rect(25, 13, 1, 3, hx("#6E4A2A")); }), { fit: true });
  reg("szPicPeak", 32, 22, P => scene(P, ["#D6ECF8", "#A9D3EE"], "#A39C92", P => { for (let j = 0; j < 12; j++) P.rect(16 - j, 3 + j, 2 * j + 1, 1, shadec(hx("#8A8378"), -j / 50)); P.rect(14, 3, 5, 2, hx("#F8F8F8")); }), { fit: true });
  reg("szPicWet", 32, 22, P => scene(P, ["#CFE8F2", "#9CCBE0"], "#6FA06A", P => { P.disc(10, 17, 4, hx("#4E8FC4")); P.disc(22, 18, 3.5, hx("#4E8FC4")); for (const x of [4, 15, 28]) P.rect(x, 11, 1, 4, hx("#3E6B30")); }), { fit: true });
  // Its SAFARI BALLs: green and khaki.
  reg("szBallGreen", 16, 16, (P, r) => { fill(P, r, "#5E8E3A", 0.04); P.rect(0, 7, 16, 2, hx("#2B2522")); P.disc(8, 8, 2.2, hx("#F4F4F4")); for (let i = 0; i < 4; i++) P.rect(2 + i * 4, 3, 2, 1, hx("#7FAE52")); });
  RUGS.szGreen = (i, j, w, d) => (i === 0 || j === 0 || i === w - 1 || j === d - 1) ? "#A88A52" : ((i + j) % 2 ? "#3E6B48" : "#4A7A52");
  RUGS.szRunner = (i, j, w, d) => (i === 0 || i === w - 1) ? "#5A8A62" : "#3E6B48";

  // ================= The pieces =================
  /** A counter running x0 to x1 at z0 to z1: a panelled front, a top proud of it, a kick at its foot. */
  function counter(R, x0, z0, x1, z1, front, top) {
    const G = R.geo, h = 1.05;
    G.box(x0, 0, z0, x1, 0.12, z1, { all: "szTeakEdge", top: null, bottom: null });
    G.box(x0 + 0.02, 0.12, z0 + 0.02, x1 - 0.02, h, z1 - 0.02, { all: front, top: null, bottom: null });
    G.box(x0 - 0.06, h, z0 - 0.06, x1 + 0.06, h + 0.1, z1 + 0.06, { all: "szTeakEdge", top });
    R.solid(x0, z0, x1, z1);
  }
  /** A way into the SAFARI ZONE in the back wall, its middle at x: glass doors in a teak frame, its sign over it. */
  function zoneDoor(R, x, sign) {
    const G = R.geo, w = 2.2, x0 = x - w / 2, x1 = x + w / 2;
    G.box(x0 - 0.18, 0, 0, x1 + 0.18, 2.75, 0.14, { all: "szTeakEdge", n: null });
    G.box(x0, 0, 0.14, x1, 2.55, 0.15, { s: "szZoneDoor", all: null });
    G.box(x0 - 0.5, 2.95, 0, x1 + 0.5, 3.55, 0.08, { s: sign, all: "szTeakEdge", n: null });
    G.box(x0, 0, 0.15, x1, 0.03, 1.4, { top: "doormat", all: "cap", bottom: null });
    R.act([x0, 0, x1, 1.6], { label: "Look", lines: ["The way into the SAFARI ZONE.", "You can't go this way yet."] });
  }
  /** A teak bench, w long, its back to the south (you sit looking north). */
  function bench(R, x0, z0, w) {
    const G = R.geo;
    G.box(x0, 0.42, z0, x0 + w, 0.5, z0 + 0.6, "szTeak");
    for (const lx of [x0 + 0.1, x0 + w - 0.2]) for (const lz of [z0 + 0.06, z0 + 0.44]) G.box(lx, 0, lz, lx + 0.1, 0.42, lz + 0.1, "szTeakEdge");
    for (const lx of [x0 + 0.1, x0 + w - 0.2]) G.box(lx, 0.5, z0 + 0.5, lx + 0.1, 1.05, z0 + 0.6, "szTeakEdge");
    G.box(x0, 0.75, z0 + 0.52, x0 + w, 1.05, z0 + 0.6, "szTeak");
    R.solid(x0, z0, x0 + w, z0 + 0.6);
    R.act([x0, z0 - 0.5, x0 + w, z0 + 0.6], { label: "Sit", lines: ["A teak bench. A good place to rest before the SAFARI ZONE."] });
    R.item("Benches", "Teak, with backs, for resting before the SAFARI ZONE.");
  }
  /** A tall palm in a wide pot. */
  const bigPalm = (R, x, z) => palm(R, x, z, 1.25, { lines: ["A palm in a big pot. It makes the place feel like the SAFARI ZONE already."] });

  // ================= THE SAFARI ZONE GATE =================
  BUILD.johto_safari_gate = function () {
    const W = 33, D = 23;
    const R = new Room("johto_safari_gate", { name: "Safari Zone Gate", floor: "Route 48", paper: "szPlaster", W, D, H: 4.2, outsideSize: "24 by 15" });
    const G = R.geo;
    shell(R, { paper: "szPlaster", floor: "szFlag", door: [4, 7], entry: true, entryFloor: "szTeak", skirt: "szTeakEdge", ledge: "szTeakEdge", ledgeTop: "szGreenTop" });
    const Dm = R.Dm;
    // The wainscot round the walls, its teak rail on top.
    G.box(0, 0.24, 0, W, 1.15, 0.04, { s: "szWain", all: null });
    G.box(0, 0.24, 0, 0.04, 1.15, Dm, { e: "szWain", all: null });
    G.box(W - 0.04, 0.24, 0, W, 1.15, Dm, { w: "szWain", all: null });
    G.box(0, 1.15, 0, W, 1.25, 0.08, { all: "szTeakEdge", n: null });
    G.box(0, 1.15, 0, 0.08, 1.25, Dm, { all: "szTeakEdge", w: null });
    G.box(W - 0.08, 1.15, 0, W, 1.25, Dm, { all: "szTeakEdge", e: null });
    R.item("Walls", "Cream plaster over a dark green wainscot of boards, a teak rail between; warm sandstone flags underfoot.");

    // ----- The SAFARI GAME's counter (top left), by the way into the SAFARI ZONE (HeartGold's (5, 2)) -----
    const dl = tx(5) + 0.45;
    zoneDoor(R, dl, "szSignZone");
    counter(R, 0.08, 4.6, dl - 1.3, 5.6, "szKhaki", "szGreenTop");
    // Behind it: baskets of SAFARI BALLs on a shelf along the back wall, a cabinet.
    G.box(0.3, 0, 0.08, 4.6, 1.0, 0.9, { all: "szTeak", top: "szGreenTop", n: null });
    for (let i = 0; i < 4; i++) {
      const bx = 0.75 + i * 1.05;
      G.box(bx - 0.36, 1.0, 0.18, bx + 0.36, 1.25, 0.8, { all: "szTeakEdge", top: null });
      for (const [dx, dz] of [[-0.16, -0.12], [0.16, -0.12], [0, 0.14]]) G.box(bx + dx - 0.12, 1.1, 0.49 + dz - 0.12, bx + dx + 0.12, 1.34, 0.49 + dz + 0.12, { all: "szBallGreen" });
    }
    R.solid(0.3, 0.08, 4.6, 0.9);
    R.act([0.3, 0, 4.6, 1.4], { label: "Look", lines: ["Baskets of SAFARI BALLs, ready for the next SAFARI GAME."] });
    R.item("The SAFARI GAME's counter", "Khaki panels framed in teak, a green top; behind it, baskets of SAFARI BALLs on a shelf.");

    // ----- The SAFARI ZONE LINK's two counters (top right), either side of the other way in (HeartGold's (19, 2)) -----
    const dr = tx(19) + 0.25;
    zoneDoor(R, dr, "szSignLink");
    counter(R, tx(17) - 0.2, 4.6, dr - 1.3, 5.6, "szTealPanel", "szTealTop");
    counter(R, dr + 1.3, 4.6, W - 0.08, 5.6, "szTealPanel", "szTealTop");
    // Behind them: a terminal on each, cabinets along the wall.
    for (const [x, key] of [[tx(18) - 0.6, "szLinkPC1"], [tx(21) + 0.3, "szLinkPC2"]]) {
      G.box(x - 0.45, 1.15, 4.75, x + 0.45, 1.2, 5.2, "plastic");
      G.box(x - 0.4, 1.2, 4.95, x + 0.4, 1.75, 5.05, "plastic");
      G.box(x - 0.34, 1.26, 5.05, x + 0.34, 1.69, 5.06, { s: R.screen(key, 24, 16, drawPC, 0.9), all: null });
    }
    G.box(dr + 1.6, 0, 0.08, W - 0.3, 1.0, 0.9, { all: "szTealPanel", top: "szTealTop", n: null });
    R.solid(dr + 1.6, 0.08, W - 0.3, 0.9);
    R.item("The SAFARI ZONE LINK's counters", "In teal: where you'll trade SAFARI ZONEs with your friends, and play in theirs.");

    // ----- The AREA CUSTOMIZER (HeartGold's (9, 6)): a big machine standing in the middle at the top, its screen and
    // keys to the front (you work it from HeartGold's (9, 7)), a way round behind it -----
    {
      const cx = tx(9) + 0.4, z0 = 3.0, z1 = 7.2;
      G.box(cx - 2.2, 0, z0, cx + 2.2, 0.2, z1, { all: "szMachineDark" });
      G.box(cx - 2.0, 0.2, z0, cx + 2.0, 2.9, z1 - 0.9, { all: "szMachine", top: "szMachineDark" });
      G.box(cx - 2.02, 1.9, z0, cx + 2.02, 2.15, z1 - 0.88, { all: "szMachineBand" });
      // The screen, the six Areas on it, and the desk of keys in front of it.
      G.box(cx - 1.6, 0.75, z1 - 0.9, cx + 1.6, 1.85, z1 - 0.86, { s: R.screen("szCustomizer", 44, 26, drawCustomizer, 1), all: null });
      G.box(cx - 2.0, 0.2, z1 - 0.9, cx + 2.0, 0.85, z1, { all: "szMachine", top: "szKeys" });
      // Two lamps on top.
      for (const dx of [-1.5, 1.5]) G.box(cx + dx - 0.18, 2.9, z0 + 0.8, cx + dx + 0.18, 3.25, z0 + 1.16, { all: "szMachineBand" });
      R.solid(cx - 2.2, z0, cx + 2.2, z1);
      R.act([cx - 2.3, z1 - 0.2, cx + 2.3, z1 + 1.3], { label: "Look", lines: ["{player} turned on the AREA CUSTOMIZER!", "It is still under development."] });
      R.item("The AREA CUSTOMIZER", "WARDEN BAOBA's machine for changing the SAFARI ZONE's Areas: white and grey with an orange band, its screen the six Areas.");
    }
    // The six Areas framed on the wall between the machine and the LINK's counters.
    framed(R, 17.6, 1.7, 4.4, 2.9, "szAreaMap", "n", { frameMat: "szTeakEdge", act: { label: "Look", lines: ["A map of the SAFARI ZONE.", "The Safari Zone has six Areas. Plains Area... Peak Area... and so on."] } });
    R.item("A map of the SAFARI ZONE", "Its six Areas: PLAINS, MEADOW and SAVANNAH; PEAK, ROCKY BEACH and WETLAND.");

    // ----- At the left wall by the door: the attendant who explains the SAFARI ZONE (HeartGold's (1, 12)) -----
    counter(R, 1.6, tz(11) - 0.55, 2.5, tz(13) + 0.55, "szKhaki", "szGreenTop");
    framed(R, tz(9) + 0.2, 1.7, 2.6, 1.8, "szPicPlains", "w", { frameMat: "szTeakEdge", act: { label: "Look", lines: ["A picture of the SAFARI ZONE's PLAINS."] } });
    framed(R, tz(7) - 0.4, 1.7, 2.6, 1.8, "szPicPeak", "w", { frameMat: "szTeakEdge", act: { label: "Look", lines: ["A picture of the SAFARI ZONE's PEAK."] } });
    framed(R, tz(9) + 0.2, 1.7, 2.6, 1.8, "szPicWet", "e", { frameMat: "szTeakEdge", act: { label: "Look", lines: ["A picture of the SAFARI ZONE's WETLAND."] } });
    R.item("Pictures", "The SAFARI ZONE's PLAINS, its PEAK and its WETLAND, framed in teak.");

    // ----- At the right wall: the SAFARI ZONE LINK's attendant (HeartGold's (22, 8)), at a little counter -----
    counter(R, W - 2.4, tz(7) - 0.6, W - 1.5, tz(9) + 0.6, "szTealPanel", "szTealTop");

    // ----- The middle: a green runner up from the door, the waiting area on the right, palms -----
    rug(R, 4, 9, 7, Dm, "szRunner");
    rug(R, 18, 12, 28, 18, "szGreen");
    sofa(R, 21.5, 12.4, "s", 3, { fabric: "greenFabric", cushion: "sofaL", lines: ["A sofa for those waiting for their friends to come back from the SAFARI ZONE."] });
    sofa(R, 24.5, 17.6, "n", 3, { fabric: "greenFabric", cushion: "sofaL", lines: ["A sofa for those waiting for their friends to come back from the SAFARI ZONE."] });
    table(R, 21.6, 14.4, 24.4, 15.6, { top: "szTeak", leg: "szTeakEdge", h: 0.5, name: "Low table", note: "Teak, with leaflets about the SAFARI ZONE on it." });
    G.box(22.0, 0.5, 14.6, 22.8, 0.52, 15.2, { top: "poster", all: null });
    R.act([21.4, 14.2, 24.6, 15.8], { label: "Look", lines: ["Leaflets about the SAFARI ZONE.", "Safari Zone: This is where everything is thrilling."] });
    for (const [x, z] of [[1.0, 7.0], [W - 1.0, 13.2], [W - 1.0, Dm - 1.0], [16.6, 7.6], [10.0, Dm - 1.0], [17.0, 12.6]]) bigPalm(R, x, z);
    displayGlass(R, 12.6, 11.4, 15.0, 13.0);
    // Benches by the door, and a cooler of drinks against the right wall.
    bench(R, 11.6, 18.4, 3.0); bench(R, 15.4, 18.4, 3.0);
    cooler(R, W, 15.2, "w", 2);
    R.spawn = { x: 5.5, z: D - 1.5, yaw: FACE.n };
    doormat(R, 4, 7, { to: "town", spawn: { x: 5.5, z: D - 2.0, yaw: FACE.s }, mat: "matHome" });

    // ================= People (HeartGold's, in their places) =================
    const staff = { skin: "safari_zone_worker" }, link = { skin: "link_receptionist" };
    R.npcs.push({ name: "Attendant", key: "johto_safari_gate_p0", x: tx(4), z: tz(4), yaw: FACE.s, look: staff,
      talk: () => [{ text: "Welcome to the SAFARI ZONE! For just ¥500, you can play the SAFARI GAME." },
        { text: "You can roam the wide-open SAFARI ZONE and catch whatever you like." }, { text: "I'm sorry but this cannot be used yet." }] });
    R.npcs.push({ name: "Attendant", key: "johto_safari_gate_p1", x: tx(1), z: tz(12), yaw: FACE.e, look: staff,
      talk: () => [{ text: "Hi! Is it your first time here at the SAFARI ZONE?" },
        { text: "At the SAFARI ZONE, you can enjoy a SAFARI GAME where you are given 30 SAFARI BALLs to try to catch POKéMON." },
        { text: "When you have run out of SAFARI BALLs, the game is over." },
        { text: "When you see a POKéMON, you can choose to throw BAIT or MUD." },
        { text: "If you throw BAIT, POKéMON tend to stay but will become more difficult to catch." },
        { text: "If you throw MUD, it will become easier to catch, but the POKéMON may flee." }, { text: "Have fun at the SAFARI ZONE!" }] });
    R.npcs.push({ name: "Attendant", key: "johto_safari_gate_p2", x: tx(10), z: tz(7), yaw: FACE.s, look: staff,
      talk: () => [{ text: "This is the AREA CUSTOMIZER." },
        { text: "The SAFARI ZONE has six Areas. Plains Area... Peak Area... and so on. The AREA CUSTOMIZER allows you to change the combination of these Areas." },
        { text: "I am sorry, but this can't be used yet." },
        { text: "WARDEN BAOBA has a great plan for this machine...or so he says. But even we don't know what it is. It's a secret." }] });
    R.npcs.push({ name: "Attendant", key: "johto_safari_gate_p3", x: tx(18), z: tz(4), yaw: FACE.s, look: link,
      talk: () => [{ text: "I'm sorry but this cannot be used yet." }] });
    R.npcs.push({ name: "Attendant", key: "johto_safari_gate_p4", x: tx(21), z: tz(4), yaw: FACE.s, look: link,
      talk: () => [{ text: "This is the SAFARI ZONE LINK reception counter. You can exchange SAFARI ZONEs here." }, { text: "Please come again." }] });
    R.npcs.push({ name: "Attendant", key: "johto_safari_gate_p5", x: W - 0.75, z: tz(8), yaw: FACE.w, look: link,
      talk: () => [{ text: "This is the reception for the SAFARI ZONE LINK." }, { text: "...Or should I say...is going to be. We're still not ready." },
        { text: "Please come back later." }] });
    R.npcs.push({ name: "Baoba", key: "johto_safari_gate_baoba", x: tx(7), z: tz(12), yaw: FACE.s, look: { skin: "gentleman" },
      talk: () => [{ text: "BAOBA: It is you! It must have been a long way. Welcome to the SAFARI ZONE!" },
        { text: "It hasn't been open too long, but you can enjoy all the fun! Please feel free to enjoy my safari!" },
        { text: "I will keep upgrading my safari. I will let you know using the POKéGEAR if I make any changes." }] });
    return R;
  };

  /** A glass case of the SAFARI ZONE's things: SAFARI BALLs on a cushion, a pair of binoculars, a guidebook. */
  function displayGlass(R, x0, z0, x1, z1) {
    glassCase(R, x0, z0, x1, z1, (G, a, b, c, d) => {
      G.box(a + 0.2, 0.75, b + 0.2, c - 0.2, 0.8, d - 0.2, { all: "greenFabric" });
      for (const k of [0, 1, 2]) G.box(a + 0.4 + k * 0.45, 0.8, b + 0.55, a + 0.7 + k * 0.45, 1.1, b + 0.85, { all: "szBallGreen" });
      G.box(c - 0.9, 0.8, b + 0.4, c - 0.35, 0.95, b + 0.75, { all: "szMachineDark" });
      G.box(c - 0.95, 0.8, d - 0.55, c - 0.3, 0.86, d - 0.3, { all: "poster" });
    }, ["SAFARI BALLs on a green cushion, a pair of binoculars and a guidebook.", "Everything you need for the SAFARI ZONE."]);
    R.item("A glass case", "SAFARI BALLs on a green cushion, binoculars and a guidebook.");
  }
})();
