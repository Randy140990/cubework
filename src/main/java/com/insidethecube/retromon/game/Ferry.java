package com.insidethecube.retromon.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * (0.90, John's 31 Dec 20:04) The ships: "being able to get on the SS Aquas and the SS Ant, right now non-existent.
 * What we will do is when you get to those points, it will be a case of being able to get the ship and then, you know,
 * traverse to where you need to go to."
 *
 * <p>A SAILOR at each harbour says where she's bound. Say where, and the screen fades; you see the ship herself (John's
 * own S.S. ANNE at VERMILION, his S.S. AQUA off OLIVINE), the camera going along her side as she gets under way and her
 * horn sounds; then the crossing, drawn on the TOWN MAP; then you're on board, in her lounge at sea (the room
 * ferry_lounge, tools/interior/rooms96.js), to look about, rest in a bunk or battle a passenger. The STEWARD, or the way
 * out, takes you ashore as soon as you like: the rest of the crossing, the ship coming in, and you're on the other side.
 *
 * <p>KANTO's calls are VERMILION and CINNABAR (once you've got there yourself), as soon as the S.S. ANNE's party is
 * over; JOHTO's, OLIVINE and CIANWOOD (once you've been), are for the CHAMPION, as the way by ROUTE 26 is.
 */
public final class Ferry {
	private Ferry() {}

	/**
	 * A harbour: its name, its town's place, its SAILOR's key, where you're put ashore and the way you face (where it is
	 * on the map too); and the ship lying there (null: she anchors out of sight).
	 */
	record Port(String id, String name, String place, String sailor, int x, int z, float yaw, Ship ship) {}

	/**
	 * A ship of John's and how she's looked at: the camera's run along her as she goes (from, to: x, y, z) and as she comes
	 * in, which way it looks, her funnel (for its smoke), and where on her deck you're kept, unseen, meanwhile (x, z).
	 * The S.S. ANNE lies bow to the west, seen from the south; the S.S. AQUA bow to the pier, seen from the east, so she
	 * backs away from it as she goes and comes up to it as she comes in.
	 */
	record Ship(String name, double[] out0, double[] out1, double[] in0, double[] in1, float yaw, double[] funnel, int[] keep) {}

	/** How far back the camera is from her, and how steeply it looks down. */
	private static final double BACK = 100, PITCH = 33;
	private static final Ship ANNE = new Ship("S.S. ANNE", new double[] {-416, 44, 636}, new double[] {-336, 45, 636}, new double[] {-420, 44, 636},
			new double[] {-364, 45, 636}, 180F, new double[] {-349, 68, 637}, new int[] {-380, 637});
	private static final Ship AQUA = new Ship("S.S. AQUA", new double[] {-2284, 34, 762}, new double[] {-2284, 33, 690}, new double[] {-2284, 33, 690},
			new double[] {-2284, 34, 752}, 90F, new double[] {-2284, 56, 763}, new int[] {-2284, 728});

	static final List<Port> PORTS = List.of(new Port("vermilion", "VERMILION CITY", "vermilion_city", "vermilion_city_p2", -352, 605, 180F, ANNE),
			new Port("cinnabar", "CINNABAR ISLAND", "cinnabar_island", "ferry_cinnabar", -763, 919, 90F, null),
			new Port("olivine", "OLIVINE CITY", "olivine_city", "ferry_olivine", -2277, 614, 180F, AQUA),
			new Port("cianwood", "CIANWOOD CITY", "cianwood_city", "ferry_cianwood", -2503, 765, 90F, null));

	/** The lounge, and the mark in your save that says which crossing you're on ("ferry:from:to"). */
	public static final String LOUNGE = "ferry_lounge", MARK = "ferry:";
	/** Ticks: the look at the ship; half the crossing on the map; how long till the STEWARD calls you. */
	private static final int SHOT = 120, MAP = 84, CALL = 1400;

	private enum Phase { WAIT, SHOT_OUT, MAP_OUT, ABOARD, MAP_IN, SHOT_IN }

	private static final class Trip {
		final Port from, to;
		Phase phase = Phase.WAIT;
		int t;
		boolean called;
		/** This part of the crossing's been seen to its end on your screen (it waits for the place to come in first). */
		boolean seen;
		Trip(Port from, Port to) {
			this.from = from;
			this.to = to;
		}
	}

	private static final Map<UUID, Trip> TRIPS = new HashMap<>();

	private static Port port(String id) {
		for (Port o : PORTS) if (o.id().equals(id)) return o;
		return null;
	}

	/** Your screen's shown this part of the crossing to its end: on with the next. */
	public static void seen(ServerPlayer p) {
		Trip t = TRIPS.get(p.getUUID());
		if (t != null) t.seen = true;
	}

	/** Seen to its end (or, should your screen never say so, four times as long as it takes). */
	private static boolean over(Trip t, int length) {
		return t.seen || t.t >= length * 4;
	}

	/** Whether the crossing has the screen (you're not walking about, and nobody walks with you). */
	public static boolean scene(ServerPlayer p) {
		Trip t = TRIPS.get(p.getUUID());
		return t != null && t.phase != Phase.ABOARD;
	}

	// ---------- asking ----------

	/** Whether the S.S. ANNE's party is over (HM01 in hand), so she's a ferry. */
	private static boolean running(PlayerData d) {
		return d.statics.contains("ss_anne_sailed") || d.story.contains("champion");
	}

	/** Where she'll take you from here, today. */
	private static List<Port> calls(ServerPlayer p, Port from) {
		PlayerData d = Game.data(p);
		List<Port> out = new ArrayList<>();
		if (!running(d)) return out;
		boolean champion = d.story.contains("champion"), johto = from.place().equals("olivine_city") || from.place().equals("cianwood_city");
		for (Port o : PORTS) {
			if (o == from) continue;
			boolean there = o.place().equals("olivine_city") || o.place().equals("cianwood_city");
			// (Over the sea between the regions, and round JOHTO: the CHAMPION's. The two islands once you've been.)
			if ((there || johto) && !champion && !d.visited.contains(o.place())) continue;
			if ((o.id().equals("cinnabar") || o.id().equals("cianwood")) && !d.visited.contains(o.place())) continue;
			out.add(o);
		}
		return out;
	}

	/** Talking to a harbour's SAILOR. True if he's one of ours (and it's been seen to). */
	public static boolean talk(ServerPlayer p, Npc n) {
		if (n.key().equals("ferry_steward")) {
			ashoreAsk(p, n);
			return true;
		}
		for (Port o : PORTS) if (o.sailor().equals(n.key())) {
			ask(p, n, o);
			return true;
		}
		return false;
	}

	/** At VERMILION's gangway, once the ANNE's a ferry: the SAILOR's question, wherever he's got to. */
	public static void gangway(ServerPlayer p) {
		ask(p, null, PORTS.get(0));
	}

	private static void ask(ServerPlayer p, Npc n, Port from) {
		PlayerData d = Game.data(p);
		String ship = from.ship() == null ? "ferry" : from.ship().name();
		if (!running(d)) {
			// (The ANNE's still giving her party: up the gangway with a ticket.)
			if (from.id().equals("vermilion")) say(p, n, d.count("s_s_ticket") > 0
					? List.of("That's a proper S.S. TICKET you have there.", "Straight up the gangway. The party's on all decks!")
					: List.of("The S.S. ANNE's giving a party on board. You'll want an S.S. TICKET for that."));
			else say(p, n, List.of("The ferry's not running this way yet."));
			return;
		}
		List<Port> calls = calls(p, from);
		if (calls.isEmpty()) {
			say(p, n, List.of("The " + ship + " runs to CINNABAR ISLAND and over the sea to JOHTO.",
					"CINNABAR's for those who've found it once on their own. JOHTO's for the LEAGUE's CHAMPION. Come back when one of those is you!"));
			return;
		}
		CompoundTag t = Game.whoTag("SAILOR");
		ListTag ch = new ListTag(), ids = new ListTag();
		for (Port o : calls) {
			ch.add(StringTag.valueOf(o.name()));
			ids.add(StringTag.valueOf(o.id()));
		}
		ch.add(StringTag.valueOf("STAY HERE"));
		ids.add(StringTag.valueOf(""));
		t.put("choices", ch);
		t.put("ports", ids);
		t.putString("from", from.id());
		List<String> lines = switch (from.id()) {
			case "olivine" -> List.of("The S.S. AQUA lies out there, too deep in the water for this little pier. A launch takes you over.", "Where are you bound?");
			case "vermilion" -> List.of("The S.S. ANNE's party is over, so she's back at work as a ferry.", "Where are you bound?");
			default -> List.of("The ferry's lying off the shore. A launch takes you out to her.", "Where are you bound?");
		};
		Game.dialogue(p, n, "ferry_ask", lines, t);
	}

	private static void say(ServerPlayer p, Npc n, List<String> lines) {
		Game.dialogue(p, n, "talk", lines, Game.whoTag("SAILOR"));
	}

	/** In the lounge: the STEWARD, or the way out. */
	private static void ashoreAsk(ServerPlayer p, Npc n) {
		Trip t = trip(p);
		if (t == null) return;
		CompoundTag c = Game.yesNo();
		c.putString("who", "STEWARD");
		Game.dialogue(p, n, "ferry_ashore", List.of(t.called ? "We're alongside at " + t.to.name() + "." : "We've made good time. That's " + t.to.name() + " ahead.",
				"Shall I see you ashore?"), c);
	}

	/** Answers to the questions above. True if it was one of them. */
	public static boolean answer(ServerPlayer p, String mode, CompoundTag t, Npc n) {
		boolean answered = t.getBooleanOr("answered", false);
		int c = t.getIntOr("choice", -1);
		switch (mode) {
			case "ferry_ask" -> {
				ListTag ids = t.getListOrEmpty("ports");
				Port from = port(t.getStringOr("from", "")), to = !answered || c < 0 || c >= ids.size() ? null : port(ids.get(c).asString().orElse(""));
				if (from == null || to == null || !calls(p, from).contains(to)) {
					say(p, n, List.of("Right you are. She sails all day, every day."));
					return true;
				}
				CompoundTag go = Game.whoTag("SAILOR");
				go.putString("from", from.id());
				go.putString("to", to.id());
				Game.dialogue(p, n, "ferry_go", List.of(to.name() + " it is. All aboard!"), go);
				return true;
			}
			case "ferry_go" -> {
				Port from = port(t.getStringOr("from", "")), to = port(t.getStringOr("to", ""));
				if (from != null && to != null && !TRIPS.containsKey(p.getUUID())) sail(p, from, to);
				return true;
			}
			case "ferry_ashore" -> {
				if (answered ? c == 0 : t.getBooleanOr("yes", false)) land(p);
				else Game.dialogue(p, n, "talk", List.of("Take all the time you like."), Game.whoTag("STEWARD"));
				return true;
			}
			case "ferry_rest" -> {
				if (answered ? c == 0 : t.getBooleanOr("yes", false)) {
					PlayerData d = Game.data(p);
					d.healAll();
					Game.sync(p);
					sound(p, "heal");
					Game.message(p, List.of("The ship rocked you off to sleep...", "Your POKéMON are fully rested!"));
				}
				return true;
			}
			default -> {
				return false;
			}
		}
	}

	/** Something in the lounge used: a bunk. */
	public static boolean roomUse(ServerPlayer p, String use) {
		if (!use.equals("ferry_bunk")) return false;
		Game.dialogue(p, null, "ferry_rest", List.of("A bunk, freshly made. Rest a while?"), Game.yesNo());
		return true;
	}

	/** Walked out by the lounge's doorway: asked whether you'd go ashore. */
	public static void wayOut(ServerPlayer p) {
		Npc st = null;
		for (Npc n : p.level().getEntitiesOfClass(Npc.class, p.getBoundingBox().inflate(24), n -> n.key().equals("ferry_steward"))) st = n;
		ashoreAsk(p, st);
	}

	private static void sound(ServerPlayer p, String s) {
		CompoundTag t = new CompoundTag();
		t.putString("sound", s);
		Net.send(p, "sound", t);
	}

	// ---------- the crossing ----------

	/** The crossing you're on: kept, or (a game saved on board and loaded) picked up again from its mark. */
	private static Trip trip(ServerPlayer p) {
		Trip t = TRIPS.get(p.getUUID());
		if (t != null) return t;
		Interiors.Room r = Interiors.roomOf(p);
		if (r == null || !r.id().equals(LOUNGE)) return null;
		Port from = null, to = null;
		for (String s : Game.data(p).story) if (s.startsWith(MARK)) {
			String[] a = s.split(":");
			if (a.length == 3) {
				from = port(a[1]);
				to = port(a[2]);
			}
		}
		t = new Trip(from == null ? PORTS.get(0) : from, to == null ? PORTS.get(0) : to);
		t.phase = Phase.ABOARD;
		TRIPS.put(p.getUUID(), t);
		return t;
	}

	private static void mark(ServerPlayer p, Trip t) {
		PlayerData d = Game.data(p);
		d.story.removeIf(s -> s.startsWith(MARK));
		if (t != null) d.story.add(MARK + t.from.id() + ":" + t.to.id());
	}

	private static void sail(ServerPlayer p, Port from, Port to) {
		Trip t = new Trip(from, to);
		TRIPS.put(p.getUUID(), t);
		mark(p, t);
		if (from.ship() == null) board(p, t);
		else Interiors.fadeThen(p, () -> look(p, t, from, Phase.SHOT_OUT));
	}

	/** The ship at a harbour, the camera going along her as she goes (or comes in). */
	private static void look(ServerPlayer p, Trip t, Port at, Phase phase) {
		ServerLevel world = p.level().getServer().overworld();
		if (p.level() != world) Game.leavingLevel(p);
		p.setInvisible(true);
		Ship s = at.ship();
		int kx = s.keep()[0], kz = s.keep()[1];
		world.getChunk(kx >> 4, kz >> 4);
		int y = world.getHeight(Heightmap.Types.MOTION_BLOCKING, kx, kz);
		p.teleportTo(world, kx + 0.5, y, kz + 0.5, java.util.Set.of(), 180F, 30F, true);
		p.setDeltaMovement(Vec3.ZERO);
		boolean out = phase == Phase.SHOT_OUT;
		double[] a = out ? s.out0() : s.in0(), b = out ? s.out1() : s.in1();
		CompoundTag c = new CompoundTag();
		c.putString("kind", "shot");
		c.putDouble("ax", a[0]);
		c.putDouble("ay", a[1]);
		c.putDouble("az", a[2]);
		c.putDouble("bx", b[0]);
		c.putDouble("by", b[1]);
		c.putDouble("bz", b[2]);
		c.putDouble("back", BACK);
		c.putDouble("pitch", PITCH);
		c.putFloat("yaw", s.yaw());
		c.putBoolean("in", !out);
		c.putDouble("fx", s.funnel()[0]);
		c.putDouble("fy", s.funnel()[1]);
		c.putDouble("fz", s.funnel()[2]);
		c.putInt("ticks", SHOT);
		c.putString("name", s.name());
		Net.send(p, "voyage", c);
		sound(p, "ship_horn");
		t.phase = phase;
		t.t = 0;
		t.seen = false;
	}

	/** Aboard: into the lounge under the map, with the first half of the crossing drawn over it. */
	private static void board(ServerPlayer p, Trip t) {
		t.phase = Phase.WAIT;
		Interiors.fadeThen(p, () -> {
			Interiors.Room r = Interiors.room(LOUNGE);
			if (r == null) {
				// (No lounge in this copy: straight over.)
				ashore(p, t);
				return;
			}
			map(p, t, 0);
			Interiors.go(p, r, 10.0, 11.6, 180F, false);
			p.setInvisible(false);
			t.phase = Phase.MAP_OUT;
			t.t = 0;
			t.seen = false;
		});
	}

	/** The crossing on the TOWN MAP: its first half (0) or its second (1). */
	private static void map(ServerPlayer p, Trip t, int half) {
		CompoundTag c = new CompoundTag();
		c.putString("kind", "map");
		c.putString("from", t.from.name());
		c.putString("to", t.to.name());
		c.putInt("x0", t.from.x());
		c.putInt("z0", t.from.z());
		c.putInt("x1", t.to.x());
		c.putInt("z1", t.to.z());
		c.putInt("half", half);
		c.putInt("ticks", MAP);
		Net.send(p, "voyage", c);
	}

	private static void off(ServerPlayer p, boolean ashore) {
		CompoundTag c = new CompoundTag();
		c.putString("kind", "off");
		c.putBoolean("ashore", ashore);
		Net.send(p, "voyage", c);
	}

	/** YES to the STEWARD: the rest of the crossing, then ashore. */
	private static void land(ServerPlayer p) {
		Trip t = trip(p);
		if (t == null || t.phase != Phase.ABOARD) return;
		map(p, t, 1);
		sound(p, "ship_horn");
		t.phase = Phase.MAP_IN;
		t.t = 0;
		t.seen = false;
	}

	/** Off her and onto the quay, the SAILOR there to see you off. */
	private static void ashore(ServerPlayer p, Trip t) {
		TRIPS.remove(p.getUUID());
		mark(p, null);
		off(p, true);
		ServerLevel world = p.level().getServer().overworld();
		Port to = t.to;
		world.getChunk(to.x() >> 4, to.z() >> 4);
		BlockPos at = Game.spot(world, to.x(), to.z(), 3);
		if (at == null) at = Game.standable(world, to.x(), to.z(), 40);
		if (p.level() != world) Game.leavingLevel(p);
		p.teleportTo(world, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, java.util.Set.of(), to.yaw(), 30F, true);
		p.setDeltaMovement(Vec3.ZERO);
		p.setInvisible(false);
		PlayerData d = Game.data(p);
		d.place = "";
		Game.roomLeft(p);
		Game.enter(p, to.place());
		Game.sync(p);
		say(p, null, List.of(to.name() + "! Mind the step, and thank you for sailing with us."));
	}

	/** Every tick: true while the crossing has the screen. */
	public static boolean tick(ServerPlayer p) {
		UUID id = p.getUUID();
		Interiors.Room r = Interiors.roomOf(p);
		boolean lounge = r != null && r.id().equals(LOUNGE);
		Trip t = lounge ? trip(p) : TRIPS.get(id);
		if (t == null) {
			// (Taken off her some other way, FAST TRAVEL say, or a black-out: the crossing's forgotten.)
			if (p.level().getServer().getTickCount() % 40 == 0 && !lounge) {
				PlayerData d = Game.data(p);
				if (d.story.stream().anyMatch(s -> s.startsWith(MARK))) mark(p, null);
			}
			return false;
		}
		if (t.phase == Phase.ABOARD) {
			if (!lounge) {
				if (!Interiors.busy(p) && !Battles.in(p)) {
					TRIPS.remove(id);
					mark(p, null);
				}
				return false;
			}
			if (!t.called && ++t.t >= CALL && !Game.engaged(p)) {
				t.called = true;
				sound(p, "ship_horn");
				Game.dialogue(p, null, "talk", List.of("We are now alongside at " + t.to.name() + ".", "Passengers going ashore, please see the STEWARD by the doors."),
						Game.whoTag("SPEAKER"));
			}
			return false;
		}
		// The bars of a cutscene, your keys not moving you.
		if (p.level().getServer().getTickCount() % 5 == 0) {
			CompoundTag hold = new CompoundTag();
			hold.putInt("ticks", 12);
			Net.send(p, "hold", hold);
		}
		if (Interiors.busy(p)) return true;
		t.t++;
		switch (t.phase) {
			case SHOT_OUT -> {
				p.setDeltaMovement(Vec3.ZERO);
				if (over(t, SHOT)) board(p, t);
			}
			case MAP_OUT -> {
				if (over(t, MAP)) {
					off(p, false);
					t.phase = Phase.ABOARD;
					t.t = 0;
					Game.dialogue(p, null, "talk", List.of("Welcome aboard! We're under way for " + t.to.name() + ".",
							"The bunks are made up, and there's always someone about for a battle.", "Come and see me whenever you'd like to go ashore."), Game.whoTag("STEWARD"));
				}
			}
			case MAP_IN -> {
				if (over(t, MAP)) {
					if (t.to.ship() == null) {
						t.phase = Phase.WAIT;
						Interiors.fadeThen(p, () -> ashore(p, t));
					} else {
						t.phase = Phase.WAIT;
						Interiors.fadeThen(p, () -> look(p, t, t.to, Phase.SHOT_IN));
					}
				}
			}
			case SHOT_IN -> {
				p.setDeltaMovement(Vec3.ZERO);
				if (over(t, SHOT)) {
					t.phase = Phase.WAIT;
					Interiors.fadeThen(p, () -> ashore(p, t));
				}
			}
			default -> {
			}
		}
		return true;
	}

	/** Gone mid-crossing (left the game): seen again, and put ashore if you were out by the ship. */
	public static void left(ServerPlayer p) {
		Trip t = TRIPS.remove(p.getUUID());
		if (t == null) return;
		p.setInvisible(false);
		if (t.phase == Phase.ABOARD || Interiors.in(p)) return;
		mark(p, null);
		ServerLevel world = p.level().getServer().overworld();
		Port at = t.phase == Phase.SHOT_IN ? t.to : t.from;
		if (p.level() != world) return;
		BlockPos b = Game.spot(world, at.x(), at.z(), 3);
		if (b != null) p.teleportTo(b.getX() + 0.5, b.getY(), b.getZ() + 0.5);
	}
}
