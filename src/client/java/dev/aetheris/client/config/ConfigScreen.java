package dev.aetheris.client.config;

import dev.aetheris.core.ConfigSanitizer;
import dev.aetheris.core.Preset;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Minimal diegetic settings panel: presets, accessibility and overlay toggle. */
public final class ConfigScreen extends Screen {
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Component.literal("Aetheris Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ClientConfig.Data cfg = ClientConfig.get();
        int cx = this.width / 2;
        int y = 56;

        this.addRenderableWidget(Button.builder(
                Component.literal("Quality: " + ClientConfig.preset().name()),
                b -> {
                    Preset next = ClientConfig.preset().upgrade();
                    if (next == ClientConfig.preset()) next = Preset.POTATO;
                    cfg.preset = next.name();
                    cfg.particleBudget = ConfigSanitizer.particleBudget(cfg.particleBudget, next);
                    ClientConfig.save();
                    if (Minecraft.getInstance().player != null) {
                        Minecraft.getInstance().player.displayClientMessage(
                                Component.literal("Aetheris quality: " + next.name()), true);
                    }
                    rebuild();
                }).bounds(cx - 110, y, 220, 22).build());
        y += 28;

        this.addRenderableWidget(Button.builder(
                Component.literal("Auto quality: " + onOff(cfg.autoQuality)),
                b -> { cfg.autoQuality = !cfg.autoQuality; ClientConfig.save(); rebuild(); })
                .bounds(cx - 110, y, 220, 22).build());
        y += 28;

        this.addRenderableWidget(Button.builder(
                Component.literal("Photosensitivity safe: " + onOff(cfg.photosensitivitySafeMode)),
                b -> { cfg.photosensitivitySafeMode = !cfg.photosensitivitySafeMode; ClientConfig.save(); rebuild(); })
                .bounds(cx - 110, y, 220, 22).build());
        y += 28;

        this.addRenderableWidget(Button.builder(
                Component.literal("Motion comfort: " + onOff(cfg.motionComfort)),
                b -> { cfg.motionComfort = !cfg.motionComfort; ClientConfig.save(); rebuild(); })
                .bounds(cx - 110, y, 220, 22).build());
        y += 28;

        this.addRenderableWidget(Button.builder(
                Component.literal("Telemetry overlay: " + onOff(cfg.showHudOverlay)),
                b -> { cfg.showHudOverlay = !cfg.showHudOverlay; ClientConfig.save(); rebuild(); })
                .bounds(cx - 110, y, 220, 22).build());
        y += 36;

        this.addRenderableWidget(Button.builder(Component.literal("Done"),
                b -> onClose()).bounds(cx - 110, y, 220, 22).build());
    }

    private void rebuild() {
        this.clearWidgets();
        this.init();
    }

    private static String onOff(boolean value) { return value ? "ON" : "OFF"; }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 24, 0xE6F5FF);
        graphics.drawCenteredString(this.font,
                Component.literal("Accessibility overrides always win. Vanilla readability untouched."),
                this.width / 2, 40, 0x99BBCC);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) this.minecraft.setScreen(parent);
    }
}
