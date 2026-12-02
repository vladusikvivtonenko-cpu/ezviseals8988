package com.ezvisuals.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MinecraftClient.class)
public interface MinecraftClientAccessor {
    @Accessor("itemUseCooldown")
    void ezv$setItemUseCooldown(int value);

    @Accessor("attackCooldown")
    void ezv$setAttackCooldown(int value);

    @Mutable
    @Accessor("session")
    void ezv$setSession(Session session);
}
