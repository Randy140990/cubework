package com.insidethecube.retromon.engine;

import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * (0.90) What a Pokémon's holding, and what it does in a battle, to Gold and Silver's rules: LEFTOVERS and the berries,
 * the things that make a type's moves a little stronger, QUICK CLAW, FOCUS BAND, KING'S ROCK, SCOPE LENS, BRIGHTPOWDER
 * and the ones only one Pokémon can use. (EXP.SHARE, LUCKY EGG, AMULET COIN and SMOKE BALL are in Battle; EVERSTONE in
 * Mon; CLEANSE TAG out in the grass, in Game.)
 */
public final class Held {
	private Held() {}

	private static final Map<String, Type> BOOSTS = Map.ofEntries(Map.entry("charcoal", Type.FIRE), Map.entry("mystic_water", Type.WATER), Map.entry("miracle_seed", Type.GRASS),
			Map.entry("magnet", Type.ELECTRIC), Map.entry("nevermeltice", Type.ICE), Map.entry("blackbelt_i", Type.FIGHTING), Map.entry("poison_barb", Type.POISON),
			Map.entry("soft_sand", Type.GROUND), Map.entry("sharp_beak", Type.FLYING), Map.entry("twistedspoon", Type.PSYCHIC), Map.entry("silverpowder", Type.BUG),
			Map.entry("hard_stone", Type.ROCK), Map.entry("spell_tag", Type.GHOST), Map.entry("dragon_fang", Type.DRAGON), Map.entry("blackglasses", Type.DARK),
			Map.entry("metal_coat", Type.STEEL), Map.entry("pink_bow", Type.NORMAL), Map.entry("polkadot_bow", Type.NORMAL));

	/** What wild ones may be holding: species, the usual thing, the rare thing (data/held.tsv). */
	private static final Map<String, String[]> WILD = new java.util.HashMap<>();
	static {
		for (String[] r : Species.table("held.tsv")) WILD.put(r[0], new String[] {r[1], r.length > 2 ? r[2] : "-"});
	}

	/** What a wild one's holding, or null: about one in four the usual thing, one in fifty the rare one. */
	public static String wild(String species, Random rng) {
		String[] w = WILD.get(species);
		if (w == null) return null;
		int r = rng.nextInt(100);
		String h = r < 2 ? w[1] : r < 25 ? w[0] : "-";
		return Item.find(h) == null ? null : h;
	}

	/** The type whose moves it makes a tenth stronger, or null. */
	public static Type boosts(String held) {
		return held == null ? null : BOOSTS.get(held);
	}

	/** Letters aren't stolen. */
	static boolean mail(String held) {
		return held.endsWith("mail");
	}

	/** How many more steps likely it makes a critical hit. */
	static int crit(Mon m) {
		if (m.held == null) return 0;
		return switch (m.held) {
			case "scope_lens" -> 1;
			case "lucky_punch" -> m.species.id().equals("chansey") ? 2 : 0;
			case "stick" -> m.species.id().equals("farfetchd") || m.species.id().equals("farfetch_d") ? 2 : 0;
			default -> 0;
		};
	}

	/** Times its strength: PIKACHU's LIGHT BALL (its special moves), CUBONE's and MAROWAK's THICK CLUB (the rest). */
	static int attack(Mon m, boolean special) {
		if (m.held == null) return 1;
		String s = m.species.id();
		if (special && m.held.equals("light_ball") && s.equals("pikachu")) return 2;
		if (!special && m.held.equals("thick_club") && (s.equals("cubone") || s.equals("marowak"))) return 2;
		return 1;
	}

	/** Halves of its defence: DITTO's METAL POWDER, three of them; everyone else, two. */
	static int defense(Mon m) {
		return m.holds("metal_powder") && m.species.id().equals("ditto") ? 3 : 2;
	}

	/** FOCUS BAND: about one time in nine, it's still standing. */
	static boolean hangsOn(Mon m, Random rng) {
		return m.hp > 1 && m.holds("focus_band") && rng.nextInt(256) < 30;
	}

	private static String used(Battle b, int s) {
		Mon m = b.at(s);
		String n = m.item() == null ? "ITEM" : m.item().name();
		m.held = null;
		return n;
	}

	/** Coming out: a BERSERK GENE goes off. */
	static void entered(Battle b, int s, List<Event> out) {
		Mon m = b.at(s);
		if (!m.holds("berserk_gene")) return;
		out.add(Event.text(b.called(s) + " used its " + used(b, s) + "!"));
		b.raise(s, Battle.ATK, 2, out);
		b.daze(s, out);
	}

	/** Taken ill or confused: the berry for it, if it has it. */
	static void cure(Battle b, int s, List<Event> out) {
		Mon m = b.at(s);
		Item it = m.item();
		if (it == null || !it.id().endsWith("berry") || m.fainted()) return;
		Mon.Status c = it.cures();
		boolean sick = c != null && m.status != Mon.Status.NONE && (c == Mon.Status.NONE || c == m.status), dazed = it.curesConfusion() && b.confused(s);
		if (!sick && !dazed) return;
		String n = used(b, s);
		if (sick) {
			m.status = Mon.Status.NONE;
			m.sleepTurns = 0;
			out.add(Event.of(Event.Kind.STATUS, s));
		}
		if (dazed) b.clearHead(s);
		out.add(Event.text(b.called(s) + " ate its " + n + ", and it's better!"));
	}

	/** At the end of a turn: LEFTOVERS, a berry when it's down to half, and MYSTERYBERRY for a move with no PP left. */
	static void endOfTurn(Battle b, int s, List<Event> out) {
		Mon m = b.at(s);
		if (m.held == null) return;
		cure(b, s, out);
		if (m.held == null) return;
		int max = m.maxHp();
		switch (m.held) {
			case "leftovers" -> {
				if (m.hp >= max) return;
				b.mend(s, Math.max(1, max / 16), out);
				out.add(Event.text(b.called(s) + " had some of its LEFTOVERS."));
			}
			case "berry", "gold_berry", "oran_berry", "berry_juice" -> {
				if (m.hp > max / 2) return;
				int by = m.item().heal();
				String n = used(b, s);
				b.mend(s, by, out);
				out.add(Event.text(b.called(s) + " had its " + n + "!"));
			}
			case "mysteryberry" -> {
				Mon f = b.formOf(s);
				for (int i = 0; i < f.moves.size(); i++) {
					if (f.pp.get(i) > 0) continue;
					String n = used(b, s), mv = Move.get(f.moves.get(i)).name();
					f.pp.set(i, 5);
					if (f != m && i < m.moves.size() && m.moves.get(i).equals(f.moves.get(i))) m.pp.set(i, 5);
					out.add(Event.text(b.called(s) + " ate its " + n + ". " + mv + " has 5 PP again!"));
					return;
				}
			}
			default -> {
			}
		}
	}

	/** Whether there's any use in giving this to a Pokémon to hold (not a key item, a machine or a letter). */
	public static boolean holdable(Item it) {
		return it != null && !it.keyItem() && !it.teaches() && !mail(it.id());
	}

	/** In a few words, what it does for whoever holds it, or null when it does nothing held. */
	public static String about(Item it) {
		if (it == null) return null;
		Type t = boosts(it.id());
		if (t != null) return t.label.toUpperCase(java.util.Locale.ROOT) + " moves a tenth stronger.";
		return switch (it.id()) {
			case "leftovers" -> "A little HP back each turn.";
			case "berry", "oran_berry", "berry_juice", "gold_berry" -> it.heal() + " HP back when it's down to half.";
			case "psncureberry", "przcureberry", "burnt_berry", "ice_berry", "mint_berry", "miracleberry", "bitter_berry", "persim_berry" -> "Eaten when it's needed, to get better.";
			case "mysteryberry" -> "5 PP back for a move that's run out.";
			case "quick_claw" -> "Now and then, it goes first.";
			case "focus_band" -> "Now and then, it hangs on with 1 HP.";
			case "kings_rock" -> "Its hits may make the other flinch.";
			case "scope_lens" -> "More critical hits.";
			case "brightpowder" -> "A little harder to hit.";
			case "exp_share" -> "Half the EXP. Points, without fighting.";
			case "lucky_egg" -> "Half as much EXP. again.";
			case "amulet_coin" -> "Twice the prize money, if it fights.";
			case "smoke_ball" -> "You always get away from a wild POK\u00E9MON.";
			case "cleanse_tag" -> "At the front, fewer wild POK\u00E9MON.";
			case "everstone" -> "It won't evolve.";
			case "berserk_gene" -> "ATTACK way up, and a muddled head.";
			case "light_ball" -> "PIKACHU's special moves, twice as strong.";
			case "thick_club" -> "CUBONE's and MAROWAK's ATTACK, doubled.";
			case "lucky_punch" -> "CHANSEY lands far more critical hits.";
			case "stick" -> "FARFETCH'D lands far more critical hits.";
			case "metal_powder" -> "DITTO is half as tough again.";
			default -> null;
		};
	}
}
