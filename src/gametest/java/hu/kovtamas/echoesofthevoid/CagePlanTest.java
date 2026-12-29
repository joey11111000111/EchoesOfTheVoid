package hu.kovtamas.echoesofthevoid;

import net.minecraft.world.phys.Vec3;
import static hu.kovtamas.echoesofthevoid.CagePlan.Tile.*;
import static hu.kovtamas.echoesofthevoid.WidowCombat.*;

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
        checkSpiritExclusion();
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
        checkTransitions(boundary);
        checkSalvo();
        checkGuards();
        System.out.println("Flat deck "+floor+", patterned "+glass+", steps "+steps+", selected "+count+"/10000");
    }

    private static void checkTransitions(DuelField field) {
        var c=field.center;
        var start=c.add(0,14,-18);
        assert transitionPosition(c,start,0,false).equals(start);
        assert transitionPosition(c,start,BREAK,false).distanceTo(c.add(0,2.4,5))<.001;
        assert transitionPosition(c,start,ASCENSION,false).distanceTo(c.add(0,7,5))<.001;
        assert transitionPosition(c,c,AWAKEN,true).distanceTo(c.add(0,1.5,5))<.001;
        for(int i=0;i<=Math.max(AWAKEN,ASCENSION);i++) {
            assert field.contains(transitionPosition(c,start,i,false));
            assert field.contains(transitionPosition(c,c,i,true));
        }
    }

    private static void checkGuards() {
        assert reinforcements(1,0)==3 && reinforcements(1,2)==1;
        assert reinforcements(6,1)==3 && reinforcements(6,4)==0;
        var walk=new Vec3(.216,0,0);
        var target=guardTarget(Vec3.ZERO,walk);
        var guard=new Vec3(-2,0,0);
        for(int i=0;i<4;i++) guard=guardStep(guard,target,true);
        var straight=walk.scale(SLASH);
        assert straight.distanceToSqr(target)<BLADE_REACH*BLADE_REACH;
        assert straight.distanceToSqr(guard)<9;
        assert walk.scale(-SLASH).distanceToSqr(target)>BLADE_REACH*BLADE_REACH;
        assert guardStep(Vec3.ZERO,straight,false).length()>walk.length();
        assert guardStep(guard,target,true).distanceTo(target)>=1.279;
    }

    private static void checkSalvo() {
        for(int j=0;j<16;j++) {
            double a=j*Math.PI/8;
            var walk=new Vec3(.216*Math.sin(a),0,.216*Math.cos(a));
            int hits=0;
            for(int i=0;i<SPEARS;i++) {
                var here=walk.scale(lock(i));
                var b=intercept(i,here,walk,.3,false);
                var straight=walk.scale(impact(i)).add(0,.8,0);
                if(straight.distanceToSqr(b)<HIT_SQUARED) hits++;
                var turn=here.add(walk.scale(6)).add(walk.scale(-13)).add(0,.8,0);
                assert turn.distanceToSqr(b)>HIT_SQUARED;
                var edge=intercept(i,walk.scale(89),walk.scale(20).add(0,8,0),a,true);
                assert edge.horizontalDistance()<=CagePlan.LIMIT+.0001 && edge.y<=DuelField.HEIGHT+.8;
            }
            assert hits==3;
        }
    }

    private static void checkSpiritExclusion() {
        var range=PeakRoutes.at(-1588,6991);
        var site=HangingCage.site(range,2612);
        assert site!=null && site.equals(HangingCage.center(range));
        int cx=site.getX(), cz=site.getZ();
        for(int x=-CagePlan.EDGE;x<=CagePlan.EDGE;x++) for(int z=-CagePlan.EDGE;z<=CagePlan.EDGE;z++) {
            boolean blocked=HangingCage.occupiesColumn(site,cx+x,cz+z);
            assert blocked==(CagePlan.INSTANCE.column(x,z)!=null);
            if(x*x+z*z<=21*21) assert blocked;
        }
        // A player outside the cage can still cause spawn attempts on its deck.
        for(int dx:new int[]{-70,70}) for(int dz:new int[]{-70,70})
            assert site.equals(HangingCage.site(PeakRoutes.at(cx+dx,cz+dz),2612));
        assert !HangingCage.occupiesColumn(null,cx,cz);
        assert !HangingCage.occupiesColumn(site,cx+CagePlan.EDGE+1,cz);
        // Known natural roe and crab habitats in the W range.
        assert !HangingCage.occupiesColumn(site,-1689,7014);
        assert !HangingCage.occupiesColumn(site,-1695,6986);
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
