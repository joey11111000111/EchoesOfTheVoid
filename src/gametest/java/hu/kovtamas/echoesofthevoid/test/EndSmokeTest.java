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
            server.runCommand("execute in minecraft:overworld run tp @a 0 120 0");
            context.waitFor(client -> client.level != null && client.level.dimension() == Level.OVERWORLD, 1200);
        }
    }
}
