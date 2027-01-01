package dev.aetheris.mixin.client;

import dev.aetheris.client.FrameClock;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Minimal frame-time probe (F-1338..F-1340). Single allowlisted client mixin; observes render
 * duration only and never mutates camera, input or gameplay state.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void aetheris$frameStart(DeltaTracker deltaTracker, boolean tick, CallbackInfo ci) {
        FrameClock.begin();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void aetheris$frameEnd(DeltaTracker deltaTracker, boolean tick, CallbackInfo ci) {
        FrameClock.end();
    }
}
