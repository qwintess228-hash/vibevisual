package com.vibevisual.mod.gui.util;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.NativeImage;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;

public class SmoothTex {
    public static final int N = 128;
    private static final Map<String, ResourceLocation> CACHE = new HashMap<>();

    public interface Shape {
        double at(double u, double v);
    }

    public static ResourceLocation get(String name, Shape s) {
        ResourceLocation r = CACHE.get(name);
        if (r != null) return r;
        NativeImage img = new NativeImage(NativeImage.PixelFormat.RGBA, N, N, false);
        int ss = 4;
        for (int y = 0; y < N; y++) {
            for (int x = 0; x < N; x++) {
                double sum = 0;
                for (int sy = 0; sy < ss; sy++) {
                    for (int sx = 0; sx < ss; sx++) {
                        double u = ((x + (sx + 0.5) / ss) / N) * 2 - 1;
                        double v = ((y + (sy + 0.5) / ss) / N) * 2 - 1;
                        sum += s.at(u, v);
                    }
                }
                int a = (int) Math.round(255 * sum / (ss * ss));
                img.setPixelRGBA(x, y, (a << 24) | 0x00FFFFFF);
            }
        }
        r = Minecraft.getInstance().getTextureManager().register("vibe_" + name, new DynamicTexture(img));
        CACHE.put(name, r);
        return r;
    }

    private static void prep(ResourceLocation tex, int argb) {
        Minecraft.getInstance().getTextureManager().bind(tex);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        RenderSystem.color4f(((argb >> 16) & 255) / 255f, ((argb >> 8) & 255) / 255f,
                (argb & 255) / 255f, ((argb >>> 24) & 255) / 255f);
    }

    public static void draw(MatrixStack ms, ResourceLocation tex, float cx, float cy, float size, int argb) {
        prep(tex, argb);
        ms.pushPose();
        ms.translate(cx - size / 2f, cy - size / 2f, 0);
        float sc = size / N;
        ms.scale(sc, sc, 1f);
        AbstractGui.blit(ms, 0, 0, N, N, 0f, 0f, N, N, N, N);
        ms.popPose();
        RenderSystem.color4f(1f, 1f, 1f, 1f);
    }

    public static void drawQuadrant(MatrixStack ms, ResourceLocation tex, int x, int y, int r, int qx, int qy, int argb) {
        prep(tex, argb);
        AbstractGui.blit(ms, x, y, r, r, qx * (N / 2f), qy * (N / 2f), N / 2, N / 2, N, N);
        RenderSystem.color4f(1f, 1f, 1f, 1f);
    }

    public static ResourceLocation disc() {
        return get("disc", (u, v) -> u * u + v * v <= 1 ? 1 : 0);
    }

    public static ResourceLocation play() {
        return get("play", (u, v) -> (u >= -0.35 && u <= 0.65 && Math.abs(v) <= 0.62 * (0.65 - u)) ? 1 : 0);
    }

    public static ResourceLocation power() {
        return get("power", (u, v) -> {
            double r = Math.sqrt(u * u + v * v);
            boolean ring = r >= 0.52 && r <= 0.76 && !(v < 0 && Math.abs(u) < 0.26);
            boolean bar = Math.abs(u) <= 0.09 && v >= -0.8 && v <= 0.05;
            return (ring || bar) ? 1 : 0;
        });
    }

    public static ResourceLocation gear() {
        return get("gear", (u, v) -> {
            double r = Math.sqrt(u * u + v * v);
            double th = Math.atan2(v, u);
            boolean ring = r >= 0.3 && r <= 0.62;
            boolean teeth = r > 0.55 && r <= 0.82 && Math.cos(8 * th) > 0.15;
            return (ring || teeth) ? 1 : 0;
        });
    }

    public static ResourceLocation users() {
        return get("users", (u, v) -> {
            double h1 = Math.hypot(u + 0.28, v + 0.3) <= 0.24 ? 1 : 0;
            double b1 = (v <= 0.72 && Math.pow((u + 0.28) / 0.4, 2) + Math.pow((v - 0.45) / 0.4, 2) <= 1) ? 1 : 0;
            double h2 = Math.hypot(u - 0.34, v + 0.2) <= 0.2 ? 0.65 : 0;
            double b2 = (v <= 0.72 && Math.pow((u - 0.34) / 0.34, 2) + Math.pow((v - 0.45) / 0.34, 2) <= 1) ? 0.65 : 0;
            return Math.max(Math.max(h1, b1), Math.max(h2, b2));
        });
    }
}
