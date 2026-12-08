package com.vibevisual.mod.gui.screen;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.vibevisual.mod.gui.util.RenderUtils;
import com.vibevisual.mod.gui.util.UiText;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.CreateWorldScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.NativeImage;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.storage.WorldSummary;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VibeSingleplayerScreen extends Screen {
    private static final ResourceLocation UNKNOWN = new ResourceLocation("textures/misc/unknown_server.png");
    private static final Map<String, ResourceLocation> ICONS = new HashMap<>();
    private static final int CARD_W = 200, CARD_H = 60, GAP = 8, TOP = 58, ICON = 48, BAR_W = 6;

    private final Screen parent;
    private final List<WorldSummary> worlds = new ArrayList<>();
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd.MM.yyyy HH:mm");
    private int cols = 1, visibleRows = 1, scrollRow = 0;
    private boolean draggingBar = false;

    public VibeSingleplayerScreen(Screen parent) {
        super(new StringTextComponent("Одиночная игра"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        worlds.clear();
        try {
            worlds.addAll(this.minecraft.getLevelSource().getLevelList());
            Collections.sort(worlds);
        } catch (Exception ignored) {
        }
        cols = Math.max(1, Math.min(3, (this.width - 50) / (CARD_W + GAP)));
        visibleRows = Math.max(1, (this.height - TOP - 44) / (CARD_H + GAP));
        this.addButton(new Button(this.width / 2 - 50, this.height - 32, 100, 20,
                new StringTextComponent("Назад"), b -> this.minecraft.setScreen(parent)));
    }

    private int totalRows() {
        return (worlds.size() + 1 + cols - 1) / cols;
    }

    private int maxScroll() {
        return Math.max(0, totalRows() - visibleRows);
    }

    private int gridW() {
        return cols * CARD_W + (cols - 1) * GAP;
    }

    private int startX() {
        return (this.width - gridW()) / 2;
    }

    private int barX() {
        return startX() + gridW() + 8;
    }

    private int barH() {
        return visibleRows * (CARD_H + GAP) - GAP;
    }

    private int thumbH() {
        return Math.max(24, barH() * visibleRows / Math.max(1, totalRows()));
    }

    private int thumbY() {
        int travel = barH() - thumbH();
        return TOP + (maxScroll() == 0 ? 0 : travel * scrollRow / maxScroll());
    }

    private void setScrollFromMouse(double my) {
        int travel = Math.max(1, barH() - thumbH());
        double t = (my - TOP - thumbH() / 2.0) / travel;
        scrollRow = Math.max(0, Math.min(maxScroll(), (int) Math.round(t * maxScroll())));
    }

    private boolean onBar(double mx, double my) {
        return maxScroll() > 0 && mx >= barX() - 4 && mx <= barX() + BAR_W + 4 && my >= TOP && my <= TOP + barH();
    }

    private int cardIndexAt(double mx, double my) {
        int lx = (int) mx - startX();
        int ly = (int) my - TOP;
        if (lx < 0 || ly < 0) return -1;
        int c = lx / (CARD_W + GAP), r = ly / (CARD_H + GAP);
        if (lx % (CARD_W + GAP) >= CARD_W || ly % (CARD_H + GAP) >= CARD_H) return -1;
        if (c >= cols || r >= visibleRows) return -1;
        int idx = (scrollRow + r) * cols + c;
        return idx <= worlds.size() ? idx : -1;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        scrollRow = Math.max(0, Math.min(maxScroll(), scrollRow - (int) Math.signum(delta)));
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        if (button != 0) return false;
        if (onBar(mx, my)) {
            draggingBar = true;
            setScrollFromMouse(my);
            return true;
        }
        int idx = cardIndexAt(mx, my);
        if (idx < 0) return false;
        if (idx == 0) {
            this.minecraft.setScreen(CreateWorldScreen.create(this));
        } else {
            this.minecraft.loadLevel(worlds.get(idx - 1).getLevelId());
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (draggingBar) {
            setScrollFromMouse(my);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        draggingBar = false;
        return super.mouseReleased(mx, my, button);
    }

    private ResourceLocation iconFor(WorldSummary w) {
        String key = w.getLevelId();
        ResourceLocation loc = ICONS.get(key);
        if (loc != null) return loc;
        loc = UNKNOWN;
        try {
            File f = w.getIcon();
            if (f != null && f.isFile()) {
                try (InputStream in = new FileInputStream(f)) {
                    NativeImage img = NativeImage.read(in);
                    loc = this.minecraft.getTextureManager().register(
                            "vibe_world_" + Integer.toHexString(key.hashCode()), new DynamicTexture(img));
                }
            }
        } catch (Exception ignored) {
        }
        ICONS.put(key, loc);
        return loc;
    }

    private static String mode(WorldSummary w) {
        String n = w.getGameMode() == null ? "" : w.getGameMode().getName();
        switch (n) {
            case "creative": return "Творческий";
            case "adventure": return "Приключение";
            case "spectator": return "Наблюдатель";
            default: return "Выживание";
        }
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float pt) {
        RenderUtils.drawPanorama(ms, this.width, this.height, pt);
        UiText.drawCentered(ms, "Одиночная игра", this.width / 2f, 22, 0xFFFFFFFF);
        UiText.drawCentered(ms, "Миров: " + worlds.size(), this.width / 2f, 36, 0xFFBBBBBB);

        int hover = draggingBar ? -1 : cardIndexAt(mouseX, mouseY);
        int sx = startX();
        for (int r = 0; r < visibleRows; r++) {
            for (int c = 0; c < cols; c++) {
                int idx = (scrollRow + r) * cols + c;
                if (idx > worlds.size()) break;
                int x = sx + c * (CARD_W + GAP), y = TOP + r * (CARD_H + GAP);
                boolean hov = idx == hover;
                int pad = hov ? 1 : 0;
                RenderUtils.fillRoundRect(ms, x - pad, y - pad, CARD_W + pad * 2, CARD_H + pad * 2, 7,
                        hov ? 0xFFFFFFFF : 0x55FFFFFF);
                RenderUtils.fillRoundRect(ms, x, y, CARD_W, CARD_H, 7, hov ? 0xF0262626 : 0xE0141414);

                if (idx == 0) {
                    UiText.draw(ms, "+", x + 20, y + 18, 0xFFFFFFFF);
                    UiText.draw(ms, "Создать новый мир", x + 56, y + 26, 0xFFFFFFFF);
                } else {
                    WorldSummary w = worlds.get(idx - 1);
                    this.minecraft.getTextureManager().bind(iconFor(w));
                    RenderSystem.enableBlend();
                    RenderSystem.color4f(1f, 1f, 1f, 1f);
                    AbstractGui.blit(ms, x + 6, y + 6, ICON, ICON, 0f, 0f, 64, 64, 64, 64);
                    int tx = x + ICON + 14;
                    UiText.draw(ms, UiText.trim(w.getLevelName(), CARD_W - ICON - 22), tx, y + 10, 0xFFFFFFFF);
                    UiText.draw(ms, mode(w), tx, y + 26, 0xFFAAAAAA);
                    UiText.draw(ms, fmt.format(new Date(w.getLastPlayed())), tx, y + 41, 0xFF777777);
                }
            }
        }

        if (maxScroll() > 0) {
            int bx = barX();
            RenderUtils.fillRoundRect(ms, bx, TOP, BAR_W, barH(), 3, 0x66000000);
            boolean hot = draggingBar || onBar(mouseX, mouseY);
            RenderUtils.fillRoundRect(ms, bx, thumbY(), BAR_W, thumbH(), 3, hot ? 0xFFFFFFFF : 0xCCBBBBBB);
        }
        super.render(ms, mouseX, mouseY, pt);
    }
}
