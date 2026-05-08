package com.phoen1x.sootychimneyspatch.mixin;

import io.github.mortuusars.sootychimneys.block.ChimneyBlock;
import io.github.mortuusars.sootychimneys.SootyChimneys;
import io.github.mortuusars.sootychimneys.data.smoke.SmokeProperties;
import io.github.mortuusars.sootychimneys.data.wind.Wind;
import io.github.mortuusars.sootychimneys.data.wind.WindData;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Method;

@Mixin(value = ChimneyBlock.class, remap = false)
public class ChimneyParticleMixin {

    @Inject(method = "getTicker", at = @At("HEAD"), cancellable = true)
    private <T extends BlockEntity> void forceServerTicker(World level, BlockState state, BlockEntityType<T> type, CallbackInfoReturnable<BlockEntityTicker<T>> cir) {
        if (type == SootyChimneys.BlockEntityTypes.CHIMNEY.get()) {
            cir.setReturnValue((world, pos, blockState, blockEntity) -> {
                if (!(world instanceof ServerWorld serverWorld)) return;

                if (world.getTime() % 20 == 0) {
                    Wind.update(world);
                }

                Random random = world.getRandom();
                if (random.nextDouble() >= getSootyConfigValue("SMOKE_STRENGTH", 0.75)) return;

                ChimneyBlock chimney = (ChimneyBlock) blockState.getBlock();
                if (!chimney.shouldEmitSmoke(blockState, world, pos)) return;
                if (!isHeatSourceFound(world, pos.down())) return;

                SmokeProperties smokeProps = chimney.getType().smokeProperties();
                if (random.nextFloat() > smokeProps.getIntensity()) return;

                Vector3f origin = smokeProps.getParticleOrigin();
                WindData wind = Wind.getWind();

                boolean windEnabled = getSootyConfigBoolean("WIND_ENABLED", true);
                float windStrength = windEnabled ? wind.getAdjustedStrength() : 0f;

                double x = pos.getX() + origin.x();
                double y = pos.getY() + origin.y();
                double z = pos.getZ() + origin.z();

                double xSpeed = wind.getXCoordinate() * windStrength;
                double ySpeed = 0.05d * smokeProps.getSpeed();
                double zSpeed = wind.getYCoordinate() * windStrength;

                if (windStrength > 0) {
                    xSpeed += ((random.nextFloat() * windStrength) - (windStrength / 2f)) * 0.2f;
                    zSpeed += ((random.nextFloat() * windStrength) - (windStrength / 2f)) * 0.2f;
                }

                BlockState stateBelow = world.getBlockState(pos.down());
                var particleType = (stateBelow.getBlock() instanceof ChimneyBlock && stateBelow.get(ChimneyBlock.STACKED))
                        || stateBelow.isIn(SootyChimneys.Tags.Blocks.SMOKE_BOOSTING)
                        ? ParticleTypes.CAMPFIRE_SIGNAL_SMOKE : ParticleTypes.CAMPFIRE_COSY_SMOKE;

                serverWorld.spawnParticles(particleType, x, y, z, 0, xSpeed, ySpeed, zSpeed, 1.0);
            });
        }
    }

    @Unique
    private double getSootyConfigValue(String fieldName, double defaultValue) {
        try {
            Object configValue = io.github.mortuusars.sootychimneys.Config.Common.class.getField(fieldName).get(null);
            return (double) configValue.getClass().getMethod("get").invoke(configValue);
        } catch (Exception e) { return defaultValue; }
    }

    @Unique
    private boolean getSootyConfigBoolean(String fieldName, boolean defaultValue) {
        try {
            Object configValue = io.github.mortuusars.sootychimneys.Config.Common.class.getField(fieldName).get(null);
            return (boolean) configValue.getClass().getMethod("get").invoke(configValue);
        } catch (Exception e) { return defaultValue; }
    }

    @Unique
    private boolean isHeatSourceFound(World world, BlockPos pos) {
        for (int i = 0; i < 16; i++) {
            BlockState state = world.getBlockState(pos);
            if (state.isIn(net.minecraft.registry.tag.BlockTags.CAMPFIRES) || state.isIn(net.minecraft.registry.tag.BlockTags.FIRE)) return true;
            if (state.getBlock() instanceof io.github.mortuusars.sootychimneys.block.ChimneyBlock) {
                pos = pos.down();
                continue;
            }
            if (state.isAir() || !state.isIn(io.github.mortuusars.sootychimneys.SootyChimneys.Tags.Blocks.SMOKE_BLOCKING)) {
                pos = pos.down();
                continue;
            }
            break;
        }
        return false;
    }
}