package hu.kovtamas.echoesofthevoid.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import hu.kovtamas.echoesofthevoid.AirMovement;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class PlayerTravelMixin {
    // Only skip the airborne divisor. Leave the actual collision state untouched.
    @ModifyExpressionValue(method="getDestroySpeed", at=@At(value="INVOKE",
            target="Lnet/minecraft/world/entity/player/Player;onGround()Z"))
    private boolean echoesOfTheVoid$anchorMining(boolean grounded) {
        return grounded || AirMovement.anchorMining((Player)(Object)this);
    }

    @ModifyReturnValue(method="getFlyingSpeed", at=@At("RETURN"))
    private float echoesOfTheVoid$anchorSpeed(float original) {
        return AirMovement.flyingSpeed((Player)(Object)this, original);
    }

    @Inject(method="travel", at=@At("HEAD"))
    private void echoesOfTheVoid$travel(Vec3 input, CallbackInfo ci) {
        AirMovement.travel((Player)(Object)this, input);
    }
}
