package com.insidethecube.land;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** What's in a shared block space. It never ticks. */
public class SharedEntity extends BlockEntity {
	private volatile List<Piece> pieces = List.of();

	public SharedEntity(BlockPos pos, BlockState state) {
		super(Layers.SHARED_ENTITY, pos, state);
	}

	public List<Piece> pieces() {
		return pieces;
	}

	public static List<Piece> pieces(BlockGetter level, BlockPos pos) {
		// (Chunks are drawn on other threads, from a copy that keeps what each block entity says about its looks.)
		if (level.getBlockEntityRenderData(pos) instanceof List<?> l) {
			@SuppressWarnings("unchecked")
			List<Piece> out = (List<Piece>) l;
			return out;
		}
		return List.of();
	}

	void set(List<Piece> pieces) {
		this.pieces = List.copyOf(pieces);
		setChanged();
		if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
	}

	@Override
	public Object getRenderData() {
		return pieces;
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.store("pieces", Piece.CODEC.listOf(), pieces);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		pieces = List.copyOf(in.read("pieces", Piece.CODEC.listOf()).orElse(List.of()));
		if (level != null && level.isClientSide()) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveCustomOnly(registries);
	}
}
