package hu.kovtamas.echoesofthevoid.test;

import hu.kovtamas.echoesofthevoid.EternalCurrent;
import hu.kovtamas.echoesofthevoid.EternalGeometry;
import hu.kovtamas.echoesofthevoid.EternalCurrent.Point;
import hu.kovtamas.echoesofthevoid.VoidCurrents;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

final class EternalTrial {
    private static final String END = "execute in minecraft:the_end run ";
    private static final String START = END + "tp @a 150.5 106 0.5 0 0";

    static void run(ClientGameTestContext context) {
        EternalGeometry.verify();
        TestWorldSave save;
        try (var world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> {
            s.setName("Eternal Current");
            s.setSeed("2612");
            s.setAllowCommands(true);
        }).create()) {
            save = world.getWorldSave();
            var server = world.getServer();
            server.runCommand("difficulty peaceful");
            server.runCommand("gamerule minecraft:keep_inventory true");
            server.runCommand("gamerule minecraft:fall_damage false");
            server.runCommand("gamemode creative @a");
            server.runCommand(END + "tp @a 0 104 0 -90 0");
            context.waitFor(c -> c.level != null && c.level.dimension() == Level.END && c.player != null, 1200);
            server.runCommand("item replace entity @a armor.head with echoes_of_the_void:echo_lens");
            context.runOnClient(c -> c.options.hideGui = true);
            for (int i = 0; i < 80; i++) {
                if (server.computeOnServer(s -> !s.getLevel(Level.END).getDragons().isEmpty())) break;
                context.waitTicks(10);
            }
            if (context.computeOnClient(c -> VoidCurrents.age(c.level.getGameTime()) >= 0
                    || EternalGeometry.hasPortalLift(c.level)))
                throw new AssertionError("Wind before first dragon victory");
            context.takeScreenshot("before");
            server.runCommand(END + "kill @e[type=minecraft:ender_dragon]");
            context.waitFor(c -> VoidCurrents.age(c.level.getGameTime()) >= 0
                    && EternalGeometry.hasPortalLift(c.level), 300);
            if (!server.computeOnServer(s -> EternalGeometry.hasPortalLift(s.getLevel(Level.END))))
                throw new AssertionError("Missing server-side portal lift");
            System.out.println("First dragon victory synchronized");
            server.runCommand("gamemode spectator @a");
            server.runCommand(END + "tp @a 0 176 0 -90 28");
            context.waitTicks(75);
            context.takeScreenshot("awakening");
            context.waitTicks(120);
            context.takeScreenshot("ring");
            server.runCommand(END + "tp @a 150.5 109 0.5 0 0");
            world.getClientLevel().waitForChunksDownload();
            server.runCommand(END + "fill 146 105 -4 154 105 4 echoes_of_the_void:nacre");
            server.runCommand(END + "fill 150 105 -4 150 105 4 echoes_of_the_void:tide_pearl");
            server.runCommand(END + "spawnpoint @a 150 106 0 0 0");
            server.runCommand("item replace entity @a armor.chest with minecraft:elytra");
            server.runCommand(START);
            server.runCommand("gamemode survival @a");
            context.waitFor(c -> c.player.onGround() && !c.player.isSpectator() && c.player.getY() == 106);
            context.waitTicks(8);
            context.takeScreenshot("ring_departure");
            var input = context.getInput();
            input.holdKey(o -> o.keyUp);
            context.waitFor(c -> c.player.getY() < 105, 80);
            input.releaseKey(o -> o.keyUp);
            input.holdKeyFor(o -> o.keyJump, 2);
            context.waitFor(c -> c.player.isFallFlying(), 20);
            var circle = EternalCurrent.LANES.getFirst().points();
            var path = new ArrayList<>(circle);
            // The second pair meets the ring at 120° ± 28° (192 segments per lap).
            path.addAll(circle.subList(1, 50));
            var outbound = EternalCurrent.LANES.get(3).points();
            path.addAll(outbound.subList(0, outbound.size()-12));
            follow(context, path, "ring and outbound");
            checkWings(server);
            context.takeScreenshot("outward");
            server.runCommand("gamemode spectator @a");
            var home = EternalCurrent.LANES.get(4).points();
            var start = home.get(home.size()-16);
            server.runCommand(END + String.format(Locale.ROOT, "tp @a %.3f 98 %.3f %.3f 0",
                    start.x(), start.z(), Math.toDegrees(start.heading())+90));
            context.waitFor(c -> c.player.isSpectator() && c.player.distanceToSqr(start.x(), 98, start.z()) < 2);
            context.waitTicks(12);
            server.runCommand("gamemode survival @a");
            context.waitFor(c -> !c.player.isSpectator() && c.player.getDeltaMovement().y < -0.15);
            input.holdKeyFor(o -> o.keyJump, 2);
            context.waitFor(c -> c.player.isFallFlying(), 30);
            path.clear();
            path.addAll(home.subList(0, home.size()-15).reversed());
            path.addAll(circle.subList(79, 125));
            follow(context, path, "inbound and merge");
            checkWings(server);
            context.takeScreenshot("return");
            context.runOnClient(c -> c.options.hideGui = false);
            server.runCommand("gamemode spectator @a");
            server.runCommand(START);
            server.runCommand("gamemode survival @a");
            server.runCommand("item replace entity @a armor.feet with echoes_of_the_void:drift_boots");
            server.runCommand("give @a minecraft:firework_rocket 16");
            context.waitFor(c -> c.player.onGround() && c.player.getY() == 106 && !c.player.isSpectator(), 240);
            context.waitTicks(12);
        }
        try (var restored = save.open()) {
            context.waitFor(c -> c.level != null && c.level.dimension() == Level.END
                    && VoidCurrents.age(c.level.getGameTime()) >= 300 && EternalGeometry.hasPortalLift(c.level), 240);
            restored.getServer().runOnServer(s -> {
                var player = s.getPlayerList().getPlayers().getFirst();
                if (player.distanceToSqr(150.5, 106, 0.5) > 2 || !player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)
                        || player.getRespawnConfig() == null || !s.getLevel(Level.END).getDragonFight().hasPreviouslyKilledDragon())
                    throw new AssertionError("Eternal Current reload");
            });
        }
    }

    private static void checkWings(TestServerContext server) {
        server.runOnServer(s -> {
            var wings = s.getPlayerList().getPlayers().getFirst().getItemBySlot(EquipmentSlot.CHEST);
            if (wings.getDamageValue() != 0) throw new AssertionError("Eternal wear " + wings.getDamageValue());
        });
    }

    // Follow the centre with yaw only. No flight commands or velocity changes along the route.
    private static void follow(ClientGameTestContext context, List<Point> path, String name) {
        int[] next = {0};
        double[] height = {Double.NaN};
        context.waitFor(c -> {
            var p = c.player;
            var v = p.getDeltaMovement();
            if (!p.isFallFlying()) throw new AssertionError("Lost flight on " + name);
            if (next[0] > 28 && Double.isNaN(height[0])) height[0] = p.getY();
            if (Math.abs(height[0]-p.getY()) > 1) throw new AssertionError("Lost height on " + name + " at " + p.position());
            if (p.tickCount % 90 == 0) System.out.println("Eternal " + name + " " + next[0] + " " + p.position());
            while (next[0] < path.size()) {
                var goal = path.get(next[0]);
                double dx = goal.x()-p.getX(), dz = goal.z()-p.getZ();
                if (Math.hypot(dx, dz) > 36) {
                    p.setYRot((float)Math.toDegrees(Math.atan2(9*v.x-dx, dz-9*v.z)));
                    return false;
                }
                next[0]++;
            }
            System.out.println("Completed " + name + " at " + p.position());
            return true;
        }, 1300);
    }
}
