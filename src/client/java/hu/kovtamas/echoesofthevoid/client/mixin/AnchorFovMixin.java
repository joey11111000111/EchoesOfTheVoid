package hu.kovtamas.echoesofthevoid.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import hu.kovtamas.echoesofthevoid.AirMovement;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractClientPlayer.class)
abstract class AnchorFovMixin {
    @Unique private static final Identifier ECHOES_SPRINT = Identifier.withDefaultNamespace("sprinting");

    // Filter only the sprint multiplier from the camera's speed sample. Preserve
    // other speed modifiers, bow zoom and the player's FOV effects setting.
    @ModifyExpressionValue(method="getFieldOfViewModifier", at=@At(value="INVOKE",
            target="Lnet/minecraft/client/player/AbstractClientPlayer;getAttributeValue(Lnet/minecraft/core/Holder;)D"))
    private double echoesOfTheVoid$steadyHover(double speed) {
        var player = (AbstractClientPlayer)(Object)this;
        if (!AirMovement.airborneInAnchor(player)) return speed;
        var attribute = player.getAttribute(Attributes.MOVEMENT_SPEED);
        var sprint = attribute == null ? null : attribute.getModifier(ECHOES_SPRINT);
        return sprint == null ? speed : speed / (1 + sprint.amount());
    }
}
