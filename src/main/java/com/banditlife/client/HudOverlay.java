package com.banditlife.client;

import com.banditlife.capability.PlayerDataProvider;
import com.banditlife.logic.ClassProgressionManager;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class HudOverlay {
    public static final IGuiOverlay HUD_OVERLAY = (gui, poseStack, partialTick, screenWidth, screenHeight) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        mc.player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
            String clazz = data.getCurrentClass();
            String className = ClassProgressionManager.getClassDisplayName(clazz);
            int rank = data.getRank(clazz);
            int coins = data.getCoins();
            int wanted = data.getWantedLevel();

            String stars = "★".repeat(wanted) + "☆".repeat(5 - wanted);

            poseStack.drawString(mc.font, "§6Клас: §f" + className + " §7(Ранг " + rank + "/5)", 10, 10, 0xFFFFFF);
            poseStack.drawString(mc.font, "§eМонети: §f" + coins + "м", 10, 22, 0xFFFFFF);
            poseStack.drawString(mc.font, "§cРозшук: §4" + stars, 10, 34, 0xFFFFFF);
            poseStack.drawString(mc.font, "§7[G] Класи | [N] Ринок | [V] Скіл | [B] Спільник", 10, 46, 0xAAAAAA);
        });
    };
}
