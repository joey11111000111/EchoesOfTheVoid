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
import static hu.kovtamas.echoesofthevoid.WidowCombat.*;

/** One translucent pass for local fields, the duellists and their telegraphs. */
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
        EntityRenderers.register(Widow.GUARD,NoopRenderer::new);
        LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.register(WidowRenderer::draw);
    }

    static double animationTime(long ticks,float partial) {
        // Adding a float directly would round away sub-tick motion in older worlds.
        return (double)ticks+partial;
    }

    private static void draw(LevelRenderContext c) {
        var mc=Minecraft.getInstance();
        if(mc.player==null || mc.level==null) return;
        var bosses=ClientWidows.LOADED;
        boolean lens=mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(GardenContent.LENS);
        var fields=lens ? EbbCore.fields(mc.level) : java.util.List.<AABB>of();
        if(bosses.isEmpty() && fields.isEmpty()) return;
        float partial=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var g=new WidowRenderer(c,animationTime(mc.level.getGameTime(),partial));
        if(!bosses.isEmpty()) {
            var bounds=mc.player.getBoundingBox().inflate(150);
            for(var w:bosses) if(w.level()==mc.level && !w.isRemoved() && w.basin().getY()>0
                    && bounds.intersects(w.getBoundingBox())) g.duel(w,w.getPosition(partial));
        }
        if(!fields.isEmpty()) {
            var feet=mc.player.getPosition(partial);
            var frustum=g.frustum;
            for(var box:fields) {
                if(box.distanceToSqr(g.eye)>128*128 || !frustum.isVisible(box)) continue;
                var origin=new Vec3(box.minX,box.minY,box.minZ);
                double width=box.getXsize(), height=box.getYsize();
                g.anchorFaces(origin,X,Y,Z,width,height,width,feet,0);
                g.anchorFaces(origin,Z,Y,X,width,height,width,feet,2);
                g.anchorFaces(origin,X,Z,Y,width,width,height,feet,4);
            }
        }
        c.bufferSource().endBatch(RenderTypes.debugQuads());
    }

    private void anchorFaces(Vec3 origin,Vec3 u,Vec3 v,Vec3 normal,double width,double height,double depth,Vec3 feet,int seed) {
        for(int side=0;side<2;side++) {
            // Stay just inside the field so a flush wall doesn't flicker.
            var base=origin.add(normal.scale(side==0?.015:depth-.015));
            var face=new AABB(base,base.add(u.scale(width)).add(v.scale(height))).inflate(.02);
            if(!frustum.isVisible(face)) continue;
            // Keep the half-block samples on nearby faces, including the exit warning.
            double step=face.distanceToSqr(eye)>48*48 ? 1 : .5;
            var crest=v.scale(.105);
            var wash=v.scale(-.38);
            var relative=feet.subtract(base);
            double distance=abs(relative.dot(normal));
            double time=clock*.025+seed+side;
            int bands=(int)ceil(height/5);
            double spacing=height/bands;
            for(int i=0;i<bands;i++) {
                double phase=time+i*2.4;
                Vec3 last=null;
                int opacity=0;
                for(double x=0;x<=width;x+=step) {
                    double wave=sin(x*.48+phase)+.42*sin(x*.93-time*1.3+i);
                    double y=spacing*(i+.5+.22*wave);
                    var point=base.add(u.scale(x)).add(v.scale(y));
                    double foam=.5+.5*cos(x*.61-phase);
                    int light=(int)((14+80*foam*foam)*min(1,min(x,width-x)));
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
            if(x< -2 || y< -2 || x>width+2 || y>height+2) continue;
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
                    if(a<.14 || b<.14 || a>width-.14 || b>height-.14) {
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
        vertex(p.x,p.y,p.z,rgb,a);
    }
    private void vertex(double x,double y,double z,int rgb,int a) {
        out.addVertex(pose,(float)(x-eye.x),(float)(y-eye.y),(float)(z-eye.z))
                .setColor(clamp(a,0,255)<<24|rgb);
    }
    private void quad(Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color,int alpha) {
        vertex(a,color,alpha);vertex(b,color,alpha);vertex(c,color,alpha);vertex(d,color,alpha);
    }
    private static Vec3 polar(double a,double r){return new Vec3(sin(a)*r,0,cos(a)*r);}
    private static int segments(double r){return (int)min(128,28+r*3);}
    private boolean ringVisible(Vec3 o,double outer) {
        return frustum.isVisible(new AABB(o.x-outer,o.y-.01,o.z-outer,o.x+outer,o.y+.01,o.z+outer));
    }

    // Both fixed rims share the same offsets, independent of the world and camera.
    private static final double RIM_INNER=DuelField.R-.05, RIM_OUTER=RIM_INNER+.13;
    private record RimEdge(double x,double z,double outerX,double outerZ) {}
    private static final RimEdge[] RIM=new RimEdge[segments(RIM_INNER)+1];
    static {
        for(int i=0;i<RIM.length;i++) {
            double a=2*PI*i/(RIM.length-1), x=sin(a), z=cos(a);
            RIM[i]=new RimEdge(x*RIM_INNER,z*RIM_INNER,x*RIM_OUTER,z*RIM_OUTER);
        }
    }

    private void rim(Vec3 o,int rgb,int alpha) {
        if(!ringVisible(o,RIM_OUTER)) return;
        for(int i=1;i<RIM.length;i++) {
            var a=RIM[i-1];
            var b=RIM[i];
            vertex(o.x+a.x,o.y,o.z+a.z,rgb,alpha);
            vertex(o.x+a.outerX,o.y,o.z+a.outerZ,rgb,alpha);
            vertex(o.x+b.outerX,o.y,o.z+b.outerZ,rgb,alpha);
            vertex(o.x+b.x,o.y,o.z+b.z,rgb,alpha);
        }
    }

    private void ring(Vec3 o,double r,double width,int rgb,int alpha) {
        if(r<=0 || alpha<=0)return;
        double outer=r+width;
        if(!ringVisible(o,outer)) return;
        int n=segments(r);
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

    private static double ease(double t,double start,double end) {
        return WindField.smooth((t-start)/(end-start));
    }

    private static final double ARC_HEIGHT=5.2, LANDING_LIFT=1.55;
    static final int TRAIL_TICKS=21;
    private static double passageProgress(double t) { return ease(t,68,142); }
    static Vec3 passage(Vec3 from,Vec3 to,double t) {
        double u=passageProgress(t);
        return from.lerp(to,u).add(0,ARC_HEIGHT*sin(PI*u)+LANDING_LIFT*u*(1-ease(t,120,150)),0);
    }

    static AABB trailBounds(Vec3 source,Vec3 target,double t) {
        // Progress is monotone. The arc only lifts, and the spiral plus jewels reach at most 1.45.
        var tail=source.lerp(target,passageProgress(t-TRAIL_TICKS));
        var head=source.lerp(target,passageProgress(t));
        return new AABB(tail,head).expandTowards(0,ARC_HEIGHT+LANDING_LIFT,0).inflate(1.5);
    }

    private void homecoming(Widow w,Vec3 heart,double t) {
        if(t<40) return;
        var above=w.basin().above();
        var base=Vec3.atBottomCenterOf(above);
        if(t>116) {
            for(int i=0;i<3;i++) {
                double front=clamp((t-116-i*14)/44,0,1);
                if(front>0 && front<1) ring(base.add(0,.022-front*.65,0),.24+front*2.9,.09*(1-front),
                        i==1?GOLD:MINT,(int)(210*sin(PI*front)));
            }
        }
        if(t>=TidalBasin.ARRIVAL || w.level().getBlockState(above).is(GardenContent.EBB)) return;
        var target=base.add(0,.625,0);
        var source=heart.add(0,1.4*ease(t,36,68),0);
        var gem=passage(source,target,t);
        double glow=ease(t,42,67)*(1-ease(t,126,150));
        if(glow>0 && frustum.isVisible(trailBounds(source,target,t))) strands(source,target,gem,t,glow);

        // The moving crystal and the stationary frame can enter the view separately.
        if(frustum.isVisible(AABB.ofSize(gem,2,2,2))) {
            double land=ease(t,96,150);
            double size=ease(t,40,58)*(1.65-.65*land);
            var model=Minecraft.getInstance().getModelManager().getModel(SkyAnchorModel.GEM);
            apparition(model,gem,size,size,.625,2*PI*ease(t,50,150),true);
        }
        if(t>105 && frustum.isVisible(new AABB(above).inflate(.5)) && w.level().isEmptyBlock(above)) {
            double rise=ease(t,105,149);
            var model=Minecraft.getInstance().getModelManager().getModel(SkyAnchorModel.FRAME);
            apparition(model,base,1+.6*(1-rise),rise,0,(rise-1)*PI*2/3,false);
        }
    }

    private void strands(Vec3 source,Vec3 target,Vec3 gem,double t,double glow) {
        for(int i=0;i<3;i++) {
            Vec3 last=gem;
            for(int k=1;k<=28;k++) {
                double u=k/28.;
                int alpha=(int)(205*glow*(1-u));
                // Opacity only decreases. At zero the jewels are already below their size cutoff.
                if(alpha==0) break;
                double a=i*PI*2/3+t*.09-u*4;
                var p=passage(source,target,t-TRAIL_TICKS*u)
                        .add(polar(a,glow*(.35+u)*sin(PI*u))).add(0,.62*glow*sin(a)*u,0);
                double r=glow*(1-u)*.075;
                rod(last,p,r+.002,r,i==1?MAUVE:MINT,alpha);
                if(k%7==0 && r>.002) jewel(p,.025+r,ICE);
                last=p;
            }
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
        double outer=max(r+.105,r*left/30+.17);
        if(!frustum.isVisible(new AABB(p.x-outer,p.y-.01,p.z-outer,p.x+outer,p.y+2.11,p.z+outer))) return;
        ring(p,r,.105,color,232);
        ring(p,r*left/30,.17,color,222);
        for(int j=0;j<10;j++) {
            var b=p.add(polar(j*PI/5,r));
            rod(b,b.add(0,2.1,0),.102,.015,color,219);
        }
    }


    private record Pose(Vec3 base,Vec3 right,Vec3 forward) {
        Vec3 at(double x,double y,double z) {
            return base.add(x*right.x+z*forward.x,y,x*right.z+z*forward.z);
        }
    }

    private void duel(Widow w,Vec3 feet) {
        var c=w.center();
        boolean guard=w.getType()==Widow.GUARD;
        if(!guard && !frustum.isVisible(new AABB(c.x-23,c.y-4,c.z-23,c.x+23,c.y+23,c.z+23))) return;
        var pose=new Pose(feet,polar(w.angle()+PI/2,1),polar(w.angle(),1));
        double end=w.finished()?max(0,clock-w.returnStart()):0;
        var heart=pose.at(0,1.96,.28);
        boolean visible=frustum.isVisible(w.getBoundingBox().inflate(4));
        if(guard) {
            if(visible) guard(w,pose);
            if(w.action()==STRIKE && w.time()<=SLASH) {
                var target=w.aim().add(0,.08,0);
                ring(target,BLADE_REACH,.06,GOLD,210);
                ring(target,BLADE_REACH*(1-clamp((w.time()+clock%1)/SLASH,0,1)),.06,ICE,185);
            }
            return;
        }
        if(!w.finished()) {
            shell(c,w);
            telegraph(w,feet);
        }
        if(visible && end<68) spirit(w,pose,end);
        if(w.finished()) homecoming(w,heart,end);
    }

    private void shell(Vec3 c,Widow w) {
        double r=DuelField.R;
        int t=w.time();
        boolean forming=w.action()==RISE;
        double seal=forming?ease(t,0,20):1;
        double high=DuelField.HEIGHT+1.8;
        int tint=w.aerial()?MINT:MAUVE;
        rim(c.add(0,.055,0),tint,176);
        rim(c.add(0,high,0),tint,115);
        double pulse=forming ? 1-ease(t,13,39):w.action()==RELEASE?
                ease(t,BREAK-8,BREAK)*(1-ease(t,BREAK,ASCENSION)):0;
        // The four portcullises are spectral. No temporary blocks survive a logout.
        for(int i=0;i<4;i++) {
            var gate=new Pose(c,polar(i*PI/2+PI/2,1),polar(i*PI/2,1));
            if(!frustum.isVisible(new AABB(gate.at(0,3.5,r),gate.at(0,4,r)).inflate(4))) continue;
            for(int j=-3;j<=3;j++) {
                var low=gate.at(j,7*(1-seal),r-.035*j*j);
                rod(low,low.add(0,7*seal,0),.052,.085,tint,135);
            }
            rod(gate.at(-3,7*(1-seal)+.2,r-.32),gate.at(3,7*(1-seal)+.2,r-.32),.085,.085,GOLD,180);
        }
        var near=eye.subtract(c);
        boolean edge=abs(near.horizontalDistance()-r)<3;
        if(!edge && pulse==0) return;
        for(int j=0;j<64;j++) {
            var a=c.add(polar(j*PI/32,r));
            var b=c.add(polar((j+1)*PI/32,r));
            double d=eye.subtract(a).horizontalDistance();
            double glow=max(pulse,1-d/5);
            int light=(int)(157*glow);
            if(light<=0) continue;
            int wall=(int)(32*glow);
            if(wall>0) quad(a,b,b.add(0,high,0),a.add(0,high,0),tint,wall);
            double crest=high*(1-seal)+.18*sin(clock*.2+j);
            quad(a.add(0,crest,0),b.add(0,crest,0),b.add(0,crest+.22,0),a.add(0,crest+.22,0),
                    ICE,light);
        }
    }

    private void telegraph(Widow w,Vec3 feet) {
        int t=w.time();
        var q=w.aim();
        switch(w.action()) {
            case LUNGE -> {
                int windup=w.aerial()?14:21;
                if(t>=windup || !frustum.isVisible(new AABB(feet,q).inflate(1.35))) return;
                var side=polar(w.angle()+PI/2,1.28);
                for(int sign:new int[]{-1,1}) {
                    var offset=side.scale(sign).add(0,.14,0);
                    rod(feet.add(offset),q.add(offset),.045,.04,GOLD,115+110*t/windup);
                }
                ring(q.add(0,.06,0),.7,.08,GOLD,214);
            }
            case SWEEP -> {
                if(t<=20) {
                    ring(feet.add(0,.39,0),4.8,.12,GOLD,202);
                    ring(feet.add(0,.39,0),4.8*t/18,.13,ICE,185);
                }
            }
            case PLUNGE -> {
                if(t<=32) warning(q,32-t,GOLD,3.15);
                else for(int i=0;i<3;i++)
                    ring(q.add(0,.065+.12*i,0),Widow.wave(t)-.12*i,.19,i==1?ICE:MINT,200-i*32);
            }
            case SALVO -> {
                for(int i=0;i<SPEARS;i++) {
                    if(t>impact(i)) continue;
                    boolean locked=w.locked(i);
                    var a=w.spearOrigin(i);
                    var b=locked?w.spearGoal(i):q.add(0,.8,0);
                    if(!frustum.isVisible(new AABB(a,b).inflate(3))) continue;
                    var dir=b.subtract(a).normalize();
                    var tip=locked?a.lerp(b,clamp((t-launch(i)+clock%1)/FLIGHT,0,1)):a;
                    trident(tip.subtract(dir.scale(2.5)),tip,.7,locked?GOLD:MAUVE,210);
                    if(locked) {
                        var floor=b.add(0,-.7,0);
                        double radius=sqrt(HIT_SQUARED);
                        ring(floor,radius,.09,GOLD,200);
                        ring(floor,radius*(impact(i)-t)/(WINDUP+FLIGHT),.08,ICE,185);
                        if(t<impact(i)) rod(tip,b,.025,.02,ICE,98);
                    }
                }
            }
            case RISE, RELEASE -> transition(w,feet,t+clock%1);
            default -> {}
        }
    }

    private void transition(Widow w,Vec3 feet,double t) {
        boolean opening=w.action()==RISE;
        var heart=feet.add(0,1.96,0);
        var floor=new Vec3(feet.x,w.center().y+.07,feet.z);
        double burst=opening?48:BREAK;
        double duration=opening?AWAKEN:ASCENSION;
        double charge=ease(t,0,burst);
        double bloom=ease(t,burst,burst+16);
        double fade=1-ease(t,burst+11,duration);
        if(!opening && t>=burst) {
            for(int i=0;i<3;i++) {
                double front=clamp((t-burst-4*i)/34,0,1);
                ring(w.center().add(0,.08+17*front,0),DuelField.R*sqrt(front),.22-i*.05,
                        i==1?ICE:MINT,(int)(210*sin(PI*front)));
            }
        }
        if(!frustum.isVisible(new AABB(floor,heart).inflate(8))) return;
        // A spinning shroud draws inward, then peels open into a fan behind her.
        int tint=opening?MAUVE:MINT;
        var f=new Pose(heart,polar(w.angle()+PI/2,1),polar(w.angle(),1));
        int count=opening?8:12;
        for(int i=0;i<count;i++) {
            double a=2*PI*i/count;
            double spin=a+charge*(opening?5:-3);
            double length=(i%2==0?1:.76)*(opening?4.1:6.7);
            var wing=f.at(sin(a)*length,cos(a)*length*(opening?.82:.61)+1,-1.7);
            var root=heart.add(polar(spin,.36));
            Vec3 last=root,edge=root;
            int light=(int)(fade*(150+85*charge));
            for(int k=1;k<=10;k++) {
                double u=k*.1;
                double twist=spin+2.7*u;
                double r=(1.15+3.4*(1-charge))*u+.48*sin(PI*u);
                var curl=heart.lerp(floor,u).add(polar(twist,r)).add(0,2.1*sin(PI*u),0);
                var spread=opening?
                        heart.lerp(wing,u).add(0,sin(PI*u)*.8,0):
                        heart.lerp(wing,u).add(f.right.scale(sin(a)*sin(PI*u)*1.25)).add(0,-sin(PI*u),0);
                var p=curl.lerp(spread,bloom);
                var normal=polar(twist+PI/2,1).lerp(f.right.scale(cos(a)).add(0,-sin(a),0),bloom);
                var q=p.add(normal.scale(sin(PI*u)*(.54+.68*bloom)));
                ribbon(last,p,q,edge,i%2==0?tint:ICE,light/2,light/2);
                var lip=p.lerp(q,.12);
                quad(last,p,q,edge,i%2==0?tint:0x806acc,(int)(light*.27));
                quad(last,p,lip,last.lerp(edge,.12),i%3==0?GOLD:tint,light);
                last=p;
                edge=q;
            }
            if(fade>.08) jewel(last,fade*(.085+.08*charge),i%2==0?ICE:tint);
        }
        double flash=ease(t,burst-8,burst)*(1-ease(t,burst,burst+12));
        if(flash>0) {
            rod(floor,heart.add(0,5,0),.55*flash,.03,ICE,(int)(195*flash));
            ring(heart,.4+6*bloom,.36*flash,ICE,(int)(245*flash));
        }
        ring(floor,1.15+3.4*(1-charge)+2*bloom,.09,tint,(int)(210*fade));
    }

    private void trident(Vec3 butt,Vec3 tip,double scale,int accent,int alpha) {
        var f=tip.subtract(butt).normalize();
        var s=f.cross(abs(f.y)>.9?X:Y).normalize();
        var neck=tip.subtract(f.scale(scale*.83));
        rod(butt,neck,.055*scale,.075*scale,0x966ea5,alpha);
        rod(neck,tip,.13*scale,.009,accent,alpha);
        for(int side:new int[]{-1,1}) {
            var bend=neck.add(s.scale(side*.27*scale)).add(f.scale(.13*scale));
            rod(neck,bend,.085*scale,.07*scale,GOLD,alpha);
            rod(bend,bend.add(f.scale(.54*scale)),.07*scale,.008,accent,alpha);
        }
    }

    private void spirit(Widow w,Pose f,double end) {
        double t=w.time()+clock%1;
        boolean awakening=w.action()==RISE;
        boolean release=w.action()==RELEASE;
        double fade=awakening?ease(t,3,44):1-ease(end,8,66);
        double cast=awakening?ease(t,0,48)*(1-ease(t,55,AWAKEN)):
                release?ease(t,0,BREAK)*(1-ease(t,BREAK+12,ASCENSION)):0;
        int a=(int)(252*fade);
        if(a==0) return;
        int accent=w.aerial()?MINT:MAUVE;
        double bob=.04*sin(clock*.12);
        // Fitted bodice, a faceless dark hood and an open coral diadem.
        rod(f.at(0,1.16,0),f.at(0,2.13,0),.24,.46,0x453261,a);
        rod(f.at(0,2.13,0),f.at(0,2.47,0),.46,.17,0x806acc,a);
        rod(f.at(0,2.32,0),f.at(0,2.91,0),.39,.46,0x312143,a);
        rod(f.at(0,2.91,0),f.at(0,3.16,0),.46,.18,0x9881d9,a);
        rod(f.at(0,2.34,.32),f.at(0,2.9,.27),.15,.34,0x140e32,a);
        for(int j=-3;j<=3;j++) {
            double b=j*.5;
            var base=f.at(.45*sin(b),2.88,.5*cos(b));
            var peak=f.at(.64*sin(b),3.13+.21*cos(j*PI),.56*cos(b));
            rod(base,peak,.092,.008,GOLD,a);
            if(end<20 && j%2==0) jewel(peak,.052+.08*cast,accent);
        }
        boolean piercing=w.action()==LUNGE;
        boolean caught=w.action()==RECOVER && w.aim().y>w.getY()+.5;
        double reach=caught?1:piercing?ease(t,w.aerial()?12:19,w.aerial()?15:22):0;
        double arc=w.action()==SWEEP?(-1.65+3.3*ease(t,12,22)):piercing || caught?0:.2;
        boolean down=w.action()==PLUNGE;
        double tilt=down?-1.42:w.action()==SWEEP?-.19:piercing || caught?-.08:1.04;
        tilt+=cast*.45;
        var grip=f.at(.69+.45*cast,w.action()==SWEEP?.94:1.58+1.06*cast,.2+reach*.75);
        var dir=f.right.scale(sin(arc)*cos(tilt)).add(f.forward.scale(cos(arc)*cos(tilt))).add(0,sin(tilt),0);
        trident(grip.subtract(dir.scale(1.34)),grip.add(dir.scale(2.36)),1.08,piercing?GOLD:MINT,a);
        for(int sign:new int[]{-1,1}) {
            var shoulder=f.at(sign*.44,2.16,0);
            var elbow=f.at(sign*(.66+.23*cast),1.78+.61*cast,.07);
            boolean casting=w.action()==SALVO || w.action()==RALLY;
            var hand=sign==1?grip:casting?f.at(-1.05,2.74,.35):f.at(-.57-.65*cast,1.39+bob+1.4*cast,.57);
            rod(shoulder,elbow,.18,.11,0x9775cc,a);
            rod(elbow,hand,.13,.07,0xd4bbff,a);
            rod(shoulder,f.at(sign*.25,2.04,.34),.115,.06,GOLD,a);
            if(end<27) jewel(f.at(sign*.145,2.68,.554),.046,ICE);
        }
        // Paired translucent ribbons trail the mask and trail off below the waist.
        for(int j=0;j<16;j++) {
            double angle=j*PI/8;
            boolean veil=j>=4 && j<=12;
            double sway=sin(clock*.071+j*.5);
            double endY=.24+.17*cos(j*2.7+clock*.084);
            Vec3 last=null, edge=null, highlight=null;
            for(int i=0;i<=7;i++) {
                double u=i/7., b=angle+.38*u*sway;
                double r=(veil?.42:.235)+u*(veil?.43:.34)+cast*u*u*1.52;
                double y=(veil?2.9:1.52)*(1-u)+u*endY;
                double tail=-u*u*(veil?1.18:.45);
                var p=f.at(sin(b)*r,y,cos(b)*r+tail);
                var q=f.at(sin(b+.45)*r,y,cos(b+.45)*r+tail);
                var nextHighlight=p.lerp(q,.09);
                if(i>0) {
                    quad(last,edge,q,p,j%3==0?accent:0x7253bd,(int)(a*(.74-.55*u)));
                    quad(last,highlight,nextHighlight,p,ICE,(int)(a*(.86-.48*u)));
                }
                last=p;edge=q;highlight=nextHighlight;
            }
        }
        if(end<55) jewel(f.at(0,1.96,.36),(.225+bob+.2*cast)*(1-ease(end,38,55)),MINT);
    }

    private void guard(Widow w,Pose f) {
        double t=w.time()+clock%1;
        double beat=clock*.14+w.getId();
        boolean strike=w.action()==STRIKE;
        double draw=strike?ease(t,0,6):0;
        double cut=strike?ease(t,SLASH-3,SLASH+3):0;
        double hold=strike?1-ease(t,SLASH+4,RESET):0;
        double bob=.068*sin(beat)-.21*draw*hold;
        int shell=0x413076, shade=0x170f35, edge=strike && t<=SLASH+2?GOLD:MINT;
        if(w.action()==EMERGE) ring(f.base.add(0,w.center().y-f.base.y+.055,0),.76,.085,MINT,216);
        // A ray's mantle around a hollow, pointed mask. Fins fold back on the downswing.
        var crown=f.at(0,1.92+bob,.02);
        var keel=f.at(0,.83+bob,-.16);
        var nose=f.at(0,1.22+bob,.53);
        rod(keel,crown,.13,.32,shade,240);
        rod(nose,f.at(0,1.78+bob,.22),.02,.37,shade,255);
        for(int s=-1;s<=1;s+=2) {
            double flap=.17*sin(beat+.6*s)+.26*draw*hold;
            var brow=f.at(s*.42,1.71+bob,.35);
            var horn=f.at(s*.6,2.12+bob,-.22);
            var fin=f.at(s*(1.02-flap*.35),1.25+flap,-.54);
            var back=f.at(0,1.31+bob,-.69);
            quad(crown,brow,fin,back,shell,240);
            quad(keel,back,fin,brow,0x7955bb,185);
            quad(nose,brow,horn,crown,0x9576c4,246);
            rod(brow,horn,.115,.008,MAUVE,245);
            rod(brow,fin,.072,.005,edge,225);
            rod(f.at(s*.04,1.55+bob,.513),brow,.04,.012,ICE,255);
            rod(nose,brow,.011,.036,GOLD,240);
            // Trailing streamers lengthen when pursuing a target.
            var start=keel;
            var mantle=brow;
            for(int j=1;j<=5;j++) {
                double u=j*.2;
                var next=f.at(s*(.19+.23*u)+u*.16*sin(beat-4*u),.91+bob-u*.79,
                        -.21-u*(w.action()==STALK?1.32:.58)+.13*sin(beat+u*5));
                var hem=next.lerp(fin,(1-u)*.59);
                quad(start,mantle,hem,next,shell,196-26*j);
                rod(start,next,.094-.08*u,.08-.08*u,j==5?MINT:MAUVE,215-j*18);
                rod(mantle,hem,.04*(1-u),.016,0x9398fd,155-j*18);
                mantle=hem;
                start=next;
            }
        }
        jewel(f.at(0,1.68+bob,.54),.112,edge);
        double sweep=(1.34*draw-2.95*cut)*hold;
        double reach=.65+.65*sin(PI*cut)*hold;
        var wrist=f.at(.4+reach*sin(sweep),1.02+bob+hold*(.67*draw-.71*cut),reach*cos(sweep));
        rod(f.at(.36,1.42+bob,.04),wrist,.155,.095,shell,247);
        var direction=polar(w.angle()+sweep+.98*(1-draw*hold),1);
        var blade=new Pose(wrist,new Vec3(direction.z,0,-direction.x),direction);
        sickle(blade,edge);
    }

    // Wide bevel, luminous inner edge and a hooked point curving back toward the victim.
    private void sickle(Pose f,int edge) {
        var root=f.at(0,-.21,0);
        var socket=f.at(0,.24,.13);
        rod(root,socket,.065,.09,GOLD,250);
        jewel(socket,.105,edge);
        var spine=socket;
        var lip=socket;
        for(int i=1;i<=8;i++) {
            double u=i/8., a=PI*(u-.5);
            double width=.38*sin(PI*u);
            var outer=f.at(.12*sin(a),.24+.68*cos(a)-.28*u*u,.13+.68*(sin(a)+1));
            var inner=outer.add(0,-width,0).add(f.forward.scale(-width*.45));
            quad(spine,outer,inner,lip,i<4?0x7650ae:0xc2a5eb,250);
            rod(spine,outer,.065*(1-u)+.01,.065*(1-u),edge,255);
            rod(lip,inner,.034,.024,ICE,250);
            spine=outer;
            lip=inner;
        }
    }
}
