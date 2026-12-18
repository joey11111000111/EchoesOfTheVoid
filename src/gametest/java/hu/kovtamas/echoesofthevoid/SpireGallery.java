package hu.kovtamas.echoesofthevoid;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kovtamas.echoesofthevoid.GardenContent.*;
import static java.lang.Math.abs;

/** Three non-functional silhouettes, only in the isolated Wind Spire preview. */
public final class SpireGallery {
    private static final int FLOOR = 115, ROW = 86;
    private static final int A = 25, B = 8, C = -9; // left to right when facing south
    private static final Block PILLAR = Blocks.PURPUR_PILLAR, DARK = Blocks.AMETHYST_BLOCK;
    private final Map<BlockPos, BlockState> plan = new LinkedHashMap<>();

    private SpireGallery() {
        terrace();
        monolith();
        fluted();
        split();
        for (int x : new int[]{A, B, C}) {
            put(x, 17, ROW, PEARL);
            put(x, 18, ROW, AETHERSTONE);
            plan.put(new BlockPos(x, FLOOR+19, ROW), HEART.defaultBlockState().setValue(GaleHeart.MOUNTED, true));
        }
    }

    private void put(int x, int h, int z, Block material) {
        plan.put(new BlockPos(x, FLOOR+h, z), material.defaultBlockState());
    }

    private void terrace() {
        // Extend only from the south edge. The original 55-block lift ends at Z=63.5.
        for (int z=19; z<=95; z++) {
            int half = z<58 ? 2 : Math.min(26, 2+3*(z-57));
            for (int dx=-half; dx<=half; dx++) {
                if (abs(dx) + abs(z-80) > 37) continue;
                boolean rim = abs(dx)==half || z==95 || abs(dx)+abs(z-80)==37;
                Block tile = rim ? (z%5==0 || dx%6==0 ? PEARL : AETHERSTONE) : NACRE;
                if (z<66 && dx==0) tile = z%6==0 ? PEARL : Blocks.PURPUR_BLOCK;
                put(B+dx, 0, z, tile);
            }
        }
        // Floor inlays are read from the bridge or from above.
        letter(A, "01110","10001","11111","10001","10001");
        letter(B, "11110","10001","11110","10001","11110");
        letter(C, "01111","10000","10000","10000","01111");
        for (int x : new int[]{A,B,C}) {
            for (int i=-6; i<=6; i++) for (int j=-6; j<=6; j++) {
                if (abs(i)+abs(j)>10) continue;
                boolean edge=abs(i)==6 || abs(j)==6 || abs(i)+abs(j)==10;
                put(x+i, 0, ROW+j, edge ? (i*j==0 ? PEARL : PILLAR) : Blocks.SMOOTH_QUARTZ);
            }
        }
    }

    private void letter(int x, String... rows) {
        for (int i=0; i<5; i++) for (int j=0; j<5; j++)
            put(x+2-i, 0, 77-j, rows[j].charAt(i)=='1' ? DEEP : Blocks.SMOOTH_QUARTZ);
    }

    private void monolith() {
        for (int h=1; h<=16; h++) {
            int r=h==1 ? 4 : h==2 ? 3 : h<15 ? 2 : 1;
            for (int i=-r; i<=r; i++) for (int j=-r; j<=r; j++) {
                int side=Math.min(abs(i), abs(j));
                int gem=side + Math.min(abs(h-6), abs(h-12));
                Block tile=h<=3 || h>=15 ? AETHERSTONE : side==r ? PILLAR : Blocks.SMOOTH_QUARTZ;
                if (h>3 && h<15 && Math.max(abs(i),abs(j))==r && gem<=2)
                    tile=gem==0 ? PEARL : gem==1 ? DARK : AETHERSTONE;
                put(A+i, h, ROW+j, tile);
            }
        }
    }

    private void fluted() {
        // Four staggered ribs around a dark spine, with a luminous inset in each buttress.
        for (int i=-4; i<=4; i++) for (int j=-4; j<=4; j++) {
            int r=Math.max(abs(i),abs(j)), side=Math.min(abs(i),abs(j));
            if (r+side>5 || side>2) continue;
            int top= r<=1 ? 16 : 21-4*r;
            if (side==2) top-=5;
            if (side==1 && r>1) top-=2;
            for (int h=1; h<=top; h++) {
                Block tile=side==1 && r==1 ? DARK : side==0 ? PILLAR : Blocks.SMOOTH_QUARTZ;
                if (h==top || h==1) tile=AETHERSTONE;
                if (side==0 && h<top && r>0) tile=DARK;
                if (side==0 && r==4 && h==3) tile=PEARL;
                if (side==0 && r==3 && h==8) tile=PEARL;
                put(B+i,h,ROW+j,tile);
            }
        }
    }

    private void split() {
        for (int h=1; h<=16; h++) {
            int inner=h<9 ? 2 : 1;
            int outer=h<=3 ? 5 : h<=7 ? 4 : h<=11 ? 3 : h<=14 ? 2 : 1;
            int depth=h<=2 ? 3 : h<=7 ? 2 : h<=14 ? 1 : 0;
            for (int sign : new int[]{-1,1}) for (int i=inner; i<=outer; i++)
                for (int j=-depth; j<=depth; j++) {
                    Block tile=i==inner ? PILLAR : Blocks.SMOOTH_QUARTZ;
                    if (h==1 || h==3 || h==7 || h==11 || h==14 || h==16) tile=AETHERSTONE;
                    if (abs(j)==depth && abs(i-3)+abs(h-5)<=1) tile=h==5 && i==3 ? PEARL : DARK;
                    put(C+sign*i,h,ROW+j,tile);
                }
        }
        for (int i=-2; i<=2; i++) put(C+i,4,ROW,AETHERSTONE);
        put(C,16,ROW,AETHERSTONE);
    }

    public static void build(ServerLevel world) {
        var blocks = new SpireGallery().plan;
        for (var pos : blocks.keySet()) {
            if (!world.isEmptyBlock(pos)) throw new AssertionError("Occupied gallery site: "+pos);
        }
        blocks.forEach((pos,state)->world.setBlock(pos,state,Block.UPDATE_CLIENTS));
    }

    public static void check(ServerLevel world) {
        var blocks = new SpireGallery().plan;
        blocks.forEach((pos,state)->{
            if (world.getBlockState(pos)!=state) throw new AssertionError("Gallery mismatch at "+pos);
        });
        for (int z=19; z<=79; z++) for (int h=1; h<=2; h++)
            if (!world.isEmptyBlock(new BlockPos(B,FLOOR+h,z))) throw new AssertionError("Blocked path at "+z);
        System.out.println("Gallery reloaded: "+blocks.size()+" blocks, clear approach, all three crowns inactive");
    }
}
