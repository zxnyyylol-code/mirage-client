package com.mirage;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** Boxes are in head pixels (head is 8x8x8, y goes up from its top, -z is the face). */
public enum Hat {
    NONE("None", "none", Blocks.AIR, Blocks.AIR),
    GOLD_CROWN("Royal Crown", "crown", Blocks.GOLD_BLOCK, Blocks.DIAMOND_BLOCK),
    DIAMOND_CROWN("Diamond Crown", "crown", Blocks.DIAMOND_BLOCK, Blocks.REDSTONE_BLOCK),
    EMERALD_CROWN("Emerald Crown", "crown", Blocks.EMERALD_BLOCK, Blocks.GOLD_BLOCK),
    DARK_CROWN("Netherite Crown", "crown", Blocks.NETHERITE_BLOCK, Blocks.AMETHYST_BLOCK),
    TOP_HAT("Tycoon Top Hat", "top", Blocks.BLACK_CONCRETE, Blocks.RED_CONCRETE),
    WHITE_TOP("Ivory Top Hat", "top", Blocks.WHITE_CONCRETE, Blocks.GOLD_BLOCK),
    AMETHYST_HALO("Amethyst Halo", "halo", Blocks.AMETHYST_BLOCK, Blocks.AIR),
    GOLD_HALO("Golden Halo", "halo", Blocks.GOLD_BLOCK, Blocks.AIR),
    ICE_HALO("Frost Halo", "halo", Blocks.PACKED_ICE, Blocks.AIR),
    RED_CAP("Red Cap", "cap", Blocks.RED_CONCRETE, Blocks.WHITE_CONCRETE),
    BLUE_CAP("Blue Cap", "cap", Blocks.BLUE_CONCRETE, Blocks.YELLOW_CONCRETE),
    PROPELLER("Propeller Cap", "propeller", Blocks.LIME_CONCRETE, Blocks.RED_CONCRETE),
    WIZARD("Wizard Hat", "wizard", Blocks.PURPLE_CONCRETE, Blocks.GOLD_BLOCK),
    ICE_WIZARD("Ice Wizard Hat", "wizard", Blocks.BLUE_CONCRETE, Blocks.SEA_LANTERN),
    PARTY("Party Hat", "party", Blocks.PINK_CONCRETE, Blocks.CYAN_CONCRETE),
    SANTA("Holiday Beanie", "beanie", Blocks.RED_CONCRETE, Blocks.WHITE_WOOL),
    BEANIE("Grey Beanie", "beanie", Blocks.GRAY_CONCRETE, Blocks.ORANGE_CONCRETE),
    CHEF("Chef Hat", "chef", Blocks.WHITE_WOOL, Blocks.AIR),
    COWBOY("Cowboy Hat", "cowboy", Blocks.BROWN_CONCRETE, Blocks.BLACK_CONCRETE),
    BUNNY("Bunny Ears", "bunny", Blocks.WHITE_WOOL, Blocks.PINK_CONCRETE),
    CAT("Cat Ears", "cat", Blocks.BLACK_CONCRETE, Blocks.PINK_CONCRETE),
    HORNS("Ruby Horns", "horns", Blocks.REDSTONE_BLOCK, Blocks.AIR),
    VIKING("Viking Helmet", "viking", Blocks.IRON_BLOCK, Blocks.BONE_BLOCK),
    ANTLERS("Emerald Antlers", "antlers", Blocks.EMERALD_BLOCK, Blocks.AIR),
    HEADPHONES("Headphones", "headphones", Blocks.BLACK_CONCRETE, Blocks.CYAN_CONCRETE),
    FLOWERS("Flower Crown", "flowers", Blocks.MOSS_BLOCK, Blocks.PINK_CONCRETE),
    MUSHROOM("Mushroom Cap", "mushroom", Blocks.RED_CONCRETE, Blocks.WHITE_CONCRETE);

    public record Box(BlockState state, float x, float y, float z, float w, float h, float d) {}

    public static Hat selected = NONE;
    public final String label;
    public final List<Box> boxes; // built once, reused every frame

    Hat(String label, String shape, Block a, Block b) {
        this.label = label;
        this.boxes = List.copyOf(build(shape, a, b));
    }

    private static List<Box> build(String shape, Block a, Block b) {
        List<Box> l = new ArrayList<>();
        switch (shape) {
            case "crown" -> {
                ring(l, a, 9, 0, 2);
                for (float x : new float[]{-4.5f, 3}) for (float z : new float[]{-4.5f, 3}) box(l, a, x, 2, z, 1.5f, 2.5f, 1.5f);
                box(l, b, -1, 0.25f, -5, 2, 1.5f, 1);
            }
            case "top" -> { mid(l, a, 0, 12, 1); mid(l, b, 1, 8, 2); mid(l, a, 3, 7.8f, 6); }
            case "halo" -> ring(l, a, 10, 3, 1);
            case "cap", "propeller" -> {
                mid(l, a, -0.5f, 9.2f, 3);
                box(l, b, -3, -0.5f, -8, 6, 0.8f, 3.5f);
                if (shape.equals("propeller")) {
                    box(l, a, -0.4f, 2.5f, -0.4f, 0.8f, 2, 0.8f);
                    box(l, b, -4, 4.5f, -0.75f, 8, 0.5f, 1.5f);
                }
            }
            case "wizard" -> {
                mid(l, a, 0, 12, 1); mid(l, a, 1, 8, 3); mid(l, a, 4, 6, 3); mid(l, a, 7, 4, 3); mid(l, a, 10, 2, 2);
                box(l, b, -1, 1.5f, -4.5f, 2, 2, 1);
            }
            case "party" -> { for (int i = 0; i < 5; i++) mid(l, i % 2 == 0 ? a : b, i * 2, 5 - i, 2); }
            case "beanie" -> { mid(l, b, -1, 9.4f, 2); mid(l, a, 1, 8.6f, 3); mid(l, b, 4, 2.5f, 2.5f); }
            case "chef" -> { mid(l, a, 0, 7, 4); mid(l, a, 4, 10, 4); }
            case "cowboy" -> { mid(l, a, 0, 13, 0.8f); mid(l, b, 0.8f, 7.4f, 1.2f); mid(l, a, 2, 7, 3); }
            case "viking" -> {
                mid(l, a, -1, 9.4f, 3.5f);
                pair(l, b, 4.5f, 0, -1, 2.5f, 2, 2);
                pair(l, b, 6, 2, -0.75f, 1.5f, 3, 1.5f);
            }
            case "bunny" -> { pair(l, a, 1, 0, -0.5f, 2, 7, 1); pair(l, b, 1.5f, 1, -0.7f, 1, 5, 0.2f); }
            case "cat" -> {
                pair(l, a, 1.5f, 0, -1, 3, 1, 2); pair(l, a, 2, 1, -1, 2, 1, 2); pair(l, a, 2.5f, 2, -1, 1, 1, 2);
                pair(l, b, 2.5f, 0.3f, -1.1f, 1, 1, 0.1f);
            }
            case "horns" -> { pair(l, a, 4, -2, -2, 2, 2, 2); pair(l, a, 5, 0, -2, 1.5f, 2.5f, 1.5f); pair(l, a, 4.5f, 2.5f, -2, 1, 2, 1); }
            case "antlers" -> { pair(l, a, 2, 0, -0.75f, 1.5f, 5, 1.5f); pair(l, a, 3.5f, 3, -0.6f, 3, 1.2f, 1.2f); pair(l, a, 5.4f, 4, -0.6f, 1.2f, 3, 1.2f); }
            case "headphones" -> { mid(l, a, 0.5f, 10, 1, 2); pair(l, a, 4.6f, -3, -0.5f, 0.8f, 3.5f, 1); pair(l, b, 4.3f, -6, -1.5f, 1.8f, 3, 3); }
            case "flowers" -> {
                ring(l, a, 9.4f, -0.5f, 1.2f);
                for (float x : new float[]{-4, 0, 4}) for (float z : new float[]{-4.7f, 4.7f}) box(l, b, x - 0.8f, 0, z - 0.8f, 1.6f, 1.6f, 1.6f);
                pair(l, b, 3.9f, 0, -0.8f, 1.6f, 1.6f, 1.6f);
            }
            case "mushroom" -> {
                mid(l, a, 0, 13, 2.5f); mid(l, a, 2.5f, 9, 2);
                mid(l, b, 4.5f, 3, 0.3f); pair(l, b, 4.7f, 2.5f, -1, 1.5f, 0.3f, 2); box(l, b, -1, 0.5f, -6.7f, 2, 1.5f, 0.3f);
            }
            default -> {}
        }
        return l;
    }

    private static void box(List<Box> l, Block k, float x, float y, float z, float w, float h, float d) {
        l.add(new Box(k.defaultBlockState(), x, y, z, w, h, d));
    }

    /** Square box centred on the head. */
    private static void mid(List<Box> l, Block k, float y, float size, float h) { mid(l, k, y, size, h, size); }

    private static void mid(List<Box> l, Block k, float y, float w, float h, float d) { box(l, k, -w / 2, y, -d / 2, w, h, d); }

    /** A box on the right side plus its mirror image on the left. */
    private static void pair(List<Box> l, Block k, float x, float y, float z, float w, float h, float d) {
        box(l, k, x, y, z, w, h, d);
        box(l, k, -x - w, y, z, w, h, d);
    }

    private static void ring(List<Box> l, Block k, float size, float y, float h) {
        float s = -size / 2;
        box(l, k, s, y, s, size, h, 1);
        box(l, k, s, y, s + size - 1, size, h, 1);
        box(l, k, s, y, s + 1, 1, h, size - 2);
        box(l, k, s + size - 1, y, s + 1, 1, h, size - 2);
    }
}
