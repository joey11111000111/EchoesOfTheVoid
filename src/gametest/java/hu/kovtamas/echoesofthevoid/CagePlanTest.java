package hu.kovtamas.echoesofthevoid;

import net.minecraft.world.phys.Vec3;
import static hu.kovtamas.echoesofthevoid.CagePlan.Tile.*;

public final class CagePlanTest {
    public static void main(String[] args) {
        var plan=CagePlan.INSTANCE;
        int floor=0,glass=0,steps=0;
        for(int x=-20;x<=20;x++) for(int z=-20;z<=20;z++) {
            if(x*x+z*z>20*20) continue;
            var col=plan.column(x,z);
            assert col[0]!=null;
            floor++;
            if(col[0].ordinal()>=NORTH.ordinal()) glass++;
            assert CagePlan.onDais(x,z)==(Math.abs(x)<=2 && Math.abs(z)<=2 && Math.abs(x)+Math.abs(z)<=3);
            if(x==0 && z==0) assert col[1]==BASIN;
            else if(col[1]==STEP) { assert x*x+z*z<=5; steps++; }
            else assert col[1]==null : x+" "+z;
            for(int y=1;y<12;y++) assert col[y+1]==null;
        }
        assert steps==20 && glass>floor*.55;
        for(int z=21;z<=54;z++) for(int x=-12;x<=12;x++) {
            var a=plan.column(x,z);
            assert java.util.Arrays.equals(a,plan.column(z,-x));
            assert java.util.Arrays.equals(a,plan.column(-x,-z));
            assert java.util.Arrays.equals(a,plan.column(-z,x));
        }
        assert plan.column(0,21)[1+CagePlan.LUG]==JADE;
        assert plan.column(0,35)[20]==JADE;
        assert CagePlan.selected(2612 ^ PeakRoutes.at(-1588,6991).salt());
        var boundary=new DuelField(new net.minecraft.core.BlockPos(22,82,-34));
        var center=boundary.center;
        for(int i=0;i<360;i++) {
            var v=new Vec3(26*Math.cos(i),i-180,26*Math.sin(i));
            var pos=center.add(0,7,0);
            assert !boundary.contains(pos.add(v));
            assert boundary.contains(pos.add(boundary.clip(pos,v)));
        }
        int count=0;
        for(int i=0;i<10000;i++) if(CagePlan.selected(i)) count++;
        assert count>2300 && count<2700;
        checkAnimation(center);
        System.out.println("Flat deck "+floor+", patterned "+glass+", steps "+steps+", selected "+count+"/10000");
    }

    private static void checkAnimation(Vec3 center) {
        for(long start:new long[]{10,1L<<23,1L<<24,1L<<31}) {
            double previous=start-1;
            for(int i=0;i<120;i++) {
                double time=WidowRenderer.animationTime(start+i/6,(i%6)/6f);
                assert time>previous && Math.abs(time-start-i/6.)<1e-6 : time;
                previous=time;
            }
        }
        var target=center.add(0,1.625,0);
        for(var source:new Vec3[]{center.add(-18,3,0),center.add(11,17,-12),center.add(0,10,0)}) {
            for(double t=40;t<150;t+=.25) {
                var bounds=WidowRenderer.trailBounds(source,target,t);
                for(int i=0;i<=28;i++) {
                    var p=WidowRenderer.passage(source,target,t-WidowRenderer.TRAIL_TICKS*i/28.);
                    // Even the outermost points must fit when only the edge is on screen.
                    assert bounds.contains(p.add(-1.45,-.75,-1.45)) && bounds.contains(p.add(1.45,.75,1.45)) : t;
                }
            }
        }
    }
}
