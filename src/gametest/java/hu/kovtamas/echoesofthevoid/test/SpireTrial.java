package hu.kovtamas.echoesofthevoid.test;

import java.nio.file.Path;
import java.util.Arrays;
import hu.kovtamas.echoesofthevoid.SpireGallery;
import net.fabricmc.fabric.impl.client.gametest.world.TestWorldSaveImpl;
import hu.kovtamas.echoesofthevoid.MobilityTrial;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;

final class SpireTrial {
    private static final String HEART = "echoes_of_the_void:gale_heart";
    private static final String STONE = "echoes_of_the_void:nacre";
    private static final String CRYSTAL = "echoes_of_the_void:gale_crystal";
    private final ClientGameTestContext context;
    private final TestServerContext server;
    private final int y;
    private final String prefix;
    private final BlockPos center;

    private SpireTrial(ClientGameTestContext context, TestServerContext server, ResourceKey<Level> dimension, int y) {
        this.context = context;
        this.server = server;
        this.y = y;
        center = new BlockPos(8, y, 8);
        prefix = "execute in minecraft:" + (dimension == Level.END ? "the_end"
                : dimension == Level.NETHER ? "the_nether" : "overworld") + " run ";
        server.runCommand("gamemode spectator @a");
        tp(8, y+5, 14, 30);
        context.waitFor(c -> c.level != null && c.level.dimension() == dimension && c.player != null
                && c.player.isSpectator() && Math.abs(c.player.getY()-y-5)<1, 1200);
        context.waitTicks(15);
        if (dimension == Level.NETHER) run("fill 0 59 0 16 108 16 air");
        run("fill -2 " + y + " -2 18 " + y + " 18 minecraft:end_stone");
        run("fill 3 " + (y-1) + " 3 13 " + (y-1) + " 13 minecraft:end_stone");
        set(8, 8, HEART);
    }

    private void run(String command) { server.runCommand(prefix + command); }
    private void set(int x, int z, String id) { run("setblock " + x + " " + y + " " + z + " " + id); }
    private void tp(int x, int height, int z, int pitch) {
        run("tp @a " + (x+0.5) + " " + height + " " + (z+0.5) + " 180 " + pitch);
    }

    private void pyramid(int tier) {
        for (int i = -1; i <= 1; i++) {
            set(8+i, 6, STONE);
            set(8+i, 10, STONE);
            set(6, 8+i, STONE);
            set(10, 8+i, STONE);
        }
        for (int layer = 1; layer < tier; layer++) {
            int r = layer + 2, height = y - layer;
            run("fill " + (8-r) + " " + height + " " + (8-r) + " " + (8+r) + " " + height + " " + (8+r) + " " + STONE);
            for (int x : new int[]{8-r, 8+r}) for (int z : new int[]{8-r, 8+r})
                run("setblock " + x + " " + height + " " + z + " minecraft:end_stone");
        }
    }

    private void tier(int value) { tier(value, value - 1); }

    private void tier(int value, int depth) {
        context.waitFor(c -> {
            var state = c.level.getBlockState(center);
            var property = state.getBlock().getStateDefinition().getProperty("tier");
            return property != null && Integer.valueOf(value).equals(state.getValue(property))
                    && MobilityTrial.matchesSpireBase(c.level, center, value, depth);
        }, 100);
    }

    private void interactWithCrystal() {
        server.runCommand("gamemode survival @a");
        tp(8, y+1, 10, 39);
        context.waitFor(c -> c.hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(center));
        server.runCommand("item replace entity @a weapon.mainhand with " + CRYSTAL + " 2");
        context.waitFor(c -> c.player.getMainHandItem().getCount() == 2);
        context.getInput().holdKeyFor(o -> o.keyUse, 2);
        power(15);
        tier(1);
        if (context.computeOnClient(c -> c.player.getMainHandItem().getCount()) != 1)
            throw new AssertionError("Crystal installation cost");
        context.getInput().holdKeyFor(o -> o.keyUse, 2);
        context.waitTicks(6);
        if (context.computeOnClient(c -> c.player.getMainHandItem().getCount()) != 1)
            throw new AssertionError("Duplicate crystal installed");
        server.runCommand("item replace entity @a weapon.mainhand with air");
        context.waitFor(c -> c.player.getMainHandItem().isEmpty());
        context.getInput().holdKeyFor(o -> o.keyUse, 2);
        power(15);
        context.getInput().holdKey(o -> o.keyShift);
        context.waitTicks(4);
        context.getInput().holdKeyFor(o -> o.keyUse, 2);
        context.getInput().releaseKey(o -> o.keyShift);
        power(0);
        tier(0);
        var crystal = BuiltInRegistries.ITEM.getValue(Identifier.parse(CRYSTAL));
        server.runOnServer(s -> {
            if (s.getPlayerList().getPlayers().getFirst().getInventory().countItem(crystal) != 1)
                throw new AssertionError("Crystal recovery");
        });
        server.runCommand("clear @a " + CRYSTAL);
        server.runCommand("item replace entity @a weapon.mainhand with " + CRYSTAL);
        context.waitFor(c -> c.player.getMainHandItem().is(crystal));
        context.getInput().holdKeyFor(o -> o.keyUse, 2);
        power(15);
        tier(1);
    }

    private void power(int value) {
        context.waitFor(c -> c.level.getBlockState(center).getValueOrElse(BlockStateProperties.POWER, -1) == value, 100);
        context.waitTicks(5);
    }

    private void view(String name) {
        context.waitTicks(64);
        tp(8, y+6, 14, 43);
        context.waitTicks(12);
        context.takeScreenshot(name + "_core");
        tp(8, y+9, 8, -54);
        context.waitTicks(8);
        context.takeScreenshot(name + "_wind");
    }

    private void checkNetherLift(int height) {
        walk(height);
        context.waitFor(c -> c.player.getDeltaMovement().y < -0.14);
        server.runCommand("item replace entity @a armor.chest with minecraft:elytra");
        context.waitFor(c -> c.player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA));
        context.getInput().holdKeyFor(o -> o.keyJump, 2);
        context.waitFor(c -> c.player.isFallFlying(), 12);
        context.waitFor(c -> c.player.getY() > height + 1, 25);
        context.runOnClient(c -> System.out.println("Nether lift at " + c.player.position()));
        server.runCommand("gamemode spectator @a");
        server.runCommand("item replace entity @a armor.chest with air");
    }

    private void netherCeiling() {
        run("fill 1 109 1 15 123 15 air");
        run("fill 1 124 1 15 124 15 bedrock");
        context.waitTicks(12);
        checkNetherLift(118);
        run("setblock 8 60 8 air");
        run("fill 1 125 1 15 128 15 air");
        run("setblock 8 128 8 " + HEART + "[mounted=true]");
        for (int i = 7; i <= 9; i++) {
            for (int side : new int[]{6, 10}) {
                run("setblock " + i + " 128 " + side + " " + STONE);
                run("setblock " + side + " 128 " + i + " " + STONE);
            }
        }
        context.waitTicks(12);
        checkNetherLift(279);
    }

    private void walk(int height) {
        server.runCommand("gamemode spectator @a");
        tp(9, height, 10, 0);
        context.waitFor(c -> c.player.isSpectator() && Math.abs(c.player.getY() - height) < 0.1);
        server.runCommand("gamemode survival @a");
        context.waitFor(c -> !c.player.isSpectator());
    }

    private void jump(boolean active) {
        walk(y+1);
        context.waitFor(c -> c.player.onGround());
        context.waitTicks(8);
        context.getInput().holdKeyFor(o -> o.keyJump, 2);
        context.waitFor(c -> c.player.getDeltaMovement().y < 0, 30);
        double h = context.computeOnClient(c -> c.player.getY()) - y - 1;
        System.out.println("Spire jump " + active + " height " + h);
        if (h < .9 || h > 1.5) throw new AssertionError("Unexpected jump " + h);
        context.waitFor(c -> c.player.onGround(), 60);
    }

    private void land() {
        server.runCommand("item replace entity @a armor.feet with echoes_of_the_void:drift_boots");
        walk(y+62);
        context.waitFor(c -> c.player.getY() < y+10, 160);
        double v = context.computeOnClient(c -> c.player.getDeltaMovement().y);
        context.waitFor(c -> c.player.onGround() || !c.player.isAlive(), 60);
        context.waitTicks(3);
        float hp = context.computeOnClient(c -> c.player.getHealth());
        System.out.println("Spire fall speed " + v + ", hp " + hp);
        if (v < -1.1 || v > -0.85 || hp < 20) throw new AssertionError("Unsafe spire landing");
    }

    private void fly() {
        server.runCommand("item replace entity @a armor.chest with minecraft:elytra");
        walk(y+1);
        context.waitFor(c -> c.player.onGround());
        context.waitTicks(10);
        context.getInput().holdKeyFor(o -> o.keyJump, 2);
        context.waitFor(c -> c.player.getY() > y+1.8 && c.player.getDeltaMovement().y < 0);
        context.getInput().holdKey(o -> o.keyShift);
        context.getInput().holdKeyFor(o -> o.keyJump, 2);
        context.getInput().releaseKey(o -> o.keyShift);
        context.waitFor(c -> c.player.isFallFlying(), 15);
        context.waitTicks(31);
        context.runOnClient(c -> {
            System.out.println("Spire glide at " + c.player.position());
            if (!c.player.isFallFlying() || c.player.getY() < y+9) throw new AssertionError("No glide lift");
        });
        server.runOnServer(s -> {
            if (s.getPlayerList().getPlayers().getFirst().getItemBySlot(EquipmentSlot.CHEST).getDamageValue() != 0)
                throw new AssertionError("Damaged wings inside Wind Spire");
        });
    }

    private void barefoot() {
        walk(y+14);
        context.waitFor(c -> c.player.onGround(), 30);
        context.waitTicks(3);
        float hp = context.computeOnClient(c -> c.player.getHealth());
        System.out.println("Barefoot hp " + hp);
        if (hp >= 20 || hp <= 0) throw new AssertionError("Barefoot damage");
        server.runCommand("effect give @a minecraft:instant_health 1 4 true");
        context.waitFor(c -> c.player.getHealth() == 20);
    }

    private void step() {
        server.runCommand("item replace entity @a armor.chest with minecraft:elytra");
        server.runCommand("item replace entity @a armor.feet with echoes_of_the_void:drift_boots");
        context.waitTicks(10);
        var input = context.getInput();
        input.holdKeyFor(o -> o.keyJump, 2);
        context.waitFor(c -> c.player.getY() > y+1.8 && c.player.getDeltaMovement().y < 0, 30);
        input.holdKeyFor(o -> o.keyJump, 2);
        context.waitFor(c -> c.player.getY() > y+3 && !c.player.isFallFlying(), 25);
        context.waitFor(c -> c.player.onGround(), 60);
    }

    private static void recipe(TestServerContext server, String product, int amount, int size, String... ids) {
        server.runOnServer(s -> {
            var input = CraftingInput.of(size, size, Arrays.stream(ids)
                    .map(id -> new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(id)))).toList());
            var result = s.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, s.overworld())
                    .orElseThrow().value().assemble(input);
            if (!result.is(BuiltInRegistries.ITEM.getValue(Identifier.parse(product))) || result.getCount() != amount)
                throw new AssertionError("Recipe " + product);
        });
    }

    static void shape(ClientGameTestContext context) {
        try (var world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> {
            s.setName("Spire Shape");
            s.setSeed("2612");
            s.setAllowCommands(true);
        }).create()) {
            var server = world.getServer();
            String shard = "echoes_of_the_void:gravitite_shard";
            recipe(server, STONE, 1, 3, shard, shard, shard, shard, shard, shard, shard, shard, shard);
            recipe(server, "echoes_of_the_void:tideglass", 1, 2, shard, shard, shard, shard);
            var sky = new SpireTrial(context, server, Level.OVERWORLD, 200);
            sky.pyramid(1);
            sky.interactWithCrystal();
            server.runCommand("gamemode spectator @a");
            sky.run("fill 6 200 6 10 200 10 air replace " + STONE);
            sky.tier(0);
            sky.run("fill 8 188 8 8 199 8 " + STONE);
            sky.tier(1, 12);
            sky.run("fill 5 201 5 11 201 11 minecraft:glass");
            sky.run("setblock 8 187 8 " + STONE);
            sky.tier(1, 13);
            sky.run("setblock 8 193 8 air");
            sky.tier(0);
            sky.run("setblock 8 193 8 " + STONE);
            sky.tier(1, 13);
            sky.run("setblock 8 187 8 air");
            sky.tier(1, 12);
            System.out.println("Spire recipes, crown, custom shape, roof and depth sync passed");
        }
    }

    static void run(ClientGameTestContext context) {
        // Optional upgrade of the original 6 preview. Only the copy under build/ is opened.
        String source = System.getProperty("echoes.galleryFrom");
        if (source != null) {
            var dest = Path.of("saves", "Wind Spire").toAbsolutePath();
            DragonTrial.snapshot(Path.of(source), dest);
            var copy = new TestWorldSaveImpl(context, dest);
            try (var world = copy.open()) {
                context.waitFor(c -> c.player != null && c.player.onGround() && c.level.dimension() == Level.OVERWORLD, 500);
                gallery(context, world.getServer());
            }
            checkSave(context, copy);
            return;
        }
        TestWorldSave save;
        try (var world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> {
            s.setName("Wind Spire");
            s.setSeed("2612");
            s.setAllowCommands(true);
        }).create()) {
            save = world.getWorldSave();
            var server = world.getServer();
            String silk = "echoes_of_the_void:sky_silk", pearl = "echoes_of_the_void:tide_pearl";
            recipe(server, HEART, 1, 3, silk, pearl, silk, pearl, "minecraft:purpur_block", pearl, silk, pearl, silk);
            String shard = "echoes_of_the_void:gravitite_shard", air = "minecraft:air";
            recipe(server, CRYSTAL, 1, 3, air, shard, air, shard, pearl, shard, air, shard, air);
            server.runCommand("difficulty peaceful");
            server.runCommand("gamerule minecraft:keep_inventory true");
            server.runCommand("gamerule minecraft:fall_damage true");
            context.runOnClient(c -> c.options.hideGui = true);
            server.runCommand("item replace entity @a armor.head with echoes_of_the_void:echo_lens");
            var end = new SpireTrial(context, server, Level.END, 100);
            end.set(8, 8, HEART + "[mounted=true]");
            end.pyramid(2);
            end.power(15);
            end.tier(2);
            end.view("end");
            end.jump(true);
            var nether = new SpireTrial(context, server, Level.NETHER, 60);
            nether.set(8, 8, HEART + "[mounted=true]");
            nether.pyramid(1);
            nether.power(15);
            nether.tier(1);
            nether.view("nether");
            nether.jump(true);
            nether.netherCeiling();
            var sky = new SpireTrial(context, server, Level.OVERWORLD, 115);
            sky.pyramid(1);
            sky.power(0);
            sky.interactWithCrystal();
            server.runCommand("gamemode spectator @a");
            sky.view("sky");
            sky.set(7, 8, "minecraft:redstone_block");
            sky.power(0);
            context.waitTicks(23);
            context.takeScreenshot("falling_edge");
            sky.set(7, 8, "echoes_of_the_void:nacre");
            sky.power(15);
            context.waitTicks(20);
            context.takeScreenshot("rising_edge");
            sky.set(8, 6, "air");
            sky.power(0);
            sky.jump(false);
            sky.set(8, 6, STONE);
            sky.power(15);
            sky.set(7, 8, "minecraft:light_weighted_pressure_plate[power=7]");
            sky.power(8);
            sky.set(7, 8, "minecraft:redstone_block");
            sky.power(0);
            sky.jump(false);
            sky.set(7, 8, "echoes_of_the_void:nacre");
            sky.power(15);
            server.runCommand("item replace entity @a armor.head with air");
            sky.jump(true);
            sky.barefoot();
            sky.land();
            sky.step();
            MobilityTrial.run(context,server);
            // Remove decorative contacts so the legacy base has exactly 134 blocks.
            sky.run("fill 7 115 7 9 115 9 minecraft:end_stone replace " + STONE);
            sky.pyramid(3);
            sky.tier(3);
            sky.run("setblock 8 113 8 air");
            sky.tier(2, 2);
            sky.run("setblock 8 113 8 " + STONE);
            sky.tier(3);
            sky.run("setblock 8 114 8 air");
            sky.tier(2, 2);
            sky.run("setblock 8 114 8 " + STONE);
            sky.tier(3);
            sky.run("setblock 8 117 8 minecraft:glass");
            context.waitTicks(10);
            sky.tier(3);
            sky.jump(true);
            sky.run("setblock 8 117 8 air");
            context.waitTicks(10);
            sky.fly();
            server.runCommand("gamemode spectator @a");
            sky.tp(8, sky.y+9, 8, -54);
            context.waitTicks(10);
            context.takeScreenshot("no_lens");
            sky.run("setblock 7 116 8 minecraft:lever[face=floor,facing=north,powered=true]");
            sky.power(0);
            sky.run("setblock 7 116 8 minecraft:lever[face=floor,facing=north,powered=false]");
            sky.power(15);
            sky.run("time set 12500");
            for (int i = -10; i <= 10; i++) {
                var trim = i%5 == 0 ? pearl : "minecraft:purpur_block";
                sky.set(8+i, -2, trim);
                sky.set(8+i, 18, trim);
                if (Math.abs(i) < 10) {
                    sky.set(-2, 8+i, trim);
                    sky.set(18, 8+i, trim);
                }
            }
            server.runCommand("item replace entity @a armor.head with echoes_of_the_void:echo_lens");
            server.runCommand("item replace entity @a armor.feet with echoes_of_the_void:drift_boots");
            MobilityTrial.equip(server);
            for (int h : new int[]{122,130,142,158}) {
                sky.run("fill 3 "+h+" 3 13 "+h+" 5 minecraft:purpur_block");
                sky.run("fill 3 "+h+" 11 13 "+h+" 13 minecraft:purpur_block");
            }
            server.runCommand("give @a " + HEART + " 3");
            server.runCommand("give @a " + CRYSTAL + " 3");
            server.runCommand("give @a " + STONE + " 144");
            server.runCommand("give @a minecraft:iron_pickaxe");
            server.runCommand("give @a minecraft:lever 4");
            server.runCommand("give @a minecraft:firework_rocket 16");
            server.runCommand("gamerule minecraft:fall_damage false");
            sky.run("spawnpoint @a 8 116 15 180 20");
            sky.tp(8, 116, 15, 20);
            server.runCommand("gamemode survival @a");
            context.waitFor(c -> c.player.onGround() && !c.player.isSpectator() && c.player.getY() == 116);
            context.waitTicks(12);
            context.takeScreenshot("spire_arrival");
            gallery(context, server);
            context.runOnClient(c -> c.options.hideGui = false);
        }
        checkSave(context, save);
    }

    private static void gallery(ClientGameTestContext c, TestServerContext server) {
        server.runOnServer(s -> SpireGallery.build(s.overworld()));
        c.runOnClient(mc -> mc.options.hideGui = true);
        server.runCommand("tp @a 8.5 116 64.5 0 -18");
        c.waitFor(mc -> mc.player.getZ() > 64 && mc.level.hasChunkAt(new BlockPos(25, 134, 86)), 300);
        c.waitTicks(45);
        c.takeScreenshot("spire_gallery");
        server.runCommand("tp @a 8.5 116 15.5 180 20");
        c.waitFor(mc -> mc.player.getZ() < 16 && mc.player.onGround(), 100);
        c.runOnClient(mc -> mc.options.hideGui = false);
    }

    private static void checkSave(ClientGameTestContext context, TestWorldSave save) {
        try (var restored = save.open()) {
            context.waitFor(c -> c.level.getBlockState(new BlockPos(8, 115, 8))
                    .getValueOrElse(BlockStateProperties.POWER, 0) == 15, 300);
            restored.getServer().runOnServer(s -> {
                SpireGallery.check(s.overworld());
                var player = s.getPlayerList().getPlayers().getFirst();
                if (player.getRespawnConfig() == null || !player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)
                        || player.distanceToSqr(8.5, 116, 15.5) > 2) throw new AssertionError("Spire reload");
            });
        }
    }
}
