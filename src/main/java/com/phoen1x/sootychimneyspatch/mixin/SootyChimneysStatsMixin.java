package com.phoen1x.sootychimneyspatch.mixin;

import io.github.mortuusars.sootychimneys.SootyChimneys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SootyChimneys.Stats.class, remap = false)
public abstract class SootyChimneysStatsMixin {
    @Inject(method = "register()V", at = @At("HEAD"))
    private static void clearStatsBeforeRegistration(CallbackInfo ci) {
        SootyChimneys.Stats.STATS.clear();
    }
}