package hu.kovtamas.echoesofthevoid;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class PortalRibbon {
    private static final int[] COLORS = {0x13e699, 0x7dffcf, 0x29f8b4, 0x6affe2, 0x89ffab};

    static void register() {
        LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.register(PortalRibbon::draw);
    }

    private static void draw(LevelRenderContext ctx) {
        var mc = Minecraft.getInstance();
        if (!PortalGuide.visible(mc)) return;
        var camera = ctx.levelState().cameraRenderState;
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var from = mc.player.getPosition(partial).add(0, .66, 0);
        var portal = Vec3.atCenterOf(PortalGuide.signal.portal().orElseThrow()).add(0,.65,0);
        if (from.distanceToSqr(portal) < 3) return;
        var guide = PortalGuide.current;
        var steps = guide == null ? null : guide.path.result();
        double time = (mc.level.getGameTime() % 24000 + partial) / 20.0;
        if (steps == null || steps.isEmpty()) {
            if (!camera.cullFrustum.isVisible(new AABB(from, portal).inflate(.65))) return;
            var flow = new Flow(ctx, time, true);
            flow.bearing(from.subtract(camera.pos), portal.subtract(camera.pos));
            ctx.bufferSource().endBatch(RenderTypes.textBackgroundSeeThrough());
            return;
        }

        // Draw only the local span. A second pass is needed only for a breach.
        int end = Math.min(steps.size(), guide.cursor + 28);
        boolean breach = false;
        for (int pass = 0; pass < 2; pass++) {
            boolean dashed = pass == 1;
            Flow flow = null;
            Vec3 prev = from, point = from;
            for (int i = guide.cursor; i < end; i++) {
                Vec3 next = i+1 == steps.size() ? portal : center(steps, i+1);
                boolean incoming = i > guide.cursor && steps.get(i).dashed();
                boolean outgoing = i+1 < steps.size() && steps.get(i+1).dashed();
                breach |= outgoing;
                double d2 = point.distanceToSqr(camera.pos);
                if ((incoming == dashed || outgoing == dashed) && d2 < 28*28
                        && camera.cullFrustum.isVisible(new AABB(prev, next).minmax(new AABB(point,point)).inflate(.4))) {
                    if (flow == null) flow = new Flow(ctx, time, dashed);
                    flow.bend(prev.subtract(camera.pos), point.subtract(camera.pos), next.subtract(camera.pos),
                            i, incoming == dashed, outgoing == dashed, d2 < 100 ? 8 : 4);
                } else if (flow != null) flow.cut();
                prev = point;
                point = next;
            }
            if (flow != null) ctx.bufferSource().endBatch(dashed ? RenderTypes.textBackgroundSeeThrough() : RenderTypes.debugQuads());
            if (!breach) break;
        }
    }

    private static Vec3 center(List<PortalPath.Step> steps, int i) {
        return Vec3.atBottomCenterOf(steps.get(i).pos()).add(0,.66,0);
    }

    // The through-wall layer uses the same feathered edges with a full-bright lightmap.
    private static final class FaintStrip extends CurrentRibbons.Strip {
        FaintStrip(VertexConsumer out, PoseStack.Pose pose, int color) { super(out, pose, color); }

        @Override void vertex(double x, double y, double z, int alpha, int rgb) {
            super.vertex(x, y, z, alpha, rgb);
            out.setLight(0xf000f0);
        }
    }

    private static final class Flow {
        final CurrentRibbons.Strip[] strips;
        final double time;
        final boolean faint;

        Flow(LevelRenderContext ctx, double time, boolean faint) {
            this.time = time;
            this.faint = faint;
            var out = ctx.bufferSource().getBuffer(faint ? RenderTypes.textBackgroundSeeThrough() : RenderTypes.debugQuads());
            var pose = ctx.poseStack().last();
            strips = new CurrentRibbons.Strip[faint ? 3 : COLORS.length];
            for (int k = 0; k < strips.length; k++)
                strips[k] = faint ? new FaintStrip(out,pose,COLORS[k]) : new CurrentRibbons.Strip(out,pose,COLORS[k]);
        }

        void cut() {
            for (var strip : strips) strip.pa = -1;
        }

        void bearing(Vec3 a, Vec3 b) {
            var dir = b.subtract(a);
            double length = dir.length();
            int count = Math.clamp((int)(length * 1.3), 5, 48);
            // Concentrate the tapered dashes near the player, where perspective separates them.
            for (int i = 0; i < count; i++) {
                for (int j = 0; j <= 4; j++) {
                    double u = (i + .19*j) / count;
                    double f = u * (.26 + .74*u);
                    double alpha = j == 0 || j == 4 ? 0 : (j == 2 ? .98 : .65);
                    sample(a.x + dir.x*f, a.y + dir.y*f, a.z + dir.z*f, dir.x, dir.y, dir.z,
                            i*.62 + .12*j, 1 + length*f*.065, alpha);
                }
                cut();
            }
        }

        // A quadratic spline joins consecutive midpoints with a shared tangent.
        // Control points stay on the original route, so the turn stays inside a doorway.
        void bend(Vec3 a, Vec3 b, Vec3 c, int index, boolean first, boolean last, int count) {
            if (!first) cut();
            int start = first ? 0 : count/2;
            if (strips[0].pa >= 0) start++;
            for (int j = start; j <= (last ? count : count/2); j++) {
                double t = (double)j/count, u = 1-t;
                double l = .5*u*u, r = .5*t*t;
                double x = b.x + l*(a.x-b.x) + r*(c.x-b.x);
                double y = b.y + l*(a.y-b.y) + r*(c.y-b.y);
                double z = b.z + l*(a.z-b.z) + r*(c.z-b.z);
                double dx = (b.x-a.x)*u + (c.x-b.x)*t;
                double dy = (b.y-a.y)*u + (c.y-b.y)*t;
                double dz = (b.z-a.z)*u + (c.z-b.z)*t;
                double fade = Math.clamp((784 - (x*x+y*y+z*z))/350, 0, 1);
                if (faint) fade *= .85*Math.max(0, -Math.cos(t*2*Math.PI));
                sample(x,y,z,dx,dy,dz,index + t - .5,1,fade);
            }
            if (!last) cut();
        }

        void sample(double x, double y, double z, double dx, double dy, double dz,
                    double along, double size, double alpha) {
            // Viewer-facing width and a slow twist around the local course, like a Void Stream.
            double wx = y*dz-z*dy, wy = z*dx-x*dz, wz = x*dy-y*dx;
            double norm = Math.sqrt(wx*wx+wy*wy+wz*wz);
            if (norm < 1e-7) return;
            wx /= norm; wy /= norm; wz /= norm;
            double phase = along*1.52 - time*Math.PI;
            double light = .5 + .5*Math.cos(phase);
            double crest = light*light*light;
            double spread = size * (.75 + .25*light);
            double sway = .028*Math.sin(along*1.08 - time*Math.PI*.5);
            double lift = .045*Math.sin(along*1.24 - time*Math.PI*.6);
            for (int k = 0; k < strips.length; k++) {
                double width, strength, offset = sway, height = lift;
                if (k == 0) {
                    width = .155*spread;
                    strength = .17 + .2*crest;
                } else if (k == 1) {
                    width = (.033 + .018*crest)*size;
                    strength = .58 + .74*crest;
                } else {
                    double twist = k*2.39996 + along*1.67 - time*Math.PI*.7;
                    offset += .115*spread*Math.sin(twist);
                    height += .079*spread*Math.cos(twist);
                    width = (.017 + .011*light)*size;
                    strength = .38 + .47*Math.cos(phase*.75 + k*2.1);
                }
                strips[k].point(x + wx*offset, y + wy*offset + height, z + wz*offset,
                        wx*width, wy*width, wz*width, alpha*Math.max(.09,strength));
            }
        }
    }
}
