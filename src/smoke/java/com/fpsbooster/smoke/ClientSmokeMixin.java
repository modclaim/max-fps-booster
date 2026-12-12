package com.fpsbooster.smoke;

import com.fpsbooster.gui.FpsBoosterConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** CI-only: exercise the real title/settings render loop, then shut down normally. */
@Mixin(Minecraft.class)
public abstract class ClientSmokeMixin {
    @Unique private int maxfps$screenTicks;
    @Unique private int maxfps$stage;
    @Unique private int maxfps$totalTicks;
    @Unique private String maxfps$lastScreen;

    @Inject(method = "tick", at = @At("TAIL"))
    private void maxfps$smoke(CallbackInfo ci) {
        Minecraft client = (Minecraft) (Object) this;
        String screenName = client.gui.screen() == null ? "none" : client.gui.screen().getClass().getName();
        if (!screenName.equals(maxfps$lastScreen)) {
            maxfps$lastScreen = screenName;
            System.out.println("MAX_FPS_SMOKE_SCREEN: " + screenName);
        }
        if (++maxfps$totalTicks > 1200 && maxfps$stage < 3) {
            throw new IllegalStateException("Native client probe stopped at " + screenName + ", stage " + maxfps$stage);
        }
        if (maxfps$stage == 0 && client.gui.screen() instanceof AccessibilityOnboardingScreen onboarding) {
            onboarding.onClose();
            return;
        }
        if (maxfps$stage == 0 && client.gui.screen() instanceof TitleScreen) {
            if (++maxfps$screenTicks < 20) return;
            client.setScreenAndShow(new FpsBoosterConfigScreen(client.gui.screen()));
            maxfps$screenTicks = 0;
            maxfps$stage = 1;
        } else if (maxfps$stage == 1 && client.gui.screen() instanceof FpsBoosterConfigScreen settings) {
            if (++maxfps$screenTicks < 20) return;
            settings.onClose();
            maxfps$screenTicks = 0;
            maxfps$stage = 2;
        } else if (maxfps$stage == 2 && client.gui.screen() instanceof TitleScreen) {
            if (++maxfps$screenTicks < 5) return;
            maxfps$stage = 3;
            System.out.println("MAX_FPS_SMOKE_PASS: title/settings/render/return");
            client.stop();
        }
    }
}
