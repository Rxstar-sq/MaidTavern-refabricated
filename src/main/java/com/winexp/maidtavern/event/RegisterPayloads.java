package com.winexp.maidtavern.event;

import com.winexp.maidtavern.network.serverbound.ServerboundSetBrewingListPayload;
import com.winexp.maidtavern.network.serverbound.ServerboundSetStorageBindingTypePayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class RegisterPayloads {
    public static void register() {
        PayloadTypeRegistry.playC2S().register(ServerboundSetBrewingListPayload.TYPE, ServerboundSetBrewingListPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(ServerboundSetStorageBindingTypePayload.TYPE, ServerboundSetStorageBindingTypePayload.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ServerboundSetBrewingListPayload.TYPE,
                (payload, context) -> context.player().server.execute(() -> payload.handle(context.player())));
        ServerPlayNetworking.registerGlobalReceiver(ServerboundSetStorageBindingTypePayload.TYPE,
                (payload, context) -> context.player().server.execute(() -> payload.handle(context.player())));
    }
}
