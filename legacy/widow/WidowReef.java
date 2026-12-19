package hu.kovtamas.echoesofthevoid;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import static hu.kovtamas.echoesofthevoid.GardenContent.*;
import static java.lang.Math.*;

/** The sanctuary occupies a pocket off the main flight lane. Local +Z faces the cliff. */
final class WidowReef {
    static final int SHORE=82;
    static BlockPos center(PeakRoutes.Range r) {
        var s=r.lane();
        double u=(r.salt()&1)==0 ? -132 : 132;
        return new BlockPos((int)round(r.x()+u*s.dz()+105*s.dx()),SHORE,
                (int)round(r.z()-u*s.dx()+105*s.dz()));
    }

    static BlockPos basin(BlockPos center) { return center.north(12); }

    // A previous generation placed the basin flush with the ground.
    static BlockPos arena(BlockPos basin) {
        return basin.south(12).above(basin.getY()==SHORE ? 0 : 1);
    }

    // Only during generation, before the usual peak decorations. Leave other mods' blocks alone.
    static boolean build(ChunkAccess c, BlockPos.MutableBlockPos pos, BlockPos origin, int x, int z, double grit) {
        int i=x-origin.getX(), j=z-origin.getZ(), y=origin.getY()-1;
        double radius=36+grit*.45;
        if(abs(i)>radius || abs(j)>radius || hypot(i,j)>radius) return false;
        double r=hypot(i,j+12);
        double edge=grit*.27+sin(j*.65)+cos(i*.47);
        double wall=hypot(i*.74,j-23);
        double rib=sin(i*1.58+j*.74)+cos(i*.38-j*.28);
        double shelf=min(hypot(i*.93,j+3)-11.8,min(r-7.5,hypot(i*.78,j-13)-7.2));
        double wing=hypot(abs(i)-18,j+1)-6.6;
        boolean path=abs(j-2*sin(i*.36))<=2 && abs(i)<21 || abs(i)<=3 && j>=0 && j<18;
        boolean side=wing<edge;
        boolean cliff=wall<8+edge*.6 || j>=14 && j<=21 && abs(i)<10;
        boolean island=shelf<edge || side || path || cliff;
        int rise=cliff ? (int)max(4,27-1.6*wall+edge*2+rib*4) : side ? (int)clamp(abs(i)-14,0,4) : 0;
        int depth=(int)max(2, max(4-shelf*1.6,max(1-wing*2,16-wall*1.8))+edge);
        // Keep void windows between the walking routes and inverted spurs under the floor.
        for(int h=-y;h<=max(0,rise);h++) {
            pos.set(x,y+h,z);
            var old=c.getBlockState(pos);
            if(!old.isAir() && !old.is(Blocks.END_STONE)) continue;
            if(!island || h < -depth) {
                if(old.is(Blocks.END_STONE)) c.setBlockState(pos,Blocks.AIR.defaultBlockState());
                continue;
            }
            Block b=h<-5 ? DEEP : SHALE;
            if(h==rise) {
                b=edge>1.3 ? REEF : edge<-.9 ? STRAND : SHALE;
                if(abs(r-3.5)<.51 || abs(r-6)<.42 || path && abs(i)==2 && j<7) b=NACRE;
                if(abs(i)==1 && j>=-7 && j<7 && floorMod(j,4)==(i==1?0:1)) b=OPAL;
                if(abs(r-3.5)<.52 && (i==0 || j==-12 || abs(i)==abs(j+12))) b=GLASS;
                if(r<1.6) b=OPAL;
            } else if((h+floor(edge*.8))%7==0) b=STRAND;
            if(cliff && h>0) {
                if(rib>.66 && h>5) b=REEF;
                if(floorMod(h+(int)floor(edge*.9+rib*.4),9)==0) b=STRAND;
                if(h==4 || h==5 && (i&3)==0 || h==rise && rib>1) b=OPAL;
            }
            c.setBlockState(pos,b.defaultBlockState());
        }
        if(r<2.5) {
            var tile=r==0 ? BASIN.defaultBlockState() : TidalStep.at(i,j+12);
            pos.set(x,y+1,z);
            if(tile!=null && c.getBlockState(pos).isAir()) c.setBlockState(pos,tile);
        }
        // A broken arch high enough for a gliding pass. Suspended crystals mark the old shore.
        if (j>=14+floor(rib*1.4) && j<=22+floor(edge) && abs(i)<=17+floor(edge*.9)) {
            int roof=19+(int)(edge*1.7+rib*1.2)-abs(i)/3;
            int base=max(0,roof-3-(int)(pow(abs(i)*.068,3)*13));
            for(int h=base;h<=roof+2;h++) {
                pos.set(x,y+h,z);
                Block stone=h==base?STRAND:h==roof+2?REEF:rib>.2?SHALE:DEEP;
                if(c.getBlockState(pos).isAir()) c.setBlockState(pos,stone.defaultBlockState());
            }
            if(rib>.87 && base>5) for(int h=base-1;h>=base-4;h--) {
                pos.set(x,y+h,z);
                if(c.getBlockState(pos).isAir()) c.setBlockState(pos,(h==base-1?OPAL:KELP).defaultBlockState());
            }
        }
        if(island && !cliff && (abs(i)==21 && j==0 || abs(i)==5 && j==-15)) {
            for(int h=1;h<=4;h++) c.setBlockState(pos.set(x,y+rise+h,z),
                    (h==4?PEARL:h==3?NACRE:Blocks.PURPUR_PILLAR).defaultBlockState());
        }
        return true;
    }
}
