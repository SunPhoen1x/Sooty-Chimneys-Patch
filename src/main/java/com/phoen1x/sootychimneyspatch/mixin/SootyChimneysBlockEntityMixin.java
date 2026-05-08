package com.phoen1x.sootychimneyspatch.mixin;

import io.github.mortuusars.sootychimneys.fabric.RegisterImpl;
import eu.pb4.polymer.core.api.block.PolymerBlockUtils;
import net.minecraft.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.function.Supplier;

@Mixin(value = RegisterImpl.class, remap = false)
public class SootyChimneysBlockEntityMixin {
    @Inject(method = "blockEntityType", at = @At("RETURN"))
    private static <T extends BlockEntityType<?>> void registerPolymerBE(String id, Supplier<T> supplier, CallbackInfoReturnable<Supplier<T>> cir) {
        BlockEntityType<?> type = cir.getReturnValue().get();
        PolymerBlockUtils.registerBlockEntity(type);
    }
}