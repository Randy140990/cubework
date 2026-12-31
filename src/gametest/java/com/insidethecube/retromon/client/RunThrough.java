package com.insidethecube.retromon.client;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.insidethecube.retromon.game.Backstage;
import com.insidethecube.retromon.game.Backstage.Stop;
import com.insidethecube.retromon.game.Backstage.Way;
import com.insidethecube.retromon.game.Game;
import com.insidethecube.retromon.game.Net;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Retromon played through by itself in a real 1.21.11 client on the build server (never in the mod): every way between
 * rooms walked with the keys, at TAB's 1x and 8x; the story's scenes, battles and badges; the ships and the train; and
 * pictures of all of it to look at. RETROMON_RUN says which part: "ways 0 4 8", "story 88 99", "travel", "battles", "screens".
 * John's own map isn't here (it stays off the public repository), so outside there's only flat ground.
 */
public final class RunThrough implements FabricClientGameTest {
	private static final Logger LOG = LoggerFactory.getLogger("runthrough");
	private final long began = System.currentTimeMillis();
	private ClientGameTestContext ctx;
	private TestSingleplayerContext sp;
	private int fails, passes, pictures;
	private long limit = 60;

	interface On<T> {
		T on(ServerPlayer p) throws Exception;
	}

	interface Do {
		void on(ServerPlayer p) throws Exception;
	}

	@Override
	public void runTest(ClientGameTestContext c) {
		ctx = c;
		String run = System.getenv("RETROMON_RUN");
		String[] a = (run == null || run.isBlank() ? "screens" : run.trim()).split(" ");
		String mins = System.getenv("RETROMON_MINUTES");
		if (mins != null && !mins.isBlank()) limit = Long.parseLong(mins.trim());
		boolean small = a[0].equals("ways");
		ctx.getInput().resizeWindow(small ? 640 : 1280, small ? 360 : 720);
		ctx.waitTicks(3);
		ctx.runOnClient(mc -> {
			mc.options.renderDistance().set(small ? 3 : 6);
			mc.options.enableVsync().set(false);
			mc.options.framerateLimit().set(260);
			IntroScreen.minecraftTitle = true;
		});
		say("part: " + String.join(" ", a));
		TestWorldSave save;
		try (TestSingleplayerContext first = ctx.worldBuilder().create()) {
			save = first.getWorldSave();
		}
		try {
			// A Retromon save, as the game makes one (its marker), so it's the real thing from the start.
			Files.writeString(save.getSaveDirectory().resolve(Game.MARKER), "{\"version\":3,\"player\":\"SAM\"}");
		} catch (java.io.IOException e) {
			throw new RuntimeException(e);
		}
		try (TestSingleplayerContext s = save.open()) {
			sp = s;
			ctx.waitTicks(40);
			say("in: " + srv(Backstage::state) + ", screen " + screen());
			part(a);
		}
		say("RESULT " + String.join(" ", a) + ": " + passes + " passed, " + fails + " to look at, " + pictures + " pictures, "
				+ (System.currentTimeMillis() - began) / 60000 + " minutes");
	}

	private void part(String[] a) {
		try {
			switch (a[0]) {
				case "ways" -> ways(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]));
				case "story" -> story(Integer.parseInt(a[1]), Integer.parseInt(a[2]));
				case "travel" -> travel();
				case "battles" -> battles();
				case "screens" -> screens();
				case "field" -> field();
				default -> say("no part called " + a[0]);
			}
		} catch (Late e) {
			say("OUT OF TIME " + e.getMessage());
		}
	}

	// ---------- helpers ----------

	private static final class Late extends RuntimeException {
		Late(String s) {
			super(s);
		}
	}

	private void tick() {
		if (System.currentTimeMillis() - began > limit * 60_000L) throw new Late("after " + limit + " minutes");
		ctx.waitTick();
	}

	private void ticks(int n) {
		for (int i = 0; i < n; i++) tick();
	}

	private static void say(String s) {
		LOG.info("[run] {}", s);
	}

	private void ok(String s) {
		passes++;
		say("ok    " + s);
	}

	private void bad(String s) {
		fails++;
		say("LOOK  " + s);
	}

	private <T> T srv(On<T> f) {
		return sp.getServer().computeOnServer(s -> {
			try {
				return f.on(s.getPlayerList().getPlayers().getFirst());
			} catch (Exception e) {
				LOG.error("[run] on the server", e);
				return null;
			}
		});
	}

	private void at(Do f) {
		sp.getServer().runOnServer(s -> {
			try {
				f.on(s.getPlayerList().getPlayers().getFirst());
			} catch (Exception e) {
				LOG.error("[run] on the server", e);
			}
		});
	}

	private String screen() {
		return ctx.computeOnClient(mc -> mc.screen == null ? "none" : mc.screen.getClass().getSimpleName());
	}

	private void picture(String name) {
		pictures++;
		ctx.takeScreenshot("rt-" + name.replaceAll("[^A-Za-z0-9_-]", "_"));
	}

	private void press(int key) {
		ctx.getInput().pressKey(key);
	}

	/** What a conversation on the screen says, all its lines. */
	private String words() {
		return ctx.computeOnClient(mc -> {
			if (!(mc.screen instanceof DialogueScreen d)) return "";
			for (Field f : DialogueScreen.class.getDeclaredFields()) {
				try {
					f.setAccessible(true);
					Object o = f.get(d);
					if (o instanceof List<?> l && !l.isEmpty() && l.get(0) instanceof String) return String.join(" / ", l.stream().map(String::valueOf).toList());
					if (o instanceof GameScreen.TextBox t) for (Field g : GameScreen.TextBox.class.getDeclaredFields()) {
						g.setAccessible(true);
						Object q = g.get(t);
						if (q instanceof List<?> l && !l.isEmpty() && l.get(0) instanceof String) return String.join(" / ", l.stream().map(String::valueOf).toList());
					}
				} catch (ReflectiveOperationException e) {
					return "?";
				}
			}
			return "";
		});
	}

	/** Presses on through whatever's on the screen (conversations, battles, the rest), till it's been quiet a while. True if it went quiet. */
	private boolean through(int quiet, int most, String pictureOf) {
		int still = 0, shot = 0;
		String was = "", said = "", fought = "";
		for (int t = 0; t < most; t++) {
			tick();
			String s = screen();
			boolean fight = Boolean.TRUE.equals(srv(Backstage::battling)), scene = Boolean.TRUE.equals(srv(Backstage::playing));
			if (fight && !s.equals("BattleScreen") && s.equals("none")) {
				still = 0;
				continue;
			}
			if (s.equals("none") && !fight && !scene && !Boolean.TRUE.equals(srv(Backstage::busy))) {
				if (++still >= quiet) return true;
				continue;
			}
			still = 0;
			if (!s.equals(was)) {
				was = s;
				if (s.equals("BattleScreen")) {
					fought = srv(Backstage::easy);
					say("      battle: " + fought);
				}
				if (pictureOf != null && !s.equals("none") && shot < 10) {
					ticks(s.equals("BattleScreen") ? 70 : 8);
					picture(pictureOf + "-" + ++shot + "-" + s.replace("Screen", ""));
				}
			}
			if (s.equals("DialogueScreen")) {
				String w = words();
				if (!w.equals(said) && !w.isEmpty()) {
					said = w;
					say("      says: " + (w.length() > 150 ? w.substring(0, 150) + "..." : w));
				}
			}
			if (t % 3 != 0) continue;
			switch (s) {
				case "none", "EvolutionScreen" -> {
					if (s.equals("EvolutionScreen")) press(GLFW.GLFW_KEY_SPACE);
				}
				case "NicknameScreen" -> press(GLFW.GLFW_KEY_X);
				case "PauseScreen" -> press(GLFW.GLFW_KEY_ESCAPE);
				default -> press(GLFW.GLFW_KEY_SPACE);
			}
		}
		return false;
	}

	/** Everything on the screen put away. */
	private void clear() {
		for (int i = 0; i < 40 && !screen().equals("none"); i++) {
			press(i % 2 == 0 ? GLFW.GLFW_KEY_X : GLFW.GLFW_KEY_SPACE);
			ticks(2);
		}
		if (Boolean.TRUE.equals(srv(Backstage::battling))) at(Backstage::stopBattle);
		at(Backstage::reel);
		ctx.runOnClient(mc -> {
			if (mc.screen != null) mc.setScreen(null);
			GameScreen.resume = null;
			BattleScreen.current = null;
			// (Its stage too, or you're held still and looking at the last battle.)
			if (BattleScene.staged()) BattleScene.end();
		});
		ticks(2);
	}

	private void speed(int k) {
		ctx.runOnClient(mc -> {
			Adventure.speed = k;
			CompoundTag t = new CompoundTag();
			t.putInt("times", k);
			ClientPlayNetworking.send(new Net.Act("speed", t));
		});
		ticks(3);
	}

	// ---------- every way between rooms ----------

	private static float yaw(char c) {
		return switch (c) {
			case 'n' -> 180F;
			case 's' -> 0F;
			case 'e' -> -90F;
			default -> 90F;
		};
	}

	private void hold(char c, boolean down) {
		java.util.function.Function<Options, KeyMapping> k = switch (c) {
			case 'n' -> o -> o.keyUp;
			case 's' -> o -> o.keyDown;
			case 'e' -> o -> o.keyRight;
			default -> o -> o.keyLeft;
		};
		if (down) ctx.getInput().holdKey(k);
		else ctx.getInput().releaseKey(k);
	}

	private void ways(int part, int of, int speed) {
		at(Backstage::begin);
		ticks(10);
		clear();
		at(Backstage::allDone);
		ticks(30);
		clear();
		speed(speed);
		List<String> rooms = srv(p -> Backstage.rooms());
		int tried = 0, pics = 0;
		for (int i = part; i < rooms.size(); i += of) {
			String id = rooms.get(i);
			at(p -> Backstage.enter(p, id));
			ticks(3);
			clear();
			List<String> none = new ArrayList<>();
			List<Way> ways = srv(p -> Backstage.ways(p, id, none));
			for (String n : none) bad("nowhere to stand before " + n);
			Map<Integer, List<Way>> by = new LinkedHashMap<>();
			if (ways != null) for (Way w : ways) by.computeIfAbsent(w.index(), k -> new ArrayList<>()).add(w);
			for (List<Way> tries : by.values()) {
				String why = null;
				Way last = null;
				for (Way w : tries) {
					last = w;
					why = way(w, speed);
					if (why == null || why.startsWith("!")) break;
				}
				tried++;
				if (why == null) passes++;
				else {
					bad((why.startsWith("!") ? why.substring(1) : why) + ": " + last.name() + ", from " + r1(last.x()) + "," + r1(last.y()) + "," + r1(last.z()) + " holding " + last.hold());
					if (pics++ < 12) picture("way-" + last.room() + "-" + last.index());
				}
			}
			if (i / of % 10 == 0) say("room " + i + " of " + rooms.size() + ", " + tried + " ways tried, " + fails + " to look at");
		}
		say(tried + " ways tried at " + speed + "x");
	}

	private static double r1(double v) {
		return Math.round(v * 10) / 10.0;
	}

	/** Null when it goes where it should and leaves you standing there; else what went wrong ("!" first: no use trying it from elsewhere). */
	private String way(Way w, int speed) {
		at(p -> {
			Backstage.put(p, w.room(), w.x(), w.y(), w.z(), yaw(w.hold()));
			Backstage.cool(p, 0);
		});
		ticks(2);
		if (!screen().equals("none")) clear();
		// (Nobody's been holding a key since before they were put here.)
		ctx.runOnClient(mc -> Adventure.backOff = null);
		if (speed > 1) ctx.getInput().holdShift();
		hold(w.hold(), true);
		String now = w.room();
		StringBuilder trail = new StringBuilder();
		boolean moved = false, asked = false;
		double[] a = null;
		int t = 0;
		for (; t < 75 && !moved && !asked; t++) {
			tick();
			now = srv(Backstage::where);
			moved = !now.equals(w.room());
			if (!moved && w.room().equals(w.to())) {
				a = srv(Backstage::at);
				moved = Math.hypot(a[0] - w.tx(), a[2] - w.tz()) < 1.3 && Math.hypot(w.x() - w.tx(), w.z() - w.tz()) > 1.6;
			}
			if (!moved && t > 1 && screen().equals("DialogueScreen")) asked = true;
		}
		String why = null;
		if (asked) {
			String said = words();
			hold(w.hold(), false);
			if (speed > 1) ctx.getInput().releaseShift();
			// (The SAFARI ZONE's warden asks for his money, and the SAILOR whether you're going ashore: as they should.)
			if (w.asks() == null && !"safari".equals(w.needs()) && !w.room().equals("ferry_lounge")) why = "!stopped by \"" + said + "\"";
			clear();
			return why;
		}
		if (!moved) {
			a = srv(Backstage::at);
			why = "went nowhere (stopped at " + r1(a[0]) + "," + r1(a[1]) + "," + r1(a[2]) + ")";
		} else if (w.to() != null && !now.equals(w.to())) why = "!led to " + now + " [" + srv(Backstage::exactly) + ", after " + t + " ticks]";
		else if (w.to() == null && w.door() != null && !now.equals("out")) why = "!led to " + now + ", not outside";
		else if (!now.equals("out")) {
			if (Boolean.TRUE.equals(srv(Backstage::wedged))) why = "!put down inside something in " + now;
			// Still holding the key down: not back again, not off the edge of anything.
			at(p -> Backstage.cool(p, 10));
			String first = now;
			for (int i = 0; i < 24 && why == null; i++) {
				tick();
				String s = srv(Backstage::where);
				if (i % 2 == 0) trail.append(' ').append(srv(Backstage::exactly).replaceAll(".*\\(|\\)", ""));
				if (!w.room().equals(first) && s.equals(w.room())) why = "!sent straight back again after " + (i + 1) + " ticks [" + trail + "]";
				String f = srv(Backstage::fallen);
				if (f != null) why = "!fell: " + f + " in " + s;
				if (screen().equals("DialogueScreen")) break;
			}
		}
		hold(w.hold(), false);
		if (speed > 1) ctx.getInput().releaseShift();
		return why;
	}

	// ---------- the story ----------

	private void story(int from, int to) {
		if (from <= 1) start();
		at(Backstage::begin);
		ticks(10);
		clear();
		List<Stop> stops = srv(p -> Backstage.stops());
		for (Stop s : stops) {
			if (s.n() < from || s.n() > to) continue;
			try {
				stop(s);
			} catch (Late e) {
				throw e;
			} catch (RuntimeException e) {
				LOG.error("[run] step " + s.n(), e);
				bad("step " + s.n() + " " + e);
			}
			clear();
		}
	}

	/** A new game from its very beginning: your room, down the stairs, out of the house. */
	private void start() {
		picture("start-0-as-it-begins");
		through(30, 1200, "start");
		say("start: " + srv(Backstage::state));
		picture("start-9-your-room");
	}

	private void stop(Stop s) {
		at(p -> Backstage.jump(p, s.n(), true));
		ticks(30);
		through(12, 200, null);
		String mark = null;
		for (String g : s.gives()) if (g.startsWith("story:j:")) mark = g.substring(6);
		say("step " + s.n() + ": " + s.in() + " -> " + s.gives() + " | " + srv(Backstage::state));
		picture("s" + s.n() + "-0");
		if (mark != null) {
			String m = mark;
			// Into the middle of where it happens, a little at a time (as you'd walk).
			for (int go = 0; go < 60 && !Boolean.TRUE.equals(srv(Backstage::playing)) && !Boolean.TRUE.equals(srv(p -> Backstage.marked(p, m))); go++) {
				double[] c = srv(Backstage::trigger);
				double[] a = srv(Backstage::at);
				if (c != null && a != null) {
					double dx = c[0] - a[0], dz = c[1] - a[2], n = Math.max(0.01, Math.hypot(dx, dz)), k = Math.min(1.2, n);
					double x = a[0] + dx / n * k, z = a[2] + dz / n * k;
					at(p -> Backstage.step(p, x, z));
				}
				ticks(6);
			}
			boolean began = Boolean.TRUE.equals(srv(Backstage::playing)) || Boolean.TRUE.equals(srv(p -> Backstage.marked(p, m)));
			if (!began) bad("step " + s.n() + ": its scene never began (" + srv(Backstage::state) + ")");
			else {
				boolean quiet = through(30, 9000, "s" + s.n());
				if (!quiet) bad("step " + s.n() + ": still going after 9000 ticks, on " + screen());
			}
		} else for (String g : s.gives()) if (g.startsWith("beat:")) for (String k : g.substring(5).split(",")) {
			if (Boolean.TRUE.equals(srv(p -> Backstage.marked(p, k)))) continue;
			if (k.endsWith("_0b") && Boolean.TRUE.equals(srv(p -> Backstage.rooms().contains(k.substring(0, k.length() - 3))))) {
				at(p -> Backstage.enter(p, k.substring(0, k.length() - 3)));
				ticks(8);
			}
			if (Boolean.TRUE.equals(srv(p -> Backstage.talk(p, k)))) {
				boolean quiet = through(30, 6000, "s" + s.n() + "-" + k);
				if (!quiet) bad("step " + s.n() + ": " + k + " still going, on " + screen());
			} else say("      nobody here called " + k);
		}
		List<String> missing = srv(p -> Backstage.missing(p, s.gives()));
		String line = "step " + s.n() + " done: " + srv(Backstage::state) + (missing == null || missing.isEmpty() ? "" : " | not got: " + missing);
		boolean needed = missing != null && missing.stream().anyMatch(g -> g.startsWith("story:j:") || g.startsWith("badge:") || s.n() >= 88 && g.startsWith("beat:"));
		if (needed) bad(line);
		else ok(line);
	}

	// ---------- the ships and the train ----------

	private void travel() {
		at(Backstage::begin);
		ticks(10);
		clear();
		at(Backstage::allDone);
		ticks(30);
		clear();
		String[][] trips = {{"vermilion", "olivine", "1"}, {"olivine", "cianwood", "1"}, {"cianwood", "vermilion", "8"}, {"vermilion", "cinnabar", "8"}, {"cinnabar", "vermilion", "1"}};
		for (String[] v : trips) {
			speed(Integer.parseInt(v[2]));
			at(p -> Backstage.sail(p, v[0], v[1]));
			String was = "", name = "ferry-" + v[0] + "-" + v[1];
			boolean landed = false;
			for (int t = 0; t < 4000; t++) {
				tick();
				String ph = srv(Backstage::voyage), where = srv(Backstage::where), now = ph + " in " + where;
				if (!now.equals(was)) {
					say(name + ": tick " + t + " " + now + ", screen " + screen());
					was = now;
					ticks(20);
					picture(name + "-" + ph + "-" + where);
					if (ph != null && ph.equals("ABOARD") && "ferry_lounge".equals(where)) {
						// A look round the lounge, then ashore.
						ticks(60);
						for (char c : new char[] {'n', 'e', 's', 'w'}) {
							hold(c, true);
							ticks(12);
							hold(c, false);
						}
						picture(name + "-lounge");
						String f = srv(Backstage::fallen);
						if (f != null) bad(name + " in the lounge: " + f);
						at(Backstage::ashore);
					}
				}
				if (!screen().equals("none") && t % 4 == 0) press(GLFW.GLFW_KEY_SPACE);
				if ("none".equals(ph) && t > 20) {
					landed = true;
					break;
				}
			}
			ticks(30);
			through(10, 300, null);
			String end = srv(Backstage::state);
			if (landed && end.startsWith("out")) ok(name + " at " + v[2] + "x: ashore, " + end);
			else bad(name + " at " + v[2] + "x: " + end);
			picture(name + "-ashore");
		}
		String[][] rides = {{"goldenrod_magnet_train_station", "1"}, {"saffron_magnet_train_station", "8"}};
		for (String[] v : rides) {
			speed(Integer.parseInt(v[1]));
			at(p -> Backstage.enter(p, v[0]));
			ticks(20);
			clear();
			picture("train-" + v[0]);
			boolean spoke = Boolean.TRUE.equals(srv(p -> Backstage.talk(p, v[0] + "_officer")));
			if (!spoke) {
				bad("train: no OFFICER in " + v[0]);
				continue;
			}
			String was = "";
			boolean off = false, rode = false;
			for (int t = 0; t < 6000; t++) {
				tick();
				String ph = srv(Backstage::train), where = srv(Backstage::where), now = ph + " in " + where;
				rode |= ph != null && !ph.equals("none");
				if (!now.equals(was)) {
					say("train from " + v[0] + ": tick " + t + " " + now + ", screen " + screen());
					was = now;
					ticks(25);
					picture("train-" + v[0].substring(0, 7) + "-" + ph + "-" + where);
				}
				if (!screen().equals("none") && t % 4 == 0) press(GLFW.GLFW_KEY_SPACE);
				if (rode && "none".equals(ph) && screen().equals("none")) {
					off = true;
					break;
				}
			}
			ticks(20);
			String end = srv(Backstage::state);
			String to = v[0].startsWith("gold") ? "saffron" : "goldenrod";
			if (off && end.startsWith(to)) ok("train from " + v[0] + " at " + v[1] + "x: " + end);
			else bad("train from " + v[0] + " at " + v[1] + "x: " + end);
			picture("train-off-" + v[0].substring(0, 7));
		}
		speed(1);
	}

	// ---------- battles as they look ----------

	private void battles() {
		at(Backstage::begin);
		ticks(10);
		clear();
		at(Backstage::allDone);
		ticks(20);
		clear();
		String[][] where = {{"violet_gym", "violet_gym_leader"}, {"azalea_gym", "azalea_gym_leader"}, {"goldenrod_gym", "goldenrod_gym_leader"}, {"ecruteak_gym", "ecruteak_gym_leader"},
				{"cianwood_gym", "cianwood_gym_leader"}, {"olivine_gym", "olivine_gym_leader"}, {"mahogany_gym", "mahogany_gym_leader"}, {"blackthorn_gym_1f", "blackthorn_gym_1f_leader"},
				{"burned_tower_1f", "wren_3"}, {"radio_tower_5f", "director_1"}, {"team_rocket_base_b3f", "vance_1"}, {"olivine_lighthouse_1f", "mara_1"}, {"goldenrod_underground", "fenn_1"},
				{"dance_theater", "wren_2"}, {"ferry_lounge", "ferry_sailor_bram"}, {"champions_room", "wren_5"}, {"silver_cave_room_3", com.insidethecube.retromon.game.Backstage.ECHO}, {"pewter_gym", "pewter_gym_0"},
				{"cerulean_gym", "cerulean_gym_0"}, {"cinnabar_gym", "cinnabar_gym_0"}, {"dark_cave_violet_entrance", "fenn_1"}, {"pokemon_mansion_1f", "pokemon_mansion_1f_0"}};
		String[] mine = {"charizard", "blastoise", "venusaur", "pidgeot", "snorlax", "gengar"};
		int n = 0;
		for (String[] w : where) {
			boolean ours = n % 2 == 0;
			ctx.runOnClient(mc -> look(ours));
			String lead = mine[n % mine.length];
			at(p -> Backstage.team(p, 62, lead, "typhlosion", "feraligatr"));
			at(p -> Backstage.enter(p, w[0]));
			ticks(25);
			clear();
			picture("b" + n + "-room-" + w[0]);
			at(p -> Backstage.fight(p, w[1]));
			boolean up = false;
			for (int t = 0; t < 900 && !up; t++) {
				tick();
				up = "MAIN".equals(mode());
				if (t % 6 == 5 && screen().equals("BattleScreen") && "PLAY".equals(mode())) press(GLFW.GLFW_KEY_SPACE);
			}
			if (!up) {
				bad("battle in " + w[0] + " with " + w[1] + ": never got to FIGHT (screen " + screen() + ", " + mode() + ")");
				picture("b" + n + "-stuck");
				clear();
				n++;
				continue;
			}
			ticks(10);
			picture("b" + n + "-main-" + w[0]);
			if (n % 3 == 1) at(p -> Backstage.status(p, true, "SLEEP", 4));
			press(GLFW.GLFW_KEY_SPACE);
			ticks(6);
			picture("b" + n + "-moves");
			press(GLFW.GLFW_KEY_SPACE);
			int shot = 0;
			boolean back = false;
			for (int t = 0; t < 1200 && !back; t++) {
				tick();
				if (t % 14 == 10 && shot < 7) picture("b" + n + "-turn-" + ++shot);
				if (t % 8 == 7 && "PLAY".equals(mode())) press(GLFW.GLFW_KEY_SPACE);
				String m = mode();
				back = t > 30 && ("MAIN".equals(m) || "PARTY".equals(m) || "ASK".equals(m) || !screen().equals("BattleScreen"));
			}
			ticks(10);
			picture("b" + n + "-after");
			if (back) ok("battle in " + w[0] + " with " + w[1] + " (" + (ours ? "our look" : "Cobblemon's") + ")");
			else bad("battle in " + w[0] + ": the turn never ended (" + mode() + ")");
			at(Backstage::stopBattle);
			ctx.runOnClient(mc -> {
				mc.setScreen(null);
				BattleScreen.current = null;
				GameScreen.resume = null;
				BattleScene.end();
			});
			ticks(10);
			clear();
			n++;
		}
	}

	private String mode() {
		return ctx.computeOnClient(mc -> {
			if (!(mc.screen instanceof BattleScreen b)) return "none";
			try {
				Field f = BattleScreen.class.getDeclaredField("mode");
				f.setAccessible(true);
				return String.valueOf(f.get(b));
			} catch (ReflectiveOperationException e) {
				return "?";
			}
		});
	}

	private static void look(boolean ours) {
		Settings.set("look", ours ? 1 : 0);
	}

	// ---------- (0.90) fishing, surfing, HEADBUTT, what's held, the registered item ----------

	private void field() {
		at(Backstage::begin);
		ticks(10);
		clear();
		at(Backstage::allDone);
		ticks(30);
		clear();
		at(p -> Backstage.team(p, 40, "lapras", "ampharos"));
		at(p -> Backstage.teach(p, 0, "surf", "headbutt", "rock_smash", "ice_beam"));
		bag();
		for (String rod : new String[] {"old_rod", "good_rod", "super_rod"}) {
			int tried = 0;
			for (String room : srv(p -> Backstage.with(rod))) {
				if (tried >= 3) break;
				if (fish(room, rod, tried == 0)) tried++;
			}
			if (tried == 0) bad("no water found to fish with the " + rod);
		}
		int swum = 0;
		at(p -> Backstage.battles(p, true));
		for (String room : srv(p -> Backstage.with("water"))) if (swum < 3 && swim(room)) swum++;
		at(p -> Backstage.battles(p, false));
		if (swum == 0) bad("nothing ever comes up on the water");
		int trees = 0;
		for (String room : srv(p -> Backstage.with("headbutt"))) if (trees < 2 && butt(room)) trees++;
		if (trees == 0) bad("no tree found to HEADBUTT");
		contest();
	}

	/** The BUG-CATCHING CONTEST from its desk to its prize, and a day with a swarm. */
	private void contest() {
		String gate = "route_35_national_park_gate", desk = gate + "_p0";
		at(p -> Backstage.enter(p, gate));
		ticks(15);
		clear();
		at(p -> Backstage.day(p, 7));
		ticks(3);
		boolean asked = false;
		for (int i = 0; i < 9 && !asked; i++) {
			int n = i;
			at(p -> Backstage.day(p, 7 + n));
			ticks(4);
			at(p -> Backstage.talk(p, desk));
			ticks(6);
			String w = words();
			say("      day " + srv(Backstage::today) + ": " + w);
			asked = w.contains("Shall I put your name down");
			if (!asked) clear();
		}
		if (!asked) {
			bad("the CONTEST's never on");
			return;
		}
		picture("field-contest-desk");
		for (int k = 0; k < 30 && !Boolean.TRUE.equals(srv(Backstage::entered)); k++) {
			press(GLFW.GLFW_KEY_SPACE);
			ticks(5);
		}
		clear();
		if (Boolean.TRUE.equals(srv(Backstage::entered))) ok("in the CONTEST, with " + srv(p -> Backstage.count(p, "park_ball")) + " PARK BALLs");
		else {
			bad("couldn't enter the CONTEST");
			return;
		}
		ticks(10);
		picture("field-contest-hud");
		for (int i = 0; i < 3; i++) say("      " + srv(Backstage::bug));
		at(p -> Backstage.talk(p, desk));
		ticks(8);
		String said = "";
		for (int k = 0; k < 60 && !screen().equals("none"); k++) {
			String w = words();
			if (w.contains("winner")) said = w;
			if (k == 12) picture("field-contest-judged");
			press(GLFW.GLFW_KEY_SPACE);
			ticks(5);
		}
		clear();
		if (!said.isEmpty() && !Boolean.TRUE.equals(srv(Backstage::entered))) ok("judged: " + said);
		else bad("the CONTEST wasn't judged (" + screen() + ")");
		int left = srv(p -> Backstage.count(p, "park_ball"));
		if (left > 0) bad(left + " PARK BALLs kept after the CONTEST");
		String swarm = srv(Backstage::swarmDay);
		if (swarm == null) bad("no swarm in two months of days");
		else {
			Integer y = srv(p -> Backstage.top(p, 3000, 3000));
			at(p -> Backstage.out(p, 3000.5, y == null ? 0 : y, 3000.5));
			ticks(45);
			clear();
			ticks(20);
			picture("field-swarm-news");
			ok("a swarm, " + swarm);
		}
	}

	private boolean stand(String room, boolean logs) {
		at(p -> Backstage.enter(p, room));
		ticks(12);
		clear();
		double[] at = srv(p -> Backstage.facing(p, logs));
		if (at == null) return false;
		at(p -> Backstage.stand(p, at));
		ticks(12);
		clear();
		return true;
	}

	/** At the water's edge: SPACE and FISH once (by the keys), then casts till something bites. */
	private boolean fish(String room, String rod, boolean keys) {
		if (!stand(room, false)) return false;
		String got = null;
		for (int i = 0; i < 14 && got == null; i++) {
			if (keys && i == 0) {
				String q = "";
				for (int k = 0; k < 4 && !q.contains("deep blue"); k++) {
					press(GLFW.GLFW_KEY_SPACE);
					ticks(10);
					q = words();
				}
				if (!q.contains("deep blue")) bad("SPACE at the water in " + room + ": " + screen() + " \"" + q + "\"");
				for (int k = 0; k < 8; k++) {
					press(GLFW.GLFW_KEY_SPACE);
					ticks(4);
				}
				picture("field-water-asked");
				clear();
			}
			at(p -> Backstage.cast(p, rod));
			ticks(20);
			if (i == 0) picture("field-cast-" + rod + "-" + room);
			for (int t = 0; t < 160 && screen().equals("none"); t++) tick();
			String w = words();
			if (w.contains("A bite")) {
				if (i < 3) picture("field-bite-" + rod);
				for (int t = 0; t < 60 && !Boolean.TRUE.equals(srv(Backstage::battling)); t++) {
					if (t % 5 == 4) press(GLFW.GLFW_KEY_SPACE);
					tick();
				}
				got = srv(Backstage::foe);
				if (got == null) {
					bad("a bite in " + room + " with the " + rod + ", and no battle (" + screen() + ")");
					clear();
					return true;
				}
				ticks(90);
				picture("field-battle-" + rod + "-" + room);
			} else if (!w.contains("nibble")) {
				bad("the " + rod + " in " + room + ": " + screen() + " \"" + w + "\"");
				clear();
				return true;
			}
			clear();
		}
		if (got == null) bad("14 casts of the " + rod + " in " + room + " and nothing bit");
		else ok("fished up " + got + " with the " + rod + " in " + room);
		return true;
	}

	private boolean swim(String room) {
		if (!stand(room, false)) return false;
		at(Backstage::surf);
		ticks(20);
		clear();
		if (!Boolean.TRUE.equals(srv(Backstage::surfing))) {
			say("      couldn't SURF from there in " + room);
			return false;
		}
		picture("field-surf-" + room);
		char[] round = {'n', 'e', 's', 'w'};
		String got = null;
		for (int i = 0; i < 60 && got == null && Boolean.TRUE.equals(srv(Backstage::surfing)); i++) {
			char c = round[i % 4];
			hold(c, true);
			for (int t = 0; t < 14 && got == null; t++) {
				tick();
				if (Boolean.TRUE.equals(srv(Backstage::battling))) got = srv(Backstage::foe);
			}
			hold(c, false);
		}
		if (got != null) {
			ticks(80);
			picture("field-surf-battle-" + room);
			ok("met " + got + " on the water in " + room);
		} else say("      nothing came up on the water in " + room);
		clear();
		at(p -> Backstage.enter(p, room));
		ticks(5);
		clear();
		return got != null;
	}

	private boolean butt(String room) {
		if (!stand(room, true)) return false;
		String got = null;
		for (int i = 0; i < 25 && got == null; i++) {
			press(GLFW.GLFW_KEY_SPACE);
			ticks(6);
			String q = words();
			if (!q.contains("in this tree")) {
				bad("SPACE at a tree in " + room + ": " + screen() + " \"" + q + "\"");
				clear();
				return true;
			}
			if (i == 0) picture("field-tree");
			for (int t = 0; t < 90 && !Boolean.TRUE.equals(srv(Backstage::battling)) && !screen().equals("none"); t++) {
				if (t % 5 == 4) press(GLFW.GLFW_KEY_SPACE);
				tick();
			}
			ticks(3);
			if (Boolean.TRUE.equals(srv(Backstage::battling))) {
				got = srv(Backstage::foe);
				ticks(80);
				picture("field-tree-battle-" + room);
			}
			clear();
		}
		if (got == null) bad("25 HEADBUTTs in " + room + " and nobody came down");
		else ok("HEADBUTT brought down " + got + " in " + room);
		return true;
	}

	/** GIVE, TAKE ITEM, TOSS and REGISTER, by the keys. */
	private void bag() {
		for (String i : new String[] {"leftovers", "quick_claw", "potion", "old_rod", "super_rod"}) at(p -> Backstage.give(p, i, i.equals("potion") ? 5 : 1));
		at(p -> Backstage.enter(p, "ecruteak_gym"));
		ticks(15);
		clear();
		int had = srv(p -> Backstage.count(p, "potion"));
		open(0, "leftovers");
		press(GLFW.GLFW_KEY_SPACE);
		ticks(6);
		picture("field-bag-actions");
		press(GLFW.GLFW_KEY_S);
		press(GLFW.GLFW_KEY_SPACE);
		ticks(8);
		picture("field-give-to");
		press(GLFW.GLFW_KEY_SPACE);
		ticks(10);
		picture("field-given");
		String h = srv(p -> Backstage.holding(p, 0));
		if ("leftovers".equals(h)) ok("GIVE: it's holding LEFTOVERS");
		else bad("GIVE: it's holding " + h);
		clear();
		ctx.runOnClient(mc -> {
			mc.setScreen(new MenuScreen());
			set(mc.screen, "view", "PARTY");
		});
		ticks(12);
		picture("field-party-holding");
		press(GLFW.GLFW_KEY_SPACE);
		ticks(5);
		picture("field-party-actions");
		press(GLFW.GLFW_KEY_SPACE);
		ticks(10);
		picture("field-summary-holding");
		press(GLFW.GLFW_KEY_X);
		ticks(5);
		press(GLFW.GLFW_KEY_SPACE);
		ticks(5);
		for (int k = 0; k < 3; k++) press(GLFW.GLFW_KEY_S);
		press(GLFW.GLFW_KEY_SPACE);
		ticks(10);
		h = srv(p -> Backstage.holding(p, 0));
		if ("null".equals(h)) ok("TAKE ITEM: it's back in the bag");
		else bad("TAKE ITEM: it's still holding " + h);
		clear();
		open(0, "potion");
		press(GLFW.GLFW_KEY_SPACE);
		ticks(5);
		for (int k = 0; k < 2; k++) press(GLFW.GLFW_KEY_S);
		press(GLFW.GLFW_KEY_SPACE);
		ticks(8);
		picture("field-toss");
		for (int k = 0; k < 1; k++) press(GLFW.GLFW_KEY_S);
		press(GLFW.GLFW_KEY_SPACE);
		ticks(10);
		int now = srv(p -> Backstage.count(p, "potion"));
		if (now == had - 1) ok("TOSS: one POTION fewer");
		else bad("TOSS: " + had + " POTIONs, then " + now);
		clear();
		open(2, "super_rod");
		press(GLFW.GLFW_KEY_SPACE);
		ticks(5);
		picture("field-key-item");
		press(GLFW.GLFW_KEY_S);
		press(GLFW.GLFW_KEY_SPACE);
		ticks(10);
		String reg = srv(Backstage::registered);
		if ("super_rod".equals(reg)) ok("REGISTER: the SUPER ROD");
		else bad("REGISTER: " + reg);
		clear();
		// Its key, with no water about: OAK's words; and by the water it casts.
		press(GLFW.GLFW_KEY_G);
		ticks(8);
		String w = words();
		if (w.contains("isn't the time")) ok("G away from the water: " + w);
		else bad("G away from the water: " + screen() + " \"" + w + "\"");
		clear();
		if (stand("ilex_forest", false)) {
			press(GLFW.GLFW_KEY_G);
			ticks(25);
			picture("field-registered-cast");
			for (int t = 0; t < 160 && screen().equals("none"); t++) tick();
			w = words();
			if (w.contains("nibble") || w.contains("bite")) ok("G by the water casts: " + w);
			else bad("G by the water: " + screen() + " \"" + w + "\"");
			clear();
		}
	}

	/** The menu, open at something in the BAG. */
	private void open(int pocket, String item) {
		ctx.runOnClient(mc -> {
			mc.setScreen(new MenuScreen());
			set(mc.screen, "view", "BAG");
			set(mc.screen, "pocket", pocket);
			try {
				java.lang.reflect.Method m = MenuScreen.class.getDeclaredMethod("pocketItems");
				m.setAccessible(true);
				set(mc.screen, "bagAt", Math.max(0, ((List<?>) m.invoke(mc.screen)).indexOf(item)));
			} catch (ReflectiveOperationException e) {
				LOG.error("[run] the bag", e);
			}
		});
		ticks(12);
		picture("field-bag-" + item);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void set(Object o, String field, Object v) {
		try {
			Field f = o.getClass().getDeclaredField(field);
			f.setAccessible(true);
			f.set(o, f.getType().isEnum() ? Enum.valueOf((Class) f.getType(), (String) v) : v);
		} catch (ReflectiveOperationException e) {
			LOG.error("[run] " + field, e);
		}
	}

	// ---------- the menus, and everybody's models in the game ----------

	private void show(String name, int wait, Supplier<Screen> s) {
		try {
			ctx.runOnClient(mc -> mc.setScreen(s.get()));
			ticks(wait);
			picture("ui-" + name);
			if (screen().equals("none")) bad("screen " + name + " closed by itself");
			else ok("screen " + name);
		} catch (Late e) {
			throw e;
		} catch (Throwable e) {
			LOG.error("[run] screen " + name, e);
			bad("screen " + name + " " + e);
		}
	}

	private void keys(String name, int... keys) {
		for (int k : keys) {
			press(k);
			ticks(8);
		}
		picture("ui-" + name);
	}

	private void screens() {
		picture("first-look");
		at(Backstage::begin);
		ticks(10);
		clear();
		at(Backstage::allDone);
		ticks(30);
		clear();
		at(p -> Backstage.team(p, 42, "typhlosion", "ampharos", "scizor", "lapras", "espeon", "tyranitar"));
		for (int[] size : new int[][] {{1920, 1080}, {1280, 720}}) {
			ctx.getInput().resizeWindow(size[0], size[1]);
			String z = size[1] + "-";
			ticks(5);
			at(p -> Backstage.enter(p, "ecruteak_gym"));
			ticks(20);
			clear();
			show(z + "menu", 12, MenuScreen::new);
			show(z + "map-from-a-gym", 14, () -> new TownMapScreen(null));
			keys(z + "map-next", GLFW.GLFW_KEY_TAB);
			keys(z + "map-region", GLFW.GLFW_KEY_C);
			show(z + "pokedex", 14, () -> new PokedexScreen(null));
			show(z + "clothes", 14, () -> new ClothesScreen(null));
			show(z + "pc", 14, PcScreen::new);
			show(z + "keys", 10, () -> new KeyMapScreen(null));
			show(z + "events", 10, () -> new EventPickerScreen(null));
			show(z + "party-picker", 14, () -> new PartyPickerScreen(null));
			show(z + "mart", 10, () -> new MartScreen("goldenrod_city"));
			for (int i = 1; i < 9; i++) {
				int at = i;
				show(z + "menu-" + i, 8, MenuScreen::new);
				ctx.runOnClient(mc -> {
					try {
						java.lang.reflect.Method m = MenuScreen.class.getDeclaredMethod("pickMenu", int.class);
						m.setAccessible(true);
						if (mc.screen instanceof MenuScreen) m.invoke(mc.screen, at);
					} catch (ReflectiveOperationException e) {
						LOG.error("[run] menu " + at, e);
					}
				});
				ticks(12);
				picture("ui-" + z + "menu-" + i + "-in");
				if (i == 1) keys(z + "summary", GLFW.GLFW_KEY_SPACE, GLFW.GLFW_KEY_SPACE);
				if (i == 5) keys(z + "card-johto", GLFW.GLFW_KEY_TAB);
			}
			ctx.runOnClient(mc -> mc.setScreen(null));
			ticks(3);
		}
		ctx.getInput().resizeWindow(1600, 900);
		ticks(3);
		// In the world, the menu out of your pocket as START opens it.
		press(GLFW.GLFW_KEY_E);
		ticks(40);
		picture("ui-start-pressed");
		press(GLFW.GLFW_KEY_X);
		ticks(30);
		parade();
	}

	private void parade() {
		List<String> all = srv(p -> Backstage.species());
		int x = 3000, z = 3000;
		Integer y = srv(p -> Backstage.top(p, 3000, 3000));
		if (y == null) return;
		for (boolean ours : new boolean[] {true, false}) for (int i = 0; i < all.size(); i += 28) {
			List<String> some = all.subList(i, Math.min(all.size(), i + 28));
			ctx.runOnClient(mc -> {
				look(ours);
				Adventure.distance = Adventure.distanceTarget = 34;
			});
			at(p -> {
				Backstage.out(p, x + 0.5, y, z + 12.5);
				Backstage.parade(p, some, "show:", x + 0.5, y, z, 7, 3.2);
			});
			ticks(i == 0 ? 60 : 30);
			picture("mons-" + (ours ? "ours" : "cobblemon") + "-" + (i / 28 + 1));
		}
		ok("pictures of all " + all.size() + " in both looks");
	}
}
