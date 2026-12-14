package hu.kovtamas.echoesofthevoid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;

final class HarbourLight extends Block {
    private static final MapCodec<HarbourLight> CODEC = simpleCodec(HarbourLight::new);
    HarbourLight(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlockStateProperties.LIT,false));
    }
    @Override protected MapCodec<HarbourLight> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) {
        builder.add(BlockStateProperties.LIT);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                         Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && !state.getValue(BlockStateProperties.LIT)) {
            server.setBlock(pos,state.setValue(BlockStateProperties.LIT,true),UPDATE_CLIENTS);
            server.playSound(null,pos,GardenContent.CHIME,SoundSource.BLOCKS,.74f,1);
            server.scheduleTick(pos,this,140);
        }
        return InteractionResult.SUCCESS;
    }

    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos,state.setValue(BlockStateProperties.LIT,false),UPDATE_CLIENTS);
    }
}
