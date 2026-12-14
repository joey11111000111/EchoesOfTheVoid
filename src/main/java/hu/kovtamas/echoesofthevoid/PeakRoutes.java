package hu.kovtamas.echoesofthevoid;

import hu.kovtamas.echoesofthevoid.WindField.Stream;
import java.util.ArrayList;
import java.util.List;

/** Shared between biome sampling, terrain and both sides of flight. Never queries chunks. */
public final class PeakRoutes {
    public record Range(Stream lane, double x, double z, long salt, List<Stream> neighbours) {
        public double distance2(double px, double pz) {
            double a = px-x, b = pz-z;
            return a*a + b*b;
        }
    }

    private record Tile(int i, int j, List<Range> nearby) {}
    private record Origin(int i, int j, Range range) {}
    // Fixed bounds even during long exploration. Biome sampling visits each column repeatedly.
    private static final ThreadLocal<Tile[]> TILES = ThreadLocal.withInitial(() -> new Tile[256]);
    private static final ThreadLocal<Origin[]> ORIGINS = ThreadLocal.withInitial(() -> new Origin[2048]);

    private static Range candidate(int i, int j) {
        var cache = ORIGINS.get();
        int slot = (i*53+j) & (cache.length-1);
        Origin old = cache[slot];
        if (old != null && old.i == i && old.j == j) return old.range;
        Stream s = WindField.originalStream(i, j, 0);
        Range range = null;
        if (s != null && s.life().permanent()) {
            double m = s.length()/2, x = s.xAt(m), z = s.zAt(m);
            List<Stream> paths;
            if (Math.hypot(x,z) > 4700 && (paths=neighbours(s,x,z))!=null) {
                long salt = Double.doubleToLongBits(s.dx()) ^ Double.doubleToLongBits(s.length());
                // Only short lanes may run below vanilla ground. The entire lane fits the basin.
                double y = m < 342 ? 34 + s.radius()/4 : 94 + Math.floorMod(salt, 29);
                range = new Range(s.atHeight(s.x(),y,s.z()), x,z,salt,paths);
            }
        }
        cache[slot] = new Origin(i,j,range);
        return range;
    }

    private static List<Stream> neighbours(Stream lane, double x, double z) {
        var paths=new ArrayList<Stream>();
        int a = WindField.cellX(x), b = WindField.cellZ(z);
        for (int i=a-7;i<=a+7;i++) for (int j=b-7;j<=b+7;j++) {
            var other = WindField.originalStream(i,j,0);
            if (other == null || !other.life().permanent() || other.equals(lane)) continue;
            double mid = other.length()/2;
            if (other.near(x,z,375) || Math.hypot(x-other.xAt(mid),z-other.zAt(mid)) < 645) return null;
            if (other.near(x,z,650)) paths.add(other);
        }
        return List.copyOf(paths);
    }

    private static List<Range> nearby(double x, double z) {
        int a = WindField.cellX(x), b = WindField.cellZ(z);
        int slot = (a*23+b) & 255;
        Tile tile = TILES.get()[slot];
        if (tile != null && tile.i == a && tile.j == b) return tile.nearby;
        var list = new ArrayList<Range>();
        for (int i=a-5;i<=a+5;i++) for (int j=b-5;j<=b+5;j++) {
            var r = candidate(i,j);
            if (r != null && Math.abs(r.x-(a*WindField.SPACING+WindField.OFFSET_X)) < 810
                    && Math.abs(r.z-(b*WindField.SPACING+WindField.OFFSET_Z)) < 810)
                list.add(r);
        }
        TILES.get()[slot] = new Tile(a,b,list);
        return list;
    }

    public static Range at(double x, double z) {
        Range best = null;
        double limit = 566*566;
        for (var r : nearby(x,z)) {
            double d = r.distance2(x,z);
            if (d < limit) {
                best = r;
                limit = d;
            }
        }
        return best;
    }

    // Taper the outer ridges towards the watershed between two neighbouring ranges.
    static double margin(Range r,double x,double z,double distance) {
        double room=520-distance;
        for(var other:nearby(x,z)) if(other.salt!=r.salt)
            room=Math.min(room,(Math.sqrt(other.distance2(x,z))-distance)*.5-14);
        for(var s:r.neighbours) {
            double t=Math.clamp(s.along(x,z),0,s.length());
            room=Math.min(room,Math.hypot(x-s.xAt(t),z-s.zAt(t))-s.radius()-12);
        }
        return room;
    }

    static Stream permanent(Stream s) {
        var range = candidate(WindField.cellX(s.x()), WindField.cellZ(s.z()));
        return range == null ? s : range.lane;
    }

    static boolean crossesPeaks(Stream s) {
        for (double d = 0; d < s.length()+130; d += 130) {
            double t = Math.min(d,s.length());
            var r = at(s.xAt(t),s.zAt(t));
            if (r != null && r.distance2(s.xAt(t),s.zAt(t)) < 560*560) return true;
        }
        return false;
    }

    private PeakRoutes() {}
}
