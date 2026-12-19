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
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.AABB;
import static hu.kovtamas.echoesofthevoid.GardenContent.*;

final class EbbCore extends BaseEntityBlock {
    private static final MapCodec<EbbCore> CODEC=simpleCodec(EbbCore::new);
    // Keep old block states readable. Only tiers 0..4 may generate a field.
    static final IntegerProperty FIELD=IntegerProperty.create("field",0,8);
    // Keep all nine inventory slots so existing stored shards survive the upgrade.
    static final int CAPACITY=9;

    private static final ThreadLocal<Map<Level,FieldIndex<AABB>>> ACTIVE=ThreadLocal.withInitial(WeakHashMap::new);
    static Collection<AABB> fields(Level level) {
        var fields=ACTIVE.get().get(level);
        return fields==null ? List.of() : fields.all();
    }

    static boolean contains(Player player) {
        var fields=ACTIVE.get().get(player.level());
        if(fields==null) return false;
        var point=player.position();
        for(var box:fields.at(point)) if(box.contains(point)) return true;
        return false;
    }

    private static void removeField(Level level,BlockPos pos) {
        var fields=ACTIVE.get().get(level);
        if(fields!=null) fields.remove(pos);
    }

    private static final VoxelShape SHAPE = Shapes.or(box(2,0,2,14,4,14),
            box(1,4,1,15,12,15),box(3,12,3,13,15,13));

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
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
        final int[] data=new int[3]; // selected tier, purchased maximum, redstone lock
        private int indexed=-1;
        Reservoir(BlockPos pos,BlockState state){ super(RESERVOIR,pos,state); }
        @Override protected Component getDefaultName(){ return EBB.getName(); }
        @Override protected NonNullList<ItemStack> getItems(){ return items; }
        @Override protected void setItems(NonNullList<ItemStack> items){ this.items=items; }
        @Override public int getContainerSize(){ return CAPACITY; }
        @Override public boolean canPlaceItem(int slot,ItemStack stack){ return stack.is(SHARD); }
        @Override protected AbstractContainerMenu createMenu(int id,Inventory inv){
            updateLock();
            return new EbbMenu(id,inv,this,data);
        }
        void updateLock(){
            data[2]=level!=null && level.hasNeighborSignal(worldPosition) ? 1 : 0;
        }
        @Override protected void saveAdditional(ValueOutput out){
            super.saveAdditional(out);
            ContainerHelper.saveAllItems(out,items);
            out.putInt("Range",data[0]);
            out.putInt("Purchased",data[1]);
        }
        @Override protected void loadAdditional(ValueInput in){
            super.loadAdditional(in);
            items=NonNullList.withSize(CAPACITY,ItemStack.EMPTY);
            ContainerHelper.loadAllItems(in,items);
            data[1]=AnchorRules.limit(in.getIntOr("Purchased",0));
            data[0]=Math.clamp(in.getIntOr("Range",0),0,data[1]);
        }
        @Override public void setRemoved(){
            if(level!=null && indexed>0) removeField(level,worldPosition);
            indexed=-1;
            super.setRemoved();
        }
        static void tick(Level level,BlockPos pos,BlockState state,Reservoir tank){
            int tier=state.getValue(FIELD);
            if(!level.isClientSide()){
                // A disabled anchor only needs the lock indicator while its menu is open.
                if(tank.data[0]!=0) tank.updateLock();
                int next=tank.data[2]==0 ? tank.data[0] : 0;
                if(next!=tier) level.setBlock(pos,state.setValue(FIELD,next),UPDATE_ALL);
                tier=next;
            }
            if(tier==tank.indexed) return;
            if(tier==0) removeField(level,pos);
            else {
                var map=ACTIVE.get().computeIfAbsent(level,k->new FieldIndex<>(box->(int)box.getXsize()/2));
                int r=AnchorRules.width(tier)/2;
                map.put(pos,new AABB(pos.getX()-r,pos.getY()-r,pos.getZ()-r,
                        pos.getX()+r,pos.getY()+r,pos.getZ()+r));
            }
            tank.indexed=tier;
        }
    }
}
