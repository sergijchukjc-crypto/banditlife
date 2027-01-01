package com.banditlife;

import com.banditlife.capability.PlayerData;
import com.banditlife.capability.PlayerDataProvider;
import com.banditlife.client.HudOverlay;
import com.banditlife.client.KeyBindings;
import com.banditlife.event.StealthAndWantedEvents;
import com.banditlife.event.WorldAndKingdomEvents;
import com.banditlife.network.PacketHandler;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;

@Mod(BanditLifeMod.MODID)
public class BanditLifeMod {
    public static final String MODID = "banditlife";
    public static final Logger LOGGER = LoggerFactory.getLogger(BanditLifeMod.class);

    public BanditLifeMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerCaps);

        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new WorldAndKingdomEvents());
        MinecraftForge.EVENT_BUS.register(new StealthAndWantedEvents());
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        PacketHandler.register();
        unlockMaxHealthLimit();
    }

    private void unlockMaxHealthLimit() {
        try {
            if (Attributes.MAX_HEALTH instanceof RangedAttribute ranged) {
                Field maxValueField;
                try {
                    maxValueField = RangedAttribute.class.getDeclaredField("f_22308_");
                } catch (NoSuchFieldException e) {
                    maxValueField = RangedAttribute.class.getDeclaredField("maxValue");
                }
                maxValueField.setAccessible(true);
                maxValueField.setDouble(ranged, 10000.0D);
                LOGGER.info("[BanditLife] Ліміт MAX_HEALTH успішно розблоковано до 10000 HP.");
            }
        } catch (Exception e) {
            LOGGER.warn("[BanditLife] Не вдалося змінити ліміт MAX_HEALTH через рефлексію: {}", e.getMessage());
        }
    }

    private void registerCaps(RegisterCapabilitiesEvent event) {
        event.register(PlayerData.class);
    }

    @SubscribeEvent
    public void onAttachCapabilitiesPlayer(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            if (!event.getObject().getCapability(PlayerDataProvider.PLAYER_DATA).isPresent()) {
                event.addCapability(new ResourceLocation(MODID, "properties"), new PlayerDataProvider());
            }
        }
    }

    @SubscribeEvent
    public void onPlayerCloned(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(oldStore -> {
            event.getEntity().getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(newStore -> {
                newStore.copyFrom(oldStore);
            });
        });
        event.getOriginal().invalidateCaps();
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
            KeyBindings.register(event);
        }

        @SubscribeEvent
        public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("bandit_hud", HudOverlay.HUD_OVERLAY);
        }
    }
}
