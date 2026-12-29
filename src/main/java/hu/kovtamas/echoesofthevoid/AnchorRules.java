package hu.kovtamas.echoesofthevoid;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

/** Shared by the menu, field calculation and save loader. */
final class AnchorRules {
    static final int MAX_TIER = 4;
    static final int HORIZONTAL = 0, VERTICAL = 1, PAID_HORIZONTAL = 2, PAID_VERTICAL = 3, LOCKED = 4;
    static final int DATA_SIZE = 5;

    static int limit(int tier) {
        return Math.clamp(tier, 0, MAX_TIER);
    }

    static int width(int tier) {
        return 8 * limit(tier);
    }

    // One menu click applies both axes atomically. Zero switches the whole field off.
    static int choice(int horizontal, int vertical) {
        return horizontal == 0 || vertical == 0 ? 0 : (horizontal - 1) * MAX_TIER + vertical;
    }

    static int horizontal(int choice) {
        return choice == 0 ? 0 : (choice - 1) / MAX_TIER + 1;
    }

    static int vertical(int choice) {
        return choice == 0 ? 0 : (choice - 1) % MAX_TIER + 1;
    }

    static int price(int horizontal, int vertical, int[] data) {
        return Math.max(0, width(horizontal) - width(data[PAID_HORIZONTAL]))
                + Math.max(0, width(vertical) - width(data[PAID_VERTICAL]));
    }

    static AABB bounds(BlockPos pos, int horizontal, int vertical) {
        int r = width(horizontal) / 2, h = width(vertical) / 2;
        return new AABB(pos.getX()-r, pos.getY()-h, pos.getZ()-r,
                pos.getX()+r, pos.getY()+h, pos.getZ()+r);
    }

    private AnchorRules() {}
}
