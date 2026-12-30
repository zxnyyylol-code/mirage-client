package com.mirage.mixin;

import com.mirage.Sky;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.SkyRenderState;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public class SkyRendererMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void mirage$sky(ClientLevel level, float partial, Camera camera, SkyRenderState state, CallbackInfo ci) {
        if (Sky.selected == Sky.NONE || level.dimension() != Level.OVERWORLD) return;
        state.skyColor = Sky.selected.top();
        state.sunriseAndSunsetColor = 0; // hide the vanilla orange glow
        state.starBrightness = Sky.selected.stars;
    }
}
