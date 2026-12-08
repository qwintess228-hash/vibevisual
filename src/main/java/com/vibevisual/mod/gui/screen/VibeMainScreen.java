package com.vibevisual.mod.gui.screen;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.vibevisual.mod.gui.component.VibeIconButton;
import com.vibevisual.mod.gui.util.RenderUtils;
import com.vibevisual.mod.gui.util.UiText;
import net.minecraft.client.gui.screen.MultiplayerScreen;
import net.minecraft.client.gui.screen.OptionsScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.StringTextComponent;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class VibeMainScreen extends Screen {
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, d MMMM", new Locale("ru"));

    public VibeMainScreen() {
        super(new StringTextComponent("VibeMainScreen"));
    }

    @Override
    protected void init() {
        int size = 32, gap = 22;
        int total = size * 4 + gap * 3;
        int sx = (this.width - total) / 2;
        int y = (int) (this.height * 0.74f);
        this.addButton(new VibeIconButton(sx, y, size, "Одиночная игра", "play",
                b -> this.minecraft.setScreen(new VibeSingleplayerScreen(this))));
        this.addButton(new VibeIconButton(sx + (size + gap), y, size, "Сетевая игра", "server",
                b -> this.minecraft.setScreen(new MultiplayerScreen(this))));
        this.addButton(new VibeIconButton(sx + (size + gap) * 2, y, size, "Настройки", "gear",
                b -> this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options))));
        this.addButton(new VibeIconButton(sx + (size + gap) * 3, y, size, "Выход", "power",
                b -> this.minecraft.stop()));
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float pt) {
        RenderUtils.drawPanorama(ms, this.width, this.height, pt);

        Date now = new Date();
        String date = dateFormat.format(now);
        if (!date.isEmpty()) date = date.substring(0, 1).toUpperCase() + date.substring(1);
        String name = this.minecraft.getUser().getName();

        UiText.drawCentered(ms, "Здравствуйте, " + name, this.width / 2f, this.height * 0.14f, 0xFFFFFFFF);
        UiText.drawCentered(ms, date, this.width / 2f, this.height * 0.22f, 0xFFD8D8D8);
        UiText.drawBigCentered(ms, timeFormat.format(now), this.width / 2f, this.height * 0.29f, 0xFFFFFFFF);

        super.render(ms, mouseX, mouseY, pt);
    }
}
