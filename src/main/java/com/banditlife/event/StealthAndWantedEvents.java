package com.banditlife.event;

import com.banditlife.capability.PlayerData;
import com.banditlife.capability.PlayerDataProvider;
import com.banditlife.inventory.PickpocketMenu;
import com.banditlife.logic.ClassProgressionManager;
import com.banditlife.network.PacketHandler;
import com.banditlife.network.SyncDataPacket;
import com.banditlife.util.GuardDetector;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.NetworkHooks;

import java.util.List;

public class StealthAndWantedEvents {

    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || event.getHand() != InteractionHand.MAIN_HAND) return;

        if (player.isShiftKeyDown() && event.getTarget() instanceof Villager villager) {
            if (player instanceof ServerPlayer sp) {
                NetworkHooks.openScreen(sp, new SimpleMenuProvider(
                        (id, inv, p) -> new PickpocketMenu(id, inv, villager),
                        Component.literal("Кишені жителя")
                ));
                sp.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
                    ClassProgressionManager.addXp(sp, data, 10);
                    if (sp.level().random.nextFloat() < 0.20f) {
                        data.setWantedLevel(data.getWantedLevel() + 1);
                        sp.sendSystemMessage(Component.literal("§cВас помітили під час кишенькової крадіжки! +1 зірка розшуку."));
                    }
                    PacketHandler.sendToPlayer(new SyncDataPacket(data), sp);
                });
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            LivingEntity target = event.getEntity();
            player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
                Vec3 lookTarget = target.getLookAngle().normalize();
                Vec3 toPlayer = player.position().subtract(target.position()).normalize();
                double dot = lookTarget.dot(toPlayer);

                if (dot < -0.5D) {
                    long now = player.level().getGameTime();
                    boolean isBoss = !target.canChangeDimensions() || target.getMaxHealth() >= 150.0f;

                    if (isBoss) {
                        if (now >= data.getSkillCooldownEnd()) {
                            float bossBonus = target.getMaxHealth() * 0.15f;
                            event.setAmount(event.getAmount() + bossBonus);
                            data.setSkillCooldownEnd(now + 400L);
                            player.sendSystemMessage(Component.literal("§4[Удар у спину по босу] §c-15% HP! (КД 20 сек)"));
                            PacketHandler.sendToPlayer(new SyncDataPacket(data), player);
                        }
                    } else if (data.getCurrentClass().equals("ASSASSIN") || player.isShiftKeyDown()) {
                        event.setAmount(event.getAmount() * 2.0f);
                        player.displayClientMessage(Component.literal("§cКритичний удар у спину! (x2)"), true);
                    }
                }
            });
        }
    }

    @SubscribeEvent
    public void onLivingAttacked(LivingAttackEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ItemStack offhand = player.getOffhandItem();
            if (!offhand.isEmpty() && offhand.hasTag() && offhand.getTag().getBoolean("BanditAutoShield")) {
                if (player.level().random.nextFloat() < 0.35f) {
                    event.setCanceled(true);
                    player.displayClientMessage(Component.literal("§9Авто-Щит відбив удар!"), true);
                }
            }
        }
    }

    @SubscribeEvent
    public void onServerPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        if (player.containerMenu instanceof PickpocketMenu menu) {
            if (!menu.stillValid(player)) {
                player.closeContainer();
            }
        }

        if (player.tickCount % 20 == 0) {
            player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
                long now = player.level().getGameTime();
                boolean inShadow = now < data.getShadowStepEnd();

                if (inShadow) {
                    player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 30, 0, false, false));
                    return;
                }

                if (data.getWantedLevel() > 0) {
                    AABB box = player.getBoundingBox().inflate(18.0D);
                    List<Mob> guards = player.level().getEntitiesOfClass(Mob.class, box, GuardDetector::isKingdomGuard);

                    for (Mob guard : guards) {
                        guard.setTarget(player);
                        if (guard.distanceTo(player) < 2.3D) {
                            handleGuardArrest(player, data);
                            break;
                        }
                    }
                }
            });
        }
    }

    private void handleGuardArrest(ServerPlayer player, PlayerData data) {
        int arrests = data.getArrests() + 1;
        data.setArrests(arrests);
        data.setWantedLevel(0);
        data.setCoins((int) (data.getCoins() * 0.5));

        if (arrests >= 5) {
            player.getInventory().clearContent();
            data.setArrests(0);
            player.sendSystemMessage(Component.literal("§4[Арешт 5/5] §cВаше майно конфісковано за рецидив! Речі в Тайнику Предків уціліли."));
        } else {
            player.sendSystemMessage(Component.literal("§c[Арешт " + arrests + "/5] §eВарта затримала вас та забрала половину монет!"));
        }

        PacketHandler.sendToPlayer(new SyncDataPacket(data), player);
    }
}
