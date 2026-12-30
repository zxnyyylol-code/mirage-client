package com.mirage;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

import java.util.concurrent.ThreadLocalRandom;

/** Particles made on your own computer only. */
public final class Effects {
    private static int ticks;

    public static void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        if (!(Module.PETALS.on || Module.SNOW.on || Module.FIREFLIES.on || Module.TRAIL.on || Module.HEARTS.on)) return;
        ticks++;
        if (Module.PETALS.on) around(mc, ParticleTypes.CHERRY_LEAVES, 1, 2, 7);
        if (Module.SNOW.on) around(mc, ParticleTypes.SNOWFLAKE, 2, 2, 7);
        if (Module.FIREFLIES.on && ticks % 4 == 0) around(mc, ParticleTypes.FIREFLY, 1, 0, 3);

        var p = mc.player;
        boolean moving = p.getDeltaMovement().horizontalDistanceSqr() > 0.005;
        if (Module.TRAIL.on && moving)
            mc.level.addParticle(ParticleTypes.END_ROD, p.getX(), p.getY() + 0.1, p.getZ(), 0, 0.01, 0);
        if (Module.HEARTS.on && ticks % 12 == 0) around(mc, ParticleTypes.HEART, 1, 1, 3);
    }

    private static void around(Minecraft mc, ParticleOptions type, int count, double low, double high) {
        var r = ThreadLocalRandom.current();
        for (int i = 0; i < count; i++) {
            mc.level.addParticle(type,
                    mc.player.getX() + r.nextDouble(-10, 10),
                    mc.player.getY() + r.nextDouble(low, high),
                    mc.player.getZ() + r.nextDouble(-10, 10), 0, 0, 0);
        }
    }
}
