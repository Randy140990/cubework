package com.insidethecube.land;

import java.util.Arrays;
import java.util.stream.IntStream;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.core.BlockPos;

/**
 * One chunk's seats: how far up or down each block that has been set down on something sits, in pixels (-15 to 15).
 * Read from any thread without a lock, as chunks are drawn on several; written only on its level's own.
 */
public final class SeatChunk {
	public static final Codec<SeatChunk> CODEC = Codec.INT_STREAM.xmap(s -> new SeatChunk(s.toArray()), c -> IntStream.of(c.pack()));

	/** World heights run from -2048 to 2047: 256 sections. */
	private static final int SECTIONS = 256, BASE = 128;

	private final byte[][] sections = new byte[SECTIONS][];
	private volatile int count;

	public SeatChunk() {}

	public SeatChunk(int[] packed) {
		for (int p : packed) set(p >> 22 & 15, (p >> 6 & 0xFFF) - 2048, p >> 18 & 15, (p & 63) - 32);
	}

	public int[] pack() {
		IntArrayList out = new IntArrayList(count);
		for (int s = 0; s < SECTIONS; s++) {
			byte[] d = sections[s];
			if (d == null) continue;
			for (int i = 0; i < 4096; i++) if (d[i] != 0) out.add((i & 15) << 22 | (i >> 4 & 15) << 18 | ((s - BASE << 4 | i >> 8) + 2048) << 6 | d[i] + 32);
		}
		return out.toIntArray();
	}

	public boolean isEmpty() {
		return count == 0;
	}

	public int get(int x, int y, int z) {
		int s = (y >> 4) + BASE;
		if (s < 0 || s >= SECTIONS) return 0;
		byte[] d = sections[s];
		return d == null ? 0 : d[(y & 15) << 8 | (z & 15) << 4 | x & 15];
	}

	public synchronized void set(int x, int y, int z, int px) {
		int s = (y >> 4) + BASE;
		if (s < 0 || s >= SECTIONS) return;
		byte[] d = sections[s];
		if (d == null) {
			if (px == 0) return;
			d = new byte[4096];
		}
		int i = (y & 15) << 8 | (z & 15) << 4 | x & 15;
		if (d[i] == 0 && px != 0) count++;
		if (d[i] != 0 && px == 0) count--;
		d[i] = (byte) px;
		sections[s] = d;
	}

	/** Every seat, for redrawing them when they arrive. */
	public void each(int cx, int cz, java.util.function.Consumer<BlockPos> to) {
		for (int p : pack()) to.accept(new BlockPos((cx << 4) + (p >> 22 & 15), (p >> 6 & 0xFFF) - 2048, (cz << 4) + (p >> 18 & 15)));
	}

	@Override
	public String toString() {
		return "SeatChunk" + Arrays.toString(pack());
	}
}
