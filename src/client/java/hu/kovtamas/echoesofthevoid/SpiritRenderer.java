package hu.kovtamas.echoesofthevoid;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;

import static java.lang.Math.*;

/** Local +Z points forward. Use the same luminous, untextured facets as the whale. */
public final class SpiritRenderer<T extends Entity> extends EntityRenderer<T, SpiritRenderer.State> {
    private static final Identifier WHITE = GardenContent.id("textures/entity/spirit.png");

    // WalkAnimation advances four units per block. During stance the foot moves back
    // exactly as far as the body advances. Swing comes forward on a lifted arc.
    record Step(double reach, double lift) {
        static Step at(double distance, double offset, double length, double height, double weight) {
            double cycle = distance/length + offset;
            double phase = cycle-floor(cycle);
            double stance = .56;
            double swing = max(0,(phase-stance)/(1-stance));
            double along = phase<stance ? stance/2-phase : stance*(swing*swing*(3-2*swing)-.5);
            return new Step(weight*16*length*along, weight*height*pow(sin(PI*swing),2));
        }
    }

    static final class State extends EntityRenderState {
        boolean roe, builder;
        int trim;
        float yaw, look, pitch, stride, speed;
    }

    public static void register() {
        WidowRenderer.register();
        EntityRenderers.register(PeakSpirit.ROE, SpiritRenderer::new);
        EntityRenderers.register(PeakSpirit.CRAB, SpiritRenderer::new);
        EntityRenderers.register(Shipwright.TYPE, SpiritRenderer::new);
    }

    private SpiritRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = .36f;
    }

    @Override public State createRenderState() { return new State(); }

    @Override public void extractRenderState(T entity, State s, float partial) {
        super.extractRenderState(entity, s, partial);
        s.builder=entity instanceof Shipwright;
        if(s.builder) {
            s.yaw=entity.getYRot(partial);
            s.trim=(int)(entity.getUUID().getMostSignificantBits()&3);
            return;
        }
        var mob=(PeakSpirit)entity;
        s.roe = mob.roe();
        s.yaw = Mth.rotLerp(partial, mob.yBodyRotO, mob.yBodyRot);
        s.look = Mth.wrapDegrees(Mth.rotLerp(partial, mob.yHeadRotO, mob.yHeadRot)-s.yaw);
        s.pitch = mob.getXRot(partial);
        s.stride = mob.walkAnimation.position(partial)/4;
        s.speed = min(1, mob.walkAnimation.speed(partial)*3);
    }

    @Override public void submit(State s, PoseStack stack, SubmitNodeCollector out, CameraRenderState camera) {
        stack.pushPose();
        stack.mulPose(Axis.YP.rotationDegrees(-s.yaw));
        stack.scale(1/16f,1/16f,1/16f);
        out.submitCustomGeometry(stack, RenderTypes.entityCutout(WHITE), (pose, vertices) -> {
            var mesh = new Mesh(pose, vertices, s);
            if (s.builder) mesh.build();
            else if (s.roe) mesh.roe();
            else mesh.crab();
        });
        stack.popPose();
    }

    private static final int DEEP=0xff25234f, INDIGO=0xff555099, LILAC=0xffaca3eb,
            FOAM=0xffd5fff9, JADE=0xff50c9c3, DUSK=0xff336e90, STAR=0xffffdf93;
    private static final class Mesh {
        private static final int[] SIDES={-1,1};
        private final Vec3[] corners=new Vec3[8];
        final PoseStack.Pose pose;
        final VertexConsumer out;
        final State s;
        final double time;
        Vec3 pivot;
        Mesh(PoseStack.Pose pose, VertexConsumer out, State s) {
            this.pose=pose;
            this.out=out;
            this.s=s;
            time=s.ageInTicks*.08;
        }

        void build() {
            int trim=s.trim==0 ? JADE : s.trim==1 ? LILAC : STAR;
            double beat=time*1.6+s.trim*2.15;
            double stroke=pow(max(0,sin(beat)),3);
            double y=.3*sin(time)-.85*stroke;
            // Short work coat, broad sash, apron and a tiny three-stitch maker's mark.
            for(int side:SIDES) {
                double z=side*1.55;
                beam(side*2.3,11+y,0,side*3,2,z,3.8,3.1,INDIGO);
                box(side*3,1.3,z+.55,3.65,2.4,5.1,DEEP);
                box(side*3,3,z,3.7,1.1,3.7,trim);
            }
            box(0,15+y,0,9,13,5,DUSK);
            box(0,11+y,.2,9.6,5,5.6,INDIGO);
            box(0,13.3+y,0,10,1.5,6.35,DEEP);
            box(0,13.3+y,3.3,2.5,1.8,.65,STAR);
            box(0,17.4+y,2.6,6,6.4,.85,DEEP);
            for(int i=-1;i<=1;i++) box(i*1.55,17.5+y-abs(i),3.12,.8,1.5,.4,trim);
            box(0,21+y,0,10,2.3,6.6,trim);
            box(0,25.9+y,0,8,7.8,7.5,DEEP);
            box(0,29.3+y,0,9,2.8,8.5,INDIGO);
            box(0,28.25+y,.4,9.8,1.35,9.8,trim);
            box(0,28.3+y,5.45,7.5,.8,2.2,DUSK);
            for(int side:SIDES) {
                box(side*1.9,25.6+y,3.82,1.32,1.85,.44,FOAM);
                box(side*4.12,26+y,-.8,1,3,3,DUSK);
                box(side*4.58,26+y,-.75,.4,1.4,1.4,STAR);
            }
            beam(-5,20+y,0,-6,14+y,1,3.6,3,DUSK);
            beam(-6,14+y,1,-4.8,13+y,4,3,2.6,LILAC);
            // Pivot the tool about the grip. The working hand and elbow follow the arc.
            double hand=18+y-5*stroke, reach=6+stroke*3;
            beam(5,20+y,0,7,16+y-stroke*2,2,3.6,3,DUSK);
            beam(7,16+y-stroke*2,2,6,hand,reach,3,2.7,LILAC);
            box(6,hand,reach,3.1,3,3,FOAM);
            double a=.25+stroke*1.72, dy=cos(a), dz=sin(a);
            double h=hand+8*dy, z=reach+8*dz;
            beam(6,hand-4*dy,reach-4*dz,6,h+dy,z+dz,1.35,1.35,STAR);
            // Cant the head outwards, keeping it perpendicular to the handle.
            double rx=.72, ry=sqrt(1-rx*rx)*dz, rz=-sqrt(1-rx*rx)*dy;
            beam(6-4*rx,h-4*ry,z-4*rz,6+4*rx,h+4*ry,z+4*rz,2.1,2.1,JADE);
            for(int end:SIDES)
                beam(6+end*4*rx,h+end*4*ry,z+end*4*rz,
                        6+end*6*rx,h+end*6*ry-1.6*dy,z+end*6*rz-1.6*dz,2,.75,FOAM);
        }

        void roe() {
            double breath=.22*sin(time)+s.speed*.39*cos(4*PI*s.stride/1.05);
            box(0,14+breath,0,9,8,16,DUSK);
            box(0,17.35+breath,-.82,9.12,2.4,14,JADE);
            box(0,11+breath,1,7,3,12,LILAC);
            beam(0,14+breath,5,0,22+breath,8,6,4,JADE);
            beam(0,13+breath,8,0,21+breath,10,3,2,FOAM);
            beam(0,16+breath,-7,0,18+sin(time),-12,3,1,FOAM);
            for (int side : SIDES) {
                for (int end : SIDES) {
                    // Four distinct beats. Hind hocks fold back, front knees forward.
                    var step=Step.at(s.stride,(side<0?.5:0)+(end>0?.25:0),1.05,3.8,s.speed);
                    double x=side*2.85, z=end*5.45, foot=z+step.reach;
                    double knee=z+step.reach*.5+end*(.72+step.lift*.62);
                    double joint=6.6+step.lift*.52+breath*.4;
                    beam(x,12.9+breath,z,x,joint,knee,2.85,1.9,DUSK);
                    beam(x,joint+.2,knee,x,1+step.lift,foot,1.78,1.25,LILAC);
                    box(x,.9+step.lift,foot+.18,1.75,1.8,2.1,FOAM);
                }
                for (int i=0;i<5;i++)
                    box(side*4.52,15+breath-i%2,-6+2.25*i,.25,.8,.8,i%2==0?FOAM:JADE);
            }
            double y=22+breath+s.speed*.32*sin(4*PI*s.stride/1.05);
            pivot=new Vec3(0,y,8);
            box(0,y,9,6.6,6.2,7,DUSK);
            box(0,y-1.6,13,4.6,3.2,4,FOAM);
            box(0,y-1,15,3,1.6,1,DEEP);
            for (int side : SIDES) {
                box(side*3.3,y+.3,11,1,2.4,2.1,DEEP);
                box(side*3.9,y+.5,11.3,.32,1.45,1.1,STAR);
                beam(side*2,y+2,8,side*6,y+4,5,2.3,.6,LILAC);
                // Branching antlers echo the pale reefs, with light at each growing tip.
                beam(side*1.8,y+2,8,side*4,y+7,7,1.35,1,FOAM);
                beam(side*4,y+7,7,side*5,y+11,3,1,.48,JADE);
                beam(side*4,y+7,7,side*7,y+9,8,1,.35,JADE);
                beam(side*3,y+5,7,side*2,y+8.5,10,1,.42,STAR);
                box(side*5,y+11,3,1,1,1,FOAM);
            }
        }

        void crab() {
            double y=4+.28*sin(time*1.5);
            for (int side : SIDES) {
                for (int i=0;i<3;i++) {
                    // Alternate tripods. Plant the toes wider than the shoulders.
                    var step=Step.at(s.stride,(side<0?.5:0)+i*.5,.53,2.35,s.speed);
                    double z=-4+i*3, knee=z+step.reach*.52;
                    double arch=y+.4+step.lift*.62;
                    beam(side*3,y,z,side*7,arch,knee,1.6,1.2,INDIGO);
                    beam(side*7,arch,knee,side*(8.5+step.lift*.35),step.lift,z+step.reach,1.25,.5,LILAC);
                }
                double claw=side*.45*s.speed*sin(s.stride*2*PI/.53);
                beam(side*3,y,3,side*6,y+1+claw,7,1.3,2,INDIGO);
                box(side*6,y+1+claw,7,2.7,2.4,3.5,LILAC);
                box(side*6,y+1+claw,9,2,1.5,1.1,STAR);
            }
            box(0,y,0,10,4,10,DEEP);
            box(0,y+2,-1,12,2,11,LILAC);
            box(0,y+3.36,-1,11,1,10,STAR);
            box(0,y+5,-1,10,3,9,INDIGO);
            box(0,y+7,-1,7,2,6,LILAC);
            box(0,y+8.3,-1,3,1,3,FOAM);
            for (int side : SIDES) {
                for(int i=-1;i<=1;i++) box(side*5.06,y+5,i*3-1,.25,1.7,.8,FOAM);
                double eye=side*2.6-sin(toRadians(s.look))*1.6;
                beam(side*2,y,4,eye,y+3,6,.86,.6,JADE);
                box(eye,y+3,6,2,2,2,FOAM);
                box(eye,y+3,7,1,1.4,.5,DEEP);
            }
        }

        void box(double x,double y,double z,double w,double h,double d,int color) {
            prism(new Vec3(x,y-h/2,z),new Vec3(x,y+h/2,z),new Vec3(w/2,0,0),new Vec3(0,0,d/2),1,color);
        }
        void beam(double x,double y,double z,double u,double v,double w,double base,double tip,int color) {
            Vec3 a=new Vec3(x,y,z), b=new Vec3(u,v,w), dir=b.subtract(a).normalize();
            Vec3 right=abs(dir.x)<.9 ? new Vec3(1,0,0) : new Vec3(0,0,1);
            Vec3 depth=right.cross(dir).normalize();
            prism(a,b,dir.cross(depth).scale(base/2),depth.scale(base/2),tip/base,color);
        }
        void prism(Vec3 a,Vec3 b,Vec3 x,Vec3 z,double taper,int color) {
            for(int i=0;i<8;i++) {
                double r=i<4?1:taper;
                double u=i%4<2?r:-r, v=(i+1)%4<2?r:-r;
                Vec3 o=i<4?a:b;
                Vec3 p=new Vec3(o.x+x.x*u+z.x*v, o.y+x.y*u+z.y*v, o.z+x.z*u+z.z*v);
                if(pivot!=null) p=p.subtract(pivot).xRot((float)toRadians(s.pitch))
                        .yRot((float)toRadians(-s.look)).add(pivot);
                corners[i]=p;
            }
            for(int i=0;i<4;i++) {
                int next=(i+1)%4;
                face(corners,i,next,4+next,4+i,shade(color,i%2==0?.79:.92));
            }
            face(corners,0,3,2,1,shade(color,.55));
            face(corners,4,5,6,7,color);
        }
        int shade(int color,double k) {
            return 0xff000000 | (int)((color>>16&255)*k)<<16 | (int)((color>>8&255)*k)<<8 | (int)((color&255)*k);
        }
        void face(Vec3[] points,int a,int b,int c,int d,int color) {
            vertex(points[a],color);
            vertex(points[b],color);
            vertex(points[c],color);
            vertex(points[d],color);
        }
        void vertex(Vec3 v,int color) {
            out.addVertex(pose,(float)v.x,(float)v.y,(float)v.z).setColor(color).setUv(.5f,.5f)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xf000f0).setNormal(0,1,0);
        }
    }
}
