package com.example.visuals.gui;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;

public final class StartupOverlay {
    private static int ticks;
    private static final int TOTAL_TICKS = 140;

    private StartupOverlay() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && ticks < TOTAL_TICKS) {
                ticks++;
            }
        });

        HudRenderCallback.EVENT.register((context, tickDelta) -> {
            if (ticks >= TOTAL_TICKS) {
                return;
            }
            render(context, MinecraftClient.getInstance());
        });
    }

    private static void render(DrawContext context, MinecraftClient client) {
        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();

        context.fill(0, 0, width, height, 0xC014121B);

        int cardWidth = 300;
        int cardHeight = 92;
        int x = (width - cardWidth) / 2;
        int y = (height - cardHeight) / 2;

        context.fill(x, y, x + cardWidth, y + cardHeight, 0xDE1F1B2D);
        context.fill(x, y + cardHeight - 2, x + cardWidth, y + cardHeight, 0xFF8C67FF);

        float progress = ticks / (float) TOTAL_TICKS;
        int barX = x + 16;
        int barY = y + 56;
        int barW = cardWidth - 32;
        int barH = 10;
        int filled = (int) (barW * progress);

        context.fill(barX, barY, barX + barW, barY + barH, 0x503B3550);
        context.fill(barX, barY, barX + filled, barY + barH, 0xFF9A6BFF);

        context.drawCenteredTextWithShadow(client.textRenderer, Formatting.LIGHT_PURPLE + "PulseAura Loader", x + cardWidth / 2, y + 16, 0xFFFFFF);
        context.drawCenteredTextWithShadow(client.textRenderer, Formatting.GRAY + "Loading visuals...", x + cardWidth / 2, y + 34, 0xE4E4E4);
    }
}
