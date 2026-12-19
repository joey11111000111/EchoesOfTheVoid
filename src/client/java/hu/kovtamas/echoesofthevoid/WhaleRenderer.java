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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static java.lang.Math.*;

/** A faceted shell. Moving cross sections carry the throat stripes, fin roots and flukes with them. */
public final class WhaleRenderer extends EntityRenderer<EchoWhale,WhaleRenderer.State> {
    static final class State extends EntityRenderState {float yaw;}
    public static void register(){EntityRenderers.register(EchoWhale.TYPE,WhaleRenderer::new);}
    private WhaleRenderer(EntityRendererProvider.Context context){super(context);}
    @Override public State createRenderState(){return new State();}
    @Override protected AABB getBoundingBoxForCulling(EchoWhale whale){return whale.getBoundingBox().inflate(17);}
    @Override public void extractRenderState(EchoWhale whale,State state,float partial){
        super.extractRenderState(whale,state,partial);
        state.yaw=whale.getYRot(partial);
    }
    @Override public void submit(State s,PoseStack pose,SubmitNodeCollector out,CameraRenderState camera){
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-s.yaw));
        double t=s.ageInTicks*.044;
        out.submitCustomGeometry(pose,RenderTypes.debugQuads(),(p,b)->new Shell(p,b,t).draw());
        pose.popPose();
    }

    // z, half-width, belly and back. The snout faces local +Z.
    private static final double[][] SECTIONS={
            {10,.68,2.77,3.54},{9.3,2.45,1.9,4.27},{7,3.67,.66,5.23},{4,4.1,.08,5.95},
            {1,4.26,0,6.04},{-3,3.97,.24,5.99},{-5.8,3.27,.85,5.45},{-8.6,2.17,1.97,4.96},
            {-11,1.34,2.57,4.49},{-14,.77,2.94,4.1},{-16,.75,3.16,3.9}};
    private static final double[][] PECTORAL={{3.4,2.5,2.7,-1.7},{5.6,2,1.2,-2.8},{8,1,-1.3,-4.6},
            {9.7,.45,-4,-6.2},{10.4,.74,-6.6,-7.2}};
    private static final double[][] FLUKE={{0,3.51,-13.7,-16.3},{2.5,3.63,-14.5,-17.2},
            {5,3.93,-16.2,-18.7},{6.6,4.56,-18.9,-19.2}};
    private static final Vec3[][] REST = restSections();
    private static final int[] CAPS = {0, SECTIONS.length-1};

    private static Vec3[][] restSections() {
        var rings=new Vec3[SECTIONS.length][17];
        for(int j=0;j<rings.length;j++) {
            var r=SECTIONS[j];
            for(int k=0;k<=16;k++) {
                double a=PI*k/8;
                rings[j][k]=new Vec3(r[1]*sin(a),(r[2]+r[3]+(r[3]-r[2])*cos(a))*.5,r[0]);
            }
        }
        return rings;
    }
    private static final int[] TONES={0xb094faff,0xb256bce6,0xb04780c7,0xb0415aae,0xb94f559a,0xc5827fbc,
            0xc3b9abdc,0xc1f5dfed,0xc1f5dfed,0xc3b9abdc,0xc5827fbc,0xb94f559a,0xb0415aae,0xb04780c7,0xb256bce6,0xb094faff};
    private record Shell(PoseStack.Pose pose,VertexConsumer out,double t) {
        void vertex(Vec3 a,int color){
            out.addVertex(pose,(float)a.x,(float)a.y,(float)a.z).setColor(color);
        }
        void quad(Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color){
            vertex(a,color);vertex(b,color);vertex(c,color);vertex(d,color);
        }
        Vec3 point(double x,double y,double z){
            double tail=pow(clamp((-z-3)/13,0,1.16),1.6);
            return new Vec3(x+.68*tail*cos(t*.62+z*.14),
                    y+2.35*tail*sin(t+z*.135)+.09*sin(t+z*.26),z);
        }
        void edge(Vec3 a,Vec3 b,double w,int color){
            quad(a,b,b.add(0,w,0),a.add(0,w,0),color);
        }
        void draw(){
            // All vertices at one depth share the same displacement.
            var rings=new Vec3[REST.length][17];
            for(int j=0;j<rings.length;j++){
                var shift=point(0,0,SECTIONS[j][0]);
                for(int k=0;k<=16;k++)rings[j][k]=REST[j][k].add(shift.x,shift.y,0);
                if(j==0)continue;
                var a=rings[j-1];var b=rings[j];
                for(int k=0;k<16;k++){
                    quad(a[k],b[k],b[k+1],a[k+1],TONES[k]);
                    if(k==3||k==13||k==0||k==8||((k==6||k==10)&&j<7))
                        edge(a[k],b[k],.067,0xc5c2fff9);
                }
            }
            for(int i:CAPS)for(int k=0;k<16;k++){
                var a=rings[i];
                quad(a[k],a[k+1],a[0],a[0],0xa7cfeefc);
            }
            for(int sign=-1;sign<=1;sign+=2){
                // Jointed pectorals, with a swept front edge and a lighter trailing edge.
                fin(sign,PECTORAL,false);
                fin(sign,FLUKE,true);
                for(int j=0;j<4;j++)edge(rings[j][8-4*sign],rings[j+1][8-4*sign],-.095,0xf3222052);
                // The two arcs of small lights follow the skin instead of floating above the animal.
                for(int j=1;j<=8;j++)for(int k=0;k<5;k++){
                    int band=8-sign*(5+k%2);
                    var a=rings[j][band].lerp(rings[j+1][band],(k+.4)/5);
                    double w=.038+.066*pow(sin(j*7+k*5+t*.59),4);
                    spot(a.add(sign*.04,.06,0),w,0xebdcfffe);
                }
                Vec3 eye=point(sign*4.09,3.13,4.81);
                spot(eye,.405,0xff1a2149);
                spot(eye.add(.035*sign,.056,.06),.232,0xffffeca4);
                spot(eye.add(.06*sign,.089,.092),.13,0xff352551);
                spot(eye.add(.08*sign,.176,.17),.062,0xffffffff);
            }
            // Small swept dorsal fin.
            quad(point(0,5.26,-5.7),point(0,6.8,-8.7),point(0,5.91,-8.4),point(0,4.7,-9.6),0xbc77d8f8);
        }
        void spot(Vec3 a,double w,int color){
            quad(a.add(0,-w,-w),a.add(0,w,-w),a.add(0,w,w),a.add(0,-w,w),color);
        }
        void fin(int sign,double[][] ribs,boolean tail){
            Vec3 front=null,back=null,crest=null;
            for(var rib:ribs){
                double x=rib[0],y=rib[1]+(tail?0:(x-3)*.29*sin(t*.71-x*.124));
                Vec3 f=point(sign*x,y,rib[2]), b=point(sign*x,y,rib[3]);
                Vec3 c=f.lerp(b,.55).add(0,.29,0);
                if(front!=null){
                    quad(front,f,c,crest,0xb045a8d7);
                    quad(crest,c,b,back,0xacc2e6fb);
                    quad(back,b,f,front,0x886e72c5);
                    edge(front,f,.095,0xe2befffa);
                }
                front=f;back=b;crest=c;
            }
        }
    }
}
