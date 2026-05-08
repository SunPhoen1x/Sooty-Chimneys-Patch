package com.phoen1x.sootychimneyspatch.mixin;

import io.github.mortuusars.sootychimneys.fabric.RegisterImpl;
import com.phoen1x.sootychimneyspatch.impl.block.BaseFactoryBlock;
import com.phoen1x.sootychimneyspatch.impl.block.StatePolymerBlock;
import com.phoen1x.sootychimneyspatch.impl.item.PolyBaseItem;
import eu.pb4.factorytools.api.block.model.generic.BlockStateModelManager;
import eu.pb4.polymer.blocks.api.BlockModelType;
import eu.pb4.polymer.core.api.block.PolymerBlock;
import eu.pb4.polymer.core.api.item.PolymerItem;
import eu.pb4.polymer.virtualentity.api.BlockWithElementHolder;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Function;
import java.util.function.Supplier;

@Mixin(value = RegisterImpl.class, remap = false)
public class SootyChimneysRegisterMixin {

    @Inject(method = "block", at = @At("RETURN"))
    private static <T extends Block> void polymerifyBlock(String id, Function<Identifier, T> supplier, CallbackInfoReturnable<Supplier<T>> cir) {
        T block = cir.getReturnValue().get();
        Identifier identifier = Identifier.of("sootychimneys", id);

        BlockStateModelManager.addBlock(identifier, block);
        PolymerBlock overlay = StatePolymerBlock.of(block, BlockModelType.CACTUS_BLOCK);

        if (overlay == null) {
            overlay = BaseFactoryBlock.BARRIER;
        }

        PolymerBlock.registerOverlay(block, overlay);
        if (overlay instanceof BlockWithElementHolder holder) {
            BlockWithElementHolder.registerOverlay(block, holder);
        }
    }

    @Inject(method = "item", at = @At("RETURN"))
    private static <T extends Item> void polymerifyItem(String id, Function<Identifier, T> func, CallbackInfoReturnable<Supplier<T>> cir) {
        Item item = cir.getReturnValue().get();
        PolymerItem polymerItem = new PolyBaseItem(item);
        PolymerItem.registerOverlay(item, polymerItem);
    }
}