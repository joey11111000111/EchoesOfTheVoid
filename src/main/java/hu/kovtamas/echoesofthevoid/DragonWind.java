package hu.kovtamas.echoesofthevoid;

import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

/** The vanilla dragon fight owns the milestone. Only synchronize the start of the wind. */
record DragonWind(long start) implements CustomPacketPayload {
    static final Type<DragonWind> TYPE = new Type<>(GardenContent.id("dragon_wind"));
    static final long LOCKED = Long.MAX_VALUE;
    private static final WeakHashMap<ServerLevel, Long> starts = new WeakHashMap<>();

    @Override public Type<DragonWind> type() { return TYPE; }

    static long age(ServerLevel end) {
        return end.getGameTime() - starts.getOrDefault(end, LOCKED);
    }

    static void register() {
        PayloadTypeRegistry.clientboundPlay().register(TYPE,
                StreamCodec.composite(ByteBufCodecs.LONG, DragonWind::start, DragonWind::new));
        var notified = new WeakHashMap<ServerPlayer, Long>();
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.dimension() != Level.END) return;
            var fight = level.getDragonFight();
            long start = starts.getOrDefault(level, LOCKED);
            if (start == LOCKED && fight != null && fight.hasPreviouslyKilledDragon()) {
                // Older saves with a victory already have a fully developed network.
                start = level.getGameTime() - (starts.containsKey(level) ? 0 : 400);
            }
            starts.put(level, start);
            for (var player : level.players()) {
                if (notified.getOrDefault(player, Long.MIN_VALUE) == start || !ServerPlayNetworking.canSend(player, TYPE)) continue;
                ServerPlayNetworking.send(player, new DragonWind(start));
                notified.put(player, start);
            }
        });
    }
}
