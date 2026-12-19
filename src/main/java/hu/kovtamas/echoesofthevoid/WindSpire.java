package hu.kovtamas.echoesofthevoid;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class WindSpire {
    // Built spires follow loaded cores. The Heart follows the open exit portal.
    private static final ThreadLocal<Map<Level, FieldIndex<Column>>> ACTIVE =
            ThreadLocal.withInitial(WeakHashMap::new);
    // Mounted crystals are visible even when their column is disabled or incomplete.
    private static final Map<Level, Set<BlockPos>> CRYSTALS = new WeakHashMap<>();

    record Column(BlockPos pos, int tier, int height, double radius, double power, long activated) {
        boolean hasCore() { return tier > 0; }

        // Each additional complete layer extends down without moving the ceiling.
        int baseY() { return pos.getY() - Math.max(0, tier - 1); }
        int topY() { return pos.getY() + 1 + height; }

        double strength(Vec3 p) {
            double remaining = topY() - p.y;
            if (p.y < baseY() || remaining <= 0) return 0;
            double dx = p.x - pos.getX() - 0.5, dz = p.z - pos.getZ() - 0.5;
            if (Math.abs(dx) >= radius || Math.abs(dz) >= radius) return 0;
            double distance = Math.hypot(dx, dz);
            return power * WindField.smooth((1 - distance/radius) * 4) * WindField.smooth(remaining/6);
        }
    }

    static Collection<Column> columns(Level level) {
        var index = ACTIVE.get().get(level);
        return index == null ? List.of() : index.all();
    }

    static List<Column> columnsAt(Level level, Vec3 point) {
        var index = ACTIVE.get().get(level);
        return index == null ? List.of() : index.at(point);
    }

    private static FieldIndex<Column> index(Level level) {
        return ACTIVE.get().computeIfAbsent(level, key -> new FieldIndex<>(c -> (int)Math.ceil(c.radius)));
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
        var map = index(level);
        if (map.get(pos) == null) map.put(pos, new Column(pos, 0, 100, 20, 1, start));
    }

    static void removePortal(Level level, BlockPos pos) {
        var map = ACTIVE.get().get(level);
        var column = map == null ? null : map.get(pos);
        if (column != null && !column.hasCore()) map.remove(pos);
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
        if (!nether) max = Math.min(max, level.getMaxY() - pos.getY());
        int height = openHeight(level, pos, max);
        var map = index(level);
        if (height < 3) map.remove(pos);
        else {
            var old = map.get(pos);
            if (old == null || old.tier != tier || old.height != height || old.power != power / 15.0
                    || old.activated != activated) {
                map.put(pos, new Column(pos, tier, height, radius, power / 15.0, activated));
            }
        }
    }

    // Empty sections have no collision shapes. Within mixed sections keep the
    // position-aware shape check, including non-solid blocks and modded obstacles.
    static int openHeight(Level level, BlockPos base, int max) {
        var chunk = level.getChunkSource().getChunkNow(base.getX() >> 4, base.getZ() >> 4);
        if (chunk == null) return 0;
        int top = Math.min(level.getMaxY(), base.getY() + max);
        int x = base.getX() & 15, z = base.getZ() & 15;
        var cursor = base.mutable();
        int y = Math.max(level.getMinY(), base.getY() + 1);
        while (y <= top) {
            var section = chunk.getSection(chunk.getSectionIndex(y));
            int end = Math.min(y | 15, top);
            if (section.hasOnlyAir()) {
                y = end + 1;
                continue;
            }
            for (; y <= end; y++) {
                var state = section.getBlockState(x, y & 15, z);
                if (!state.isAir() && !state.getCollisionShape(level, cursor.setY(y)).isEmpty()) {
                    return y - base.getY() - 1;
                }
            }
        }
        return max;
    }

    static double strength(Player player) {
        if (player.isSpectator() || player.getAbilities().flying || player.isPassenger()
                || player.isInLiquid() || !player.isAlive()) return 0;
        double best = 0;
        var point = player.position();
        for (var c : columnsAt(player.level(), point)) {
            best = Math.max(best, c.strength(point));
            if (best == 1) break;
        }
        return best;
    }

    static double lift(Player player) {
        double power = strength(player);
        // Off-axis roofs and bridge decks must not pin the glider against a ceiling.
        if (power > 0 && !player.level().noCollision(player, player.getBoundingBox().expandTowards(0, 2, 0))) return 0;
        return power;
    }

    private WindSpire() {}
}
