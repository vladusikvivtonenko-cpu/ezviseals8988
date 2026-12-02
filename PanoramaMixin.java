package com.ezvisuals.mixin;

import com.ezvisuals.MenuBg;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Stops the default Minecraft panorama so our picture is the menu background. */
@Pseudo
@Mixin(targets = "net.minecraft.client.gui.RotatingCubeMapRenderer")
public class PanoramaMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
    private void ez$skip(CallbackInfo ci) {
        if (MenuBg.active()) ci.cancel();
    }
}
