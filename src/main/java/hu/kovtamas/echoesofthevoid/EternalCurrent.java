package hu.kovtamas.echoesofthevoid;

import java.util.ArrayList;
import java.util.List;

/** Shared paths, measured from the ring towards the outer islands, even on the way home. */
public final class EternalCurrent {
    public static final double Y = 100, RADIUS = 150;
    private static final double RING_HALF_WIDTH = 18, BRANCH_HALF_WIDTH = 24;
    private static final double TURN = 60, ANGLE = Math.toRadians(28), OUTER = 1100;
    private static final double TAU = 2 * Math.PI;
    // The fountain rises first, then a single front circles clockwise before the six arms unfurl.
    static final int HEART_TICKS = 64, LAP_TICKS = 100, BRANCH_TICKS = 120;
    public static final List<Lane> LANES = routes();

    public record Point(double x, double z, double distance, double heading) {}
    public record Push(double force, double heading, double speed) {
        static final Push NONE = new Push(0, 0, 0);
    }

    public record Lane(boolean loop, boolean inbound, List<Point> points) {
        public double length() { return points.getLast().distance; }
        double radius() { return loop ? RING_HALF_WIDTH : BRANCH_HALF_WIDTH; }

        double opening(double d, long age) {
            long elapsed = age - HEART_TICKS;
            if (elapsed <= 0) return 0;
            if (loop) return WindField.smooth((elapsed*(length()+60)/LAP_TICKS - d)/60);
            return WindField.smooth(((elapsed-LAP_TICKS)*(length()+95)/BRANCH_TICKS - d)/95);
        }

        double envelope(double d, long age) {
            // The light reaches the arch, while the push gently releases a landing glider.
            return opening(d,age)*(loop ? 1 : WindField.smooth((length()-d)/60));
        }

        Push sample(double x, double y, double z, double vx, double vz, long age, Push best) {
            double limit = radius()*radius() - (y-Y)*(y-Y);
            if (limit <= 0) return best;
            double speed = Math.max(0.15, Math.hypot(vx, vz));
            double nearest = limit, heading = 0, along = 0;
            for (int i = 1; i < points.size(); i++) {
                var a = points.get(i-1);
                var b = points.get(i);
                double px = x-a.x, pz = z-a.z;
                if (Math.abs(px) > 36 || Math.abs(pz) > 36) continue;
                double dx = b.x-a.x, dz = b.z-a.z;
                double t = Math.clamp((px*dx+pz*dz)/(dx*dx+dz*dz), 0, 1);
                double ex = px-t*dx, ez = pz-t*dz;
                double distance = ex*ex + ez*ez;
                if (distance >= nearest) continue;
                nearest = distance;
                heading = Math.atan2(dz, dx) + (inbound ? Math.PI : 0);
                along = a.distance + t*(b.distance-a.distance);
            }
            if (nearest >= limit) return best;
            double alignment = (vx*Math.cos(heading) + vz*Math.sin(heading)) / speed;
            double distance = Math.sqrt(nearest + (y-Y)*(y-Y));
            double force = envelope(along, age) * WindField.smooth((alignment-0.60)/0.31)
                    * WindField.smooth((1-distance/radius())*2.7);
            return force > best.force ? new Push(force, heading, loop ? 2.45 : 2.62) : best;
        }
    }

    static Push sample(double x, double y, double z, double vx, double vz, long age) {
        if (age < 0 || Math.abs(y-Y) >= Math.max(RING_HALF_WIDTH, BRANCH_HALF_WIDTH)
                || Math.hypot(x, z) > OUTER+40) return Push.NONE;
        var best = Push.NONE;
        for (var lane : LANES) best = lane.sample(x, y, z, vx, vz, age, best);
        return best;
    }

    private static List<Lane> routes() {
        var lanes = new ArrayList<Lane>();
        var ring = new ArrayList<Point>();
        for (int i = 0; i <= 192; i++) {
            double a = TAU*i/192;
            ring.add(new Point(RADIUS*Math.cos(a), RADIUS*Math.sin(a), a*RADIUS, a+Math.PI/2));
        }
        lanes.add(new Lane(true, false, List.copyOf(ring)));
        int pairs = 3;
        for (int i = 0; i < pairs; i++) {
            double axis = i*TAU/pairs;
            lanes.add(branch(axis, false));
            lanes.add(branch(axis, true));
        }
        return List.copyOf(lanes);
    }

    private static Lane branch(double axis, boolean inbound) {
        // A circular turn tangent to both the ring and the radial leg. Reflect it to join on return.
        double side = inbound ? -1 : 1;
        double cx = (RADIUS+TURN)*Math.cos(ANGLE), cz = -(RADIUS+TURN)*Math.sin(ANGLE);
        var points = new ArrayList<Point>();
        for (int i = 0; i <= 18; i++) {
            double a = Math.PI-ANGLE - (Math.PI/2-ANGLE)*i/18;
            append(points, axis, cx+TURN*Math.cos(a), side*(cz+TURN*Math.sin(a)), side*(a-Math.PI/2));
        }
        for (int i = 1; i <= 160; i++) {
            double t = i/160.0;
            double x = cx + (OUTER-cx)*t;
            double s = WindField.smooth(t);
            double z = (cz+TURN)*(1-s) - 78*s + 9*Math.sin(TAU*s);
            double slope = (-78-cz-TURN + 9*TAU*Math.cos(TAU*s)) * 6*t*(1-t)/(OUTER-cx);
            append(points, axis, x, side*z, side*Math.atan(slope));
        }
        return new Lane(false, inbound, List.copyOf(points));
    }

    private static void append(List<Point> points, double axis, double x, double z, double tangent) {
        double px = x*Math.cos(axis)-z*Math.sin(axis), pz = x*Math.sin(axis)+z*Math.cos(axis);
        double d = 0;
        if (!points.isEmpty()) {
            var last = points.getLast();
            d = last.distance + Math.hypot(px-last.x, pz-last.z);
        }
        points.add(new Point(px, pz, d, axis+tangent));
    }

    private EternalCurrent() {}
}
