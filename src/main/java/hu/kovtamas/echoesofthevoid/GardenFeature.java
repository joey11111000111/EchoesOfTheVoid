package hu.kovtamas.echoesofthevoid;

import net.fabricmc.fabric.api.biome.v1.TheEndBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import static hu.kovtamas.echoesofthevoid.GardenContent.*;

final class GardenFeature extends Feature<NoneFeatureConfiguration> {
    static final ResourceKey<Biome> GARDENS = ResourceKey.create(Registries.BIOME, id("whispering_gardens"));

    private GardenFeature() { super(NoneFeatureConfiguration.CODEC); }

    static void register() {
        Registry.register(BuiltInRegistries.FEATURE, id("garden"), new GardenFeature());
        // Fabric samples absolute Perlin noise. A weight of 1.8 selects |noise| >= 1/2.8.
        TheEndBiomes.addHighlandsBiome(GARDENS, 1.8);
        TheEndBiomes.addMidlandsBiome(GARDENS, GARDENS, 1);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var world = context.level();
        var random = context.random();
        var start = context.origin();
        boolean changed = false;
        // Visit every column in the decorating chunk. Test the actual surface biome at borders.
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = start.getX() + dx, z = start.getZ() + dz;
                int y = world.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
                if (y <= world.getMinY()) continue;
                var floor = new BlockPos(x, y, z);
                if (!world.getBlockState(floor).is(Blocks.END_STONE) || !world.getBiome(floor).is(GARDENS)) continue;
                changed = true;
                double shoal = Math.sin(x * 0.19 + Math.cos(z * 0.13)) + Math.cos(z * 0.23 + x * 0.07);
                if (shoal > -1.15 + random.nextDouble()*0.32) {
                    setBlock(world, floor, MOSS.defaultBlockState());
                }
                // Leave the low meadows open.
                if (dx == 8 && dz == 8 && random.nextInt(4) == 0) {
                    setBlock(world, floor, WELL.defaultBlockState());
                } else if (shoal > 0.1 && random.nextInt(139) == 0
                        && (Math.abs(dx - 8) > 3 || Math.abs(dz - 8) > 3)) {
                    fan(world, floor.above(), random);
                } else if (random.nextFloat() < 0.105 + 0.09 * shoal) {
                    setBlock(world, floor.above(), REED.defaultBlockState());
                } else if (shoal < -1.1 && random.nextInt(13) == 0) {
                    setBlock(world, floor, PEARL.defaultBlockState());
                }
                if (random.nextInt(12) == 0) {
                    var keel = floor.below();
                    while (keel.getY() > world.getMinY() + 10 && world.getBlockState(keel).is(Blocks.END_STONE)) {
                        keel = keel.below();
                    }
                    if (world.isEmptyBlock(keel) && !world.isEmptyBlock(keel.above()))
                        drape(world, keel, 3 + random.nextInt(8));
                }
            }
        }
        return changed;
    }

    // The stalk bends, forks and opens into a luminous, asymmetric crown.
    private void fan(WorldGenLevel world, BlockPos foot, RandomSource random) {
        var lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int height = 4 + random.nextInt(9);
        var tip = foot;
        for (int i = 0; i < height; i++) {
            if (!grow(world, tip, NACRE)) return;
            if (i == height / 2 || (i == height - 2 && height > 7)) {
                if (grow(world, tip.relative(lean), NACRE)) tip = tip.relative(lean);
            }
            tip = tip.above();
        }
        if (!grow(world, tip, PEARL)) return;
        if (height >= 8) {
            canopy(world, tip, random, height >= 11 ? 5 : 3);
            return;
        }
        for (var side : Direction.Plane.HORIZONTAL) {
            var end = tip;
            int width = 1 + random.nextInt(3);
            for (int i = 1; i <= width; i++) {
                end = end.relative(side);
                if (!grow(world, end, i == width ? PEARL : NACRE)) break;
                if (i == width) {
                    drape(world, end.below(), 1 + random.nextInt(height - 1));
                    if (random.nextBoolean()) grow(world, end.above(), REED);
                } else if (random.nextBoolean() && grow(world, end.above(), NACRE)) {
                    end = end.above();
                }
            }
        }
    }

    // A fluted bell with a raised outer lip. Small gaps keep the sky visible from below.
    private void canopy(WorldGenLevel world, BlockPos center, RandomSource random, int radius) {
        double phase = random.nextDouble() * Math.PI;
        for (int x = -radius; x <= radius; x++) for (int z = -radius; z <= radius; z++) {
            double r = Math.hypot(x, z);
            double wave = Math.sin(Math.atan2(z, x) * 5 + phase);
            double edge = radius + 0.8 * wave;
            if (r > edge || r == 0) continue;
            int rise = r < 2 ? 0 : r < edge - 1 ? 1 : wave > 0 ? 2 : 1;
            var petal = center.offset(x, rise, z);
            boolean fringe = r > edge - 1.15;
            boolean lamp = fringe && random.nextInt(5) == 0;
            if (grow(world, petal, lamp ? PEARL : PETAL)) {
                if (lamp) drape(world, petal.below(), 3 + random.nextInt(6));
                if (fringe && !lamp && random.nextInt(4) == 0) grow(world, petal.above(), REED);
                if (!fringe && rise > 0) grow(world, petal.below(), PETAL);
            }
        }
    }

    private void drape(WorldGenLevel world, BlockPos pos, int count) {
        for (int i = 0; i < count && grow(world, pos, VEIL); i++) pos = pos.below();
    }

    private boolean grow(WorldGenLevel world, BlockPos pos, Block block) {
        if (!world.ensureCanWrite(pos) || !world.isEmptyBlock(pos)) return false;
        setBlock(world, pos, block.defaultBlockState());
        return true;
    }
}
