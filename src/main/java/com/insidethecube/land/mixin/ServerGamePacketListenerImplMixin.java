package com.insidethecube.land.mixin;

import com.insidethecube.land.Breaking;
import com.insidethecube.land.Seats;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.protocol.game.ServerboundPickItemFromBlockPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** The game turns down a click that's more than a block from the middle of what was clicked: that's measured from where it sits. */
@Mixin(ServerGamePacketListenerImpl.class)
abstract class ServerGamePacketListenerImplMixin {
	@Shadow
	public ServerPlayer player;

	@WrapOperation(method = "handleUseItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;atCenterOf(Lnet/minecraft/core/Vec3i;)Lnet/minecraft/world/phys/Vec3;"))
	private Vec3 layoftheland$middle(Vec3i pos, Operation<Vec3> original) {
		return original.call(pos).add(0, Seats.get(player.level(), new BlockPos(pos)) / 16.0, 0);
	}

	/** The pick key takes the piece you're aiming at. */
	@WrapMethod(method = "handlePickItemFromBlock")
	private void layoftheland$pick(ServerboundPickItemFromBlockPacket packet, Operation<Void> original) {
		Breaking.LOOKING.set(player);
		try {
			original.call(packet);
		} finally {
			Breaking.LOOKING.remove();
		}
	}
}
