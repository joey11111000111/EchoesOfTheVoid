package hu.kovtamas.echoesofthevoid;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** One level, one thread. Index the horizontal footprint when a source changes,
 * then let movement and growth test the exact shape of local candidates only. */
final class FieldIndex<T> {
    private final Map<BlockPos,T> sources = new HashMap<>();
    private final Long2ObjectOpenHashMap<List<T>> cells = new Long2ObjectOpenHashMap<>();
    private final ToIntFunction<T> radius;
    private long revision;

    FieldIndex(ToIntFunction<T> radius) {
        this.radius = radius;
    }

    Collection<T> all() { return sources.values(); }
    long revision() { return revision; }
    T get(BlockPos pos) { return sources.get(pos); }

    private static long key(int x, int z) {
        return (long)x << 32 | Integer.toUnsignedLong(z);
    }

    List<T> at(Vec3 point) {
        return atBlock((int)Math.floor(point.x), (int)Math.floor(point.z));
    }

    List<T> atBlock(int x, int z) {
        return cells.getOrDefault(key(x >> 5,z >> 5), List.of());
    }

    void put(BlockPos pos, T field) {
        remove(pos);
        sources.put(pos.immutable(), field);
        update(pos, field, true);
    }

    void remove(BlockPos pos) {
        var old = sources.remove(pos);
        if (old != null) update(pos, old, false);
    }

    private void update(BlockPos pos, T field, boolean add) {
        revision++;
        // Inclusive upper edge also covers spires centred half a block past pos.
        int r = radius.applyAsInt(field);
        int minX = (pos.getX()-r) >> 5, maxX = (pos.getX()+r) >> 5;
        int minZ = (pos.getZ()-r) >> 5, maxZ = (pos.getZ()+r) >> 5;
        for (int x=minX; x<=maxX; x++) for (int z=minZ; z<=maxZ; z++) {
            long key = key(x,z);
            if (add) cells.computeIfAbsent(key, k -> new ArrayList<>(1)).add(field);
            else {
                var list = cells.get(key);
                list.remove(field);
                if (list.isEmpty()) cells.remove(key);
            }
        }
    }
}
