package hu.kovtamas.echoesofthevoid;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class WhaleHud {
    private static final String KEY = "echoes_of_the_void.whale.";

    public static void register() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.INFO_BAR, GardenContent.id("whale_call"), (gui, delta) -> {
            var client = Minecraft.getInstance();
            if (client.player == null || !(client.player.getVehicle() instanceof EchoWhale whale)) return;
            int value = whale.callState();
            boolean full = value == EchoWhale.CHARGE;
            int colour = full ? 0xfffaffdb : value == EchoWhale.BLOCKED ? 0xffffce9e
                    : value < 0 || value == EchoWhale.USED ? 0xffc7bee3 : 0xff9af5ed;
            Component label = switch (value) {
                case EchoWhale.BLOCKED -> Component.translatable(KEY+"blocked");
                case EchoWhale.USED -> Component.translatable(KEY+"used");
                case EchoWhale.CHARGE -> Component.translatable(KEY+"answered");
                default -> value < 0 ? Component.translatable(KEY+"rest", -value)
                        : Component.translatable(KEY+"call", Component.keybind("key.jump"));
            };
            int x = gui.guiWidth()/2, y = gui.guiHeight()-78;
            int width = client.font.width(label)/2+4;
            gui.fill(x-width,y-13,x+width,y-2,0x9517152d);
            gui.centeredText(client.font, label, x, y-11, colour);
            if (value < 0 || value > EchoWhale.CHARGE) return;
            gui.fill(x-61,y-1,x+61,y+5,full ? 0xffbefff6 : 0xdd17152d);
            gui.fill(x-60,y,x+60,y+4,0xff48436c);
            if (value > 0) {
                int right = x-60+120*value/EchoWhale.CHARGE;
                gui.fill(x-60,y,right,y+4,full ? colour : 0xff50bfc7);
                gui.fill(x-60,y,right,y+1,colour);
            }
        });
    }

    private WhaleHud() {}
}
