package com.insidethecube.retromon.game;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * (0.73, John's 28 Nov 09:22) The MAGNET TRAIN between GOLDENROD and SAFFRON: "I know in the interiors in game, I'm
 * pretty sure it'll show you getting on it and it going away, so there might be some sort of cutscene". Talk to the
 * OFFICER at either station's gate (rooms73.js); YES, and the screen fades; then, out on John's line, the train
 * (pokemon/magnet_train, tools/train73.py) waits at the station a moment, pulls out and away along the line, faster and
 * faster, and into the tunnel at its end ("the tram goes in, disappears"); the screen fades again, and at the other
 * city's tunnel it comes gliding out, slows along the line and pulls in under the station's roof.
 *
 * <p>The camera follows the train along the line (client Ride), the bars of a cutscene in, you standing still; while
 * it runs you're kept in the station's hall under the line, out of sight. No PASS is asked for yet: once the story's
 * settled (John: Kanto's champion "starting again" in Johto) it can need the PASS, as HeartGold has it.
 *
 * <p>(0.78, John's 14:54) "we'll soon depart goldenrod ... I'm not in goldenrod, I'm in Saffron, so I should say we're
 * departing Saffron": the OFFICER names both, "We'll soon depart SAFFRON for GOLDENROD." "you should be led onto the
 * train first and foremost": YES, and he steps aside from the gate, and you walk through it, across the platform and
 * in at the train's door, before it goes. "that middle animation ... where you can see like the train's travelling"
 * (his 12:31: "the train is moving from left to right ... the trees either side in our style going past you"): between
 * the tunnels, the ride (the room magnet_train_ride, tools/trainride.py), the train side on, crossing from the left to
 * the right along a stretch of John's own line, the camera going along with it through the middle, our trees rushing
 * past either side. And "seeing it like come into the station and then you walk off it. The ticket guard can maybe be
 * out of the way. You walk to the other side, so that you're on the other side of the barrier now, and then he lets
 * you know": in at the other station you step off the train and walk out through the gate, the OFFICER stood aside;
 * once you're past the barrier he's back at his gate, turned to you: "We have arrived in GOLDENROD."
 *
 * <p>(0.79, John's 16:31) "the guy's legs don't move, so you should be walking ... I need to walk on, not hover": you
 * walk on and off yourself now (your own steps, through the gate's gap, rooms73.js), and the OFFICER walks over out of
 * the way and back ("jumps in the way instead of like walking over"). On board you're not seen ("you can still see the
 * outline of our guy"). The ride's in a level of its own, out under the sky (retromon:ride), so it's lit as the world
 * is at that time of day ("because it's nighttime, the surroundings and everything should be the same"), the trees
 * deep both sides ("I shouldn't see black in the top"), the line's track on it as the city's ("there's no tracks on
 * that"). It goes the way you left ("we leave to the left"), the camera held as it goes off the edge, and then the
 * screen fades ("it should just go off the screen and then just fade out"), never back to the middle.
 */
public final class MagnetTrain {
	private MagnetTrain() {}

	/**
	 * One end of the line, in John's world: its station room, its OFFICER, its city; the line's top (where the train
	 * stands) and middle; the middle of the train stopped in the station; the tunnel's dark back wall and its mouth;
	 * which way the tunnel is from the station (+1 east, -1 west); and the station's hall, where you're kept.
	 */
	record End(String room, String officer, String city, double y, double z, double stopX, double wallX, double mouthX, int toTunnel, Vec3 hall) {}

	/** GOLDENROD's: its line (z 684 to 688, its top at y 28) east from the station to its tunnel (its back at x -2047). */
	static final End GOLDENROD = new End("goldenrod_magnet_train_station", "goldenrod_magnet_train_station_officer", "GOLDENROD", 28.0, 686.5, -2120.5, -2047.0,
			-2055.0, 1, new Vec3(-2120.5, 21.0, 686.5));
	/**
	 * SAFFRON's (John's copy of GOLDENROD's, flipped east to west): its line (z 389 to 393, top y 41) west to its tunnel;
	 * ((0.74) his 10:56 save: the line run on west, the tunnel's mouth at x -430, its dark back at -433).
	 */
	static final End SAFFRON = new End("saffron_magnet_train_station", "saffron_magnet_train_station_officer", "SAFFRON", 41.0, 391.5, -385.5, -433.0, -430.0, -1,
			new Vec3(-385.5, 34.0, 391.5));

	/** Half the train's length (tools/train73.py: 16.5 blocks), and a little more, to be out of sight behind the wall. */
	private static final double HALF = 8.25 + 1.0;
	/** Ticks: standing at the platform first; pulling out to the tunnel; gliding in from the other tunnel; standing after. */
	private static final int WAIT = 30, OUT = 110, IN = 100, REST = 20;
	/**
	 * (0.79) The ride (tools/trainride.py): the middle of its deck across the room and its top over the grass; where
	 * you're kept while it runs (on a clear strip of grass south of it, under the camera, unseen); the camera's hold at
	 * either end, in from the room's ends; how far past the camera the train's out of the picture (half the picture at
	 * the farthest zoom, and half the train); the train's speed, blocks a tick.
	 */
	private static final double RIDE_Z = 47.5, RIDE_Y = 8.0, KEEP_Z = 58.5, HOLD = 40, OUT_OF_SHOT = 36, SPEED = 2.0;
	/** (0.79) The ride's own level: open sky, the world's time of day. */
	public static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> LEVEL = net.minecraft.resources.ResourceKey.create(
			net.minecraft.core.registries.Registries.DIMENSION, com.insidethecube.retromon.Retromon.id("ride"));
	/**
	 * (0.78) In a station (rooms73.js, from its corner): where the OFFICER stands at his gate, and aside (east of it,
	 * facing it); (0.79) the way you walk through the gate's gap onto the train (to its middle door), and the way off it
	 * and out past the barrier; the gate's gap (x) and the rail's line (z: nobody past it but on their way to a train).
	 */
	private static final double[] POST = {10.0, 7.7}, ASIDE = {12.9, 8.3};
	private static final double[][] ON = {{10.0, 8.7}, {10.0, 6.0}, {11.1, 4.6}, {11.1, 3.7}};
	private static final double[][] OFF_TRAIN = {{11.1, 3.7}, {11.1, 4.6}, {10.0, 6.0}, {10.0, 8.7}, {10.0, 10.2}};
	private static final double GAP0 = 9.3, GAP1 = 10.7, RAIL_Z = 7.3;

	private enum Phase { BOARD, DEPART, RIDE, ARRIVE, ALIGHT, GREET }

	private static final class Ride {
		final End from, to;
		Phase phase = Phase.BOARD;
		int t, train = -1;
		/** (0.79) Which point of the walk on or off you're making for, and how long you've been making for it. */
		int leg, legT;
		/** (0.79) The ride: where the train is, and which way it goes (+1 left to right, -1 right to left). */
		double rideX;
		int rideDir;
		/**
		 * (0.87.2) The ride's train itself (not found again by its number each tick: just put in the ride's level, it
		 * isn't always found by it at first), and how many times it's been put back.
		 */
		WorldMon rideTrain;
		int respawns;
		Ride(End from, End to) {
			this.from = from;
			this.to = to;
		}
	}

	private static final Map<UUID, Ride> RIDES = new HashMap<>();

	public static boolean riding(ServerPlayer p) {
		return RIDES.containsKey(p.getUUID());
	}

	private static End endOf(String officer) {
		if (GOLDENROD.officer().equals(officer)) return GOLDENROD;
		if (SAFFRON.officer().equals(officer)) return SAFFRON;
		return null;
	}

	private static End endOfRoom(String room) {
		if (GOLDENROD.room().equals(room)) return GOLDENROD;
		if (SAFFRON.room().equals(room)) return SAFFRON;
		return null;
	}

	/** The OFFICER at a station's gate. */
	public static boolean talk(ServerPlayer p, Npc n) {
		End from = endOf(n.key());
		if (from == null) return false;
		End to = from == GOLDENROD ? SAFFRON : GOLDENROD;
		CompoundTag t = Game.yesNo();
		t.putString("who", "OFFICER");
		Game.dialogue(p, n, "magnet_train", List.of("We'll soon depart " + from.city() + " for " + to.city() + ".", "Are you coming aboard?"), t);
		return true;
	}

	/** YES or NO to the OFFICER. */
	public static boolean answer(ServerPlayer p, String mode, CompoundTag t, Npc n) {
		if (!mode.equals("magnet_train")) return false;
		boolean yes = t.getBooleanOr("answered", false) ? t.getIntOr("choice", 1) == 0 : t.getBooleanOr("yes", false);
		End from = n == null ? null : endOf(n.key());
		if (!yes || from == null) {
			Game.dialogue(p, n, "talk", List.of("We hope to see you again."));
			return true;
		}
		Game.dialogue(p, n, "magnet_train_go", List.of("Right this way, please."));
		return true;
	}

	/**
	 * "Right this way, please." read: (0.79) he walks over out of the way, and you walk through the gate and onto the
	 * train.
	 */
	public static boolean onBoard(ServerPlayer p, String mode, Npc n) {
		if (!mode.equals("magnet_train_go")) return false;
		End from = n == null ? null : endOf(n.key());
		if (from == null || riding(p)) return true;
		Ride r = new Ride(from, from == GOLDENROD ? SAFFRON : GOLDENROD);
		RIDES.put(p.getUUID(), r);
		Interiors.Room st = Interiors.room(from.room());
		if (st != null) n.walkHome(st.ox() + ASIDE[0], st.oy(), st.oz() + ASIDE[1], 90F);
		return true;
	}

	/**
	 * (0.79) Nobody through the gate's gap unless the OFFICER's seeing them to a train: back from the rail, quietly.
	 * True when you were moved.
	 */
	public static boolean gate(ServerPlayer p) {
		if (riding(p) || !Interiors.in(p)) return false;
		Interiors.Room st = Interiors.roomAt(p.getX());
		if (st == null || endOfRoom(st.id()) == null) return false;
		double lx = p.getX() - st.ox(), lz = p.getZ() - st.oz();
		if (lz >= RAIL_Z + 0.35 || lz < 0 || lx < GAP0 - 0.6 || lx > GAP1 + 0.6) return false;
		p.teleportTo(p.getX(), p.getY(), st.oz() + RAIL_Z + 0.75);
		p.setDeltaMovement(Vec3.ZERO);
		return true;
	}

	/** Out on the line: the train at its platform, about to pull out (the camera with it). */
	private static void depart(ServerPlayer p, Ride r) {
		Interiors.fadeThen(p, () -> {
			// (The OFFICER back at his gate, behind you.)
			officerHome(p, r.from);
			ServerLevel world = p.level().getServer().overworld();
			if (p.level() != world) Game.leavingLevel(p);
			Vec3 h = r.from.hall();
			p.setInvisible(true);
			p.teleportTo(world, h.x, h.y, h.z, java.util.Set.of(), 0F, 30F, true);
			p.setDeltaMovement(Vec3.ZERO);
			r.phase = Phase.DEPART;
			r.t = 0;
			r.train = spawn(world, r.from, r.from.stopX());
			send(p, r, r.from, r.from.stopX(), r.from.mouthX());
		});
	}

	/** (0.78) Out of the ride: the other city's tunnel, the train coming out of it. */
	private static void arriveOutside(ServerPlayer p, Ride r) {
		Interiors.fadeThen(p, () -> {
			if (train(p, r) != null) train(p, r).discard();
			r.rideTrain = null;
			// ((0.87.2) And any other train left in the ride's level, should one put back have turned up again.)
			ServerLevel rl = rideLevel(p);
			Interiors.Room rr = Interiors.room("magnet_train_ride");
			if (rl != null && rr != null)
				for (WorldMon o : rl.getEntitiesOfClass(WorldMon.class, new AABB(rr.ox() - 4, rr.oy() - 8, rr.oz() - 4, rr.ox() + rr.w() + 4, rr.oy() + 40, rr.oz() + rr.d() + 4),
						o -> o.key().startsWith("train:")))
					o.discard();
			ServerLevel world = p.level().getServer().overworld();
			if (p.level() != world) Game.leavingLevel(p);
			Vec3 h = r.to.hall();
			p.setInvisible(true);
			p.teleportTo(world, h.x, h.y, h.z, java.util.Set.of(), 0F, 30F, true);
			p.setDeltaMovement(Vec3.ZERO);
			r.phase = Phase.ARRIVE;
			r.t = 0;
			double start = r.to.wallX() + r.to.toTunnel() * HALF;
			r.train = spawn(world, r.to, start);
			send(p, r, r.to, r.to.stopX(), r.to.mouthX());
		});
	}

	/** (0.79) The ride's level, or null (an older world without it: straight on to the other end). */
	private static ServerLevel rideLevel(ServerPlayer p) {
		return p.level().getServer().getLevel(LEVEL);
	}

	/**
	 * (0.78) Into the ride between the tunnels: (0.79) the way you left (out of SAFFRON to the west, so right to left; out
	 * of GOLDENROD to the east, left to right), the train coming in from off the edge, the camera waiting for it.
	 */
	private static void ride(ServerPlayer p, Ride r) {
		Interiors.fadeThen(p, () -> {
			if (train(p, r) != null) train(p, r).discard();
			Interiors.Room ride = Interiors.room("magnet_train_ride");
			ServerLevel lv = rideLevel(p);
			r.rideDir = r.from.toTunnel() > 0 ? 1 : -1;
			double camStart = r.rideDir > 0 ? HOLD : (ride == null ? 0 : ride.w() - HOLD);
			p.setInvisible(true);
			if (ride == null || lv == null || !Interiors.put(p, lv, ride, camStart, 0, KEEP_Z, 180F)) {
				// (No ride: straight on to the other end.)
				r.train = -1;
				arriveOutside(p, r);
				return;
			}
			r.phase = Phase.RIDE;
			r.t = 0;
			r.respawns = 0;
			r.rideX = camStart - r.rideDir * OUT_OF_SHOT;
			rideTrain(p, lv, ride, r, camStart);
		});
	}

	/**
	 * (0.79) The ride's train, where it's got to (r.rideX), and the camera told to go with it: held at the start while it
	 * comes in, along with it through the middle, held at the end as it goes off the other side (and there till the
	 * screen's faded). (0.87.2) Also used to put it back if it's gone missing.
	 */
	private static WorldMon rideTrain(ServerPlayer p, ServerLevel lv, Interiors.Room ride, Ride r, double camAt) {
		lv.getChunk(BlockPos.containing(ride.ox() + r.rideX, ride.oy() + RIDE_Y, ride.oz() + RIDE_Z));
		WorldMon w = Game.placeMon(lv, "magnet_train", "train:magnet", ride.ox() + r.rideX, ride.oy() + RIDE_Y, ride.oz() + RIDE_Z, r.rideDir > 0 ? 90F : 270F);
		if (w != null) {
			w.setNoGravity(true);
			w.setNoAi(true);
			w.noPhysics = true;
		}
		r.rideTrain = w;
		r.train = w == null ? -1 : w.getId();
		CompoundTag t = new CompoundTag();
		t.putBoolean("on", true);
		t.putInt("train", r.train);
		t.putDouble("x0", ride.ox() + HOLD);
		t.putDouble("x1", ride.ox() + ride.w() - HOLD);
		t.putDouble("start", ride.ox() + camAt);
		t.putDouble("y", ride.oy() + RIDE_Y);
		t.putDouble("z", ride.oz() + RIDE_Z);
		t.putDouble("wall", 0);
		t.putInt("dir", 0);
		Net.send(p, "ride", t);
		return w;
	}

	/** (0.78) A station's OFFICER, if he's about. */
	private static Npc officer(ServerPlayer p, End e) {
		Npc n = null;
		for (Npc o : p.level().getEntitiesOfClass(Npc.class, p.getBoundingBox().inflate(32), o -> e.officer().equals(o.key()))) n = o;
		return n;
	}

	/** (0.78) Someone in a station put at a spot (from its corner), facing that way, kept there (while the screen's dark). */
	private static void stand(Npc n, Interiors.Room r, double x, double z, float yaw) {
		if (n == null) return;
		n.getNavigation().stop();
		n.teleportTo(r.ox() + x, r.oy(), r.oz() + z);
		n.setFacing(yaw);
		n.rehome(BlockPos.containing(r.ox() + x, r.oy(), r.oz() + z));
	}

	/** (0.78) A station's OFFICER back at his gate, facing the hall (while the screen's dark). */
	private static void officerHome(ServerPlayer p, End e) {
		Interiors.Room st = Interiors.room(e.room());
		if (st != null) stand(officer(p, e), st, POST[0], POST[1], 0F);
	}

	/**
	 * (0.79) Walking a way through a station (points from its corner) on your own feet: the client walks you to each
	 * point in turn (as it walks you after the PEWTER GYM's guide). True once you're at its end; if something holds you
	 * up for long, you're set on the point and go on.
	 */
	private static boolean walk(ServerPlayer p, Ride r, String room, double[][] way) {
		Interiors.Room st = Interiors.room(room);
		if (st == null || r.leg >= way.length) return true;
		double[] at = way[r.leg];
		double x = st.ox() + at[0], z = st.oz() + at[1];
		double dx = x - p.getX(), dz = z - p.getZ();
		r.legT++;
		if (dx * dx + dz * dz < 0.3 * 0.3 || r.legT > 60) {
			if (r.legT > 60) p.teleportTo(x, p.getY(), z);
			r.leg++;
			r.legT = 0;
			if (r.leg >= way.length) {
				CompoundTag stop = new CompoundTag();
				stop.putDouble("x", p.getX());
				stop.putDouble("z", p.getZ());
				stop.putInt("ticks", 1);
				Net.send(p, "follow", stop);
				return true;
			}
			at = way[r.leg];
			x = st.ox() + at[0];
			z = st.oz() + at[1];
		}
		if (r.legT % 3 == 0) {
			CompoundTag f = new CompoundTag();
			f.putDouble("x", x);
			f.putDouble("z", z);
			f.putInt("ticks", 8);
			Net.send(p, "follow", f);
		}
		return false;
	}

	/** The train on the line at x (its middle), facing along it. */
	private static int spawn(ServerLevel world, End e, double x) {
		// (Its chunks there, whether or not you've come this way yet.)
		world.getChunk(BlockPos.containing(x, e.y(), e.z()));
		WorldMon w = Game.placeMon(world, "magnet_train", "train:magnet", x, e.y(), e.z(), 90F);
		if (w == null) return -1;
		w.setNoGravity(true);
		w.setNoAi(true);
		w.noPhysics = true;
		return w.getId();
	}

	private static WorldMon train(ServerPlayer p, Ride r) {
		if (r.rideTrain != null && !r.rideTrain.isRemoved()) return r.rideTrain;
		return r.train >= 0 && p.level().getEntity(r.train) instanceof WorldMon w ? w : null;
	}

	/** The client's camera: follow the train (its entity), held between the station and the tunnel's mouth. */
	private static void send(ServerPlayer p, Ride r, End e, double a, double b) {
		CompoundTag t = new CompoundTag();
		t.putBoolean("on", true);
		t.putInt("train", r.train);
		t.putDouble("x0", Math.min(a, b));
		t.putDouble("x1", Math.max(a, b));
		t.putDouble("start", a);
		t.putDouble("y", e.y());
		t.putDouble("z", e.z());
		// ((0.74) The tunnel's dark back here: the train's cut off past it, so it's gone into the dark.)
		t.putDouble("wall", e.wallX());
		t.putInt("dir", e.toTunnel());
		Net.send(p, "ride", t);
	}

	/** Every tick while you ride: true (nothing else about where you are applies). */
	public static boolean tick(ServerPlayer p) {
		Ride r = RIDES.get(p.getUUID());
		if (r == null) return false;
		// Still: the bars of a cutscene, your keys not moving you (your feet do, walking on and off).
		if (p.level().getServer().getTickCount() % 5 == 0) {
			CompoundTag hold = new CompoundTag();
			hold.putInt("ticks", 12);
			Net.send(p, "hold", hold);
		}
		if (Interiors.busy(p)) return true;
		r.t++;
		switch (r.phase) {
			case BOARD -> {
				// (0.79) The OFFICER walks over out of the way; then you through the gate's gap, across the platform and to
				// the train's door; then out on the line.
				if (r.t > 8 && walk(p, r, r.from.room(), ON) || r.t > 500) {
					r.t = Integer.MIN_VALUE / 2;
					depart(p, r);
				}
			}
			case DEPART -> {
				End e = r.from;
				double end = e.wallX() + e.toTunnel() * HALF, d = Math.abs(end - e.stopX());
				double k = Math.max(0, r.t - WAIT) / (double) OUT;
				WorldMon w = train(p, r);
				if (w != null) w.setPos(e.stopX() + e.toTunnel() * d * k * k, e.y(), e.z());
				if (r.t >= WAIT + OUT) {
					// Into the tunnel and gone: the ride between the tunnels next.
					r.t = Integer.MIN_VALUE / 2;
					ride(p, r);
				}
			}
			case RIDE -> {
				// (0.79) Across at a steady speed the way you left; you (unseen) kept under the camera, so everything round
				// it is there; off the far edge, the screen fades.
				Interiors.Room ride = Interiors.room("magnet_train_ride");
				WorldMon w = train(p, r);
				// ((0.87.2, John's 13:07: SAFFRON to GOLDENROD "didn't do the middle animation. It just kind of like came
				// up and then went off instantly") The train gone missing (its patch of the ride's level not loaded yet,
				// just after you've come into it): put back where it's got to, and on, rather than straight to the end.)
				if (ride != null && w == null && r.respawns < 5 && p.level() instanceof ServerLevel here && here.dimension() == LEVEL) {
					r.respawns++;
					w = rideTrain(p, here, ride, r, Math.max(HOLD, Math.min(ride.w() - HOLD, r.rideX)));
				}
				if (ride == null || w == null) {
					r.t = Integer.MIN_VALUE / 2;
					arriveOutside(p, r);
					return true;
				}
				// (Its patch of the level, and the next along the way it goes, kept loaded as it goes.)
				if (p.level() instanceof ServerLevel here) {
					here.getChunk(BlockPos.containing(ride.ox() + r.rideX, ride.oy() + RIDE_Y, ride.oz() + RIDE_Z));
					here.getChunk(BlockPos.containing(ride.ox() + r.rideX + r.rideDir * 16, ride.oy() + RIDE_Y, ride.oz() + RIDE_Z));
				}
				r.rideX += r.rideDir * SPEED;
				w.setPos(ride.ox() + r.rideX, ride.oy() + RIDE_Y, ride.oz() + RIDE_Z);
				double cam = Math.max(HOLD, Math.min(ride.w() - HOLD, r.rideX));
				if (p.level() instanceof ServerLevel lv) p.teleportTo(lv, ride.ox() + cam, ride.oy(), ride.oz() + KEEP_Z, java.util.Set.of(), 180F, 30F, true);
				p.setDeltaMovement(Vec3.ZERO);
				boolean gone = r.rideDir > 0 ? r.rideX > ride.w() - HOLD + OUT_OF_SHOT : r.rideX < HOLD - OUT_OF_SHOT;
				if (gone || r.t > 400) {
					r.t = Integer.MIN_VALUE / 2;
					arriveOutside(p, r);
				}
			}
			case ARRIVE -> {
				End e = r.to;
				double start = e.wallX() + e.toTunnel() * HALF, d = Math.abs(e.stopX() - start);
				double k = Math.min(1, r.t / (double) IN);
				WorldMon w = train(p, r);
				if (w != null) w.setPos(start - e.toTunnel() * d * (1 - (1 - k) * (1 - k)), e.y(), e.z());
				if (r.t >= IN + REST) {
					// Off the train, inside the station: at its door, the OFFICER stood aside out of the way.
					r.t = Integer.MIN_VALUE / 2;
					Interiors.fadeThen(p, () -> {
						if (train(p, r) != null) train(p, r).discard();
						CompoundTag off = new CompoundTag();
						off.putBoolean("on", false);
						Net.send(p, "ride", off);
						r.phase = Phase.ALIGHT;
						r.t = 0;
						r.leg = 1;
						r.legT = 0;
						Interiors.go(p, Interiors.room(e.room()), OFF_TRAIN[0][0], OFF_TRAIN[0][1], 0F, false);
						p.setInvisible(false);
					});
				}
			}
			case ALIGHT -> {
				// The OFFICER out of the way (he's there once the room's made), you off the train and out past the barrier.
				Interiors.Room st = Interiors.room(r.to.room());
				if (st != null && r.t <= 2) stand(officer(p, r.to), st, ASIDE[0], ASIDE[1], 270F);
				if (r.t > 6 && walk(p, r, r.to.room(), OFF_TRAIN)) {
					r.phase = Phase.GREET;
					r.t = 0;
					// (0.79) He walks back over to his gate.
					Npc n = officer(p, r.to);
					if (n != null && st != null) n.walkHome(st.ox() + POST[0], st.oy(), st.oz() + POST[1], 0F);
				}
			}
			case GREET -> {
				Npc n = officer(p, r.to);
				// Back at his gate (a few moments at most), turned to you (you to him); then his word.
				if (r.t >= 8 && (n == null || !n.walkingHome()) || r.t > 100) {
					RIDES.remove(p.getUUID());
					if (n != null) n.setFacing(n.yawTo(p));
					if (n != null && p.level() instanceof ServerLevel lv) {
						float yaw = (float) Math.toDegrees(Math.atan2(-(n.getX() - p.getX()), n.getZ() - p.getZ()));
						p.teleportTo(lv, p.getX(), p.getY(), p.getZ(), java.util.Set.of(), yaw, 30F, true);
					}
					Game.dialogue(p, n, "talk", List.of("We have arrived in " + r.to.city() + ".", "We hope to see you again."));
				}
			}
		}
		return true;
	}

	/** Gone mid-ride (left the game): the train away, you back to being seen. */
	public static void left(ServerPlayer p) {
		Ride r = RIDES.remove(p.getUUID());
		if (r == null) return;
		WorldMon w = train(p, r);
		if (w != null) w.discard();
		p.setInvisible(false);
	}

	/** A train left on the line by a game closed mid-ride: taken away when no one's riding. */
	public static void sweep(ServerPlayer p) {
		if (!RIDES.isEmpty() || Interiors.in(p)) return;
		AABB box = p.getBoundingBox().inflate(96, 32, 96);
		for (WorldMon w : p.level().getEntitiesOfClass(WorldMon.class, box, w -> w.key().startsWith("train:"))) w.discard();
	}

	/**
	 * (0.79) In the ride's level at all, not riding (a game saved mid-ride and loaded): back to GOLDENROD's station, by
	 * its gate. True when you were moved.
	 */
	public static boolean strayed(ServerPlayer p) {
		if (riding(p) || p.level().dimension() != LEVEL) return false;
		p.setInvisible(false);
		Interiors.Room st = Interiors.room(GOLDENROD.room());
		if (st != null) Interiors.go(p, st, 10.0, 10.2, 180F, false);
		CompoundTag off = new CompoundTag();
		off.putBoolean("on", false);
		Net.send(p, "ride", off);
		return true;
	}
}
