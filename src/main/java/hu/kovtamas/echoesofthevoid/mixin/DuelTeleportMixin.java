package hu.kovtamas.echoesofthevoid.mixin;

import java.util.Set;
import hu.kovtamas.echoesofthevoid.DuelField;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
abstract class DuelTeleportMixin {
    @Inject(method="teleport(Lnet/minecraft/world/level/portal/TeleportTransition;)Lnet/minecraft/server/level/ServerPlayer;",
            at=@At("HEAD"),cancellable=true)
    private void echoes$seal(TeleportTransition transition, CallbackInfoReturnable<ServerPlayer> result) {
        var p=(ServerPlayer)(Object)this;
        var target=PositionMoveRotation.calculateAbsolute(PositionMoveRotation.of(p),
                PositionMoveRotation.of(transition),transition.relatives());
        if(DuelField.blocked(p,transition.newLevel(),target.position())) result.setReturnValue(null);
    }

    @Inject(method="teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FFZ)Z",
            at=@At("HEAD"),cancellable=true)
    private void echoes$sealDirect(ServerLevel level,double x,double y,double z,Set<Relative> flags,
                                   float yaw,float pitch,boolean camera,CallbackInfoReturnable<Boolean> result) {
        var p=(ServerPlayer)(Object)this;
        var dest=new Vec3(flags.contains(Relative.X)?x+p.getX():x, flags.contains(Relative.Y)?y+p.getY():y,
                flags.contains(Relative.Z)?z+p.getZ():z);
        if(DuelField.blocked(p,level,dest)) result.setReturnValue(false);
    }
}
