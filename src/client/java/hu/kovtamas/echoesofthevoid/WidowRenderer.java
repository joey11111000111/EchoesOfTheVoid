package hu.kovtamas.echoesofthevoid;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static hu.kovtamas.echoesofthevoid.Widow.Move.*;

/** World-space geometry keeps the sea, footsteps and warnings in the same frame as the limbs.
 * Everything in the encounter is directly visible without equipment. */
final class WidowRenderer {
    private static final int MINT=0x75fff1, ICE=0xd6ffff, MAUVE=0xc6a0ff, GOLD=0xffd69a;
    private static final Vec3 Y=new Vec3(0,1,0), X=new Vec3(1,0,0);
    private final VertexConsumer out;
    private final PoseStack.Pose pose;
    private final Vec3 eye;
    private final double clock;

    static void register() {
        EntityRenderers.register(Widow.BODY,NoopRenderer::new);
        EntityRenderers.register(Widow.LEG,NoopRenderer::new);
        EntityRenderers.register(Widow.HEAD,NoopRenderer::new);
        LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.register(WidowRenderer::draw);
    }
    private static void draw(LevelRenderContext c) {
        var mc=Minecraft.getInstance();
        if(mc.player==null || mc.level==null) return;
        var bosses=mc.level.getEntitiesOfClass(Widow.class,mc.player.getBoundingBox().inflate(150),
                w->w.getType()==Widow.BODY && w.origin().getY()>0);
        var fields=EbbCore.fields(mc.level);
        boolean lens=mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(GardenContent.LENS);
        if(bosses.isEmpty() && (!lens || fields.isEmpty())) return;
        float partial=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var g=new WidowRenderer(c,mc.level.getGameTime()+partial);
        for(var w:bosses) g.widow(w,w.getPosition(partial).add(0,1.05,0));
        if(lens) {
            var feet=mc.player.getPosition(partial);
            fields.values().forEach(box->{
                if(box.distanceToSqr(g.eye)>128*128) return;
                var origin=new Vec3(box.minX,box.minY,box.minZ);
                var z=new Vec3(0,0,1);
                double size=box.getXsize();
                g.anchorFaces(origin,X,Y,z,size,feet,0);
                g.anchorFaces(origin,z,Y,X,size,feet,2);
                g.anchorFaces(origin,X,z,Y,size,feet,4);
            });
        }
        c.bufferSource().endBatch(RenderTypes.debugQuads());
    }

    private void anchorFaces(Vec3 origin,Vec3 u,Vec3 v,Vec3 normal,double size,Vec3 feet,int seed) {
        for(int side=0;side<2;side++) {
            // Stay just inside the field so a flush wall doesn't flicker.
            var base=origin.add(normal.scale(side==0?.015:size-.015));
            var relative=feet.subtract(base);
            double distance=abs(relative.dot(normal));
            double time=clock*.025+seed+side;
            int bands=(int)ceil(size/5);
            double spacing=size/bands;
            for(int i=0;i<bands;i++) {
                double phase=time+i*2.4;
                Vec3 last=null;
                int opacity=0;
                for(int j=0;j<=size*2;j++) {
                    double x=j*.5;
                    double wave=sin(x*.48+phase)+.42*sin(x*.93-time*1.3+i);
                    double y=spacing*(i+.5+.22*wave);
                    var point=base.add(u.scale(x)).add(v.scale(y));
                    double foam=.5+.5*cos(x*.61-phase);
                    int light=(int)((14+80*foam*foam)*min(1,min(x,size-x)));
                    if(last!=null) {
                        var crest=v.scale(.105);
                        var wash=v.scale(-.38);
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
        vertex(a,tint,left); vertex(b,tint,right); vertex(c,tint,0); vertex(d,tint,0);
        vertex(d,tint,0); vertex(c,tint,0); vertex(b,tint,right); vertex(a,tint,left);
    }
    private WidowRenderer(LevelRenderContext c,double time) {
        out=c.bufferSource().getBuffer(RenderTypes.debugQuads());
        pose=c.poseStack().last();
        eye=c.levelState().cameraRenderState.pos;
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
        int n=(int)min(128,28+r*3);
        for(int i=0;i<n;i++) {
            double a=2*PI*i/n,b=2*PI*(i+1)/n;
            quad(o.add(polar(a,r)),o.add(polar(a,r+width)),o.add(polar(b,r+width)),o.add(polar(b,r)),rgb,alpha);
        }
    }
    private void sea(Vec3 o,double r,double intensity) {
        // Thin shifting bands of light on a continuous, transparent water surface.
        for(int i=0;i<96;i++) {
            double a=2*PI*i/96,b=2*PI*(i+1)/96;
            var u=polar(a,r);
            var v=polar(b,r);
            quad(o,o.add(u),o.add(v),o,0x409fb7,(int)(69*intensity));
        }
        // Broken crests are visible from the ledges as well as right above the surface.
        for(int k=-14;k<=14;k++) {
            double z=k*r/15+.42*sin(clock*.045+k);
            double width=sqrt(max(0,r*r-z*z))*.99;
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

    private void rod(Vec3 start,Vec3 end,double r,double s,int rgb,int alpha) {
        var axis=end.subtract(start).normalize();
        var u=axis.cross(abs(axis.y)>.9?X:Y).normalize();
        var v=axis.cross(u);
        for(int j=0;j<6;j++){
            double a=j*PI/3,b=a+PI/3;
            var x=u.scale(cos(a)).add(v.scale(sin(a)));
            var y=u.scale(cos(b)).add(v.scale(sin(b)));
            double light=.77+.23*sin(a+.5);
            int tint=(int)((rgb>>16)*light)<<16 | (int)(((rgb>>8)&255)*light)<<8 | (int)((rgb&255)*light);
            quad(start.add(x.scale(r)),start.add(y.scale(r)),end.add(y.scale(s)),end.add(x.scale(s)),tint,alpha);
        }
    }
    private void jewel(Vec3 at,double r,int rgb) {
        rod(at.add(0,-r*1.25,0),at,.015,r,rgb,255);
        rod(at,at.add(0,r*1.1,0),r,.015,rgb,255);
    }

    private void widow(Widow w,Vec3 heart) {
        var c=w.center();
        int t=w.finished()?(int)(clock-w.returnStart()):w.time();
        var move=w.action();
        double alpha=w.finished()?clamp((200-t)/60.,.08,1):1;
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
            if(t>=TidalBasin.ARRIVAL) return;
            var altar=Vec3.atCenterOf(WidowReef.basin(w.origin())).add(0,1.4,0);
            for(int i=0;i<65;i++) {
                double d=clamp((t-i*.6)/42,0,1);
                var p=heart.lerp(altar,d).add(polar(i+clock*.07,(1-d)*4)).add(0,3*sin(d*PI),0);
                if(d<1) jewel(p,.09,i%2==0?MINT:MAUVE);
            }
            jewel(altar,.33,MINT);
            ring(altar.add(0,-.8,0),1.2,.06,MINT,220);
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

        var f=w.frame();
        for(int i=0;i<6;i++) {
            int side=(i%2==0?-1:1),row=i/2;
            Vec3 foot=w.foot(i,heart,clock);
            Vec3 hip=heart.add(f.offset(side*.92,-.38,(1-row)*1.24));
            Vec3 knee=hip.lerp(foot,.59).add(f.up().scale(move==FALL?1.7:4.1+.55*sin(clock*.14+i)));
            Vec3 ankle=foot.lerp(knee,.29);
            boolean weak=w.bright(i);
            int bone=weak?0xb38084:w.hurtTime>6?0xa25098:0x594a88;
            int gem=weak?GOLD:w.marked()==i?0xff77c4:MINT;
            rod(hip,knee,.35,.21,bone,255);
            rod(knee,ankle,.32,.18,bone,255);
            rod(ankle,foot,.21,.025,weak?GOLD:0x9775bc,255);
            rod(knee,knee.lerp(ankle,.18),.37,.27,0x9375c1,255);
            jewel(knee,.28,gem);
            jewel(ankle,weak?.39:.215,gem);
            if(abs(foot.y-c.y)<.2 && w.wall()<.1) {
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
        for(int j=0;j<17;j++) {
            double a=2*PI*j/17;
            Vec3 last=null,edge=null;
            for(int i=0;i<=17;i++) {
                double u=i/17., length=u*(7+2.5*sin(j*15));
                double drift=sin(clock*.082-5*u+j*.3);
                double radius=1.6+u*(w.exposed()?3.6:1.35);
                var point=heart.add(f.offset(sin(a)*radius+drift*u,cos(a)*radius+.38+u*(drift-1.6),.85-length));
                var end=point.add(f.offset(.64*cos(a)*(1-u*.95),-.64*sin(a)*(1-u*.95),.12));
                if(i>0) {
                    quad(last,edge,end,point,j%3==0?0xc2a5ff:0x9974dc,(int)((w.exposed()?82:148)*(1-u*.84)));
                    quad(last,last.lerp(edge,.09),point.lerp(end,.09),point,0xedc9ff,(int)(220*(1-u*.7)));
                }
                last=point;edge=end;
            }
        }
        jewel(heart,.84+.1*sin(clock*.25),w.exposed()?0x8cfff8:0x317791);
        ring(heart,1+.12*sin(clock*.19),.08,MINT,w.exposed()?230:60);
        var face=w.face(heart);
        // A scalloped veil fans out from the hood, in long independently drifting folds.
        for(int j=0;j<14;j++) {
            int side=(j%2==0?1:-1);
            double a=1+j/2*.31;
            Vec3 prev=null,tip=null;
            for(int i=0;i<=18;i++) {
                double u=i/18., wave=sin(clock*.082+j*.77-5*u);
                double x=side*(1.9*sin(a)+u*(3.25+1.6*wave));
                double y=.28+u*(wave*1.1-.63*(j%5))+sin(PI*u)*.85;
                var p=face.add(f.offset(x,y,1.9*cos(a)-u*(9+3*cos(j))));
                var q=p.add(f.offset(side*.35*(1-u),-(1-u)*(.87+u),.05));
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
            jewel(face.add(f.offset(sin(a)*1.37,-.5+.81*a*a,cos(a)*1.37)),.086,ICE);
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
