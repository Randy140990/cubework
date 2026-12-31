// (0.90) What JOHTO's story brought: fishing and the rest by the water and the trees, the ferry's crossing on the map,
// and the HALL OF FAME.
screen("water", "In the world", "Fishing, SURF and HEADBUTT", {
  scene: "town", sceneOpts: () => ({}),
  what: "Facing the water with a rod: SURF (if one of your team can), fish, or nothing. Your line goes out; you wait; it bites, or it doesn't. What bites depends on the place and on the rod, as the Town Map's FISHING says. Facing a tree in JOHTO with somebody who knows HEADBUTT: give it a knock, and see who falls out.",
  mod: "Angling: SPACE at the water's edge, or the rod from your BAG (or its registered key, G); SPACE at a tree's trunk. Wild POKéMON come up as you SURF, too.",
  tags: ["New"], try: ["Choose FISH: sometimes there's a bite, sometimes not.", "Tab for the tree instead of the water."],
  make(arg) {
    const C = ctl(), tree = !!(arg && arg.tree);
    const again = () => { if (C.alive()) go("water", { tree }); };
    const NAMES = tree ? ["exeggcute", "spearow", "aipom", "heracross"] : ["magikarp", "poliwag", "goldeen", "krabby"], who = NAMES[Math.floor(Math.random() * NAMES.length)], bite = Math.random() < 0.65;
    (async () => {
      await C.wait(500);
      if (tree) {
        const k = await C.say([{ text: "A POKéMON could be in this tree." }, { text: `Would **${ourName(G.party[4].sid)}** like to HEADBUTT it?`, ask: ["YES", "NO"] }]);
        if (k !== 0) return later(900, again);
        await C.say([{ text: `**${ourName(G.party[4].sid)}** did a HEADBUTT!` }, { text: bite ? "Something fell out of the tree!" : "Nope. Nothing..." }]);
        if (bite) await C.say([{ text: `Wild **${ourName(who)}** appeared!` }]);
        return later(900, again);
      }
      const k = await C.say([{ text: "The water is dyed a deep blue..." }, { text: "What would you like to do?", ask: ["SURF", "FISH", "NOTHING"] }]);
      if (k === 0) await C.say([{ text: "**SEALIFT** used SURF!".replace("SEALIFT", ourName("lapras")) }]);
      else if (k === 1) {
        const dots = box(590, 300, 100, null, "", `<div style="display:flex;gap:12px;justify-content:center">${[0, 1, 2].map(i => `<span style="width:16px;height:16px;border-radius:50%;background:#fff;box-shadow:0 2px 6px rgba(30,40,84,.4);animation:wdot 1.2s ${i * 0.2}s infinite">&nbsp;</span>`).join("")}</div><style>@keyframes wdot{0%,60%,100%{opacity:.25;transform:none}30%{opacity:1;transform:translateY(-10px)}}</style>`);
        await C.wait(2200); dots.remove(); if (!C.alive()) return;
        await C.say([{ text: bite ? "Oh! A bite!" : "Not even a nibble..." }]);
        if (bite) await C.say([{ text: `Wild **${ourName(who)}** appeared!` }]);
      }
      later(900, again);
    })();
    hints([["TAB", tree ? "By the water" : "At a tree"], ["B", "Back"]]);
    return { key: k => { if (k === "tab") { go("water", { tree: !tree }); return true; } if (C.key(k)) return true; if (k === "b") go("hud"); return true; } };
  }
});
screen("crossing", "In the world", "The ferry, on the map", {
  what: "Your crossing, on the Town Map itself: the ship goes out along her route, a white wake behind her, to the harbour you chose at the SAILOR's. Halfway you're in the ship's lounge, to walk about and talk to people; then the map again, and in to land.",
  mod: "Ferry and Voyage: the S.S. ANNE and the S.S. AQUA, between VERMILION, CINNABAR, OLIVINE and CIANWOOD (with the S.S. TICKET, once you've been). In the game you see your own ship leave and come in first, then this.",
  tags: ["New"], try: ["Left and right for the other crossings."],
  make(arg) {
    const PORT = { "VERMILION CITY": [-351, 600], "CINNABAR ISLAND": [-762, 914], "OLIVINE CITY": [-2276, 610], "CIANWOOD CITY": [-2502, 760] };
    const RUNS = [["VERMILION CITY", "OLIVINE CITY"], ["OLIVINE CITY", "CIANWOOD CITY"], ["CIANWOOD CITY", "VERMILION CITY"], ["VERMILION CITY", "CINNABAR ISLAND"]];
    const n = arg && arg.n || 0, [from, to] = RUNS[n], [ax, az] = PORT[from], [bx, bz] = PORT[to], south = Math.max(az, bz) > 860 ? 1140 : 1080;
    backdrop("#348CCE");
    const cv = document.createElement("canvas"); cv.width = 1280; cv.height = 720; Object.assign(cv.style, { position: "absolute", left: 0, top: 0, width: "1280px", height: "720px" }); add(cv);
    const g = cv.getContext("2d"), lx = Math.min(ax, bx) - 170, rx = Math.max(ax, bx) + 170, tz = Math.min(az, bz) - 150, foot = Math.max(Math.max(az, bz), (Math.max(az, bz) + 3 * south) / 4) + 70;
    const z = Math.min(1.5, 1280 / (rx - lx), 620 / (foot - tz)), cx = (lx + rx) / 2, cz = (tz + foot) / 2, X = x => (x - cx) * z + 640, Y = y => (y - cz) * z + 372;
    const bez = (a, b, c, d, t) => { const u = 1 - t; return u * u * u * a + 3 * u * u * t * b + 3 * u * t * t * c + t * t * t * d; };
    const imgs = [["kanto", REGION("kanto")], ["johto", REGION("johto")]].map(([r, R]) => [mapImage(r), R.box]);
    const t0 = performance.now(); let alive = GEN;
    const C = ctl(); alive = GEN;
    const pill = (x, y, w, h, c) => { g.fillStyle = c; g.beginPath(); g.roundRect(x, y, w, h, h / 2); g.fill(); };
    const words = (s, x, y, size) => { g.font = `900 ${size}px "Nunito Sans", system-ui, sans-serif`; g.textAlign = "center"; g.textBaseline = "middle"; g.fillStyle = "#26304A"; g.fillText(s, x, y); };
    const harbour = (x, y, name) => { g.fillStyle = "#fff"; g.beginPath(); g.roundRect(x - 11, y - 11, 22, 22, 7); g.fill(); g.fillStyle = "#E5525C"; g.beginPath(); g.roundRect(x - 8, y - 8, 16, 16, 5); g.fill();
      g.font = `900 17px "Nunito Sans", system-ui, sans-serif`; const w = g.measureText(name).width + 22, px = Math.max(30, Math.min(1250 - w, x - w / 2)); pill(px, y - 44, w, 27, "rgba(255,255,255,.95)"); words(name, px + w / 2, y - 30, 17); };
    const paint = () => {
      if (!C.alive()) return;
      const s = ((performance.now() - t0) / 1000 % 8) / 6.4, k = Math.min(1, s), got = k * k * (3 - 2 * k), dir = bx < ax ? -1 : 1;
      g.fillStyle = "#348CCE"; g.fillRect(0, 0, 1280, 720); g.imageSmoothingEnabled = true;
      for (const [im, b] of imgs) if (im.complete && im.width) g.drawImage(im, X(b[0]), Y(b[1]), (b[2] - b[0]) * z, (b[3] - b[1]) * z);
      g.lineWidth = 5; g.lineCap = "round"; g.strokeStyle = "rgba(255,255,255,.95)"; g.beginPath();
      for (let i = 0; i <= 64; i++) { const t = Math.min(got, i / 64); g.lineTo(X(bez(ax, ax, bx, bx, t)), Y(bez(az, south, south, bz, t))); if (t >= got) break; } g.stroke();
      g.fillStyle = "rgba(255,255,255,.6)"; for (let i = 0; i <= 64; i += 2) { const t = i / 64; if (t <= got) continue; g.beginPath(); g.arc(X(bez(ax, ax, bx, bx, t)), Y(bez(az, south, south, bz, t)), 2.6, 0, 7); g.fill(); }
      harbour(X(ax), Y(az), from); harbour(X(bx), Y(bz), to);
      const sx = X(bez(ax, ax, bx, bx, got)), sy = Y(bez(az, south, south, bz, got)) - 6 + Math.sin(performance.now() / 310) * 1.6;
      g.save(); g.translate(sx, sy); g.scale(dir, 1);
      const poly = (p, c) => { g.fillStyle = c; g.beginPath(); for (let i = 0; i < p.length; i += 2) g.lineTo(p[i], p[i + 1]); g.closePath(); g.fill(); }, rr = (x, y, w, h, r, c) => { g.fillStyle = c; g.beginPath(); g.roundRect(x, y, w, h, r); g.fill(); };
      g.fillStyle = "rgba(14,42,82,.35)"; g.beginPath(); g.ellipse(0, 12, 34, 7, 0, 0, 7); g.fill();
      poly([-33, -5, 38, -7, 25, 14, -27, 14], "#22366B"); poly([-30, -2, 33, -4, 26, 7, -28, 7], "#fff"); poly([-28, 7, 26, 7, 23, 11.5, -25.5, 11.5], "#D8434E");
      rr(-21, -17, 40, 14, 4, "#22366B"); rr(-19, -15, 36, 12, 3, "#fff"); for (let i = 0; i < 4; i++) rr(-15 + i * 8, -11.5, 4.5, 4.5, 1.4, "#9FD0F2");
      rr(-11, -30, 12, 14, 3, "#22366B"); rr(-9, -28, 8, 12, 2, "#3F8EDC"); rr(-9, -25, 8, 3, 0, "#fff");
      for (let i = 0; i < 3; i++) { const q = (performance.now() / 1000 + i / 3) % 1; g.fillStyle = `rgba(242,247,255,${(1 - q) * 0.65})`; g.beginPath(); g.ellipse(-(5 + q * 26), -32 - q * 10, 3 + q * 6, 2.6 + q * 5, 0, 0, 7); g.fill(); }
      g.restore();
      g.font = `600 30px Fredoka, system-ui, sans-serif`; const w = g.measureText("TO " + to).width + 72; pill(640 - w / 2, 40, w, 58, "rgba(255,255,255,.96)"); g.textAlign = "center"; g.textBaseline = "middle"; g.fillStyle = "#26304A"; g.fillText("TO " + to, 640, 71);
      requestAnimationFrame(paint);
    };
    paint(); hints([["◀▶", "Other crossings"], ["B", "Back"]]);
    return { key: k => { if (k === "left" || k === "right") go("crossing", { n: (n + (k === "right" ? 1 : RUNS.length - 1)) % RUNS.length }); else if (k === "b") go("hud"); return true; } };
  }
});
// (Which of them's on the stand: the scene's made before the screen, and only then has a stand in it.)
let HALL_AT = -1;
screen("hall", "The end", "Hall of Fame", {
  scene: "model", sceneOpts: () => ({ sid: G.party[Math.max(0, Math.min(HALL_AT, G.party.length - 1))].sid, ox: 0.95, stand: HALL_AT >= 0 && HALL_AT < G.party.length, walk: false }),
  what: "After the CHAMPION, twice over: once in KANTO and once in JOHTO. The hall's name, then each of your team by themselves on the stand with their own cry (their card: name, level, types and moves), then all of you together, and your play time.",
  mod: "HallScreen: from the CHAMPION's room at the end of KANTO, and again at the end of JOHTO. The credits follow.",
  tags: ["New"], try: ["A for the next of your team."],
  make(arg) {
    const C = ctl(), at = arg && arg.at != null ? arg.at : -1, T6 = G.party;
    if (HALL_AT !== at) { HALL_AT = at; later(0, () => go("hall", { at })); return { key: () => true }; }
    backdrop("linear-gradient(180deg,#1A1440,#4A2A5E)"); bgAdd("", { background: "radial-gradient(ellipse 60% 70% at 50% 86%, rgba(255,216,138,.42), rgba(232,154,90,.15) 55%, transparent)" });
    bgAdd("", { background: "conic-gradient(from 150deg at 50% 118%, transparent 0 14deg, rgba(255,233,168,.10) 18deg 24deg, transparent 28deg 34deg, rgba(255,233,168,.10) 38deg 44deg, transparent 48deg)" });
    const go2 = n => { HALL_AT = n; go("hall", { at: n }); };
    if (at < 0) { SC.model.hide = true; box(0, 268, 1280, null, "g-fadein", `<div style="text-align:center"><div class="g-title" style="font-size:64px;letter-spacing:4px;color:#FFE9A8">HALL OF FAME</div><div style="font-size:24px;font-weight:900;color:#fff;margin-top:10px">KANTO</div></div>`); later(1900, () => go2(0)); }
    else if (at < T6.length) {
      const p = T6[at], d = sp(p.sid); SC.model.hide = false; SC.model.show(p.sid);
      box(780, 190, 420, 300, "g-panel g-pop", `<div style="padding:24px 26px"><div style="display:flex;align-items:center;justify-content:space-between"><span style="padding:4px 14px;border-radius:999px;background:#F0A030;color:#fff;font-weight:900;font-size:16px">No. ${at + 1}</span><span style="font-weight:900;font-size:24px">Lv ${p.lv}</span></div>
        <div class="g-title" style="font-size:36px;margin-top:16px">${esc(ourName(p.sid))}</div><div style="display:flex;gap:10px;margin-top:16px">${d.stats.types.map(typeChip).join("")}</div>
        <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px 14px;margin-top:22px;font-size:17px;font-weight:900">${p.moves.map(m => `<span>${esc(m)}</span>`).join("")}</div></div>`);
      later(4600, () => go2(at + 1));
    } else {
      SC.model.hide = true;
      box(0, 48, 1280, null, "g-fadein", `<div style="text-align:center"><div class="g-title" style="font-size:46px;letter-spacing:3px;color:#FFE9A8">HALL OF FAME</div><div style="font-size:24px;font-weight:900;color:#fff;margin-top:8px">${esc(G.name)}, CHAMPION of KANTO</div></div>`);
      box(40, 220, 1200, null, "", `<div style="display:flex;justify-content:center;gap:18px">${T6.map(p => `<div class="g-panel" style="position:relative;width:176px;height:236px;text-align:center;padding-top:14px;box-sizing:border-box"><div style="height:136px;display:grid;place-items:center">${pic(p.sid, 132)}</div><div style="font-size:${ourName(p.sid).length > 11 ? 15 : 18}px;font-weight:900;margin-top:6px">${esc(ourName(p.sid))}</div><div style="font-size:16px;font-weight:900;color:var(--g-muted)">Lv ${p.lv}</div></div>`).join("")}</div>
        <div style="text-align:center;margin-top:26px;font-size:20px;font-weight:900;color:#fff">Play time ${esc(G.time)}</div>`);
      hints([["A", "Go on"]]);
    }
    return { key: k => { if (k === "a" || k === "b" || k === "right") at < T6.length ? go2(at + 1) : go("title"); return true; }, leave() { SC.model.hide = false; HALL_AT = -1; } };
  }
});
// Each in its place in the list, not at its foot.
(() => { const put = (id, after) => { const s = BY[id]; SCREENS.splice(SCREENS.indexOf(s), 1); SCREENS.splice(SCREENS.indexOf(BY[after]) + 1, 0, s); }; put("water", "talk"); put("crossing", "water"); put("hall", "whiteout"); })();
