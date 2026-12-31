package com.insidethecube.retromon.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import com.insidethecube.retromon.engine.Item;
import com.insidethecube.retromon.engine.Mon;
import com.insidethecube.retromon.engine.Species;
import com.insidethecube.retromon.engine.Type;
import com.insidethecube.retromon.engine.Wild;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * (0.90) Two things JOHTO has by the day, which the TOWN MAP has always shown and nothing here did.
 *
 * <p>The BUG-CATCHING CONTEST in the NATIONAL PARK, on a TUESDAY, THURSDAY or SATURDAY (DAY 1 is a MONDAY): ask at the
 * ROUTE 35 gate. You're given 20 PARK BALLs and 500 steps; what's in the grass is the contest's (data/wild.tsv); your best
 * bug is the one that's judged, against three others', for a prize; and you keep whatever you catch. It ends when you come
 * back to the desk, when the balls or the steps run out, or when you leave the park.
 *
 * <p>Swarms: some days a lot of one POK\u00E9MON turn up in one of four places. You're told the first time you're out that day.
 */
public final class Contest {
	private Contest() {}

	static final String DESK = "route_35_national_park_gate_p0", GATE = "route_35_national_park_gate", PARK = "national_park";
	public static final int BALLS = 20, STEPS = 500;
	private static final String[] WEEK = {"MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"};
	private static final Random RNG = new Random();

	private static final class Entry {
		int steps = STEPS, half, away;
		boolean been;
		String best;
		int points = -1;
	}

	private static final Map<UUID, Entry> IN = new HashMap<>();

	/** The day of your adventure, as your screen has it (1 is the first). */
	static long day(ServerPlayer p) {
		long t = p.level().getServer().overworld().getDayTime();
		return Math.max(1, Math.floorDiv(t - Math.max(0, Game.data(p).day0), 24000L) + 1);
	}

	private static int weekday(long day) {
		return (int) Math.floorMod(day - 1, 7L);
	}

	/** (With the clock held, DAY AND NIGHT off in OPTION, a day never comes round: then there's always one on.) */
	private static boolean on(ServerPlayer p) {
		int w = weekday(day(p));
		return w == 1 || w == 3 || w == 5 || Game.clockHeld(p);
	}

	public static boolean in(ServerPlayer p) {
		return IN.containsKey(p.getUUID());
	}

	/** At the desk. True if it's hers (and it's been seen to). */
	static boolean talk(ServerPlayer p, Npc n) {
		if (!n.key().equals(DESK)) return false;
		PlayerData d = Game.data(p);
		Entry e = IN.get(p.getUUID());
		long day = day(p);
		if (e != null) {
			if (e.best == null) Game.dialogue(p, n, "contest_end", List.of("Back already? You haven't caught a bug yet!", "Shall I take you off the list?"), choices("YES", "NO"));
			else Game.dialogue(p, n, "contest_end", List.of("Your best so far is the " + e.best + ", with " + e.points + " points.", "Shall we have it judged?"), choices("YES", "NO"));
			return true;
		}
		if (!on(p)) {
			int w = weekday(day), to = 1;
			while (weekday(day + to) != 1 && weekday(day + to) != 3 && weekday(day + to) != 5) to++;
			Game.dialogue(p, n, "talk", List.of("The BUG-CATCHING CONTEST is on a TUESDAY, a THURSDAY and a SATURDAY.",
					"It's " + WEEK[w] + " today, so the next one's " + (to == 1 ? "tomorrow" : "on " + WEEK[weekday(day + to)]) + "."));
			return true;
		}
		if (d.story.contains("contest:" + day) && !Game.clockHeld(p)) {
			Game.dialogue(p, n, "talk", List.of("You've had your go today! Come again next time, won't you?"));
			return true;
		}
		if (!d.anyHealthy()) {
			Game.dialogue(p, n, "talk", List.of("There's a BUG-CATCHING CONTEST today, but your POK\u00E9MON look worn out.", "See to them first, then come and see me."));
			return true;
		}
		Game.dialogue(p, n, "contest", List.of("There's a BUG-CATCHING CONTEST in the park today! The best bug wins a prize.",
				"You get " + BALLS + " PARK BALLs and " + STEPS + " steps, and you keep whatever you catch.", "Shall I put your name down?"), choices("YES", "NO"));
		return true;
	}

	private static CompoundTag choices(String... of) {
		CompoundTag c = new CompoundTag();
		ListTag l = new ListTag();
		for (String s : of) l.add(StringTag.valueOf(s));
		c.put("choices", l);
		return c;
	}

	static boolean answer(ServerPlayer p, String mode, CompoundTag t, Npc n) {
		boolean yes = t.getBooleanOr("answered", false) ? t.getIntOr("choice", 1) == 0 : t.getBooleanOr("yes", false);
		switch (mode) {
			case "contest" -> {
				if (!yes) {
					Game.dialogue(p, n, "talk", List.of("Another time, then. The benches are lovely at this time of day."));
					return true;
				}
				PlayerData d = Game.data(p);
				d.story.add("contest:" + day(p));
				d.give("park_ball", BALLS);
				IN.put(p.getUUID(), new Entry());
				Game.sync(p);
				hud(p);
				Game.dialogue(p, n, "talk", List.of("You're in! Here are your " + BALLS + " PARK BALLs.", "The way out to the park's behind me. Come back to me when you're happy with what you've got.", "Off you go!"));
			}
			case "contest_end" -> {
				if (yes) judge(p, n);
				else Game.dialogue(p, n, "talk", List.of("Good for you. Back out there!"));
			}
			default -> {
				return false;
			}
		}
		return true;
	}

	/** Another block walked: out in the park every two of them is a step. */
	static void step(ServerPlayer p) {
		Entry e = IN.get(p.getUUID());
		if (e == null || !PARK.equals(Game.data(p).place) || Interiors.in(p) || ++e.half < 2) return;
		e.half = 0;
		e.steps--;
		if (e.steps % 25 == 0 || e.steps <= 10) hud(p);
		if (e.steps <= 0) over(p, "Time's up, everybody!");
	}

	/** Every half second: out of balls, or out of the park. */
	static void tick(ServerPlayer p) {
		swarmNews(p);
		Entry e = IN.get(p.getUUID());
		if (e == null || Interiors.busy(p) || Game.afterBattleStill(p)) return;
		Interiors.Room r = Interiors.roomOf(p);
		boolean park = r == null && PARK.equals(Game.data(p).place), gate = r != null && r.id().equals(GATE);
		e.been |= park;
		if (park && Game.data(p).count("park_ball") <= 0) {
			over(p, "That's your last PARK BALL gone!");
			return;
		}
		// (Off down the road, or out by the other gate: a moment's grace, then that's that.)
		e.away = park || gate ? 0 : e.away + 1;
		if (e.away > (e.been ? 6 : 240)) over(p, "You've left the park, so we'll judge it as it is!");
	}

	/** The whistle: back to the desk, and the judging. */
	private static void over(ServerPlayer p, String why) {
		Interiors.Room gate = Interiors.room(GATE);
		if (gate != null) Interiors.go(p, gate, 20.5, 5.0, 180F, true);
		Entry e = IN.get(p.getUUID());
		if (e != null) {
			List<String> l = new ArrayList<>(List.of("CONTEST STAFF: " + why));
			l.addAll(result(p, e));
			Game.dialogue(p, null, "talk", l);
		}
	}

	private static void judge(ServerPlayer p, Npc n) {
		Entry e = IN.get(p.getUUID());
		if (e == null) return;
		Game.dialogue(p, n, "talk", result(p, e));
	}

	private record Other(String who, String bug, int points) {}

	/** Everybody's best, third place first, and what you've won. The contest's over. */
	private static List<String> result(ServerPlayer p, Entry e) {
		PlayerData d = Game.data(p);
		end(p);
		if (e.best == null) return List.of("Nothing caught today? Never mind! It's a grand day to be out anyway.");
		Wild.Table t = Wild.get("national_park_bug_contest", "contest", "any");
		List<Other> all = new ArrayList<>();
		for (String who : List.of("PICNICKER HATTIE", "YOUNGSTER OSCAR", "GRANDAD WILF")) {
			String bug = t == null ? "CATERPIE" : t.roll(RNG).species.name();
			all.add(new Other(who, bug, 205 + RNG.nextInt(130)));
		}
		Other you = new Other(Game.player(p), e.best, e.points);
		all.add(you);
		all.sort((a, b) -> b.points() - a.points());
		List<String> l = new ArrayList<>();
		l.add("The judging's done! Here's how it came out.");
		for (int i = 2; i >= 0; i--) {
			Other o = all.get(i);
			l.add((i == 2 ? "Third" : i == 1 ? "Second" : "And the winner") + ", with " + o.points() + " points: " + (o == you ? "you" : o.who()) + " and " + (o == you ? "your " : "the ") + o.bug() + "!");
		}
		int at = all.indexOf(you);
		String prize = at == 0 ? "sun_stone" : at == 1 ? "everstone" : at == 2 ? "gold_berry" : "berry";
		d.give(prize, 1);
		Game.sync(p);
		if (at == 3) l.add("You came fourth, with " + e.points + " points. So close!");
		l.add((at == 0 ? "Congratulations! " : "") + "Here's a prize for you: a " + Item.find(prize).name() + ". And your " + e.best + "'s yours to keep.");
		return l;
	}

	/** Off the list, the balls you've left handed back. */
	private static void end(ServerPlayer p) {
		if (IN.remove(p.getUUID()) == null) return;
		PlayerData d = Game.data(p);
		int left = d.count("park_ball");
		if (left > 0) d.give("park_ball", -left);
		Game.sync(p);
		CompoundTag t = new CompoundTag();
		t.putInt("steps", -1);
		Net.send(p, "safari", t);
	}

	static void left(ServerPlayer p) {
		if (in(p)) end(p);
	}

	static void hud(ServerPlayer p) {
		Entry e = IN.get(p.getUUID());
		if (e == null) return;
		CompoundTag t = new CompoundTag();
		t.putInt("steps", Math.max(0, e.steps));
		t.putInt("of", STEPS);
		t.putInt("balls", Game.data(p).count("park_ball"));
		Net.send(p, "safari", t);
	}

	/** You've caught one: if it's a bug, what it's worth, and whether it's your best. A line for after the battle, or null. */
	static String caught(ServerPlayer p, Mon m) {
		Entry e = IN.get(p.getUUID());
		if (e == null) return null;
		if (m.species.type1() != Type.BUG && m.species.type2() != Type.BUG) return "It isn't a bug, so it won't count for the contest.";
		int points = m.maxHp() * 4 + m.attack() + m.defense() + m.speed() + m.spAttack() + m.spDefense() + m.hp / 8 + (m.dvAtk + m.dvDef + m.dvSpe + m.dvSpc) / 2 + (m.held == null ? 0 : 1);
		if (points <= e.points) return "That's " + points + " points. Your " + e.best + " is still your best, with " + e.points + ".";
		e.points = points;
		e.best = m.species.name();
		return "That's " + points + " points: your best so far!";
	}

	/** What's in the grass: the contest's while it's on, a swarm's (half of them) where there's one, or the usual. */
	static Wild.Table grass(ServerPlayer p, Wild.Table usual) {
		String place = Game.data(p).place;
		if (in(p) && PARK.equals(place)) {
			Wild.Table t = Wild.get("national_park_bug_contest", "contest", "any");
			if (t != null) return t;
		}
		if (place != null && place.equals(swarm(p)) && RNG.nextBoolean()) {
			Wild.Table t = Wild.get(place, "swarm", "any");
			if (t != null) return t;
		}
		return usual;
	}

	// ---------- swarms ----------

	/** Where, what, and how it's put. */
	private static final String[][] SWARMS = {{"route_35", "yanma", "on ROUTE 35"}, {"route_38", "snubbull", "on ROUTE 38"},
			{"dark_cave_violet_entrance", "dunsparce", "in DARK CAVE, by VIOLET CITY"}, {"mount_mortar_1f_outside", "marill", "at MT. MORTAR"}};
	/** The day each player was last told. */
	private static final Map<UUID, Long> TOLD = new HashMap<>();

	private static String[] swarmOf(ServerPlayer p) {
		if (!Game.data(p).story.contains("j:fresh")) return null;
		Random r = new Random(day(p) * 7919L + 31);
		r.nextInt();
		return r.nextInt(100) < 45 ? SWARMS[r.nextInt(SWARMS.length)] : null;
	}

	/** The place there's a swarm today, or null. */
	static String swarm(ServerPlayer p) {
		String[] s = swarmOf(p);
		return s == null ? null : s[0];
	}

	/** The first time you're out on a day with a swarm: a word about it. */
	private static void swarmNews(ServerPlayer p) {
		if (Interiors.in(p) || p.level() != p.level().getServer().overworld() || Battles.in(p) || Tale.playing(p)) return;
		long day = day(p);
		if (TOLD.getOrDefault(p.getUUID(), -1L) == day) return;
		TOLD.put(p.getUUID(), day);
		String[] s = swarmOf(p);
		if (s == null) return;
		CompoundTag t = new CompoundTag();
		t.putString("text", "Lots of " + Species.get(s[1]).name() + " " + s[2] + " today!");
		Net.send(p, "swarm", t);
	}
}
