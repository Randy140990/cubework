package com.insidethecube.retromon.game;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import com.insidethecube.retromon.engine.Item;
import com.insidethecube.retromon.engine.Mon;
import com.insidethecube.retromon.engine.Wild;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * (0.90) The other ways to meet wild POKéMON, which the TOWN MAP has always said each place has and nothing here did:
 * fishing (the OLD, GOOD and SUPER RODs, at the water's edge: SPACE, or the rod from your BAG), HEADBUTT (one of JOHTO's
 * trees, with somebody who knows it), and what's living in the water you SURF over (Game.step). What there is to find
 * at each place is the wild tables' (data/wild.tsv).
 */
public final class Angling {
	private Angling() {}

	private static final Random RNG = new Random();
	/** Best first. */
	private static final List<String> RODS = List.of("super_rod", "good_rod", "old_rod");

	private static final class Cast {
		int t, end;
		int hook = -1;
		boolean bite;
		Mon foe;
	}

	private static final Map<UUID, Cast> OUT = new HashMap<>();
	/** The tree each player's been asked about. */
	private static final Map<UUID, BlockPos> TREE = new HashMap<>();

	private static String rod(PlayerData d) {
		for (String r : RODS) if (d.count(r) > 0) return r;
		return null;
	}

	/** The water just ahead (at your feet or where you'd step down to), or null. */
	private static BlockPos waterAhead(ServerPlayer p) {
		ServerLevel lv = (ServerLevel) p.level();
		double r = Math.toRadians(p.getYRot());
		for (double d = 0.6; d <= 2.6; d += 0.35) for (int dy = 0; dy >= -2; dy--) {
			BlockPos b = BlockPos.containing(p.getX() - Math.sin(r) * d, p.getY() + 0.1 + dy, p.getZ() + Math.cos(r) * d);
			if (lv.getFluidState(b).is(FluidTags.WATER)) return b;
			if (dy < 0 && !lv.getBlockState(b).getCollisionShape(lv, b).isEmpty()) break;
		}
		return null;
	}

	/** The wild table for where you are and a way of meeting them: the place's, or the cave's floor's. */
	static Wild.Table table(ServerPlayer p, String method) {
		String time = Wild.timeOfDay(p.level().getDayTime());
		Wild.Table t = Game.data(p).place == null ? null : Wild.get(Game.data(p).place, method, time);
		Interiors.Room r = Interiors.roomOf(p);
		if (r != null) {
			Wild.Table own = Wild.get(r.id(), method, time);
			if (own != null) t = own;
		}
		return t;
	}

	private static CompoundTag choices(String... of) {
		CompoundTag c = new CompoundTag();
		ListTag l = new ListTag();
		for (String s : of) l.add(StringTag.valueOf(s));
		c.put("choices", l);
		return c;
	}

	/** SPACE facing the water: SURF, fish, or both, by what you have. */
	public static void water(ServerPlayer p) {
		if (Battles.in(p) || OUT.containsKey(p.getUUID())) return;
		String rod = rod(Game.data(p));
		boolean surf = !Surf.on(p) && Surf.surfer(p) != null;
		if (rod == null) {
			Surf.ask(p);
			return;
		}
		if (!surf) {
			Game.dialogue(p, null, "fish", List.of("The water is dyed a deep blue...", "Cast your " + Item.find(rod).name() + "?"), choices("YES", "NO"));
			return;
		}
		Game.dialogue(p, null, "water", List.of("The water is dyed a deep blue...", "What would you like to do?"), choices("SURF", "FISH", "NOTHING"));
	}

	/** A rod from the BAG (or registered). */
	static void cast(ServerPlayer p, String rod) {
		UUID id = p.getUUID();
		if (Battles.in(p) || OUT.containsKey(id)) return;
		if (waterAhead(p) == null || !Game.data(p).anyHealthy()) {
			Game.message(p, List.of("OAK: " + Game.player(p) + "! This isn't the time to use that!"));
			return;
		}
		ServerLevel lv = (ServerLevel) p.level();
		Cast c = new Cast();
		p.getInventory().setItem(p.getInventory().getSelectedSlot(), new ItemStack(Items.FISHING_ROD));
		FishingHook hook = new FishingHook(p, lv, 0, 0);
		if (lv.addFreshEntity(hook)) c.hook = hook.getId();
		lv.playSound(null, p.blockPosition(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.PLAYERS, 0.6F, 0.9F);
		c.end = 45 + RNG.nextInt(50);
		Wild.Table t = table(p, rod);
		int often = rod.equals("super_rod") ? 85 : rod.equals("good_rod") ? 70 : 55;
		if (t != null && RNG.nextInt(100) < often) c.foe = t.roll(RNG);
		OUT.put(id, c);
		hold(p);
	}

	private static void hold(ServerPlayer p) {
		CompoundTag h = new CompoundTag();
		h.putInt("ticks", 14);
		Net.send(p, "hold", h);
	}

	/** Each tick while the line's out: true, and nothing else goes on. */
	public static boolean tick(ServerPlayer p) {
		Cast c = OUT.get(p.getUUID());
		if (c == null) return false;
		c.t++;
		if (!c.bite && c.t % 4 == 0) hold(p);
		if (c.t < c.end) return true;
		if (c.foe == null) {
			reel(p);
			Game.dialogue(p, null, "talk", List.of("Not even a nibble..."));
			return false;
		}
		if (!c.bite) {
			c.bite = true;
			ServerLevel lv = (ServerLevel) p.level();
			Entity h = lv.getEntity(c.hook);
			Vec3 at = h == null ? p.position() : h.position();
			lv.sendParticles(ParticleTypes.SPLASH, at.x, at.y + 0.2, at.z, 40, 0.35, 0.15, 0.35, 0.1);
			lv.playSound(null, BlockPos.containing(at), SoundEvents.FISHING_BOBBER_SPLASH, SoundSource.PLAYERS, 0.8F, 1F);
			Game.dialogue(p, null, "fish_bite", List.of("Oh! A bite!"));
		}
		// (Half a minute to say so, or it's got away.)
		if (c.t > c.end + 600) reel(p);
		return OUT.containsKey(p.getUUID());
	}

	/** The line in, the rod away. */
	private static void reel(ServerPlayer p) {
		Cast c = OUT.remove(p.getUUID());
		if (c != null && p.level() instanceof ServerLevel lv && lv.getEntity(c.hook) instanceof FishingHook h) h.discard();
		empty(p);
	}

	/** No rod left in your hands (the line was out when the game was left). */
	static void empty(ServerPlayer p) {
		for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (p.getInventory().getItem(i).is(Items.FISHING_ROD)) p.getInventory().setItem(i, ItemStack.EMPTY);
	}

	public static void left(ServerPlayer p) {
		reel(p);
		TREE.remove(p.getUUID());
	}

	// ---------- HEADBUTT ----------

	/** SPACE at a tree's trunk. True if there's something to ask about it. */
	static boolean tree(ServerPlayer p, BlockPos at) {
		if (!(p.level() instanceof ServerLevel lv) || Battles.in(p) || table(p, "headbutt") == null) return false;
		if (!lv.getBlockState(at).is(BlockTags.LOGS) || !leafy(lv, at)) return false;
		Mon m = butter(p);
		if (m == null) return false;
		TREE.put(p.getUUID(), at);
		Game.dialogue(p, null, "headbutt", List.of("A POKéMON could be in this tree.", "Would " + m.name() + " like to HEADBUTT it?"), choices("YES", "NO"));
		return true;
	}

	private static Mon butter(ServerPlayer p) {
		for (Mon m : Game.data(p).party) if (!m.fainted() && m.moves.contains("headbutt")) return m;
		return null;
	}

	/** Whether it's a tree, not a post: leaves somewhere over it. */
	private static boolean leafy(ServerLevel lv, BlockPos at) {
		for (int y = 1; y <= 12; y++) for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (lv.getBlockState(at.offset(x, y, z)).is(BlockTags.LEAVES)) return true;
		return false;
	}

	private static void butt(ServerPlayer p) {
		BlockPos at = TREE.get(p.getUUID());
		Mon m = butter(p);
		Wild.Table t = table(p, "headbutt");
		if (at == null || m == null || t == null || !(p.level() instanceof ServerLevel lv)) return;
		BlockState trunk = lv.getBlockState(at), leaf = null;
		for (int y = 1; y <= 12 && leaf == null; y++) for (int x = -2; x <= 2 && leaf == null; x++) for (int z = -2; z <= 2 && leaf == null; z++) {
			BlockPos b = at.offset(x, y, z);
			if (lv.getBlockState(b).is(BlockTags.LEAVES)) leaf = lv.getBlockState(b);
		}
		lv.playSound(null, at, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 1F, 0.6F);
		lv.playSound(null, at, SoundEvents.CHERRY_LEAVES_BREAK, SoundSource.BLOCKS, 1F, 0.8F);
		lv.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, trunk), at.getX() + 0.5, at.getY() + 0.8, at.getZ() + 0.5, 16, 0.4, 0.4, 0.4, 0.05);
		if (leaf != null) lv.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, leaf), at.getX() + 0.5, at.getY() + 4, at.getZ() + 0.5, 90, 1.6, 1.2, 1.6, 0.03);
		// (Some trees are better than others, and always the same ones.)
		int good = Math.floorMod(at.getX() * 31 + at.getZ() * 17, 10), often = good == 0 ? 80 : good < 5 ? 55 : 30;
		if (RNG.nextInt(100) < often) {
			Cast c = new Cast();
			c.foe = t.roll(RNG);
			c.bite = true;
			OUT.put(p.getUUID(), c);
			Game.dialogue(p, null, "fish_bite", List.of(m.name() + " did a HEADBUTT!", "Something fell out of the tree!"));
		} else Game.dialogue(p, null, "talk", List.of(m.name() + " did a HEADBUTT!", "Nope. Nothing..."));
	}

	/** Answers to these questions. True if it was one of them. */
	public static boolean answer(ServerPlayer p, String mode, CompoundTag t) {
		int c = t.getBooleanOr("answered", false) ? t.getIntOr("choice", 1) : t.getBooleanOr("yes", false) ? 0 : 1;
		switch (mode) {
			case "fish" -> {
				String rod = rod(Game.data(p));
				if (c == 0 && rod != null) cast(p, rod);
			}
			case "water" -> {
				String rod = rod(Game.data(p));
				boolean said = t.getBooleanOr("answered", false);
				if (said && c == 0) Surf.start(p, true);
				else if (said && c == 1 && rod != null) cast(p, rod);
			}
			case "fish_bite" -> {
				Cast k = OUT.get(p.getUUID());
				Mon foe = k == null ? null : k.foe;
				reel(p);
				if (foe != null && Game.data(p).anyHealthy()) Battles.wild(p, foe, null);
			}
			case "headbutt" -> {
				if (c == 0) butt(p);
			}
			default -> {
				return false;
			}
		}
		return true;
	}

	/** (0.90) ROCK SMASH in a place with something under its rocks: now and then, there it is. */
	static Mon underRock(ServerPlayer p) {
		Wild.Table t = table(p, "rock_smash");
		return t != null && RNG.nextInt(100) < 40 ? t.roll(RNG) : null;
	}

	static void surprise(ServerPlayer p, Mon foe, List<String> lines) {
		Cast c = new Cast();
		c.foe = foe;
		c.bite = true;
		OUT.put(p.getUUID(), c);
		Game.dialogue(p, null, "fish_bite", lines);
	}
}
