package hu.kovtamas.echoesofthevoid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.*;

final class ReefBar extends Block {
    private static final MapCodec<ReefBar> CODEC = simpleCodec(ReefBar::new);
    private static final VoxelShape ROD = box(5,0,5,11,16,11);

    ReefBar(Properties properties) { super(properties); }
    @Override protected MapCodec<ReefBar> codec() { return CODEC; }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return ROD;
    }
}
