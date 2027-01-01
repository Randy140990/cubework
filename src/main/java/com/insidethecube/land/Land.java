package com.insidethecube.land;

import com.insidethecube.land.net.Payloads;
import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

/**
 * Lay of the Land: every ground and building block in eight heights, any two slabs in one block, and anything at all
 * able to stand on any surface.
 * <p>
 * Three parts. {@link Layers} makes the layers: a block for each material with seven heights, so sloping ground costs
 * no more than any other block. {@link Cell} and {@link SharedBlock} put different materials in the same block space.
 * {@link Seats} remembers what has been set down on a surface that isn't a full block high: the block stays the real,
 * working, full-size block it is, and is drawn, aimed at and walked on that much lower.
 */
public final class Land implements ModInitializer {
	/** Never changes, whatever the mod is called: worlds name their blocks by it. */
	public static final String ID = "layoftheland";
	public static final Logger LOG = LogUtils.getLogger();

	/** A chunk's seats, saved with it. */
	@SuppressWarnings("UnstableApiUsage")
	public static final AttachmentType<SeatChunk> SEATS = AttachmentRegistry.create(id("seats"), b -> b.persistent(SeatChunk.CODEC));

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ID, path);
	}

	@Override
	public void onInitialize() {
		long t = System.nanoTime();
		Layers.register();
		Payloads.register();
		ServerChunkEvents.CHUNK_LOAD.register((level, chunk) -> Seats.loaded(level, chunk));
		ServerChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> Seats.at(level).forget(chunk.getPos().x, chunk.getPos().z));
		CommonLifecycleEvents.TAGS_LOADED.register((registries, client) -> Layers.copyTags());
		LOG.info("Lay of the Land: {} materials in layers ({} block states) in {} ms", Layers.all().size(), Layers.all().size() * 14, (System.nanoTime() - t) / 1_000_000);
	}
}
