package com.mirage;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mirage.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (var in = Files.newInputStream(FILE)) {
            p.load(in);
        } catch (IOException e) {
            return;
        }
        for (Module m : Module.values()) m.on = Boolean.parseBoolean(p.getProperty(m.name(), String.valueOf(m.on)));
        for (Hat h : Hat.values()) if (h.name().equals(p.getProperty("hat"))) Hat.selected = h;
        for (SwordSkin w : SwordSkin.values()) if (w.name().equals(p.getProperty("sword"))) SwordSkin.selected = w;
        for (Sky s : Sky.values()) if (s.name().equals(p.getProperty("sky"))) Sky.selected = s;
        for (Cursor c : Cursor.values()) if (c.name().equals(p.getProperty("cursor"))) Cursor.selected = c;
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : Module.values()) p.setProperty(m.name(), String.valueOf(m.on));
        p.setProperty("hat", Hat.selected.name());
        p.setProperty("cursor", Cursor.selected.name());
        p.setProperty("sky", Sky.selected.name());
        p.setProperty("sword", SwordSkin.selected.name());
        try (var out = Files.newOutputStream(FILE)) {
            p.store(out, "Mirage settings");
        } catch (IOException e) {
            System.err.println("Mirage: could not save settings: " + e.getMessage());
        }
    }
}
