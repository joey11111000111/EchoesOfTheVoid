package hu.kovtamas.echoesofthevoid;

import com.mojang.serialization.Codec;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static hu.kovtamas.echoesofthevoid.GardenContent.*;
import static java.lang.Math.*;

/** The rim of each outer lane passes through a freestanding tide dial. */
final class EternalHarbours {
    private static final int R=34, DECK=(int)EternalCurrent.Y-6;
    private static final AttachmentType<Boolean> BUILT=AttachmentRegistry.create(id("eternal_harbour"),
            b -> b.persistent(Codec.BOOL));
    private static final Map<ServerLevel,LinkedHashSet<ChunkPos>> pending=new WeakHashMap<>();
    private static final Block IVORY=Blocks.END_STONE_BRICKS, VIOLET=Blocks.PURPUR_BLOCK, RIB=Blocks.PURPUR_PILLAR;

    static void register() {
        // Queue even when locked: another player may already be at a terminal during the fight.
        ServerChunkEvents.CHUNK_LOAD.register((end,chunk,fresh) -> {
            if(end.dimension()!=Level.END || !nearEnd(chunk.getPos()) || chunk.getAttachedOrElse(BUILT,false)) return;
            pending.computeIfAbsent(end,k -> new LinkedHashSet<>()).add(chunk.getPos());
        });
        ServerChunkEvents.CHUNK_UNLOAD.register((end,chunk) -> {
            var queue=pending.get(end);
            if(queue!=null) queue.remove(chunk.getPos());
        });
    }

    private static boolean nearEnd(ChunkPos pos) {
        for(var lane:EternalCurrent.LANES) if(!lane.loop()) {
            var tip=lane.points().getLast();
            if(abs(pos.getMiddleBlockX()-tip.x())<=R+9 && abs(pos.getMiddleBlockZ()-tip.z())<=R+9) return true;
        }
        return false;
    }

    // Only called after the first victory. A stamp lives in the same chunk as the blocks,
    // so mining a piece or rebuilding a landing never causes it to regenerate.
    static void tick(ServerLevel end) {
        var queue=pending.get(end);
        if(queue==null) return;
        for(int i=min(3,queue.size());i>0;i--) {
            var pos=queue.removeFirst();
            var chunk=end.getChunkSource().getChunkNow(pos.x(),pos.z());
            if(chunk==null) { queue.add(pos); continue; }
            if(chunk.getAttachedOrElse(BUILT,false)) continue;
            for(var lane:EternalCurrent.LANES) if(!lane.loop()) {
                var tip=lane.points().getLast();
                int dx=pos.getMiddleBlockX()-(int)floor(tip.x()), dz=pos.getMiddleBlockZ()-(int)floor(tip.z());
                if(abs(dx)<=R+8 && abs(dz)<=R+8) build(end,pos,lane);
            }
            chunk.setAttached(BUILT,true);
            chunk.markUnsaved();
        }
    }

    private static void build(ServerLevel end, ChunkPos pos, EternalCurrent.Lane lane) {
        var tip=lane.points().getLast();
        int cx=(int)floor(tip.x()), cz=(int)floor(tip.z());
        double tx=cos(tip.heading()), tz=sin(tip.heading());
        var p=new BlockPos.MutableBlockPos();
        for(int x=pos.getMinBlockX();x<=pos.getMaxBlockX();x++) for(int z=pos.getMinBlockZ();z<=pos.getMaxBlockZ();z++) {
            double u=(x-cx)*tx+(z-cz)*tz, v=(z-cz)*tx-(x-cx)*tz;
            double radius=hypot(u,v);
            if(radius>R+.5) continue;
            // Keep the entire runway open. The inlaid chevrons follow the actual wind.
            double a=abs(u), b=abs(v);
            double spoke=radius*sin(abs(IEEEremainder(atan2(v,u),PI/6)));
            put(end,p.set(x,DECK,z),mosaic(-u,b,radius,spoke,lane.inbound()));
            int depth=radius>31?2:radius>28?4:radius>25?3:radius>18?2:radius>10?4:7;
            if(spoke<1.6 && radius<32) depth+=2;
            if(radius<6) depth=10+(int)((6-radius)*1.8);
            for(int d=1;d<=depth;d++) {
                Block material=d==1 ? RIB : d==depth ? NACRE : DEEP;
                if(d==3 && radius>30) material=OPAL;
                if(d>9 && radius<6) material=d==depth || d==11 ? PEARL : d>12 ? GLASS : VIOLET;
                put(end,p.set(x,DECK-d,z),material);
            }
            if(a>6 && b<22) continue;
            for(int y=DECK+1;y<=136;y++) {
                var block=arch(a,b,y-(int)EternalCurrent.Y,radius,spoke,lane.inbound());
                if(block!=null) put(end,p.set(x,y,z),block);
            }
        }
    }

    private static Block mosaic(double approach,double b,double r,double spoke,boolean home) {
        Block light=home?PEARL:GLASS;
        if(r>33) return NACRE;
        if(r>31.8) return spoke<1.5 ? light : RIB;
        if(b<5.5 && approach>9 && approach<31) {
            double f=home?approach:-approach;
            double tooth=abs(IEEEremainder(f+b-1,8));
            if(tooth<1.1) return light;
            return b>4.5 ? NACRE : DEEP;
        }
        if(r<2.6) return light;
        if(r<4 || abs(r-9)<.7 || abs(r-28)<.7) return RIB;
        if(r<9) return spoke<.64 ? NACRE : VIOLET;
        if(r>29) return IVORY;
        if(spoke<.62) return r>23 ? light : NACRE;
        double petal=abs(spoke-(1-abs(r-18)/9)*3.9);
        if(petal<.65) return RIB;
        if(petal<1.4) return VIOLET;
        return r<13 || r>25 ? NACRE : IVORY;
    }

    private static Block arch(double a,double b,int h,double r,double spoke,boolean home) {
        // Twin feet, a glazed inner bevel, a darker outer rim and a faceted keystone.
        Block light=home?PEARL:GLASS;
        if(b>24 && h<7 && a<6 && a+abs(b-27)<5.9-h*.32)
            return h==-3 || h==5 ? NACRE : h==-2 ? light : RIB;
        double jewel=abs(h-28)*.65+b;
        if(jewel<4.2 && a<=3) return jewel<2.4 ? light : NACRE;
        double arc=hypot(b,h);
        if(arc>=25 && arc<30.2 && a<=2.45) {
            if(arc<26.2) return NACRE;
            if(arc>=29) return RIB;
            if(a<1.1) return VIOLET;
            double mark=arc*abs(IEEEremainder(atan2(h,b),PI/12));
            return mark<1 ? light : mark<1.9 ? OPAL : DEEP;
        }
        if(b>22 && abs(r-31)<1.9 && spoke<1.4 && h<5)
            return h==4 ? PEARL : h==2 || h==-4 ? NACRE : VIOLET;
        return null;
    }

    private static void put(ServerLevel end,BlockPos p,Block block) {
        if(!end.getBlockState(p).isAir()) return;
        for(var player:end.players()) if(!player.isSpectator() && player.getBoundingBox().intersects(
                p.getX(),p.getY(),p.getZ(),p.getX()+1,p.getY()+1,p.getZ()+1)) return;
        end.setBlock(p,block.defaultBlockState(),Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private EternalHarbours() {}
}
