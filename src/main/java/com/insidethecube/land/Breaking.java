package com.insidethecube.land;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Left click: one piece of a shared space at a time, and with layers in hand, one layer at a time off anything. */
public final class Breaking {
	private Breaking() {}

	/** Who's looking, for the pick key (the game doesn't say). */
	public static final ThreadLocal<Player> LOOKING = new ThreadLocal<>();

	/** The piece of a shared space that someone's aiming at, or null if it isn't one. */
	public static Piece aimed(BlockGetter level, BlockPos pos, Player player) {
		Cell cell = level.getBlockState(pos).getBlock() instanceof SharedBlock ? Cell.read(level, pos) : null;
		if (cell == null || cell.pieces().isEmpty()) return null;
		Vec3 eye = player.getEyePosition(), to = eye.add(player.getViewVector(1).scale(player.blockInteractionRange() + 2));
		double lift = Seats.get(level, pos) / 16.0, best = Double.MAX_VALUE;
		Piece hit = null;
		for (Piece p : cell.pieces()) {
			AABB box = new AABB(pos.getX(), pos.getY() + p.from() / 8.0, pos.getZ(), pos.getX() + 1, pos.getY() + p.to() / 8.0, pos.getZ() + 1).move(0, lift, 0);
			Optional<Vec3> at = box.contains(eye) ? Optional.of(eye) : box.clip(eye, to);
			if (at.isPresent() && at.get().distanceToSqr(eye) < best) {
				best = at.get().distanceToSqr(eye);
				hit = p;
			}
		}
		return hit != null ? hit : cell.pieces().getLast();
	}

	/** The piece the pick key means: what's aimed at, or with nobody to ask, the top one. */
	static Piece picked(LevelReader level, BlockPos pos) {
		Player p = LOOKING.get();
		if (p != null && p.level() == level) return aimed(level, pos, p);
		Cell cell = Cell.read(level, pos);
		return cell == null || cell.pieces().isEmpty() ? null : cell.pieces().getLast();
	}

	/** Whether breaking here takes only part of what's in the space. */
	public static boolean partial(Level level, BlockPos pos, Player player) {
		BlockState s = level.getBlockState(pos);
		if (s.getBlock() instanceof SharedBlock) return true;
		return player.getMainHandItem().getItem() instanceof LayerItem && (s.getBlock() instanceof LayerBlock || Layers.of(s.getBlock()) != null);
	}

	/** Takes the piece, or the layer. The same on both sides; drops and wear only happen on the server's. */
	public static boolean part(Level level, BlockPos pos, Player player) {
		BlockState s = level.getBlockState(pos);
		boolean one = player.getMainHandItem().getItem() instanceof LayerItem;
		Cell cell = Cell.read(level, pos);
		if (cell == null) cell = Cell.empty(level.getBlockState(pos.above()).getFluidState().isEmpty() ? Blocks.AIR.defaultBlockState() : Blocks.WATER.defaultBlockState())
				.with(new Piece(s.getBlock().defaultBlockState(), 0, 8));
		if (cell.pieces().isEmpty()) return level.removeBlock(pos, false);
		Piece p = s.getBlock() instanceof SharedBlock ? aimed(level, pos, player) : cell.pieces().getFirst();
		Cell left = cell;
		int taken = p.size();
		if (one) {
			// The pile comes down from its top; what hangs from above wears away from underneath.
			boolean piled = p.from() < cell.top();
			if (piled) for (Piece q : cell.pieces()) if (q.to() == cell.top()) p = q;
			if (p.slab() || p.size() == 1) {
				taken = p.size();
			} else {
				taken = 1;
				left = cell.without(p).with(piled ? p.at(p.from(), p.size() - 1) : p.at(p.from() + 1, p.size() - 1));
			}
		}
		if (left == cell) left = cell.without(p);

		BlockState look = p.look();
		ItemStack tool = player.getMainHandItem();
		boolean drops = !player.preventsBlockDrops() && player.hasCorrectToolForDrops(look);
		level.levelEvent(player, LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(look));
		left.settled().write(level, pos);
		level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, look));
		if (level instanceof ServerLevel && !player.preventsBlockDrops()) {
			tool.mineBlock(level, look, pos, player);
			if (drops) Block.popResource(level, pos, p.stack(taken));
		}
		return true;
	}
}
