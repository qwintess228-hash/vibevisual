package com.vibevisual.mod;

import com.vibevisual.mod.event.ClientGuiHandler;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod("vibevisual")
public class VibeVisualMod {
    public VibeVisualMod() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            MinecraftForge.EVENT_BUS.register(new ClientGuiHandler());
        }
    }
}
