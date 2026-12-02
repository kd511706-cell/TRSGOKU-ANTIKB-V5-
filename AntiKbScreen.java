package com.void.antikb;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class AntiKbScreen extends Screen {
    public AntiKbScreen(Screen parent) { super(Text.literal("Network Settings")); }
    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = this.height / 2 - 70;
        this.addDrawableChild(ButtonWidget.builder(toggleLabel(), b -> {
            AntiKbConfig.enabled = !AntiKbConfig.enabled;
            b.setMessage(toggleLabel());
        }).dimensions(cx - 100, top, 200, 20).build());
        this.addDrawableChild(new ScaleSlider(cx - 100, top + 24, 200, 20, AntiKbConfig.scale));
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Save profile for this server"), b -> {
            AntiKbConfig.saveCurrentProfile();
            b.setMessage(Text.literal("Saved!"));
        }).dimensions(cx - 100, top + 56, 200, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> this.close())
            .dimensions(cx - 100, top + 96, 200, 20).build());
    }
    private Text toggleLabel() { return Text.literal("Toggle: " + (AntiKbConfig.enabled ? "ON" : "OFF")); }
    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int cx = this.width / 2;
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, 20, 0xFFFFFF);
        String server = "Server: " + AntiKbConfig.currentServerKey();
        String has = AntiKbConfig.hasProfileForCurrent() ? " (saved)" : " (none)";
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal(server + has), cx, 36, 0xAAAAAA);
    }
    private static class ScaleSlider extends SliderWidget {
        ScaleSlider(int x, int y, int w, int h, double value) { super(x, y, w, h, Text.empty(), value); this.updateMessage(); }
        @Override protected void updateMessage() { this.setMessage(Text.literal(String.format("Knockback Scale: %.2f", this.value))); }
        @Override protected void applyValue() { AntiKbConfig.scale = this.value; }
    }
}
