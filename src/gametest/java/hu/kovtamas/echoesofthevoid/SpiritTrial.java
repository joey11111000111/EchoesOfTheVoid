package hu.kovtamas.echoesofthevoid;

import java.util.Locale;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.level.Level;

public final class SpiritTrial {
    public static void run(ClientGameTestContext c) {
        String tp = "execute in minecraft:the_end run tp @a ";
        TestWorldSave save;
        try (var world=c.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> {
            s.setName("Peak spirits");
            s.setSeed("2612");
            s.setAllowCommands(true);
        }).create()) {
            save=world.getWorldSave();
            var server=world.getServer();
            server.runOnServer(s -> {
                var player=s.getPlayerList().getPlayers().getFirst();
                var recipes=s.getRecipeManager().getRecipes().stream()
                        .filter(r -> r.id().identifier().getNamespace().equals(EchoesOfTheVoid.MOD_ID)).toList();
                System.out.println("Preview recipes "+recipes.size());
                if(recipes.isEmpty() || recipes.stream().anyMatch(r -> !player.getRecipeBook().contains(r.id())))
                    throw new AssertionError("Incomplete recipe book");
            });
            server.runCommand("item replace entity @a armor.head with echoes_of_the_void:echo_lens");
            c.waitTicks(10);
            c.runOnClient(m -> m.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(m.player)));
            c.waitTicks(8);
            c.takeScreenshot("lens");
            c.runOnClient(m -> m.setScreen(null));
            server.runCommand("difficulty peaceful");
            server.runCommand("gamemode creative @a");
            server.runCommand("gamerule minecraft:spawn_mobs true");
            c.runOnClient(m -> m.options.hideGui=true);
            for (boolean roe : new boolean[]{true,false}) {
                server.runCommand("gamemode spectator @a");
                server.runCommand(tp+(roe ? "-1665 205 6970 0 15" : "-1665 117 6970 0 15"));
                c.waitFor(m -> m.level!=null && m.level.dimension()==Level.END && m.player!=null,600);
                c.waitTicks(45);
                server.runCommand("gamemode creative @a");
                String view=null;
                for(int attempt=0;attempt<12 && view==null;attempt++) {
                    c.waitTicks(30);
                    view=server.computeOnServer(s -> {
                        var end=s.getLevel(Level.END);
                        var player=s.getPlayerList().getPlayers().getFirst();
                        var animals=end.getEntitiesOfClass(PeakSpirit.class,player.getBoundingBox().inflate(76),
                                mob -> mob.roe()==roe);
                        if(animals.isEmpty())return null;
                        var mob=animals.getFirst();
                        System.out.println("Natural spirit "+mob.getType()+" at "+mob.position());
                        if(!end.getBiome(mob.blockPosition()).is(PeakFeature.KEY) || mob.getTarget()!=null
                                || end.canSeeSky(mob.blockPosition())!=roe)
                            throw new AssertionError("Wrong habitat");
                        double yaw=Math.toRadians(mob.getYRot()+45);
                        double distance=roe ? 3.6 : 2.45;
                        return String.format(Locale.ROOT,"%.3f %.3f %.3f %.3f 14",
                                mob.getX()-distance*Math.sin(yaw),mob.getY()+(roe?.2:-.55),
                                mob.getZ()+distance*Math.cos(yaw),mob.getYRot()+225);
                    });
                }
                if(view==null)throw new AssertionError("Missing natural "+(roe?"roe":"crab"));
                server.runCommand("gamemode spectator @a");
                server.runCommand(tp+view);
                c.waitTicks(8);
                c.takeScreenshot(roe?"roe":"crab");
            }
            // Let each animal walk a level, unobstructed stretch. Observe real client interpolation.
            server.runCommand(tp+"-1665 225 6970 0 12");
            server.runCommand("execute in minecraft:the_end run fill -1679 224 6968 -1650 224 6978 minecraft:end_stone");
            for (boolean roe : new boolean[]{true,false}) {
                int id=server.computeOnServer(s -> {
                    var end=s.getLevel(Level.END);
                    var mob=(roe?PeakSpirit.ROE:PeakSpirit.CRAB).create(end,net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                    mob.snapTo(-1669.5,225,6974.5,-90,0);
                    mob.removeAllGoals(g -> true);
                    end.addFreshEntity(mob);
                    mob.setOnGround(true);
                    if(!mob.getNavigation().moveTo(-1654,225,6974,1)) throw new AssertionError("Missing path");
                    return mob.getId();
                });
                c.waitFor(m -> m.level.getEntity(id) instanceof PeakSpirit a && a.getX()>-1666.5 && a.walkAnimation.speed()>.1,160);
                c.takeScreenshot(roe?"stride":"scuttle");
                c.waitTicks(3);
                c.takeScreenshot(roe?"stride2":"scuttle2");
                server.runOnServer(s -> s.getLevel(Level.END).getEntity(id).discard());
            }
            server.runCommand(tp+"-1665 117 6970 0 15");
            c.waitTicks(12);
        }
        try(var restored=save.open()) {
            c.waitTicks(35);
            restored.getServer().runOnServer(s -> {
                var player=s.getPlayerList().getPlayers().getFirst();
                if(player.level().getEntitiesOfClass(PeakSpirit.class,player.getBoundingBox().inflate(75)).isEmpty())
                    throw new AssertionError("Missing spirits on reload");
            });
        }
    }
}
