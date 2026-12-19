package hu.kovtamas.echoesofthevoid;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

final class SkyAnchorRenderer implements BlockEntityRenderer<EbbCore.Reservoir, SkyAnchorRenderer.State> {
    private static final int[] NO_TINT = {};
    private static final int TURN_TICKS = 480;

    static final class State extends BlockEntityRenderState {
        QuadCollection gem;
        float angle, lift, glow;
    }

    @Override public State createRenderState() { return new State(); }
    @Override public int getViewDistance() { return 128; }

    @Override public void extractRenderState(EbbCore.Reservoir block, State state, float partial, Vec3 eye,
                                             ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(block, state, partial, eye, overlay);
        state.gem = null;
        var level = block.getLevel();
        if (level == null || block.getBlockState().getValue(EbbCore.FIELD) == 0) return;
        state.gem = Minecraft.getInstance().getModelManager().getModel(SkyAnchorModel.GEM);
        // Keep sub-tick precision in old worlds. Four gentle breaths per revolution.
        double phase = (level.getGameTime() % TURN_TICKS + partial) * (2 * Math.PI / TURN_TICKS);
        state.angle = (float)phase;
        state.lift = (float)(.05 * Math.sin(4 * phase));
        state.glow = (float)(.5 + .5 * Math.sin(4 * phase - .4));
    }

    @Override public void submit(State state, PoseStack stack, SubmitNodeCollector out, CameraRenderState camera) {
        if (state.gem == null) return;
        stack.pushPose();
        stack.translate(.5, state.lift, .5);
        stack.pushPose();
        stack.mulPose(Axis.YP.rotation(state.angle));
        stack.translate(-.5, 0, -.5);
        int light = LightCoordsUtil.lightCoordsWithEmission(state.lightCoords, Math.round(11 + 4 * state.glow));
        out.submitItem(stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, 0, NO_TINT,
                state.gem.getAll(), ItemStackRenderState.FoilType.NONE);
        stack.popPose();

        // Depth-tested glow at the crystal's waist. The arms naturally mask the light.
        stack.translate(0, .63, 0);
        stack.mulPose(camera.orientation);
        float glow = state.glow;
        out.submitCustomGeometry(stack, RenderTypes.debugQuads(),
                (pose, vertices) -> halo(pose, vertices, glow));
        stack.popPose();
    }

    private static void halo(PoseStack.Pose pose, VertexConsumer out, float glow) {
        float radius = .36f + .11f * glow;
        int mint = (int)(62 + 76 * glow) << 24 | 0x98ffdc;
        int jade = (int)(16 + 28 * glow) << 24 | 0x33eeb7;
        float x = 1, y = 0;
        for (int i=1; i<=32; i++) {
            double angle = i * Math.PI / 16;
            float u = (float)Math.cos(angle), v = (float)Math.sin(angle);
            band(pose, out, x,y,u,v, 0, .18f, mint, mint);
            band(pose, out, x,y,u,v, .18f, .29f, mint, jade);
            band(pose, out, x,y,u,v, .29f, radius, jade, 0x0033eeb7);
            x = u;
            y = v;
        }
    }

    private static void band(PoseStack.Pose pose, VertexConsumer out, float x, float y, float u, float v,
                             float inner, float outer, int start, int end) {
        out.addVertex(pose, x*inner, y*inner, 0).setColor(start);
        out.addVertex(pose, x*outer, y*outer, 0).setColor(end);
        out.addVertex(pose, u*outer, v*outer, 0).setColor(end);
        out.addVertex(pose, u*inner, v*inner, 0).setColor(start);
    }
}
