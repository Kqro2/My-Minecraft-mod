package com.example.quickhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class HudScreen extends Screen {
    public HudScreen() {
        super(Text.literal("Quick HUD"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 60;
        for (int i = 0; i < QuickHud.NAMES.length; i++) {
            final int index = i;
            addDrawableChild(ButtonWidget.builder(label(index), button -> {
                QuickHud.ENABLED[index] = !QuickHud.ENABLED[index];
                button.setMessage(label(index));
                QuickHud.save();
            }).dimensions(x, y + i * 24, 200, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(x, y + 108, 200, 20).build());
    }

    private static Text label(int i) {
        return Text.literal(QuickHud.NAMES[i] + ": " + (QuickHud.ENABLED[i] ? "ON" : "OFF"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 80, 0xFFFFFF);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (QuickHud.openKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
