package hu.kovtamas.echoesofthevoid.test;

import hu.kovtamas.echoesofthevoid.WindField;
import hu.kovtamas.echoesofthevoid.WindField.Life;

final class WindFieldTest {
    public static void main(String[] args) {
        var young = new Life(450, 10000);
        var mature = new Life(5000, 10000);
        var old = new Life(9450, 10000);
        check(young.power() < mature.power() && old.power() < mature.power(), "age and power");
        check(young.envelope(0.8, 0.1, 0.1) == 0 && old.envelope(0.2, 0.1, 0.1) == 0, "age and extent");
        int count = 0, fixed = 0, temporary = 0, tilted = 0, lowFixed = 0, lowTemporary = 0;
        for (int i = -40; i < 40; i++) for (int j = -40; j < 40; j++) {
            var t = WindField.thermal(i, j, 0);
            if (t != null) {
                count++;
                check(Math.hypot(t.xAt(12), t.zAt(12)) >= 1024+t.radius()
                        && Math.hypot(t.xAt(235), t.zAt(235)) >= 1024+t.radius(), "inner gap");
                if (t.slopeX() != 0 || t.slopeZ() != 0) tilted++;
                long change = t.life().period() - t.life().elapsed();
                var last = WindField.thermal(i, j, change - 1);
                check(last.life().elapsed() == t.life().period()-1, "thermal clock");
                var next = WindField.thermal(i, j, change);
                check(t.x() == last.x() && t.z() == last.z() && last.life().power() < 0.001, "fade");
                check(next == null || (next.life().power() == 0 && next.x() != t.x()), "rebirth");
                var peak = WindField.thermal(i, j, change - t.life().period()/2);
                check(peak.floor() == 0 && peak.strength(t.xAt(8), 8, t.zAt(8)) > 0, "low current");
                check(peak.strength(t.xAt(200), 200, t.zAt(200)) == 1, "tilted core");
                check(peak.strength(t.xAt(200) + t.radius() + 1, 200, t.zAt(200)) == 0, "outside");
            }
            check(java.util.Objects.equals(t,WindField.thermal(i,j,0)), "thermal rewind");
            WindField.thermal(i,j+256,0);
            check(java.util.Objects.equals(t,WindField.thermal(i,j,0)), "thermal cell collision");
            var s = WindField.stream(i, j, 0);
            if (s == null) continue;
            if (s.life().permanent()) {
                check(s.length() >= 600 && s.length() <= 1800, "extended length");
                fixed++;
                if (s.y()<55) lowFixed++;
                check(s.equals(WindField.stream(i, j, 9000000)), "permanent geometry");
            } else {
                temporary++;
                if (s.y()<55) lowTemporary++;
                check(s.length() >= 400 && s.length() <= 1200, "temporary length");
                check(t != null && t.life().equals(s.life()) && s.x() == t.xAt(s.y())
                        && s.z() == t.zAt(s.y()), "shared lifecycle and origin");
                long change = s.life().period() - s.life().elapsed();
                var last = WindField.stream(i, j, change - 1);
                check(last != null && last.x() == s.x() && last.life().elapsed() == s.life().period()-1,
                        "geometry reused, age advanced");
                var next = WindField.stream(i, j, change);
                check(next == null || next.life().elapsed() == 0, "route expires at thermal boundary");
                check(s.equals(WindField.stream(i, j, 0)), "rewind after expiry");
                WindField.stream(i, j+1024, 0);
                check(s.equals(WindField.stream(i, j, 0)), "distant cell cannot replace local path");
                check(!s.equals(WindField.stream(i, j, s.life().period())), "expired stream");
            }
            for (double d = 75; d < s.length() - 70; d += 40) {
                double x = s.xAt(d), z = s.zAt(d);
                double vx = Math.cos(s.heading(d)), vz = Math.sin(s.heading(d));
                check(Math.hypot(x, z) > 1024 + s.radius(), "central void");
                check(s.strength(x, s.y(), z, -vx, -vz) == 0 && s.strength(x, s.y(), z, vz, -vx) == 0, "one way");
                if (s.life().power() == 1) check(s.strength(x, s.y(), z, vx, vz) == 1, "curved core");
            }
        }
        check(fixed == 408 && temporary == 524 && (fixed + temporary)*5 < count && tilted > 0 && tilted < count, "distribution");
        check(lowFixed > 0 && lowTemporary > 0 && lowFixed < fixed/4 && lowTemporary < temporary/4, "low lanes");
        System.out.printf("Wind checks passed: %d thermals (%d tilted), %d fixed and %d temporary streams%n",
                count, tilted, fixed, temporary);
    }

    private static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }
}
