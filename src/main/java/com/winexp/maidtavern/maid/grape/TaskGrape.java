package com.winexp.maidtavern.maid.grape;

import com.github.tartaricacid.touhoulittlemaid.entity.ai.brain.task.MaidFarmPlantTask;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.ysbbbbbb.kaleidoscopetavern.block.plant.GrapeCropBlock;
import com.github.ysbbbbbb.kaleidoscopetavern.init.ModItems;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import com.winexp.maidtavern.MaidTavern;
import com.winexp.maidtavern.mixin.GrapeCropBlockAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

/**
 * Fabric 版说明：原 NeoForge 版通过 FakePlayer 调用 GrapeCropBlock.useItemOn 触发剪刀收获。
 * Fabric 版直接复刻酒馆 GrapeCropBlock 的剪刀收获逻辑（掉落物与其一致），无需 FakePlayer。
 */
public class TaskGrape implements IGrapeTask {
    public static final int BASE_MAX_GRAPE_HEIGHT = 2;
    private static final ResourceLocation UID = MaidTavern.asResource("grape");
    private static final ItemStack ICON = ModItems.GRAPE.getDefaultInstance();

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public ItemStack getIcon() {
        return ICON;
    }

    @Override
    public int getMaxGrapeHeight(EntityMaid maid) {
        return BASE_MAX_GRAPE_HEIGHT + maid.getFavorabilityManager().getLevel();
    }

    @Override
    public @Nullable BlockPos getGrapePos(EntityMaid maid, BlockPos pos) {
        for (int i = 0; i < getMaxGrapeHeight(maid); i++) {
            BlockPos grapePos = pos.above(i);
            if (maid.level().getBlockState(grapePos).getBlock() instanceof GrapeCropBlock) {
                return grapePos;
            }
        }
        return null;
    }

    @Override
    public boolean canHarvest(EntityMaid maid, BlockPos cropPos, BlockState cropState) {
        cropPos = getGrapePos(maid, cropPos.below());
        if (cropPos == null) return false;
        cropState = maid.level().getBlockState(cropPos);
        return cropState.getBlock() instanceof GrapeCropBlock && cropState.getValue(GrapeCropBlock.AGE) == GrapeCropBlock.MAX_AGE;
    }

    @Override
    public void harvest(EntityMaid maid, BlockPos cropPos, BlockState cropState) {
        cropPos = getGrapePos(maid, cropPos.below());
        cropState = maid.level().getBlockState(cropPos);
        ItemStack shears = maid.getMainHandItem();
        if (shears.is(Items.SHEARS)) {
            ServerLevel level = (ServerLevel) maid.level();
            if (cropState.getBlock() instanceof GrapeCropBlock grapeCropBlock) {
                // 复刻酒馆 GrapeCropBlock.useItemOn 的剪刀收获逻辑
                level.setBlockAndUpdate(cropPos, Blocks.AIR.defaultBlockState());
                Block.popResource(level, cropPos, ((GrapeCropBlockAccessor) grapeCropBlock).getShearResult().get());
                // 30% 概率额外掉落 1-2 青提葡萄
                if (level.random.nextFloat() < 0.3F) {
                    int count = level.random.nextInt(1, 3);
                    Block.popResource(level, cropPos, new ItemStack(ModItems.GREEN_GRAPE, count));
                }
                shears.hurtAndBreak(1, maid, EquipmentSlot.MAINHAND);
                level.playSound(null, cropPos, SoundEvents.BEEHIVE_SHEAR, SoundSource.BLOCKS, 1, 1);
            }
        } else maid.destroyBlock(cropPos);
    }

    @Override
    public List<Pair<Integer, BehaviorControl<? super EntityMaid>>> createBrainTasks(EntityMaid maid) {
        MaidGrapeMoveTask maidGrapeMoveTask = new MaidGrapeMoveTask(this, 0.6f);
        MaidFarmPlantTask maidFarmPlantTask = new MaidFarmPlantTask(this);
        return Lists.newArrayList(Pair.of(5, maidGrapeMoveTask), Pair.of(6, maidFarmPlantTask));
    }

    @Override
    public List<Pair<String, Predicate<EntityMaid>>> getConditionDescription(EntityMaid maid) {
        return Lists.newArrayList(
                Pair.of("has_shears", maid1 -> true)
        );
    }
}
