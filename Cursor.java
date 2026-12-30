package com.mirage;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;

/** Pixel-art mouse cursors. They only change the pointer over the Minecraft window. */
public enum Cursor {
    NONE("Normal", 0, 0, 0),
    CROSS("Holy Cross", 0xFFD24A, 7, 1,
            "......###", "......###", "......###", "..###########", "..###########",
            "......###", "......###", "......###", "......###", "......###", "......###", "......###"),
    HEART("Heart", 0xFF4F7B, 7, 4,
            "", "..###...###", ".#####.#####", ".###########", ".###########",
            "..#########", "...#######", "....#####", ".....###", "......#"),
    STAR("Star", 0x7FE8FF, 7, 1,
            "", "......#", ".....###", ".....###", ".###########", "..#########",
            "...#######", "...#######", "..###...###", "..#.......#"),
    SWORD("Sword", 0xC9F1FF, 1, 1,
            "", ".##", ".###", "..###", "...###", "....###", ".....###.#", "......####",
            ".......##", "......####", "......#..##", "...........##"),
    ARROW("Neon Arrow", 0xB478FF, 1, 1,
            "", ".#", ".##", ".###", ".####", ".#####", ".######", ".#######",
            ".####", ".##.##", ".#..##", ".....##");

    public static Cursor selected = NONE;
    public final String label;
    private final int rgb, hotX, hotY;
    private final String[] art;
    private long handle;
    private static boolean applied;

    Cursor(String label, int rgb, int hotX, int hotY, String... art) {
        this.label = label;
        this.rgb = rgb;
        this.hotX = hotX;
        this.hotY = hotY;
        this.art = art;
    }

    private boolean filled(int x, int y) {
        return y >= 0 && y < art.length && x >= 0 && x < art[y].length() && art[y].charAt(x) == '#';
    }

    private long create() {
        ByteBuffer pixels = MemoryUtil.memAlloc(32 * 32 * 4);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            for (int py = 0; py < 32; py++) {
                for (int px = 0; px < 32; px++) {
                    int x = px / 2, y = py / 2;
                    boolean body = filled(x, y);
                    boolean edge = !body && (filled(x - 1, y) || filled(x + 1, y) || filled(x, y - 1) || filled(x, y + 1));
                    int c = body ? rgb : 0;
                    pixels.put((byte) (c >> 16)).put((byte) (c >> 8)).put((byte) c)
                            .put((byte) (body || edge ? 255 : 0));
                }
            }
            pixels.flip();
            GLFWImage image = GLFWImage.malloc(stack);
            image.set(32, 32, pixels);
            return GLFW.glfwCreateCursor(image, hotX * 2, hotY * 2);
        } finally {
            MemoryUtil.memFree(pixels);
        }
    }

    /** Called while a menu is open, so vanilla hover cursors do not replace ours. */
    public static void apply() {
        long window = Minecraft.getInstance().getWindow().handle();
        if (selected == NONE) {
            if (applied) GLFW.glfwSetCursor(window, 0);
            applied = false;
            return;
        }
        if (selected.handle == 0) selected.handle = selected.create();
        GLFW.glfwSetCursor(window, selected.handle);
        applied = true;
    }
}
