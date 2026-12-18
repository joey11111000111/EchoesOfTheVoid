package hu.kovtamas.echoesofthevoid.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import hu.kovtamas.echoesofthevoid.AirStep;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
abstract class LocalPlayerMixin {
    // Crouch+jump always deploys wings. Bare jump remains vanilla without Drift Boots.
    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;tryToStartFallFlying()Z"))
    private boolean echoesOfTheVoid$selectWings(LocalPlayer player, Operation<Boolean> original) {
        if (!player.input.keyPresses.shift() && AirStep.wearingBoots(player)) return false;
        return original.call(player);
    }
}
