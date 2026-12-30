package com.mirage.mixin;

import com.mirage.Sky;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tints the horizon to match the sky. Water and lava fog are left alone. */
@Mixin(AtmosphericFogEnvironment.class)
public class FogMixin {
    @Inject(method = "getBaseColor", at = @At("RETURN"), cancellable = true)
    private void mirage$horizon(ClientLevel level, Camera camera, int distance, float partial,
                                CallbackInfoReturnable<Integer> cir) {
        if (Sky.selected != Sky.NONE && level.dimension() == Level.OVERWORLD) {
            cir.setReturnValue(Sky.selected.horizon());
        }
    }
}
