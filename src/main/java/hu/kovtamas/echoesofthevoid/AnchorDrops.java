package hu.kovtamas.echoesofthevoid;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Only drops created by player mining acquire the field's support. */
public final class AnchorDrops {
    private static final ScopedValue<Level> MINING = ScopedValue.newInstance();
    private static final String HELD = "echoes_of_the_void:anchor_drop";

    public static void mining(Level level, Runnable emit) {
        var index = EbbCore.index(level);
        if (index == null || index.all().isEmpty()) emit.run();
        else ScopedValue.where(MINING, level).run(emit);
    }

    private static boolean supported(ItemEntity item) {
        var level = item.level();
        var point = item.position();
        return AnchorRules.covers(EbbCore.index(level), point) && DuelField.at(level, point) == null;
    }

    public static void spawn(ItemEntity item) {
        if (!MINING.isBound() || MINING.get() != item.level() || item.isNoGravity() || !supported(item)) return;
        if (!item.addTag(HELD)) return;
        item.setNoGravity(true);
        item.setDeltaMovement(item.getDeltaMovement().scale(.32));
    }

    public static boolean held(ItemEntity item) {
        return item.isNoGravity() && item.entityTags().contains(HELD);
    }

    public static void tick(ItemEntity item) {
        if (!held(item) || item.level().isClientSide()) return;
        // On chunk load the first entity tick can precede the anchor block entity tick.
        if (!supported(item) && item.tickCount > 0) {
            item.removeTag(HELD);
            item.setNoGravity(false);
            item.needsSync = true;
            return;
        }
        Vec3 velocity = item.getDeltaMovement();
        if (velocity.lengthSqr() == 0) return;
        item.setDeltaMovement(AnchorRules.settle(velocity));
        item.needsSync = true;
    }

    private AnchorDrops() {}
}
