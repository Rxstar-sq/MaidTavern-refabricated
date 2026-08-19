package com.winexp.maidtavern.event;

import com.github.tartaricacid.touhoulittlemaid.init.InitCreativeTabs;
import com.winexp.maidtavern.item.MaidTavernItems;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class ModifyCreativeModeTabs {
    public static void register() {
        ResourceKey<CreativeModeTab> key = BuiltInRegistries.CREATIVE_MODE_TAB
                .getResourceKey(InitCreativeTabs.MAIN_TAB).orElseThrow();
        ItemGroupEvents.modifyEntriesEvent(key).register(content -> {
            content.accept(new ItemStack(MaidTavernItems.BREWING_LIST));
            content.accept(new ItemStack(MaidTavernItems.STORAGE_BINDING_TOOL));
            content.accept(new ItemStack(MaidTavernItems.BARREL_SELECTION_TOOL));
        });
    }
}
