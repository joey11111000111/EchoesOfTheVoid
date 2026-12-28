package hu.kovtamas.echoesofthevoid;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class PlacementTrial {
    private static final BlockPos TARGET = new BlockPos(8, 170, 10);

    public static void run(ClientGameTestContext c) {
        try (var world = c.worldBuilder().create()) {
            var server = world.getServer();
            server.runCommand("gamemode spectator @a");
            server.runCommand("execute in minecraft:the_end run tp @a 8.5 170 8.5 0 45");
            c.waitFor(mc -> mc.level != null && mc.level.dimension() == Level.END
                    && mc.level.hasChunkAt(TARGET) && mc.player != null, 600);
            server.runCommand("execute in minecraft:the_end run fill 7 169 7 9 169 11 minecraft:end_stone");
            for (String mode : new String[]{"survival", "creative"}) {
                server.runCommand("execute in minecraft:the_end run setblock 8 170 10 minecraft:air");
                server.runCommand("gamemode " + mode + " @a");
                server.runCommand("item replace entity @a weapon.mainhand with minecraft:crafting_table 2");
                c.waitFor(mc -> mc.screen == null && mc.player.getMainHandItem().is(Items.CRAFTING_TABLE)
                        && mc.level.isEmptyBlock(TARGET) && mc.hitResult instanceof BlockHitResult hit
                        && hit.getBlockPos().equals(TARGET.below()) && hit.getDirection() == Direction.UP, 200);
                c.waitTicks(5);
                server.runOnServer(s -> {
                    var p = s.getPlayerList().getPlayers().getFirst();
                    var field = new DuelField(TARGET);
                    field.open(p.level());
                    try {
                        var hit = new BlockHitResult(Vec3.atBottomCenterOf(TARGET), Direction.UP, TARGET.below(), false);
                        var use = new UseOnContext(p, InteractionHand.MAIN_HAND, hit);
                        if (p.getMainHandItem().useOn(use) != InteractionResult.FAIL || !p.level().isEmptyBlock(TARGET))
                            throw new AssertionError("Placement allowed in active arena");
                    } finally {
                        field.close(p.level());
                    }
                });
                c.getInput().holdKeyFor(o -> o.keyUse, 2);
                c.waitFor(mc -> mc.level.getBlockState(TARGET).is(Blocks.CRAFTING_TABLE), 60);
                c.waitTicks(4);
                server.runOnServer(s -> {
                    var p = s.getPlayerList().getPlayers().getFirst();
                    if (!p.level().getBlockState(TARGET).is(Blocks.CRAFTING_TABLE)
                            || p.getMainHandItem().getCount() != (mode.equals("creative") ? 2 : 1))
                        throw new AssertionError("Placement failed in " + mode);
                });
            }
        }
    }
}
