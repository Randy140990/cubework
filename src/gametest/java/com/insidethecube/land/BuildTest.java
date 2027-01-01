package com.insidethecube.land;

import java.util.List;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** A real player with real clicks in a real 1.21.11 client, and pictures of the result. Never in the mod. */
public final class BuildTest implements FabricClientGameTest {
	private static final Logger LOG = LoggerFactory.getLogger("landtest");
	/** The flat world's surface: the first open space. */
	private static final int G = -60;
	private ClientGameTestContext ctx;
	private TestSingleplayerContext sp;
	private int passed, failed;

	@Override
	public void runTest(ClientGameTestContext c) {
		ctx = c;
		ctx.getInput().resizeWindow(1280, 720);
		ctx.runOnClient(mc -> {
			mc.options.renderDistance().set(8);
			mc.options.guiScale().set(2);
		});
		int states = Block.BLOCK_STATE_REGISTRY.size();
		int ours = Layers.all().stream().mapToInt(b -> b.getStateDefinition().getPossibleStates().size()).sum() + Layers.SHARED.getStateDefinition().getPossibleStates().size();
		say("block states: " + states + " in all, " + ours + " ours, " + Layers.all().size() + " materials");
		say("materials: " + String.join(" ", Layers.all().stream().map(b -> BuiltInRegistries.BLOCK.getKey(b.source()).getPath()).toList()));
		TestWorldSave save;
		try (TestSingleplayerContext s = ctx.worldBuilder().create()) {
			sp = s;
			save = s.getWorldSave();
			ctx.waitTicks(20);
			cmd("time set 1000");
			cmd("gamerule advance_time false");
			cmd("gamerule advance_weather false");
			try {
				clicks();
			} catch (Throwable t) {
				LOG.error("clicks", t);
				bad("clicks stopped: " + t);
			}
			try {
				scene();
			} catch (Throwable t) {
				LOG.error("scene", t);
				bad("scene stopped: " + t);
			}
		}
		try (TestSingleplayerContext s = save.open()) {
			sp = s;
			ctx.waitTicks(20);
			check("after reopening the world, the furnace still sits at -14", seat(FURNACE) == -14 && clientSeat(FURNACE) == -14);
			check("and the shared space still has its two slabs", pieces(SHARED).size() == 2);
			shot("reopened");
		}
		say("RESULT " + passed + " passed, " + failed + " failed");
	}

	private static final BlockPos FURNACE = new BlockPos(6, G + 1, 4), SHARED = new BlockPos(2, G, 4);

	// ---------- clicking ----------

	private void clicks() {
		BlockPos p = new BlockPos(0, G, 4);
		Block grass = Blocks.GRASS_BLOCK;
		player(pl -> pl.setGameMode(GameType.CREATIVE));
		ctx.waitTicks(3);
		// Layers go up one at a time and end as the full block.
		hold(new ItemStack(Layers.of(grass), 64));
		use(new Vec3(0.5, G, 4.5));
		check("one layer on the ground", layers(p) == 1, p);
		for (int i = 2; i < 8; i++) use(new Vec3(0.5, G + (i - 1) / 8.0, 4.5));
		check("seven layers", layers(p) == 7, p);
		use(new Vec3(0.5, G + 7 / 8.0, 4.5));
		check("the eighth makes it a grass block", state(p).is(grass), p);
		hit(new Vec3(0.5, G + 1, 4.5));
		check("left click with layers in hand takes one off a full block", layers(p) == 7, p);
		for (int i = 0; i < 4; i++) hit(new Vec3(0.5, G + (7 - i) / 8.0, 4.5));
		check("and on down to three", layers(p) == 3, p);
		check("the client sees the same", clientState(p) == state(p), p);

		// Two slabs.
		BlockPos s = SHARED;
		hold(new ItemStack(Items.STONE_SLAB, 64));
		use(new Vec3(2.5, G, 4.5));
		hold(new ItemStack(Items.OAK_SLAB, 64));
		use(new Vec3(2.5, G + 0.5, 4.5));
		check("an oak slab on a stone slab, in one block", pieces(s).size() == 2 && pieces(s).get(0).look().is(Blocks.STONE_SLAB) && pieces(s).get(1).look().is(Blocks.OAK_SLAB), s);
		check("the client has both", ctx.computeOnClient(mc -> SharedEntity.pieces(mc.level, s).size()) == 2);
		// Dirt taken out from under grass: the grass comes down.
		BlockPos u = new BlockPos(-2, G, 4);
		server(l -> Cell.empty(Blocks.AIR.defaultBlockState()).with(new Piece(Blocks.DIRT.defaultBlockState(), 0, 4)).with(new Piece(grass.defaultBlockState(), 4, 2)).write(l, u));
		hold(new ItemStack(Items.DIAMOND_SHOVEL));
		hit(new Vec3(-1.5, G + 0.3, 4.0));
		check("dirt broken from under grass layers lets them down", layers(u) == 2 && state(u).is(Layers.of(grass)), u);
		// From the other side: a ceiling slab under a floor slab.
		BlockPos c = new BlockPos(4, G + 2, 4);
		server(l -> l.setBlock(c.above(), Blocks.STONE.defaultBlockState(), 3));
		server(l -> l.setBlock(c, Blocks.BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP), 3));
		hold(new ItemStack(Items.BIRCH_SLAB, 64));
		useFrom(new Vec3(4.5, G, 2.2), new Vec3(4.5, G + 2.5, 4.3));
		check("a birch slab under a brick one, clicked from below", pieces(c).size() == 2 && pieces(c).get(0).look().is(Blocks.BIRCH_SLAB) && pieces(c).get(0).from() == 0, c);
		server(l -> l.setBlock(c.above(), Blocks.AIR.defaultBlockState(), 3));
		// The same slab twice is still the game's own double slab.
		BlockPos d = new BlockPos(2, G, 6);
		hold(new ItemStack(Items.STONE_SLAB, 64));
		useFrom(new Vec3(2.5, G + 1, 7.9), new Vec3(2.5, G, 6.5));
		useFrom(new Vec3(2.5, G + 1, 7.9), new Vec3(2.5, G + 0.5, 6.5));
		check("two the same are the game's double slab", state(d).is(Blocks.STONE_SLAB) && state(d).getValue(SlabBlock.TYPE) == SlabType.DOUBLE, d);
		// Breaking one.
		BlockPos b = new BlockPos(8, G, 4);
		server(l -> Cell.empty(Blocks.AIR.defaultBlockState()).with(Piece.slab(Blocks.STONE_SLAB, 0)).with(Piece.slab(Blocks.OAK_SLAB, 4)).write(l, b));
		hold(new ItemStack(Items.DIAMOND_PICKAXE));
		hit(new Vec3(8.5, G + 1, 4.5));
		check("breaking the top one leaves the bottom one", state(b).is(Blocks.STONE_SLAB) && state(b).getValue(SlabBlock.TYPE) == SlabType.BOTTOM, b);

		// A furnace on one layer: full size, 14 pixels down, working.
		BlockPos f = FURNACE.below();
		hold(new ItemStack(Layers.of(grass), 64));
		use(new Vec3(6.5, G, 4.5));
		hold(new ItemStack(Items.FURNACE, 64));
		use(new Vec3(6.5, G + 0.125, 4.5));
		check("a furnace on one layer sits at -14", state(FURNACE).is(Blocks.FURNACE) && seat(FURNACE) == -14 && clientSeat(FURNACE) == -14, FURNACE);
		hold(ItemStack.EMPTY);
		use(new Vec3(6.5, G + 0.5, 4.0));
		ctx.waitTicks(3);
		String screen = ctx.computeOnClient(mc -> mc.screen == null ? "none" : mc.screen instanceof net.minecraft.client.gui.screens.inventory.FurnaceScreen ? "FurnaceScreen" : mc.screen.getClass().getSimpleName());
		check("clicking its lower half opens it (" + screen + ")", screen.contains("Furnace"));
		ctx.setScreen(() -> null);
		shot("furnace");
		// Standing on it.
		player(pl -> {
			pl.setGameMode(GameType.SURVIVAL);
			pl.getAbilities().flying = false;
			pl.onUpdateAbilities();
			pl.teleportTo(6.5, G + 2.2, 4.5);
		});
		ctx.waitTicks(20);
		double y = ctx.computeOnClient(mc -> mc.player.getY());
		check("you stand on its top, at 1.125 (" + (y - G) + ")", Math.abs(y - G - 1.125) < 0.01);
		// So do animals.
		net.minecraft.world.entity.Entity pig = ask(l -> {
			var e = net.minecraft.world.entity.EntityType.PIG.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			e.setNoAi(false);
			e.snapTo(6.5, G + 2, 4.5);
			l.addFreshEntity(e);
			return e;
		});
		ctx.waitTicks(15);
		double py = ask(l -> pig.getY());
		check("so does a pig (" + (py - G) + ")", Math.abs(py - G - 1.125) < 0.01 || Math.abs(py - G) < 0.01);
		ask(l -> {
			pig.discard();
			return 0;
		});
		// In survival, breaking a layer gives it back.
		BlockPos dr = new BlockPos(0, G, 8);
		server(l -> Cell.empty(Blocks.AIR.defaultBlockState()).with(new Piece(Blocks.DIRT.defaultBlockState(), 0, 4)).with(new Piece(grass.defaultBlockState(), 4, 2)).write(l, dr));
		hold(new ItemStack(Items.DIAMOND_SHOVEL));
		player(pl -> pl.connection.teleport(0.5, G, 6.2, 0, 27.5F));
		ctx.runOnClient(mc -> mc.missTime = 0);
		ctx.waitTicks(4);
		ctx.getInput().holdKey(o -> o.keyAttack);
		for (int i = 0; i < 60 && ask(l -> l.getBlockState(dr).is(Layers.SHARED)); i++) ctx.waitTick();
		ctx.getInput().releaseKey(o -> o.keyAttack);
		ctx.waitTicks(3);
		check("in survival the two grass layers come off and the dirt stays", layers(dr) == 4 && state(dr).is(Layers.of(Blocks.DIRT)), dr);
		ctx.waitTicks(20);
		int got = sp.getServer().computeOnServer(sv -> sv.getPlayerList().getPlayers().getFirst().getInventory().countItem(Layers.of(grass).asItem()));
		int lying = ask(l -> l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(dr).inflate(3)).stream().filter(e -> e.getItem().is(Layers.of(grass).asItem())).mapToInt(e -> e.getItem().getCount()).sum());
		check("and two grass layers drop (" + got + " picked up, " + lying + " on the ground)", got + lying == 2);
		player(pl -> pl.setGameMode(GameType.CREATIVE));
		// The ground comes up under it.
		hold(new ItemStack(Layers.of(grass), 64));
		BlockPos near = FURNACE;
		server(l -> Cell.read(l, f).with(new Piece(grass.defaultBlockState(), 1, 1)).write(l, f));
		ctx.waitTicks(3);
		check("raise the ground a layer and it comes up with it", seat(near) == -12 && clientSeat(near) == -12, near);
		server(l -> Cell.read(l, f).without(Cell.read(l, f).pieces().getFirst()).with(new Piece(grass.defaultBlockState(), 0, 1)).write(l, f));
		ctx.waitTicks(3);
		check("and down again", seat(near) == -14, near);

		// Things that need something to stand on.
		put(10, 3, Items.TORCH, Blocks.TORCH, -10);
		put(12, 4, Items.POPPY, Blocks.POPPY, -8);
		put(14, 2, Items.CHEST, Blocks.CHEST, -12);
		put(16, 5, Items.OAK_DOOR, Blocks.OAK_DOOR, -6);
		BlockPos door = new BlockPos(16, G + 1, 4);
		check("the door's top half comes too", seat(door.above()) == -6 && state(door.above()).getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER, door.above());
		put(18, 1, Items.LANTERN, Blocks.LANTERN, -14);
		put(20, 6, Items.OAK_LOG, Blocks.OAK_LOG, -4);
		put(22, 3, Items.RED_CARPET, Blocks.RED_CARPET, -10);
		put(24, 3, Items.RAIL, Blocks.RAIL, -10);
		put(26, 2, Items.STONE_SLAB, null, 0);
		check("a slab on two layers shares their block", pieces(new BlockPos(26, G, 4)).size() == 2, new BlockPos(26, G, 4));
		// On a plain slab, and on a carpet.
		BlockPos sl = new BlockPos(28, G, 4);
		server(l -> l.setBlock(sl, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 3));
		hold(new ItemStack(Items.TORCH, 64));
		use(new Vec3(28.5, G + 0.5, 4.5));
		check("a torch on a bottom slab", state(sl.above()).is(Blocks.TORCH) && seat(sl.above()) == -8, sl.above());
		// Stacking: what's put on a lowered block is lowered as well.
		hold(new ItemStack(Items.OAK_LOG, 64));
		use(new Vec3(20.5, G + 1.75, 4.5));
		check("a log on that log sits at -4 too", state(new BlockPos(20, G + 2, 4)).is(Blocks.OAK_LOG) && seat(new BlockPos(20, G + 2, 4)) == -4, new BlockPos(20, G + 2, 4));
		// On the side of a lowered wall.
		useFrom(new Vec3(20.5, G, 1.2), new Vec3(20.5, G + 1.2, 4.0));
		check("built off its side, in line with it", seat(new BlockPos(20, G + 1, 3)) == -4, new BlockPos(20, G + 1, 3));
		// Breaking gives the space back.
		hold(new ItemStack(Items.DIAMOND_PICKAXE));
		hit(new Vec3(14.5, G + 0.7, 4.1));
		check("a broken chest leaves no seat behind", state(new BlockPos(14, G + 1, 4)).isAir() && seat(new BlockPos(14, G + 1, 4)) == 0, new BlockPos(14, G + 1, 4));
		put(14, 2, Items.CHEST, Blocks.CHEST, -12);

		// The switch key.
		hold(new ItemStack(Items.STONE_BRICKS, 64));
		ctx.runOnClient(mc -> net.minecraft.client.KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(org.lwjgl.glfw.GLFW.GLFW_KEY_V)));
		ctx.waitTicks(5);
		check("the switch key turns stone bricks into their layers", held().getItem() instanceof LayerItem li && li.layer().source() == Blocks.STONE_BRICKS);
		ctx.runOnClient(mc -> net.minecraft.client.KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(org.lwjgl.glfw.GLFW.GLFW_KEY_V)));
		ctx.waitTicks(5);
		check("and back", held().is(Items.STONE_BRICKS));

		// Every item and its name.
		view(new Vec3(9, G + 3.2, -1.5), new Vec3(11, G + 0.3, 5));
		shot("row-1");
		view(new Vec3(22, G + 3.2, -1.5), new Vec3(22, G + 0.3, 5));
		shot("row-2");
		view(new Vec3(3.4, G + 1.4, 2), new Vec3(3.4, G + 1.1, 5));
		shot("slabs");
	}

	/** A pile of layers, and something set down on it by hand. */
	private void put(int x, int layers, net.minecraft.world.item.Item item, Block block, int seat) {
		BlockPos p = new BlockPos(x, G, 4);
		server(l -> Cell.empty(Blocks.AIR.defaultBlockState()).with(new Piece(Blocks.GRASS_BLOCK.defaultBlockState(), 0, layers)).write(l, p));
		hold(new ItemStack(item, 64));
		use(new Vec3(x + 0.5, G + layers / 8.0, 4.5));
		if (block != null) check(item + " on " + layers + " layers sits at " + seat, state(p.above()).is(block) && seat(p.above()) == seat && clientSeat(p.above()) == seat, p.above());
	}

	// ---------- a place ----------

	private static double hill(double x, double z) {
		return 20 + 16 * Math.sin(x / 9.0) * Math.cos(z / 11.0) + 9 * Math.sin((x + z) / 6.0) + 5 * Math.cos(x / 4.0 - z / 7.0);
	}

	private void scene() {
		int ox = 0, oz = 40;
		server(l -> {
			RandomSource r = RandomSource.create(7);
			for (int x = 0; x < 48; x++) {
				for (int z = 0; z < 48; z++) {
					int h = Math.max(0, (int) Math.round(hill(x, z)));
					int full = h / 8, part = h % 8;
					boolean path = Math.abs(z - 24 - 5 * Math.sin(x / 7.0)) < 1.6;
					BlockState top = (path ? Blocks.DIRT_PATH : Blocks.GRASS_BLOCK).defaultBlockState();
					for (int y = 0; y < full; y++) l.setBlock(new BlockPos(ox + x, G + y, oz + z), (y == full - 1 && part == 0 ? top : Blocks.DIRT.defaultBlockState()), 2);
					BlockPos at = new BlockPos(ox + x, G + full, oz + z);
					if (part > 0) {
						Cell.empty(Blocks.AIR.defaultBlockState()).with(new Piece(top, 0, part)).write(l, at);
						at = at.above();
					}
					int k = r.nextInt(60);
					BlockState plant = path ? null : k < 14 ? Blocks.SHORT_GRASS.defaultBlockState() : k == 14 ? Blocks.POPPY.defaultBlockState() : k == 15 ? Blocks.OXEYE_DAISY.defaultBlockState()
							: k == 16 ? Blocks.AZALEA.defaultBlockState() : null;
					if (plant != null) down(l, at, plant);
				}
			}
			for (int[] t : new int[][] {{8, 10}, {30, 9}, {38, 36}, {14, 38}, {24, 14}}) {
				BlockPos at = l.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, new BlockPos(ox + t[0], 0, oz + t[1]));
				if (!l.getBlockState(at.below()).canOcclude()) at = at.below();
				down(l, at, Blocks.OAK_SAPLING.defaultBlockState().setValue(BlockStateProperties.STAGE, 1));
				((net.minecraft.world.level.block.SaplingBlock) Blocks.OAK_SAPLING).advanceTree(l, at, l.getBlockState(at), r);
			}
			// Along the path: a fence, lanterns, a campfire, a chest and a furnace.
			for (int x = 4; x < 44; x++) {
				int z = (int) Math.round(24 + 5 * Math.sin(x / 7.0)) + 3;
				BlockPos at = top(l, ox + x, oz + z);
				down(l, at, Blocks.OAK_FENCE.defaultBlockState());
				if (x % 8 == 0) down(l, at.above(), Blocks.LANTERN.defaultBlockState());
			}
			BlockPos camp = top(l, ox + 20, oz + 18);
			down(l, camp, Blocks.CAMPFIRE.defaultBlockState());
			down(l, top(l, ox + 22, oz + 18), Blocks.CHEST.defaultBlockState());
			down(l, top(l, ox + 21, oz + 19), Blocks.FURNACE.defaultBlockState());
			down(l, top(l, ox + 19, oz + 19), Blocks.CRAFTING_TABLE.defaultBlockState());
		});
		for (int x = 4; x < 44; x++) {
			int xx = x;
			server(l -> {
				for (int z = 0; z < 48; z++) for (int y = 0; y < 8; y++) {
					BlockPos at = new BlockPos(ox + xx, G + y, oz + z);
					if (l.getBlockState(at).is(Blocks.OAK_FENCE)) l.setBlock(at, Block.updateFromNeighbourShapes(l.getBlockState(at), l, at), 2);
				}
			});
		}
		int trunk = ask(l -> {
			int n = 0;
			for (int x = 0; x < 48; x++) for (int z = 0; z < 48; z++) for (int y = 0; y < 16; y++) {
				BlockPos at = new BlockPos(ox + x, G + y, oz + z);
				if (l.getBlockState(at).is(Blocks.OAK_LOG) && Seats.get(l, at) != 0) n++;
			}
			return n;
		});
		check("trees grew, and sit on the slope (" + trunk + " lowered logs)", trunk > 8);
		ctx.waitTicks(30);
		view(new Vec3(ox + 24, G + 13, oz - 4), new Vec3(ox + 24, G + 3, oz + 20));
		shot("hills-1");
		view(new Vec3(ox + 4, G + 8, oz + 30), new Vec3(ox + 30, G + 2, oz + 20));
		shot("hills-2");
		BlockPos camp = ask(l -> top(l, ox + 20, oz + 14));
		view(Vec3.atBottomCenterOf(camp).add(0, 1.0, -1), Vec3.atBottomCenterOf(camp).add(1, 0.3, 5));
		shot("camp");
		view(new Vec3(ox + 2, G + 5.2, oz + 27), new Vec3(ox + 16, G + 2.5, oz + 30));
		shot("fence");
		// Light: lowered stone beside stone that isn't, and a row going up a slope.
		server(l -> {
			for (int x = 0; x < 8; x++) {
				BlockPos at = new BlockPos(-14 + x, G, 10);
				if (x > 0) Cell.empty(Blocks.AIR.defaultBlockState()).with(new Piece(Blocks.STONE_BRICKS.defaultBlockState(), 0, x)).write(l, at);
				down(l, x == 0 ? at : at.above(), (x % 2 == 0 ? Blocks.STONE : Blocks.BRICKS).defaultBlockState());
				BlockPos in = new BlockPos(-14 + x, G, 13);
				l.setBlock(in, Blocks.POLISHED_ANDESITE.defaultBlockState(), 2);
				if (x % 2 == 0) l.setBlock(in.above(), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
				else {
					Cell.empty(Blocks.AIR.defaultBlockState()).with(new Piece(Blocks.OAK_PLANKS.defaultBlockState(), 0, 2)).write(l, in);
					down(l, in.above(), Blocks.WHITE_CONCRETE.defaultBlockState());
				}
			}
			BlockPos g = new BlockPos(-14, G, 7);
			Block[] kinds = {Blocks.GLOWSTONE, Blocks.GLASS, Blocks.OAK_LOG, Blocks.BRICKS, Blocks.SAND, Blocks.DIRT_PATH, Blocks.ICE, Blocks.SANDSTONE};
			for (int i = 0; i < 8; i++) Cell.empty(Blocks.AIR.defaultBlockState()).with(new Piece(kinds[i].defaultBlockState(), 0, 3)).write(l, g.east(i));
			BlockPos m = new BlockPos(-14, G, 5);
			for (int i = 0; i < 6; i++) {
				Cell c = Cell.empty(Blocks.AIR.defaultBlockState()).with(new Piece(Blocks.STONE.defaultBlockState(), 0, 2)).with(new Piece(Blocks.DIRT.defaultBlockState(), 2, 2)).with(new Piece(Blocks.GRASS_BLOCK.defaultBlockState(), 4, 1 + i % 3));
				c.write(l, m.east(i));
			}
		});
		ctx.waitTicks(10);
		for (int x = 1; x < 8; x++) {
			BlockPos at = new BlockPos(-14 + x, G + 1, 10);
			if (seat(at) != x * 2 - 16 || clientSeat(at) != x * 2 - 16) check("the server's own blocks sit on " + x + " layers (" + seat(at) + ", and " + clientSeat(at) + " on screen)", false);
		}
		check("what the server sets down by itself is seen where it sits", clientSeat(new BlockPos(-10, G + 1, 10)) == -8);
		// A tree that grows right here.
		BlockPos tree = new BlockPos(-20, G, 6);
		server(l -> {
			RandomSource r = RandomSource.create(3);
			Cell.empty(Blocks.AIR.defaultBlockState()).with(new Piece(Blocks.GRASS_BLOCK.defaultBlockState(), 0, 3)).write(l, tree);
			down(l, tree.above(), Blocks.OAK_SAPLING.defaultBlockState().setValue(BlockStateProperties.STAGE, 1));
			for (int i = 0; i < 20 && !l.getBlockState(tree.above()).is(Blocks.OAK_LOG); i++)
				if (l.getBlockState(tree.above()).is(Blocks.OAK_SAPLING)) ((net.minecraft.world.level.block.SaplingBlock) Blocks.OAK_SAPLING).advanceTree(l, tree.above(), l.getBlockState(tree.above()), r);
		});
		ctx.waitTicks(10);
		check("a tree that grows beside you sits on its layers, all the way up (" + clientSeat(tree.above()) + ", " + clientSeat(tree.above(3)) + ")",
				clientState(tree.above(3)).is(Blocks.OAK_LOG) && clientSeat(tree.above()) == -10 && clientSeat(tree.above(3)) == -10);
		server(l -> l.setBlock(tree.above(2), Blocks.AIR.defaultBlockState(), 2));
		ctx.waitTicks(5);
		check("a log taken out of it leaves no seat", clientSeat(tree.above(2)) == 0 && seat(tree.above(2)) == 0);
		server(l -> l.setBlock(tree.above(2), Blocks.GOLD_BLOCK.defaultBlockState(), 2));
		ctx.waitTicks(5);
		check("and what's put there without being set down is where the game has it", clientSeat(tree.above(2)) == 0 && seat(tree.above(2)) == 0);
		view(new Vec3(-10.5, G + 3.4, 1.4), new Vec3(-10.3, G + 0.6, 10));
		shot("light");
		view(new Vec3(-15.5, G + 2.4, 0.5), tree.getCenter().add(0, 1.5, 0));
		shot("tree-near");
		cmd("time set 14500");
		ctx.waitTicks(20);
		shot("fence-night");
		cmd("time set 1000");
		// Uphill on foot, without jumping.
		BlockPos foot = ask(l -> top(l, ox + 24, oz + 2));
		say("at the foot of the hill: " + foot);
		player(pl -> {
			pl.setGameMode(GameType.SURVIVAL);
			pl.getAbilities().flying = false;
			pl.onUpdateAbilities();
			pl.connection.teleport(ox + 34.5, G + 7, oz - 3.5, 0, 10);
		});
		ctx.waitTicks(40);
		Vec3 from = ctx.computeOnClient(mc -> mc.player.position());
		double most = from.y;
		ctx.getInput().holdKey(o -> o.keyUp);
		for (int i = 0; i < 160; i++) {
			ctx.waitTick();
			most = Math.max(most, ctx.computeOnClient(mc -> mc.player.getY()));
		}
		ctx.getInput().releaseKey(o -> o.keyUp);
		Vec3 to = ctx.computeOnClient(mc -> mc.player.position());
		check("walked from " + from + " to " + to + ", as high as " + most + ", never jumping", to.z - from.z > 12 && most > from.y + 1.5);
		player(pl -> pl.setGameMode(GameType.CREATIVE));
		ctx.waitTicks(10);
		// The tab, and the names.
		ctx.runOnClient(mc -> {
			mc.setScreen(new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(mc.player, mc.level.enabledFeatures(), false));
		});
		ctx.waitTicks(3);
		ctx.runOnClient(mc -> {
			try {
				for (var m : net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.class.getDeclaredMethods()) {
					if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == net.minecraft.world.item.CreativeModeTab.class && m.getReturnType() == void.class) {
						m.setAccessible(true);
						m.invoke(mc.screen, BuiltInRegistries.CREATIVE_MODE_TAB.getValue(Land.id("layers")));
						say("tab by " + m);
					}
				}
				((net.fabricmc.fabric.api.client.itemgroup.v1.FabricCreativeInventoryScreen) mc.screen).switchToNextPage();
			} catch (ReflectiveOperationException e) {
				throw new RuntimeException(e);
			}
		});
		ctx.waitTicks(5);
		shot("tab");
		ctx.setScreen(() -> null);
	}

	private static BlockPos top(ServerLevel l, int x, int z) {
		for (int y = G + 12; y > G - 2; y--) {
			BlockPos at = new BlockPos(x, y, z);
			BlockState s = l.getBlockState(at);
			if (s.canOcclude() && !s.is(Blocks.OAK_LOG)) return at.above();
		}
		return new BlockPos(x, G, z);
	}

	private static void down(ServerLevel l, BlockPos at, BlockState s) {
		try (Setting set = Setting.down(l)) {
			Setting.chosen(l, s.getBlock(), Surfaces.seatOn(l, at.below()));
			l.setBlock(at, s, 2);
		}
	}

	// ---------- helpers ----------

	private interface On<A, T> {
		T on(A a);
	}

	private void cmd(String c) {
		sp.getServer().runCommand(c);
	}

	private <T> T ask(On<ServerLevel, T> f) {
		return sp.getServer().computeOnServer(s -> f.on(s.overworld()));
	}

	private void server(java.util.function.Consumer<ServerLevel> f) {
		sp.getServer().runOnServer(s -> f.accept(s.overworld()));
	}

	private void player(java.util.function.Consumer<ServerPlayer> f) {
		sp.getServer().runOnServer(s -> f.accept(s.getPlayerList().getPlayers().getFirst()));
	}

	private BlockState state(BlockPos p) {
		return ask(l -> l.getBlockState(p));
	}

	private BlockState clientState(BlockPos p) {
		return ctx.computeOnClient(mc -> mc.level.getBlockState(p));
	}

	private int layers(BlockPos p) {
		BlockState s = state(p);
		return s.getBlock() instanceof LayerBlock ? s.getValue(LayerBlock.LAYERS) : 0;
	}

	private List<Piece> pieces(BlockPos p) {
		return ask(l -> SharedEntity.pieces(l, p));
	}

	private int seat(BlockPos p) {
		return ask(l -> Seats.get(l, p));
	}

	private int clientSeat(BlockPos p) {
		return ctx.computeOnClient(mc -> Seats.get(mc.level, p));
	}

	private ItemStack held() {
		return ctx.computeOnClient(mc -> mc.player.getMainHandItem().copy());
	}

	private void hold(ItemStack stack) {
		player(p -> p.setItemInHand(InteractionHand.MAIN_HAND, stack));
		ctx.waitTicks(2);
	}

	/** Stands south of something, a little above it, and looks at a point of it. */
	private void use(Vec3 at) {
		useFrom(new Vec3(at.x, Math.max(G, at.y - 0.3), at.z - 2.4), at);
	}

	private void useFrom(Vec3 feet, Vec3 at) {
		aim(feet, at);
		ctx.getInput().pressKey(o -> o.keyUse);
		ctx.waitTicks(5);
	}

	private void hit(Vec3 at) {
		aim(new Vec3(at.x, Math.max(G, at.y - 0.3), at.z - 2.4), at);
		// (With nobody at the window the game never takes hold of the mouse, and skips left clicks: so from just past that.)
		ctx.runOnClient(mc -> {
			mc.missTime = 0;
			try {
				// (The second name is the same thing's in an ordinary game.)
				boolean dev = net.fabricmc.loader.api.FabricLoader.getInstance().isDevelopmentEnvironment();
				var m = Minecraft.class.getDeclaredMethod(dev ? "startAttack" : "method_1536");
				m.setAccessible(true);
				m.invoke(mc);
			} catch (ReflectiveOperationException e) {
				throw new RuntimeException(e);
			}
		});
		ctx.waitTicks(7);
	}

	private void aim(Vec3 feet, Vec3 at) {
		Vec3 d = at.subtract(feet.add(0, 1.62, 0));
		float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z)), pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));
		player(p -> {
			p.getAbilities().flying = true;
			p.onUpdateAbilities();
			p.connection.teleport(feet.x, feet.y, feet.z, yaw, pitch);
		});
		ctx.waitTicks(4);
	}

	private void view(Vec3 eye, Vec3 at) {
		aim(eye.subtract(0, 1.62, 0), at);
		ctx.waitTicks(25);
	}

	private void shot(String name) {
		ctx.waitTicks(5);
		ctx.takeScreenshot("land-" + name);
	}

	private void check(String what, boolean ok) {
		if (ok) passed++;
		else failed++;
		say((ok ? "ok    " : "WRONG ") + what);
	}

	private void check(String what, boolean ok, BlockPos p) {
		check(ok ? what : what + "  [" + state(p) + " seat " + seat(p) + " pieces " + pieces(p) + "; client " + clientState(p) + " seat " + clientSeat(p) + "]", ok);
	}

	private void bad(String s) {
		failed++;
		say("WRONG " + s);
	}

	private static void say(String s) {
		LOG.info("[land] {}", s);
	}
}
