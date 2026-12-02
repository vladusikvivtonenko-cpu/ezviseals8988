package com.ezvisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Menu background: our picture instead of the default panorama. */
public final class MenuBg {
    private MenuBg() {}

    private static final Identifier TEX = Identifier.of("ezvisuals", "textures/gui/menu_bg.png");
    private static final int TW = 1234, TH = 686;

    /** True while the picture replaces the panorama (menus outside of a world only). */
    public static boolean active() {
        return Modules.MENUBG.enabled && MinecraftClient.getInstance().world == null;
    }

    public static void draw(DrawContext c, int sw, int sh) {
        if (!active()) return;
        float k = Math.max(sw / (float) TW, sh / (float) TH);
        MatrixStack ms = c.getMatrices();
        ms.push();
        ms.translate((sw - TW * k) / 2f, (sh - TH * k) / 2f, 0f);
        ms.scale(k, k, 1f);
        c.drawTexture(RenderLayer::getGuiTextured, TEX, 0, 0, 0f, 0f, TW, TH, TW, TH);
        ms.pop();
        int dim = (int) (Modules.MENUBG.get("dim").d() * 2.55);
        if (dim > 0) c.fill(0, 0, sw, sh, dim << 24);
    }
}
