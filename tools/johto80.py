#!/usr/bin/env python3
"""
(0.80, John's 28 Nov 17:24: "Understanding Johto from a HeartGold's perspective ... do all the interiors ... purely
building interiors, aligning to the gym structures, aligning to interior builds") Johto's building interiors not yet in
the mod, read from Crystal's maps (pret/pokecrystal, the layouts HeartGold's rooms are built on) with HeartGold's words
where it has the same line (pret/pokeheartgold's message banks), for the Interior Viewer (tools/interior/rooms80.js)
and so the mod:

  tools/interior/johto80_data.js   each room: its steps (Crystal's collision, sorted: floor, wall, counter, shelf ...),
                                   its warps, signs, people, trainers and item balls, with their words
  tools/johto80_doors.json         each room's door on John's map (tools/johto_doors79.json and the ones found by hand),
                                   its place in the interiors and the place it's in, for tools/interior/export/tomod.py
  trainers.tsv, field_items.tsv    the rooms' trainers (Crystal's teams, data/trainers/parties.asm) and item balls

    python3 -I tools/johto80.py <pokeheartgold checkout>
"""
import collections, json, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import crystal_render as C  # noqa: E402

P = C.P
HG = sys.argv[1] if len(sys.argv) > 1 else None
DATA = os.path.join(os.path.dirname(HERE), "src/main/resources/retromon/data")
OUT_JS = os.path.join(HERE, "interior", "johto80_data.js")
OUT_DOORS = os.path.join(HERE, "johto80_doors.json")

# Each room: our id, Crystal's map, its name and floor (as the Viewer's menu and the game's banner show them), its
# group (the menu's place), how it's built (house / trad: a JOHTO house from its layout; grid: step for step), the
# HeartGold building it is (its words), its door (a key of tools/johto_doors79.json's by HeartGold's header, or blocks).
# Built a batch at a time, in the sheet's order.
ROOMS = [
    # --- Batch 1: Routes 28, 26 and 27, New Bark, Cherrygrove, Route 30, Violet ---
    dict(id="route28_steel_wing_house", map="Route28SteelWingHouse", name="Route 28 house", floor="The celebrity's hideaway", group="Route 28",
         build="house", hg="MAP_ROUTE_28_HOUSE"),
    dict(id="route26_heal_house", map="Route26HealHouse", name="Route 26 house", floor="The house that heals you", group="Route 26",
         build="house", hg="MAP_ROUTE_26_NORTH_HOUSE", door=dict(x0=-973, x1=-972, y=20, z=669)),
    dict(id="route26_siblings_house", map="DayOfWeekSiblingsHouse", name="Route 26 house", floor="The Day-of-Week Siblings'", group="Route 26",
         build="house", hg="MAP_ROUTE_26_WEEK_SIBLINGS_HOUSE", door=dict(x0=-993, x1=-992, y=20, z=704)),
    dict(id="route27_sandstorm_house", map="Route27SandstormHouse", name="Route 27 house", floor="The Sandstorm house", group="Route 27",
         build="house", hg="MAP_ROUTE_27_HOUSE"),
    dict(id="new_bark_neighbors_house", map="PlayersNeighborsHouse", name="Neighbour's house", floor="New Bark Town", group="New Bark Town",
         build="house", hg="MAP_NEW_BARK_SOUTHWEST_HOUSE"),
    dict(id="guide_gents_house", map="GuideGentsHouse", name="Guide Gent's house", floor="Cherrygrove City", group="Cherrygrove City",
         build="house", hg="MAP_CHERRYGROVE_GUIDE_GENT_HOUSE"),
    dict(id="cherrygrove_gym_speech_house", map="CherrygroveGymSpeechHouse", name="Cherrygrove house", floor="Talk of GYMs", group="Cherrygrove City",
         build="house", hg="MAP_CHERRYGROVE_SOUTHWEST_HOUSE"),
    dict(id="cherrygrove_evolution_house", map="CherrygroveEvolutionSpeechHouse", name="Cherrygrove house", floor="Talk of evolution", group="Cherrygrove City",
         build="house", hg="MAP_CHERRYGROVE_SOUTHEAST_HOUSE"),
    dict(id="route30_berry_house", map="Route30BerryHouse", name="Route 30 house", floor="The Apricorn house", group="Route 30",
         build="house", hg="MAP_ROUTE_30_APRICORN_HOUSE"),
    dict(id="mr_pokemons_house", map="MrPokemonsHouse", name="Mr. Pokémon's house", floor="Route 30", group="Route 30",
         build="house", hg="MAP_ROUTE_30_MR_POKEMON_HOUSE"),
    dict(id="violet_gym", map="VioletGym", name="Violet Gym", floor="Violet City", group="Violet City", build="grid", hg="MAP_VIOLET_GYM"),
    dict(id="violet_nickname_house", map="VioletNicknameSpeechHouse", name="Violet house", floor="Talk of nicknames", group="Violet City",
         build="trad", hg="MAP_VIOLET_NORTHWEST_HOUSE"),
    dict(id="violet_kyles_house", map="VioletKylesHouse", name="Kyle's house", floor="Violet City", group="Violet City",
         build="trad", hg="MAP_VIOLET_BELLSPROUT_ONYX_TRADE_HOUSE"),
    # --- Batch 2: the Ruins' Research Center, Azalea, Route 34's Day-Care, Goldenrod's houses, shops, GYM, Game Corner ---
    dict(id="ruins_research_center", map="RuinsOfAlphResearchCenter", name="Ruins Research Center", floor="Ruins of Alph", group="Ruins of Alph",
         build="custom", hg="MAP_RUINS_OF_ALPH_RESEARCH_CENTER", inside="ruins_of_alph"),
    dict(id="kurts_house", map="KurtsHouse", name="Kurt's house", floor="Azalea Town", group="Azalea Town", build="custom", hg="MAP_AZALEA_KURT_HOUSE"),
    dict(id="charcoal_kiln", map="CharcoalKiln", name="Charcoal Kiln", floor="Azalea Town", group="Azalea Town", build="house", hg="MAP_AZALEA_CHARCOAL_KILN"),
    dict(id="azalea_gym", map="AzaleaGym", name="Azalea Gym", floor="Azalea Town", group="Azalea Town", build="grid", hg="MAP_AZALEA_GYM_ENTRANCE"),
    dict(id="route34_day_care", map="DayCare", name="Pokémon Day-Care", floor="Route 34", group="Route 34", build="house", hg="MAP_ROUTE_34_DAYCARE"),
    dict(id="goldenrod_gym", map="GoldenrodGym", name="Goldenrod Gym", floor="Goldenrod City", group="Goldenrod City", build="grid", hg="MAP_GOLDENROD_GYM"),
    dict(id="goldenrod_flower_shop", map="GoldenrodFlowerShop", name="Flower Shop", floor="Goldenrod City", group="Goldenrod City", build="custom",
         hg="MAP_GOLDENROD_FLOWER_SHOP"),
    dict(id="goldenrod_name_rater", map="GoldenrodNameRater", name="Name Rater's house", floor="Goldenrod City", group="Goldenrod City", build="house",
         hg="MAP_GOLDENROD_NAME_RATER_HOUSE"),
    dict(id="goldenrod_happiness_rater", map="GoldenrodHappinessRater", name="Goldenrod house", floor="The friendship checker", group="Goldenrod City",
         build="house", hg="MAP_GOLDENROD_FRIENDSHIP_CHECKER_HOUSE", door=dict(x0=-2074, x1=-2073, y=21, z=705), face="n"),
    dict(id="bills_familys_house", map="BillsFamilysHouse", name="Bill's family's house", floor="Goldenrod City", group="Goldenrod City", build="house",
         hg="MAP_GOLDENROD_BILLS_HOUSE", face="n"),
    dict(id="goldenrod_bike_shop", map="GoldenrodBikeShop", name="Bike Shop", floor="Goldenrod City", group="Goldenrod City", build="custom",
         hg="MAP_GOLDENROD_BIKE_SHOP", face="n"),
    dict(id="goldenrod_game_corner", map="GoldenrodGameCorner", name="Game Corner", floor="Goldenrod City", group="Goldenrod City", build="custom",
         hg="MAP_GOLDENROD_GAME_CORNER"),
    # --- Batch 3: Goldenrod's DEPT. STORE (each floor, its elevator, B1F: HeartGold's has no roof), the RADIO TOWER, the
    # northeast house ---
    dict(id="goldenrod_pp_speech_house", map="GoldenrodPPSpeechHouse", name="Goldenrod house", floor="Talk of PP", group="Goldenrod City", build="house",
         hg="MAP_GOLDENROD_NORTHEAST_HOUSE", face="n"),
    dict(id="goldenrod_dept_store_1f", map="GoldenrodDeptStore1F", name="Goldenrod Dept. Store", floor="1F", group="Goldenrod City", build="store",
         hg="MAP_GOLDENROD_DEPARTMENT_STORE_1F"),
    dict(id="goldenrod_dept_store_2f", map="GoldenrodDeptStore2F", name="Goldenrod Dept. Store", floor="2F", group="Goldenrod City", build="store",
         hg="MAP_GOLDENROD_DEPARTMENT_STORE_2F", inside="goldenrod_dept_store_1f"),
    dict(id="goldenrod_dept_store_3f", map="GoldenrodDeptStore3F", name="Goldenrod Dept. Store", floor="3F", group="Goldenrod City", build="store",
         hg="MAP_GOLDENROD_DEPARTMENT_STORE_3F", inside="goldenrod_dept_store_1f"),
    dict(id="goldenrod_dept_store_4f", map="GoldenrodDeptStore4F", name="Goldenrod Dept. Store", floor="4F", group="Goldenrod City", build="store",
         hg="MAP_GOLDENROD_DEPARTMENT_STORE_4F", inside="goldenrod_dept_store_1f"),
    dict(id="goldenrod_dept_store_5f", map="GoldenrodDeptStore5F", name="Goldenrod Dept. Store", floor="5F", group="Goldenrod City", build="store",
         hg="MAP_GOLDENROD_DEPARTMENT_STORE_5F", inside="goldenrod_dept_store_1f", say={"Carrie": ["GoldenrodDeptStore5FCarrieMysteryGiftExplanationText"]}),
    dict(id="goldenrod_dept_store_6f", map="GoldenrodDeptStore6F", name="Goldenrod Dept. Store", floor="6F", group="Goldenrod City", build="store",
         hg="MAP_GOLDENROD_DEPARTMENT_STORE_6F", inside="goldenrod_dept_store_1f"),
    dict(id="goldenrod_dept_store_elevator", map="GoldenrodDeptStoreElevator", name="Goldenrod Dept. Store", floor="Elevator", group="Goldenrod City",
         build="custom", hg="MAP_GOLDENROD_DEPARTMENT_STORE_ELEVATOR", inside="goldenrod_dept_store_1f"),
    dict(id="goldenrod_dept_store_b1f", map="GoldenrodDeptStoreB1F", name="Goldenrod Dept. Store", floor="B1F", group="Goldenrod City", build="store",
         hg="MAP_GOLDENROD_DEPARTMENT_STORE_BASEMENT", inside="goldenrod_dept_store_1f", change=[(10, 8, 0x0d)], mons={"MACHOP": "machoke"}),
    # (As it is before TEAM ROCKET take it over, and after (3F to 5F: the way up's open then): that's Johto's story,
    # which isn't in the mod; so none of their GRUNTs, and what everyone says then.)
    dict(id="radio_tower_1f", map="RadioTower1F", name="Radio Tower", floor="1F", group="Goldenrod City", build="tower", hg="MAP_GOLDENROD_RADIO_TOWER_1F",
         door=dict(x0=-2138, x1=-2133, y=22, z=706), face="n", no_trainers=True,
         say={"RadioTower1FReceptionistScript": ["RadioTower1FReceptionistWelcomeText"],
              "RadioTower1FLuckyNumberManScript": ["RadioTower1FLuckyNumberManAskToPlayText#0", "RadioTower1FLuckyNumberManComeAgainText#0"],
              "RadioTower1FRadioCardWomanScript": ["RadioTower1FRadioCardWomanOfferQuizText#%d" % i for i in range(4)]}),
    dict(id="radio_tower_2f", map="RadioTower2F", name="Radio Tower", floor="2F", group="Goldenrod City", build="tower", hg="MAP_GOLDENROD_RADIO_TOWER_2F",
         inside="radio_tower_1f", no_trainers=True,
         say={"RadioTower2FTeacherScript": ["RadioTower2FTeacherText"],
              "Buena": ["RadioTower2FBuenaShowIntroductionText#%d" % i for i in range(8)] + ["RadioTower2FBuenaTuneInToMyShowText#0"]}),
    # (Its shutter open, as it is once the CARD KEY's been used in it: Crystal's changeblocks.)
    dict(id="radio_tower_3f", map="RadioTower3F", name="Radio Tower", floor="3F", group="Goldenrod City", build="tower", hg="MAP_GOLDENROD_RADIO_TOWER_3F",
         inside="radio_tower_1f", change=[(14, 2, 0x2a), (14, 4, 0x01)], no_trainers=True, say={"RadioTower3FGymGuideScript": ["RadioTower3FGymGuideText"]}),
    dict(id="radio_tower_4f", map="RadioTower4F", name="Radio Tower", floor="4F", group="Goldenrod City", build="tower", hg="MAP_GOLDENROD_RADIO_TOWER_4F",
         inside="radio_tower_1f", no_trainers=True, mons={"GROWLITHE": "meowth"}, say={"RadioTower4FDJMaryScript": ["RadioTower4FDJMaryText_After"]}),
    dict(id="radio_tower_5f", map="RadioTower5F", name="Radio Tower", floor="5F", group="Goldenrod City", build="tower", hg="MAP_GOLDENROD_RADIO_TOWER_5F",
         inside="radio_tower_1f", no_trainers=True, say={"Director": ["RadioTower5FDirectorText"]}),
    # --- Batch 4: the GOLDENROD UNDERGROUND: its two ways in (Crystal's switch room map's two little rooms), the
    # tunnel and its shops, the room behind its basement door, the switch room, the warehouse ---
    dict(id="goldenrod_underground_north", map="GoldenrodUndergroundSwitchRoomEntrances", crop=(16, 21, 26, 30), name="Goldenrod Underground",
         floor="The way in, north", group="Goldenrod City", build="ug", hg="MAP_GOLDENROD_TUNNEL_1F", door=dict(x0=-2127, x1=-2122, y=22, z=666), face="s"),
    dict(id="goldenrod_underground_south", map="GoldenrodUndergroundSwitchRoomEntrances", crop=(0, 21, 10, 30), name="Goldenrod Underground",
         floor="The way in, south", group="Goldenrod City", build="ug", hg="MAP_GOLDENROD_TUNNEL_1F", door=dict(x0=-2131, x1=-2130, y=21, z=737), face="n"),
    dict(id="goldenrod_underground", map="GoldenrodUnderground", crop=(0, 0, 20, 36), mask=[(18, 24, 20, 36)], name="Goldenrod Underground", floor="The tunnel",
         group="Goldenrod City", build="ug", hg="MAP_GOLDENROD_TUNNEL_B1F", inside="goldenrod_underground_north"),
    dict(id="goldenrod_underground_basement", map="GoldenrodUnderground", crop=(18, 24, 26, 32), name="Goldenrod Underground", floor="Behind the basement door",
         group="Goldenrod City", build="ug", hg="MAP_GOLDENROD_TUNNEL_B1F", inside="goldenrod_underground_north"),
    # (Its shutters all open in its blocks: they're the game's to shut, as its switches are set: JohtoRooms' switch room.)
    dict(id="goldenrod_underground_switch_room", map="GoldenrodUndergroundSwitchRoomEntrances", crop=(0, 0, 30, 14), name="Goldenrod Underground",
         floor="The switch room", group="Goldenrod City", build="ug", hg="MAP_GOLDENROD_TUNNEL_B2F", inside="goldenrod_underground_north", no_trainers=True,
         change=[(16, 6, 0x2d), (10, 6, 0x2d), (2, 6, 0x2d), (2, 10, 0x2d), (10, 10, 0x2d), (16, 10, 0x2d), (12, 8, 0x2d), (6, 8, 0x2d), (12, 12, 0x2d),
                 (6, 12, 0x2d), (18, 12, 0x2d)]),
    dict(id="goldenrod_underground_warehouse", map="GoldenrodUndergroundWarehouse", name="Goldenrod Underground", floor="The warehouse", group="Goldenrod City",
         build="ug", hg="MAP_GOLDENROD_TUNNEL_WAREHOUSE", inside="goldenrod_underground_north", no_trainers=True),
    # --- Batch 5: Ecruteak (the BURNED TOWER, the DANCE THEATER, the GYM, its houses, the TIN TOWER), Route 39's farm ---
    dict(id="burned_tower_1f", map="BurnedTower1F", crop=(0, 0, 20, 16), name="Burned Tower", floor="1F", group="Ecruteak City", build="cave", hg="MAP_BURNED_TOWER_1F",
         door=dict(x0=-2067, x1=-2063, y=24, z=364), face="s"),
    dict(id="burned_tower_b1f", map="BurnedTowerB1F", name="Burned Tower", floor="B1F", group="Ecruteak City", build="cave", hg="MAP_BURNED_TOWER_B1F",
         inside="burned_tower_1f"),
    dict(id="dance_theater", map="DanceTheater", name="Dance Theater", floor="Ecruteak City", group="Ecruteak City", build="custom", hg="MAP_ECRUTEAK_DANCE_THEATER",
         texts=["SurfGuyNeverLeftAScratchText", "SurfGuyLadGiftText", "SurfGuyLikeADanceText", "SurfGuySurfExplanationText", "SurfGuyElegantKimonoGirlsText"]),
    dict(id="ecruteak_gym", map="EcruteakGym", name="Ecruteak Gym", floor="Ecruteak City", group="Ecruteak City", build="grid", hg="MAP_ECRUTEAK_GYM"),
    dict(id="ecruteak_lugia_house", map="EcruteakLugiaSpeechHouse", name="Ecruteak house", floor="Talk of the legend", group="Ecruteak City", build="trad",
         hg="MAP_ECRUTEAK_SOUTHWEST_HOUSE"),
    dict(id="ecruteak_itemfinder_house", map="EcruteakItemfinderHouse", name="Ecruteak house", floor="The ITEMFINDER", group="Ecruteak City", build="trad",
         hg="MAP_ECRUTEAK_DOWSING_MACHINE_HOUSE",
         texts=["EcruteakItemfinderAdventureText", "EcruteakItemfinderTrueSpiritText", "ItemfinderExplanationText", "EcruteakItemfinderToEachHisOwnText"],
         crystal=["ItemfinderExplanationText"]),
    dict(id="tin_tower_1f", map="TinTower1F", crop=(0, 0, 20, 16), name="Tin Tower", floor="1F", group="Ecruteak City", build="tin", hg="MAP_BELL_TOWER_1F",
         door=dict(x0=-1980, x1=-1976, y=25, z=357), face="s"),
] + [dict(id="tin_tower_%df" % f, map="TinTower%dF" % f, crop=(0, 0, 20, 16), name="Tin Tower", floor="%dF" % f, group="Ecruteak City", build="tin", hg="MAP_BELL_TOWER_%dF" % f,
          inside="tin_tower_1f") for f in range(2, 10)] + [
    dict(id="route39_farmhouse", map="Route39Farmhouse", name="Moomoo Farm", floor="The farmhouse", group="Route 39", build="house",
         hg="MAP_ROUTE_39_MOOMOO_FARM_HOUSE", door=dict(x0=-2313, x1=-2311, y=23, z=386), face="s",
         texts=["FarmerMText_SickCow", "FarmerMText_BuyMilk", "FarmerMText_GotMilk", "FarmerMText_NoMoney", "FarmerMText_NoSale", "FarmerMText_Milking",
                "FarmerFText_InTrouble", "FarmerFText_HealedMiltank", "FarmerFText_SnoreSpeech"], crystal=["FarmerFText_SnoreSpeech", "FarmerMText_SickCow"]),
    dict(id="route39_barn", map="Route39Barn", name="Moomoo Farm", floor="The barn", group="Route 39", build="custom", hg="MAP_ROUTE_39_MOOMOO_FARM_STABLE",
         door=dict(x0=-2326, x1=-2323, y=23, z=386), face="s", mons={"TAUROS": "miltank"},
         texts=["MoomooWeakMooText", "Route39BarnItsCryIsWeakText", "MoomooHappyMooText", "Route39BarnAskGiveBerryText", "Route39BarnGaveBerryText",
                "Route39BarnLittleHealthierText", "Route39BarnQuiteHealthyText", "Route39BarnTotallyHealthyText", "Route39BarnNoBerriesText",
                "Route39BarnRefusedBerryText", "Route39BarnTwinMoomooIsSickText", "Route39BarnTwinWereFeedingMoomooText"],
         crystal=["Route39BarnAskGiveBerryText", "Route39BarnGaveBerryText", "Route39BarnLittleHealthierText", "Route39BarnQuiteHealthyText",
                  "Route39BarnTotallyHealthyText", "Route39BarnNoBerriesText", "Route39BarnRefusedBerryText", "Route39BarnTwinMoomooIsSickText"]),
    # --- Batch 6: Olivine (the CAFE, its three houses, the GLITTER LIGHTHOUSE, the GYM) and Cianwood (the GYM, the
    # PHARMACY, MANIA's house, the photo studio, the POKé SEER) ---
    dict(id="olivine_cafe", map="OlivineCafe", name="Olivine Café", floor="Olivine City", group="Olivine City", build="house", hg="MAP_OLIVINE_CAFE",
         door=dict(x0=-2312, x1=-2311, y=20, z=567), face="s", texts=["OlivineCafeStrengthSailorText", "OlivineCafeStrengthSailorText_GotStrength"],
         crystal=["OlivineCafeStrengthSailorText"]),
    dict(id="olivine_good_rod_house", map="OlivineGoodRodHouse", name="Olivine house", floor="The GOOD ROD", group="Olivine City", build="house",
         hg="MAP_OLIVINE_NORTHWEST_HOUSE", face="s", texts=["OfferGoodRodText", "GiveGoodRodText", "GaveGoodRodText", "DontWantGoodRodText", "HaveGoodRodText"]),
    # (HeartGold's trade here: its KRABBY for a VOLTORB, BILLY (Crystal's TIM's was VOLTY); HeartGold's words.)
    dict(id="olivine_tims_house", map="OlivineTimsHouse", name="Olivine house", floor="The KRABBY trade", group="Olivine City", build="house",
         hg="MAP_OLIVINE_NORTH_HOUSE", face="s", lines={"Tim": ["Hi, I'm looking for this POKéMON.", "If you have a KRABBY, would you trade it for my VOLTORB?"]}),
    dict(id="olivine_punishment_house", map="OlivinePunishmentSpeechHouse", name="Olivine house", floor="Talk of a punishment", group="Olivine City",
         build="house", hg="MAP_OLIVINE_NORTHEAST_HOUSE", face="s"),
    dict(id="olivine_lighthouse_1f", map="OlivineLighthouse1F", name="Glitter Lighthouse", floor="1F", group="Olivine City", build="tower",
         hg="MAP_OLIVINE_LIGHTHOUSE_1F", door=dict(x0=-2223, x1=-2221, y=30, z=585), face="s"),
] + [dict(id="olivine_lighthouse_%df" % f, map="OlivineLighthouse%dF" % f, name="Glitter Lighthouse", floor="%dF" % f, group="Olivine City", build="tower",
          hg="MAP_OLIVINE_LIGHTHOUSE_%dF" % f, inside="olivine_lighthouse_1f",
          # (SAILOR HUEY's after-battle words: Crystal's, the ones it doesn't use (its own are his phone number's).)
          **(dict(after={"HUEY1": "SailorHueyUnusedText"}) if f == 2 else {}),
          # (JASMINE and AMPHY, its sick AMPHAROS: their words at each turn, for JohtoRooms.)
          **(dict(mons={"MONSTER": "ampharos"}, texts=["JasmineCianwoodPharmacyText", "JasmineGetSomeMedicineText", "JasmineCureAmphyText", "PlayerHandedSecretpotionText",
                                                       "JasmineDontBeOffendedText", "JasmineAmphyHowAreYouFeelingText", "AmphyPaluPaluluText", "JasmineThankYouText",
                                                       "JasmineISeeText", "JasmineAmphyHangOnText", "AmphyPalPalooText", "AmphyBreathingLaboredText"],
                  say={"OlivineLighthouseJasmine": ["JasmineCianwoodPharmacyText"]}) if f == 6 else {}))
   for f in range(2, 7)] + [
    dict(id="olivine_gym", map="OlivineGym", name="Olivine Gym", floor="Olivine City", group="Olivine City", build="grid", hg="MAP_OLIVINE_GYM", face="s",
         texts=["OlivineGymGuideText", "OlivineGymGuideWinText", "OlivineGymGuidePreText"], say={"OlivineGymGuideScript": ["OlivineGymGuidePreText"]}),
    dict(id="cianwood_gym", map="CianwoodGym", name="Cianwood Gym", floor="Cianwood City", group="Cianwood City", build="grid", hg="MAP_CIANWOOD_GYM", face="s"),
    dict(id="cianwood_pharmacy", map="CianwoodPharmacy", name="Cianwood Pharmacy", floor="Cianwood City", group="Cianwood City", build="house",
         hg="MAP_CIANWOOD_PHARMACY", face="s", texts=["PharmacistGiveSecretpotionText", "PharmacistDescribeSecretpotionText"],
         lines={"CianwoodPharmacist": ["What's up? Need some medicine?"]}),
    # (HeartGold's KIRK, Crystal's MANIA: his SHUCKLE, SHUCKIE, to look after.)
    dict(id="manias_house", map="ManiasHouse", name="Kirk's house", floor="Cianwood City", group="Cianwood City", build="house", hg="MAP_CIANWOOD_KIRKS_HOUSE",
         face="s", names={"ManiaScript": "Kirk"}, texts=["ManiaText_AskLookAfterShuckle", "ManiaText_TakeCareOfShuckle", "ManiaText_PartyFull", "ManiaText_IfHeComesBack", "ManiaText_CanIHaveMyMonBack",
                          "ManiaText_ThankYou", "ManiaText_ShuckleNotThere", "ManiaText_ShuckleLikesYou", "ManiaText_SameAsBeingRobbed", "ManiaText_HappinessSpeech",
                          "ManiaText_ShuckleIsYourLastMon"]),
    dict(id="cianwood_photo_studio", map="CianwoodPhotoStudio", name="Cameron's house", floor="Cianwood City", group="Cianwood City", build="house",
         hg="MAP_CIANWOOD_CAMERONS_HOUSE", face="s", texts=["CianwoodPhotoStudioFishingGuruText_Question", "CianwoodPhotoStudioFishingGuruText_Yes",
                                                             "CianwoodPhotoStudioFishingGuruText_No"]),
    # (HeartGold's north house: an old man by the sea, a TRAINER once (Crystal's POKé SEER lived here); his own words,
    # HeartGold's. Crystal's house layout.)
    dict(id="cianwood_north_house", map="PokeSeersHouse", name="Cianwood house", floor="The old man by the sea", group="Cianwood City", build="house",
         hg="MAP_CIANWOOD_NORTH_HOUSE", face="s", skins={"SeerScript": "old_man"}, names={"SeerScript": "Old man"},
         lines={"SeerScript": ["I don't remember the last time someone came to visit me.", "When I was young, I was a POKéMON Trainer, too.",
                               "I tried to reach the tower and dive into the ocean.", "I put a lot of effort into many things.",
                               "Well, I take things easy now, listening to the waves and winds on this beach."]}),
    # --- Batch 7: Mahogany Town (the souvenir shop, TEAM ROCKET's hideout under it, the east house, PRYCE's GYM) and the
    # Lake of Rage's two houses. The shop and the hideout as Crystal has them once the ROCKETs are gone (their takeover,
    # and LANCE, are the story, not in the mod): the old couple's shop, the stairs down uncovered, the hideout's doors
    # open, its items. ---
    dict(id="mahogany_mart_1f", map="MahoganyMart1F", name="Souvenir shop", floor="Mahogany Town", group="Mahogany Town", build="grid",
         hg="MAP_MAHOGANY_SOUVENIR_SHOP", face="s", change=[(6, 2, 0x1e)], skip=["EVENT_TEAM_ROCKET_BASE_POPULATION", "EVENT_MAHOGANY_MART_LANCE_AND_DRAGONITE"]),
] + [dict(id="team_rocket_base_b%df" % f, map="TeamRocketBaseB%dF" % f, name="Team Rocket hideout", floor="B%dF" % f, group="Mahogany Town", build="grid",
          hg="MAP_TEAM_ROCKET_BASE_B%dF" % f, inside="mahogany_mart_1f", no_trainers=True, change={1: [], 2: [(14, 12, 0x07)], 3: [(10, 8, 0x07)]}[f],
          skip=["EVENT_TEAM_ROCKET_BASE_POPULATION", "EVENT_TEAM_ROCKET_BASE_SECURITY_GRUNTS", "EVENT_TEAM_ROCKET_BASE_B2F_GRUNT_WITH_EXECUTIVE",
                "EVENT_TEAM_ROCKET_BASE_B2F_EXECUTIVE", "EVENT_TEAM_ROCKET_BASE_B2F_LANCE", "EVENT_TEAM_ROCKET_BASE_B2F_DRAGONITE",
                "EVENT_TEAM_ROCKET_BASE_B2F_ELECTRODE_1", "EVENT_TEAM_ROCKET_BASE_B2F_ELECTRODE_2", "EVENT_TEAM_ROCKET_BASE_B2F_ELECTRODE_3",
                "EVENT_TEAM_ROCKET_BASE_B3F_LANCE_PASSWORDS", "EVENT_TEAM_ROCKET_BASE_B3F_EXECUTIVE", "EVENT_RIVAL_TEAM_ROCKET_BASE"]) for f in (1, 2, 3)] + [
    dict(id="mahogany_gyarados_house", map="MahoganyRedGyaradosSpeechHouse", name="Mahogany house", floor="Talk of the red GYARADOS", group="Mahogany Town",
         build="house", hg="MAP_MAHOGANY_EAST_HOUSE", face="s"),
    dict(id="mahogany_gym", map="MahoganyGym", name="Mahogany Gym", floor="Mahogany Town", group="Mahogany Town", build="grid", hg="MAP_MAHOGANY_GYM_ROOM_1",
         face="s", texts=["MahoganyGymGuideText", "MahoganyGymGuideWinText"]),
    dict(id="lake_hidden_power_house", map="LakeOfRageHiddenPowerHouse", name="Lake of Rage house", floor="TM10 HIDDEN POWER", group="Lake of Rage", build="house",
         hg="MAP_LAKE_OF_RAGE_HIDDEN_POWER_HOUSE", face="s", texts=["HiddenPowerGuyText1", "HiddenPowerGuyText2", "HiddenPowerGuyText3"]),
    dict(id="lake_magikarp_house", map="LakeOfRageMagikarpHouse", name="Fishing Guru's house", floor="The MAGIKARP records", group="Lake of Rage", build="house",
         hg="MAP_LAKE_OF_RAGE_FISHING_GURU_HOUSE", face="s",
         texts=["MagikarpLengthRaterText_LakeOfRageHistory", "MagikarpLengthRaterText_MenInBlack", "MagikarpLengthRaterText_WorldsLargestMagikarp",
                "MagikarpLengthRaterText_YouHaveAMagikarp", "MagikarpLengthRaterText_Memento", "MagikarpLengthRaterText_Bonus", "MagikarpLengthRaterText_TooShort",
                "MagikarpLengthRaterText_NotMagikarp", "MagikarpLengthRaterText_Refused"],
         # (Crystal's words for the record: HeartGold's has a length to fill in.)
         crystal=["MagikarpLengthRaterText_Memento"]),
    # --- Batch 8: Blackthorn City: CLAIR's GYM (1F's lava and the gaps in it, 2F's boulders that fill them when you push
    # them down its holes), the house that talks of dragons (its DRATINI), EMY's (HeartGold's and Crystal's trade: her
    # DODRIO, DORIS, for a DRAGONAIR), the MOVE DELETER's. CLAIR gives the RISINGBADGE when you beat her: in Crystal she
    # sends you to the DRAGON'S DEN's shrine for it, and the DEN's a cave (John's to build), so she gives it here. ---
    dict(id="blackthorn_gym_1f", map="BlackthornGym1F", name="Blackthorn Gym", floor="1F", group="Blackthorn City", build="grid", hg="MAP_BLACKTHORN_GYM",
         face="s", texts=["BlackthornGymGuideText", "BlackthornGymGuideWinText"],
         leader=dict(badge="RISINGBADGE", got=[("DragonShrine", "DragonShrineHereRisingBadgeText")],
                     after=[("DragonShrine", "DragonShrineRisingBadgeExplanationText"), ("BlackthornGym1F", "BlackthornGymClairText_DescribeTM24"),
                            ("BlackthornGym1F", "BlackthornGymClairText_League")])),
    dict(id="blackthorn_gym_2f", map="BlackthornGym2F", name="Blackthorn Gym", floor="2F", group="Blackthorn City", build="grid", hg="MAP_BLACKTHORN_GYM",
         inside="blackthorn_gym_1f"),
    dict(id="blackthorn_dragon_house", map="BlackthornDragonSpeechHouse", name="Blackthorn house", floor="Talk of dragons", group="Blackthorn City",
         build="house", hg="MAP_BLACKTHORN_WEST_HOUSE", face="s", mons={"EKANS": "dratini"}),
    dict(id="blackthorn_emys_house", map="BlackthornEmysHouse", name="Emy's house", floor="Blackthorn City", group="Blackthorn City", build="house",
         hg="MAP_BLACKTHORN_EAST_HOUSE", face="s", names={"Emy": "Emy"},
         lines={"Emy": ["DRAGONAIR's cute, but I don't have it.", "Do you have DRAGONAIR♀? Want to trade it for my DODRIO?"]}),
    # (The MOVE DELETER, as the game has him (Kanto's, FUCHSIA's: the same man's words).)
    dict(id="move_deleters_house", map="MoveDeletersHouse", name="Move Deleter's house", floor="Blackthorn City", group="Blackthorn City", build="house",
         hg="MAP_BLACKTHORN_MOVE_TUTOR_HOUSE", face="s", names={"MoveDeleter": "Move Deleter"},
         lines={"MoveDeleter": ["Uh... Oh, yes, I'm the MOVE DELETER.", "I can make POKéMON forget their moves.", "Would you like me to do that?"]}),
]
BY_MAP = {r["map"]: r for r in ROOMS}
# Where each place's rooms go in the interiors (past every other place: the MAGNET TRAIN's ride ends at x 21568).
ORIGIN0, ORIGIN_STEP = 22016, 64
PLACE_OF = {"Route 28": "route_28", "Route 26": "route_26", "Route 27": "route_27", "New Bark Town": "new_bark_town", "Cherrygrove City": "cherrygrove_city",
            "Route 30": "route_30", "Violet City": "violet_city", "Ruins of Alph": "ruins_of_alph_outside", "Azalea Town": "azalea_town", "Route 34": "route_34",
            "Goldenrod City": "goldenrod_city", "Ecruteak City": "ecruteak_city", "Route 39": "route_39", "Olivine City": "olivine_city", "Cianwood City": "cianwood_city", "Mahogany Town": "mahogany_town", "Lake of Rage": "lake_of_rage", "Blackthorn City": "blackthorn_city"}

SKIN = {"YOUNGSTER": "youngster", "LASS": "lass", "TEACHER": "teacher", "GRANNY": "granny", "GRAMPS": "gramps", "POKEFAN_M": "pokefan", "POKEFAN_F": "pokefan_f",
        "COOLTRAINER_F": "cooltrainer_f", "COOLTRAINER_M": "cooltrainer_m", "BUG_CATCHER": "bug_catcher", "GENTLEMAN": "mr_pokemon", "OAK": "oak",
        "FISHER": "fisher", "SUPER_NERD": "super_nerd", "ROCKER": "rocker", "SAGE": "sage", "OFFICER": "officer_johto", "FALKNER": "leader_falkner",
        "GYM_GUIDE": "gym_guide", "BEAUTY": "beauty", "BLACK_BELT": "black_belt", "SCIENTIST": "scientist", "CLERK": "clerk", "RECEPTIONIST": "link_receptionist",
        "TWIN": "twins", "KURT": "kurt", "KIMONO_GIRL": "kimono_girl", "SAILOR": "sailor", "BUGSY": "leader_bugsy", "WHITNEY": "leader_whitney",
        "MORTY": "leader_morty", "CHUCK": "leader_chuck", "JASMINE": "leader_jasmine", "PRYCE": "leader_pryce", "CLAIR": "leader_clair", "ROCKET": "rocket",
        "ROCKET_GIRL": "rocket_f", "BIKER": "biker", "MOM": "mum", "ELM": "prof_elm", "NURSE": "nurse", "PHARMACIST": "doctor", "FISHING_GURU": "fishing_guru",
        "SWIMMER_GUY": "swimmer", "SWIMMER_GIRL": "swimmer_f", "GRANNY_GIRL": "granny", "CHILD": "little_boy", "BABY": "toddler_girl"}
NAME = {"YOUNGSTER": "Youngster", "LASS": "Lass", "TEACHER": "Woman", "GRANNY": "Granny", "GRAMPS": "Gramps", "POKEFAN_M": "Man", "POKEFAN_F": "Woman",
        "COOLTRAINER_F": "Woman", "COOLTRAINER_M": "Man", "BUG_CATCHER": "Boy", "GENTLEMAN": "Gentleman", "OAK": "Prof. Oak", "GYM_GUIDE": "Gym Guide"}
# What's a POKéMON among Crystal's people (their sprite), as our creatures.
MON = {"BIRD": "pidgey", "MOLTRES": "fearow", "MONSTER": "rhydon", "FAIRY": "clefairy", "OMANYTE": "omanyte", "SLOWPOKE": "slowpoke", "GROWLITHE": "growlithe",
       "JIGGLYPUFF": "jigglypuff", "TAUROS": "tauros", "MILTANK": "miltank", "MAGIKARP": "magikarp", "ODDISH": "oddish", "SQUIRTLE": "squirtle",
       "MACHOP": "machop", "RHYDON": "rhydon", "EKANS": "ekans", "WEIRD_TREE": None, "POKEDEX": None, "PAPER": None}
GYM_STATUE = {"VioletGym": ("VIOLET CITY", "FALKNER"), "AzaleaGym": ("AZALEA TOWN", "BUGSY"), "GoldenrodGym": ("GOLDENROD CITY", "WHITNEY"),
              "EcruteakGym": ("ECRUTEAK CITY", "MORTY"), "CianwoodGym": ("CIANWOOD CITY", "CHUCK"), "OlivineGym": ("OLIVINE CITY", "JASMINE"),
              "MahoganyGym": ("MAHOGANY TOWN", "PRYCE"), "BlackthornGym1F": ("BLACKTHORN CITY", "CLAIR")}
SKIP_EVENTS = {"EVENT_RADIO_TOWER_ROCKET_TAKEOVER", "EVENT_RIVAL_GOLDENROD_UNDERGROUND",
               # (0.84) Ecruteak's: EUSINE and MORTY on the trail of SUICUNE, the three beasts asleep under the BURNED TOWER
               # and your rival there, the old man who keeps you out of the GYM till then; SUICUNE and the WISE TRIO at the
               # TIN TOWER.
               "EVENT_BURNED_TOWER_1F_EUSINE", "EVENT_BURNED_TOWER_MORTY", "EVENT_BURNED_TOWER_B1F_BEASTS_1", "EVENT_EUSINE_IN_BURNED_TOWER",
               "EVENT_RIVAL_BURNED_TOWER", "EVENT_ECRUTEAK_GYM_GRAMPS", "EVENT_TIN_TOWER_1F_SUICUNE", "EVENT_TIN_TOWER_1F_EUSINE"}
FACE = {"STANDING_DOWN": "s", "STANDING_UP": "n", "STANDING_LEFT": "w", "STANDING_RIGHT": "e", "SPINRANDOM_FAST": "s", "SPINRANDOM_SLOW": "s", "WANDER": "s",
        "STILL": "s", "WALK_LEFT_RIGHT": "e", "WALK_UP_DOWN": "s", "POKEMON": "s"}


# ---------------- Crystal's trainers ----------------
def trainer_tables():
    consts = []
    for line in open(os.path.join(P, "constants/trainer_constants.asm")):
        m = re.match(r"\s+trainerclass (\w+)", line)
        if m and m.group(1) != "TRAINER_NONE": consts.append(m.group(1))
    groups = [m.group(1) for m in re.finditer(r"dw (\w+)Group", open(os.path.join(P, "data/trainers/party_pointers.asm")).read())]
    money = [int(m.group(1)) for m in re.finditer(r"db (\d+) ; base reward", open(os.path.join(P, "data/trainers/attributes.asm")).read())]
    names = [m.group(1) for m in re.finditer(r'li "([^"]*)"', open(os.path.join(P, "data/trainers/class_names.asm")).read())]
    parties = collections.defaultdict(list)
    cur = None
    for line in open(os.path.join(P, "data/trainers/parties.asm")):
        m = re.match(r"(\w+)Group:", line)
        if m: cur = m.group(1); continue
        m = re.match(r'\s*db "([^"@]*)@", (\w+)', line)
        if m and cur: parties[cur].append({"name": m.group(1), "kind": m.group(2), "mons": []}); continue
        m = re.match(r"\s*db\s+(\d+),\s*(\w+)", line)
        if m and cur and parties[cur]: parties[cur][-1]["mons"].append((int(m.group(1)), m.group(2).lower()))
    out = {}
    for i, c in enumerate(consts[:len(groups)]):
        out[c] = {"group": parties[groups[i]], "money": money[i] if i < len(money) else 10, "title": names[i] if i < len(names) else c}
    return out


TR = trainer_tables()


def party_of(cls, who):
    """A trainer's team, by its class and name ('ROD'; 'BUG_CATCHER_BENNY'; 'AMYANDMAY1': the first AMY & MAY; 'FALKNER1')."""
    t = TR[cls]
    norm = lambda n: re.sub(r"[^A-Z0-9]", "", n.upper().replace("&", "AND"))
    w = who[len(cls) + 1:] if who.startswith(cls + "_") else who
    m = re.match(r"(.*?)(\d+)$", w)
    base, k = (m.group(1), int(m.group(2))) if m and m.group(1) else (w, 1)
    same = [g for g in t["group"] if norm(g["name"]) == norm(base)] or [g for g in t["group"] if norm(g["name"]) == norm(w)]
    if not same and m and not m.group(1): same = [t["group"][int(m.group(2)) - 1]]
    if not same: raise KeyError((cls, who))
    return same[min(k, len(same)) - 1]["mons"]


# ---------------- Words: Crystal's, or HeartGold's where it has the same line ----------------
CR_WORDS = set()


def crystal_words():
    for f in os.listdir(os.path.join(P, "maps")):
        if f.endswith(".asm"):
            for m in re.finditer(r'(?:text|line|cont|para)\s+"([^"]*)"', open(os.path.join(P, "maps", f)).read()):
                for w in re.findall(r"[A-Za-z']+", m.group(1)): CR_WORDS.add(w.lower())


def dehyphen(s):
    # (Crystal splits a long word over two lines with a hyphen: "pil- lar". Joined, and the hyphen dropped if the
    # word's written whole anywhere in the game.)
    def fix(m):
        a, b = m.group(1), m.group(2)
        return (a + b) if (a + b).lower() in CR_WORDS else a + "-" + b
    # ((0.82) Capitals too: "LUCKY NUM- BER".)
    return re.sub(r"([A-Za-z]+)-\s*([a-z]+|[A-Z]+\b)", fix, s).replace("POKé-MON", "POKéMON")


def texts(m):
    T = C.texts(m)
    return {k: [dehyphen(p) for p in v] for k, v in T.items()}


HGH = open(os.path.join(HG, "src/data/map_headers.h")).read() if HG else ""
sys.path.insert(0, HERE)


def hg_pages(header):
    """Every message of a HeartGold building's, each as its boxes (our way of writing them)."""
    if not HG or not header: return []
    m = re.search(r"\[%s\] = \{(.*?)\}," % header, HGH, re.S)
    if not m: return []
    b = re.search(r"\.msgBank = (\w+)", m.group(1)).group(1)
    p = os.path.join(HG, "files/msgdata/msg", b + ".json")
    if not os.path.exists(p): return []
    argv = sys.argv
    sys.argv = [sys.argv[0], HG + "/files", "", ""]
    import johto_signs79 as JS
    sys.argv = argv
    d = json.load(open(p, encoding="utf-8"))
    out = []
    for mm in d["messages"]:
        t = mm.get("en_US", "")
        t = "".join(t) if isinstance(t, list) else t
        ps = hg_split(t, JS.house_style)
        if ps: out.append(ps)
    return out


def hg_split(text, style):
    """HeartGold's message as our boxes: a new box at its \\f, and at a \\r that ends a sentence (its other \\r's
    only scroll a line); a speaker's name in front ("FALKNER: ") left off, as our boxes don't have them."""
    text = re.sub(r"\{STRVAR_1 3, \d, 0\}", "\x01", text)
    text = re.sub(r"\{[^}]*\}", "", text).replace("\x01", "{player}")
    out = []
    for box in text.split("\x0c"):
        cur = ""
        for part in box.split("\r"):
            part = " ".join(l.strip() for l in part.split("\n") if l.strip())
            if not part: continue
            cur = (cur + " " + part).strip()
            if re.search(r"[.!?…\"')]$", cur):
                out.append(cur); cur = ""
        if cur: out.append(cur)
    out = [style(re.sub(r"^[A-Z][A-Za-z.' ]{1,14}: ", "", o) if i == 0 else o) for i, o in enumerate(out)]
    return [o for o in out if o]


def words(s):
    return {w for w in re.findall(r"[a-z]{3,}", s.lower().replace("pokémon", "pokemon").replace("poké", "poke"))}


def tidy(lines):
    """Boxes that end mid-sentence joined to the next; "received ZEPHYRBADGE." as our games say it."""
    out = []
    for l in lines:
        l = re.sub(r"received (\w+BADGE)\.?$", r"received the \1!", l.strip())
        if out and not re.search(r"[.!?…\"')~:]$", out[-1]): out[-1] = out[-1] + " " + l
        else: out.append(l)
    return out


def heartgold(lines, pages):
    """HeartGold's line for one of Crystal's (the most words in common, at least half of Crystal's), or Crystal's."""
    if not pages or not lines: return lines
    a = words(" ".join(lines))
    best, score = None, 0
    for ps in pages:
        b = words(" ".join(ps))
        s = len(a & b) / max(1, len(a), len(b))
        if s > score: best, score = ps, s
    return tidy(best if best and score >= 0.45 else lines)


# ---------------- The rooms ----------------
def classify(steps):
    H, W = len(steps), len(steps[0])
    K = {"FLOOR": ".", "COUNTER": "k", "BOOKSHELF": "h", "PC": "m", "TV": "t", "RADIO": "R", "TOWN_MAP": "M", "WINDOW": "W", "MART_SHELF": "s",
         "LADDER": "u", "STAIRCASE": "S", "PIT": "p", "ICE": "i", "INCENSE_BURNER": "I", "HOP_DOWN": "v", "HOP_UP": "^", "HOP_LEFT": "<", "HOP_RIGHT": ">",
         "UP_WALL": "w", "DOOR": "X", "VIRTUAL_BOY": "t"}
    rows = []
    for z in range(H):
        r = ""
        for x in range(W):
            c = steps[z][x]["c"]
            r += K.get(c, "P" if c == "WARP_PANEL" else "X" if c.startswith("WARP") else "w")
        rows.append(r)
    return rows


def script_body(src, label):
    i = src.find("\n" + label + ":")
    if i < 0: return ""
    body = src[i + len(label) + 2:]
    j = re.search(r"\n\w+:\n", body)
    return body[:j.start()] if j else body


def first_texts(src, T, label, n=2):
    """What someone says when you first talk to them: the texts their script shows, in order (the first few)."""
    body = script_body(src, label)
    out = []
    for lab in re.findall(r"(?:jumptextfaceplayer|jumptext|writetext|farwritetext)\s+(\w+)", body):
        if lab in T and T[lab] not in out: out.append(T[lab])
        if len(out) >= n: break
    if not out:
        # (a script that jumps to another: follow it once)
        j = re.search(r"(?:sjump|scall)\s+(\w+)", body)
        if j: return first_texts(src, T, j.group(1), n)
    return [l for t in out for l in t]


def snake(s):
    return re.sub(r"(?<!^)(?=[A-Z])", "_", s).lower()


def const_of(m):
    c = snake(m).upper()
    return re.sub(r"(\d+)_F\b", r"\1F", re.sub(r"([A-Z])(\d)", r"\1_\2", c))


CONST2ID = {c: r["id"] for r in ROOMS for c in C.consts(r["map"])}
CONST2MAP = {c: r["map"] for r in ROOMS for c in C.consts(r["map"])}


def warp_to(const, n):
    """Where a warp of Crystal's goes: the room with its partner (the part of the map it's in), and where the partner
    is in that room (in steps); or nothing (out to the town, or a room not built yet)."""
    m = CONST2MAP.get(const)
    if not m: return None, None, None
    tws = C.events(m)[0]
    # (A room whose warps Crystal works out as it goes, the elevator's: just the room.)
    if not 0 < n <= len(tws): return CONST2ID.get(const), None, None
    tw = tws[n - 1]
    for R in ROOMS:
        if R["map"] != m: continue
        x0, z0, x1, z1 = R.get("crop", (0, 0, 999, 999))
        if x0 <= tw["x"] < x1 and z0 <= tw["z"] < z1 and not any(a <= tw["x"] < c and b <= tw["z"] < d for a, b, c, d in R.get("mask", ())):
            return R["id"], tw["x"] - x0, tw["z"] - z0
    return None, None, None


def main():
    crystal_words()
    # (This tool's own rows, the rooms' trainers and items, made again each time: the rest kept as they are.)
    ours = {r["id"] for r in ROOMS}
    for name in ("trainers.tsv", "field_items.tsv"):
        path = os.path.join(DATA, name)
        keep = [l for l in open(path, encoding="utf-8") if l.startswith("#") or not l.strip() or l.split("\t")[1:2] and l.split("\t")[1] not in ours]
        open(path, "w", encoding="utf-8").write("".join(keep))
    have_t = {l.split("\t")[0] for l in open(os.path.join(DATA, "trainers.tsv"), encoding="utf-8")}
    have_i = {l.split("\t")[0] for l in open(os.path.join(DATA, "field_items.tsv"), encoding="utf-8")}
    new_t, new_i = [], []
    J79 = json.load(open(os.path.join(HERE, "johto_doors79.json")))
    hgdoor = {}
    for o in J79:
        if o.get("door") and o["hgss"] not in hgdoor: hgdoor[o["hgss"]] = o["door"]
    rooms, doors = {}, {}
    for i, R in enumerate(ROOMS):
        m, rid = R["map"], R["id"]
        steps = C.steps(m, R.get("change", ()))
        warps, signs, coords, objs = C.events(m)
        # ((0.83) Part of a map: Crystal has GOLDENROD's two ways into the UNDERGROUND and its switch room on one map,
        # the tunnel and the room behind its basement door on another. crop: the part (x0, z0, x1, z1, in steps);
        # mask: steps of it walled off (another room's).)
        cx0, cz0, cx1, cz1 = R.get("crop", (0, 0, len(steps[0]), len(steps)))
        steps = [row[cx0:cx1] for row in steps[cz0:cz1]]
        for mx0, mz0, mx1, mz1 in R.get("mask", ()):
            for z in range(mz0 - cz0, mz1 - cz0):
                for x in range(mx0 - cx0, mx1 - cx0): steps[z][x] = dict(steps[z][x], c="WALL", b=0x27, q=0)
        inside = lambda e: cx0 <= e["x"] < cx1 and cz0 <= e["z"] < cz1 and not any(a <= e["x"] < c and b <= e["z"] < d for a, b, c, d in R.get("mask", ()))
        shift = lambda e: dict(e, x=e["x"] - cx0, z=e["z"] - cz0)
        warps, signs, objs = [shift(e) for e in warps if inside(e)], [shift(e) for e in signs if inside(e)], [shift(e) for e in objs if inside(e)]
        T = texts(m)
        src = open(os.path.join(P, "maps", m + ".asm")).read()
        pages = hg_pages(R.get("hg"))
        hgw = lambda lines: heartgold(lines, pages)
        rows = classify(steps)
        H, W = len(rows), len(rows[0])
        ids = [[s["b"] * 4 + s["q"] for s in row] for row in steps]
        ws = []
        for w in warps:
            to, tx, tz = warp_to(w["to"], w["n"])
            side = "n" if w["z"] == 0 else "s" if w["z"] == H - 1 else "w" if w["x"] == 0 else "e" if w["x"] == W - 1 else None
            ws.append({"x": w["x"], "z": w["z"], "to": to, "n": w["n"], "tx": tx, "tz": tz, "kind": "stairs" if to else "exit", "side": side})
        out, seen_people = [], set()
        for o in objs:
            spr, sc = o["sprite"], o["script"]
            # (Crystal's same person twice, there at different times of the story: KURT1 and KURT2; the first kept.)
            # (Only someone who comes and goes with the story, an event of theirs: three SCIENTISTs are three.)
            who_base = re.sub(r"\d+$", "", sc.replace("Script", ""))
            if o["kind"] != "ITEMBALL" and (sc in seen_people or who_base in seen_people and o["event"] != "-1"): continue
            seen_people.add(sc); seen_people.add(who_base)
            face = FACE.get(o["move"], "s")
            # (Who's only there in a part of Johto's story that isn't in the mod: TEAM ROCKET's RADIO TOWER.)
            if o["event"] in SKIP_EVENTS or o["event"] in R.get("skip", ()) or o["kind"] == "TRAINER" and R.get("no_trainers"): continue
            if o["kind"] == "ITEMBALL":
                it = re.sub(r"^([th])_m_", r"\1m_", snake(sc.replace(m, "")).strip("_")).replace("h_p_up", "hp_up").replace("p_p_up", "pp_up")
                key = "%s_%s" % (rid, it)
                if key not in have_i: new_i.append([key, rid, it, "-1", "-1"]); have_i.add(key)
                out.append({"kind": "item", "key": key, "x": o["x"], "z": o["z"]})
                continue
            if spr in MON:
                if MON[spr] is None:
                    lines = hgw(first_texts(src, T, sc))
                    out.append({"kind": "thing", "sprite": spr, "x": o["x"], "z": o["z"], "lines": lines or ["..."]})
                    continue
                out.append({"kind": "mon", "sid": R.get("mons", {}).get(spr, MON[spr]), "x": o["x"], "z": o["z"], "face": face, "lines": hgw(first_texts(src, T, sc)) or ["..."]})
                continue
            if o["kind"] == "TRAINER":
                body = script_body(src, sc)
                tm = re.search(r"trainer (\w+), (\w+), \w+, (\w+), (\w+), \w+, \.(\w+)", body)
                # (A trainer of a scene of the story's, your rival's: not one that stands and waits.)
                if not tm: continue
                cls, who, seen_l, beat_l, after_lab = tm.groups()
                rest = src.split(sc + ":", 1)[1]
                am = re.search(r"\." + after_lab + r":(.*?)(?:\n\w|\Z)", rest, re.S)
                wm = re.search(r"writetext (\w+)", am.group(1)) if am else None
                after_l = wm.group(1) if wm else beat_l
                after_l = R.get("after", {}).get(who, after_l)
                wn = who[len(cls) + 1:] if who.startswith(cls + "_") else who
                key = "%s_%s_%s" % (rid, cls.lower(), wn.lower())
                disp = {"AMYANDMAY1": "AMY & MAY", "AMYANDMAY2": "AMY & MAY"}.get(wn, re.sub(r"\d+$", "", wn).replace("_", " "))
                title = (TR[cls]["title"].replace("#MON", "POKéMON").replace("<PKMN>", "POKéMON").replace("#", "POKé") + " " + disp).strip()
                mons = party_of(cls, who)
                seen, beat, after = hgw(T.get(seen_l, ["..."])), hgw(T.get(beat_l, ["..."])), hgw(T.get(after_l, ["..."]))
                if key not in have_t:
                    new_t.append([key, rid, title, SKIN.get(spr, spr.lower()), {"s": "down", "n": "up", "w": "left", "e": "right"}[face], str(max(o["sight"], 1)),
                                  str(TR[cls]["money"]), ",".join("%s:%d" % (sp, lv) for lv, sp in mons), "-", " | ".join(seen), " | ".join(beat), " | ".join(after), "-1", "-1"])
                    have_t.add(key)
                out.append({"kind": "trainer", "key": key, "name": title.title().replace("Pokémon", "POKéMON"), "skin": SKIN.get(spr, spr.lower()), "x": o["x"], "z": o["z"],
                            "face": face, "lines": seen})
                continue
            body = script_body(src, sc)
            lt = re.search(r"loadtrainer (\w+), (\w+)", body)
            if lt:
                # A GYM's LEADER: before, won, and after (with the TM).
                cls, who = lt.groups()
                key = "%s_leader" % rid
                labs = re.findall(r"writetext (\w+)", body)
                # ((0.85) Everything they say before the battle (CHUCK's three, his boulder between them), then the BADGE,
                # then the rest.)
                wl = body.index("winlosstext")
                pre = re.findall(r"writetext (\w+)", body[:wl]) or labs[:1]
                post = re.findall(r"writetext (\w+)", body[wl:])
                intro = [l for lab in pre for l in hgw(T.get(lab, ["..."]))]
                win = hgw(T.get(re.search(r"winlosstext (\w+)", body).group(1), ["..."]))
                got = [l for lab in post[0:1] for l in hgw(T.get(lab, []))]
                # (Crystal's words for the TM: HeartGold's leaders give HeartGold's TMs.)
                after = tidy([l for lab in post[1:] for l in T.get(lab, [])])
                LD = R.get("leader")
                if LD:
                    # ((0.87) CLAIR: Crystal's gives her BADGE at the DRAGON'S DEN's shrine; here she gives it when you win,
                    # with the shrine's words for it, then what it does, the TM's and the LEAGUE's (Crystal's words: HeartGold's
                    # are about its shrine and its TM).)
                    got = tidy([l for mp, lab in LD["got"] for l in texts(mp).get(lab, [])]) + ["{player} received the %s!" % LD["badge"]]
                    after = tidy([l for mp, lab in LD["after"] for l in texts(mp).get(lab, [])])
                badge = LD["badge"] if LD else re.search(r"setflag ENGINE_(\w+)", body).group(1)
                mons = party_of(cls, who)
                if key not in have_t:
                    new_t.append([key, rid, "LEADER " + cls, SKIN.get(spr, "leader"), "down", "0", str(TR[cls]["money"]), ",".join("%s:%d" % (sp, lv) for lv, sp in mons),
                                  badge, " | ".join(intro), " | ".join(win + got), " | ".join(after or ["..."]), "-1", "-1"])
                    have_t.add(key)
                out.append({"kind": "leader", "key": key, "name": "Leader " + cls.title(), "skin": SKIN.get(spr, "leader"), "x": o["x"], "z": o["z"], "face": face, "lines": intro})
                continue
            lines = hgw(first_texts(src, T, sc)) or ["..."]
            if sc in R.get("say", {}):
                # (What they say at this point of the story: these texts of theirs, or these paragraphs of them,
                # Crystal's words for a paragraph or two of a text.)
                want = R["say"][sc]
                lines = [l for w in want for l in (T.get(w.split("#")[0], []) if "#" not in w else [T[w.split("#")[0]][int(w.split("#")[1])]])]
                if not any("#" in w for w in want): lines = hgw(lines)
            # ((0.85) HeartGold's own words for one of HeartGold's own people (its old man in CIANWOOD), their look and name.)
            if sc in R.get("lines", {}): lines = R["lines"][sc]
            key = "%s_%s" % (rid, snake(sc.replace(m, "").replace("Script", "")).strip("_") or "p%d" % len(out))
            out.append({"kind": "person", "key": key, "skin": R.get("skins", {}).get(sc, SKIN.get(spr, spr.lower())),
                        "name": R.get("names", {}).get(sc, NAME.get(spr, spr.replace("_", " ").title())), "x": o["x"], "z": o["z"],
                        "face": face, "lines": lines, "sprite": spr, "event": o["event"]})
        sg = []
        for s in signs:
            body = script_body(src, s["script"])
            lines = []
            jm = re.search(r"jumptext (\w+)", body)
            if jm: lines = T.get(jm.group(1), [])
            if not lines:
                lab = re.search(r"jumpstd (\w+)", body)
                lines = {"PictureBookshelfScript": ["Lots of POKéMON picture books!"], "MagazineBookshelfScript": ["POKéMON magazines... POKéMON PAL, POKéMON HANDBOOK, POKéMON GRAPH..."],
                         "TrashCanScript": ["There's nothing in here..."], "TeamRocketOathScript": ["TEAM ROCKET OATH", "Steal POKéMON for profit!",
                         "Exploit POKéMON for profit!", "All POKéMON exist for the glory of TEAM ROCKET!"], "MerchandiseShelfScript": ["Lots of POKéMON merchandise!"], "TownMapScript": ["It's the TOWN MAP."], "WindowScript": ["My reflection! Lookin' good!"],
                         "TVScript": ["There's a movie on TV: Stars dot the sky as two boys ride on a train..."], "HomepageScript": ["It's a PC's home page."],
                         "Radio1Script": ["It's the radio. POKéMON TALK is on."], "Radio2Script": ["It's the radio. POKéMON TALK is on."],
                         "DifficultBookshelfScript": ["It's full of difficult books."], "IncenseBurnerScript": ["What is this? Oh, it's an incense burner!"],
                         "GymStatue1Script": None}.get(lab.group(1) if lab else "", None) or []
            gs = GYM_STATUE.get(m)
            if gs and s["script"].endswith("Statue"): lines = [gs[0] + " POKéMON GYM", "LEADER: " + gs[1], "WINNING TRAINERS: {rival}"]
            # (A hidden item: Crystal's BGEVENT_ITEM, not just a name with "Hidden" in it (LAKE OF RAGE's HIDDEN POWER house).)
            hid = re.search(r"Hidden(\w+)$", s["script"]) if s.get("type", "BGEVENT_ITEM") == "BGEVENT_ITEM" else None
            sg.append({"x": s["x"], "z": s["z"], "kind": s["script"].replace(m, ""), "lines": [l for l in lines if l],
                       **({"hidden": snake(hid.group(1)), "key": "%s_hidden_%s" % (rid, snake(hid.group(1)))} if hid else {})})
        rooms[rid] = {"W": W, "D": H, "name": R["name"], "floor": R["floor"], "group": R["group"], "map": m, "build": R["build"], "ts": C.header(m)[0],
                      "rows": rows, "ids": ids, "warps": ws, "objs": out, "signs": sg}
        # Its door on John's map: HeartGold's matched one, or the one found by hand.
        d = None if R.get("inside") else R.get("door") or hgdoor.get(R.get("hg"))
        if R.get("inside"):
            doors[rid] = {"room": rid, "door": None, "inside": R["inside"], "origin": [ORIGIN0 + ORIGIN_STEP * i, 64, 0], "place": PLACE_OF.get(R["group"])}
        if d:
            # (Which side's outside, by the open air either side of it (tools/johto80.py's notes): the south for all of
            # these so far, whatever way his door blocks face.)
            face = R.get("face", "s")
            doors[rid] = {"room": rid, "door": [[x, d["y"], d["z0"] if "z0" in d else d["z"]] for x in range(d["x0"], d["x1"] + 1)], "face": face,
                          "origin": [ORIGIN0 + ORIGIN_STEP * i, 64, 0], "place": PLACE_OF.get(R["group"], snake(R["group"]).replace(" ", "_"))}
    # ((0.84) What the rooms' people say at each turn of their scripts (a gift, a question), by map and text label,
    # for the game (JohtoRooms.words): HeartGold's words where it has the same line.)
    with open(os.path.join(DATA, "johto_texts.tsv"), "w", encoding="utf-8") as f:
        f.write("# map:label\twords (| between boxes); written by tools/johto80.py\n")
        for R in ROOMS:
            if not R.get("texts"): continue
            T = texts(R["map"]); pages = hg_pages(R.get("hg"))
            for lab in R["texts"]:
                # (Crystal's words where HeartGold's are about something else: its ORAN BERRY for the BERRY, its DOWSING
                # MACHINE for the ITEMFINDER, its TM83 for TM13.)
                if lab in T: f.write("%s:%s\t%s\n" % (R["map"], lab, " | ".join(tidy(T[lab]) if lab in R.get("crystal", ()) else heartgold(T[lab], pages))))
    js = "// Written by tools/johto80.py from pret/pokecrystal (the layouts, people and trainers) and pret/pokeheartgold (the words).\nconst J80 = " + \
         json.dumps(rooms, separators=(",", ":"), ensure_ascii=False) + ";\n"
    open(OUT_JS, "w", encoding="utf-8").write(js)
    json.dump(doors, open(OUT_DOORS, "w"), indent=1)
    for name, rows_ in (("trainers.tsv", new_t), ("field_items.tsv", new_i)):
        if rows_:
            with open(os.path.join(DATA, name), "a", encoding="utf-8") as f:
                for r in rows_: f.write("\t".join(r) + "\n")
    print(len(rooms), "rooms;", len(new_t), "trainers and", len(new_i), "items added;", len(doors), "doors")
    for rid, f in rooms.items():
        print(rid, f["W"], f["D"], f["ts"], [(w["x"], w["z"], w["kind"], w["to"], w["side"]) for w in f["warps"]])
        for o in f["objs"]: print("    ", o["kind"], o.get("key") or o.get("sid") or o.get("sprite"), o["x"], o["z"], o.get("face"), "|", " / ".join(o.get("lines", []))[:150])
        for s in f["signs"]: print("    sign", s["kind"], s["x"], s["z"], "|", " / ".join(s["lines"])[:100])


if __name__ == "__main__":
    main()
