package com.shieldmace.gui;

import com.shieldmace.config.ShieldMaceConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;

public class ShieldMaceConfigScreen extends Screen {
    private final Screen parent;

    public ShieldMaceConfigScreen(Screen parent) {
        super(Component.translatable("screen.shieldmace.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ShieldMaceConfig cfg = ShieldMaceConfig.get();

        int centerX = this.width / 2;
        int colWidth = 150;
        int fullWidth = 310;
        int leftX = centerX - 155;
        int rightX = centerX + 5;
        int y = 36;
        int step = 24;

        // Row 1: Mod Enabled + Active Blocking
        this.addRenderableWidget(Button.builder(
                Component.literal("Mod: " + (cfg.enabled ? "ON" : "OFF")),
                b -> {
                    cfg.enabled = !cfg.enabled;
                    b.setMessage(Component.literal("Mod: " + (cfg.enabled ? "ON" : "OFF")));
                    ShieldMaceConfig.save();
                }).bounds(leftX, y, colWidth, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Active Block Only: " + (cfg.requireActiveBlocking ? "ON" : "OFF")),
                b -> {
                    cfg.requireActiveBlocking = !cfg.requireActiveBlocking;
                    b.setMessage(Component.literal("Active Block Only: " + (cfg.requireActiveBlocking ? "ON" : "OFF")));
                    ShieldMaceConfig.save();
                }).bounds(rightX, y, colWidth, 20).build());
        y += step;

        // Row 2: Trigger Weapons (Sword, Axe, Spear)
        int thirdW = 100;
        this.addRenderableWidget(Button.builder(
                Component.literal("Sword: " + (cfg.triggerOnSword ? "ON" : "OFF")),
                b -> {
                    cfg.triggerOnSword = !cfg.triggerOnSword;
                    b.setMessage(Component.literal("Sword: " + (cfg.triggerOnSword ? "ON" : "OFF")));
                    ShieldMaceConfig.save();
                }).bounds(leftX, y, thirdW, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Axe: " + (cfg.triggerOnAxe ? "ON" : "OFF")),
                b -> {
                    cfg.triggerOnAxe = !cfg.triggerOnAxe;
                    b.setMessage(Component.literal("Axe: " + (cfg.triggerOnAxe ? "ON" : "OFF")));
                    ShieldMaceConfig.save();
                }).bounds(leftX + 105, y, thirdW, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Spear: " + (cfg.triggerOnSpear ? "ON" : "OFF")),
                b -> {
                    cfg.triggerOnSpear = !cfg.triggerOnSpear;
                    b.setMessage(Component.literal("Spear: " + (cfg.triggerOnSpear ? "ON" : "OFF")));
                    ShieldMaceConfig.save();
                }).bounds(leftX + 210, y, thirdW, 20).build());
        y += step;

        // Row 3: Swap Mode
        this.addRenderableWidget(Button.builder(
                Component.literal("Swap Mode: " + cfg.swapMode.getDisplayName()),
                b -> {
                    cfg.swapMode = cfg.swapMode.next();
                    b.setMessage(Component.literal("Swap Mode: " + cfg.swapMode.getDisplayName()));
                    ShieldMaceConfig.save();
                }).bounds(leftX, y, fullWidth, 20).build());
        y += step;

        // Row 4: Min Fall Distance Slider (1.0 - 20.0 blocks)
        this.addRenderableWidget(new FallDistanceSlider(leftX, y, fullWidth, 20, cfg));
        y += step;

        // Row 5: Mace Attack Delay Slider (1 - 100 ms)
        this.addRenderableWidget(new IntMillisSlider(
                leftX, y, fullWidth, 20,
                "Mace Attack Delay", 1, 100, cfg.maceAttackDelayMs,
                val -> {
                    cfg.maceAttackDelayMs = val;
                    ShieldMaceConfig.save();
                }));
        y += step;

        // Row 6: Axe Attack Delay (0 - 100 ms) & Axe->Mace Swap Delay (0 - 100 ms)
        this.addRenderableWidget(new IntMillisSlider(
                leftX, y, colWidth, 20,
                "Axe Hit Delay", 0, 100, cfg.axeAttackDelayMs,
                val -> {
                    cfg.axeAttackDelayMs = val;
                    ShieldMaceConfig.save();
                }));

        this.addRenderableWidget(new IntMillisSlider(
                rightX, y, colWidth, 20,
                "Mace Swap Delay", 0, 100, cfg.axeToMaceDelayMs,
                val -> {
                    cfg.axeToMaceDelayMs = val;
                    ShieldMaceConfig.save();
                }));
        y += step;

        // Row 7: Return to Original Slot + Return Delay (1 - 100 ms)
        this.addRenderableWidget(Button.builder(
                Component.literal("Return Slot: " + (cfg.returnToOriginalSlot ? "ON" : "OFF")),
                b -> {
                    cfg.returnToOriginalSlot = !cfg.returnToOriginalSlot;
                    b.setMessage(Component.literal("Return Slot: " + (cfg.returnToOriginalSlot ? "ON" : "OFF")));
                    ShieldMaceConfig.save();
                }).bounds(leftX, y, colWidth, 20).build());

        this.addRenderableWidget(new IntMillisSlider(
                rightX, y, colWidth, 20,
                "Return Delay", 1, 100, cfg.returnSlotDelayMs,
                val -> {
                    cfg.returnSlotDelayMs = val;
                    ShieldMaceConfig.save();
                }));

        // Bottom Buttons: Reset Defaults + Done
        int bottomY = this.height - 28;
        this.addRenderableWidget(Button.builder(
                Component.literal("Reset Defaults"),
                b -> {
                    cfg.resetDefaults();
                    this.rebuildWidgets();
                }).bounds(leftX, bottomY, colWidth, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.done"),
                b -> this.onClose())
                .bounds(rightX, bottomY, colWidth, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 14, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    private static class IntMillisSlider extends AbstractSliderButton {
        private final String label;
        private final int min;
        private final int max;
        private final IntConsumer onChange;
        private int currentVal;

        IntMillisSlider(int x, int y, int width, int height, String label, int min, int max, int initial, IntConsumer onChange) {
            super(x, y, width, height, Component.empty(), (double) (initial - min) / (max - min));
            this.label = label;
            this.min = min;
            this.max = max;
            this.currentVal = initial;
            this.onChange = onChange;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            String suffix = currentVal == 0 ? "0 ms (Instant)" : currentVal + " ms";
            this.setMessage(Component.literal(label + ": " + suffix));
        }

        @Override
        protected void applyValue() {
            int val = (int) Math.round(min + this.value * (max - min));
            val = Math.max(min, Math.min(max, val));
            if (val != currentVal) {
                currentVal = val;
                onChange.accept(val);
            }
        }
    }

    private static class FallDistanceSlider extends AbstractSliderButton {
        private static final double MIN = 1.0;
        private static final double MAX = 20.0;
        private final ShieldMaceConfig cfg;

        FallDistanceSlider(int x, int y, int width, int height, ShieldMaceConfig cfg) {
            super(x, y, width, height, Component.empty(), (cfg.minFallDistance - MIN) / (MAX - MIN));
            this.cfg = cfg;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.literal(String.format("Min Fall Distance: > %.1f blocks", cfg.minFallDistance)));
        }

        @Override
        protected void applyValue() {
            double raw = MIN + this.value * (MAX - MIN);
            double snapped = Math.round(raw * 2.0) / 2.0;
            cfg.minFallDistance = Math.max(MIN, Math.min(MAX, snapped));
            ShieldMaceConfig.save();
        }
    }
}
