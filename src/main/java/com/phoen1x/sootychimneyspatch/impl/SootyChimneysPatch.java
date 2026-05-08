package com.phoen1x.sootychimneyspatch.impl;

import eu.pb4.polymer.core.api.item.PolymerItemGroupUtils;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import eu.pb4.polymer.resourcepack.extras.api.ResourcePackExtras;
import io.github.mortuusars.sootychimneys.SootyChimneys;
import net.fabricmc.api.ModInitializer;
import net.minecraft.item.ItemGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class SootyChimneysPatch implements ModInitializer {
    @Override
    public void onInitialize() {
        PolymerResourcePackUtils.addModAssets("sootychimneys");
        ResourcePackExtras.forDefault().addBridgedModelsFolder(Identifier.of("sootychimneys", "block"));

        Registries.ITEM_GROUP.getIds().forEach(id -> {
            if (id.getNamespace().equals("sootychimneys")) {
                ItemGroup group = Registries.ITEM_GROUP.get(id);
                if (group != null) {
                    PolymerItemGroupUtils.registerPolymerItemGroup(id, group);
                }
            }
        });
    }
}