package com.insidethecube.retromon.game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.insidethecube.retromon.engine.Mon;
import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;

/** Your adventure so far: your Pokémon, money, bag, badges, the trainers you've beaten and your Pokédex. */
public class PlayerData {
	public static final Codec<PlayerData> CODEC = CompoundTag.CODEC.xmap(PlayerData::load, PlayerData::save);

	public final List<Mon> party = new ArrayList<>();
	public final List<Mon> box = new ArrayList<>();
	public int money = 3000;
	/** The bag: item id to how many, in the order they went in. */
	public final Map<String, Integer> items = new LinkedHashMap<>();
	public final Set<String> badges = new LinkedHashSet<>(), beaten = new LinkedHashSet<>(), seen = new LinkedHashSet<>(), caught = new LinkedHashSet<>();
	/** One-off Pokémon you've caught, beaten or been given (they're gone from the world for you). */
	public final Set<String> statics = new LinkedHashSet<>();
	/** Whether you've had your first Pokémon yet. */
	public boolean started;
	/** Where you last healed (you go back there if you black out, or use an ESCAPE ROPE). */
	public boolean hasHeal;
	public double healX, healY, healZ;
	/** Whether the last place you were healed is inside (an interior), not out in the world. */
	public boolean healInside;
	/** Steps of REPEL left. */
	public int repel;
	/** The POKéMON the DAY CARE man (ROUTE 5) is raising for you, or null, and its level when you left it. */
	public Mon daycare;
	public int daycareLevel;
	/** The place you're in (or were last in). */
	public String place = "";
	/** The door in the world you last went in by (a shared room's way back out: every Center's, every Mart's), and the healing one's. */
	public String door = "", healDoor = "";
	/** Text speed: 0 slow, 1 mid, 2 fast. */
	public int textSpeed = 2;
	/** Which of your party walks with you (its place in the party). */
	public int follow;
	/** From the new-game intro: your name, your rival's and whether you're a boy or a girl. */
	public String name = "", rival = "", gender = "boy";
	/** Your clothes (from CLOTHES in the menu), as the wardrobe writes them; empty for the hero's own. */
	public String outfit = "";
	/** The places you've been (for the Town Map, and where you can fly). */
	public final Set<String> visited = new LinkedHashSet<>();
	/**
	 * The PARTY PICKER (for videos, 15:28): while a picked party's in use, your own party and badges are kept here, to
	 * come back with MY OWN PARTY; and which point the picked one's from.
	 */
	public final List<Mon> ownParty = new ArrayList<>();
	public final Set<String> ownBadges = new LinkedHashSet<>();
	public boolean picking;
	public String pickedAs = "";
	/**
	 * (0.90) The team that isn't with you, and its box: KANTO's, at home with MUM while you're starting again in JOHTO
	 * (or JOHTO's, while you've KANTO's out).
	 */
	public final List<Mon> awayParty = new ArrayList<>(), awayBox = new ArrayList<>();
	/** (0.90) Your KANTO team as the HALL OF FAME has it: the ECHO's, on MT. SILVER. */
	public final List<Mon> hall = new ArrayList<>();
	/** (0.71) The GAME CORNER's coins, in your COIN CASE (9,999 at most). */
	public int coins;
	/** (0.90) The KEY ITEM you've REGISTERed (its key uses it out in the world), or "". */
	public String registered = "";
	/**
	 * (0.71) The EVENT PICKER: while you're at a step of the story, your own game kept aside (its save), where you were
	 * (x, y, z, yaw: in the world, or in the room ownRoom, from its corner) and which step you're at.
	 */
	public CompoundTag ownGame;
	public double[] ownAt;
	public String ownRoom = "", eventAs = "";
	/** How far the story's come: "parcel" (carrying OAK's PARCEL), "pokedex" (Oak gave you the POKéDEX). */
	public final Set<String> story = new LinkedHashSet<>();

	/** Time played, in real seconds (the game's speed doesn't count). */
	public double played;
	/** When this game began (milliseconds since 1970; 0 if it's from before 0.28). */
	public long since;
	/** The world's time (ticks) at six in the morning of the adventure's first day, for the day count; -1 not yet known. */
	public long day0 = -1;

	public boolean hasDex() {
		return story.contains("pokedex");
	}

	/** (0.90) The first of your team who can fight, or null. */
	public Mon lead() {
		for (Mon m : party) if (!m.fainted()) return m;
		return null;
	}

	public boolean anyHealthy() {
		for (Mon m : party) if (!m.fainted()) return true;
		return false;
	}

	public void healAll() {
		for (Mon m : party) m.heal();
	}

	public void add(Mon m) {
		if (party.size() < 6) party.add(m);
		else box.add(m);
		caught.add(m.species.id());
		seen.add(m.species.id());
	}

	public int count(String item) {
		return items.getOrDefault(item, 0);
	}

	public void give(String item, int n) {
		items.merge(item, n, Integer::sum);
		if (items.get(item) <= 0) items.remove(item);
	}

	/** Takes one; false if there wasn't one. */
	public boolean take(String item) {
		int n = count(item);
		if (n <= 0) return false;
		if (n == 1) items.remove(item);
		else items.put(item, n - 1);
		return true;
	}

	private static String join(Set<String> s) {
		return String.join(",", s);
	}

	private static void split(String v, Set<String> into) {
		into.clear();
		if (!v.isEmpty()) into.addAll(Arrays.asList(v.split(",")));
	}

	public CompoundTag save() {
		CompoundTag t = new CompoundTag();
		t.put("party", MonTag.saveAll(party));
		t.put("box", MonTag.saveAll(box));
		t.putInt("money", money);
		CompoundTag bag = new CompoundTag();
		for (Map.Entry<String, Integer> e : items.entrySet()) bag.putInt(e.getKey(), e.getValue());
		t.put("bag", bag);
		StringBuilder order = new StringBuilder();
		for (String k : items.keySet()) order.append(order.isEmpty() ? "" : ",").append(k);
		t.putString("bagOrder", order.toString());
		t.putString("badges", join(badges));
		t.putString("beaten", join(beaten));
		t.putString("seen", join(seen));
		t.putString("caught", join(caught));
		t.putString("statics", join(statics));
		t.putBoolean("started", started);
		t.putBoolean("hasHeal", hasHeal);
		t.putBoolean("hin", healInside);
		t.putDouble("hx", healX);
		t.putDouble("hy", healY);
		t.putDouble("hz", healZ);
		t.putInt("repel", repel);
		if (daycare != null) {
			t.put("daycare", MonTag.save(daycare));
			t.putInt("daycareLevel", daycareLevel);
		}
		t.putString("place", place);
		t.putString("door", door);
		t.putString("hdoor", healDoor);
		t.putInt("textSpeed", textSpeed);
		t.putInt("follow", follow);
		t.putString("name", name);
		t.putString("rival", rival);
		t.putString("gender", gender);
		t.putString("outfit", outfit);
		t.putString("visited", join(visited));
		t.putString("story", join(story));
		t.putDouble("played", played);
		t.putLong("since", since);
		t.putLong("day0", day0);
		t.putInt("coins", coins);
		if (!registered.isEmpty()) t.putString("registered", registered);
		if (!awayParty.isEmpty()) t.put("awayParty", MonTag.saveAll(awayParty));
		if (!awayBox.isEmpty()) t.put("awayBox", MonTag.saveAll(awayBox));
		if (!hall.isEmpty()) t.put("hall", MonTag.saveAll(hall));
		if (ownGame != null) {
			t.put("ownGame", ownGame);
			if (ownAt != null && ownAt.length >= 4) {
				CompoundTag at = new CompoundTag();
				at.putDouble("x", ownAt[0]);
				at.putDouble("y", ownAt[1]);
				at.putDouble("z", ownAt[2]);
				at.putDouble("yaw", ownAt[3]);
				t.put("ownAt", at);
			}
			t.putString("ownRoom", ownRoom);
			t.putString("eventAs", eventAs);
		}
		if (picking) {
			t.putBoolean("picking", true);
			t.put("own", MonTag.saveAll(ownParty));
			t.putString("ownBadges", join(ownBadges));
			t.putString("pickedAs", pickedAs);
		}
		return t;
	}

	public static PlayerData load(CompoundTag t) {
		PlayerData d = new PlayerData();
		d.party.addAll(MonTag.loadAll(t.getListOrEmpty("party")));
		d.box.addAll(MonTag.loadAll(t.getListOrEmpty("box")));
		d.money = t.getIntOr("money", 3000);
		CompoundTag bag = t.getCompoundOrEmpty("bag");
		for (String k : t.getStringOr("bagOrder", "").split(",")) {
			if (k.isEmpty()) continue;
			int n = bag.getIntOr(k, 0);
			if (n > 0) d.items.put(k, n);
		}
		// Saves from before the bag.
		int balls = t.getIntOr("balls", 0), potions = t.getIntOr("potions", 0);
		if (balls > 0) d.give("poke_ball", balls);
		if (potions > 0) d.give("potion", potions);
		split(t.getStringOr("badges", ""), d.badges);
		split(t.getStringOr("beaten", ""), d.beaten);
		split(t.getStringOr("seen", ""), d.seen);
		split(t.getStringOr("caught", ""), d.caught);
		split(t.getStringOr("statics", ""), d.statics);
		d.started = t.getBooleanOr("started", false);
		d.hasHeal = t.getBooleanOr("hasHeal", false);
		d.healInside = t.getBooleanOr("hin", false);
		d.healX = t.getDoubleOr("hx", 0);
		d.healY = t.getDoubleOr("hy", 0);
		d.healZ = t.getDoubleOr("hz", 0);
		d.repel = t.getIntOr("repel", 0);
		if (t.get("daycare") instanceof CompoundTag dc) {
			d.daycare = MonTag.load(dc);
			d.daycareLevel = t.getIntOr("daycareLevel", d.daycare.level);
		}
		d.place = t.getStringOr("place", "");
		d.door = t.getStringOr("door", "");
		d.healDoor = t.getStringOr("hdoor", "");
		d.textSpeed = t.getIntOr("textSpeed", 2);
		d.follow = t.getIntOr("follow", 0);
		d.name = t.getStringOr("name", "");
		d.rival = t.getStringOr("rival", "");
		d.gender = t.getStringOr("gender", "boy");
		d.outfit = t.getStringOr("outfit", "");
		d.played = t.getDoubleOr("played", 0);
		d.since = t.getLongOr("since", 0L);
		d.day0 = t.getLongOr("day0", -1L);
		if (t.contains("story")) split(t.getStringOr("story", ""), d.story);
		// A save from before the errand (0.8 and older): you already had the POKéDEX.
		else if (d.started) d.story.add("pokedex");
		split(t.getStringOr("visited", ""), d.visited);
		d.coins = Math.max(0, Math.min(9999, t.getIntOr("coins", 0)));
		d.registered = t.getStringOr("registered", "");
		d.awayParty.addAll(MonTag.loadAll(t.getListOrEmpty("awayParty")));
		d.awayBox.addAll(MonTag.loadAll(t.getListOrEmpty("awayBox")));
		d.hall.addAll(MonTag.loadAll(t.getListOrEmpty("hall")));
		if (t.get("ownGame") instanceof CompoundTag og) {
			d.ownGame = og;
			if (t.get("ownAt") instanceof CompoundTag at)
				d.ownAt = new double[] {at.getDoubleOr("x", 0), at.getDoubleOr("y", 0), at.getDoubleOr("z", 0), at.getDoubleOr("yaw", 0)};
			d.ownRoom = t.getStringOr("ownRoom", "");
			d.eventAs = t.getStringOr("eventAs", "");
		}
		d.picking = t.getBooleanOr("picking", false);
		if (d.picking) {
			d.ownParty.addAll(MonTag.loadAll(t.getListOrEmpty("own")));
			split(t.getStringOr("ownBadges", ""), d.ownBadges);
			d.pickedAs = t.getStringOr("pickedAs", "");
		}
		return d;
	}
}
