package hu.kovtamas.echoesofthevoid;

import java.util.Locale;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;

public final class ShipwrightTrial {
    private static final String TP="execute in minecraft:the_end run tp @a ";
    private static final AABB YARD=new AABB(-1650,65,6740,-1410,109,6900);

    public static void run(ClientGameTestContext c) {
        TestWorldSave save;
        try(var world=c.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> {
            s.setName("Shipwright");
            s.setSeed("2612");
            s.setAllowCommands(true);
        }).create()) {
            save=world.getWorldSave();
            var server=world.getServer();
            server.runCommand("difficulty peaceful");
            server.runCommand("gamemode spectator @a");
            server.runCommand(TP+"-1545 95 6822 0 0");
            c.waitFor(m -> m.level!=null && m.level.dimension()==Level.END,600);
            c.waitTicks(130);
            server.runOnServer(s -> {
                var end = s.getLevel(Level.END);
                var range = PeakRoutes.at(-1545, 6822);
                var cabin = Shipyard.station(range, 70, 172, 0);
                int found = 0;
                for (int y = 70 + 5; y <= 83 + 5; y++) {
                    var pos = cabin.atY(y);
                    if (!(end.getBlockEntity(pos) instanceof ChestBlockEntity chest)) continue;
                    if (!end.getBiome(pos).is(PeakFeature.KEY) || !Shipyard.CABIN.equals(chest.getLootTable())
                            || !end.isEmptyBlock(pos.above()) || chest.isEmpty())
                        throw new AssertionError("Invalid shipyard chest at " + pos);
                    found++;
                }
                if (found != 1) throw new AssertionError("Expected one cabin chest at " + cabin + ", found " + found);
            });
            String approach=server.computeOnServer(s -> {
                var end=s.getLevel(Level.END);
                var crew=end.getEntitiesOfClass(Shipwright.class,YARD);
                for(var w:crew)System.out.println("Workstation "+w.position()+" yaw "+w.getYRot());
                if(crew.size()!=3)throw new AssertionError("Expected three shipwrights, got "+crew.size());
                var w=crew.stream().filter(a -> (a.getUUID().getMostSignificantBits()&3)==2).findFirst().orElseThrow();
                var dir=w.getLookAngle();
                return String.format(Locale.ROOT,"%.3f %.3f %.3f %.3f 13",w.getX()+dir.x*2.6,w.getY(),
                        w.getZ()+dir.z*2.6,w.getYRot()+180);
            });
            server.runCommand(TP+approach);
            server.runCommand("gamemode survival @a");
            var untouched=new ItemStack(Items.ELYTRA);
            untouched.set(DataComponents.CUSTOM_NAME,Component.literal("Returning Tide"));
            server.runOnServer(s -> {
                var p=s.getPlayerList().getPlayers().getFirst();
                var wings=untouched.copy();
                wings.setDamageValue(310);
                p.setItemSlot(EquipmentSlot.CHEST,wings);
            });
            c.waitTicks(20);
            c.runOnClient(m -> m.gui.getChat().clearMessages(false));
            c.takeScreenshot("worker");
            open(c);
            c.takeScreenshot("without_payment");
            c.runOnClient(m -> m.screen.onClose());
            c.waitTicks(6);
            server.runCommand("give @a echoes_of_the_void:gravitite_shard 2");
            c.waitTicks(10);
            open(c);
            c.takeScreenshot("quote");
            c.clickScreenButton("Cancel");
            c.waitTicks(6);
            open(c);
            server.runOnServer(s -> {
                var p=s.getPlayerList().getPlayers().getFirst();
                if(p.getInventory().countItem(GardenContent.SHARD)!=2 || !p.getItemBySlot(EquipmentSlot.CHEST).isDamaged())
                    throw new AssertionError("Cancellation changed items");
                // Swap in an identical pair while the offer is open.
                p.setItemSlot(EquipmentSlot.CHEST,p.getItemBySlot(EquipmentSlot.CHEST).copy());
            });
            c.clickScreenButton("Repair fully");
            c.waitFor(m -> m.screen==null,80);
            c.waitTicks(6);
            server.runOnServer(s -> {
                var p=s.getPlayerList().getPlayers().getFirst();
                if(p.getInventory().countItem(GardenContent.SHARD)!=2 || !p.getItemBySlot(EquipmentSlot.CHEST).isDamaged())
                    throw new AssertionError("Stale offer accepted");
            });
            open(c);
            c.clickScreenButton("Repair fully");
            c.waitFor(m -> m.screen==null && !m.player.getItemBySlot(EquipmentSlot.CHEST).isDamaged(),80);
            c.waitTicks(8);
            open(c);
            c.takeScreenshot("repaired");
            c.runOnClient(m -> m.screen.onClose());
            c.waitTicks(5);
            server.runOnServer(s -> {
                var p=s.getPlayerList().getPlayers().getFirst();
                if(!ItemStack.matches(untouched,p.getItemBySlot(EquipmentSlot.CHEST)) || p.getInventory().countItem(GardenContent.SHARD)!=1)
                    throw new AssertionError("Unexpected charge or damaged wings");
            });
        }
        try(var restored=save.open()) {
            c.waitTicks(100);
            restored.getServer().runOnServer(s -> {
                if(s.getLevel(Level.END).getEntitiesOfClass(Shipwright.class,YARD).size()!=3)
                    throw new AssertionError("Crew missing or duplicated on reload");
            });
        }
    }

    private static void open(ClientGameTestContext c) {
        c.getInput().holdKeyFor(o -> o.keyUse,2);
        c.waitFor(m -> m.screen instanceof MendingScreen,60);
        c.waitTicks(6);
    }
}
