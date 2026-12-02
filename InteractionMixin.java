package com.ezvisuals.mixin;

import com.ezvisuals.FakePlayer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public class InteractionMixin {
    /** Hits on the Fake Player stay on your screen: nothing is sent to the server. */
    @Inject(method = "attackEntity", at = @At("HEAD"), cancellable = true, require = 0)
    private void ezv$attack(PlayerEntity player, Entity target, CallbackInfo ci) {
        if (FakePlayer.isFake(target)) {
            FakePlayer.onHit(MinecraftClient.getInstance());
            ci.cancel();
        }
    }
}
