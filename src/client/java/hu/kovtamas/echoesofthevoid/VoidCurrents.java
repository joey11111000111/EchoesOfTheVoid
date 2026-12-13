package hu.kovtamas.echoesofthevoid;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Continuous air columns, independent of chunks, structures and biome generation. */
public final class VoidCurrents {
    static final int SPACING = 192;
    static final int FLOOR = 12;
    static final int CEILING = 177;

    record Column(double x, double z, double radius) {
        double strength(Vec3 pos) {
            double dx = pos.x - x, dz = pos.z - z;
            double distance = Math.sqrt(dx * dx + dz * dz) / radius;
            return smooth((1 - distance) * 1.65) * smooth((pos.y - FLOOR) / 20)
                    * smooth((CEILING - pos.y) / 35);
        }
    }

    private static double smooth(double amount) {
        double t = Math.clamp(amount, 0, 1);
        return t * t * (3 - 2 * t);
    }

    static int cell(double coordinate) {
        return (int)Math.round(coordinate / SPACING);
    }

    // Stable positions on both sides of the launch ring. Keep clear of the dragon fight.
    static Column column(int i, int j) {
        if (Math.abs(i) < 2 && Math.abs(j) < 2) return null;
        long key = i * 0x9E3779B97F4A7C15L + j * 0xC2B2AE3D27D4EB4FL;
        key = (key ^ (key >>> 30)) * 0xBF58476D1CE4E5B9L;
        key ^= key >>> 27;
        return new Column(i * SPACING + (key & 31) - 15, j * SPACING + ((key >>> 8) & 31) - 15,
                50 + ((key >>> 16) & 7));
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            var player = client.player;
            if (player == null || client.isPaused() || player.level().dimension() != Level.END
                    || !player.isFallFlying() || player.isShiftKeyDown() || player.isPassenger()
                    || player.getAbilities().flying || player.isInLiquid()) return;
            var current = column(cell(player.getX()), cell(player.getZ()));
            if (current != null) lift(player, current.strength(player.position()));
        });
        CurrentRibbons.register();
    }

    private static void lift(LocalPlayer player, double flow) {
        if (flow <= 0) return;
        var v = player.getDeltaMovement();
        // Vanilla trades horizontal speed for height. Offset drag without redirecting the camera.
        double speed = v.horizontalDistance();
        double gain = Math.clamp((1.7 - speed) * 0.045 + 0.015, 0, 0.036) * flow;
        double angle = speed > 0.025 ? Math.atan2(v.z, v.x) : Math.toRadians(player.getYRot() + 90);
        double rise = Math.clamp((0.64 - v.y) * 0.15, 0, 0.15) * flow;
        player.setDeltaMovement(v.x + gain * Math.cos(angle), v.y + rise, v.z + gain * Math.sin(angle));
    }

    private VoidCurrents() {}
}
