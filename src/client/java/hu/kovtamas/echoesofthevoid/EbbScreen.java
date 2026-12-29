package hu.kovtamas.echoesofthevoid;

import java.util.Arrays;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import static hu.kovtamas.echoesofthevoid.AnchorRules.*;

public final class EbbScreen extends AbstractContainerScreen<EbbMenu> {
    private static final String KEY="echoes.ebb.";
    private static final int FIRST=73, STEP=32, BUTTON_WIDTH=29;
    private static final int TOP=44, BOTTOM=69, MINT=0xff95f1e7;
    private final ItemStack shard=new ItemStack(GardenContent.SHARD);
    private final Component horizontalLabel=Component.translatable(KEY+"horizontal");
    private final Component verticalLabel=Component.translatable(KEY+"vertical");
    private int selectedXz, selectedY;
    private Button apply, off;
    private int displayedCost;
    private int[] displayedData;
    private Component status;

    public static void register(){ MenuScreens.register(EbbMenu.TYPE,EbbScreen::new); }
    private EbbScreen(EbbMenu menu,Inventory inv,Component title){ super(menu,inv,title,210,222); }

    @Override protected void init(){
        super.init();
        displayedCost=-1;
        for(int i=1;i<=MAX_TIER;i++){
            int tier=i;
            var text=Component.literal(Integer.toString(width(tier)));
            int x=leftPos+FIRST+(tier-1)*STEP;
            addRenderableWidget(Button.builder(text,b->selectedXz=tier)
                    .bounds(x,topPos+TOP,BUTTON_WIDTH,18).tooltip(Tooltip.create(Component.translatable(KEY+"xz"))).build());
            addRenderableWidget(Button.builder(text,b->selectedY=tier)
                    .bounds(x,topPos+BOTTOM,BUTTON_WIDTH,18).tooltip(Tooltip.create(Component.translatable(KEY+"y"))).build());
        }
        apply=addRenderableWidget(Button.builder(Component.empty(),b->{
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,choice(xzTier(),yTier()));
        }).bounds(leftPos+43,topPos+99,114,20).build());
        off=addRenderableWidget(Button.builder(Component.translatable(KEY+"off"),b->{
            selectedXz=xzTier();
            selectedY=yTier();
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);
        }).bounds(leftPos+161,topPos+99,37,20).build());
    }

    private int xzTier(){ return selectedXz!=0 ? selectedXz : initial(HORIZONTAL,PAID_HORIZONTAL); }
    private int yTier(){ return selectedY!=0 ? selectedY : initial(VERTICAL,PAID_VERTICAL); }
    private int initial(int axis,int paid){
        return menu.data[axis]!=0 ? menu.data[axis] : Math.max(1,menu.data[paid]);
    }

    private void row(GuiGraphicsExtractor gui,Component label,int top,int tier){
        gui.text(font,label,leftPos+12,topPos+top+5,0xffd0c8e9);
        int x=leftPos+FIRST+(tier-1)*STEP;
        gui.fill(x,topPos+top+19,x+BUTTON_WIDTH,topPos+top+21,MINT);
    }

    private String size(int horizontal,int vertical){
        return width(horizontal)+" × "+width(vertical);
    }

    private Component status(int[] data){
        if(!Arrays.equals(displayedData,data)){
            displayedData=data.clone();
            var text=data[LOCKED]!=0 ? Component.translatable(KEY+"locked") : data[HORIZONTAL]!=0
                    ? Component.translatable(KEY+"active",size(data[HORIZONTAL],data[VERTICAL]))
                    : Component.translatable(KEY+"inactive");
            if(data[PAID_HORIZONTAL]>0) text.append("  ·  ").append(Component.translatable(KEY+"unlocked",
                    size(data[PAID_HORIZONTAL],data[PAID_VERTICAL])));
            status=text;
        }
        return status;
    }

    @Override public void extractBackground(GuiGraphicsExtractor gui,int mx,int my,float partial){
        super.extractBackground(gui,mx,my,partial);
        int x=leftPos,y=topPos,mid=x+imageWidth/2;
        var data=menu.data;
        int xz=xzTier(), height=yTier(), cost=price(xz,height,data);
        off.active=data[HORIZONTAL]!=0;
        apply.active=(xz!=data[HORIZONTAL] || height!=data[VERTICAL]) && menu.tank.getItem(0).getCount()>=cost;
        if(cost!=displayedCost){
            apply.setMessage(cost>0 ? Component.translatable(KEY+"buy",cost) : Component.translatable(KEY+"apply"));
            displayedCost=cost;
        }

        gui.fill(x,y,x+imageWidth,y+imageHeight,0xff181830);
        gui.outline(x,y,imageWidth,imageHeight,0xff8f89bd);
        gui.fill(x+3,y+3,x+imageWidth-3,y+23,0xff30365a);
        gui.centeredText(font,title,mid,y+9,0xffbefaf0);

        gui.centeredText(font,status(data),mid,y+29,data[LOCKED]!=0 ? 0xffffcf9e : MINT);
        row(gui,horizontalLabel,TOP,xz);
        row(gui,verticalLabel,BOTTOM,height);
        gui.fill(x+12,y+128,x+imageWidth-12,y+129,0xff484c69);
        for(var slot:menu.slots){
            boolean input=slot.index==0;
            int edge=input ? 4 : 1, side=16+2*edge;
            int a=x+slot.x-edge,b=y+slot.y-edge;
            gui.fill(a,b,a+side,b+side,0xff0c1021);
            gui.outline(a,b,side,side,input ? 0xff609d9f : 0xff484c69);
            if(input && !slot.hasItem()){
                gui.fakeItem(shard,a+edge,b+edge);
                gui.fill(a+1,b+1,a+side-1,b+side-1,0xaa0c1021);
                if(mx>=a && my>=b && mx<a+side && my<b+side)
                    gui.setTooltipForNextFrame(font,shard,mx,my);
            }
        }
    }
    @Override protected void extractLabels(GuiGraphicsExtractor gui,int mx,int my){}
}
