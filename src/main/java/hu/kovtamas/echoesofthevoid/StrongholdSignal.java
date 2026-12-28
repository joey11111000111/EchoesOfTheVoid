package hu.kovtamas.echoesofthevoid;

import java.util.List;
import java.util.Optional;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.structures.StrongholdPieces;
import net.minecraft.world.level.levelgen.structure.structures.StrongholdStructure;
import net.minecraft.world.phys.Vec3;

// Server identifies the generated room. No locate command, block scan or chunk request in play.
record StrongholdSignal(Optional<BlockPos> portal, boolean inside) implements CustomPacketPayload {
    static final int RANGE = 96;
    static final Type<StrongholdSignal> TYPE = new Type<>(GardenContent.id("stronghold"));
    static final StrongholdSignal NONE = new StrongholdSignal(Optional.empty(), false);
    @Override public Type<StrongholdSignal> type() { return TYPE; }

    record Site(BlockPos center, BoundingBox bounds, List<BoundingBox> rooms,
                StrongholdSignal outside, StrongholdSignal indoor) {
        StrongholdSignal near(Vec3 pos, BlockPos feet) {
            if (bounds.isInside(feet)) {
                for (var room : rooms) if (room.isInside(feet)) return indoor;
            }
            return center.distToCenterSqr(pos) <= RANGE * RANGE ? outside : NONE;
        }
    }

    static Site site(StructureStart start) {
        if (!start.isValid() || !(start.getStructure() instanceof StrongholdStructure)) return null;
        for (var part : start.getPieces()) {
            if (!(part instanceof StrongholdPieces.PortalRoom)) continue;
            // Vanilla 11 x 8 x 16 room, portal centre at local (5,3,10).
            // BoundingBox.getCenter rounds the even depth towards the positive axis.
            var dir = part.getOrientation();
            if (dir == null) continue;
            var center = part.getBoundingBox().getCenter().below().relative(dir,
                    dir.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 2 : 3);
            return new Site(center, start.getBoundingBox(),
                    start.getPieces().stream().map(p -> p.getBoundingBox()).toList(),
                    new StrongholdSignal(Optional.of(center), false),
                    new StrongholdSignal(Optional.of(center), true));
        }
        return null;
    }

    static void register() {
        PayloadTypeRegistry.clientboundPlay().register(TYPE, StreamCodec.composite(
                ByteBufCodecs.optional(BlockPos.STREAM_CODEC), StrongholdSignal::portal,
                ByteBufCodecs.BOOL, StrongholdSignal::inside, StrongholdSignal::new));
        var sites = new WeakHashMap<ServerLevel, FieldIndex<Site>>();
        var sent = new WeakHashMap<ServerPlayer, StrongholdSignal>();
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk, fresh) -> {
            if (level.dimension() != Level.OVERWORLD) return;
            for (var start : chunk.getAllStarts().values()) {
                var site = site(start);
                if (site != null) {
                    // Cover the complete stronghold, even when the portal is at its far end.
                    sites.computeIfAbsent(level, k -> new FieldIndex<>(s -> 256))
                            .put(chunk.getPos().getMiddleBlockPosition(0), site);
                }
            }
        });
        ServerChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> {
            var index = sites.get(level);
            if (index != null && !chunk.getAllStarts().isEmpty())
                index.remove(chunk.getPos().getMiddleBlockPosition(0));
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 5 != 0) return;
            var index = sites.get(server.overworld());
            if ((index == null || index.all().isEmpty()) && sent.isEmpty()) return;
            for (var player : server.getPlayerList().getPlayers()) {
                var signal = NONE;
                if (index != null && player.level() == server.overworld()
                        && player.getItemBySlot(EquipmentSlot.HEAD).is(GardenContent.LENS)) {
                    for (var site : index.at(player.position())) {
                        signal = site.near(player.position(), player.blockPosition());
                        if (signal != NONE) break;
                    }
                }
                if (sent.getOrDefault(player, NONE).equals(signal)) continue;
                if (!ServerPlayNetworking.canSend(player, TYPE)) continue;
                ServerPlayNetworking.send(player, signal);
                if (signal == NONE) sent.remove(player);
                else sent.put(player, signal);
            }
        });
    }
}
