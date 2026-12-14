package hu.kovtamas.echoesofthevoid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

final class Gravitite extends Block {
    static final IntegerProperty PART = IntegerProperty.create("part",0,3);
    private static final MapCodec<Gravitite> CODEC = simpleCodec(Gravitite::new);
    private static final VoxelShape[] SHAPES = {box(4,1,4,12,16,12),box(3,0,3,13,16,13),
            box(2,0,2,14,16,14),box(1,0,1,15,16,15)};
    Gravitite(Properties properties) { super(properties); }
    @Override protected MapCodec<Gravitite> codec() { return CODEC; }

    static BlockState segment(int below) {
        return GardenContent.CRYSTAL.defaultBlockState().setValue(PART,Math.min(3,below));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) {
        builder.add(PART);
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPES[state.getValue(PART)];
    }

    @Override protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        var above=level.getBlockState(pos.above());
        return above.is(this) || above.is(GardenContent.SEED_OPAL);
    }

    @Override protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
            BlockPos pos, Direction dir, BlockPos neighbor, BlockState other, RandomSource random) {
        if (dir==Direction.UP && !canSurvive(state,level,pos)) return Blocks.AIR.defaultBlockState();
        if (dir==Direction.DOWN) return segment(other.is(this)?other.getValue(PART)+1:0);
        return state;
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                         Player player, BlockHitResult hit) {
        if (state.getValue(PART)!=0 || !player.mayBuild()) return InteractionResult.PASS;
        if (level instanceof ServerLevel server && server.removeBlock(pos,false)) {
            var shard=new ItemStack(GardenContent.SHARD);
            if (!player.addItem(shard)) player.drop(shard,false);
            server.playSound(null,pos,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,.75f,.84f);
        }
        return InteractionResult.SUCCESS;
    }
}
