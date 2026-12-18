package hu.kovtamas.echoesofthevoid.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import hu.kovtamas.echoesofthevoid.AirStep;
import hu.kovtamas.echoesofthevoid.AirMovement;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
abstract class LocalPlayerMixin {
    // Reserve crouch+jump even after the step is spent. Repeating it must not deploy the wings.
    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;tryToStartFallFlying()Z"))
    private boolean echoesOfTheVoid$selectWings(LocalPlayer player, Operation<Boolean> original) {
        if (!player.input.keyPresses.shift() && AirMovement.hovering(player)) return false;
        if (player.input.keyPresses.shift() && AirStep.canUseBoots(player)) return false;
        return original.call(player);
    }
}
