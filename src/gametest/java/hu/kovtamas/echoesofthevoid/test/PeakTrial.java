package hu.kovtamas.echoesofthevoid.test;

import hu.kovtamas.echoesofthevoid.PeakFeature;
import hu.kovtamas.echoesofthevoid.CrystalTrial;
import hu.kovtamas.echoesofthevoid.WindField;
import java.util.Locale;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

final class PeakTrial {
    static final boolean RANGE=Boolean.getBoolean("echoes.rangeTrial");
    static final boolean YARD=Boolean.getBoolean("echoes.yardTrial");
    static final String END="execute in minecraft:the_end run ";
    static final String START=END+(RANGE?"tp @a -1591.5 138 6709.5 0 5":"tp @a -1661.5 116 6780.5 -20 1");
    static void run(ClientGameTestContext context) {
        WindFieldTest.main(new String[0]);
        TestWorldSave save;
        try (var world=context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s->{
            s.setName(YARD ? "Inverted Peaks IV" : RANGE ? "Inverted Peaks III" :
                    Boolean.getBoolean("echoes.shoreTrial") ? "Inverted Peaks II" : "Inverted Peaks");
            s.setSeed("2612");
            s.setAllowCommands(true);
        }).create()) {
            save=world.getWorldSave();
            var server=world.getServer();
            hu.kovtamas.echoesofthevoid.Victory.unlock(context,server);
            server.runCommand("difficulty peaceful");
            server.runCommand("gamerule minecraft:keep_inventory true");
            server.runCommand("gamerule minecraft:fall_damage false");
            server.runCommand("gamemode spectator @a");
            server.runCommand(END+"tp @a -1588 109 6875 0 0");
            context.waitFor(c->c.level!=null && c.level.dimension()==Level.END && c.player!=null,1200);
            context.runOnClient(c->{
                c.options.hideGui=true;
                c.options.renderDistance().set(RANGE?22:16);
                c.options.broadcastOptions();
            });
            context.waitTicks(245);
            context.takeScreenshot("gate");
            server.runOnServer(s->{
                var end=s.getLevel(Level.END);
                var center=new BlockPos(-1588,108,6991);
                System.out.println("Peak gate biome "+end.getBiome(center));
                if (!end.getBiome(center).is(PeakFeature.KEY) || !end.isEmptyBlock(center)
                        || end.isEmptyBlock(center.above(56))) throw new AssertionError("Natural gate missing");
                int paving=0;
                for(int x=-1494;x<=-1468;x++) for(int y=70;y<=89;y++)
                    if(end.getBlockState(new BlockPos(x,y,6882)).is(Blocks.END_STONE_BRICKS)) paving++;
                if(paving==0) throw new AssertionError("Missing curved bridge");
                int upper=end.getHeight(Heightmap.Types.WORLD_SURFACE,-1588,6991);
                int lower=end.getHeight(Heightmap.Types.WORLD_SURFACE,-1493,6799);
                System.out.println("Plateau heights "+upper+" / "+lower);
                CrystalTrial.checkGrotto(end);
                if(lower<55 || upper-lower<100 || upper-lower>150)
                    throw new AssertionError("Missing second island level");
                if(RANGE) {
                    // The permanent stream cuts across the centre of the northern crescent.
                    for(int[] at:new int[][]{{-1816,6850},{-1350,6840},{-1804,7205},{-1415,7280},{-1752,6624}}) {
                        var p=new BlockPos(at[0],110,at[1]);
                        end.getChunkAt(p);
                        int height=end.getHeight(Heightmap.Types.WORLD_SURFACE,p.getX(),p.getZ());
                        System.out.println("Outer ridge "+p+" altitude "+height);
                        if(!end.getBiome(p).is(PeakFeature.KEY) || height<90)
                            throw new AssertionError("Missing outer ridge "+p);
                    }
                }
                var lane=WindField.stream(-4,17,0);
                for(int d=-110;d<=110;d+=3) for(int du=-24;du<=24;du+=4) for(int dy=-24;dy<=24;dy+=4) {
                    if(du*du+dy*dy>24*24) continue;
                    double t=lane.length()/2+d;
                    var sample=BlockPos.containing(lane.xAt(t)-lane.dz()*du,lane.y()+dy,lane.zAt(t)+lane.dx()*du);
                    if(!end.isEmptyBlock(sample)) throw new AssertionError("Obstructed gate "+sample);
                }
            });
            server.runCommand(END+"tp @a -1545 113 6834 -27 13");
            context.waitTicks(96);
            context.takeScreenshot("harbour");
            if(YARD) {
                server.runCommand(END+"tp @a -1587 103 6777 -37 15");
                context.waitTicks(44);
                context.takeScreenshot("yard");
                server.runCommand(END+"tp @a -1525 88 6862 158 8");
                context.waitTicks(35);
                context.takeScreenshot("hull");
                server.runOnServer(s->{
                    var end=s.getLevel(Level.END);
                    int mast=0,chains=0;
                    var p=new BlockPos.MutableBlockPos();
                    for(int x=-1550;x<=-1522;x++)for(int z=6800;z<=6840;z++)for(int y=85;y<107;y++){
                        var block=end.getBlockState(p.set(x,y,z));
                        if(block.is(Blocks.PURPUR_PILLAR) && y>97)mast++;
                        if(block.is(Blocks.IRON_CHAIN))chains++;
                    }
                    if(mast<4 || chains<3)throw new AssertionError("Missing shipyard mast or hoist");
                });
            }
            server.runCommand(END+"tp @a -1491.5 79 6843.5 -12 -3");
            context.waitTicks(45);
            context.takeScreenshot("deck");
            server.runCommand(END+"tp @a -1595 236 6892 4 25");
            context.waitTicks(50);
            context.takeScreenshot("plateau");
            server.runCommand(END+"tp @a -1679 122 6937 -24 4");
            context.waitTicks(50);
            context.takeScreenshot("grotto");
            server.runCommand(END+"tp @a -1662 85 6780 -23 -6");
            context.waitTicks(100);
            context.takeScreenshot("range");
            if(RANGE) {
                server.runCommand(END+"tp @a -1591 138 6709 0 5");
                context.waitTicks(90);
                context.takeScreenshot("sea");
                server.runCommand(END+"tp @a -1670 95 6846 89 -9");
                context.waitTicks(46);
                context.takeScreenshot("cliff");
            }
            fly(context,server,-4,17);
            server.runCommand("gamemode spectator @a");
            context.runOnClient(c->{c.options.renderDistance().set(6); c.options.broadcastOptions();});
            fly(context,server,-22,24);
            server.runCommand("gamemode spectator @a");
            server.runCommand(START);
            context.waitFor(c->c.player.getZ()<6782 && c.player.isSpectator(),200);
            context.waitTicks(55);
            if(RANGE) {
                server.runCommand(END+"fill -1595 137 6706 -1589 137 6711 echoes_of_the_void:strandstone");
                server.runCommand(END+"fill -1592 137 6706 -1592 137 6711 echoes_of_the_void:tideglass");
                server.runCommand(END+"spawnpoint @a -1592 138 6709 0 5");
            } else {
                server.runCommand(END+"fill -1665 115 6777 -1659 115 6782 echoes_of_the_void:strandstone");
                server.runCommand(END+"fill -1662 115 6777 -1662 115 6782 echoes_of_the_void:tideglass");
                server.runCommand(END+"spawnpoint @a -1662 116 6780 -20 1");
            }
            context.runOnClient(c->{c.options.renderDistance().set(RANGE?22:16); c.options.broadcastOptions();});
            server.runCommand("give @a echoes_of_the_void:echo_lens");
            server.runCommand("item replace entity @a armor.feet with echoes_of_the_void:drift_boots");
            server.runCommand("item replace entity @a armor.chest with minecraft:elytra");
            for (String item:new String[]{"minecraft:firework_rocket 64","minecraft:diamond_pickaxe",
                    "echoes_of_the_void:strandstone 64","minecraft:crafting_table","minecraft:chest 2",
                    "echoes_of_the_void:aetherstone 144","echoes_of_the_void:gale_heart",
                    "echoes_of_the_void:gale_crystal","minecraft:firework_rocket 64"})
                server.runCommand("give @a "+item);
            if(Boolean.getBoolean("echoes.shoreTrial")) {
                server.runCommand("give @a echoes_of_the_void:budding_opal 3");
                server.runCommand("give @a minecraft:purpur_block 4");
            }
            server.runCommand(START);
            server.runCommand("gamemode survival @a");
            context.waitFor(c->!c.player.isSpectator() && c.player.onGround() && c.player.getY()==(RANGE?138:116),200);
            context.waitTicks(RANGE?345:220);
            context.takeScreenshot("approach");
            context.runOnClient(c->c.options.hideGui=false);
        }
        try(var restored=save.open()){
            restored.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                if(p.level().dimension()!=Level.END ||
                        (RANGE?p.distanceToSqr(-1591.5,138,6709.5):p.distanceToSqr(-1661.5,116,6780.5))>2
                        || !p.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)
                        || p.getRespawnConfig()==null || !p.getRespawnConfig().forced())
                    throw new AssertionError("Lost flight start");
            });
        }
    }

    private static void fly(ClientGameTestContext context, TestServerContext server,int i,int j){
        var s=WindField.stream(i,j,0);
        double start=s.length()/2-168;
        server.runCommand(END+String.format(Locale.ROOT,"tp @a %.3f %.3f %.3f %.3f 0",
                s.xAt(start),s.y()+2,s.zAt(start),Math.toDegrees(s.heading(start))-90));
        server.runCommand("item replace entity @a armor.chest with minecraft:elytra");
        context.waitFor(c->c.player.distanceToSqr(s.xAt(start),s.y()+2,s.zAt(start))<1,200);
        context.waitFor(c->c.level.hasChunkAt(BlockPos.containing(s.xAt(start),s.y(),s.zAt(start))),600);
        context.waitTicks(25);
        server.runCommand("gamemode survival @a");
        context.waitFor(c->!c.player.isSpectator() && c.player.getDeltaMovement().y<-.15,100);
        context.getInput().holdKeyFor(o->o.keyJump,2);
        context.waitFor(c->c.player.isFallFlying(),30);
        context.waitFor(c->{
            var p=c.player;
            double d=s.along(p.getX(),p.getZ());
            double dx=s.xAt(d+38)-p.getX()-9*p.getDeltaMovement().x;
            double dz=s.zAt(d+38)-p.getZ()-9*p.getDeltaMovement().z;
            p.setYRot((float)Math.toDegrees(Math.atan2(-dx,dz)));
            if (!p.isFallFlying() || Math.abs(p.getY()-s.y())>5)
                throw new AssertionError("Lost passage at "+p.position());
            return d>start+340;
        },500);
        context.runOnClient(c->System.out.println("Through Inverted Peaks at "+c.player.position()));
    }
}
