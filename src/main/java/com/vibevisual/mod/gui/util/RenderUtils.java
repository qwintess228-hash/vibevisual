package com.vibevisual.mod.gui.util;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraft.client.renderer.RenderSkybox;
import net.minecraft.util.ResourceLocation;

public class RenderUtils {
    private static final ResourceLocation OVERLAY = new ResourceLocation("textures/gui/title/background/panorama_overlay.png");
    private static RenderSkybox panorama;

    public static void drawPanorama(MatrixStack ms, int w, int h, float partialTicks) {
        if (panorama == null) panorama = new RenderSkybox(MainMenuScreen.CUBE_MAP);
        panorama.render(partialTicks, 1.0F);

        Minecraft.getInstance().getTextureManager().bind(OVERLAY);
        RenderSystem.enableBlend();
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        AbstractGui.blit(ms, 0, 0, w, h, 0.0F, 0.0F, 16, 128, 16, 128);

        AbstractGui.fill(ms, 0, 0, w, h, 0x3A0B1220);
        fillVGradient(ms, 0, 0, w, h, 0x22FFFFFF, 0x66000000);
    }

    public static void fillVGradient(MatrixStack ms, int x, int y, int w, int h, int top, int bottom) {
        int step = 4;
        for (int i = 0; i < h; i += step) {
            float t = (float) i / Math.max(1, h);
            int a = (int) (((top >>> 24) & 255) * (1 - t) + ((bottom >>> 24) & 255) * t);
            int r = (int) (((top >> 16) & 255) * (1 - t) + ((bottom >> 16) & 255) * t);
            int g = (int) (((top >> 8) & 255) * (1 - t) + ((bottom >> 8) & 255) * t);
            int b = (int) ((top & 255) * (1 - t) + (bottom & 255) * t);
            AbstractGui.fill(ms, x, y + i, x + w, Math.min(y + h, y + i + step), (a << 24) | (r << 16) | (g << 8) | b);
        }
    }

    public static void fillRoundRect(MatrixStack ms, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        AbstractGui.fill(ms, x + r, y, x + w - r, y + h, color);
        AbstractGui.fill(ms, x, y + r, x + r, y + h - r, color);
        AbstractGui.fill(ms, x + w - r, y + r, x + w, y + h - r, color);
        ResourceLocation d = SmoothTex.disc();
        SmoothTex.drawQuadrant(ms, d, x, y, r, 0, 0, color);
        SmoothTex.drawQuadrant(ms, d, x + w - r, y, r, 1, 0, color);
        SmoothTex.drawQuadrant(ms, d, x, y + h - r, r, 0, 1, color);
        SmoothTex.drawQuadrant(ms, d, x + w - r, y + h - r, r, 1, 1, color);
    }

    public static void fillCircle(MatrixStack ms, float cx, float cy, float r, int color) {
        SmoothTex.draw(ms, SmoothTex.disc(), cx, cy, r * 2f, color);
    }
}
