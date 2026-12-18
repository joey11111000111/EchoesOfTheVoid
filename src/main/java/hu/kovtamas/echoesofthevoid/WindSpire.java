package hu.kovtamas.echoesofthevoid;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class WindSpire {
    // Built spires follow loaded cores. The Heart follows the open exit portal.
    private static final ThreadLocal<Map<Level, Map<BlockPos, Column>>> ACTIVE =
            ThreadLocal.withInitial(WeakHashMap::new);
    // Mounted crystals are visible even when their column is disabled or incomplete.
    private static final Map<Level, Set<BlockPos>> CRYSTALS = new WeakHashMap<>();

    record Column(BlockPos pos, int tier, int height, double radius, double power, long activated) {
        boolean hasCore() { return tier > 0; }

        double strength(Vec3 p) {
            double remaining = pos.getY() + 1 + height - p.y;
            if (p.y < pos.getY() || remaining <= 0) return 0;
            double distance = Math.hypot(p.x - pos.getX() - 0.5, p.z - pos.getZ() - 0.5);
            return power * WindField.smooth((1 - distance/radius) * 4) * WindField.smooth(remaining/6);
        }
    }

    static Collection<Column> columns(Level level) {
        return ACTIVE.get().getOrDefault(level, Map.of()).values();
    }

    static Set<BlockPos> crystals(Level level) {
        return CRYSTALS.getOrDefault(level, Set.of());
    }

    static void trackCrystal(Level level, BlockPos pos, boolean mounted) {
        if (mounted) CRYSTALS.computeIfAbsent(level, key -> new HashSet<>()).add(pos);
        else if (CRYSTALS.containsKey(level)) CRYSTALS.get(level).remove(pos);
    }

    static void activatePortal(Level level, BlockPos pos, long start) {
        if (level.dimension() != Level.END) return;
        // Tier zero has no built core. The fountain pillar and egg are inside the column.
        var map = ACTIVE.get().computeIfAbsent(level, key -> new HashMap<>());
        map.computeIfAbsent(pos, center -> new Column(center, 0, 100, 20, 1, start));
    }

    static void removePortal(Level level, BlockPos pos) {
        var map = ACTIVE.get().get(level);
        if (map != null) map.computeIfPresent(pos, (key, column) -> column.hasCore() ? column : null);
    }

    static void remove(Level level, BlockPos pos) {
        var map = ACTIVE.get().get(level);
        if (map != null) map.remove(pos);
    }

    static void update(Level level, BlockPos pos, int tier, int power, long activated) {
        int max = switch (tier) { case 1 -> 40; case 2 -> 100; default -> 200; };
        // Even a small Nether spire reaches the roof. Above it the building limit
        // restricts block placement, but there is still air to glide through.
        boolean nether = level.dimension() == Level.NETHER;
        if (nether) max = 140 + 20*tier;
        int radius = switch (tier) { case 1 -> 12; case 2 -> 28; default -> 55; };
        int height = 0;
        var check = pos.mutable();
        while (height < max) {
            if (check.getY() >= level.getMaxY()) {
                if (nether) height = max;
                break;
            }
            check.move(0, 1, 0);
            if (!level.getBlockState(check).getCollisionShape(level, check).isEmpty()) break;
            height++;
        }
        var map = ACTIVE.get().computeIfAbsent(level, key -> new HashMap<>());
        if (height < 3) map.remove(pos);
        else map.put(pos, new Column(pos, tier, height, radius, power / 15.0, activated));
    }

    static double strength(Player player) {
        if (player.isSpectator() || player.getAbilities().flying || player.isPassenger()
                || player.isInLiquid() || !player.isAlive()) return 0;
        double best = 0;
        for (var c : columns(player.level())) best = Math.max(best, c.strength(player.position()));
        return best;
    }

    static double lift(Player player) {
        double power = strength(player);
        // Off-axis roofs and bridge decks must not pin the glider against a ceiling.
        if (power > 0 && !player.level().noCollision(player, player.getBoundingBox().expandTowards(0, 2, 0))) return 0;
        return power;
    }

    public static float jumpBonus(Player player) {
        return (float)(0.32 * strength(player));
    }

    static void register() {
        var braking = new WeakHashMap<ServerPlayer, Double>();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (var player : server.getPlayerList().getPlayers()) {
                double force = strength(player);
                double speed = player.getKnownMovement().y;
                if (force <= 0 || player.isFallFlying() || player.onGround() || speed >= 0) {
                    braking.remove(player);
                    continue;
                }
                // A last-second entry cannot erase a long fall. Require time AND a safe approach speed.
                double exposure = Math.min(7, braking.getOrDefault(player, 0.0) + force);
                braking.put(player, exposure);
                if (exposure >= 7 && speed >= -1.12) player.resetFallDistance();
            }
        });
    }

    private WindSpire() {}
}
