package dev.sugar.combatesupremo;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.equipment.trim.TrimPatterns;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

public final class KitCommands {
    private KitCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("kit")
                    .then(Commands.literal("usuario").executes(ctx -> give(ctx.getSource(), "usuario")))
                    .then(Commands.literal("smp").executes(ctx -> give(ctx.getSource(), "smp")))
                    .then(Commands.literal("crystal").executes(ctx -> give(ctx.getSource(), "crystal")))
                    .then(Commands.literal("movilidad").executes(ctx -> give(ctx.getSource(), "movilidad")))
                    .then(Commands.literal("ayuda").executes(ctx -> {
                        ctx.getSource().sendSuccess(() -> Component.literal(
                                "Kits: /kit usuario, /kit smp, /kit crystal, /kit movilidad"), false);
                        return 1;
                    }))
            );
            dispatcher.register(Commands.literal("kits").executes(ctx -> {
                ctx.getSource().sendSuccess(() -> Component.literal(
                        "Combate Supremo kits: usuario (equipo completo), smp (PvP survival), "
                                + "crystal (Crystal PvP), movilidad (mazo + gancho impulsor + cargas de viento). "
                                + "Usa /kit <nombre>."), false);
                return 1;
            }));
        });
    }

    private static int give(CommandSourceStack source, String kit) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        switch (kit) {
            case "usuario" -> userKit(player);
            case "smp" -> smpKit(player);
            case "crystal" -> crystalKit(player);
            case "movilidad" -> mobilityKit(player);
            default -> { return 0; }
        }
        source.sendSuccess(() -> Component.literal("§cCombate Supremo §7» §fKit " + kit + " entregado."), false);
        return 1;
    }

    private static void userKit(ServerPlayer player) {
        armor(player);
        add(player, enchanted(player, Items.NETHERITE_SPEAR,
                Enchantments.LUNGE, 3, Enchantments.SHARPNESS, 5,
                Enchantments.FIRE_ASPECT, 2, Enchantments.KNOCKBACK, 2,
                Enchantments.LOOTING, 3, Enchantments.UNBREAKING, 3, Enchantments.MENDING, 1));
        add(player, enchanted(player, Items.NETHERITE_SWORD,
                Enchantments.SHARPNESS, 5, Enchantments.FIRE_ASPECT, 2,
                Enchantments.UNBREAKING, 3, Enchantments.MENDING, 1));
        add(player, shield(player));
        add(player, enchanted(player, Items.ELYTRA, Enchantments.UNBREAKING, 3, Enchantments.MENDING, 1));
        add(player, new ItemStack(CombateSupremo.IMPULSE_HOOK));
        add(player, stack(Items.FIREWORK_ROCKET, 64));
        add(player, stack(Items.TOTEM_OF_UNDYING, 2));
        add(player, stack(Items.GOLDEN_APPLE, 16));
        add(player, stack(Items.ENDER_PEARL, 16));
    }

    private static void smpKit(ServerPlayer player) {
        armor(player);
        add(player, enchanted(player, Items.NETHERITE_SWORD,
                Enchantments.SHARPNESS, 5, Enchantments.FIRE_ASPECT, 2,
                Enchantments.UNBREAKING, 3, Enchantments.MENDING, 1));
        add(player, enchanted(player, Items.NETHERITE_AXE,
                Enchantments.SHARPNESS, 5, Enchantments.UNBREAKING, 3, Enchantments.MENDING, 1));
        add(player, enchanted(player, Items.BOW,
                Enchantments.POWER, 5, Enchantments.PUNCH, 2, Enchantments.UNBREAKING, 3, Enchantments.MENDING, 1));
        add(player, shield(player));
        add(player, new ItemStack(CombateSupremo.IMPULSE_HOOK));
        add(player, stack(Items.GOLDEN_APPLE, 16));
        add(player, stack(Items.ENDER_PEARL, 16));
        add(player, stack(Items.FIREWORK_ROCKET, 64));
        add(player, stack(Items.TOTEM_OF_UNDYING, 2));
    }

    private static void crystalKit(ServerPlayer player) {
        armor(player);
        add(player, enchanted(player, Items.NETHERITE_SWORD,
                Enchantments.SHARPNESS, 5, Enchantments.UNBREAKING, 3, Enchantments.MENDING, 1));
        add(player, enchanted(player, Items.NETHERITE_AXE,
                Enchantments.SHARPNESS, 5, Enchantments.UNBREAKING, 3, Enchantments.MENDING, 1));
        add(player, shield(player));
        add(player, stack(Items.OBSIDIAN, 64));
        add(player, stack(Items.END_CRYSTAL, 64));
        add(player, stack(Items.TOTEM_OF_UNDYING, 4));
        add(player, stack(Items.GOLDEN_APPLE, 32));
        add(player, stack(Items.ENDER_PEARL, 16));
        add(player, stack(Items.EXPERIENCE_BOTTLE, 64));
    }

    private static void mobilityKit(ServerPlayer player) {
        armor(player);
        add(player, enchanted(player, Items.MACE,
                Enchantments.DENSITY, 5, Enchantments.BREACH, 4, Enchantments.WIND_BURST, 3,
                Enchantments.UNBREAKING, 3, Enchantments.MENDING, 1));
        add(player, new ItemStack(CombateSupremo.IMPULSE_HOOK));
        add(player, stack(Items.WIND_CHARGE, 64));
        add(player, stack(Items.TOTEM_OF_UNDYING, 4));
        add(player, stack(Items.ENDER_PEARL, 16));
        add(player, stack(Items.GOLDEN_APPLE, 16));
    }

    private static void armor(ServerPlayer player) {
        add(player, trimArmor(player, enchanted(player, Items.NETHERITE_HELMET,
                Enchantments.PROTECTION, 4, Enchantments.UNBREAKING, 3, Enchantments.MENDING, 1)));
        add(player, trimArmor(player, enchanted(player, Items.NETHERITE_CHESTPLATE,
                Enchantments.PROTECTION, 4, Enchantments.UNBREAKING, 3, Enchantments.MENDING, 1)));
        add(player, trimArmor(player, enchanted(player, Items.NETHERITE_LEGGINGS,
                Enchantments.PROTECTION, 4, Enchantments.UNBREAKING, 3, Enchantments.MENDING, 1)));
        add(player, trimArmor(player, enchanted(player, Items.NETHERITE_BOOTS,
                Enchantments.PROTECTION, 4, Enchantments.FEATHER_FALLING, 4,
                Enchantments.DEPTH_STRIDER, 3, Enchantments.UNBREAKING, 3, Enchantments.MENDING, 1)));
        // The armor is already decorated; kits do not require templates or trim materials.
    }

    private static ItemStack trimArmor(ServerPlayer player, ItemStack stack) {
        var materials = player.registryAccess().lookupOrThrow(Registries.TRIM_MATERIAL);
        var patterns = player.registryAccess().lookupOrThrow(Registries.TRIM_PATTERN);
        var redstone = materials.getOrThrow(TrimMaterials.REDSTONE);
        var spire = patterns.getOrThrow(TrimPatterns.SPIRE);
        stack.set(DataComponents.TRIM, new ArmorTrim(redstone, spire));
        return stack;
    }

    private static ItemStack shield(ServerPlayer player) {
        return enchanted(player, Items.SHIELD, Enchantments.UNBREAKING, 3, Enchantments.MENDING, 1);
    }

    private static ItemStack enchanted(ServerPlayer player, Item item, Object... pairs) {
        ItemStack stack = new ItemStack(item);
        var lookup = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        for (int i = 0; i < pairs.length; i += 2) {
            @SuppressWarnings("unchecked")
            net.minecraft.resources.ResourceKey<Enchantment> key =
                    (net.minecraft.resources.ResourceKey<Enchantment>) pairs[i];
            int level = (Integer) pairs[i + 1];
            stack.enchant(lookup.getOrThrow(key), level);
        }
        return stack;
    }

    private static ItemStack stack(Item item, int count) {
        return new ItemStack(item, count);
    }

    private static void add(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }
}
