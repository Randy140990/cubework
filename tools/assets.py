#!/usr/bin/env python3
"""
Copies the Pokémon models, animations, textures and cries Retromon uses out of a Cobblemon jar, for all 251
Pokémon of Kanto and Johto, plus the Poké Ball model and its textures, into
src/main/resources/assets/retromon. The idle animations are kept with how the parts stand in that pose (shown, hidden,
moved), how it sleeps, walks, runs, swims, flies and hovers, and the one-off animations (cry, recoil, faint, physical,
special, status); the JSON is written compactly.

((0.90, John's 30 Dec: "I need you to obviously expand the animations of the Cobblemon equivalents") Cobblemon's faints,
attacks and status moves are written "q.bedrock_primary(...)" in its posers, and only "q.bedrock_stateful(...)" was read, so
none of them came across, nor its sleeping poses. They all do now: Cobblemon's own, none of them made or changed here.)

Cobblemon's models and textures are licensed CC BY-NC 3.0 by the Cobblemon team: the licence goes with them
(pokemon/LICENSE-cobblemon-models.txt) and CREDITS.txt says what was changed (only trimmed, renamed and
repacked; the models themselves are unchanged).

A few aren't in Cobblemon yet (Raikou, Entei, Suicune, Celebi): they borrow a stand-in's model until they are.

Usage: assets.py <Cobblemon jar>
"""
import json, os, re, shutil, sys, zipfile

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
OUT = os.environ.get("RETROMON_ASSETS") or os.path.join(ROOT, "src", "main", "resources", "assets", "retromon")
DATA = os.path.join(ROOT, "src", "main", "resources", "retromon", "data", "species.tsv")
STAND_INS = {"raikou": ("jolteon", 1.6), "entei": ("flareon", 1.7), "suicune": ("vaporeon", 1.6), "celebi": ("bellossom", 1.0)}
BALLS = ["poke_ball", "great_ball", "ultra_ball", "master_ball", "safari_ball", "fast_ball", "friend_ball", "heavy_ball", "level_ball", "love_ball",
         "lure_ball", "moon_ball", "park_ball"]


def species_list():
    out = []
    for line in open(DATA, encoding="utf-8"):
        if line.startswith("#") or not line.strip():
            continue
        r = line.rstrip("\n").split("\t")
        out.append((int(r[0]), r[1]))
    return out


def compact(data):
    return json.dumps(data, separators=(",", ":")).encode("utf-8")


def main(jar):
    z = zipfile.ZipFile(jar)
    names = z.namelist()
    nameset = set(names)
    sounds = {}
    licence = None
    for sub in ("pokemon",):
        d = os.path.join(OUT, sub)
        if os.path.isdir(d):
            for f in os.listdir(d):
                p = os.path.join(d, f)
                if os.path.isdir(p):
                    shutil.rmtree(p)
    tdir = os.path.join(OUT, "textures", "pokemon")
    if os.path.isdir(tdir):
        shutil.rmtree(tdir)
    os.makedirs(tdir, exist_ok=True)
    cdir = os.path.join(OUT, "sounds", "cry")
    if os.path.isdir(cdir):
        shutil.rmtree(cdir)
    os.makedirs(cdir, exist_ok=True)
    done, missing = [], []
    by_dex = {dex: sid for dex, sid in species_list()}
    for dex, sid in species_list():
        src_id, scale_mul = STAND_INS.get(sid, (sid, 1.0))
        src_dex = next((d for d, s in by_dex.items() if s == src_id), dex)
        cn = src_id.replace("_", "")
        prefix = f"assets/cobblemon/bedrock/pokemon/resolvers/{src_dex:04d}_"
        res = sorted(n for n in names if n.startswith(prefix) and n.endswith(".json"))
        if not res:
            missing.append(sid)
            continue
        folder = res[0].split("/")[5]
        base = json.loads(z.read(res[0]))
        var = base["variations"][0]
        geo_name = var["model"].split(":")[1]
        geos = [n for n in names if n.startswith(f"assets/cobblemon/bedrock/pokemon/models/{folder}/") and n.endswith(geo_name + ".json")]
        anims = [n for n in names if n.startswith(f"assets/cobblemon/bedrock/pokemon/animations/{folder}/") and n.endswith(".animation.json")]
        if not geos:
            missing.append(sid)
            continue
        geo = geos[0]
        poser_ref = var.get("poser", f"cobblemon:{cn}").split(":")[1]
        poser = [n for n in names if n.startswith(f"assets/cobblemon/bedrock/pokemon/posers/{folder}/") and n.endswith(f"/{poser_ref}.json")]
        tex_ref = var["texture"]
        if isinstance(tex_ref, dict):
            tex_ref = tex_ref["frames"][0]
        tex = "assets/cobblemon/" + tex_ref.split(":")[1]
        gen = "generation1" if src_dex <= 151 else "generation2"
        sp_path = f"data/cobblemon/species/{gen}/{cn}.json"
        species = json.loads(z.read(sp_path)) if sp_path in nameset else {}
        d = os.path.join(OUT, "pokemon", sid)
        os.makedirs(d, exist_ok=True)
        open(os.path.join(d, "model.geo.json"), "wb").write(compact(json.loads(z.read(geo))))
        if tex in nameset:
            open(os.path.join(tdir, f"{sid}.png"), "wb").write(z.read(tex))
        # Which animation it idles with in battle (and on the ground), from its poser.
        idle, ground = None, None
        # How the parts stand in that pose (Pidgey's open wings hidden, its closed ones shown), and its one-off
        # animations (a cry, flinching, attacking, fainting).
        idle_parts, ground_parts, actions, moving = None, None, {}, {}
        if poser:
            pj = json.loads(z.read(poser[0]))
            poses = pj.get("poses", {})

            def anim_of(pose):
                for a in pose.get("animations", []):
                    m = re.match(r"q\.bedrock\('([a-z0-9_]+)', '([a-z0-9_]+)'\)", a) if isinstance(a, str) else None
                    if m:
                        return (m.group(1), m.group(2))
                return None

            def odd(name, pair):
                # Poses that aren't how it stands or walks: asleep, ridden, jumping, in water, running.
                words = ("sleep", "ride", "jump", "swim", "water", "surface", "run", "sprint", "shoulder", "fly", "hover", "air")
                return any(w in name.lower() or w in pair[1] for w in words)

            def pick(cands, prefer):
                cands = [(n, p, anim_of(p)) for n, p in cands]
                cands = [c for c in cands if c[2]]
                for want in prefer:
                    for n, p, pair in cands:
                        if want(n, p, pair):
                            return n, p, pair
                return None

            # In battle: the battle pose it stands in (not the one it sleeps in).
            battle = [(n, p) for n, p in poses.items() if p.get("isBattle") and "SLEEP" not in p.get("poseTypes", [])]
            got = pick(battle, [lambda n, p, a: "STAND" in p.get("poseTypes", []) and not odd(n, a), lambda n, p, a: not odd(n, a), lambda n, p, a: True])
            if got:
                idle, idle_parts = got[2], got[1].get("transformedParts", [])
            # On the ground: its standing pose (the one used for its portrait), not a ridden jump or a swim.
            ground_c = [(n, p) for n, p in poses.items() if not p.get("isBattle") and not p.get("isTouchingWater") and "STAND" in p.get("poseTypes", [])]
            got = pick(ground_c, [lambda n, p, a: any(t in p.get("poseTypes", []) for t in ("PORTRAIT", "PROFILE", "NONE")) and not odd(n, a),
                                  lambda n, p, a: not odd(n, a), lambda n, p, a: True])
            if got:
                ground, ground_parts = got[2], got[1].get("transformedParts", [])
            # How it walks, flies and hovers (for Pokémon out in the world), each with its parts (Pidgey's wings open to fly).
            for kind, want in (("walk", "WALK"), ("fly", "FLY"), ("hover", "HOVER"), ("sleep", "SLEEP"), ("run", "WALK"), ("swim", "SWIM")):
                c = [(n, p) for n, p in poses.items() if (kind in ("sleep", "swim") or not p.get("isBattle") and not p.get("isTouchingWater")) and want in p.get("poseTypes", [])]
                calm = ("ride", "jump", "run", "sprint", "sleep")
                if kind in ("sleep", "run", "swim"):
                    # (Only ones that are that: a run by its name; a swim on the water's top before one under it; a sleep on land.)
                    words = {"sleep": ("sleep",), "run": ("run", "sprint", "gallop"), "swim": ("swim",)}[kind]
                    got = pick(c, [lambda n, p, a: any(w in a[1] for w in words) and "surface" in a[1] if kind == "swim" else any(w in a[1] for w in words) and not any(
                        w in n.lower() or w in a[1] for w in ("water", "ride", "battle")), lambda n, p, a: any(w in a[1] for w in words) and "ride" not in n.lower()])
                    if got:
                        moving[kind] = (got[2], got[1].get("transformedParts", []))
                    continue
                got = pick(c, [lambda n, p, a: kind in n.lower() and not any(w in n.lower() or w in a[1] for w in calm),
                               lambda n, p, a: not any(w in n.lower() or w in a[1] for w in calm), lambda n, p, a: True])
                if got:
                    moving[kind] = (got[2], got[1].get("transformedParts", []))
            for name, a in pj.get("animations", {}).items():
                m = re.match(r"q\.bedrock(?:_stateful|_primary)\('([a-z0-9_]+)', '([a-z0-9_]+)'", a) if isinstance(a, str) else None
                if m and name in ("cry", "recoil", "faint", "physical", "special", "status"):
                    actions[name] = (m.group(1), m.group(2))
        all_anims = {}
        for a in anims:
            try:
                all_anims.update(json.loads(z.read(a)).get("animations", {}))
            except Exception:
                pass
        def key(pair):
            if not pair:
                return None
            k = f"animation.{pair[0]}.{pair[1]}"
            return k if k in all_anims else None
        idle_k, ground_k = key(idle), key(ground)
        if not idle_k:
            idle_k = ground_k or next((k for k in all_anims if k.endswith(".ground_idle")), None) or next((k for k in all_anims if "idle" in k), None)
        action_k = {n: key(pair) for n, pair in actions.items() if key(pair)}
        # Some posers leave out ones their animations have (their file names them plainly): those too.
        stem = (idle_k or ground_k or "").rsplit(".", 1)[0]
        for n, tries in (("cry", ("cry", "battle_cry")), ("recoil", ("recoil", "hurt", "battle_recoil")), ("faint", ("faint", "battle_faint")),
                         ("physical", ("physical", "physical1", "physical_attack", "battle_physical")), ("special", ("special", "special1", "special_attack", "battle_special")), ("status", ("status", "status1", "battle_status"))):
            if n not in action_k and stem:
                k = next((f"{stem}.{t}" for t in tries if f"{stem}.{t}" in all_anims), None)
                if k: action_k[n] = k
        def parts_of(lst):
            out = []
            for t in lst or []:
                entry = {"part": t.get("part")}
                vis = t.get("isVisible", t.get("visible"))
                if vis is not None:
                    entry["visible"] = bool(vis)
                for k2 in ("position", "rotation"):
                    if k2 in t:
                        entry[k2] = t[k2]
                if entry["part"] and len(entry) > 1:
                    out.append(entry)
            return out
        poses_k = {}
        for kind, (pair, plist) in moving.items():
            if key(pair):
                poses_k[kind] = {"anim": key(pair), "parts": parts_of(plist)}
        # (And poses its posers write another way, 60 of them walks: by their plain names. Ones marked WIP are left.)
        for n, tries in (("sleep", ("sleep", "ground_sleep", "sleep_ground")), ("walk", ("ground_walk", "walk")), ("run", ("ground_run", "ground_sprint")), ("fly", ("air_fly",))):
            if n in poses_k or not stem: continue
            k = next((f"{stem}.{t}" for t in tries if f"{stem}.{t}" in all_anims), None)
            pl = ground_parts if n in ("walk", "run") and ground_parts is not None else idle_parts if idle_parts is not None else ground_parts
            if k and (n != "fly" or not pl): poses_k[n] = {"anim": k, "parts": parts_of(pl)}
        keep = {k: all_anims[k] for k in (idle_k, ground_k, *action_k.values(), *(v["anim"] for v in poses_k.values())) if k}
        open(os.path.join(d, "anim.json"), "wb").write(compact({"format_version": "1.8.0", "animations": keep}))
        layers = []
        for i, layer in enumerate(var.get("layers", [])):
            t = layer.get("texture")
            if t is None:
                continue
            frames = t.get("frames") if isinstance(t, dict) else [t]
            out_frames = []
            for j, f in enumerate(frames):
                src = "assets/cobblemon/" + f.split(":")[1]
                if src not in nameset:
                    continue
                name = f"{sid}_layer{i}_{j}.png"
                open(os.path.join(tdir, name), "wb").write(z.read(src))
                out_frames.append(f"retromon:textures/pokemon/{name}")
            if out_frames:
                layers.append({"frames": out_frames, "fps": t.get("fps", 0) if isinstance(t, dict) else 0, "emissive": layer.get("emissive", False),
                               "translucent": layer.get("translucent", False)})
        parts = []
        for t in (idle_parts if idle_parts is not None else ground_parts) or []:
            entry = {"part": t.get("part")}
            vis = t.get("isVisible", t.get("visible"))
            if vis is not None:
                entry["visible"] = bool(vis)
            for k in ("position", "rotation"):
                if k in t:
                    entry[k] = t[k]
            if entry["part"] and len(entry) > 1:
                parts.append(entry)
        info = {"scale": species.get("baseScale", 1.0) * scale_mul, "idle": idle_k, "ground": ground_k, "texture": f"retromon:textures/pokemon/{sid}.png",
                "layers": layers, "height": species.get("hitbox", {}).get("height", 1.0) * scale_mul, "standIn": src_id if src_id != sid else None,
                "parts": parts, "actions": action_k, "poses": poses_k}
        open(os.path.join(d, "info.json"), "wb").write(compact(info))
        cry = f"assets/cobblemon/sounds/pokemon/{cn}/{cn}_cry.ogg"
        if cry in nameset:
            open(os.path.join(cdir, f"{sid}.ogg"), "wb").write(z.read(cry))
            sounds[f"cry.{sid}"] = {"sounds": [{"name": f"retromon:cry/{sid}", "volume": 0.8}]}
        lic = geo.rsplit("/", 1)[0] + "/license"
        if lic in nameset and licence is None:
            licence = z.read(lic)
        done.append(sid)
    # The Poké Ball: one model, a texture per kind of ball.
    bd = os.path.join(OUT, "pokemon", "poke_ball")
    os.makedirs(bd, exist_ok=True)
    open(os.path.join(bd, "model.geo.json"), "wb").write(compact(json.loads(z.read("assets/cobblemon/bedrock/poke_balls/models/poke_ball.geo.json"))))
    open(os.path.join(bd, "anim.json"), "wb").write(compact({"format_version": "1.8.0", "animations": {}}))
    open(os.path.join(bd, "info.json"), "wb").write(compact({"scale": 0.5, "idle": None, "ground": None, "texture": "retromon:textures/pokemon/ball_poke_ball.png",
                                                             "layers": [], "height": 0.3}))
    for b in BALLS:
        src = f"assets/cobblemon/textures/item/poke_balls/models/{b}.png"
        if src in nameset:
            open(os.path.join(tdir, f"ball_{b}.png"), "wb").write(z.read(src))
    # Keep the sounds file's other entries (music and the like) and replace the cries.
    sj_path = os.path.join(OUT, "sounds.json")
    existing = json.load(open(sj_path)) if os.path.exists(sj_path) else {}
    existing = {k: v for k, v in existing.items() if not k.startswith("cry.")}
    existing.update(sounds)
    json.dump(existing, open(sj_path, "w"), indent=1)
    if licence:
        open(os.path.join(OUT, "pokemon", "LICENSE-cobblemon-models.txt"), "wb").write(licence)
    open(os.path.join(OUT, "pokemon", "CREDITS.txt"), "w").write(
        "Pokemon and Poke Ball models, animations, textures and cries: by the Cobblemon team (https://cobblemon.com),\n"
        "licensed under Creative Commons Attribution-NonCommercial 3.0 (see LICENSE-cobblemon-models.txt).\n"
        "Changes: trimmed to the animations Retromon plays, renamed and repacked; the models, animations and textures\n"
        "are otherwise unchanged. Raikou, Entei, Suicune and Celebi use stand-in models until Cobblemon has them.\n"
        "Retromon is free and non-commercial.\n")
    n = {}
    for sid in done:
        i = json.load(open(os.path.join(OUT, "pokemon", sid, "info.json")))
        for k in list(i["actions"]) + list(i["poses"]): n[k] = n.get(k, 0) + 1
    print(len(done), "Pokémon;", "missing:", missing)
    print("animations, of 251:", n)


main(sys.argv[1])
