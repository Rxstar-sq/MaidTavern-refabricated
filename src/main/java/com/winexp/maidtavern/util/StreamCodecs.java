package com.winexp.maidtavern.util;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.VarInt;
import net.minecraft.network.codec.StreamCodec;

/**
 * NeoForge 的 NeoForgeStreamCodecs.enumCodec 在 Fabric 的替代品。
 */
public class StreamCodecs {
    public static <E extends Enum<E>> StreamCodec<FriendlyByteBuf, E> enumCodec(Class<E> clazz) {
        E[] values = clazz.getEnumConstants();
        return new StreamCodec<>() {
            @Override
            public E decode(FriendlyByteBuf buf) {
                return values[VarInt.read(buf)];
            }

            @Override
            public void encode(FriendlyByteBuf buf, E value) {
                VarInt.write(buf, value.ordinal());
            }
        };
    }
}
