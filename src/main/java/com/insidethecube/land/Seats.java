package com.insidethecube.land;

import java.util.function.Supplier;

import it.unimi.dsi.fastutil.longs.Long2ByteLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Which blocks in a level sit lower (or higher) than their block space, and by how much. Nothing else about them
 * changes: a furnace on a path two pixels thick is the game's own furnace in the space above, sitting 14 pixels down.
 */
public final class Seats {
	/** The level being drawn: what chunk builders' own copies of the world belong to. */
	public static Supplier<Level> drawn = () -> null;

	private final Level level;
	/** Replaced whole, never changed, so that other threads can read it. */
	private volatile Long2ObjectOpenHashMap<SeatChunk> chunks = new Long2ObjectOpenHashMap<>();
	private volatile boolean any;
	/** On a server: changes its players haven't been told of yet. */
	private final Long2ByteLinkedOpenHashMap news = new Long2ByteLinkedOpenHashMap();

	public Seats(Level level) {
		this.level = level;
	}

	public static Seats at(Level level) {
		return ((SeatHolder) level).layoftheland$seats();
	}

	/** The seats a view of the world belongs to, or null (a world being generated has none). */
	public static Seats of(BlockGetter view) {
		if (view instanceof SeatHolder h) return h.layoftheland$seats();
		if (view instanceof BlockAndTintGetter && !(view instanceof LevelReader)) {
			Level l = drawn.get();
			return l == null ? null : at(l);
		}
		return null;
	}

	/** How many pixels up (or, mostly, down) the block here sits. */
	public static int get(BlockGetter view, BlockPos pos) {
		Seats s = of(view);
		return s == null ? 0 : s.get(pos.getX(), pos.getY(), pos.getZ());
	}

	/** Whether anything in this world sits low at all. Asked before every shape the game looks up, so it's as short as can be. */
	public static boolean near(BlockGetter view) {
		Seats s = of(view);
		return s != null && s.any;
	}

	public boolean any() {
		return any;
	}

	public int get(int x, int y, int z) {
		if (!any) return 0;
		SeatChunk c = chunks.get(ChunkPos.asLong(x >> 4, z >> 4));
		return c == null ? 0 : c.get(x, y, z);
	}

	/** Sets a block's seat, tells players, and has it redrawn. */
	public void set(BlockPos pos, int px) {
		if (Math.abs(px) > 15 || get(pos.getX(), pos.getY(), pos.getZ()) == px) return;
		long key = ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);
		SeatChunk c = chunks.get(key);
		if (c == null) {
			c = new SeatChunk();
			put(key, c);
			if (level instanceof ServerLevel) level.getChunk(pos.getX() >> 4, pos.getZ() >> 4).setAttached(Land.SEATS, c);
		}
		c.set(pos.getX(), pos.getY(), pos.getZ(), px);
		if (level instanceof ServerLevel) {
			level.getChunk(pos.getX() >> 4, pos.getZ() >> 4).markUnsaved();
			news.put(pos.asLong(), (byte) px);
		} else {
			redraw(pos);
		}
	}

	private void redraw(BlockPos pos) {
		BlockState s = level.getBlockState(pos);
		level.setBlocksDirty(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), s.isAir() ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState() : s);
	}

	/** The changes since last asked, or null. */
	public Long2ByteLinkedOpenHashMap takeNews() {
		if (news.isEmpty()) return null;
		Long2ByteLinkedOpenHashMap out = new Long2ByteLinkedOpenHashMap(news);
		news.clear();
		return out;
	}

	public SeatChunk chunk(int x, int z) {
		return chunks.get(ChunkPos.asLong(x, z));
	}

	private synchronized void put(long key, SeatChunk c) {
		Long2ObjectOpenHashMap<SeatChunk> next = new Long2ObjectOpenHashMap<>(chunks);
		if (c == null) next.remove(key);
		else next.put(key, c);
		chunks = next;
		any = !next.isEmpty();
	}

	/** A whole chunk's seats, as it arrives (on a client) or loads (on a server). */
	public void put(int x, int z, SeatChunk c) {
		put(ChunkPos.asLong(x, z), c);
	}

	public void forget(int x, int z) {
		if (chunks.containsKey(ChunkPos.asLong(x, z))) put(ChunkPos.asLong(x, z), null);
	}

	static void loaded(ServerLevel level, LevelChunk chunk) {
		SeatChunk c = chunk.getAttached(Land.SEATS);
		if (c != null && !c.isEmpty()) at(level).put(chunk.getPos().x, chunk.getPos().z, c);
	}

	/** Called for every block that changes in a loaded chunk: who keeps a seat, who gets one, who gives it up. */
	public void changed(BlockPos pos, BlockState from, BlockState to) {
		Setting now = Setting.current();
		if (now != null && now.level() == level) {
			Integer px = now.seat(pos, from, to);
			if (px != null) {
				set(pos, px);
				return;
			}
		}
		if (!any) return;
		boolean gone = to.isAir() || to.liquid();
		if (gone) {
			set(pos, 0);
		} else if (level instanceof ServerLevel && (from.isAir() || from.liquid())) {
			// (Only the server works this out. Players are told the seat just ahead of the block, and mustn't lose it again here.)
			// Sugar cane, cactus, bamboo and vines grow on from what they grow out of.
			int px = 0;
			if (level.getBlockState(pos.below()).is(to.getBlock())) px = get(pos.getX(), pos.getY() - 1, pos.getZ());
			else if (level.getBlockState(pos.above()).is(to.getBlock())) px = get(pos.getX(), pos.getY() + 1, pos.getZ());
			set(pos, px);
		}
		// (Anything else took the old one's place: a log stripped, a furnace lit, dirt that grass spread to.)
	}
}
