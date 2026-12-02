package com.ezvisuals.mixin;

import com.ezvisuals.Proj;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Remembers the projection matrix of the world pass so wings / GPS line up exactly with the game picture. */
@Mixin(value = GameRenderer.class, priority = 1500)
public class ProjCaptureMixin {
    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"), require = 0)
    private void ez$capture(CallbackInfoReturnable<Matrix4f> cir) {
        Proj.capture(cir.getReturnValue());
    }
}
