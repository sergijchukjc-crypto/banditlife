package com.banditlife.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantments;

public class ModItemResolver {

    public static ItemStack createArtifact(String clazz) {
        ItemStack nugget = new ItemStack(Items.GOLD_NUGGET);
        CompoundTag tag = nugget.getOrCreateTag();
        tag.putBoolean("BanditArtifact", true);
        tag.putString("ArtifactClass", clazz);

        String title = switch (clazz) {
            case "BANDIT" -> "§6[Артефакт] Печатка Отамана";
            case "HUNTER" -> "§2[Артефакт] Ікло Альфа-Звіра";
            case "ASSASSIN" -> "§4[Артефакт] Клинок Тіні Короля";
            case "PICKPOCKET" -> "§e[Артефакт] Відмичка Легенд";
            case "PHOENIX" -> "§c[Артефакт] Перо Безсмертного Фенікса";
            default -> "§6[Артефакт] Стародавня Реліквія";
        };
        nugget.setHoverName(Component.literal(title));
        return nugget;
    }

    public static boolean isArtifact(ItemStack stack) {
        if (stack.isEmpty()) return false;
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean("BanditArtifact");
    }

    public static ItemStack createBlackMarketItem(String id) {
        return switch (id) {
            case "PICKAXE_2X2" -> {
                ItemStack stack = new ItemStack(Items.IRON_PICKAXE);
                stack.getOrCreateTag().putBoolean("BanditPickaxe2x2", true);
                stack.setHoverName(Component.literal("§bКирка Зломщика (2x2 блоки)"));
                stack.enchant(Enchantments.BLOCK_EFFICIENCY, 3);
                yield stack;
            }
            case "LOOT_BAG" -> {
                ItemStack stack = new ItemStack(Items.BUNDLE);
                stack.getOrCreateTag().putBoolean("BanditLootBag", true);
                stack.setHoverName(Component.literal("§6Сумка Контрабандиста"));
                yield stack;
            }
            case "AUTO_SHIELD" -> {
                ItemStack stack = new ItemStack(Items.SHIELD);
                stack.getOrCreateTag().putBoolean("BanditAutoShield", true);
                stack.setHoverName(Component.literal("§9Авто-Щит Найманця"));
                yield stack;
            }
            case "STEALTH_CLOAK" -> {
                ItemStack stack = new ItemStack(Items.LEATHER_CHESTPLATE);
                stack.getOrCreateTag().putBoolean("BanditStealthCloak", true);
                stack.setHoverName(Component.literal("§8Плащ Тіней (+Скритність)"));
                yield stack;
            }
            case "HEAVY_CROSSBOW" -> {
                ItemStack stack = new ItemStack(Items.CROSSBOW);
                stack.enchant(Enchantments.QUICK_CHARGE, 3);
                stack.enchant(Enchantments.PIERCING, 2);
                stack.setHoverName(Component.literal("§cАрбалет Безшумного Стрільця"));
                yield stack;
            }
            case "HASTE_ALE" -> {
                ItemStack stack = new ItemStack(Items.POTION);
                PotionUtils.setPotion(stack, Potions.SWIFTNESS);
                stack.getOrCreateTag().putBoolean("BanditHasteAle", true);
                stack.setHoverName(Component.literal("§eХмільний Ель Швидкості Атаки"));
                yield stack;
            }
            case "REGEN_MEAT" -> {
                ItemStack stack = new ItemStack(Items.COOKED_BEEF, 4);
                stack.getOrCreateTag().putBoolean("BanditRegenMeat", true);
                stack.setHoverName(Component.literal("§aВ'ялене М'ясо Регенерації"));
                yield stack;
            }
            case "FAKE_PARDON" -> {
                ItemStack stack = new ItemStack(Items.PAPER);
                stack.getOrCreateTag().putBoolean("BanditFakePardon", true);
                stack.setHoverName(Component.literal("§dФальшива Королівська Грамота"));
                yield stack;
            }
            case "LOCKPICK" -> {
                ItemStack stack = new ItemStack(Items.TRIPWIRE_HOOK, 3);
                stack.getOrCreateTag().putBoolean("BanditLockpick", true);
                stack.setHoverName(Component.literal("§7Злодійська Відмичка"));
                yield stack;
            }
            case "TREASURY_KEY_1" -> {
                ItemStack stack = new ItemStack(Items.GOLD_INGOT);
                stack.getOrCreateTag().putBoolean("TreasuryKey1", true);
                stack.setHoverName(Component.literal("§6Ключ від 1-ї Скарбниці Королівства"));
                yield stack;
            }
            default -> ItemStack.EMPTY;
        };
    }

    public static boolean isPickaxe2x2(ItemStack stack) {
        return !stack.isEmpty() && stack.hasTag() && stack.getTag().getBoolean("BanditPickaxe2x2");
    }

    public static boolean isLockpick(ItemStack stack) {
        return !stack.isEmpty() && stack.hasTag() && stack.getTag().getBoolean("BanditLockpick");
    }

    public static boolean isTreasuryKey1(ItemStack stack) {
        return !stack.isEmpty() && stack.hasTag() && stack.getTag().getBoolean("TreasuryKey1");
    }
}
