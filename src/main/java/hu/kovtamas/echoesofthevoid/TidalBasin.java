package hu.kovtamas.echoesofthevoid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import static hu.kovtamas.echoesofthevoid.GardenContent.*;

/** WON is a durable promise to place one anchor, even if the unsaved boss unloads. */
final class TidalBasin extends Block {
    static final int READY=15, WON=16;
    static final int ARRIVAL=150;
    static final IntegerProperty OFFERINGS=IntegerProperty.create("offerings",0,WON);
    private static final MapCodec<TidalBasin> CODEC=simpleCodec(TidalBasin::new);
    TidalBasin(Properties p) { super(p); }
    @Override protected MapCodec<TidalBasin> codec(){ return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
        b.add(OFFERINGS);
    }

    @Override protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if(hand==InteractionHand.MAIN_HAND && level instanceof ServerLevel end && player.mayBuild()
                && end.dimension()==Level.END && end.getBiome(pos).is(PeakFeature.KEY)) {
            use(end,pos,player,stack);
        }
        return InteractionResult.SUCCESS;
    }

    static boolean victory(ServerLevel end,BlockPos pos,int delay) {
        var state=end.getBlockState(pos);
        if(!state.is(BASIN) || state.getValue(OFFERINGS)!=READY) return false;
        if(!end.setBlockAndUpdate(pos,state.setValue(OFFERINGS,WON))) return false;
        end.scheduleTick(pos,BASIN,delay);
        return true;
    }

    @Override protected void tick(BlockState state,ServerLevel end,BlockPos pos,RandomSource random) {
        if(state.getValue(OFFERINGS)!=WON) return;
        var above=pos.above();
        var anchor=EBB.defaultBlockState();
        if(!end.isEmptyBlock(above) || !end.isUnobstructed(anchor,above,CollisionContext.empty())
                || !end.setBlockAndUpdate(above,anchor)) {
            end.scheduleTick(pos,this,20);
            return;
        }
        end.setBlockAndUpdate(pos,state.setValue(OFFERINGS,0));
        end.playSound(null,above,CHIME,SoundSource.BLOCKS,2,1.2f);
        for(var p:end.players()) if(p.position().closerThan(above.getCenter(),60))
            p.sendOverlayMessage(Component.translatable("echoes.basin.won"));
    }

    // Check only on interaction. An inactive or redstone-disabled anchor still occupies the dais.
    private static boolean anchorOnDais(ServerLevel end,BlockPos pos) {
        var above=new BlockPos.MutableBlockPos();
        for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++)
            if(CagePlan.onDais(x,z) && end.getBlockState(above.setWithOffset(pos,x,1,z)).is(EBB)) return true;
        return false;
    }

    static void use(ServerLevel end,BlockPos pos,Player p,ItemStack stack) {
        var state=end.getBlockState(pos);
        int n=state.getValue(OFFERINGS);
        if (n==WON) {
            // Legacy wins have no pending tick. Never shorten an ongoing transformation.
            if(!end.getBlockTicks().hasScheduledTick(pos,BASIN)) end.scheduleTick(pos,BASIN,1);
            if(!end.isEmptyBlock(pos.above())) p.sendOverlayMessage(Component.translatable("echoes.basin.blocked"));
            return;
        } else if(n==READY) {
            if(anchorOnDais(end,pos))
                p.sendOverlayMessage(Component.translatable("echoes.basin.anchor"));
            else if(!end.isEmptyBlock(pos.above()))
                p.sendOverlayMessage(Component.translatable("echoes.basin.blocked"));
            else if(end.getDifficulty()==Difficulty.PEACEFUL)
                p.sendOverlayMessage(Component.translatable("echoes.basin.peaceful"));
            else if(!p.isCreative() && Widow.summon(end,pos)) end.playSound(null,pos,CHIME,SoundSource.HOSTILE,1,.5f);
            return;
        } else {
            Item[] gifts={ANTLER,SHELL,SHARD,Items.ENDER_PEARL};
            int before=n;
            for(int i=0;i<4;i++) if(stack.is(gifts[i])) n|=1<<i;
            if(n!=before) stack.consume(1,p);
            if(n==READY) p.sendOverlayMessage(Component.translatable(
                    anchorOnDais(end,pos) ? "echoes.basin.anchor" : "echoes.basin.ready"));
            else for(int i=0;i<4;i++) if((n&1<<i)==0) {
                p.sendOverlayMessage(Component.translatable("echoes.basin.next",new ItemStack(gifts[i]).getHoverName()));
                break;
            }
            if(n==before) return;
        }
        end.setBlock(pos,state.setValue(OFFERINGS,n),UPDATE_ALL);
        end.playSound(null,pos,CHIME,SoundSource.BLOCKS,1,.8f+.17f*Integer.bitCount(n));
    }
}
