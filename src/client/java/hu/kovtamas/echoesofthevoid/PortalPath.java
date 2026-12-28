package hu.kovtamas.echoesofthevoid;

import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import net.minecraft.core.BlockPos;

// One incremental search for the local player. The first pass never digs.
// If disconnected, the second pass can bridge holes or tunnel at a high cost.
final class PortalPath {
    static final byte CLEAR = 1, SOLID = 2, DOOR = 3, WATER = 4, UNSAFE = 5, UNKNOWN = 6, BARRIER = 7;
    interface Terrain { byte read(int x, int y, int z); }
    record Step(BlockPos pos, boolean dashed) {}
    private record Node(long key, int cost, int score, Node previous, boolean dashed) {}
    private static final int[] DX = {1, -1, 0, 0}, DZ = {0, 0, 1, -1};
    private static final int WALK_LIMIT = 8192, BRIDGE_LIMIT = 4096;
    private final Terrain terrain;
    private final BlockPos start, target;
    private final Long2ByteOpenHashMap tiles = new Long2ByteOpenHashMap();
    private final Long2IntOpenHashMap costs = new Long2IntOpenHashMap();
    private final PriorityQueue<Node> queue = new PriorityQueue<>(
            Comparator.comparingInt(Node::score).thenComparingInt(n -> -n.cost));
    private int remaining = WALK_LIMIT;
    private boolean bridge;
    private List<Step> result;

    PortalPath(BlockPos start, BlockPos portal, Terrain terrain) {
        this.start = start;
        target = portal.above();
        this.terrain = terrain;
        costs.defaultReturnValue(Integer.MAX_VALUE);
        offer(start.asLong(), 0, null, false);
    }

    boolean sampled(BlockPos p) { return tiles.containsKey(p.asLong()); }
    List<Step> result() { return result; }

    private byte tile(long key) {
        byte type = tiles.get(key);
        if (type != 0) return type;
        type = terrain.read(BlockPos.getX(key), BlockPos.getY(key), BlockPos.getZ(key));
        tiles.put(key, type);
        return type;
    }

    private static boolean open(byte type) {
        return type == CLEAR || type == DOOR || type == WATER;
    }

    private int distance(long key) {
        // Finish on the rim, not in the portal or the lava below it.
        int x = Math.abs(BlockPos.getX(key) - target.getX());
        int z = Math.abs(BlockPos.getZ(key) - target.getZ());
        int y = Math.abs(BlockPos.getY(key) - target.getY());
        return Math.max(0, x-2) + Math.max(0, z-2) + y;
    }

    private void offer(long key, int cost, Node previous, boolean dashed) {
        if (cost >= costs.get(key)) return;
        costs.put(key, cost);
        queue.add(new Node(key, cost, cost + distance(key) * (bridge ? 18 : 10), previous, dashed));
    }

    private void expand(Node node, int dx, int dy, int dz) {
        long next = BlockPos.offset(node.key, dx, dy, dz);
        int cost = node.cost + 10 + Math.abs(dy) * 4;
        if (cost >= costs.get(next)) return;
        byte feet = tile(next);
        if (feet == UNKNOWN || feet == BARRIER) return;
        byte head = tile(BlockPos.offset(next, 0, 1, 0));
        if (head == UNKNOWN || head == BARRIER) return;
        byte floor = tile(BlockPos.offset(next, 0, -1, 0));
        boolean walk = (dx != 0 || dz != 0) && open(feet) && open(head)
                && (floor == SOLID || floor == BARRIER || feet == WATER)
                && (dy <= 0 || open(tile(BlockPos.offset(node.key, 0, 2, 0))))
                && (dy >= 0 || open(tile(BlockPos.offset(next, 0, 2, 0))))
                && (dy >= -1 || open(tile(BlockPos.offset(next, 0, 3, 0))));
        if (walk) {
            if (dy == -2) cost += 18;
            if (feet == DOOR) cost += 6;
            if (feet == WATER) cost += 25;
            offer(next, cost, node, false);
        } else if (bridge && dy >= -1) {
            if (feet == UNSAFE || head == UNSAFE || floor == UNSAFE) cost += 350;
            offer(next, cost + 85, node, true);
        }
    }

    void advance(int budget) {
        while (result == null && budget-- > 0) {
            if (queue.isEmpty() || remaining-- <= 0 || tiles.size() >= 65536) {
                queue.clear();
                costs.clear();
                if (bridge || tiles.size() >= 65536) {
                    result = List.of(); // renderer uses a direct, dashed bearing
                    return;
                }
                bridge = true;
                remaining = BRIDGE_LIMIT;
                offer(start.asLong(), 0, null, false);
                continue;
            }
            var node = queue.remove();
            if (node.cost != costs.get(node.key)) continue;
            if (distance(node.key) == 0) {
                var route = new ArrayList<Step>();
                for (var n = node; n != null; n = n.previous)
                    route.add(new Step(BlockPos.of(n.key), n.dashed));
                Collections.reverse(route);
                result = route;
                queue.clear();
                costs.clear();
                return;
            }
            for (int d = 0; d < 4; d++) {
                for (int dy = -2; dy <= 1; dy++) expand(node, DX[d], dy, DZ[d]);
            }
            if (bridge) {
                expand(node, 0, 1, 0);
                expand(node, 0, -1, 0);
            }
        }
    }
}
