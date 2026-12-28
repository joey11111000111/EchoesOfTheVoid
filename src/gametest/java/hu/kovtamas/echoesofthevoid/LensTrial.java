package hu.kovtamas.echoesofthevoid;

import java.util.stream.Stream;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.lwjgl.glfw.GLFW;

public final class LensTrial {
    public static void run(ClientGameTestContext c) {
        try (var world = c.worldBuilder().create()) {
            var server = world.getServer();
            server.runCommand("gamemode survival @a");
            server.runOnServer(LensTrial::equip);
            c.waitFor(mc -> mc.player != null && LensVision.active(mc.player) && mc.screen == null, 200);
            c.waitTicks(4);
            c.runOnClient(mc -> checkLight(mc, 1));
            int slot = c.computeOnClient(mc -> mc.player.getInventory().getSelectedSlot());
            float normal = c.computeOnClient(mc -> mc.gameRenderer.getMainCamera().getFov());
            var input = c.getInput();
            input.holdKey(GLFW.GLFW_KEY_C);
            for (float factor : new float[]{3, 14f/3, 19f/3, 8}) {
                if (factor > 3) input.scroll(1);
                c.waitFor(mc -> Math.abs(mc.gameRenderer.getMainCamera().getFov() - normal / factor) < .1f, 60);
            }
            input.releaseKey(GLFW.GLFW_KEY_C);
            c.waitFor(mc -> mc.gameRenderer.getMainCamera().getFov() > normal * .9f, 60);
            if (c.computeOnClient(mc -> mc.player.getInventory().getSelectedSlot()) != slot)
                throw new AssertionError("Zoom moved hotbar");
            server.runCommand("item replace entity @a armor.head with echoes_of_the_void:echo_lens");
            c.waitFor(mc -> !LensVision.active(mc.player), 100);
            c.runOnClient(mc -> checkLight(mc, 0));
        }
    }

    private static void checkLight(Minecraft mc, float expected) {
        var light = new LightmapRenderStateExtractor(mc.gameRenderer, mc);
        var state = new LightmapRenderState();
        light.tick();
        light.extract(state, 0);
        if (state.nightVisionEffectIntensity != expected || mc.player.hasEffect(MobEffects.NIGHT_VISION))
            throw new AssertionError("Unexpected vision " + state.nightVisionEffectIntensity);
    }

    private static void equip(MinecraftServer server) {
        var player = server.getPlayerList().getPlayers().getFirst();
        var input = CraftingInput.of(3, 2, Stream.of(Items.LEATHER, Items.LEATHER, Items.LEATHER,
                Items.ENDER_EYE, Items.SPYGLASS, Items.ENDER_EYE).map(ItemStack::new).toList());
        var lens = server.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, player.level())
                .orElseThrow().value().assemble(input);
        if (!lens.is(GardenContent.LENS) || player.hasInfiniteMaterials()) throw new AssertionError("Crafting");
        var registry = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var vision = registry.getOrThrow(LensVision.NIGHT_VISION);
        if (!vision.is(EnchantmentTags.TREASURE) || vision.is(EnchantmentTags.TRADEABLE)
                || vision.is(EnchantmentTags.ON_RANDOM_LOOT) || vision.is(EnchantmentTags.IN_ENCHANTING_TABLE))
            throw new AssertionError("Unexpected book sources");
        for (var enchant : registry)
            if (enchant.canEnchant(lens) != (enchant == vision.value()))
                throw new AssertionError("Lens enchant " + enchant.description());

        if (LensVision.bookChance(BuiltInLootTables.SIMPLE_DUNGEON) != 0)
            throw new AssertionError("Unexpected dungeon book");
        var params = new LootParams.Builder(player.level()).withParameter(LootContextParams.ORIGIN, player.position())
                .create(LootContextParamSets.CHEST);
        for (var key : java.util.List.of(BuiltInLootTables.END_CITY_TREASURE, BuiltInLootTables.STRONGHOLD_LIBRARY,
                BuiltInLootTables.STRONGHOLD_CROSSING, BuiltInLootTables.STRONGHOLD_CORRIDOR)) {
            float expected = key.equals(BuiltInLootTables.END_CITY_TREASURE) ? .10f : .05f;
            if (LensVision.bookChance(key) != expected) throw new AssertionError("Book chance " + key);
            var table = server.reloadableRegistries().getLootTable(key);
            ItemStack book = ItemStack.EMPTY;
            for (long seed = 1; seed <= 512 && book.isEmpty(); seed++) {
                for (var item : table.getRandomItems(params, seed)) {
                    if (item.is(Items.ENCHANTED_BOOK)
                            && EnchantmentHelper.getEnchantmentsForCrafting(item).getLevel(vision) == 1) book = item;
                }
            }
            if (book.isEmpty()) throw new AssertionError("Missing book " + key);
            var anvil = new AnvilMenu(1, player.getInventory());
            anvil.getSlot(0).set(lens.copy());
            anvil.getSlot(1).set(book);
            anvil.createResult();
            player.setItemSlot(EquipmentSlot.HEAD, anvil.getSlot(2).getItem().copy());
            if (!LensVision.active(player)) throw new AssertionError("Anvil rejected book " + key);
        }
    }
}
