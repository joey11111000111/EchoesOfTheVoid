package hu.kovtamas.echoesofthevoid;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Bright, depth-tested silk for the walkable route. Only the faint broken
// thread uses the game's see-through, full-bright position/colour format.
final class PortalRibbon {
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
        var buffers = ctx.bufferSource();
        var pose = ctx.poseStack().last();
        double time = (mc.level.getGameTime() % 24000 + partial) / 20.0;
        var faint = RenderTypes.textBackgroundSeeThrough();
        if (steps == null || steps.isEmpty()) {
            if (!camera.cullFrustum.isVisible(new AABB(from, portal).inflate(.5))) return;
            var out = buffers.getBuffer(faint);
            double length = from.distanceTo(portal);
            int count = Math.clamp((int)(length * 1.4), 5, 64);
            for (int i = 0; i < count; i++) {
                // Shorter dashes near the player make the downward bearing readable.
                double u = (double)i / count, v = (i + .58) / count;
                double a = u * (.26 + .74*u), b = v * (.26 + .74*v);
                var p = from.lerp(portal, a);
                if (!camera.cullFrustum.isVisible(new AABB(p, from.lerp(portal,b)).inflate(.6))) continue;
                segment(out, pose, p.subtract(camera.pos), from.lerp(portal,b).subtract(camera.pos),
                        .045 + length*a*.004, pulse(i*.65,time), true);
            }
            buffers.endBatch(faint);
            return;
        }

        // Two passes avoid switching render buffers for each breach.
        for (int pass = 0; pass < 2; pass++) {
            boolean dashed = pass == 1;
            var type = dashed ? faint : RenderTypes.debugQuads();
            VertexConsumer out = null;
            var previous = from;
            int end = Math.min(steps.size(), guide.cursor + 29);
            for (int i = guide.cursor + 1; i <= end; i++) {
                boolean last = i == steps.size();
                if (i == end && !last) break;
                var next = last ? portal : Vec3.atBottomCenterOf(steps.get(i).pos()).add(0,.66,0);
                if ((!last && steps.get(i).dashed()) == dashed && previous.distanceToSqr(camera.pos) < 28*28
                        && camera.cullFrustum.isVisible(new AABB(previous, next).inflate(.18))) {
                    if (out == null) out = buffers.getBuffer(type);
                    Vec3 a = previous.subtract(camera.pos), b = next.subtract(camera.pos);
                    if (dashed) {
                        segment(out, pose, a, a.lerp(b, .32), .055, pulse(i,time), true);
                        segment(out, pose, a.lerp(b,.5), a.lerp(b,.82), .055, pulse(i+.5,time), true);
                    } else {
                        segment(out, pose, a, b, .067, pulse(i,time), false);
                    }
                }
                previous = next;
            }
            if (out != null) buffers.endBatch(type);
        }
    }

    private static double pulse(double distance, double time) {
        double wave = .5 + .5*Math.cos(distance*1.35 - time*Math.PI*2);
        return wave*wave*wave;
    }

    private static void segment(VertexConsumer out, PoseStack.Pose pose, Vec3 a, Vec3 b,
                                double width, double glow, boolean dashed) {
        var side = b.subtract(a).cross(a).normalize().scale(width * (1 + glow*.35));
        int alpha = (int)((dashed ? 100 : 185) + 60*glow);
        // Vertex alpha falls to zero on either side of the luminous core.
        var left = a.subtract(side);
        var right = b.subtract(side);
        vertex(out, pose, left, 0x0038e8ed, dashed);
        vertex(out, pose, right, 0x0038e8ed, dashed);
        vertex(out, pose, b, (alpha << 24) | 0x68fff1, dashed);
        vertex(out, pose, a, (alpha << 24) | 0x68fff1, dashed);
        vertex(out, pose, a, (alpha << 24) | 0x68fff1, dashed);
        vertex(out, pose, b, (alpha << 24) | 0x68fff1, dashed);
        vertex(out, pose, b.add(side), 0x0038e8ed, dashed);
        vertex(out, pose, a.add(side), 0x0038e8ed, dashed);
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, Vec3 p, int color, boolean dashed) {
        out.addVertex(pose, (float)p.x, (float)p.y, (float)p.z).setColor(color);
        if (dashed) out.setLight(0xf000f0);
    }
}
