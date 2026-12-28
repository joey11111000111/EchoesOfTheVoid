package hu.kovtamas.echoesofthevoid.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import hu.kovtamas.echoesofthevoid.LensVision;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Use vanilla night vision in both render passes without overwriting an active potion.
// In each pass the first hasEffect check is NIGHT_VISION. Leave darkness and conduits alone.
@Mixin(LightmapRenderStateExtractor.class)
abstract class LensLightmapMixin {
    @ModifyExpressionValue(method = "extract", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/player/LocalPlayer;hasEffect(Lnet/minecraft/core/Holder;)Z"))
    private boolean echoesOfTheVoid$light(boolean potion) {
        return potion || LensVision.active(Minecraft.getInstance().player);
    }
}

@Mixin(FogRenderer.class)
abstract class LensFogMixin {
    @ModifyExpressionValue(method = "computeFogColor", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/core/Holder;)Z"))
    private boolean echoesOfTheVoid$fog(boolean potion, Camera camera) {
        return potion || camera.entity() instanceof LivingEntity wearer && LensVision.active(wearer);
    }
}

@Mixin(GameRenderer.class)
abstract class LensVisionMixin {
    @Inject(method = "getNightVisionScale", at = @At("HEAD"), cancellable = true)
    private static void echoesOfTheVoid$steadyVision(LivingEntity wearer, float partialTick,
                                                     CallbackInfoReturnable<Float> cir) {
        if (LensVision.active(wearer)) cir.setReturnValue(1f);
    }
}
