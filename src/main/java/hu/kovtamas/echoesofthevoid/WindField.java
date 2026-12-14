package hu.kovtamas.echoesofthevoid;

import java.util.SplittableRandom;

/** Stateless wind map. Only world ticks advance it, even across a save and reload. */
public final class WindField {
    public static final int SPACING = 368;
    public static final int INNER_GAP = 1024;
    public static final int FLOOR = 12, CEILING = 235;
    static final int OFFSET_X = -160, OFFSET_Z = -48;
    private static final double TAU = 2 * Math.PI;

    public static int cellX(double x) { return (int)Math.round((x - OFFSET_X) / SPACING); }
    public static int cellZ(double z) { return (int)Math.round((z - OFFSET_Z) / SPACING); }

    public static double smooth(double amount) {
        double t = Math.clamp(amount, 0, 1);
        return t * t * (3 - 2 * t);
    }

    /** Fraction of life in [0,1). A permanent stream never enters the cycle. */
    public record Life(int elapsed, int period, int held) {
        public Life(int elapsed,int period) { this(elapsed,period,0); }
        static final Life FIXED = new Life(0, 0);

        public boolean permanent() { return period == 0; }
        public double age() { return permanent() ? 0.5 : elapsed / (double)period; }

        public double power() {
            return smooth(age() / 0.19) * smooth((1 - age()) / 0.23);
        }

        // The visible extent and the physical extent advance together.
        public double start() { return smooth((age() - 0.89) / 0.11); }
        public double end() { return smooth(age() / 0.09); }

        public double envelope(double fraction, double inlet, double outlet) {
            return smooth((fraction - start()) / inlet) * smooth((end() - fraction) / outlet);
        }

        // Integral of smoothstep. Accelerate the waves without phase jumps as power changes.
        private double integral(double t) {
            return t*t*t * (1 - 0.5*t);
        }

        public double motion(double seconds) {
            if (permanent()) return seconds;
            double age = age();
            double distance = age < 0.19 ? 0.19 * integral(age / 0.19)
                    : age < 0.77 ? age - 0.095 : 0.79 - 0.23 * integral((1 - age) / 0.23);
            return period / 20.0 * (age * 0.24 + distance * 0.76) + held/20.0;
        }
    }

    public record Thermal(double x, double z, double slopeX, double slopeZ, double radius,
                          double lift, Life life, int floor) {
        Thermal fromVoid() {return new Thermal(x,z,slopeX,slopeZ,radius,lift,life,0);}
        public double xAt(double y) { return x + (y - 110) * slopeX; }
        public double zAt(double y) { return z + (y - 110) * slopeZ; }

        public double strength(double px, double y, double pz) {
            double distance = Math.hypot(px - xAt(y), pz - zAt(y)) / radius;
            double height = CEILING - floor;
            return smooth((1 - distance) * 1.65) * life.power()
                    * life.envelope((y - floor) / height, 20 / height, 35 / height);
        }
    }

    /** Along and across are coordinates in the horizontal frame of the end-to-end chord. */
    public record Stream(double x, double y, double z, double dx, double dz, double length,
                         double bend, double radius, double speed, Life life) {
        Stream atHeight(double px, double py, double pz) {
            return new Stream(px, py, pz, dx, dz, length, bend, radius, speed, life);
        }
        // The temporary paths below and above the mountains are broad but shallow.
        // Keep both the physical core and the coloured strands out of the rock.
        public double verticalRadius() {
            if (life.permanent()) return radius;
            if (y < 28) return 26-y;
            if (y > 211) return y-213;
            return radius;
        }
        public double along(double px, double pz) { return (px - x)*dx + (pz - z)*dz; }
        public double across(double px, double pz) { return (pz - z)*dx - (px - x)*dz; }
        // Extend the permanent routes without moving their previously flown bends.
        private double frequency() { return TAU * (life.permanent() ? 1.5 : 1) / length; }
        public double offset(double s) { return bend * Math.sin(s * frequency()); }
        public double slope(double s) { return bend * frequency() * Math.cos(s * frequency()); }
        public double xAt(double s) { return x + dx*s - dz*offset(s); }
        public double zAt(double s) { return z + dz*s + dx*offset(s); }
        public double heading(double s) { return Math.atan2(dz, dx) + Math.atan(slope(s)); }

        public boolean near(double px, double pz, double range) {
            double s = along(px, pz);
            return s >= -range && s <= length + range && Math.abs(across(px, pz)) <= range + Math.abs(bend);
        }

        public double strength(double px, double py, double pz, double vx, double vz) {
            double s = along(px, pz);
            if (s <= 0 || s >= length) return 0;
            double distance = Math.hypot((across(px, pz) - offset(s))/radius, (py - y)/verticalRadius());
            if (distance >= 1) return 0;
            double projection = (vx*dx + vz*dz + slope(s)*(vz*dx - vx*dz))
                    / (Math.max(0.15, Math.hypot(vx, vz)) * Math.hypot(1, slope(s)));
            return smooth((projection - 0.65) / 0.28) * smooth((1 - distance) * 2.4)
                    * life.envelope(s / length, 45 / length, 65 / length) * life.power();
        }
    }

    private static long key(int i, int j) {
        // Keep the existing outer wind map stable across versions.
        return i * 0xD1342543DE82EF95L + j * 0xC2B2AE3D27D4EB4FL + 0x9A06A8EB41BD3307L;
    }

    public static Thermal thermal(int i, int j, long ticks) {
        double x = i * SPACING + OFFSET_X, z = j * SPACING + OFFSET_Z;
        long seed = key(i, j);
        var clock = new SplittableRandom(seed);
        int period = clock.nextInt(6000, 24001);
        long local = ticks + clock.nextInt(period);
        var life = new Life(Math.floorMod(local, period), period);
        var random = new SplittableRandom(seed ^ (Math.floorDiv(local, period) * 0xD6E8FEB86659FD93L));
        x += random.nextDouble(-88, 88);
        z += random.nextDouble(-88, 88);
        double slope = random.nextInt(5) == 0 ? 0 : random.nextDouble(0.06, 0.46);
        double angle = random.nextDouble(TAU);
        double radius = random.nextDouble(35, 80);
        if (Math.hypot(x, z) < INNER_GAP + radius + 125*slope) return null;
        return new Thermal(x, z, slope*Math.cos(angle), slope*Math.sin(angle), radius,
                random.nextDouble(0.65, 1.55), life,FLOOR);
    }

    public static Stream stream(int i, int j, long ticks) {
        Stream s = originalStream(i, j, ticks);
        if (s == null) return null;
        if (s.life.permanent()) return PeakRoutes.permanent(s);
        if (!PeakRoutes.crossesPeaks(s)) return s;
        // Keep the connection to the moving, tilted source and its original lifetime.
        var source = thermal(i, j, ticks);
        double height = (key(i,j) & 1) == 0 ? 16 + Math.abs(s.bend) % 5 : 223;
        double x = source.xAt(height), z = source.zAt(height);
        double near = Math.clamp(-(x*s.dx + z*s.dz), 0, s.length);
        if (Math.hypot(x + near*s.dx, z + near*s.dz) < INNER_GAP + s.bend + s.radius) return s;
        return s.atHeight(x, height, z);
    }

    static Stream originalStream(int i, int j, long ticks) {
        long seed = key(i, j) ^ 0x632BE59BD9B4E019L;
        var random = new SplittableRandom(seed);
        boolean fixed = random.nextInt(16) == 0;
        double x = i * SPACING + OFFSET_X, z = j * SPACING + OFFSET_Z;
        Thermal parent = null;
        if (!fixed) {
            // A temporary stream branches off one particular generation of a thermal.
            parent = thermal(i, j, ticks);
            if (parent == null) return null;
            long birth = ticks - parent.life().elapsed();
            random = new SplittableRandom(seed ^ birth);
            if (random.nextInt(11) != 0) return null;
        }
        double angle = random.nextDouble(TAU);
        double length = random.nextDouble(400, 1200);
        double bend = random.nextDouble(0.035, 0.065) * length;
        if (fixed) length *= 1.5;
        double radius = random.nextDouble(20, 35);
        double y = random.nextInt(3) == 0 ? random.nextDouble(110, 180) : random.nextDouble(180, 211);
        if (parent != null) {
            x = parent.xAt(y);
            z = parent.zAt(y);
        }
        double dx = Math.cos(angle), dz = Math.sin(angle);
        // Keep the entire winding corridor clear of the central arena.
        double nearest = Math.clamp(-(x*dx + z*dz), 0, length);
        if (Math.hypot(x + nearest*dx, z + nearest*dz) < INNER_GAP + bend + radius) return null;
        return new Stream(x, y, z, dx, dz, length, bend, radius, random.nextDouble(2.25, 2.85),
                fixed ? Life.FIXED : parent.life());
    }

    private WindField() {}
}
