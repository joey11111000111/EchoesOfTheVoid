package hu.kovtamas.echoesofthevoid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

final class GardenPlant extends Block {
    static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final MapCodec<GardenPlant> CODEC = simpleCodec(GardenPlant::new);
    private static final VoxelShape REED = box(2, 0, 2, 14, 14, 14);
    private static final VoxelShape VEIL = box(3, 0, 3, 13, 16, 13);

    GardenPlant(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<GardenPlant> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return this == GardenContent.VEIL || this == GardenContent.KELP ? VEIL : REED;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (this == GardenContent.KELP) {
            for (var side : Direction.Plane.HORIZONTAL) {
                var anchor=pos.relative(side);
                if (level.getBlockState(anchor).isFaceSturdy(level,anchor,side.getOpposite())) return true;
            }
        }
        if (this == GardenContent.VEIL || this == GardenContent.KELP) {
            var support = level.getBlockState(pos.above());
            return support.is(this) || support.isFaceSturdy(level, pos.above(), Direction.DOWN);
        }
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction side, BlockPos neighbor, BlockState other, RandomSource random) {
        return canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier effects, boolean moving) {
        if (level instanceof ServerLevel server && entity instanceof Player player
                && !player.isSpectator() && !state.getValue(LIT)) {
            server.setBlock(pos, state.setValue(LIT, true), UPDATE_CLIENTS);
            if (this==GardenContent.BELL) {
                // Neighbouring patches share a pitch, so walking through a hollow plays a phrase.
                int voice = Math.floorMod(Math.floorDiv(pos.getX(),6)+Math.floorDiv(pos.getZ(),9),5);
                float pitch = switch(voice) {
                    case 0 -> .67f;
                    case 1 -> .80f;
                    case 2 -> .89f;
                    case 3 -> 1f;
                    default -> 1.19f;
                };
                server.playSound(null,pos,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,.24f,pitch);
            }
            server.scheduleTick(pos, this, this==GardenContent.BELL ? 110 : 48);
            server.sendParticles(ParticleTypes.GLOW, pos.getX()+0.5, pos.getY()+0.6, pos.getZ()+0.5,
                    5, 0.26, 0.3, 0.26, 0.02);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos, state.setValue(LIT, false), UPDATE_CLIENTS);
    }
}
