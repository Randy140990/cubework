package com.insidethecube.retromon.game;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.insidethecube.retromon.Retromon;
import com.insidethecube.retromon.engine.Campaign;
import com.insidethecube.retromon.engine.Item;
import com.insidethecube.retromon.engine.Mon;
import com.insidethecube.retromon.engine.Places;
import com.insidethecube.retromon.engine.Species;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;

/**
 * (0.90, John's 31 Dec 20:04: "once you finish Kanto you will go over to New Bark and you'll do that story ... plus Red
 * at the end, or the player at the end") The story from the end of Kanto on: our own, scene by scene, as
 * tools/johto_story90.py writes it (data/johto_story.json).
 *
 * <p>A scene is somewhere (a room, or a spot outside), needs what's gone before, and has its people standing there. Walk
 * up, and it plays: they come over, talk, battle, leave; what it gives and marks is yours. Anything that breaks it off (a
 * battle lost, the game closed) leaves it to play again, but for the battles already won.
 *
 * <p>It turns on starting again (John's 28 Nov 07:41: "you're still like a renowned trainer from Kanto, but when you get
 * to Johto, you're kind of starting again"): in JOHTO you've a new team, your KANTO one at home with MUM. She'll swap
 * them for you when you're home; into JOHTO, it's always JOHTO's that comes. Your marks in the save start "j:".
 */
public final class Tale {
	private Tale() {}

	private static final Random RNG = new Random();

	private record Cast(String key, double x, double y, double z, float yaw) {}

	private record Beast(String key, String species, double x, double y, double z, float yaw) {}

	private record Scene(String id, String where, double[] at, List<String> needs, List<Cast> cast, List<Beast> mons, List<JsonObject> beats) {
		boolean out() {
			return where.equals("out");
		}

		boolean fights() {
			for (JsonObject b : beats) if (b.has("battle")) return true;
			return false;
		}

		/** Whether a spot (the scene's own coordinates: a room's, or the world's) sets it off. */
		boolean in(double x, double z) {
			return at.length == 3 ? Math.hypot(x - at[0], z - at[1]) < at[2] : x > at[0] && x < at[2] && z > at[1] && z < at[3];
		}

		double cx() {
			return at.length == 3 ? at[0] : (at[0] + at[2]) / 2;
		}

		double cz() {
			return at.length == 3 ? at[1] : (at[1] + at[3]) / 2;
		}
	}

	private static final Map<String, String[]> WHO = new HashMap<>();
	private static final Map<String, JsonObject> BATTLES = new LinkedHashMap<>();
	private static final List<Scene> SCENES = new ArrayList<>();

	static {
		try (InputStream in = Tale.class.getResourceAsStream("/retromon/data/johto_story.json")) {
			JsonObject o = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
			for (var e : o.getAsJsonObject("cast").entrySet())
				WHO.put(e.getKey(), new String[] {e.getValue().getAsJsonObject().get("skin").getAsString(), e.getValue().getAsJsonObject().get("name").getAsString()});
			for (var e : o.getAsJsonObject("battles").entrySet()) BATTLES.put(e.getKey(), e.getValue().getAsJsonObject());
			for (JsonElement e : o.getAsJsonArray("scenes")) {
				JsonObject s = e.getAsJsonObject();
				JsonArray a = s.getAsJsonArray("at");
				double[] at = new double[a.size()];
				for (int i = 0; i < at.length; i++) at[i] = a.get(i).getAsDouble();
				List<Cast> cast = new ArrayList<>();
				for (JsonElement c : s.getAsJsonArray("cast")) {
					JsonObject q = c.getAsJsonObject();
					cast.add(new Cast(q.get("key").getAsString(), q.get("x").getAsDouble(), num(q, "y", Double.NaN), q.get("z").getAsDouble(), (float) num(q, "yaw", 0)));
				}
				List<Beast> mons = new ArrayList<>();
				for (JsonElement c : s.getAsJsonArray("mons")) {
					JsonObject q = c.getAsJsonObject();
					mons.add(new Beast(q.get("key").getAsString(), q.get("species").getAsString(), q.get("x").getAsDouble(), num(q, "y", Double.NaN), q.get("z").getAsDouble(),
							(float) num(q, "yaw", 0)));
				}
				List<JsonObject> beats = new ArrayList<>();
				for (JsonElement b : s.getAsJsonArray("beats")) beats.add(b.getAsJsonObject());
				SCENES.add(new Scene(s.get("id").getAsString(), s.get("where").getAsString(), at, strings(s, "needs"), cast, mons, beats));
			}
		} catch (Exception e) {
			Retromon.LOG.error("Retromon: couldn't read JOHTO's story", e);
		}
	}

	private static double num(JsonObject o, String k, double or) {
		return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsDouble() : or;
	}

	private static List<String> strings(JsonObject o, String k) {
		List<String> out = new ArrayList<>();
		if (o.has(k)) for (JsonElement e : o.getAsJsonArray(k)) out.add(e.isJsonNull() ? null : e.getAsString());
		return out;
	}

	private static String str(JsonObject o, String k) {
		return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsString() : null;
	}

	/** How many scenes there are (for the start-up check). */
	public static int size() {
		return SCENES.size();
	}

	// ---------- what's happened ----------

	/** Whether everything in a list of needs is so: a mark ("j:fresh"), a badge, "beat:key", "champion"; "!" for not. */
	static boolean ok(PlayerData d, List<String> needs) {
		for (String n : needs) {
			boolean not = n.startsWith("!");
			String k = not ? n.substring(1) : n;
			if (k.isEmpty()) continue;
			boolean is = k.startsWith("beat:") ? d.beaten.contains(k.substring(5)) : k.endsWith("BADGE") ? d.badges.contains(k) : d.story.contains(k) || d.statics.contains(k);
			if (is == not) return false;
		}
		return true;
	}

	static boolean ok(PlayerData d, String needs) {
		return ok(d, List.of(needs.split(" ")));
	}

	/** (The ELITE FOUR, defending your title with your JOHTO team: from the LEAGUE's letter till you've done it.) */
	static boolean again(PlayerData d) {
		return d.story.contains("j:eight") && !d.story.contains("j:hall2");
	}

	/** Their rooms' people, and who they are the second time. */
	private static final Map<String, String> AGAIN = Map.of("loreleis_room_0", "loreleis_room_0b", "brunos_room_0", "brunos_room_0b", "agathas_room_0", "agathas_room_0b",
			"lances_room_0", "lances_room_0b");

	/** Whether one of the ELITE FOUR's been beaten, for the door on from their room: this time, when you're defending. */
	static Boolean beat(PlayerData d, String key) {
		String b = AGAIN.get(key);
		return b != null && again(d) ? d.beaten.contains(b) : null;
	}

	/** Whether someone of a room's is there for you now (null: the story doesn't say). */
	public static Boolean wants(ServerPlayer p, String key) {
		if (p == null) return null;
		PlayerData d = Game.data(p);
		return switch (key) {
			// Your old rival's in the CHAMPION's room only while it's KANTO's story; the second time, somebody else is.
			case "rival_champion", "champions_room_p1" -> !d.story.contains("j:eight");
			// RED, on a quiet day after it's all over.
			case "silver_cave_room_3_red" -> d.story.contains("j:end");
			default -> null;
		};
	}

	/** Someone outside in JOHTO, and what they say now: some of them have something else to say once a thing's happened ("<key>_after", waiting on its mark). */
	static Trainers.Person now(PlayerData d, String key) {
		Trainers.Person after = Trainers.PEOPLE.get(key + "_after");
		return after != null && ok(d, "j:" + after.facing()) ? after : Trainers.PEOPLE.get(key);
	}

	// ---------- battles ----------

	/** Whether a battle's one of the story's (it happens even with BATTLES OFF). */
	public static boolean has(String key) {
		return key != null && (key.equals(ECHO) || BATTLES.containsKey(key));
	}

	/** Whether it does no harm to lose it (WREN's first). */
	public static boolean easy(String key) {
		return "wren_1".equals(key);
	}

	private static final String ECHO = "hero_echo";
	/** The three, each with its line; WREN's is the one that's strong against yours. */
	private static final String[][] LINES = {{"chikorita", "bayleef", "meganium"}, {"cyndaquil", "quilava", "typhlosion"}, {"totodile", "croconaw", "feraligatr"}};

	private static String[] wrens(PlayerData d) {
		String mine = "chikorita";
		for (String s : d.story) if (s.startsWith("j:pick:")) mine = s.substring(7);
		return LINES[mine.equals("chikorita") ? 1 : mine.equals("cyndaquil") ? 2 : 0];
	}

	/** A trainer of the story's, their team made up for you (null: not one of ours). */
	static Trainers.Trainer trainer(ServerPlayer p, String key) {
		PlayerData d = Game.data(p);
		if (ECHO.equals(key))
			return new Trainers.Trainer(ECHO, "silver_cave_room_3", "CHAMPION " + Game.player(p), "hero", "none", 0, 100, List.of(new Trainers.Member("pikachu", 70)), null, List.of(),
					List.of(), List.of());
		if (AGAIN.containsKey(key) && again(d)) key = AGAIN.get(key);
		JsonObject b = BATTLES.get(key);
		Trainers.Trainer t = Trainers.get(key);
		if (b == null || t == null) return null;
		String[] line = wrens(d);
		List<Trainers.Member> team = new ArrayList<>();
		for (String m : b.get("team").getAsString().split(",")) {
			String[] a = m.split(":");
			String sp = a[0].matches("s\\d") ? line[a[0].charAt(1) - '1'] : a[0];
			if (Species.ALL.containsKey(sp)) team.add(new Trainers.Member(sp, Integer.parseInt(a[1])));
		}
		return new Trainers.Trainer(t.key(), t.place(), t.title(), t.sprite(), t.facing(), 0, t.prizeBase(), team, null, t.before(), t.defeat(), t.after());
	}

	/** The ECHO's team: your KANTO one, as the HALL OF FAME has it, none of them under level 62 (null for anyone else). */
	static List<Mon> team(ServerPlayer p, Trainers.Trainer t) {
		if (!ECHO.equals(t.key())) return null;
		PlayerData d = Game.data(p);
		List<Mon> from = !d.hall.isEmpty() ? d.hall : d.awayParty, out = new ArrayList<>();
		if (from.isEmpty()) from = Campaign.make(Campaign.pick(9, "charmander", 7), 9, 7);
		for (Mon m : from) {
			if (out.size() >= 6) break;
			Mon c;
			if (m.level >= 62) c = MonTag.load(MonTag.save(m));
			else {
				c = new Mon(m.species, 62, RNG);
				Campaign.bestMoves(c);
				c.nickname = m.nickname;
			}
			c.heal();
			out.add(c);
		}
		return out;
	}

	/** The song for one of the story's battles (null: as any other). */
	static String song(String key) {
		if (ECHO.equals(key)) return "johto_final_battle";
		JsonObject b = BATTLES.get(key);
		return b == null ? null : switch (b.get("song").getAsString()) {
			case "rival" -> "johto_rival_battle";
			case "crew" -> "johto_rocket_battle";
			default -> "final_battle";
		};
	}

	/** What WREN says when she wins her first (nothing lost). */
	static List<String> lostEasy() {
		return List.of("WREN: HA! Did you SEE that? It was ready! It was ready the WHOLE TIME!", "WREN: ...Is yours all right? Here. My dad always keeps a spare POTION.");
	}

	// ---------- a scene's people ----------

	/** A scene's people and creatures, standing where it is, for one player. */
	private static final class Stage {
		final Scene s;
		final Map<String, Npc> who = new LinkedHashMap<>();
		final Map<String, WorldMon> mons = new LinkedHashMap<>();
		final Map<String, List<String>> last = new HashMap<>();
		boolean done;
		Stage(Scene s) {
			this.s = s;
		}
	}

	private static final Map<UUID, Stage> STAGES = new HashMap<>();

	/** Whether someone of ours in the world is in a scene that's set (else they're left over in a save, and go). */
	public static boolean known(Npc n) {
		for (Stage s : STAGES.values()) if (s.who.containsValue(n)) return true;
		return false;
	}

	public static boolean known(WorldMon m) {
		for (Stage s : STAGES.values()) if (s.mons.containsValue(m)) return true;
		return false;
	}

	private static void drop(UUID id) {
		Stage s = STAGES.remove(id);
		if (s == null) return;
		for (Npc n : s.who.values()) if (n != null && !n.isRemoved() && n.key().startsWith("tale_") && !n.leaving()) n.discard();
		for (WorldMon m : s.mons.values()) if (m != null && !m.isRemoved()) m.discard();
	}

	/** Where a spot of a scene's is in its level: its floor found (the lowest there's room to stand on). */
	private static double[] ground(ServerLevel level, Scene s, double x, double y, double z) {
		if (s.out()) {
			if (!Double.isNaN(y)) return new double[] {x, y, z};
			BlockPos b = Game.spot(level, (int) Math.floor(x), (int) Math.floor(z), 3);
			return b == null ? null : new double[] {b.getX() + 0.5, b.getY(), b.getZ() + 0.5};
		}
		Interiors.Room r = Interiors.room(s.where());
		if (r == null) return null;
		double wx = r.ox() + x, wz = r.oz() + z;
		if (!Double.isNaN(y)) return new double[] {wx, r.oy() + y, wz};
		for (int dy = -1; dy <= 9; dy++) {
			BlockPos b = BlockPos.containing(wx, r.oy() + dy, wz);
			if (level.getBlockState(b).getCollisionShape(level, b).isEmpty() && level.getBlockState(b.above()).getCollisionShape(level, b.above()).isEmpty()
					&& !level.getBlockState(b.below()).getCollisionShape(level, b.below()).isEmpty()) {
				double top = level.getBlockState(b.below()).getCollisionShape(level, b.below()).max(net.minecraft.core.Direction.Axis.Y);
				return new double[] {wx, b.getY() - 1 + Math.min(1, top), wz};
			}
		}
		return new double[] {wx, r.oy(), wz};
	}

	private static Npc stand(ServerLevel level, Scene s, String who, double x, double y, double z, float yaw) {
		double[] at = ground(level, s, x, y, z);
		String[] w = WHO.get(who);
		if (at == null || w == null) return null;
		Npc n = Game.place(level, Npc.PERSON, "tale_" + who, at[0], at[1], at[2], yaw);
		if (n == null) return null;
		n.setCustomName(Component.literal(w[1]));
		n.setCustomNameVisible(false);
		n.setFacing(yaw);
		n.rehome(BlockPos.containing(at[0], at[1], at[2]));
		return n;
	}

	private static WorldMon creature(ServerLevel level, Scene s, String key, String species, double x, double y, double z, float yaw) {
		double[] at = ground(level, s, x, y, z);
		return at == null ? null : Game.placeMon(level, species, "tale:" + s.id() + ":" + key, at[0], at[1], at[2], yaw);
	}

	/** Sets a scene: its people where they stand, before you've walked up. */
	private static Stage set(ServerPlayer p, Scene s) {
		drop(p.getUUID());
		Stage st = new Stage(s);
		STAGES.put(p.getUUID(), st);
		if (!(p.level() instanceof ServerLevel level)) return st;
		// (Anyone of the same key about already, from another player's or an older scene: gone first.)
		for (Cast c : s.cast()) {
			if (c.key().startsWith("=")) {
				String k = c.key().substring(1);
				for (Npc n : level.getEntitiesOfClass(Npc.class, p.getBoundingBox().inflate(80), n -> n.key().equals(k))) st.who.put(c.key(), n);
				continue;
			}
			Npc n = stand(level, s, c.key(), c.x(), c.y(), c.z(), c.yaw());
			if (n != null) st.who.put(c.key(), n);
		}
		for (Beast b : s.mons()) {
			WorldMon m = creature(level, s, b.key(), b.species(), b.x(), b.y(), b.z(), b.yaw());
			if (m != null) st.mons.put(b.key(), m);
		}
		if (s.id().equals("summit")) {
			// Your KANTO team, in the snow behind the ECHO.
			PlayerData d = Game.data(p);
			List<Mon> k = !d.awayParty.isEmpty() ? d.awayParty : d.hall;
			for (int i = 0; i < Math.min(6, k.size()); i++) {
				WorldMon m = creature(level, s, "own" + i, k.get(i).species.id(), 19.5 + i * 1.8, Double.NaN, i % 2 == 0 ? 15.6 : 16.8, 0F);
				if (m != null) st.mons.put("own" + i, m);
			}
		}
		return st;
	}

	// ---------- a scene playing ----------

	private static final class Run {
		final Scene s;
		int i, wait;
		String battle, branch, picked;
		boolean easy;
		/** What the question just asked is about: its beat. */
		JsonObject asked;
		/** Waiting on a screen of its own (the HALL OF FAME, the credits), and since when (ms). */
		long screen;
		Run(Scene s) {
			this.s = s;
		}
	}

	private static final Map<UUID, Run> RUNS = new HashMap<>();
	/** A scene you turned down: not asked again till you've walked away. */
	private static final Map<UUID, String> REFUSED = new HashMap<>();

	public static boolean playing(ServerPlayer p) {
		return RUNS.containsKey(p.getUUID());
	}

	/** Gone from the game, or off somewhere else by the EVENT PICKER: nothing of a scene left. */
	public static void left(ServerPlayer p) {
		RUNS.remove(p.getUUID());
		REFUSED.remove(p.getUUID());
		drop(p.getUUID());
	}

	/** Each 5 ticks, with nothing else going on: the scene that's playing, or whether you've walked into one. True while one plays. */
	public static boolean tick(ServerPlayer p) {
		PlayerData d = Game.data(p);
		UUID id = p.getUUID();
		if (!d.started) return false;
		Run r = RUNS.get(id);
		if (r != null) {
			play(p, d, r);
			return true;
		}
		if (Interiors.busy(p) || Game.AFTER_BATTLE.containsKey(id) || Ferry.scene(p) || MagnetTrain.riding(p) || Surf.on(p)) return false;
		Interiors.Room room = Interiors.roomOf(p);
		double x = room == null ? p.getX() : p.getX() - room.ox(), z = room == null ? p.getZ() : p.getZ() - room.oz();
		Stage st = STAGES.get(id);
		if (st != null) {
			boolean near = st.s.out() ? room == null && Math.hypot(x - st.s.cx(), z - st.s.cz()) < 72 : room != null && room.id().equals(st.s.where());
			if (!near) {
				drop(id);
				REFUSED.remove(id);
				st = null;
			}
		}
		for (Scene s : SCENES) {
			if (s.out() ? room != null || Math.hypot(x - s.cx(), z - s.cz()) > 56 : room == null || !room.id().equals(s.where())) continue;
			if (!ok(d, s.needs())) continue;
			if (st == null || st.s != s) st = set(p, s);
			if (!s.in(x, z)) {
				if (s.id().equals(REFUSED.get(id))) REFUSED.remove(id);
				return false;
			}
			if (s.id().equals(REFUSED.get(id)) || !p.onGround() || s.fights() && !d.anyHealthy()) return false;
			Run n = new Run(s);
			RUNS.put(id, n);
			Retromon.LOG.info("Retromon: scene {} for {}", s.id(), p.getGameProfile().name());
			play(p, d, n);
			return true;
		}
		return false;
	}

	private static void hold(ServerPlayer p) {
		CompoundTag h = new CompoundTag();
		h.putInt("ticks", 14);
		Net.send(p, "hold", h);
	}

	private static void sound(ServerPlayer p, String s) {
		CompoundTag t = new CompoundTag();
		t.putString("sound", s);
		Net.send(p, "sound", t);
	}

	private static void play(ServerPlayer p, PlayerData d, Run r) {
		UUID id = p.getUUID();
		hold(p);
		if (Interiors.busy(p) || Game.AFTER_BATTLE.containsKey(id)) return;
		if (r.screen > 0) {
			// (Five minutes at most, should its screen never say it's done.)
			if (System.currentTimeMillis() - r.screen < 300_000) return;
			r.screen = 0;
		}
		if (r.wait > 0) {
			r.wait -= 5;
			return;
		}
		if (r.battle != null) {
			if (!d.beaten.contains(r.battle)) {
				// Lost (or never begun): it's to do again.
				end(p, r, false);
				return;
			}
			r.battle = null;
		}
		for (int guard = 0; guard < 40; guard++) {
			if (r.i >= r.s.beats().size()) {
				end(p, r, true);
				return;
			}
			if (!beat(p, d, r, r.s.beats().get(r.i++))) return;
		}
	}

	private static void end(ServerPlayer p, Run r, boolean done) {
		RUNS.remove(p.getUUID(), r);
		Stage st = STAGES.get(p.getUUID());
		if (st != null && st.s == r.s) st.done = done;
		Net.send(p, "release", new CompoundTag());
		Retromon.LOG.info("Retromon: scene {} {}", r.s.id(), done ? "done" : "broken off");
	}

	private static Npc npc(ServerPlayer p, Run r, String who) {
		Stage st = STAGES.get(p.getUUID());
		if (st == null || who == null) return null;
		Npc n = st.who.get(who);
		if (n == null && who.startsWith("=")) for (Map.Entry<String, Npc> e : st.who.entrySet()) if (e.getKey().startsWith("=")) n = e.getValue();
		return n == null || n.isRemoved() ? null : n;
	}

	private static String label(String who) {
		return who.startsWith("=") ? who.substring(1) : WHO.containsKey(who) ? WHO.get(who)[1] : who.toUpperCase();
	}

	/** One thing in a scene. True if it's done at once (on with the next). */
	private static boolean beat(ServerPlayer p, PlayerData d, Run r, JsonObject b) {
		UUID id = p.getUUID();
		Stage st = STAGES.get(id);
		if (b.has("say")) {
			String who = str(b, "say");
			Npc n = npc(p, r, who);
			List<String> lines = Game.fill(p, strings(b, "lines"));
			if (n != null) {
				n.getNavigation().stop();
				n.setFacing(n.yawTo(p));
				n.talker = p;
			}
			if (st != null) st.last.put(who, List.of(lines.get(lines.size() - 1)));
			// The last words before their battle open it (so the battle knows whose it is).
			if (r.i < r.s.beats().size()) {
				JsonObject next = r.s.beats().get(r.i);
				if (next.has("battle") && who.equals(str(next, "by")) && !next.has("line")) {
					r.i++;
					return fight(p, d, r, next, n, label(who), lines);
				}
			}
			Game.dialogue(p, n, "tale", lines, Game.whoTag(label(who)));
			return false;
		}
		if (b.has("note")) {
			Game.dialogue(p, null, "tale", Game.fill(p, strings(b, "note")));
			return false;
		}
		if (b.has("battle")) {
			String who = str(b, "by"), line = str(b, "line");
			Npc n = npc(p, r, who);
			if (n != null) n.setFacing(n.yawTo(p));
			return fight(p, d, r, b, n, who == null || who.equals("echo") ? null : label(who), Game.fill(p, List.of(line == null ? "..." : line)));
		}
		if (b.has("walk")) {
			Npc n = npc(p, r, str(b, "walk"));
			if (n == null) return true;
			String music = str(b, "music");
			Game.walkUp(p, n, null, music == null ? "" : music, () -> n.talker = p);
			return false;
		}
		if (b.has("leave")) {
			List<Npc> off = new ArrayList<>();
			for (String w : strings(b, "leave")) {
				Npc n = npc(p, r, w);
				if (n == null) continue;
				off.add(n);
				st.who.remove(w);
			}
			if (off.isEmpty()) return true;
			Game.walkOff(p, off);
			r.wait = 35;
			return false;
		}
		if (b.has("mark")) {
			for (String m : strings(b, "mark")) d.story.add(m);
			Game.sync(p);
			return true;
		}
		if (b.has("give")) {
			Item it = Item.find(str(b, "give"));
			int n = (int) num(b, "n", 1);
			if (it == null) return true;
			d.give(it.id(), n);
			Game.sync(p);
			sound(p, it.keyItem() ? "key" : "item");
			Game.dialogue(p, null, "tale", List.of(Game.player(p) + " received " + (n > 1 ? n + " " + it.name() + "s" : it.name()) + "!"));
			return false;
		}
		if (b.has("cry")) {
			ListTag l = new ListTag();
			for (String s : strings(b, "cry")) l.add(StringTag.valueOf(s));
			CompoundTag t = new CompoundTag();
			t.put("cries", l);
			Net.send(p, "cries", t);
			r.wait = 10 + 22 * l.size();
			return false;
		}
		if (b.has("ask")) {
			String who = str(b, "ask");
			CompoundTag t = Game.whoTag(label(who));
			ListTag ch = new ListTag();
			for (String o : strings(b, "options")) ch.add(StringTag.valueOf(o));
			t.put("choices", ch);
			r.asked = b;
			Game.dialogue(p, npc(p, r, who), "tale_ask", Game.fill(p, List.of(str(b, "q"))), t);
			return false;
		}
		if (b.has("do")) return special(p, d, r, st, b);
		// What's said back to an answer.
		if (r.branch != null && b.has(r.branch)) return beat(p, d, r, b.getAsJsonObject(r.branch));
		return true;
	}

	/** Their words, then their battle (or, won already in a scene that was broken off, just their words). */
	private static boolean fight(ServerPlayer p, PlayerData d, Run r, JsonObject b, Npc n, String label, List<String> lines) {
		String key = str(b, "battle");
		CompoundTag t = label == null ? new CompoundTag() : Game.whoTag(label);
		if (d.beaten.contains(key)) {
			if (!lines.equals(List.of("..."))) Game.dialogue(p, n, "tale", lines, t);
			return lines.equals(List.of("..."));
		}
		t.putString("trainer", key);
		r.battle = key;
		Game.dialogue(p, n, "battle", lines, t);
		return false;
	}

	private static boolean special(ServerPlayer p, PlayerData d, Run r, Stage st, JsonObject b) {
		switch (str(b, "do")) {
			case "hall" -> {
				if (b.has("first") && d.hall.isEmpty()) for (Mon m : d.party) d.hall.add(MonTag.load(MonTag.save(m)));
				CompoundTag t = new CompoundTag();
				t.put("party", MonTag.saveAll(d.party));
				t.putBoolean("first", b.has("first"));
				t.putDouble("played", d.played);
				Net.send(p, "hall", t);
				r.screen = System.currentTimeMillis();
				return false;
			}
			case "credits" -> {
				CompoundTag t = new CompoundTag();
				t.putInt("act", (int) num(b, "act", 1));
				t.put("party", MonTag.saveAll(d.party));
				t.put("away", MonTag.saveAll(d.hall));
				Net.send(p, "credits", t);
				r.screen = System.currentTimeMillis();
				return false;
			}
			case "go" -> {
				KantoStory.go(p, d, str(b, "to"));
				r.wait = 10;
				return false;
			}
			case "gone" -> {
				String of = str(b, "of");
				if (st == null) return true;
				WorldMon m = st.mons.remove(of);
				if (m != null && !m.isRemoved()) Game.vanish((ServerLevel) p.level(), m);
				Npc n = st.who.remove(of);
				if (n != null && !n.isRemoved()) {
					((ServerLevel) p.level()).sendParticles(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, n.getX(), n.getY() + 1, n.getZ(), 90, 0.3, 0.8, 0.3, 0.04);
					n.discard();
				}
				r.wait = 20;
				return false;
			}
			case "fresh" -> {
				if (d.story.contains("j:team")) return true;
				if (d.picking) {
					CompoundTag own = new CompoundTag();
					own.putString("mode", "own");
					Game.pickParty(p, own);
				}
				if (d.hall.isEmpty()) for (Mon m : d.party) d.hall.add(MonTag.load(MonTag.save(m)));
				d.healAll();
				swap(p, d);
				// (Should your new team ever be beaten early on, it's here you're brought back to, not KANTO.)
				Interiors.Room lab = Interiors.room("elms_lab");
				if (lab != null) {
					d.hasHeal = true;
					d.healInside = true;
					d.healDoor = "elms_lab";
					d.healX = lab.ox() + 8;
					d.healY = lab.oy();
					d.healZ = lab.oz() + 11.5;
				}
				Game.sync(p);
				sound(p, "recall");
				Game.dialogue(p, null, "tale", List.of("Your KANTO team set off for home, looking back at you twice.", "They'll be with MUM, in PALLET TOWN."));
				return false;
			}
			case "pick" -> {
				if (!d.party.isEmpty()) return true;
				r.asked = b;
				pickAsk(p, r);
				return false;
			}
			case "join" -> {
				Species sp = Species.ALL.get(str(b, "species"));
				if (sp == null) return true;
				if (st != null) {
					WorldMon m = st.mons.remove(str(b, "species"));
					if (m != null && !m.isRemoved()) Game.vanish((ServerLevel) p.level(), m);
				}
				join(p, d, sp, (int) num(b, "level", 5));
				return false;
			}
			case "arrive" -> {
				JsonArray at = b.getAsJsonArray("at");
				List<String> of = strings(b, "of");
				for (int i = 0; i < of.size() && st != null; i++) {
					double x = at.get(i).getAsJsonArray().get(0).getAsDouble(), z = at.get(i).getAsJsonArray().get(1).getAsDouble();
					Npc n = stand((ServerLevel) p.level(), r.s, of.get(i), x, Double.NaN, z + 4, 180F);
					if (n == null) continue;
					st.who.put(of.get(i), n);
					double[] to = ground((ServerLevel) p.level(), r.s, x, Double.NaN, z);
					if (to != null) n.walkHome(to[0], to[1], to[2], 180F);
				}
				r.wait = 55;
				return false;
			}
			case "home" -> {
				if (d.awayParty.isEmpty() && d.awayBox.isEmpty()) {
					d.story.remove("j:team");
					return true;
				}
				r.asked = b;
				CompoundTag t = new CompoundTag();
				ListTag ch = new ListTag();
				for (String o : List.of("KANTO TEAM", "JOHTO TEAM")) ch.add(StringTag.valueOf(o));
				t.put("choices", ch);
				Game.dialogue(p, null, "tale_home", List.of("Everybody's here. Both your teams, all together, for the first time.", "Who'll walk home beside you?"), t);
				return false;
			}
			default -> {
				return true;
			}
		}
	}

	private static void pickAsk(ServerPlayer p, Run r) {
		CompoundTag t = new CompoundTag();
		ListTag ch = new ListTag();
		for (String s : strings(r.asked, "of")) ch.add(StringTag.valueOf(Species.get(s).name()));
		t.put("choices", ch);
		Game.dialogue(p, null, "tale_pick", List.of("Three pairs of eyes are on you. Who do you kneel down beside?"), t);
	}

	private static void join(ServerPlayer p, PlayerData d, Species sp, int level) {
		Mon m = new Mon(sp, level, RNG);
		boolean box = d.party.size() >= 6;
		d.add(m);
		Game.sync(p);
		sound(p, "caught");
		Game.dialogue(p, null, "tale", box ? List.of(m.name() + " chose you!", m.name() + " was sent to BILL's PC.") : List.of(m.name() + " chose you!"));
		Game.askNickname(p, box ? "box" : "party", box ? d.box.size() - 1 : d.party.size() - 1);
	}

	/** The screens of its own (the HALL OF FAME's, the credits) closed. */
	public static void screenDone(ServerPlayer p) {
		Run r = RUNS.get(p.getUUID());
		if (r != null) r.screen = 0;
	}

	/** Answers to a scene's questions, and MUM's. True if it was one of them. */
	public static boolean answer(ServerPlayer p, String mode, CompoundTag t, Npc n) {
		if (!mode.startsWith("tale")) return false;
		PlayerData d = Game.data(p);
		Run r = RUNS.get(p.getUUID());
		boolean answered = t.getBooleanOr("answered", false);
		int c = t.getIntOr("choice", -1);
		switch (mode) {
			case "tale_ask" -> {
				if (r == null || r.asked == null) return true;
				List<String> then = strings(r.asked, "then");
				String to = !answered || c < 0 || c >= then.size() ? then.get(then.size() - 1) : then.get(c);
				List<String> no = strings(r.asked, "no");
				String who = str(r.asked, "ask");
				r.asked = null;
				if ("stop".equals(to)) {
					REFUSED.put(p.getUUID(), r.s.id());
					end(p, r, false);
					if (!no.isEmpty()) Game.dialogue(p, n, "talk", Game.fill(p, no), Game.whoTag(label(who)));
				} else r.branch = to;
			}
			case "tale_pick" -> {
				if (r == null || r.asked == null) return true;
				List<String> of = strings(r.asked, "of");
				if (!answered || c < 0 || c >= of.size()) {
					pickAsk(p, r);
					return true;
				}
				r.picked = of.get(c);
				CompoundTag y = Game.yesNo();
				y.putString("cry", r.picked);
				Game.dialogue(p, null, "tale_pick_yes", List.of(Species.get(r.picked).name() + " looks at your hand, and then at you. Is this the one?"), y);
			}
			case "tale_pick_yes" -> {
				if (r == null || r.asked == null || r.picked == null) return true;
				if (!(answered && c == 0)) {
					pickAsk(p, r);
					return true;
				}
				r.asked = null;
				d.story.removeIf(s -> s.startsWith("j:pick:"));
				d.story.add("j:pick:" + r.picked);
				Stage st = STAGES.get(p.getUUID());
				WorldMon m = st == null ? null : st.mons.remove("pick_" + r.picked);
				if (m != null && !m.isRemoved()) Game.vanish((ServerLevel) p.level(), m);
				join(p, d, Species.get(r.picked), 5);
			}
			case "tale_home" -> {
				if (r != null) r.asked = null;
				List<Mon> kanto = new ArrayList<>(d.awayParty), rest = new ArrayList<>(d.awayBox);
				d.awayParty.clear();
				d.awayBox.clear();
				if (!answered || c == 0) {
					d.box.addAll(d.party);
					d.party.clear();
					d.party.addAll(kanto);
				} else d.box.addAll(kanto);
				d.box.addAll(rest);
				d.follow = 0;
				d.healAll();
				d.story.remove("j:team");
				Game.sync(p);
				sound(p, "caught");
				Game.dialogue(p, null, "tale", List.of(!answered || c == 0 ? "Your KANTO team is back with you! Your JOHTO team's in your PC's box, whenever you want them."
						: "Your KANTO team is in your PC's box, whenever you want them. They don't seem to mind."));
			}
			case "tale_swap" -> {
				if (!(answered && c == 0)) {
					Game.dialogue(p, n, "talk", List.of("Suit yourself, love. Tea's at six."), Game.whoTag("MUM"));
					return true;
				}
				boolean toKanto = d.story.contains("j:team");
				swap(p, d);
				Game.sync(p);
				sound(p, "caught");
				Game.dialogue(p, n, "talk", List.of(toKanto ? "Look at them! They've been ready since breakfast." : "I'll put the kettle on for them.",
						toKanto ? "Your KANTO team's with you. In JOHTO, it's your JOHTO team that goes." : "Your JOHTO team's with you."), Game.whoTag("MUM"));
			}
			default -> {
				// Read: the scene goes on by itself.
			}
		}
		return true;
	}

	// ---------- two teams ----------

	/** Your two teams (and their boxes) change places. */
	private static void swap(ServerPlayer p, PlayerData d) {
		List<Mon> pa = new ArrayList<>(d.party), bo = new ArrayList<>(d.box);
		d.party.clear();
		d.box.clear();
		d.party.addAll(d.awayParty);
		d.box.addAll(d.awayBox);
		d.awayParty.clear();
		d.awayBox.clear();
		d.awayParty.addAll(pa);
		d.awayBox.addAll(bo);
		d.follow = 0;
		if (!d.story.remove("j:team")) d.story.add("j:team");
		for (Mon m : d.party) m.heal();
	}

	/** Into JOHTO, or to defend your title at the LEAGUE: it's your JOHTO team that comes. */
	static void entered(ServerPlayer p, String place) {
		PlayerData d = Game.data(p);
		if (!d.story.contains("j:fresh") || d.story.contains("j:team") || d.story.contains("j:end") || playing(p) || Battles.in(p)) return;
		Places.Place pl = Places.get(place);
		boolean there = pl != null && "johto".equals(pl.region()) || place.startsWith("indigo_plateau") && again(d);
		if (!there || d.awayParty.isEmpty()) return;
		swap(p, d);
		Game.sync(p);
		Game.message(p, List.of("Your KANTO team went home to MUM.", "Your JOHTO team is with you."));
	}

	// ---------- talking to them ----------

	/** Someone in a scene, or MUM about your other team. True if it's been seen to. */
	public static boolean talk(ServerPlayer p, Npc n) {
		PlayerData d = Game.data(p);
		if (n.key().equals("in_house1_0") && d.story.contains("j:fresh") && !d.story.contains("j:garden") && !d.story.contains("j:end") && !d.awayParty.isEmpty()) {
			CompoundTag t = Game.yesNo();
			t.putString("who", "MUM");
			Game.dialogue(p, n, "tale_swap", List.of(d.story.contains("j:team") ? "Hello, love! Your KANTO team are out in the garden. They keep looking up the road."
					: "Hello, love! Your JOHTO lot have been asleep on the sofa all day.", "Shall we swap them over?"), t);
			return true;
		}
		if (!n.key().startsWith("tale_")) return false;
		Stage st = STAGES.get(p.getUUID());
		String who = n.key().substring(5);
		List<String> last = st == null ? null : st.last.get(who);
		if (last != null) {
			Game.dialogue(p, n, "talk", last, Game.whoTag(label(who)));
			return true;
		}
		// Not begun: walking up to them is what begins it, wherever you're standing.
		if (st != null && !st.done && ok(d, st.s.needs()) && (!st.s.fights() || d.anyHealthy()) && !playing(p)) {
			REFUSED.remove(p.getUUID());
			RUNS.put(p.getUUID(), new Run(st.s));
			return true;
		}
		Game.dialogue(p, n, "talk", List.of("..."), Game.whoTag(label(who)));
		return true;
	}

	/** One of a scene's creatures: what it's like. */
	static boolean talkMon(ServerPlayer p, WorldMon w) {
		if (!w.key().startsWith("tale:")) return false;
		String[] k = w.key().split(":");
		Species sp = Species.ALL.get(w.species());
		String name = sp == null ? "It" : sp.name();
		boolean ringed = k.length > 1 && (k[1].equals("link") || k[1].equals("well"));
		Stage st = STAGES.get(p.getUUID());
		CompoundTag t = new CompoundTag();
		if (!ringed || st != null && st.done) t.putString("cry", w.species());
		Game.dialogue(p, null, "talk", List.of(ringed && (st == null || !st.done) ? name + " doesn't look at you. Its eyes are grey."
				: k.length > 2 && k[2].startsWith("own") ? "It's " + name + ". It knows you." : name + " looks up at you."), t);
		return true;
	}

	// ---------- the three beasts ----------

	private record Spot(double x, double y, double z, float yaw) {}

	/**
	 * RAIKOU, ENTEI and SUICUNE, out in JOHTO once the BURNED TOWER's scene has woken them: each somewhere else every day, in
	 * the open and in sight of the path (data/johto_beasts.tsv, found on the map by tools/johto_outside90.py).
	 */
	private static final Map<String, List<Spot>> BEASTS = new LinkedHashMap<>();

	static {
		try (InputStream in = Tale.class.getResourceAsStream("/retromon/data/johto_beasts.tsv")) {
			for (String l : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
				String[] a = l.split("\t");
				if (l.startsWith("#") || a.length < 6) continue;
				BEASTS.computeIfAbsent(a[0], k -> new ArrayList<>())
						.add(new Spot(Double.parseDouble(a[2]), Double.parseDouble(a[3]), Double.parseDouble(a[4]), Float.parseFloat(a[5].trim())));
			}
		} catch (Exception e) {
			Retromon.LOG.error("Retromon: couldn't read where the beasts go", e);
		}
	}

	/** Every two seconds, outside: the ones near you put where they are today, and any that shouldn't be there gone. */
	static void beasts(ServerPlayer p) {
		if (!(p.level() instanceof ServerLevel level) || Interiors.in(p) || Battles.in(p) || playing(p)) return;
		PlayerData d = Game.data(p);
		long day = level.getServer().overworld().getDayTime() / 24000L;
		int i = 0;
		for (Map.Entry<String, List<Spot>> e : BEASTS.entrySet()) {
			String key = e.getKey();
			Spot s = e.getValue().get((int) Math.floorMod(day + 2L * i++, (long) e.getValue().size()));
			boolean wanted = d.story.contains("j:ash") && !d.statics.contains(key), there = false;
			for (WorldMon w : level.getEntitiesOfClass(WorldMon.class, p.getBoundingBox().inflate(100, 60, 100), w -> key.equals(w.key()))) {
				// (Beside you as the day turns, it stays till you've gone.)
				if (wanted && !there && (w.distanceToSqr(s.x(), s.y(), s.z()) < 1 || w.distanceToSqr(p) < 144)) there = true;
				else w.discard();
			}
			if (wanted && !there && Math.hypot(p.getX() - s.x(), p.getZ() - s.z()) < 90 && level.hasChunkAt(BlockPos.containing(s.x(), s.y(), s.z())))
				Game.placeMon(level, key, key, s.x(), s.y(), s.z(), s.yaw());
		}
	}

	// ---------- the EVENT PICKER ----------

	/** A game made for one of JOHTO's steps: which team's with you, which is away, who chose you. */
	static void event(PlayerData nd, int stage, String kanto, String johto, long seed) {
		if (!nd.story.contains("j:fresh")) return;
		List<Mon> k = Campaign.make(Campaign.pick(9, kanto, seed), 9, seed);
		for (Mon m : k) {
			m.picked = false;
			m.heal();
			nd.hall.add(MonTag.load(MonTag.save(m)));
			if (nd.story.contains("j:end")) nd.box.add(m);
			else nd.awayParty.add(m);
			nd.seen.add(m.species.id());
			nd.caught.add(m.species.id());
		}
		if (!nd.story.contains("j:end")) nd.story.add("j:team");
		nd.story.add("j:pick:" + johto);
		nd.story.add("j:hall");
	}
}
