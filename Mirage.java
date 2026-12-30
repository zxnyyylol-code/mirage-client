package com.mirage;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.KeyMapping;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class Mirage implements ClientModInitializer {
    private Integer savedFov; // non-null while zooming
    private boolean wasSprintOn;

    @Override
    public void onInitializeClient() {
        Config.load();
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("mirage", "main"));
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.mirage.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        KeyMapping zoom = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.mirage.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("mirage", "hud"), new Hud());

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof AvatarRenderer<?> avatar) helper.register(new HatLayer(avatar));
        });

        ScreenEvents.AFTER_INIT.register((client, screen, w, h) ->
                ScreenEvents.afterRender(screen).register((s, graphics, mouseX, mouseY, delta) -> Cursor.apply()));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new MenuScreen());
            zoom(mc, zoom.isDown());
            sprint(mc);
            Effects.tick(mc);
        });
    }

    private void zoom(Minecraft mc, boolean held) {
        if (held && savedFov == null) {
            savedFov = mc.options.fov().get();
            mc.options.fov().set(30);
        } else if (!held && savedFov != null) {
            mc.options.fov().set(savedFov);
            savedFov = null;
        }
    }

    private void sprint(Minecraft mc) {
        boolean on = Module.SPRINT.on;
        // Only touch the key while the feature is on, or once when it is switched off.
        if (mc.player != null && (on || wasSprintOn)) {
            KeyMapping key = mc.options.keySprint;
            // In vanilla "Toggle" mode every press flips the key, so press only to change it.
            if (key.isDown() != on) key.setDown(mc.options.toggleSprint().get() || on);
            wasSprintOn = on;
        }
    }
}
