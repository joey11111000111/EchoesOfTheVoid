package hu.kovtamas.echoesofthevoid;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static hu.kovtamas.echoesofthevoid.Widow.Move.*;

/** World-space geometry keeps the sea, footsteps and warnings in the same frame as the limbs.
 * Everything in the encounter is directly visible without equipment. */
final class WidowRenderer {
    private static final int MINT=0x75fff1, ICE=0xd6ffff, MAUVE=0xc6a0ff, GOLD=0xffd69a;
    private static final Vec3 Y=new Vec3(0,1,0), X=new Vec3(1,0,0), Z=new Vec3(0,0,1);
    private final VertexConsumer out;
    private final PoseStack.Pose pose;
    private final Vec3 eye;
    private final Frustum frustum;
    private final double clock;

    static void register() {
        ClientWidows.register();
        EntityRenderers.register(Widow.BODY,NoopRenderer::new);
        EntityRenderers.register(Widow.LEG,NoopRenderer::new);
        EntityRenderers.register(Widow.HEAD,NoopRenderer::new);
        LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.register(WidowRenderer::draw);
    }
    private static void draw(LevelRenderContext c) {
        var mc=Minecraft.getInstance();
        if(mc.player==null || mc.level==null) return;
        var bosses=ClientWidows.LOADED;
        boolean lens=mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(GardenContent.LENS);
        var fields=lens ? EbbCore.fields(mc.level) : java.util.List.<AABB>of();
        if(bosses.isEmpty() && fields.isEmpty()) return;
        float partial=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var g=new WidowRenderer(c,mc.level.getGameTime()+partial);
        if(!bosses.isEmpty()) {
            var bounds=mc.player.getBoundingBox().inflate(150);
            for(var w:bosses) if(w.level()==mc.level && !w.isRemoved() && w.basin().getY()>0
                    && bounds.intersects(w.getBoundingBox())) g.widow(w,w.getPosition(partial).add(0,1.05,0));
        }
        if(!fields.isEmpty()) {
            var feet=mc.player.getPosition(partial);
            var frustum=g.frustum;
            for(var box:fields) {
                if(box.distanceToSqr(g.eye)>128*128 || !frustum.isVisible(box)) continue;
                var origin=new Vec3(box.minX,box.minY,box.minZ);
                double size=box.getXsize();
                g.anchorFaces(origin,X,Y,Z,size,feet,0);
                g.anchorFaces(origin,Z,Y,X,size,feet,2);
                g.anchorFaces(origin,X,Z,Y,size,feet,4);
            }
        }
        c.bufferSource().endBatch(RenderTypes.debugQuads());
    }

    private void anchorFaces(Vec3 origin,Vec3 u,Vec3 v,Vec3 normal,double size,Vec3 feet,int seed) {
        for(int side=0;side<2;side++) {
            // Stay just inside the field so a flush wall doesn't flicker.
            var base=origin.add(normal.scale(side==0?.015:size-.015));
            var face=new AABB(base,base.add(u.scale(size)).add(v.scale(size))).inflate(.02);
            if(!frustum.isVisible(face)) continue;
            // Keep the half-block samples on nearby faces, including the exit warning.
            double step=face.distanceToSqr(eye)>48*48 ? 1 : .5;
            var crest=v.scale(.105);
            var wash=v.scale(-.38);
            var relative=feet.subtract(base);
            double distance=abs(relative.dot(normal));
            double time=clock*.025+seed+side;
            int bands=(int)ceil(size/5);
            double spacing=size/bands;
            for(int i=0;i<bands;i++) {
                double phase=time+i*2.4;
                Vec3 last=null;
                int opacity=0;
                for(double x=0;x<=size;x+=step) {
                    double wave=sin(x*.48+phase)+.42*sin(x*.93-time*1.3+i);
                    double y=spacing*(i+.5+.22*wave);
                    var point=base.add(u.scale(x)).add(v.scale(y));
                    double foam=.5+.5*cos(x*.61-phase);
                    int light=(int)((14+80*foam*foam)*min(1,min(x,size-x)));
                    if(last!=null) {
                        ribbon(last,point,point.add(crest),last.add(crest),MINT,opacity,light);
                        ribbon(last,point,point.add(wash),last.add(wash),0x419eb9,opacity/2,light/2);
                    }
                    last=point;
                    opacity=light;
                }
            }
            // A pair of fading wavefronts marks the nearest point to the player's feet.
            if(distance>=5) continue;
            double x=relative.dot(u), y=relative.dot(v);
            if(x< -2 || y< -2 || x>size+2 || y>size+2) continue;
            for(int k=0;k<2;k++) {
                double age=(clock/84+k*.5)%1;
                double radius=.35+age*2.5;
                int light=(int)(125*(1-distance/5)*sin(PI*age));
                Vec3 last=null;
                Vec3 lastOuter=null;
                int previousLight=0;
                for(int j=0;j<=48;j++) {
                    double angle=j*PI/24;
                    double a=x+cos(angle)*radius, b=y+sin(angle)*radius;
                    if(a<.14 || b<.14 || a>size-.14 || b>size-.14) {
                        last=null;
                        continue;
                    }
                    var radial=u.scale(cos(angle)).add(v.scale(sin(angle)));
                    var point=base.add(u.scale(a)).add(v.scale(b));
                    var outer=point.add(radial.scale(.12));
                    int glow=(int)(light*(.72+.28*cos(3*angle-time)));
                    if(last!=null) ribbon(last,point,outer,lastOuter,k==0?ICE:MINT,previousLight,glow);
                    previousLight=glow;
                    lastOuter=outer;
                    last=point;
                }
            }
        }
    }

    private void ribbon(Vec3 a,Vec3 b,Vec3 c,Vec3 d,int tint,int left,int right) {
        // debugQuads already draws both sides. Match the old double blend at the crest.
        if((left|right)==0) return;
        vertex(a,tint,combinedAlpha(left)); vertex(b,tint,combinedAlpha(right));
        vertex(c,tint,0); vertex(d,tint,0);
    }

    private static int combinedAlpha(int a) {
        return 2*a-(a*a+127)/255;
    }
    private WidowRenderer(LevelRenderContext c,double time) {
        out=c.bufferSource().getBuffer(RenderTypes.debugQuads());
        pose=c.poseStack().last();
        eye=c.levelState().cameraRenderState.pos;
        frustum=c.levelState().cameraRenderState.cullFrustum;
        clock=time;
    }
    private void vertex(Vec3 p,int rgb,int a) {
        out.addVertex(pose,(float)(p.x-eye.x),(float)(p.y-eye.y),(float)(p.z-eye.z))
                .setColor(clamp(a,0,255)<<24|rgb);
    }
    private void quad(Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color,int alpha) {
        vertex(a,color,alpha);vertex(b,color,alpha);vertex(c,color,alpha);vertex(d,color,alpha);
    }
    private static Vec3 polar(double a,double r){return new Vec3(sin(a)*r,0,cos(a)*r);}
    private void ring(Vec3 o,double r,double width,int rgb,int alpha) {
        if(r<=0 || alpha<=0)return;
        double outer=r+width;
        if(!frustum.isVisible(new AABB(o.x-outer,o.y-.01,o.z-outer,o.x+outer,o.y+.01,o.z+outer))) return;
        int n=(int)min(128,28+r*3);
        var innerEdge=o.add(0,0,r);
        var outerEdge=o.add(0,0,outer);
        for(int i=1;i<=n;i++) {
            double a=2*PI*i/n, x=sin(a), z=cos(a);
            var nextInner=o.add(x*r,0,z*r);
            var nextOuter=o.add(x*outer,0,z*outer);
            quad(innerEdge,outerEdge,nextOuter,nextInner,rgb,alpha);
            innerEdge=nextInner;
            outerEdge=nextOuter;
        }
    }
    private void sea(Vec3 o,double r,double intensity) {
        double extent=r+3;
        if(intensity<=0 || !frustum.isVisible(new AABB(o.x-extent,o.y-.1,o.z-extent,
                o.x+extent,o.y+.2,o.z+extent))) return;
        // Thin shifting bands of light on a continuous, transparent water surface.
        var rim=o.add(0,0,r);
        for(int i=1;i<=96;i++) {
            var next=o.add(polar(2*PI*i/96,r));
            quad(o,rim,next,o,0x409fb7,(int)(69*intensity));
            rim=next;
        }
        // Broken crests are visible from the ledges as well as right above the surface.
        for(int k=-14;k<=14;k++) {
            double z=k*r/15+.42*sin(clock*.045+k);
            double width=sqrt(max(0,r*r-z*z))*.99;
            if(!frustum.isVisible(new AABB(o.x-width,o.y,o.z+z-1,o.x+width,o.y+.2,o.z+z+1))) continue;
            Vec3 prev=null;
            for(int i=0;i<=56;i++) {
                double x=width*(i/28.-1);
                double a=x*.52+z*.8-clock*.049;
                var p=o.add(x,.065+.042*cos(a),z+.54*sin(a)+.21*cos(a*1.77));
                if(prev!=null) {
                    double foam=.5+.5*cos(a*.71-i*.06+k);
                    var v=new Vec3(0,.045,.055+.19*foam);
                    quad(prev,p,p.add(v),prev.add(v),k%3==0?ICE:MINT,(int)(intensity*(15+108*foam*foam)));
                }
                prev=p;
            }
        }
        for(int j=0;j<260;j++) {
            double z=sin(j*3.54)*r*.95, x=cos(j*8.15)*sqrt(r*r-z*z)*.89;
            double f=.5+.5*sin(j*9+clock*.065);
            var p=o.add(x+.55*sin(j+clock*.027),.045,z);
            double width=.5+1.6*f;
            quad(p.add(-width,0,0),p.add(.1,0,-.085),p.add(width,0,.03),p.add(-.3,0,.08),
                    j%4==0?ICE:MINT,(int)((26+106*f)*intensity));
        }
        for(int i=0;i<4;i++) {
            double a=(clock*.023+i*.25)%1;
            ring(o.add(0,.018,0),r*(.94+.06*a),.095,MINT,(int)(190*(1-a)*intensity));
        }
    }

    private record Facet(double x,double y,double light) {}
    private static final Facet[] HEXAGON=new Facet[6];
    static {
        for(int j=0;j<HEXAGON.length;j++) {
            double a=j*PI/3;
            HEXAGON[j]=new Facet(cos(a),sin(a),.77+.23*sin(a+.5));
        }
    }

    private void rod(Vec3 start,Vec3 end,double r,double s,int rgb,int alpha) {
        var axis=end.subtract(start).normalize();
        var u=axis.cross(abs(axis.y)>.9?X:Y).normalize();
        var v=axis.cross(u);
        var base=start.add(u.scale(r));
        var tip=end.add(u.scale(s));
        for(int j=0;j<HEXAGON.length;j++){
            var next=HEXAGON[(j+1)%HEXAGON.length];
            var radial=u.scale(next.x).add(v.scale(next.y));
            var nextBase=start.add(radial.scale(r));
            var nextTip=end.add(radial.scale(s));
            double light=HEXAGON[j].light;
            int tint=(int)((rgb>>16)*light)<<16 | (int)(((rgb>>8)&255)*light)<<8 | (int)((rgb&255)*light);
            quad(base,nextBase,nextTip,tip,tint,alpha);
            base=nextBase;
            tip=nextTip;
        }
    }
    private void jewel(Vec3 at,double r,int rgb) {
        rod(at.add(0,-r*1.25,0),at,.015,r,rgb,255);
        rod(at,at.add(0,r*1.1,0),r,.015,rgb,255);
    }

    private void widow(Widow w,Vec3 heart) {
        var c=w.center();
        int t=w.time();
        double elapsed=w.finished()?max(0,clock-w.returnStart()):0;
        var move=w.action();
        double alpha=1-ease(elapsed,140,200);
        var seaFloor=c.add(0,-Widow.DEPTH,0);
        sea(seaFloor,Widow.RADIUS,alpha);
        if(eye.y-seaFloor.y<5) {
            var splash=new Vec3(eye.x,seaFloor.y+.09,eye.z);
            for(int i=0;i<4;i++) {
                double f=(clock*.03+i*.25)%1;
                ring(splash,.6+f*4,.09,MINT,(int)((1-f)*200));
            }
        }
        if(w.finished()) {
            if(move==FLOOD && elapsed<36) {
                double ebb=ease(elapsed,0,36);
                sea(c.add(0,w.water()-(w.water()+Widow.DEPTH)*ebb,0),Widow.RADIUS,1.35*(1-ebb));
            }
            if(elapsed<72) body(w,heart,elapsed);
            homecoming(w,heart,elapsed);
            return;
        }
        if(move==FLOOD) sea(c.add(0,w.water(),0),Widow.RADIUS,1.35);
        if(move==WAVE) {
            double r=w.phase()==3 && t>=62?Widow.wave(124-t):Widow.wave(t);
            var o=new Vec3(w.aim().x,c.y,w.aim().z);
            if(t<25) ring(o.add(0,.12,0),5-t*.18,.24,GOLD,230);
            else for(int i=0;i<8;i++) ring(o.add(0,.09+i*.084,0),r-.08*i,.26,i==7?ICE:MINT,210-i*10);
        }
        if(move==STAB && t<25) warning(w.aim(),24-t,GOLD,2.75);
        if(move==STAB && w.phase()==3 && t>=25 && t<54) warning(w.aim(),53-t,MAUVE,3.1);
        if(move==CLIMB && t>=64 && t<121) warning(w.aim(),t<=88?88-t:120-t,t<=88?GOLD:MAUVE,3.6);
        if(move==VEIL) curtains(heart,w.veilAngle(),t);
        body(w,heart,0);
    }

    private static double ease(double t,double start,double end) {
        return WindField.smooth((t-start)/(end-start));
    }

    // The feet hold the last stance while the thorax sinks, then the light lifts free.
    private static Vec3 sinkingHeart(Widow w,Vec3 start,double t) {
        double drop=min(2.6,max(0,start.y-w.center().y-1.6));
        return start.add(w.frame().up().scale(-drop*ease(t,0,34))).add(0,1.4*ease(t,36,68),0);
    }

    private void body(Widow w,Vec3 start,double t) {
        var c=w.center();
        var move=w.action();
        var heart=sinkingHeart(w,start,t);
        double settle=ease(t,0,34), gather=ease(t,24,71);
        double motion=w.finished()?w.returnStart()+12*(1-exp(-t/12)):clock;

        var f=w.frame();
        for(int i=0;i<6;i++) {
            int side=(i%2==0?-1:1),row=i/2;
            double fold=ease(t,13+row*6,52+row*6);
            if(fold>=1) continue;
            double size=1-fold;
            Vec3 foot=w.foot(i,start,w.finished()?w.returnStart():clock);
            var planted=foot;
            foot=foot.lerp(heart,fold).add(f.up().scale(1.2*sin(PI*fold)));
            Vec3 hip=heart.add(f.offset(side*.92,-.38,(1-row)*1.24));
            hip=hip.lerp(heart,fold);
            double bend=move==FALL?1.7:4.1+.55*sin(motion*.14+i);
            Vec3 knee=hip.lerp(foot,.59).add(f.up().scale((bend-1.45*settle)*size));
            Vec3 ankle=foot.lerp(knee,.29);
            boolean weak=w.bright(i);
            int bone=weak?0xb38084:w.hurtTime>6?0xa25098:0x594a88;
            int gem=weak?GOLD:w.marked()==i?0xff77c4:MINT;
            rod(hip,knee,.35*size,.21*size,bone,255);
            rod(knee,ankle,.32*size,.18*size,bone,255);
            rod(ankle,foot,.21*size,.025*size,weak?GOLD:0x9775bc,255);
            rod(knee,knee.lerp(ankle,.18),.37*size,.27*size,0x9375c1,255);
            jewel(knee,.28*size,gem);
            jewel(ankle,(weak?.39:.215)*size,gem);
            if(fold>0) {
                jewel(foot,.19*sin(PI*fold),ICE);
                if(abs(planted.y-c.y)<.2) ring(planted.add(0,.06,0),.7+fold*2,.09,MINT,(int)(180*size));
            }
            if(fold==0 && abs(foot.y-c.y)<.2 && w.wall()<.1) {
                var o=foot.add(0,.055,0);
                ring(o,.54,.14,ICE,250);
                ring(o,.68,.38,MINT,78);
                for(int k=0;k<3;k++){
                    double a=(clock*.032+i*.12+k/3.)%1;
                    ring(o,.72+a*1.23,.14,gem,(int)(255*(1-a*.78)));
                    ring(o.add(0,.035,0),.7+a*1.23,.069,ICE,(int)(240*(1-a)));
                }
            }
        }
        // Ribbed mantle flowing backwards. A small negative space between ribbons reveals the core.
        boolean exposed=w.exposed(), finished=w.finished();
        for(int j=0;j<17;j++) {
            double a=2*PI*j/17;
            double dx=sin(a),dy=cos(a),span=7+2.5*sin(j*15);
            Vec3 last=null,edge=null;
            for(int i=0;i<=17;i++) {
                double u=i/17., length=u*span;
                double drift=sin(motion*.082-5*u+j*.3);
                double radius=1.6+u*(exposed?3.6:1.35);
                var point=heart.add(f.offset(dx*radius+drift*u,dy*radius+.38+u*(drift-1.6),.85-length));
                var end=point.add(f.offset(.64*dy*(1-u*.95),-.64*dx*(1-u*.95),.12));
                if(finished) {
                    double curl=ease(t,17+12*(1-u)+j%5,53+14*(1-u)+j%5);
                    var arc=f.up().scale(2*u*sin(PI*curl));
                    point=point.lerp(heart,curl).add(arc);
                    end=end.lerp(heart,curl).add(arc);
                }
                if(i>0) {
                    quad(last,edge,end,point,j%3==0?0xc2a5ff:0x9974dc,(int)((exposed?82:148)*(1-u*.84)));
                    quad(last,last.lerp(edge,.09),point.lerp(end,.09),point,0xedc9ff,(int)(220*(1-u*.7)));
                }
                last=point;edge=end;
            }
        }
        double pulse=.84+.1*sin(clock*.25);
        if(t<64) jewel(heart,pulse*(1-ease(t,42,64)),t>28 || w.exposed()?0x8cfff8:0x317791);
        ring(heart,(1+.12*sin(clock*.19))*(1-gather),.08,MINT,w.exposed()?230:60);
        if(gather>=1) return;
        var face=w.face(heart).add(f.up().scale(-.95*settle)).lerp(heart,gather);
        double scale=1-gather;
        f=new Widow.Frame(f.forward().scale(scale),f.side().scale(scale),f.up().scale(scale));
        // A scalloped veil fans out from the hood, in long independently drifting folds.
        for(int j=0;j<14;j++) {
            int side=(j%2==0?1:-1);
            double a=1+j/2*.31;
            double dx=1.9*sin(a),dz=1.9*cos(a),span=9+3*cos(j);
            Vec3 prev=null,tip=null;
            for(int i=0;i<=18;i++) {
                double u=i/18., wave=sin(motion*.082+j*.77-5*u);
                double x=side*(dx+u*(3.25+1.6*wave));
                double y=.28+u*(wave*1.1-.63*(j%5))+sin(PI*u)*.85;
                var p=face.add(f.offset(x,y,dz-u*span));
                var q=p.add(f.offset(side*.35*(1-u),-(1-u)*(.87+u),.05));
                if(finished) {
                    double curl=ease(t,20+14*(1-u),55+12*(1-u));
                    p=p.lerp(heart,curl);
                    q=q.lerp(heart,curl);
                }
                if(i>0) {
                    quad(prev,tip,q,p,j%4==0?0xcbbaff:0x9161db,(int)(143-90*u));
                    quad(prev,prev.lerp(tip,.06),p.lerp(q,.06),p,0xefd4ff,193);
                }
                prev=p;tip=q;
            }
        }
        var top=face.add(f.up().scale(1.95));
        for(int i=0;i<24;i++) {
            double a=2*PI*i/24,b=a+PI/12;
            Vec3 u=f.offset(sin(a),0,cos(a)),v=f.offset(sin(b),0,cos(b));
            var l=face.add(u.scale(1.96)).add(f.up().scale(.32+.19*cos(a*8)));
            var r=face.add(v.scale(1.96)).add(f.up().scale(.32+.19*cos(b*8)));
            var m=face.add(u.scale(1.24)).add(f.up().scale(1.5));
            var n=face.add(v.scale(1.24)).add(f.up().scale(1.5));
            quad(top,m,n,top,0xb595e8,255);
            quad(m,l,r,n,i%3==0?0xaa8be2:0x705ca6,236);
            quad(l,r,r.add(f.up().scale(-.09)),l.add(f.up().scale(-.09)),0xe7caff,246);
            Vec3 left=face.add(u.scale(1.3)),right=face.add(v.scale(1.3));
            quad(left,right,n,m,0x201a42,255);
            quad(left,face.add(f.up().scale(-1.3)),face.add(f.up().scale(-1.3)),right,0x17152e,255);
        }
        for(int i=-4;i<=4;i++) {
            double a=i*.19;
            jewel(face.add(f.offset(sin(a)*1.37,-.5+.81*a*a,cos(a)*1.37)),.086*scale,ICE);
        }
    }

    private static Vec3 passage(Vec3 from,Vec3 to,double t) {
        double u=ease(t,68,142);
        return from.lerp(to,u).add(0,5.2*sin(PI*u)+1.55*u*(1-ease(t,120,150)),0);
    }

    private void homecoming(Widow w,Vec3 heart,double t) {
        if(t<40) return;
        var above=w.basin().above();
        var base=Vec3.atBottomCenterOf(above);
        var target=base.add(0,.625,0);
        if(t>116) {
            for(int i=0;i<3;i++) {
                double front=clamp((t-116-i*14)/44,0,1);
                if(front>0 && front<1) ring(base.add(0,.022-front*.65,0),.24+front*2.9,.09*(1-front),
                        i==1?GOLD:MINT,(int)(210*sin(PI*front)));
            }
        }
        if(t>=TidalBasin.ARRIVAL || w.level().getBlockState(above).is(GardenContent.EBB)) return;
        var source=sinkingHeart(w,heart,t);
        var gem=passage(source,target,t);
        // Three strands unwind behind the heart and end on the three prongs.
        double glow=ease(t,42,67)*(1-ease(t,126,150));
        for(int i=0;i<3;i++) {
            Vec3 last=gem;
            for(int k=1;k<=28;k++) {
                double u=k/28.;
                double a=i*PI*2/3+t*.09-u*4;
                var p=passage(source,target,t-21*u)
                        .add(polar(a,glow*(.35+u)*sin(PI*u))).add(0,.62*glow*sin(a)*u,0);
                double r=glow*(1-u)*.075;
                rod(last,p,r+.002,r,i==1?MAUVE:MINT,(int)(205*glow*(1-u)));
                if(k%7==0 && r>.002) jewel(p,.025+r,ICE);
                last=p;
            }
        }
        var models=Minecraft.getInstance().getModelManager();
        double land=ease(t,96,150);
        double size=ease(t,40,58)*(3.1-2.1*land);
        apparition(models.getModel(SkyAnchorModel.GEM),gem,size,size,.625,2*PI*ease(t,50,150),true);
        if(t>105 && w.level().isEmptyBlock(above)) {
            double rise=ease(t,105,149);
            apparition(models.getModel(SkyAnchorModel.FRAME),base,1+.6*(1-rise),rise,0,
                    (rise-1)*PI*2/3,false);
        }
    }

    // Trace the actual baked facets so the final silhouette meets the placed block.
    private void apparition(QuadCollection model,Vec3 center,double width,double height,double pivot,
                            double angle,boolean gem) {
        if(model==null || height<=0) return;
        double x=cos(angle)*width,z=sin(angle)*width;
        for(var face:model.getAll()) {
            var n=face.direction();
            int tint=gem ? (n.getStepY()>0?ICE:n.getStepX()>0?MINT:0x42cfa9)
                    : n.getStepY()>0?GOLD:n.getStepZ()>0?0x15a880:0x156357;
            for(int i=0;i<4;i++) {
                var p=face.position(i);
                double a=p.x()-.5,b=p.z()-.5;
                vertex(center.add(x*a-z*b,(p.y()-pivot)*height,z*a+x*b),tint,
                        gem?242:(int)(225*sqrt(height)));
            }
        }
    }

    private void warning(Vec3 q,int left,int color,double r) {
        var p=q.add(0,.1,0);
        ring(p,r,.105,color,232);
        ring(p,r*left/30,.17,color,222);
        for(int j=0;j<10;j++) {
            var b=p.add(polar(j*PI/5,r));
            rod(b,b.add(0,2.1,0),.102,.015,color,219);
        }
    }

    private void curtains(Vec3 heart,double a,int t) {
        for(int j=0;j<3;j++) {
            double phase=a+2*PI*j/3;
            for(int k=-3;k<=3;k++) {
                var d=polar(phase+k*.061,1);
                for(int i=0;i<13;i++) {
                    var p=heart.add(d.scale(2*i));
                    var q=p.add(d.scale(2));
                    double s=sin(clock*.11+i*.5+k*.19);
                    quad(p.add(0,-7+s,0),q.add(0,-7+s,0),q.add(0,5+s,0),p.add(0,5+s,0),
                            k==0?0xf9d3ff:MAUVE,t<26?22:47);
                    quad(p.add(0,-5,0),q.add(0,-5,0),q.add(0,-4.8,0),p.add(0,-4.8,0),ICE,150);
                }
            }
        }
    }
}
