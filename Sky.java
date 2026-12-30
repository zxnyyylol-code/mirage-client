package com.mirage;

import net.minecraft.util.Mth;

/** Sky presets: colour overhead, colour at the horizon, star brightness (0 to 1). */
public enum Sky {
    NONE("Normal", 0, 0, 0),
    COTTON_CANDY("Cotton Candy", 0x8EC5FF, 0xFFB6DD, 0),
    GALAXY("Galaxy", 0x12062E, 0x3B1C6B, 1),
    BLOOD("Blood Red", 0x3A0208, 0x9E1B22, 0.4f),
    AURORA("Aurora", 0x031A24, 0x1FA37A, 0.8f),
    VAPORWAVE("Vaporwave", 0x3B1466, 0xFF5FA2, 0.3f),
    GOLDEN("Golden Hour", 0x6C8FD6, 0xFFB454, 0),
    MIDNIGHT("Midnight", 0x02040C, 0x0B1638, 1),
    VOID("Pitch Black", 0x000000, 0x050505, 0),
    RAINBOW("Rainbow", 0, 0, 0.2f);

    public static Sky selected = NONE;
    public final String label;
    private final int top, horizon;
    public final float stars;

    Sky(String label, int top, int horizon, float stars) {
        this.label = label;
        this.top = top;
        this.horizon = horizon;
        this.stars = stars;
    }

    private int color(int fixed, float brightness) {
        if (this != RAINBOW) return 0xFF000000 | fixed;
        float hue = (System.currentTimeMillis() % 20000) / 20000f; // one loop every 20 seconds
        return 0xFF000000 | Mth.hsvToRgb(hue, 0.6f, brightness);
    }

    public int top() { return color(top, 0.8f); }
    public int horizon() { return color(horizon, 1f); }
}
