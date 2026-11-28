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

	/** A gift, once: what they say before it, the item, and what they say then and every time after. */
	private record Gift(List<String> before, String item, List<String> after) {
	}

	private static final Map<String, Gift> GIFTS = Map.of(
			"route28_steel_wing_house_celebrity", new Gift(List.of("Oh, dear. You've found me.", "Please don't tell anyone about me.",
					"I'll give you this for keeping my secret. Please?"), "tm_steel_wing",
					List.of("It's tough being a top celebrity.", "Everywhere I go, people chase me.", "I just want to be left alone...")),
			"route30_berry_house_pokefan_m", new Gift(List.of("You know, POKéMON eat BERRIES.", "Well, my POKéMON got healthier by eating a BERRY.",
					"Here. I'll share one with you!"), "berry", List.of("Check trees for BERRIES. They just drop right off.")),
			"mr_pokemons_house_mr_pokemon", new Gift(List.of("Hello, hello! You must be {player}.", "PROF. ELM said that you would visit.",
					"This is what I want PROF. ELM to examine."), "mystery_egg",
					List.of("I know a couple who run a POKéMON DAY-CARE. They gave me that EGG.",
							"I was intrigued, so I sent mail to PROF. ELM.", "For POKéMON evolution, PROF. ELM is the authority.", "I'm depending on you!")));

	/** The trades: what each trader wants for theirs (Crystal's), and the name it comes with. */
	public static final Map<String, String> WANTS = Map.of("onix_trade", "bellsprout");
	public static final Map<String, String> NICKS = Map.of("onix_trade", "ROCKY");
	private static final Map<String, String[]> TRADERS = Map.of("violet_kyles_house_kyle",
			new String[] {"onix_trade", "I collect POKéMON. Do you have a BELLSPROUT? Want to trade it for my ONIX?",
					"How is that ROCKY I traded you doing? Your BELLSPROUT's so cute!"});

	/** True if it was one of theirs (and it's been seen to). */
	public static boolean talk(ServerPlayer p, Npc n, PlayerData d) {
		String key = n.key();
		Gift g = GIFTS.get(key);
		if (g != null) {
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
			default -> {
				return false;
			}
		}
	}
}
