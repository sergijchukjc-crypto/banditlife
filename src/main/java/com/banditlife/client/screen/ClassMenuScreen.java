package com.banditlife.client.screen;

import com.banditlife.capability.PlayerDataProvider;
import com.banditlife.logic.ClassProgressionManager;
import com.banditlife.network.ActionPacket;
import com.banditlife.network.PacketHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ClassMenuScreen extends Screen {

    public ClassMenuScreen() {
        super(Component.literal("Меню Класів та Лігва"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = 45;

        String[] classes = {"BANDIT", "HUNTER", "ASSASSIN", "PICKPOCKET", "PHOENIX"};
        for (int i = 0; i < classes.length; i++) {
            final String clazz = classes[i];
            String label = ClassProgressionManager.getClassDisplayName(clazz);
            this.addRenderableWidget(Button.builder(Component.literal("Обрати: " + label), btn -> {
                PacketHandler.sendToServer(new ActionPacket("SWITCH_CLASS", clazz));
                this.onClose();
            }).bounds(centerX - 110, startY + i * 24, 220, 20).build());
        }

        int utilY = startY + 135;
        this.addRenderableWidget(Button.builder(Component.literal("§6Телепорт у Лігво"), btn -> {
            PacketHandler.sendToServer(new ActionPacket("TP_LAIR", ""));
            this.onClose();
        }).bounds(centerX - 110, utilY, 105, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("§dТайник Предків"), btn -> {
            PacketHandler.sendToServer(new ActionPacket("OPEN_STASH", ""));
        }).bounds(centerX + 5, utilY, 105, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("§eПоставити Привал"), btn -> {
            PacketHandler.sendToServer(new ActionPacket("SET_CAMP", ""));
            this.onClose();
        }).bounds(centerX - 110, utilY + 24, 105, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("§aНа Привал"), btn -> {
            PacketHandler.sendToServer(new ActionPacket("TP_CAMP", ""));
            this.onClose();
        }).bounds(centerX + 5, utilY + 24, 105, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.drawCenteredString(this.font, "§6§lЖИТТЯ БАНДИТА — ВИБІР КЛАСУ ТА БАЗИ", this.width / 2, 15, 0xFFFFFF);

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
                String cur = ClassProgressionManager.getClassDisplayName(data.getCurrentClass());
                int rank = data.getRank(data.getCurrentClass());
                graphics.drawCenteredString(this.font, "§7Поточний клас: §e" + cur + " §7| Ранг: §a" + rank + "/5 §7| Слотів тайника: §d" + data.getUnlockedStashSlots() + "/8", this.width / 2, 28, 0xCCCCCC);
            });
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
