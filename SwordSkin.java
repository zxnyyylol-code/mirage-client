package com.mirage;

import net.minecraft.resources.Identifier;

/** Looks only: damage, reach and attack speed stay those of the real sword. */
public enum SwordSkin {
    NONE("Normal Sword"), SCYTHE("Scythe"), KATANA("Katana"), BATTLE_AXE("Battle Axe"),
    HAMMER("War Hammer"), SPEAR("Trident Spear"), CANDY_CANE("Candy Cane"), FRYING_PAN("Frying Pan");

    public static SwordSkin selected = NONE;
    public final String label;
    public final Identifier model;

    SwordSkin(String label) {
        this.label = label;
        this.model = Identifier.fromNamespaceAndPath("mirage", name().toLowerCase(java.util.Locale.ROOT));
    }
}
