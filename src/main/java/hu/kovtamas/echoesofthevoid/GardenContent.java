package hu.kovtamas.echoesofthevoid;

import java.util.function.Function;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class GardenContent {
    static final Block WELL = block("wind_bloom", WindBloom::new, BlockBehaviour.Properties.of()
            .strength(1.4f).sound(SoundType.AMETHYST).lightLevel(state -> 14));
    static final BlockEntityType<WindBloom.Current> CURRENT = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, id("wind_bloom"),
            FabricBlockEntityTypeBuilder.create(WindBloom.Current::new, WELL).build());

    static final Item FILAMENT = item("sky_silk", Item::new, new Item.Properties());
    static final Item BOOTS = item("drift_boots", Item::new, new Item.Properties().stacksTo(1)
            .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.FEET)
                    .setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, id("drift")))
                    .setDamageOnHurt(false).build()));

    static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(EchoesOfTheVoid.MOD_ID, path);
    }

    private static Block block(String path, Function<BlockBehaviour.Properties, Block> factory,
                               BlockBehaviour.Properties properties) {
        var key = ResourceKey.create(Registries.BLOCK, id(path));
        var block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
        item(path, p -> new BlockItem(block, p), new Item.Properties().useBlockDescriptionPrefix());
        return block;
    }

    private static Item item(String path, Function<Item.Properties, Item> factory, Item.Properties properties) {
        var key = ResourceKey.create(Registries.ITEM, id(path));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }

    static void initialize() {
        AirStep.register();
    }

    private GardenContent() {}
}
