package com.vibevisual.mod.gui.component;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.vibevisual.mod.gui.util.RenderUtils;
import com.vibevisual.mod.gui.util.SmoothTex;
import com.vibevisual.mod.gui.util.UiText;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;

public class VibeIconButton extends Button {
    private final String label;
    private final String icon;
    private float anim = 0f;

    public VibeIconButton(int x, int y, int size, String label, String icon, IPressable onPress) {
        super(x, y, size, size, StringTextComponent.EMPTY, onPress);
        this.label = label;
        this.icon = icon;
    }

    @Override
    public void renderButton(MatrixStack ms, int mouseX, int mouseY, float pt) {
        boolean hov = mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
        anim += ((hov ? 1f : 0f) - anim) * Math.min(1f, 0.35f * (pt + 0.5f));
        float cx = x + width / 2f, cy = y + height / 2f;
        float r = width / 2f + anim * 2f;

        int g = 16 + Math.round(anim * 28);
        int disc = 0xFF000000 | (g << 16) | (g << 8) | g;
        RenderUtils.fillCircle(ms, cx, cy, r + 1.2f, 0xFFFFFFFF);
        RenderUtils.fillCircle(ms, cx, cy, r, disc);

        ResourceLocation tex;
        switch (icon) {
            case "play": tex = SmoothTex.play(); break;
            case "server": tex = SmoothTex.users(); break;
            case "gear": tex = SmoothTex.gear(); break;
            default: tex = SmoothTex.power();
        }
        SmoothTex.draw(ms, tex, cx + (icon.equals("play") ? 0.8f : 0f), cy, r * 1.25f, 0xFFFFFFFF);

        int a = Math.round(anim * 255);
        if (a > 8) UiText.drawCentered(ms, label, cx, y + height + 6, (a << 24) | 0xFFFFFF);
    }
}
