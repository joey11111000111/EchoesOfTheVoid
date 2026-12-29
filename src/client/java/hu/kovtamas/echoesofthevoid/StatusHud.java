package hu.kovtamas.echoesofthevoid;

import hu.kovtamas.echoesofthevoid.client.mixin.InventoryBounds;
import java.util.ArrayList;
import java.util.List;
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

/** Local indicators share the positive effect row without adding potion effects. */
public final class StatusHud {
    private static final String KEY = "echoes_of_the_void.whale.";
    private static final Identifier FRAME=Identifier.withDefaultNamespace("hud/effect_background_ambient");
    private static final Identifier READY=GardenContent.id("hud/whale_call"), REST=GardenContent.id("hud/whale_rest");
    private static final Identifier ANCHOR=GardenContent.id("hud/sky_anchor");
    private static final Component EDGE=Component.translatable("echoes.ebb.edge");

    public static void register() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.INFO_BAR, GardenContent.id("whale_call"), (gui, delta) -> {
            var client=Minecraft.getInstance();
            if(client.player==null || client.screen instanceof InventoryScreen
                    || client.screen instanceof CreativeModeInventoryScreen) return;
            var anchor=AnchorIndicator.at(client.player);
            var whale=client.screen==null && client.player.getVehicle() instanceof EchoWhale w ? w : null;
            if(whale==null && anchor==AnchorIndicator.HIDDEN) return;
            int x=gui.guiWidth()-25;
            for(var effect:client.player.getActiveEffects())
                if(effect.showIcon() && effect.getEffect().value().isBeneficial()) x-=25;
            int top=client.isDemo()?16:1;
            if(anchor!=AnchorIndicator.HIDDEN)
                anchorIcon(gui,anchor,x-(whale==null?0:25),top,delta.getGameTimeDeltaPartialTick(false));
            if(whale==null) return;
            icon(gui,whale,x,top);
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
                if(client.player==null) return;
                var anchor=AnchorIndicator.at(client.player);
                var whale=client.player.getVehicle() instanceof EchoWhale w ? w : null;
                if(whale==null && anchor==AnchorIndicator.HIDDEN) return;
                var bounds=(InventoryBounds)s;
                // Follow the vanilla column when opening the recipe book shifts the inventory.
                int count=client.player.getActiveEffects().size();
                int x=bounds.echoesLeft()+bounds.echoesWidth()+6;
                int y=bounds.echoesTop()+4+33*count;
                boolean both=whale!=null && anchor!=AnchorIndicator.HIDDEN;
                boolean compact=count>=5 || x+24>gui.guiWidth() || y+(both?57:24)>gui.guiHeight();
                if(compact) {
                    x=gui.guiWidth()-25;
                    y=gui.guiHeight()-25;
                }
                if(anchor!=AnchorIndicator.HIDDEN) {
                    int ay=both ? y+(compact?-33:33) : y;
                    anchorIcon(gui,anchor,x,ay,client.getDeltaTracker().getGameTimeDeltaPartialTick(false));
                    if(mx>=x && mx<x+24 && my>=ay && my<ay+24)
                        tooltip(gui,anchor==AnchorIndicator.EDGE
                                ? List.of(GardenContent.EBB.getName(),EDGE) : List.of(GardenContent.EBB.getName()),mx,my);
                }
                if(whale==null) return;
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
                tooltip(gui,lines,mx,my);
            });
        });
    }

    private static void tooltip(GuiGraphicsExtractor gui,List<Component> lines,int mx,int my) {
        gui.tooltip(Minecraft.getInstance().font,lines.stream().map(line -> ClientTooltipComponent.create(line.getVisualOrderText())).toList(),
                mx,my,DefaultTooltipPositioner.INSTANCE,null);
    }

    private static void icon(GuiGraphicsExtractor gui,EchoWhale whale,int x,int y) {
        int state=whale.callState(), seconds=whale.restSeconds();
        boolean live=state>=0 && state<=EchoWhale.CHARGE;
        gui.blitSprite(RenderPipelines.GUI_TEXTURED,FRAME,x,y,24,24);
        gui.blitSprite(RenderPipelines.GUI_TEXTURED,live?READY:REST,x+4,y+(seconds>0?1:4),16,16);
        if(seconds>0) gui.centeredText(Minecraft.getInstance().font,Integer.toString(seconds),x+12,y+14,0xffefedf6);
    }

    private static void anchorIcon(GuiGraphicsExtractor gui,AnchorIndicator state,int x,int y,float partial) {
        gui.blitSprite(RenderPipelines.GUI_TEXTURED,FRAME,x,y,24,24);
        float alpha=state.opacity(Minecraft.getInstance().gui.getGuiTicks(),partial);
        gui.blitSprite(RenderPipelines.GUI_TEXTURED,ANCHOR,x+3,y+3,18,18,alpha);
    }

    private StatusHud() {}
}
