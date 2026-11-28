package com.insidethecube.retromon.game;

import com.insidethecube.retromon.engine.Item;
import com.insidethecube.retromon.engine.Mon;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * (0.80, John's 28 Nov 17:24: "do all the interiors") What Johto's people in its building interiors do beyond talking
 * (tools/interior/rooms80.js, from Crystal's maps): their gifts (a TM, a BERRY, MR. POKéMON's MYSTERY EGG), once; the
 * ROUTE 26 house's woman who heals your team; ROUTE 27's woman who gives TM37 to a trainer whose POKéMON trusts them;
 * the trades (KYLE's ONIX for a BELLSPROUT). Each by its person's key; their words are HeartGold's where it has them,
 * else Crystal's.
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
	public static final Map<String, String> WANTS = Map.of("onix_trade", "bellsprout", "machop_trade", "drowzee");
	public static final Map<String, String> NICKS = Map.of("onix_trade", "ROCKY", "machop_trade", "MUSCLE");
	private static final Map<String, String[]> TRADERS = Map.of("violet_kyles_house_kyle",
			new String[] {"onix_trade", "I collect POKéMON. Do you have a BELLSPROUT? Want to trade it for my ONIX?",
					"How is that ROCKY I traded you doing? Your BELLSPROUT's so cute!"},
			"goldenrod_dept_store_5f_mike", new String[] {"machop_trade", "I collect POKéMON. Do you have a DROWZEE? Want to trade it for my MACHOP?",
					"Hi, how's my old MACHOP doing?"});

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
			default -> {
				return false;
			}
		}
	}
}
