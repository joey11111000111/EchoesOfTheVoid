package hu.kovtamas.echoesofthevoid.test;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

final class CurrentTrial {
    private static final String END = "execute in minecraft:the_end run ";

    static void run(ClientGameTestContext context) {
        TestWorldSave save;
        try (var world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> {
            s.setName("Void Currents");
            s.setSeed("2612");
            s.setAllowCommands(true);
        }).create()) {
            save = world.getWorldSave();
            var server = world.getServer();
            server.runCommand("difficulty peaceful");
            server.runCommand("gamerule minecraft:keep_inventory true");
            server.runCommand("gamerule minecraft:fall_damage false");
            server.runCommand("gamemode spectator @a");
            server.runCommand(END + "tp @a 576.5 112 493.5 180 0");
            context.waitFor(c -> c.level != null && c.level.dimension() == Level.END && c.player != null, 1200);
            world.getClientLevel().waitForChunksDownload();
            server.runCommand(END + "fill 572 105 490 580 105 498 echoes_of_the_void:nacre");
            server.runCommand(END + "fill 576 105 490 576 105 498 echoes_of_the_void:tide_pearl");
            server.runCommand(END + "spawnpoint @a 576 106 493 180 0");
            server.runCommand("item replace entity @a armor.head with echoes_of_the_void:echo_lens");
            launch(server);
            context.waitFor(c -> c.player.onGround() && !c.player.isSpectator());
            context.waitTicks(15);
            context.runOnClient(c -> c.options.hideGui = true);
            context.takeScreenshot("departure");
            var input = context.getInput();
            input.holdKey(o -> o.keyUp);
            context.waitFor(c -> c.player.getY() < 105, 80);
            input.releaseKey(o -> o.keyUp);
            input.holdKeyFor(o -> o.keyJump, 2);
            context.waitFor(c -> c.player.isFallFlying(), 20);
            for (int z : new int[]{446, 315, 195, 75, -70, -180}) {
                context.waitFor(c -> c.player.getZ() < z || !c.player.isFallFlying(), 240);
                context.runOnClient(c -> {
                    var p = c.player;
                    System.out.println("Current trial " + z + " at " + p.position() + " speed " + p.getDeltaMovement());
                    if (!p.isFallFlying() || p.getY() < 70) throw new AssertionError("Lost flight at " + z);
                });
                if (z == 315) context.takeScreenshot("cruise");
            }
            if (context.computeOnClient(c -> c.player.getY()) > 108) throw new AssertionError("Excessive straight flight lift");
            context.waitFor(c -> c.player.getZ() < -332, 200);
            // Bank around the fourth column using only yaw. The camera in normal play is never steered.
            context.waitFor(c -> {
                var p = c.player;
                var v = p.getDeltaMovement();
                double angle = Math.atan2(p.getZ() + 332 + 9*v.z, p.getX() - 596 + 9*v.x) + 0.7;
                double dx = 596 + 22*Math.cos(angle) - p.getX() - 9*v.x;
                double dz = -332 + 22*Math.sin(angle) - p.getZ() - 9*v.z;
                p.setYRot((float)Math.toDegrees(Math.atan2(-dx, dz)));
                if (p.tickCount % 100 == 0) System.out.println("Current trial turn at " + p.position());
                return p.getY() >= 200 || !p.isFallFlying();
            }, 900);
            context.runOnClient(c -> {
                if (!c.player.isFallFlying() || c.player.getY() < 200) throw new AssertionError("Lost flight before Y=200");
                System.out.println("Current trial high glide at " + c.player.position());
            });
            context.takeScreenshot("high_glide");
            context.runOnClient(c -> c.options.hideGui = false);
            server.runCommand("gamemode spectator @a");
            launch(server);
            server.runCommand("item replace entity @a armor.feet with echoes_of_the_void:drift_boots");
            server.runCommand("give @a minecraft:firework_rocket 16");
            context.waitFor(c -> c.player.onGround() && c.player.getZ() > 490 && !c.player.isFallFlying(), 200);
            context.waitTicks(10);
        }
        try (var restored = save.open()) {
            restored.getServer().runOnServer(s -> {
                var player = s.getPlayerList().getPlayers().getFirst();
                if (player.level().dimension() != Level.END || player.distanceToSqr(576.5, 106, 493.5) > 2
                        || !player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)
                        || player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()
                        || player.getRespawnConfig() == null) throw new AssertionError("Trial save failed");
            });
        }
    }

    private static void launch(TestServerContext server) {
        server.runCommand(END + "tp @a 576.5 106 493.5 180 0");
        server.runCommand("item replace entity @a armor.chest with minecraft:elytra");
        server.runCommand("gamemode survival @a");
    }
}
