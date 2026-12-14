package hu.kovtamas.echoesofthevoid;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class CrystalTrial {
    public static void run(ClientGameTestContext context) {
        try(var world=context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s->{
            s.setName("Crystal Test");
            s.setSeed("2612");
            s.setAllowCommands(true);
        }).create()) {
            var server=world.getServer();
            server.runCommand("gamemode creative @a");
            server.runCommand("tp @a 8 217 11 180 0");
            server.runCommand("gamerule minecraft:random_tick_speed 0");
            context.waitTicks(25);
            var bud=new BlockPos(8,220,8);
            server.runOnServer(s->{
                var level=s.overworld();
                level.setBlockAndUpdate(bud,GardenContent.SEED_OPAL.defaultBlockState());
                advance(level,bud,0);
            });
            server.runCommand("fill 6 200 6 10 200 10 echoes_of_the_void:aetherstone outline");
            server.runCommand("setblock 8 200 8 echoes_of_the_void:gale_heart");
            context.waitTicks(10);
            server.runOnServer(s->{
                var level=s.overworld();
                for(int n=1;n<=5;n++) advance(level,bud,n);
                level.setBlockAndUpdate(bud.below(10),Blocks.STONE.defaultBlockState());
                advance(level,bud,5);
                level.removeBlock(bud.below(10),false);
            });
            server.runCommand("setblock 8 199 8 minecraft:redstone_block");
            context.waitTicks(10);
            server.runOnServer(s->advance(s.overworld(),bud,5));
            server.runCommand("setblock 8 199 8 air");
            context.waitTicks(10);
            server.runOnServer(s->{
                var level=s.overworld();
                for(int n=6;n<=OpalBud.LIMIT;n++) advance(level,bud,n);
                advance(level,bud,OpalBud.LIMIT);
                var p=s.getPlayerList().getPlayers().getFirst();
                var tip=bud.below(OpalBud.LIMIT);
                level.getBlockState(tip).useWithoutItem(level,p,
                        new BlockHitResult(Vec3.atCenterOf(tip),Direction.DOWN,tip,false));
                if (!level.isEmptyBlock(tip) || p.getInventory().countItem(GardenContent.SHARD)!=1
                        || level.getBlockState(tip.above())!=Gravitite.segment(0))
                    throw new AssertionError("Failed to collect tip");
                advance(level,bud,OpalBud.LIMIT);
                level.removeBlock(bud,false);
                if(!level.isEmptyBlock(tip))throw new AssertionError("Unattached crystal");
                System.out.println("Gravitite growth, pause, support, limit and harvest passed");
            });
        }
    }

    private static void advance(ServerLevel level,BlockPos root,int size) {
        level.getBlockState(root).randomTick(level,root,level.getRandom());
        for(int n=1;n<=size;n++) if(level.getBlockState(root.below(n))!=Gravitite.segment(size-n))
            throw new AssertionError("Unexpected piece "+n+" at length "+size);
        if(!level.isEmptyBlock(root.below(size+1)))throw new AssertionError("Grew past "+size);
    }
}
