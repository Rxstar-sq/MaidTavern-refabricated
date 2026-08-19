package com.winexp.maidtavern.maid.brewing.bottle;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.ysbbbbbb.kaleidoscopetavern.block.brew.TapBlock;
import com.github.ysbbbbbb.kaleidoscopetavern.init.ModBlocks;
import com.github.ysbbbbbb.kaleidoscopetavern.init.ModItems;
import com.google.common.collect.ImmutableMap;
import com.winexp.maidtavern.entity.MaidTavernEntities;
import com.winexp.maidtavern.maid.brewing.BrewingWork;
import com.winexp.maidtavern.maid.brewing.BrewingWorkTypes;
import com.winexp.maidtavern.maid.brewing.IBrewingTask;
import com.winexp.maidtavern.maid.brewing.MaidBrewingStateManager;
import com.winexp.maidtavern.util.ItemHandlerUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Fabric 版说明：原 NeoForge 版使用 FakePlayer 触发龙头开启，
 * Fabric 版的 TapBlock.useItemOn 接受 @Nullable Player，直接传 null 即可。
 */
public class MaidBrewingPlaceBottleTask extends Behavior<EntityMaid> {
    private final IBrewingTask task;

    public MaidBrewingPlaceBottleTask(IBrewingTask task) {
        super(ImmutableMap.of(
                MaidTavernEntities.BREWING_WORK, MemoryStatus.VALUE_PRESENT,
                MaidTavernEntities.BREWING_LIST, MemoryStatus.VALUE_PRESENT,
                MaidTavernEntities.BREWING_SESSION, MemoryStatus.VALUE_ABSENT
        ));
        this.task = task;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, EntityMaid maid) {
        if (!MaidBrewingStateManager.isSameWorkType(maid, BrewingWorkTypes.BOTTLE)) return false;
        BrewingWork work = MaidBrewingStateManager.getWork(maid);
        BlockPos pos = work.pos();
        if (!task.shouldPlaceBottle(maid, pos)) {
            return false;
        }

        return work.isCloseEnough(maid);
    }

    @Override
    protected void start(ServerLevel level, EntityMaid maid, long gameTime) {
        BrewingWork work = MaidBrewingStateManager.getWork(maid);
        BlockPos pos = work.pos();
        ItemStack bottleStack = ItemHandlerUtil.findStack(maid.getAvailableInv(true), stack ->
                stack.is(ModItems.EMPTY_BOTTLE));
        level.setBlockAndUpdate(pos, ModBlocks.EMPTY_BOTTLE.defaultBlockState());
        level.playSound(null, pos, SoundType.STONE.getPlaceSound(), maid.getSoundSource(), 1.0f, 1.0f);
        bottleStack.shrink(1);
        BlockState tapState = level.getBlockState(pos.above());
        ((TapBlock) ModBlocks.TAP).useItemOn(ItemStack.EMPTY, tapState, level, pos.above(), null, InteractionHand.MAIN_HAND, null);
        maid.swing(InteractionHand.MAIN_HAND);
    }
}
