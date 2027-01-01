package com.banditlife.logic;

import com.banditlife.capability.PlayerData;
import com.banditlife.util.ModItemResolver;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

public class ClassProgressionManager {

    public static int getXpForNextRank(int currentRank) {
        return switch (currentRank) {
            case 1 -> 100;
            case 2 -> 250;
            case 3 -> 500;
            case 4 -> 1000;
            default -> 999999;
        };
    }

    public static void addXp(ServerPlayer player, PlayerData data, int amount) {
        String clazz = data.getCurrentClass();
        int rank = data.getRank(clazz);
        if (rank >= 5) return;

        int newXp = data.getXp(clazz) + amount;
        int needed = getXpForNextRank(rank);

        if (newXp >= needed) {
            newXp -= needed;
            int newRank = rank + 1;
            data.setRank(clazz, newRank);
            data.setXp(clazz, newXp);

            player.sendSystemMessage(Component.literal("§6[Життя Бандита] §aНовий ранг у класі §e" + getClassDisplayName(clazz) + "§a: §lРанг " + newRank + "!"));
            applyClassAttributes(player, data);

            if (newRank == 5) {
                ItemStack artifact = ModItemResolver.createArtifact(clazz);
                if (!player.getInventory().add(artifact)) {
                    player.drop(artifact, false);
                }
                player.sendSystemMessage(Component.literal("§dВи досягли максимального рангу та отримали класовий артефакт!"));
            }
        } else {
            data.setXp(clazz, newXp);
        }
    }

    public static void applyClassAttributes(ServerPlayer player, PlayerData data) {
        String clazz = data.getCurrentClass();
        int rank = data.getRank(clazz);

        double maxHp = switch (clazz) {
            case "PHOENIX" -> 40.0 + (rank * 20.0);
            case "BANDIT" -> 24.0 + (rank * 4.0);
            case "HUNTER" -> 22.0 + (rank * 4.0);
            case "ASSASSIN" -> 20.0 + (rank * 2.0);
            case "PICKPOCKET" -> 20.0 + (rank * 2.0);
            default -> 20.0;
        };

        double speed = switch (clazz) {
            case "ASSASSIN", "PICKPOCKET" -> 0.115 + (rank * 0.005);
            case "HUNTER" -> 0.108 + (rank * 0.003);
            default -> 0.10 + (rank * 0.002);
        };

        double damage = switch (clazz) {
            case "BANDIT" -> 2.0 + (rank * 1.5);
            case "ASSASSIN" -> 1.5 + (rank * 2.0);
            case "HUNTER" -> 1.5 + (rank * 1.2);
            case "PHOENIX" -> 2.0 + (rank * 1.8);
            default -> 1.0 + (rank * 0.5);
        };

        AttributeInstance hpAttr = player.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) {
            hpAttr.setBaseValue(maxHp);
            if (player.getHealth() > maxHp) player.setHealth((float) maxHp);
        }

        AttributeInstance speedAttr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) speedAttr.setBaseValue(speed);

        AttributeInstance dmgAttr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmgAttr != null) dmgAttr.setBaseValue(damage);
    }

    public static String getClassDisplayName(String clazz) {
        return switch (clazz) {
            case "BANDIT" -> "Бандит";
            case "HUNTER" -> "Мисливець";
            case "ASSASSIN" -> "Асасин Короля";
            case "PICKPOCKET" -> "Карманник";
            case "PHOENIX" -> "Фенікс";
            default -> clazz;
        };
    }
}
