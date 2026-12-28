package hu.kovtamas.echoesofthevoid.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import hu.kovtamas.echoesofthevoid.LensZoom;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Camera.class)
abstract class LensCameraMixin {
    @ModifyReturnValue(method = "calculateFov", at = @At("RETURN"))
    private float echoesOfTheVoid$zoom(float fov) {
        return fov * LensZoom.scale();
    }
}
