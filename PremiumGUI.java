package com.ezvisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;

public class PremiumGUI extends Screen {
    private static final String[] TABS = {"Combat", "Movement", "Visuals", "HUD", "Optimize", "Binds", "Friends", "Themes"};
    private static final String[] CATS = {"Combat", "Movement", "Visuals", "HUD", "Optimize"};
    private static final int T_BINDS = 5, T_FRIENDS = 6, T_THEMES = 7;

    /** 9 x 9 pixel icons for the sidebar. */
    private static final String[][] ICONS = {
            {"000000011", "000000111", "000001110", "000011100", "100111000", "011110000", "001100000", "011010000", "110001000"},
            {"000010000", "000011000", "000011100", "111111110", "111111111", "111111110", "000011100", "000011000", "000010000"},
            {"000000000", "001111100", "011000110", "110011011", "110111011", "110011011", "011000110", "001111100", "000000000"},
            {"111111111", "111111111", "100000001", "101110101", "101110101", "101110101", "100000001", "111111111", "000000000"},
            {"000001110", "000011100", "000111000", "001111110", "000011100", "000111000", "001110000", "011100000", "010000000"},
            {"000000000", "111111111", "100000001", "101010101", "100000001", "101111101", "100000001", "111111111", "000000000"},
            {"000110000", "001111000", "001111000", "000110000", "011111100", "111111110", "111111110", "111111110", "000000000"},
            {"001111100", "011111110", "111011111", "111111101", "110111111", "111111111", "011111110", "001111100", "000000000"},
    };

    private record Hit(int x, int y, int w, int h, IntConsumer click, DoubleConsumer drag) {}

    private int tab = 0;
    private static final Setting[] LANG_CARD = {Lang.LANG};
    private final float[] scroll = new float[TABS.length + 1];   // last slot = search results
    private final float[] tabHov = new float[TABS.length];
    private String query = "";
    private boolean searching, friendTyping, hexTyping;
    private String friendText = "", hexText = "";
    private int contentH, maxScroll, visTop, visBottom, mouseX, mouseY;
    private final List<Hit> hits = new ArrayList<>();
    private Hit dragging;
    private Object listening;
    private Binds.Action editing;
    private String status = "";
    private long statusUntil;
    private final long openedAt = System.currentTimeMillis();

    public PremiumGUI() {
        super(Text.literal("ezvisuals"));
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // no vanilla blur
    }

    @Override
    public void removed() {
        Config.saveMain();
    }

    private int st() { return query.isEmpty() ? tab : TABS.length; }

    private void setQuery(String q) {
        query = q;
        scroll[TABS.length] = 0;
    }

    private void clearFocus() {
        searching = false; friendTyping = false; hexTyping = false;
        listening = null; editing = null;
    }

    private static boolean has(String s, String ql) {
        return s != null && s.toLowerCase(Locale.ROOT).contains(ql);
    }

    private static boolean nameMatch(Module m, String ql) {
        return has(m.name, ql) || has(Lang.t(m.name), ql);
    }

    /** Modules whose name matches come first, then those matching by description, category or setting name. */
    private List<Module> search(String q) {
        String ql = q.trim().toLowerCase(Locale.ROOT);
        List<Module> first = new ArrayList<>(), second = new ArrayList<>();
        if (ql.isEmpty()) return first;
        for (Module m : Modules.ALL) {
            if (nameMatch(m, ql)) { first.add(m); continue; }
            boolean ok = has(m.desc, ql) || has(Lang.t(m.desc), ql) || has(m.category, ql) || has(Lang.t(m.category), ql);
            if (!ok) for (Setting x : m.settings) if (has(x.name, ql) || has(Lang.t(x.name), ql)) { ok = true; break; }
            if (ok) second.add(m);
        }
        first.addAll(second);
        return first;
    }

    private static List<Module> byCat(String cat) {
        List<Module> l = new ArrayList<>();
        for (Module m : Modules.ALL) if (m.category.equals(cat)) l.add(m);
        return l;
    }

    private void msg(String s) {
        status = s;
        statusUntil = System.currentTimeMillis() + 2500;
    }

    // ---------------- hit helpers ----------------
    private void hitRaw(int x, int y, int w, int h, IntConsumer click) {
        hits.add(new Hit(x, y, w, h, click, null));
    }

    private void hit(int x, int y, int w, int h, IntConsumer click) {
        hitDrag(x, y, w, h, click, null);
    }

    private void hitDrag(int x, int y, int w, int h, IntConsumer click, DoubleConsumer drag) {
        int ny = Math.max(y, visTop), nb = Math.min(y + h, visBottom);
        if (nb <= ny) return;
        hits.add(new Hit(x, ny, w, nb - ny, click, drag));
    }

    private boolean over(int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= Math.max(y, visTop) && mouseY < Math.min(y + h, visBottom)
                && mouseY >= y && mouseY < y + h;
    }

    private boolean overRaw(int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    /** Keeps the end of the text visible (for the input boxes). */
    private String trimLeft(String s, int w) {
        while (s.length() > 1 && Draw.w(s) > w) s = s.substring(1);
        return s;
    }

    private String trim(String s, int w) {
        return client.textRenderer.trimToWidth(s, Math.max(10, w));
    }

    private static void icon(DrawContext c, int idx, int x, int y, int col) {
        String[] rows = ICONS[idx];
        for (int r = 0; r < rows.length; r++) {
            String row = rows[r];
            for (int k = 0; k < row.length(); k++) if (row.charAt(k) == '1') c.fill(x + k, y + r, x + k + 1, y + r + 1, col);
        }
    }

    private static void chevron(DrawContext c, int x, int y, boolean open, int col) {
        if (open) {
            c.fill(x, y, x + 5, y + 1, col);
            c.fill(x + 1, y + 1, x + 4, y + 2, col);
            c.fill(x + 2, y + 2, x + 3, y + 3, col);
        } else {
            c.fill(x, y, x + 1, y + 5, col);
            c.fill(x + 1, y + 1, x + 2, y + 4, col);
            c.fill(x + 2, y + 2, x + 3, y + 3, col);
        }
    }

    // ---------------- main render ----------------
    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        mouseX = mx; mouseY = my;
        hits.clear();
        Theme t = Theme.cur();
        float a = Math.min(1f, (System.currentTimeMillis() - openedAt) / 220f);
        float e = 1f - (1f - a) * (1f - a) * (1f - a);

        int W = Math.min(600, width - 16), H = Math.min(372, height - 16);
        int x0 = (width - W) / 2, y0 = (height - H) / 2 + (int) ((1f - e) * 16);
        int SB = 120;

        c.fill(0, 0, width, height, Draw.alpha(0x000000, (int) (0x46 * e)));
        for (int sh = 5; sh >= 1; sh--) Draw.rrect(c, x0 - sh * 3, y0 + 3 - sh * 3, W + sh * 6, H + sh * 6, 12 + sh * 3, Draw.alpha(0xFF000000, 0x10));
        Draw.rrect(c, x0 - 1, y0 - 1, W + 2, H + 2, 13, Draw.alpha(t.accent, 0x58));
        Draw.rrect(c, x0, y0, W, H, 12, t.bg);
        Draw.rrect(c, x0, y0, SB, H, 12, t.panel);
        c.fill(x0 + SB - 12, y0, x0 + SB, y0 + H, t.panel);
        c.fill(x0 + SB, y0 + 12, x0 + SB + 1, y0 + H - 12, 0x14FFFFFF);
        fog(c, x0, y0, W, H, t, 1f);

        // ---- logo ----
        Draw.glow(c, x0 + 12, y0 + 12, 22, 22, 7, t.accent, 2, 0x30);
        Draw.rrect(c, x0 + 12, y0 + 12, 22, 22, 7, t.accent);
        Draw.hgrad(c, x0 + 16, y0 + 13, 14, 1, 0x70FFFFFF, 0x10FFFFFF);
        float es = 1.5f;
        Draw.scaled(c, "E", x0 + 12 + (22 - Draw.w("E") * es) / 2f, y0 + 12 + (22 - 8 * es) / 2f + 0.5f, es, 0xFFFFFFFF, false);
        int lx = x0 + 40;
        Draw.scaled(c, "ez", lx, y0 + 13, 1.15f, t.accent, true);
        int lw = (int) (Draw.w("ez") * 1.15f);
        Draw.scaled(c, "visuals", lx + lw, y0 + 13, 1.15f, 0xFFFFFFFF, true);
        Draw.scaled(c, Lang.t("regular") + "  v" + EzVisualsPremium.VERSION, lx, y0 + 25, 0.75f, Draw.SUB, false);

        // ---- tabs ----
        int ty = y0 + 46;
        int tabH = Math.max(15, Math.min(22, (H - 46 - 64) / TABS.length));
        int th = tabH - 2;
        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            int ry = ty + i * tabH;
            boolean sel = query.isEmpty() && tab == i;
            boolean hov = overRaw(x0 + 8, ry, SB - 16, th);
            tabHov[i] += ((hov ? 1f : 0f) - tabHov[i]) * 0.25f;
            if (sel) {
                Draw.rrect(c, x0 + 8, ry, SB - 16, th, 8, Draw.alpha(t.accent, 0x2A));
                Draw.rrect(c, x0 + 8, ry + 4, 3, th - 8, 1, t.accent);
            } else if (tabHov[i] > 0.02f) {
                Draw.rrect(c, x0 + 8, ry, SB - 16, th, 8, Draw.alpha(0xFFFFFF, (int) (0x14 * tabHov[i])));
            }
            int icol = sel ? t.accent : Draw.lerp(0xFF6C6E82, 0xFFE6E6F2, tabHov[i]);
            icon(c, i, x0 + 18, ry + (th - 9) / 2, icol);
            Draw.text(c, Lang.t(TABS[i]), x0 + 34, ry + (th - 8) / 2 + 1, sel ? 0xFFFFFFFF : Draw.lerp(Draw.SUB, 0xFFE6E6F2, tabHov[i]));
            if (i == T_FRIENDS && Friends.count() > 0) {
                String n = String.valueOf(Friends.count());
                int nw = Draw.w(n) + 8;
                Draw.rrect(c, x0 + SB - 12 - nw, ry + (th - 11) / 2, nw, 11, 5, Draw.alpha(t.accent, 0x50));
                Draw.textC(c, n, x0 + SB - 12 - nw / 2, ry + (th - 11) / 2 + 2, 0xFFFFFFFF);
            }
            hitRaw(x0 + 8, ry, SB - 16, th, b -> { tab = idx; setQuery(""); clearFocus(); });
        }

        // ---- sidebar bottom: stats + language ----
        int by = y0 + H - 54;
        Draw.rrect(c, x0 + 8, by, SB - 16, 24, 8, 0x12FFFFFF);
        Draw.text(c, "FPS", x0 + 15, by + 4, Draw.SUB);
        Draw.textR(c, String.valueOf(client.getCurrentFps()), x0 + SB - 15, by + 4, t.accent);
        Draw.text(c, "TPS", x0 + 15, by + 13, Draw.SUB);
        Draw.textR(c, Tps.str(), x0 + SB - 15, by + 13, t.accent);
        String lg = Lang.ru() ? "Русский" : "English";
        int ly = y0 + H - 26;
        boolean lgh = overRaw(x0 + 8, ly, SB - 16, 16);
        Draw.rrect(c, x0 + 8, ly, SB - 16, 16, 8, lgh ? Draw.alpha(t.accent, 0x60) : 0x14FFFFFF);
        Draw.textC(c, lg, x0 + SB / 2, ly + 4, lgh ? 0xFFFFFFFF : t.accent);
        hitRaw(x0 + 8, ly, SB - 16, 16, b -> Lang.LANG.cycle(b == 1 ? -1 : 1));

        // ---- top bar ----
        int x1 = x0 + SB;
        String title = query.isEmpty() ? Lang.t(TABS[tab]) : Lang.t("Search");
        Draw.scaled(c, title, x1 + 14, y0 + 13, 1.3f, 0xFFFFFFFF, true);
        int tw = (int) (Draw.w(title) * 1.3f);
        if (System.currentTimeMillis() < statusUntil) {
            Draw.rrect(c, x1 + 22 + tw, y0 + 11, Draw.w(status) + 12, 15, 7, Draw.alpha(t.accent, 0x30));
            Draw.text(c, status, x1 + 28 + tw, y0 + 15, t.accent);
        }
        int sbw = Math.min(150, Math.max(90, W - SB - 190)), sbx = x0 + W - sbw - 14, sby = y0 + 10;
        Draw.rrect(c, sbx - 1, sby - 1, sbw + 2, 20, 10, searching ? Draw.alpha(t.accent, 0xB0) : 0x00000000);
        Draw.rrect(c, sbx, sby, sbw, 18, 9, 0xFF161824);
        String shown = query.isEmpty() && !searching ? Lang.t("Search...") : query + (searching && (System.currentTimeMillis() / 500) % 2 == 0 ? "_" : "");
        Draw.text(c, trimLeft(shown, sbw - 26), sbx + 8, sby + 5, query.isEmpty() && !searching ? 0xFF6A6C82 : 0xFFE6E6F0);
        hitRaw(sbx, sby, sbw, 18, b -> { clearFocus(); searching = true; });
        if (!query.isEmpty()) {
            boolean xh = overRaw(sbx + sbw - 16, sby + 3, 12, 12);
            Draw.circle(c, sbx + sbw - 10, sby + 9, 5, xh ? Draw.alpha(0xFF4D6D, 0xC0) : 0x30FFFFFF);
            Draw.textC(c, "x", sbx + sbw - 10, sby + 5, 0xFFFFFFFF);
            hitRaw(sbx + sbw - 16, sby + 3, 12, 12, b -> { setQuery(""); searching = false; });
        }
        Draw.hgrad(c, x1 + 14, y0 + 37, W - SB - 28, 1, Draw.alpha(t.accent, 0xB0), Draw.alpha(t.accent2, 0x10));

        // ---- content ----
        int cx = x1 + 10, cy = y0 + 44, cw = W - SB - 20, ch = H - 44 - 10;
        visTop = cy; visBottom = cy + ch;
        maxScroll = Math.max(0, contentH - ch);
        scroll[st()] = Math.max(0, Math.min(maxScroll, scroll[st()]));
        int innerW = cw - (maxScroll > 0 ? 8 : 0);

        c.enableScissor(cx - 2, cy, cx + cw + 2, cy + ch);
        int y = cy - (int) scroll[st()];
        int startY = y;
        if (!query.isEmpty()) {
            List<Module> res = search(query);
            if (res.isEmpty()) {
                Draw.text(c, Lang.t("Nothing found"), cx + 4, y + 6, Draw.SUB);
                y += 26;
            } else y = modules(c, res, false, cx, y, innerW);
        }
        else if (tab < CATS.length) y = modules(c, byCat(CATS[tab]), CATS[tab].equals("HUD"), cx, y, innerW);
        else if (tab == T_BINDS) y = binds(c, cx, y, innerW);
        else if (tab == T_FRIENDS) y = friends(c, cx, y, innerW);
        else y = themes(c, cx, y, innerW);
        c.disableScissor();
        contentH = y - startY + 4;

        if (maxScroll > 0) {
            int bh = Math.max(20, ch * ch / Math.max(ch, contentH));
            int bty = cy + (int) ((ch - bh) * (scroll[st()] / maxScroll));
            Draw.rrect(c, x0 + W - 9, cy, 3, ch, 1, 0x10FFFFFF);
            Draw.rrect(c, x0 + W - 9, bty, 3, bh, 1, Draw.alpha(t.accent, 0xB0));
        }
        if (GuiStyle.FOG_OVER.b()) fog(c, x0, y0, W, H, t, 0.3f);
    }

    // ---------------- fog ----------------
    private static int fogColor(int i, int n, double tm, Theme t) {
        int m = GuiStyle.FOG_COL.i();
        if (m == 0) return t.accent;
        if (m == 1) return (i % 2 == 0) ? t.accent : t.accent2;
        if (m == 2) return 0xFFFFFFFF;
        if (m == Palette.MF_RAINBOW) return GuiStyle.hsb((float) (tm * 0.35 + i / (double) Math.max(1, n)), 0.65f, 1f);
        if (m == Palette.MF_CUSTOM) return GuiStyle.hsb(GuiStyle.FOG_HUE.f() / 360f + i * 0.03f, GuiStyle.FOG_SAT.f() / 100f, 1f);
        return Palette.C[Math.max(0, Math.min(Palette.N16 - 1, m - Palette.MF_PAL))];
    }

    /** Soft drifting clouds of color inside the menu window. k scales the strength. */
    private void fog(DrawContext c, int x0, int y0, int W, int H, Theme t, float k) {
        if (!GuiStyle.FOG.b()) return;
        int n = GuiStyle.FOG_N.i();
        double tm = System.currentTimeMillis() * 0.00012 * GuiStyle.FOG_SPEED.d();
        int total = (int) (GuiStyle.FOG_INT.d() * 2.55 * 0.55 * k);
        int layers = 6;
        int a = Math.max(1, total / layers);
        c.enableScissor(x0, y0, x0 + W, y0 + H);
        for (int i = 0; i < n; i++) {
            double ph = i * 2.1;
            int cx = x0 + (int) (W * (0.5 + 0.5 * Math.sin(tm * 1.0 + ph * 1.3)));
            int cy = y0 + (int) (H * (0.5 + 0.5 * Math.cos(tm * 0.8 + ph)));
            int R = (int) (Math.min(W, H) * (0.30 + 0.06 * Math.sin(tm * 1.7 + ph)));
            int col = fogColor(i, n, tm, t);
            for (int L = 0; L < layers; L++) {
                int r = R * (layers - L) / layers;
                int fc = Draw.alpha(col, a);
                for (int dy = -r; dy < r; dy += 2) {
                    int half = (int) Math.sqrt((double) r * r - (double) dy * dy);
                    if (half > 0) c.fill(cx - half, cy + dy, cx + half, cy + dy + 2, fc);
                }
            }
        }
        c.disableScissor();
    }

    // ---------------- module tabs ----------------
    private int hudEditorRow(DrawContext c, int x, int y, int w) {
        Theme t = Theme.cur();
        int h = 34;
        if (y + h >= visTop && y <= visBottom) {
            Draw.rrect(c, x, y, w, h, 9, t.card);
            Draw.rrect(c, x, y + 7, 3, h - 14, 1, t.accent);
            Draw.text(c, Lang.t("Move HUD blocks"), x + 14, y + 7, 0xFFE6E6F0);
            Draw.text(c, trim(Lang.t("Drag buffs, cooldowns, Disorient/Trap timers... Chat: .hud"), w - 130), x + 14, y + 19, Draw.SUB);
            button(c, x + w - 84, y + 9, 74, 16, Lang.t("Open editor"), t.accent);
            hit(x + w - 84, y + 9, 74, 16, b -> client.setScreen(new HudEditor(this)));
        }
        return y + h + 5;
    }

    private int modules(DrawContext c, List<Module> list, boolean hudRow, int x, int y, int w) {
        Theme t = Theme.cur();
        if (hudRow) y = hudEditorRow(c, x, y, w);
        for (Module m : list) {
            int hh = 32;
            int full = m.settings.isEmpty() ? 0 : m.settings.size() * 22 + 30;
            float target = (m.expanded && !m.settings.isEmpty()) ? 1f : 0f;
            m.exp += (target - m.exp) * 0.3f;
            if (Math.abs(target - m.exp) < 0.01f) m.exp = target;
            int sh = Math.round(full * m.exp);
            int total = hh + sh;
            m.anim += ((m.enabled ? 1f : 0f) - m.anim) * 0.3f;
            boolean vis = y + total >= visTop && y <= visBottom;
            if (vis) {
                boolean hover = over(x, y, w, hh);
                m.hov += ((hover ? 1f : 0f) - m.hov) * 0.25f;
                Draw.rrect(c, x, y, w, total, 9, Draw.lerp(t.card, 0xFFFFFFFF, 0.035f * m.hov));
                if (m.anim > 0.02f) {
                    Draw.rrect(c, x, y + 7, 3, hh - 14, 1, Draw.alpha(t.accent, (int) (255 * m.anim)));
                    Draw.hgrad(c, x + 3, y, w - 3, hh, Draw.alpha(t.accent, (int) (0x1C * m.anim)), 0x00000000);
                }
                if (!m.settings.isEmpty()) chevron(c, x + 9, y + 13, m.expanded, Draw.lerp(0xFF6C6E82, 0xFFE6E6F2, m.hov));
                Draw.text(c, Lang.t(m.name), x + 20, y + 7, Draw.lerp(0xFFD6D6E2, t.accent, m.anim));

                int swx = x + w - 36;
                String bl = listening == m ? "..." : Binds.keyName(m.bind) + (m.bind >= 0 ? (m.hold ? " H" : " T") : "");
                int bw = Draw.w(bl) + 12;
                int bx = swx - 10 - bw;
                Draw.text(c, trim(Lang.t(m.desc), bx - x - 30), x + 20, y + 19, Draw.SUB);

                Draw.sw(c, swx, y + 9, m.anim, t.accent);
                boolean bh2 = overRaw(bx, y + 9, bw, 14);
                Draw.rrect(c, bx, y + 9, bw, 14, 7, listening == m ? Draw.alpha(t.accent, 0x70) : (bh2 ? 0xFF2B2D3E : 0xFF202233));
                Draw.textC(c, bl, bx + bw / 2, y + 12, listening == m ? 0xFFFFFFFF : 0xFFC8C8D8);

                if (!m.settings.isEmpty()) hit(x, y, bx - x - 4, hh, b -> m.expanded = !m.expanded);
                else hit(x, y, bx - x - 4, hh, b -> m.enabled = !m.enabled);
                hit(swx - 3, y + 5, 32, 22, b -> m.enabled = !m.enabled);
                hit(bx, y + 9, bw, 14, b -> {
                    if (b == 1) m.hold = !m.hold;
                    else { clearFocus(); listening = m; }
                });

                if (sh > 0) {
                    boolean live = m.exp > 0.95f;
                    c.enableScissor(x, y + hh, x + w, y + total);
                    c.fill(x + 12, y + hh, x + w - 12, y + hh + 1, 0x14FFFFFF);
                    int ry = y + hh + 4;
                    for (Setting s : m.settings) {
                        setting(c, s, x, ry, w, t, live);
                        ry += 22;
                    }
                    button(c, x + w - 12 - 88, ry + 3, 88, 16, Lang.t("Reset settings"), 0xFFFF4D6D);
                    if (live) hit(x + w - 12 - 88, ry + 3, 88, 16, b -> { for (Setting st : m.settings) st.reset(); });
                    c.disableScissor();
                }
            }
            y += total + 5;
        }
        return y;
    }

    /** Resolves a swatch marker or color to a real color. i = index (for animated ones). */
    private static void dot(DrawContext c, int cx, int cy, int r, int sw, int i, Theme t) {
        if ((sw >>> 24) != 0) { Draw.circle(c, cx, cy, r, sw); return; }
        switch (sw) {
            case Palette.SW_THEME -> { Draw.circle(c, cx, cy, r, t.accent); Draw.circle(c, cx, cy, Math.max(1, r - 3), t.accent2); }
            case Palette.SW_THEME2 -> { Draw.circle(c, cx, cy, r, t.accent); Draw.circle(c, cx + 2, cy, Math.max(1, r - 2), t.accent2); }
            case Palette.SW_RAINBOW -> Draw.circle(c, cx, cy, r, Draw.rainbow(i * 0.05f));
            case Palette.SW_BLEND -> Draw.circle(c, cx, cy, r, Draw.lerp(t.accent, t.accent2, (float) (0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 600.0))));
            case Palette.SW_AUTO -> { Draw.circle(c, cx, cy, r, 0xFF5F7FB0); Draw.circle(c, cx, cy - 1, Math.max(1, r - 2), 0xFF9DB8DC); }
            default -> {
                Draw.circle(c, cx, cy, r, 0xFF3A3D52);
                c.fill(cx - 2, cy, cx + 3, cy + 1, 0xFFFFFFFF);
                c.fill(cx, cy - 2, cx + 1, cy + 3, 0xFFFFFFFF);
            }
        }
    }

    private void setting(DrawContext c, Setting s, int x, int ry, int w, Theme t, boolean live) {
        Draw.text(c, Lang.t(s.name), x + 20, ry + 7, 0xFFB4B4C4);
        int right = x + w - 14;
        if (s.type == Setting.BOOL) {
            s.anim += ((s.b() ? 1f : 0f) - s.anim) * 0.3f;
            Draw.sw(c, right - 26, ry + 4, s.anim, t.accent);
            if (live) hit(right - 30, ry + 1, 34, 20, b -> s.set(s.b() ? 0 : 1));
        } else if (s.type == Setting.NUM) {
            int tw = 110, tx = right - tw, ty = ry + 9;
            double f = (s.value - s.min) / (s.max - s.min);
            int fw = (int) (tw * Math.max(0, Math.min(1, f)));
            Draw.rrect(c, tx, ty, tw, 4, 2, 0xFF242636);
            if (fw >= 3) {
                Draw.rrect(c, tx, ty, Math.max(4, fw), 4, 2, t.accent);
                if (fw > 6) Draw.hgrad(c, tx + 2, ty, fw - 3, 4, t.accent, Draw.lerp(t.accent, t.accent2, 0.9f));
            }
            Draw.circle(c, tx + fw, ty + 2, 6, Draw.alpha(t.accent, 0x44));
            Draw.circle(c, tx + fw, ty + 2, 4, 0xFFFFFFFF);
            String val = Lang.t(s.display());
            int vw = Draw.w(val) + 10;
            Draw.rrect(c, tx - 8 - vw, ry + 4, vw, 14, 7, 0xFF1A1C2A);
            Draw.textC(c, val, tx - 8 - vw / 2, ry + 7, Draw.TEXT);
            final int ftx = tx;
            if (live) hitDrag(tx - 6, ry + 1, tw + 12, 20, b -> {}, mxv -> s.setFraction((mxv - ftx) / (double) tw));
        } else {
            int n = s.options.length;
            int step = 12;
            int labelW = Draw.w(Lang.t(s.name));
            if (s.swatch != null && s.swatch.length == n && n * step + labelW + 150 < w) {
                int total = n * step;
                int sx = right - total;
                int hovI = -1;
                for (int i = 0; i < n; i++) {
                    int cxx = sx + i * step + step / 2, cyy = ry + 11;
                    if (overRaw(cxx - 6, ry + 3, 12, 16) && mouseY >= visTop && mouseY < visBottom) hovI = i;
                }
                for (int i = 0; i < n; i++) {
                    int cxx = sx + i * step + step / 2, cyy = ry + 11;
                    boolean sel = s.i() == i;
                    if (sel) Draw.circle(c, cxx, cyy, 6, 0xFFFFFFFF);
                    dot(c, cxx, cyy, (sel || hovI == i) ? 5 : 4, s.swatch[i], i, t);
                    final int idx = i;
                    if (live) hit(cxx - 6, ry + 3, 12, 16, b -> s.set(idx));
                }
                String o = Lang.t(s.options[hovI >= 0 ? hovI : s.i()]);
                Draw.textR(c, o, sx - 8, ry + 7, hovI >= 0 ? 0xFFFFFFFF : t.accent);
            } else {
                String o = Lang.t(s.display());
                int bw = Draw.w(o) + 16, bx = right - bw;
                boolean hv = overRaw(bx, ry + 3, bw, 16);
                Draw.rrect(c, bx, ry + 3, bw, 16, 8, hv ? 0xFF2B2D3E : 0xFF202233);
                Draw.textC(c, o, bx + bw / 2, ry + 7, t.accent);
                if (live) hit(bx, ry + 3, bw, 16, b -> s.cycle(b == 1 ? -1 : 1));
            }
        }
    }

    // ---------------- binds tab ----------------
    private int section(DrawContext c, String title, String sub, int x, int y, int w) {
        Theme t = Theme.cur();
        Draw.rrect(c, x + 2, y + 3, 4, 4, 2, t.accent);
        Draw.text(c, Lang.t(title), x + 10, y + 2, 0xFFF2F2FA);
        Draw.text(c, trim(Lang.t(sub), w - 8), x + 10, y + 14, Draw.SUB);
        return y + 29;
    }

    private int binds(DrawContext c, int x, int y, int w) {
        y = section(c, "Command Binds", "Key sends the command. Blocked during PvP if PvP Safe is on.", x, y, w);
        for (Binds.Action a : Binds.COMMANDS) y = actionRow(c, a, x, y, w);
        y += 8;
        y = section(c, "Fast Swap Items", "Item name or id part (trap, disorient...). The key puts the item into your hand.", x, y, w);
        for (Binds.Action a : Binds.SWAPS) y = actionRow(c, a, x, y, w);
        Draw.text(c, Lang.t("Use the item yourself after it is in your hand."), x + 4, y + 6, Draw.SUB);
        return y + 20;
    }

    private int actionRow(DrawContext c, Binds.Action a, int x, int y, int w) {
        Theme t = Theme.cur();
        int h = 24;
        if (y + h >= visTop && y <= visBottom) {
            Draw.rrect(c, x, y, w, h, 8, t.card);
            Draw.text(c, Lang.t(a.label), x + 10, y + 8, Draw.SUB);
            int fx = x + 80, fw = w - 80 - 100;
            boolean ed = editing == a;
            Draw.rrect(c, fx - 1, y + 3, fw + 2, 18, 8, ed ? Draw.alpha(t.accent, 0x90) : 0x00000000);
            Draw.rrect(c, fx, y + 4, fw, 16, 7, 0xFF161824);
            String txt = a.text + (ed && (System.currentTimeMillis() / 500) % 2 == 0 ? "_" : "");
            Draw.text(c, trim(txt, fw - 12), fx + 6, y + 8, 0xFFE6E6F0);
            int bx = x + w - 92;
            boolean ls = listening == a;
            Draw.rrect(c, bx, y + 4, 84, 16, 8, ls ? Draw.alpha(t.accent, 0x70) : 0xFF202233);
            Draw.textC(c, ls ? Lang.t("press key...") : Binds.keyName(a.bind), bx + 42, y + 8, ls ? 0xFFFFFFFF : t.accent);
            hit(fx, y + 4, fw, 16, b -> { clearFocus(); editing = a; });
            hit(bx, y + 4, 84, 16, b -> {
                if (b == 1) a.bind = -1;
                else { clearFocus(); listening = a; }
            });
        }
        return y + h + 3;
    }

    // ---------------- friends tab ----------------
    private void addFriend(String raw) {
        String n = raw == null ? "" : raw.trim();
        if (!Friends.valid(n)) { msg(Lang.t("Bad nickname")); return; }
        if (client.player != null && client.player.getName().getString().equalsIgnoreCase(n)) { msg(Lang.t("That is you :)")); return; }
        msg(Friends.add(n) ? Lang.t("Friend added: ") + n : Lang.t("Already a friend"));
    }

    private int friends(DrawContext c, int x, int y, int w) {
        Theme t = Theme.cur();
        y = modules(c, byCat("Friends"), false, x, y, w);
        y += 2;
        y = section(c, "Add a friend", "Type a nickname and press Enter, or click a player below. Chat: .add friend nick", x, y, w);

        // input card
        int ih = 30;
        if (y + ih >= visTop && y <= visBottom) {
            Draw.rrect(c, x, y, w, ih, 9, t.card);
            int bw = 64, fx = x + 8, fw = w - 16 - bw - 6;
            Draw.rrect(c, fx - 1, y + 5, fw + 2, 20, 9, friendTyping ? Draw.alpha(t.accent, 0xA0) : 0x00000000);
            Draw.rrect(c, fx, y + 6, fw, 18, 8, 0xFF161824);
            boolean empty = friendText.isEmpty() && !friendTyping;
            String shown = empty ? Lang.t("Nickname...") : friendText + (friendTyping && (System.currentTimeMillis() / 500) % 2 == 0 ? "_" : "");
            Draw.text(c, trimLeft(shown, fw - 14), fx + 8, y + 11, empty ? 0xFF6A6C82 : 0xFFE6E6F0);
            hit(fx, y + 6, fw, 18, b -> { clearFocus(); friendTyping = true; });
            int bx = x + w - 8 - bw;
            button(c, bx, y + 6, bw, 18, Lang.t("Add"), t.accent);
            hit(bx, y + 6, bw, 18, b -> { addFriend(friendText); friendText = ""; });
        }
        y += ih + 8;

        // nearby players (not friends yet)
        List<String> near = new ArrayList<>();
        Map<String, Double> dist = new HashMap<>();
        if (client.world != null && client.player != null) {
            for (PlayerEntity p : client.world.getPlayers()) {
                if (p == client.player) continue;
                String n = p.getName().getString();
                dist.put(n.toLowerCase(Locale.ROOT), (double) client.player.distanceTo(p));
                if (!Friends.is(n) && near.size() < 14) near.add(n);
            }
        }
        if (!near.isEmpty()) {
            Draw.text(c, Lang.t("Nearby players"), x + 4, y + 2, Draw.SUB);
            y += 14;
            int cxp = x, cyp = y;
            for (String n : near) {
                int cwid = Draw.w(n) + 22;
                if (cxp + cwid > x + w) { cxp = x; cyp += 20; }
                if (cyp + 18 >= visTop && cyp <= visBottom) {
                    boolean hv = over(cxp, cyp, cwid, 18);
                    Draw.rrect(c, cxp, cyp, cwid, 18, 9, hv ? Draw.alpha(t.accent, 0x60) : t.card);
                    Draw.text(c, "+", cxp + 8, cyp + 5, t.accent);
                    Draw.text(c, n, cxp + 17, cyp + 5, hv ? 0xFFFFFFFF : 0xFFD0D0DC);
                    final String nn = n;
                    hit(cxp, cyp, cwid, 18, b -> addFriend(nn));
                }
                cxp += cwid + 5;
            }
            y = cyp + 18 + 10;
        }

        // list
        List<String> all = Friends.all();
        y = section(c, Lang.t("Friends") + " (" + all.size() + ")", "Friends get their own color in name tags and are skipped by hit effects.", x, y, w);
        if (all.isEmpty()) {
            Draw.text(c, Lang.t("No friends yet. Use the field above or type .add friend nick in chat."), x + 4, y + 2, Draw.SUB);
            y += 18;
        }
        int fcol = Friends.color();
        for (String n : all) {
            int rh = 26;
            if (y + rh >= visTop && y <= visBottom) {
                boolean near2 = dist.containsKey(n.toLowerCase(Locale.ROOT));
                Draw.rrect(c, x, y, w, rh, 9, t.card);
                Draw.circle(c, x + 15, y + 13, 8, Draw.alpha(fcol, 0x50));
                Draw.textC(c, n.substring(0, 1).toUpperCase(Locale.ROOT), x + 15, y + 9, fcol);
                Draw.text(c, n, x + 30, y + 5, 0xFFF2F2FA);
                Draw.text(c, near2 ? String.format(Locale.ROOT, "%s  %.0fm", Lang.t("nearby"), dist.get(n.toLowerCase(Locale.ROOT))) : Lang.t("not nearby"),
                        x + 30, y + 15, near2 ? 0xFF5CFF7A : Draw.SUB);
                int rx = x + w - 24;
                boolean hv = over(rx, y + 5, 16, 16);
                Draw.circle(c, rx + 8, y + 13, 8, hv ? Draw.alpha(0xFF4D6D, 0xC0) : 0x20FFFFFF);
                Draw.textC(c, "x", rx + 8, y + 9, 0xFFFFFFFF);
                final String nn = n;
                hit(rx, y + 5, 16, 16, b -> { Friends.remove(nn); msg(Lang.t("Friend removed: ") + nn); });
            }
            y += rh + 4;
        }
        if (!all.isEmpty()) {
            button(c, x + w - 110, y + 2, 110, 16, Lang.t("Remove all"), 0xFFFF4D6D);
            hit(x + w - 110, y + 2, 110, 16, b -> { Friends.clear(); msg(Lang.t("Friend list cleared")); });
            y += 22;
        }
        Draw.text(c, ".add friend <nick>    .delete friend <nick>    .friends", x + 4, y + 6, Draw.SUB);
        return y + 22;
    }

    // ---------------- themes ----------------
    private int themes(DrawContext c, int x, int y, int w) {
        Theme cur = Theme.cur();
        y = section(c, "Language", "Menu language", x, y, w);
        y = settingsCard(c, LANG_CARD, x, y, w, cur) + 8;

        y = section(c, "Themes", "Pick a ready color theme. It colors the menu and the HUD.", x, y, w);
        int cols = 3, gap = 6;
        int cw3 = (w - gap * (cols - 1)) / cols, h = 34;
        for (int i = 0; i < Theme.ALL.length; i++) {
            Theme th = Theme.ALL[i];
            int col = i % cols, row = i / cols;
            int tx = x + col * (cw3 + gap), ty = y + row * (h + gap);
            if (ty + h >= visTop && ty <= visBottom) {
                boolean sel = Theme.index == i;
                boolean hv = over(tx, ty, cw3, h);
                if (sel) Draw.rrect(c, tx - 1, ty - 1, cw3 + 2, h + 2, 11, th.accent);
                Draw.rrect(c, tx, ty, cw3, h, 10, hv ? Draw.lerp(th.card, 0xFFFFFFFF, 0.06f) : th.card);
                Draw.circle(c, tx + 15, ty + 17, 9, th.accent);
                Draw.circle(c, tx + 24, ty + 17, 6, th.accent2);
                Draw.circle(c, tx + 24, ty + 17, 3, th.panel);
                Draw.text(c, Lang.t(th.name), tx + 38, ty + 8, sel ? 0xFFFFFFFF : 0xFFC8C8D6);
                Draw.hgrad(c, tx + 38, ty + 21, cw3 - 50, 3, th.accent, th.accent2);
                final int idx = i;
                hit(tx, ty, cw3, h, b -> { Theme.index = idx; msg(Lang.t("Theme: ") + Lang.t(Theme.ALL[idx].name)); });
            }
        }
        int rows = (Theme.ALL.length + cols - 1) / cols;
        int end = y + rows * (h + gap) + 6;

        Theme t = Theme.cur();
        int y2 = section(c, "Custom color", "Pick a quick color or type a HEX code. It switches to the Custom theme.", x, end, w);

        // quick colors + hex
        int qh = 56;
        if (y2 + qh >= visTop && y2 <= visBottom) {
            Draw.rrect(c, x, y2, w, qh, 9, t.card);
            int n = GuiStyle.QUICK.length, step = Math.min(24, (w - 24) / n);
            for (int i = 0; i < n; i++) {
                int[] q = GuiStyle.QUICK[i];
                int col = GuiStyle.hsb(q[0] / 360f, q[1] / 100f, q[2] / 100f);
                int cxx = x + 12 + i * step + step / 2, cyy = y2 + 14;
                boolean hv = over(cxx - 8, cyy - 8, 16, 16);
                if (hv) Draw.circle(c, cxx, cyy, 8, 0xFFFFFFFF);
                Draw.circle(c, cxx, cyy, hv ? 7 : 6, col);
                final int[] qq = q;
                hit(cxx - 8, cyy - 8, 16, 16, b -> {
                    GuiStyle.HUE.set(qq[0]); GuiStyle.SAT.set(qq[1]); GuiStyle.BRI.set(qq[2]);
                    Theme.index = Theme.customIndex();
                });
            }
            // preview strip + hex field
            Draw.rrect(c, x + 12, y2 + 31, w - 24 - 150, 16, 8, GuiStyle.hsb(0, 0, 0.1f));
            Draw.hgrad(c, x + 16, y2 + 35, w - 32 - 150, 8, Theme.CUSTOM.accent, Theme.CUSTOM.accent2);
            int fx = x + w - 12 - 140, fw = 80;
            int rgb = Theme.CUSTOM.accent & 0xFFFFFF;
            String shown = hexTyping ? "#" + hexText + ((System.currentTimeMillis() / 500) % 2 == 0 ? "_" : "") : String.format("#%06X", rgb);
            Draw.rrect(c, fx - 1, y2 + 30, fw + 2, 18, 9, hexTyping ? Draw.alpha(t.accent, 0xA0) : 0x00000000);
            Draw.rrect(c, fx, y2 + 31, fw, 16, 8, 0xFF161824);
            Draw.textC(c, shown, fx + fw / 2, y2 + 35, hexTyping ? 0xFFFFFFFF : 0xFFC8C8D8);
            hit(fx, y2 + 31, fw, 16, b -> { clearFocus(); hexTyping = true; hexText = String.format("%06X", Theme.CUSTOM.accent & 0xFFFFFF); });
            button(c, fx + fw + 6, y2 + 31, 54, 16, Lang.t("Apply"), t.accent);
            hit(fx + fw + 6, y2 + 31, 54, 16, b -> { applyHex(); });
        }
        y2 += qh + 5;
        y2 = settingsCard(c, GuiStyle.COLOR, x, y2, w, t);
        y2 += 8;
        y2 = section(c, "Menu fog", "Soft moving haze inside the window. Pick any color.", x, y2, w);
        y2 = settingsCard(c, GuiStyle.FOGS, x, y2, w, t);
        button(c, x + w - 130, y2 + 6, 130, 16, Lang.t("Reset color & fog"), 0xFFFF4D6D);
        hit(x + w - 130, y2 + 6, 130, 16, b -> { GuiStyle.reset(); msg(Lang.t("Color & fog reset")); });
        return y2 + 30;
    }

    private void applyHex() {
        String s = hexText.trim().replace("#", "");
        if (s.length() == 6) {
            try {
                GuiStyle.setFromRgb(Integer.parseInt(s, 16));
                msg(Lang.t("Color applied"));
            } catch (NumberFormatException ignored) { msg(Lang.t("Bad HEX")); }
        } else msg(Lang.t("Bad HEX"));
        hexTyping = false;
    }

    private int settingsCard(DrawContext c, Setting[] list, int x, int y, int w, Theme t) {
        int ch = list.length * 22 + 8;
        if (y + ch >= visTop && y <= visBottom) {
            Draw.rrect(c, x, y, w, ch, 9, t.card);
            for (int i = 0; i < list.length; i++) setting(c, list[i], x - 2, y + 4 + i * 22, w, t, true);
        }
        return y + ch;
    }

    private void button(DrawContext c, int x, int y, int w, int h, String label, int col) {
        boolean hov = overRaw(x, y, w, h);
        Draw.rrect(c, x, y, w, h, h / 2, hov ? Draw.lerp(0xFF23232F, col, 0.7f) : Draw.lerp(0xFF23232F, col, 0.3f));
        Draw.textC(c, label, x + w / 2, y + (h - 8) / 2 + 1, 0xFFFFFFFF);
    }

    // ---------------- input ----------------
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        boolean wasTyping = friendTyping || hexTyping;
        searching = false; friendTyping = false; hexTyping = false;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (mx >= h.x() && mx < h.x() + h.w() && my >= h.y() && my < h.y() + h.h()) {
                if (h.drag() != null) { dragging = h; h.drag().accept(mx); }
                if (h.click() != null) h.click().accept(button);
                return true;
            }
        }
        listening = null;
        editing = null;
        return super.mouseClicked(mx, my, button) || wasTyping;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null && dragging.drag() != null) {
            dragging.drag().accept(mx);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double hAmount, double vAmount) {
        scroll[st()] -= (float) (vAmount * 20);
        scroll[st()] = Math.max(0, Math.min(maxScroll, scroll[st()]));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (listening != null) {
            if (key != GLFW.GLFW_KEY_ESCAPE) {
                int v = (key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE) ? -1 : key;
                if (listening instanceof Module m) m.bind = v;
                else if (listening instanceof Binds.Action a) a.bind = v;
            }
            listening = null;
            return true;
        }
        if (friendTyping) {
            if (key == GLFW.GLFW_KEY_ESCAPE) friendTyping = false;
            else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) { addFriend(friendText); friendText = ""; }
            else if (key == GLFW.GLFW_KEY_BACKSPACE) {
                if (!friendText.isEmpty()) friendText = friendText.substring(0, friendText.length() - 1);
            } else if (key == GLFW.GLFW_KEY_V && Screen.hasControlDown()) {
                String clip = client.keyboard.getClipboard();
                if (clip != null) {
                    for (char ch : clip.trim().toCharArray()) if (friendText.length() < 24 && Friends.valid(String.valueOf(ch))) friendText += ch;
                }
            }
            return true;
        }
        if (hexTyping) {
            if (key == GLFW.GLFW_KEY_ESCAPE) hexTyping = false;
            else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) applyHex();
            else if (key == GLFW.GLFW_KEY_BACKSPACE) {
                if (!hexText.isEmpty()) hexText = hexText.substring(0, hexText.length() - 1);
            } else if (key == GLFW.GLFW_KEY_V && Screen.hasControlDown()) {
                String clip = client.keyboard.getClipboard();
                if (clip != null) hexText = clip.trim().replace("#", "").replaceAll("[^0-9A-Fa-f]", "");
                if (hexText.length() > 6) hexText = hexText.substring(0, 6);
            }
            return true;
        }
        if (editing != null) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_KP_ENTER) {
                editing = null;
            } else if (key == GLFW.GLFW_KEY_BACKSPACE) {
                if (!editing.text.isEmpty()) editing.text = editing.text.substring(0, editing.text.length() - 1);
            } else if (key == GLFW.GLFW_KEY_V && Screen.hasControlDown()) {
                String clip = client.keyboard.getClipboard();
                if (clip != null && editing.text.length() + clip.length() <= 40) editing.text += clip;
            }
            return true;
        }
        if (searching) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                setQuery("");
                searching = false;
            } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                searching = false;
            } else if (key == GLFW.GLFW_KEY_BACKSPACE) {
                if (!query.isEmpty()) setQuery(query.substring(0, query.length() - 1));
            } else if (key == GLFW.GLFW_KEY_V && Screen.hasControlDown()) {
                String clip = client.keyboard.getClipboard();
                if (clip != null) setQuery((query + clip.replace('\n', ' ')).substring(0, Math.min(24, (query + clip).length())));
            }
            return true;
        }
        if (key == GLFW.GLFW_KEY_F && Screen.hasControlDown()) {
            clearFocus();
            searching = true;
            return true;
        }
        if (key == GLFW.GLFW_KEY_TAB) {
            int d = (mods & GLFW.GLFW_MOD_SHIFT) != 0 ? -1 : 1;
            tab = (tab + d + TABS.length) % TABS.length;
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE || EzVisualsPremium.menuKey.matchesKey(key, scan)) {
            close();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean charTyped(char chr, int mods) {
        if (searching) {
            if (chr >= 32 && chr != 127 && query.length() < 24) setQuery(query + chr);
            return true;
        }
        if (friendTyping) {
            if (friendText.length() < 24 && Friends.valid(String.valueOf(chr))) friendText += chr;
            return true;
        }
        if (hexTyping) {
            if (hexText.length() < 6 && Character.digit(chr, 16) >= 0) hexText += Character.toUpperCase(chr);
            return true;
        }
        if (editing != null) {
            if (chr >= 32 && chr != 127 && editing.text.length() < 40) editing.text += chr;
            return true;
        }
        return super.charTyped(chr, mods);
    }
}
