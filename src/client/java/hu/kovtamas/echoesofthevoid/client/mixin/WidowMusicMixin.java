package hu.kovtamas.echoesofthevoid.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import hu.kovtamas.echoesofthevoid.WidowMusic;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.Music;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
abstract class WidowMusicMixin {
    @ModifyReturnValue(method = "getSituationalMusic", at = @At("RETURN"))
    private Music echoesOfTheVoid$widowMusic(Music original) {
        return WidowMusic.select((Minecraft)(Object)this, original);
    }
}
