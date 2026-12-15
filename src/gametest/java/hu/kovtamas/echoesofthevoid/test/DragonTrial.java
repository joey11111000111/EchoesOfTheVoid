package hu.kovtamas.echoesofthevoid.test;

import hu.kovtamas.echoesofthevoid.EternalGeometry;
import hu.kovtamas.echoesofthevoid.VoidCurrents;
import it.unimi.dsi.fastutil.ints.IntList;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class DragonTrial {
    private static final String END = "execute in minecraft:the_end run ";
    private static final AABB ARENA = new AABB(-80, 0, -80, 80, 200, 80);

    static void run(ClientGameTestContext c) {
        EternalGeometry.verify();
        TestWorldSave save;
        try (var world = c.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> {
            s.setName("First Victory");
            s.setSeed("2612");
            s.setAllowCommands(true);
        }).create()) {
            save = world.getWorldSave();
            var server = world.getServer();
            server.runCommand("difficulty normal");
            server.runCommand("gamerule minecraft:keep_inventory true");
            server.runCommand("gamerule minecraft:fall_damage false");
            server.runCommand("gamemode creative @a");
            server.runCommand(END + "tp @a -88.5 116 24.5 -90 0");
            c.waitFor(m -> m.level != null && m.level.dimension() == Level.END, 1200);
            for (int i = 0; i < 80; i++) {
                if (server.computeOnServer(s -> !s.getLevel(Level.END).getDragons().isEmpty()
                        && s.getLevel(Level.END).getEntitiesOfClass(EndCrystal.class, ARENA).size() == 10)) break;
                c.waitTicks(10);
            }
            server.runCommand(END + "fill -92 113 21 -88 113 27 minecraft:obsidian");
            server.runCommand(END + "spawnpoint @a -89 114 24 -90 0");
            server.runCommand(END + "tp @a -88.5 114 24.5 -90 0");
            server.runCommand("item replace entity @a armor.head with echoes_of_the_void:echo_lens");
            server.runCommand("item replace entity @a armor.chest with minecraft:elytra");
            server.runOnServer(s -> {
                var end = s.getLevel(Level.END);
                var crystals = end.getEntitiesOfClass(EndCrystal.class, ARENA);
                if (crystals.size() != 10) throw new AssertionError("Incomplete arena");
                for (var crystal : crystals) {
                    end.removeBlock(crystal.blockPosition(), false);
                    crystal.discard();
                }
                var dragon = end.getDragons().getFirst();
                dragon.getPhaseManager().setPhase(EnderDragonPhase.HOVERING);
                dragon.snapTo(-68.5, 114, 24.5, 0, 0);
                dragon.setDeltaMovement(Vec3.ZERO);
                dragon.setHealth(1);
                var p = s.getPlayerList().getPlayers().getFirst();
                var star = new FireworkExplosion(FireworkExplosion.Shape.SMALL_BALL,
                        IntList.of(0x9d6eff), IntList.of(), false, false);
                var rockets = new ItemStack(Items.FIREWORK_ROCKET, 64);
                rockets.set(DataComponents.FIREWORKS, new Fireworks(1, Collections.nCopies(7, star)));
                var bow = new ItemStack(Items.CROSSBOW);
                var quick = s.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.QUICK_CHARGE);
                bow.enchant(quick, quick.value().getMaxLevel());
                bow.set(DataComponents.CHARGED_PROJECTILES,
                        ChargedProjectiles.of(ItemStackTemplate.fromNonEmptyStack(rockets.copyWithCount(1))));
                p.setItemSlot(EquipmentSlot.MAINHAND, bow);
                p.setItemSlot(EquipmentSlot.OFFHAND, rockets);
            });
            server.runCommand("gamemode survival @a");
            c.waitTicks(35);
        }
        // Keep the unplayed save. The copy is only promoted by Gradle after the real shot succeeds.
        snapshot(save.getSaveDirectory(), Path.of("template"));
        try (var restored = save.open()) {
            c.waitFor(m -> m.level != null && m.level.dimension() == Level.END && m.player != null
                    && m.player.onGround() && m.player.getMainHandItem().is(Items.CROSSBOW), 600);
            c.runOnClient(m -> {
                m.options.renderDistance().set(16);
                m.options.broadcastOptions();
            });
            c.waitTicks(50);
            restored.getServer().runOnServer(s -> {
                var end = s.getLevel(Level.END);
                var p = s.getPlayerList().getPlayers().getFirst();
                var dragon = end.getDragons().getFirst();
                System.out.println("Dragon " + dragon.position() + " yaw " + dragon.getYRot());
                var stack = p.getOffhandItem();
                var fireworks = stack.get(DataComponents.FIREWORKS);
                if (end.getDragonFight().hasPreviouslyKilledDragon() || end.getDragons().getFirst().getHealth() != 1
                        || !end.getEntitiesOfClass(EndCrystal.class, ARENA).isEmpty()
                        || stack.getCount() != 64 || fireworks.flightDuration() != 1 || fireworks.explosions().size() != 7
                        || LivingEntity.PLAYER_NOT_WEARING_DISGUISE_ITEM.test(p))
                    throw new AssertionError("First victory setup");
            });
            c.takeScreenshot("dragon");
            if (c.computeOnClient(m -> VoidCurrents.age(m.level.getGameTime()) >= 0 || EternalGeometry.hasPortalLift(m.level)))
                throw new AssertionError("Early awakening");
            c.getInput().holdKeyFor(o -> o.keyUse, 2);
            c.waitFor(m -> VoidCurrents.age(m.level.getGameTime()) >= 0 && EternalGeometry.hasPortalLift(m.level), 550);
            for (int age : new int[]{32, 102, 160, 205, 290}) {
                c.waitFor(m -> VoidCurrents.age(m.level.getGameTime()) >= age, 150);
                c.takeScreenshot("victory_" + age);
            }
        }
    }

    static void rematch(ClientGameTestContext c) {
        try (var world=c.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> {
            s.setName("Second victory");
            s.setSeed("2612");
            s.setAllowCommands(true);
        }).create()) {
            var server=world.getServer();
            server.runCommand("gamemode creative @a");
            server.runCommand(END+"tp @a -88.5 114 24.5 -90 0");
            server.runCommand("item replace entity @a armor.head with echoes_of_the_void:echo_lens");
            c.waitFor(m -> m.level!=null && m.level.dimension()==Level.END,1200);
            for(int i=0;i<100 && server.computeOnServer(s -> s.getLevel(Level.END).getDragons().isEmpty());i++)
                c.waitTicks(10);
            server.runCommand(END+"kill @e[type=minecraft:ender_dragon]");
            c.waitFor(m -> VoidCurrents.age(m.level.getGameTime())>=300 && EternalGeometry.hasPortalLift(m.level),650);
            long start=c.computeOnClient(m -> m.level.getGameTime()-VoidCurrents.age(m.level.getGameTime()));
            server.runOnServer(s -> {
                var end=s.getLevel(Level.END);
                var fight=end.getDragonFight();
                var center=((hu.kovtamas.echoesofthevoid.mixin.DragonFightAccessor)fight).echoesOfTheVoid$exitPortalLocation();
                for(var direction : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                    var p=center.above().relative(direction,3);
                    end.addFreshEntity(new EndCrystal(end,p.getX()+.5,p.getY(),p.getZ()+.5));
                }
                fight.tryRespawn();
            });
            c.waitFor(m -> !EternalGeometry.hasPortalLift(m.level),100);
            c.waitTicks(30);
            c.takeScreenshot("rematch");
            for(int i=0;i<85 && server.computeOnServer(s -> s.getLevel(Level.END).getDragons().isEmpty());i++) {
                c.runOnClient(m -> {
                    if(EternalGeometry.hasPortalLift(m.level) || m.level.getGameTime()-VoidCurrents.age(m.level.getGameTime())!=start)
                        throw new AssertionError("Only the Heart should be silent");
                });
                c.waitTicks(10);
            }
            server.runCommand(END+"kill @e[type=minecraft:ender_dragon]");
            c.waitFor(m -> EternalGeometry.hasPortalLift(m.level),300);
            c.waitTicks(26);
            c.takeScreenshot("second_heart");
            c.waitTicks(50);
            c.takeScreenshot("second_victory");
            if(c.computeOnClient(m -> m.level.getGameTime()-VoidCurrents.age(m.level.getGameTime())!=start))
                throw new AssertionError("Ring restarted on second victory");
        }
    }

    public static void snapshot(Path source, Path destination) {
        try (var files = Files.walk(source)) {
            for (var file : files.toList()) {
                if (file.endsWith("session.lock")) continue;
                Files.copy(file, destination.resolve(source.relativize(file)));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
