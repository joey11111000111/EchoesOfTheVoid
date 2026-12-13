package hu.kovtamas.echoesofthevoid;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class VoidCurrents {
    record Nearby(int i, int j, long ticks, List<WindField.Thermal> thermals, List<WindField.Stream> streams) {}
    private static Nearby cached;

    // Include distant sources: the end of a stream can be over three cells from its origin.
    static Nearby nearby(Vec3 pos, long ticks) {
        int i = WindField.cellX(pos.x), j = WindField.cellZ(pos.z);
        if (cached != null && cached.ticks == ticks && cached.i == i && cached.j == j) return cached;
        var thermals = new ArrayList<WindField.Thermal>();
        var streams = new ArrayList<WindField.Stream>();
        for (int a = i-6; a <= i+6; a++) for (int b = j-6; b <= j+6; b++) {
            if (Math.abs(a-i) <= 2 && Math.abs(b-j) <= 2) {
                var t = WindField.thermal(a, b, ticks);
                if (t != null) thermals.add(t);
            }
            var s = WindField.stream(a, b, ticks);
            if (s != null && s.near(pos.x, pos.z, 1100)) streams.add(s);
        }
        cached = new Nearby(i, j, ticks, thermals, streams);
        return cached;
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            var player = client.player;
            if (player == null || client.isPaused() || player.level().dimension() != Level.END
                    || !player.isFallFlying() || player.isShiftKeyDown() || player.isPassenger()
                    || player.getAbilities().flying || player.isInLiquid()) return;
            fly(player, nearby(player.position(), player.level().getGameTime()));
        });
        CurrentRibbons.register();
    }

    private static void fly(LocalPlayer player, Nearby winds) {
        var p = player.position();
        var v = player.getDeltaMovement();
        double speed = v.horizontalDistance();
        double angle = speed > 0.025 ? Math.atan2(v.z, v.x) : Math.toRadians(player.getYRot() + 90);
        double climb = 0, flow = 0;
        for (var t : winds.thermals) {
            double strength = t.strength(p.x, p.y, p.z);
            double rise = Math.clamp((0.46*t.lift() - v.y) * 0.15, 0, 0.15) * strength;
            climb = Math.max(climb, rise);
            flow = Math.max(flow, strength);
        }
        double gain = Math.clamp((1.7 - speed) * 0.045 + 0.015, 0, 0.036) * flow;
        Vec3 lift = v.add(gain*Math.cos(angle), climb, gain*Math.sin(angle));

        double best = 0;
        WindField.Stream stream = null;
        for (var s : winds.streams) {
            double force = s.strength(p.x, p.y, p.z, v.x, v.z);
            if (force > best) {
                best = force;
                stream = s;
            }
        }
        if (stream == null) {
            if (flow > 0) player.setDeltaMovement(lift);
            return;
        }

        // Blend between currents rather than stacking boosts at a crossing.
        double heading = stream.heading(stream.along(p.x, p.z));
        double push = Math.clamp(0.01*speed + (stream.speed() - speed)*0.065, 0, 0.075);
        // Level vanilla gliding subtracts 0.02 next tick. Ease into support and preserve intentional climbs.
        double vy = v.y + Math.clamp(0.02 - v.y, 0, 0.07);
        var drift = new Vec3(v.x + push*Math.cos(heading), vy, v.z + push*Math.sin(heading));
        player.setDeltaMovement(lift.lerp(drift, best));
    }

    private VoidCurrents() {}
}
