package com.insidethecube.land;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseCoralWallFanBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.RedstoneWallTorchBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.TripWireHookBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Right click: adding slabs and layers to a part-filled space, and choosing the seat of anything else. */
public final class Placing {
	private Placing() {}

	// ---------- slabs and layers ----------

	/** What a stack adds to a block space: a slab, or one layer. Null for everything else. */
	private static Piece filling(ItemStack stack, BlockItem item) {
		if (item instanceof LayerItem l) return new Piece(l.layer().source().defaultBlockState(), 0, 1);
		if (item.getBlock() instanceof SlabBlock s) return Piece.slab(s, 0);
		if (stack.is(Items.SNOW)) return new Piece(Blocks.SNOW_BLOCK.defaultBlockState(), 0, 1);
		return null;
	}

	/** Adds a slab or a layer where it was clicked. Null: nothing special about it, the game's own way will do. */
	public static InteractionResult fill(BlockPlaceContext c, BlockItem item) {
		ItemStack stack = c.getItemInHand();
		Piece f = filling(stack, item);
		if (f == null) return null;
		Level level = c.getLevel();
		boolean layer = item instanceof LayerItem, snow = stack.is(Items.SNOW);
		Direction face = c.getClickedFace();
		BlockPos clicked = c.replacingClickedOnBlock() ? c.getClickedPos() : c.getClickedPos().relative(face.getOpposite());
		Cell cell = Cell.read(level, clicked);
		double y = c.getClickLocation().y - clicked.getY() - Seats.get(level, clicked) / 16.0;
		int at = (int) Math.round(y * 8);

		if (face.getAxis().isVertical()) {
			boolean up = face == Direction.UP;
			// On (or under) a surface partway up the space: what's added goes straight onto it.
			if (cell != null && (up ? at < 8 : at > 0)) {
				int from = up ? at : at - f.size();
				if (cell.free(from, from + f.size())) return put(c, clicked, cell, f.at(from, f.size()));
				// (Too thick for what's left: the next space, sitting down onto this one.)
				if (up ? from + f.size() <= 8 : from >= 0) return InteractionResult.FAIL;
			}
			if (c.replacingClickedOnBlock() && cell == null) clicked = clicked.relative(face.getOpposite());
			BlockPos next = clicked.relative(face);
			Cell there = Cell.read(level, next);
			if (there != null) {
				int from = up ? 0 : 8 - f.size();
				return there.free(from, from + f.size()) ? put(c, next, there, f.at(from, f.size())) : InteractionResult.FAIL;
			}
			if (!layer || !level.getBlockState(next).canBeReplaced(c)) return null;
			return put(c, next, Cell.empty(level.getBlockState(next)), up ? f : f.at(7, 1));
		}

		BlockPos next = c.replacingClickedOnBlock() ? clicked : clicked.relative(face);
		Cell there = Cell.read(level, next);
		if (there == null) {
			if (!layer || !level.getBlockState(next).canBeReplaced(c)) return null;
			// Against a bank, over ground that's part-way up: onto the ground.
			Cell under = Cell.read(level, next.below());
			if (under != null && under.top() > 0 && under.free(under.top(), under.top() + 1)) return put(c, next.below(), under, f.at(under.top(), 1));
			return put(c, next, Cell.empty(level.getBlockState(next)), f);
		}
		int on = there.top();
		if (layer || snow) return there.free(on, on + 1) ? put(c, next, there, f.at(on, 1)) : InteractionResult.FAIL;
		double high = c.getClickLocation().y - next.getY() - Seats.get(level, next) / 16.0;
		int first = high > 0.5 ? 4 : there.free(0, 4) ? 0 : on, second = first == 4 ? there.free(0, 4) ? 0 : on : 4;
		for (int from : new int[] {first, second}) if (there.free(from, from + 4)) return put(c, next, there, f.at(from, 4));
		return InteractionResult.FAIL;
	}

	private static InteractionResult put(BlockPlaceContext c, BlockPos pos, Cell cell, Piece piece) {
		Level level = c.getLevel();
		Player player = c.getPlayer();
		if (!level.isInWorldBounds(pos) || player != null && !player.mayUseItemAt(pos, c.getClickedFace(), c.getItemInHand())) return InteractionResult.FAIL;
		boolean fresh = cell.pieces().isEmpty();
		int seat = fresh ? (piece.from() == 0 ? Surfaces.seatOn(level, pos.below()) : Surfaces.seatUnder(level, pos.above())) : Seats.get(level, pos);
		AABB box = new AABB(pos.getX(), pos.getY() + piece.from() / 8.0, pos.getZ(), pos.getX() + 1, pos.getY() + piece.to() / 8.0, pos.getZ() + 1).move(0, seat / 16.0, 0);
		for (Entity e : level.getEntities((Entity) null, box.deflate(1e-3), e -> !e.isRemoved() && e.blocksBuilding)) {
			// Ground that comes up a little under your feet lifts you. Anything more would be inside you.
			if (!(e instanceof LivingEntity) || piece.size() > 1 || e.getY() < box.minY - 1e-3) return InteractionResult.FAIL;
			if (!(e instanceof Player p) || p.isLocalPlayer()) e.setPos(e.getX(), box.maxY, e.getZ());
		}
		Cell now = cell.with(piece);
		if (fresh) {
			try (Setting s = Setting.down(level)) {
				Setting.chosen(level, now.state().getBlock(), seat);
				now.write(level, pos);
			}
		} else {
			now.write(level, pos);
		}
		ItemStack stack = c.getItemInHand();
		if (player instanceof ServerPlayer sp) net.minecraft.advancements.CriteriaTriggers.PLACED_BLOCK.trigger(sp, pos, stack);
		SoundType sound = piece.look().getSoundType();
		level.playSound(player, pos, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1) / 2, sound.getPitch() * 0.8F);
		level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, level.getBlockState(pos)));
		stack.consume(1, player);
		return InteractionResult.SUCCESS;
	}

	// ---------- everything else ----------

	/** The seat of a block about to be placed the game's own way. */
	public static int seat(BlockPlaceContext c, BlockState state) {
		Level level = c.getLevel();
		BlockPos pos = c.getClickedPos();
		Direction face = c.getClickedFace();
		if (c.replacingClickedOnBlock()) return Surfaces.seatOn(level, pos.below());
		if (face == Direction.UP) return Surfaces.seatOn(level, pos.below());
		if (face == Direction.DOWN) return Surfaces.seatUnder(level, pos.above());
		int beside = Seats.get(level, pos.relative(face.getOpposite()));
		// On the side of something: fixed to it or built on from it, it lines up. Furniture, plants and lights stand on the floor.
		if (fixed(state) || building(state) || level.getBlockState(pos.below()).isAir()) return beside;
		return Surfaces.seatOn(level, pos.below());
	}

	private static boolean fixed(BlockState s) {
		Block b = s.getBlock();
		if (b instanceof FaceAttachedHorizontalDirectionalBlock) return s.getValue(FaceAttachedHorizontalDirectionalBlock.FACE) == AttachFace.WALL;
		return b instanceof WallTorchBlock || b instanceof RedstoneWallTorchBlock || b instanceof LadderBlock || b instanceof WallSignBlock || b instanceof WallHangingSignBlock
				|| b instanceof WallBannerBlock || b instanceof WallSkullBlock || b instanceof TripWireHookBlock || b instanceof BaseCoralWallFanBlock || b instanceof VineBlock
				|| b instanceof MultifaceBlock || b instanceof CocoaBlock;
	}

	private static boolean building(BlockState s) {
		Block b = s.getBlock();
		return Layers.of(b) != null || b instanceof SlabBlock || b instanceof StairBlock || b instanceof WallBlock || b instanceof FenceBlock || b instanceof FenceGateBlock
				|| b instanceof IronBarsBlock || b instanceof TrapDoorBlock || b instanceof LeavesBlock;
	}
}
