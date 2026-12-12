package com.fpsbooster.mixin;

import com.fpsbooster.config.FpsBoosterConfig;
import com.fpsbooster.memory.MemoryOptimizer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.debug.DebugColumn;
import net.minecraft.client.gui.components.debug.DebugGroupContents;
import net.minecraft.client.gui.components.debug.DebugGroups;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Add diagnostics to the native 26.4 debug layout, respecting its scale and columns. */
@Mixin(DebugColumn.class)
public abstract class DebugScreenOverlayMixin {
    @Shadow @Final private DebugColumn.Side side;

    @Inject(method = "add", at = @At("HEAD"))
    private void onAdd(DebugGroupContents contents, GuiGraphicsExtractor graphics,
                       Font font, int height, CallbackInfo ci) {
        if (side != DebugColumn.Side.LEFT || contents.group() != DebugGroups.PRIORITY) return;
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.debugEntries == null || !client.debugEntries.isOverlayVisible()) return;
        FpsBoosterConfig config = FpsBoosterConfig.getInstance();
        contents.lines().add("§a[Max FPS Booster]§r RAM: " + MemoryOptimizer.getUsedMemoryMb()
                + "MB/" + MemoryOptimizer.getMaxMemoryMb() + "MB (" + MemoryOptimizer.getMemoryUsagePercent() + "%)");
        contents.lines().add("§a[Max FPS Booster]§r EntityCull: " + (config.entityCulling ? "§aON" : "§cOFF")
                + "§r | BlockCull: " + (config.blockEntityCulling ? "§aON" : "§cOFF")
                + "§r | ParticleCull: " + (config.particleCulling ? "§aON" : "§cOFF"));
    }
}
