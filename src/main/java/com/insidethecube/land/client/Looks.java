package com.insidethecube.land.client;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

import com.insidethecube.land.Piece;
import com.insidethecube.land.SharedEntity;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * How layers are drawn: the full block's own model, as the resource packs in use have it, cut to height as it's first
 * needed. So there's a picture for every material without a single picture or model file in the mod.
 */
public final class Looks {
	private Looks() {}

	/** Hands out a model made in code; nothing in it has to be loaded. */
	public record Root(BlockStateModel model) implements BlockStateModel.UnbakedRoot {
		@Override
		public BlockStateModel bake(BlockState state, ModelBaker baker) {
			return model;
		}

		@Override
		public Object visualEqualityGroup(BlockState state) {
			return this;
		}

		@Override
		public void resolveDependencies(ResolvableModel.Resolver resolver) {}
	}

	private static BlockStateModel modelOf(BlockState s) {
		return Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getBlockModel(s);
	}

	/** One piece of a material (or a slab) somewhere in the block space. Made afresh with every reload of the packs. */
	public static final class Layer implements BlockStateModel {
		private final BlockState look;
		private final float bottom, top;
		private final boolean slab;
		/** The block's own parts and their cut versions, in pairs: a handful at most, so it's read straight through. */
		private volatile BlockModelPart[] cut = {};

		public Layer(BlockState look, int from, int size) {
			this.slab = look.getBlock() instanceof SlabBlock;
			this.look = slab && from == 4 ? look.setValue(SlabBlock.TYPE, SlabType.TOP) : look;
			this.bottom = from / 8F;
			this.top = (from + size) / 8F;
		}

		@Override
		public void collectParts(RandomSource random, List<BlockModelPart> out) {
			List<BlockModelPart> whole = modelOf(look).collectParts(random);
			for (BlockModelPart p : whole) out.add(cut(p));
		}

		private BlockModelPart cut(BlockModelPart p) {
			BlockModelPart[] have = cut;
			for (int i = 0; i < have.length; i += 2) if (have[i] == p) return have[i + 1];
			synchronized (this) {
				have = cut;
				for (int i = 0; i < have.length; i += 2) if (have[i] == p) return have[i + 1];
				BlockModelPart made = slab ? Cut.move(p, top == 1 && bottom == 0.5F ? 0 : bottom, bottom, top) : Cut.cut(p, bottom, top);
				// (Connected-texture packs can hand over new parts every time: don't keep those for ever.)
				int keep = have.length < 128 ? have.length : 0;
				BlockModelPart[] next = new BlockModelPart[keep + 2];
				System.arraycopy(have, 0, next, 0, keep);
				next[keep] = p;
				next[keep + 1] = made;
				cut = next;
				return made;
			}
		}

		@Override
		public TextureAtlasSprite particleIcon() {
			return modelOf(look).particleIcon();
		}
	}

	/** A shared block space: each piece as it is on its own, in its own colours. */
	public static final class Shared implements BlockStateModel {
		private final Map<Piece, Layer> looks = new ConcurrentHashMap<>();

		@Override
		public void emitQuads(QuadEmitter to, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<Direction> hidden) {
			for (Piece p : SharedEntity.pieces(level, pos)) {
				Layer layer = looks.computeIfAbsent(p, k -> new Layer(k.look(), k.from(), k.size()));
				ChunkSectionLayer type = ItemBlockRenderTypes.getChunkRenderType(p.look());
				for (BlockModelPart part : layer.collectParts(random)) {
					for (int d = 0; d <= 6; d++) {
						Direction side = d == 6 ? null : Direction.from3DDataValue(d);
						if (side != null && hidden.test(side)) continue;
						for (BakedQuad q : part.getQuads(side)) {
							to.fromBakedQuad(q);
							to.cullFace(side);
							to.renderLayer(type);
							if (q.isTinted()) {
								int colour = ARGB.opaque(Minecraft.getInstance().getBlockColors().getColor(p.look(), level, pos, q.tintIndex()));
								to.color(colour, colour, colour, colour);
								to.tintIndex(-1);
							}
							to.emit();
						}
					}
				}
			}
		}

		@Override
		public void collectParts(RandomSource random, List<BlockModelPart> out) {}

		@Override
		public TextureAtlasSprite particleIcon() {
			return modelOf(Blocks.DIRT.defaultBlockState()).particleIcon();
		}

		@Override
		public TextureAtlasSprite particleSprite(BlockAndTintGetter level, BlockPos pos, BlockState state) {
			List<Piece> pieces = SharedEntity.pieces(level, pos);
			return pieces.isEmpty() ? particleIcon() : modelOf(pieces.getLast().look()).particleIcon();
		}
	}

	/** Cutting a block's model down to part of its height. */
	static final class Cut {
		private Cut() {}

		record Part(Map<Direction, List<BakedQuad>> sides, List<BakedQuad> rest, boolean useAmbientOcclusion, TextureAtlasSprite particleIcon) implements BlockModelPart {
			@Override
			public List<BakedQuad> getQuads(Direction side) {
				return side == null ? rest : sides.getOrDefault(side, List.of());
			}
		}

		/** A slab's model, moved up so its underside is at a height. */
		static Part move(BlockModelPart p, float up, float bottom, float top) {
			return build(p, bottom, top, q -> up == 0 ? q : with(q, y -> y + up, null));
		}

		static Part cut(BlockModelPart p, float bottom, float top) {
			float full = 0;
			TextureAtlasSprite above = null, below = null;
			for (int d = 0; d <= 6; d++) {
				for (BakedQuad q : p.getQuads(d == 6 ? null : Direction.from3DDataValue(d))) {
					for (int i = 0; i < 4; i++) full = Math.max(full, q.position(i).y());
					if (q.direction() == Direction.UP) above = q.sprite();
					if (q.direction() == Direction.DOWN) below = q.sprite();
				}
			}
			// Grass, paths and sandstone have a top edge drawn on their sides: that stays at the top, however thin it is.
			// Bricks and planks stay where they are, so a low wall's courses run on into the full block beside it.
			float lower = above != below ? top - full : 0;
			float height = full;
			return build(p, bottom, top, q -> {
				Direction d = q.direction();
				if (d.getAxis().isVertical() && flat(q)) {
					float y = q.position0().y();
					float to = y > height - 1e-4F ? top : y < 1e-4F ? bottom : y + lower;
					return to < bottom - 1e-4F || to > top + 1e-4F ? null : with(q, v -> to, null);
				}
				float low = Float.MAX_VALUE, high = -Float.MAX_VALUE;
				for (int i = 0; i < 4; i++) {
					low = Math.min(low, q.position(i).y() + lower);
					high = Math.max(high, q.position(i).y() + lower);
				}
				if (high <= bottom + 1e-5F || low >= top - 1e-5F) return null;
				return with(q, y -> Math.clamp(y + lower, bottom, top), y -> y - lower);
			});
		}

		private static boolean flat(BakedQuad q) {
			float y = q.position0().y();
			for (int i = 1; i < 4; i++) if (Math.abs(q.position(i).y() - y) > 1e-4F) return false;
			return true;
		}

		private interface Height {
			float at(float y);
		}

		private static Part build(BlockModelPart p, float bottom, float top, java.util.function.UnaryOperator<BakedQuad> change) {
			Map<Direction, List<BakedQuad>> sides = new EnumMap<>(Direction.class);
			List<BakedQuad> rest = new ArrayList<>();
			for (int i = 0; i <= 6; i++) {
				Direction side = i == 6 ? null : Direction.from3DDataValue(i);
				for (BakedQuad q : p.getQuads(side)) {
					BakedQuad made = change.apply(q);
					if (made == null) continue;
					// A top or underside that's no longer at the edge of the space can be seen whatever's next to it.
					boolean edge = side != null && (side == Direction.UP ? top > 0.999F : side != Direction.DOWN || bottom < 0.001F);
					if (edge) sides.computeIfAbsent(side, k -> new ArrayList<>()).add(made);
					else rest.add(made);
				}
			}
			return new Part(sides, rest, p.useAmbientOcclusion(), p.particleIcon());
		}

		/** The quad at other heights; its texture is cut, not squashed, when told which height each new one came from. */
		private static BakedQuad with(BakedQuad q, Height to, Height back) {
			Vector3fc[] at = new Vector3fc[4];
			long[] uv = new long[4];
			for (int i = 0; i < 4; i++) {
				Vector3fc a = q.position(i);
				float y = to.at(a.y());
				at[i] = new Vector3f(a.x(), y, a.z());
				uv[i] = q.packedUV(i);
				if (back == null) continue;
				float was = back.at(y);
				if (Math.abs(was - a.y()) < 1e-5F) continue;
				for (int j : new int[] {i + 1 & 3, i + 3 & 3}) {
					Vector3fc b = q.position(j);
					if (Math.abs(b.y() - a.y()) < 1e-5F || Math.abs(b.x() - a.x()) > 1e-4F || Math.abs(b.z() - a.z()) > 1e-4F) continue;
					float t = (was - a.y()) / (b.y() - a.y());
					long ua = q.packedUV(i), ub = q.packedUV(j);
					uv[i] = UVPair.pack(UVPair.unpackU(ua) + (UVPair.unpackU(ub) - UVPair.unpackU(ua)) * t, UVPair.unpackV(ua) + (UVPair.unpackV(ub) - UVPair.unpackV(ua)) * t);
					break;
				}
			}
			return new BakedQuad(at[0], at[1], at[2], at[3], uv[0], uv[1], uv[2], uv[3], q.tintIndex(), q.direction(), q.sprite(), q.shade(), q.lightEmission());
		}
	}
}
