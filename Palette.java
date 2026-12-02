package com.ezvisuals;

/** Shared named colors for the menu fog, the world fog and the sky presets. */
public final class Palette {
    private Palette() {}

    /** 16 ready colors (no white: white is its own option where needed). */
    public static final String[] N = {"Red", "Orange", "Gold", "Lime", "Green", "Mint", "Cyan", "Azure",
            "Blue", "Indigo", "Purple", "Magenta", "Pink", "Rose", "Gray", "Black"};
    public static final int[] C = {0xFFFF3B3B, 0xFFFF8A3D, 0xFFFFD34D, 0xFFA8FF3D, 0xFF3DFF6B, 0xFF3DFFC4, 0xFF3DE0FF, 0xFF4DA6FF,
            0xFF3D5CFF, 0xFF6A4DFF, 0xFFA855F7, 0xFFE040FB, 0xFFFF6EC7, 0xFFFF4D7A, 0xFF8A93A6, 0xFF050508};
    public static final int N16 = N.length;

    // ---- swatch markers (alpha = 0): the menu draws these in a special way ----
    public static final int SW_THEME = 1, SW_THEME2 = 2, SW_RAINBOW = 3, SW_AUTO = 4, SW_CUSTOM = 5, SW_BLEND = 6;

    private static String[] join(String[] head, String[] mid, String[] tail) {
        String[] r = new String[head.length + mid.length + tail.length];
        System.arraycopy(head, 0, r, 0, head.length);
        System.arraycopy(mid, 0, r, head.length, mid.length);
        System.arraycopy(tail, 0, r, head.length + mid.length, tail.length);
        return r;
    }

    private static int[] join(int[] head, int[] mid, int[] tail) {
        int[] r = new int[head.length + mid.length + tail.length];
        System.arraycopy(head, 0, r, 0, head.length);
        System.arraycopy(mid, 0, r, head.length, mid.length);
        System.arraycopy(tail, 0, r, head.length + mid.length, tail.length);
        return r;
    }

    // ---------------- world fog (Fog Blur module) ----------------
    // 0 Sky (auto), 1 Theme, 2 White, 3 Custom (old values stay valid), 4..19 palette, 20 Rainbow, 21 Theme blend
    public static final int FOG_PAL = 4, FOG_RAINBOW = FOG_PAL + N16, FOG_BLEND = FOG_RAINBOW + 1;

    public static String[] fogNames() {
        return join(new String[]{"Sky (auto)", "Theme", "White", "Custom"}, N, new String[]{"Rainbow", "Theme blend"});
    }

    public static int[] fogSwatches() {
        return join(new int[]{SW_AUTO, SW_THEME, 0xFFFFFFFF, SW_CUSTOM}, C, new int[]{SW_RAINBOW, SW_BLEND});
    }

    // ---------------- menu fog (Themes tab) ----------------
    // 0 Accent, 1 Accent + Accent 2, 2 White (old values stay valid), 3 Rainbow, 4..19 palette, 20 Custom
    public static final int MF_RAINBOW = 3, MF_PAL = 4, MF_CUSTOM = MF_PAL + N16;

    public static String[] menuFogNames() {
        return join(new String[]{"Accent", "Accent + Accent 2", "White", "Rainbow"}, N, new String[]{"Custom"});
    }

    public static int[] menuFogSwatches() {
        return join(new int[]{SW_THEME, SW_THEME2, 0xFFFFFFFF, SW_RAINBOW}, C, new int[]{SW_CUSTOM});
    }

    // ---------------- sky presets (Custom Worlds) ----------------
    public static final String[] SKY_NAMES = {"Custom", "Blood", "Night", "Sunset", "Void",
            "Ocean", "Toxic", "Rose", "Gold", "Ice", "Dawn", "Aurora", "Lava", "Mint"};
    public static final float[][] SKY_RGB = {
            {0.65f, 0.02f, 0.02f}, {0.02f, 0.02f, 0.12f}, {1.0f, 0.45f, 0.2f}, {0.3f, 0.0f, 0.5f},
            {0.02f, 0.25f, 0.55f}, {0.35f, 0.80f, 0.05f}, {0.90f, 0.35f, 0.55f}, {0.95f, 0.70f, 0.20f},
            {0.60f, 0.85f, 1.00f}, {1.00f, 0.60f, 0.50f}, {0.10f, 0.80f, 0.55f}, {0.85f, 0.25f, 0.05f},
            {0.40f, 0.95f, 0.75f}};
    public static final long[] SKY_TIME = {13200, 18000, 12800, 18000, 6000, 18000, 13000, 12000, 6000, 23000, 18000, 13000, 6000};
    public static int[] skySwatches() {
        int[] r = new int[SKY_NAMES.length];
        r[0] = SW_CUSTOM;
        for (int i = 1; i < r.length; i++) {
            float[] c = SKY_RGB[i - 1];
            r[i] = 0xFF000000 | ((int) (c[0] * 255) << 16) | ((int) (c[1] * 255) << 8) | (int) (c[2] * 255);
        }
        return r;
    }

    /** Pastel-free hue color. */
    public static int hue(float h, float s, float b) { return GuiStyle.hsb(h, s, b); }
}
