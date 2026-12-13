package hu.kovtamas.echoesofthevoid;

import com.mojang.serialization.MapCodec;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class WindBloom extends BaseEntityBlock {
    private static final MapCodec<WindBloom> CODEC = simpleCodec(WindBloom::new);

    WindBloom(Properties properties) { super(properties); }

    @Override
    protected MapCodec<WindBloom> codec() { return CODEC; }

    @Override
    protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Current(pos, state); }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, GardenContent.CURRENT, Current::tick);
    }

    static final class Current extends BlockEntity {
        private static final WeakHashMap<ServerPlayer, BlockPos> LAST_BLOOM = new WeakHashMap<>();
        private static final int HEIGHT = 17;
        private static final double RADIUS = 2.15;
        private final Vec3 source;
        private int height = -1;

        Current(BlockPos pos, BlockState state) {
            super(GardenContent.CURRENT, pos, state);
            source = Vec3.atBottomCenterOf(pos.above());
        }

        Vec3 nearestPoint(Vec3 listener) {
            if (height < 2) return null;
            return new Vec3(source.x, Math.clamp(listener.y, source.y, source.y + height), source.z);
        }

        static boolean supports(ServerPlayer player) {
            var pos = LAST_BLOOM.get(player);
            return pos != null && player.getY() >= pos.getY()+1 && player.getY() < pos.getY()+1+HEIGHT
                    && player.level().isLoaded(pos) && player.level().getBlockEntity(pos) instanceof Current wind
                    && wind.height >= 2 && player.getY() < wind.source.y + wind.height && wind.inside(player);
        }

        static void tick(Level level, BlockPos pos, BlockState state, Current wind) {
            // Stagger obstruction checks. A solid lid switches off the whole current.
            if (wind.height < 0 || (level.getGameTime() + pos.asLong()) % 10 == 0) {
                wind.height = HEIGHT;
                for (int i = 1; i <= HEIGHT; i++) {
                    var above = pos.above(i);
                    if (!level.getBlockState(above).getCollisionShape(level, above).isEmpty()) {
                        wind.height = i - 1;
                        break;
                    }
                }
            }
            if (wind.height < 2) return;
            var center = wind.source;
            var bounds = AABB.ofSize(center.add(0, wind.height / 2.0, 0), RADIUS * 2, wind.height, RADIUS * 2);
            if (level.isClientSide()) {
                wind.spores(level);
            } else {
                for (var item : level.getEntitiesOfClass(ItemEntity.class, bounds)) {
                    if (wind.inside(item)) wind.lift(item, 0.26, 0.045);
                }
            }
            for (var player : level.players()) {
                if (player.isSpectator() || player.getAbilities().flying || player.isPassenger()
                        || !bounds.contains(player.position()) || !wind.inside(player)) continue;
                // The local client owns movement. The integrated/dedicated server tracks falling.
                player.resetFallDistance();
                if (player instanceof ServerPlayer serverPlayer) LAST_BLOOM.put(serverPlayer, pos);
                if (player.isLocalPlayer()) {
                    if (player.isShiftKeyDown()) {
                        var v = player.getDeltaMovement();
                        player.setDeltaMovement(v.x, Math.max(-0.15, v.y - 0.1), v.z);
                    } else {
                        wind.lift(player, player.isFallFlying() ? 0.82 : 0.47, 0.09);
                    }
                }
            }
        }

        private boolean inside(Entity e) {
            double x = e.getX() - source.x, z = e.getZ() - source.z;
            return x*x + z*z < RADIUS * RADIUS;
        }

        private void lift(Entity e, double speed, double gravity) {
            var v = e.getDeltaMovement();
            double remaining = source.y + height - 1.5 - e.getY();
            double target = Math.min(speed, remaining * 0.18);
            // Ease into a hover near the crest. Never remove forward momentum.
            double vertical = Math.max(-0.22, v.y + Math.clamp((target - v.y) * 0.38, -0.1, 0.19) + gravity);
            e.setDeltaMovement(v.x, vertical, v.z);
            e.resetFallDistance();
        }

        private void spores(Level level) {
            var random = level.getRandom();
            double angle = level.getGameTime() * 0.18 + source.x;
            for (int n = 0; n < 2; n++) {
                double h = n == 0 ? 0.04 : random.nextDouble() * height;
                double r = 0.3 + random.nextDouble() * 1.25;
                double a = angle + Math.PI * n + h * 0.4;
                if (n == 0 && random.nextBoolean()) continue;
                level.addParticle(n == 0 ? ParticleTypes.GLOW : ParticleTypes.END_ROD, source.x + Math.cos(a)*r, source.y + h,
                        source.z + Math.sin(a)*r, -Math.sin(a)*0.024, 0.16 + random.nextDouble()*0.10, Math.cos(a)*0.024);
            }
        }
    }
}
