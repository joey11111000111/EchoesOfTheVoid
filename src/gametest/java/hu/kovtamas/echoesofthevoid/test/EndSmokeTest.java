package hu.kovtamas.echoesofthevoid.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public final class EndSmokeTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (var world = context.worldBuilder()
                .setUseConsistentSettings(false)
                .adjustSettings(settings -> {
                    settings.setName("Echoes - End smoke test");
                    settings.setSeed("2612");
                    settings.setAllowCommands(true);
                }).create()) {
            var server = world.getServer();
            server.runCommand("gamemode spectator @a");
            server.runCommand("execute in minecraft:the_end run tp @a 0 90 0");
            context.waitFor(client -> client.level != null && client.level.dimension() == Level.END
                    && client.player != null && client.player.isSpectator(), 1200);
            var island = new BlockPos(8, 50, 8);
            context.waitFor(client -> client.level != null
                    && client.level.getBlockState(island).is(Blocks.END_STONE), 1200);
            server.runCommand("execute in minecraft:the_end run fill 6 103 6 10 103 10 minecraft:end_stone");
            server.runCommand("execute in minecraft:the_end run tp @a 8.5 104 8.5");
            server.runCommand("item replace entity @a armor.feet with echoes_of_the_void:drift_boots");
            server.runCommand("gamemode survival @a");
            context.waitFor(c -> c.player.onGround() && c.player.getY() == 104 && !c.player.isSpectator());
            context.waitTicks(6);
            var input = context.getInput();
            input.holdKeyFor(o -> o.keyJump, 2);
            context.waitTicks(3);
            input.holdKeyFor(o -> o.keyJump, 2);
            context.waitFor(c -> c.player.getY() > 106, 20);
            context.waitFor(c -> c.player.onGround(), 60);
            server.runCommand("execute in minecraft:the_end run setblock 8 103 8 echoes_of_the_void:wind_bloom");
            context.waitFor(c -> c.player.getY() > 116, 100);
            input.holdKey(o -> o.keyShift);
            context.waitFor(c -> c.player.onGround() && c.player.getY() == 104, 150);
            input.releaseKey(o -> o.keyShift);
            server.runCommand("gamemode spectator @a");
            server.runCommand("execute in minecraft:the_end run fill 6 103 6 10 103 10 minecraft:air");
            server.runCommand("execute in minecraft:overworld run tp @a 0 120 0");
            context.waitFor(client -> client.level != null && client.level.dimension() == Level.OVERWORLD, 1200);
        }
    }
}
