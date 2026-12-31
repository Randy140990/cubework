package com.insidethecube.retromon.game;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.insidethecube.retromon.engine.Battle;
import com.insidethecube.retromon.engine.Mon;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The run-through's hands on the server's side (it's never in the mod: src/gametest). */
public final class Backstage {
	private Backstage() {}

	/** The ECHO's battle (MT. SILVER). */
	public static final String ECHO = Tale.ECHO;

	/** One way out of a room to try: from where, holding which way (n, s, e, w), and where it should end up (and at what spot of it). */
	public record Way(String room, int index, String kind, double x, double y, double z, char hold, String to, String door, boolean flight, double tx, double tz, String asks, String needs) {
		public String name() {
			return room + " " + index + " " + kind + (flight ? " stairs" : "") + " to " + (to != null ? to : door != null ? "door " + door : "nowhere named") + (asks == null ? "" : " (asks " + asks + ")") + (needs == null ? "" : " (needs " + needs + ")");
		}
	}

	public static String where(ServerPlayer p) {
		Interiors.Room r = Interiors.roomOf(p);
		return r == null ? "out" : r.id();
	}

	/** Where in its room (or the world) somebody is: x, y, z. */
	public static double[] at(ServerPlayer p) {
		Interiors.Room r = Interiors.roomOf(p);
		return r == null ? new double[] {p.getX(), p.getY(), p.getZ()} : new double[] {p.getX() - r.ox(), p.getY() - r.oy(), p.getZ() - r.oz()};
	}

	/** Standing (or not) somewhere in the room it says it's in, not under it or off its edge. */
	public static String fallen(ServerPlayer p) {
		Interiors.Room r = Interiors.roomOf(p);
		if (r == null) return p.level().dimension() == Interiors.LEVEL ? "in no room" : null;
		double[] a = at(p);
		if (a[1] < -7.5) return "under the floor, y " + Math.round(a[1] * 10) / 10.0;
		if (a[0] < -2 || a[2] < -2 || a[0] > r.w() + 2 || a[2] > r.d() + 2) return "outside the walls at " + Math.round(a[0]) + ", " + Math.round(a[2]);
		return null;
	}

	public static boolean busy(ServerPlayer p) {
		return Interiors.busy(p);
	}

	public static void begin(ServerPlayer p) {
		Game.setAdventure(p, true);
		PlayerData d = Game.data(p);
		d.started = true;
		if (d.name.isEmpty()) d.name = "SAM";
		if (d.party.isEmpty()) {
			Mon m = new Mon(com.insidethecube.retromon.engine.Species.get("charmander"), 60, new java.util.Random(7));
			m.heal();
			d.party.add(m);
		}
		Game.sync(p);
	}

	/** Everything done and nobody left to battle, so nothing's shut and nobody stops you. */
	public static void allDone(ServerPlayer p) {
		List<Stop> all = stops();
		jump(p, all.get(all.size() - 1).n(), false);
		PlayerData d = Game.data(p);
		for (String b : com.insidethecube.retromon.engine.Badges.ALL) d.badges.add(b);
		d.beaten.addAll(Trainers.ALL.keySet());
		for (Stop s : all) for (String g : s.gives()) {
			if (g.startsWith("story:")) d.story.add(g.substring(6));
			if (g.startsWith("static:")) d.statics.add(g.substring(7));
			if (g.startsWith("beat:")) for (String b : g.substring(5).split(",")) d.beaten.add(b);
		}
		for (String i : com.insidethecube.retromon.engine.Item.ALL.keySet()) if (com.insidethecube.retromon.engine.Item.find(i).keyItem()) d.give(i, 1);
		CompoundTag off = new CompoundTag();
		off.putBoolean("battles", false);
		off.putBoolean("seen", false);
		off.putBoolean("follow", false);
		Game.nights(p, off);
		Game.sync(p);
	}

	/** How long before the next way through counts (server ticks): as it is, or what it comes to at this many times the speed. */
	@SuppressWarnings("unchecked")
	public static void cool(ServerPlayer p, int ticks) throws ReflectiveOperationException {
		Field f = Interiors.class.getDeclaredField("COOL");
		f.setAccessible(true);
		Map<UUID, Integer> m = (Map<UUID, Integer>) f.get(null);
		if (ticks <= 0) m.remove(p.getUUID());
		else m.put(p.getUUID(), Math.min(ticks, m.getOrDefault(p.getUUID(), ticks)));
	}

	/** Which of the things a step gives you haven't got. */
	public static List<String> missing(ServerPlayer p, List<String> gives) {
		PlayerData d = Game.data(p);
		List<String> out = new ArrayList<>();
		for (String g : gives) {
			int c = g.indexOf(':');
			String k = c < 0 ? g : g.substring(0, c), v = c < 0 ? "" : g.substring(c + 1);
			boolean ok = switch (k) {
				case "story" -> d.story.contains(v);
				case "static" -> d.statics.contains(v);
				case "badge" -> d.badges.contains(v);
				case "beat" -> d.beaten.containsAll(List.of(v.split(",")));
				case "item" -> d.count(v.split(":")[0]) > 0;
				default -> true;
			};
			if (!ok) out.add(g);
		}
		return out;
	}

	/** Your place, team and the ground you're on, in a line. */
	public static String state(ServerPlayer p) {
		PlayerData d = Game.data(p);
		StringBuilder o = new StringBuilder(where(p));
		double[] a = at(p);
		o.append(" @").append(Math.round(a[0] * 10) / 10.0).append(',').append(Math.round(a[1] * 10) / 10.0).append(',').append(Math.round(a[2] * 10) / 10.0);
		o.append(" team");
		for (Mon m : d.party) o.append(' ').append(m.species.id()).append(m.level);
		if (!d.awayParty.isEmpty()) {
			o.append(" | with MUM");
			for (Mon m : d.awayParty) o.append(' ').append(m.species.id()).append(m.level);
		}
		return o.toString();
	}

	/** A team to play with, at a level. */
	public static void team(ServerPlayer p, int level, String... species) {
		PlayerData d = Game.data(p);
		d.party.clear();
		java.util.Random rng = new java.util.Random(11);
		for (String s : species) {
			Mon m = new Mon(com.insidethecube.retromon.engine.Species.get(s), level, rng);
			m.heal();
			d.party.add(m);
			d.caught.add(s);
			d.seen.add(s);
		}
		Game.sync(p);
	}

	/** The one out against you, put to sleep (or anything else), to see how it's shown. */
	public static void status(ServerPlayer p, boolean theirs, String status, int turns) throws ReflectiveOperationException {
		Battle b = battle(p);
		if (b == null) return;
		Mon m = theirs ? b.them() : b.me();
		m.status = Mon.Status.valueOf(status);
		m.sleepTurns = turns;
	}

	private static Battle battle(ServerPlayer p) throws ReflectiveOperationException {
		Field f = Battles.class.getDeclaredField("ON");
		f.setAccessible(true);
		Object s = ((Map<?, ?>) f.get(null)).get(p.getUUID());
		return s == null ? null : (Battle) call(s, "battle");
	}

	public static void stopBattle(ServerPlayer p) {
		Battles.drop(p);
		Game.afterBattle(p);
		// (The screen says when it's closed, and the test took it away: nothing wild comes up till then.)
		Game.AFTER_BATTLE.remove(p.getUUID());
	}

	/** The line in, if it was still out (a box closed by the test itself says nothing to the server). */
	public static void reel(ServerPlayer p) {
		Angling.left(p);
	}

	/** Rows of POKéMON on some bare ground, to look at: this many a row, this far apart. */
	public static void parade(ServerPlayer p, List<String> species, String key, double x, double y, double z, int perRow, double gap) {
		ServerLevel w = p.level().getServer().overworld();
		for (WorldMon o : w.getEntitiesOfClass(WorldMon.class, new net.minecraft.world.phys.AABB(x - 60, y - 20, z - 60, x + 60, y + 30, z + 60), m -> m.key().startsWith("show:"))) o.discard();
		for (int i = 0; i < species.size(); i++) {
			int c = i % perRow, r = i / perRow;
			Game.placeMon(w, species.get(i), key + i, x + (c - (perRow - 1) / 2.0) * gap, y, z + r * gap * 0.95, 0F);
		}
	}

	public static List<String> species() {
		return new ArrayList<>(com.insidethecube.retromon.engine.Species.ALL.keySet());
	}

	public static void out(ServerPlayer p, double x, double y, double z) {
		ServerLevel w = p.level().getServer().overworld();
		if (Interiors.in(p) || p.level() != w) Interiors.jumpOut(p, w, x, y, z);
		else p.teleportTo(x, y, z);
	}

	/** The top of the ground at a spot outside. */
	public static int top(ServerPlayer p, int x, int z) {
		ServerLevel w = p.level().getServer().overworld();
		w.getChunk(x >> 4, z >> 4);
		return w.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z);
	}

	private static boolean free(ServerLevel l, double x, double y, double z) {
		net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(x - 0.3, y + 0.02, z - 0.3, x + 0.3, y + 1.8, z + 0.3);
		return l.noCollision(box) && !l.noCollision(new net.minecraft.world.phys.AABB(x - 0.3, y - 0.6, z - 0.3, x + 0.3, y - 0.02, z + 0.3));
	}

	/** The floor nearest a height at a spot of a room, or NaN (in a room of our own, never the one under its floor). */
	private static double floor(ServerLevel l, Interiors.Room r, double x, double near, double z) {
		boolean cave = r.schem() != null;
		for (double d = 0; d <= (cave ? 30.01 : 1.13); d += 0.0625) for (int s = -1; s <= 1; s += 2) {
			double y = near + s * d;
			if (y < -6.5) continue;
			if (free(l, r.ox() + x, r.oy() + y, r.oz() + z)) return y;
		}
		return Double.NaN;
	}

	/** Whether a spot's in (or right by) some other way than the one that's to be tried. */
	private static boolean byAnother(Interiors.Room r, Interiors.Warp mine, double x, double y, double z) {
		for (Interiors.Warp w : r.warps()) {
			if (w == mine || w.kind().equals("mat") || w.kind().equals("north") || w.kind().equals("east") || w.kind().equals("west") || w.x1() > 900) continue;
			if (!Double.isNaN(w.by()) && Math.abs(w.by() - y) > 1.6) continue;
			double m = w.kind().equals("up") && !w.flight() ? 1.3 : 0.35;
			if (x > w.x0() - m && x < w.x1() + m && z > w.z0() - m && z < w.z1() + m) return true;
		}
		return false;
	}

	/** Where somebody is, whatever's round them: the level and the spot in it. */
	public static String exactly(ServerPlayer p) {
		Interiors.Room r = Interiors.roomOf(p);
		String at = Math.round(p.getX() * 10) / 10.0 + "," + Math.round(p.getY() * 10) / 10.0 + "," + Math.round(p.getZ() * 10) / 10.0;
		return p.level().dimension().toString().replaceAll(".*/ ?|\\]", "") + " " + at + (r == null ? "" : " (" + r.id() + " " + Math.round((p.getX() - r.ox()) * 10) / 10.0 + "," + Math.round((p.getY() - r.oy()) * 10) / 10.0 + ","
				+ Math.round((p.getZ() - r.oz()) * 10) / 10.0 + ")");
	}

	/** Every way out of a room there is somewhere to stand in front of: a few spots to try each from, the likeliest first. */
	public static List<Way> ways(ServerPlayer p, String id, List<String> none) {
		List<Way> out = new ArrayList<>();
		Interiors.Room r = Interiors.room(id);
		ServerLevel l = p.level().getServer().getLevel(Interiors.LEVEL);
		if (r == null || l == null) return out;
		int i = -1;
		for (Interiors.Warp w : r.warps()) {
			i++;
			double x1 = w.x1() > 900 ? w.kind().equals("east") ? w.x0() + 1 : w.x0() + 2 : w.x1(), x0 = w.x0() < -900 ? w.x1() - 1 : w.x0();
			double z1 = w.z1() > 900 ? w.z0() + 1 : w.z1(), z0 = w.z0() < -900 ? w.z1() - 1 : w.z0();
			double cx = (x0 + x1) / 2, cz = (z0 + z1) / 2, near = Double.isNaN(w.by()) ? 0 : w.by();
			double ox = Math.min(0.9, (x1 - x0) / 2 - 0.35), oz = Math.min(0.9, (z1 - z0) / 2 - 0.35);
			if (w.kind().equals("down") && !w.flight()) {
				// (A hole: well over it, not along its edge.)
				ox = Math.min(ox, 0.45);
				oz = Math.min(oz, 0.45);
			}
			double[] offX = ox > 0.1 ? new double[] {0, -ox, ox} : new double[] {0}, offZ = oz > 0.1 ? new double[] {0, -oz, oz} : new double[] {0};
			List<Object[]> tries = new ArrayList<>();
			// (Where its own door puts you down as you come in: from there, straight back out.)
			Interiors.Door d = w.door() == null ? null : Interiors.DOORS.get(w.door());
			char back = switch (w.kind()) {
				case "north", "key_n" -> 'n';
				case "east", "key_e" -> 'e';
				case "west", "key_w" -> 'w';
				default -> 's';
			};
			if (d != null && d.in() != null && d.room().equals(id)) tries.add(new Object[] {d.in()[0], d.in()[1], back, d.in().length > 3 ? d.in()[3] : near});
			if (w.flight()) {
				char on = w.dir() > 0 ? 'e' : 'w';
				for (double g : new double[] {1.6, 1.0, 0.6, 0.45}) for (double o : offZ) tries.add(new Object[] {w.start() - w.dir() * g, cz + o, on});
				// (Come onto from the side, at its first step: the POKéMON TOWER's.)
				for (double g : new double[] {1.2, 0.7, 0.4}) {
					tries.add(new Object[] {w.start() + w.dir() * 0.4, z1 + g, 'n'});
					tries.add(new Object[] {w.start() + w.dir() * 0.4, z0 - g, 's'});
				}
			} else switch (w.kind()) {
				case "mat", "key_s" -> {
					for (double g : new double[] {1.4, 0.8, 0.45, -0.15}) for (double o : offX) tries.add(new Object[] {cx + o, z0 - g, 's'});
				}
				case "north", "key_n" -> {
					for (double g : new double[] {1.4, 0.8, 0.45, -0.15}) for (double o : offX) tries.add(new Object[] {cx + o, z1 + g, 'n'});
				}
				case "east", "key_e" -> {
					for (double g : new double[] {1.4, 0.8, 0.45, -0.15}) for (double o : offZ) tries.add(new Object[] {x0 - g, cz + o, 'e'});
				}
				case "west", "key_w" -> {
					for (double g : new double[] {1.4, 0.8, 0.45, -0.15}) for (double o : offZ) tries.add(new Object[] {x1 + g, cz + o, 'w'});
				}
				default -> {
					for (double g : new double[] {1.5, 1.0, 0.6, 2.2}) {
						for (double o : offX) tries.add(new Object[] {cx + o, z1 + g, 'n'});
						for (double o : offX) tries.add(new Object[] {cx + o, z0 - g, 's'});
						for (double o : offZ) tries.add(new Object[] {x0 - g, cz + o, 'e'});
						for (double o : offZ) tries.add(new Object[] {x1 + g, cz + o, 'w'});
					}
				}
			}
			int got = 0;
			l.getChunk((int) (r.ox() + cx) >> 4, (int) (r.oz() + cz) >> 4);
			for (Object[] t : tries) {
				double x = (Double) t[0], z = (Double) t[1], y = floor(l, r, x, t.length > 3 ? (Double) t[3] : near, z);
				if (Double.isNaN(y) || byAnother(r, w, x, y, z)) continue;
				out.add(new Way(id, i, w.kind(), x, y, z, (Character) t[2], w.to(), w.door(), w.flight(), w.sx(), w.sz(), w.choice(), w.needs()));
				if (++got >= 10) break;
			}
			if (got == 0) none.add(new Way(id, i, w.kind(), cx, 0, cz, '?', w.to(), w.door(), w.flight(), w.sx(), w.sz(), w.choice(), w.needs()).name());
		}
		return out;
	}

	public static List<String> rooms() {
		return new ArrayList<>(Interiors.ROOMS.keySet());
	}

	/** Whether you've been put down inside something (a wall, a bench). */
	public static boolean wedged(ServerPlayer p) {
		return !p.level().noCollision(p, p.getBoundingBox().deflate(0.02));
	}

	/** Straight into a room, without the fade, standing here (and nothing left over from the last way tried). */
	public static void put(ServerPlayer p, String room, double x, double y, double z, float yaw) throws ReflectiveOperationException {
		for (String n : new String[] {"PENDING", "PENDING_T"}) {
			Field f = Interiors.class.getDeclaredField(n);
			f.setAccessible(true);
			((Map<?, ?>) f.get(null)).remove(p.getUUID());
		}
		Ferry.left(p);
		Interiors.Room r = Interiors.room(room);
		Interiors.go(p, r, x, y, z, yaw, false);
	}

	public static void enter(ServerPlayer p, String room) {
		Interiors.Room r = Interiors.room(room);
		Interiors.go(p, r, r.ex(), r.ez(), r.eyaw(), false);
	}

	public static void speed(int k) {
		Game.setSpeed(k);
	}

	/** Ground to stand on out in the test's own empty world, where John's map isn't. */
	public static void ground(ServerPlayer p, int x, int y, int z, int half) {
		ServerLevel w = p.level().getServer().overworld();
		for (int dx = -half; dx <= half; dx++) for (int dz = -half; dz <= half; dz++) {
			w.setBlock(new BlockPos(x + dx, y - 1, z + dz), Blocks.GRASS_BLOCK.defaultBlockState(), 2);
			for (int dy = 0; dy < 6; dy++) w.setBlock(new BlockPos(x + dx, y + dy, z + dz), Blocks.AIR.defaultBlockState(), 2);
		}
	}

	// ---------- the story ----------

	public record Stop(int n, String before, String in, List<String> gives) {}

	public static List<Stop> stops() {
		List<Stop> out = new ArrayList<>();
		for (KantoStory.Step s : KantoStory.steps()) out.add(new Stop(s.n(), s.before(), s.in(), s.gives()));
		return out;
	}

	public static void jump(ServerPlayer p, int step, boolean in) {
		CompoundTag t = new CompoundTag();
		t.putInt("step", step);
		t.putBoolean("in", in);
		KantoStory.event(p, t);
	}

	public static boolean marked(ServerPlayer p, String mark) {
		PlayerData d = Game.data(p);
		return d.story.contains(mark) || d.statics.contains(mark) || d.beaten.contains(mark) || d.badges.contains(mark);
	}

	public static boolean playing(ServerPlayer p) {
		return Tale.playing(p);
	}

	public static boolean battling(ServerPlayer p) {
		return Battles.in(p);
	}

	/** The spots that set off the scene a step's for: into the middle of it. */
	public static double[] trigger(ServerPlayer p) throws ReflectiveOperationException {
		Field f = Tale.class.getDeclaredField("SCENES");
		f.setAccessible(true);
		PlayerData d = Game.data(p);
		Interiors.Room room = Interiors.roomOf(p);
		for (Object s : (List<?>) f.get(null)) {
			String where = (String) call(s, "where");
			@SuppressWarnings("unchecked")
			List<String> needs = (List<String>) call(s, "needs");
			if (!Tale.ok(d, needs)) continue;
			boolean out = where.equals("out");
			if (out ? room != null : room == null || !room.id().equals(where)) continue;
			double cx = (Double) call(s, "cx"), cz = (Double) call(s, "cz");
			if (out && Math.hypot(cx - p.getX(), cz - p.getZ()) > 80) continue;
			return new double[] {cx, cz};
		}
		return null;
	}

	private static Object call(Object o, String m) throws ReflectiveOperationException {
		Method q = o.getClass().getDeclaredMethod(m);
		q.setAccessible(true);
		return q.invoke(o);
	}

	/** Walks somebody to a spot of the room (or world) they're in, a little at a time: there now. */
	public static void step(ServerPlayer p, double x, double z) {
		Interiors.Room r = Interiors.roomOf(p);
		double wx = r == null ? x : r.ox() + x, wz = r == null ? z : r.oz() + z;
		double y = p.getY();
		if (r != null) {
			double f = floor((ServerLevel) p.level(), r, x, p.getY() - r.oy(), z);
			if (!Double.isNaN(f)) y = r.oy() + f;
		}
		p.teleportTo(wx, y, wz);
	}

	/** Their side at 1 HP and yours too strong to lose: the story's battles still played on the screen, only short. */
	public static String easy(ServerPlayer p) throws ReflectiveOperationException {
		Battle b = battle(p);
		if (b == null) return null;
		for (Mon m : b.theirs) m.hp = Math.min(m.hp, 1);
		for (Mon m : b.mine) {
			m.level = 100;
			m.heal();
			m.moves.clear();
			m.pp.clear();
			m.moves.add("faint_attack");
			m.pp.add(40);
		}
		StringBuilder o = new StringBuilder();
		for (Mon m : b.theirs) o.append(m.species.id()).append(' ').append(m.level).append(' ');
		return o.toString().trim();
	}

	// ---------- the ships and the train ----------

	public static void sail(ServerPlayer p, String from, String to) throws ReflectiveOperationException {
		Method port = Ferry.class.getDeclaredMethod("port", String.class);
		port.setAccessible(true);
		Object a = port.invoke(null, from), b = port.invoke(null, to);
		Method sail = Ferry.class.getDeclaredMethod("sail", ServerPlayer.class, a.getClass(), a.getClass());
		sail.setAccessible(true);
		sail.invoke(null, p, a, b);
	}

	public static String voyage(ServerPlayer p) throws ReflectiveOperationException {
		Field f = Ferry.class.getDeclaredField("TRIPS");
		f.setAccessible(true);
		Object t = ((Map<?, ?>) f.get(null)).get(p.getUUID());
		if (t == null) return "none";
		Field ph = t.getClass().getDeclaredField("phase");
		ph.setAccessible(true);
		return String.valueOf(ph.get(t));
	}

	public static void ashore(ServerPlayer p) {
		Ferry.wayOut(p);
	}

	public static String train(ServerPlayer p) throws ReflectiveOperationException {
		Field f = MagnetTrain.class.getDeclaredField("RIDES");
		f.setAccessible(true);
		Object t = ((Map<?, ?>) f.get(null)).get(p.getUUID());
		if (t == null) return "none";
		Field ph = t.getClass().getDeclaredField("phase");
		ph.setAccessible(true);
		return String.valueOf(ph.get(t));
	}

	/** Talks to somebody by their key, wherever in the room they are. */
	public static boolean talk(ServerPlayer p, String key) {
		for (Npc n : ((ServerLevel) p.level()).getEntitiesOfClass(Npc.class, p.getBoundingBox().inflate(80), n -> n.key().equals(key))) {
			Vec3 at = n.position();
			p.teleportTo(at.x, at.y, at.z + 1.6);
			Game.talk(p, n.getId());
			return true;
		}
		// (Their second time round, "..._0b", it's the same somebody standing there.)
		return key.endsWith("_0b") && talk(p, key.substring(0, key.length() - 1));
	}

	/** A battle with a trainer by key, where you are. */
	public static void fight(ServerPlayer p, String key) {
		Trainers.Trainer t = Tale.trainer(p, key);
		if (t == null) t = Trainers.get(key);
		if (t != null) Battles.trainer(p, t);
	}

	// ---------- (0.90) fishing, surfing, HEADBUTT, what's held ----------

	/** Rooms (block ones: the caves, the forest, the SAFARI ZONE) with something to meet this way. */
	public static List<String> with(String method) {
		List<String> out = new ArrayList<>();
		for (Interiors.Room r : Interiors.ROOMS.values()) {
			if (r.schem() == null) continue;
			for (String t : new String[] {"day", "any", "night", "morn"}) {
				com.insidethecube.retromon.engine.Wild.Table w = com.insidethecube.retromon.engine.Wild.get(r.id(), method, t);
				if (w != null && w.place().equals(r.id()) && !out.contains(r.id())) out.add(r.id());
			}
		}
		return out;
	}

	private static final int[][] FOUR = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

	/** Somewhere in the room you're in to stand facing water (or, with logs, a tree's trunk): x, y, z, yaw in the world; or null. */
	public static double[] facing(ServerPlayer p, boolean logs) {
		Interiors.Room r = Interiors.roomOf(p);
		if (r == null) return null;
		ServerLevel l = (ServerLevel) p.level();
		List<double[]> found = new ArrayList<>();
		for (int x = 1; x < r.w() - 1 && (logs || found.size() < 400); x++) for (int z = 1; z < r.d() - 1; z++) {
			double y = floor(l, r, x + 0.5, 0, z + 0.5);
			if (Double.isNaN(y)) continue;
			for (int[] d : FOUR) {
				double wx = r.ox() + x + 0.5, wy = r.oy() + y, wz = r.oz() + z + 0.5;
				BlockPos at = BlockPos.containing(wx + d[0], wy + 0.1, wz + d[1]);
				boolean good = logs ? l.getBlockState(at).is(net.minecraft.tags.BlockTags.LOGS) && Angling.leafy(l, at)
						: l.getFluidState(at.below()).is(net.minecraft.tags.FluidTags.WATER) && l.getBlockState(at).isAir();
				if (good) found.add(new double[] {wx, wy, wz, Math.toDegrees(Math.atan2(-d[0], d[1]))});
			}
		}
		if (found.isEmpty()) return null;
		// (A tree near where you come in: one you can get to, not one out at the forest's edge.)
		double ex = r.ox() + r.ex(), ez = r.oz() + r.ez();
		if (logs) return found.stream().filter(f -> Math.hypot(f[0] - ex, f[2] - ez) > 5).min(java.util.Comparator.comparingDouble(f -> Math.hypot(f[0] - ex, f[2] - ez))).orElse(found.get(0));
		return found.get(found.size() / 2);
	}

	public static void stand(ServerPlayer p, double[] at) {
		p.teleportTo((ServerLevel) p.level(), at[0], at[1], at[2], java.util.Set.of(), (float) at[3], 10F, true);
		p.setDeltaMovement(Vec3.ZERO);
	}

	public static void cast(ServerPlayer p, String rod) {
		Angling.cast(p, rod);
	}

	public static void teach(ServerPlayer p, int slot, String... moves) {
		Mon m = Game.data(p).party.get(slot);
		m.moves.clear();
		m.pp.clear();
		for (String v : moves) {
			m.moves.add(v);
			m.pp.add(com.insidethecube.retromon.engine.Move.get(v).pp());
		}
		m.heal();
		Game.sync(p);
	}

	/** BATTLES in OPTION, on or off (off, nothing wild comes up). */
	public static void battles(ServerPlayer p, boolean on) {
		CompoundTag t = new CompoundTag();
		t.putBoolean("battles", on);
		t.putBoolean("seen", false);
		t.putBoolean("follow", false);
		Game.nights(p, t);
	}

	public static void surf(ServerPlayer p) {
		Surf.start(p, true);
	}

	public static boolean surfing(ServerPlayer p) {
		return Surf.on(p);
	}

	public static void give(ServerPlayer p, String item, int n) {
		Game.data(p).give(item, n);
		Game.sync(p);
	}

	public static int count(ServerPlayer p, String item) {
		return Game.data(p).count(item);
	}

	public static String holding(ServerPlayer p, int slot) {
		return String.valueOf(Game.data(p).party.get(slot).held);
	}

	public static String registered(ServerPlayer p) {
		return Game.data(p).registered;
	}

	/** Who's on the other side, and what it's holding. */
	public static String foe(ServerPlayer p) throws ReflectiveOperationException {
		Battle b = battle(p);
		return b == null ? null : b.them().species.id() + " " + b.them().level + (b.them().held == null ? "" : " holding " + b.them().held);
	}

	/** The clock, at mid-morning of a day of your adventure (1 the first). */
	public static void day(ServerPlayer p, long n) {
		PlayerData d = Game.data(p);
		if (d.day0 < 0) d.day0 = 0;
		p.level().getServer().overworld().setDayTime(d.day0 - Math.floorMod(d.day0, 24000L) + (n - 1) * 24000L + 24000L + 4500);
		Game.sync(p);
	}

	public static long today(ServerPlayer p) {
		return Contest.day(p);
	}

	/** Goes on day by day to one with a swarm: where it is. */
	public static String swarmDay(ServerPlayer p) {
		Game.data(p).story.add("j:fresh");
		for (long n = 2; n < 60; n++) {
			day(p, n);
			if (Contest.swarm(p) != null) return "day " + Contest.day(p) + ", " + Contest.swarm(p);
		}
		return null;
	}

	/** Something from the contest's grass, caught. */
	public static String bug(ServerPlayer p) {
		com.insidethecube.retromon.engine.Wild.Table t = com.insidethecube.retromon.engine.Wild.get("national_park_bug_contest", "contest", "any");
		if (t == null) return "no contest table";
		Mon m = t.roll(new java.util.Random());
		return m.species.id() + ": " + Contest.caught(p, m);
	}

	public static boolean entered(ServerPlayer p) {
		return Contest.in(p);
	}

	public static UUID id(ServerPlayer p) {
		return p.getUUID();
	}
}
