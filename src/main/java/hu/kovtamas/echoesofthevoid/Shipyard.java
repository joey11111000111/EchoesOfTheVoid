package hu.kovtamas.echoesofthevoid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.storage.loot.LootTable;
import static hu.kovtamas.echoesofthevoid.GardenContent.*;
import static java.lang.Math.*;

/** The two work walks and the hull share a local frame, including across chunk boundaries. */
final class Shipyard {
    static final ResourceKey<LootTable> CABIN = ResourceKey.create(Registries.LOOT_TABLE, id("chests/shipyard"));
    private static final Block PLANK=Blocks.PURPUR_BLOCK, BEAM=Blocks.PURPUR_PILLAR;
    private static final Block SLAB=Blocks.PURPUR_SLAB, BRICK=Blocks.END_STONE_BRICKS;

    // Inverse of PeakFeature's bank reflection and rotation. Use actual mast and
    // walkway blocks as witnesses so older ranges without a ship stay untouched.
    static BlockPos station(PeakRoutes.Range range, double dock, double t, int y) {
        var lane=range.lane();
        double across=(range.salt()&1)==0 ? dock : dock-188;
        return new BlockPos((int)round(range.x()+across*lane.dz()-t*lane.dx()),y,
                (int)round(range.z()-across*lane.dx()-t*lane.dz()));
    }

    // Round one point in world space. A local distance threshold could hit zero or two columns.
    static void furnish(ChunkAccess chunk, PeakRoutes.Range range, int water, long seed) {
        var pos = station(range, 70, 172, water + 5);
        if (!chunk.getPos().contains(pos) || !chunk.getBlockState(pos.below()).is(PLANK)
                || !chunk.getBlockState(pos).isAir() || !chunk.getBlockState(pos.above()).isAir()) return;
        var state = Blocks.CHEST.defaultBlockState();
        chunk.setBlockState(pos, state);
        var chest = new ChestBlockEntity(pos, state);
        chest.setLootTable(CABIN);
        chest.setLootTableSeed(seed);
        chunk.setBlockEntity(chest);
    }

    static void build(ChunkAccess c,BlockPos.MutableBlockPos p,int x,int z,double u,double t,int y,
                      double wear,boolean bridge) {
        double s=u-24, w=t-172, a=abs(w);
        double run=Math.clamp((u-20)/72,0,1);
        double turn=sin(PI*run);
        double edge=6+8*turn+(w>0 ? 2 : -1)*sin(2*PI*run);
        double end=w>0 ? 21 : 30;
        double pier=hypot(a-edge,max(0,end-u));
        double bay=hypot(u-(w>0?61:42),a-edge-2);
        double width=2.4+.68*cos(run*5*PI)+max(0,3.8-bay*.5);
        p.set(x,y,z);

        // A hewn slip below the keel, with frames seated in the two stone banks.
        if (u>16 && u<84 && a<edge+1) {
            int bed=(int)(-13+pow(a/edge,2)*9);
            for(int k=bed;k<=30;k++) put(c,p,y+k,Blocks.AIR);
            if(!c.getBlockState(p.setY(y+bed-1)).isAir()) put(c,p,y+bed-1,wear>.45?MOSS:SHALE);
            double frame=abs(s-9*rint(s/9));
            if(frame<1 && s>=0 && s<56){
                int brace=(int)(-9+.039*a*a);
                for(int k=brace;k<=brace+1;k++) put(c,p,y+k,k==brace?DEEP:STRAND);
            }
        }
        if (pier<width && u<94 || u>=82 && u<(bridge?93:98) && a<9.5) {
            for(int k=1;k<=5;k++)put(c,p,y+k,Blocks.AIR);
            boolean rim=pier>width-1 && u<83;
            int depth=(int)(2+2*turn+max(0,4-bay));
            for(int k=1;k<=depth;k++) put(c,p,y-k,k==depth?STRAND:k<3?BEAM:SHALE);
            put(c,p,y,rim ? STRAND : pier<.81 ? NACRE : wear>.63 ? BRICK : PLANK);
            if(rim && a>edge) {
                if(abs(u-(w>0?51:65))<1 || u<end-1.6){
                    put(c,p,y+1,BEAM);
                    put(c,p,y+2,LANTERN);
                } else if(wear>.33) {
                    put(c,p,y,MOSS);
                    put(c,p,y+1,BELL);
                } else if(wear>-.58)put(c,p,y+1,SLAB);
            }
        }

        // A single asymmetric lifting crane on each of the wider platforms.
        double arm=abs(u-(w>0?61:42)), reach=w>0?15:19;
        if(arm<1.17 && a>=4 && a<18) {
            for(int k=1;k<=reach;k++) {
                double curve=15.8-10*pow((double)k/reach,3);
                if(abs(a-curve)<1.17 || (k>=reach-1 && a<=curve+1)) put(c,p,y+k,k==reach?STRAND:BEAM);
                else if(a<5.35 && k>=10) put(c,p,y+k,k==10?LANTERN:Blocks.IRON_CHAIN);
            }
        }

        // Long, upswept prow, open ribs amidships and a more complete raised stern.
        if(s< -9 || s>55 || a>9) return;
        // A forked ivory prow. The unfinished frame beneath is still visible from the slip.
        if(s< -4) {
            double nose=13-.44*s;
            if(a<1.38 && s> -8) {
                put(c,p,y+(int)nose,STRAND);
                put(c,p,y+(int)nose-1,s< -6 ? LANTERN : DEEP);
            }
            if (s> -6 && abs(a-1.6)<.78) {
                put(c,p,y+16,NACRE);
                put(c,p,y+17,PEARL);
            }
            return;
        }
        double breadth=min(7.7,min(1.3+max(0,s)*.42,4+(55-s)*.46));
        double bow=max(0,1-s/14), stern=max(0,(s-40)/15);
        int deck=4+(int)(3*bow*bow+3*stern*stern);
        int keel=-6+(int)(10*bow*bow+4*stern);
        double frame=abs(s-4*rint(s/4));
        boolean plank=s<18 || s>37 || w>0 && s>27 || frame<.84;
        for(int k=keel;k<=deck;k++) {
            double h=(double)(k-keel)/max(1,deck-keel);
            double outer=1+(breadth-1)*sqrt(h);
            if(a>outer)continue;
            boolean hull=a>outer-1.52 || k==keel || s>53.6;
            if(hull && (plank || k<keel+3))
                put(c,p,y+k,k==keel?DEEP:k==deck?STRAND:k==deck-2 && (s<17 || s>37)?BRICK:
                        frame<.84?BEAM:PLANK);
            else if(k==deck && (s<17 || s>36 || a<1.35 || frame<.84))
                put(c,p,y+k,frame<.84 ? BEAM : PLANK);
        }
        if(a<=breadth && a>breadth-1.5 && plank)put(c,p,y+deck+1,frame<.8?BEAM:SLAB);
        if(s<2 && a<1.4) {
            int stem=(int)(12-s*.65);
            for(int k=deck;k<=stem;k++)put(c,p,y+k,k==stem?NACRE:k>11?DEEP:BEAM);
            if(s< -2.6)put(c,p,y+15,STRAND);
        }
        if(s>=39 && s<52 && a<5.2) {
            for(int k=deck+1;k<=12;k++) {
                boolean wall=s<40.5 || s>50.5 || a>3.9;
                if(k>=12)put(c,p,y+k,wall?STRAND:PLANK);
                else if(wall && !(s<41 && a<1.4 && k<=9))
                    put(c,p,y+k,k==10 && a>3.9 && frame<1 ? LANTERN : k<8 ? PLANK : BRICK);
            }
            if(a>3.95 || s>50.5)put(c,p,y+13,SLAB);
        }
        if(abs(s-24)<1.1) {
            if(a<1.15)for(int k=4;k<=28;k++)put(c,p,y+k,k==28?PEARL:k%7==0?NACRE:BEAM);
            if(a<8.5)put(c,p,y+20,a>7.1?LANTERN:PLANK);
            if(a<5.1)put(c,p,y+25,STRAND);
        }
        // A stepped gangway to the stern, kept clear between the cranes.
        if(s>42 && s<46 && w< -5 && w> -14) {
            int high=(int)max(0,(14-a)*.62);
            put(c,p,y+high,STRAND);
            put(c,p,y+high-1,BEAM);
        }
    }

    private static void put(ChunkAccess c,BlockPos.MutableBlockPos p,int y,Block b) {
        c.setBlockState(p.setY(y),b.defaultBlockState());
    }

    private Shipyard(){}
}
