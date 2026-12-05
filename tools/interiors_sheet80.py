#!/usr/bin/env python3
"""
(0.80, John's 28 Nov 17:24: "one spreadsheet needs to be provided to do with all interiors, with a tag in column A,
which is its Kanto Johto, and then in order from Pallet Town ... once you get to Victory Road and then obviously the
Elite 4, you would then go into ... Route 27, 28 or 26 ... and then the first town that you spawn in Johto, and then
following the Johto story.")

Every interior, Kanto's and Johto's, buildings and caves, in the order you come to them: Kanto from the Interior
Viewer's menu order (tools/interior/app.js MENU_ORDER, its story order), each town's Center and Mart put in; Johto as
below. Each one's door on John's map from the mod's doors (tools/interior/export/tomod.py DOORS, the caves' own files)
or, for the ones being built, from tools/johto_doors79.json (HeartGold's door matched to his) and the ones found by
hand.

    python3 -I tools/interiors_sheet80.py <interior export.json> <out.xlsx>
"""
import json, os, re, sys

from openpyxl import Workbook
from openpyxl.styles import Alignment, Border, Font, PatternFill, Side
from openpyxl.utils import get_column_letter
from openpyxl.worksheet.datavalidation import DataValidation
from openpyxl.formatting.rule import FormulaRule

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
RES = os.path.join(ROOT, "src/main/resources/retromon/interiors")

IN, NEW, CAVE, NOMAP, LEFT = "In the mod", "New this round", "Waiting on you", "Not on the map yet", "Left out"


def mod_doors():
    src = open(os.path.join(HERE, "interior/export/tomod.py")).read()
    src = src[:src.rfind("\nmain()")]
    g = {"__name__": "tomod", "__file__": os.path.join(HERE, "interior/export/tomod.py")}
    exec(compile(src, "tomod.py", "exec"), g)
    D = dict(g["DOORS"])
    for f in os.listdir(RES):
        if f.endswith(".json") and f not in ("rooms.json", "prop_models.json"):
            D.update(json.load(open(os.path.join(RES, f))).get("doors") or {})
    return D


WAY = {"s": "walk in heading north", "n": "walk in heading south", "e": "walk in heading west", "w": "walk in heading east"}


def door_text(blocks, face="s"):
    xs = sorted({b[0] for b in blocks}); ys = sorted({b[1] for b in blocks}); zs = sorted({b[2] for b in blocks})
    rng = lambda v: str(v[0]) if len(v) == 1 else "%d to %d" % (v[0], v[-1])
    return "x %s, y %s, z %s (%s)" % (rng(xs), rng(ys), rng(zs), WAY.get(face, ""))


def menu_order():
    s = open(os.path.join(HERE, "interior/app.js")).read()
    i = s.find("const MENU_ORDER"); j = s.find("];\n", i)
    body = s[i:j]
    return [(m.group(1), re.findall(r'"(\w+)"', m.group(2))) for m in re.finditer(r'\["([^"]+)", \[([^\]]*)\]\]', body)]


LEAGUE = {"indigo_plateau_lobby", "loreleis_room", "brunos_room", "agathas_room", "lances_room", "champions_room", "hall_of_fame"}


def kind(rid, name):
    n = (rid + " " + name).lower()
    if rid in LEAGUE: return "League"
    if rid.startswith("safari_rest") or rid == "safari_secret_house": return "House"
    for k, t in (("gym", "Gym"), ("center", "Pokémon Center"), ("mart_", "Dept. Store"), ("mart", "Poké Mart"), ("gate", "Gate"), ("lab", "Lab"),
                 ("tower", "Tower"), ("forest", "Forest"), ("cave", "Cave"), ("mt_moon", "Cave"), ("digletts", "Cave"), ("tunnel", "Cave"),
                 ("seafoam", "Cave"), ("victory_road", "Cave"), ("ss_anne", "Ship"), ("hideout", "Hideout"), ("ug_", "Underground"),
                 ("silph", "Office"), ("museum", "Museum"), ("game_corner", "Game Corner"), ("mansion", "Mansion"), ("power_plant", "Power Plant"),
                 ("safari_zone", "Safari Zone"), ("dojo", "Dojo"),
                 ("station", "Station"), ("school", "School"), ("hotel", "Hotel"), ("diner", "Restaurant"), ("office", "Office"), ("club", "Club"),
                 ("daycare", "Day-Care"), ("bike", "Shop")):
        if k in n: return t
    return "House"


CAVE_NAMES = {"viridian_forest": ("Viridian Forest", ""), "mt_moon_1f": ("Mt. Moon", "1F"), "mt_moon_b1f": ("Mt. Moon", "B1F"), "mt_moon_b2f": ("Mt. Moon", "B2F"),
              "digletts_s": ("Diglett's Cave", "Route 11 end"), "digletts_b1f": ("Diglett's Cave", "B1F"), "digletts_n": ("Diglett's Cave", "Route 2 end"),
              "rock_tunnel_1f": ("Rock Tunnel", "1F"), "rock_tunnel_b1f": ("Rock Tunnel", "B1F"), "safari_zone": ("Safari Zone", "All four areas"),
              "seafoam_islands_1f": ("Seafoam Islands", "1F"), "seafoam_islands_b1f": ("Seafoam Islands", "B1F"), "seafoam_islands_b2f": ("Seafoam Islands", "B2F"),
              "seafoam_islands_b3f": ("Seafoam Islands", "B3F"), "seafoam_islands_b4f": ("Seafoam Islands", "B4F"), "victory_road_1f": ("Victory Road", "1F"),
              "victory_road_2f": ("Victory Road", "2F"), "victory_road_3f": ("Victory Road", "3F"), "cerulean_cave_1f": ("Cerulean Cave", "1F"),
              "cerulean_cave_2f": ("Cerulean Cave", "2F"), "cerulean_cave_b1f": ("Cerulean Cave", "B1F"), "ilex_forest": ("Ilex Forest", ""),
              "ruins_of_alph": ("Ruins of Alph", "The ruins between the two gates"), "silver_cave_room_1": ("Mt. Silver", "Room 1"),
              "silver_cave_room_2": ("Mt. Silver", "Room 2"), "silver_cave_room_3": ("Mt. Silver", "Room 3 (Red)"), "silver_cave_item_rooms": ("Mt. Silver", "Item rooms"),
              "dark_cave_violet_entrance": ("Dark Cave", "Violet City side"), "dark_cave_blackthorn_entrance": ("Dark Cave", "Blackthorn City side"),
              "ice_path_1f": ("Ice Path", "1F"), "ice_path_b1f": ("Ice Path", "B1F"), "ice_path_b2f_mahogany_side": ("Ice Path", "B2F, Mahogany side"),
              "ice_path_b2f_blackthorn_side": ("Ice Path", "B2F, Blackthorn side"), "ice_path_b3f": ("Ice Path", "B3F")}
CAVE_TYPE = {"viridian_forest": "Forest", "ilex_forest": "Forest", "safari_zone": "Safari Zone", "ruins_of_alph": "Ruins"}

# Each Kanto town's (or route's) Center and Mart: the menu's place for it.
SHOPS = {"Viridian City": "viridian", "Routes 3 and 4: Mt. Moon": "route_4", "Pewter City": "pewter_city", "Cerulean City": "cerulean_city",
         "Vermilion City": "vermilion_city", "Route 10: Rock Tunnel and the Power Plant": "route_10", "Lavender Town": "lavender_town", "Celadon City": "celadon_city",
         "Fuchsia City": "fuchsia_city", "Saffron City": "saffron_city", "Cinnabar Island": "cinnabar_island"}
KANTO_EXTRA = {"Saffron City": ["saffron_magnet_train_station"]}
KANTO_NOTES = {"gate_johto": "Its west door is Route 28's and its south door Route 26's: Johto starts here.",
               "safari_gate": "Kanto's Safari Zone (Fuchsia City). Johto's is at the end of Route 48.",
               "power_plant": "A building, built as an interior like the caves."}


def place_label(lbl):
    return lbl.replace("Johto: ", "")


def main():
    exp, out = sys.argv[1], sys.argv[2]
    E = json.load(open(exp))["rooms"]
    D = mod_doors()
    by_room = {}
    for k, v in D.items(): by_room.setdefault(v["room"], []).append((k, v))
    J = json.load(open(os.path.join(HERE, "johto_doors79.json")))
    HG = {}
    for o in J:
        if o.get("door"): HG.setdefault(o["hgss"], []).append(o["door"])

    def door_of(rid, keys=None, floor=""):
        ds = [v for k, v in by_room.get(rid, []) if keys is None or k in keys]
        if not ds:
            if rid == "viridian_forest": return "(through the Route 2 gates)"
            f = floor.lower()
            if re.match(r"b\d", f): return "(downstairs)"
            if re.match(r"([2-9]|1[01])f", f) or "upstairs" in f or "roof" in f: return "(upstairs)"
            return "(inside)"
        return "; ".join(door_text(v["door"], v.get("face", "s")) for v in ds)

    rows = []

    def add(region, place, interior, floor, typ, status, rid, door, notes=""):
        rows.append([region, len(rows) + 1, place, interior, floor, typ, status, rid, door, notes])

    # ---- Kanto, the Viewer's menu order (its story order), each town's Center and Mart after its first rooms.
    for lbl, ids in menu_order():
        if lbl.startswith("Johto"): continue
        place = place_label(lbl)
        for rid in ids + KANTO_EXTRA.get(lbl, []):
            if rid in ("center", "mart"): continue
            if rid in CAVE_NAMES:
                nm, fl = CAVE_NAMES[rid]
                add("Kanto", place, nm, fl, CAVE_TYPE.get(rid, "Cave"), IN, rid, door_of(rid, floor=fl), KANTO_NOTES.get(rid, ""))
                continue
            r = E.get(rid)
            if r is None: continue
            nm, fl = r.get("name", rid), r.get("floor", "")
            if fl in (nm, place, place.split(":")[0]) or fl.endswith("City") or fl.endswith("Town"): fl = fl if fl not in (nm,) and not fl.endswith(("City", "Town")) else ""
            add("Kanto", place, nm, fl, kind(rid, nm), IN, rid, door_of(rid, floor=fl), KANTO_NOTES.get(rid, ""))
        if lbl in SHOPS:
            p = SHOPS[lbl]
            for rid, nm, key in (("center", "Pokémon Center", p + "_center"), ("mart", "Poké Mart", p + "_mart")):
                if key in D: add("Kanto", place, nm, "", "Pokémon Center" if rid == "center" else "Poké Mart", IN, rid, door_text(D[key]["door"], D[key].get("face", "s")))

    # ---- Johto: from the Route 22 gate, Route 28 (and Mt. Silver) to the west and Routes 26 and 27 to the south,
    # then New Bark Town and the story.
    def hg(header, i=0, face=None):
        ds = HG.get(header) or []
        if not ds: return ""
        d = ds[i]
        f = face or ("n" if d.get("facing") == "south" else "s")
        return door_text([[d["x0"], d["y"], d["z0"]], [d["x1"], d["y"], d["z1"]]], f)

    def blocks(x0, x1, y, z, face="s"):
        return door_text([[x0, y, z], [x1, y, z]], face)

    def mod(rid, key):
        v = D[key]
        return door_text(v["door"], v.get("face", "s"))

    J_ = "Johto"
    sv = "The story sends you here last, after the Johto League (you need all sixteen badges)."
    add(J_, "Route 28", "Steel Wing house", "", "House", NEW, "route28_steel_wing_house", hg("MAP_ROUTE_28_HOUSE"), "A celebrity's hideaway: TM STEEL WING.")
    add(J_, "Route 28", "Pokémon Center", "Mt. Silver", "Pokémon Center", IN, "center", mod("center", "silver_cave_outside_center"))
    for rid in ("silver_cave_room_1", "silver_cave_room_2", "silver_cave_room_3", "silver_cave_item_rooms"):
        nm, fl = CAVE_NAMES[rid]
        add(J_, "Route 28: Mt. Silver", nm, fl, "Cave", IN, rid, door_of(rid) if rid == "silver_cave_room_1" else "(inside)", sv if rid == "silver_cave_room_1" else "")
    add(J_, "Route 26", "Route 26 house", "The house that heals you", "House", NEW, "route26_heal_house", blocks(-973, -972, 20, 669))
    add(J_, "Route 26", "Day-of-Week Siblings' house", "", "House", NEW, "route26_siblings_house", blocks(-993, -992, 20, 704))
    add(J_, "Route 27", "Sandstorm house", "", "House", NEW, "route27_sandstorm_house", hg("MAP_ROUTE_27_HOUSE"), "TM SANDSTORM, for a POKéMON that loves you.")
    add(J_, "Route 27", "Tohjo Falls", "", "Cave", CAVE, "", "", "I sent you its build on 27 Nov, ready to place.")
    nb = "New Bark Town"
    add(J_, nb, "Prof. Elm's Lab", "", "Lab", IN, "elms_lab", door_of("elms_lab"))
    add(J_, nb, "Prof. Elm's House", "", "House", IN, "elms_house", door_of("elms_house"), "Its door is on the lab's east wall.")
    add(J_, nb, "Your house", "Downstairs", "House", IN, "nb_house1", door_of("nb_house1"))
    add(J_, nb, "Your room", "Upstairs", "House", IN, "nb_house2", "(upstairs)")
    add(J_, nb, "Rival's house", "Downstairs", "House", IN, "nb_rival1", door_of("nb_rival1"))
    add(J_, nb, "Rival's room", "Upstairs", "House", IN, "nb_rival2", "(upstairs)")
    add(J_, nb, "Southwest house", "Your neighbour's", "House", NEW, "new_bark_neighbors_house", hg("MAP_NEW_BARK_SOUTHWEST_HOUSE"))
    add(J_, "Route 29", "Route 29 gate", "Route 29 to Route 46", "Gate", IN, "jgate_r29", door_of("jgate_r29"))
    cg = "Cherrygrove City"
    add(J_, cg, "Pokémon Center", "", "Pokémon Center", IN, "center", mod("center", "cherrygrove_city_center"))
    add(J_, cg, "Poké Mart", "", "Poké Mart", IN, "mart", mod("mart", "cherrygrove_city_mart"))
    add(J_, cg, "Guide Gent's house", "", "House", NEW, "guide_gents_house", hg("MAP_CHERRYGROVE_GUIDE_GENT_HOUSE"))
    add(J_, cg, "Southwest house", "Talk of GYMs", "House", NEW, "cherrygrove_gym_speech_house", hg("MAP_CHERRYGROVE_SOUTHWEST_HOUSE"))
    add(J_, cg, "Southeast house", "Talk of evolution", "House", NEW, "cherrygrove_evolution_house", hg("MAP_CHERRYGROVE_SOUTHEAST_HOUSE"))
    add(J_, "Route 30", "Apricorn house", "", "House", NEW, "route30_berry_house", hg("MAP_ROUTE_30_APRICORN_HOUSE"))
    add(J_, "Route 30", "Mr. Pokémon's house", "", "House", NEW, "mr_pokemons_house", hg("MAP_ROUTE_30_MR_POKEMON_HOUSE"), "The MYSTERY EGG; Prof. Oak's there the first time.")
    add(J_, "Route 31", "Dark Cave", "Violet City side", "Cave", IN, "dark_cave_violet_entrance", door_of("dark_cave_violet_entrance"))
    add(J_, "Route 31", "Route 31 gate", "Violet City to Route 31", "Gate", IN, "jgate_r31", door_of("jgate_r31"))
    vc = "Violet City"
    add(J_, vc, "Pokémon Center", "", "Pokémon Center", IN, "center", mod("center", "violet_city_center"))
    add(J_, vc, "Poké Mart", "", "Poké Mart", IN, "mart", mod("mart", "violet_city_mart"))
    add(J_, vc, "Sprout Tower", "1F", "Tower", IN, "sprout_tower_1f", door_of("sprout_tower_1f"))
    add(J_, vc, "Sprout Tower", "2F", "Tower", IN, "sprout_tower_2f", "(upstairs)")
    add(J_, vc, "Sprout Tower", "3F", "Tower", IN, "sprout_tower_3f", "(upstairs)")
    add(J_, vc, "Violet Gym", "Falkner", "Gym", NEW, "violet_gym", hg("MAP_VIOLET_GYM"), "ZEPHYRBADGE.")
    add(J_, vc, "Pokémon Academy", "Earl's", "School", IN, "earls_pokemon_academy", door_of("earls_pokemon_academy"))
    add(J_, vc, "Northwest house", "Talk of nicknames", "House", NEW, "violet_nickname_house", hg("MAP_VIOLET_NORTHWEST_HOUSE"))
    add(J_, vc, "Kyle's house", "The BELLSPROUT for ONIX trade", "House", NEW, "violet_kyles_house", hg("MAP_VIOLET_BELLSPROUT_ONYX_TRADE_HOUSE"))
    add(J_, vc, "Route 36 gate", "Violet City to Route 36", "Gate", IN, "jgate_r36", door_of("jgate_r36"))
    add(J_, "Route 32", "Ruins of Alph gate", "Route 32 to the Ruins of Alph", "Gate", IN, "jgate_r32", door_of("jgate_r32"))
    ra = "Ruins of Alph"
    add(J_, ra, "Ruins of Alph", "The ruins between the two gates", "Ruins", IN, "ruins_of_alph", "(through the two gates)")
    add(J_, ra, "Ruins Research Center", "", "Lab", NEW, "ruins_research_center", "Its door in the ruins, by its sign", "In the ruins' own room, so its door is there.")
    add(J_, ra, "The chambers", "Kabuto, Omanyte, Aerodactyl, Ho-Oh, the inner chamber", "Ruins", CAVE, "", "Your black doorways in the ruins",
        "Under the ruins: I've taken these as yours, like the caves. Say if you'd like me to do them.")
    add(J_, ra, "Ruins of Alph gate", "Route 36 to the Ruins of Alph", "Gate", IN, "jgate_alph", door_of("jgate_alph"))
    add(J_, "Route 32", "Pokémon Center", "Route 32", "Pokémon Center", IN, "center", mod("center", "route_32_center"))
    add(J_, "Route 32 and 33", "Union Cave", "1F, B1F, B2F", "Cave", CAVE, "", "")
    az = "Azalea Town"
    add(J_, az, "Pokémon Center", "", "Pokémon Center", IN, "center", mod("center", "azalea_town_center"))
    add(J_, az, "Poké Mart", "", "Poké Mart", IN, "mart", mod("mart", "azalea_town_mart"))
    add(J_, az, "Slowpoke Well", "B1F, B2F", "Cave", CAVE, "", "")
    add(J_, az, "Kurt's house", "", "House", NEW, "kurts_house", hg("MAP_AZALEA_KURT_HOUSE"), "Apricorn BALLs.")
    add(J_, az, "Charcoal Kiln", "", "House", NEW, "charcoal_kiln", hg("MAP_AZALEA_CHARCOAL_KILN"), "HM CUT from the apprentice, after Ilex Forest.")
    add(J_, az, "Azalea Gym", "Bugsy", "Gym", NEW, "azalea_gym", hg("MAP_AZALEA_GYM_ENTRANCE"), "HIVEBADGE.")
    add(J_, az, "Ilex Forest gate", "Azalea Town side", "Gate", NOMAP, "", "", "Your map goes straight from Azalea into the forest, so there's no gatehouse to fit.")
    add(J_, "Ilex Forest", "Ilex Forest", "", "Forest", IN, "ilex_forest", door_of("ilex_forest"))
    add(J_, "Route 34", "Ilex Forest gate", "Route 34 side", "Gate", NOMAP, "", "", "Your map goes straight from Route 34 into the forest, so there's no gatehouse to fit.")
    add(J_, "Route 34", "Pokémon Day-Care", "", "Day-Care", NEW, "route34_day_care", hg("MAP_ROUTE_34_DAYCARE"))
    gr = "Goldenrod City"
    chk = "I'll check this door on your map when I build it."
    add(J_, gr, "Pokémon Center", "", "Pokémon Center", IN, "center", mod("center", "goldenrod_city_center"))
    add(J_, gr, "Goldenrod Gym", "Whitney", "Gym", NEW, "goldenrod_gym", hg("MAP_GOLDENROD_GYM"), "PLAINBADGE.")
    add(J_, gr, "Flower Shop", "", "Shop", NEW, "goldenrod_flower_shop", hg("MAP_GOLDENROD_FLOWER_SHOP"), "The SQUIRTBOTTLE.")
    add(J_, gr, "Name Rater's house", "", "House", NEW, "goldenrod_name_rater", hg("MAP_GOLDENROD_NAME_RATER_HOUSE"))
    add(J_, gr, "Northeast house", "Talk of PP", "House", NEW, "goldenrod_pp_speech_house", hg("MAP_GOLDENROD_NORTHEAST_HOUSE"))
    add(J_, gr, "Underground", "The way in, north", "Underground", NEW, "goldenrod_underground_north", blocks(-2127, -2122, 22, 666), chk)
    add(J_, gr, "Underground", "The way in, south", "Underground", NEW, "goldenrod_underground_south", hg("MAP_GOLDENROD_TUNNEL_1F", 1), "")
    add(J_, gr, "Underground", "The tunnel and its shops", "Underground", NEW, "goldenrod_underground", "(downstairs)",
        "The BARGAIN SHOP, the HERB SHOP and the HAIRCUT BROTHERS, open every day (no days of the week in the mod).")
    add(J_, gr, "Underground", "Behind the basement door", "Underground", NEW, "goldenrod_underground_basement", "(downstairs)",
        "Its door opens with the GLACIERBADGE (Crystal's BASEMENT KEY is TEAM ROCKET's).")
    add(J_, gr, "Underground", "The switch room", "Underground", NEW, "goldenrod_underground_switch_room", "(downstairs)",
        "Its three switches and the EMERGENCY one work the eleven shutters, as Crystal's.")
    add(J_, gr, "Underground", "The warehouse", "Underground", NEW, "goldenrod_underground_warehouse", "(downstairs)", "Its ladder goes up to the DEPT. STORE's B1F.")
    add(J_, gr, "Underground", "Dress-Up Shop, photo studio", "Underground", LEFT, "", "(downstairs)", "HeartGold's own: dressing up POKéMON, the ROCKET-uniform photos.")
    add(J_, gr, "Radio Tower", "1F", "Tower", NEW, "radio_tower_1f", blocks(-2138, -2133, 22, 706, "n"),
        "The RADIO CARD quiz and the LUCKY NUMBER SHOW aren't in yet (no POKéGEAR, no ID numbers).")
    for f in "2345": add(J_, gr, "Radio Tower", f + "F", "Tower", NEW, "radio_tower_%sf" % f, "(upstairs)",
                         "The stairs up to 3F open with the GLACIERBADGE." if f == "2" else
                         "Open with the GLACIERBADGE, as it is after TEAM ROCKET's takeover (Johto's story, not in the mod).")
    add(J_, gr, "Radio Tower", "Observation deck", "Tower", LEFT, "", "(upstairs)", "HeartGold's own: an open-air deck on the roof.")
    add(J_, gr, "Game Corner", "", "Game Corner", NEW, "goldenrod_game_corner", hg("MAP_GOLDENROD_GAME_CORNER"), chk)
    add(J_, gr, "Magnet Train Station", "", "Station", IN, "goldenrod_magnet_train_station", door_of("goldenrod_magnet_train_station"))
    add(J_, gr, "Friendship checker's house", "", "House", NEW, "goldenrod_happiness_rater", hg("MAP_GOLDENROD_FRIENDSHIP_CHECKER_HOUSE"))
    add(J_, gr, "Bill's family's house", "", "House", NEW, "bills_familys_house", hg("MAP_GOLDENROD_BILLS_HOUSE"), "An EEVEE from Bill.")
    add(J_, gr, "Dept. Store", "1F", "Dept. Store", NEW, "goldenrod_dept_store_1f", hg("MAP_GOLDENROD_DEPARTMENT_STORE_1F"))
    for f in "23456": add(J_, gr, "Dept. Store", f + "F", "Dept. Store", NEW, "goldenrod_dept_store_%sf" % f, "(upstairs)")
    add(J_, gr, "Dept. Store", "Roof", "Dept. Store", LEFT, "", "(upstairs)", "HeartGold's DEPT. STORE has no roof: 6F's stairs only go down.")
    add(J_, gr, "Dept. Store", "Elevator", "Dept. Store", NEW, "goldenrod_dept_store_elevator", "(inside)")
    add(J_, gr, "Dept. Store", "B1F", "Dept. Store", NEW, "goldenrod_dept_store_b1f", "(the elevator)",
        "The stockroom. Its corner with the hatch down to the UNDERGROUND's warehouse is shut off by crates, as Crystal's till the CARD KEY: you come up into it from the warehouse.")
    add(J_, gr, "Bike Shop", "", "Shop", NEW, "goldenrod_bike_shop", hg("MAP_GOLDENROD_BIKE_SHOP"), "The BICYCLE. " + chk)
    add(J_, gr, "Global Terminal", "", "Office", LEFT, "", hg("MAP_GOLDENROD_GLOBAL_TERMINAL_1F"), "HeartGold's own: online trading. Left out, as with its signs.")
    add(J_, gr, "Route 35 gate", "Goldenrod City to Route 35", "Gate", IN, "jgate_r35", door_of("jgate_r35"))
    add(J_, "Route 35", "National Park gate", "Route 35", "Gate", IN, "route_35_national_park_gate", door_of("route_35_national_park_gate"))
    add(J_, "Route 35", "Pokéathlon Dome", "", "Dome", LEFT, "", "", "HeartGold's own: the Pokéathlon.")
    add(J_, "Route 36", "National Park gate", "Route 36", "Gate", IN, "route_36_national_park_gate", door_of("route_36_national_park_gate"))
    ec = "Ecruteak City"
    add(J_, ec, "Pokémon Center", "", "Pokémon Center", IN, "center", mod("center", "ecruteak_city_center"))
    add(J_, ec, "Poké Mart", "", "Poké Mart", IN, "mart", mod("mart", "ecruteak_city_mart"))
    add(J_, ec, "Burned Tower", "1F", "Tower", NEW, "burned_tower_1f", blocks(-2067, -2063, 24, 364), "Your black doorway. Its hole drops you to B1F.")
    add(J_, ec, "Burned Tower", "B1F", "Tower", NEW, "burned_tower_b1f", "(downstairs)",
        "Without the three legendary beasts, EUSINE and your rival: that's Johto's story, not in the mod.")
    add(J_, ec, "Dance Theater", "The Kimono Girls", "Theater", NEW, "dance_theater", hg("MAP_ECRUTEAK_DANCE_THEATER"), "HM SURF.")
    add(J_, ec, "Ecruteak Gym", "Morty", "Gym", NEW, "ecruteak_gym", hg("MAP_ECRUTEAK_GYM"), "FOGBADGE: the hidden path.")
    add(J_, ec, "Southwest house", "Talk of the legend", "House", NEW, "ecruteak_lugia_house", hg("MAP_ECRUTEAK_SOUTHWEST_HOUSE"))
    add(J_, ec, "Itemfinder house", "", "House", NEW, "ecruteak_itemfinder_house", hg("MAP_ECRUTEAK_DOWSING_MACHINE_HOUSE"), "HeartGold's Dowsing Machine; Gen 2's ITEMFINDER.")
    add(J_, ec, "Ecruteak City gate", "To the Tin Tower", "Gate", IN, "jgate_ecruteak", door_of("jgate_ecruteak"))
    add(J_, ec, "Tin Tower", "1F", "Tower", NEW, "tin_tower_1f", blocks(-1980, -1976, 25, 357), "Your black doorway. Without SUICUNE and the WISE TRIO's scene.")
    for f in "23456789": add(J_, ec, "Tin Tower", f + "F", "Tower", NEW, "tin_tower_%sf" % f, "(upstairs)")
    add(J_, ec, "Tin Tower", "Roof", "Outdoors", CAVE, "", "", "Ho-Oh's roof is outdoors, on top of your tower: say if you'd like it as a room.")
    add(J_, ec, "Wise Trio's room", "", "House", LEFT, "", "", "Gen 2's; HeartGold has no room for them.")
    add(J_, ec, "Route 38 gate", "Ecruteak City to Route 38", "Gate", IN, "jgate_r38", door_of("jgate_r38"))
    add(J_, "Route 39", "Moomoo Farm house", "", "Farm", NEW, "route39_farmhouse", blocks(-2313, -2311, 23, 386), "Your blue glass doorway.")
    add(J_, "Route 39", "Moomoo Farm barn", "", "Farm", NEW, "route39_barn", blocks(-2326, -2323, 23, 386),
        "Your black doorway. Feed the sick MILTANK seven BERRIES: then MOOMOO MILK, and TM13 SNORE from the farmer's wife.")
    ol = "Olivine City"
    add(J_, ol, "Pokémon Center", "", "Pokémon Center", IN, "center", mod("center", "olivine_city_center"))
    add(J_, ol, "Poké Mart", "", "Poké Mart", IN, "mart", mod("mart", "olivine_city_mart"))
    add(J_, ol, "Olivine Café", "", "Cafe", NEW, "olivine_cafe", hg("MAP_OLIVINE_CAFE"), "HM04 STRENGTH (if you haven't it from Kanto).")
    add(J_, ol, "Northwest house", "The GOOD ROD", "House", NEW, "olivine_good_rod_house", hg("MAP_OLIVINE_NORTHWEST_HOUSE"), "The GOOD ROD (if you haven't it from Kanto).")
    add(J_, ol, "North house", "The KRABBY trade", "House", NEW, "olivine_tims_house", hg("MAP_OLIVINE_NORTH_HOUSE"), "HeartGold's trade: a VOLTORB, BILLY, for a KRABBY.")
    add(J_, ol, "Northeast house", "Talk of the islands", "House", NEW, "olivine_punishment_house", hg("MAP_OLIVINE_NORTHEAST_HOUSE"))
    add(J_, ol, "Glitter Lighthouse", "1F", "Lighthouse", NEW, "olivine_lighthouse_1f", blocks(-2223, -2221, 30, 585), "Your black glass doorway.")
    for f in "23456": add(J_, ol, "Glitter Lighthouse", f + "F", "Lighthouse", NEW, "olivine_lighthouse_%sf" % f, "(upstairs)",
                          "JASMINE and AMPHY, her sick AMPHAROS: she asks you for medicine from Cianwood." if f == "6" else "The holes drop you to the floor below." if f != "2" else "")
    add(J_, ol, "Olivine Gym", "Jasmine", "Gym", NEW, "olivine_gym", hg("MAP_OLIVINE_GYM"), "MINERALBADGE and TM23 IRON TAIL. She's here once AMPHY's well.")
    add(J_, ol, "Port", "The S.S. Aqua's dock", "Port", NOMAP, "", "", "I couldn't find its door on your map.")
    add(J_, ol, "S.S. Aqua", "Its decks and cabins", "Ship", NOMAP, "", "", "Comes with the port.")
    add(J_, "Routes 40 and 41", "Battle Frontier gate", "", "Gate", LEFT, "", "", "HeartGold's own: the Battle Frontier.")
    add(J_, "Routes 40 and 41", "Whirl Islands", "", "Cave", CAVE, "", "")
    cw = "Cianwood City"
    add(J_, cw, "Pokémon Center", "", "Pokémon Center", IN, "center", mod("center", "cianwood_city_center"))
    add(J_, cw, "Cianwood Gym", "Chuck", "Gym", NEW, "cianwood_gym", hg("MAP_CIANWOOD_GYM"), "STORMBADGE and TM01 DYNAMICPUNCH. Its STRENGTH boulders.")
    add(J_, cw, "Pharmacy", "", "Shop", NEW, "cianwood_pharmacy", hg("MAP_CIANWOOD_PHARMACY"), "The SECRETPOTION for AMPHY; a medicine shop.")
    add(J_, cw, "Kirk's house", "Mania's in Gen 2", "House", NEW, "manias_house", hg("MAP_CIANWOOD_KIRKS_HOUSE"), "He lends you his SHUCKLE, SHUCKIE.")
    add(J_, cw, "Central house", "Talk of the legend", "House", NOMAP, "", "", "I couldn't find its door on your map.")
    add(J_, cw, "Cameron's house", "The photo studio in Gen 2", "House", NEW, "cianwood_photo_studio", hg("MAP_CIANWOOD_CAMERONS_HOUSE"))
    add(J_, cw, "North house", "The old man by the sea", "House", NEW, "cianwood_north_house", hg("MAP_CIANWOOD_NORTH_HOUSE"), "HeartGold's old man (Crystal's POKé SEER lived here).")
    add(J_, cw, "Cliff Edge Gate", "", "Gate", NOMAP, "", "", "You're rebuilding it.")
    # ((0.88) John's 5 Dec 12:14: the SAFARI ZONE GATE's on his map now, at the end of ROUTE 48.)
    sz = "Safari Zone Gate"
    add(J_, sz, "Pokémon Center", "", "Pokémon Center", IN, "center", mod("center", "johto_safari_gate_center"), "In since 0.88.0.")
    add(J_, sz, "Safari Zone Gate", "Warden Baoba's", "Gate", NEW, "johto_safari_gate", mod("johto_safari_gate", "johto_safari_gate"),
        "HeartGold's: the SAFARI GAME's counter, the SAFARI ZONE LINK's, the AREA CUSTOMIZER, BAOBA. Its two ways into the SAFARI ZONE stay shut till the zone's in.")
    add(J_, sz, "Safari Zone", "Its six Areas", "Safari Zone", CAVE, "", "", "Through the gate's two ways in, when you've built it.")
    add(J_, "Route 42", "Route 42 gate", "Ecruteak City to Route 42", "Gate", IN, "jgate_r42", door_of("jgate_r42"))
    add(J_, "Route 42", "Mt. Mortar", "", "Cave", CAVE, "", "")
    mh = "Mahogany Town"
    add(J_, mh, "Pokémon Center", "", "Pokémon Center", IN, "center", mod("center", "mahogany_town_center"))
    add(J_, mh, "Souvenir shop", "", "Shop", NEW, "mahogany_mart_1f", hg("MAP_MAHOGANY_SOUVENIR_SHOP"),
        "The old couple's shop, as once the ROCKETs have gone; their stairs down, behind the shelves.")
    for f in ("B1F", "B2F", "B3F"): add(J_, mh, "Team Rocket hideout", f, "Hideout", NEW, "team_rocket_base_" + f.lower(), "(downstairs)",
                                         "As once the ROCKETs have gone: its doors open, its items. Say if you'd like the ROCKETs in it to battle." if f == "B1F" else "")
    add(J_, mh, "East house", "Talk of the red GYARADOS", "House", NEW, "mahogany_gyarados_house", hg("MAP_MAHOGANY_EAST_HOUSE"))
    add(J_, mh, "Mahogany Gym", "Pryce", "Gym", NEW, "mahogany_gym", hg("MAP_MAHOGANY_GYM_ROOM_1"), "GLACIERBADGE and TM16 ICY WIND. You slide on the ice.")
    add(J_, mh, "Route 43 gate", "Mahogany Town side", "Gate", IN, "jgate_r43s", door_of("jgate_r43s"))
    add(J_, "Route 43", "Route 43 gate", "The Lake of Rage side", "Gate", IN, "jgate_r43n", door_of("jgate_r43n"))
    lr = "Lake of Rage"
    add(J_, lr, "Hidden Power house", "", "House", NEW, "lake_hidden_power_house", hg("MAP_LAKE_OF_RAGE_HIDDEN_POWER_HOUSE"), "TM10 HIDDEN POWER.")
    add(J_, lr, "Fishing Guru's house", "The MAGIKARP records", "House", NEW, "lake_magikarp_house", hg("MAP_LAKE_OF_RAGE_FISHING_GURU_HOUSE"),
        "Show him a MAGIKARP longer than his record for an ELIXER.")
    for rid in ("ice_path_1f", "ice_path_b1f", "ice_path_b2f_mahogany_side", "ice_path_b2f_blackthorn_side", "ice_path_b3f"):
        nm, fl = CAVE_NAMES[rid]
        add(J_, "Route 44", nm, fl, "Cave", IN, rid, door_of(rid) if rid == "ice_path_1f" else "(inside)")
    bt = "Blackthorn City"
    add(J_, bt, "Pokémon Center", "", "Pokémon Center", IN, "center", mod("center", "blackthorn_city_center"))
    add(J_, bt, "Poké Mart", "", "Poké Mart", IN, "mart", mod("mart", "blackthorn_city_mart"))
    add(J_, bt, "Blackthorn Gym", "1F: Clair", "Gym", NEW, "blackthorn_gym_1f", hg("MAP_BLACKTHORN_GYM"),
        "RISINGBADGE (she gives it here: the Dragon's Den is a cave) and TM24 DRAGONBREATH. The gaps in the lava fill as you push 2F's boulders down.")
    add(J_, bt, "Blackthorn Gym", "2F: the boulders", "Gym", NEW, "blackthorn_gym_2f", "(upstairs)", "Push them down the holes to fill the gaps below.")
    add(J_, bt, "West house", "Talk of dragons", "House", NEW, "blackthorn_dragon_house", hg("MAP_BLACKTHORN_WEST_HOUSE"), "The granny and her DRATINI.")
    add(J_, bt, "East house", "Emy's", "House", NEW, "blackthorn_emys_house", hg("MAP_BLACKTHORN_EAST_HOUSE"), "Her DODRIO, DORIS, for a female DRAGONAIR.")
    add(J_, bt, "Move Deleter's house", "", "House", NEW, "move_deleters_house", hg("MAP_BLACKTHORN_MOVE_TUTOR_HOUSE"),
        "The MOVE DELETER. HeartGold also has the Move Maniac and Grandma Wilma here: say if you want them.")
    add(J_, bt, "Dragon's Den", "1F, B1F", "Cave", CAVE, "", "")
    add(J_, bt, "Dragon Shrine", "In the Den", "Cave", CAVE, "", "", "On the island in the Den, so it comes with the cave.")
    add(J_, "Route 45", "Dark Cave", "Blackthorn City side", "Cave", IN, "dark_cave_blackthorn_entrance", door_of("dark_cave_blackthorn_entrance"))

    # (As the batches land: in the mod since their version, at the door the mod has (tools/johto80_doors.json).)
    J80D = json.load(open(os.path.join(HERE, "johto80_doors.json")))
    for r in rows:
        v = next((v for v, ids in BUILT.items() if r[7] in ids), None)
        if r[6] == NEW and v:
            r[6] = IN
            d = J80D.get(r[7]) or {}
            if d.get("door"): r[8] = door_text(d["door"], d.get("face", "s"))
            note = r[9].replace(chk, "").strip()
            r[9] = "In since %s." % v + (" " + note if note else "")
    write(rows, out)
    print(len(rows), "rows")
    import collections
    print(collections.Counter((r[0], r[6]) for r in rows))


BUILT = {
    "0.80.0": ["route28_steel_wing_house", "route26_heal_house", "route26_siblings_house", "route27_sandstorm_house", "new_bark_neighbors_house", "guide_gents_house",
               "cherrygrove_gym_speech_house", "cherrygrove_evolution_house", "route30_berry_house", "mr_pokemons_house", "violet_gym", "violet_nickname_house",
               "violet_kyles_house"],
    "0.81.0": ["ruins_research_center", "kurts_house", "charcoal_kiln", "azalea_gym", "route34_day_care", "goldenrod_gym", "goldenrod_flower_shop", "goldenrod_name_rater",
               "goldenrod_happiness_rater", "bills_familys_house", "goldenrod_bike_shop", "goldenrod_game_corner"],
    "0.82.0": ["goldenrod_pp_speech_house", "goldenrod_dept_store_1f", "goldenrod_dept_store_2f", "goldenrod_dept_store_3f", "goldenrod_dept_store_4f",
               "goldenrod_dept_store_5f", "goldenrod_dept_store_6f", "goldenrod_dept_store_elevator", "goldenrod_dept_store_b1f", "radio_tower_1f", "radio_tower_2f",
               "radio_tower_3f", "radio_tower_4f", "radio_tower_5f"],
    "0.84.0": ["burned_tower_1f", "burned_tower_b1f", "dance_theater", "ecruteak_gym", "ecruteak_lugia_house", "ecruteak_itemfinder_house", "tin_tower_1f",
               "tin_tower_2f", "tin_tower_3f", "tin_tower_4f", "tin_tower_5f", "tin_tower_6f", "tin_tower_7f", "tin_tower_8f", "tin_tower_9f", "route39_farmhouse",
               "route39_barn"],
    "0.85.0": ["olivine_cafe", "olivine_good_rod_house", "olivine_tims_house", "olivine_punishment_house", "olivine_lighthouse_1f", "olivine_lighthouse_2f",
               "olivine_lighthouse_3f", "olivine_lighthouse_4f", "olivine_lighthouse_5f", "olivine_lighthouse_6f", "olivine_gym", "cianwood_gym", "cianwood_pharmacy",
               "manias_house", "cianwood_photo_studio", "cianwood_north_house"],
    "0.86.0": ["mahogany_mart_1f", "team_rocket_base_b1f", "team_rocket_base_b2f", "team_rocket_base_b3f", "mahogany_gyarados_house", "mahogany_gym",
               "lake_hidden_power_house", "lake_magikarp_house"],
    "0.87.0": ["blackthorn_gym_1f", "blackthorn_gym_2f", "blackthorn_dragon_house", "blackthorn_emys_house", "move_deleters_house"],
    "0.88.0": ["johto_safari_gate"],
    "0.83.0": ["goldenrod_underground_north", "goldenrod_underground_south", "goldenrod_underground", "goldenrod_underground_basement",
               "goldenrod_underground_switch_room", "goldenrod_underground_warehouse"],
}
HEAD = ["Region", "Order", "Place", "Interior", "Floor or part", "Type", "Status", "Room id", "Door on your map", "Notes"]
WIDTH = [10, 7, 30, 30, 34, 15, 25, 32, 52, 60]
FILL = {IN: "E2EFDA", NEW: "FFF2CC", CAVE: "DDEBF7", NOMAP: "F2F2F2", LEFT: "F2F2F2"}


def write(rows, out):
    wb = Workbook()
    ws = wb.active
    ws.title = "Interiors"
    thin = Side(style="thin", color="BFBFBF")
    hf = Font(name="Arial", bold=True, color="FFFFFF", size=10)
    for c, h in enumerate(HEAD, 1):
        cell = ws.cell(row=1, column=c, value=h)
        cell.font = hf
        cell.fill = PatternFill("solid", fgColor="1F3864")
        cell.alignment = Alignment(vertical="center", wrap_text=True)
        ws.column_dimensions[get_column_letter(c)].width = WIDTH[c - 1]
    body = Font(name="Arial", size=10)
    for i, r in enumerate(rows, 2):
        for c, v in enumerate(r, 1):
            cell = ws.cell(row=i, column=c, value=v)
            cell.font = Font(name="Arial", size=10, bold=(c == 1)) if c == 1 else body
            cell.alignment = Alignment(vertical="top", wrap_text=c in (4, 5, 9, 10))
            cell.border = Border(bottom=thin)
        ws.cell(row=i, column=7).fill = PatternFill("solid", fgColor=FILL[r[6]])
        ws.cell(row=i, column=1).fill = PatternFill("solid", fgColor="FCE4D6" if r[0] == "Kanto" else "E7E6F7")
    ws.freeze_panes = "C2"
    ws.auto_filter.ref = "A1:J%d" % (len(rows) + 1)
    dv = DataValidation(type="list", formula1='"%s"' % ",".join([IN, NEW, CAVE, NOMAP, LEFT]).replace("'", "'"), allow_blank=True)
    ws.add_data_validation(dv)
    dv.add("G2:G%d" % (len(rows) + 1))
    for st, col in FILL.items():
        ws.conditional_formatting.add("G2:G%d" % (len(rows) + 1), FormulaRule(formula=['$G2="%s"' % st], fill=PatternFill("solid", fgColor=col)))

    # The counts, by region and status (formulas over the list, so they follow it as statuses change).
    s = wb.create_sheet("Summary")
    s["A1"] = "Interiors by status"
    s["A1"].font = Font(name="Arial", bold=True, size=12)
    hdr = ["Status", "Kanto", "Johto", "All"]
    for c, h in enumerate(hdr, 1):
        cell = s.cell(row=3, column=c, value=h)
        cell.font = hf
        cell.fill = PatternFill("solid", fgColor="1F3864")
    n = len(rows) + 1
    for i, st in enumerate([IN, NEW, CAVE, NOMAP, LEFT], 4):
        s.cell(row=i, column=1, value=st).font = body
        s.cell(row=i, column=1).fill = PatternFill("solid", fgColor=FILL[st])
        for c, reg in ((2, "Kanto"), (3, "Johto")):
            s.cell(row=i, column=c, value='=COUNTIFS(Interiors!$A$2:$A$%d,"%s",Interiors!$G$2:$G$%d,$A%d)' % (n, reg, n, i)).font = body
        s.cell(row=i, column=4, value="=B%d+C%d" % (i, i)).font = body
    s.cell(row=9, column=1, value="Total").font = Font(name="Arial", bold=True, size=10)
    for c in "BCD":
        s["%s9" % c] = "=SUM(%s4:%s8)" % (c, c)
        s["%s9" % c].font = Font(name="Arial", bold=True, size=10)
    notes = [
        "How to read the list",
        "Order: the way you come to each place, from Pallet Town through Kanto's story to Victory Road and the Pokémon League, then out of the",
        "Route 22 gate into Johto (Route 28 and Mt. Silver to the west, Routes 26 and 27 to the south), New Bark Town, and Johto's story.",
        "Status: In the mod = built already. New this round = what I'm building now. Waiting on you = the caves (and the Tin Tower's roof), yours to build.",
        "Not on the map yet = there's no building on your map for it yet. Left out = HeartGold's own places (online trading, the Pokéathlon, the Battle Frontier), and Gen 2's Wise Trio's room.",
        "Door on your map: the door's blocks (x, y, z), and the way you walk in. (upstairs), (inside) and (downstairs) are reached from the floor before.",
        "Room id: the mod's name for the room. The Pokémon Centers and Marts share one room each, so they all say center or mart.",
    ]
    for i, t in enumerate(notes, 12):
        s.cell(row=i, column=1, value=t).font = Font(name="Arial", size=10, bold=(i == 12))
    s.column_dimensions["A"].width = 28
    for c in "BCD": s.column_dimensions[c].width = 10
    wb.save(out)


if __name__ == "__main__":
    main()
