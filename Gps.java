package com.ezvisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

import java.util.function.Consumer;

/** Built-in GPS: .gps set <x> <z> | <x> <y> <z>, .gps delete. World marker + beam + edge arrow + top compass. */
public final class Gps {
    private Gps() {}

    private static boolean has;
    private static double wx, wy = Double.NaN, wz;
    private static String dim = "";

    public static boolean has() { return has; }

    public static void set(MinecraftClient mc, double x, double y, double z) {
        wx = x; wy = y; wz = z;
        dim = mc.world != null ? mc.world.getRegistryKey().getValue().toString() : "";
        has = true;
        if (!Modules.GPS.enabled) Modules.GPS.enabled = true;
    }

    public static void clear() { has = false; }

    public static String describe() {
        return Double.isNaN(wy) ? fmt(wx) + " " + fmt(wz) : fmt(wx) + " " + fmt((int) Math.floor(wy)) + " " + fmt(wz);
    }

    private static String fmt(double v) {
        return v == Math.rint(v) ? Long.toString((long) v) : String.format(java.util.Locale.ROOT, "%.1f", v);
    }

    public static String distText(double d) {
        return d >= 1000 ? String.format(java.util.Locale.ROOT, "%.1fkm", d / 1000.0) : Math.round(d) + "m";
    }

    private static int col(float f) {
        int mode = Modules.GPS.get("color").i();
        if (mode == 4) return 0xFF4DFF88;
        return Vfx.col(mode, f);
    }

    private static void raster(DrawContext c, MinecraftClient mc, Consumer<Raster> f) {
        int s = (int) Math.max(1, Math.min(4, Math.round(mc.getWindow().getScaleFactor())));
        MatrixStack ms = c.getMatrices();
        ms.push();
        ms.scale(1f / s, 1f / s, 1f);
        try {
            f.accept(new Raster((x0, y0, x1, y1, col) -> c.fill(x0, y0, x1, y1, col),
                    mc.getWindow().getScaledWidth() * s, mc.getWindow().getScaledHeight() * s));
        } finally {
            ms.pop();
        }
    }

    private static void arrow(Raster r, double cx, double cy, double dx, double dy, double len, int col) {
        double l = Math.hypot(dx, dy);
        if (l < 1e-6) return;
        dx /= l; dy /= l;
        double px = -dy, py = dx;
        for (int pass = 0; pass < 2; pass++) {
            double k = pass == 0 ? 1.3 : 1.0;
            int cc = pass == 0 ? 0x99000000 : col;
            double L = len * k;
            r.tri(cx + dx * L, cy + dy * L,
                    cx - dx * L * 0.6 + px * L * 0.72, cy - dy * L * 0.6 + py * L * 0.72,
                    cx - dx * L * 0.15, cy - dy * L * 0.15, cc);
            r.tri(cx + dx * L, cy + dy * L,
                    cx - dx * L * 0.15, cy - dy * L * 0.15,
                    cx - dx * L * 0.6 - px * L * 0.72, cy - dy * L * 0.6 - py * L * 0.72, cc);
        }
    }

    public static void render(DrawContext c, MinecraftClient mc, float td) {
        Module m = Modules.GPS;
        if (!m.enabled || !has || mc.player == null || mc.world == null) return;
        if (!dim.equals(mc.world.getRegistryKey().getValue().toString())) return;

        Vec3d pp = mc.player.getLerpedPos(td);
        boolean known = !Double.isNaN(wy);
        double ty = known ? wy : pp.y;
        double dx = wx - pp.x, dz = wz - pp.z;
        double dist = known ? Math.sqrt(dx * dx + dz * dz + (ty - pp.y) * (ty - pp.y)) : Math.hypot(dx, dz);

        int arrive = m.get("arrive").i();
        if (arrive > 0 && Math.hypot(dx, dz) <= arrive && (!known || Math.abs(ty - pp.y) <= arrive + 2)) {
            has = false;
            Cmd.say("GPS: you have arrived", Formatting.GREEN);
            return;
        }

        int sw = mc.getWindow().getScaledWidth(), sh = mc.getWindow().getScaledHeight();
        int accent = col(0.2f);
        Vec3d T = new Vec3d(wx, ty, wz);
        double[] q = Proj.projF(mc, T);
        boolean onScreen = q != null && q[0] > 12 && q[0] < sw - 12 && q[1] > 12 && q[1] < sh - 12;
        String label = distText(dist);

        // ---- beam + marker in the world ----
        if (m.get("marker").b() || m.get("beam").b()) {
            final double fy = ty;
            raster(c, mc, r -> {
                int s = (int) Math.max(1, Math.min(4, Math.round(mc.getWindow().getScaleFactor())));
                if (m.get("beam").b()) {
                    double bottom = known ? fy - 1 : pp.y - 8, top = known ? fy + 90 : pp.y + 90;
                    int n = 28;
                    double[] prev = null;
                    double prevHalf = 0;
                    for (int i = 0; i <= n; i++) {
                        double yy = bottom + (top - bottom) * i / n;
                        double[] a = Proj.projF(mc, new Vec3d(wx, yy, wz));
                        double[] b = Proj.projF(mc, new Vec3d(wx + 0.18, yy, wz));
                        if (a == null || b == null) { prev = null; continue; }
                        double half = Math.max(1.0, Math.abs(b[0] - a[0]) * s);
                        double ax = a[0] * s, ay = a[1] * s;
                        if (prev != null) {
                            float f = (i - 0.5f) / n;
                            int cc = Draw.alpha(accent, (int) (120 * (1f - f * 0.85f)));
                            r.quad(prev[0] - prevHalf, prev[1], prev[0] + prevHalf, prev[1], ax + half, ay, ax - half, ay, cc);
                        }
                        prev = new double[]{ax, ay};
                        prevHalf = half;
                    }
                }
                if (m.get("marker").b() && onScreen) {
                    double[] a = Proj.projF(mc, T.add(0, 0.5, 0));
                    if (a != null) {
                        double x = a[0] * s, y = a[1] * s, R = 7.0 * s;
                        r.quad(x, y - R * 1.35, x + R, y, x, y + R * 1.35, x - R, y, 0xAA000000);
                        double k = 0.72;
                        r.quad(x, y - R * 1.35 * k, x + R * k, y, x, y + R * 1.35 * k, x - R * k, y, Draw.alpha(accent, 235));
                    }
                }
            });
            if (m.get("marker").b() && onScreen) {
                double[] a = Proj.projF(mc, T.add(0, 0.5, 0));
                if (a != null) {
                    Draw.textC(c, "GPS", (int) a[0], (int) a[1] - 26, 0xFFFFFFFF);
                    Draw.textC(c, label, (int) a[0], (int) a[1] - 16, accent);
                }
            }
        }

        // ---- arrow on the screen edge when the point is off-screen ----
        if (m.get("edge").b() && !onScreen) {
            Vector3f v = Proj.camSpace(mc, T);
            double ax = v.x, ay = -v.y;
            if (Math.hypot(ax, ay) < 1e-4) ay = 1;           // exactly behind: point down
            double l = Math.hypot(ax, ay);
            ax /= l; ay /= l;
            double hx = sw / 2.0 - 26, hy = sh / 2.0 - 26;
            double t = Math.min(hx / Math.max(1e-6, Math.abs(ax)), hy / Math.max(1e-6, Math.abs(ay)));
            final double ex = sw / 2.0 + ax * t, ey = sh / 2.0 + ay * t, fdx = ax, fdy = ay;
            raster(c, mc, r -> {
                int s = (int) Math.max(1, Math.min(4, Math.round(mc.getWindow().getScaleFactor())));
                arrow(r, ex * s, ey * s, fdx, fdy, 9.0 * s, Draw.alpha(accent, 240));
            });
            Draw.textC(c, label, (int) ex, (int) (ey + (fdy > 0 ? -22 : 14)), 0xFFFFFFFF);
        }

        // ---- top compass ----
        if (m.get("compass").b()) {
            double tYaw = Math.toDegrees(Math.atan2(-dx, dz));
            double rel = Math.toRadians(MathHelper.wrapDegrees((float) (tYaw - mc.gameRenderer.getCamera().getYaw())));
            String coords = describe();
            int w = Math.max(96, Draw.w(coords) + 44), h = 26, x = (sw - w) / 2, y = 34;
            Draw.rrect(c, x, y, w, h, 8, 0xB0101018);
            Draw.rrect(c, x, y, 3, h, 1, accent);
            Draw.text(c, "GPS  " + label, x + 30, y + 5, 0xFFFFFFFF);
            Draw.text(c, coords, x + 30, y + 15, 0xFFB8BCC8);
            final double acx = x + 15, acy = y + h / 2.0, rr = rel;
            raster(c, mc, r -> {
                int s = (int) Math.max(1, Math.min(4, Math.round(mc.getWindow().getScaleFactor())));
                arrow(r, acx * s, acy * s, Math.sin(rr), -Math.cos(rr), 7.0 * s, Draw.alpha(accent, 255));
            });
        }
    }
}
