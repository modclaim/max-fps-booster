package com.fpsbooster.neoforge;

import com.fpsbooster.config.FpsBoosterConfig;
import com.fpsbooster.gui.FpsBoosterConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = "max_fps_booster", dist = Dist.CLIENT)
public final class FpsBoosterNeoForge {
    public FpsBoosterNeoForge(ModContainer container) {
        FpsBoosterConfig.setConfigDirectory(FMLPaths.CONFIGDIR.get());
        FpsBoosterConfig.getInstance();
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (mod, parent) -> new FpsBoosterConfigScreen(parent));
    }
}
