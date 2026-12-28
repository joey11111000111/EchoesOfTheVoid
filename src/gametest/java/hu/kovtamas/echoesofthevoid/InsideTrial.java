package hu.kovtamas.echoesofthevoid;

import hu.kovtamas.echoesofthevoid.test.DragonTrial;
import java.nio.file.Path;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

final class InsideTrial {
    // A long corridor at the far end of the same stronghold as the surface camp.
    private static final BlockPos START = new BlockPos(-1628, -36, -366);

    private static void equip(ServerPlayer p) {
        var inv = p.getInventory();
        inv.clearContent();
        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(GardenContent.LENS));
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
        p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
        p.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
        p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        inv.setItem(0, new ItemStack(Items.DIAMOND_SWORD));
        inv.setItem(1, new ItemStack(Items.DIAMOND_PICKAXE));
        inv.setItem(2, new ItemStack(Items.DIAMOND_SHOVEL));
        inv.setItem(3, new ItemStack(Items.TORCH,64));
        inv.setItem(4, new ItemStack(Items.COBBLESTONE,64));
        inv.setItem(5, new ItemStack(Items.LADDER,64));
        inv.setItem(6, new ItemStack(Items.WATER_BUCKET));
        inv.setItem(7, new ItemStack(Items.GOLDEN_CARROT,64));
        inv.setItem(8, new ItemStack(Items.ENDER_EYE,64));
        var spare = new ItemStack(GardenContent.LENS);
        spare.enchant(p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(LensVision.NIGHT_VISION),1);
        inv.setItem(9, spare);
        inv.setItem(10, new ItemStack(Items.DIAMOND_AXE));
        inv.setItem(11, new ItemStack(Items.BOW));
        inv.setItem(12, new ItemStack(Items.ARROW,64));
        inv.setItem(13, new ItemStack(Items.ENDER_PEARL,16));
        inv.setItem(14, new ItemStack(Items.DIAMOND_HELMET));
        inv.setSelectedSlot(1);
    }

    static void run(ClientGameTestContext c) {
        TestWorldSave save;
        try (var world = c.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> {
            s.setName("Inside Stronghold");
            s.setSeed("2612");
            s.setAllowCommands(true);
        }).create()) {
            save = world.getWorldSave();
            var server = world.getServer();
            server.runCommand("difficulty peaceful");
            server.runCommand("gamemode survival @a");
            server.runCommand("gamerule minecraft:keep_inventory true");
            server.runCommand("gamerule minecraft:fall_damage false");
            server.runOnServer(s -> {
                var level = s.overworld();
                var player = level.players().getFirst();
                level.getChunkAt(START);
                if (!level.isEmptyBlock(START) || !level.isEmptyBlock(START.above()) || level.isEmptyBlock(START.below()))
                    throw new AssertionError("Unsafe corridor");
                // Leave a pool of warm light at the entrance for the plain lens.
                level.setBlockAndUpdate(START.offset(-1,0,-1), Blocks.TORCH.defaultBlockState());
                equip(player);
                player.connection.teleport(START.getX()+.5, START.getY(), START.getZ()+.5, -9, 15);
            });
            server.runCommand("execute as @a at @s run spawnpoint @s ~ ~ ~ -9");
            c.waitFor(m -> m.player.onGround() && m.player.blockPosition().equals(START)
                    && m.player.getItemBySlot(EquipmentSlot.HEAD).is(GardenContent.LENS), 600);
            c.waitTicks(10);
        }
        DragonTrial.snapshot(save.getSaveDirectory(), Path.of("template"));
        try (var copy = save.open()) {
            c.runOnClient(m -> {
                m.options.renderDistance().set(12);
                m.options.broadcastOptions();
            });
            c.waitFor(m -> m.player != null && m.player.blockPosition().equals(START)
                    && PortalGuide.signal.inside() && m.player.onGround(), 600);
            c.waitTicks(60);
            c.waitFor(m -> PortalGuide.current != null && PortalGuide.current.path.result() != null
                    && PortalGuide.current.path.result().size() > 100, 300);
            c.runOnClient(m -> {
                var route = PortalGuide.current.path.result();
                var center = PortalGuide.signal.portal().orElseThrow();
                System.out.println("Inside route " + route.size() + " points, " +
                        route.stream().filter(PortalPath.Step::dashed).count() + " breaches, distance " +
                        Math.sqrt(START.distSqr(center)));
                if (START.distSqr(center) < 80*80 || LensVision.active(m.player)
                        || !m.player.getInventory().getItem(9).isEnchanted()
                        || m.player.getInventory().getItem(8).getCount() != 64
                        || !m.player.getOffhandItem().is(Items.SHIELD)) throw new AssertionError("Inside loadout");
            });
            c.takeScreenshot("inside");
            var server = copy.getServer();
            server.runOnServer(s -> {
                var p = s.overworld().players().getFirst();
                p.setItemSlot(EquipmentSlot.HEAD, p.getInventory().getItem(9).copy());
                p.connection.teleport(-1564.5,-20,-298.5,-90,18);
            });
            c.waitFor(m -> LensVision.active(m.player) && PortalGuide.current != null
                    && PortalGuide.current.origin.getX() == -1565 && PortalGuide.current.path.result() != null, 200);
            c.runOnClient(m -> m.options.hideGui = true);
            c.waitTicks(10);
            c.takeScreenshot("stairs");
            // Outside the structure, verify both sides of the spherical range limit.
            var portal = c.computeOnClient(m -> PortalGuide.signal.portal().orElseThrow());
            server.runCommand("gamemode spectator @a");
            for (int height : new int[]{97, 95}) {
                server.runOnServer(s -> s.overworld().players().getFirst().connection.teleport(
                        portal.getX()+.5,portal.getY()+.5+height,portal.getZ()+.5,0,65));
                c.waitFor(m -> PortalGuide.signal.portal().isPresent() == (height < 96)
                        && !PortalGuide.signal.inside(), 120);
            }
            server.runCommand("execute as @a at @s run tp @s ~-12 ~-20 ~-44 -15 59");
            c.waitTicks(10);
            c.takeScreenshot("bearing");
        }
    }
}
