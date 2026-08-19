package com.winexp.maidtavern.client.renderer;

import com.google.common.collect.ImmutableSet;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.winexp.maidtavern.item.MaidTavernItems;
import com.winexp.maidtavern.util.RenderUtil;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class BarrelBindingTargetRenderer {
    private static final List<CompiledCube> cubes = new ArrayList<>();
    private static ImmutableSet<BlockPos> prevPositions;
    private static final Set<BlockPos> positionsOverride = new HashSet<>();
    private static int overrideExpirationTime;

    public static void register() {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            if (cubes.isEmpty()) return;
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;
            if (player == null) return;
            if (mc.options.hideGui || player.isSpectator()) return;
            Camera camera = context.camera();
            Vec3 cameraPos = camera.getPosition();
            PoseStack poseStack = context.matrixStack();
            MultiBufferSource.BufferSource buffer = (MultiBufferSource.BufferSource) context.consumers();
            VertexConsumer faceConsumer = buffer.getBuffer(MaidTavernRenderTypes.HILIGHT_CUBE);
            for (CompiledCube cube : cubes) {
                Vec3 cubePos = cube.pos.subtract(cameraPos);
                float size = cube.size;
                int color = cube.color;
                float red = FastColor.ARGB32.red(color) / 255f;
                float green = FastColor.ARGB32.green(color) / 255f;
                float blue = FastColor.ARGB32.blue(color) / 255f;
                float alpha = FastColor.ARGB32.alpha(color) / 255f;
                RenderUtil.renderCube(poseStack, faceConsumer, cubePos, size, red, green, blue, alpha);
            }
            RenderSystem.disableDepthTest();
            buffer.endBatch(MaidTavernRenderTypes.HILIGHT_CUBE);
            VertexConsumer outlineConsumer = buffer.getBuffer(MaidTavernRenderTypes.HILIGHT_CUBE_OUTLINE);
            for (CompiledCube cube : cubes) {
                Vec3 cubePos = cube.pos.subtract(cameraPos);
                float size = cube.size;
                int color = cube.outlineColor;
                float red = FastColor.ARGB32.red(color) / 255f;
                float green = FastColor.ARGB32.green(color) / 255f;
                float blue = FastColor.ARGB32.blue(color) / 255f;
                float alpha = FastColor.ARGB32.alpha(color) / 255f;
                RenderUtil.renderCubeOutline(poseStack, outlineConsumer, cubePos, size, red, green, blue, alpha);
            }
            RenderSystem.disableDepthTest();
            buffer.endBatch(MaidTavernRenderTypes.HILIGHT_CUBE_OUTLINE);
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            LocalPlayer player = mc.player;
            Level level = mc.level;
            if (player == null || level == null) return;
            ItemStack stack = player.getMainHandItem();
            ImmutableSet<BlockPos> positions;
            if (overrideExpirationTime > 0) {
                positions = ImmutableSet.copyOf(positionsOverride);
                overrideExpirationTime--;
            } else {
                positions = stack.get(MaidTavernItems.BARREL_POSITIONS_DATA);
            }
            if (Objects.equals(prevPositions, positions)) return;
            cubes.clear();
            prevPositions = positions;
            if (positions == null) return;
            for (BlockPos pos : positions) {
                cubes.add(new CompiledCube(pos.getCenter(), 1f,
                        FastColor.ARGB32.color(60, 210, 210, 210), FastColor.ARGB32.color(210, 210, 210)));
                cubes.add(new CompiledCube(pos.above().getCenter(), 3f,
                        FastColor.ARGB32.color(60, 210, 210, 210), FastColor.ARGB32.color(210, 210, 210)));
            }
        });
    }

    public static void overridePositions(Collection<BlockPos> positions, int expirationTime) {
        positionsOverride.clear();
        positionsOverride.addAll(positions);
        overrideExpirationTime = expirationTime;
    }

    public record CompiledCube(Vec3 pos, float size, int color, int outlineColor) {
    }
}
