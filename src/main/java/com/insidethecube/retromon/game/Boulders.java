package com.insidethecube.retromon.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.insidethecube.retromon.engine.Mon;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * (0.72) STRENGTH's boulders (FireRed's, John's 18:56: "everything in there"), in VICTORY ROAD to start with and
 * wherever the PLACER puts them: a boulder two blocks across (one of the games' steps), that you can't walk through.
 * A in front of one: "It's a big boulder..." and, with one of yours that knows STRENGTH and the RAINBOWBADGE, "Would
 * you like to use STRENGTH?" Then walk into a boulder and it slides one step that way, if there's floor for it. On a
 * floor switch it stays put for good, and the rock barrier that switch holds shut crumbles away. Leave the floor and
 * the boulders not on a switch are back where they started, as in the games.
 *
 * <p>(0.78) And the ICE PATH's (HeartGold's): push a boulder into one of B1F's holes and it falls through for good
 * ("The boulder fell through!"), and lies on B2F's ice under that hole, where it's needed to stop on ("It has sunk in
 * and cannot be moved."). STRENGTH needs the RAINBOWBADGE (FireRed's) or the PLAINBADGE (HeartGold's).
 *
 * <p>(0.85) And CHUCK's GYM's (Crystal's), in a room laid out on Crystal's steps, a block and a half each: there a
 * boulder's a step across and slides a step. The one beside CHUCK he smashes himself, before you battle him.
 *
 * <p>(0.87) And CLAIR's (Crystal's): push one of 2F's boulders into a hole there and it falls through for good, into
 * the gap in 1F's lava under that hole. You can't cross a gap till then; then it's filled, the boulder sunk in it, and
 * you walk over it.
 */
public final class Boulders {
	private Boulders() {}

	/** A boulder (or a barrier's rocks) where it is now: its middle (room coordinates) and the floor's height. */
	private static final class Rock {
		final String key, kind;
		/** Half its width, and how far a push slides it (FireRed's two blocks; (0.85) a block and a half on Crystal's steps). */
		final double half, step;
		double x, z, y;
		/** Sliding: where to, and ticks left. */
		double tx, tz;
		int slide;
		Rock(String key, String kind, double x, double y, double z, double step) {
			this.key = key;
			this.kind = kind;
			this.step = step;
			this.half = step / 2;
			this.x = x;
			this.y = y;
			this.z = z;
		}
	}

	/** Each player's boulders and barriers in the room they're in (and which room), and whether STRENGTH is on there. */
	private static final Map<UUID, Map<String, Rock>> NOW = new HashMap<>();
	private static final Map<UUID, String> ROOM = new HashMap<>(), STRENGTH = new HashMap<>();
	private static final Map<UUID, Vec3> CLEAR = new HashMap<>();
	private static final Map<UUID, Integer> COOL = new HashMap<>();

	private static boolean pressed(PlayerData d, String sw) {
		return d.statics.contains("switch:" + sw);
	}

	/** (0.85) The rooms laid out on Crystal's steps, a block and a half each, that have boulders: CHUCK's GYM. */
	private static final java.util.Set<String> SMALL = java.util.Set.of("cianwood_gym", "blackthorn_gym_1f", "blackthorn_gym_2f");

	private static double stepIn(String room) {
		return SMALL.contains(room) ? 1.5 : 2.0;
	}

	/** (0.85) The boulder beside CHUCK, that he smashes before you battle him. */
	public static final String CHUCKS = "cianwood_gym_boulder_chuck";

	/** (0.85) CHUCK smashes his boulder ("Urggh! ... Oooarrgh!"): gone for good, in bits. */
	public static void smash(ServerPlayer p, String key) {
		PlayerData d = Game.data(p);
		if (!d.statics.add("boulder_fell:" + key) || !(p.level() instanceof ServerLevel level)) return;
		Map<String, Rock> rocks = NOW.get(p.getUUID());
		if (rocks != null) rocks.remove(key);
		for (WorldMon w : level.getEntitiesOfClass(WorldMon.class, p.getBoundingBox().inflate(60), w -> ("boulder:" + key).equals(w.key()))) {
			level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK,
					net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()), w.getX(), w.getY() + 0.6, w.getZ(), 40, 0.5, 0.5, 0.5, 0.15);
			w.discard();
		}
		level.playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.STONE_BREAK, net.minecraft.sounds.SoundSource.BLOCKS, 1.2F, 0.6F);
	}

	/** A barrier's switch: its key without the "_b1". */
	private static String switchOf(String barrier) {
		return barrier.replaceAll("_b\\d+$", "");
	}

	/** Into a room: its boulders where they start (or where they've stayed, on a switch), its barriers still shut. */
	public static void entered(ServerPlayer p, Interiors.Room r) {
		if (!(p.level() instanceof ServerLevel level)) return;
		UUID id = p.getUUID();
		String was = ROOM.get(id);
		if (was != null && !was.equals(r.id())) STRENGTH.remove(id);
		ROOM.put(id, r.id());
		PlayerData d = Game.data(p);
		Map<String, Rock> rocks = new LinkedHashMap<>();
		for (Placer.Spot s : Placer.all()) {
			if (s.gone() || s.room() == null || !s.room().equals(r.id())) continue;
			if (!s.kind().equals("boulder") && !s.kind().equals("barrier")) continue;
			if (s.kind().equals("barrier") && pressed(d, switchOf(s.key()))) continue;
			// (The middle of its step: FireRed's two-by-two, where a trainer would stand on its second block.)
			double x = s.x() - 0.5, z = s.z() - 0.5;
			// (A boulder the room was built with, in blocks where FireRed starts it: those are this one now.)
			if (s.kind().equals("boulder")) unbuild(level, r, x, Double.isNaN(s.y()) ? 0 : s.y(), z);
			for (String st : d.statics)
				if (st.startsWith("boulder_at:" + s.key() + "=")) {
					String[] a = st.substring(st.indexOf('=') + 1).split(",");
					try {
						x = Double.parseDouble(a[0]);
						z = Double.parseDouble(a[1]);
					} catch (RuntimeException ignored) {}
				}
			Double y = floor(level, r, x, Double.isNaN(s.y()) ? 0 : s.y(), z);
			if (y == null) continue;
			// (0.78) One that's fallen through a hole (the ICE PATH's) is gone from here.
			if (s.kind().equals("boulder") && d.statics.contains("boulder_fell:" + s.key())) continue;
			rocks.put(s.key(), new Rock(s.key(), s.kind(), x, y, z, stepIn(r.id())));
		}
		// (0.78) The boulders that have fallen into this floor from the one above (B2F's, under B1F's holes).
		for (Interiors.Hole h : Interiors.FALLEN.getOrDefault(r.id(), List.of())) {
			if (!d.statics.contains("boulder_in:" + h.key())) continue;
			Double y = floor(level, r, h.x(), 0, h.z());
			if (y != null) rocks.put(h.key(), new Rock(h.key(), "fallen", h.x(), y, h.z(), stepIn(r.id())));
		}
		// (0.87) CLAIR's GYM 1F's gaps in the lava: one you can't cross ("gap", nothing to see but the lava), or one a
		// boulder's fallen into from the hole above, sunk in it, that you walk over ("filled").
		for (Interiors.Hole h : Interiors.GAPS.getOrDefault(r.id(), List.of())) {
			boolean in = d.statics.contains("boulder_in:" + h.key());
			rocks.put(h.key(), new Rock(h.key(), in ? "filled" : "gap", h.x(), in ? -0.95 : 0, h.z(), stepIn(r.id())));
		}
		NOW.put(id, rocks);
		show(level, r, rocks);
	}

	/** Out of the rooms (or into one with none): its boulders go back for next time. */
	public static void left(ServerPlayer p) {
		UUID id = p.getUUID();
		NOW.remove(id);
		ROOM.remove(id);
		STRENGTH.remove(id);
		CLEAR.remove(id);
	}

	/** The PLACER's put one down: shown again as they are now. */
	public static void refresh(ServerPlayer p) {
		Interiors.Room r = Interiors.roomOf(p);
		if (r != null) entered(p, r);
	}

	/** The floor's height (above the room's corner) under a boulder's middle, from about there: or null if there's none. */
	private static Double floor(ServerLevel level, Interiors.Room r, double x, double near, double z) {
		// ((0.85) On Crystal's steps, the block at its middle: the one beside it may be a wall's edge.)
		double off = SMALL.contains(r.id()) ? 0 : 0.5;
		BlockPos c = BlockPos.containing(r.ox() + x - off, r.oy() + near, r.oz() + z - off);
		for (int dy : new int[] {0, 1, -1, 2, -2, 3, -3, 4, -4, 5, -5, 6}) {
			BlockPos at = c.offset(0, dy, 0);
			if (empty(level, at) && empty(level, at.above()) && !empty(level, at.below())) return (double) (at.getY() - r.oy());
		}
		return null;
	}

	/** The boulder built into the room's blocks (VICTORY ROAD's, a two-by-two of copper grate) at its start: taken out. */
	private static void unbuild(ServerLevel level, Interiors.Room r, double x, double near, double z) {
		for (int dx : new int[] {-1, 0})
			for (int dz : new int[] {-1, 0})
				for (int dy = 0; dy <= 3; dy++) {
					BlockPos b = BlockPos.containing(r.ox() + x + dx + 0.5, r.oy() + near + dy, r.oz() + z + dz + 0.5);
					if (level.getBlockState(b).is(net.minecraft.world.level.block.Blocks.WAXED_COPPER_GRATE))
						level.setBlock(b, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
				}
	}

	private static boolean empty(ServerLevel level, BlockPos b) {
		return level.getBlockState(b).getCollisionShape(level, b).isEmpty() && level.getFluidState(b).isEmpty();
	}

	/** The boulders' and barriers' shapes in the room (WorldMon "boulder:" and "barrier:"), each where it is. */
	private static void show(ServerLevel level, Interiors.Room r, Map<String, Rock> rocks) {
		AABB box = new AABB(r.ox() - 4, r.oy() - 10, r.oz() - 4, r.ox() + r.w() + 4, r.oy() + 16, r.oz() + r.d() + 4);
		java.util.Set<String> want = new java.util.HashSet<>();
		for (Rock k : rocks.values()) want.add(k.kind + ":" + k.key);
		for (WorldMon w : level.getEntitiesOfClass(WorldMon.class, box, w -> w.key().startsWith("boulder:") || w.key().startsWith("barrier:") || w.key().startsWith("fallen:")
				|| w.key().startsWith("filled:")))
			if (!want.contains(w.key())) w.discard();
		for (Rock k : rocks.values()) {
			// ((0.87) A gap in the lava has nothing of its own to show.)
			if (k.kind.equals("gap")) continue;
			String ek = k.kind + ":" + k.key;
			List<WorldMon> have = level.getEntitiesOfClass(WorldMon.class, box, w -> ek.equals(w.key()));
			for (int i = 1; i < have.size(); i++) have.get(i).discard();
			double wx = r.ox() + k.x, wy = r.oy() + k.y, wz = r.oz() + k.z;
			// ((0.85) On Crystal's steps, a boulder a step across: the small one.)
			if (have.isEmpty()) Game.placeMon(level, k.kind.equals("barrier") ? "rock_barrier" : k.step < 2 ? "boulder_small" : "boulder", ek, wx, wy, wz, 0F);
			else have.get(0).teleportTo(wx, wy, wz);
		}
	}

	/** A on a boulder (or a barrier's rocks). True if it was one. */
	public static boolean talk(ServerPlayer p, WorldMon w) {
		if (!w.key().startsWith("boulder:") && !w.key().startsWith("barrier:") && !w.key().startsWith("fallen:") && !w.key().startsWith("filled:")) return false;
		// ((0.87) One sunk in a gap in CLAIR's GYM's lava: it's floor now.)
		if (w.key().startsWith("filled:")) return true;
		if (w.key().startsWith("fallen:")) {
			Game.message(p, List.of("It has sunk in and cannot be moved."));
			return true;
		}
		if (w.key().startsWith("barrier:")) {
			Game.message(p, List.of("Rocks block the way.", "There must be a switch somewhere that opens it..."));
			return true;
		}
		UUID id = p.getUUID();
		String room = ROOM.get(id);
		if (room != null && room.equals(STRENGTH.get(id))) return true;
		Mon m = strong(p);
		if (m == null) {
			Game.message(p, List.of("It's a big boulder, but a POKéMON may be able to push it aside."));
			return true;
		}
		Game.dialogue(p, null, "strength", List.of("It's a big boulder, but a POKéMON may be able to push it aside.", "Would you like to use STRENGTH?"), Game.yesNo());
		return true;
	}

	/** One of your team who can use STRENGTH (knows it, not fainted) with the RAINBOWBADGE, as FireRed has it; or null. */
	private static Mon strong(ServerPlayer p) {
		PlayerData d = Game.data(p);
		if (!d.badges.contains("RAINBOWBADGE") && !d.badges.contains("PLAINBADGE")) return null;
		for (Mon m : d.party) if (!m.fainted() && m.moves.contains("strength")) return m;
		return null;
	}

	/** YES to STRENGTH: the boulders on this floor can be pushed now. */
	public static void strength(ServerPlayer p, boolean yes) {
		if (!yes) return;
		Mon m = strong(p);
		String room = ROOM.get(p.getUUID());
		if (m == null || room == null) return;
		STRENGTH.put(p.getUUID(), room);
		String n = m.name().toUpperCase();
		Game.message(p, List.of(n + " used STRENGTH!", n + "'s STRENGTH made it possible to move boulders around!"));
	}

	/** Every tick, in a room with boulders: you're kept out of them (and the barriers), and push one with STRENGTH on. */
	public static void tick(ServerPlayer p) {
		UUID id = p.getUUID();
		Map<String, Rock> rocks = NOW.get(id);
		Interiors.Room r = Interiors.roomOf(p);
		if (rocks == null || rocks.isEmpty() || r == null || !r.id().equals(ROOM.get(id)) || !(p.level() instanceof ServerLevel level)) return;
		COOL.computeIfPresent(id, (k, v) -> v > 1 ? v - 1 : null);
		// Sliding ones: a little further each tick.
		for (Rock k : rocks.values()) {
			if (k.slide <= 0) continue;
			k.slide--;
			double f = k.slide == 0 ? 1 : 0.35;
			k.x += (k.tx - k.x) * f;
			k.z += (k.tz - k.z) * f;
			if (k.slide == 0) {
				k.x = k.tx;
				k.z = k.tz;
				landed(p, level, r, rocks, k);
			}
			String ek = k.kind + ":" + k.key;
			for (WorldMon w : level.getEntitiesOfClass(WorldMon.class, p.getBoundingBox().inflate(40), w -> ek.equals(w.key())))
				w.teleportTo(r.ox() + k.x, r.oy() + k.y, r.oz() + k.z);
		}
		double lx = p.getX() - r.ox(), ly = p.getY() - r.oy(), lz = p.getZ() - r.oz();
		Rock in = null;
		for (Rock k : rocks.values()) {
			if (k.kind.equals("filled") || Math.abs(ly - k.y) > 1.6) continue;
			if (Math.abs(lx - k.x) < k.half + 0.3 && Math.abs(lz - k.z) < k.half + 0.3) {
				in = k;
				break;
			}
		}
		if (in == null) {
			CLEAR.put(id, p.position());
			return;
		}
		Vec3 back = CLEAR.getOrDefault(id, null);
		// Pushing it (STRENGTH on, a boulder, not already moving): one step the way you came at it.
		if (in.kind.equals("boulder") && r.id().equals(STRENGTH.get(id)) && in.slide <= 0 && !COOL.containsKey(id) && back != null) {
			double bx = back.x - r.ox(), bz = back.z - r.oz();
			double ox = bx - in.x, oz = bz - in.z;
			int sx = 0, sz = 0;
			if (Math.abs(ox) > Math.abs(oz)) sx = ox > 0 ? -1 : 1;
			else sz = oz > 0 ? -1 : 1;
			double nx = in.x + sx * in.step, nz = in.z + sz * in.step;
			if (free(level, r, rocks, in, nx, in.y, nz)) {
				in.tx = nx;
				in.tz = nz;
				in.slide = 6;
				COOL.put(id, 12);
				level.playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.STONE_PLACE, net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, 0.7F);
			}
		}
		// You can't walk through it: back where you last stood clear.
		if (back != null) {
			p.teleportTo(back.x, back.y, back.z);
			p.setDeltaMovement(Vec3.ZERO);
		}
	}

	/** (0.78) The hole (B1F's in the ICE PATH) whose tile a boulder's middle is on, or null. */
	private static Interiors.Hole holeAt(Interiors.Room r, double x, double z) {
		for (Interiors.Hole h : Interiors.HOLES.getOrDefault(r.id(), List.of())) if (Math.abs(h.x() - x) < 0.6 && Math.abs(h.z() - z) < 0.6) return h;
		return null;
	}

	/** (0.78) Whether one of the boulders (or a barrier's rocks, or a fallen boulder) is at a spot in the room you're in. */
	public static boolean solidAt(ServerPlayer p, Interiors.Room r, double x, double y, double z) {
		Map<String, Rock> rocks = NOW.get(p.getUUID());
		if (rocks == null || !r.id().equals(ROOM.get(p.getUUID()))) return false;
		for (Rock k : rocks.values())
			if (!k.kind.equals("filled") && Math.abs(y - k.y) < 1.6 && Math.abs(x - k.x) < k.half && Math.abs(z - k.z) < k.half) return true;
		return false;
	}

	/** Whether a boulder's two-by-two can go there: floor at its height, nothing in the way, no other boulder. */
	private static boolean free(ServerLevel level, Interiors.Room r, Map<String, Rock> rocks, Rock me, double x, double y, double z) {
		for (Rock k : rocks.values()) if (k != me && Math.abs(k.x - x) < me.step - 0.1 && Math.abs(k.z - z) < me.step - 0.1) return false;
		// (0.78) Into a hole: nothing under it, and that's where it goes.
		if (holeAt(r, x, z) != null) return true;
		// ((0.85) On Crystal's steps a step's edge blocks are shared with the next step's: the block at its middle.)
		double[] at = me.step < 2 ? new double[] {0} : new double[] {-0.5, 0.5};
		for (double dx : at)
			for (double dz : at) {
				BlockPos b = BlockPos.containing(r.ox() + x + dx, r.oy() + y, r.oz() + z + dz);
				if (!empty(level, b) || !empty(level, b.above()) || empty(level, b.below())) return false;
			}
		AABB box = new AABB(r.ox() + x - me.half, r.oy() + y, r.oz() + z - me.half, r.ox() + x + me.half, r.oy() + y + 2, r.oz() + z + me.half);
		return level.getEntitiesOfClass(Npc.class, box, n -> true).isEmpty();
	}

	/** A boulder's come to rest: on a floor switch, it stays there for good, and the switch's barrier crumbles. */
	private static void landed(ServerPlayer p, ServerLevel level, Interiors.Room r, Map<String, Rock> rocks, Rock k) {
		PlayerData d = Game.data(p);
		// (0.78) Into a hole (the ICE PATH's B1F): it falls through, and lies on the floor below from now on.
		Interiors.Hole hole = holeAt(r, k.x, k.z);
		if (hole != null && k.kind.equals("boulder")) {
			rocks.remove(k.key);
			d.statics.add("boulder_fell:" + k.key);
			d.statics.add("boulder_in:" + hole.key());
			for (WorldMon w : level.getEntitiesOfClass(WorldMon.class, p.getBoundingBox().inflate(80), w -> ("boulder:" + k.key).equals(w.key()))) {
				level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK,
						net.minecraft.world.level.block.Blocks.PACKED_ICE.defaultBlockState()), w.getX(), w.getY() + 0.5, w.getZ(), 24, 0.6, 0.4, 0.6, 0.1);
				w.discard();
			}
			level.playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.STONE_FALL, net.minecraft.sounds.SoundSource.BLOCKS, 1F, 0.6F);
			Game.sync(p);
			Game.message(p, List.of("The boulder fell through!"));
			return;
		}
		for (Placer.Spot s : Placer.all()) {
			if (!s.kind().equals("switch") || s.gone() || s.room() == null || !s.room().equals(r.id()) || pressed(d, s.key())) continue;
			if (Math.abs(s.x() - 0.5 - k.x) > 1.1 || Math.abs(s.z() - 0.5 - k.z) > 1.1) continue;
			d.statics.add("switch:" + s.key());
			d.statics.removeIf(st -> st.startsWith("boulder_at:" + k.key + "="));
			d.statics.add("boulder_at:" + k.key + "=" + k.x + "," + k.z);
			List<String> open = new ArrayList<>();
			for (Rock b : rocks.values()) if (b.kind.equals("barrier") && switchOf(b.key).equals(s.key())) open.add(b.key);
			for (String b : open) {
				rocks.remove(b);
				for (WorldMon w : level.getEntitiesOfClass(WorldMon.class, p.getBoundingBox().inflate(80), w -> ("barrier:" + b).equals(w.key()))) {
					level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK,
							net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()), w.getX(), w.getY() + 1, w.getZ(), 30, 0.6, 0.6, 0.6, 0.1);
					w.discard();
				}
			}
			level.playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.STONE_BREAK, net.minecraft.sounds.SoundSource.BLOCKS, 1F, 0.8F);
			Game.sync(p);
			Game.message(p, List.of("The boulder pressed the floor switch...", open.isEmpty() ? "Something changed somewhere." : "The rocks blocking the way crumbled away!"));
			return;
		}
	}

	/** Whether a room has boulders or barriers placed in it (so its ticks look after them). */
	public static boolean has(String room) {
		if (Interiors.FALLEN.containsKey(room) || Interiors.HOLES.containsKey(room) || Interiors.GAPS.containsKey(room)) return true;
		for (Placer.Spot s : Placer.all())
			if (!s.gone() && room.equals(s.room()) && (s.kind().equals("boulder") || s.kind().equals("barrier"))) return true;
		return false;
	}
}
