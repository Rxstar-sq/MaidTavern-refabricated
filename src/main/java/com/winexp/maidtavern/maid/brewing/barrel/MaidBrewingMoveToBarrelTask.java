package com.winexp.maidtavern.maid.brewing.barrel;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitEntities;
import com.github.ysbbbbbb.kaleidoscopetavern.api.blockentity.IBarrel;
import com.github.ysbbbbbb.kaleidoscopetavern.block.brew.BarrelBlock;
import com.github.ysbbbbbb.kaleidoscopetavern.block.plant.GrapevineTrellisBlock;
import com.github.ysbbbbbb.kaleidoscopetavern.blockentity.brew.BarrelBlockEntity;
import com.winexp.maidtavern.entity.MaidTavernEntities;
import com.winexp.maidtavern.maid.brewing.*;
import com.winexp.maidtavern.maid.task.MaidSurroundingMoveTask;
import com.winexp.maidtavern.util.MaidUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.List;

public class MaidBrewingMoveToBarrelTask extends MaidSurroundingMoveTask {
    // y 范围 -3..1：覆盖酒桶(3x3x3)旁的地面层。
    // above(2) 是酒桶顶层(实心)，BFS 只访问可行走方块，
    // 只有把检查范围扩展到酒桶底部同层(y=-3)才能命中可达的地面。
    public static final BoundingBox MOVE_RANGE = new BoundingBox(-2, -3, -2, 2, 1, 2);

    private final IBrewingTask task;
    private final float movementSpeed;
    private final double closeEnoughDist;
    private BrewingList.Entry selectedEntry;

    public MaidBrewingMoveToBarrelTask(IBrewingTask task, float movementSpeed, int verticalSearchRange, double closeEnoughDist, int minCheckTime) {
        super(movementSpeed, verticalSearchRange);
        this.task = task;
        this.movementSpeed = movementSpeed;
        this.closeEnoughDist = closeEnoughDist;
        setMaxCheckRate(minCheckTime);
        moveRange = MOVE_RANGE;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, EntityMaid maid) {
        selectedEntry = null;
        Brain<EntityMaid> brain = maid.getBrain();
        if (!super.checkExtraStartConditions(level, maid)
                || MaidBrewingStateManager.isWorking(maid)) return false;
        if (brain.hasMemoryValue(MaidTavernEntities.BREWING_SESSION)) return true;
        BrewingList brewingList = brain.getMemory(MaidTavernEntities.BREWING_LIST).orElse(null);
        if (brewingList == null) return false;
        List<BrewingList.Entry> entries = brewingList.orderPolicy().apply(brewingList.getEntries(), MaidBrewingStateManager.getRotationCounter(maid));
        for (BrewingList.Entry entry : entries) {
            ResourceLocation recipeId = entry.recipeId();
            if (task.hasIngredients(maid, recipeId)) {
                selectedEntry = entry;
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean canStillUse(ServerLevel level, EntityMaid maid, long gameTime) {
        // 只在 ADD_INGREDIENTS 工作存在时保持运行；搜索失败或工作结束立即释放，
        // 避免长时间占用 brain 阻塞取酒/存储任务
        return MaidBrewingStateManager.isSameWorkType(maid, BrewingWorkTypes.ADD_INGREDIENTS);
    }

    @Override
    protected void start(ServerLevel level, EntityMaid maid, long gameTimeIn) {
        Brain<EntityMaid> brain = maid.getBrain();
        BrewingSession session = brain.getMemory(MaidTavernEntities.BREWING_SESSION).orElse(null);
        if (session != null) {
            selectedEntry = session.entry();
            BlockPos barrelPos = session.barrelPos().orElse(null);
            if (barrelPos == null) {
                searchForDestination(level, maid);
                barrelPos = brain.getMemory(InitEntities.TARGET_POS).map(PositionTracker::currentBlockPosition).orElse(null);
                if (barrelPos == null) {
                    brain.eraseMemory(MaidTavernEntities.BREWING_SESSION);
                    return;
                }
                brain.setMemory(MaidTavernEntities.BREWING_SESSION, session.withBarrelPos(barrelPos.below(2)));
            } else barrelPos = barrelPos.above(2);
            BlockState barrelState = level.getBlockState(barrelPos);
            BarrelBlockEntity barrel = MaidUtil.getBarrelEntity(level, barrelPos, barrelState);
            if (!task.isBarrelValid(maid, barrel)) {
                brain.eraseMemory(MaidTavernEntities.BREWING_SESSION);
                return;
            }
            BlockPos barrelOriginPos = barrel.getBlockPos();
            BlockPos standPos = findStandPos(level, barrelOriginPos);
            BehaviorUtils.setWalkAndLookTargetMemories(maid, standPos, movementSpeed, 0);
            MaidBrewingStateManager.startWork(maid, new BrewingWork(BrewingWorkTypes.ADD_INGREDIENTS, standPos, movementSpeed, closeEnoughDist));
            MaidBrewingStateManager.addRotationCounter(maid);
        } else {
            searchForDestination(level, maid);
            var targetPos = brain.getMemory(InitEntities.TARGET_POS);
            if (targetPos.isEmpty()) {
                return;
            }
            targetPos.map(PositionTracker::currentBlockPosition).ifPresent(pos -> {
                BlockPos barrelOrigin = pos.below(2);
                BlockPos standPos = findStandPos(level, barrelOrigin);
                brain.setMemory(MaidTavernEntities.BREWING_SESSION, new BrewingSession(selectedEntry, barrelOrigin, BrewingSession.Stage.START_BREWING));
                BehaviorUtils.setWalkAndLookTargetMemories(maid, standPos, movementSpeed, 0);
                MaidBrewingStateManager.startWork(maid, new BrewingWork(BrewingWorkTypes.ADD_INGREDIENTS, standPos, movementSpeed, closeEnoughDist));
                MaidBrewingStateManager.addRotationCounter(maid);
            });
        }
    }

    /**
     * 找酒桶旁边可站立的地面格（vanilla 寻路无法到达 3x3x3 酒桶方块本身，
     * 所以目标必须是酒桶周围可达的实体方块上方）。
     * 酒桶 3x3x3 占满 origin 的 8 邻域，所以从结构外（±1..±4）环形搜索，
     * 排除植物方块（葡萄藤/作物）顶部——那些位置女仆爬不上去或不可达。
     */
    private BlockPos findStandPos(ServerLevel level, BlockPos barrelOrigin) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int dy = 0; dy >= -2; dy--) {
            for (int r = 1; r <= 4; r++) {
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                        m.set(barrelOrigin.getX() + dx, barrelOrigin.getY() + dy, barrelOrigin.getZ() + dz);
                        if (isStandableSpot(level, m)) {
                            return m.immutable();
                        }
                    }
                }
            }
        }
        return barrelOrigin.above(2);
    }

    private boolean isStandableSpot(ServerLevel level, BlockPos pos) {
        if (!level.getBlockState(pos).isAir()) return false;
        BlockState below = level.getBlockState(pos.below());
        // 排除植物方块（葡萄藤架/作物等）——它们上面不是正常地面
        if (below.getBlock() instanceof BushBlock
                || below.getBlock() instanceof GrapevineTrellisBlock) return false;
        // 下方必须是完整碰撞方块（正常地面）
        if (!below.isCollisionShapeFullBlock(level, pos.below())) return false;
        // 水平 4 邻域至少 1 个方向可通行，确保女仆能走进去
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(pos.relative(direction)).isAir()) return true;
        }
        return false;
    }

    @Override
    protected boolean shouldMoveTo(ServerLevel level, EntityMaid maid, BlockPos pos) {
        BlockPos.MutableBlockPos mutablePos = (BlockPos.MutableBlockPos) pos;
        BlockState state = level.getBlockState(pos);
        BarrelBlockEntity barrel = MaidUtil.getBarrelEntity(level, pos, state);
        if (!task.isBarrelValid(maid, barrel)) {
            return false;
        }
        BlockPos barrelOriginPos = barrel.getBlockPos();
        BrewingList.Config config = selectedEntry.config();
        if (!config.barrelPos().isEmpty() && !config.barrelPos().contains(barrelOriginPos)) {
            return false;
        }
        mutablePos.set(barrelOriginPos.above(2));
        return !MaidUtil.isPosOccupied(maid, barrelOriginPos, maid1 -> {
            BrewingSession session = maid1.getBrain().getMemory(MaidTavernEntities.BREWING_SESSION).orElse(null);
            return session == null ? null : session.barrelPos().orElse(null);
        });
    }
}
