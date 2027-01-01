package com.insidethecube.land;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Part of a block space: what it's made of, how far up it starts and how thick it is, in eighths of a block. Made of a
 * slab (always four thick, and its bottom slab's state here), or of a full block's material.
 */
public record Piece(BlockState look, int from, int size) {
	public static final Codec<Piece> CODEC = RecordCodecBuilder.create(i -> i.group(
			BlockState.CODEC.fieldOf("look").forGetter(Piece::look),
			Codec.intRange(0, 7).fieldOf("from").forGetter(Piece::from),
			Codec.intRange(1, 8).fieldOf("size").forGetter(Piece::size)).apply(i, Piece::new));

	public int to() {
		return from + size;
	}

	public boolean slab() {
		return look.getBlock() instanceof SlabBlock;
	}

	public Piece at(int from, int size) {
		return new Piece(look, from, size);
	}

	/** One piece with another straight on top of it, if they're the same stuff. */
	boolean joins(Piece above) {
		return !slab() && look == above.look && to() == above.from;
	}

	/** What breaking it gives back. */
	public ItemStack stack(int eighths) {
		if (slab()) return new ItemStack(look.getBlock());
		if (look.is(Blocks.SNOW_BLOCK)) return new ItemStack(Blocks.SNOW, eighths);
		if (eighths == 8) return new ItemStack(look.getBlock());
		LayerBlock layer = Layers.of(look.getBlock());
		return layer == null ? ItemStack.EMPTY : new ItemStack(layer, eighths);
	}

	static Piece slab(Block slab, int from) {
		return new Piece(slab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM).setValue(SlabBlock.WATERLOGGED, false), from, 4);
	}
}
