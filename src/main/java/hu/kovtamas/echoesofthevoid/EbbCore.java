package hu.kovtamas.echoesofthevoid;

import com.mojang.serialization.MapCodec;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import static hu.kovtamas.echoesofthevoid.GardenContent.*;

final class EbbCore extends BaseEntityBlock {
    private static final MapCodec<EbbCore> CODEC=simpleCodec(EbbCore::new);
    static final IntegerProperty FIELD=IntegerProperty.create("field",0,3);
    static final int CAPACITY=9, CHARGE=2400;
    static int cost(int tier) { return tier==0 ? 0 : 1<<(tier-1); }
    static int radius(int tier) { return 8*cost(tier); }

    // Only the effective radius travels in block updates. Fuel stays on the server.
    private static final ThreadLocal<Map<Level,Map<BlockPos,Integer>>> ACTIVE=ThreadLocal.withInitial(WeakHashMap::new);
    static Map<BlockPos,Integer> fields(Level level) {
        return ACTIVE.get().getOrDefault(level,Map.of());
    }

    EbbCore(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(FIELD,0)); }
    @Override protected MapCodec<EbbCore> codec(){ return CODEC; }
    @Override protected RenderShape getRenderShape(BlockState state){ return RenderShape.MODEL; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){ b.add(FIELD); }
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){ return new Reservoir(pos,state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return createTickerHelper(type,RESERVOIR,Reservoir::tick);
    }
    @Override protected InteractionResult useItemOn(ItemStack stack,BlockState state,Level level,BlockPos pos,
            Player player,InteractionHand hand,BlockHitResult hit){
        if(!level.isClientSide() && player.mayBuild() && level.getBlockEntity(pos) instanceof Reservoir tank)
            player.openMenu(tank);
        return InteractionResult.SUCCESS;
    }

    static final class Reservoir extends BaseContainerBlockEntity {
        private NonNullList<ItemStack> items=NonNullList.withSize(CAPACITY,ItemStack.EMPTY);
        final int[] data=new int[2]; // requested tier, unspent charge
        private int indexed=-1;
        Reservoir(BlockPos pos,BlockState state){ super(RESERVOIR,pos,state); }
        @Override protected Component getDefaultName(){ return EBB.getName(); }
        @Override protected NonNullList<ItemStack> getItems(){ return items; }
        @Override protected void setItems(NonNullList<ItemStack> items){ this.items=items; }
        @Override public int getContainerSize(){ return CAPACITY; }
        @Override public boolean canPlaceItem(int slot,ItemStack stack){ return stack.is(SHARD); }
        @Override protected AbstractContainerMenu createMenu(int id,Inventory inv){ return new EbbMenu(id,inv,this,data); }
        @Override protected void saveAdditional(ValueOutput out){
            super.saveAdditional(out);
            ContainerHelper.saveAllItems(out,items);
            out.putInt("Range",data[0]);
            out.putInt("Charge",data[1]);
        }
        @Override protected void loadAdditional(ValueInput in){
            super.loadAdditional(in);
            items=NonNullList.withSize(CAPACITY,ItemStack.EMPTY);
            ContainerHelper.loadAllItems(in,items);
            data[0]=Math.clamp(in.getIntOr("Range",0),0,3);
            data[1]=Math.clamp(in.getIntOr("Charge",0),0,CHARGE);
        }
        @Override public void setRemoved(){
            if(level!=null && indexed>0) fields(level).remove(worldPosition);
            indexed=-1;
            super.setRemoved();
        }
        private int spend(){
            int tier=data[0], price=cost(tier);
            if(tier==0) return 0;
            if(data[1]<price){
                for(var stack:items) if(stack.is(SHARD)){
                    stack.shrink(1);
                    data[1]+=CHARGE;
                    setChanged();
                    break;
                }
                if(data[1]<price) return 0;
            }
            data[1]-=price;
            level.getChunkAt(worldPosition).markUnsaved();
            return tier;
        }
        static void tick(Level level,BlockPos pos,BlockState state,Reservoir tank){
            int tier=state.getValue(FIELD);
            if(!level.isClientSide()){
                int next=tank.spend();
                if(next!=tier) level.setBlock(pos,state.setValue(FIELD,next),UPDATE_ALL);
                tier=next;
            }
            if(tier==tank.indexed) return;
            var map=ACTIVE.get().computeIfAbsent(level,k->new HashMap<>());
            if(tier==0) map.remove(pos);
            else map.put(pos.immutable(),radius(tier));
            tank.indexed=tier;
        }
    }
}
