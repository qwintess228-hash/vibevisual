package com.vibevisual.mod.event;

import com.vibevisual.mod.gui.screen.VibeMainScreen;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ClientGuiHandler {
    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.getGui() != null && event.getGui().getClass() == MainMenuScreen.class) {
            event.setGui(new VibeMainScreen());
        }
    }
}
