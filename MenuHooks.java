package com.ezvisuals;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Main-menu extras: Alt Manager button and the custom background. */
public final class MenuHooks {
    private MenuHooks() {}

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof TitleScreen || screen instanceof MultiplayerScreen) {
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("Alt Manager"),
                        b -> client.setScreen(new AltScreen(screen))).dimensions(6, 6, 92, 20).build());
                ScreenEvents.afterRender(screen).register((scr, ctx, mx, my, td) ->
                        Draw.text(ctx, "Account: " + AltManager.current(), 8, 30, 0xFFD0D4E0));
            }
            if (client.world == null) {
                ScreenEvents.beforeRender(screen).register((scr, ctx, mx, my, td) -> MenuBg.draw(ctx, scr.width, scr.height));
            }
        });
    }
}
