package com.hexasafio;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Puente publico para los mixins (MenuUi es privado al paquete). */
public final class MenuUiAccess {
    private MenuUiAccess() {}

    public static void drawOptionsBackground(DrawContext ctx, MinecraftClient mc) {
        MenuUi.drawCover(ctx, mc, MenuUi.OPTIONS_BG, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight());
    }
}
