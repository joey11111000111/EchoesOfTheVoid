package hu.kovtamas.echoesofthevoid;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static hu.kovtamas.echoesofthevoid.GardenContent.*;
import static hu.kovtamas.echoesofthevoid.AnchorRules.*;

public final class MobilityTrial {
    private static void boots(TestServerContext server,int level,boolean wear) {
        server.runOnServer(s->{
            var p=s.getPlayerList().getPlayers().getFirst();
            var stack=new ItemStack(BOOTS);
            var enchant=s.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(id("updraft")).orElseThrow();
            if(!enchant.value().isSupportedItem(stack)) throw new AssertionError("Unsupported boots");
            stack.enchant(enchant,level);
            if(wear) p.setItemSlot(EquipmentSlot.FEET,stack);
            else p.addItem(stack);
        });
    }

    public static boolean matchesSpireBase(Level level, BlockPos heart, int tier, int depth) {
        for (var column : WindSpire.columns(level)) {
            if (!column.pos().equals(heart)) continue;
            if (column.tier() != tier || tier == 0) return false;
            // Sample beside the widest foundation, inside the full-strength radius.
            var base = Vec3.atBottomCenterOf(heart.below(depth)).add(6, 0, 0);
            return column.strength(base) > .99 && column.strength(base.add(0,-.001,0)) == 0;
        }
        return tier == 0;
    }

    public static void equip(TestServerContext server){
        boots(server,2,true);
        boots(server,1,false);
        boots(server,3,false);
        server.runCommand("give @a echoes_of_the_void:drift_boots");
    }

    public static void run(ClientGameTestContext c,TestServerContext server){
        var input=c.getInput();
        for(int level=1;level<=3;level++){
            boots(server,level,true);
            int expected=level;
            c.waitFor(mc->AirMovement.updraft(mc.player)==expected && mc.player.onGround(),60);
            input.holdKeyFor(o->o.keyJump,24);
            double high=c.computeOnClient(mc->mc.player.getY());
            c.waitTicks(10);
            double drop=high-c.computeOnClient(mc->mc.player.getY());
            System.out.println("Updraft "+level+" peak "+high+" idle drop "+drop);
            if(Math.abs(high-116-24*.15*level)>1.1 || drop<.3 || drop>1)
                throw new AssertionError("Unexpected Updraft motion");
            input.holdKey(o->o.keyShift);
            c.waitFor(mc->mc.player.onGround(),25);
            input.releaseKey(o->o.keyShift);
            c.waitTicks(6);
        }
        server.runCommand("item replace entity @a armor.feet with air");
        server.runCommand("item replace entity @a armor.chest with air");
        var pos=new BlockPos(12,115,10);
        server.runOnServer(s->{
            var p=s.getPlayerList().getPlayers().getFirst();
            var world=s.overworld();
            world.setBlockAndUpdate(pos,EBB.defaultBlockState());
            var tank=(EbbCore.Reservoir)world.getBlockEntity(pos);
            tank.setItem(0,new ItemStack(SHARD,32));
            p.openMenu(tank);
            var menu=p.containerMenu;
            if(menu.clickMenuButton(p,choice(4,4)) || !menu.clickMenuButton(p,choice(3,1))
                    || !menu.clickMenuButton(p,choice(1,1)) || !tank.isEmpty())
                throw new AssertionError("Ebb purchase validation");
            tank.setItem(0,new ItemStack(SHARD,33));
            if(!menu.clickMenuButton(p,choice(1,4)) || tank.countItem(SHARD)!=9
                    || !menu.clickMenuButton(p,choice(4,4)) || menu.clickMenuButton(p,17) || menu.clickMenuButton(p,-1)
                    || !menu.clickMenuButton(p,0) || !menu.clickMenuButton(p,choice(4,4)) || tank.countItem(SHARD)!=1)
                throw new AssertionError("Ebb upgrade charge");
        });
        c.waitFor(mc->mc.screen instanceof EbbScreen && AirMovement.hovering(mc.player),80);
        c.waitTicks(5);
        c.takeScreenshot("ebb_menu");
        server.runOnServer(s->s.getPlayerList().getPlayers().getFirst().closeContainer());
        c.waitFor(mc->mc.screen==null,60);
        server.runCommand("item replace entity @a armor.head with echoes_of_the_void:echo_lens");
        c.waitTicks(8);
        c.takeScreenshot("anchor_inside");
        server.runCommand("tp @a 12.5 120 -3.5 180 24");
        c.waitTicks(10);
        c.takeScreenshot("anchor_near");
        server.runCommand("tp @a 9.5 116 10.5 180 0");
        server.runCommand("item replace entity @a armor.head with air");
        c.waitTicks(8);
        input.holdKeyFor(o->o.keyJump,20);
        c.waitTicks(4);
        double height=c.computeOnClient(mc->mc.player.getY());
        c.waitTicks(25);
        if(height<119 || Math.abs(c.computeOnClient(mc->mc.player.getY())-height)>.01)
            throw new AssertionError("Ebb hover "+height);
        input.holdKeyFor(o->o.keyShift,6);
        c.waitFor(mc->mc.player.getY()<height-1,15);
        server.runOnServer(s->s.overworld().setBlockAndUpdate(pos.east(),Blocks.REDSTONE_BLOCK.defaultBlockState()));
        c.waitFor(mc->!AirMovement.hovering(mc.player) && mc.player.onGround(),60);
        server.runOnServer(s->s.overworld().setBlockAndUpdate(pos.east(),NACRE.defaultBlockState()));
        c.waitFor(mc->AirMovement.hovering(mc.player),40);
        server.runOnServer(s->{
            var world=s.overworld();
            var tank=(EbbCore.Reservoir)world.getBlockEntity(pos);
            if(tank.countItem(SHARD)!=1 || tank.data[PAID_HORIZONTAL]!=4 || tank.data[PAID_VERTICAL]!=4
                    || tank.data[HORIZONTAL]!=4 || tank.data[VERTICAL]!=4)
                throw new AssertionError("Redstone changed settings or inventory");
            tank.clearContent();
            world.setBlockAndUpdate(pos,NACRE.defaultBlockState());
            world.setBlockAndUpdate(pos,EBB.defaultBlockState());
            if(((EbbCore.Reservoir)world.getBlockEntity(pos)).data[PAID_HORIZONTAL]!=0)
                throw new AssertionError("Purchase survived replacement");
            world.setBlockAndUpdate(pos,NACRE.defaultBlockState());
        });
        c.waitFor(mc->!AirMovement.hovering(mc.player),40);
        System.out.println("Ebb upgrade, hover, descent, redstone, reset OK");
        server.runCommand("item replace entity @a armor.feet with echoes_of_the_void:drift_boots");
    }
}
