package dev.sugar.combatesupremo;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class CombateSupremo implements ModInitializer {
    public static final String MOD_ID = "combatesupremo";

    public static final ResourceKey<CreativeModeTab> COMBAT_TAB_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "combat_kit")
    );

    @Override
    public void onInitialize() {
        CreativeModeTab combatTab = FabricItemGroup.builder()
                .title(Component.translatable("itemGroup.combatesupremo.combat_kit"))
                .icon(() -> new ItemStack(Items.NETHERITE_SWORD))
                .displayItems((context, entries) -> {
                    // Base vanilla kit entries; enchanted stack variants are added in the next implementation step.
                    entries.accept(Items.NETHERITE_SWORD);
                    entries.accept(Items.NETHERITE_HELMET);
                    entries.accept(Items.NETHERITE_CHESTPLATE);
                    entries.accept(Items.NETHERITE_LEGGINGS);
                    entries.accept(Items.NETHERITE_BOOTS);
                    entries.accept(Items.ELYTRA);
                    entries.accept(Items.FIREWORK_ROCKET);
                })
                .build();

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, COMBAT_TAB_KEY, combatTab);
    }
}
