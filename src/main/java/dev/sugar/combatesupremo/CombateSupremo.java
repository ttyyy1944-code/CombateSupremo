package dev.sugar.combatesupremo;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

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
                .icon(() -> new ItemStack(Items.NETHERITE_SPEAR))
                .displayItems((context, entries) -> {
                    HolderLookup.RegistryLookup<Enchantment> enchantments =
                            context.lookup().lookupOrThrow(Registries.ENCHANTMENT);

                    // Netherite spear: Lunge III plus the requested combat enchantments.
                    entries.accept(enchant(Items.NETHERITE_SPEAR, enchantments,
                            e(Enchantments.LUNGE, 3),
                            e(Enchantments.SHARPNESS, 5),
                            e(Enchantments.FIRE_ASPECT, 2),
                            e(Enchantments.KNOCKBACK, 2),
                            e(Enchantments.LOOTING, 3),
                            e(Enchantments.UNBREAKING, 3),
                            e(Enchantments.MENDING, 1)));

                    // Full netherite armor set.
                    entries.accept(enchant(Items.NETHERITE_HELMET, enchantments,
                            e(Enchantments.PROTECTION, 4),
                            e(Enchantments.UNBREAKING, 3),
                            e(Enchantments.MENDING, 1)));
                    entries.accept(enchant(Items.NETHERITE_CHESTPLATE, enchantments,
                            Enchantments.PROTECTION, 4,
                            e(Enchantments.UNBREAKING, 3),
                            e(Enchantments.MENDING, 1)));
                    entries.accept(enchant(Items.NETHERITE_LEGGINGS, enchantments,
                            Enchantments.PROTECTION, 4,
                            Enchantments.UNBREAKING, 3,
                            Enchantments.MENDING, 1));
                    entries.accept(enchant(Items.NETHERITE_BOOTS, enchantments,
                            e(Enchantments.PROTECTION, 4),
                            e(Enchantments.FEATHER_FALLING, 4),
                            e(Enchantments.DEPTH_STRIDER, 3),
                            e(Enchantments.UNBREAKING, 3),
                            e(Enchantments.MENDING, 1)));

                    // Elytra keep the original Minecraft model and texture.
                    entries.accept(enchant(Items.ELYTRA, enchantments,
                            Enchantments.UNBREAKING, 3,
                            Enchantments.MENDING, 1));

                    ItemStack rockets = new ItemStack(Items.FIREWORK_ROCKET, 64);
                    entries.accept(rockets);
                    entries.accept(new ItemStack(Items.SHIELD));
                    entries.accept(new ItemStack(Items.TOTEM_OF_UNDYING));
                })
                .build();

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, COMBAT_TAB_KEY, combatTab);
    }

    private record EnchantSpec(ResourceKey<Enchantment> key, int level) {
    }

    private static EnchantSpec e(ResourceKey<Enchantment> key, int level) {
        return new EnchantSpec(key, level);
    }

    private static ItemStack enchant(
            Item item,
            HolderLookup.RegistryLookup<Enchantment> enchantments,
            EnchantSpec... specs
    ) {
        ItemStack stack = new ItemStack(item);
        for (EnchantSpec spec : specs) {
            Holder<Enchantment> holder = enchantments.getOrThrow(spec.key());
            stack.enchant(holder, spec.level());
        }
        return stack;
    }
}
