package hu.kovtamas.echoesofthevoid;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import org.lwjgl.glfw.GLFW;

public final class LensZoom {
    private static KeyMapping key;
    private static final ZoomSteps steps = new ZoomSteps();

    public static void register() {
        key = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.echoes_of_the_void.zoom", GLFW.GLFW_KEY_C, KeyMapping.Category.GAMEPLAY));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> steps.reset());
    }

    private static boolean active() {
        if (key == null || !key.isDown()) return false;
        var mc = Minecraft.getInstance();
        var player = mc.player;
        return player != null && player == mc.getCameraEntity() && player.isAlive()
                && mc.screen == null && mc.getOverlay() == null && mc.isWindowActive()
                && !player.isScoping() && player.getItemBySlot(EquipmentSlot.HEAD).is(GardenContent.LENS);
    }

    public static float scale() {
        if (active()) return steps.scale(System.nanoTime());
        steps.reset();
        return 1;
    }

    public static boolean scroll(double delta) {
        if (!active()) return false;
        steps.scroll(delta, System.nanoTime());
        return true;
    }
}
