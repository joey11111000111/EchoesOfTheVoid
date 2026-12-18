package hu.kovtamas.echoesofthevoid;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class CrystalTrial {
    public static void checkGrotto(ServerLevel end) {
        int tips=0, roots=0, blooms=0, longest=0;
        var pos=new BlockPos.MutableBlockPos();
        for(int x=-1712;x<-1616;x++) for(int z=6936;z<7016;z++) {
            var chunk=end.getChunk(x>>4,z>>4);
            int length=0;
            for(int y=212;y>=28;y--) {
                var state=chunk.getBlockState(pos.set(x,y,z));
                if(state.is(GardenContent.BELL)) blooms++;
                if(state.is(GardenContent.SEED_OPAL)) roots++;
                length=state.is(GardenContent.CRYSTAL) ? length+1 : 0;
                if(state==Gravitite.segment(0)) {
                    tips++;
                    longest=Math.max(longest,length);
                }
            }
        }
        System.out.println("Grotto sample roots "+roots+" tips "+tips+" longest "+longest+" blooms "+blooms);
        if(roots==0 || tips==0 || longest<5 || blooms==0) throw new AssertionError("Barren grotto and plateau");
    }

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
            server.runCommand("setblock 8 200 8 echoes_of_the_void:gale_heart[mounted=true]");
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
                var heart = new BlockPos(8, 200, 8);
                level.destroyBlock(heart, true);
                var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(heart).inflate(2));
                if (drops.stream().filter(e -> e.getItem().is(GardenContent.HEART.asItem()))
                        .mapToInt(e -> e.getItem().getCount()).sum() != 1
                        || drops.stream().filter(e -> e.getItem().is(GardenContent.GALE_CRYSTAL))
                        .mapToInt(e -> e.getItem().getCount()).sum() != 1)
                    throw new AssertionError("Mounted Gale Crystal drop");
                System.out.println("Mounted Gale Crystal drops with its Gale Heart");
                level.setBlockAndUpdate(bud,GardenContent.LANTERN.defaultBlockState());
                if (level.getBlockState(bud).getValue(BlockStateProperties.LIT)) throw new AssertionError("Already lit");
                level.getBlockState(bud).useWithoutItem(level,p,
                        new BlockHitResult(Vec3.atCenterOf(bud),Direction.SOUTH,bud,false));
                if (!level.getBlockState(bud).getValue(BlockStateProperties.LIT)) throw new AssertionError("No chime");
            });
            Victory.unlock(context,server);
            server.runOnServer(s->{
                checkThermal(s.getLevel(Level.END));
            });
            context.waitTicks(160);
            server.runOnServer(s->{
                if (s.overworld().getBlockState(bud).getValue(BlockStateProperties.LIT))
                    throw new AssertionError("Harbour light stuck on");
                System.out.println("Natural current, shielding and harbour light passed");
            });
        }
    }

    private static void checkThermal(ServerLevel end) {
        // A single obstruction near the far end of a tilted column rules out the void origin.
        var tilted=new WindField.Thermal(480,480,.22,-.13,18,1,WindField.Life.FIXED,WindField.FLOOR);
        for(int i=26;i<35;i++)for(int j=26;j<35;j++)end.getChunk(i,j);
        if(WindTides.floorFor(end,tilted)!=0)throw new AssertionError("Open void has a floor");
        var test=BlockPos.containing(tilted.xAt(225)+14,24,tilted.zAt(225));
        end.setBlockAndUpdate(test,Blocks.STONE.defaultBlockState());
        if(WindTides.floorFor(end,tilted)!=12)throw new AssertionError("Missed obstruction in tilted footprint");
        end.removeBlock(test,false);
        if(tilted.strength(tilted.xAt(8),8,tilted.zAt(8))!=0 ||
                tilted.fromVoid().strength(tilted.xAt(8),8,tilted.zAt(8))<=0)
            throw new AssertionError("Low-altitude lift");
        System.out.println("Void origin, edge obstruction and low-altitude lift passed");
        for (int i=5;i<16;i++) {
            var t=WindField.thermal(i,-3,end.getGameTime());
            if (t==null || t.strength(t.xAt(110),110,t.zAt(110))<.3) continue;
            var root=BlockPos.containing(t.xAt(110),111,t.zAt(110));
            end.getChunkAt(root);
            for(int y=WindField.FLOOR;y<111;y++) end.removeBlock(root.atY(y),false);
            end.setBlockAndUpdate(root,GardenContent.SEED_OPAL.defaultBlockState());
            advance(end,root,1);
            end.setBlockAndUpdate(root.below(20),Blocks.STONE.defaultBlockState());
            advance(end,root,1);
            return;
        }
        throw new AssertionError("Missing natural current");
    }

    private static void advance(ServerLevel level,BlockPos root,int size) {
        level.getBlockState(root).randomTick(level,root,level.getRandom());
        for(int n=1;n<=size;n++) if(level.getBlockState(root.below(n))!=Gravitite.segment(size-n))
            throw new AssertionError("Unexpected piece "+n+" at length "+size);
        if(!level.isEmptyBlock(root.below(size+1)))throw new AssertionError("Grew past "+size);
    }
}
