package com.winexp.maidtavern.entity;

import com.mojang.serialization.Codec;
import com.winexp.maidtavern.MaidTavern;
import com.winexp.maidtavern.maid.brewing.BrewingList;
import com.winexp.maidtavern.maid.brewing.BrewingSession;
import com.winexp.maidtavern.maid.brewing.BrewingWork;
import com.winexp.maidtavern.maid.brewing.StorageBinding;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class MaidTavernEntities {
    public static final MemoryModuleType<Integer> MOLOTOV_DRUNK =
            register("molotov_drunk", Codec.INT);

    public static final MemoryModuleType<BrewingList> BREWING_LIST =
            register("brewing_list", BrewingList.CODEC);
    public static final MemoryModuleType<BrewingSession> BREWING_SESSION =
            register("brewing_session", BrewingSession.CODEC);
    public static final MemoryModuleType<Integer> BREWING_LIST_ROTATION_COUNTER =
            register("brewing_list_rotation_counter", Codec.INT);

    public static final MemoryModuleType<StorageBinding> STORAGE_BINDING =
            register("storage_binding", StorageBinding.CODEC);

    public static final MemoryModuleType<BrewingWork> BREWING_WORK =
            register("brewing_work", BrewingWork.CODEC);
    public static final MemoryModuleType<Integer> PATH_FINDING_ATTEMPT =
            register("path_finding_attempt", Codec.INT);
    public static final MemoryModuleType<Integer> PATH_FINDING_TIME =
            register("path_finding_time", Codec.INT);

    private static <T> MemoryModuleType<T> register(String name, @Nullable Codec<T> codec) {
        return Registry.register(BuiltInRegistries.MEMORY_MODULE_TYPE,
                ResourceLocation.fromNamespaceAndPath(MaidTavern.MOD_ID, name),
                new MemoryModuleType<>(Optional.ofNullable(codec)));
    }

    public static void register() {
        // 静态字段初始化即完成注册
    }
}
