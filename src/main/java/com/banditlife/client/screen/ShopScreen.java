package com.banditlife.client.screen;

import com.banditlife.capability.PlayerDataProvider;
import com.banditlife.network.ActionPacket;
import com.banditlife.network.PacketHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ShopScreen extends Screen {

    public ShopScreen() {
        super(Component.literal("Чорний Ринок та Скупник"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int y = 42;

        addShopButton(centerX - 165, y, "Відмичка (3 шт) - 50м", "LOCKPICK");
        addShopButton(centerX + 5, y, "М'ясо регену - 80м", "REGEN_MEAT");

        addShopButton(centerX - 165, y + 23, "Ель шв. атаки - 120м", "HASTE_ALE");
        addShopButton(centerX + 5, y + 23, "Сумка луту - 200м", "LOOT_BAG");

        addShopButton(centerX - 165, y + 46, "Плащ тіней - 300м", "STEALTH_CLOAK");
        addShopButton(centerX + 5, y + 46, "Авто-Щит - 350м", "AUTO_SHIELD");

        addShopButton(centerX - 165, y + 69, "Арбалет - 450м", "HEAVY_CROSSBOW");
        addShopButton(centerX + 5, y + 69, "Кирка 2x2 - 500м", "PICKAXE_2X2");

        this.addRenderableWidget(Button.builder(Component.literal("§dФальшива грамота (зняти розшук) - 1000м"), btn -> {
            PacketHandler.sendToServer(new ActionPacket("BUY_ITEM", "FAKE_PARDON"));
        }).bounds(centerX - 165, y + 95, 330, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("§cПідкупити варту"), btn -> {
            PacketHandler.sendToServer(new ActionPacket("BRIBE_GUARD", ""));
        }).bounds(centerX - 165, y + 122, 160, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("§6Скупник (продати цінності)"), btn -> {
            PacketHandler.sendToServer(new ActionPacket("FENCE_SELL", ""));
        }).bounds(centerX + 5, y + 122, 160, 20).build());
    }

    private void addShopButton(int x, int y, String label, String itemId) {
        this.addRenderableWidget(Button.builder(Component.literal(label), btn -> {
            PacketHandler.sendToServer(new ActionPacket("BUY_ITEM", itemId));
        }).bounds(x, y, 160, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.drawCenteredString(this.font, "§8§lЧОРНИЙ РИНОК • ПІДКУП ВАРТИ • СКУПНИК", this.width / 2, 14, 0xFFFFFF);

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
                graphics.drawCenteredString(this.font, "§eВаш баланс: §f" + data.getCoins() + "м §7| §cРозшук: §f" + data.getWantedLevel() + "★", this.width / 2, 27, 0xFFD700);
            });
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
