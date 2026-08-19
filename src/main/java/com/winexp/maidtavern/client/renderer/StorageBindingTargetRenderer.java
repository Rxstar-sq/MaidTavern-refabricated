package com.winexp.maidtavern.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.winexp.maidtavern.item.MaidTavernItems;
import com.winexp.maidtavern.maid.brewing.StorageBinding;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class StorageBindingTargetRenderer {
    private static final List<CompiledCube> cubes = new ArrayList<>();
    private static StorageBinding.Type prevType;
    private static StorageBinding prevBinding;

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
            StorageBinding binding = stack.get(MaidTavernItems.STORAGE_BINDING_DATA);
            StorageBinding.Type type = stack.get(MaidTavernItems.STORAGE_BINDING_TYPE_DATA);
            if (Objects.equals(prevBinding, binding) && prevType == type) return;
            cubes.clear();
            prevBinding = binding;
            prevType = type;
            if (binding == null || type == null) return;
            int color = switch (type) {
                case StorageBinding.Type.INGREDIENTS -> FastColor.ARGB32.color(210, 30, 30);
                case StorageBinding.Type.RESULTS -> FastColor.ARGB32.color(30, 210, 30);
                case StorageBinding.Type.BYPRODUCTS -> FastColor.ARGB32.color(30, 30, 210);
            };
            for (BlockPos pos : binding.get(type)) {
                cubes.add(new CompiledCube(pos.getCenter(), 1f,
                        FastColor.ARGB32.color(60, color), color));
            }
        });
    }

    public record CompiledCube(Vec3 pos, float size, int color, int outlineColor) {
    }
}
