package hu.kovtamas.echoesofthevoid;

import java.util.BitSet;

/** Face-connected Nacre in a 17 x 25 x 17 box, relative to the heart. */
final class SpireShape {
    static final int RANGE = 8, DEPTH = 24;
    private static final int WIDTH = RANGE * 2 + 1, AREA = WIDTH * WIDTH;
    private static final int SIZE = AREA * (DEPTH + 1);
    private static final ThreadLocal<SpireShape> WORK = ThreadLocal.withInitial(SpireShape::new);
    private final BitSet seen = new BitSet(SIZE);
    private final short[] queue = new short[SIZE];
    private int count;

    interface Blocks {
        boolean nacre(int x, int down, int z);
    }

    record Result(int count, int depth) {
        int tier() { return count >= 134 ? 3 : count >= 57 ? 2 : count >= 12 ? 1 : 0; }
        int target() { return count < 12 ? 12 : count < 57 ? 57 : 134; }
    }

    static Result measure(Blocks blocks) {
        return WORK.get().scan(blocks);
    }

    private void visit(Blocks blocks, int x, int down, int z) {
        if (Math.abs(x) > RANGE || Math.abs(z) > RANGE || down < 0 || down > DEPTH) return;
        int key = down * AREA + (z + RANGE) * WIDTH + x + RANGE;
        if (seen.get(key)) return;
        seen.set(key);
        if (blocks.nacre(x, down, z)) queue[count++] = (short) key;
    }

    private boolean legacyRing(Blocks blocks) {
        for (int i = -1; i <= 1; i++) {
            if (!blocks.nacre(i, 0, 2) || !blocks.nacre(i, 0, -2)
                    || !blocks.nacre(2, 0, i) || !blocks.nacre(-2, 0, i)) return false;
        }
        return true;
    }

    private Result scan(Blocks blocks) {
        seen.clear();
        count = 0;
        // A complete old ring bridges the air gap around the heart.
        if (legacyRing(blocks)) {
            for (int side : new int[]{-2, 2}) {
                visit(blocks, side, 0, 0);
                visit(blocks, 0, 0, side);
            }
        }
        int depth = 0;
        for (int i = -1; i < count; i++) {
            int key = i < 0 ? AREA / 2 : queue[i];
            int x = key % WIDTH - RANGE, z = key % AREA / WIDTH - RANGE, down = key / AREA;
            depth = Math.max(depth, down);
            visit(blocks, x - 1, down, z);
            visit(blocks, x + 1, down, z);
            visit(blocks, x, down, z - 1);
            visit(blocks, x, down, z + 1);
            visit(blocks, x, down - 1, z);
            visit(blocks, x, down + 1, z);
        }
        return new Result(count, depth);
    }
}
