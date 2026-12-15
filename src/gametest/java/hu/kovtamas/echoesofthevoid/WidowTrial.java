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
    private static final BlockPos O=WidowReef.center(PeakRoutes.at(-1588,6991)), B=WidowReef.basin(O);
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
            server.runCommand("gamerule minecraft:spawn_mobs false");
            Victory.unlock(c,server);
            var spawn=B.north(3).above();
            String xyz=spawn.getX()+" "+spawn.getY()+" "+spawn.getZ();
            server.runCommand(END+"tp @a "+(spawn.getX()+.5)+" "+spawn.getY()+" "+(spawn.getZ()+.5)+" 0 29");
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
            c.takeScreenshot("basin");
            c.getInput().holdKeyFor(o->o.keyUse,2);
            c.waitFor(m->!m.level.getEntitiesOfClass(Widow.class,AREA,w->w.getType()==Widow.BODY).isEmpty(),100);
            c.runOnClient(m->m.player.setXRot(-9));
            c.waitTicks(36);
            c.takeScreenshot("awakening");
            c.waitTicks(54);
            c.takeScreenshot("approach");
            // A grounded player should be able to hit the planted foot with a normal client click.
            c.waitFor(m->m.level.getEntitiesOfClass(Widow.class,AREA,w->w.action()==Widow.Move.STAB
                    && w.time()>=29 && w.time()<40).size()==1,60);
            c.runOnClient(m->{m.player.setXRot(10); m.player.setYRot(0);});
            c.waitTicks(2);
            c.getInput().holdKeyFor(o->o.keyAttack,1);
            c.waitTicks(4);
            server.runOnServer(s->{
                var end=s.getLevel(Level.END);
                var w=boss(end);
                var p=end.players().getFirst();
                System.out.println("After attack "+w.action()+" "+w.time()+" health "+p.getHealth()+" position "+p.position());
                if(p.getHealth()>=20 || end.getEntitiesOfClass(Widow.class,AREA).size()!=8)throw new AssertionError("Body parts");
                System.out.println("Melee contact "+w.getHealth()+" joint "+w.marked());
                if(w.getHealth()>=380 || w.marked()<0)throw new AssertionError("Unreachable bright joint");
                p.setHealth(20);
                p.teleportTo(O.getX()+29.5,91,O.getZ()+.5);
            });
            c.runOnClient(m->{m.player.setYRot(90);m.player.setXRot(34);});
            c.waitFor(m->m.player.getY()<=70.01,100);
            c.waitTicks(5);
            c.takeScreenshot("catch");
            c.waitFor(m->m.player.getY()>=82 && m.player.getX()<O.getX()+4,90);
            c.runOnClient(m->{m.player.setYRot(0);m.player.setXRot(-9);});
            server.runOnServer(s->{
                var end=s.getLevel(Level.END);
                var w=boss(end);
                var p=end.players().getFirst();
                if(!p.isAlive()) throw new AssertionError("Void");
                System.out.println("Rescued "+p.position()+" hp "+p.getHealth());
                var leg=end.getEntitiesOfClass(Widow.class,AREA,e->e.getType()==Widow.LEG).getFirst();
                float before=w.getHealth();
                p.attack(leg);
                if(w.getHealth()>=before)
                    throw new AssertionError("Lost joint damage");
                w.setHealth(200);
                p.setHealth(20);
            });
            c.waitFor(m->m.level.getEntitiesOfClass(Widow.class,AREA,w->w.action()==Widow.Move.FLOOD && w.time()>65).size()==1,230);
            c.takeScreenshot("high_tide");
            server.runOnServer(s->{
                var end=s.getLevel(Level.END);
                var w=boss(end);
                var p=end.players().getFirst();
                if(!w.hurtServer(end,p.damageSources().playerAttack(p),22) || w.action()!=Widow.Move.FALL)
                    throw new AssertionError("Heart hit");
            });
            c.waitTicks(30);
            c.takeScreenshot("fall");
            // Watch the ground route through the second phase. Keep the stationary test subject alive.
            boolean climbed=false;
            for(int count=0;count<64;count++) {
                c.waitTicks(10);
                server.runOnServer(s->s.getLevel(Level.END).players().getFirst().setHealth(20));
                if(server.computeOnServer(s->boss(s.getLevel(Level.END)).wall()>.96f)) {
                    c.takeScreenshot("climb");
                    climbed=true;
                    break;
                }
            }
            if(!climbed)throw new AssertionError("Wall not reached");
            server.runOnServer(s->boss(s.getLevel(Level.END)).setHealth(120));
            c.waitFor(m->!m.level.getEntitiesOfClass(Widow.class,AREA,w->w.action()==Widow.Move.FLOOD).isEmpty(),240);
            c.waitTicks(28);
            server.runOnServer(s->boss(s.getLevel(Level.END)).setHealth(20));
            server.runOnServer(s->{
                var end=s.getLevel(Level.END);
                var p=end.players().getFirst();
                boss(end).hurtServer(end,p.damageSources().playerAttack(p),15);
                if(end.getBlockState(B).getValue(TidalBasin.OFFERINGS)!=16)throw new AssertionError("No reward");
                for(int i=0;i<36;i++) p.getInventory().setItem(i,new ItemStack(Items.STONE,64));
                TidalBasin.use(end,B,p,ItemStack.EMPTY);
                if(end.getBlockState(B).getValue(TidalBasin.OFFERINGS)!=16)throw new AssertionError("Full inventory");
                p.getInventory().clearContent();
            });
            c.waitTicks(30);
            c.takeScreenshot("return");
        }
        try(var restored=save.open()) {
            c.waitTicks(40);
            restored.getServer().runOnServer(s->{
                var end=s.getLevel(Level.END);
                var p=end.players().getFirst();
                TidalBasin.use(end,B,p,ItemStack.EMPTY);
                TidalBasin.use(end,B,p,ItemStack.EMPTY);
                if(p.getInventory().countItem(CORE)!=1 || end.getBlockState(B).getValue(TidalBasin.OFFERINGS)!=0)
                    throw new AssertionError("Reward on reload");
                System.out.println("One protected reward after reload");
                var anchor=O.above(3);
                for(int i=-2;i<=2;i++) for(int j=-2;j<=2;j++) if(Math.max(Math.abs(i),Math.abs(j))==2)
                    end.setBlockAndUpdate(anchor.offset(i,0,j),AETHERSTONE.defaultBlockState());
                end.setBlockAndUpdate(anchor,HEART.defaultBlockState());
                var core=p.getInventory().getItem(0);
                ((GaleHeart)HEART).useItemOn(core,end.getBlockState(anchor),end,anchor,p,
                        net.minecraft.world.InteractionHand.MAIN_HAND,null);
                if(!core.isEmpty() || !end.getBlockState(anchor).getValue(GaleHeart.ANCHORED))
                    throw new AssertionError("Failed to mount the core");
                p.teleportTo(O.getX()+5.5,O.getY()+12,O.getZ()+.5);
            });
            c.waitFor(m->m.player.onGround() && m.player.getY()==O.getY()+7,140);
            c.takeScreenshot("anchor");
            c.getInput().holdKeyFor(o->o.keyShift,12);
            c.waitFor(m->m.player.getY()<O.getY()+6,80);
            restored.getServer().runOnServer(s->{
                var end=s.getLevel(Level.END);
                var p=end.players().getFirst();
                var anchor=O.above(3);
                ((GaleHeart)HEART).useItemOn(ItemStack.EMPTY,end.getBlockState(anchor),end,anchor,p,
                        net.minecraft.world.InteractionHand.MAIN_HAND,null);
                if(p.getInventory().countItem(CORE)!=1 || end.getBlockState(anchor).getValue(GaleHeart.ANCHORED))
                    throw new AssertionError("Failed to retrieve the core");
                System.out.println("Anchor installed, supported, released and retrieved");
                end.setBlockAndUpdate(B,BASIN.defaultBlockState().setValue(TidalBasin.OFFERINGS,15));
                p.teleportTo(B.getX()+.5,82,B.getZ()-2.5);
                TidalBasin.use(end,B,p,ItemStack.EMPTY);
                if(Widow.summon(end,B))throw new AssertionError("Duplicate invocation");
                p.kill(end);
            });
            c.waitTicks(12);
            restored.getServer().runOnServer(s->{
                var end=s.getLevel(Level.END);
                if(!end.getEntitiesOfClass(Widow.class,AREA).isEmpty()
                        || end.getBlockState(B).getValue(TidalBasin.OFFERINGS)!=15 || !Widow.summon(end,B))
                    throw new AssertionError("Retry after death");
                System.out.println("No duplicate summon, retry still available after defeat");
            });
        }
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
