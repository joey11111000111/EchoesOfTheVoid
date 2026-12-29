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
        var plan = planFor(r,context.level().getSeed());
        var rims = new int[256];
        var pos = new BlockPos.MutableBlockPos();
        for (int x=p.getX(); x<p.getX()+16; x++) for (int z=p.getZ(); z<p.getZ()+16; z++)
            plan.build(chunk,pos,x,z,rims);
        plan.fringe(chunk,pos,p.getX(),p.getZ(),rims);
        Shipyard.furnish(chunk,r,(int)plan.shore,plan.seed);
        return true;
    }

    // Neighbouring chunks share a mountain layout, never their terrain or rim heights.
    // Retain only the last layout on each worker, with no reference to a world.
    private static final ThreadLocal<Plan> LAST_PLAN = new ThreadLocal<>();

    private static Plan planFor(PeakRoutes.Range range, long worldSeed) {
        Plan plan = LAST_PLAN.get();
        if (plan == null || plan.range != range || plan.seed != (worldSeed ^ range.salt())) {
            plan = new Plan(range, worldSeed);
            LAST_PLAN.set(plan);
        }
        return plan;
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
        final BlockPos sanctuary;
        final ArrayList<Island> islands = new ArrayList<>();
        final ArrayList<Spur> spurs = new ArrayList<>();
        final double phase, width, reach, plateau, side, shore;
        final boolean port, broken, split, highArch;
        final long seed;
        private static final int[] NEIGHBOURS = {16,-16,1,-1};
        private static final int MAX_CAP = 211;
        final double[] strata = new double[MAX_CAP+1];

        Plan(PeakRoutes.Range r, long worldSeed) {
            range = r;
            seed = worldSeed ^ r.salt();
            sanctuary = CagePlan.selected(seed) ? HangingCage.center(r) : null;
            var rand = new SplittableRandom(seed);
            phase = rand.nextDouble(2*PI);
            for (int y=0;y<=MAX_CAP;y++) strata[y]=4*sin(y*.16+phase);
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
            // Separate silhouettes around a navigable inner sea. Each has its own rock profile.
            islands.add(new Island(-229,-141,rand.nextDouble(87,110),133,157,127,.51,-.47,4));
            islands.add(new Island(243,-148,78,rand.nextDouble(131,171),201,161,-.22,.3,5));
            islands.add(new Island(-215,216,rand.nextDouble(147,175),96,134,106,-.33,.22,6));
            islands.add(new Island(174,291,132,100,rand.nextDouble(169,197),136,.58,-.16,7));
            islands.add(new Island(-94,-367,115,69,117,86,-.43,.42,8));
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

        // A seam samples the same horizontal noise coordinate from bottom to top.
        // Interpolate each grid row once, in the same arithmetic order as noise().
        private final class VerticalNoise {
            final int a;
            final double f, scale;
            int row = Integer.MIN_VALUE;
            double lower, upper;

            VerticalNoise(double x, double scale) {
                this.scale=scale;
                x/=scale;
                a=(int)floor(x);
                f=WindField.smooth(x-a);
            }

            private double sampleRow(int b) {
                return (1-f)*hash(a,b)+f*hash(a+1,b);
            }

            double at(double y) {
                y/=scale;
                int b=(int)floor(y);
                if (b!=row) {
                    lower=b==row+1 ? upper : sampleRow(b);
                    upper=sampleRow(b+1);
                    row=b;
                }
                double g=WindField.smooth(y-b);
                return (1-g)*lower+g*upper;
            }
        }

        void build(ChunkAccess chunk, BlockPos.MutableBlockPos pos, int x, int z, int[] rims) {
            var lane = range.lane();
            double d = sqrt(range.distance2(x,z));
            double px=x-range.x(), pz=z-range.z();
            double u=side*(px*lane.dz()-pz*lane.dx()), v=px*lane.dx()+pz*lane.dz();
            double fine=noise(x,z,4), mid=noise(x,z,13), broad=noise(x,z,32);
            double grit=2*fine+4*mid+7*broad;
            if (sanctuary!=null && HangingCage.build(chunk,pos,sanctuary,x,z,grit)) return;
            double stream=lane.across(x,z)-lane.offset(lane.along(x,z));
            boolean passage = abs(stream)<lane.radius()+10 && abs(v)<lane.length()/2+12;
            // Erode vanilla ground gradually at the rim, preserving other mods' blocks.
            int ceiling = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z);
            int trim = (int)max(0,(d-463+grit)*1.15);
            if (passage && lane.y()<60) trim=0;
            for (int y=ceiling;y>=trim;y--) {
                pos.set(x,y,z);
                if (chunk.getBlockState(pos).is(Blocks.END_STONE)) chunk.setBlockState(pos,Blocks.AIR.defaultBlockState());
            }
            if (d>519) return;
            double room=PeakRoutes.margin(range,x,z,d);
            if(room<=0) return;
            boolean massif=false;
            double arch=0, arcade=0;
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
                if(s.style>=4) {
                    // Finger-like headlands, sheltered coves, a cleft ridge and a lower crescent.
                    double cross=du+.11*sin(dv*6+phase)+.055*mid;
                    double along=dv+.17*cos(du*4+s.style);
                    e=1-sq(cross)-sq(along)+.13*broad+.054*mid;
                    e-=switch(s.style) {
                        case 4 -> .53*exp(-sq((along+.21)/.25))*max(0,1.3*cross);
                        case 5 -> .93*exp(-sq((cross-.09)/.18))*max(0,along+.67);
                        case 6 -> .64*exp(-sq((cross+.27)/.25))*max(0,along+.63);
                        case 7 -> .68*exp(-sq(along/.41))*max(0,.52-cross);
                        default -> .99*exp(-sq(cross/.54))*max(0,along+.58);
                    };
                    e=min(e,room/43-.03);
                    if(e<=0) continue;
                    massif=true;
                    double spine=(s.style==5 || s.style==4) ? along : cross;
                    double flank=(s.style==5 || s.style==4) ? cross : along;
                    double peak=0;
                    for(int k=-2;k<=2;k++) {
                        double tip=hypot((spine-.34*k)*1.28,flank-.26*sin(phase+k*2+s.style));
                        peak=max(peak,(.82+.21*cos(k*3.1+s.style))*(1-pow(tip,.78)));
                    }
                    double terraces=4*floor(2.4*spine+mid*.48)+grit*.72;
                    top=s.height+terraces+5*flank+7*sin(4*spine+phase)-14*(1-e);
                    bottom=top-3-min(1,sqrt(e)*2.1)*(s.depth*max(peak,.37*e)+grit*.9+10);
                    arch=(spine+.24*sin(flank*3.8+phase)-.26)*s.width;
                    arcade=s.height-49+8*flank+grit*.63;
                    break;
                }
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
            if (!main && !massif && top==0) {
                // Bridges can still span empty columns.
                docks(chunk,pos,x,z,u,v,water,stream);
                return;
            }
            // The same old watercourses that shape the skyline continue through the cliff.
            double fold=noise(x+184,z-32,21)+.41*mid;
            double gully=abs(fold+.24*sin(u*.07+v*.025));
            if (top>0) {
                top+=min(7,6*max(0,fold-.19)) - (main?6:3)*WindField.smooth(1-gully*3.1)
                        +2*noise(x-61,z+15,7);
                bottom=min(bottom,top-2);
            }
            int cap=(int)min(MAX_CAP,top), base=(int)max(28,bottom);
            if((main || massif) && cap>base+1) rims[(x&15)*16+(z&15)]=cap;
            double reef=noise(x+14,z-80,22)+.38*mid;
            double band=shore+sin(u*.064+phase)+mid*1.3+fine;
            // The stream is a protected clearance, never the outline of the mouth.
            double bank=stream+11*fold+5*sin(v*.067+phase);
            double lip=lane.y()+lane.radius()+13+11*broad+4*mid+.23*bank
                    -max(0,abs(bank)-17)*.48;
            double bed=lane.y()-lane.radius()-8+4*floor(mid*1.6)+4*fold+.09*bank;
            double chamber=u+84+8*sin(v*.082+phase)+grit*.7;
            double shelf=102+floor((broad+.3*mid)*4)*2+3*sin(v*.12)+.12*chamber;
            double roof=151+12*fold+5*mid-.32*abs(chamber);
            double fissure=u-28+grit*.5+9*sin(v*.095+phase);
            int caveRoof=0, caveFloor=0;
            boolean belowAir=false;
            var coarseSeam = new VerticalNoise(x+.41*z,11);
            var fineSeam = new VerticalNoise(z-.3*x,4);
            double wallBase=abs(stream)<100 ? lane.radius()+19+6*sin(phase+v*.052)+9*mid : 0;
            double galleryBase=main ? v+12+9*sin(u*.052+phase)+mid*7 : 0;
            double drift=main && port ? u-94-6*WindField.smooth((v+36)/26)*sin((v+31)*.108) : 0;
            double portWidth=main && port ? 9+11*WindField.smooth((v+33)/28)+grit*.32 : 0;
            for (int y=base;y<=cap;y++) {
                double dy=y-lane.y();
                boolean open=sq(stream)+sq(dy)<sq(lane.radius()+4);
                double seam=open ? 0 : coarseSeam.at(y+mid*4)*4+fineSeam.at(y)*1.6;
                if(!open && massif && abs(arch)<43 && y<cap-7)
                    open=abs(arch+seam+.22*(y-arcade))+.58*abs(y-arcade+seam)<23+mid*6;
                if (!open && abs(stream)<100) {
                    // Opposite walls retreat by different amounts across successive beds.
                    double wall=wallBase+.13*dy-abs(dy)*.36+seam+4*sin(y*.26+fold);
                    open=abs(bank+.23*dy)<wall && y<lip+seam && y>bed+seam*.63;
                }
                if (main && !open) {
                    double ledge=seam+2*sin(.33*y+v*.12);
                    double slot=abs(chamber+.29*(y-120)+ledge)-30-8*fold+max(0,abs(v+19)-26)*.55;
                    double gallery=abs(galleryBase+ledge*.6);
                    boolean buttress=hypot(chamber-7+(y-120)*.1,v+22+mid*4)<4.2+sq((y-125)/11)+fine;
                    open=(!buttress && slot<0 && y>shelf+seam*.36 && y<roof+ledge)
                            || (u<6 && u>-137 && gallery<12+fold*6 &&
                            y>110+grit*.66+gallery*.46 && y<137+7*mid+ledge-gallery*.39)
                            || (abs(fissure+ledge*.6)<6+4*broad+fine*.8 && abs(v-15)<28+grit && y>130)
                            || (abs(chamber+14+ledge)<6+mid*4 && abs(v+10)<12+grit*.4 && y>134);
                    if (port && y>water) {
                        double chamberWidth=portWidth+seam*.6;
                        open|=v<24+grit && abs(drift)<chamberWidth &&
                                y<water+13+chamberWidth*.58+ledge-.49*abs(drift);
                    }
                }
                if(open) {
                    if(!belowAir && y>base) caveFloor=y-1;
                    belowAir=true;
                    continue;
                }
                if(belowAir) caveRoof=y;
                belowAir=false;
                Block material = y>cap-4 ? Blocks.END_STONE : abs(y-band)<1.4+mid*.9 ? STRAND :
                        y<cap-43+grit+strata[y]+seam ? DEEP : SHALE;
                double lamina=y+mid*3+broad*4+seam*.48;
                if (y<cap-6 && abs(y-band)>3 && floorMod((int)lamina,29)<2)
                    material=material==DEEP?SHALE:DEEP;
                if (y<cap-9 && (abs(lamina-129)<1.4 && fold>.16 || abs(y-band)<4 && mid>.6))
                    material=mid+fine>.91?NACRE:STRAND;
                if (!main && !massif && y<cap-2 && y>base+1 && abs(y-band)>2) {
                    // A broken nacre seam, like a trace of surf, wraps the small outliers.
                    double surf=y-cap+9+fold*3+seam*.51;
                    if(abs(surf)<1.35 && reef>-.36) material=fine>.11 ? NACRE : STRAND;
                    else if(reef>.45 && surf<-1 && surf>-10-7*broad) material=REEF;
                }
                if (y<cap-4 && abs(y-band)>2 && (main || massif)) {
                    double shelfLine=sin(lamina*.176+2*fold+seam*.045);
                    if(reef+.17*shelfLine>.47 && (y<base+7 || shelfLine>.25 || reef>.74))
                        material=shelfLine>.87 && fine>.22 ? MOSS : REEF;
                    else if(shelfLine<-.89 && reef>-.36) material=fine+mid>.62 ? NACRE : STRAND;
                }
                chunk.setBlockState(pos.set(x,y,z),material.defaultBlockState());
            }
            if (cap>=base && (!passage || abs(cap-lane.y())>lane.radius()+16)) {
                surface(chunk,pos,x,z,cap,gully,fold,fine,mid);
                if ((massif || main && edge>.34) && cap>165) sails(chunk,pos,x,z,cap,u,v);
            }
            if ((main || massif) && abs(stream)>lane.radius()+8 && !(port && abs(u-94)<24 && v<0)) {
                if (reef>.32 && hash(x,z)<-.62 && chunk.getBlockState(pos.set(x,base,z)).is(REEF))
                    trail(chunk,pos,x,z,base-1,(int)(8+reef*20+fine*7+hash(x,z-3)*11));
                else crystals(chunk,pos,x,z,base,28,false);
                if (caveRoof-caveFloor>11 && caveFloor!=0 && !belowAir) {
                    surface(chunk,pos,x,z,caveFloor,gully,fold,fine,mid);
                    crystals(chunk,pos,x,z,caveRoof,caveFloor+5,true);
                }
            }
            if(!main && !massif && cap>base+4 && base>37 && abs(stream)>lane.radius()+10
                    && !(u>10 && u<110 && v<-135 && v>-210) && reef>.22 && hash(x+34,z)<-.66
                    && !chunk.getBlockState(pos.set(x,base,z)).isAir()) {
                trail(chunk,pos,x,z,base-1,4+(int)(reef*9+3*fine));
            }
            docks(chunk,pos,x,z,u,v,water,stream);
        }

        void docks(ChunkAccess chunk, BlockPos.MutableBlockPos pos, int x, int z, double u, double v,
                   int water, double stream) {
            var lane=range.lane();
            if (port && abs(u-94)<48 && v>-204 && v<10 &&
                    (abs(stream)>lane.radius()+6 || abs(water-lane.y())>lane.radius()+23))
                port(chunk,pos,x,z,u,v,water);
            // Put the drydock on the bank opposite the permanent lane's bend.
            double dock=side>0 ? u : 188-u;
            if (dock>10 && dock<100 && v< -143 && v> -200)
                Shipyard.build(chunk,pos,x,z,dock,-v,water,hash(x,z),port);
        }

        void trail(ChunkAccess c,BlockPos.MutableBlockPos p,int x,int z,int start,int length) {
            for(int y=start;y>max(27,start-length);y--) {
                if(!c.getBlockState(p.set(x,y,z)).isAir()) break;
                c.setBlockState(p,GardenContent.KELP.defaultBlockState()
                        .setValue(GardenPlant.LIT,hash(x+y*31,z)>.963));
            }
        }

        // Anchor at the side of the uppermost block, so climbing all the way up leads onto land.
        // Use the finished columns of this chunk only, including any harbour cuts.
        void fringe(ChunkAccess c,BlockPos.MutableBlockPos p,int x0,int z0,int[] rims) {
            var lane=range.lane();
            for(int k=0;k<256;k++) {
                int x=x0+(k>>4),z=z0+(k&15),top=rims[k];
                if(top<69 || noise(x+22,z+77,14)<.03 || hash(x-3,z)<-.06) continue;
                if(abs(lane.across(x,z)-lane.offset(lane.along(x,z)))<lane.radius()+10) continue;
                var anchor=c.getBlockState(p.set(x,top,z));
                if(!(anchor.is(Blocks.END_STONE)||anchor.is(STRAND)||anchor.is(MOSS)||anchor.is(NACRE))) continue;
                for(int off:NEIGHBOURS) {
                    int n=k+off;
                    if(n<0 || n>=256 || abs((k&15)-(n&15))>1 || rims[n]>top-5) continue;
                    int a=x0+(n>>4), b=z0+(n&15);
                    if(!c.getBlockState(p.set(a,top+1,b)).isAir()) continue;
                    trail(c,p,a,b,top,(int)(63+54*hash(a,b)+21*noise(a,b,13)));
                }
            }
        }

        void surface(ChunkAccess c, BlockPos.MutableBlockPos p, int x, int z, int y,
                     double gully, double fold, double fine, double mid) {
            if(c.getBlockState(p.set(x,y,z)).isAir() || !c.getBlockState(p.setY(y+1)).isAir()) return;
            double meadow=noise(x+190,z+14,16)+.24*fine;
            double fleck=hash(x+700,z);
            boolean hollow=gully<.22+.1*mid;
            if(hollow || meadow>.65) {
                Block soil=meadow<-.38 ? SHALE : meadow+fleck*.15>.02 ? MOSS : STRAND;
                if(abs(fold)<.062 && meadow<.12) soil=fleck>.82 ? PEARL : NACRE;
                c.setBlockState(p.setY(y),soil.defaultBlockState());
                if (soil==MOSS && fleck>.37) {
                    var flower=meadow+fine*.27>.51 ? BELL : REED;
                    c.setBlockState(p.setY(y+1),flower.defaultBlockState());
                }
            } else if (gully>.56 && mid>.29 && noise(x,z,9)>.15) {
                c.setBlockState(p.setY(y),(fleck>.9?NACRE:STRAND).defaultBlockState());
            }
        }

        // Wind-cut outcrops in small families. Vary the rake and leave air between the ribs.
        void sails(ChunkAccess c, BlockPos.MutableBlockPos p, int x, int z, int cap, double u, double v) {
            int i=(int)floor((u+21)/43),j=(int)floor((v+18)/37);
            if(hash(i+16,j+3)<.03) return;
            double du=u-i*43-5*hash(i+1,j),dv=v-j*37-4*hash(i,j+1);
            double rake=.34+.47*hash(i+33,j);
            double along=du+rake*dv, cross=dv-rake*du;
            if(abs(along)>13 || abs(cross)>8) return;
            double curve=cross-.038*sq(along)+1.4;
            double rib=abs(along-3.7*rint(along/3.7));
            double height=(12+5*hash(i,j+44))*(1-sq((along+2)/12));
            if(height<=0 || abs(curve)>3.4 || !c.getBlockState(p.set(x,cap,z)).is(Blocks.END_STONE)
                    && !c.getBlockState(p).is(STRAND) && !c.getBlockState(p).is(MOSS)) return;
            int h=min(211-cap,(int)(height*max(0,1-abs(curve)/3.4)*max(.22,1-rib*.52)));
            for(int k=1;k<=h;k++) {
                Block rock=k==h && h>5 ? PEARL : k>h*.64 ? NACRE : k<3 ? SHALE : STRAND;
                c.setBlockState(p.set(x,cap+k,z),rock.defaultBlockState());
            }
        }

        void crystals(ChunkAccess c, BlockPos.MutableBlockPos p, int x, int z, int root, int stop,
                      boolean cave) {
            if (root-stop<4 || c.getBlockState(p.set(x,root,z)).isAir()) return;
            // Each outcrop has a solid shoulder, tapering into separate hanging prisms.
            int step=cave?14:23;
            int i=floorDiv(x,step), j=floorDiv(z,step);
            if (hash(i,j)<(cave?-.26:.14)) return;
            double dx=floorMod(x,step)-step*.5-step*.19*hash(i+8,j);
            double dz=floorMod(z,step)-step*.5-step*.19*hash(i,j+9);
            double r=cave ? 3.2 : 5.4+1.6*hash(i+1,j+1);
            double scale=max(1-hypot(dx,dz)/r,max(.68-hypot(dx-4,dz+1)/4,.72-hypot(dx+3,dz-3)/4));
            if (scale<=0) return;
            int shoulder=min(root-stop-2,1+(int)((cave?3:7)*scale));
            for (int k=1;k<=shoulder;k++) {
                if(!c.getBlockState(p.setY(root-k)).isAir()) return;
                c.setBlockState(p,(k==shoulder && scale>.42 ? GLASS : OPAL).defaultBlockState());
            }
            double facet=hash(x+31,z-24);
            if(facet<-.19 || scale<.07) return;
            int bud=root-shoulder;
            int length=min(OpalBud.LIMIT,1+(int)(scale*(cave?8:14)+facet*4));
            length=min(length,bud-stop);
            for(int n=1;n<=length;n++) if(!c.getBlockState(p.setY(bud-n)).isAir()) length=n-1;
            if (length==0) return;
            c.setBlockState(p.setY(bud),SEED_OPAL.defaultBlockState());
            for(int n=1;n<=length;n++) c.setBlockState(p.setY(bud-n),Gravitite.segment(length-n));
        }

        void port(ChunkAccess c, BlockPos.MutableBlockPos p, int x, int z, double u, double v, int y) {
            double t=-v;
            double sweep=Math.clamp((t-32)/151,0,1);
            double bow=sin(PI*sweep);
            double w=u-94-bow*bow*(12+10*sin(2*PI*sweep)), axis=abs(w);
            double rise=4.8*bow*bow;
            y+=(int)rise;
            if (broken && abs(t-104)<13+axis*1.6+hash(x,z)*3) return;
            double span=abs(t-109)/64;
            double wear=noise(x,z,3)+.33*hash(x,z);
            double swell=WindField.smooth(1-abs(t-66)/12)+WindField.smooth(1-abs(t-148)/11);
            double lip=4.4+1.85*swell+.24*sin(t*.17)+.25*wear;
            if(t>=-7 && t<202 && axis<lip) {
                double rib=max(0,1-abs(span-.82)*9)+.58*max(0,1-abs(span-.65)*12);
                int depth=(int)(2+18*pow(min(1,span),3)*WindField.smooth((91-abs(t-109))/25)+
                        (9+axis*.6)*rib+1.7*swell);
                for(int k=1;k<depth;k++) {
                    Block mat=k==depth-1 ? NACRE : axis>lip-1 && k==1 ? STRAND :
                            rib>.4 && axis>2 ? Blocks.PURPUR_PILLAR : Blocks.PURPUR_BLOCK;
                    c.setBlockState(p.set(x,y-k,z),mat.defaultBlockState());
                }
                // The old woven inlay survives at the edges, with a worn strip down the centre.
                double tile=abs(t-12*rint(t/12));
                double braid=abs(axis-abs(tile-3));
                boolean inset=axis>1 && braid<.58 && wear>-.54;
                Block paving=axis>lip-1 ? STRAND : axis>lip-2 ? DEEP :
                        inset ? NACRE : axis>1.3 && wear<-.48 ? SHALE :
                        axis>1.3 && wear>.53 ? Blocks.PURPUR_BLOCK : Blocks.END_STONE_BRICKS;
                c.setBlockState(p.set(x,y,z),paving.defaultBlockState());
                for(int k=1;k<=5;k++) c.setBlockState(p.set(x,y+k,z),Blocks.AIR.defaultBlockState());
                if (rise%1>=.5 && axis<lip-1.23)
                    c.setBlockState(p.setY(y+1),Blocks.END_STONE_BRICK_SLAB.defaultBlockState());
                if (axis>=lip-1.23 && abs(t-109)<55) {
                    double post=abs(t-23*rint(t/23));
                    if(post<.8 && wear>-.63) {
                        c.setBlockState(p.set(x,y+1,z),Blocks.PURPUR_PILLAR.defaultBlockState());
                        c.setBlockState(p.set(x,y+2,z),(sin(t*.19)>0?LANTERN:STRAND).defaultBlockState());
                    } else if (wear>.44) {
                        c.setBlockState(p.set(x,y,z),MOSS.defaultBlockState());
                        c.setBlockState(p.setY(y+1),BELL.defaultBlockState());
                    } else if (sin(t*.19)+wear>-.25) c.setBlockState(p.set(x,y+1,z),Blocks.PURPUR_SLAB.defaultBlockState());
                    if (wear>.31 && t<135 && t>75) {
                        for(int k=0;k<2+(int)(wear*6);k++) {
                            if(!c.getBlockState(p.set(x,y-depth-k,z)).isAir())break;
                            c.setBlockState(p,VEIL.defaultBlockState());
                        }
                    }
                }
            }
            // Pairs of curved ribs sweep out, then turn their tapered tips towards the path.
            for(int rib=0;rib<3;rib++) {
                double centre=76+rib*16, h=13+4*sin(PI*rib*.5)+(w<0?2:0);
                if(abs(t-centre)>9 || axis>12) continue;
                for(int k=-7;k<=h;k++) {
                    double a=max(0,k/h), drift=6+3.6*sin(a*PI)-5.3*pow(a,3);
                    double width=1.94-a*1.14;
                    if(hypot(t-centre+5*a*a,(axis-drift)*.78)>width) continue;
                    Block stone=k>=h-1 ? LANTERN : k<0 ? SHALE :
                            axis<drift ? STRAND : k%6==0 ? NACRE : Blocks.PURPUR_BLOCK;
                    c.setBlockState(p.set(x,y+k,z),stone.defaultBlockState());
                }
            }
            // A sheltered place facing the gap. A ribbed half-roof still stands on the lee side.
            double bx=w+8, bz=t-126;
            double bay=hypot(bx,bz*.83);
            if(bay<7.6) {
                int depth=(int)(2+6*WindField.smooth(1-bay/7.6));
                for(int h=0;h<depth;h++) {
                    Block mat=h==0 ? (bay<1.6?NACRE:bay<2.8?DEEP:bay>6.5?STRAND:Blocks.PURPUR_BLOCK)
                            : h==depth-1 ? STRAND : SHALE;
                    c.setBlockState(p.set(x,y-h,z),mat.defaultBlockState());
                }
                for(int h=1;h<=6;h++) c.setBlockState(p.set(x,y+h,z),Blocks.AIR.defaultBlockState());
                if(bay<.85)c.setBlockState(p.setY(y),LANTERN.defaultBlockState());
                boolean pillar=hypot(abs(bz)-6,abs(bx)-3.4)<1.17;
                if(pillar) {
                    int height=bz<0 && bx<0 ? 2 : 8;
                    for(int h=1;h<=height;h++)
                        c.setBlockState(p.setY(y+h),(h==1||h==height?STRAND:Blocks.PURPUR_PILLAR).defaultBlockState());
                } else if(bay>6.36 && bx<2) {
                    c.setBlockState(p.setY(y+1),(wear<-.22?MOSS:Blocks.PURPUR_SLAB).defaultBlockState());
                    if(wear<-.22) c.setBlockState(p.setY(y+2),BELL.defaultBlockState());
                } else if(bx>1.3 && bx<3.6 && abs(bz)<3.7) {
                    c.setBlockState(p.setY(y+1),(bx>2.65?STRAND:Blocks.PURPUR_SLAB).defaultBlockState());
                }
                if(bz+bx*.8>-6+wear && (bx>-4.7 || bz>2)) {
                    double flute=cos(7*atan2(bz,bx));
                    int high=y+6+(int)(6*sqrt(max(0,1-sq(bay/7.7)))+.68*flute);
                    Block shell=bay>6.25 || flute>.48 ? STRAND : Blocks.PURPUR_BLOCK;
                    c.setBlockState(p.setY(high),shell.defaultBlockState());
                    c.setBlockState(p.setY(high-1),shell.defaultBlockState());
                    c.setBlockState(p.setY(high+1),Blocks.PURPUR_SLAB.defaultBlockState());
                    if(bay<.91) {
                        c.setBlockState(p.setY(high-1),DEEP.defaultBlockState());
                        c.setBlockState(p.setY(high-2),PEARL.defaultBlockState());
                    }
                }
            }
            // Tall, mismatched mooring beacons bracket the landings.
            double lamp=abs(t-(w>0?66:148));
            if (lamp<2.15 && abs(axis-5)<1.9) {
                double r=hypot(lamp,axis-5);
                int height=w>0?11:8;
                for(int h=-5;h<=height;h++) {
                    double reach=h<=1 || h==height-3 || h==height-1 ? 2.1 : h<height-3 ? 1.24 : 1;
                    if(r>reach) continue;
                    Block mat=h==height-2 ? LANTERN : h==height?OPAL :
                            h==0 || h==1 || h==height-3 || h==height-1 ? STRAND : Blocks.PURPUR_PILLAR;
                    c.setBlockState(p.set(x,y+h,z),mat.defaultBlockState());
                }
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
        }
    }
}
