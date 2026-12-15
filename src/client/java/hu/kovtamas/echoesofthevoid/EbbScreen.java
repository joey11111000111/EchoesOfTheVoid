package hu.kovtamas.echoesofthevoid;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import static hu.kovtamas.echoesofthevoid.EbbCore.*;

public final class EbbScreen extends AbstractContainerScreen<EbbMenu> {
    private static final String KEY="echoes.ebb.";
    public static void register(){ MenuScreens.register(EbbMenu.TYPE,EbbScreen::new); }
    private EbbScreen(EbbMenu menu,Inventory inv,Component title){ super(menu,inv,title,184,204); }
    @Override protected void init(){
        super.init();
        for(int i=0;i<4;i++){
            int tier=i;
            var text=i==0 ? Component.translatable(KEY+"off") : Component.literal(""+radius(i));
            addRenderableWidget(Button.builder(text,b->minecraft.gameMode.handleInventoryButtonClick(menu.containerId,tier))
                    .bounds(leftPos+11+i*41,topPos+31,39,19).build());
        }
    }
    @Override public void extractBackground(GuiGraphicsExtractor gui,int mx,int my,float partial){
        super.extractBackground(gui,mx,my,partial);
        int x=leftPos,y=topPos,mid=x+92,t=menu.data[0],charge=menu.data[1];
        gui.fill(x,y,x+184,y+204,0xff16192f);
        gui.outline(x,y,184,204,0xff8f89bd);
        gui.centeredText(font,title,mid,y+6,0xffa4fff2);
        gui.centeredText(font,Component.translatable(KEY+"radius"),mid,y+19,0xffcbc7ee);
        gui.fill(x+11+41*t,y+51,x+50+41*t,y+53,0xff7fffed);
        int count=menu.tank.countItem(GardenContent.SHARD);
        int seconds=t==0 ? 0 : (charge+count*CHARGE)/(20*cost(t));
        var status=t==0 ? Component.translatable(KEY+"paused") : charge+count*CHARGE<cost(t)
                ? Component.translatable(KEY+"empty") : Component.translatable(KEY+"time",CHARGE/(20*cost(t)),
                    String.format("%d:%02d:%02d",seconds/3600,seconds/60%60,seconds%60));
        gui.centeredText(font,status,mid,y+58,0xffa4fff2);
        gui.centeredText(font,Component.translatable("item.echoes_of_the_void.gravitite_shard")
                .append("   "+count+" / 576"),mid,y+72,0xffeee0c8);
        gui.fill(x+11,y+106,x+173,y+108,0xff41445f);
        gui.fill(x+11,y+106,x+11+162*charge/CHARGE,y+108,0xff71dbdc);
        for(var slot:menu.slots){
            int a=x+slot.x-1,b=y+slot.y-1;
            gui.fill(a,b,a+18,b+18,0xff0c1021);
            gui.outline(a,b,18,18,slot.index<CAPACITY?0xff609d9f:0xff484c69);
        }
    }
    @Override protected void extractLabels(GuiGraphicsExtractor gui,int mx,int my){}
}
