package hu.kovtamas.echoesofthevoid;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class VoidCurrents {


    public static long age(long ticks) { return ticks - DragonWind.client.start(); }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(WindTides.Snapshot.TYPE,
                (packet,context)->WindTides.receive(packet.entries()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->WindTides.receive(java.util.List.of()));
        ClientPlayNetworking.registerGlobalReceiver(DragonWind.TYPE, (packet, context) -> {
            DragonWind.client.portal().ifPresent(pos -> WindSpire.removePortal(context.player().level(), pos));
            DragonWind.client = packet.start()==Long.MAX_VALUE ? DragonWind.LOCKED : packet;
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> DragonWind.client = DragonWind.LOCKED);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Returning from another dimension creates a new client level, even on the same connection.
            var wind = DragonWind.client;
            if (client.level != null && wind.portal().isPresent()) {
                WindSpire.activatePortal(client.level, wind.portal().get(), wind.start());
            }
            var player = client.player;
            if (player == null || client.isPaused() || player.isPassenger()
                    || player.getAbilities().flying || player.isInLiquid()) return;
            if (!player.isFallFlying()) {
                var v = player.getDeltaMovement();
                if (v.y < -1.0) {
                    double brake = Math.min(-1.0 - v.y, 0.34 * WindSpire.strength(player));
                    if (brake > 0) player.setDeltaMovement(v.x, v.y + brake, v.z);
                }
                return;
            }
            if (player.isShiftKeyDown()) return;
            var winds = player.level().dimension() == Level.END
                    ? FlightWind.nearby(player.level(),player.position()) : null;
            fly(player, winds);
        });
        CurrentRibbons.register();
    }

    private static void fly(LocalPlayer player, FlightWind.Nearby winds) {
        var p = player.position();
        var v = player.getDeltaMovement();
        double speed = v.horizontalDistance();
        double angle = speed > 0.025 ? Math.atan2(v.z, v.x) : Math.toRadians(player.getYRot() + 90);
        double flow = WindSpire.lift(player);
        double climb = Math.clamp((0.58 - v.y) * 0.15, 0, 0.15) * flow;
        if (winds != null) for (var t : winds.thermals()) {
            double strength = t.strength(p.x, p.y, p.z);
            double rise = Math.clamp((0.46*t.lift() - v.y) * 0.15, 0, 0.15) * strength;
            climb = Math.max(climb, rise);
            flow = Math.max(flow, strength);
        }
        double gain = Math.clamp((1.7 - speed) * 0.045 + 0.015, 0, 0.036) * flow;
        Vec3 lift = v.add(gain*Math.cos(angle), climb, gain*Math.sin(angle));

        var push = winds == null ? EternalCurrent.Push.NONE
                : EternalCurrent.sample(p.x, p.y, p.z, v.x, v.z, age(winds.ticks()));
        if (winds != null) for (var s : winds.streams()) {
            double force = s.strength(p.x, p.y, p.z, v.x, v.z);
            if (force > push.force()) {
                push = new EternalCurrent.Push(force, s.heading(s.along(p.x, p.z)), s.speed());
            }
        }
        if (push.force() == 0) {
            if (flow > 0) player.setDeltaMovement(lift);
            return;
        }

        // Blend between currents rather than stacking boosts at a crossing.
        double acceleration = Math.clamp(0.01*speed + (push.speed() - speed)*0.065, 0, 0.075);
        // Level vanilla gliding subtracts 0.02 next tick. Ease into support and preserve intentional climbs.
        double vy = v.y + Math.clamp(0.02 - v.y, 0, 0.07);
        var drift = new Vec3(v.x + acceleration*Math.cos(push.heading()), vy, v.z + acceleration*Math.sin(push.heading()));
        player.setDeltaMovement(lift.lerp(drift, push.force()));
    }

    private VoidCurrents() {}
}
