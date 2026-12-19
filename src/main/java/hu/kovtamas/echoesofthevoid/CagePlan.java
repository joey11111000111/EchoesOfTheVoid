package hu.kovtamas.echoesofthevoid;

import java.util.SplittableRandom;
import static java.lang.Math.*;
import static hu.kovtamas.echoesofthevoid.CagePlan.Tile.*;

/** One immutable, block-independent blueprint, addressed by column. Feet on the deck are y=0. */
final class CagePlan {
    enum Tile { SHALE, DEEP, PEARL, NACRE, JADE, BRASS, BAR, CHAIN, RIB, BASIN, STEP,
        NORTH, EAST, SOUTH, WEST }
    static final int EDGE=57, TOP=29, LUG=10;
    static final double LIMIT=19.25;
    private final Tile[][] columns=new Tile[(2*EDGE+1)*(2*EDGE+1)][];
    private static final Tile[] PETALS={NORTH,EAST,WEST,SOUTH};

    static final CagePlan INSTANCE=new CagePlan();

    static boolean onDais(int x,int z) {
        return x*x+z*z<=5;
    }

    static boolean selected(long rangeSeed) {
        // Independent of the layout RNG, including the port decision.
        return new SplittableRandom(rangeSeed ^ 0xD33FL).nextInt(4)==0;
    }

    private int index(int x,int z) { return (x+EDGE)*(2*EDGE+1)+z+EDGE; }
    private void put(int x,int y,int z,Tile tile) {
        int i=index(x,z);
        if(columns[i]==null) columns[i]=new Tile[TOP+2];
        columns[i][y+1]=tile;
    }
    Tile[] column(int x,int z) { return columns[index(x,z)]; }
    private void four(int x,int y,int z,Tile tile) {
        for(int i=0;i<4;i++) {
            put(x,y,z,tile);
            int next=-z; z=x; x=next;
        }
    }

    private CagePlan() {
        for(int x=-21;x<=21;x++) for(int z=-21;z<=21;z++) {
            double r=hypot(x,z);
            if(r>21.45) continue;
            boolean spoke=x==0 || z==0 || abs(x)==abs(z);
            Tile floor=PETALS[(x&1)+2*(z&1)];
            if(r<3.6) floor=NACRE;
            else if(r<4.4 || r>20.5) floor=spoke?JADE:BRASS;
            else if(spoke || r>19.5 || abs(r-13)<.59 || abs(r-8)<.48) floor=abs(r-13)<.8 && spoke?JADE:DEEP;
            put(x,-1,z,floor);
            if(r==0) put(x,0,z,BASIN);
            else if(onDais(x,z)) put(x,0,z,STEP);
        }
        // Sixteen gothic ribs. Fine uprights and four axial gates keep sightlines open.
        for(int i=0;i<16;i++) {
            double a=i*PI/8;
            for(int j=0;j<8;j++) {
                double b=a+j*PI/64;
                int x=(int)round(21*sin(b)), z=(int)round(21*cos(b));
                int height=13+min(j,8-j);
                if(j%2==0 && j!=4) {
                    int bottom=(i%4==0 && j<4 || i%4==3 && j>4)?7:0;
                    for(int y=bottom;y<height;y++)
                        put(x,y,z,j==0?RIB:BAR);
                }
                if(j%2==0 && j!=4) put(x,height-1,z,abs(j-4)==2?JADE:NACRE);
                put(x,height,z,BRASS);
                put(x,height+1,z,RIB);
                if(j==4) {
                    put(x,height-1,z,JADE);
                    for(int y=height-2;y>=height-4;y--) put(x,y,z,CHAIN);
                    put(x,height-5,z,PEARL);
                }
            }
            // Sample densely enough that voxel steps share edges, even on the diagonal ribs.
            for(int k=0;k<=64;k++) {
                double t=k*PI/128, radius=4+17*cos(t);
                int y=14+(int)round(13*sin(t));
                int x=(int)round(radius*sin(a)), z=(int)round(radius*cos(a));
                put(x,y,z,RIB);
                put(x,y+1,z,k<3 || k==24 || k==47?JADE:DEEP);
            }
        }
        for(int x=-5;x<=5;x++) for(int z=-5;z<=5;z++) {
            double r=hypot(x,z);
            if(r>=3.3 && r<5) {
                put(x,27,z,BRASS);
                put(x,28,z,NACRE);
                if(x*z==0 || abs(x)==abs(z)) put(x,29,z,JADE);
            }
        }
        stands();
        suspension();
    }

    private void stands() {
        // Build once facing south, then rotate the entire bank, including the seating.
        for(int x=-12;x<=12;x++) for(int z=33;z<=55;z++) {
            double r=hypot(x*.88,z-44);
            if(r>10.55) continue;
            int rise=(int)clamp(floor((z-41+x*x*.035)/2),0,4);
            int base=4+(int)floor(r*1.14+sin(x*3.1+z*.8));
            for(int y=base;y<=16+rise;y++) {
                Tile rock=y<9?JADE:y<12?DEEP:y<15?SHALE:RIB;
                four(x,y,z,y==16+rise?(rise==0?BRASS:NACRE):rock);
            }
            if(r>9.25 && z>=44) {
                four(x,17+rise,z,DEEP);
                if(z>=50) {
                    int arch=23+(int)round(5*(1-abs(x)/10.));
                    for(int y=18+rise;y<=arch;y++)
                        if(abs(x)==7 || abs(x)%4==0 || y==arch)
                            four(x,y,z,y==arch?BRASS:BAR);
                    four(x,arch+1,z,abs(x)==0?JADE:RIB);
                }
            }
            if(abs(x)==10 && z==44) four(x,17+rise,z,PEARL);
        }
    }

    private void suspension() {
        // Four identical load paths. Alternate vertical and horizontal links.
        for(int x=-2;x<=2;x++) {
            for(int y=7;y<=12;y++) four(x,y,21,abs(x)==2?RIB:abs(x)+abs(y-LUG)==1?NACRE:BRASS);
            for(int y=16;y<=21;y++) four(x,y,35,abs(x)==2?RIB:BRASS);
            four(x,22,35,x==0?PEARL:NACRE);
        }
        for(int k=0;k<=14;k++) {
            int y=LUG+(int)round(k*9./14), z=21+k;
            if(k%3==0 || k==14) four(0,y,z,k==0 || k==14?JADE:DEEP);
            if(k==14) break;
            for(int side:new int[]{-1,1}) {
                boolean upright=(k/3)%2==0;
                four(upright?0:side,y+(upright?side:0),z,RIB);
                if(k%3==0) four(upright?side:0,y+(upright?0:side),z,DEEP);
            }
        }
    }
}
