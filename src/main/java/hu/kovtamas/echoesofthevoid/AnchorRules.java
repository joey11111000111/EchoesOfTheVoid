package hu.kovtamas.echoesofthevoid;

/** Shared by the menu, field calculation and save loader. */
final class AnchorRules {
    static final int MAX_TIER = 4;

    static int limit(int tier) {
        return Math.clamp(tier, 0, MAX_TIER);
    }

    static int width(int tier) {
        return 8 * limit(tier);
    }

    static int price(int tier, int unlocked) {
        return 2 * Math.max(0, width(tier) - width(unlocked));
    }

    private AnchorRules() {}
}
