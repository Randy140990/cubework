package com.insidethecube.land;

import java.util.List;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** One material, one to seven layers high (two pixels each). The eighth makes it the full block. */
public class LayerBlock extends Block implements SimpleWaterloggedBlock {
	public static final MapCodec<LayerBlock> CODEC = simpleCodec(p -> new LayerBlock(Blocks.STONE, p));
	public static final IntegerProperty LAYERS = IntegerProperty.create("layers", 1, 7);
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

	private static final VoxelShape[] SHAPES = new VoxelShape[8];
	/** What things can be fixed to: the layer itself, and its top as good as a full block's. */
	private static final VoxelShape[] SUPPORT = new VoxelShape[8];

	static {
		for (int n = 1; n < 8; n++) {
			SHAPES[n] = Block.box(0, 0, 0, 16, n * 2, 16);
			SUPPORT[n] = Shapes.or(SHAPES[n], Block.box(0, 15, 0, 16, 16, 16));
		}
	}

	private final Block source;

	public LayerBlock(Block source, Properties properties) {
		super(properties);
		this.source = source;
		registerDefaultState(stateDefinition.any().setValue(LAYERS, 1).setValue(WATERLOGGED, false));
	}

	/** The full block these are layers of. */
	public Block source() {
		return source;
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return CODEC;
	}

	@Override
	public MutableComponent getName() {
		return Component.translatable("block.layoftheland.layer", source.getName());
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LAYERS, WATERLOGGED);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(LAYERS)];
	}

	@Override
	protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
		return SUPPORT[state.getValue(LAYERS)];
	}

	@Override
	protected boolean useShapeForLightOcclusion(BlockState state) {
		return true;
	}

	@Override
	protected boolean isPathfindable(BlockState state, PathComputationType type) {
		return switch (type) {
			case LAND -> state.getValue(LAYERS) < 5;
			case WATER -> state.getFluidState().is(net.minecraft.tags.FluidTags.WATER);
			case AIR -> false;
		};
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

	/** Glass beside glass shows no line between them where the other is at least as high. */
	@Override
	protected boolean skipRendering(BlockState state, BlockState other, Direction side) {
		if (source.defaultBlockState().canOcclude()) return super.skipRendering(state, other, side);
		if (side.getAxis().isHorizontal() && other.is(this) && other.getValue(LAYERS) >= state.getValue(LAYERS)) return true;
		return other.is(source) && side != Direction.UP || super.skipRendering(state, other, side);
	}

	@Override
	protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
		return List.of(new ItemStack(this, state.getValue(LAYERS)));
	}

	/** What connected-texture packs take it for: its full block. */
	@Override
	public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side, BlockState asking, BlockPos askingPos) {
		return source.defaultBlockState();
	}
}
