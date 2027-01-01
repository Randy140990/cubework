package com.insidethecube.land;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** Layers in the hand: right click adds one, left click takes one away. */
public class LayerItem extends BlockItem {
	private final LayerBlock layer;

	public LayerItem(LayerBlock layer, Item.Properties properties) {
		super(layer, properties);
		this.layer = layer;
	}

	public LayerBlock layer() {
		return layer;
	}

	@Override
	public Component getName(ItemStack stack) {
		return layer.getName();
	}

	@Override
	@SuppressWarnings("deprecation")
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
		lines.accept(Component.translatable("item.layoftheland.layer.adds").withStyle(ChatFormatting.GRAY));
		lines.accept(Component.translatable("item.layoftheland.layer.takes").withStyle(ChatFormatting.GRAY));
	}
}
