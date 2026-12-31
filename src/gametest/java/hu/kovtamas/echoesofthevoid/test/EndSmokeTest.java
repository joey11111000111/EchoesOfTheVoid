package hu.kovtamas.echoesofthevoid.test;

import java.util.concurrent.atomic.AtomicReference;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gamerules.GameRules;

public final class EndSmokeTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        if (Boolean.getBoolean("echoes.anchor")) {
            hu.kovtamas.echoesofthevoid.AnchorTrial.run(context);
            return;
        }
        if (Boolean.getBoolean("echoes.stronghold")) {
            hu.kovtamas.echoesofthevoid.StrongholdTrial.run(context);
            return;
        }
        if (Boolean.getBoolean("echoes.placement")) {
            hu.kovtamas.echoesofthevoid.PlacementTrial.run(context);
            return;
        }
        if (Boolean.getBoolean("echoes.lens")) {
            hu.kovtamas.echoesofthevoid.LensTrial.run(context);
            return;
        }
        if (System.getProperty("echoes.migration")!=null) {
            MigrationTrial.run(context);
            return;
        }
        if (Boolean.getBoolean("echoes.widow")) {
            hu.kovtamas.echoesofthevoid.WidowTrial.run(context);
            return;
        }
        if (Boolean.getBoolean("echoes.harbours")) {
            hu.kovtamas.echoesofthevoid.HarbourTrial.run(context);
            return;
        }
        if (Boolean.getBoolean("echoes.shipwright")) {
            hu.kovtamas.echoesofthevoid.ShipwrightTrial.run(context);
            return;
        }
        if (Boolean.getBoolean("echoes.rematch")) {
            DragonTrial.rematch(context);
            return;
        }
        if (Boolean.getBoolean("echoes.spiritTrial")) {
            hu.kovtamas.echoesofthevoid.SpiritTrial.run(context);
            return;
        }
        if (Boolean.getBoolean("echoes.dragonTrial")) {
            DragonTrial.run(context);
            return;
        }
        if (Boolean.getBoolean("echoes.whaleTrial")) {
            hu.kovtamas.echoesofthevoid.WhaleTrial.run(context);
            return;
        }
        if (Boolean.getBoolean("echoes.crystalTrial")) {
            hu.kovtamas.echoesofthevoid.CrystalTrial.run(context);
            return;
        }
        if (Boolean.getBoolean("echoes.peakTrial")) {
            PeakTrial.run(context);
            return;
        }
        if (Boolean.getBoolean("echoes.eternalTrial")) {
            EternalTrial.run(context);
            return;
        }
        if (Boolean.getBoolean("echoes.spireShape")) {
            SpireTrial.shape(context);
            return;
        }
        if (Boolean.getBoolean("echoes.spireTrial")) {
            SpireTrial.run(context);
            return;
        }
        if (Boolean.getBoolean("echoes.currentTrial")) {
            CurrentTrial.run(context);
            return;
        }
        TestWorldSave save;
        try (var world = context.worldBuilder()
                .setUseConsistentSettings(false)
                .adjustSettings(settings -> {
                    settings.setName("Whispering Gardens");
                    settings.setSeed("2612");
                    settings.setAllowCommands(true);
                }).create()) {
            save = world.getWorldSave();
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
            if (context.computeOnClient(c -> c.player.getY()) > 105.5) {
                throw new AssertionError("An ordinary jump consumed the air step");
            }
            input.holdKeyFor(o -> o.keyJump, 2);
            context.waitFor(c -> c.player.getY() > 106, 20);
            context.waitFor(c -> c.player.onGround(), 60);
            server.runCommand("item replace entity @a armor.chest with minecraft:elytra");
            context.waitFor(c -> c.player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA));
            context.waitTicks(4);
            input.holdKeyFor(o -> o.keyJump, 2);
            context.waitTicks(2);
            context.waitTicks(1);
            input.holdKeyFor(o -> o.keyJump, 2);
            context.waitFor(c -> c.player.getY() > 106 && !c.player.isFallFlying(), 20);
            context.waitFor(c -> c.player.getDeltaMovement().y < -0.05, 20);
            input.holdKeyFor(o -> o.keyJump, 2);
            context.waitTicks(2);
            if (context.computeOnClient(c -> c.player.isFallFlying() || c.player.getDeltaMovement().y > 0)) {
                throw new AssertionError("Spent step deployed wings or granted a third jump");
            }
            context.waitFor(c -> c.player.onGround(), 60);
            // The player can hold crouch and open the wings during that same jump.
            context.waitTicks(5);
            input.holdKeyFor(o -> o.keyJump, 2);
            context.waitTicks(3);
            input.holdKeyFor(o -> o.keyJump, 2);
            context.waitFor(c -> c.player.getY() > 106 && !c.player.isFallFlying(), 20);
            input.holdKey(o -> o.keyShift);
            context.waitFor(c -> c.player.getDeltaMovement().y < -0.05, 20);
            input.holdKeyFor(o -> o.keyJump, 2);
            input.releaseKey(o -> o.keyShift);
            context.waitFor(c -> c.player.isFallFlying(), 12);
            server.runCommand("execute in minecraft:the_end run tp @a 8.5 104 8.5");
            context.waitFor(c -> c.player.onGround() && !c.player.isFallFlying());
            server.runCommand("execute in minecraft:the_end run setblock 8 104 8 echoes_of_the_void:star_reed");
            context.waitFor(c -> c.level.getBlockState(new BlockPos(8, 104, 8))
                    .getValueOrElse(BlockStateProperties.LIT, false), 60);
            server.runCommand("execute in minecraft:the_end run setblock 8 104 8 minecraft:air");
            var sound = new AtomicReference<SoundInstance>();
            SoundEventListener listener = (instance, event, range) -> {
                if (instance.getIdentifier().equals(Identifier.parse("echoes_of_the_void:wind_bloom.rise"))) {
                    sound.set(instance);
                }
            };
            context.runOnClient(c -> c.getSoundManager().addListener(listener));
            server.runCommand("execute in minecraft:the_end run setblock 8 103 8 echoes_of_the_void:wind_bloom");
            var sample = server.computeOnServer(s -> {
                var end = s.getLevel(Level.END);
                var drop = new ItemEntity(end, 8.5, 104.2, 8.5, new ItemStack(Items.END_STONE), 0, 0, 0);
                drop.setNeverPickUp();
                end.addFreshEntity(drop);
                return drop;
            });
            context.waitFor(c -> c.player.getY() > 116, 100);
            context.runOnClient(c -> {
                c.getSoundManager().removeListener(listener);
                if (!c.getSoundManager().getAvailableSoundDevices().isEmpty()
                        && (sound.get() == null || sound.get().getY() < 113
                        || sound.get().getAttenuation() != SoundInstance.Attenuation.LINEAR)) {
                    throw new AssertionError("Missing or misplaced positional wind sound");
                }
            });
            server.runOnServer(s -> {
                if (sample.getY() < 107) throw new AssertionError("Dropped item did not rise");
                sample.discard();
            });
            input.holdKey(o -> o.keyShift);
            context.waitFor(c -> c.player.onGround() && c.player.getY() == 104, 150);
            input.releaseKey(o -> o.keyShift);
            server.runCommand("gamemode spectator @a");
            server.runCommand("execute in minecraft:the_end run fill 6 103 6 10 103 10 minecraft:air");
            context.waitFor(c -> sound.get() == null || !c.getSoundManager().isActive(sound.get()), 40);
            // Without boots the ordinary jump button still opens an elytra.
            server.runCommand("item replace entity @a armor.feet with air");
            server.runCommand("execute in minecraft:the_end run tp @a 8.5 130 8.5 0 0");
            server.runCommand("gamemode survival @a");
            context.waitFor(c -> c.player.getY() > 120 && c.player.getDeltaMovement().y < -0.15);
            input.holdKeyFor(o -> o.keyJump, 2);
            context.waitFor(c -> c.player.isFallFlying(), 35);
            server.runCommand("item replace entity @a armor.feet with echoes_of_the_void:drift_boots");
            server.runCommand("gamemode spectator @a");
            server.runCommand("item replace entity @a armor.chest with minecraft:air");
            server.runCommand("execute in minecraft:overworld run tp @a 0 120 0");
            context.waitFor(c -> c.level != null && c.level.dimension() == Level.OVERWORLD, 1200);

            // A real, naturally generated patch on seed 2612. No /place or biome edits.
            server.runCommand("execute in minecraft:the_end run tp @a 1928.5 74 351.5 180 9");
            var vent = new BlockPos(1928, 62, 344);
            var wind = BuiltInRegistries.BLOCK.getValue(Identifier.parse("echoes_of_the_void:wind_bloom"));
            context.waitFor(c -> c.level != null && c.level.dimension() == Level.END
                    && c.level.getBlockState(vent).is(wind), 1200);
            server.runOnServer(s -> {
                var end = s.getLevel(Level.END);
                if (!end.getBiome(vent).is(Identifier.parse("echoes_of_the_void:whispering_gardens"))
                        || end.getBlockEntity(vent) == null) throw new AssertionError("Natural wind bloom missing");
            });
            server.runCommand("difficulty peaceful");
            server.runCommand("gamerule minecraft:keep_inventory true");
            server.runCommand("gamerule minecraft:fall_damage false");
            server.runCommand("gamemode survival @a");
            context.waitFor(c -> c.player.onGround() && !c.player.isSpectator(), 200);
            server.runCommand("execute as @a at @s run spawnpoint @s ~ ~ ~ 180 9");
            server.runCommand("give @a minecraft:end_stone 48");
            server.runCommand("give @a minecraft:elytra");
            server.runCommand("give @a minecraft:firework_rocket 32");
            server.runCommand("give @a minecraft:iron_pickaxe");
            server.runCommand("give @a echoes_of_the_void:nacre 64");
            server.runCommand("give @a echoes_of_the_void:tide_pearl 32");
            server.runCommand("give @a minecraft:ender_pearl 16");
            server.runCommand("give @a minecraft:crafting_table");
            server.runCommand("give @a minecraft:leather 2");
            context.waitTicks(15);
            context.runOnClient(c -> c.options.hideGui = true);
            world.getClientLevel().waitForChunksRender();
            context.takeScreenshot("arrival");
            context.runOnClient(c -> c.options.hideGui = false);
        }
        try (var restored = save.open()) {
            restored.getServer().runOnServer(server -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                var point = player.getRespawnConfig();
                var rules = player.level().getGameRules();
                if (player.level().dimension() != Level.END || player.isSpectator()
                        || !player.getItemBySlot(EquipmentSlot.FEET).is(BuiltInRegistries.ITEM.getValue(
                                Identifier.parse("echoes_of_the_void:drift_boots")))
                        || point == null || !point.forced() || point.respawnData().dimension() != Level.END
                        || player.distanceToSqr(1928.5, 64, 351.5) > 4
                        || !rules.get(GameRules.KEEP_INVENTORY) || rules.get(GameRules.FALL_DAMAGE)
                        || !player.getInventory().getItem(1).is(Items.ELYTRA)) {
                    throw new AssertionError("Playtest arrival, equipment or safety rules lost after reload");
                }
            });
        }
    }
}
