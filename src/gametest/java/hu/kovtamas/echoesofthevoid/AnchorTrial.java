package hu.kovtamas.echoesofthevoid;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import static hu.kovtamas.echoesofthevoid.AnchorRules.*;
import static hu.kovtamas.echoesofthevoid.GardenContent.*;

/** Exercise the real menu and the client field without setting up a duel. */
public final class AnchorTrial {
    public static void run(ClientGameTestContext c) {
        try (var world=c.worldBuilder().create()) {
            var server=world.getServer();
            server.runCommand("gamemode survival @a");
            c.waitFor(m->m.player!=null && m.player.onGround() && m.screen==null,200);
            BlockPos pos=c.computeOnClient(m->m.player.blockPosition().below());
            server.runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                p.level().setBlockAndUpdate(pos,EBB.defaultBlockState());
                var tank=(EbbCore.Reservoir)p.level().getBlockEntity(pos);
                if(tank.getContainerSize()!=1) throw new AssertionError("Expected one shard slot");
                p.getInventory().setItem(9,new ItemStack(SHARD,64));
                p.openMenu(tank);
            });
            c.waitFor(m->m.screen instanceof EbbScreen screen && screen.getMenu().getSlot(1).hasItem(),100);
            c.waitTicks(4);
            c.takeScreenshot("anchor_empty");
            c.runOnClient(m->{
                var menu=((EbbScreen)m.screen).getMenu();
                if(menu.slots.size()!=37) throw new AssertionError("Slot count");
                m.gameMode.handleContainerInput(menu.containerId,1,0,ContainerInput.QUICK_MOVE,m.player);
                m.getLanguageManager().setSelected("hu_hu");
                m.getLanguageManager().onResourceManagerReload(m.getResourceManager());
            });
            press(c,6); // 32 wide, 8 high
            c.waitTicks(5);
            c.takeScreenshot("anchor_wide");
            press(c,8);
            check(c,pos,4,1,24);
            press(c,7); // Only the height changes.
            c.waitTicks(4);
            press(c,8);
            check(c,pos,4,4,0);
            press(c,0);
            c.waitTicks(4);
            press(c,8);
            check(c,pos,1,4,0);
            c.takeScreenshot("anchor_tall");
            server.runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                if(!EbbCore.contains(p) || !EbbCore.fields(p.level()).contains(bounds(pos,1,4)))
                    throw new AssertionError("Server field");
                p.level().setBlockAndUpdate(pos.east(),Blocks.REDSTONE_BLOCK.defaultBlockState());
            });
            c.waitFor(m->!EbbCore.contains(m.player) && ((EbbScreen)m.screen).getMenu().data[LOCKED]==1,60);
            c.waitTicks(4);
            c.takeScreenshot("anchor_locked");
            server.runOnServer(s->s.overworld().setBlockAndUpdate(pos.east(),Blocks.AIR.defaultBlockState()));
            check(c,pos,1,4,0);
            press(c,9);
            c.waitFor(m->!EbbCore.contains(m.player) && ((EbbScreen)m.screen).getMenu().data[HORIZONTAL]==0,60);
            press(c,8);
            check(c,pos,1,4,0);
            server.runOnServer(s->s.getPlayerList().getPlayers().getFirst().closeContainer());
            server.runCommand("effect give @a minecraft:regeneration 120");
            c.waitFor(m->m.screen==null && AnchorIndicator.at(m.player)==AnchorIndicator.STEADY
                    && !m.player.getActiveEffects().isEmpty(),60);
            c.runOnClient(m->{ m.getToastManager().clear(); m.gui.getChat().clearMessages(false); });
            c.waitTicks(3);
            c.takeScreenshot("anchor_active");
            server.runOnServer(s->s.getPlayerList().getPlayers().getFirst()
                    .teleportTo(pos.getX()+3.5,pos.getY()+3,pos.getZ()+.5));
            c.waitFor(m->AnchorIndicator.at(m.player)==AnchorIndicator.EDGE && m.gui.getGuiTicks()%20==9,60);
            c.takeScreenshot("anchor_dim");
            c.waitFor(m->m.gui.getGuiTicks()%20==19,40);
            c.takeScreenshot("anchor_bright");
            server.runCommand("item replace entity @a weapon.mainhand with minecraft:diamond_pickaxe");
            c.waitFor(m->m.player.getMainHandItem().is(Items.DIAMOND_PICKAXE) && !m.player.onGround(),60);
            c.runOnClient(m->checkMining(m.player));
            server.runOnServer(s->checkMining(s.getPlayerList().getPlayers().getFirst()));
            c.runOnClient(m->m.setScreen(new InventoryScreen(m.player)));
            c.waitTicks(4);
            c.takeScreenshot("anchor_inventory");
            c.runOnClient(m->m.screen.onClose());
            server.runOnServer(s->s.getPlayerList().getPlayers().getFirst()
                    .teleportTo(pos.getX()+4,pos.getY()+3,pos.getZ()+.5));
            c.waitFor(m->m.screen==null && AnchorIndicator.at(m.player)==AnchorIndicator.HIDDEN,60);
            c.takeScreenshot("anchor_outside");
            server.runOnServer(s->s.getPlayerList().getPlayers().getFirst()
                    .teleportTo(pos.getX()+3.99,pos.getY()+3,pos.getZ()+.5));
            c.waitFor(m->AnchorIndicator.at(m.player)==AnchorIndicator.EDGE,60);
            server.runOnServer(s->s.overworld().setBlockAndUpdate(pos,Blocks.STONE.defaultBlockState()));
            c.waitFor(m->!EbbCore.contains(m.player) && AnchorIndicator.at(m.player)==AnchorIndicator.HIDDEN,60);
        }
    }

    private static void checkMining(Player p) {
        if (p.onGround() || !p.getMainHandItem().is(Items.DIAMOND_PICKAXE))
            throw new AssertionError("Expected airborne player with pickaxe");
        for (var block : new net.minecraft.world.level.block.Block[]{Blocks.STONE, Blocks.DIRT}) {
            var state = block.defaultBlockState();
            if (p.getDestroySpeed(state) != p.getMainHandItem().getDestroySpeed(state))
                throw new AssertionError("Anchor mining penalty on " + block);
        }
    }

    private static void press(ClientGameTestContext c,int index) {
        c.runOnClient(m->{
            var b=m.screen.children().stream().filter(Button.class::isInstance)
                    .map(Button.class::cast).toList().get(index);
            if(!b.active) throw new AssertionError("Inactive button "+b.getMessage().getString());
            b.onPress(null);
        });
    }

    private static void check(ClientGameTestContext c,BlockPos pos,int xz,int y,int left) {
        var box=bounds(pos,xz,y);
        c.waitFor(m->m.screen instanceof EbbScreen screen && EbbCore.fields(m.level).contains(box)
                && screen.getMenu().getSlot(0).getItem().getCount()==left
                && screen.getMenu().data[HORIZONTAL]==xz && screen.getMenu().data[VERTICAL]==y,80);
        c.waitTicks(3);
    }
}
