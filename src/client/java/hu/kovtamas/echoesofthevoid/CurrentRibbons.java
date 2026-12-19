package hu.kovtamas.echoesofthevoid;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static hu.kovtamas.echoesofthevoid.WindField.*;

final class CurrentRibbons {
    static final int TURQUOISE = 0x60efec, MINT = 0x69ff99, LIME = 0xbaff62;
    private static final int LILAC = 0xb291ff;
    private static final int VIOLET = 0x8c4bdd;

    // One entry per strand. The moving highlights indicate direction on both branches.
    private static final int[] RING_COLORS = {
            TURQUOISE, LILAC, mix(TURQUOISE,MINT,.42), MINT, TURQUOISE, mix(LIME,MINT,.45),
            TURQUOISE, LIME, TURQUOISE, LILAC, mix(TURQUOISE,MINT,.42), MINT
    };
    private static final int[] BRANCH_COLORS = {
            mix(LILAC, VIOLET, 0.58), mix(TURQUOISE, VIOLET, 0.28), mix(TURQUOISE, VIOLET, 0.78),
            LILAC, mix(TURQUOISE, VIOLET, 0.66), TURQUOISE, mix(LILAC, VIOLET, 0.74)
    };

    // Consecutive sections share an endpoint. This keeps the visible strip complete
    // even when the previous section is outside the camera, including on the ring.
    private static final int SECTION = 16;
    private record LaneView(EternalCurrent.Lane lane, AABB[] bounds) {
        static LaneView of(EternalCurrent.Lane lane) {
            var points = lane.points();
            var bounds = new AABB[Math.ceilDiv(points.size()-1, SECTION)];
            for (int i=0; i<bounds.length; i++) {
                var p = points.get(i*SECTION);
                var box = new AABB(p.x(), EternalCurrent.Y, p.z(), p.x(), EternalCurrent.Y, p.z());
                for (int j=i*SECTION+1; j<=Math.min((i+1)*SECTION,points.size()-1); j++) {
                    var q = points.get(j);
                    box = box.minmax(new AABB(q.x(), EternalCurrent.Y, q.z(), q.x(), EternalCurrent.Y, q.z()));
                }
                // Largest harbour radius 24.8, ribbon half-width at most 2.73.
                bounds[i] = box.inflate(28);
            }
            return new LaneView(lane,bounds);
        }
    }

    private static final List<LaneView> LANES = EternalCurrent.LANES.stream().map(LaneView::of).toList();

    static void register() {
        SpireRenderer.register();
        LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.register(CurrentRibbons::draw);
    }

    private static void draw(LevelRenderContext context) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        boolean lens = player.getItemBySlot(EquipmentSlot.HEAD).is(GardenContent.LENS);
        boolean natural = lens && player.level().dimension() == Level.END;
        var columns = SpireRenderer.waves(player.level());
        var crystals = WindSpire.crystals(player.level());
        if (!natural && columns.isEmpty() && crystals.isEmpty()) return;
        var camera = context.levelState().cameraRenderState.pos;
        var frustum = context.levelState().cameraRenderState.cullFrustum;
        var type = RenderTypes.debugQuads();
        var out = context.bufferSource().getBuffer(type);
        var pose = context.poseStack().last();
        long ticks = player.level().getGameTime();
        for (var crystal : crystals) {
            SpireRenderer.drawCrystal(out, pose, crystal, camera, ticks, player.level(), frustum);
        }
        for (var column : columns) {
            SpireRenderer.draw(out, pose, column, camera, ticks, player.level(), lens, frustum);
        }
        if (natural) drawNatural(out, pose, camera, ticks, frustum);
        context.bufferSource().endBatch(type);
    }

    private static void drawNatural(VertexConsumer out, PoseStack.Pose pose, Vec3 camera, long ticks, Frustum frustum) {
        var winds = FlightWind.nearby(Minecraft.getInstance().level,camera);
        double range = 350 + 180 * smooth((camera.y - 65) / 135);
        long age = VoidCurrents.age(ticks);
        if (age >= 0 && Math.hypot(camera.x, camera.z) < 1150 + range) {
            for (var view : LANES) drawLane(out, pose, view, camera, range, ticks, age, frustum);
        }
        double[] fade = null;
        for (var t : winds.thermals()) {
            double d = Math.hypot(t.x() - camera.x, t.z() - camera.z);
            double alpha = smooth((range - d) / 100) * Math.clamp(d / 70, 0.25, 1);
            if (alpha <= 0 || !frustum.isVisible(thermalBounds(t))) continue;
            if (fade == null) fade = new double[THERMAL_STEPS+1];
            drawThermal(out, pose, t, camera, alpha, fade);
        }
        for (var s : winds.streams()) {
            if (s.near(camera.x, camera.z, range + 40)) {
                drawStream(out, pose, s, camera, range, winds.ticks()/20.0, frustum);
            }
        }
    }

    static AABB thermalBounds(Thermal t) {
        double r = t.radius() + 4.2;
        return new AABB(t.xAt(t.floor()), t.floor(), t.zAt(t.floor()), t.xAt(CEILING), CEILING, t.zAt(CEILING))
                .inflate(r, 0, r);
    }

    private static void drawLane(VertexConsumer out, PoseStack.Pose pose, LaneView view,
                                 Vec3 camera, double range, long ticks, long age, Frustum frustum) {
        var lane = view.lane;
        int[] colors = lane.loop() ? RING_COLORS : BRANCH_COLORS;
        Strip[] strips = null;
        int previous = -1;
        for (int i=0; i<view.bounds.length; i++) {
            var box = view.bounds[i];
            if (box.distanceToSqr(camera)>range*range || !frustum.isVisible(box)) continue;
            if (strips == null) {
                strips = new Strip[colors.length];
                for (int k=0; k<colors.length; k++) strips[k] = new Strip(out, pose, colors[k]);
            }
            int first = i*SECTION;
            if (first == previous) first++;
            else for (var strip : strips) strip.pa = -1;
            previous = Math.min((i+1)*SECTION,lane.points().size()-1);
            drawSection(strips, lane, camera, range, ticks, age, first, previous);
        }
    }

    private static void drawSection(Strip[] strips, EternalCurrent.Lane lane, Vec3 camera, double range,
                                    long ticks, long age, int first, int last) {
        int count = strips.length;
        double opacity = lane.loop() ? 0.80 : 0.70;
        double direction = lane.inbound() ? -1 : 1;
        for (int i=first; i<=last; i++) {
            var point = lane.points().get(i);
            double cx = point.x()-camera.x, cz = point.z()-camera.z;
            if (cx*cx + cz*cz > (range+36)*(range+36)) continue;
            double tx = Math.cos(point.heading()), tz = Math.sin(point.heading());
            double f = point.distance()/lane.length();
            double fade = opacity * lane.opening(point.distance(), age);
            if (!lane.loop()) fade *= smooth(point.distance()/64);
            double remaining=lane.length()-point.distance();
            double harbour=lane.loop()?0:smooth(1-remaining/42);
            double deck=lane.loop()?0:smooth((74-remaining)/40);
            for (int k = 0; k < count; k++) {
                double phase = k*2*Math.PI/count;
                double twist = phase + 2*Math.PI*f*(lane.loop() ? 1 : 1.5) - ticks*0.008*direction;
                double radius = lane.radius()*(0.52 + 0.15*(k%3));
                radius += (24.8-radius)*harbour;
                double side = radius*Math.cos(twist);
                double x = cx-tz*side, z = cz+tx*side;
                double vertical = radius*Math.sin(twist);
                double y = EternalCurrent.Y-camera.y + vertical + deck*Math.max(0,-4.6-vertical);
                double distance = Math.sqrt(x*x+y*y+z*z);
                double wave = 0.5 + 0.5*Math.cos(2*Math.PI*12*f - ticks*0.18*direction + phase);
                double alpha = fade * smooth((range-distance)/85) * smooth(distance/32)
                        * (0.18 + 0.82*wave*wave*wave);
                double wx = -tz*y, wy = tz*x-tx*z, wz = tx*y;
                double w = (lane.loop() ? 1.1 : 2.1)*(0.65+0.65*wave)/Math.max(1, Math.sqrt(wx*wx+wy*wy+wz*wz));
                strips[k].point(x,y,z,wx*w,wy*w,wz*w,alpha);
            }
        }
    }

    static int mix(int a, int b, double t) {
        int result = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            int from = (a >> shift) & 255, to = (b >> shift) & 255;
            result |= (int)Math.round(from + (to - from)*t) << shift;
        }
        return result;
    }

    private static int color(Life life, int k, boolean stream) {
        if (life.permanent()) return switch (k % 3) {
            case 0 -> 0xffe052;
            case 1 -> 0xffad27;
            default -> 0xe87523;
        };
        double phase = ((k*5) % 9) / 8.0;
        int young = stream ? 0xffba9c : (k % 2 == 0 ? LIME : MINT);
        int mature = stream ? (k % 2 == 0 ? 0xff469b : 0xfc2455) : (k % 3 == 0 ? LILAC : TURQUOISE);
        double birth = smooth((life.age() - 0.035 - phase*0.12) / 0.06);
        double fade = smooth((life.age() - 0.77 - phase*0.12) / 0.075);
        int rgb = stream && birth < 0.5 ? mix(young, 0xff7357, birth*2)
                : stream ? mix(0xff7357, mature, birth*2 - 1) : mix(young, mature, birth);
        if (stream) rgb = mix(rgb, 0xeb1237, smooth((life.age() - 0.73) / 0.10));
        return mix(rgb, stream ? 0xae1643 : VIOLET, fade);
    }

    private static double pulse(Life life, double distance) {
        double fade = smooth((life.age() - 0.77) / 0.15);
        double wave = Math.cos(distance * 0.075 - life.elapsed() * 0.063);
        return 1 - fade * smooth((wave - 0.2) / 0.7);
    }

    private static final int THERMAL_STEPS = 36;

    private static void drawThermal(VertexConsumer out, PoseStack.Pose pose, Thermal t, Vec3 camera,
                                    double alpha, double[] fade) {
        double seed = t.x() * 0.027 + t.z() * 0.044;
        double time = t.life().motion(0) * t.lift();
        double strength = 0.35 + 0.65*t.life().power();
        // Keep a transparent endpoint on either side of the active part of the column.
        int first = (int)Math.floor(t.life().start()*THERMAL_STEPS);
        int last = (int)Math.ceil(t.life().end()*THERMAL_STEPS);
        if (first >= last) return;
        for (int n=first; n<=last; n++) {
            double h = n / (double)THERMAL_STEPS;
            double y = t.floor() + (CEILING - t.floor())*h;
            fade[n] = alpha * strength * Math.sin(h*Math.PI) * t.life().envelope(h,.08,.08) * pulse(t.life(),y);
        }
        for (int k = 0; k < 9; k++) {
            double phase = seed + k * 2.39996;
            double radius = t.radius() * (0.32 + (k % 4) * 0.165);
            var strip = new Strip(out, pose, color(t.life(), k, false));
            for (int n = first; n <= last; n++) {
                double h = n / (double)THERMAL_STEPS;
                double theta = phase + h * 2.5 + 0.19 * Math.sin(h * 7 - time * 0.65 + phase);
                double y = t.floor() + (CEILING - t.floor())*h;
                double x = t.xAt(y) - camera.x + Math.cos(theta) * radius;
                double z = t.zAt(y) - camera.z + Math.sin(theta) * radius;
                double wave = Math.sin(h * 17 - time * 1.9 + phase);
                double a = fade[n] * (0.52 + 0.48 * wave * wave * wave);
                double width = (2.6 + 1.6 * Math.sin(phase + h * 6)) / Math.max(1, Math.hypot(x, z));
                strip.point(x, y - camera.y, z, -z*width, 0, x*width, a);
            }
        }
    }

    static AABB streamBounds(Stream s, double start, double end) {
        // Enclose the bend on both sides of the straight chord and include the ribbon edges.
        double r = Math.abs(s.bend()) + s.radius() + 3;
        return new AABB(s.x()+s.dx()*start, s.y(), s.z()+s.dz()*start,
                s.x()+s.dx()*end, s.y(), s.z()+s.dz()*end).inflate(r, s.verticalRadius()+3, r);
    }

    private static void drawStream(VertexConsumer out, PoseStack.Pose pose, Stream s, Vec3 camera,
                                   double range, double seconds, Frustum frustum) {
        double time = s.life().motion(seconds) * s.speed();
        double along = s.along(camera.x, camera.z);
        int start = (int)Math.floor(Math.max(along-range, s.life().start()*s.length()) / 6);
        int end = (int)Math.ceil(Math.min(along+range, s.life().end()*s.length()) / 6);
        if (end<=start || !frustum.isVisible(streamBounds(s,start*6,Math.min(end*6,s.length())))) return;
        var strips = new Strip[9];
        for (int k=0; k<strips.length; k++) strips[k] = new Strip(out, pose, color(s.life(), k, true));
        double strength = 0.25 + 0.75*s.life().power();
        for (int n = start; n <= end; n++) {
            double d = Math.min(n*6, s.length());
            double cx = s.xAt(d) - camera.x, cz = s.zAt(d) - camera.z;
            double slope = s.slope(d);
            double tx = s.dx() - s.dz()*slope, tz = s.dz() + s.dx()*slope;
            double envelope = pulse(s.life(), d) * s.life().envelope(d/s.length(), 55/s.length(), 75/s.length());
            for (int k = 0; k < strips.length; k++) {
                double phase = k * 2.39996;
                double fraction = 0.46 + 0.14*(k % 4);
                double radius = s.radius() * fraction;
                double twist = phase + 0.009*d + 0.10*Math.sin(0.041*d - time*0.45 + phase);
                double side = radius*Math.cos(twist);
                double x = cx - s.dz()*side;
                double y = s.y() - camera.y + s.verticalRadius()*fraction*Math.sin(twist);
                double z = cz + s.dx()*side;
                double distance = Math.sqrt(x*x + y*y + z*z);
                double fade = smooth((range - distance)/95) * smooth(distance/55);
                double pulse = 0.5 + 0.5*Math.cos(d*0.082 - time*1.35 + phase);
                double a = fade * envelope * strength * (0.16 + 0.84*pulse*pulse*pulse);
                // Face the viewer even from directly above the lane.
                double wx = -tz*y, wy = tz*x - tx*z, wz = tx*y;
                double w = (1.3 + 1.3*pulse) / Math.max(1, Math.sqrt(wx*wx + wy*wy + wz*wz));
                strips[k].point(x, y, z, wx*w, wy*w, wz*w, a);
            }
        }
    }

    /** Two translucent quads per step, fading from a bright spine to both edges. */
    static final class Strip {
        final VertexConsumer out;
        final PoseStack.Pose pose;
        final int rgb;
        double px, py, pz, pwx, pwy, pwz;
        int pa = -1;
        int previousColor;

        Strip(VertexConsumer out, PoseStack.Pose pose, int rgb) {
            this.out = out;
            this.pose = pose;
            this.rgb = rgb;
        }

        void point(double x, double y, double z, double wx, double wy, double wz, double a) {
            point(x, y, z, wx, wy, wz, a, rgb);
        }

        void point(double x, double y, double z, double wx, double wy, double wz, double a, int color) {
            // Test the actual alpha byte. Keep zero-alpha endpoints adjacent to visible points.
            int opacity = (int)(a * 148);
            if (pa >= 0 && (pa > 0 || opacity > 0)) {
                vertex(px - pwx, py - pwy, pz - pwz, 0, previousColor);
                vertex(px, py, pz, pa, previousColor);
                vertex(x, y, z, opacity, color);
                vertex(x - wx, y - wy, z - wz, 0, color);
                vertex(px, py, pz, pa, previousColor);
                vertex(px + pwx, py + pwy, pz + pwz, 0, previousColor);
                vertex(x + wx, y + wy, z + wz, 0, color);
                vertex(x, y, z, opacity, color);
            }
            previousColor = color;
            px = x; py = y; pz = z; pa = opacity;
            pwx = wx; pwy = wy; pwz = wz;
        }

        void vertex(double x, double y, double z, int alpha, int rgb) {
            out.addVertex(pose, (float)x, (float)y, (float)z).setColor((alpha << 24) | rgb);
        }
    }
}
