package hu.kovtamas.echoesofthevoid;

import hu.kovtamas.echoesofthevoid.WindField.Stream;
import java.util.ArrayList;
import java.util.List;

/** Shared between biome sampling, terrain and both sides of flight. Never queries chunks. */
public final class PeakRoutes {
    public record Range(Stream lane, double x, double z, long salt) {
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
            if (Math.hypot(x,z) > 4700 && isolated(s,x,z)) {
                long salt = Double.doubleToLongBits(s.dx()) ^ Double.doubleToLongBits(s.length());
                // Only short lanes may run below vanilla ground. The entire lane fits the basin.
                double y = m < 342 ? 34 + s.radius()/4 : 94 + Math.floorMod(salt, 29);
                range = new Range(s.atHeight(s.x(),y,s.z()), x,z,salt);
            }
        }
        cache[slot] = new Origin(i,j,range);
        return range;
    }

    private static boolean isolated(Stream lane, double x, double z) {
        int a = WindField.cellX(x), b = WindField.cellZ(z);
        for (int i=a-7;i<=a+7;i++) for (int j=b-7;j<=b+7;j++) {
            var other = WindField.originalStream(i,j,0);
            if (other == null || !other.life().permanent() || other.equals(lane)) continue;
            double mid = other.length()/2;
            if (other.near(x,z,375) || Math.hypot(x-other.xAt(mid),z-other.zAt(mid)) < 645) return false;
        }
        return true;
    }

    private static List<Range> nearby(double x, double z) {
        int a = WindField.cellX(x), b = WindField.cellZ(z);
        int slot = (a*23+b) & 255;
        Tile tile = TILES.get()[slot];
        if (tile != null && tile.i == a && tile.j == b) return tile.nearby;
        var list = new ArrayList<Range>();
        for (int i=a-5;i<=a+5;i++) for (int j=b-5;j<=b+5;j++) {
            var r = candidate(i,j);
            if (r != null && Math.abs(r.x-(a*WindField.SPACING+WindField.OFFSET_X)) < 610
                    && Math.abs(r.z-(b*WindField.SPACING+WindField.OFFSET_Z)) < 610)
                list.add(r);
        }
        TILES.get()[slot] = new Tile(a,b,list);
        return list;
    }

    public static Range at(double x, double z) {
        Range best = null;
        double limit = 394*394;
        for (var r : nearby(x,z)) {
            double d = r.distance2(x,z);
            if (d < limit) {
                best = r;
                limit = d;
            }
        }
        return best;
    }

    static Stream permanent(Stream s) {
        var range = candidate(WindField.cellX(s.x()), WindField.cellZ(s.z()));
        return range == null ? s : range.lane;
    }

    static boolean crossesPeaks(Stream s) {
        for (double d = 0; d < s.length()+130; d += 130) {
            double t = Math.min(d,s.length());
            var r = at(s.xAt(t),s.zAt(t));
            if (r != null && r.distance2(s.xAt(t),s.zAt(t)) < 340*340) return true;
        }
        return false;
    }

    private PeakRoutes() {}
}
