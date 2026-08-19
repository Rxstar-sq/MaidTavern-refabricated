package com.winexp.maidtavern.client;

import com.winexp.maidtavern.client.renderer.BarrelBindingTargetRenderer;
import com.winexp.maidtavern.client.renderer.StorageBindingTargetRenderer;
import net.fabricmc.api.ClientModInitializer;

public class MaidTavernClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BarrelBindingTargetRenderer.register();
        StorageBindingTargetRenderer.register();
    }
}
