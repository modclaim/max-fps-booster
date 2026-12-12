package com.fpsbooster;

import com.fpsbooster.config.FpsBoosterConfig;
import com.fpsbooster.gui.FpsBoosterConfigScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Exercise extraction/mixins in a real client and an isolated disposable world. */
@SuppressWarnings("UnstableApiUsage")
public final class FpsClientGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.setScreen(() -> new FpsBoosterConfigScreen(null));
        context.waitForScreen(FpsBoosterConfigScreen.class);
        context.waitTicks(5);
        context.takeScreenshot("max-fps-settings");
        context.clickScreenButton("gui.done");
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            context.runOnClient(client -> {
                FpsBoosterConfig config = FpsBoosterConfig.getInstance();
                config.showFrameTime = true;
                config.showMinMaxFps = true;
                config.showRamUsage = true;
            });
            context.waitTicks(10);
            context.takeScreenshot("max-fps-world-hud");
            for (FpsBoosterConfig.HudPosition position : FpsBoosterConfig.HudPosition.values()) {
                context.runOnClient(client -> {
                    FpsBoosterConfig config = FpsBoosterConfig.getInstance();
                    config.hudPosition = position;
                    config.hudScale = 1.5f;
                });
                context.waitTicks(3);
                context.takeScreenshot("max-fps-scaled-" + position.name().toLowerCase(java.util.Locale.ROOT));
            }
            context.runOnClient(client -> {
                FpsBoosterConfig config = FpsBoosterConfig.getInstance();
                config.hudPosition = FpsBoosterConfig.HudPosition.TOP_LEFT;
                config.hudScale = 1.0f;
                client.gui.hud.toggle();
            });
            context.waitTicks(3);
            context.takeScreenshot("max-fps-hidden-hud");
            context.runOnClient(client -> client.gui.hud.toggle());
            world.getServer().runCommand("execute at @p run summon minecraft:pig ~4 ~ ~");
            world.getServer().runCommand("execute at @p run setblock ~3 ~ ~ minecraft:chest");
            world.getServer().runCommand("execute at @p run particle minecraft:flame ~2 ~1 ~ 0 0 0 0 10 force");
            world.getServer().runCommand("execute at @p run summon minecraft:pig ~80 ~ ~");
            world.getServer().runCommand("execute at @p run setblock ~80 ~ ~ minecraft:chest");
            world.getServer().runCommand("execute at @p run particle minecraft:flame ~80 ~1 ~ 0 0 0 0 10 force");
            context.runOnClient(client -> client.debugEntries.setOverlayVisible(true));
            context.waitTicks(10);
            context.takeScreenshot("max-fps-debug");
            world.getServer().runCommand("gamemode spectator @p");
            context.waitFor(client -> client.player != null && client.player.isSpectator());
            context.waitTicks(5);
            context.runOnClient(client -> client.debugEntries.setOverlayVisible(false));
            context.setScreen(() -> new FpsBoosterConfigScreen(null));
            context.waitTicks(5);
            context.clickScreenButton("gui.done");
        }
        context.waitTicks(5);
    }
}
