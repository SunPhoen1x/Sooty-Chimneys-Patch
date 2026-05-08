package com.phoen1x.sootychimneyspatch.mixin;

import io.github.mortuusars.sootychimneys.fabric.RegisterImpl;
import eu.pb4.polymer.core.api.other.PolymerSoundEvent;
import eu.pb4.polymer.core.api.other.PolymerComponent;
import net.minecraft.component.ComponentType;
import net.minecraft.sound.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Consumer;
import java.util.function.Supplier;

@Mixin(value = RegisterImpl.class, remap = false)
public class SootyChimneysOtherMixin {
    
    @Inject(method = "soundEvent", at = @At("RETURN"))
    private static void polymerifySound(String id, Supplier<SoundEvent> supplier, CallbackInfoReturnable<Supplier<SoundEvent>> cir) {
        PolymerSoundEvent.registerOverlay(cir.getReturnValue().get());
    }

    @Inject(method = "dataComponentType", at = @At("RETURN"))
    private static <T> void polymerifyComponent(String name, Consumer<ComponentType.Builder<T>> builder, CallbackInfoReturnable<ComponentType<T>> cir) {
        PolymerComponent.registerDataComponent(cir.getReturnValue());
    }
}