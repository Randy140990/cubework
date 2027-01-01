package com.insidethecube.land.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.insidethecube.land.Land;
import com.insidethecube.land.LayerBlock;
import com.insidethecube.land.LayerItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.item.BlockModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3fc;

/** Every layer item, drawn from its block: one definition does for all of them. */
public final class LayerItemModel implements ItemModel {
	public static final Identifier ID = Land.id("layer");
	/** Held as a plain block is. */
	private static final Identifier POSE = Identifier.withDefaultNamespace("block/stone");

	public record Unbaked() implements ItemModel.Unbaked {
		public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

		@Override
		public void resolveDependencies(ResolvableModel.Resolver resolver) {
			resolver.markDependency(POSE);
		}

		@Override
		public ItemModel bake(BakingContext context) {
			ResolvedModel model = context.blockModelBaker().getModel(POSE);
			return new LayerItemModel(ModelRenderProperties.fromResolvedModel(context.blockModelBaker(), model, model.getTopTextureSlots()));
		}

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}
	}

	private record Made(List<BakedQuad> quads, Vector3fc[] extents, int[] tints, boolean animated) {}

	private final ModelRenderProperties pose;
	private final Map<LayerBlock, Made> made = new ConcurrentHashMap<>();

	private LayerItemModel(ModelRenderProperties pose) {
		this.pose = pose;
	}

	private static Made make(LayerBlock layer) {
		BlockState look = layer.source().defaultBlockState();
		List<BakedQuad> quads = new ArrayList<>();
		for (BlockModelPart p : new Looks.Layer(look, 0, 3).collectParts(RandomSource.create(42))) {
			for (Direction d : Direction.values()) quads.addAll(p.getQuads(d));
			quads.addAll(p.getQuads(null));
		}
		int most = -1;
		boolean animated = false;
		for (BakedQuad q : quads) {
			most = Math.max(most, q.tintIndex());
			animated |= q.sprite().contents().isAnimated();
		}
		int[] tints = new int[most + 1];
		for (int i = 0; i <= most; i++) tints[i] = ARGB.opaque(Minecraft.getInstance().getBlockColors().getColor(look, null, null, i));
		return new Made(quads, BlockModelWrapper.computeExtents(quads), tints, animated);
	}

	@Override
	public void update(ItemStackRenderState state, ItemStack stack, ItemModelResolver resolver, ItemDisplayContext context, ClientLevel level, ItemOwner owner, int seed) {
		if (!(stack.getItem() instanceof LayerItem item)) return;
		Made m = made.computeIfAbsent(item.layer(), LayerItemModel::make);
		state.appendModelIdentityElement(this);
		state.appendModelIdentityElement(item);
		ItemStackRenderState.LayerRenderState l = state.newLayer();
		if (stack.hasFoil()) {
			l.setFoilType(ItemStackRenderState.FoilType.STANDARD);
			state.setAnimated();
			state.appendModelIdentityElement(ItemStackRenderState.FoilType.STANDARD);
		}
		if (m.tints.length > 0) System.arraycopy(m.tints, 0, l.prepareTintLayers(m.tints.length), 0, m.tints.length);
		if (m.animated) state.setAnimated();
		l.setExtents(() -> m.extents);
		l.setRenderType(ItemBlockRenderTypes.getChunkRenderType(item.layer().source().defaultBlockState()) == ChunkSectionLayer.TRANSLUCENT ? Sheets.translucentBlockItemSheet()
				: Sheets.cutoutBlockSheet());
		pose.applyToLayer(l, context);
		if (!m.quads.isEmpty()) l.setParticleIcon(m.quads.getFirst().sprite());
		l.prepareQuadList().addAll(m.quads);
	}
}
