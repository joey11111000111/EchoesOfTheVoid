package hu.kovtamas.echoesofthevoid;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import static hu.kovtamas.echoesofthevoid.GardenContent.*;
import static java.lang.Math.*;

/** The sanctuary occupies a pocket off the main flight lane. Local +Z faces the cliff. */
final class WidowReef {
    static BlockPos center(PeakRoutes.Range r) {
        var s=r.lane();
        double u=(r.salt()&1)==0 ? -132 : 132;
        return new BlockPos((int)round(r.x()+u*s.dz()+105*s.dx()),82,
                (int)round(r.z()-u*s.dx()+105*s.dz()));
    }

    static BlockPos basin(BlockPos center) { return center.north(12).below(); }

    // Only during generation, before the usual peak decorations. Leave other mods' blocks alone.
    static boolean build(ChunkAccess c, BlockPos.MutableBlockPos pos, BlockPos origin, int x, int z, double grit) {
        int i=x-origin.getX(), j=z-origin.getZ(), y=origin.getY()-1;
        double d=hypot(i,j), r=hypot(i,j+12);
        if(d>36+grit*.45) return false;
        double edge=grit*.27+sin(j*.65)+cos(i*.47);
        double wall=hypot(i*.74,j-23);
        double shelf=min(hypot(i*.93,j+3)-11.8,min(r-7.5,hypot(i*.78,j-13)-7.2));
        double wing=hypot(abs(i)-18,j+1)-6.6;
        boolean path=abs(j-2*sin(i*.36))<=2 && abs(i)<21 || abs(i)<=3 && j>=0 && j<18;
        boolean side=wing<edge;
        boolean cliff=wall<8+edge*.6;
        boolean island=shelf<edge || side || path || cliff;
        int rise=cliff ? (int)max(1,29-2.45*wall+edge*2) : side ? (int)clamp(abs(i)-14,0,4) : 0;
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
                if(abs(r-3.5)<.51 || abs(r-6)<.42 || path && abs(i)==2) b=NACRE;
                if(abs(r-3.5)<.52 && (i==0 || j==-12 || abs(i)==abs(j+12))) b=GLASS;
                if(r<1.6) b=OPAL;
                if(r==0) b=BASIN;
            } else if((h+floor(edge*.8))%7==0) b=STRAND;
            if(cliff && h>0 && (h==4 || h==5 && (i&3)==0)) b=OPAL;
            c.setBlockState(pos,b.defaultBlockState());
        }
        // A broken arch high enough for a gliding pass. Suspended crystals mark the old shore.
        if (j>=14 && j<=21 && abs(i)<=16) {
            int roof=16+(int)(edge*.8)-abs(i)/4;
            int base=abs(i)>=12 ? 0 : roof-2;
            for(int h=base;h<=roof+2;h++) {
                pos.set(x,y+h,z);
                if(c.getBlockState(pos).isAir()) c.setBlockState(pos,(h==base?STRAND:SHALE).defaultBlockState());
            }
        }
        if(island && !cliff && (abs(i)==21 && j==0 || abs(i)==5 && j==-15)) {
            for(int h=1;h<=4;h++) c.setBlockState(pos.set(x,y+rise+h,z),
                    (h==4?PEARL:h==3?NACRE:Blocks.PURPUR_PILLAR).defaultBlockState());
        }
        return true;
    }
}
