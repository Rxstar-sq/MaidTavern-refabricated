package com.winexp.maidtavern;

import com.mojang.logging.LogUtils;
import com.winexp.maidtavern.config.MaidTavernConfig;
import com.winexp.maidtavern.entity.MaidTavernEntities;
import com.winexp.maidtavern.event.ModifyCreativeModeTabs;
import com.winexp.maidtavern.event.OnInteractMaid;
import com.winexp.maidtavern.event.RegisterCommands;
import com.winexp.maidtavern.event.RegisterPayloads;
import com.winexp.maidtavern.item.MaidTavernItems;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public class MaidTavern implements ModInitializer {
    public static final String MOD_ID = "maidtavern";
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        MaidTavernConfig.load();
        MaidTavernItems.register();
        MaidTavernEntities.register();
        RegisterCommands.register();
        RegisterPayloads.register();
        OnInteractMaid.register();
        ModifyCreativeModeTabs.register();
    }

    public static ResourceLocation asResource(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
