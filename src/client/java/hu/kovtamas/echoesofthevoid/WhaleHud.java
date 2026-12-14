package hu.kovtamas.echoesofthevoid;

import hu.kovtamas.echoesofthevoid.client.mixin.InventoryBounds;
import java.util.ArrayList;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** An ability, not a potion effect: no milk, particles or effect duration to manage. */
public final class WhaleHud {
    private static final String KEY = "echoes_of_the_void.whale.";
    private static final Identifier FRAME=Identifier.withDefaultNamespace("hud/effect_background_ambient");
    private static final Identifier READY=GardenContent.id("hud/whale_call"), REST=GardenContent.id("hud/whale_rest");

    public static void register() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.INFO_BAR, GardenContent.id("whale_call"), (gui, delta) -> {
            var client=Minecraft.getInstance();
            if(client.screen!=null || client.player==null || !(client.player.getVehicle() instanceof EchoWhale whale)) return;
            int x=gui.guiWidth()-25;
            for(var effect:client.player.getActiveEffects())
                if(effect.showIcon() && effect.getEffect().value().isBeneficial()) x-=25;
            icon(gui,whale,x,client.isDemo()?16:1);
            int value=whale.callState();
            int mid=gui.guiWidth()/2, y=gui.guiHeight()-65;
            if(value==EchoWhale.BLOCKED) {
                gui.centeredText(client.font,Component.translatable(KEY+"blocked"),mid,y-6,0xffffce9e);
            } else if(value>0 && value<=EchoWhale.CHARGE) {
                boolean full=value==EchoWhale.CHARGE;
                gui.fill(mid-37,y-1,mid+37,y+4,full?0xffbefff6:0xdd17152d);
                gui.fill(mid-36,y,mid+36,y+3,0xff48436c);
                gui.fill(mid-36,y,mid-36+72*value/EchoWhale.CHARGE,y+3,full?0xfffff5bb:0xff71e2dd);
            }
        });
        ScreenEvents.AFTER_INIT.register((client,screen,width,height) -> {
            if(!(screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen)) return;
            ScreenEvents.afterExtract(screen).register((s,gui,mx,my,partial) -> {
                if(client.player==null || !(client.player.getVehicle() instanceof EchoWhale whale)) return;
                var bounds=(InventoryBounds)s;
                // Follow the vanilla column when opening the recipe book shifts the inventory.
                int count=client.player.getActiveEffects().size();
                int x=bounds.echoesLeft()+bounds.echoesWidth()+6;
                int y=bounds.echoesTop()+4+33*count;
                if(count>=5 || x+24>gui.guiWidth() || y+24>gui.guiHeight()) {
                    x=gui.guiWidth()-25;
                    y=gui.guiHeight()-25;
                }
                icon(gui,whale,x,y);
                if(mx<x || mx>=x+24 || my<y || my>=y+24) return;
                var lines=new ArrayList<Component>();
                lines.add(Component.translatable(KEY+"title"));
                int state=whale.callState();
                if(state==EchoWhale.USED) lines.add(Component.translatable(KEY+"used"));
                else if(state==EchoWhale.BLOCKED) lines.add(Component.translatable(KEY+"blocked"));
                else if(state==EchoWhale.CHARGE) lines.add(Component.translatable(KEY+"answered"));
                else lines.add(Component.translatable(KEY+"call", Component.keybind("key.jump")));
                int seconds=whale.restSeconds();
                lines.add(seconds>0 ? Component.translatable(KEY+"rest",seconds) : Component.translatable(KEY+"limit"));
                gui.tooltip(client.font,lines.stream().map(line -> ClientTooltipComponent.create(line.getVisualOrderText())).toList(),
                        mx,my,DefaultTooltipPositioner.INSTANCE,null);
            });
        });
    }

    private static void icon(GuiGraphicsExtractor gui,EchoWhale whale,int x,int y) {
        int state=whale.callState(), seconds=whale.restSeconds();
        boolean live=state>=0 && state<=EchoWhale.CHARGE;
        gui.blitSprite(RenderPipelines.GUI_TEXTURED,FRAME,x,y,24,24);
        gui.blitSprite(RenderPipelines.GUI_TEXTURED,live?READY:REST,x+4,y+(seconds>0?1:4),16,16);
        if(seconds>0) gui.centeredText(Minecraft.getInstance().font,Integer.toString(seconds),x+12,y+14,0xffefedf6);
    }

    private WhaleHud() {}
}
