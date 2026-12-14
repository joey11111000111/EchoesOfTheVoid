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
    static final String END="execute in minecraft:the_end run ";
    static final String START=END+"tp @a -1661.5 116 6780.5 -20 1";
    static void run(ClientGameTestContext context) {
        WindFieldTest.main(new String[0]);
        TestWorldSave save;
        try (var world=context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s->{
            s.setName(RANGE ? "Inverted Peaks III" :
                    Boolean.getBoolean("echoes.shoreTrial") ? "Inverted Peaks II" : "Inverted Peaks");
            s.setSeed("2612");
            s.setAllowCommands(true);
        }).create()) {
            save=world.getWorldSave();
            var server=world.getServer();
            server.runCommand("difficulty peaceful");
            server.runCommand("gamerule minecraft:keep_inventory true");
            server.runCommand("gamerule minecraft:fall_damage false");
            server.runCommand("gamemode spectator @a");
            server.runCommand(END+"tp @a -1588 109 6875 0 0");
            context.waitFor(c->c.level!=null && c.level.dimension()==Level.END && c.player!=null,1200);
            context.runOnClient(c->{
                c.options.hideGui=true;
                c.options.renderDistance().set(16);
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
                boolean deck=false;
                for(int y=70;y<=84;y++)
                    if(end.getBlockState(new BlockPos(-1493,y,6882)).is(Blocks.END_STONE_BRICKS)) deck=true;
                if(!deck)throw new AssertionError("Missing ancient bridge");
                int upper=end.getHeight(Heightmap.Types.WORLD_SURFACE,-1588,6991);
                int lower=end.getHeight(Heightmap.Types.WORLD_SURFACE,-1493,6799);
                System.out.println("Plateau heights "+upper+" / "+lower);
                CrystalTrial.checkGrotto(end);
                if(lower<55 || upper-lower<100 || upper-lower>150)
                    throw new AssertionError("Missing second island level");
                var lane=WindField.stream(-4,17,0);
                for(int d=-110;d<=110;d+=3) for(int du=-24;du<=24;du+=4) for(int dy=-24;dy<=24;dy+=4) {
                    if(du*du+dy*dy>24*24) continue;
                    double t=lane.length()/2+d;
                    var sample=BlockPos.containing(lane.xAt(t)-lane.dz()*du,lane.y()+dy,lane.zAt(t)+lane.dx()*du);
                    if(!end.isEmptyBlock(sample)) throw new AssertionError("Obstructed gate "+sample);
                }
            });
            server.runCommand(END+"tp @a -1545 78 6834 -27 -7");
            context.waitTicks(96);
            context.takeScreenshot("harbour");
            server.runCommand(END+"tp @a -1493.5 78 6848.5 0 3");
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
            fly(context,server,-4,17);
            server.runCommand("gamemode spectator @a");
            context.runOnClient(c->{c.options.renderDistance().set(6); c.options.broadcastOptions();});
            fly(context,server,-22,24);
            server.runCommand("gamemode spectator @a");
            server.runCommand(START);
            context.waitFor(c->c.player.getZ()<6782 && c.player.isSpectator(),200);
            context.waitTicks(55);
            server.runCommand(END+"fill -1665 115 6777 -1659 115 6782 echoes_of_the_void:strandstone");
            server.runCommand(END+"fill -1662 115 6777 -1662 115 6782 echoes_of_the_void:tideglass");
            server.runCommand(END+"spawnpoint @a -1662 116 6780 -20 1");
            context.runOnClient(c->{c.options.renderDistance().set(16); c.options.broadcastOptions();});
            server.runCommand("give @a echoes_of_the_void:echo_lens");
            server.runCommand("item replace entity @a armor.feet with echoes_of_the_void:drift_boots");
            server.runCommand("item replace entity @a armor.chest with minecraft:elytra");
            for (String item:new String[]{"minecraft:firework_rocket 64","minecraft:diamond_pickaxe",
                    "echoes_of_the_void:strandstone 64","minecraft:crafting_table","minecraft:chest 2",
                    "echoes_of_the_void:aetherstone 32","echoes_of_the_void:gale_heart","minecraft:firework_rocket 64"})
                server.runCommand("give @a "+item);
            if(Boolean.getBoolean("echoes.shoreTrial")) {
                server.runCommand("give @a echoes_of_the_void:budding_opal 3");
                server.runCommand("give @a minecraft:purpur_block 4");
            }
            server.runCommand(START);
            server.runCommand("gamemode survival @a");
            context.waitFor(c->!c.player.isSpectator() && c.player.onGround() && c.player.getY()==116,200);
            context.waitTicks(220);
            context.takeScreenshot("approach");
            context.runOnClient(c->c.options.hideGui=false);
        }
        try(var restored=save.open()){
            restored.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                if(p.level().dimension()!=Level.END || p.distanceToSqr(-1661.5,116,6780.5)>2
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
