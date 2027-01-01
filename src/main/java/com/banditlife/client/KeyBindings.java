package com.banditlife.client;

import com.banditlife.client.screen.ClassMenuScreen;
import com.banditlife.client.screen.ShopScreen;
import com.banditlife.network.ActionPacket;
import com.banditlife.network.PacketHandler;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(value = Dist.CLIENT)
public class KeyBindings {
    public static final String CATEGORY = "key.categories.banditlife";

    public static final KeyMapping KEY_CLASS_MENU = new KeyMapping("key.banditlife.class_menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);
    public static final KeyMapping KEY_BLACK_MARKET = new KeyMapping("key.banditlife.black_market", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, CATEGORY);
    public static final KeyMapping KEY_ACTIVE_SKILL = new KeyMapping("key.banditlife.active_skill", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY);
    public static final KeyMapping KEY_SUMMON_ALLY = new KeyMapping("key.banditlife.summon_ally", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, CATEGORY);

    public static void register(RegisterKeyMappingsEvent event) {
        event.register(KEY_CLASS_MENU);
        event.register(KEY_BLACK_MARKET);
        event.register(KEY_ACTIVE_SKILL);
        event.register(KEY_SUMMON_ALLY);
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;

        if (KEY_CLASS_MENU.consumeClick()) {
            mc.setScreen(new ClassMenuScreen());
        } else if (KEY_BLACK_MARKET.consumeClick()) {
            mc.setScreen(new ShopScreen());
        } else if (KEY_ACTIVE_SKILL.consumeClick()) {
            PacketHandler.sendToServer(new ActionPacket("USE_SKILL", ""));
        } else if (KEY_SUMMON_ALLY.consumeClick()) {
            PacketHandler.sendToServer(new ActionPacket("SUMMON_ALLY", ""));
        }
    }
}
