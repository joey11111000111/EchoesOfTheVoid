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

final class CurrentRibbons {
    static void register() {
        LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.register(CurrentRibbons::draw);
    }

    private static void draw(LevelRenderContext context) {
        var player = Minecraft.getInstance().player;
        if (player == null || player.level().dimension() != Level.END
                || !player.getItemBySlot(EquipmentSlot.HEAD).is(GardenContent.LENS)) return;
        var camera = context.levelState().cameraRenderState.pos;
        var type = RenderTypes.debugQuads();
        var out = context.bufferSource().getBuffer(type);
        var pose = context.poseStack().last();
        double time = context.levelState().gameTime / 20.0;
        int x = VoidCurrents.cell(camera.x), z = VoidCurrents.cell(camera.z);
        for (int i = x-2; i <= x+2; i++) for (int j = z-2; j <= z+2; j++) {
            var column = VoidCurrents.column(i, j);
            if (column == null) continue;
            double d = Math.hypot(column.x() - camera.x, column.z() - camera.z);
            double alpha = Math.clamp((340 - d) / 100, 0, 1) * Math.clamp(d / 70, 0.25, 1);
            if (alpha > 0) drawColumn(out, pose, column, camera, time, alpha);
        }
        context.bufferSource().endBatch(type);
    }

    private static void drawColumn(VertexConsumer out, PoseStack.Pose pose, VoidCurrents.Column column,
                                   Vec3 camera, double time, double alpha) {
        double cx = column.x() - camera.x, cz = column.z() - camera.z;
        double seed = column.x() * 0.027 + column.z() * 0.044;
        for (int k = 0; k < 9; k++) {
            double phase = seed + k * 2.39996;
            double radius = column.radius() * (0.32 + (k % 4) * 0.165);
            double prevX = 0, prevZ = 0, prevY = 0, prevA = 0, prevWX = 0, prevWZ = 0;
            for (int n = 0; n <= 36; n++) {
                double h = n / 36.0;
                double theta = phase + h * 2.5 + 0.19 * Math.sin(h * 7 - time * 0.65 + phase);
                double x = cx + Math.cos(theta) * radius;
                double y = VoidCurrents.FLOOR + (VoidCurrents.CEILING - VoidCurrents.FLOOR) * h - camera.y;
                double z = cz + Math.sin(theta) * radius;
                double wave = Math.sin(h * 17 - time * 1.9 + phase);
                double a = alpha * Math.sin(h * Math.PI) * (0.52 + 0.48 * wave * wave * wave);
                double width = (2.6 + 1.6 * Math.sin(phase + h * 6)) / Math.max(1, Math.hypot(x, z));
                double wx = -z * width, wz = x * width;
                if (n != 0) {
                    int rgb = k % 3 == 0 ? 0xb291ff : 0x60efec;
                    vertex(out, pose, prevX - prevWX, prevY, prevZ - prevWZ, rgb, 0);
                    vertex(out, pose, prevX, prevY, prevZ, rgb, prevA);
                    vertex(out, pose, x, y, z, rgb, a);
                    vertex(out, pose, x - wx, y, z - wz, rgb, 0);
                    vertex(out, pose, prevX, prevY, prevZ, rgb, prevA);
                    vertex(out, pose, prevX + prevWX, prevY, prevZ + prevWZ, rgb, 0);
                    vertex(out, pose, x + wx, y, z + wz, rgb, 0);
                    vertex(out, pose, x, y, z, rgb, a);
                }
                prevWX = wx;
                prevWZ = wz;
                prevX = x;
                prevY = y;
                prevZ = z;
                prevA = a;
            }
        }
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, double x, double y, double z,
                               int rgb, double alpha) {
        out.addVertex(pose, (float)x, (float)y, (float)z).setColor(((int)(alpha * 148) << 24) | rgb);
    }
}
