package com.winexp.maidtavern.compat.maid;

import com.github.tartaricacid.touhoulittlemaid.api.entity.ai.IExtraMaidBrain;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import com.winexp.maidtavern.entity.MaidTavernEntities;
import com.winexp.maidtavern.maid.core.MaidDrinkTask;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

import java.util.List;

public class TavernExtraMaidBrain implements IExtraMaidBrain {
    @Override
    public List<MemoryModuleType<?>> getExtraMemoryTypes() {
        return Lists.newArrayList(
                MaidTavernEntities.MOLOTOV_DRUNK,

                MaidTavernEntities.BREWING_LIST,
                MaidTavernEntities.BREWING_SESSION,
                MaidTavernEntities.BREWING_LIST_ROTATION_COUNTER,

                MaidTavernEntities.STORAGE_BINDING,

                MaidTavernEntities.BREWING_WORK,
                MaidTavernEntities.PATH_FINDING_ATTEMPT,
                MaidTavernEntities.PATH_FINDING_TIME
        );
    }

    @Override
    public List<Pair<Integer, BehaviorControl<? super EntityMaid>>> getCoreBehaviors() {
        return Lists.newArrayList(
                Pair.of(5, new MaidDrinkTask())
        );
    }
}
