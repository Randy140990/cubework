package com.insidethecube.land;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.material.Fluids;

/**
 * What fills one block space, bottom to top. Read from whichever block is there and written back as the plainest block
 * that will do: the game's own slab or full block where that's all it is, a layer block for one material, and the
 * shared block only where two different things really do meet.
 */
public final class Cell {
	private final List<Piece> pieces;
	private final boolean water;

	private Cell(List<Piece> pieces, boolean water) {
		this.pieces = pieces;
		this.water = water;
	}

	public List<Piece> pieces() {
		return pieces;
	}

	/** What's in a part-filled space, or null if the block there isn't made of slabs or layers. */
	public static Cell read(BlockGetter level, BlockPos pos) {
		BlockState s = level.getBlockState(pos);
		boolean water = s.getFluidState().is(Fluids.WATER);
		if (s.getBlock() instanceof LayerBlock l) return new Cell(List.of(new Piece(l.source().defaultBlockState(), 0, s.getValue(LayerBlock.LAYERS))), water);
		if (s.getBlock() instanceof SlabBlock b) {
			SlabType type = s.getValue(SlabBlock.TYPE);
			return type == SlabType.DOUBLE ? null : new Cell(List.of(Piece.slab(b, type == SlabType.TOP ? 4 : 0)), water);
		}
		if (s.getBlock() instanceof SnowLayerBlock && s.getValue(SnowLayerBlock.LAYERS) < 8) {
			return new Cell(List.of(new Piece(Blocks.SNOW_BLOCK.defaultBlockState(), 0, s.getValue(SnowLayerBlock.LAYERS))), false);
		}
		if (s.getBlock() instanceof SharedBlock) return new Cell(SharedEntity.pieces(level, pos), water);
		return null;
	}

	/** An empty space, as far as placing goes (air, water, grass). */
	public static Cell empty(BlockState there) {
		return new Cell(List.of(), there.getFluidState().is(Fluids.WATER));
	}

	/** How high the pile standing on the floor of the space goes. */
	public int top() {
		int top = 0;
		for (Piece p : pieces) {
			if (p.from() != top) break;
			top = p.to();
		}
		return top;
	}

	public boolean free(int from, int to) {
		if (from < 0 || to > 8) return false;
		for (Piece p : pieces) if (p.from() < to && p.to() > from) return false;
		return true;
	}

	public Cell with(Piece piece) {
		List<Piece> out = new ArrayList<>(pieces);
		out.add(piece);
		out.sort(Comparator.comparingInt(Piece::from));
		for (int i = 0; i + 1 < out.size(); i++) {
			Piece a = out.get(i), b = out.get(i + 1);
			if (a.joins(b)) {
				out.set(i, a.at(a.from(), a.size() + b.size()));
				out.remove(i-- + 1);
			}
		}
		return new Cell(List.copyOf(out), water);
	}

	public Cell without(Piece piece) {
		List<Piece> out = new ArrayList<>(pieces);
		out.remove(piece);
		return new Cell(List.copyOf(out), water);
	}

	/** After something's taken out: ground doesn't hang in the air. Slabs do, and so does what's stuck to the top of the space. */
	public Cell settled() {
		int hung = 8;
		for (int i = pieces.size() - 1; i >= 0 && pieces.get(i).to() == hung; i--) hung = pieces.get(i).from();
		Cell out = new Cell(List.of(), water);
		int floor = 0;
		for (Piece p : pieces) {
			Piece now = p.slab() || p.from() >= hung ? p : p.at(floor, p.size());
			out = out.with(now);
			floor = now.to();
		}
		return out;
	}

	/** The block that is this. */
	public BlockState state() {
		if (pieces.isEmpty()) return (water ? Blocks.WATER : Blocks.AIR).defaultBlockState();
		Piece p = pieces.getFirst();
		if (pieces.size() == 1) {
			if (p.slab() && (p.from() == 0 || p.from() == 4)) {
				return p.look().setValue(SlabBlock.TYPE, p.from() == 0 ? SlabType.BOTTOM : SlabType.TOP).setValue(SlabBlock.WATERLOGGED, water);
			}
			if (!p.slab() && p.from() == 0) {
				if (p.size() == 8) return p.look();
				if (p.look().is(Blocks.SNOW_BLOCK)) return Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, p.size());
				LayerBlock layer = Layers.of(p.look().getBlock());
				if (layer != null) return layer.defaultBlockState().setValue(LayerBlock.LAYERS, p.size()).setValue(LayerBlock.WATERLOGGED, water);
			}
		} else if (pieces.size() == 2 && p.slab() && p.look() == pieces.get(1).look() && p.from() == 0 && pieces.get(1).from() == 4) {
			return p.look().setValue(SlabBlock.TYPE, SlabType.DOUBLE);
		}
		return SharedBlock.stateOf(pieces, water);
	}

	/** Puts it in the world. Whatever stands on it goes up or down with its surface. */
	public void write(Level level, BlockPos pos) {
		int before = Surfaces.top(level, pos);
		BlockState state = state();
		level.setBlock(pos, state, Block.UPDATE_ALL_IMMEDIATE);
		if (state.getBlock() instanceof SharedBlock && level.getBlockEntity(pos) instanceof SharedEntity e) e.set(pieces);
		Surfaces.settle(level, pos, before);
	}
}
