package hu.kovtamas.echoesofthevoid;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public final class HarbourTrial {
    private static final String END="execute in minecraft:the_end run ";
    private static final String TP=END+"tp @a ";
    public static void run(ClientGameTestContext c) {
        TestWorldSave save;
        var first=new BlockPos(1100,94,-78);
        try(var world=c.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> {
            s.setName("Eternal harbours");
            s.setAllowCommands(true);
            s.setSeed("2612");
        }).create()) {
            save=world.getWorldSave();
            var server=world.getServer();
            server.runCommand("gamemode spectator @a");
            server.runCommand("difficulty peaceful");
            server.runCommand(TP+"1100 120 -78 0 90");
            c.waitFor(m -> m.level!=null && m.level.dimension()==Level.END,600);
            c.runOnClient(m -> m.options.hideGui=true);
            server.runCommand(END+"forceload add 1100 -78");
            c.waitTicks(60);
            server.runOnServer(s -> {
                var end=s.getLevel(Level.END);
                if(!end.isLoaded(first) || !end.getBlockState(first).isAir()) throw new AssertionError("Early harbour");
                end.setBlockAndUpdate(first.east(),Blocks.DIAMOND_BLOCK.defaultBlockState());
            });
            server.runCommand(TP+"0 154 0 -90 25");
            server.runCommand("gamemode creative @a");
            server.runCommand("item replace entity @a armor.head with echoes_of_the_void:echo_lens");
            for(int i=0;i<100 && server.computeOnServer(s -> s.getLevel(Level.END).getDragons().isEmpty());i++)
                c.waitTicks(10);
            server.runCommand(END+"kill @e[type=minecraft:ender_dragon]");
            c.waitFor(m -> VoidCurrents.age(m.level.getGameTime())>=0,450);
            server.runCommand("gamemode spectator @a");
            c.waitTicks(295);
            c.takeScreenshot("eternal_ring");
            server.runOnServer(s -> {
                var end=s.getLevel(Level.END);
                if(!end.getBlockState(first).is(GardenContent.GLASS) || !end.getBlockState(first.east()).is(Blocks.DIAMOND_BLOCK))
                    throw new AssertionError("Loaded terminal or existing block lost");
            });
            server.runCommand(END+"forceload remove 1100 -78");
            for(var lane:EternalCurrent.LANES) {
                if(lane.loop()) continue;
                var tip=lane.points().getLast();
                var center=BlockPos.containing(tip.x(),94,tip.z());
                server.runCommand(TP+center.getX()+" 138 "+center.getZ()+" 0 90");
                c.waitFor(m -> m.level.getBlockState(center).is(lane.inbound()?GardenContent.PEARL:GardenContent.GLASS),300);
                c.waitTicks(22);
                server.runOnServer(s -> {
                    var end=s.getLevel(Level.END);
                    if(!end.getBlockState(center.above(34)).is(lane.inbound()?GardenContent.PEARL:GardenContent.GLASS))
                        throw new AssertionError("Missing keystone "+center);
                    for(int i=-34;i<=34;i++) {
                        var floor=BlockPos.containing(tip.x()+Math.cos(tip.heading())*i,94,tip.z()+Math.sin(tip.heading())*i);
                        if(end.getBlockState(floor).isAir() || !end.getBlockState(floor.above(6)).isAir())
                            throw new AssertionError("Runway at "+floor);
                    }
                    System.out.println("Harbour verified "+center);
                });
            }
            server.runCommand(TP+"1054 122 -100 -64 22");
            c.waitTicks(72);
            c.takeScreenshot("arrival");
            server.runCommand(TP+"1146 131 -102 63 29");
            server.runCommand("item replace entity @a armor.head with air");
            c.waitTicks(40);
            c.takeScreenshot("stonework");
            server.runCommand(TP+"1100.5 98 78.5 90 0");
            server.runCommand("item replace entity @a armor.head with echoes_of_the_void:echo_lens");
            server.runCommand("item replace entity @a armor.chest with minecraft:elytra");
            c.waitTicks(60);
            server.runCommand("gamemode survival @a");
            c.waitFor(m -> m.player.onGround() && m.player.getY()==95,100);
            c.takeScreenshot("runway");
            var input=c.getInput();
            input.holdKey(o -> o.keyUp);
            c.waitFor(m -> m.player.getY()<94.9,220);
            input.releaseKey(o -> o.keyUp);
            input.holdKeyFor(o -> o.keyJump,2);
            c.waitFor(m -> m.player.isFallFlying(),30);
            c.waitFor(m -> m.player.getX()<945,180);
            c.runOnClient(m -> {
                System.out.println("Flight home "+m.player.position());
                if(!m.player.isFallFlying() || m.player.getY()<88) throw new AssertionError("Failed to catch the lane");
            });
            server.runCommand("gamemode spectator @a");
            server.runCommand(TP+"1100 112 -78 0 90");
            c.waitFor(m -> m.level.getBlockState(first).is(GardenContent.GLASS),240);
            server.runOnServer(s -> {
                var end=s.getLevel(Level.END);
                if(!end.getBlockState(first).is(GardenContent.GLASS) || !end.removeBlock(first,false))
                    throw new AssertionError("Could not remove deck block");
            });
            c.waitFor(m -> m.level.getBlockState(first).isAir(),100);
            c.waitTicks(16);
        }
        try(var restored=save.open()) {
            c.waitTicks(65);
            restored.getServer().runOnServer(s -> {
                var end=s.getLevel(Level.END);
                if(!end.getBlockState(first).isAir() || !end.getBlockState(first.east()).is(Blocks.DIAMOND_BLOCK)
                        || !end.getBlockState(first.west()).is(GardenContent.GLASS))
                    throw new AssertionError("Terminal edits lost on reload");
            });
        }
    }
}
