package com.insidethecube.land;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A block space with more than one thing in it: two slabs, a dusting of sand on dirt, a floor over a ceiling. */
public class SharedBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
	public static final MapCodec<SharedBlock> CODEC = simpleCodec(SharedBlock::new);
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	public static final IntegerProperty LIGHT = BlockStateProperties.LEVEL;
	public static final EnumProperty<Fill> FILL = EnumProperty.create("fill", Fill.class);

	/** Which ends of the space are closed off: what light and hidden faces go by, which only see the block's state. */
	public enum Fill implements StringRepresentable {
		NONE, BOTTOM, TOP, BOTH, FULL;

		@Override
		public String getSerializedName() {
			return name().toLowerCase(java.util.Locale.ROOT);
		}
	}

	private static final VoxelShape FLOOR = Block.box(0, 0, 0, 16, 2, 16), CEILING = Block.box(0, 14, 0, 16, 16, 16), BOTH = Shapes.or(FLOOR, CEILING);

	public SharedBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(WATERLOGGED, false).setValue(LIGHT, 0).setValue(FILL, Fill.NONE));
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(WATERLOGGED, LIGHT, FILL);
	}

	static BlockState stateOf(List<Piece> pieces, boolean water) {
		int light = 0, end = 0;
		boolean solid = true, bottom = false, top = false;
		for (Piece p : pieces) {
			light = Math.max(light, p.look().getLightEmission());
			boolean opaque = p.look().canOcclude();
			if (!opaque || p.from() != end) solid = false;
			end = p.to();
			if (opaque && p.from() == 0) bottom = true;
			if (opaque && p.to() == 8) top = true;
		}
		if (end != 8) solid = false;
		Fill fill = solid ? Fill.FULL : bottom && top ? Fill.BOTH : bottom ? Fill.BOTTOM : top ? Fill.TOP : Fill.NONE;
		return Layers.SHARED.defaultBlockState().setValue(WATERLOGGED, water && end != 8).setValue(LIGHT, light).setValue(FILL, fill);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new SharedEntity(pos, state);
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		VoxelShape out = Shapes.empty();
		for (Piece p : SharedEntity.pieces(level, pos)) out = Shapes.or(out, Block.box(0, p.from() * 2, 0, 16, p.to() * 2, 16));
		return out.isEmpty() ? Shapes.block() : out;
	}

	@Override
	protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
		return Shapes.or(getShape(state, level, pos, CollisionContext.empty()), Block.box(0, 15, 0, 16, 16, 16));
	}

	@Override
	protected VoxelShape getOcclusionShape(BlockState state) {
		return switch (state.getValue(FILL)) {
			case NONE -> Shapes.empty();
			case BOTTOM -> FLOOR;
			case TOP -> CEILING;
			case BOTH -> BOTH;
			case FULL -> Shapes.block();
		};
	}

	@Override
	protected boolean useShapeForLightOcclusion(BlockState state) {
		return state.getValue(FILL) != Fill.FULL;
	}

	@Override
	protected boolean propagatesSkylightDown(BlockState state) {
		return state.getValue(FILL) != Fill.FULL;
	}

	@Override
	protected FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos other, BlockState otherState,
			RandomSource random) {
		if (state.getValue(WATERLOGGED)) ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		return super.updateShape(state, level, ticks, pos, side, other, otherState, random);
	}

	/** As hard as the piece you're aiming at, with the tool that's right for it. */
	@Override
	protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
		Piece p = Breaking.aimed(level, pos, player);
		return p == null ? super.getDestroyProgress(state, player, level, pos) : p.look().getDestroyProgress(player, level, pos);
	}

	/** Blown up, pushed out or broken by anything but a hand: everything in it drops. */
	@Override
	protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
		List<ItemStack> out = new ArrayList<>();
		if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof SharedEntity e) for (Piece p : e.pieces()) out.add(p.stack(p.size()));
		return out;
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean data) {
		Piece p = Breaking.picked(level, pos);
		return p == null ? ItemStack.EMPTY : p.slab() ? p.stack(4) : p.stack(1);
	}
}
