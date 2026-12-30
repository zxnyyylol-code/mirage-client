package com.mirage;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;

public class Hud implements HudElement {
    private static final int ACCENT = 0xFFB478FF, WHITE = 0xFFFFFFFF;
    private final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private boolean mouseWasDown;

    private String coords = "";
    private long lastBlock = Long.MIN_VALUE;

    @Override
    public void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;

        int y = 6;
        if (Module.WATERMARK.on) y = line(g, mc, "Mirage Client", y, ACCENT);
        if (Module.FPS.on) y = line(g, mc, "FPS: " + mc.getFps(), y, WHITE);
        if (Module.COORDS.on) {
            var at = mc.player.blockPosition();
            if (at.asLong() != lastBlock) { // only rebuild the text when you change block
                lastBlock = at.asLong();
                coords = "XYZ: " + at.getX() + " " + at.getY() + " " + at.getZ();
            }
            y = line(g, mc, coords, y, WHITE);
        }
        if (Module.KEYSTROKES.on) keystrokes(g, mc, y + 4);
    }

    private int line(GuiGraphics g, Minecraft mc, String text, int y, int color) {
        g.drawString(mc.font, text, 6, y, color, true);
        return y + 11;
    }

    private void keystrokes(GuiGraphics g, Minecraft mc, int y) {
        key(g, mc, "W", mc.options.keyUp, 28, y, 20);
        key(g, mc, "A", mc.options.keyLeft, 6, y + 22, 20);
        key(g, mc, "S", mc.options.keyDown, 28, y + 22, 20);
        key(g, mc, "D", mc.options.keyRight, 50, y + 22, 20);
        key(g, mc, "SPACE", mc.options.keyJump, 6, y + 44, 64);

        // Only counts your own left clicks; it never clicks for you.
        boolean down = mc.screen == null && GLFW.glfwGetMouseButton(
                mc.getWindow().handle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (down && !mouseWasDown) clicks.add(now);
        mouseWasDown = down;
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();
        g.drawString(mc.font, "CPS: " + clicks.size(), 6, y + 68, WHITE, true);
    }

    private void key(GuiGraphics g, Minecraft mc, String label, KeyMapping k, int x, int y, int w) {
        g.fill(x, y, x + w, y + 20, k.isDown() ? 0xCCB478FF : 0x88000000);
        g.drawString(mc.font, label, x + (w - mc.font.width(label)) / 2, y + 6, WHITE, false);
    }
}
