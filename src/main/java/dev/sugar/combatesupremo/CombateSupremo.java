package dev.sugar.combatesupremo;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.world.item.equipment.trim.TrimPatterns;

public final class CombateSupremo implements ModInitializer {
    public static final String MOD_ID = "combatesupremo";

    public static final ResourceKey<CreativeModeTab> ARMORS_TAB_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(MOD_ID, "armors")
    );
    public static final ResourceKey<CreativeModeTab> ITEMS_TAB_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(MOD_ID, "items_weapons")
    );

    public static Item IMPULSE_HOOK;

    @Override
    public void onInitialize() {
        Identifier hookId = Identifier.fromNamespaceAndPath(MOD_ID, "impulse_hook");
        ResourceKey<Item> hookKey = ResourceKey.create(Registries.ITEM, hookId);
        IMPULSE_HOOK = Registry.register(BuiltInRegistries.ITEM,
                hookId,
                new HookBoostItem(new Item.Properties().setId(hookKey).stacksTo(1)));
        KitCommands.register();

        CreativeModeTab armorsTab = FabricItemGroup.builder()
                .title(Component.translatable("itemGroup.combatesupremo.armors"))
                .icon(() -> new ItemStack(Items.NETHERITE_CHESTPLATE))
                .displayItems((context, entries) -> {
                    HolderLookup.RegistryLookup<Enchantment> enchantments =
                            context.holders().lookupOrThrow(Registries.ENCHANTMENT);
                    HolderLookup.RegistryLookup<TrimMaterial> trimMaterials =
                            context.holders().lookupOrThrow(Registries.TRIM_MATERIAL);
                    HolderLookup.RegistryLookup<TrimPattern> trimPatterns =
                            context.holders().lookupOrThrow(Registries.TRIM_PATTERN);

                    // Four ready-to-wear armor colorways. No templates or materials in this tab.
                    addArmorSet(entries, enchantments, trimMaterials, trimPatterns, TrimMaterials.REDSTONE);
                    addArmorSet(entries, enchantments, trimMaterials, trimPatterns, TrimMaterials.EMERALD);
                    addArmorSet(entries, enchantments, trimMaterials, trimPatterns, TrimMaterials.LAPIS);
                    addArmorSet(entries, enchantments, trimMaterials, trimPatterns, TrimMaterials.GOLD);
                })
                .build();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ARMORS_TAB_KEY, armorsTab);

        CreativeModeTab itemsTab = FabricItemGroup.builder()
                .title(Component.translatable("itemGroup.combatesupremo.items_weapons"))
                .icon(() -> new ItemStack(Items.NETHERITE_SPEAR))
                .displayItems((context, entries) -> {
                    HolderLookup.RegistryLookup<Enchantment> enchantments =
                            context.holders().lookupOrThrow(Registries.ENCHANTMENT);

                    entries.accept(enchant(Items.NETHERITE_SPEAR, enchantments,
                            e(Enchantments.LUNGE, 3),
                            e(Enchantments.SHARPNESS, 5),
                            e(Enchantments.FIRE_ASPECT, 2),
                            e(Enchantments.KNOCKBACK, 2),
                            e(Enchantments.LOOTING, 3),
                            e(Enchantments.UNBREAKING, 3),
                            e(Enchantments.MENDING, 1)));

                    entries.accept(new ItemStack(IMPULSE_HOOK));
                    entries.accept(enchant(Items.MACE, enchantments,
                            e(Enchantments.DENSITY, 5),
                            e(Enchantments.BREACH, 4),
                            e(Enchantments.WIND_BURST, 3),
                            e(Enchantments.UNBREAKING, 3),
                            e(Enchantments.MENDING, 1)));
                    entries.accept(enchant(Items.NETHERITE_SWORD, enchantments,
                            e(Enchantments.SHARPNESS, 5),
                            e(Enchantments.FIRE_ASPECT, 2),
                            e(Enchantments.UNBREAKING, 3),
                            e(Enchantments.MENDING, 1)));
                    entries.accept(enchant(Items.ELYTRA, enchantments,
                            e(Enchantments.UNBREAKING, 3), e(Enchantments.MENDING, 1)));
                    entries.accept(enchant(Items.SHIELD, enchantments,
                            e(Enchantments.UNBREAKING, 3), e(Enchantments.MENDING, 1)));
                    entries.accept(new ItemStack(Items.WIND_CHARGE));
                    entries.accept(new ItemStack(Items.FIREWORK_ROCKET));
                    entries.accept(new ItemStack(Items.TOTEM_OF_UNDYING));
                    entries.accept(new ItemStack(Items.GOLDEN_APPLE));
                    entries.accept(new ItemStack(Items.ENDER_PEARL));
                    entries.accept(new ItemStack(Items.OBSIDIAN));
                    entries.accept(new ItemStack(Items.END_CRYSTAL));
                    entries.accept(new ItemStack(Items.EXPERIENCE_BOTTLE));
                })
                .build();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ITEMS_TAB_KEY, itemsTab);
    }

    private static void addArmorSet(
            CreativeModeTab.Output entries,
            HolderLookup.RegistryLookup<Enchantment> enchantments,
            HolderLookup.RegistryLookup<TrimMaterial> trimMaterials,
            HolderLookup.RegistryLookup<TrimPattern> trimPatterns,
            ResourceKey<TrimMaterial> trimMaterial
    ) {
        entries.accept(trimArmor(enchant(Items.NETHERITE_HELMET, enchantments,
                e(Enchantments.PROTECTION, 4), e(Enchantments.UNBREAKING, 3), e(Enchantments.MENDING, 1)),
                trimMaterials, trimPatterns, trimMaterial));
        entries.accept(trimArmor(enchant(Items.NETHERITE_CHESTPLATE, enchantments,
                e(Enchantments.PROTECTION, 4), e(Enchantments.UNBREAKING, 3), e(Enchantments.MENDING, 1)),
                trimMaterials, trimPatterns, trimMaterial));
        entries.accept(trimArmor(enchant(Items.NETHERITE_LEGGINGS, enchantments,
                e(Enchantments.PROTECTION, 4), e(Enchantments.UNBREAKING, 3), e(Enchantments.MENDING, 1)),
                trimMaterials, trimPatterns, trimMaterial));
        entries.accept(trimArmor(enchant(Items.NETHERITE_BOOTS, enchantments,
                e(Enchantments.PROTECTION, 4), e(Enchantments.FEATHER_FALLING, 4),
                e(Enchantments.DEPTH_STRIDER, 3), e(Enchantments.UNBREAKING, 3), e(Enchantments.MENDING, 1)),
                trimMaterials, trimPatterns, trimMaterial));
    }

    private static ItemStack trimArmor(
            ItemStack stack,
            HolderLookup.RegistryLookup<TrimMaterial> trimMaterials,
            HolderLookup.RegistryLookup<TrimPattern> trimPatterns,
            ResourceKey<TrimMaterial> materialKey
    ) {
        Holder<TrimMaterial> material = trimMaterials.getOrThrow(materialKey);
        Holder<TrimPattern> spire = trimPatterns.getOrThrow(TrimPatterns.SPIRE);
        stack.set(DataComponents.TRIM, new ArmorTrim(material, spire));
        return stack;
    }

    private record EnchantSpec(ResourceKey<Enchantment> key, int level) {}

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
