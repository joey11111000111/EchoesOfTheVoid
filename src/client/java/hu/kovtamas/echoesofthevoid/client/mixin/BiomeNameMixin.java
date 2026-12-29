package hu.kovtamas.echoesofthevoid.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.gui.components.debug.DebugEntryBiome;
import net.minecraft.core.Holder;
import net.minecraft.locale.Language;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DebugEntryBiome.class)
abstract class BiomeNameMixin {
    @ModifyReturnValue(method = "printBiome", at = @At("RETURN"))
    private static String echoes$biomeName(String original, Holder<Biome> biome) {
        var key = biome.unwrapKey().orElse(null);
        if (key == null || !key.identifier().getNamespace().equals("echoes_of_the_void")) return original;
        var name = key.identifier().toLanguageKey("biome");
        return Language.getInstance().has(name) ? Language.getInstance().getOrDefault(name) + " (" + original + ")" : original;
    }
}
