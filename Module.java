package com.mirage;

/** Every on/off feature, grouped by the menu tab it appears in. */
public enum Module {
    WATERMARK("Watermark", 0), FPS("FPS", 0), COORDS("Coordinates", 0),
    KEYSTROKES("Keystrokes + CPS", 0), SPRINT("Toggle Sprint", 0),
    PETALS("Falling Petals", 1), SNOW("Snowfall", 1), FIREFLIES("Fireflies", 1),
    TRAIL("Sparkle Trail", 1), HEARTS("Floating Hearts", 1);

    public final String label;
    public final int tab;
    public boolean on;

    Module(String label, int tab) {
        this.label = label;
        this.tab = tab;
    }
}
