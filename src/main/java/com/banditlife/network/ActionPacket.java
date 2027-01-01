package com.banditlife.network;

import com.banditlife.capability.PlayerDataProvider;
import com.banditlife.inventory.AncestralStashMenu;
import com.banditlife.logic.ClassProgressionManager;
import com.banditlife.util.ModItemResolver;
import com.banditlife.world.ArenaManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;

import java.util.function.Supplier;

public class ActionPacket {
    private final String action;
    private final String param;

    public ActionPacket(String action, String param) {
        this.action = action;
        this.param = param;
    }

    public ActionPacket(FriendlyByteBuf buf) {
        this.action = buf.readUtf();
        this.param = buf.readUtf();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeUtf(this.action);
        buf.writeUtf(this.param);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) return;

            player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
                long now = player.level().getGameTime();

                switch (action) {
                    case "SWITCH_CLASS" -> {
                        data.switchClassWithInventory(player, param);
                        ClassProgressionManager.applyClassAttributes(player, data);
                        player.sendSystemMessage(Component.literal("§6[Клас] §aВи обрали клас: §e" + ClassProgressionManager.getClassDisplayName(param)));
                    }
                    case "TP_LAIR" -> ArenaManager.teleportToLair(player, data);
                    case "SET_CAMP" -> ArenaManager.setCampHere(player, data);
                    case "TP_CAMP" -> ArenaManager.teleportToCamp(player, data);
                    case "OPEN_STASH" -> {
                        NetworkHooks.openScreen(player, new SimpleMenuProvider(
                                (id, inv, p) -> new AncestralStashMenu(id, inv, data),
                                Component.literal("Тайник Предків (" + data.getUnlockedStashSlots() + "/8)")
                        ));
                    }
                    case "USE_SKILL" -> {
                        if (now < data.getSkillCooldownEnd()) {
                            long sec = (data.getSkillCooldownEnd() - now) / 20;
                            player.displayClientMessage(Component.literal("§cНавичка перезаряджається: " + sec + "с"), true);
                            return;
                        }
                        String clazz = data.getCurrentClass();
                        switch (clazz) {
                            case "ASSASSIN" -> {
                                data.setShadowStepEnd(now + 200L);
                                data.setSkillCooldownEnd(now + 500L);
                                player.sendSystemMessage(Component.literal("§8[Крок у тінь] §7Ви розчинилися в темряві на 10 секунд!"));
                            }
                            case "BANDIT" -> {
                                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300, 1));
                                data.setSkillCooldownEnd(now + 600L);
                                player.sendSystemMessage(Component.literal("§c[Бойовий клич] §eСила атаки збільшена!"));
                            }
                            case "HUNTER" -> {
                                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 1));
                                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0));
                                data.setSkillCooldownEnd(now + 500L);
                                player.sendSystemMessage(Component.literal("§2[Чуття мисливця] §aШвидкість і нічний зір активовано!"));
                            }
                            case "PICKPOCKET" -> {
                                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 2));
                                data.setSkillCooldownEnd(now + 400L);
                                player.sendSystemMessage(Component.literal("§e[Ривок злодія] §fМаксимальна швидкість втечі!"));
                            }
                            case "PHOENIX" -> {
                                player.heal(player.getMaxHealth() * 0.4f);
                                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 600, 0));
                                data.setSkillCooldownEnd(now + 600L);
                                player.sendSystemMessage(Component.literal("§6[Відродження Фенікса] §cВідновлено 40% здоров'я!"));
                            }
                        }
                    }
                    case "SUMMON_ALLY" -> {
                        if (now < data.getSummonCooldownEnd()) {
                            long sec = (data.getSummonCooldownEnd() - now) / 20;
                            player.displayClientMessage(Component.literal("§cПризов спільника через: " + sec + "с"), true);
                            return;
                        }
                        Vindicator ally = EntityType.VINDICATOR.create(player.level());
                        if (ally != null) {
                            ally.moveTo(player.getX() + 1.5, player.getY(), player.getZ() + 1.5, 0, 0);
                            ally.setCustomName(Component.literal("§6Спільник Бандита"));
                            player.level().addFreshEntity(ally);
                            data.setSummonCooldownEnd(now + 1200L);
                            player.sendSystemMessage(Component.literal("§aВикликано спільника на підмогу!"));
                        }
                    }
                    case "BUY_ITEM" -> {
                        int price = getItemPrice(param);
                        if (price > 0 && data.getCoins() >= price) {
                            ItemStack item = ModItemResolver.createBlackMarketItem(param);
                            if (!item.isEmpty()) {
                                data.addCoins(-price);
                                if (!player.getInventory().add(item)) {
                                    player.drop(item, false);
                                }
                                player.sendSystemMessage(Component.literal("§aКуплено товар на Чорному ринку за §e" + price + "м§a!"));
                            }
                        } else {
                            player.sendSystemMessage(Component.literal("§cНедостатньо монет!"));
                        }
                    }
                    case "BRIBE_GUARD" -> {
                        int bribeCost = Math.max(100, data.getWantedLevel() * 150);
                        if (data.getWantedLevel() <= 0) {
                            player.sendSystemMessage(Component.literal("§7Ви не в розшуку."));
                        } else if (data.getCoins() >= bribeCost) {
                            data.addCoins(-bribeCost);
                            data.setWantedLevel(0);
                            player.sendSystemMessage(Component.literal("§aВи підкупили варту за §e" + bribeCost + "м§a! Розшук знято."));
                        } else {
                            player.sendSystemMessage(Component.literal("§cПотрібно §e" + bribeCost + "м §cдля підкупу варти!"));
                        }
                    }
                    case "FENCE_SELL" -> {
                        int earned = 0;
                        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                            ItemStack st = player.getInventory().getItem(i);
                            if (st.is(Items.EMERALD) || st.is(Items.GOLD_INGOT) || st.is(Items.DIAMOND) || st.is(Items.GOLDEN_APPLE)) {
                                int unitVal = st.is(Items.DIAMOND) ? 60 : (st.is(Items.EMERALD) ? 25 : 35);
                                earned += unitVal * st.getCount();
                                player.getInventory().setItem(i, ItemStack.EMPTY);
                            }
                        }
                        if (earned > 0) {
                            data.addCoins(earned);
                            ClassProgressionManager.addXp(player, data, earned / 5);
                            player.sendSystemMessage(Component.literal("§6[Скупник] §aВи продали крадене на суму §e" + earned + "м§a!"));
                        } else {
                            player.sendSystemMessage(Component.literal("§7У вас немає цінностей для Скупника (смарагди, золото, діаманти, золоті яблука)."));
                        }
                    }
                }

                PacketHandler.sendToPlayer(new SyncDataPacket(data), player);
            });
        });
        return true;
    }

    private int getItemPrice(String id) {
        return switch (id) {
            case "LOCKPICK" -> 50;
            case "REGEN_MEAT" -> 80;
            case "HASTE_ALE" -> 120;
            case "LOOT_BAG" -> 200;
            case "STEALTH_CLOAK" -> 300;
            case "AUTO_SHIELD" -> 350;
            case "HEAVY_CROSSBOW" -> 450;
            case "PICKAXE_2X2" -> 500;
            case "FAKE_PARDON" -> 1000;
            default -> -1;
        };
    }
}
