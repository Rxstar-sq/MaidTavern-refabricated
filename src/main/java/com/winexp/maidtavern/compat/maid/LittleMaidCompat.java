package com.winexp.maidtavern.compat.maid;

import com.github.tartaricacid.touhoulittlemaid.api.ILittleMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.ai.brain.ExtraMaidBrainManager;
import com.github.tartaricacid.touhoulittlemaid.entity.task.TaskManager;
import com.winexp.maidtavern.maid.grape.TaskGrape;
import com.winexp.maidtavern.maid.brewing.TaskBrewing;

/**
 * Fabric 版不再使用 @LittleMaidExtension 注解扫描，
 * 改为在 fabric.mod.json 中通过 entrypoint "little_maid_extension" 声明本类。
 */
public class LittleMaidCompat implements ILittleMaid {
    @Override
    public void addMaidTask(TaskManager manager) {
        manager.add(new TaskGrape());
        manager.add(new TaskBrewing());
    }

    @Override
    public void addExtraMaidBrain(ExtraMaidBrainManager manager) {
        manager.addExtraMaidBrain(new TavernExtraMaidBrain());
    }
}
