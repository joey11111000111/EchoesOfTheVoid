package hu.kovtamas.echoesofthevoid;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class MendingScreen extends AbstractContainerScreen<MendingMenu> {
    private static final String KEY="echoes_of_the_void.mend.";
    private final ItemStack shard=new ItemStack(GardenContent.SHARD);
    private final ItemStack repaired;

    public static void register() { MenuScreens.register(MendingMenu.TYPE,MendingScreen::new); }

    private MendingScreen(MendingMenu menu, Inventory inv, Component title) {
        super(menu,inv,title,210,127);
        repaired=menu.quote.wings().isEmpty() ? new ItemStack(Items.ELYTRA) : menu.quote.wings().copy();
        repaired.setDamageValue(0);
    }

    @Override protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.translatable(KEY+"repair"), button -> {
            button.active=false;
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);
        }).bounds(leftPos+12,topPos+96,117,20).build()).active=menu.quote.ready();
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), button -> onClose())
                .bounds(leftPos+132,topPos+96,66,20).build());
    }

    @Override public void extractBackground(GuiGraphicsExtractor gui,int mx,int my,float partial) {
        super.extractBackground(gui,mx,my,partial);
        int x=leftPos,y=topPos,mid=x+imageWidth/2;
        gui.fill(x,y,x+imageWidth,y+imageHeight,0xff181830);
        gui.outline(x,y,imageWidth,imageHeight,0xff8f89bd);
        gui.fill(x+3,y+3,x+imageWidth-3,y+23,0xff30365a);
        gui.centeredText(font,title,mid,y+9,0xffbefaf0);
        var wings=menu.quote.wings();
        slot(gui,x+38,y+34,wings,mx,my);
        slot(gui,x+78,y+34,shard,mx,my);
        slot(gui,x+148,y+34,repaired,mx,my);
        gui.centeredText(font,"+",x+66,y+39,0xffc8c0eb);
        gui.centeredText(font,"→",x+121,y+39,0xff95f1e7);
        String status=wings.isEmpty()?"missing":!wings.isDamaged()?"whole":!menu.quote.affordable()?"cost":"price";
        gui.centeredText(font,Component.translatable(KEY+status),mid,y+62,menu.quote.ready()?0xffb7f6ec:0xffffcf9e);
        if(wings.isDamaged()) {
            int max=wings.getMaxDamage();
            gui.centeredText(font,(max-wings.getDamageValue())+" / "+max+"   →   "+max+" / "+max,mid,y+78,0xffd0c8e9);
        }
    }

    private void slot(GuiGraphicsExtractor gui,int x,int y,ItemStack stack,int mx,int my) {
        gui.fill(x-4,y-4,x+20,y+20,0xff0c1021);
        gui.outline(x-4,y-4,24,24,0xff595e84);
        if(stack.isEmpty()) return;
        gui.item(stack,x,y);
        gui.itemDecorations(font,stack,x,y);
        if(mx>=x-4 && my>=y-4 && mx<x+20 && my<y+20) gui.setTooltipForNextFrame(font,stack,mx,my);
    }

    @Override protected void extractLabels(GuiGraphicsExtractor gui,int mx,int my) {}
}
