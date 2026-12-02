package com.ezvisuals;

import com.ezvisuals.mixin.MinecraftClientAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;

/** Crystal Helper: removes the vanilla click delays for end crystals. It never clicks for you. */
public final class Crystal {
    private Crystal() {}

    public static void tick(MinecraftClient mc, ClientPlayerEntity p) {
        Module m = Modules.CRYSTAL;
        if (!m.enabled || mc.currentScreen != null) return;
        boolean holding = p.getMainHandStack().isOf(Items.END_CRYSTAL) || p.getOffHandStack().isOf(Items.END_CRYSTAL);
        boolean onCrystal = mc.targetedEntity instanceof EndCrystalEntity;
        MinecraftClientAccessor acc = (MinecraftClientAccessor) mc;
        if (holding && m.get("place").b()) acc.ezv$setItemUseCooldown(0);
        if ((holding || onCrystal) && m.get("hit").b()) acc.ezv$setAttackCooldown(0);
    }
}
