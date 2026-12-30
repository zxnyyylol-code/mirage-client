package com.mirage;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"General", "Effects", "Hats", "Cursors", "Skies", "Swords"};
    private static final int W = 280, H = 170, SIDE = 80, ROW = 22, PER_PAGE = 10;
    private static final int BG = 0xFF14141B, SIDEBAR = 0xFF1C1C26, CARD = 0xFF232330,
            HOVER = 0xFF2D2D3D, ACCENT = 0xFFB478FF, TEXT = 0xFFF2F2F7, MUTED = 0xFF8A8A9C;
    private static int tab, page; // remembered while the game is open

    private record Item(String label, boolean on, Runnable click) {}

    public MenuScreen() { super(Component.literal("Mirage")); }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }
    private boolean grid() { return tab >= 2; }

    private List<Item> items() {
        List<Item> list = new ArrayList<>();
        if (tab == 2) for (Hat h : Hat.values()) list.add(new Item(h.label, h == Hat.selected, () -> Hat.selected = h));
        else if (tab == 3) for (Cursor c : Cursor.values()) list.add(new Item(c.label, c == Cursor.selected, () -> Cursor.selected = c));
        else if (tab == 4) for (Sky s : Sky.values()) list.add(new Item(s.label, s == Sky.selected, () -> Sky.selected = s));
        else if (tab == 5) for (SwordSkin w : SwordSkin.values()) list.add(new Item(w.label, w == SwordSkin.selected, () -> SwordSkin.selected = w));
        else for (Module m : Module.values()) if (m.tab == tab) list.add(new Item(m.label, m.on, () -> m.on = !m.on));
        return list;
    }

    private int pages() { return Math.max(1, (items().size() + PER_PAGE - 1) / PER_PAGE); }

    /** Items on the current page, in the same order as their boxes. */
    private List<Item> visible() {
        List<Item> all = items();
        if (!grid()) return all;
        return all.subList(page * PER_PAGE, Math.min(all.size(), (page + 1) * PER_PAGE));
    }

    private int boxX(int i) { return left() + SIDE + 8 + (grid() ? (i % 2) * 94 : 0); }
    private int boxY(int i) { return top() + 22 + (grid() ? i / 2 : i) * ROW; }
    private int boxW() { return grid() ? 92 : W - SIDE - 16; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        int x = left(), y = top();
        round(g, x, y, W, H, BG);
        round(g, x + 4, y + 4, SIDE - 4, H - 8, SIDEBAR);
        g.drawString(font, "MIRAGE", x + 14, y + 14, ACCENT, false);
        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 34 + i * ROW;
            if (i == tab) round(g, x + 8, ty, SIDE - 12, 18, ACCENT);
            g.drawString(font, TABS[i], x + 16, ty + 5, i == tab ? BG : MUTED, false);
        }
        g.drawString(font, TABS[tab], x + SIDE + 8, y + 9, TEXT, false);
        if (pages() > 1) g.drawString(font, "<   " + (page + 1) + "/" + pages() + "   >", x + W - 60, y + 9, ACCENT, false);

        List<Item> list = visible();
        for (int i = 0; i < list.size(); i++) {
            Item item = list.get(i);
            int bx = boxX(i), by = boxY(i), bw = boxW();
            int color = inside(mouseX, mouseY, bx, by, bw, ROW - 3) ? HOVER : CARD;
            if (grid()) {
                round(g, bx, by, bw, ROW - 3, item.on ? ACCENT : color);
                g.drawString(font, item.label, bx + 5, by + 6, item.on ? BG : TEXT, false);
            } else {
                round(g, bx, by, bw, ROW - 3, color);
                g.drawString(font, item.label, bx + 8, by + 6, item.on ? TEXT : MUTED, false);
                round(g, bx + bw - 28, by + 4, 22, 11, item.on ? ACCENT : 0xFF444455);
                round(g, bx + bw - (item.on ? 16 : 27), by + 5, 9, 9, TEXT);
            }
        }
    }

    private void turnPage(int by) { page = Math.floorMod(page + by, pages()); }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        if (dy != 0) turnPage(dy > 0 ? -1 : 1);
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        if (e.button() != 0) return super.mouseClicked(e, doubleClick);
        int x = left(), y = top();
        for (int i = 0; i < TABS.length; i++) {
            if (inside(e.x(), e.y(), x + 8, y + 34 + i * ROW, SIDE - 12, 18)) {
                tab = i;
                page = 0;
                return true;
            }
        }
        if (pages() > 1 && inside(e.x(), e.y(), x + W - 66, y + 4, 62, 16)) {
            turnPage(e.x() < x + W - 36 ? -1 : 1);
            return true;
        }
        List<Item> list = visible();
        for (int i = 0; i < list.size(); i++) {
            if (!inside(e.x(), e.y(), boxX(i), boxY(i), boxW(), ROW - 3)) continue;
            list.get(i).click.run();
            Config.save();
            return true;
        }
        return super.mouseClicked(e, doubleClick);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /** Rectangle with softened corners. */
    private static void round(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + h, color);
        g.fill(x, y + 2, x + 2, y + h - 2, color);
        g.fill(x + w - 2, y + 2, x + w, y + h - 2, color);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
