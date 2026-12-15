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
        var columns=WindSpire.columns(mc.level);
        if(bosses.isEmpty() && columns.isEmpty()) return;
        float partial=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var g=new WidowRenderer(c,mc.level.getGameTime()+partial);
        for(var w:bosses) g.widow(w,w.getPosition(partial).add(0,1.05,0));
        for(var column:columns) if(EchoSurface.anchored(mc.level,column)) {
            var o=Vec3.atBottomCenterOf(column.pos()).add(0,4,0);
            g.ring(o,column.radius(),.12,MINT,180);
            g.ring(o,column.radius()-.4,.04,ICE,140);
            if(mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(GardenContent.LENS))
                g.sea(o,column.radius(),.36);
        }
        c.bufferSource().endBatch(RenderTypes.debugQuads());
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
        for(int j=0;j<175;j++) {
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
        int t=w.time();
        var move=w.action();
        double alpha=w.finished()?clamp((200-t)/60.,.08,1):1;
        sea(c.add(0,-Widow.DEPTH,0),Widow.RADIUS,alpha);
        if(w.finished()) {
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
                ring(o,.51,.085,ICE,228);
                for(int k=0;k<3;k++){
                    double a=(clock*.032+i*.12+k/3.)%1;
                    ring(o,.58+a*1.26,.072,gem,(int)(230*(1-a)));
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
            jewel(face.add(f.offset(sin(a)*1.37,-.34+.5*a*a,cos(a)*1.37)),.086,ICE);
        }
    }

    private void warning(Vec3 q,int left,int color,double r) {
        var p=q.add(0,.1,0);
        ring(p,r,.105,color,232);
        ring(p,r*left/30,.17,color,222);
        for(int j=0;j<10;j++) {
            var b=p.add(polar(j*PI/5,r));
            rod(b,b.add(0,1.2,0),.058,0,color,194);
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
