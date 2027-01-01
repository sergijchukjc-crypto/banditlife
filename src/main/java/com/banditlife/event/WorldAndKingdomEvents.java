package com.banditlife.event;

import com.banditlife.capability.PlayerData;
import com.banditlife.capability.PlayerDataProvider;
import com.banditlife.logic.ClassProgressionManager;
import com.banditlife.network.PacketHandler;
import com.banditlife.network.SyncDataPacket;
import com.banditlife.util.GuardDetector;
import com.banditlife.util.ModItemResolver;
import com.banditlife.world.ArenaManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class WorldAndKingdomEvents {

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
                ArenaManager.setupInitialLairAndTeleport(player, data);
                ClassProgressionManager.applyClassAttributes(player, data);
                PacketHandler.sendToPlayer(new SyncDataPacket(data), player);
            });
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
                ClassProgressionManager.applyClassAttributes(player, data);
                PacketHandler.sendToPlayer(new SyncDataPacket(data), player);
            });
        }
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (player == null || player.level().isClientSide) return;

        ItemStack tool = player.getMainHandItem();
        if (ModItemResolver.isPickaxe2x2(tool)) {
            Level level = (Level) event.getLevel();
            BlockPos center = event.getPos();
            Direction facing = player.getDirection();

            for (int dx = 0; dx <= 1; dx++) {
                for (int dy = 0; dy <= 1; dy++) {
                    BlockPos target = (facing.getAxis() == Direction.Axis.Z)
                            ? center.offset(dx, dy, 0)
                            : center.offset(0, dy, dx);
                    if (!target.equals(center)) {
                        BlockState state = level.getBlockState(target);
                        if (!state.isAir() && state.getDestroySpeed(level, target) >= 0 && state.getDestroySpeed(level, target) <= 50.0f) {
                            level.destroyBlock(target, true, player);
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || event.getHand() != InteractionHand.MAIN_HAND) return;

        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        ItemStack held = player.getMainHandItem();

        if (state.getBlock() instanceof DoorBlock) {
            if (ModItemResolver.isLockpick(held) || ModItemResolver.isTreasuryKey1(held)) {
                boolean isOpen = state.getValue(DoorBlock.OPEN);
                level.setBlock(pos, state.setValue(DoorBlock.OPEN, !isOpen), 10);
                if (ModItemResolver.isLockpick(held) && level.random.nextFloat() < 0.25f) {
                    held.shrink(1);
                    player.sendSystemMessage(Component.literal("§cВідмичка зламалася під час злому!"));
                } else {
                    player.sendSystemMessage(Component.literal("§aЗамок успішно відкрито!"));
                }
                if (player instanceof ServerPlayer sp) {
                    sp.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
                        ClassProgressionManager.addXp(sp, data, 15);
                        PacketHandler.sendToPlayer(new SyncDataPacket(data), sp);
                    });
                }
                event.setCanceled(true);
            }
        } else if (state.getBlock() instanceof ChestBlock) {
            if (player instanceof ServerPlayer sp) {
                sp.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
                    ClassProgressionManager.addXp(sp, data, 5);
                    PacketHandler.sendToPlayer(new SyncDataPacket(data), sp);
                });
            }
        }
    }

    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;

        ItemStack stack = event.getItemStack();
        if (!stack.isEmpty() && stack.hasTag() && stack.getTag().getBoolean("BanditFakePardon")) {
            if (player instanceof ServerPlayer sp) {
                sp.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
                    if (data.getWantedLevel() > 0) {
                        data.setWantedLevel(0);
                        stack.shrink(1);
                        sp.sendSystemMessage(Component.literal("§dФальшива грамота спрацювала! Усі зірки розшуку знято."));
                        PacketHandler.sendToPlayer(new SyncDataPacket(data), sp);
                    } else {
                        sp.sendSystemMessage(Component.literal("§7У вас зараз немає розшуку."));
                    }
                });
            }
        }
    }

    @SubscribeEvent
    public void onItemFinished(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ItemStack stack = event.getItem();
            if (stack.hasTag()) {
                if (stack.getTag().getBoolean("BanditHasteAle")) {
                    player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 1200, 1));
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 0));
                } else if (stack.getTag().getBoolean("BanditRegenMeat")) {
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 1));
                }
            }
        }
    }

    @SubscribeEvent
    public void onEntityKilled(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            LivingEntity target = event.getEntity();
            player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
                if (GuardDetector.isKingdomGuard(target)) {
                    data.setWantedLevel(data.getWantedLevel() + 1);
                    data.addCoins(35);
                    ClassProgressionManager.addXp(player, data, 30);
                    player.sendSystemMessage(Component.literal("§cВи вбили вартового! Рівень розшуку підвищено!"));

                    if (GuardDetector.isGuardCaptain(target) && player.level().random.nextFloat() < 0.5f) {
                        ItemStack key = ModItemResolver.createBlackMarketItem("TREASURY_KEY_1");
                        target.spawnAtLocation(key);
                        player.sendSystemMessage(Component.literal("§6З Капітана Гвардії випав Ключ від 1-ї Скарбниці!"));
                    }
                } else if (target instanceof Animal && data.getCurrentClass().equals("HUNTER")) {
                    data.addCoins(15);
                    ClassProgressionManager.addXp(player, data, 20);
                } else if (target instanceof Monster) {
                    data.addCoins(10);
                    ClassProgressionManager.addXp(player, data, 15);
                }
                PacketHandler.sendToPlayer(new SyncDataPacket(data), player);
            });
        }
    }
}
