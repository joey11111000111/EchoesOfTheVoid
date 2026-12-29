package hu.kovtamas.echoesofthevoid;

import hu.kovtamas.echoesofthevoid.test.DragonTrial;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import static hu.kovtamas.echoesofthevoid.GardenContent.*;

public final class WidowTrial {
    private static final String END="execute in minecraft:the_end run ";
    private static final BlockPos O=HangingCage.center(PeakRoutes.at(-1588,6991)), B=O;
    private static final AABB AREA=new AABB(O).inflate(65);

    public static void run(ClientGameTestContext c) {
        TestWorldSave save;
        System.out.println("Widow arena "+O+" basin "+B);
        try(var world=c.worldBuilder().setUseConsistentSettings(false).adjustSettings(s->{
            s.setName("Deep Widow");
            s.setSeed("2612");
            s.setAllowCommands(true);
        }).create()) {
            save=world.getWorldSave();
            var server=world.getServer();
            server.runCommand("difficulty normal");
            server.runCommand("gamerule minecraft:keep_inventory true");
            // Keep the shared template quiet. W enables wildlife on first join, R keeps this setting.
            server.runCommand("gamerule minecraft:spawn_mobs false");
            Victory.unlock(c,server);
            var spawn=B.north(3);
            String xyz=spawn.getX()+" "+spawn.getY()+" "+spawn.getZ();
            server.runCommand(END+"tp @a "+(spawn.getX()+.5)+" "+spawn.getY()+" "+(spawn.getZ()+.5)+" 0 12");
            c.waitFor(m->m.level.getBlockState(B).is(BASIN),800);
            server.runCommand(END+"spawnpoint @a "+xyz+" 0 29");
            server.runCommand("gamemode survival @a");
            server.runOnServer(s->{
                var end=s.getLevel(Level.END);
                var p=end.players().getFirst();
                if(!end.getBiome(B).is(PeakFeature.KEY)) throw new AssertionError("Unexpected biome");
                for(var item:List.of(ANTLER,SHELL,SHARD,Items.ENDER_PEARL)) {
                    var stack=new ItemStack(item);
                    TidalBasin.use(end,B,p,stack);
                    if(!stack.isEmpty()) throw new AssertionError("Offering not accepted");
                }
                var ench=s.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
                p.getInventory().clearContent();
                for(var item:List.of(Items.DIAMOND_HELMET,Items.DIAMOND_CHESTPLATE,Items.DIAMOND_LEGGINGS,Items.DIAMOND_BOOTS)) {
                    var stack=new ItemStack(item);
                    stack.enchant(ench.getOrThrow(Enchantments.PROTECTION),4);
                    p.setItemSlot(stack.get(DataComponents.EQUIPPABLE).slot(),stack);
                }
                int slot=0;
                for(var item:List.of(Items.DIAMOND_SWORD,Items.DIAMOND_SPEAR)) {
                    var stack=new ItemStack(item);
                    stack.enchant(ench.getOrThrow(Enchantments.SHARPNESS),5);
                    p.getInventory().setItem(slot++,stack);
                }
                p.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));
                p.getInventory().setItem(2,new ItemStack(Items.GOLDEN_CARROT,64));
                p.getInventory().setItem(3,new ItemStack(Items.ENDER_PEARL,16));
                for(int i:new int[]{4,10}) {
                    var stack=new ItemStack(Items.FIREWORK_ROCKET,64);
                    stack.set(DataComponents.FIREWORKS,new Fireworks(1,List.of()));
                    p.getInventory().setItem(i,stack);
                }
                var bow=new ItemStack(Items.BOW);
                bow.enchant(ench.getOrThrow(Enchantments.POWER),5);
                p.getInventory().setItem(5,bow);
                p.getInventory().setItem(9,new ItemStack(Items.ELYTRA));
                for(int i:new int[]{11,12}) p.getInventory().setItem(i,new ItemStack(Items.ARROW,64));
                p.getInventory().setSelectedSlot(0);
                p.setHealth(20);
                p.getFoodData().setFoodLevel(20);
                p.getFoodData().setSaturation(5);
            });
            c.waitFor(m->m.player.onGround() && m.player.getMainHandItem().is(Items.DIAMOND_SWORD),250);
            c.waitTicks(35);
        }
        DragonTrial.snapshot(save.getSaveDirectory(),Path.of("template"));
        try(var restored=save.open()) {
            var server=restored.getServer();
            c.waitFor(m->m.level!=null && m.player!=null && m.level.getBlockState(B).is(BASIN)
                    && m.player.onGround() && m.player.getMainHandItem().is(Items.DIAMOND_SWORD),600);
            c.waitTicks(32);
            server.runOnServer(s->checkGear(s.getLevel(Level.END).players().getFirst()));
            var outside=B.offset(14,1,-14);
            server.runCommand("gamemode spectator @a");
            c.runOnClient(m->m.options.hideGui=true);
            server.runCommand(END+"tp @a "+(O.getX()-38)+" 168 "+(O.getZ()-38)+" -45 53");
            c.waitTicks(45);
            c.takeScreenshot("cage");
            server.runCommand(END+"tp @a "+(O.getX()-41)+" 112 "+(O.getZ()-41)+" -45 17");
            c.waitTicks(10);
            c.takeScreenshot("dome");
            server.runCommand(END+"tp @a "+(O.getX()-11)+" 90 "+(O.getZ()-11)+" -45 32");
            c.waitTicks(8);
            c.takeScreenshot("crystal");
            server.runCommand("gamemode survival @a");
            server.runOnServer(s->{
                var end=s.getLevel(Level.END);
                var p=end.players().getFirst();
                for(int x=-20;x<=20;x++) for(int z=-20;z<=20;z++) if(x*x+z*z<=400) {
                    var pos=B.offset(x,0,z);
                    var floor=end.getBlockState(pos.below());
                    if(!floor.isCollisionShapeFullBlock(end,pos.below())) throw new AssertionError("Gap "+pos);
                    if(x*x+z*z>5 && !end.isEmptyBlock(pos)) throw new AssertionError("Bump "+pos);
                    for(int y=0;y<pos.getY()-1;y++)
                        if(!end.isEmptyBlock(pos.atY(y))) throw new AssertionError("Rock under cage "+pos.atY(y));
                }
                for(var direction:net.minecraft.core.Direction.Plane.HORIZONTAL) {
                    if(!end.getBlockState(B.relative(direction,21).above(CagePlan.LUG)).is(GLASS))
                        throw new AssertionError("Chain missing "+direction);
                }
                // Reach in from outside with a wide, shallow field.
                p.teleportTo(outside.getX()+.5,84,outside.getZ()+.5);
                end.setBlockAndUpdate(outside,EBB.defaultBlockState());
                var tank=(EbbCore.Reservoir)end.getBlockEntity(outside);
                tank.setItem(0,new ItemStack(SHARD,64));
                p.openMenu(tank);
                if(!p.containerMenu.clickMenuButton(p,AnchorRules.choice(4,1))) throw new AssertionError("Outside anchor");
                p.closeContainer();
                p.connection.teleport(B.getX()+.5,82,B.getZ()-2.5,0,12);
            });
            c.waitFor(m->AirMovement.hovering(m.player) && m.player.onGround(),150);
            c.waitTicks(5);
            c.takeScreenshot("basin");
            c.getInput().holdKeyFor(o->o.keyUse,2);
            c.waitFor(m->!m.level.getEntitiesOfClass(Widow.class,AREA,w->w.getType()==Widow.BODY).isEmpty()
                    && !AirMovement.hovering(m.player),100);
            c.runOnClient(m->m.player.setXRot(-9));
            c.waitTicks(25);
            c.waitFor(m->m.getMusicManager().isPlayingMusic(WidowMusic.BATTLE),10);
            c.takeScreenshot("awakening");
            server.runOnServer(s->{
                var end=s.getLevel(Level.END);
                var p=end.players().getFirst();
                if(!EbbCore.contains(p) || AirMovement.hovering(p)) throw new AssertionError("Anchor leak");
                if(!DuelField.blocked(p,end,net.minecraft.world.phys.Vec3.atCenterOf(outside))
                        || p.teleportTo(end,outside.getX(),83,outside.getZ(),java.util.Set.of(),0,0,false))
                    throw new AssertionError("Teleport escape");
                if(Widow.summon(end,B)) throw new AssertionError("Duplicate");
                end.destroyBlock(outside,false);
            });
            c.waitFor(m->m.level.getEntitiesOfClass(Widow.class,AREA,w->w.action()==Widow.Move.LUNGE).size()==1,140);
            c.takeScreenshot("lunge");
            c.waitTicks(26);
            server.runOnServer(s->{
                var end=s.getLevel(Level.END);
                var p=end.players().getFirst();
                var w=boss(end);
                if(p.getHealth()>=20) throw new AssertionError("Missed stationary target");
                p.setHealth(20);
                w.setHealth(205);
            });
            c.waitFor(m->m.level.getEntitiesOfClass(Widow.class,AREA,w->w.getType()==Widow.GUARD).size()==3,160);
            c.waitTicks(35);
            c.takeScreenshot("guards");
            c.waitFor(m->m.level.getEntitiesOfClass(Widow.class,AREA,w->w.action()==Widow.Move.SALVO).size()==1,110);
            c.runOnClient(m->m.player.setXRot(-65));
            c.waitTicks(4);
            c.takeScreenshot("salvo");
            c.waitFor(m->m.getMusicManager().isPlayingMusic(WidowMusic.BATTLE),10);
            c.runOnClient(m->m.player.setXRot(-9));
            server.runOnServer(s->{
                var end=s.getLevel(Level.END);
                var p=end.players().getFirst();
                var w=boss(end);
                if(AirMovement.hovering(p) || w.getY()<B.getY()+8) throw new AssertionError("Height advantage");
                p.setHealth(20);
                w.setHealth(85);
            });
            c.waitFor(m->m.level.getEntitiesOfClass(Widow.class,AREA,w->w.action()==Widow.Move.RELEASE
                    && !w.aerial()).size()==1,25);
            c.waitFor(m->AirMovement.hovering(m.player),60);
            c.waitFor(m->m.getMusicManager().isPlayingMusic(WidowMusic.BATTLE),10);
            c.getInput().holdKeyFor(o->o.keyJump,18);
            c.waitFor(m->m.player.getY()>85,50);
            c.takeScreenshot("release");
            c.waitFor(m->m.level.getEntitiesOfClass(Widow.class,AREA,w->w.action()==Widow.Move.STALK).size()==1,65);
            server.runOnServer(s->{
                var end=s.getLevel(Level.END);
                var p=end.players().getFirst();
                if(!AirMovement.hovering(p) || EbbCore.contains(p) || !end.getEntitiesOfClass(Widow.class,AREA,
                        w->w.getType()==Widow.GUARD).isEmpty()) throw new AssertionError("Final phase");
                boss(end).setHealth(10);
            });
            server.runOnServer(s->{
                var end=s.getLevel(Level.END);
                var p=end.players().getFirst();
                boss(end).hurtServer(end,p.damageSources().playerAttack(p),15);
                if(!boss(end).finished() || end.getBlockState(B).getValue(TidalBasin.OFFERINGS)!=TidalBasin.WON)
                    throw new AssertionError("Victory not recorded");
                for(int i=0;i<36;i++) p.getInventory().setItem(i,new ItemStack(Items.STONE,64));
                TidalBasin.use(end,B,p,ItemStack.EMPTY);
                if(!end.isEmptyBlock(B.above()) || !end.getBlockTicks().hasScheduledTick(B,BASIN))
                    throw new AssertionError("Early or unscheduled anchor");
            });
            awaitMusicStop(c);
            c.waitTicks(30);
            c.takeScreenshot("return");
            c.runOnClient(m->m.options.hideGui=false);
            c.waitFor(m->m.getMusicManager().isPlayingMusic(WidowMusic.LONGING),LongingSchedule.VICTORY_DELAY + 20);
        }
        try(var restored=save.open()) {
            c.waitFor(m->m.level!=null && m.level.getBlockState(B.above()).is(EBB),240);
            restored.getServer().runOnServer(s->{
                var end=s.getLevel(Level.END);
                var p=end.players().getFirst();
                if(p.getInventory().countItem(CORE)!=0 || end.getBlockState(B).getValue(TidalBasin.OFFERINGS)!=0)
                    throw new AssertionError("Reward on reload");
                p.getInventory().clearContent();
                var anchor=B.above();
                var tank=(EbbCore.Reservoir)end.getBlockEntity(anchor);
                tank.setItem(0,new ItemStack(SHARD,64));
                p.openMenu(tank);
                if(!p.containerMenu.clickMenuButton(p,AnchorRules.choice(4,4))) throw new AssertionError("Ebb purchase");
                p.closeContainer();
                p.teleportTo(O.getX()+5.5,O.getY()+12,O.getZ()+.5);
            });
            c.waitFor(m->AirMovement.hovering(m.player),140);
            c.waitTicks(10);
            double height=c.computeOnClient(m->m.player.getY());
            c.takeScreenshot("anchor");
            c.getInput().holdKeyFor(o->o.keyShift,12);
            c.waitFor(m->m.player.getY()<height-1,80);
            restored.getServer().runOnServer(s->{
                var end=s.getLevel(Level.END);
                var p=end.players().getFirst();
                var anchor=B.above();
                var tank=(EbbCore.Reservoir)end.getBlockEntity(anchor);
                if(!tank.isEmpty() || end.getBlockState(anchor).getValue(EbbCore.FIELD)!=4
                        || end.getBlockState(anchor).getValue(EbbCore.HEIGHT)!=4)
                    throw new AssertionError("Ebb purchase or size");
                end.destroyBlock(anchor,true);
                end.setBlockAndUpdate(B,BASIN.defaultBlockState().setValue(TidalBasin.OFFERINGS,15));
                p.teleportTo(B.getX()+.5,82,B.getZ()-2.5);
                for(var spot:List.of(B.above(),B.offset(2,1,1))) {
                    end.setBlockAndUpdate(spot,EBB.defaultBlockState());
                    TidalBasin.use(end,B,p,ItemStack.EMPTY);
                    if(!end.getEntitiesOfClass(Widow.class,AREA).isEmpty()
                            || end.getBlockState(B).getValue(TidalBasin.OFFERINGS)!=TidalBasin.READY)
                        throw new AssertionError("Anchor on dais "+spot);
                    end.removeBlock(spot,false);
                }
                TidalBasin.use(end,B,p,ItemStack.EMPTY);
                if(boss(end).finished() || Widow.summon(end,B))throw new AssertionError("Duplicate invocation");
            });
            c.waitFor(m->m.getMusicManager().isPlayingMusic(WidowMusic.BATTLE),100);
            restored.getServer().runOnServer(s->{
                var end=s.getLevel(Level.END);
                end.players().getFirst().kill(end);
            });
            c.waitFor(m->m.player!=null && !m.player.isAlive(),100);
            awaitMusicStop(c);
            c.waitTicks(12);
            restored.getServer().runOnServer(s->{
                var end=s.getLevel(Level.END);
                if(!end.getEntitiesOfClass(Widow.class,AREA).isEmpty()
                        || DuelField.at(end,net.minecraft.world.phys.Vec3.atCenterOf(B))!=null)
                    throw new AssertionError("Locked after death");
            });
            c.runOnClient(m->m.player.respawn());
            c.waitFor(m->m.player!=null && m.player.isAlive() && m.level.dimension()==Level.END
                    && m.player.position().distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(B))<100,400);
            restored.getServer().runOnServer(s->{
                var end=s.getLevel(Level.END);
                if(!end.getEntitiesOfClass(Widow.class,AREA).isEmpty()
                        || end.getBlockState(B).getValue(TidalBasin.OFFERINGS)!=15 || !Widow.summon(end,B))
                    throw new AssertionError("Retry after death");
                System.out.println("No duplicate summon, retry still available after defeat");
            });
        }
    }

    private static void awaitMusicStop(ClientGameTestContext c) {
        c.waitFor(m->!m.getMusicManager().isPlayingMusic(WidowMusic.BATTLE),10);
    }

    private static Widow boss(ServerLevel end) {
        return end.getEntitiesOfClass(Widow.class,AREA,w->w.getType()==Widow.BODY).getFirst();
    }
    private static void checkGear(ServerPlayer p) {
        var inv=p.getInventory();
        var ench=p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        for(var slot:List.of(EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET))
            if(p.getItemBySlot(slot).getEnchantments().getLevel(ench.getOrThrow(Enchantments.PROTECTION))!=4)
                throw new AssertionError(slot);
        for(int i=0;i<2;i++) if(inv.getItem(i).getEnchantments().getLevel(ench.getOrThrow(Enchantments.SHARPNESS))!=5)
            throw new AssertionError("Sharpness");
        var bow=inv.getItem(5);
        if(!bow.is(Items.BOW) || bow.getEnchantments().getLevel(ench.getOrThrow(Enchantments.POWER))!=5)
            throw new AssertionError("Power V bow");
        for(int i:new int[]{11,12}) if(!inv.getItem(i).is(Items.ARROW) || inv.getItem(i).getCount()!=64)
            throw new AssertionError("Arrow stack in slot "+i);
        if(inv.countItem(Items.FIREWORK_ROCKET)!=128 || inv.countItem(Items.ENDER_PEARL)!=16 ||
                inv.countItem(Items.GOLDEN_CARROT)!=64 || !p.getOffhandItem().is(Items.SHIELD) ||
                !inv.getItem(9).is(Items.ELYTRA) || !inv.getItem(1).is(Items.DIAMOND_SPEAR) || p.getRespawnConfig()==null)
            throw new AssertionError("Loadout");
    }
}
