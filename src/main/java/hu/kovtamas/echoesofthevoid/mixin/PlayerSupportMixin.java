package hu.kovtamas.echoesofthevoid.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import hu.kovtamas.echoesofthevoid.AirMovement;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class PlayerSupportMixin {
    @Shadow public ServerPlayer player;

    // Only exempt movement supported by an active field at the server's own position.
    @ModifyExpressionValue(method="tickPlayer", at=@At(value="FIELD", opcode=180,
            target="Lnet/minecraft/server/network/ServerGamePacketListenerImpl;clientIsFloating:Z"))
    private boolean echoesOfTheVoid$unsupported(boolean floating) {
        return floating && !AirMovement.supported(player);
    }
}
