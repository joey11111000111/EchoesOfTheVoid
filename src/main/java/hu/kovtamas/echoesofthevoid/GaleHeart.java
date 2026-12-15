package hu.kovtamas.echoesofthevoid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

final class GaleHeart extends BaseEntityBlock {
    private static final MapCodec<GaleHeart> CODEC = simpleCodec(GaleHeart::new);
    static final IntegerProperty TIER = IntegerProperty.create("tier", 0, 3);
    static final IntegerProperty POWER = BlockStateProperties.POWER;
    static final net.minecraft.world.level.block.state.properties.BooleanProperty ANCHORED =
            net.minecraft.world.level.block.state.properties.BooleanProperty.create("anchored");

    GaleHeart(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(TIER, 0).setValue(POWER, 0).setValue(ANCHORED,false));
    }

    @Override
    protected MapCodec<GaleHeart> codec() { return CODEC; }

    @Override
    protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TIER, POWER, ANCHORED);
    }

    @Override protected net.minecraft.world.InteractionResult useItemOn(net.minecraft.world.item.ItemStack stack,
            BlockState state, Level level, BlockPos pos, net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
        boolean installed=state.getValue(ANCHORED);
        if(!player.mayBuild() || (installed ? !stack.isEmpty() : !stack.is(GardenContent.CORE)))
            return super.useItemOn(stack,state,level,pos,player,hand,hit);
        if(!level.isClientSide()) {
            if(installed && !player.addItem(new net.minecraft.world.item.ItemStack(GardenContent.CORE)))
                return net.minecraft.world.InteractionResult.FAIL;
            if(!installed) stack.consume(1,player);
            level.setBlock(pos,state.setValue(ANCHORED,!installed),UPDATE_ALL);
            level.playSound(null,pos,GardenContent.CHIME,net.minecraft.sounds.SoundSource.BLOCKS,1,installed?.75f:1.5f);
        }
        return net.minecraft.world.InteractionResult.SUCCESS;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Core(pos, state); }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, GardenContent.SPIRE, Core::tick);
    }

    static final class Core extends BlockEntity {
        private boolean initialized;
        private BlockState last;
        private long activated;

        Core(BlockPos pos, BlockState state) { super(GardenContent.SPIRE, pos, state); }

        @Override
        public void setRemoved() {
            if (level != null) WindSpire.remove(level, worldPosition);
            super.setRemoved();
        }

        // All four sides except their corners. A larger complete ring wins.
        private static int tier(Level level, BlockPos center) {
            rings: for (int r = 4; r >= 2; r--) {
                for (int i = 1-r; i < r; i++) {
                    if (!stone(level, center.offset(i, 0, r)) || !stone(level, center.offset(i, 0, -r))
                            || !stone(level, center.offset(r, 0, i)) || !stone(level, center.offset(-r, 0, i))) {
                        continue rings;
                    }
                }
                return r - 1;
            }
            return 0;
        }

        private static boolean stone(Level level, BlockPos pos) {
            return level.isLoaded(pos) && level.getBlockState(pos).is(GardenContent.AETHERSTONE);
        }

        static void tick(Level level, BlockPos pos, BlockState state, Core core) {
            long time = level.getGameTime();
            if (core.initialized && state == core.last && (time + pos.asLong()) % 4 != 0) return;
            if (!level.isClientSide()) {
                int power = 15 - level.getBestNeighborSignal(pos);
                int tier = power > 0 ? tier(level, pos) : 0;
                var next = state.setValue(TIER, tier).setValue(POWER, tier == 0 ? 0 : power);
                if (state != next) {
                    level.setBlock(pos, next, UPDATE_CLIENTS);
                    state = next;
                }
            }
            int tier = state.getValue(TIER);
            if (tier == 0) WindSpire.remove(level, pos);
            else {
                if (!core.initialized || core.last.getValue(TIER) != tier) core.activated = time;
                WindSpire.update(level, pos, tier, state.getValue(POWER), core.activated);
            }
            core.initialized = true;
            core.last = state;
        }
    }
}
