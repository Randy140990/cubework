package com.insidethecube.retromon.mixin;

import com.insidethecube.retromon.client.Adventure;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Walking in the adventure: the keys move you in the camera's directions (up the screen is north, and the
 * diagonals), turning you to face the way you walk. Shift runs. No jumping (Space is the A button), and no
 * walking into water (until there's SURF; but in a cave whose water is the way on, Cerulean Cave's, you swim it); if
 * you're ever in it, you swim out.
 */
@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends ClientInput {
	@Inject(method = "tick", at = @At("TAIL"))
	private void retromon$walk(CallbackInfo ci) {
		if (!Adventure.active()) return;
		LocalPlayer player = Minecraft.getInstance().player;
		Input k = this.keyPresses;
		if (player != null && Adventure.followTicks > 0) {
			// Walking after someone: to the spot behind them, at a walk, then still.
			double dx = Adventure.followX - player.getX(), dz = Adventure.followZ - player.getZ();
			if (dx * dx + dz * dz < 0.12) {
				this.keyPresses = Input.EMPTY;
				this.moveVector = Vec2.ZERO;
				return;
			}
			float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
			player.setYRot(yaw);
			player.setYHeadRot(yaw);
			player.setXRot(10F);
			this.keyPresses = new Input(true, false, false, false, false, false, false);
			// ((0.90) Stairs are climbed at a walk at any speed: at TAB's 6x you'd be over the end of them in a step or two.)
			this.moveVector = new Vec2(0, Adventure.climbing ? 1F / Math.max(1, Adventure.speed) : 1);
			return;
		}
		if (player == null || Adventure.frozen > 0 || com.insidethecube.retromon.client.Device.busy() || com.insidethecube.retromon.client.Photo.on) {
			this.keyPresses = Input.EMPTY;
			this.moveVector = Vec2.ZERO;
			return;
		}
		boolean run = k.shift() || k.sprint();
		float yaw = Adventure.walkYaw(k.forward(), k.backward(), k.left(), k.right());
		boolean swimming = player.isInWater();
		if (Float.isNaN(yaw)) {
			Adventure.backOff = null;
			this.keyPresses = new Input(false, false, false, false, swimming, false, false);
			this.moveVector = Vec2.ZERO;
			return;
		}
		// ((0.60) Not in Cerulean Cave, whose water is the way through: FireRed's SURF, swum.)
		if (!swimming && waterAhead(player, yaw) && !com.insidethecube.retromon.game.Interiors.swims(player) && !com.insidethecube.retromon.game.Surf.client) {
			this.keyPresses = new Input(false, false, false, false, false, false, false);
			this.moveVector = Vec2.ZERO;
			player.setYRot(yaw);
			player.setYHeadRot(yaw);
			return;
		}
		// ((0.90) Just off some stairs with the same key still held: not straight back onto them.)
		if (Adventure.backOff != null && into(player, yaw, Adventure.backOff)) {
			this.keyPresses = new Input(false, false, false, false, false, false, false);
			this.moveVector = Vec2.ZERO;
			player.setYRot(yaw);
			player.setYHeadRot(yaw);
			return;
		}
		float now = player.getYRot();
		// ((0.90) As sharp a turn at any speed. You walk the way you face, so at TAB's 8x an eighth of a turn a tick swung you
		// round in an arc blocks wide: off to the side of where you were going, and at the foot of some stairs, onto them.)
		float most = 45F * Math.max(1, Adventure.speed);
		float turned = now + Mth.clamp(Mth.wrapDegrees(yaw - now), -most, most);
		player.setYRot(turned);
		player.setYHeadRot(turned);
		player.setXRot(10F);
		this.keyPresses = new Input(true, false, false, false, swimming, false, run);
		this.moveVector = new Vec2(0, 1);
	}

	/** Whether going on that way soon takes you into one of these boxes (x0, x1, z0, z1). */
	private static boolean into(LocalPlayer p, float yaw, double[][] ways) {
		double r = Math.toRadians(yaw);
		for (double d = 0; d <= 2.4; d += 0.2) {
			double x = p.getX() - Math.sin(r) * d, z = p.getZ() + Math.cos(r) * d;
			for (double[] b : ways) if (x > b[0] && x < b[1] && z > b[2] && z < b[3]) return true;
		}
		return false;
	}

	/** Water just ahead, at your feet or where you'd step down to. */
	private static boolean waterAhead(LocalPlayer p, float yaw) {
		Level level = p.level();
		double r = Math.toRadians(yaw);
		double x = p.getX() - Math.sin(r) * 0.75, z = p.getZ() + Math.cos(r) * 0.75;
		// ((0.79) A raised fountain's rim, out in the world: not stepped onto, as the water isn't.)
		if (level.dimension() == Level.OVERWORLD && com.insidethecube.retromon.game.KeepOut.in(x, p.getY(), z, 0.3)) return true;
		BlockPos feet = BlockPos.containing(x, p.getY() + 0.1, z);
		for (BlockPos at : new BlockPos[] {feet, feet.below(), feet.below(2)}) {
			if (level.getFluidState(at).is(FluidTags.WATER)) return true;
			if (!level.getBlockState(at).getCollisionShape(level, at).isEmpty()) return false;
		}
		return false;
	}
}
