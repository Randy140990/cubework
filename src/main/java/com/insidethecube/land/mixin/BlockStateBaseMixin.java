package com.insidethecube.land.mixin;

import com.insidethecube.land.SeatShapes;
import com.insidethecube.land.Seats;
import com.insidethecube.land.Surfaces;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A block that sits low is aimed at, walked on and lit where it sits. */
@Mixin(BlockBehaviour.BlockStateBase.class)
abstract class BlockStateBaseMixin {
	@Shadow
	protected abstract BlockState asState();

	@Shadow
	public abstract VoxelShape getShape(BlockGetter level, BlockPos pos, CollisionContext context);

	@Shadow
	public abstract VoxelShape getVisualShape(BlockGetter level, BlockPos pos, CollisionContext context);

	@Shadow
	public abstract VoxelShape getInteractionShape(BlockGetter level, BlockPos pos);

	@Inject(method = "getShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
			at = @At("HEAD"), cancellable = true)
	private void layoftheland$shape(BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
		if (!Seats.near(level)) return;
		VoxelShape s = SeatShapes.moved(level, pos, () -> getShape(level, pos, context));
		if (s != null) cir.setReturnValue(s);
	}

	@Inject(method = "getVisualShape", at = @At("HEAD"), cancellable = true)
	private void layoftheland$visual(BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
		if (!Seats.near(level)) return;
		VoxelShape s = SeatShapes.moved(level, pos, () -> getVisualShape(level, pos, context));
		if (s != null) cir.setReturnValue(s);
	}

	@Inject(method = "getInteractionShape", at = @At("HEAD"), cancellable = true)
	private void layoftheland$interaction(BlockGetter level, BlockPos pos, CallbackInfoReturnable<VoxelShape> cir) {
		if (!Seats.near(level)) return;
		VoxelShape s = SeatShapes.moved(level, pos, () -> getInteractionShape(level, pos));
		if (s != null) cir.setReturnValue(s);
	}

	@Inject(method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
			at = @At("HEAD"), cancellable = true)
	private void layoftheland$solid(BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
		if (!Seats.near(level)) return;
		VoxelShape s = SeatShapes.solid(asState(), level, pos, context);
		if (s != null) cir.setReturnValue(s);
	}

	@Inject(method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;", at = @At("HEAD"),
			cancellable = true)
	private void layoftheland$solid(BlockGetter level, BlockPos pos, CallbackInfoReturnable<VoxelShape> cir) {
		if (!Seats.near(level)) return;
		VoxelShape s = SeatShapes.solid(asState(), level, pos, CollisionContext.empty());
		if (s != null) cir.setReturnValue(s);
	}

	/** What stands on a block part of the way up is held by its top, whatever height that's at. */
	@Inject(method = "isFaceSturdy(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/block/SupportType;)Z",
			at = @At("RETURN"), cancellable = true)
	private void layoftheland$sturdy(BlockGetter level, BlockPos pos, Direction side, SupportType type, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ() && side.getAxis().isVertical() && Surfaces.asking() && Surfaces.holds(asState(), level, pos, side)) cir.setReturnValue(true);
	}

	@WrapMethod(method = "canSurvive")
	private boolean layoftheland$survive(LevelReader level, BlockPos pos, Operation<Boolean> original) {
		// (Only in a world that's being played: new terrain is made as it always was.)
		if (!(level instanceof Level)) return original.call(level, pos);
		boolean was = Surfaces.ask(true);
		try {
			return original.call(level, pos);
		} finally {
			Surfaces.ask(was);
		}
	}

	/** The top of its block space is open air, so nothing beside it is in its shade and your eyes aren't inside it. */
	@Inject(method = "getShadeBrightness", at = @At("HEAD"), cancellable = true)
	private void layoftheland$shade(BlockGetter level, BlockPos pos, CallbackInfoReturnable<Float> cir) {
		if (Seats.get(level, pos) != 0) cir.setReturnValue(1F);
	}

	@Inject(method = "isViewBlocking", at = @At("HEAD"), cancellable = true)
	private void layoftheland$view(BlockGetter level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		if (Seats.get(level, pos) != 0) cir.setReturnValue(false);
	}
}
