package hu.kovtamas.echoesofthevoid;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class AirMovement {
    private static final float HOVER_ASSIST = .075f;
    private static final ResourceKey<Enchantment> UPDRAFT = ResourceKey.create(Registries.ENCHANTMENT,
            GardenContent.id("updraft"));

    static int updraft(Player p) {
        return p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(UPDRAFT)
                .map(e -> EnchantmentHelper.getItemEnchantmentLevel(e, p.getItemBySlot(EquipmentSlot.FEET)))
                .orElse(0);
    }

    static boolean inThermal(Player p) {
        if (WindSpire.strength(p) > 0) return true;
        if (p.level().dimension() != Level.END) return false;
        for (var t : FlightWind.columns(p.level(), p.position())) {
            if (t.strength(p.getX(), p.getY(), p.getZ()) > 0) return true;
        }
        return false;
    }

    private static boolean canHover(Player p) {
        return !p.isPassenger() && !p.isSpectator() && !p.getAbilities().flying && !p.isFallFlying()
                && !p.isInLiquid() && p.isAlive();
    }

    public static boolean hovering(Player p) {
        return canHover(p) && DuelField.lift(p);
    }

    // Both sides calculate break progress. Duel flight is independent of the anchor.
    public static boolean anchorMining(Player p) {
        return canHover(p) && EbbCore.contains(p) && DuelField.at(p.level(), p.position()) == null;
    }

    // Field membership also includes players standing on a floor, ready to take off.
    public static boolean airborneInAnchor(Player p) {
        return p.isLocalPlayer() && !p.onGround() && hovering(p);
    }

    public static float flyingSpeed(Player p, float original) {
        if (!airborneInAnchor(p)) return original;
        // Replace vanilla's sprint-dependent air control. With the same drag this
        // doubles the full horizontal speed, including the anchor's contribution.
        float normal = .02f + HOVER_ASSIST;
        return p.isSprinting() ? 2 * normal : normal;
    }

    public static boolean supported(Player p) {
        return hovering(p) || (AirStep.canUseBoots(p) && inThermal(p) && updraft(p) > 0);
    }

    // Before vanilla travel, so the usual collision checks still resolve every movement.
    public static void travel(Player p, Vec3 input) {
        if (!p.isLocalPlayer()) return;
        if (!hovering(p)) {
            if (!p.onGround() && AirStep.canUseBoots(p)) drift(p,input);
            return;
        }
        var v = p.getDeltaMovement();
        double y = p.isShiftKeyDown() ? -.25 : p.isJumping() ? .25 : 0;
        if (!p.onGround() || y > 0) {
            p.setDeltaMovement(v.x * .65, y, v.z * .65);
            // The takeoff tick still uses ground friction instead of getFlyingSpeed.
            if (p.onGround()) p.moveRelative(HOVER_ASSIST, input);
        }
        p.resetFallDistance();
    }

    private static void drift(Player p, Vec3 input) {
        boolean wind = inThermal(p);
        var v = p.getDeltaMovement();
        // Add steering and matching drag, rather than a permanent speed boost.
        double control = wind ? .18 : .09;
        double y = v.y;
        if (wind) {
            p.resetFallDistance();
            int level = updraft(p);
            if (level > 0 && !p.isShiftKeyDown()) {
                y = p.isJumping() ? .15 * Math.min(level, 3) : -.06;
            } else {
                y = Math.max(y, -1.0);
            }
        }
        p.setDeltaMovement(v.x * (1-control), y, v.z * (1-control));
        p.moveRelative((float)(control * .24), input);
    }

    private AirMovement() {}
}
