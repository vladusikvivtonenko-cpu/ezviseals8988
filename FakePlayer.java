package com.ezvisuals;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.shape.VoxelShape;

import java.util.Random;
import java.util.UUID;

/** A client side dummy player (nobody else sees it) that strafes around you for aim training. */
public final class FakePlayer {
    private FakePlayer() {}

    private static final int ID = -424242;
    private static final Random R = new Random();
    private static OtherClientPlayerEntity dummy;
    private static ClientWorld world;
    private static double ang, dir = 1, wob, jy, vy, gy, kb;
    private static int turnIn, hits, swings;
    private static boolean prevAttack;

    public static boolean isFake(Entity e) {
        return e != null && e == dummy;
    }

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        boolean on = Modules.FAKE.enabled && p != null && mc.world != null;
        if (!on) {
            remove(mc);
            return;
        }
        if (dummy != null && (world != mc.world || dummy.isRemoved())) dummy = null;
        if (dummy == null) spawn(mc, p);
        if (dummy == null) return;
        Module m = Modules.FAKE;

        double dist = m.get("dist").d();
        double sp = 0.22 * m.get("speed").d();
        if (--turnIn <= 0) {
            dir = R.nextBoolean() ? 1 : -1;
            turnIn = 8 + R.nextInt(30);
        }
        wob += 0.09;
        kb *= 0.72;
        double d = Math.max(1.2, dist + Math.sin(wob) * 0.7 + kb);
        ang += dir * sp / Math.max(1.5, d);
        double x = p.getX() + Math.cos(ang) * d;
        double z = p.getZ() + Math.sin(ang) * d;

        // ground height + jumping
        double target = groundY(mc, x, p.getY(), z);
        gy += (target - gy) * 0.5;
        if (m.get("jump").b() && jy == 0 && vy == 0 && R.nextInt(35) == 0) vy = 0.42;
        if (jy > 0 || vy > 0) {
            jy += vy;
            vy = (vy - 0.08) * 0.98;
            if (jy <= 0) { jy = 0; vy = 0; }
        }
        double y = gy + jy;

        // face the player
        double dx = p.getX() - x, dz = p.getZ() - z;
        float yaw = (float) (MathHelper.atan2(dz, dx) * 57.29577951308232) - 90f;
        float pitch = (float) -(MathHelper.atan2(p.getEyeY() - (y + 1.62), Math.sqrt(dx * dx + dz * dz)) * 57.29577951308232);
        dummy.setPosition(x, y, z);
        dummy.setYaw(yaw);
        dummy.setPitch(pitch);
        dummy.setBodyYaw(yaw);
        dummy.setHeadYaw(yaw);
        dummy.prevYaw = yaw;
        dummy.prevPitch = pitch;
        dummy.prevBodyYaw = yaw;
        dummy.prevHeadYaw = yaw;
        gear(m.get("armor").b());

        // hit counter: every left click counts as a swing
        boolean atk = mc.options.attackKey.isPressed() && mc.currentScreen == null;
        if (atk && !prevAttack) {
            swings++;
            report(p);
        }
        prevAttack = atk;
    }

    /** Called from the attack mixin when you hit the dummy. */
    public static void onHit(MinecraftClient mc) {
        if (dummy == null || mc.player == null || mc.world == null) return;
        hits++;
        if (Modules.FAKE.get("kb").b()) kb = 0.9;
        dummy.hurtTime = 10;
        dummy.maxHurtTime = 10;
        mc.world.playSound(mc.player, dummy.getX(), dummy.getY(), dummy.getZ(),
                SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, SoundCategory.PLAYERS, 1f, 1f);
    }

    private static void report(ClientPlayerEntity p) {
        if (!Modules.FAKE.get("count").b()) return;
        int pc = swings > 0 ? Math.round(100f * hits / swings) : 0;
        String s = (Lang.ru() ? "Попадания " : "Hits ") + hits + " / " + swings + "  (" + pc + "%)";
        p.sendMessage(Text.literal(s), true);
    }

    private static void spawn(MinecraftClient mc, ClientPlayerEntity p) {
        world = mc.world;
        dummy = new OtherClientPlayerEntity(world, new GameProfile(UUID.randomUUID(), "Dummy"));
        dummy.setId(ID);
        ang = Math.toRadians(p.getYaw()) + Math.PI / 2;
        dir = 1; wob = 0; jy = 0; vy = 0; kb = 0; turnIn = 0;
        hits = 0; swings = 0; prevAttack = false;
        gy = groundY(mc, p.getX(), p.getY(), p.getZ());
        dummy.setPosition(p.getX() + Math.cos(ang) * 3, gy, p.getZ() + Math.sin(ang) * 3);
        dummy.setHealth(20f);
        gear(Modules.FAKE.get("armor").b());
        world.addEntity(dummy);
    }

    private static void remove(MinecraftClient mc) {
        if (dummy != null && world != null && world == mc.world) {
            world.removeEntity(dummy.getId(), Entity.RemovalReason.DISCARDED);
        }
        dummy = null;
        world = null;
    }

    private static void gear(boolean on) {
        if (dummy == null) return;
        boolean has = !dummy.getEquippedStack(EquipmentSlot.MAINHAND).isEmpty();
        if (has == on) return;
        dummy.equipStack(EquipmentSlot.MAINHAND, on ? new ItemStack(Items.DIAMOND_SWORD) : ItemStack.EMPTY);
        dummy.equipStack(EquipmentSlot.HEAD, on ? new ItemStack(Items.NETHERITE_HELMET) : ItemStack.EMPTY);
        dummy.equipStack(EquipmentSlot.CHEST, on ? new ItemStack(Items.NETHERITE_CHESTPLATE) : ItemStack.EMPTY);
        dummy.equipStack(EquipmentSlot.LEGS, on ? new ItemStack(Items.NETHERITE_LEGGINGS) : ItemStack.EMPTY);
        dummy.equipStack(EquipmentSlot.FEET, on ? new ItemStack(Items.NETHERITE_BOOTS) : ItemStack.EMPTY);
    }

    private static double groundY(MinecraftClient mc, double x, double py, double z) {
        ClientWorld w = mc.world;
        int bx = MathHelper.floor(x), bz = MathHelper.floor(z), by = MathHelper.floor(py) + 2;
        for (int i = 0; i < 10; i++) {
            BlockPos b = new BlockPos(bx, by - i - 1, bz);
            VoxelShape sh = w.getBlockState(b).getCollisionShape(w, b);
            if (!sh.isEmpty()) return b.getY() + sh.getMax(Direction.Axis.Y);
        }
        return py;
    }
}
