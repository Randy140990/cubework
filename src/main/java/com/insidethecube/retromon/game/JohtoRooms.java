package com.insidethecube.retromon.game;

import com.insidethecube.retromon.engine.Item;
import com.insidethecube.retromon.engine.Mon;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * (0.80, John's 28 Nov 17:24: "do all the interiors") What Johto's people in its building interiors do beyond talking
 * (tools/interior/rooms80.js, from Crystal's maps): their gifts (a TM, a BERRY, MR. POKéMON's MYSTERY EGG), once; the
 * ROUTE 26 house's woman who heals your team; ROUTE 27's woman who gives TM37 to a trainer whose POKéMON trusts them;
 * the trades (KYLE's ONIX for a BELLSPROUT). Each by its person's key; their words are HeartGold's where it has them,
 * else Crystal's. (0.85) And OLIVINE's and CIANWOOD's: JASMINE and AMPHY, the PHARMACY's SECRETPOTION, HM04, the GOOD ROD,
 * KIRK's SHUCKIE.
 */
public final class JohtoRooms {
	private JohtoRooms() {
	}

	/**
	 * A gift, once: what they say before it, the item, and what they say then and every time after; and the badge
	 * it waits for (null for none), and what they say till then.
	 */
	private record Gift(List<String> before, String item, List<String> after, String needs, List<String> notYet) {
		Gift(List<String> before, String item, List<String> after) {
			this(before, item, after, null, List.of());
		}
	}

	private static final Map<String, Gift> GIFTS = Map.ofEntries(
			Map.entry("route28_steel_wing_house_celebrity", new Gift(List.of("Oh, dear. You've found me.", "Please don't tell anyone about me.",
					"I'll give you this for keeping my secret. Please?"), "tm_steel_wing",
					List.of("It's tough being a top celebrity.", "Everywhere I go, people chase me.", "I just want to be left alone..."))),
			// (0.90) ILEX FOREST's man who shakes the trees: his HEADBUTT, and it works on them now.
			Map.entry("ilex_forest_headbutt_man", new Gift(List.of("Hm? What am I doing? I'm knocking on trees, to see who's home.", "You'd be surprised who lives up there. Here, one of yours can learn it."),
					"tm_headbutt", List.of("Walk up to a tree and give it a good HEADBUTT.", "If nobody comes down, try the next one along."))),
			Map.entry("route30_berry_house_pokefan_m", new Gift(List.of("You know, POKéMON eat BERRIES.", "Well, my POKéMON got healthier by eating a BERRY.",
					"Here. I'll share one with you!"), "berry", List.of("Check trees for BERRIES. They just drop right off."))),
			Map.entry("mr_pokemons_house_mr_pokemon", new Gift(List.of("Hello, hello! You must be {player}.", "PROF. ELM said that you would visit.",
					"This is what I want PROF. ELM to examine."), "mystery_egg",
					List.of("I know a couple who run a POKéMON DAY-CARE. They gave me that EGG.",
							"I was intrigued, so I sent mail to PROF. ELM.", "For POKéMON evolution, PROF. ELM is the authority.", "I'm depending on you!"))),
			// (0.81) Azalea's CHARCOAL KILN (HM01 CUT, the CHARCOAL), once the HIVEBADGE says you've the GYM behind you;
			// Goldenrod's BIKE SHOP (a BICYCLE, Crystal's lent one) and FLOWER SHOP (the SQUIRTBOTTLE, once you've beaten
			// WHITNEY).
			Map.entry("charcoal_kiln_boss", new Gift(List.of("The SLOWPOKE are back, and you've beaten BUGSY? Well, I never!",
					"You've earned this. With it, your POKéMON can CUT down small trees."), "hm_cut", List.of("Use CUT on the small trees in ILEX FOREST.",
					"The forest is safe now that the SLOWPOKE are back."), "HIVEBADGE", List.of("All the SLOWPOKE have disappeared from the town.",
					"The forest's protector may be angry with us...", "It may be a bad omen. We should stay in."))),
			Map.entry("charcoal_kiln_apprentice", new Gift(List.of("I'm sorry--I forgot to thank you.", "This is CHARCOAL that I made."), "charcoal",
					List.of("Fire-type POKéMON would be happy to hold that CHARCOAL."), "HIVEBADGE", List.of("Where have all the SLOWPOKE gone?", "Are they out playing somewhere?"))),
			Map.entry("goldenrod_bike_shop_clerk", new Gift(List.of("...sigh... I moved here, but I can't sell my BICYCLES. Why is that?",
					"Could you ride a BICYCLE and advertise for me?", "Really? Great! Here's a BICYCLE, then!"), "bicycle",
					List.of("My BICYCLES are first-rate! You can ride them anywhere."))),
			Map.entry("goldenrod_flower_shop_flower_shop_teacher", new Gift(List.of("Oh, you beat WHITNEY? Wow!", "You'll be OK, then. Here's the SQUIRTBOTTLE!"),
					"squirtbottle", List.of("Don't do anything too dangerous!"), "PLAINBADGE",
					List.of("Have you seen that wiggly tree that's growing on ROUTE 36?", "My little sister got all excited and went to see it...",
							"I'm worried... Isn't it dangerous?"))));

	/**
	 * The trades: what each trader wants for theirs, and the name it comes with. ((0.82) The DEPT. STORE 5F's MIKE:
	 * HeartGold's trade, his MACHOP for a DROWZEE (Crystal's was for an ABRA).)
	 */
	public static final Map<String, String> WANTS = Map.of("onix_trade", "bellsprout", "machop_trade", "drowzee", "voltorb_trade", "krabby", "dodrio_trade", "dragonair");
	public static final Map<String, String> NICKS = Map.of("onix_trade", "ROCKY", "machop_trade", "MUSCLE", "voltorb_trade", "BILLY", "dodrio_trade", "DORIS");
	/** (0.87) The trades for a female one (EMY's, for a DRAGONAIR\u2640), and what they say to one that isn't. */
	public static final Map<String, String> FEMALE = Map.of("dodrio_trade", "That's not DRAGONAIR\u2640. Please trade with me if you get one.");
	private static final Map<String, String[]> TRADERS = Map.of("violet_kyles_house_kyle",
			new String[] {"onix_trade", "I collect POKéMON. Do you have a BELLSPROUT? Want to trade it for my ONIX?",
					"How is that ROCKY I traded you doing? Your BELLSPROUT's so cute!"},
			"goldenrod_dept_store_5f_mike", new String[] {"machop_trade", "I collect POKéMON. Do you have a DROWZEE? Want to trade it for my MACHOP?",
					"Hi, how's my old MACHOP doing?"},
			// ((0.85) OLIVINE's north house: HeartGold's, its VOLTORB, BILLY, for a KRABBY (Crystal's TIM's was VOLTY).)
			"olivine_tims_house_tim", new String[] {"voltorb_trade", "Hi, I'm looking for this POKéMON. If you have a KRABBY, would you trade it for my VOLTORB?",
					"Hi! The KRABBY you traded me is doing great!"},
			// ((0.87) BLACKTHORN's EMY: her DODRIO, DORIS, for a female DRAGONAIR (Crystal's and HeartGold's).)
			"blackthorn_emys_house_emy", new String[] {"dodrio_trade", "DRAGONAIR's cute, but I don't have it. Do you have DRAGONAIR\u2640? Want to trade it for my DODRIO?",
					"How is that DORIS I traded you doing? Your DRAGONAIR's so cute!"});

	/** True if it was one of theirs (and it's been seen to). */
	public static boolean talk(ServerPlayer p, Npc n, PlayerData d) {
		String key = n.key();
		Gift g = GIFTS.get(key);
		if (g != null) {
			if (g.needs() != null && !d.badges.contains(g.needs()) && !d.statics.contains("gift:" + key)) {
				Game.dialogue(p, n, "talk", Game.fill(p, g.notYet()));
				return true;
			}
			// (A BICYCLE when you've one already, from Kanto: just what they say after.)
			if (d.count(g.item()) > 0 && g.item().equals("bicycle")) d.statics.add("gift:" + key);
			if (d.statics.add("gift:" + key)) {
				List<String> lines = new ArrayList<>(g.before());
				Item it = Item.find(g.item());
				d.give(g.item(), 1);
				Game.sync(p);
				lines.add("{player} received " + (it == null ? g.item().toUpperCase() : it.name()) + "!");
				lines.addAll(g.after());
				Game.dialogue(p, n, "talk", Game.fill(p, lines));
			} else Game.dialogue(p, n, "talk", Game.fill(p, g.after()));
			return true;
		}
		String[] tr = TRADERS.get(key);
		if (tr != null) {
			if (d.statics.contains(tr[0])) {
				Game.dialogue(p, n, "talk", List.of(tr[2]));
				return true;
			}
			CompoundTag t = new CompoundTag();
			t.putString("static", tr[0]);
			t.putString("want", WANTS.get(tr[0]));
			Game.dialogue(p, n, "trade", List.of(tr[1]), t);
			return true;
		}
		switch (key) {
			case "goldenrod_name_rater_p0" -> {
				// (0.81) Goldenrod's NAME RATER, as Lavender's.
				Game.dialogue(p, n, "rater", List.of("Hello, hello! I'm the NAME RATER.", "I rate the names of POKéMON.", "Would you like me to rate names?"), Game.yesNo());
				return true;
			}
			case "goldenrod_happiness_rater_teacher" -> {
				// How much your first POKéMON likes you (Crystal's words, by its friendship).
				Mon m = d.party.isEmpty() ? null : d.party.get(0);
				if (m == null) {
					Game.dialogue(p, n, "talk", List.of("If you treat your POKéMON nicely, they will love you in return."));
					return true;
				}
				int f = m.friendship;
				String said = f >= 250 ? "It looks really happy! It must love you a lot." : f >= 200 ? "I get the feeling that it really trusts you."
						: f >= 150 ? "It's friendly toward you. It looks sort of happy." : f >= 100 ? "It's quite cute."
								: f >= 50 ? "You should treat it better. It's not used to you." : "It doesn't seem to like you at all. It looks mean.";
				Game.dialogue(p, n, "talk", List.of("If you treat your POKéMON nicely, they will love you in return.", "Oh? Let me see your " + m.name() + "...", said));
				return true;
			}
			case "route34_day_care_man__inside" -> {
				// The DAY-CARE, as Route 5's: he raises one of yours for you.
				Game.daycare(p, n, d);
				return true;
			}
			case "bills_familys_house_bill" -> {
				// BILL's EEVEE (Crystal's: from the TIME CAPSULE), once.
				if (d.statics.contains("eevee_bill")) {
					Game.dialogue(p, n, "talk", Game.fill(p, List.of("PROF. ELM claims EEVEE may evolve in new and unknown ways.")));
					return true;
				}
				CompoundTag t = new CompoundTag();
				t.putString("static", "eevee_bill");
				t.putString("cry", "eevee");
				Game.dialogue(p, n, "gift", Game.fill(p, List.of("Hi, {player}! Do us a favor and take this EEVEE.", "It came over when I was adjusting the TIME CAPSULE.",
						"Someone has to take care of it, but I don't like being outside.", "Can I count on you to play with it, {player}?")), t);
				return true;
			}
			case "route26_heal_house_teacher" -> {
				// Rests your team, as Crystal's woman does.
				d.healAll();
				Game.sync(p);
				Game.dialogue(p, n, "talk", List.of("Your POKéMON look a little tired.", "You should rest them a while.", "...", "There! Your POKéMON are looking good!",
						"Keep at it!"));
				return true;
			}
			case "route27_sandstorm_house_sandstorm_house_woman" -> {
				// TM37, SANDSTORM, for a trainer whose first POKéMON trusts them (its friendship 150 or more).
				List<String> lines = new ArrayList<>(List.of("Where are you off to with POKéMON?", "The POKéMON LEAGUE?", "Are your POKéMON loyal enough for you to win?",
						"Let me see..."));
				Mon m = d.party.isEmpty() ? null : d.party.get(0);
				if (d.statics.contains("gift:" + key)) {
					lines = new ArrayList<>(List.of("SANDSTORM is a move that does damage to both battlers.", "It's for advanced trainers only. Use it if you dare.", "Good luck!"));
				} else if (m != null && m.friendship >= 150) {
					d.statics.add("gift:" + key);
					d.give("tm_sandstorm", 1);
					Game.sync(p);
					lines.addAll(List.of("Ah! Your POKéMON trusts you very much.", "It's nice to see a good trainer.", "Here. A gift for your journey.", "{player} received TM37!",
							"TM37 happens to be SANDSTORM.", "It's a move that inflicts damage on both battlers.", "It's for advanced trainers only. Use it if you dare.",
							"Good luck!"));
				} else lines.addAll(List.of("...Hmm. If it doesn't come to trust you some more, it could be tough going.", "Trust is the tie that binds POKéMON and trainers."));
				Game.dialogue(p, n, "talk", Game.fill(p, lines));
				return true;
			}
			case "goldenrod_dept_store_5f_receptionist" -> {
				// (0.82) The DEPT. STORE 5F's receptionist (HeartGold's words): she looks at your first POKéMON. One very
				// attached to you (its friendship 150 or more) gets TM27 RETURN; one that isn't (under 50), TM21
				// FRUSTRATION; once. (Crystal and HeartGold have her in on Sundays only: the mod has no days of the week.)
				Mon m = d.party.isEmpty() ? null : d.party.get(0);
				if (m == null || d.statics.contains("gift:" + key)) {
					Game.dialogue(p, n, "talk", List.of("There are sure to be TMs that are just perfect for your POKéMON."));
					return true;
				}
				List<String> lines = new ArrayList<>(List.of("Hello. Oh, your POKéMON..."));
				String tm = m.friendship >= 150 ? "tm_return" : m.friendship < 50 ? "tm_frustration" : null;
				if (tm == null) lines.addAll(List.of("It's adorable!", "You should teach it good TM moves."));
				else {
					d.statics.add("gift:" + key);
					d.give(tm, 1);
					Game.sync(p);
					lines.addAll(tm.equals("tm_return") ? List.of("It's very attached to you.", "This move should be perfect for a pair like you.")
							: List.of("It looks a little bit evil.", "How about this TM for it?"));
					Item it = Item.find(tm);
					lines.add("{player} received " + (it == null ? tm.toUpperCase() : it.name()) + "!");
				}
				Game.dialogue(p, n, "talk", Game.fill(p, lines));
				return true;
			}
			case "radio_tower_2f_black_belt1" -> {
				// (0.82) By the RADIO TOWER's stairs up: they're shut till TEAM ROCKET have come and gone (Crystal's story,
				// not in the mod; the GLACIERBADGE stands for it: Game.meets("radio_tower_open")). HeartGold's words.
				Game.dialogue(p, n, "talk", d.badges.contains("GLACIERBADGE")
						? List.of("Feel free to look around anywhere.", "The Director is nice again, just as he was before.")
						: List.of("Sorry. Authorized personnel only beyond this point.", "It wasn't that way before. There's something wrong with the Director..."));
				return true;
			}
			case "dance_theater_surf_guy" -> {
				// (0.84) The DANCE THEATER's gentleman: HM03 SURF once you've beaten all five KIMONO GIRLS.
				List<String> lines = new ArrayList<>(words("DanceTheater", "SurfGuyNeverLeftAScratchText"));
				if (d.statics.contains("gift:" + key)) lines.addAll(words("DanceTheater", "SurfGuyElegantKimonoGirlsText"));
				else if (KIMONO.stream().allMatch(k -> d.beaten.contains("dance_theater_kimono_girl_" + k))) {
					d.statics.add("gift:" + key);
					d.give("hm_surf", 1);
					Game.sync(p);
					lines.addAll(words("DanceTheater", "SurfGuyLikeADanceText"));
					lines.add("{player} received HM03 SURF!");
					lines.addAll(words("DanceTheater", "SurfGuySurfExplanationText"));
				} else lines.addAll(words("DanceTheater", "SurfGuyLadGiftText"));
				Game.dialogue(p, n, "talk", Game.fill(p, lines));
				return true;
			}
			case "ecruteak_itemfinder_house_ecruteak_itemfinder_guy" -> {
				// (0.84) The ITEMFINDER, for a trainer who's out for treasure (his question).
				if (d.statics.contains("gift:" + key)) Game.dialogue(p, n, "talk", words("EcruteakItemfinderHouse", "ItemfinderExplanationText"));
				else Game.dialogue(p, n, "itemfinder", words("EcruteakItemfinderHouse", "EcruteakItemfinderAdventureText"), Game.yesNo());
				return true;
			}
			case "route39_farmhouse_pokefan_m__dairy_farmer" -> {
				// (0.84) MOOMOO FARM's farmer: his sick MILTANK; once it's well, a MOOMOO MILK for ¥500 (if you've none).
				if (!d.statics.contains("moomoo_healed")) {
					d.statics.add("moomoo_talked");
					Game.dialogue(p, n, "talk", words("Route39Farmhouse", "FarmerMText_SickCow"));
				} else if (d.count("moomoo_milk") > 0) Game.dialogue(p, n, "talk", words("Route39Farmhouse", "FarmerMText_Milking"));
				else Game.dialogue(p, n, "milk", words("Route39Farmhouse", "FarmerMText_BuyMilk"), Game.yesNo());
				return true;
			}
			case "route39_farmhouse_pokefan_f__snore_farmer" -> {
				// (0.84) His wife: TM13 SNORE once their MILTANK's well (Crystal's; HeartGold's is a TM the mod hasn't).
				List<String> lines = new ArrayList<>();
				if (d.statics.contains("gift:" + key)) lines.addAll(words("Route39Farmhouse", "FarmerFText_SnoreSpeech"));
				else if (d.statics.contains("moomoo_healed")) {
					d.statics.add("gift:" + key);
					d.give("tm_snore", 1);
					Game.sync(p);
					lines.addAll(words("Route39Farmhouse", "FarmerFText_HealedMiltank"));
					lines.add("{player} received TM13 SNORE!");
					lines.addAll(words("Route39Farmhouse", "FarmerFText_SnoreSpeech"));
				} else lines.addAll(words("Route39Farmhouse", "FarmerFText_InTrouble"));
				Game.dialogue(p, n, "talk", Game.fill(p, lines));
				return true;
			}
			case "route39_barn_twin1", "route39_barn_twin2" -> {
				Game.dialogue(p, n, "talk", words("Route39Barn", d.statics.contains("moomoo_healed") ? "Route39BarnTwinWereFeedingMoomooText" : "Route39BarnTwinMoomooIsSickText"));
				return true;
			}
			case "goldenrod_underground_bargain_merchant" -> {
				// (0.83) The UNDERGROUND's BARGAIN SHOP (Crystal's stock and prices, HeartGold's words): one of each a day.
				CompoundTag t = new CompoundTag();
				ListTag ch = new ListTag();
				for (String[] b : BARGAINS) ch.add(StringTag.valueOf(b[1] + " ¥" + b[2]));
				ch.add(StringTag.valueOf("CANCEL"));
				t.put("choices", ch);
				Game.dialogue(p, n, "bargain", List.of("Hiya! Care to see some bargains?", "I sell rare items that nobody else carries--but only one of each item."), t);
				return true;
			}
			case "goldenrod_underground_older_haircut_brother", "goldenrod_underground_younger_haircut_brother" -> {
				// (0.83) The HAIRCUT BROTHERS' POKéMON SALON: a haircut a day (each), for ¥500 or ¥300; it makes the
				// POKéMON you pick happier (Crystal's odds). HeartGold's words.
				boolean older = key.contains("older");
				if (d.statics.contains(haircutToday(p, older))) {
					Game.dialogue(p, n, "talk", List.of(older ? "I do only one haircut a day, sorry. I'm done for today."
							: "I have a feeling that it won't go well next time. Let me close for the day!"));
					return true;
				}
				CompoundTag t = Game.yesNo();
				t.putBoolean("older", older);
				Game.dialogue(p, n, "haircut", older
						? List.of("Welcome!", "I run the POKéMON SALON!", "I'm the older and better of the two HAIRCUT BROTHERS.", "I can make your POKéMON beautiful for just ¥500.",
								"Would you like me to?")
						: List.of("Welcome to the POKéMON SALON!", "I'm the younger and less expensive of the two HAIRCUT BROTHERS.", "I'll spruce up your POKéMON for just ¥300.",
								"So, how about it?"), t);
				return true;
			}
			case "olivine_cafe_strength_sailor" -> {
				// (0.85) The OLIVINE CAFé's SAILOR: HM04 STRENGTH (Crystal's). With it from KANTO already, just what he says
				// after.
				List<String> lines = new ArrayList<>();
				if (d.statics.add("gift:" + key) && d.count("hm_strength") <= 0) {
					d.give("hm_strength", 1);
					Game.sync(p);
					lines.addAll(words("OlivineCafe", "OlivineCafeStrengthSailorText"));
					lines.add("{player} received HM04 STRENGTH!");
				}
				lines.addAll(words("OlivineCafe", "OlivineCafeStrengthSailorText_GotStrength"));
				Game.dialogue(p, n, "talk", Game.fill(p, lines));
				return true;
			}
			case "olivine_good_rod_house_good_rod_guru" -> {
				// (0.85) The GOOD ROD, for a trainer who'd like to fish (his question). With one from KANTO already, how's it going.
				if (d.statics.contains("gift:" + key) || d.count("good_rod") > 0) Game.dialogue(p, n, "talk", words("OlivineGoodRodHouse", "HaveGoodRodText"));
				else Game.dialogue(p, n, "goodrod", words("OlivineGoodRodHouse", "OfferGoodRodText"), Game.yesNo());
				return true;
			}
			case "olivine_lighthouse_6f_olivine_lighthouse_jasmine" -> {
				// (0.85) JASMINE by AMPHY, her sick AMPHAROS, at the top of the LIGHTHOUSE (Crystal's): she asks you for
				// medicine from CIANWOOD's PHARMACY. Bring her its SECRETPOTION and AMPHY's well, and she goes back to her GYM.
				if (d.count("secretpotion") > 0) {
					Game.dialogue(p, n, "amphy_cure", words("OlivineLighthouse6F", "JasmineCureAmphyText"), Game.yesNo());
					return true;
				}
				List<String> lines = new ArrayList<>();
				if (d.statics.add("jasmine_explained")) lines.addAll(words("OlivineLighthouse6F", "JasmineCianwoodPharmacyText"));
				lines.addAll(words("OlivineLighthouse6F", "JasmineGetSomeMedicineText"));
				Game.dialogue(p, n, "talk", lines);
				return true;
			}
			case "olivine_gym_guide" -> {
				// (0.85) JASMINE's GYM's guide: she's at the LIGHTHOUSE; then what she uses; then, once you've won, that.
				Game.dialogue(p, n, "talk", words("OlivineGym", d.badges.contains("MINERALBADGE") ? "OlivineGymGuideWinText"
						: d.statics.contains("amphy_healed") ? "OlivineGymGuideText" : "OlivineGymGuidePreText"));
				return true;
			}
			case "cianwood_pharmacy_cianwood_pharmacist" -> {
				// (0.85) CIANWOOD's PHARMACY: the SECRETPOTION for AMPHY, once JASMINE's told you about it; else its shop
				// (Crystal's stock).
				if (d.statics.contains("jasmine_explained") && !d.statics.contains("amphy_healed") && d.statics.add("gift:" + key)) {
					d.give("secretpotion", 1);
					Game.sync(p);
					List<String> lines = new ArrayList<>(words("CianwoodPharmacy", "PharmacistGiveSecretpotionText"));
					lines.add("{player} received SECRETPOTION.");
					lines.addAll(words("CianwoodPharmacy", "PharmacistDescribeSecretpotionText"));
					Game.dialogue(p, n, "talk", Game.fill(p, lines));
					return true;
				}
				CompoundTag t = new CompoundTag();
				t.putString("mart", key);
				Game.dialogue(p, n, "mart", List.of("What's up? Need some medicine?"), t);
				return true;
			}
			case "manias_house_mania" -> {
				// (0.85) KIRK (HeartGold's; Crystal's MANIA): would you look after his SHUCKLE, SHUCKIE? Another day, he asks
				// for it back; if it's come to like you (its friendship 150 or more), you keep it.
				if (d.statics.contains("shuckie_done")) Game.dialogue(p, n, "talk", words("ManiasHouse", "ManiaText_HappinessSpeech"));
				else if (d.statics.contains("shuckie_lent")) {
					if (d.statics.contains("shuckie_day:" + day(p))) Game.dialogue(p, n, "talk", words("ManiasHouse", "ManiaText_TakeCareOfShuckle"));
					else Game.dialogue(p, n, "shuckie_back", words("ManiasHouse", "ManiaText_CanIHaveMyMonBack"), Game.yesNo());
				} else Game.dialogue(p, n, "shuckie", words("ManiasHouse", "ManiaText_AskLookAfterShuckle"), Game.yesNo());
				return true;
			}
			case "cianwood_photo_studio_fishing_guru" -> {
				// (0.85) CAMERON's: a photo for a souvenir? (Crystal's took it on its printer; there's no picture to keep here.)
				Game.dialogue(p, n, "photo", words("CianwoodPhotoStudio", "CianwoodPhotoStudioFishingGuruText_Question"), Game.yesNo());
				return true;
			}
			case "lake_hidden_power_house_hidden_power_guy" -> {
				// (0.86) The LAKE OF RAGE's meditating man: TM10 HIDDEN POWER, once.
				List<String> lines = new ArrayList<>();
				if (d.statics.add("gift:" + key)) {
					d.give("tm_hidden_power", 1);
					Game.sync(p);
					lines.addAll(words("LakeOfRageHiddenPowerHouse", "HiddenPowerGuyText1"));
					lines.add("{player} received TM10 HIDDEN POWER!");
					lines.addAll(words("LakeOfRageHiddenPowerHouse", "HiddenPowerGuyText2"));
				} else lines.addAll(words("LakeOfRageHiddenPowerHouse", "HiddenPowerGuyText3"));
				Game.dialogue(p, n, "talk", Game.fill(p, lines));
				return true;
			}
			case "lake_magikarp_house_magikarp_length_rater" -> {
				// (0.86) The MAGIKARP length rater (Crystal's): the lake's story; then his dream of the world's biggest
				// MAGIKARP; then show him one of yours, and if it beats his record, an ELIXER. (The lake's as it is once the
				// men in black have gone.)
				if (d.statics.add("magikarp_history")) {
					Game.dialogue(p, n, "talk", words(KARP, "MagikarpLengthRaterText_LakeOfRageHistory"));
					return true;
				}
				boolean has = d.party.stream().anyMatch(m -> m.species.id().equals("magikarp"));
				if (d.statics.add("magikarp_asked") || !has) {
					Game.dialogue(p, n, "talk", words(KARP, "MagikarpLengthRaterText_WorldsLargestMagikarp"));
					return true;
				}
				CompoundTag t = new CompoundTag();
				ListTag ch = new ListTag();
				for (Mon m : d.party) ch.add(StringTag.valueOf(m.name()));
				ch.add(StringTag.valueOf("CANCEL"));
				t.put("choices", ch);
				Game.dialogue(p, n, "magikarp", words(KARP, "MagikarpLengthRaterText_YouHaveAMagikarp"), t);
				return true;
			}
			case "mahogany_gym_guide" -> {
				Game.dialogue(p, n, "talk", words("MahoganyGym", d.badges.contains("GLACIERBADGE") ? "MahoganyGymGuideWinText" : "MahoganyGymGuideText"));
				return true;
			}
			case "blackthorn_gym_1f_blackthorn_gym_guide" -> {
				Game.dialogue(p, n, "talk", words("BlackthornGym1F", d.badges.contains("RISINGBADGE") ? "BlackthornGymGuideWinText" : "BlackthornGymGuideText"));
				return true;
			}
			default -> {
				return false;
			}
		}
	}

	private static final String KARP = "LakeOfRageMagikarpHouse";

	/**
	 * (0.86) A MAGIKARP's length, Crystal's way (engine/events/magikarp.asm, its bug and all): from its DVs and its
	 * trainer's ID (here, yours: from your player's ID), in feet and inches.
	 */
	static int[] magikarpLength(Mon m, int trainerId) {
		int b = rrc((trainerId >> 8) & 0xFF), c = rrc(trainerId & 0xFF);
		int dv0 = (m.dvAtk << 4) | m.dvDef, dv1 = (m.dvSpe << 4) | m.dvSpc;
		b = rrc(rrc(dv0)) ^ b;
		c = rrc(rrc(dv1)) ^ c;
		int bc = (b << 8) | c, mm = -1;
		if (b == 0 && c < 10) mm = 190 + bc;
		else {
			int[][] T = {{110, 1}, {310, 2}, {710, 4}, {2710, 20}, {7710, 50}, {17710, 100}, {32710, 150}, {47710, 150}, {57710, 100}, {62710, 50}, {64710, 20},
					{65210, 5}, {65410, 2}, {65510, 1}};
			for (int i = 0; i < T.length; i++) {
				// (Crystal's compares only the high bytes.)
				if (b < (T[i][0] >> 8)) {
					int q = (((bc - T[i][0]) & 0xFFFF) / T[i][1]) & 0xFF;
					mm = (2 + i) * 100 + q;
					break;
				}
			}
			if (mm < 0) mm = ((bc - 65510) & 0xFFFF) + 1600;
		}
		int in = (mm * 10 & 0xFFFF) / 254;
		return new int[] {in / 12, in % 12};
	}

	private static int rrc(int v) {
		v &= 0xFF;
		return ((v >> 1) | (v << 7)) & 0xFF;
	}

	/**
	 * (0.85) Whether one of Johto's own people is about, for you (Interiors.people): JASMINE at the LIGHTHOUSE till AMPHY's
	 * well, and at her GYM from then on; else null (their room's say).
	 */
	public static Boolean wants(ServerPlayer p, String key) {
		if (p == null) return null;
		PlayerData d = Game.data(p);
		return switch (key) {
			case "olivine_lighthouse_6f_olivine_lighthouse_jasmine" -> !d.statics.contains("amphy_healed");
			case "olivine_gym_leader" -> d.statics.contains("amphy_healed");
			default -> null;
		};
	}

	/** (0.85) AMPHY, at the top of the LIGHTHOUSE: its weak cry, or (once it's well) its happy one. */
	public static void amphy(ServerPlayer p) {
		PlayerData d = Game.data(p);
		if (d.statics.contains("amphy_healed")) Game.message(p, words("OlivineLighthouse6F", "AmphyPaluPaluluText"));
		else {
			List<String> lines = new ArrayList<>(words("OlivineLighthouse6F", "AmphyPalPalooText"));
			lines.addAll(words("OlivineLighthouse6F", "AmphyBreathingLaboredText"));
			Game.message(p, lines);
		}
	}

	private static final List<String> KIMONO = List.of("naoko", "sayo", "zuki", "kuni", "miki");

	/** (0.84) The rooms' scripted words (tools/johto80.py, data/johto_texts.tsv): by Crystal's map and text label. */
	private static final Map<String, List<String>> WORDS = new java.util.HashMap<>();
	static {
		for (String[] r : com.insidethecube.retromon.engine.Species.table("johto_texts.tsv"))
			if (r.length > 1) WORDS.put(r[0], List.of(r[1].split(" \\| ")));
	}

	static List<String> words(String map, String label) {
		return WORDS.getOrDefault(map + ":" + label, List.of("..."));
	}

	/** (0.84) MOOMOO, the barn's sick MILTANK: a BERRY for it? Seven and it's well (Crystal's). */
	public static void moomoo(ServerPlayer p) {
		PlayerData d = Game.data(p);
		if (d.statics.contains("moomoo_healed")) {
			Game.message(p, words("Route39Barn", "MoomooHappyMooText"));
			return;
		}
		List<String> lines = new ArrayList<>(words("Route39Barn", "MoomooWeakMooText"));
		lines.addAll(words("Route39Barn", "Route39BarnItsCryIsWeakText"));
		if (!d.statics.contains("moomoo_talked")) {
			Game.message(p, lines);
			return;
		}
		lines.addAll(words("Route39Barn", "Route39BarnAskGiveBerryText"));
		Game.dialogue(p, null, "moomoo", Game.fill(p, lines), Game.yesNo());
	}

	/** (0.83) A clerk's own words before their shop opens (the UNDERGROUND's HERB SHOP: HeartGold's), or null. */
	public static final Map<String, String> GREET = Map.of("goldenrod_underground_bitter_merchant",
			"Hello, dear. I sell inexpensive herbal medicine. They're good, but a trifle bitter. Your POKéMON may not like them. Hehehehe...");

	/** The BARGAIN SHOP's stock: the item, its name, its price (Crystal's). */
	private static final String[][] BARGAINS = {{"nugget", "NUGGET", "4500"}, {"pearl", "PEARL", "650"}, {"big_pearl", "BIG PEARL", "3500"},
			{"stardust", "STARDUST", "900"}, {"star_piece", "STAR PIECE", "4600"}};

	private static final java.util.Random RNG = new java.util.Random();

	/** The day it is in the world (its days, as the mod has no days of the week): a shop's "today". */
	private static long day(ServerPlayer p) {
		return p.level().getServer().overworld().getDayTime() / 24000L;
	}

	private static String haircutToday(ServerPlayer p, boolean older) {
		return "haircut:" + (older ? "older:" : "younger:") + day(p);
	}

	/** True if it was one of these rooms' questions (and it's been answered). */
	public static boolean answer(ServerPlayer p, String mode, CompoundTag t, Npc n) {
		PlayerData d = Game.data(p);
		boolean answered = t.getBooleanOr("answered", false);
		int c = t.getIntOr("choice", -1);
		switch (mode) {
			case "bargain" -> {
				if (!answered || c < 0 || c >= BARGAINS.length) {
					Game.dialogue(p, n, "talk", List.of("Come by again sometime."));
					return true;
				}
				String[] b = BARGAINS[c];
				int price = Integer.parseInt(b[2]);
				String had = "bargain:" + b[0] + ":" + day(p);
				if (d.statics.contains(had)) Game.dialogue(p, n, "talk", List.of("You bought that already. I'm all sold out of it."));
				else if (d.money < price) Game.dialogue(p, n, "talk", List.of("Uh-oh, you're short on funds."));
				else {
					d.money -= price;
					d.give(b[0], 1);
					d.statics.add(had);
					Game.sync(p);
					Game.dialogue(p, n, "talk", List.of("Thanks.", Game.player(p) + " got " + b[1] + "!"));
				}
				return true;
			}
			case "haircut" -> {
				boolean older = t.getBooleanOr("older", true);
				if (!(answered && c == 0)) {
					Game.dialogue(p, n, "talk", List.of(older ? "Is that right? That's a shame!" : "No? How disappointing!"));
					return true;
				}
				if (d.money < (older ? 500 : 300)) {
					Game.dialogue(p, n, "talk", List.of(older ? "You'll need more money than that." : "You're a little short on funds."));
					return true;
				}
				CompoundTag k = new CompoundTag();
				ListTag ch = new ListTag();
				for (Mon m : d.party) ch.add(StringTag.valueOf(m.name()));
				ch.add(StringTag.valueOf("CANCEL"));
				k.put("choices", ch);
				k.putBoolean("older", older);
				Game.dialogue(p, n, "haircut_pick", List.of(older ? "Which POKéMON should I work on?" : "OK, which POKéMON should I spruce up?"), k);
				return true;
			}
			case "haircut_pick" -> {
				boolean older = t.getBooleanOr("older", true);
				if (!answered || c < 0 || c >= d.party.size() || d.money < (older ? 500 : 300)) {
					Game.dialogue(p, n, "talk", List.of(older ? "Is that right? That's a shame!" : "No? How disappointing!"));
					return true;
				}
				Mon m = d.party.get(c);
				d.money -= older ? 500 : 300;
				d.statics.add(haircutToday(p, older));
				// Crystal's odds: the older brother 30% a little, 50% happier, 20% much happier; the younger 60%, 30%, 10%.
				int roll = RNG.nextInt(100), r = older ? (roll < 30 ? 0 : roll < 80 ? 1 : 2) : (roll < 60 ? 0 : roll < 90 ? 1 : 2);
				int[][] gain = older ? new int[][] {{1, 1, 1}, {3, 3, 1}, {5, 5, 2}} : new int[][] {{1, 1, 1}, {3, 3, 1}, {10, 10, 4}};
				int f = m.friendship, band = f < 100 ? 0 : f < 200 ? 1 : 2;
				m.friendship = Math.min(255, f + gain[r][band]);
				Game.sync(p);
				Game.dialogue(p, n, "talk", List.of(older ? "OK! Watch it become beautiful!" : "OK! I hope I do a good job!", older ? "There! All done!" : "There we go! All done!",
						m.name() + (r == 0 ? " looks a little happier." : r == 1 ? " looks happy." : " looks delighted!")));
				return true;
			}
			case "itemfinder" -> {
				if (answered && c == 0 && d.statics.add("gift:ecruteak_itemfinder_house_ecruteak_itemfinder_guy")) {
					d.give("itemfinder", 1);
					Game.sync(p);
					List<String> lines = new ArrayList<>(words("EcruteakItemfinderHouse", "EcruteakItemfinderTrueSpiritText"));
					lines.add("{player} received ITEMFINDER!");
					lines.addAll(words("EcruteakItemfinderHouse", "ItemfinderExplanationText"));
					Game.dialogue(p, n, "talk", Game.fill(p, lines));
				} else Game.dialogue(p, n, "talk", words("EcruteakItemfinderHouse", "EcruteakItemfinderToEachHisOwnText"));
				return true;
			}
			case "milk" -> {
				if (!(answered && c == 0)) Game.dialogue(p, n, "talk", words("Route39Farmhouse", "FarmerMText_NoSale"));
				else if (d.money < 500) Game.dialogue(p, n, "talk", words("Route39Farmhouse", "FarmerMText_NoMoney"));
				else {
					d.money -= 500;
					d.give("moomoo_milk", 1);
					Game.sync(p);
					List<String> lines = new ArrayList<>(words("Route39Farmhouse", "FarmerMText_GotMilk"));
					lines.add("{player} received MOOMOO MILK!");
					Game.dialogue(p, n, "talk", Game.fill(p, lines));
				}
				return true;
			}
			case "moomoo" -> {
				if (!(answered && c == 0)) {
					Game.message(p, Game.fill(p, words("Route39Barn", "Route39BarnRefusedBerryText")));
					return true;
				}
				if (d.count("berry") <= 0) {
					Game.message(p, Game.fill(p, words("Route39Barn", "Route39BarnNoBerriesText")));
					return true;
				}
				d.give("berry", -1);
				int fed = 1;
				while (d.statics.contains("moomoo_fed:" + fed)) fed++;
				d.statics.add("moomoo_fed:" + fed);
				List<String> lines = new ArrayList<>(words("Route39Barn", "Route39BarnGaveBerryText"));
				if (fed == 3) lines.addAll(words("Route39Barn", "Route39BarnLittleHealthierText"));
				if (fed == 5) lines.addAll(words("Route39Barn", "Route39BarnQuiteHealthyText"));
				if (fed >= 7) {
					lines.addAll(words("Route39Barn", "Route39BarnTotallyHealthyText"));
					d.statics.add("moomoo_healed");
				}
				Game.sync(p);
				Game.message(p, Game.fill(p, lines));
				return true;
			}
			case "goodrod" -> {
				if (answered && c == 0 && d.statics.add("gift:olivine_good_rod_house_good_rod_guru")) {
					d.give("good_rod", 1);
					Game.sync(p);
					List<String> lines = new ArrayList<>(words("OlivineGoodRodHouse", "GiveGoodRodText"));
					lines.add("{player} received GOOD ROD!");
					lines.addAll(words("OlivineGoodRodHouse", "GaveGoodRodText"));
					Game.dialogue(p, n, "talk", Game.fill(p, lines));
				} else Game.dialogue(p, n, "talk", words("OlivineGoodRodHouse", "DontWantGoodRodText"));
				return true;
			}
			case "amphy_cure" -> {
				// The SECRETPOTION for AMPHY? Then it's well, and JASMINE goes back to her GYM.
				if (!(answered && c == 0) || d.count("secretpotion") <= 0) {
					List<String> lines = new ArrayList<>(words("OlivineLighthouse6F", "JasmineISeeText"));
					lines.addAll(words("OlivineLighthouse6F", "JasmineAmphyHangOnText"));
					Game.dialogue(p, n, "talk", lines);
					return true;
				}
				d.give("secretpotion", -1);
				d.statics.add("amphy_healed");
				Game.sync(p);
				List<String> lines = new ArrayList<>();
				for (String l : List.of("PlayerHandedSecretpotionText", "JasmineDontBeOffendedText", "JasmineAmphyHowAreYouFeelingText", "AmphyPaluPaluluText",
						"JasmineThankYouText")) lines.addAll(words("OlivineLighthouse6F", l));
				Game.dialogue(p, n, "jasmine_leaves", Game.fill(p, lines));
				return true;
			}
			case "jasmine_leaves" -> {
				// (Off to her GYM.)
				if (n != null && n.key().equals("olivine_lighthouse_6f_olivine_lighthouse_jasmine")) n.discard();
				return true;
			}
			case "shuckie" -> {
				if (!(answered && c == 0)) Game.dialogue(p, n, "talk", words("ManiasHouse", "ManiaText_IfHeComesBack"));
				else if (d.party.size() >= 6) Game.dialogue(p, n, "talk", words("ManiasHouse", "ManiaText_PartyFull"));
				else if (d.statics.add("shuckie_lent")) {
					Mon m = new Mon(com.insidethecube.retromon.engine.Species.get("shuckle"), 15, RNG);
					m.nickname = "SHUCKIE";
					d.add(m);
					d.statics.add("shuckie_day:" + day(p));
					d.seen.add("shuckle");
					d.caught.add("shuckle");
					Game.sync(p);
					List<String> lines = new ArrayList<>(words("ManiasHouse", "ManiaText_TakeCareOfShuckle"));
					lines.add("{player} received a POKéMON.");
					Game.dialogue(p, n, "talk", Game.fill(p, lines));
				}
				return true;
			}
			case "shuckie_back" -> {
				if (!(answered && c == 0)) {
					Game.dialogue(p, n, "talk", words("ManiasHouse", "ManiaText_SameAsBeingRobbed"));
					return true;
				}
				Mon sh = null;
				for (Mon m : d.party) if (m.species.id().equals("shuckle") && "SHUCKIE".equals(m.nickname)) sh = m;
				if (sh == null) Game.dialogue(p, n, "talk", words("ManiasHouse", "ManiaText_ShuckleNotThere"));
				else if (d.party.size() <= 1) Game.dialogue(p, n, "talk", words("ManiasHouse", "ManiaText_ShuckleIsYourLastMon"));
				else if (sh.friendship >= 150) {
					d.statics.add("shuckie_done");
					Game.dialogue(p, n, "talk", words("ManiasHouse", "ManiaText_ShuckleLikesYou"));
				} else {
					d.party.remove(sh);
					d.statics.add("shuckie_done");
					Game.sync(p);
					Game.dialogue(p, n, "talk", words("ManiasHouse", "ManiaText_ThankYou"));
				}
				return true;
			}
			case "magikarp" -> {
				// The one you show him: measured, and set against his record (Crystal's: 3'6", to start with).
				if (!answered || c < 0 || c >= d.party.size()) {
					Game.dialogue(p, n, "talk", words(KARP, "MagikarpLengthRaterText_Refused"));
					return true;
				}
				Mon m = d.party.get(c);
				if (!m.species.id().equals("magikarp")) {
					Game.dialogue(p, n, "talk", words(KARP, "MagikarpLengthRaterText_NotMagikarp"));
					return true;
				}
				int[] len = magikarpLength(m, (int) (p.getUUID().getLeastSignificantBits() & 0xFFFF));
				int best = 3 * 12 + 6;
				for (String st : d.statics) if (st.startsWith("magikarp_record:")) try { best = Integer.parseInt(st.substring(16)); } catch (NumberFormatException ignored) {}
				List<String> lines = new ArrayList<>(List.of("Let me measure that MAGIKARP.", "...Hm, it measures " + len[0] + "'" + len[1] + "\"."));
				if (len[0] * 12 + len[1] > best) {
					d.statics.removeIf(st -> st.startsWith("magikarp_record:"));
					d.statics.add("magikarp_record:" + (len[0] * 12 + len[1]));
					d.give("elixer", 1);
					Game.sync(p);
					lines.addAll(words(KARP, "MagikarpLengthRaterText_Memento"));
					lines.add("{player} received ELIXER!");
					lines.addAll(words(KARP, "MagikarpLengthRaterText_Bonus"));
				} else lines.addAll(words(KARP, "MagikarpLengthRaterText_TooShort"));
				Game.dialogue(p, n, "talk", Game.fill(p, lines));
				return true;
			}
			case "photo" -> {
				Game.dialogue(p, n, "talk", words("CianwoodPhotoStudio", answered && c == 0 ? "CianwoodPhotoStudioFishingGuruText_Yes" : "CianwoodPhotoStudioFishingGuruText_No"));
				return true;
			}
			case "ugswitch" -> {
				String w = t.getStringOr("switch", "");
				if (answered && c == 0) {
					ugToggle(d, w);
					Game.sync(p);
					gates(p);
				}
				return true;
			}
			default -> {
				return false;
			}
		}
	}

	// ---------- (0.83) TEAM ROCKET's switch room under GOLDENROD: three switches and the EMERGENCY one work eleven
	// shutters, as Crystal's do (its positions: each switch on adds 1, 2 or 3; each position opens some shutters and
	// shuts others, the rest left as they were). The shutters are iron bars across their gaps, for you. ----------
	public static final String SWITCH_ROOM = "goldenrod_underground_switch_room";
	/** Each shutter's gap, in the room's steps: x, z, across, deep. */
	private static final int[][] UG_DOORS = {{16, 6, 2, 2}, {10, 6, 2, 2}, {2, 6, 2, 2}, {2, 10, 2, 2}, {10, 10, 2, 2}, {16, 10, 2, 2}, {12, 8, 1, 2}, {6, 8, 1, 2},
			{12, 12, 1, 2}, {6, 12, 1, 2}, {18, 12, 1, 2}};
	/** Each position's shutters opened, and shut (Crystal's): 0 to 6, and the EMERGENCY switch's. */
	private static final int[][][] UG_POS = {{{}, {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11}}, {{1, 7, 10}, {6, 8, 9, 11}}, {{2, 8, 9}, {5, 7, 10, 11}},
			{{3, 7, 10}, {4, 8, 9, 11}}, {{4, 8, 9}, {3, 7, 10, 11}}, {{5, 7, 10}, {2, 8, 9, 11}}, {{6, 8, 9, 11}, {1, 7, 10}}};
	private static final int[][] UG_EMERGENCY = {{3, 5, 6, 8, 9, 11}, {1, 2, 4, 7, 10}};

	/** A switch on the wall: what's on it, and on or off? */
	public static void ugSwitch(ServerPlayer p, String which) {
		PlayerData d = Game.data(p);
		boolean on = d.statics.contains("ugsw:" + which);
		CompoundTag t = Game.yesNo();
		t.putString("switch", which);
		Game.dialogue(p, null, "ugswitch", List.of("It's labeled " + (which.equals("E") ? "EMERGENCY" : "SWITCH " + which) + ".", on ? "It's ON. Turn it OFF?" : "It's OFF. Turn it ON?"), t);
	}

	private static void ugToggle(PlayerData d, String which) {
		if (which.equals("E")) {
			boolean on = d.statics.contains("ugsw:E");
			for (String k : List.of("1", "2", "3", "E")) if (on) d.statics.remove("ugsw:" + k); else d.statics.add("ugsw:" + k);
			ugApply(d, on ? UG_POS[0] : UG_EMERGENCY);
			return;
		}
		if (!d.statics.remove("ugsw:" + which)) d.statics.add("ugsw:" + which);
		int pos = 0;
		for (int k = 1; k <= 3; k++) if (d.statics.contains("ugsw:" + k)) pos += k;
		ugApply(d, UG_POS[Math.min(6, pos)]);
	}

	private static void ugApply(PlayerData d, int[][] pos) {
		for (int k : pos[0]) d.statics.add("ugdoor:" + k);
		for (int k : pos[1]) d.statics.remove("ugdoor:" + k);
	}

	/** The shutters as they are for you, in the switch room you're in (on coming in, and when a switch is thrown). */
	public static void gates(ServerPlayer p) {
		if (!(p.level() instanceof ServerLevel level) || level.dimension() != Interiors.LEVEL) return;
		Interiors.Room r = Interiors.roomOf(p);
		if (r == null || !r.id().equals(SWITCH_ROOM)) return;
		PlayerData d = Game.data(p);
		for (int i = 0; i < UG_DOORS.length; i++) {
			int[] g = UG_DOORS[i];
			boolean open = d.statics.contains("ugdoor:" + (i + 1));
			int bx0 = (int) Math.floor(g[0] * 1.5), bx1 = (int) Math.ceil((g[0] + g[2]) * 1.5) - 1, bz0 = (int) Math.floor(g[1] * 1.5), bz1 = (int) Math.ceil((g[1] + g[3]) * 1.5) - 1;
			for (int x = bx0; x <= bx1; x++) for (int z = bz0; z <= bz1; z++) for (int y = 0; y <= 1; y++)
				level.setBlock(new BlockPos(r.ox() + x, r.oy() + y, r.oz() + z), open ? Blocks.AIR.defaultBlockState() : Blocks.IRON_BARS.defaultBlockState(), 3);
		}
	}
}
