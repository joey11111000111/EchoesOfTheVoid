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
    private int selection=-1;
    private Button apply;
    @Override protected void init(){
        super.init();
        for(int i=0;i<9;i++){
            int tier=i;
            var text=i==0 ? Component.translatable(KEY+"off") : Component.literal(""+width(i));
            addRenderableWidget(Button.builder(text,b->selection=tier)
                    .bounds(leftPos+8+i*19,topPos+22,18,17).build());
        }
        apply=addRenderableWidget(Button.builder(Component.empty(),b->{
            if(selection>=0) minecraft.gameMode.handleInventoryButtonClick(menu.containerId,selection);
        }).bounds(leftPos+11,topPos+57,162,20).build());
    }
    @Override public void extractBackground(GuiGraphicsExtractor gui,int mx,int my,float partial){
        super.extractBackground(gui,mx,my,partial);
        int x=leftPos,y=topPos,mid=x+92,t=menu.data[0],paid=menu.data[1];
        int choice=selection<0 ? t : selection;
        int price=Math.max(0,width(choice-paid));
        apply.active=choice!=t && menu.tank.countItem(GardenContent.SHARD)>=price;
        apply.setMessage(price>0 ? Component.translatable(KEY+"buy",price) : Component.translatable(KEY+"apply"));
        gui.fill(x,y,x+184,y+204,0xff16192f);
        gui.outline(x,y,184,204,0xff8f89bd);
        gui.centeredText(font,title.copy().append(" · ").append(Component.translatable(KEY+"side")),mid,y+7,0xffa4fff2);
        gui.fill(x+8+19*choice,y+40,x+26+19*choice,y+42,0xff7fffed);
        var status=menu.data[2]!=0 ? Component.translatable(KEY+"locked") :
                Component.translatable(KEY+"range",width(t),width(paid));
        gui.centeredText(font,status,mid,y+45,0xffa4fff2);
        for(var slot:menu.slots){
            int a=x+slot.x-1,b=y+slot.y-1;
            gui.fill(a,b,a+18,b+18,0xff0c1021);
            gui.outline(a,b,18,18,slot.index<CAPACITY?0xff609d9f:0xff484c69);
        }
    }
    @Override protected void extractLabels(GuiGraphicsExtractor gui,int mx,int my){}
}
