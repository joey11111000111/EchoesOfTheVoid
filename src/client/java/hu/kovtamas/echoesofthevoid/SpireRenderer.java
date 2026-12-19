package hu.kovtamas.echoesofthevoid;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class SpireRenderer {
    private static final Map<BlockPos, Wave> WAVES = new HashMap<>();
    private static Level current;

    // One bit per tick. The last three seconds propagate up the column, so even
    // rapidly toggling a lever sends independent waves without restoring lift.
    static final class Wave {
        WindSpire.Column column;
        long history;

        double opacity(double h) {
            int delay = (int)Math.round((EternalCurrent.HEART_TICKS - 8)*h);
            return WindField.smooth(Long.bitCount((history >>> delay) & 255L) / 8.0);
        }
    }

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level != current) {
                WAVES.clear();
                current = client.level;
            }
            if (current == null || client.isPaused()) return;
            for (var wave : WAVES.values()) wave.history <<= 1;
            for (var column : WindSpire.columns(current)) {
                var wave = WAVES.computeIfAbsent(column.pos(), ignored -> new Wave());
                wave.column = column;
                wave.history |= 1;
            }
            WAVES.values().removeIf(w -> w.history == 0 || (!w.column.hasCore() && (w.history & 1) == 0));
        });
    }

    static Collection<Wave> waves(Level level) {
        return current == level ? WAVES.values() : java.util.List.of();
    }
    private static final int[] END = {0xbc76ff, 0xff4ccf};
    private static final int[] HEART = {
            0x692ab2, 0x9050d7, 0x763bbf, 0x57208f, 0x8841ce, 0x7842bf, 0x6631b3
    };
    private static final int[] SKY = {0x68ecff, 0x426bff};
    private static final int[] EMBER = {0xff4326, 0xffa42c};
    private static final int[] YOUNG_WIND = {
            CurrentRibbons.TURQUOISE, CurrentRibbons.MINT,
            CurrentRibbons.TURQUOISE, CurrentRibbons.mix(CurrentRibbons.MINT, CurrentRibbons.LIME, .5),
            CurrentRibbons.TURQUOISE, CurrentRibbons.mix(CurrentRibbons.TURQUOISE, CurrentRibbons.MINT, .55),
            CurrentRibbons.TURQUOISE, CurrentRibbons.MINT
    };

    static void draw(VertexConsumer out, PoseStack.Pose pose, Wave wave, Vec3 camera, long ticks,
                     Level level, boolean lens, Frustum frustum) {
        var c = wave.column;
        long age = ticks - c.activated();
        boolean flash = c.hasCore() && (wave.history & 1) != 0 && age < 45;
        if (!lens && !flash) return;
        double cx = c.pos().getX() + 0.5 - camera.x, cz = c.pos().getZ() + 0.5 - camera.z;
        double cy = c.pos().getY() + 1 - camera.y;
        double distance = Math.hypot(cx, cz);
        if (distance > 360) return;
        if (lens) {
            double x = c.pos().getX() + .5, z = c.pos().getZ() + .5;
            double r = c.radius() + 4;
            if (!frustum.isVisible(new AABB(x-r, c.baseY(), z-r, x+r, c.topY(), z+r))) return;
        }
        if (!c.hasCore()) {
            if (lens) drawHeart(out, pose, wave, cx, cy, cz, ticks, WindField.smooth((360-distance)/90));
            return;
        }
        int[] palette = level.dimension() == Level.END ? YOUNG_WIND : level.dimension() == Level.NETHER ? EMBER : SKY;
        if (flash && distance < 64 && Math.abs(cy) < 64) {
            var origin = Vec3.atBottomCenterOf(c.pos().above());
            if (frustum.isVisible(AABB.ofSize(origin,5,.04,5)))
                flash(out, pose, cx, cy, cz, age, 2, palette[0]);
        }
        if (!lens) return;
        double alpha = WindField.smooth((360-distance)/90) * (0.28 + 0.72*c.power());
        double time = ticks * (0.022 + 0.067*c.power());
        int span = c.topY() - c.baseY();
        int steps = Math.max(32, span/3);
        var strips = new CurrentRibbons.Strip[8];
        for (int k=0; k<strips.length; k++)
            strips[k] = new CurrentRibbons.Strip(out, pose, palette[k%palette.length]);
        // All eight strands see the same pulse and switch history at this height.
        for (int n = 0; n <= steps; n++) {
            double h = n / (double)steps;
            double y = c.baseY() - camera.y + h*span;
            double pulse = 0.63 + 0.37*Math.cos(17*h - time);
            double width = (0.6 + c.radius()*0.039) * (0.75 + 0.25*pulse);
            double fade = alpha * pulse * WindField.smooth(h/0.11) * WindField.smooth((1-h)/0.16);
            double opacity = wave.opacity(h);
            for (int k = 0; k < strips.length; k++) {
                double radius = c.radius() * (k%2 == 0 ? 0.82 : 0.54);
                double theta = Math.PI * (k/4.0 + h*2.35) - time*0.15;
                double x = cx + radius*Math.cos(theta), z = cz + radius*Math.sin(theta);
                double d = Math.hypot(x, z);
                double w = width / Math.max(1, d);
                double a = fade * (WindField.smooth(Math.sqrt(d*d+y*y)/9) * opacity);
                strips[k].point(x, y, z, -z*w, 0, x*w, a);
            }
        }
    }

    static void drawCrystal(VertexConsumer out, PoseStack.Pose pose, BlockPos pos, Vec3 camera, long ticks,
                            Level level, Frustum frustum) {
        double x = pos.getX() + .5 - camera.x, y = pos.getY() + 1 - camera.y, z = pos.getZ() + .5 - camera.z;
        if (x*x + z*z >= 64*64 || Math.abs(y) >= 64) return;
        // Include the tip at the highest point of the bobbing cycle (1.007 above the base).
        if (!frustum.isVisible(new AABB(pos.above()).inflate(.01))) return;
        int[] palette = level.dimension() == Level.END ? END : level.dimension() == Level.NETHER ? EMBER : SKY;
        crystal(out, pose, x, y, z, ticks, palette);
    }

    private static void drawHeart(VertexConsumer out, PoseStack.Pose pose, Wave wave, double cx, double cy,
                                  double cz, long ticks, double alpha) {
        var c = wave.column;
        // A single crest travels from the fountain to the crown every ten seconds.
        double crest = Math.floorMod(ticks - c.activated(), 200L) / 88.0 - 0.16;
        double breath = 1 + 0.045 * Math.sin(ticks * 0.023);
        for (int k = 0; k < HEART.length; k++) {
            var strip = new CurrentRibbons.Strip(out, pose, HEART[k]);
            double phase = k * 2 * Math.PI / HEART.length;
            double time = ticks * (0.054 + 0.009 * Math.cos(phase));
            double turn = phase - ticks * 0.010 + 0.24 * Math.sin(time * 0.37 + phase);
            double spread = 0.68 + 0.11 * Math.cos(phase * 3);
            int middle = k % 2 == 0 ? 0xb291ff : 0xc3a3f6;
            int top = k == 3 ? 0xb291ff : 0x60efec;
            for (int n = 0; n <= 64; n++) {
                double h = n / 64.0;
                double beat = WindField.smooth(1 - Math.abs(h - crest) / 0.15);
                double ripple = Math.sin(10*h - time + phase);
                double theta = turn + h*(5.6 + 0.85*Math.sin(phase)) + 0.21*ripple;
                double flare = 0.38 + 0.62*WindField.smooth(h/0.32) + 0.12*WindField.smooth((h-0.7)/0.3);
                double radius = c.radius()*flare*breath*(spread + 0.065*ripple + 0.075*beat);
                double x = cx + radius*Math.cos(theta), z = cz + radius*Math.sin(theta);
                double y = cy + h*c.height();
                double d = Math.hypot(x, z);
                double w = (0.78 + 0.16*ripple + 0.30*beat) / Math.max(1, d);
                double a = alpha * (0.48 + 0.17*ripple + 0.35*beat) * wave.opacity(h);
                a *= WindField.smooth(h/0.07) * WindField.smooth((1-h)/0.24);
                a *= WindField.smooth(Math.sqrt(d*d+y*y)/9);
                int rgb = CurrentRibbons.mix(HEART[k], middle, WindField.smooth(h/0.49));
                double transition = 0.44 + 0.09*Math.sin(phase);
                rgb = CurrentRibbons.mix(rgb, top, WindField.smooth((h-transition)/0.38));
                strip.point(x, y, z, -z*w, 0, x*w, a, rgb);
            }
        }
    }

    private static void crystal(VertexConsumer out, PoseStack.Pose pose, double x, double y, double z,
                                long ticks, int[] palette) {
        y += 0.56 + 0.067*Math.sin(ticks*0.081);
        for (int k = 0; k < 6; k++) {
            double a = ticks*0.033 + k*Math.PI/3, b = a + Math.PI/3;
            double ax = x + 0.23*Math.cos(a), az = z + 0.23*Math.sin(a);
            double bx = x + 0.23*Math.cos(b), bz = z + 0.23*Math.sin(b);
            int color = palette[k%2] | 0xbc000000;
            point(out, pose, ax, y, az, color);
            point(out, pose, x, y+0.38, z, 0xffebffff);
            point(out, pose, bx, y, bz, color);
            point(out, pose, x, y-0.38, z, 0x99142a64);
        }
    }

    private static void flash(VertexConsumer out, PoseStack.Pose pose, double x, double y, double z,
                              long age, int r, int color) {
        for (int i = 1-r; i < r; i++) {
            double intensity = WindField.smooth(1 - Math.abs(age - 22 - i*15.0/r)/8);
            int opacity = (int)(200*intensity);
            if (opacity == 0) continue;
            int rgb = color | (opacity << 24);
            for (int j = 0; j < 4; j++) {
                double dx = x + switch (j) { case 0 -> i; case 1 -> r; case 2 -> -i; default -> -r; };
                double dz = z + switch (j) { case 0 -> -r; case 1 -> i; case 2 -> r; default -> -i; };
                point(out, pose, dx-0.46, y+0.008, dz-0.46, rgb);
                point(out, pose, dx-0.46, y+0.008, dz+0.46, rgb);
                point(out, pose, dx+0.46, y+0.008, dz+0.46, rgb);
                point(out, pose, dx+0.46, y+0.008, dz-0.46, rgb);
            }
        }
    }

    private static void point(VertexConsumer out, PoseStack.Pose pose, double x, double y, double z, int argb) {
        out.addVertex(pose, (float)x, (float)y, (float)z).setColor(argb);
    }

    private SpireRenderer() {}
}
