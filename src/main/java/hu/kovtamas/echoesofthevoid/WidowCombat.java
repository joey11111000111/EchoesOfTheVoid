package hu.kovtamas.echoesofthevoid;

import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Timing and geometry shared by damage checks and their visible warnings. */
final class WidowCombat {
    static final int AWAKEN=80, BREAK=32, ASCENSION=76;

    static Vec3 transitionPosition(Vec3 center,Vec3 from,int tick,boolean opening) {
        if(opening) {
            double rise=WindField.smooth(tick/52.);
            return center.add(0,1.5*rise+.65*sin(PI*rise),6-rise);
        }
        double pull=WindField.smooth((double)tick/BREAK);
        double lift=WindField.smooth((tick-BREAK)/24.);
        return from.lerp(center.add(0,2.4,5),pull).add(0,4.6*lift+.7*sin(PI*lift),0);
    }

    static final int GUARD_LIMIT=4, SLASH=10, RESET=26;
    static final double BLADE_REACH=1.55;

    static int reinforcements(int fighters,int alive) {
        return max(0,min(GUARD_LIMIT,fighters+2)-alive);
    }

    static Vec3 guardTarget(Vec3 pos,Vec3 motion) {
        return pos.add(motion.horizontal().scale(min(6,1.35/max(.001,motion.horizontalDistance()))));
    }

    static Vec3 guardStep(Vec3 pos,Vec3 goal,boolean striking) {
        var d=goal.subtract(pos).horizontal();
        double distance=d.length();
        if(distance<=1.28) return pos;
        return pos.add(d.scale(min(striking?.46:.255,distance-1.28)/distance));
    }

    static final int SPEARS=5, WINDUP=11, FLIGHT=8;
    static final double HIT_SQUARED=3.15;
    static int lock(int i){return 1+i*7;}
    static int launch(int i){return lock(i)+WINDUP;}
    static int impact(int i){return launch(i)+FLIGHT;}

    // Alternate direct interceptions with shots covering a sidestep. Never chase after lock.
    static Vec3 intercept(int i,Vec3 local,Vec3 motion,double angle,boolean flying) {
        double lead=min(WINDUP+FLIGHT,5/max(.001,motion.horizontalDistance()));
        double side=i==1 ? -2.15 : i==3 ? 2.15 : 0;
        double x=local.x+lead*motion.x+side*cos(angle);
        double z=local.z+lead*motion.z-side*sin(angle);
        double scale=min(1,CagePlan.LIMIT/max(.001,sqrt(x*x+z*z)));
        double y=local.y+(flying?clamp(motion.y*12,-3,3):0);
        return new Vec3(x*scale,clamp(y,0,DuelField.HEIGHT)+.8,z*scale);
    }
}
