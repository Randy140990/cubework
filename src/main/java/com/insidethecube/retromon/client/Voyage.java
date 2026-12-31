package com.insidethecube.retromon.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * (0.90) A crossing by ship as you see it (game/Ferry.java): the look at the ship, the camera going along John's own
 * build of her so she seems to glide by, smoke at her funnels; and the crossing drawn on the TOWN MAP, a little white
 * ship leaving its wake from one harbour to the other. The S.S. AQUA's song plays till you're ashore.
 */
public final class Voyage {
	private Voyage() {}

	private static final RandomSource RNG = RandomSource.create();

	/** The look at the ship: on, how far through (ticks at the game's speed), how long; the camera's run and its side. */
	private static boolean shot;
	private static float at, atOld;
	private static int ticks = 1;
	/** Whether the game's been told this part's been seen. */
	private static boolean said;
	private static Vec3 a = Vec3.ZERO, b = Vec3.ZERO, funnel;
	private static double back, pitch;
	private static float yaw;
	/** Coming in (she slows) or going out (she gathers way). */
	private static boolean in;
	private static String name = "";

	/** The crossing on the map: on, its half (0 the first, 1 the second), the harbours' names and where they are. */
	private static boolean map;
	private static int half;
	private static String from = "", to = "";
	private static double x0, z0, x1, z1;
	private static boolean song;

	public static boolean shotOn() {
		return shot;
	}

	public static boolean mapOn() {
		return map;
	}

	public static void set(CompoundTag t) {
		String kind = t.getStringOr("kind", "off");
		shot = false;
		map = false;
		at = atOld = 0;
		said = false;
		ticks = Math.max(1, t.getIntOr("ticks", 1));
		switch (kind) {
			case "shot" -> {
				shot = true;
				a = new Vec3(t.getDoubleOr("ax", 0), t.getDoubleOr("ay", 0), t.getDoubleOr("az", 0));
				b = new Vec3(t.getDoubleOr("bx", 0), t.getDoubleOr("by", 0), t.getDoubleOr("bz", 0));
				back = t.getDoubleOr("back", 60);
				pitch = t.getDoubleOr("pitch", Adventure.PITCH);
				yaw = t.getFloatOr("yaw", Adventure.YAW);
				in = t.getBooleanOr("in", false);
				name = t.getStringOr("name", "");
				funnel = t.contains("fx") ? new Vec3(t.getDoubleOr("fx", 0), t.getDoubleOr("fy", 0), t.getDoubleOr("fz", 0)) : null;
				tune(true);
			}
			case "map" -> {
				map = true;
				half = t.getIntOr("half", 0);
				from = t.getStringOr("from", "");
				to = t.getStringOr("to", "");
				x0 = t.getIntOr("x0", 0);
				z0 = t.getIntOr("z0", 0);
				x1 = t.getIntOr("x1", 0);
				z1 = t.getIntOr("z1", 0);
				tune(true);
			}
			default -> {
				if (t.getBooleanOr("ashore", false)) tune(false);
			}
		}
	}

	/** Left the game: nothing of a crossing kept. */
	public static void clear() {
		shot = false;
		map = false;
		song = false;
	}

	private static void tune(boolean on) {
		if (on && !song) Music.play("ss_aqua");
		else if (!on && song) Music.resumePlace();
		song = on;
	}

	public static void tick(Minecraft mc) {
		if (!shot && !map) return;
		atOld = at;
		// (Not begun till the iris opens on it: the place may still be coming in.)
		if (Hud.shut() || mc.level == null) return;
		at = Math.min(ticks, at + Math.max(1, Adventure.speed));
		if (at >= ticks && !said) {
			// Seen it: the game goes on (server's Ferry).
			said = true;
			net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new com.insidethecube.retromon.game.Net.Act("voyage_seen", new CompoundTag()));
		}
		if (!shot || funnel == null) return;
		// Her funnels' smoke, trailing off behind her.
		for (int i = 0; i < 2; i++)
			mc.level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, funnel.x + (RNG.nextDouble() - 0.5) * 5, funnel.y, funnel.z + (RNG.nextDouble() - 0.5) * 2, 0, 0.06, 0);
	}

	/** Whether the land along her run is in (not only on its way), so the look at her can begin. */
	static boolean there(Minecraft mc) {
		if (!shot || mc.level == null) return true;
		for (double k = 0; k <= 1; k += 0.25) {
			Vec3 t = a.lerp(b, k);
			if (!mc.level.hasChunk((int) Math.floor(t.x) >> 4, (int) Math.floor(t.z) >> 4)) return false;
		}
		return true;
	}

	private static float through(float partial) {
		return Math.max(0, Math.min(1, (atOld + (at - atOld) * partial) / ticks));
	}

	/** Where the camera is and which way it looks (as Adventure.pose gives it). */
	static double[] pose(float partial) {
		float k = through(partial);
		// (She gathers way going out; coming in she slows to a stop.)
		double e = in ? 1 - Math.pow(1 - k, 1.7) : Math.pow(k, 1.5) * 0.85 + k * 0.15;
		Vec3 t = a.lerp(b, e);
		double yr = Math.toRadians(yaw), pr = Math.toRadians(pitch);
		return new double[] {t.x + Math.sin(yr) * Math.cos(pr) * back, t.y + Math.sin(pr) * back, t.z - Math.cos(yr) * Math.cos(pr) * back, yaw, (float) pitch};
	}

	// ---------- the crossing on the map ----------

	/** How far south the ships go to be clear of both regions' coasts. */
	private static final double SOUTH = 1190;

	private static double bez(double p0, double p1, double p2, double p3, double t) {
		double u = 1 - t;
		return u * u * u * p0 + 3 * u * u * t * p1 + 3 * u * t * t * p2 + t * t * t * p3;
	}

	private static float X(double wx, double cx, double k) {
		return (float) ((wx - cx) * k + 640);
	}

	private static float Y(double wz, double cz, double k) {
		return (float) ((wz - cz) * k + 372);
	}

	/** Under the doors' iris: the map, the route, the ship on it. */
	public static void draw(GuiGraphics g, DeltaTracker delta) {
		float partial = delta.getGameTimeDeltaPartialTick(true);
		if (shot) {
			V.fit(g.guiWidth(), g.guiHeight());
			float k = through(partial), on = Math.min(1, Math.min(k * 6, (1 - k) * 8));
			if (!name.isEmpty() && on > 0.02F) V.titleCentred(g, name, 640, 612 + (1 - on) * 10, 34, Ui.alpha(0xFFFFFFFF, on));
			return;
		}
		if (!map) return;
		V.fit(g.guiWidth(), g.guiHeight());
		float k = through(partial);
		// (The first half goes off to show the lounge; the second comes in over it.)
		float a = half == 0 ? Math.min(1, (1 - k) * 7) : Math.min(1, k * 7);
		if (a <= 0.01F) return;
		g.fill(0, 0, g.guiWidth(), g.guiHeight(), Ui.alpha(TownMap.SEA, a));
		double south = Math.max(z0, z1) > 860 ? SOUTH + 60 : SOUTH;
		double lx = Math.min(x0, x1) - 170, rx = Math.max(x0, x1) + 170, tz = Math.min(z0, z1) - 150, bz = Math.max(Math.max(z0, z1), (Math.max(z0, z1) + 3 * south) / 4) + 70;
		double z = Math.min(1.5, Math.min(1280 / Math.max(1, rx - lx), 620 / Math.max(1, bz - tz))), cx = (lx + rx) / 2, cz = (tz + bz) / 2;
		if (TownMap.ready()) {
			TownMap.upload();
			if (TownMap.overW() > 0) {
				int[] all = TownMap.all;
				Ui.blitSmooth(g, TownMap.OVERVIEW, V.x(X(all[0], cx, z)), V.y(Y(all[1], cz, z)), V.x(X(all[0] + TownMap.overW() * TownMap.OVER, cx, z)),
						V.y(Y(all[1] + TownMap.overH() * TownMap.OVER, cz, z)), 0, 1, 0, 1, Ui.alpha(0xFFFFFFFF, a));
			}
		}
		// A little darker at the edges, so the middle and the words stand out.
		V.rrv(g, -400, -400, 2080, 560, 0, Ui.alpha(0xFF12305A, a * 0.5F), Ui.alpha(0xFF12305A, 0));
		V.rrv(g, -400, 560, 2080, 560, 0, Ui.alpha(0xFF12305A, 0), Ui.alpha(0xFF12305A, a * 0.55F));
		// The route: dots all the way, and her wake, white, as far as she's got.
		float e = k * k * (3 - 2 * k), got = half == 0 ? e * 0.5F : 0.5F + e * 0.5F;
		int dots = 64;
		float px = 0, py = 0;
		for (int i = 0; i <= dots; i++) {
			double t = i / (double) dots;
			float sx = X(bez(x0, x0, x1, x1, t), cx, z), sy = Y(bez(z0, south, south, z1, t), cz, z);
			if (i > 0 && t <= got) V.line(g, px, py, sx, sy, 5, Ui.alpha(0xFFFFFFFF, a * 0.95F));
			else if (t > got && i % 2 == 0) V.ellipse(g, sx, sy, 2.6F, 2.6F, Ui.alpha(0xFFFFFFFF, a * 0.6F));
			px = sx;
			py = sy;
		}
		harbour(g, X(x0, cx, z), Y(z0, cz, z), from, a);
		harbour(g, X(x1, cx, z), Y(z1, cz, z), to, a);
		// The ship, rocking a little, her bow the way she's going.
		float sx = X(bez(x0, x0, x1, x1, got), cx, z), sy = Y(bez(z0, south, south, z1, got), cz, z);
		V.line(g, px == sx ? sx : lastX(got, cx, z), lastY(got, cz, z, south), sx, sy, 5, Ui.alpha(0xFFFFFFFF, a * 0.95F));
		ship(g, sx, sy - 6 + (float) Math.sin((atOld + partial) * 0.16) * 1.6F, x1 < x0 ? -1 : 1, a);
		String line = "TO " + to;
		float w = V.titleWidth(line, 30) + 72;
		V.pill(g, 640 - w / 2, 40, w, 58, Ui.alpha(0xFFFFFFFF, a * 0.96F));
		V.titleCentred(g, line, 640, V.capsTop(69, 30), 30, Ui.alpha(V.INK, a));
	}

	/** Where her wake's last dot is, behind her. */
	private static float lastX(float got, double cx, double z) {
		double t = Math.floor(got * 64) / 64.0;
		return X(bez(x0, x0, x1, x1, t), cx, z);
	}

	private static float lastY(float got, double cz, double z, double south) {
		double t = Math.floor(got * 64) / 64.0;
		return Y(bez(z0, south, south, z1, t), cz, z);
	}

	private static void harbour(GuiGraphics g, float x, float y, String name, float a) {
		V.rr(g, x - 11, y - 11, 22, 22, 7, Ui.alpha(0xFFFFFFFF, a));
		V.rr(g, x - 8, y - 8, 16, 16, 5, Ui.alpha(0xFFE5525C, a));
		float w = V.width(name, 17, true) + 22;
		float lx = Math.max(30, Math.min(1250 - w, x - w / 2));
		V.pill(g, lx, y - 44, w, 27, Ui.alpha(0xFFFFFFFF, a * 0.95F));
		V.centred(g, name, lx + w / 2, V.capsTop(y - 30.5F, 17), 17, Ui.alpha(V.INK, a), true);
	}

	/** Our own little ferry: a white hull with a red foot, her cabins, one blue funnel. dir: 1 to the right. */
	private static void ship(GuiGraphics g, float x, float y, int dir, float a) {
		int white = Ui.alpha(0xFFFFFFFF, a), red = Ui.alpha(0xFFD8434E, a), navy = Ui.alpha(0xFF22366B, a), pane = Ui.alpha(0xFF9FD0F2, a), cloud = Ui.alpha(0xFFF2F7FF, a * 0.8F);
		V.ellipse(g, x, y + 12, 34, 7, Ui.alpha(0xFF0E2A52, a * 0.35F));
		// Edge first, a little bigger, then the ship.
		V.poly(g, new float[] {x - dir * 33, y - 5, x + dir * 38, y - 7, x + dir * 25, y + 14, x - dir * 27, y + 14}, navy);
		V.poly(g, new float[] {x - dir * 30, y - 2, x + dir * 33, y - 4, x + dir * 26, y + 7, x - dir * 28, y + 7}, white);
		V.poly(g, new float[] {x - dir * 28, y + 7, x + dir * 26, y + 7, x + dir * 23, y + 11.5F, x - dir * 25.5F, y + 11.5F}, red);
		V.rr(g, x - 21, y - 17, 40, 14, 4, navy);
		V.rr(g, x - 19, y - 15, 36, 12, 3, white);
		for (int i = 0; i < 4; i++) V.rr(g, x - 15 + i * 8, y - 11.5F, 4.5F, 4.5F, 1.4F, pane);
		V.rr(g, x - dir * 5 - 6, y - 30, 12, 14, 3, navy);
		V.rr(g, x - dir * 5 - 4, y - 28, 8, 12, 2, Ui.alpha(0xFF3F8EDC, a));
		V.rr(g, x - dir * 5 - 4, y - 25, 8, 3, 0, white);
		for (int i = 0; i < 3; i++) {
			float q = ((atOld * 0.05F + i / 3F) % 1F);
			V.ellipse(g, x - dir * (5 + q * 26), y - 32 - q * 10, 3 + q * 6, 2.6F + q * 5, Ui.alpha(cloud, a * (1 - q) * 0.8F));
		}
	}
}
