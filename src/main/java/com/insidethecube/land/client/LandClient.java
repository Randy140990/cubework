package com.insidethecube.land.client;

import com.insidethecube.land.Land;
import com.insidethecube.land.LayerBlock;
import com.insidethecube.land.Layers;
import com.insidethecube.land.SeatChunk;
import com.insidethecube.land.Seats;
import com.insidethecube.land.net.Payloads;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.item.ItemModels;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.lwjgl.glfw.GLFW;

public final class LandClient implements ClientModInitializer {
	public static KeyMapping SWITCH;

	@Override
	public void onInitializeClient() {
		Seats.drawn = () -> Minecraft.getInstance().level;

		SWITCH = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.layoftheland.switch", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, KeyMapping.Category.register(Land.id("keys"))));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (SWITCH.consumeClick()) if (client.player != null && ClientPlayNetworking.canSend(Payloads.Switch.TYPE)) ClientPlayNetworking.send(new Payloads.Switch());
		});

		ClientPlayNetworking.registerGlobalReceiver(Payloads.ChunkSeats.TYPE, (p, c) -> {
			ClientLevel level = c.client().level;
			if (level != null) Seats.at(level).put(p.x(), p.z(), new SeatChunk(p.seats()));
		});
		ClientPlayNetworking.registerGlobalReceiver(Payloads.NewSeats.TYPE, (p, c) -> {
			ClientLevel level = c.client().level;
			if (level != null) for (int i = 0; i < p.at().length; i++) Seats.at(level).set(BlockPos.of(p.at()[i]), p.seats()[i]);
		});
		ClientChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> Seats.at(level).forget(chunk.getPos().x, chunk.getPos().z));

		ItemModels.ID_MAPPER.put(LayerItemModel.ID, LayerItemModel.Unbaked.MAP_CODEC);
		ModelLoadingPlugin.register(context -> {
			for (LayerBlock layer : Layers.all()) {
				context.registerBlockStateResolver(layer, r -> {
					for (BlockState s : layer.getStateDefinition().getPossibleStates()) r.setModel(s, new Looks.Root(new Looks.Layer(layer.source().defaultBlockState(), 0, s.getValue(LayerBlock.LAYERS))));
				});
			}
			context.registerBlockStateResolver(Layers.SHARED, r -> {
				Looks.Root root = new Looks.Root(new Looks.Shared());
				for (BlockState s : Layers.SHARED.getStateDefinition().getPossibleStates()) r.setModel(s, root);
			});
		});

		// (Only once the game's up: Iris isn't ready to say which blocks are see-through before that.)
		ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
			for (LayerBlock layer : Layers.all()) BlockRenderLayerMap.putBlock(layer, ItemBlockRenderTypes.getChunkRenderType(layer.source().defaultBlockState()));
		});
		for (LayerBlock layer : Layers.all()) {
			BlockState source = layer.source().defaultBlockState();
			// (Only asked about the parts of a model that say they're coloured: grass.)
			ColorProviderRegistry.BLOCK.register((s, level, pos, tint) -> Minecraft.getInstance().getBlockColors().getColor(source, level, pos, tint), layer);
		}
	}
}
