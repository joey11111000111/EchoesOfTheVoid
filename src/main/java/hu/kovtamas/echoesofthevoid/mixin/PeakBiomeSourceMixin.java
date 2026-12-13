package hu.kovtamas.echoesofthevoid.mixin;

import hu.kovtamas.echoesofthevoid.PeakFeature;
import hu.kovtamas.echoesofthevoid.PeakRoutes;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// A whole basin crosses vanilla highlands, barrens and void. Keep the normal Fabric
// biome selection everywhere else, and never cache registry holders between worlds.
@Mixin(TheEndBiomeSource.class)
abstract class PeakBiomeSourceMixin {
    @Unique private Holder<Biome> echoes$peaks;

    @Inject(method="create", at=@At("RETURN"))
    private static void echoes$lookup(HolderGetter<Biome> biomes, CallbackInfoReturnable<TheEndBiomeSource> cir) {
        ((PeakBiomeSourceMixin)(Object)cir.getReturnValue()).echoes$peaks = biomes.getOrThrow(PeakFeature.KEY);
    }

    @Inject(method="collectPossibleBiomes", at=@At("RETURN"), cancellable=true)
    private void echoes$include(CallbackInfoReturnable<Stream<Holder<Biome>>> cir) {
        if (echoes$peaks != null) cir.setReturnValue(Stream.concat(cir.getReturnValue(),Stream.of(echoes$peaks)));
    }

    @Inject(method="getNoiseBiome", at=@At("HEAD"), cancellable=true)
    private void echoes$region(int x, int y, int z, Climate.Sampler sampler, CallbackInfoReturnable<Holder<Biome>> cir) {
        if (echoes$peaks != null && PeakRoutes.at(x*4,z*4) != null) cir.setReturnValue(echoes$peaks);
    }
}
