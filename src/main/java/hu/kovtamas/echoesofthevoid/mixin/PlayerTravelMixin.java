package hu.kovtamas.echoesofthevoid.mixin;

import hu.kovtamas.echoesofthevoid.AirMovement;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class PlayerTravelMixin {
    @Inject(method="travel", at=@At("HEAD"))
    private void echoesOfTheVoid$travel(Vec3 input, CallbackInfo ci) {
        AirMovement.travel((Player)(Object)this, input);
    }
}
