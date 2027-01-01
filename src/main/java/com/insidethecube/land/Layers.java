package com.insidethecube.land;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.insidethecube.land.mixin.HolderReferenceAccessor;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirtPathBlock;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RedStoneOreBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Which blocks come in layers, and the blocks made for them. The list isn't written down: it's every plain full block
 * the game has (no workings, no insides), so a new version's new blocks are in it from the start.
 */
public final class Layers {
	private Layers() {}

	/** Full blocks that do something, or that only creative commands should place. */
	private static final Set<String> NOT = Set.of(
			"barrier", "bedrock", "structure_void", "jigsaw", "light", "command_block", "chain_command_block", "repeating_command_block", "structure_block", "test_block",
			"test_instance_block", "crafting_table", "cartography_table", "fletching_table", "smithing_table", "loom", "stonecutter", "note_block", "tnt", "target",
			"observer", "redstone_lamp", "respawn_anchor", "lodestone", "slime_block", "honey_block", "sponge", "wet_sponge", "carved_pumpkin", "jack_o_lantern",
			"farmland", "frosted_ice", "snow_block", "powder_snow", "piston", "sticky_piston", "crafter", "chorus_flower", "chorus_plant", "spawner", "trial_spawner",
			"vault", "sculk_catalyst", "sculk_shrieker", "sculk_sensor", "dried_ghast", "heavy_core", "creaking_heart", "redstone_block");

	private static final Map<Block, LayerBlock> BY_SOURCE = new IdentityHashMap<>();
	private static final List<LayerBlock> ALL = new ArrayList<>();

	public static SharedBlock SHARED;
	public static BlockEntityType<SharedEntity> SHARED_ENTITY;

	/** Every layer block, ground first. */
	public static List<LayerBlock> all() {
		return ALL;
	}

	/** The layers of a full block, or null when it doesn't come in layers. */
	public static LayerBlock of(Block source) {
		return BY_SOURCE.get(source);
	}

	static void register() {
		List<Block> sources = new ArrayList<>();
		for (Block b : BuiltInRegistries.BLOCK) if (fits(b)) sources.add(b);
		for (Block source : sources) {
			Identifier id = Land.id(BuiltInRegistries.BLOCK.getKey(source).getPath() + "_layer");
			ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id);
			LayerBlock layer = Registry.register(BuiltInRegistries.BLOCK, key, new LayerBlock(source, properties(source).setId(key)));
			ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
			LayerItem item = Registry.register(BuiltInRegistries.ITEM, itemKey, new LayerItem(layer, new Item.Properties().setId(itemKey)));
			item.registerBlocks(Item.BY_BLOCK, item);
			BY_SOURCE.put(source, layer);
			ALL.add(layer);
			FlammableBlockRegistry.Entry fire = FlammableBlockRegistry.getDefaultInstance().get(source);
			if (fire != null && (fire.getBurnChance() > 0 || fire.getSpreadChance() > 0)) FlammableBlockRegistry.getDefaultInstance().add(layer, fire);
		}
		// One picture definition does for all of them.
		DefaultItemComponentEvents.MODIFY.register(c -> c.modify(i -> i instanceof LayerItem, (b, i) -> b.set(DataComponents.ITEM_MODEL, Land.id("layer"))));
		ResourceKey<Block> shared = ResourceKey.create(Registries.BLOCK, Land.id("shared"));
		SHARED = Registry.register(BuiltInRegistries.BLOCK, shared, new SharedBlock(BlockBehaviour.Properties.of().strength(1.5F, 6F).sound(SoundType.STONE).dynamicShape()
				.noLootTable().lightLevel(s -> s.getValue(SharedBlock.LIGHT)).isViewBlocking((s, l, p) -> s.getValue(SharedBlock.FILL) == SharedBlock.Fill.FULL)
				.isSuffocating((s, l, p) -> s.getValue(SharedBlock.FILL) == SharedBlock.Fill.FULL)
				.isRedstoneConductor((s, l, p) -> s.getValue(SharedBlock.FILL) == SharedBlock.Fill.FULL).setId(shared)));
		SHARED_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Land.id("shared"), FabricBlockEntityTypeBuilder.create(SharedEntity::new, SHARED).build());

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Land.id("layers"), FabricItemGroup.builder().title(Component.translatable("itemGroup.layoftheland"))
				.icon(() -> new ItemStack(of(Blocks.GRASS_BLOCK))).displayItems((params, out) -> ordered().forEach(out::accept)).build());
	}

	/** The tab's order: ground, then stone, then everything built, each as the game lists them. */
	private static List<LayerBlock> ordered() {
		Comparator<LayerBlock> ground = Comparator.comparingInt(b -> group(b.source().defaultBlockState()));
		return ALL.stream().sorted(ground).toList();
	}

	private static int group(BlockState s) {
		if (s.is(Blocks.GRASS_BLOCK)) return 0;
		if (s.is(BlockTags.DIRT) || s.is(Blocks.DIRT_PATH)) return 1;
		if (s.is(BlockTags.SAND) || s.is(Blocks.GRAVEL) || s.is(Blocks.CLAY) || s.is(Blocks.SOUL_SAND) || s.is(Blocks.SOUL_SOIL) || s.is(BlockTags.NYLIUM) || s.is(BlockTags.ICE)) return 2;
		if (s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.BASE_STONE_NETHER) || s.is(Blocks.SANDSTONE) || s.is(Blocks.RED_SANDSTONE) || s.is(Blocks.CALCITE)
				|| s.is(Blocks.DRIPSTONE_BLOCK) || s.is(Blocks.END_STONE)) return 3;
		if (s.getBlock() instanceof DropExperienceBlock || s.getBlock() instanceof RedStoneOreBlock) return 5;
		return 4;
	}

	/** A plain full block: a whole cube to look at, nothing inside it, and nothing it does. */
	private static boolean fits(Block b) {
		Identifier id = BuiltInRegistries.BLOCK.getKey(b);
		if (!id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) || NOT.contains(id.getPath()) || id.getPath().startsWith("infested_")) return false;
		if (b instanceof LeavesBlock || b instanceof ShulkerBoxBlock || id.getPath().endsWith("copper_bulb")) return false;
		BlockState s = b.defaultBlockState();
		if (s.isAir() || s.hasBlockEntity() || s.liquid() || !s.getFluidState().isEmpty() || b.hasDynamicShape() || b.asItem() == Items.AIR) return false;
		if (b instanceof DirtPathBlock) return true;
		return Block.isShapeFullBlock(s.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
	}

	/** The source block's own sound, toughness, slipperiness and glow. */
	private static BlockBehaviour.Properties properties(Block source) {
		BlockState s = source.defaultBlockState();
		int light = s.getLightEmission();
		BlockBehaviour.Properties p = BlockBehaviour.Properties.of().strength(source.defaultDestroyTime(), source.getExplosionResistance()).sound(s.getSoundType())
				.mapColor(source.defaultMapColor()).friction(source.getFriction()).speedFactor(source.getSpeedFactor()).jumpFactor(source.getJumpFactor())
				.instrument(s.instrument()).pushReaction(s.getPistonPushReaction()).lightLevel(x -> light).noLootTable();
		if (s.requiresCorrectToolForDrops()) p = p.requiresCorrectToolForDrops();
		if (s.ignitedByLava()) p = p.ignitedByLava();
		if (!s.canOcclude()) p = p.noOcclusion();
		return p;
	}

	/** Tags that say "the whole block is here", which a layer isn't. */
	private static final Set<String> NOT_TAGS = Set.of("enderman_holdable", "beacon_base_blocks", "stone_ore_replaceables", "deepslate_ore_replaceables",
			"base_stone_overworld", "base_stone_nether", "overworld_carver_replaceables", "nether_carver_replaceables", "logs", "logs_that_burn", "overworld_natural_logs",
			"completes_find_tree_tutorial", "guarded_by_piglins", "impermeable", "snow_layer_can_survive_on");

	/**
	 * A layer counts as whatever its block does: flowers grow on a grass layer, a pickaxe is right for a stone one.
	 * Copied each time tags load, so data packs' own tags count too.
	 */
	@SuppressWarnings("unchecked")
	static void copyTags() {
		for (LayerBlock layer : ALL) {
			Set<TagKey<Block>> tags = layer.source().builtInRegistryHolder().tags().filter(t -> !NOT_TAGS.contains(t.location().getPath())).collect(Collectors.toCollection(HashSet::new));
			((HolderReferenceAccessor<Block>) (Object) (Holder.Reference<Block>) layer.builtInRegistryHolder()).layoftheland$bindTags(tags);
		}
	}

	/** What a stack would be in the other form: a full block as its layers, layers as their full block. Null if neither. */
	static ItemStack other(ItemStack stack) {
		if (stack.getItem() instanceof LayerItem l) return new ItemStack(l.layer().source());
		if (stack.getItem() instanceof BlockItem b && of(b.getBlock()) != null) return new ItemStack(of(b.getBlock()));
		return null;
	}
}
