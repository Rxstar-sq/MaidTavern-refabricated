package com.winexp.maidtavern.util;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.MaidPathFindingBFS;
import com.github.tartaricacid.touhoulittlemaid.init.InitEntities;
import com.github.ysbbbbbb.kaleidoscopetavern.block.brew.BarrelBlock;
import com.github.ysbbbbbb.kaleidoscopetavern.blockentity.brew.BarrelBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.function.Function;

public class MaidUtil {
    public static boolean isTargetOccupied(EntityMaid maid, BlockPos pos) {
        return isPosOccupied(maid, pos, maid1 -> maid1.getBrain().getMemory(InitEntities.TARGET_POS)
                .map(PositionTracker::currentBlockPosition).orElse(null));
    }

    public static boolean isPosOccupied(EntityMaid maid, BlockPos pos, Function<EntityMaid, BlockPos> posGetter) {
        var nearestEntities = maid.getBrain().getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES);
        if (nearestEntities.isPresent()) {
            for (LivingEntity entity : nearestEntities.get()) {
                if (entity instanceof EntityMaid maid1) {
                    BlockPos maid1Pos = posGetter.apply(maid1);
                    if (pos.equals(maid1Pos)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean checkSurroundingPathReach(MaidPathFindingBFS pathFinding, BlockPos pos, BoundingBox moveRange) {
        for (int x = moveRange.minX(); x <= moveRange.maxX(); x++) {
            for (int y = moveRange.minY(); y <= moveRange.maxY(); y++) {
                for (int z = moveRange.minZ(); z <= moveRange.maxZ(); z++) {
                    if (pathFinding.canPathReach(pos.offset(x, y, z))) return true;
                }
            }
        }
        return false;
    }

    public static boolean isStorageValid(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (level.getBlockEntity(pos) instanceof Container) {
            // 原版：箱子 / 木桶
            if (state.is(Blocks.BARREL) || state.is(Blocks.CHEST)) {
                return !state.is(Blocks.CHEST) || ChestBlock.getContainer((ChestBlock) state.getBlock(), state, level, pos, false) != null;
            }
            // Expanded Storage 兼容：expandedstorage 命名空间的容器（大型箱/金属桶/礼盒等）
            if (state.getBlock().builtInRegistryHolder().key().location().getNamespace().equals("expandedstorage")) {
                return true;
            }
            return false;
        }
        return false;
    }

    /**
     * 获取酒桶方块实体。正常情况下走 BarrelBlock.getBarrelEntity（依赖 getBlockState）。
     * 兜底：某些环境（c2me/存档格式问题）下 getBlockState 可能读不到酒桶方块，
     * 但方块实体（BE）仍存在于区块中——此时直接取 BE。
     */
    public static BarrelBlockEntity getBarrelEntity(Level level, BlockPos pos, BlockState state) {
        BarrelBlockEntity barrel = BarrelBlock.getBarrelEntity(level, pos, state);
        if (barrel != null) return barrel;
        if (level.getBlockEntity(pos) instanceof BarrelBlockEntity be) {
            return be;
        }
        return null;
    }
}
