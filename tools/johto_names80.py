#!/usr/bin/env python3
"""
(0.80) Which of Crystal's maps each of HeartGold's buildings is: by their words (HeartGold's message bank for the
building, pret/pokeheartgold src/data/map_headers.h and files/msgdata/msg; Crystal's text labels, pret/pokecrystal
maps/*.asm), the most words in common, town by town.

Writes tools/johto_names80.json: {HeartGold header: Crystal map}.

    python3 -I tools/johto_names80.py <pokeheartgold checkout>
"""
import json, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import crystal_render as C  # noqa: E402

R = sys.argv[1]
HDR = open(os.path.join(R, "src/data/map_headers.h")).read()


def msg_bank(header):
    m = re.search(r"\[%s\] = \{(.*?)\}," % header, HDR, re.S)
    if not m: return None
    b = re.search(r"\.msgBank = (\w+)", m.group(1))
    return b.group(1) if b else None


def words(s):
    s = s.lower().replace("pokémon", "pokemon").replace("poké", "poke")
    return {w for w in re.findall(r"[a-z]{4,}", s)} - {"that", "this", "with", "your", "have", "pokemon", "what", "they", "there", "will", "from", "just",
                                                       "like", "here", "when", "it's", "been", "were", "them", "then", "know", "want", "really", "about"}


def hg_words(header):
    b = msg_bank(header)
    if not b: return set()
    p = os.path.join(R, "files/msgdata/msg", b + ".json")
    if not os.path.exists(p): return set()
    d = json.load(open(p, encoding="utf-8"))
    return words(" ".join("".join(m.get("en_US", [])) if isinstance(m.get("en_US"), list) else str(m.get("en_US", "")) for m in d["messages"]))


def cr_words(m):
    return words(" ".join(" ".join(v) for v in C.texts(m).values()))


# Each town's (or route's) HeartGold buildings to be matched and Crystal's maps they could be.
TOWNS = {
    "cherrygrove": (["MAP_CHERRYGROVE_SOUTHWEST_HOUSE", "MAP_CHERRYGROVE_GUIDE_GENT_HOUSE", "MAP_CHERRYGROVE_SOUTHEAST_HOUSE"],
                    ["CherrygroveGymSpeechHouse", "GuideGentsHouse", "CherrygroveEvolutionSpeechHouse"]),
    "violet": (["MAP_VIOLET_NORTHWEST_HOUSE", "MAP_VIOLET_BELLSPROUT_ONYX_TRADE_HOUSE"], ["VioletNicknameSpeechHouse", "VioletKylesHouse"]),
    "cianwood": (["MAP_CIANWOOD_PHARMACY", "MAP_CIANWOOD_KIRKS_HOUSE", "MAP_CIANWOOD_CENTRAL_HOUSE", "MAP_CIANWOOD_CAMERONS_HOUSE", "MAP_CIANWOOD_NORTH_HOUSE"],
                 ["CianwoodPharmacy", "ManiasHouse", "CianwoodPhotoStudio", "CianwoodLugiaSpeechHouse", "PokeSeersHouse"]),
    "goldenrod": (["MAP_GOLDENROD_BILLS_HOUSE", "MAP_GOLDENROD_FRIENDSHIP_CHECKER_HOUSE", "MAP_GOLDENROD_NORTHEAST_HOUSE", "MAP_GOLDENROD_NAME_RATER_HOUSE",
                   "MAP_GOLDENROD_FLOWER_SHOP", "MAP_GOLDENROD_BIKE_SHOP"],
                  ["BillsFamilysHouse", "GoldenrodHappinessRater", "GoldenrodPPSpeechHouse", "GoldenrodNameRater", "GoldenrodFlowerShop", "GoldenrodBikeShop"]),
    "olivine": (["MAP_OLIVINE_NORTHWEST_HOUSE", "MAP_OLIVINE_NORTH_HOUSE", "MAP_OLIVINE_NORTHEAST_HOUSE", "MAP_OLIVINE_CAFE"],
                ["OlivineTimsHouse", "OlivinePunishmentSpeechHouse", "OlivineGoodRodHouse", "OlivineHouseBeta", "OlivineCafe"]),
    "ecruteak": (["MAP_ECRUTEAK_SOUTHWEST_HOUSE", "MAP_ECRUTEAK_DOWSING_MACHINE_HOUSE", "MAP_ECRUTEAK_DANCE_THEATER"],
                 ["EcruteakLugiaSpeechHouse", "EcruteakItemfinderHouse", "DanceTheater"]),
    "mahogany": (["MAP_MAHOGANY_EAST_HOUSE", "MAP_MAHOGANY_SOUVENIR_SHOP"], ["MahoganyRedGyaradosSpeechHouse", "MahoganyMart1F"]),
    "lake": (["MAP_LAKE_OF_RAGE_HIDDEN_POWER_HOUSE", "MAP_LAKE_OF_RAGE_FISHING_GURU_HOUSE"], ["LakeOfRageHiddenPowerHouse", "LakeOfRageMagikarpHouse"]),
    "blackthorn": (["MAP_BLACKTHORN_WEST_HOUSE", "MAP_BLACKTHORN_EAST_HOUSE", "MAP_BLACKTHORN_MOVE_TUTOR_HOUSE"],
                   ["BlackthornDragonSpeechHouse", "BlackthornEmysHouse", "MoveDeletersHouse"]),
    "new_bark": (["MAP_NEW_BARK_SOUTHWEST_HOUSE"], ["PlayersNeighborsHouse", "ElmsHouse"]),
    "route_26": (["MAP_ROUTE_26_NORTH_HOUSE", "MAP_ROUTE_26_WEEK_SIBLINGS_HOUSE"], ["Route26HealHouse", "DayOfWeekSiblingsHouse"]),
    "route_30": (["MAP_ROUTE_30_MR_POKEMON_HOUSE", "MAP_ROUTE_30_APRICORN_HOUSE"], ["MrPokemonsHouse", "Route30BerryHouse"]),
    "route_39": (["MAP_ROUTE_39_MOOMOO_FARM_HOUSE", "MAP_ROUTE_39_MOOMOO_FARM_STABLE"], ["Route39Farmhouse", "Route39Barn"]),
}


def main():
    out = {}
    for town, (hs, cs) in TOWNS.items():
        HW = {h: hg_words(h) for h in hs}
        CW = {c: cr_words(c) for c in cs}
        opts = sorted(((len(HW[h] & CW[c]) / max(1, min(len(HW[h]), len(CW[c]))), h, c) for h in hs for c in cs), reverse=True)
        got, used = {}, set()
        for s, h, c in opts:
            if h in got or c in used: continue
            got[h] = (c, round(s, 2)); used.add(c)
        for h in hs:
            c, s = got.get(h, (None, 0))
            out[h] = c
            print("%-12s %-44s %-34s %.2f  %d words" % (town, h, c, s, len(HW[h])))
    json.dump(out, open(os.path.join(HERE, "johto_names80.json"), "w"), indent=1)


if __name__ == "__main__":
    main()
