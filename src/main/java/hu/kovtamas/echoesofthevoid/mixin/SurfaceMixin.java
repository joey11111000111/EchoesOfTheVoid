package hu.kovtamas.echoesofthevoid.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import hu.kovtamas.echoesofthevoid.EchoSurface;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
abstract class SurfaceMixin {
    @ModifyReturnValue(method="collide",at=@At("RETURN"))
    private Vec3 echoesOfTheVoid$waterline(Vec3 motion) {
        return (Object)this instanceof Player p ? EchoSurface.land(p,motion) : motion;
    }
}
