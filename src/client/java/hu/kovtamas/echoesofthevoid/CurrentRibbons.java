package hu.kovtamas.echoesofthevoid;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.Level;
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
        var type = RenderTypes.debugQuads();
        var out = context.bufferSource().getBuffer(type);
        var pose = context.poseStack().last();
        long ticks = player.level().getGameTime();
        for (var crystal : crystals) {
            SpireRenderer.drawCrystal(out, pose, crystal, camera, ticks, player.level());
        }
        for (var column : columns) {
            SpireRenderer.draw(out, pose, column, camera, ticks, player.level(), lens);
        }
        if (natural) drawNatural(out, pose, camera, ticks);
        context.bufferSource().endBatch(type);
    }

    private static void drawNatural(VertexConsumer out, PoseStack.Pose pose, Vec3 camera, long ticks) {
        var winds = FlightWind.nearby(Minecraft.getInstance().level,camera);
        double range = 350 + 180 * smooth((camera.y - 65) / 135);
        long age = VoidCurrents.age(ticks);
        if (age >= 0 && Math.hypot(camera.x, camera.z) < 1150 + range) {
            for (var lane : EternalCurrent.LANES) drawLane(out, pose, lane, camera, range, ticks, age);
        }
        for (var t : winds.thermals()) {
            double d = Math.hypot(t.x() - camera.x, t.z() - camera.z);
            double alpha = smooth((range - d) / 100) * Math.clamp(d / 70, 0.25, 1);
            if (alpha > 0) drawThermal(out, pose, t, camera, alpha);
        }
        for (var s : winds.streams()) {
            if (s.near(camera.x, camera.z, range + 40)) {
                drawStream(out, pose, s, camera, range, winds.ticks()/20.0);
            }
        }
    }

    private static void drawLane(VertexConsumer out, PoseStack.Pose pose, EternalCurrent.Lane lane,
                                 Vec3 camera, double range, long ticks, long age) {
        int[] colors = lane.loop() ? RING_COLORS : BRANCH_COLORS;
        int count = colors.length;
        double opacity = lane.loop() ? 0.80 : 0.70;
        double direction = lane.inbound() ? -1 : 1;
        var strips = new Strip[count];
        for (int k = 0; k < count; k++) strips[k] = new Strip(out, pose, colors[k]);
        for (var point : lane.points()) {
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

    private static void drawThermal(VertexConsumer out, PoseStack.Pose pose, Thermal t, Vec3 camera, double alpha) {
        double seed = t.x() * 0.027 + t.z() * 0.044;
        double time = t.life().motion(0) * t.lift();
        double strength = 0.35 + 0.65*t.life().power();
        for (int k = 0; k < 9; k++) {
            double phase = seed + k * 2.39996;
            double radius = t.radius() * (0.32 + (k % 4) * 0.165);
            var strip = new Strip(out, pose, color(t.life(), k, false));
            for (int n = 0; n <= 36; n++) {
                double h = n / 36.0;
                double theta = phase + h * 2.5 + 0.19 * Math.sin(h * 7 - time * 0.65 + phase);
                double y = t.floor() + (CEILING - t.floor())*h;
                double x = t.xAt(y) - camera.x + Math.cos(theta) * radius;
                double z = t.zAt(y) - camera.z + Math.sin(theta) * radius;
                double wave = Math.sin(h * 17 - time * 1.9 + phase);
                double a = alpha * strength * Math.sin(h * Math.PI) * (0.52 + 0.48 * wave * wave * wave);
                a *= t.life().envelope(h, 0.08, 0.08) * pulse(t.life(), y);
                double width = (2.6 + 1.6 * Math.sin(phase + h * 6)) / Math.max(1, Math.hypot(x, z));
                strip.point(x, y - camera.y, z, -z*width, 0, x*width, a);
            }
        }
    }

    private static void drawStream(VertexConsumer out, PoseStack.Pose pose, Stream s, Vec3 camera,
                                   double range, double seconds) {
        double time = s.life().motion(seconds) * s.speed();
        double along = s.along(camera.x, camera.z);
        int start = Math.max(0, (int)Math.floor((along - range) / 6));
        int end = Math.min((int)Math.ceil(s.length()/6), (int)Math.ceil((along + range) / 6));
        for (int k = 0; k < 9; k++) {
            var strip = new Strip(out, pose, color(s.life(), k, true));
            double phase = k * 2.39996;
            double fraction = 0.46 + 0.14*(k % 4);
            double radius = s.radius() * fraction;
            for (int n = start; n <= end; n++) {
                double d = Math.min(n*6, s.length());
                double twist = phase + 0.009*d + 0.10*Math.sin(0.041*d - time*0.45 + phase);
                double side = radius*Math.cos(twist);
                double x = s.xAt(d) - camera.x - s.dz()*side;
                double y = s.y() - camera.y + s.verticalRadius()*fraction*Math.sin(twist);
                double z = s.zAt(d) - camera.z + s.dx()*side;
                double distance = Math.sqrt(x*x + y*y + z*z);
                double fade = smooth((range - distance)/95) * smooth(distance/55);
                double pulse = 0.5 + 0.5*Math.cos(d*0.082 - time*1.35 + phase);
                double a = fade * pulse(s.life(), d) * s.life().envelope(d/s.length(), 55/s.length(), 75/s.length())
                        * (0.25 + 0.75*s.life().power()) * (0.16 + 0.84*pulse*pulse*pulse);
                // Face the viewer even from directly above the lane.
                double tx = s.dx() - s.dz()*s.slope(d), tz = s.dz() + s.dx()*s.slope(d);
                double wx = -tz*y, wy = tz*x - tx*z, wz = tx*y;
                double w = (1.3 + 1.3*pulse) / Math.max(1, Math.sqrt(wx*wx + wy*wy + wz*wz));
                strip.point(x, y, z, wx*w, wy*w, wz*w, a);
            }
        }
    }

    /** Two translucent quads per step, fading from a bright spine to both edges. */
    static final class Strip {
        final VertexConsumer out;
        final PoseStack.Pose pose;
        final int rgb;
        double px, py, pz, pwx, pwy, pwz, pa = -1;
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
            if (pa >= 0 && (pa > 0 || a > 0)) {
                vertex(px - pwx, py - pwy, pz - pwz, 0, previousColor);
                vertex(px, py, pz, pa, previousColor);
                vertex(x, y, z, a, color);
                vertex(x - wx, y - wy, z - wz, 0, color);
                vertex(px, py, pz, pa, previousColor);
                vertex(px + pwx, py + pwy, pz + pwz, 0, previousColor);
                vertex(x + wx, y + wy, z + wz, 0, color);
                vertex(x, y, z, a, color);
            }
            previousColor = color;
            px = x; py = y; pz = z; pa = a;
            pwx = wx; pwy = wy; pwz = wz;
        }

        void vertex(double x, double y, double z, double alpha, int rgb) {
            out.addVertex(pose, (float)x, (float)y, (float)z).setColor(((int)(alpha * 148) << 24) | rgb);
        }
    }
}
