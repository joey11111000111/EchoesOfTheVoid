package hu.kovtamas.echoesofthevoid.client.mixin;

import hu.kovtamas.echoesofthevoid.LensZoom;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
abstract class LensMouseMixin {
    // After window and screen dispatch, before the hotbar accumulates fractional scroll.
    @Inject(method = "onScroll", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/ScrollWheelHandler;onMouseScroll(DD)Lorg/joml/Vector2i;"), cancellable = true)
    private void echoesOfTheVoid$wheel(long window, double x, double y, CallbackInfo ci) {
        if (LensZoom.scroll(y)) ci.cancel();
    }

    @ModifyArg(method = "turnPlayer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"), index = 0)
    private double echoesOfTheVoid$yaw(double yaw) {
        return yaw * LensZoom.scale();
    }

    @ModifyArg(method = "turnPlayer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"), index = 1)
    private double echoesOfTheVoid$pitch(double pitch) {
        return pitch * LensZoom.scale();
    }
}
