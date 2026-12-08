package com.vibevisual.mod.gui.util;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.StringTextComponent;

public class UiText {
    public static final ResourceLocation FONT = new ResourceLocation("vibevisual", "ui");
    public static final ResourceLocation FONT_BIG = new ResourceLocation("vibevisual", "big");

    private static IReorderingProcessor make(String s, ResourceLocation f) {
        return new StringTextComponent(s).withStyle(Style.EMPTY.withFont(f)).getVisualOrderText();
    }

    public static IReorderingProcessor of(String s) {
        return make(s, FONT);
    }

    public static int width(String s) {
        return Minecraft.getInstance().font.width(of(s));
    }

    public static void draw(MatrixStack ms, String s, float x, float y, int color) {
        Minecraft.getInstance().font.drawShadow(ms, of(s), x, y, color);
    }

    public static void drawCentered(MatrixStack ms, String s, float cx, float y, int color) {
        draw(ms, s, cx - width(s) / 2.0f, y, color);
    }

    public static void drawBigCentered(MatrixStack ms, String s, float cx, float y, int color) {
        IReorderingProcessor p = make(s, FONT_BIG);
        Minecraft.getInstance().font.drawShadow(ms, p, cx - Minecraft.getInstance().font.width(p) / 2.0f, y, color);
    }

    public static String trim(String s, int maxWidth) {
        if (width(s) <= maxWidth) return s;
        while (s.length() > 1 && width(s + "\u2026") > maxWidth) s = s.substring(0, s.length() - 1);
        return s + "\u2026";
    }
}
