package hu.kovtamas.echoesofthevoid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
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
            }
            return InteractionResult.SUCCESS;
        }
        if (hand == InteractionHand.MAIN_HAND && stack.isEmpty()) return inspect(state, level, pos, player);
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        return inspect(state, level, pos, player);
    }

    private static InteractionResult inspect(BlockState state, Level level, BlockPos pos, Player player) {
        if (!player.isShiftKeyDown() || !player.mayBuild()) {
            if (player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof Core core) {
                var shape = core.measure(level);
                String status = !state.getValue(MOUNTED) ? "crown" : level.getBestNeighborSignal(pos) == 15
                        ? "off" : shape.tier() == 3 ? "max" : "progress";
                server.sendOverlayMessage(Component.translatable("echoes_of_the_void.spire." + status,
                        switch (shape.tier()) { case 1 -> "I"; case 2 -> "II"; case 3 -> "III"; default -> "-"; },
                        shape.count(), shape.target()));
            }
            return InteractionResult.SUCCESS;
        }
        // Previously mounted Ebb Cores are still recoverable.
        boolean oldReward = state.getValue(ANCHORED);
        if (!oldReward && !state.getValue(MOUNTED)) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            var item = oldReward ? GardenContent.CORE : GardenContent.GALE_CRYSTAL;
            if (!player.addItem(new ItemStack(item))) return InteractionResult.FAIL;
            var next = oldReward ? state.setValue(ANCHORED, false)
                    : state.setValue(MOUNTED, false).setValue(TIER, 0).setValue(POWER, 0);
            level.setBlock(pos, next, UPDATE_ALL);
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

        private int depth;
        private boolean depthChanged;
        private final Object[] revisions = new Object[4];
        private SpireShape.Result shape;

        // Only depth is needed on the client. Rebuild derived data after a server reload.
        @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
            var tag = new CompoundTag();
            tag.putInt("SpireDepth", depth);
            return tag;
        }

        @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
            return ClientboundBlockEntityDataPacket.create(this);
        }

        @Override protected void loadAdditional(ValueInput input) {
            super.loadAdditional(input);
            depth = input.getIntOr("SpireDepth", 0);
            depthChanged = true;
            shape = null;
        }

        // A 17-wide interval always spans exactly two chunks. Do not retain or load chunks.
        private SpireShape.Result measure(Level level) {
            int left = (worldPosition.getX() - SpireShape.RANGE) >> 4;
            int near = (worldPosition.getZ() - SpireShape.RANGE) >> 4;
            var source = level.getChunkSource();
            boolean dirty = shape == null;
            for (int i = 0; i < 4; i++) {
                var chunk = source.getChunkNow(left + i % 2, near + i / 2);
                Object token = chunk == null ? null : ((NacreRevision) chunk).echoesOfTheVoidRevision();
                if (token != revisions[i]) dirty = true;
                revisions[i] = token;
            }
            if (dirty) {
                var chunks = new LevelChunk[4];
                for (int i = 0; i < 4; i++) chunks[i] = source.getChunkNow(left + i % 2, near + i / 2);
                var cursor = worldPosition.mutable();
                shape = SpireShape.measure((x, down, z) -> {
                    cursor.setWithOffset(worldPosition, x, -down, z);
                    var chunk = chunks[((cursor.getX() >> 4) - left) + 2 * ((cursor.getZ() >> 4) - near)];
                    return chunk != null && chunk.getBlockState(cursor).is(GardenContent.NACRE);
                });
            }
            return shape;
        }

        static void tick(Level level, BlockPos pos, BlockState state, Core core) {
            long time = level.getGameTime();
            // Mounting a crystal changes the block state and wakes the core immediately.
            if (core.initialized && !core.depthChanged && state == core.last
                    && (level.isClientSide() || (time + pos.asLong()) % 4 != 0 || !state.getValue(MOUNTED))) return;
            if (!level.isClientSide()) {
                int power = state.getValue(MOUNTED) ? 15 - level.getBestNeighborSignal(pos) : 0;
                var base = power > 0 ? core.measure(level) : null;
                int tier = base == null ? 0 : base.tier();
                int previousDepth = core.depth;
                core.depth = tier == 0 ? 0 : base.depth();
                var next = state.setValue(TIER, tier).setValue(POWER, tier == 0 ? 0 : power);
                if (state == next && previousDepth != core.depth)
                    level.sendBlockUpdated(pos, state, state, UPDATE_CLIENTS);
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
                WindSpire.update(level, pos, tier, state.getValue(POWER), core.activated, core.depth);
            }
            core.depthChanged = false;
            core.initialized = true;
            core.last = state;
        }
    }
}
