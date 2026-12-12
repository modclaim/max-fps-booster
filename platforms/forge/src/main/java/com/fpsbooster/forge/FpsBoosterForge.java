package com.fpsbooster.forge;

import com.fpsbooster.config.FpsBoosterConfig;
import com.fpsbooster.gui.FpsBoosterConfigScreen;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod("max_fps_booster")
public final class FpsBoosterForge {
    public FpsBoosterForge(FMLJavaModLoadingContext context) {
        FpsBoosterConfig.setConfigDirectory(FMLPaths.CONFIGDIR.get());
        FpsBoosterConfig.getInstance();
        context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(FpsBoosterConfigScreen::new));
    }
}
