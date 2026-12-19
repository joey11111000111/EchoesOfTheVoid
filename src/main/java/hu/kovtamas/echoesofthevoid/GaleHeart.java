package hu.kovtamas.echoesofthevoid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;

final class GaleHeart extends BaseEntityBlock {
    private static final MapCodec<GaleHeart> CODEC = simpleCodec(GaleHeart::new);
    static final IntegerProperty TIER = IntegerProperty.create("tier", 0, 3);
    static final IntegerProperty POWER = BlockStateProperties.POWER;
    static final BooleanProperty ANCHORED = BooleanProperty.create("anchored");
    static final BooleanProperty MOUNTED = BooleanProperty.create("mounted");

    GaleHeart(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(TIER, 0).setValue(POWER, 0)
                .setValue(ANCHORED, false).setValue(MOUNTED, false));
    }

    @Override
    protected MapCodec<GaleHeart> codec() { return CODEC; }

    @Override
    protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TIER, POWER, ANCHORED, MOUNTED);
    }

    @Override protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level,
            BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.mayBuild() && stack.is(GardenContent.GALE_CRYSTAL)) {
            if (state.getValue(MOUNTED)) return InteractionResult.SUCCESS;
            if (!level.isClientSide()) {
                if (!level.setBlock(pos, state.setValue(MOUNTED, true), UPDATE_ALL)) return InteractionResult.FAIL;
                stack.consume(1, player);
                level.playSound(null, pos, GardenContent.CHIME, SoundSource.BLOCKS, 1, 1.15f);
            }
            return InteractionResult.SUCCESS;
        }
        if (hand == InteractionHand.MAIN_HAND && stack.isEmpty()) return recover(state, level, pos, player);
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        return recover(state, level, pos, player);
    }

    private static InteractionResult recover(BlockState state, Level level, BlockPos pos, Player player) {
        if (!player.mayBuild()) return InteractionResult.PASS;
        // Previously mounted Ebb Cores are still recoverable.
        boolean oldReward = state.getValue(ANCHORED);
        if (!oldReward && !state.getValue(MOUNTED)) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            var item = oldReward ? GardenContent.CORE : GardenContent.GALE_CRYSTAL;
            if (!player.addItem(new ItemStack(item))) return InteractionResult.FAIL;
            var next = oldReward ? state.setValue(ANCHORED, false)
                    : state.setValue(MOUNTED, false).setValue(TIER, 0).setValue(POWER, 0);
            level.setBlock(pos, next, UPDATE_ALL);
            level.playSound(null, pos, GardenContent.CHIME, SoundSource.BLOCKS, 1, .75f);
        }
        return InteractionResult.SUCCESS;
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
            initialized = false;
            if (level != null) {
                WindSpire.remove(level, worldPosition);
                if (level.isClientSide()) WindSpire.trackCrystal(level, worldPosition, false);
            }
            super.setRemoved();
        }

        // The 9x9 footprint covers at most two chunks on each axis. Reuse those
        // lookups only within this check so edits and chunk unloads take effect as usual.
        private static final class BaseCheck {
            private final Level level;
            private final BlockPos.MutableBlockPos cursor;
            private final LevelChunk[] chunks = new LevelChunk[4];

            BaseCheck(Level level, BlockPos center) {
                this.level = level;
                cursor = center.mutable();
            }

            boolean stone(BlockPos center, int dx, int dz) {
                cursor.setWithOffset(center, dx, 0, dz);
                int x = cursor.getX() >> 4, z = cursor.getZ() >> 4;
                int slot = (x & 1) * 2 + (z & 1);
                var chunk = chunks[slot];
                if (chunk == null) chunk = chunks[slot] = level.getChunkSource().getChunkNow(x, z);
                return chunk != null && chunk.getBlockState(cursor).is(GardenContent.AETHERSTONE);
            }
        }

        private static int tier(Level level, BlockPos center) {
            var base = new BaseCheck(level, center);
            for (int i = -1; i <= 1; i++) {
                if (!base.stone(center, i, 2) || !base.stone(center, i, -2)
                        || !base.stone(center, 2, i) || !base.stone(center, -2, i)) {
                    return 0;
                }
            }
            if (!foundation(base, center.below(), 3)) return 1;
            return foundation(base, center.below(2), 4) ? 3 : 2;
        }

        private static boolean foundation(BaseCheck base, BlockPos center, int radius) {
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    if (Math.abs(x) == radius && Math.abs(z) == radius) continue;
                    if (!base.stone(center, x, z)) return false;
                }
            }
            return true;
        }

        static void tick(Level level, BlockPos pos, BlockState state, Core core) {
            long time = level.getGameTime();
            // Mounting a crystal changes the block state and wakes the core immediately.
            if (core.initialized && state == core.last
                    && ((time + pos.asLong()) % 4 != 0 || !state.getValue(MOUNTED))) return;
            if (!level.isClientSide()) {
                int power = state.getValue(MOUNTED) ? 15 - level.getBestNeighborSignal(pos) : 0;
                int tier = power > 0 ? tier(level, pos) : 0;
                var next = state.setValue(TIER, tier).setValue(POWER, tier == 0 ? 0 : power);
                if (state != next) {
                    level.setBlock(pos, next, UPDATE_CLIENTS);
                    state = next;
                }
            }
            boolean mounted = state.getValue(MOUNTED);
            if (level.isClientSide() && (!core.initialized || state != core.last))
                WindSpire.trackCrystal(level, pos, mounted);
            int tier = mounted ? state.getValue(TIER) : 0;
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
