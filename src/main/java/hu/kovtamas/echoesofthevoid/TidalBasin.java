package hu.kovtamas.echoesofthevoid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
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
import static hu.kovtamas.echoesofthevoid.GardenContent.*;

/** Four offering bits survive defeat and unloading. The fifth state bit is the unclaimed victory. */
final class TidalBasin extends Block {
    static final int READY=15, WON=16;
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

    static void use(ServerLevel end,BlockPos pos,Player p,ItemStack stack) {
        var state=end.getBlockState(pos);
        int n=state.getValue(OFFERINGS);
        if (n==WON) {
            if(p.getInventory().getFreeSlot()<0 || !p.addItem(new ItemStack(CORE))) {
                p.sendOverlayMessage(Component.translatable("echoes.basin.full"));
                return;
            }
            n=0;
        } else if(n==READY) {
            if(end.getDifficulty()==Difficulty.PEACEFUL)
                p.sendOverlayMessage(Component.translatable("echoes.basin.peaceful"));
            else if(Widow.summon(end,pos)) end.playSound(null,pos,CHIME,SoundSource.HOSTILE,1,.5f);
            return;
        } else {
            Item[] gifts={ANTLER,SHELL,SHARD,Items.ENDER_PEARL};
            int before=n;
            for(int i=0;i<4;i++) if(stack.is(gifts[i])) n|=1<<i;
            if(n!=before) stack.consume(1,p);
            if(n==READY) p.sendOverlayMessage(Component.translatable("echoes.basin.ready"));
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
