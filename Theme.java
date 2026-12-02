package com.ezvisuals;

public final class Theme {
    public final String name;
    public int accent, accent2, bg, panel, card;

    private Theme(String name, int accent, int accent2, int bg, int panel, int card) {
        this.name = name; this.accent = accent; this.accent2 = accent2;
        this.bg = bg; this.panel = panel; this.card = card;
    }

    /** A theme whose dark surfaces are derived from the accent color. */
    private static Theme of(String name, int accent, int accent2) {
        float[] hsb = java.awt.Color.RGBtoHSB((accent >> 16) & 255, (accent >> 8) & 255, accent & 255, null);
        float h = hsb[0], tint = Math.min(0.45f, hsb[1] * 0.40f), bb = 0.07f;
        return new Theme(name, 0xFF000000 | accent, 0xFF000000 | accent2,
                (GuiStyle.hsb(h, tint, bb) & 0x00FFFFFF) | 0xF0000000,
                GuiStyle.hsb(h, tint, bb * 1.45f), GuiStyle.hsb(h, tint, bb * 2.0f));
    }

    /** Last entry: colors come from the sliders in GuiStyle. */
    public static final Theme CUSTOM = new Theme("Custom", 0xFF00E5FF, 0xFF2979FF, 0xF00C0E14, 0xFF11131B, 0xFF181B26);

    public static final Theme[] ALL = {
            new Theme("Cyan", 0xFF00E5FF, 0xFF2979FF, 0xF00C0E14, 0xFF11131B, 0xFF181B26),
            new Theme("Violet", 0xFFB36BFF, 0xFF6C4DFF, 0xF00F0C16, 0xFF15111D, 0xFF1D1829),
            new Theme("Crimson", 0xFFFF4D6D, 0xFFFF1744, 0xF0120C0E, 0xFF181012, 0xFF22161A),
            new Theme("Emerald", 0xFF2DFF9C, 0xFF00C853, 0xF00B1210, 0xFF101A17, 0xFF16241F),
            new Theme("Sunset", 0xFFFF9E40, 0xFFFF4081, 0xF0130E0C, 0xFF1A1310, 0xFF251B16),
            new Theme("Sakura", 0xFFFF8FD0, 0xFFC77DFF, 0xF0130C12, 0xFF1A1119, 0xFF251A24),
            new Theme("Mono", 0xFFE0E0E0, 0xFF9E9E9E, 0xF00E0E0E, 0xFF151515, 0xFF1E1E1E),
            of("Ocean", 0x2D9CFF, 0x00E0C6),
            of("Lava", 0xFF5722, 0xFFC107),
            of("Mint", 0x5CFFC8, 0x3DDC97),
            of("Gold", 0xFFD34D, 0xFF9F1C),
            of("Ice", 0x9BE7FF, 0x6EA8FF),
            of("Lime", 0xA8FF3D, 0x3DDC6B),
            of("Rose", 0xFF5C8A, 0xFF9EB5),
            of("Orchid", 0xE070FF, 0x8A5CFF),
            of("Aurora", 0x00FFA3, 0x7A5CFF),
            of("Neon", 0xFF2BD6, 0x00F0FF),
            of("Berry", 0xD6336C, 0x7048E8),
            of("Toxic", 0xB6FF00, 0x00D68F),
            of("Blood", 0xE01E37, 0x8C0A1E),
            of("Peach", 0xFFB38A, 0xFF6B9A),
            of("Sky", 0x6EC1FF, 0xA78BFA),
            of("Midnight", 0x5C7CFF, 0x3B3FB5),
            of("Coffee", 0xD1A17A, 0x8B5E3C),
            of("Steel", 0x8FA3B8, 0x5B6B7C),
            CUSTOM
    };

    public static int index = 0;

    public static int customIndex() { return ALL.length - 1; }

    public static Theme cur() {
        Theme t = ALL[Math.max(0, Math.min(ALL.length - 1, index))];
        if (t == CUSTOM) refreshCustom();
        return t;
    }

    /** Finds a theme by name, -1 if there is none (used when loading configs: theme order may change between versions). */
    public static int indexOf(String n) {
        if (n == null) return -1;
        for (int i = 0; i < ALL.length; i++) if (ALL[i].name.equalsIgnoreCase(n)) return i;
        return -1;
    }

    /** Recomputes the Custom theme from the GuiStyle sliders. */
    public static void refreshCustom() {
        float h = GuiStyle.HUE.f() / 360f, s = GuiStyle.SAT.f() / 100f, v = GuiStyle.BRI.f() / 100f;
        float tint = s * GuiStyle.TINT.f() / 100f, bb = GuiStyle.BGB.f() / 100f;
        CUSTOM.accent = GuiStyle.hsb(h, s, v);
        CUSTOM.accent2 = GuiStyle.hsb(h + GuiStyle.SHIFT.f() / 360f, s, v * 0.85f);
        CUSTOM.bg = (GuiStyle.hsb(h, tint, bb) & 0x00FFFFFF) | 0xF0000000;
        CUSTOM.panel = GuiStyle.hsb(h, tint, bb * 1.45f);
        CUSTOM.card = GuiStyle.hsb(h, tint, bb * 2.0f);
    }
}
