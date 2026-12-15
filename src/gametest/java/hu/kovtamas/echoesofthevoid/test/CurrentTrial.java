package hu.kovtamas.echoesofthevoid.test;

import hu.kovtamas.echoesofthevoid.WindField;
import java.util.Locale;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

final class CurrentTrial {
    private static final String END = "execute in minecraft:the_end run ";

    static void run(ClientGameTestContext context) {
        WindFieldTest.main(new String[0]);
        TestWorldSave save;
        try (var world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> {
            s.setName("Void Currents");
            s.setSeed("2612");
            s.setAllowCommands(true);
        }).create()) {
            save = world.getWorldSave();
            var server = world.getServer();
            hu.kovtamas.echoesofthevoid.Victory.unlock(context,server);
            server.runCommand("difficulty peaceful");
            server.runCommand("gamerule minecraft:keep_inventory true");
            server.runCommand("gamerule minecraft:fall_damage false");
            server.runCommand("gamemode spectator @a");
            server.runCommand(END + "tp @a 2065.5 132 -897.5 180 0");
            context.waitFor(c -> c.level != null && c.level.dimension() == Level.END && c.player != null, 1200);
            context.waitFor(c -> c.player.getX()>2000 && c.level.hasChunkAt(c.player.blockPosition()),600);
            world.getClientLevel().waitForChunksDownload();
            server.runCommand(END + "fill 2061 124 -901 2069 124 -893 echoes_of_the_void:nacre");
            server.runCommand(END + "fill 2065 124 -901 2065 124 -893 echoes_of_the_void:tide_pearl");
            server.runCommand(END + "spawnpoint @a 2065 125 -898 180 0");
            server.runCommand("item replace entity @a armor.head with echoes_of_the_void:echo_lens");
            launch(server);
            context.waitFor(c -> c.player.onGround() && !c.player.isSpectator());
            context.waitTicks(15);
            context.runOnClient(c -> c.options.hideGui = true);
            context.takeScreenshot("departure");

            depart(context);
            context.waitFor(c -> c.player.getZ() < -1110, 300);
            context.takeScreenshot("cruise");
            context.waitFor(c -> c.player.getZ() < -1560 || !c.player.isFallFlying(), 460);
            double straight = context.computeOnClient(c -> c.player.getY());
            if (wear(server) == 0) throw new AssertionError("Free glide should consume durability");
            System.out.println("Straight glide at z=-1560: " + straight);
            if (straight < 30 || straight >= 125 || !context.computeOnClient(c -> c.player.isFallFlying())) {
                throw new AssertionError("Straight glide balance");
            }

            server.runCommand("gamemode spectator @a");
            launch(server);
            context.waitFor(c -> c.player.onGround() && c.player.getZ() > -900 && !c.player.isFallFlying(), 200);
            context.waitTicks(10);
            depart(context);
            context.waitFor(c -> c.player.getZ() < -1110, 300);
            // Follow the core at our altitude using yaw alone, only in the test.
            int entryWear = wear(server);
            context.waitFor(c -> {
                var p = c.player;
                var t = WindField.thermal(6, -3, c.level.getGameTime());
                var v = p.getDeltaMovement();
                double x = p.getX() + 9*v.x - t.xAt(p.getY());
                double z = p.getZ() + 9*v.z - t.zAt(p.getY());
                double angle = Math.atan2(z, x) + 0.7;
                double dx = 24*Math.cos(angle) - x, dz = 24*Math.sin(angle) - z;
                p.setYRot((float)Math.toDegrees(Math.atan2(-dx, dz)));
                return p.getY() >= 200 || !p.isFallFlying();
            }, 900);
            context.runOnClient(c -> {
                if (!c.player.isFallFlying() || c.player.getY() < 200) throw new AssertionError("Lost flight before Y=200");
                System.out.println("Current trial high glide at " + c.player.position());
            });
            context.takeScreenshot("high_glide");
            if (wear(server) != entryWear) throw new AssertionError("Wings wore out in a thermal");
            traverse(context, server, 1);
            traverse(context, server, -1);
            context.runOnClient(c -> c.options.hideGui = false);
            server.runCommand("gamemode spectator @a");
            launch(server);
            server.runCommand("item replace entity @a armor.feet with echoes_of_the_void:drift_boots");
            server.runCommand("give @a minecraft:firework_rocket 16");
            context.waitFor(c -> c.player.onGround() && c.player.getZ() > -900 && !c.player.isFallFlying(), 200);
            context.waitTicks(10);
        }
        try (var restored = save.open()) {
            restored.getServer().runOnServer(s -> {
                var player = s.getPlayerList().getPlayers().getFirst();
                if (player.level().dimension() != Level.END || player.distanceToSqr(2065.5, 125, -897.5) > 2
                        || !player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)
                        || player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()
                        || player.getRespawnConfig() == null) throw new AssertionError("Trial save failed");
            });
        }
    }

    private static void depart(ClientGameTestContext context) {
        var input = context.getInput();
        input.holdKey(o -> o.keyUp);
        context.waitFor(c -> c.player.getY() < 124, 80);
        input.releaseKey(o -> o.keyUp);
        input.holdKeyFor(o -> o.keyJump, 2);
        context.waitFor(c -> c.player.isFallFlying(), 20);
    }

    private static void traverse(ClientGameTestContext context, TestServerContext server, int j) {
        var s = context.computeOnClient(c -> WindField.stream(j == 1 ? 11 : 7, j == 1 ? -4 : 6, c.level.getGameTime()));
        if (s == null || s.life().permanent() != (j == 1)) throw new AssertionError("Missing test stream");
        server.runCommand("gamemode spectator @a");
        server.runCommand(END + String.format(Locale.ROOT, "tp @a %.3f %.3f %.3f %.3f 0",
                s.xAt(50), s.y()+2, s.zAt(50), Math.toDegrees(s.heading(50))-90));
        context.waitFor(c -> c.player.isSpectator() && c.player.distanceToSqr(s.xAt(50), s.y()+2, s.zAt(50)) < 1);
        context.waitTicks(15);
        context.takeScreenshot(j == 1 ? "permanent" : "temporary");
        server.runCommand("gamemode survival @a");
        context.waitFor(c -> !c.player.isSpectator() && c.player.getDeltaMovement().y < -0.15);
        context.getInput().holdKeyFor(o -> o.keyJump, 2);
        context.waitFor(c -> c.player.isFallFlying(), 30);
        int entryWear = wear(server);
        double[] cruisingHeight = {Double.NaN};
        context.waitFor(c -> {
            var p = c.player;
            var v = p.getDeltaMovement();
            double d = s.along(p.getX(), p.getZ());
            double dx = s.xAt(d+38) - p.getX() - 9*v.x, dz = s.zAt(d+38) - p.getZ() - 9*v.z;
            p.setYRot((float)Math.toDegrees(Math.atan2(-dx, dz)));
            if (p.tickCount % 60 == 0) System.out.println("Stream " + j + " along " + d + " y=" + p.getY()
                    + " speed=" + v.horizontalDistance());
            if (d > 180 && Double.isNaN(cruisingHeight[0])) cruisingHeight[0] = p.getY();
            if (Math.abs(cruisingHeight[0] - p.getY()) > 0.05) throw new AssertionError("Stream lost altitude");
            if (!p.isFallFlying() || (d > 180 && (Math.abs(p.getY() - s.y()) > 6 || v.horizontalDistance() < 2.05))) {
                throw new AssertionError("Lost stream at " + d + " pos " + p.position() + " speed " + v);
            }
            return d >= s.length() - 95;
        }, 1100);
        if (wear(server) != entryWear) throw new AssertionError("Elytra wore in stream " + j
                + " from " + entryWear + " to " + wear(server));
        context.takeScreenshot(j == 1 ? "permanent_exit" : "temporary_exit");
        double before = context.computeOnClient(c -> c.player.getY());
        context.getInput().holdKeyFor(o -> o.keyShift, 20);
        if (context.computeOnClient(c -> c.player.getY()) >= before - 1) {
            throw new AssertionError("Crouching did not release stream support");
        }
    }

    private static int wear(TestServerContext server) {
        return server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst()
                .getItemBySlot(EquipmentSlot.CHEST).getDamageValue());
    }

    private static void launch(TestServerContext server) {
        server.runCommand(END + "tp @a 2065.5 125 -897.5 180 0");
        server.runCommand("item replace entity @a armor.chest with minecraft:elytra");
        server.runCommand("gamemode survival @a");
    }
}
