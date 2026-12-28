package hu.kovtamas.echoesofthevoid;

import hu.kovtamas.echoesofthevoid.test.DragonTrial;
import java.nio.file.Path;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.structures.StrongholdPieces;

public final class StrongholdTrial {
    private record Camp(BlockPos feet, BlockPos portal, BlockPos corridor) {
        BlockPos chest() { return feet.offset(1,0,2); }
        BlockPos bench() { return feet.offset(-1,0,2); }
    }

    private static Camp prepare(MinecraftServer server) {
        var world = server.overworld();
        var located = world.findNearestMapStructure(StructureTags.EYE_OF_ENDER_LOCATED, BlockPos.ZERO, 100, false);
        if (located == null) throw new AssertionError("No stronghold");
        var structure = world.registryAccess().lookupOrThrow(Registries.STRUCTURE)
                .getOrThrow(BuiltinStructures.STRONGHOLD).value();
        var start = world.getChunkAt(located).getStartForStructure(structure);
        var site = StrongholdSignal.site(start);
        var portal = site.center();
        int frames = 0;
        for (var p : BlockPos.betweenClosed(portal.offset(-2,0,-2), portal.offset(2,0,2)))
            if (world.getBlockState(p).is(Blocks.END_PORTAL_FRAME)) frames++;
        if (frames != 12) throw new AssertionError("Wrong portal centre " + portal + ", frames " + frames);
        BlockPos corridor = null;
        for (var piece : start.getPieces()) {
            if (!(piece instanceof StrongholdPieces.Straight)) continue;
            var p = piece.getBoundingBox().getCenter().below();
            if (p.distSqr(portal) < 20*20 || !world.getBlockState(p).isAir()
                    || !world.getBlockState(p.above()).isAir() || world.getBlockState(p.below()).isAir()) continue;
            corridor = p;
            break;
        }
        if (corridor == null) throw new AssertionError("No usable corridor");
        // Small landing with open space for the first look, without altering the stronghold.
        int x = portal.getX() - 12, z = portal.getZ() - 44;
        // The camp can be outside the chunks loaded by the portal frame check.
        int y = world.getChunk(x >> 4, z >> 4).getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + 1;
        if (y <= world.getMinY() + 1) throw new AssertionError("Missing surface");
        var feet = new BlockPos(x,y,z);
        var camp = new Camp(feet,portal,corridor);
        if (site.near(feet.getBottomCenter(), feet) != StrongholdSignal.NONE)
            throw new AssertionError("Camp already reveals the portal");
        for (var p : BlockPos.betweenClosed(feet.offset(-2,-1,-1), feet.offset(2,3,3))) {
            var block = p.getY() == y-1 ? Blocks.SPRUCE_PLANKS : Blocks.AIR;
            world.setBlockAndUpdate(p.immutable(), block.defaultBlockState());
        }
        world.setBlockAndUpdate(camp.chest(), Blocks.CHEST.defaultBlockState());
        world.setBlockAndUpdate(camp.bench(), Blocks.CRAFTING_TABLE.defaultBlockState());
        var chest = (ChestBlockEntity)world.getBlockEntity(camp.chest());
        chest.setItem(3, new ItemStack(Items.LEATHER,3));
        chest.setItem(4, new ItemStack(Items.SPYGLASS));
        for (int i = 0; i < 4; i++) chest.setItem(12+i, new ItemStack(Items.ENDER_EYE,16));
        chest.setChanged();
        var player = world.players().getFirst();
        player.getInventory().clearContent();
        player.getInventory().setItem(1, new ItemStack(Items.DIAMOND_PICKAXE));
        player.getInventory().setItem(2, new ItemStack(Items.DIAMOND_SHOVEL));
        player.getInventory().setItem(3, new ItemStack(Items.TORCH,64));
        player.getInventory().setItem(4, new ItemStack(Items.COBBLESTONE,64));
        player.getInventory().setItem(5, new ItemStack(Items.LADDER,64));
        player.connection.teleport(x+.5,y,z+.5,0,19);
        System.out.println("Stronghold trial " + camp + " vanilla locator " + located);
        return camp;
    }

    public static void run(ClientGameTestContext c) {
        if (Boolean.getBoolean("echoes.inside")) {
            InsideTrial.run(c);
            return;
        }
        TestWorldSave save;
        Camp camp;
        try (var world = c.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> {
            s.setName("Stronghold");
            s.setSeed("2612");
            s.setAllowCommands(true);
        }).create()) {
            save = world.getWorldSave();
            var server = world.getServer();
            server.runCommand("difficulty peaceful");
            server.runCommand("gamemode survival @a");
            server.runCommand("gamerule minecraft:keep_inventory true");
            server.runCommand("gamerule minecraft:fall_damage false");
            server.runCommand("time set day");
            camp = server.computeOnServer(StrongholdTrial::prepare);
            server.runCommand("execute as @a at @s run spawnpoint @s ~ ~ ~ 0");
            c.waitFor(m -> m.player.onGround() && m.player.blockPosition().equals(camp.feet())
                    && m.level.getBlockState(camp.bench()).is(Blocks.CRAFTING_TABLE), 600);
            c.waitTicks(15);
        }
        // Only the untouched camp is promoted to the replayable template.
        DragonTrial.snapshot(save.getSaveDirectory(), Path.of("template"));
        try (var restored = save.open()) {
            var server = restored.getServer();
            c.waitFor(m -> m.player != null && m.player.onGround() && m.player.blockPosition().equals(camp.feet())
                    && m.level.getBlockState(camp.chest()).is(Blocks.CHEST), 600);
            c.waitTicks(20);
            c.takeScreenshot("camp");
            var recipe = ResourceKey.create(Registries.RECIPE, GardenContent.id("echo_lens"));
            server.runOnServer(s -> {
                var player = s.overworld().players().getFirst();
                if (player.getRecipeBook().contains(recipe)) throw new AssertionError("Recipe already known");
                var chest = (ChestBlockEntity)s.overworld().getBlockEntity(camp.chest());
                if (chest.getItem(3).getCount() != 3 || !chest.getItem(4).is(Items.SPYGLASS))
                    throw new AssertionError("Missing supplies");
                var eyes = chest.removeItem(12, 16);
                if (!eyes.is(Items.ENDER_EYE) || eyes.getCount() != 16) throw new AssertionError("Missing eyes");
                player.addItem(eyes);
            });
            c.waitTicks(10);
            server.runOnServer(s -> {
                if (!s.overworld().players().getFirst().getRecipeBook().contains(recipe))
                    throw new AssertionError("Eye did not unlock recipe");
            });
            server.runCommand("item replace entity @a armor.head with echoes_of_the_void:echo_lens");
            c.waitTicks(12);
            if (c.computeOnClient(m -> PortalGuide.signal.portal().isPresent()))
                throw new AssertionError("Signal too early at surface");
            server.runCommand("gamemode spectator @a");
            server.runCommand("execute as @a at @s run tp @s ~ ~-20 ~ -15 59");
            c.waitFor(m -> PortalGuide.signal.portal().filter(camp.portal()::equals).isPresent()
                    && !PortalGuide.signal.inside(), 200);
            c.waitTicks(10);
            c.takeScreenshot("bearing");
            c.runOnClient(m -> m.options.hideGui = true);
            var p = camp.corridor();
            server.runOnServer(s -> s.overworld().players().getFirst().connection.teleport(
                    p.getX()+.5,p.getY(),p.getZ()+.5,0,15));
            server.runCommand("gamemode survival @a");
            c.waitTicks(24);
            c.waitFor(m -> PortalGuide.current != null && PortalGuide.current.path.result() != null, 300);
            var first = c.computeOnClient(m -> PortalGuide.current);
            var path = first.path.result();
            System.out.println("Stronghold path " + path.size() + " steps, "
                    + path.stream().filter(PortalPath.Step::dashed).count() + " breached");
            if (path.size() < 5 || path.stream().anyMatch(PortalPath.Step::dashed))
                throw new AssertionError("Expected walkable corridor route " + path);
            var next = path.get(1).pos();
            float yaw = (float)Math.toDegrees(Math.atan2(p.getX()-next.getX(),next.getZ()-p.getZ()));
            server.runOnServer(s -> s.overworld().players().getFirst().connection.teleport(
                    p.getX()+.5,p.getY(),p.getZ()+.5,yaw,18));
            c.waitTicks(10);
            c.takeScreenshot("corridor");
            var wall = path.get(3).pos();
            var before = c.computeOnClient(m -> PortalGuide.current);
            server.runOnServer(s -> {
                s.overworld().setBlockAndUpdate(wall, Blocks.STONE.defaultBlockState());
                s.overworld().setBlockAndUpdate(wall.above(), Blocks.STONE.defaultBlockState());
            });
            c.waitFor(m -> m.level.getBlockState(wall).is(Blocks.STONE)
                    && PortalGuide.current != null && PortalGuide.current != before
                    && PortalGuide.current.path.result() != null, 200);
            var detour = c.computeOnClient(m -> PortalGuide.current);
            if (detour.path.result().isEmpty() || detour.path.result().stream().anyMatch(step -> step.pos().equals(wall)))
                throw new AssertionError("Route still goes through new wall");
            c.takeScreenshot("detour");
            server.runOnServer(s -> {
                s.overworld().removeBlock(wall.above(), false);
                s.overworld().removeBlock(wall, false);
            });
            c.waitFor(m -> m.level.getBlockState(wall).isAir() && PortalGuide.current != null
                    && PortalGuide.current != detour && path.equals(PortalGuide.current.path.result()), 200);
            server.runCommand("item replace entity @a armor.head with minecraft:air");
            c.waitFor(m -> PortalGuide.current == null && PortalGuide.signal.portal().isEmpty(), 100);
        }
    }
}
