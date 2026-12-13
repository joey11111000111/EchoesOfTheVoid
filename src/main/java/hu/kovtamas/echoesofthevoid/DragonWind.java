package hu.kovtamas.echoesofthevoid;

import hu.kovtamas.echoesofthevoid.mixin.DragonFightAccessor;
import java.util.Optional;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

/** Both the victory and the exit fountain's position belong to the vanilla dragon fight. */
record DragonWind(long start, Optional<BlockPos> portal) implements CustomPacketPayload {
    static final Type<DragonWind> TYPE = new Type<>(GardenContent.id("dragon_wind"));
    static final DragonWind LOCKED = new DragonWind(Long.MAX_VALUE, Optional.empty());
    private static final WeakHashMap<ServerLevel, DragonWind> states = new WeakHashMap<>();

    @Override public Type<DragonWind> type() { return TYPE; }

    static long age(ServerLevel end) {
        return end.getGameTime() - states.getOrDefault(end, LOCKED).start;
    }

    static void register() {
        PayloadTypeRegistry.clientboundPlay().register(TYPE,
                StreamCodec.composite(ByteBufCodecs.LONG, DragonWind::start,
                        ByteBufCodecs.optional(BlockPos.STREAM_CODEC), DragonWind::portal, DragonWind::new));
        var notified = new WeakHashMap<ServerPlayer, DragonWind>();
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.dimension() != Level.END) return;
            var fight = level.getDragonFight();
            var wind = states.getOrDefault(level, LOCKED);
            if (wind.portal.isEmpty() && fight != null && fight.hasPreviouslyKilledDragon()) {
                // Older saves may resolve the fountain after the first tick. Don't restart the ring.
                var pos = ((DragonFightAccessor) fight).echoesOfTheVoid$exitPortalLocation();
                if (wind == LOCKED || pos != null) {
                    long start = wind == LOCKED ? level.getGameTime() - (states.containsKey(level) ? 0 : 400) : wind.start;
                    wind = new DragonWind(start, Optional.ofNullable(pos));
                    if (pos != null) WindSpire.activatePortal(level, pos, start);
                }
            }
            states.put(level, wind);
            for (var player : level.players()) {
                if (notified.get(player) == wind || !ServerPlayNetworking.canSend(player, TYPE)) continue;
                ServerPlayNetworking.send(player, wind);
                notified.put(player, wind);
            }
        });
    }
}
