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

	/** The floor nearest a height at a spot of a room, or NaN. */
	private static double floor(ServerLevel l, Interiors.Room r, double x, double near, double z) {
		for (double d = 0; d <= 3.01; d += 0.0625) for (int s = -1; s <= 1; s += 2) {
			double y = near + s * d;
			if (free(l, r.ox() + x, r.oy() + y, r.oz() + z)) return y;
		}
		return Double.NaN;
	}

	/** Every way out of a room there is somewhere to stand in front of. */
	public static List<Way> ways(ServerPlayer p, String id, List<String> none) {
		List<Way> out = new ArrayList<>();
		Interiors.Room r = Interiors.room(id);
		ServerLevel l = p.level().getServer().getLevel(Interiors.LEVEL);
		if (r == null || l == null) return out;
		int i = -1;
		for (Interiors.Warp w : r.warps()) {
			i++;
			double cx = (w.x0() + w.x1()) / 2, cz = (w.z0() + w.z1()) / 2, near = Double.isNaN(w.by()) ? 0 : w.by();
			List<Object[]> tries = new ArrayList<>();
			if (w.flight()) {
				tries.add(new Object[] {w.start() - w.dir() * 1.6, cz, w.dir() > 0 ? 'e' : 'w'});
				tries.add(new Object[] {w.start() - w.dir() * 1.0, cz, w.dir() > 0 ? 'e' : 'w'});
			} else switch (w.kind()) {
				case "mat", "key_s" -> {
					tries.add(new Object[] {cx, w.z0() - 1.4, 's'});
					tries.add(new Object[] {cx, w.z0() - 0.8, 's'});
				}
				case "north", "key_n" -> {
					tries.add(new Object[] {cx, w.z1() + 1.4, 'n'});
					tries.add(new Object[] {cx, w.z1() + 0.8, 'n'});
				}
				case "east", "key_e" -> tries.add(new Object[] {w.x0() - 1.4, cz, 'e'});
				case "west", "key_w" -> tries.add(new Object[] {w.x1() + 1.4, cz, 'w'});
				default -> {
					for (double g : new double[] {1.5, 1.0, 2.2}) {
						tries.add(new Object[] {cx, w.z1() + g, 'n'});
						tries.add(new Object[] {cx, w.z0() - g, 's'});
						tries.add(new Object[] {w.x0() - g, cz, 'e'});
						tries.add(new Object[] {w.x1() + g, cz, 'w'});
					}
				}
			}
			boolean got = false;
			l.getChunk((int) (r.ox() + cx) >> 4, (int) (r.oz() + cz) >> 4);
			for (Object[] t : tries) {
				double x = (Double) t[0], z = (Double) t[1], y = floor(l, r, x, near, z);
				if (Double.isNaN(y)) continue;
				out.add(new Way(id, i, w.kind(), x, y, z, (Character) t[2], w.to(), w.door(), w.flight(), w.sx(), w.sz(), w.choice(), w.needs()));
				got = true;
			}
			if (!got) none.add(new Way(id, i, w.kind(), cx, 0, cz, '?', w.to(), w.door(), w.flight(), w.sx(), w.sz(), w.choice(), w.needs()).name());
		}
		return out;
	}

	public static List<String> rooms() {
		return new ArrayList<>(Interiors.ROOMS.keySet());
	}

	/** Straight into a room, without the fade, standing here. */
	public static void put(ServerPlayer p, String room, double x, double y, double z, float yaw) {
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
		return false;
	}

	/** A battle with a trainer by key, where you are. */
	public static void fight(ServerPlayer p, String key) {
		Trainers.Trainer t = Tale.trainer(p, key);
		if (t == null) t = Trainers.get(key);
		if (t != null) Battles.trainer(p, t);
	}

	public static UUID id(ServerPlayer p) {
		return p.getUUID();
	}
}
