package hu.kovtamas.echoesofthevoid;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetEnchantmentsFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public final class LensVision {
    static final ResourceKey<Enchantment> NIGHT_VISION =
            ResourceKey.create(Registries.ENCHANTMENT, GardenContent.id("night_vision"));

    // One extra roll per chest. End cities and ships share the same loot table.
    static float bookChance(ResourceKey<LootTable> key) {
        if (key.equals(BuiltInLootTables.END_CITY_TREASURE)) return 0.10f;
        if (key.equals(BuiltInLootTables.STRONGHOLD_LIBRARY)
                || key.equals(BuiltInLootTables.STRONGHOLD_CROSSING)
                || key.equals(BuiltInLootTables.STRONGHOLD_CORRIDOR)) return 0.05f;
        return 0;
    }

    static void register() {
        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            if (!source.isBuiltin()) return;
            float chance = bookChance(key);
            if (chance == 0) return;
            var vision = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(NIGHT_VISION);
            table.withPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .when(LootItemRandomChanceCondition.randomChance(chance))
                    .add(LootItem.lootTableItem(Items.BOOK).apply(new SetEnchantmentsFunction.Builder()
                            .withEnchantment(vision, ConstantValue.exactly(1)))));
        });
    }

    public static boolean active(LivingEntity wearer) {
        var head = wearer.getItemBySlot(EquipmentSlot.HEAD);
        if (!head.is(GardenContent.LENS) || !head.isEnchanted()) return false;
        var vision = wearer.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(NIGHT_VISION);
        return head.getEnchantments().getLevel(vision) > 0;
    }
}
