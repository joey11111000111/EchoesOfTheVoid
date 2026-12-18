package hu.kovtamas.echoesofthevoid;

import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class AirStep {
    private boolean pressed;
    private boolean available;
    private boolean releasedInAir;

    static void register() {
        var steps = new WeakHashMap<ServerPlayer, AirStep>();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (var player : server.getPlayerList().getPlayers()) {
                steps.computeIfAbsent(player, ignored -> new AirStep()).tick(player);
            }
        });
    }

    public static boolean canUseBoots(Player player) {
        return player.getItemBySlot(EquipmentSlot.FEET).is(GardenContent.BOOTS)
                && !player.getAbilities().mayfly && !player.isPassenger() && !player.isInLiquid()
                && !player.onClimbable() && !player.isFallFlying() && player.isAlive();
    }

    private void tick(ServerPlayer player) {
        var input = player.getLastClientInput();
        boolean jump = input.jump();
        boolean tapped = jump && !pressed;
        pressed = jump;
        boolean hovering = AirMovement.hovering(player);
        if (hovering) player.resetFallDistance();
        if (hovering || !canUseBoots(player)) {
            available = false;
            releasedInAir = false;
            return;
        }
        if (player.onGround()) {
            available = true;
            releasedInAir = false;
        } else if (!jump) {
            releasedInAir = true;
        } else if (available && releasedInAir && tapped) {
            if (!input.shift() && LivingEntity.canGlideUsing(player.getItemBySlot(EquipmentSlot.CHEST),
                    EquipmentSlot.CHEST)) return;
            available = false;
            // Walking and sprinting are client-driven. The server's own delta may be zero.
            var v = player.getKnownMovement();
            player.setDeltaMovement(v.x, Math.max(v.y, 0.52 + WindSpire.jumpBonus(player)), v.z);
            player.hurtMarked = true;
            player.resetFallDistance();
            player.level().sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY(), player.getZ(),
                    11, 0.23, 0.025, 0.23, 0.035);
            player.level().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 0.65f, 1.45f);
        }
    }
}
