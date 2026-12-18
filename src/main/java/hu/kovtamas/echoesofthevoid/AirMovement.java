package hu.kovtamas.echoesofthevoid;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class AirMovement {
    public static boolean hovering(Player p) {
        return !p.isPassenger() && !p.isSpectator() && !p.getAbilities().flying && !p.isFallFlying()
                && !p.isInLiquid() && p.isAlive() && EbbCore.contains(p);
    }

    public static boolean supported(Player p) {
        return hovering(p);
    }

    // Before vanilla travel, so the usual collision checks still resolve every movement.
    public static void travel(Player p, Vec3 input) {
        if (!p.isLocalPlayer() || !hovering(p)) return;
        var v = p.getDeltaMovement();
        double y = p.isShiftKeyDown() ? -.25 : p.isJumping() ? .25 : 0;
        if (!p.onGround() || y > 0) {
            p.setDeltaMovement(v.x * .65, y, v.z * .65);
            p.moveRelative(.075f, input);
        }
        p.resetFallDistance();
    }

    private AirMovement() {}
}
