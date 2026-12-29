package hu.kovtamas.echoesofthevoid;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import static hu.kovtamas.echoesofthevoid.AnchorRules.*;
import static hu.kovtamas.echoesofthevoid.GardenContent.*;

final class EbbMenu extends AbstractContainerMenu {
    static final MenuType<EbbMenu> TYPE=new MenuType<>((id,inv)->
            new EbbMenu(id,inv,new SimpleContainer(1),new int[DATA_SIZE]),FeatureFlags.VANILLA_SET);
    static void register(){ Registry.register(BuiltInRegistries.MENU,id("ebb_core"),TYPE); }
    final Container tank;
    final int[] data;

    EbbMenu(int id,Inventory inv,Container tank,int[] data){
        super(TYPE,id);
        this.tank=tank;
        this.data=data;
        addSlot(new Slot(tank,0,16,101){
            @Override public boolean mayPlace(ItemStack stack){ return stack.is(SHARD); }
        });
        addStandardInventorySlots(inv,25,137);
        for(int i=0;i<data.length;i++) addDataSlot(DataSlot.shared(data,i));
    }
    @Override public void broadcastChanges(){
        if(data[HORIZONTAL]==0 && tank instanceof EbbCore.Reservoir anchor && !anchor.isRemoved()) anchor.updateLock();
        super.broadcastChanges();
    }
    @Override public boolean stillValid(Player player){ return player.mayBuild() && tank.stillValid(player); }
    @Override public boolean clickMenuButton(Player player,int id){
        if(id<0 || id>MAX_TIER*MAX_TIER || player.containerMenu!=this || !stillValid(player)) return false;
        int xz=horizontal(id), y=vertical(id);
        int cost=price(xz,y,data);
        if(cost>0){
            var stack=tank.getItem(0);
            if(!stack.is(SHARD) || stack.getCount()<cost) return false;
            tank.removeItem(0,cost);
            data[PAID_HORIZONTAL]=Math.max(xz,data[PAID_HORIZONTAL]);
            data[PAID_VERTICAL]=Math.max(y,data[PAID_VERTICAL]);
        }
        data[HORIZONTAL]=xz;
        data[VERTICAL]=y;
        tank.setChanged();
        return true;
    }
    @Override public ItemStack quickMoveStack(Player player,int i){
        var slot=getSlot(i);
        var stack=slot.getItem();
        var original=stack.copy();
        if(i==0 ? !moveItemStackTo(stack,1,slots.size(),true)
                : !stack.is(SHARD) || !moveItemStackTo(stack,0,1,false)) return ItemStack.EMPTY;
        if(stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player,stack);
        return original;
    }
}
