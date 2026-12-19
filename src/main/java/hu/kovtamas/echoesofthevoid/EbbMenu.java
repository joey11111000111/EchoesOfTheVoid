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
import static hu.kovtamas.echoesofthevoid.EbbCore.CAPACITY;
import static hu.kovtamas.echoesofthevoid.GardenContent.*;

final class EbbMenu extends AbstractContainerMenu {
    static final MenuType<EbbMenu> TYPE=new MenuType<>((id,inv)->
            new EbbMenu(id,inv,new SimpleContainer(CAPACITY),new int[3]),FeatureFlags.VANILLA_SET);
    static void register(){ Registry.register(BuiltInRegistries.MENU,id("ebb_core"),TYPE); }
    final Container tank;
    final int[] data;

    EbbMenu(int id,Inventory inv,Container tank,int[] data){
        super(TYPE,id);
        this.tank=tank;
        this.data=data;
        for(int i=0;i<CAPACITY;i++) addSlot(new Slot(tank,i,12+18*i,84){
            @Override public boolean mayPlace(ItemStack stack){ return stack.is(SHARD); }
        });
        addStandardInventorySlots(inv,12,120);
        for(int i=0;i<data.length;i++) addDataSlot(DataSlot.shared(data,i));
    }
    @Override public void broadcastChanges(){
        if(data[0]==0 && tank instanceof EbbCore.Reservoir anchor && !anchor.isRemoved()) anchor.updateLock();
        super.broadcastChanges();
    }
    @Override public boolean stillValid(Player player){ return player.mayBuild() && tank.stillValid(player); }
    @Override public boolean clickMenuButton(Player player,int tier){
        if(tier<0 || tier>AnchorRules.MAX_TIER || player.containerMenu!=this || !stillValid(player)) return false;
        int price=AnchorRules.price(tier,data[1]);
        if(price>0){
            if(tank.countItem(SHARD)<price) return false;
            for(int i=0;i<CAPACITY && price>0;i++)
                if(tank.getItem(i).is(SHARD)) price-=tank.removeItem(i,price).getCount();
            data[1]=tier;
        }
        data[0]=tier;
        tank.setChanged();
        return true;
    }
    @Override public ItemStack quickMoveStack(Player player,int i){
        var slot=getSlot(i);
        var stack=slot.getItem();
        var original=stack.copy();
        if(i<CAPACITY ? !moveItemStackTo(stack,CAPACITY,slots.size(),true)
                : !stack.is(SHARD) || !moveItemStackTo(stack,0,CAPACITY,false)) return ItemStack.EMPTY;
        if(stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player,stack);
        return original;
    }
}
