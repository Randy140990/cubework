package com.insidethecube.land;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/** The switch key: the block in your hand becomes its layers, and back. A block is eight layers either way. */
public final class Switching {
	private Switching() {}

	public static void now(ServerPlayer player) {
		ItemStack held = player.getMainHandItem();
		if (held.isEmpty() || player.isSpectator()) return;
		ItemStack other = Layers.other(held);
		if (other == null) {
			player.displayClientMessage(Component.translatable("message.layoftheland.no_layers", held.getHoverName()), true);
			return;
		}
		boolean toLayers = other.getItem() instanceof LayerItem;
		if (player.hasInfiniteMaterials()) {
			other.setCount(Math.min(held.getCount(), other.getMaxStackSize()));
			player.setItemInHand(InteractionHand.MAIN_HAND, other);
		} else {
			int whole = toLayers ? Math.min(held.getCount(), 8) : held.getCount() / 8;
			if (whole == 0) {
				player.displayClientMessage(Component.translatable("message.layoftheland.eight"), true);
				return;
			}
			other.setCount(toLayers ? whole * 8 : whole);
			ItemStack rest = held.copyWithCount(held.getCount() - (toLayers ? whole : whole * 8));
			player.setItemInHand(InteractionHand.MAIN_HAND, other);
			if (!rest.isEmpty() && !player.getInventory().add(rest)) player.drop(rest, false);
		}
		player.displayClientMessage(Component.translatable(toLayers ? "message.layoftheland.layers" : "message.layoftheland.block", other.getHoverName()), true);
	}
}
