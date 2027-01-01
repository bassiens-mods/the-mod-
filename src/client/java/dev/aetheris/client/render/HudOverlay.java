package dev.aetheris.client.render;

import dev.aetheris.client.AetherisClient;
import dev.aetheris.client.FrameClock;
import dev.aetheris.client.compat.CompatibilityProbe;
import dev.aetheris.client.config.ClientConfig;
import dev.aetheris.core.QualityManager;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Toggleable, zero-clutter telemetry overlay (F-824 / Chapter 50). Off by default. */
public final class HudOverlay {
    private HudOverlay() {}

    public static void register() {
        HudRenderCallback.EVENT.register(HudOverlay::render);
    }

    private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (!ClientConfig.get().showHudOverlay || client.options.hideGui
                || client.level == null || client.player == null) return;

        QualityManager quality = AetherisClient.quality();
        float intensity = AetherisClient.cells().intensityAt(client.player.getX(), client.player.getZ());
        String line1 = String.format(java.util.Locale.ROOT,
                "Aetheris  p95 %.1fms  ema %.1fms  %s%s",
                FrameClock.BUDGET.p95Millis(), FrameClock.BUDGET.emaMillis(),
                quality.preset(), quality.autoQuality() ? " (auto)" : "");
        String line2 = String.format(java.util.Locale.ROOT,
                "storm %.2f  particles %d/%d  bridge %s",
                intensity, AetherisClient.particles().alive(), AetherisClient.particles().capacity(),
                AetherisClient.cells().isBridged(client.level.getGameTime()));

        int x = 8;
        int y = 8;
        int width = Math.max(client.font.width(line1), client.font.width(line2)) + 12;
        graphics.fill(x, y, x + width, y + 30, 0x88000000);
        graphics.drawString(client.font, line1, x + 6, y + 4, 0xE6F5FF, false);
        graphics.drawString(client.font, line2, x + 6, y + 16, 0xA8D8EA, false);
        if (client.getDebugOverlay().showDebugScreen()) {
            graphics.drawString(client.font, "compat: " + CompatibilityProbe.summary(),
                    x + 6, y + 34, 0x88AABB, false);
        }
    }
}
