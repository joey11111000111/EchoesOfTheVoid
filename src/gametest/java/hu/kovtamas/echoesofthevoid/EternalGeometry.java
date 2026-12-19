package hu.kovtamas.echoesofthevoid;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class EternalGeometry {
    public static boolean hasPortalLift(Level level) {
        var departure = new Vec3(8.5, EternalCurrent.Y, 0.5);
        return WindSpire.columns(level).stream().anyMatch(c -> !c.hasCore() && c.strength(departure) > 0.99);
    }

    public static void verify() {
        var lanes = EternalCurrent.LANES;
        if (lanes.size() != 7 || !lanes.getFirst().loop()) throw new AssertionError("Expected ring and three pairs");
        var loop = lanes.getFirst();
        if (loop.envelope(0, 64) != 0 || loop.envelope(200, 114) != 1
                || loop.envelope(900, 114) != 0 || loop.envelope(loop.length(), 164) < .999)
            throw new AssertionError("Expected one clockwise wave after the Heart");
        for (var lane : lanes) {
            if (!lane.loop() && (lane.envelope(0, 164) != 0 || lane.envelope(200, 224) != 1
                    || lane.envelope(800, 224) != 0))
                throw new AssertionError("Branches must open outwards after the full lap");
            var start = lane.points().getFirst();
            double bearing = Math.atan2(start.z(), start.x());
            double tangent = start.heading() + (lane.inbound() ? Math.PI : 0);
            if (Math.abs(Math.hypot(start.x(), start.z()) - 150) > 0.001
                    || Math.sin(tangent - bearing) < 0.999) throw new AssertionError("Disconnected turn");
            var segments = allSegments(lane);
            for (var p : lane.points()) {
                double vx = Math.cos(p.heading()), vz = Math.sin(p.heading());
                if (lane.inbound()) { vx = -vx; vz = -vz; }
                if (EternalCurrent.sample(p.x(), EternalCurrent.Y, p.z(), vx, vz, -1).force() != 0)
                    throw new AssertionError("Early wind");
                if (!lane.loop() && lane.length() - p.distance() < 60) continue;
                if (EternalCurrent.sample(p.x(), EternalCurrent.Y, p.z(), vx, vz, 400).force() < 0.999)
                    throw new AssertionError("Gap at " + p);
                if (lane.sample(p.x(), EternalCurrent.Y, p.z(), -vx, -vz, 400, EternalCurrent.Push.NONE, segments).force() > 0)
                    throw new AssertionError("Upstream boost");
            }
        }
        for (int i = 1; i < lanes.size(); i += 2) {
            var a = lanes.get(i).points().getLast();
            var b = lanes.get(i+1).points().getLast();
            double axis = Math.atan2(a.z()+b.z(), a.x()+b.x());
            if (Math.cos(axis - (i-1)*Math.PI/3) < 0.999999)
                throw new AssertionError("Uneven route spacing");
            if (Math.abs(Math.hypot(a.x()-b.x(), a.z()-b.z()) - 156) > 0.01)
                throw new AssertionError("Wrong pairing");
        }
        verifyLocalRoutes();
    }

    private static int[] allSegments(EternalCurrent.Lane lane) {
        return java.util.stream.IntStream.range(1,lane.points().size()).toArray();
    }

    private static void verifyLocalRoutes() {
        var lanes = EternalCurrent.LANES;
        var all = lanes.stream().map(EternalGeometry::allSegments).toList();
        var random = new java.util.Random(2612);
        for (var lane : lanes) for (var p : lane.points()) {
            double heading = p.heading() + (lane.inbound() ? Math.PI : 0);
            double vx = Math.cos(heading), vz = Math.sin(heading);
            for (int n=0; n<8; n++) {
                double x = p.x()+random.nextDouble(-25,25), z = p.z()+random.nextDouble(-25,25);
                if (n<2) x = 64*Math.rint(p.x()/64) - n*.001;
                if (n==2 || n==3) z = 64*Math.rint(p.z()/64) - (n-2)*.001;
                double y = EternalCurrent.Y + random.nextDouble(-20,20);
                long age = n%2==0 ? 400 : random.nextInt(300);
                var expected = EternalCurrent.Push.NONE;
                for (int i=0; i<lanes.size(); i++)
                    expected = lanes.get(i).sample(x,y,z,vx,vz,age,expected,all.get(i));
                assert expected.equals(EternalCurrent.sample(x,y,z,vx,vz,age)) : p;
            }
        }
    }

    public static void main(String[] args) { verify(); }
}
