package hu.kovtamas.echoesofthevoid;

import hu.kovtamas.echoesofthevoid.mixin.DragonFightAccessor;
import java.util.Objects;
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
import net.minecraft.world.level.block.Blocks;

/** Both the victory and the exit fountain's position belong to the vanilla dragon fight. */
record DragonWind(long start, Optional<BlockPos> portal) implements CustomPacketPayload {
    static final Type<DragonWind> TYPE = new Type<>(GardenContent.id("dragon_wind"));
    static final DragonWind LOCKED = new DragonWind(Long.MAX_VALUE, Optional.empty());
    private static final WeakHashMap<ServerLevel, DragonWind> states = new WeakHashMap<>();

    @Override public Type<DragonWind> type() { return TYPE; }

    static DragonWind client = LOCKED;

    static boolean unlocked(Level level) {
        return level instanceof ServerLevel end ? age(end) >= 0 : client != LOCKED;
    }

    static long age(ServerLevel end) {
        return end.getGameTime() - states.getOrDefault(end, LOCKED).start;
    }

    private BlockPos openPortal(ServerLevel level, DragonFightAccessor fight) {
        if (!fight.echoesOfTheVoid$dragonKilled() || fight.echoesOfTheVoid$respawnStage() != null) return null;
        var center = fight.echoesOfTheVoid$exitPortalLocation();
        if (center == null) return null;
        if (!level.isLoaded(center)) return portal.orElse(null);
        // The middle is bedrock. Look for an actual portal tile without loading the arena.
        boolean incomplete = false;
        var tile = center.mutable();
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            if (x*x + z*z > 5 || (x == 0 && z == 0)) continue;
            tile.setWithOffset(center, x, 0, z);
            if (!level.isLoaded(tile)) incomplete = true;
            else if (level.getBlockState(tile).is(Blocks.END_PORTAL)) return center;
        }
        return incomplete ? portal.orElse(null) : null;
    }

    static void register() {
        EternalHarbours.register();
        PayloadTypeRegistry.clientboundPlay().register(TYPE,
                StreamCodec.composite(ByteBufCodecs.LONG, DragonWind::start,
                        ByteBufCodecs.optional(BlockPos.STREAM_CODEC), DragonWind::portal, DragonWind::new));
        var notified = new WeakHashMap<ServerPlayer, DragonWind>();
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.dimension() != Level.END) return;
            var fight = level.getDragonFight();
            var wind = states.getOrDefault(level, LOCKED);
            // Victory unlocks the ring permanently. Only the Heart follows the current fight.
            if (wind == LOCKED && fight != null && fight.hasPreviouslyKilledDragon()) {
                wind = new DragonWind(level.getGameTime() - (states.containsKey(level) ? 0 : 400), Optional.empty());
            }
            var pos = wind == LOCKED || fight == null ? null : wind.openPortal(level, (DragonFightAccessor) fight);
            if (!Objects.equals(pos, wind.portal.orElse(null))) {
                wind.portal.ifPresent(old -> WindSpire.removePortal(level, old));
                wind = new DragonWind(wind.start, Optional.ofNullable(pos));
                if (pos != null) WindSpire.activatePortal(level, pos, wind.start);
            }
            states.put(level, wind);
            if(wind!=LOCKED) EternalHarbours.tick(level);
            for (var player : level.players()) {
                if (notified.get(player) == wind || !ServerPlayNetworking.canSend(player, TYPE)) continue;
                ServerPlayNetworking.send(player, wind);
                notified.put(player, wind);
            }
        });
    }
}
