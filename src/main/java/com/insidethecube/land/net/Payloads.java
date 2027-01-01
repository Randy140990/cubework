package com.insidethecube.land.net;

import com.insidethecube.land.Land;
import com.insidethecube.land.SeatChunk;
import com.insidethecube.land.Seats;
import com.insidethecube.land.Switching;
import it.unimi.dsi.fastutil.longs.Long2ByteLinkedOpenHashMap;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;

/** What the server tells players about seats, and the one thing players ask for. */
public final class Payloads {
	private Payloads() {}

	/** A chunk's seats, sent just ahead of the chunk, so it's drawn right the first time. */
	public record ChunkSeats(int x, int z, int[] seats) implements CustomPacketPayload {
		public static final Type<ChunkSeats> TYPE = new Type<>(Land.id("chunk_seats"));
		public static final StreamCodec<FriendlyByteBuf, ChunkSeats> CODEC = StreamCodec.of((b, p) -> {
			b.writeVarInt(p.x);
			b.writeVarInt(p.z);
			b.writeVarIntArray(p.seats);
		}, b -> new ChunkSeats(b.readVarInt(), b.readVarInt(), b.readVarIntArray()));

		@Override
		public Type<ChunkSeats> type() {
			return TYPE;
		}
	}

	/** Seats that changed, sent just ahead of the blocks. */
	public record NewSeats(long[] at, byte[] seats) implements CustomPacketPayload {
		public static final Type<NewSeats> TYPE = new Type<>(Land.id("new_seats"));
		public static final StreamCodec<FriendlyByteBuf, NewSeats> CODEC = StreamCodec.of((b, p) -> {
			b.writeVarInt(p.at.length);
			for (long l : p.at) b.writeLong(l);
			b.writeBytes(p.seats);
		}, b -> {
			int n = b.readVarInt();
			if (n < 0 || n * 9L > b.readableBytes()) throw new io.netty.handler.codec.DecoderException("seats: " + n);
			long[] at = new long[n];
			for (int i = 0; i < n; i++) at[i] = b.readLong();
			byte[] seats = new byte[n];
			b.readBytes(seats);
			return new NewSeats(at, seats);
		});

		@Override
		public Type<NewSeats> type() {
			return TYPE;
		}
	}

	/** "Turn what I'm holding into layers" (or back). */
	public record Switch() implements CustomPacketPayload {
		public static final Type<Switch> TYPE = new Type<>(Land.id("switch"));
		public static final StreamCodec<FriendlyByteBuf, Switch> CODEC = StreamCodec.unit(new Switch());

		@Override
		public Type<Switch> type() {
			return TYPE;
		}
	}

	public static void register() {
		PayloadTypeRegistry.playS2C().register(ChunkSeats.TYPE, ChunkSeats.CODEC);
		PayloadTypeRegistry.playS2C().register(NewSeats.TYPE, NewSeats.CODEC);
		PayloadTypeRegistry.playC2S().register(Switch.TYPE, Switch.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Switch.TYPE, (p, c) -> Switching.now(c.player()));
	}

	public static void send(ServerPlayer player, LevelChunk chunk) {
		SeatChunk c = Seats.at(chunk.getLevel()).chunk(chunk.getPos().x, chunk.getPos().z);
		if (c != null && !c.isEmpty() && ServerPlayNetworking.canSend(player, ChunkSeats.TYPE)) {
			ServerPlayNetworking.send(player, new ChunkSeats(chunk.getPos().x, chunk.getPos().z, c.pack()));
		}
	}

	public static void sendNews(ServerLevel level) {
		Long2ByteLinkedOpenHashMap news = Seats.at(level).takeNews();
		if (news == null) return;
		for (ServerPlayer player : PlayerLookup.world(level)) {
			if (!ServerPlayNetworking.canSend(player, NewSeats.TYPE)) continue;
			// (Only what this player can see: the rest comes with its chunk.)
			long[] at = news.keySet().longStream().filter(l -> player.getChunkTrackingView().contains(BlockPos.getX(l) >> 4, BlockPos.getZ(l) >> 4)).toArray();
			for (int from = 0; from < at.length; from += 4096) {
				long[] some = java.util.Arrays.copyOfRange(at, from, Math.min(at.length, from + 4096));
				byte[] seats = new byte[some.length];
				for (int i = 0; i < some.length; i++) seats[i] = news.get(some[i]);
				ServerPlayNetworking.send(player, new NewSeats(some, seats));
			}
		}
	}
}
