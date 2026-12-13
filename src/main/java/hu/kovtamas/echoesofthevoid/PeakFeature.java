package hu.kovtamas.echoesofthevoid;

import java.util.ArrayList;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import static hu.kovtamas.echoesofthevoid.GardenContent.*;
import static java.lang.Math.*;

/** Raw generation, before decorations. One local coordinate system per range,
 * with v pointing downstream and u across the ridge. No writes into neighbours. */
public final class PeakFeature extends Feature<NoneFeatureConfiguration> {
    public static final ResourceKey<Biome> KEY = ResourceKey.create(Registries.BIOME,id("inverted_peaks"));
    private PeakFeature() { super(NoneFeatureConfiguration.CODEC); }
    static void register() {
        Registry.register(BuiltInRegistries.FEATURE, KEY.identifier(), new PeakFeature());
    }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var p = context.origin();
        var r = PeakRoutes.at(p.getX()+8,p.getZ()+8);
        if (r == null) return false;
        var chunk = context.level().getChunk(p);
        var plan = new Plan(r,context.level().getSeed());
        var pos = new BlockPos.MutableBlockPos();
        for (int x=p.getX(); x<p.getX()+16; x++) for (int z=p.getZ(); z<p.getZ()+16; z++)
            plan.build(chunk,pos,x,z);
        return true;
    }

    private record Island(double u, double v, double width, double length, double height,
                          double depth, double skew, double tilt, int style) {}
    private record Spur(double u, double v, double radius, double depth) {}

    private static double sq(double a) { return a*a; }
    private static double ellipse(double u, double v, double a, double b) {
        return sq(u/a)+sq(v/b);
    }

    private static final class Plan {
        final PeakRoutes.Range range;
        final ArrayList<Island> islands = new ArrayList<>();
        final ArrayList<Spur> spurs = new ArrayList<>();
        final double phase, width, reach, plateau, side, shore;
        final boolean port, broken, split, highArch;
        final long seed;

        Plan(PeakRoutes.Range r, long worldSeed) {
            range = r;
            seed = worldSeed ^ r.salt();
            var rand = new SplittableRandom(seed);
            phase = rand.nextDouble(2*PI);
            width = rand.nextDouble(176,216);
            reach = rand.nextDouble(64,84);
            plateau = rand.nextInt(186,206);
            shore = rand.nextInt(70,84);
            side = (r.salt()&1)==0 ? 1 : -1;
            port = Math.floorMod(r.salt(),3)==0;
            broken = port && Math.floorMod(r.salt(),5)==0;
            split = !port && (seed & 4)!=0;
            highArch = !port && !split && (seed & 8)!=0;
            // Unequally spaced buttresses, sometimes split into a second row.
            for (double u=-width+22; u<width; u+=rand.nextDouble(26,53)) {
                double v = rand.nextDouble(-33,34);
                spurs.add(new Spur(u,v,rand.nextDouble(29,63),rand.nextDouble(66,plateau-34)));
                if (rand.nextBoolean()) spurs.add(new Spur(u+11,-v*1.6,29,rand.nextDouble(45,103)));
            }
            spurs.add(new Spur(-97+sin(phase)*15,10,78,plateau-19));
            spurs.add(new Spur(-144,-6,46,plateau-58));
            spurs.add(new Spur(134,22,44,plateau-45));
            // A harbour shelf and a separate, very low refuge off the exit.
            islands.add(new Island(94,-192,rand.nextDouble(42,59),46,shore,38,.22,.11,0));
            islands.add(new Island(-78,202,52,36,range.lane().y()<60?32:55,27,-.32,-.24,2));
            islands.add(new Island(43,165,36,26,range.lane().y()+9,47,-.16,.19,1));
            for (int k=0;k<8;k++) {
                double angle = (k+rand.nextDouble(-.29,.29))*PI/4;
                double u = 234*cos(angle), v = 219*sin(angle);
                if (abs(u)<64 || ellipse(u-94,v+192,102,83)<1 || ellipse(u+78,v-202,106,82)<1) continue;
                islands.add(new Island(u,v,rand.nextDouble(18,53),rand.nextDouble(17,52),rand.nextInt(94,187),
                        rand.nextDouble(36,102),rand.nextDouble(-.76,.76),rand.nextDouble(-.44,.44),rand.nextInt(4)));
            }
        }

        // Continuous value noise keeps the same strata on either side of chunk borders.
        double hash(int a, int b) {
            long n = seed + a*0x9E3779B97F4A7C15L + b*0xD6E8FEB86659FD93L;
            n = (n^(n>>>30))*0xBF58476D1CE4E5B9L;
            n = (n^(n>>>27))*0x94D049BB133111EBL;
            return ((n^(n>>>31))>>>11)*0x1.0p-52 - 1;
        }
        double noise(double x, double z, double scale) {
            x/=scale; z/=scale;
            int a=(int)floor(x), b=(int)floor(z);
            double f=WindField.smooth(x-a), g=WindField.smooth(z-b);
            return (1-g)*((1-f)*hash(a,b)+f*hash(a+1,b))+g*((1-f)*hash(a,b+1)+f*hash(a+1,b+1));
        }

        void build(ChunkAccess chunk, BlockPos.MutableBlockPos pos, int x, int z) {
            var lane = range.lane();
            double d = sqrt(range.distance2(x,z));
            double px=x-range.x(), pz=z-range.z();
            double u=side*(px*lane.dz()-pz*lane.dx()), v=px*lane.dx()+pz*lane.dz();
            double fine=noise(x,z,4), mid=noise(x,z,13), broad=noise(x,z,32);
            double grit=2*fine+4*mid+7*broad;
            double stream=lane.across(x,z)-lane.offset(lane.along(x,z));
            boolean passage = abs(stream)<lane.radius()+10 && abs(v)<lane.length()/2+12;
            // Erode vanilla ground gradually at the rim, preserving other mods' blocks.
            int ceiling = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z);
            int trim = (int)max(0,(d-278+grit)*1.15);
            if (passage && lane.y()<60) trim=0;
            for (int y=ceiling;y>=trim;y--) {
                pos.set(x,y,z);
                if (chunk.getBlockState(pos).is(Blocks.END_STONE)) chunk.setBlockState(pos,Blocks.AIR.defaultBlockState());
            }
            if (d>306) return;
            double top=0, bottom=0;
            double a=u+grit, b=v+grit*.65+13*sin(u*.036+phase)+.055*u;
            double edge=1-ellipse(a,b,width,reach);
            // Deep asymmetric cuts on opposite shoulders of the main ridge.
            edge-=.48*exp(-sq((a+43)/21))*WindField.smooth((v-8)/42)
                    +.37*exp(-sq((a-57)/16))*WindField.smooth((-v-10)/44);
            // Some lanes cross a steep open strait. Others pass below a high saddle.
            if (split) edge-=1.4*exp(-sq((stream+8*mid)/38));
            boolean main=edge>0;
            if (main) {
                double thickness = 12+edge*36;
                for (Spur s:spurs) {
                    double t = hypot(u+mid*3-s.u+.25*(v-s.v),v+fine*3-s.v)/s.radius;
                    thickness = max(thickness,s.depth*(1-.86*pow(t,.85)));
                }
                // A narrow saddle under the aperture, buttressed at both ends.
                double keel=1-ellipse(a,v+mid*5+9*sin(a*.047),106,37);
                if (!highArch && !split && keel>0)
                    thickness=max(thickness, (plateau-63)*min(1,sqrt(keel)*1.16));
                if (port) thickness=max(thickness,(plateau-36)*max(0,1-
                        .69*hypot((u-94+mid*5)/58,(v+25)/82)));
                double ribs=sin(a*.43+b*.18)+.6*sin(a*.8-b*.38);
                top=plateau+grit*.52+5*sin(u*.029+phase)-8*(1-edge);
                if(split && u<0) top-=57+13*cos(phase+v*.025);
                if(highArch) top-=26*WindField.smooth((a+100)/180);
                bottom=top-max(3,thickness*min(1,sqrt(edge)*1.68)+grit*.64+3*ribs);
            } else for (Island s:islands) {
                double du=(u-s.u+s.skew*(v-s.v)+grit*.47)/s.width;
                double dv=(v-s.v+grit*.41)/s.length;
                if(abs(du)>1.3 || abs(dv)>1.3) continue;
                double e=1-sq(du)-sq(dv);
                if (s.style==1) e-=.71*exp(-sq(3*du))*(1+dv);
                if (s.style==2) e+=.23*sin(du*5+phase)*dv;
                if (e<=0) continue;
                top=s.height+s.tilt*du*12+grit*.36-5*(1-e);
                double tip=hypot(du+s.tilt,dv-.13);
                double depth=s.style==3?sqrt(e)*.61:max(.26*e,1-pow(tip,.7));
                bottom=top-4-s.depth*depth*min(1,e*4)-abs(grit*.5);
                break;
            }
            int water=(int)shore;
            int cap=(int)min(211,top), base=(int)max(28,bottom);
            double band=shore+sin(u*.064+phase)+mid*1.3;
            double radius=lane.radius()+21+mid*5+broad*4+7*sin(phase+v*.046);
            double aperture=sq(stream/radius);
            double lift=lane.y()+.12*stream+5*mid+2*fine;
            double halfHeight=lane.radius()+10+4*broad+4*sin(u*.08+phase);
            double hall=ellipse(u+82+grit,v+28,31,56);
            double cut=ellipse(u-30,v-20+grit,11,30);
            double window=ellipse(u+88,v+43,29,31);
            int floor=water+1;
            for (int y=base;y<=cap;y++) {
                if (aperture+sq((y-lift)/halfHeight)<1 ||
                        sq(stream)+sq(y-lane.y())<sq(lane.radius()+4)) continue;
                if (main) {
                    // A side grotto opens onto the cliff and joins a transverse gallery.
                    if (hall+sq((y-124-grit)/28)<1 || window+sq((y-126)/19)<1
                            || (abs(u+62)<68 && sq((v+16+grit)/13)+sq((y-122-mid*5)/11)<1)) continue;
                    if(cut<.85 && y>143+grit*2) continue;
                    if (port && y>=floor && (ellipse(u-94,0,9,1)+sq((y-floor)/14)<1 && v<15
                            || ellipse(u-94,v,21,28)+sq((y-floor)/22)<1)) continue;
                }
                Block material = y>cap-4 ? Blocks.END_STONE :
                        abs(y-band)<1.6 ? STRAND : y<cap-43+grit+4*sin(y*.16+phase) ? DEEP : SHALE;
                if (y<cap-6 && (int)(y+mid*3+broad*4)%29<2) material=material==DEEP?SHALE:DEEP;
                chunk.setBlockState(pos.set(x,y,z),material.defaultBlockState());
            }
            if (main) crystals(chunk,pos,x,z,base,cap,u,v,hall,stream);
            if (port && (abs(stream)>lane.radius()+6 || abs(water-lane.y())>lane.radius()+23))
                port(chunk,pos,x,z,u,v,water);
        }

        void crystals(ChunkAccess c, BlockPos.MutableBlockPos pos, int x, int z, int base, int cap,
                      double u, double v, double hall, double stream) {
            if (abs(stream)<range.lane().radius()+8 || base>=cap) return;
            int i=(int)floor(x/25.0),j=(int)floor(z/25.0);
            if (hash(i,j)<.24) return;
            double dx=x-25*i-12-5*hash(i+8,j), dz=z-25*j-12-5*hash(i,j+9);
            double radius=4.7+1.6*hash(i+1,j+1);
            double scale=max(1-hypot(dx,dz)/radius,max(.63-hypot(dx-5,dz+1)/4,.74-hypot(dx+3,dz-4)/5));
            if(scale<=0) return;
            int root=base;
            if(hall<.7) {
                root=124;
                while(root<cap && c.getBlockState(pos.set(x,root,z)).isAir()) root++;
            }
            if (root<=35 || c.getBlockState(pos.set(x,root,z)).isAir()) return;
            int len=(int)((29+hash(i+3,j)*13)*pow(scale,.8));
            for(int y=root-1;y>=max(28,root-len);y--) {
                if(!c.getBlockState(pos.set(x,y,z)).isAir()) break;
                boolean light=scale>.64 || y<root-len+2 || Math.floorMod(x+z,9)==0;
                c.setBlockState(pos,(light?GLASS:OPAL).defaultBlockState());
            }
        }

        void port(ChunkAccess c, BlockPos.MutableBlockPos p, int x, int z, double u, double v, int y) {
            double axis=abs(u-94), t=-v;
            if (broken && abs(t-104)<13+axis*1.6+hash(x,z)*3) return;
            if(t>=-7 && t<202 && axis<5) {
                double span=abs(t-109)/64;
                int depth=(int)(2+18*pow(min(1,span),3)*WindField.smooth((91-abs(t-109))/25)+
                        9*max(0,1-abs(span-.82)*9)+4*max(0,1-abs(span-.65)*12));
                for(int k=0;k<depth;k++) {
                    Block mat=k==0 ? (axis>3?STRAND:Blocks.END_STONE_BRICKS) :
                            k==depth-1 || axis>3 && k==1 ? NACRE : Blocks.PURPUR_BLOCK;
                    c.setBlockState(p.set(x,y-k,z),mat.defaultBlockState());
                }
                if (axis>=3 && abs(t-109)<54) {
                    double post=abs(t-14*rint(t/14));
                    if (post<.95) {
                        c.setBlockState(p.set(x,y+1,z),Blocks.PURPUR_PILLAR.defaultBlockState());
                        c.setBlockState(p.set(x,y+2,z),(sin(t*.19)>0?PEARL:STRAND).defaultBlockState());
                    } else if (sin(t*.19)>-.3) c.setBlockState(p.set(x,y+1,z),Blocks.PURPUR_SLAB.defaultBlockState());
                } else for(int k=1;k<=5;k++) c.setBlockState(p.set(x,y+k,z),Blocks.AIR.defaultBlockState());
            }
            // Vault at the entrance. The dark recess is visible from both landings.
            if (abs(t-40)<2.4 && axis<12) {
                for(int h=0;h<19;h++){
                    double rim=ellipse(axis,max(0,h-4),9,12);
                    if(rim<1.46) c.setBlockState(p.set(x,y+1+h,z),
                            (rim<.84?Blocks.AIR:rim<1.12?STRAND:Blocks.PURPUR_BLOCK).defaultBlockState());
                }
                if (axis>7 && axis<11) for(int h=0;h<8;h++)
                    c.setBlockState(p.set(x,y-h,z),(h==7?PEARL:Blocks.PURPUR_PILLAR).defaultBlockState());
            }
            // Mooring arm and a broken second finger, with open ends for takeoff.
            double q=min(abs(t-164),abs(t-178));
            if(q<3.6 && u>=(t<171?50:65) && u<91) {
                c.setBlockState(p.set(x,y,z),(q<2.6?Blocks.PURPUR_BLOCK:STRAND).defaultBlockState());
                c.setBlockState(p.set(x,y-1,z),DEEP.defaultBlockState());
                if (q>2 && abs(u-8*rint(u/8))<.8) {
                    for(int k=-5;k<=1;k++) c.setBlockState(p.set(x,y+k,z),Blocks.PURPUR_PILLAR.defaultBlockState());
                    c.setBlockState(p.set(x,y+2,z),PEARL.defaultBlockState());
                }
            }
        }
    }
}
