package com.ezvisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Trails: transparent angel / devil wings on your back (third person) and a trail of sparkles they leave behind.
 * Every wing is a mesh of NON-overlapping triangles drawn through {@link Raster}, so the translucent wings are
 * clean (no double-blended seams) and are projected with the exact projection matrix of the world.
 */
public final class Trails {
    private Trails() {}

    private static final Random RND = new Random();
    private static long lastNs;
    private static double phase, amp = 0.1, freq = 0.8, spawnAcc;

    private static final class Spark {
        double x, y, z, vx, vy, vz, life;
        long born;
        int col;
    }
    private static final List<Spark> SPARKS = new ArrayList<>();

    // ---------------- wing placement ----------------
    private static final class W {
        MinecraftClient mc;
        Vec3d o;
        double rx, rz, fx, fz, cosP, sinP, cosL, sinL, rise;
        int side, s;

        Vec3d at(double u, double v) {
            double lat = side * u * cosP;
            double back = -u * sinP + v * sinL;
            double vy = v * cosL + u * rise;
            return new Vec3d(o.x + rx * lat + fx * back, o.y + vy, o.z + rz * lat + fz * back);
        }

        double[] sp(double u, double v) {
            double[] q = Proj.projF(mc, at(u, v));
            if (q == null) return null;
            q[0] *= s;
            q[1] *= s;
            return q;
        }
    }

    // ---------------- colors ----------------
    /** rgb (alpha 255) for the wing: kind 0 = angel, 1 = devil; f = 0 near the body .. 1 at the tip. */
    private static int pal(int mode, int kind, float f) {
        f = Math.max(0f, Math.min(1f, f));
        switch (mode) {
            case 1: return Draw.lerp(Theme.cur().accent, Theme.cur().accent2, f) | 0xFF000000;
            case 2: return Draw.lerp(0xFFFFFFFF, 0xFFD8E2F5, f);
            case 3: return Draw.lerp(0xFFFF6A6A, 0xFFB01830, f);
            case 4: {
                float h = ((System.currentTimeMillis() % 5000L) / 5000f + f * 0.25f) % 1f;
                return 0xFF000000 | MathHelper.hsvToRgb(h, 0.55f, 1f);
            }
            default:
                if (kind == 0) return Draw.lerp(0xFFFFF3D2, 0xFFBEE3FF, f);
                return Draw.lerp(0xFF5E0C1A, 0xFFE02A3E, f);
        }
    }

    private static int shade(int col, float k) {
        int r = Math.min(255, (int) (((col >> 16) & 255) * k));
        int g = Math.min(255, (int) (((col >> 8) & 255) * k));
        int b = Math.min(255, (int) ((col & 255) * k));
        return (col & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    private static int withA(int rgb, double a) {
        return Draw.alpha(rgb, (int) Math.max(0, Math.min(255, a)));
    }

    // ---------------- main ----------------
    public static void render(DrawContext c, MinecraftClient mc, float td) {
        Module m = Modules.TRAILS;
        ClientPlayerEntity p = mc.player;
        if (!m.enabled || p == null || mc.world == null) { SPARKS.clear(); lastNs = 0; return; }

        long nowNs = System.nanoTime();
        double dt = lastNs == 0 ? 0.016 : Math.max(0.0, Math.min(0.1, (nowNs - lastNs) / 1e9));
        lastNs = nowNs;

        // animation state: calm when standing, faster when walking, strong in the air
        double hs = Math.sqrt(p.getVelocity().x * p.getVelocity().x + p.getVelocity().z * p.getVelocity().z);
        boolean air = !p.isOnGround() && !p.isTouchingWater();
        double tAmp = air ? 0.42 : hs > 0.05 ? 0.17 : (m.get("idle").b() ? 0.09 : 0.015);
        double tFreq = air ? 2.6 : hs > 0.05 ? 1.2 : 0.7;
        double k = Math.min(1.0, dt * 6.0);
        amp += (tAmp - amp) * k;
        freq += (tFreq - freq) * k;
        phase += dt * freq * m.get("speed").d() * Math.PI * 2.0;
        double flap = Math.sin(phase) * amp;

        int s = (int) Math.max(1, Math.min(4, Math.round(mc.getWindow().getScaleFactor())));
        int sw = mc.getWindow().getScaledWidth(), sh = mc.getWindow().getScaledHeight();
        MatrixStack ms = c.getMatrices();
        ms.push();
        ms.scale(1f / s, 1f / s, 1f);
        Raster r = new Raster((x0, y0, x1, y1, col) -> c.fill(x0, y0, x1, y1, col), sw * s, sh * s);
        try {
            boolean show = !mc.options.getPerspective().isFirstPerson() && !p.isInvisible() && !p.isSleeping()
                    && !p.isFallFlying() && !p.isSwimming();
            Vec3d pos = p.getLerpedPos(td);
            double yaw = Math.toRadians(lerpAngle(td, p.prevBodyYaw, p.bodyYaw));
            double rx = -Math.cos(yaw), rz = -Math.sin(yaw), fx = -Math.sin(yaw), fz = Math.cos(yaw);
            boolean sneak = p.isSneaking();
            int style = m.get("style").i();
            int cmode = m.get("color").i();
            double alpha = m.get("alpha").d() * 2.55;
            double size = m.get("size").d();

            W[] ws = new W[2];
            for (int i = 0; i < 2; i++) {
                W w = new W();
                w.mc = mc; w.s = s; w.side = i == 0 ? 1 : -1;
                double psi = Math.toRadians(34.0) + flap;
                w.cosP = Math.cos(psi); w.sinP = Math.sin(psi);
                double lean = sneak ? 0.45 : 0.0;
                w.cosL = Math.cos(lean); w.sinL = Math.sin(lean);
                w.rise = 0.16;
                double h = sneak ? 1.08 : 1.28, back = sneak ? -0.30 : -0.17;
                w.o = new Vec3d(pos.x + fx * back, pos.y + h, pos.z + fz * back);
                w.rx = rx; w.rz = rz; w.fx = fx; w.fz = fz;
                ws[i] = w;
            }

            if (show) {
                // when the camera looks at the player's chest, the body hides the middle of the wings
                Vec3d toCam = mc.gameRenderer.getCamera().getPos().subtract(pos);
                if (toCam.x * fx + toCam.z * fz > 0.15) bodyOcclusion(r, ws[0], s, pos, rx, rz, fx, fz);
                for (int i = 0; i < 2; i++) {
                    boolean angel = style == 0 || (style == 2 && i == 1);   // style 2: angel on the left, devil on the right
                    if (angel) angel(r, ws[i], alpha, cmode, size);
                    else devil(r, ws[i], alpha, cmode, size);
                }
                r.clearOcclusion();
            }

            // sparkle trail
            if (m.get("sparks").b()) {
                if (show) {
                    spawnAcc += dt * (air ? 26 : hs > 0.05 ? 16 : 6);
                    while (spawnAcc >= 1.0 && SPARKS.size() < 90) {
                        spawnAcc -= 1.0;
                        W w = ws[RND.nextInt(2)];
                        boolean ang = style == 0 || (style == 2 && w.side == -1);
                        double a = Math.toRadians(-40 + RND.nextDouble() * 110);
                        double rr = (ang ? 0.7 + RND.nextDouble() * 0.7 : 0.6 + RND.nextDouble() * 1.0) * size;
                        Spark sp = new Spark();
                        Vec3d at = w.at(Math.cos(a) * rr, Math.sin(a) * rr);
                        sp.x = at.x; sp.y = at.y; sp.z = at.z;
                        sp.vx = (RND.nextDouble() - 0.5) * 0.12; sp.vz = (RND.nextDouble() - 0.5) * 0.12;
                        sp.vy = -0.18 - RND.nextDouble() * 0.22;
                        sp.life = 1200 + RND.nextInt(1200);
                        sp.born = System.currentTimeMillis();
                        sp.col = ang ? pal(cmode, 0, RND.nextFloat()) : pal(cmode, 1, 0.5f + RND.nextFloat() * 0.5f);
                        SPARKS.add(sp);
                    }
                }
                sparks(r, mc, s, alpha);
            } else SPARKS.clear();
        } finally {
            ms.pop();
        }
    }

    private static double lerpAngle(float d, float a, float b) {
        float diff = MathHelper.wrapDegrees(b - a);
        return a + diff * d;
    }

    private static void bodyOcclusion(Raster r, W w, int s, Vec3d pos, double rx, double rz, double fx, double fz) {
        double minX = 1e9, minY = 1e9, maxX = -1e9, maxY = -1e9;
        for (int i = 0; i < 8; i++) {
            double lx = (i & 1) == 0 ? -0.3 : 0.3, y = (i & 2) == 0 ? 0.0 : 1.8, lz = (i & 4) == 0 ? -0.18 : 0.18;
            Vec3d v = new Vec3d(pos.x + rx * lx + fx * lz, pos.y + y, pos.z + rz * lx + fz * lz);
            double[] q = Proj.projF(w.mc, v);
            if (q == null) return;
            minX = Math.min(minX, q[0] * s); maxX = Math.max(maxX, q[0] * s);
            minY = Math.min(minY, q[1] * s); maxY = Math.max(maxY, q[1] * s);
        }
        double sx = (maxX - minX) * 0.06, sy = (maxY - minY) * 0.03;
        r.occlude((int) Math.ceil(minX + sx), (int) Math.ceil(minY + sy), (int) Math.floor(maxX - sx), (int) Math.floor(maxY - sy));
    }

    // ---------------- angel wing ----------------
    private static void angel(Raster r, W w, double alpha, int cmode, double size) {
        final int N = 11;
        final double A0 = Math.toRadians(-40), A1 = Math.toRadians(74);
        final double da = (A1 - A0) / (N - 1), tanH = Math.tan(da / 2), droop = 0.12;
        final double[] T = {0, 0.28, 0.56, 0.8, 0.93, 0.99};
        final double[] WK = {1.0, 0.99, 0.95, 0.86, 0.68, 0.38};
        for (int i = 0; i < N; i++) {
            double a = A0 + da * i, deg = Math.toDegrees(a);
            double bump = Math.exp(-Math.pow((deg - 28.0) / 48.0, 2));
            double L = (0.5 + 1.0 * bump) * size, rc = L * 0.36;
            double dx = Math.cos(a), dy = Math.sin(a);
            float tone = (i % 2 == 0) ? 1.0f : 0.94f;

            // covert band (short feathers near the spine): two flat steps
            double[] cr = {0, rc * 0.5, rc};
            double[][] cl = new double[3][], cR = new double[3][];
            for (int k = 0; k < 3; k++) {
                double rr = cr[k];
                double cx = dx * rr, cy = dy * rr - droop * rr * rr;
                double tx = dx, ty = dy - 2 * droop * rr, tl = Math.hypot(tx, ty);
                double px = -ty / tl, py = tx / tl, hw = rr * tanH * 0.93;
                cl[k] = w.sp(cx + px * hw, cy + py * hw);
                cR[k] = w.sp(cx - px * hw, cy - py * hw);
            }
            double[] o = w.sp(0, 0);
            int c1 = withA(shade(Draw.lerp(pal(cmode, 0, 0f), 0xFFFFFFFF, 0.35f), tone), alpha * 0.95);
            int c2 = withA(shade(Draw.lerp(pal(cmode, 0, 0.12f), 0xFFFFFFFF, 0.25f), tone), alpha * 0.92);
            if (o != null && cl[1] != null && cR[1] != null) r.tri(o[0], o[1], cl[1][0], cl[1][1], cR[1][0], cR[1][1], c1);
            if (cl[1] != null && cR[1] != null && cl[2] != null && cR[2] != null)
                r.quad(cl[1][0], cl[1][1], cR[1][0], cR[1][1], cR[2][0], cR[2][1], cl[2][0], cl[2][1], c2);

            // primary feather: rounded, tapered, slightly drooping
            double[][] pl = new double[T.length][], pr = new double[T.length][];
            double[] pc = new double[T.length];
            for (int k = 0; k < T.length; k++) {
                double rr = rc + (L - rc) * T[k];
                double cx = dx * rr, cy = dy * rr - droop * rr * rr;
                double tx = dx, ty = dy - 2 * droop * rr, tl = Math.hypot(tx, ty);
                double px = -ty / tl, py = tx / tl;
                double hw = rr * tanH * 0.84 * WK[k] * (1.0 - 0.15 * T[k]);
                pl[k] = w.sp(cx + px * hw, cy + py * hw);
                pr[k] = w.sp(cx - px * hw, cy - py * hw);
                pc[k] = rr;
            }
            double tr = L * 1.02;
            double[] tip = w.sp(dx * tr, dy * tr - droop * tr * tr);
            for (int k = 0; k + 1 < T.length; k++) {
                if (pl[k] == null || pr[k] == null || pl[k + 1] == null || pr[k + 1] == null) continue;
                float f = (float) ((pc[k] + pc[k + 1]) * 0.5 / (1.35 * size));
                double fade = 0.92 - 0.38 * T[k];
                int col = withA(shade(pal(cmode, 0, f), tone), alpha * fade);
                r.quad(pl[k][0], pl[k][1], pr[k][0], pr[k][1], pr[k + 1][0], pr[k + 1][1], pl[k + 1][0], pl[k + 1][1], col);
            }
            int last = T.length - 1;
            if (tip != null && pl[last] != null && pr[last] != null) {
                int col = withA(shade(pal(cmode, 0, 1f), tone), alpha * 0.5);
                r.tri(pl[last][0], pl[last][1], pr[last][0], pr[last][1], tip[0], tip[1], col);
            }
        }
    }

    // ---------------- devil wing ----------------
    private static final double[][] DT = {{1.35, 1.45}, {1.75, 0.78}, {1.55, 0.05}, {1.0, -0.62}};
    private static final double[] DR = {0, 0}, DE = {0.45, 0.55}, DW = {0.95, 0.85}, DB = {0.12, -0.55};

    private static double[] sc(double[] p, double k) { return new double[]{p[0] * k, p[1] * k}; }

    private static void dtri(Raster r, W w, double[] a, double[] b, double[] c, double k, int col) {
        double[] p = w.sp(a[0] * k, a[1] * k), q = w.sp(b[0] * k, b[1] * k), t = w.sp(c[0] * k, c[1] * k);
        if (p == null || q == null || t == null) return;
        r.tri(p[0], p[1], q[0], q[1], t[0], t[1], col);
    }

    private static double[] mid(double[] a, double[] b, double[] pull, double amt) {
        double mx = (a[0] + b[0]) * 0.5, my = (a[1] + b[1]) * 0.5;
        return new double[]{mx + (pull[0] - mx) * amt, my + (pull[1] - my) * amt};
    }

    /** Thin bone: quad that tapers from width w0 at a to w1 at b. */
    private static void bone(Raster r, W w, double[] a, double[] b, double w0, double w1, double k, int col) {
        double dx = b[0] - a[0], dy = b[1] - a[1], l = Math.hypot(dx, dy);
        if (l < 1e-6) return;
        double px = -dy / l, py = dx / l;
        double[] a1 = w.sp((a[0] + px * w0) * k, (a[1] + py * w0) * k), a2 = w.sp((a[0] - px * w0) * k, (a[1] - py * w0) * k);
        double[] b1 = w.sp((b[0] + px * w1) * k, (b[1] + py * w1) * k), b2 = w.sp((b[0] - px * w1) * k, (b[1] - py * w1) * k);
        if (a1 == null || a2 == null || b1 == null || b2 == null) return;
        r.quad(a1[0], a1[1], a2[0], a2[1], b2[0], b2[1], b1[0], b1[1], col);
    }

    private static void devil(Raster r, W w, double alpha, int cmode, double size) {
        double k = size * 0.8;
        double[] T1 = DT[0], T2 = DT[1], T3 = DT[2], T4 = DT[3];
        double[] M12 = mid(T1, T2, DW, 0.34), M23 = mid(T2, T3, DW, 0.34), M34 = mid(T3, T4, DW, 0.34);
        double[] Mb = mid(T4, DB, DR, 0.2);
        double[][][] tris = {
                {DW, T1, M12}, {DW, M12, T2}, {DW, T2, M23}, {DW, M23, T3}, {DW, T3, M34}, {DW, M34, T4},
                {DR, DE, DW}, {DR, DW, T4}, {DR, T4, Mb}, {DR, Mb, DB}
        };
        for (double[][] t : tris) {
            double cx = (t[0][0] + t[1][0] + t[2][0]) / 3.0, cy = (t[0][1] + t[1][1] + t[2][1]) / 3.0;
            float f = (float) (Math.hypot(cx, cy) / 1.9);
            int col = withA(pal(cmode, 1, f), alpha * (0.78 + 0.2 * Math.min(1f, f)));
            dtri(r, w, t[0], t[1], t[2], k, col);
        }
        int bc = withA(cmode == 0 ? 0xFF16050B : shade(pal(cmode, 1, 0f), 0.35f), Math.min(255, alpha * 1.45));
        bone(r, w, DR, DE, 0.055, 0.05, k, bc);
        bone(r, w, DE, DW, 0.05, 0.045, k, bc);
        for (double[] t : DT) bone(r, w, DW, t, 0.04, 0.012, k, bc);
        dtri(r, w, new double[]{0.90, 0.86}, new double[]{1.0, 0.82}, new double[]{0.99, 1.14}, k, bc);   // thumb claw
    }

    // ---------------- sparkles ----------------
    private static void sparks(Raster r, MinecraftClient mc, int s, double alpha) {
        long now = System.currentTimeMillis();
        for (int i = SPARKS.size() - 1; i >= 0; i--) {
            Spark sp = SPARKS.get(i);
            double age = now - sp.born;
            if (age >= sp.life) { SPARKS.remove(i); continue; }
            double t = age / sp.life, sec = age / 1000.0;
            Vec3d p = new Vec3d(sp.x + sp.vx * sec, sp.y + sp.vy * sec, sp.z + sp.vz * sec);
            double[] q = Proj.projF(mc, p);
            if (q == null) continue;
            int a = (int) (Math.min(255, alpha * 1.3) * Math.sin(Math.PI * t));
            if (a < 6) continue;
            int x = (int) Math.round(q[0] * s), y = (int) Math.round(q[1] * s), z = Math.max(1, s);
            r.rect(x - z, y - z, x + z, y + z, Draw.alpha(sp.col, a));
            r.rect(x - z * 2, y, x + z * 2, y + 1, Draw.alpha(sp.col, a / 2));
            r.rect(x, y - z * 2, x + 1, y + z * 2, Draw.alpha(sp.col, a / 2));
        }
    }
}
